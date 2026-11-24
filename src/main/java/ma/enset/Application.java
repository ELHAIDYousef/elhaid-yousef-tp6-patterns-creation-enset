package ma.enset;

import ma.enset.factory.StrategyFactory;
import ma.enset.director.TransactionDirector;
import ma.enset.legacy.VGA;
import ma.enset.adapter.VgaAdapter;
import ma.enset.display.HdmiScreen;
import java.util.concurrent.Future;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;
import ma.enset.container.Container;
import java.util.Locale;
import ma.enset.strategy.HistoryStrategy;
import ma.enset.strategy.ScoringStrategy;
import ma.enset.model.Agent;
import ma.enset.security.SecurityContext;
import ma.enset.model.Transaction;
import ma.enset.model.TransactionType;

import java.time.LocalDate;

/**
 *
 * @author Yousef ELHAID
 */
public class Application {

    static final String[] ALL = {
            "T1",
            "T2",
            "T3",
            "T4",
            "T5",
            "T6",
            "T7",
            "T8",
            "X1",
            "X2",
            "T9",
            "T10",
            "T11",
            "T12",
    // ALL
    };

    public static void main(String[] args) {
        if (args.length == 0) {
            for (String nom : ALL) {
                run(nom);
                System.out.println();
            }
            return;
        }
        run(args[0]);
    }

    static void run(String nom) {
        switch (nom.toUpperCase()) {
            case "T1" -> t1();
                case "T2" -> t2();
                case "T3" -> t3();
                case "T4" -> t4();
                case "T5" -> t5();
                case "T6" -> t6();
                case "T7" -> t7();
                case "T8" -> t8();
                case "X1" -> x1();
                case "X2" -> x2();
                case "T9" -> t9();
                case "T10" -> t10();
                case "T11" -> t11();
                case "T12" -> t12();
            // CASES
            default -> System.out.println("Test inconnu : " + nom);
        }
    }

    // date fixe en novembre 2026 : la sortie reste la même à chaque exécution
    static Transaction tx(String id, int jour, double montant, TransactionType type) {
        return Transaction.builder()
                .id(id)
                .date(LocalDate.of(2026, 11, jour))
                .montant(montant)
                .type(type)
                .build();
    }

    static void t1() {
        System.out.println("=== T1 : Builder ===");
        Transaction t1 = Transaction.builder()
                .id("T1").date(LocalDate.of(2026, 11, 20)).montant(1500).type(TransactionType.VENTE)
                .build();
        Transaction t2 = Transaction.builder()
                .type(TransactionType.ACHAT).montant(400).id("T2").date(LocalDate.of(2026, 11, 21))
                .build();
        System.out.println("Attendu : T1 | 2026-11-20 | VENTE | 1500,00 ; T2 | 2026-11-21 | ACHAT | 400,00");
        System.out.println("Obtenu  : " + t1 + " ; " + t2);

        System.out.println("Attendu : refus -> Transaction incomplète : id obligatoire");
        try {
            Transaction.builder().date(LocalDate.of(2026, 11, 20)).montant(100).type(TransactionType.VENTE).build();
            System.out.println("Obtenu  : accepté (anormal)");
        } catch (IllegalStateException e) {
            System.out.println("Obtenu  : refus -> " + e.getMessage());
        }

        System.out.println("Attendu : refus -> Montant invalide : -50.0 (il doit être strictement positif)");
        try {
            tx("T3", 22, -50, TransactionType.ACHAT);
            System.out.println("Obtenu  : accepté (anormal)");
        } catch (IllegalStateException e) {
            System.out.println("Obtenu  : refus -> " + e.getMessage());
        }
    }

    static void t2() {
        System.out.println("=== T2 : Agent ===");
        SecurityContext.authenticate("root", "1234");
        Agent a = new Agent("A");
        a.addTransaction(tx("T1", 20, 1500, TransactionType.VENTE));
        a.addTransaction(tx("T2", 21, 400, TransactionType.ACHAT));
        a.addTransaction(tx("T3", 22, 7000, TransactionType.VENTE));
        System.out.println("Attendu : affichage de A (3 transactions), max = T3 | 2026-11-22 | VENTE | 7000,00");
        System.out.println("Obtenu  :");
        a.display();
        System.out.println("          max = " + a.getMaxTransaction());

        Agent z = new Agent("Z");
        System.out.println("Attendu : refus -> Aucune transaction pour l'agent Z");
        try {
            z.getMaxTransaction();
            System.out.println("Obtenu  : accepté (anormal)");
        } catch (IllegalStateException e) {
            System.out.println("Obtenu  : refus -> " + e.getMessage());
        }
    }

    static void t3() {
        System.out.println("=== T3 : Observer ===");
        SecurityContext.authenticate("root", "1234");
        Agent a = new Agent("A"), b = new Agent("B"), c = new Agent("C");
        b.subscribeTo(a);
        c.subscribeTo(a);
        System.out.println("Attendu : 2 notifications (B et C)");
        System.out.println("Obtenu  :");
        a.addTransaction(tx("T1", 20, 1500, TransactionType.VENTE));

        c.unsubscribeFrom(a);
        System.out.println("Attendu : 1 notification (B)");
        System.out.println("Obtenu  :");
        a.addTransaction(tx("T2", 21, 400, TransactionType.ACHAT));

        b.subscribeTo(a);
        System.out.println("Attendu : toujours 1 notification (double abonnement ignoré)");
        System.out.println("Obtenu  :");
        a.addTransaction(tx("T3", 22, 7000, TransactionType.VENTE));

        System.out.println("Attendu : 0 notification (personne n'est abonné à B)");
        System.out.println("Obtenu  :");
        b.addTransaction(tx("T4", 23, 250, TransactionType.ACHAT));
        System.out.println("          (aucune ligne ci-dessus) abonnés de B = " + b.getObserverCount());

        System.out.println("Attendu : refus -> Un agent ne peut pas s'abonner à lui-même");
        try {
            a.subscribeTo(a);
            System.out.println("Obtenu  : accepté (anormal)");
        } catch (IllegalArgumentException e) {
            System.out.println("Obtenu  : refus -> " + e.getMessage());
        }
    }

    static void t4() {
        System.out.println("=== T4 : Strategy — changement à l'exécution ===");
        SecurityContext.authenticate("root", "1234");
        Agent a = new Agent("A"), b = new Agent("B"), c = new Agent("C"), d = new Agent("D");
        ScoringStrategy scoring = new ScoringStrategy();
        HistoryStrategy history = new HistoryStrategy();
        b.setStrategy(scoring);
        c.setStrategy(history);
        b.subscribeTo(a);
        c.subscribeTo(a);
        d.subscribeTo(a);
        a.addTransaction(tx("V1", 20, 1000, TransactionType.VENTE));
        a.addTransaction(tx("A1", 21, 300, TransactionType.ACHAT));
        a.addTransaction(tx("V2", 22, 2000, TransactionType.VENTE));
        System.out.println("Attendu : score de B = 2700,00 ; historique de C = 3 notifications ; D : 3 lignes par défaut");
        System.out.println("Obtenu  : score de B = " + String.format(Locale.FRANCE, "%.2f", scoring.getScore())
                + " ; historique de C = " + history.getHistory().size() + " notifications");

        HistoryStrategy nouvelle = new HistoryStrategy();
        b.setStrategy(nouvelle);
        a.addTransaction(tx("A2", 23, 500, TransactionType.ACHAT));
        System.out.println("Attendu : B enregistre 1 notification dans son nouvel historique ; l'ancien score reste 2700,00");
        System.out.println("Obtenu  : historique de B = " + nouvelle.getHistory().size()
                + " ; ancien score = " + String.format(Locale.FRANCE, "%.2f", scoring.getScore()));

        d.setStrategy((receiver, e) -> {
            if (e.transaction().getMontant() >= 5000) {
                System.out.println("[" + receiver + "][Alerte] gros montant chez " + e.agentName());
            }
        });
        System.out.println("Attendu : 1 alerte chez D (V3 = 8000)");
        System.out.println("Obtenu  :");
        a.addTransaction(tx("V3", 24, 8000, TransactionType.VENTE));
    }

    static void t5() {
        System.out.println("=== T5 : Container ===");
        SecurityContext.authenticate("root", "1234");
        Container container = Container.getInstance();
        container.clear();
        container.addAgent(new Agent("A"));
        container.addAgent(new Agent("B"));
        container.addAgent(new Agent("C"));
        System.out.println("Attendu : taille 3, noms [A, B, C]");
        System.out.println("Obtenu  : taille " + container.size() + ", noms " + container.getAgentNames());

        System.out.println("Attendu : findAgent(B) = Agent B ; findAgent(X) = introuvable");
        System.out.println("Obtenu  : findAgent(B) = " + container.findAgent("B").map(Agent::toString).orElse("introuvable")
                + " ; findAgent(X) = " + container.findAgent("X").map(Agent::toString).orElse("introuvable"));

        container.removeAgent("C");
        System.out.println("Attendu : taille 2 après suppression de C");
        System.out.println("Obtenu  : taille " + container.size());

        System.out.println("Attendu : refus -> Agent introuvable : X ; taille 2");
        try {
            container.removeAgent("X");
            System.out.println("Obtenu  : accepté (anormal)");
        } catch (IllegalArgumentException e) {
            System.out.println("Obtenu  : refus -> " + e.getMessage() + " ; taille " + container.size());
        }

        System.out.println("Attendu : refus -> Un agent nommé A existe déjà ; taille 2");
        try {
            container.addAgent(new Agent("A"));
            System.out.println("Obtenu  : accepté (anormal)");
        } catch (IllegalArgumentException e) {
            System.out.println("Obtenu  : refus -> " + e.getMessage() + " ; taille " + container.size());
        }
    }

    static void t6() {
        System.out.println("=== T6 : Singleton ===");
        SecurityContext.authenticate("root", "1234");
        Container c1 = Container.getInstance();
        Container c2 = Container.getInstance();
        System.out.println("Attendu : c1 == c2 : true ; message d'instanciation affiché une seule fois");
        System.out.println("Obtenu  : c1 == c2 : " + (c1 == c2));

        c1.clear();
        c1.addAgent(new Agent("A"));
        System.out.println("Attendu : l'agent ajouté avec c1 est trouvé avec c2 : true");
        System.out.println("Obtenu  : " + c2.findAgent("A").isPresent());

        try {
            Set<Integer> identites = ConcurrentHashMap.newKeySet();
            ExecutorService pool = Executors.newFixedThreadPool(10);
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                futures.add(pool.submit(() -> identites.add(System.identityHashCode(Container.getInstance()))));
            }
            for (Future<?> f : futures) {
                f.get();
            }
            pool.shutdown();
            System.out.println("Attendu : 1 seule instance vue par 10 threads");
            System.out.println("Obtenu  : " + identites.size() + " instance(s)");

            // Zone critique : 10 threads ajoutent chacun 100 agents en même temps
            c1.clear();
            ExecutorService pool2 = Executors.newFixedThreadPool(10);
            List<Future<?>> taches = new ArrayList<>();
            for (int t = 0; t < 10; t++) {
                final int numero = t;
                taches.add(pool2.submit(() -> {
                    for (int i = 0; i < 100; i++) {
                        Container.getInstance().addAgent(new Agent("T" + numero + "-A" + i));
                    }
                }));
            }
            int exceptions = 0;
            for (Future<?> f : taches) {
                try {
                    f.get();
                } catch (ExecutionException e) {
                    exceptions++;
                }
            }
            pool2.shutdown();
            System.out.println("Attendu : taille = 1000 (10 threads x 100 agents)");
            System.out.println("Obtenu  : taille = " + c1.size() + (exceptions > 0 ? " (" + exceptions + " thread(s) en exception)" : ""));
        } catch (InterruptedException | ExecutionException e) {
            System.out.println("Obtenu  : erreur -> " + e);
        }
        System.out.println("Note    : new Container() ne compile plus en dehors de la classe (constructeur privé).");
    }

    static void t7() {
        System.out.println("=== T7 : Adapter ===");
        SecurityContext.authenticate("root", "1234");
        Container container = Container.getInstance();
        container.clear();
        container.setDisplay(null);
        Agent a = new Agent("A");
        a.addTransaction(tx("T1", 20, 1500, TransactionType.VENTE));
        a.addTransaction(tx("T2", 21, 400, TransactionType.ACHAT));
        Agent b = new Agent("B");
        b.addTransaction(tx("T3", 22, 7000, TransactionType.VENTE));
        container.addAgent(b);
        container.addAgent(a);

        System.out.println("Attendu : refus -> Aucun afficheur branché au conteneur");
        try {
            container.showState();
            System.out.println("Obtenu  : accepté (anormal)");
        } catch (IllegalStateException e) {
            System.out.println("Obtenu  : refus -> " + e.getMessage());
        }

        container.setDisplay(new HdmiScreen());
        System.out.println("Attendu : lignes préfixées [HDMI], agents triés A puis B");
        System.out.println("Obtenu  :");
        container.showState();

        container.setDisplay(new VgaAdapter(new VGA()));
        System.out.println("Attendu : les mêmes lignes préfixées [VGA] (Container inchangé)");
        System.out.println("Obtenu  :");
        container.showState();
    }

    static void t8() {
        System.out.println("=== T8 : Prototype ===");
        SecurityContext.authenticate("root", "1234");
        Agent a = new Agent("A"), b = new Agent("B"), c = new Agent("C");
        a.addTransaction(tx("T1", 20, 1500, TransactionType.VENTE));
        a.addTransaction(tx("T2", 21, 400, TransactionType.ACHAT));
        ScoringStrategy scoringA = new ScoringStrategy();
        a.setStrategy(scoringA);
        a.subscribeTo(b);
        c.subscribeTo(a);
        b.addTransaction(tx("V1", 22, 1000, TransactionType.VENTE));
        System.out.println("Attendu : score de A = 1000,00");
        System.out.println("Obtenu  : score de A = " + String.format(Locale.FRANCE, "%.2f", scoringA.getScore()));

        Agent a2 = a.cloneAs("A2");
        ScoringStrategy scoringA2 = (ScoringStrategy) a2.getStrategy();
        System.out.println("Attendu : A2 != A ; 2 transactions ; score 1000,00 ; 0 abonné");
        System.out.println("Obtenu  : A2 != A : " + (a2 != a) + " ; " + a2.getTransactions().size() + " transactions ; score "
                + String.format(Locale.FRANCE, "%.2f", scoringA2.getScore()) + " ; " + a2.getObserverCount() + " abonné");

        a2.addTransaction(tx("V2", 23, 5000, TransactionType.VENTE));
        System.out.println("Attendu : A garde 2 transactions ; C n'est pas notifié (aucune ligne ci-dessus)");
        System.out.println("Obtenu  : A a " + a.getTransactions().size() + " transactions ; A2 a " + a2.getTransactions().size());

        b.addTransaction(tx("V3", 24, 200, TransactionType.VENTE));
        System.out.println("Attendu : score de A = 1200,00 ; score de A2 = 1000,00");
        System.out.println("Obtenu  : score de A = " + String.format(Locale.FRANCE, "%.2f", scoringA.getScore())
                + " ; score de A2 = " + String.format(Locale.FRANCE, "%.2f", scoringA2.getScore()));
    }

    static void x1() {
        System.out.println("=== X1 : Director ===");
        SecurityContext.authenticate("root", "1234");
        Transaction v = TransactionDirector.vente("V1", LocalDate.of(2026, 11, 20), 1500);
        Transaction a = TransactionDirector.achat("A1", LocalDate.of(2026, 11, 21), 400);
        System.out.println("Attendu : V1 | 2026-11-20 | VENTE | 1500,00 ; A1 | 2026-11-21 | ACHAT | 400,00");
        System.out.println("Obtenu  : " + v + " ; " + a);
        System.out.println("Attendu : refus -> Montant invalide : 0.0 (il doit être strictement positif)");
        try {
            TransactionDirector.vente("V2", LocalDate.of(2026, 11, 22), 0);
            System.out.println("Obtenu  : accepté (anormal)");
        } catch (IllegalStateException e) {
            System.out.println("Obtenu  : refus -> " + e.getMessage());
        }
    }

    static void x2() {
        System.out.println("=== X2 : Factory ===");
        SecurityContext.authenticate("root", "1234");
        System.out.println("Attendu : DefaultStrategy, ScoringStrategy, HistoryStrategy");
        System.out.println("Obtenu  : " + StrategyFactory.create("default").getClass().getSimpleName() + ", "
                + StrategyFactory.create("SCORING").getClass().getSimpleName() + ", "
                + StrategyFactory.create("History").getClass().getSimpleName());

        Agent a = new Agent("A"), b = new Agent("B");
        b.setStrategy(StrategyFactory.create("SCORING"));
        b.subscribeTo(a);
        a.addTransaction(tx("V1", 20, 1000, TransactionType.VENTE));
        System.out.println("Attendu : B (stratégie créée par la factory) a un score de 1000,00");
        System.out.println("Obtenu  : " + String.format(Locale.FRANCE, "%.2f", ((ScoringStrategy) b.getStrategy()).getScore()));

        System.out.println("Attendu : refus -> Stratégie inconnue : XYZ");
        try {
            StrategyFactory.create("XYZ");
            System.out.println("Obtenu  : accepté (anormal)");
        } catch (IllegalArgumentException e) {
            System.out.println("Obtenu  : refus -> " + e.getMessage());
        }
    }

    static void t9() {
        System.out.println("=== T9 : @Log ===");
        SecurityContext.authenticate("root", "1234");
        Container container = Container.getInstance();
        container.clear();
        Agent a = new Agent("A");
        container.addAgent(a);
        System.out.println("Attendu : une ligne [LOG] ... exécutée en x,xxx ms par méthode annotée (findAgent, 3 x addTransaction, getMaxTransaction)");
        System.out.println("Obtenu  :");
        container.findAgent("A");
        a.addTransaction(tx("T1", 20, 1500, TransactionType.VENTE));
        a.addTransaction(tx("T2", 21, 400, TransactionType.ACHAT));
        a.addTransaction(tx("T3", 22, 7000, TransactionType.VENTE));
        System.out.println("          max = " + a.getMaxTransaction());

        System.out.println("Attendu : [LOG] Agent.getMaxTransaction() : exception IllegalStateException après x,xxx ms, puis le refus");
        System.out.println("Obtenu  :");
        try {
            new Agent("Z").getMaxTransaction();
        } catch (IllegalStateException e) {
            System.out.println("          refus -> " + e.getMessage());
        }
    }

    static void t10() {
        System.out.println("=== T10 : @Cachable ===");
        SecurityContext.authenticate("root", "1234");
        Agent a = new Agent("A");
        a.addTransaction(tx("T1", 20, 1500, TransactionType.VENTE));
        a.addTransaction(tx("T2", 21, 400, TransactionType.ACHAT));
        a.addTransaction(tx("T3", 22, 7000, TransactionType.VENTE));
        System.out.println("Attendu : 1er appel calculé -> T3");
        Transaction m1 = a.getMaxTransaction();
        System.out.println("Obtenu  : " + m1);

        System.out.println("Attendu : 2e appel trouvé dans le cache -> T3, même objet : true");
        Transaction m2 = a.getMaxTransaction();
        System.out.println("Obtenu  : " + m2 + ", même objet : " + (m1 == m2));

        System.out.println("Attendu : cache vidé pour Agent A ; 3e appel calculé -> T4 | 2026-11-23 | VENTE | 9000,00");
        a.addTransaction(tx("T4", 23, 9000, TransactionType.VENTE));
        System.out.println("Obtenu  : " + a.getMaxTransaction());

        Agent b = new Agent("B");
        b.addTransaction(tx("T5", 24, 300, TransactionType.ACHAT));
        System.out.println("Attendu : le 1er appel de B est calculé (B n'utilise pas le cache de A)");
        System.out.println("Obtenu  : " + b.getMaxTransaction());
    }

    static void t11() {
        System.out.println("=== T11 : Sécurité — accès autorisés ===");
        Container container = Container.getInstance();
        SecurityContext.authenticate("root", "1234");
        container.clear();
        System.out.println("Attendu : root (ADMIN, USER) : addAgent, addTransaction, findAgent, removeAgent passent");
        Agent a = new Agent("A");
        container.addAgent(a);
        a.addTransaction(tx("T1", 20, 1500, TransactionType.VENTE));
        boolean trouve = container.findAgent("A").isPresent();
        container.addAgent(new Agent("B"));
        container.removeAgent("B");
        System.out.println("Obtenu  : agent A ajouté, 1 transaction, trouvé = " + trouve + ", B ajouté puis supprimé, taille = " + container.size());

        SecurityContext.authenticate("user1", "1234");
        container.setDisplay(new HdmiScreen());
        System.out.println("Attendu : user1 (USER) : findAgent, addTransaction, showState passent");
        boolean trouve2 = container.findAgent("A").isPresent();
        a.addTransaction(tx("T2", 21, 400, TransactionType.ACHAT));
        System.out.println("Obtenu  : trouvé = " + trouve2 + ", A a " + a.getTransactions().size() + " transactions ; état :");
        container.showState();
    }

    static void t12() {
        System.out.println("=== T12 : Sécurité — accès refusés, état inchangé ===");
        Container container = Container.getInstance();
        SecurityContext.authenticate("root", "1234");
        container.clear();
        container.addAgent(new Agent("A"));

        System.out.println("Attendu : refus -> Authentification refusée : identifiants incorrects");
        try {
            SecurityContext.authenticate("root", "0000");
            System.out.println("Obtenu  : accepté (anormal)");
        } catch (SecurityException e) {
            System.out.println("Obtenu  : refus -> " + e.getMessage());
        }

        SecurityContext.logout();
        System.out.println("Attendu : refus -> Non authentifié : Container.addAgent() exige l'un des rôles [ADMIN] ; taille 1");
        try {
            container.addAgent(new Agent("B"));
            System.out.println("Obtenu  : accepté (anormal)");
        } catch (SecurityException e) {
            System.out.println("Obtenu  : refus -> " + e.getMessage() + " ; taille " + container.size());
        }

        SecurityContext.authenticate("user1", "1234");
        System.out.println("Attendu : refus 403 pour user1 sur removeAgent ; A toujours présent ; aucune ligne [LOG] pour cet appel");
        try {
            container.removeAgent("A");
            System.out.println("Obtenu  : accepté (anormal)");
        } catch (SecurityException e) {
            System.out.println("Obtenu  : refus -> " + e.getMessage());
        }
        System.out.println("          A toujours présent : " + container.findAgent("A").isPresent());
    }
}

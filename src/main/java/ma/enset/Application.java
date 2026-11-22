package ma.enset;

import ma.enset.container.Container;
import java.util.Locale;
import ma.enset.strategy.HistoryStrategy;
import ma.enset.strategy.ScoringStrategy;
import ma.enset.model.Agent;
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
        Container container = new Container();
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
}

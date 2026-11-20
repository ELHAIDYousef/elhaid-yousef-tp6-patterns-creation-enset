package ma.enset;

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
}

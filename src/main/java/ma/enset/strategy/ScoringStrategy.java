package ma.enset.strategy;

import ma.enset.model.TransactionType;
import ma.enset.observer.TransactionEvent;

import java.util.Locale;

/**
 *
 * @author Yousef ELHAID
 */
public class ScoringStrategy implements NotificationStrategy {

    private double score;

    @Override
    public void handle(String receiverName, TransactionEvent event) {
        double montant = event.transaction().getMontant();
        // VENTE : on ajoute le montant ; ACHAT : on le retranche
        boolean vente = event.transaction().getType() == TransactionType.VENTE;
        score += vente ? montant : -montant;
        System.out.println("[" + receiverName + "][Scoring] " + event.agentName() + " : "
                + event.transaction().getType() + " " + (vente ? "+" : "-")
                + String.format(Locale.FRANCE, "%.2f", montant)
                + " -> score = " + String.format(Locale.FRANCE, "%.2f", score));
    }

    public double getScore() {
        return score;
    }

    @Override
    public NotificationStrategy copy() {
        ScoringStrategy copie = new ScoringStrategy();
        copie.score = score;
        return copie;
    }
}

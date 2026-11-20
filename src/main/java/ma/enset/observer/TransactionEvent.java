package ma.enset.observer;

import ma.enset.model.Transaction;

/**
 *
 * @author Yousef ELHAID
 */
// Événement transmis aux abonnés : nom de l'agent + transaction ajoutée
public record TransactionEvent(String agentName, Transaction transaction) {
}

package ma.enset.strategy;

import ma.enset.observer.TransactionEvent;

/**
 *
 * @author Yousef ELHAID
 */
@FunctionalInterface
public interface NotificationStrategy {
    void handle(String receiverName, TransactionEvent event);

    // Prototype : une stratégie sans état peut être partagée
    default NotificationStrategy copy() {
        return this;
    }
}

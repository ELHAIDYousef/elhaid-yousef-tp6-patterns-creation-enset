package ma.enset.strategy;

import ma.enset.observer.TransactionEvent;

/**
 *
 * @author Yousef ELHAID
 */
public class DefaultStrategy implements NotificationStrategy {

    @Override
    public void handle(String receiverName, TransactionEvent event) {
        System.out.println("[" + receiverName + "] notification : " + event.agentName() + " a ajouté " + event.transaction());
    }
}

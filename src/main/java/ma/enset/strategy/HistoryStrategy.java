package ma.enset.strategy;

import ma.enset.observer.TransactionEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author Yousef ELHAID
 */
public class HistoryStrategy implements NotificationStrategy {

    private final List<TransactionEvent> history = new ArrayList<>();

    @Override
    public void handle(String receiverName, TransactionEvent event) {
        history.add(event);
        System.out.println("[" + receiverName + "][Historique] " + event.agentName() + " : "
                + event.transaction().getId() + " enregistrée (" + history.size() + " notification(s) en historique)");
    }

    public List<TransactionEvent> getHistory() {
        return Collections.unmodifiableList(history);
    }

    @Override
    public NotificationStrategy copy() {
        HistoryStrategy copie = new HistoryStrategy();
        copie.history.addAll(history);
        return copie;
    }
}

package ma.enset.observer;

/**
 *
 * @author Yousef ELHAID
 */
public interface Subject {
    void subscribe(Observer o);

    void unsubscribe(Observer o);

    void notifyObservers(TransactionEvent e);
}

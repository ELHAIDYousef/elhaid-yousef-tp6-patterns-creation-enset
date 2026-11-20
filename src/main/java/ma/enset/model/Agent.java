package ma.enset.model;

import ma.enset.observer.Observer;
import ma.enset.observer.Subject;
import ma.enset.observer.TransactionEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 *
 * @author Yousef ELHAID
 */
public class Agent implements Subject, Observer {

    private String name;
    private List<Transaction> transactions = new ArrayList<>();
    private List<Observer> observers = new ArrayList<>();

    public Agent(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'agent est obligatoire");
        }
        this.name = name;
    }

    public void addTransaction(Transaction t) {
        transactions.add(t);
        notifyObservers(new TransactionEvent(name, t));
    }

    @Override
    public void subscribe(Observer o) {
        if (o == this) {
            throw new IllegalArgumentException("Un agent ne peut pas s'abonner à lui-même");
        }
        if (!observers.contains(o)) {
            observers.add(o);
        }
    }

    @Override
    public void unsubscribe(Observer o) {
        observers.remove(o);
    }

    // On parcourt une copie : un abonné peut se désabonner pendant la notification
    @Override
    public void notifyObservers(TransactionEvent e) {
        for (Observer o : List.copyOf(observers)) {
            o.update(e);
        }
    }

    // L'agent « s'enregistre chez » un autre agent
    public void subscribeTo(Agent other) {
        other.subscribe(this);
    }

    public void unsubscribeFrom(Agent other) {
        other.unsubscribe(this);
    }

    @Override
    public void update(TransactionEvent e) {
        System.out.println("[" + name + "] notification : " + e.agentName() + " a ajouté " + e.transaction());
    }

    public int getObserverCount() {
        return observers.size();
    }

    // Transaction au plus grand montant
    public Transaction getMaxTransaction() {
        return transactions.stream()
                .max(Comparator.comparingDouble(Transaction::getMontant))
                .orElseThrow(() -> new IllegalStateException("Aucune transaction pour l'agent " + name));
    }

    public String details() {
        StringBuilder sb = new StringBuilder("Agent " + name + " (" + transactions.size() + " transaction(s))");
        for (Transaction t : transactions) {
            sb.append("\n  - ").append(t);
        }
        return sb.toString();
    }

    public void display() {
        System.out.println(details());
    }

    public String getName() {
        return name;
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    @Override
    public String toString() {
        return "Agent " + name;
    }
}

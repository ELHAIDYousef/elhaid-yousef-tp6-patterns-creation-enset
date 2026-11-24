package ma.enset.model;

import ma.enset.annotations.SecuredBy;
import ma.enset.annotations.Cachable;
import ma.enset.annotations.Log;
import ma.enset.observer.Observer;
import ma.enset.observer.Subject;
import ma.enset.observer.TransactionEvent;
import ma.enset.strategy.DefaultStrategy;
import ma.enset.strategy.NotificationStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 *
 * @author Yousef ELHAID
 */
public class Agent implements Subject, Observer, Cloneable {

    private String name;
    private List<Transaction> transactions = new ArrayList<>();
    private List<Observer> observers = new ArrayList<>();
    private NotificationStrategy strategy = new DefaultStrategy();

    public Agent(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'agent est obligatoire");
        }
        this.name = name;
    }

    @SecuredBy(roles = {"USER", "ADMIN"})
    @Log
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
        strategy.handle(name, e);
    }

    // Changement de stratégie à l'exécution
    public void setStrategy(NotificationStrategy s) {
        if (s == null) {
            throw new IllegalArgumentException("La stratégie est obligatoire");
        }
        this.strategy = s;
    }

    public NotificationStrategy getStrategy() {
        return strategy;
    }

    public int getObserverCount() {
        return observers.size();
    }

    // Transaction au plus grand montant
    @Log
    @Cachable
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

    // Prototype : copie profonde. La copie superficielle seule ferait partager
    // la même liste de transactions (et d'abonnés) aux deux agents.
    @Override
    public Agent clone() {
        try {
            Agent copie = (Agent) super.clone();
            copie.transactions = new ArrayList<>(transactions); // les transactions sont immuables : on peut les partager
            copie.observers = new ArrayList<>();                // la copie n'a pas d'abonnés
            copie.strategy = strategy.copy();                   // copie de la stratégie
            return copie;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    public Agent cloneAs(String newName) {
        Agent copie = clone();
        copie.name = newName;
        return copie;
    }
}

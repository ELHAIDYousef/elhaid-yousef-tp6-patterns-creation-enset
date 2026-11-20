package ma.enset.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 *
 * @author Yousef ELHAID
 */
public class Agent {

    private String name;
    private List<Transaction> transactions = new ArrayList<>();

    public Agent(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'agent est obligatoire");
        }
        this.name = name;
    }

    public void addTransaction(Transaction t) {
        transactions.add(t);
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

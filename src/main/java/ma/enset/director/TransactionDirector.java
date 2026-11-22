package ma.enset.director;

import ma.enset.model.Transaction;
import ma.enset.model.TransactionType;

import java.time.LocalDate;

/**
 *
 * @author Yousef ELHAID
 */
// Director : les recettes de construction courantes sont rassemblées ici
public class TransactionDirector {

    private TransactionDirector() {
    }

    public static Transaction vente(String id, LocalDate date, double montant) {
        return Transaction.builder().id(id).date(date).montant(montant).type(TransactionType.VENTE).build();
    }

    public static Transaction achat(String id, LocalDate date, double montant) {
        return Transaction.builder().id(id).date(date).montant(montant).type(TransactionType.ACHAT).build();
    }
}

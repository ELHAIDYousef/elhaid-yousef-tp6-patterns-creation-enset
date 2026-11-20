package ma.enset.model;

import java.time.LocalDate;
import java.util.Locale;

/**
 *
 * @author Yousef ELHAID
 */
public class Transaction {

    // Champs final : une transaction ne change plus après sa création
    private final String id;
    private final LocalDate date;
    private final double montant;
    private final TransactionType type;

    // Constructeur privé : on passe obligatoirement par le builder
    private Transaction(TransactionBuilder builder) {
        this.id = builder.id;
        this.date = builder.date;
        this.montant = builder.montant;
        this.type = builder.type;
    }

    public static TransactionBuilder builder() {
        return new TransactionBuilder();
    }

    public String getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getMontant() {
        return montant;
    }

    public TransactionType getType() {
        return type;
    }

    @Override
    public String toString() {
        return id + " | " + date + " | " + type + " | " + String.format(Locale.FRANCE, "%.2f", montant);
    }

    /**
     *
     * @author Yousef ELHAID
     */
    public static class TransactionBuilder {
        private String id;
        private LocalDate date;
        private double montant;
        private TransactionType type;

        public TransactionBuilder id(String id) {
            this.id = id;
            return this;
        }

        public TransactionBuilder date(LocalDate date) {
            this.date = date;
            return this;
        }

        public TransactionBuilder montant(double montant) {
            this.montant = montant;
            return this;
        }

        public TransactionBuilder type(TransactionType type) {
            this.type = type;
            return this;
        }

        public Transaction build() {
            if (id == null || id.isEmpty()) {
                throw new IllegalStateException("Transaction incomplète : id obligatoire");
            }
            if (date == null) {
                throw new IllegalStateException("Transaction incomplète : date obligatoire");
            }
            if (type == null) {
                throw new IllegalStateException("Transaction incomplète : type obligatoire");
            }
            if (montant <= 0) {
                throw new IllegalStateException("Montant invalide : " + montant + " (il doit être strictement positif)");
            }
            return new Transaction(this);
        }
    }
}

package ma.enset.factory;

import ma.enset.strategy.DefaultStrategy;
import ma.enset.strategy.HistoryStrategy;
import ma.enset.strategy.NotificationStrategy;
import ma.enset.strategy.ScoringStrategy;

/**
 *
 * @author Yousef ELHAID
 */
// Factory : crée une stratégie à partir d'un texte (fichier, menu...)
public class StrategyFactory {

    private StrategyFactory() {
    }

    public static NotificationStrategy create(String nom) {
        if (nom == null) {
            throw new IllegalArgumentException("Stratégie inconnue : null");
        }
        return switch (nom.toUpperCase()) {
            case "DEFAULT" -> new DefaultStrategy();
            case "SCORING" -> new ScoringStrategy();
            case "HISTORY" -> new HistoryStrategy();
            default -> throw new IllegalArgumentException("Stratégie inconnue : " + nom);
        };
    }
}

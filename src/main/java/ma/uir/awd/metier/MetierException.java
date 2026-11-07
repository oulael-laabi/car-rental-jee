package ma.uir.awd.metier;

/**
 * Violation d'une règle métier (conflit de réservation, doublon, suppression interdite...).
 * Le message est destiné à l'utilisateur : les actions l'affichent avec addActionError().
 */
public class MetierException extends RuntimeException {

    public MetierException(String message) {
        super(message);
    }
}

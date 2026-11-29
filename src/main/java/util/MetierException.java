package util;

/**
 * Erreur métier (règle de gestion non respectée, donnée invalide, erreur technique encapsulée).
 * Le message doit être lisible par l'utilisateur : il est affiché tel quel dans l'interface.
 * Exception volontairement "checked" : le compilateur oblige les appelants à la traiter.
 */
public class MetierException extends Exception {

    private static final long serialVersionUID = 1L;

    public MetierException(String message) {
        super(message);
    }

    public MetierException(String message, Throwable cause) {
        super(message, cause);
    }
}

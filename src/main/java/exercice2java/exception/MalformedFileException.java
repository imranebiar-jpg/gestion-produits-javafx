package exercice2java.exception;

/**
 * Exception non contrôlée levée lorsqu'un fichier JSON est invalide ou mal formé.
 */
public class MalformedFileException extends RuntimeException {

    public MalformedFileException(String message) {
        super(message);
    }

    public MalformedFileException(String message, Throwable cause) {
        super(message, cause);
    }
}

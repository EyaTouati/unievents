package tn.univ.unievents.exception;

/** Action non autorisée pour cet utilisateur : traduite en 403 Forbidden. */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}

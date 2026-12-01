package tn.univ.unievents.exception;

/** Identifiants incorrects : traduite en 401 Unauthorized. */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}

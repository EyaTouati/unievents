package tn.univ.unievents.exception;

/** Règle métier non respectée : traduite en 409 Conflict. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}

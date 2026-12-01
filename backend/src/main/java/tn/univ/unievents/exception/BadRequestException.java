package tn.univ.unievents.exception;

/** Donnée reçue incohérente : traduite en 400 Bad Request. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}

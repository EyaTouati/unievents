package tn.univ.unievents.exception;

/** Ressource introuvable : traduite en 404 Not Found. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

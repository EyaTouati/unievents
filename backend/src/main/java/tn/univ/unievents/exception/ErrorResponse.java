package tn.univ.unievents.exception;

import java.time.LocalDateTime;

/** Format unique des erreurs renvoyées au frontend. */
public record ErrorResponse(int status, String message, LocalDateTime timestamp) {
}

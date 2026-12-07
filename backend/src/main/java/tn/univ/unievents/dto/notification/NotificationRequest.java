package tn.univ.unievents.dto.notification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Message envoyé à un utilisateur par un organisateur ou un administrateur. */
public record NotificationRequest(
        @NotNull Long recipientId,
        Long eventId,
        @NotBlank @Size(max = 500) String message) {
}

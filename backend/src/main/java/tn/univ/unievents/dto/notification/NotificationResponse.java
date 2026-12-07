package tn.univ.unievents.dto.notification;

import tn.univ.unievents.model.Notification;
import tn.univ.unievents.model.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(Long id, String message, NotificationType type, boolean read,
                                   LocalDateTime createdAt, Long eventId) {

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getMessage(), n.getType(), n.isRead(),
                n.getCreatedAt(), n.getEvent() == null ? null : n.getEvent().getId());
    }
}

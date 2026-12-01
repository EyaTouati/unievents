package tn.univ.unievents.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.univ.unievents.entity.Event;
import tn.univ.unievents.entity.Notification;
import tn.univ.unievents.entity.User;
import tn.univ.unievents.enums.NotificationType;
import tn.univ.unievents.exception.ForbiddenException;
import tn.univ.unievents.exception.ResourceNotFoundException;
import tn.univ.unievents.repository.NotificationRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Notifications internes. Classe commune : les services des événements
 * et des inscriptions l'appellent pour prévenir les utilisateurs.
 */
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification notify(User user, Event event, NotificationType type, String message) {
        Notification n = new Notification();
        n.setUser(user);
        n.setEvent(event);
        n.setType(type);
        n.setMessage(message);
        n.setRead(false);
        n.setCreatedAt(LocalDateTime.now());
        return notificationRepository.save(n);
    }

    public List<Notification> listForUser(Long userId, boolean unreadOnly) {
        return unreadOnly
                ? notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId)
                : notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public long countUnread(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public Notification markAsRead(Long notificationId, Long userId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification introuvable"));
        if (!n.getUser().getId().equals(userId)) {
            throw new ForbiddenException("Cette notification ne vous appartient pas");
        }
        n.setRead(true);
        return notificationRepository.save(n);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> unread = notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }
}

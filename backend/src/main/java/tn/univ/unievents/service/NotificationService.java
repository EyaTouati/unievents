package tn.univ.unievents.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.univ.unievents.dto.notification.NotificationRequest;
import tn.univ.unievents.exception.BusinessException;
import tn.univ.unievents.exception.ResourceNotFoundException;
import tn.univ.unievents.model.Event;
import tn.univ.unievents.model.Notification;
import tn.univ.unievents.model.NotificationType;
import tn.univ.unievents.model.Role;
import tn.univ.unievents.model.User;
import tn.univ.unievents.repository.EventRepository;
import tn.univ.unievents.repository.NotificationRepository;
import tn.univ.unievents.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Notifications internes. Les services des événements et des inscriptions l'appellent
 * pour prévenir les utilisateurs ; un organisateur ou un admin peut aussi envoyer un message.
 */
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final CurrentUserService currentUserService;

    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository,
                               EventRepository eventRepository, CurrentUserService currentUserService) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.currentUserService = currentUserService;
    }

    /** Utilisé par les autres services pour prévenir un utilisateur. */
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
        currentUserService.get(userId);
        return unreadOnly
                ? notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId)
                : notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public long countUnread(Long userId) {
        currentUserService.get(userId);
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    public Notification getById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification introuvable"));
    }

    /** Un organisateur ou un admin envoie un message à un utilisateur (règle N1). */
    @Transactional
    public Notification send(Long senderId, NotificationRequest req) {
        currentUserService.requireRole(senderId, Role.ORGANIZER, Role.ADMIN);                    // N1
        User recipient = userRepository.findById(req.recipientId())
                .orElseThrow(() -> new ResourceNotFoundException("Destinataire introuvable"));
        Event event = null;
        if (req.eventId() != null) {
            event = eventRepository.findById(req.eventId())
                    .orElseThrow(() -> new ResourceNotFoundException("Événement introuvable"));
        }
        return notify(recipient, event, NotificationType.MESSAGE, req.message().trim());
    }

    /** Règle N2 : on ne marque comme lue que ses propres notifications. */
    @Transactional
    public Notification markAsRead(Long notificationId, Long userId) {
        Notification n = getById(notificationId);
        if (!n.getUser().getId().equals(userId)) {
            throw new BusinessException("Cette notification ne vous appartient pas");               // N2
        }
        n.setRead(true);
        return notificationRepository.save(n);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        currentUserService.get(userId);
        List<Notification> unread = notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }

    /** Règle N2 : on ne supprime que ses propres notifications (l'admin peut tout supprimer). */
    @Transactional
    public void delete(Long notificationId, Long userId) {
        Notification n = getById(notificationId);
        User user = currentUserService.get(userId);
        if (!n.getUser().getId().equals(userId) && user.getRole() != Role.ADMIN) {
            throw new BusinessException("Cette notification ne vous appartient pas");               // N2
        }
        notificationRepository.delete(n);
    }
}

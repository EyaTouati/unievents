package tn.univ.unievents.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.univ.unievents.entity.Notification;
import tn.univ.unievents.enums.NotificationType;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Notification> findByUserIdAndReadFalseOrderByCreatedAtDesc(Long userId);

    long countByUserIdAndReadFalse(Long userId);

    boolean existsByUserIdAndEventIdAndType(Long userId, Long eventId, NotificationType type);
}

package tn.univ.unievents.scheduler;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;
import tn.univ.unievents.entity.Event;
import tn.univ.unievents.entity.Registration;
import tn.univ.unievents.enums.EventStatus;
import tn.univ.unievents.enums.NotificationType;
import tn.univ.unievents.enums.RegistrationStatus;
import tn.univ.unievents.repository.EventRepository;
import tn.univ.unievents.repository.NotificationRepository;
import tn.univ.unievents.repository.RegistrationRepository;
import tn.univ.unievents.service.NotificationService;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Tâches automatiques :
 *  - rappel aux inscrits confirmés la veille d'un événement ;
 *  - passage au statut COMPLETED des événements terminés.
 */
@Configuration
@EnableScheduling
public class EventScheduler {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;

    public EventScheduler(EventRepository eventRepository, RegistrationRepository registrationRepository,
                          NotificationRepository notificationRepository, NotificationService notificationService) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.notificationRepository = notificationRepository;
        this.notificationService = notificationService;
    }

    /** Toutes les heures : rappel pour les événements qui commencent dans les 24 h. */
    @Scheduled(fixedRate = 3_600_000, initialDelay = 10_000)
    @Transactional
    public void sendReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Event> soon = eventRepository.findByStatusAndStartDateBetween(EventStatus.PUBLISHED, now, now.plusHours(24));
        for (Event e : soon) {
            List<Registration> regs = registrationRepository
                    .findByEventIdAndStatusIn(e.getId(), List.of(RegistrationStatus.CONFIRMED));
            for (Registration r : regs) {
                boolean alreadySent = notificationRepository
                        .existsByUserIdAndEventIdAndType(r.getStudent().getId(), e.getId(), NotificationType.EVENT_REMINDER);
                if (!alreadySent) {
                    notificationService.notify(r.getStudent(), e, NotificationType.EVENT_REMINDER,
                            "Rappel : « " + e.getTitle() + " » commence bientôt (" + e.getLocation() + ").");
                }
            }
        }
    }

    /** Toutes les heures : les événements publiés dont la date de fin est passée deviennent COMPLETED. */
    @Scheduled(fixedRate = 3_600_000, initialDelay = 15_000)
    @Transactional
    public void completeFinishedEvents() {
        List<Event> finished = eventRepository.findByStatusAndEndDateBefore(EventStatus.PUBLISHED, LocalDateTime.now());
        finished.forEach(e -> e.setStatus(EventStatus.COMPLETED));
        eventRepository.saveAll(finished);
    }
}

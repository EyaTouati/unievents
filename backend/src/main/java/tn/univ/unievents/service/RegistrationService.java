package tn.univ.unievents.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.univ.unievents.model.Event;
import tn.univ.unievents.model.Registration;
import tn.univ.unievents.model.User;
import tn.univ.unievents.model.EventStatus;
import tn.univ.unievents.model.NotificationType;
import tn.univ.unievents.model.RegistrationStatus;
import tn.univ.unievents.model.Role;
import tn.univ.unievents.exception.BusinessException;
import tn.univ.unievents.exception.ResourceNotFoundException;
import tn.univ.unievents.repository.EventRepository;
import tn.univ.unievents.repository.RegistrationRepository;

import java.time.LocalDateTime;
import java.util.List;

import static tn.univ.unievents.model.RegistrationStatus.*;

/**
 * Cœur métier du projet : même logique que la méthode emprunter() du TP 6.
 */
@Service
public class RegistrationService {

    private static final List<RegistrationStatus> ACTIVE = List.of(PENDING, CONFIRMED);

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final CurrentUserService currentUserService;
    private final NotificationService notificationService;

    public RegistrationService(RegistrationRepository registrationRepository, EventRepository eventRepository,
                               CurrentUserService currentUserService, NotificationService notificationService) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.currentUserService = currentUserService;
        this.notificationService = notificationService;
    }

    /** Un étudiant s'inscrit à un événement (règles I1 à I5). */
    @Transactional
    public Registration register(Long eventId, Long studentId) {
        User student = currentUserService.requireRole(studentId, Role.STUDENT);
        Event event = findEvent(eventId);

        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new BusinessException("Cet événement n'est pas ouvert aux inscriptions");     // I1
        }
        if (LocalDateTime.now().isAfter(event.getRegistrationDeadline())) {
            throw new BusinessException("La date limite d'inscription est dépassée");          // I2
        }
        Registration existing = registrationRepository.findByEventIdAndStudentId(eventId, studentId).orElse(null);
        if (existing != null && ACTIVE.contains(existing.getStatus())) {
            throw new BusinessException("Vous êtes déjà inscrit à cet événement");             // I3
        }
        if (existing != null && existing.getStatus() == REJECTED) {
            throw new BusinessException("Votre demande pour cet événement a été refusée");
        }
        long taken = registrationRepository.countByEventIdAndStatusIn(eventId, ACTIVE);
        if (taken >= event.getCapacity()) {
            throw new BusinessException("L'événement est complet");                            // I4
        }

        // Une inscription annulée est réactivée (contrainte unique étudiant + événement)
        Registration r = existing != null ? existing : new Registration();
        r.setStudent(student);
        r.setEvent(event);
        r.setRegisteredAt(LocalDateTime.now());
        r.setDecidedAt(null);
        r.setStatus(event.isRequiresApproval() ? PENDING : CONFIRMED);                       // I5
        Registration saved = registrationRepository.save(r);

        if (saved.getStatus() == CONFIRMED) {
            notificationService.notify(student, event, NotificationType.REGISTRATION_CONFIRMED,
                    "Votre inscription à « " + event.getTitle() + " » est confirmée.");
        } else {
            notificationService.notify(student, event, NotificationType.REGISTRATION_PENDING,
                    "Votre demande pour « " + event.getTitle() + " » est en attente de validation.");
        }
        return saved;
    }

    /** L'étudiant annule son inscription (règle I7). */
    @Transactional
    public Registration cancel(Long registrationId, Long studentId) {
        Registration r = findRegistration(registrationId);
        if (!r.getStudent().getId().equals(studentId)) {
            throw new BusinessException("Cette inscription ne vous appartient pas");
        }
        if (!ACTIVE.contains(r.getStatus())) {
            throw new BusinessException("Cette inscription n'est pas active");
        }
        if (LocalDateTime.now().isAfter(r.getEvent().getStartDate())) {
            throw new BusinessException("L'événement a déjà commencé : annulation impossible");  // I7
        }
        r.setStatus(CANCELLED);
        return registrationRepository.save(r);
    }

    /** L'organisateur accepte une demande en attente (règle I6). */
    @Transactional
    public Registration approve(Long registrationId, Long organizerId) {
        Registration r = findPendingForOrganizer(registrationId, organizerId);
        r.setStatus(CONFIRMED);
        r.setDecidedAt(LocalDateTime.now());
        notificationService.notify(r.getStudent(), r.getEvent(), NotificationType.REGISTRATION_CONFIRMED,
                "Votre demande pour « " + r.getEvent().getTitle() + " » a été acceptée.");
        return registrationRepository.save(r);
    }

    /** L'organisateur refuse une demande en attente (règle I6). */
    @Transactional
    public Registration reject(Long registrationId, Long organizerId) {
        Registration r = findPendingForOrganizer(registrationId, organizerId);
        r.setStatus(REJECTED);
        r.setDecidedAt(LocalDateTime.now());
        notificationService.notify(r.getStudent(), r.getEvent(), NotificationType.REGISTRATION_REJECTED,
                "Votre demande pour « " + r.getEvent().getTitle() + " » a été refusée.");
        return registrationRepository.save(r);
    }

    /** Inscrits d'un événement, filtrés par statut si demandé (organisateur ou admin). */
    public List<Registration> listForEvent(Long eventId, Long organizerId, RegistrationStatus status) {
        Event event = findEvent(eventId);
        checkCanManage(organizerId, event);
        return status == null
                ? registrationRepository.findByEventIdOrderByRegisteredAtAsc(eventId)
                : registrationRepository.findByEventIdAndStatusOrderByRegisteredAtAsc(eventId, status);
    }

    public List<Registration> mine(Long studentId) {
        currentUserService.get(studentId);
        return registrationRepository.findByStudentIdOrderByRegisteredAtDesc(studentId);
    }

    /** Historique = inscriptions confirmées à des événements terminés. */
    public List<Registration> history(Long studentId) {
        currentUserService.get(studentId);
        return registrationRepository.findByStudentIdAndEventStatusAndStatus(studentId, EventStatus.COMPLETED, CONFIRMED);
    }

    /** Toutes les inscriptions, filtrées par statut si demandé (administrateur). */
    public List<Registration> listAll(Long adminId, RegistrationStatus status) {
        currentUserService.requireRole(adminId, Role.ADMIN);
        return status == null
                ? registrationRepository.findAllByOrderByRegisteredAtDesc()
                : registrationRepository.findByStatusOrderByRegisteredAtDesc(status);
    }

    public Registration getById(Long id) {
        return findRegistration(id);
    }

    /** Suppression par l'administrateur (règle I8) : seulement une inscription annulée ou refusée. */
    @Transactional
    public void delete(Long id, Long adminId) {
        currentUserService.requireRole(adminId, Role.ADMIN);
        Registration r = findRegistration(id);
        if (ACTIVE.contains(r.getStatus())) {
            throw new BusinessException("Une inscription en cours ne peut pas être supprimée : annulez-la d'abord"); // I8
        }
        registrationRepository.delete(r);
    }

    // ===== Méthodes utilitaires =====

    private Registration findPendingForOrganizer(Long registrationId, Long organizerId) {
        Registration r = findRegistration(registrationId);
        checkCanManage(organizerId, r.getEvent());
        if (r.getStatus() != PENDING) {
            throw new BusinessException("Seule une demande en attente peut être traitée");     // I6
        }
        return r;
    }

    private void checkCanManage(Long userId, Event event) {
        User user = currentUserService.get(userId);
        boolean owner = event.getOrganizer().getId().equals(user.getId());
        if (!owner && user.getRole() != Role.ADMIN) {
            throw new BusinessException("Vous n'êtes pas l'organisateur de cet événement");
        }
    }

    private Event findEvent(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Événement introuvable"));
    }

    private Registration findRegistration(Long id) {
        return registrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inscription introuvable"));
    }
}

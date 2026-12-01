package tn.univ.unievents.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.univ.unievents.dto.event.EventRequest;
import tn.univ.unievents.entity.Event;
import tn.univ.unievents.entity.Registration;
import tn.univ.unievents.entity.User;
import tn.univ.unievents.enums.EventStatus;
import tn.univ.unievents.enums.EventType;
import tn.univ.unievents.enums.NotificationType;
import tn.univ.unievents.enums.RegistrationStatus;
import tn.univ.unievents.enums.Role;
import tn.univ.unievents.exception.BadRequestException;
import tn.univ.unievents.exception.BusinessException;
import tn.univ.unievents.exception.ForbiddenException;
import tn.univ.unievents.exception.ResourceNotFoundException;
import tn.univ.unievents.repository.EventRepository;
import tn.univ.unievents.repository.RegistrationRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class EventService {

    /** Statuts qui occupent une place : en attente + confirmée. */
    public static final List<RegistrationStatus> ACTIVE = List.of(RegistrationStatus.PENDING, RegistrationStatus.CONFIRMED);

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final CategoryService categoryService;
    private final CurrentUserService currentUserService;
    private final NotificationService notificationService;

    public EventService(EventRepository eventRepository, RegistrationRepository registrationRepository,
                        CategoryService categoryService, CurrentUserService currentUserService,
                        NotificationService notificationService) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.categoryService = categoryService;
        this.currentUserService = currentUserService;
        this.notificationService = notificationService;
    }

    // ===== Consultation =====

    /** Places prises (utilisé pour calculer les places restantes). */
    public long takenPlaces(Long eventId) {
        return registrationRepository.countByEventIdAndStatusIn(eventId, ACTIVE);
    }

    /** Événements publiés, avec recherche, filtres et tri (module 3). */
    public List<Event> search(String title, Long categoryId, EventType type,
                              LocalDate from, LocalDate to, boolean newestFirst) {
        Comparator<Event> byDate = Comparator.comparing(Event::getStartDate);
        return eventRepository.findByStatusOrderByStartDateAsc(EventStatus.PUBLISHED).stream()
                .filter(e -> title == null || title.isBlank()
                        || e.getTitle().toLowerCase().contains(title.trim().toLowerCase()))
                .filter(e -> categoryId == null || e.getCategory().getId().equals(categoryId))
                .filter(e -> type == null || e.getType() == type)
                .filter(e -> from == null || !e.getStartDate().toLocalDate().isBefore(from))
                .filter(e -> to == null || !e.getStartDate().toLocalDate().isAfter(to))
                .sorted(newestFirst ? byDate.reversed() : byDate)
                .toList();
    }

    /** Détail : un brouillon n'est visible que par son organisateur ou un admin. */
    public Event getVisible(Long id, Long userId) {
        Event e = findById(id);
        if (e.getStatus() == EventStatus.DRAFT) {
            if (userId == null) {
                throw new ResourceNotFoundException("Événement introuvable");
            }
            User user = currentUserService.get(userId);
            if (!canManage(user, e)) {
                throw new ResourceNotFoundException("Événement introuvable");
            }
        }
        return e;
    }

    public List<Event> mine(Long organizerId) {
        currentUserService.requireRole(organizerId, Role.ORGANIZER, Role.ADMIN);
        return eventRepository.findByOrganizerIdOrderByStartDateDesc(organizerId);
    }

    public List<Event> all(Long adminId) {
        currentUserService.requireRole(adminId, Role.ADMIN);
        return eventRepository.findAllByOrderByStartDateDesc();
    }

    // ===== Gestion par l'organisateur =====

    @Transactional
    public Event create(Long organizerId, EventRequest req) {
        User organizer = currentUserService.requireRole(organizerId, Role.ORGANIZER, Role.ADMIN);
        checkDates(req);                                                             // E1
        Event e = new Event();
        apply(e, req);
        e.setOrganizer(organizer);
        e.setStatus(EventStatus.DRAFT);
        e.setCreatedAt(LocalDateTime.now());
        return eventRepository.save(e);
    }

    @Transactional
    public Event update(Long userId, Long id, EventRequest req) {
        Event e = findById(id);
        checkCanManage(userId, e);                                                   // E2
        checkModifiable(e);                                                          // E3
        checkDates(req);                                                             // E1
        long taken = takenPlaces(id);
        if (req.capacity() < taken) {
            throw new BusinessException("La capacité ne peut pas être inférieure aux "
                    + taken + " inscrits actuels");                                   // E4
        }
        boolean dateChanged = !e.getStartDate().equals(req.startDate()) || !e.getLocation().equals(req.location());
        apply(e, req);
        Event saved = eventRepository.save(e);
        if (dateChanged && e.getStatus() == EventStatus.PUBLISHED) {                  // E5
            notifyParticipants(e, NotificationType.EVENT_UPDATED,
                    "La date ou le lieu de « " + e.getTitle() + " » a changé. Consultez le détail.");
        }
        return saved;
    }

    @Transactional
    public Event publish(Long userId, Long id) {
        Event e = findById(id);
        checkCanManage(userId, e);                                                   // E2
        if (e.getStatus() != EventStatus.DRAFT) {
            throw new BusinessException("Seul un brouillon peut être publié");
        }
        if (e.getStartDate().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Impossible de publier un événement déjà commencé");
        }
        e.setStatus(EventStatus.PUBLISHED);
        return eventRepository.save(e);
    }

    @Transactional
    public Event cancel(Long userId, Long id) {
        Event e = findById(id);
        checkCanManage(userId, e);                                                   // E2
        checkModifiable(e);                                                          // E3
        e.setStatus(EventStatus.CANCELLED);
        Event saved = eventRepository.save(e);
        notifyParticipants(e, NotificationType.EVENT_CANCELLED,
                "L'événement « " + e.getTitle() + " » a été annulé.");                 // E5
        return saved;
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Event e = findById(id);
        checkCanManage(userId, e);                                                   // E2
        if (registrationRepository.existsByEventId(id)) {
            throw new BusinessException("Cet événement a des inscriptions : annulez-le au lieu de le supprimer");
        }
        eventRepository.delete(e);
    }

    // ===== Méthodes utilitaires =====

    public Event findById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Événement introuvable"));
    }

    /** L'organisateur de l'événement ou un admin. */
    public boolean canManage(User user, Event e) {
        return user.getRole() == Role.ADMIN || e.getOrganizer().getId().equals(user.getId());
    }

    public void checkCanManage(Long userId, Event e) {
        User user = currentUserService.get(userId);
        if (!canManage(user, e)) {
            throw new ForbiddenException("Vous n'êtes pas l'organisateur de cet événement");
        }
    }

    private void checkModifiable(Event e) {
        if (e.getStatus() == EventStatus.CANCELLED || e.getStatus() == EventStatus.COMPLETED) {
            throw new BusinessException("Un événement annulé ou terminé ne peut plus être modifié");
        }
    }

    private void checkDates(EventRequest req) {
        if (!req.endDate().isAfter(req.startDate())) {
            throw new BadRequestException("La date de fin doit être après la date de début");
        }
        if (req.registrationDeadline().isAfter(req.startDate())) {
            throw new BadRequestException("La date limite d'inscription doit être avant le début");
        }
    }

    private void apply(Event e, EventRequest req) {
        e.setTitle(req.title().trim());
        e.setDescription(req.description());
        e.setImageUrl(req.imageUrl());
        e.setStartDate(req.startDate());
        e.setEndDate(req.endDate());
        e.setRegistrationDeadline(req.registrationDeadline());
        e.setLocation(req.location().trim());
        e.setType(req.type());
        e.setCapacity(req.capacity());
        e.setRequiresApproval(req.requiresApproval());
        e.setCategory(categoryService.findById(req.categoryId()));
    }

    private void notifyParticipants(Event e, NotificationType type, String message) {
        List<Registration> regs = registrationRepository.findByEventIdAndStatusIn(e.getId(), ACTIVE);
        regs.forEach(r -> notificationService.notify(r.getStudent(), e, type, message));
    }
}

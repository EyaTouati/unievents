package tn.univ.unievents.service;

import org.springframework.stereotype.Service;
import tn.univ.unievents.dto.registration.RegistrationResponse;
import tn.univ.unievents.dto.stats.*;
import tn.univ.unievents.entity.Event;
import tn.univ.unievents.entity.Registration;
import tn.univ.unievents.enums.EventStatus;
import tn.univ.unievents.enums.RegistrationStatus;
import tn.univ.unievents.enums.Role;
import tn.univ.unievents.repository.CategoryRepository;
import tn.univ.unievents.repository.EventRepository;
import tn.univ.unievents.repository.RegistrationRepository;
import tn.univ.unievents.repository.UserRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static tn.univ.unievents.enums.RegistrationStatus.*;

@Service
public class StatsService {

    private static final List<RegistrationStatus> ACTIVE = List.of(PENDING, CONFIRMED);

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final CategoryRepository categoryRepository;
    private final RegistrationRepository registrationRepository;
    private final CurrentUserService currentUserService;

    public StatsService(UserRepository userRepository, EventRepository eventRepository,
                        CategoryRepository categoryRepository, RegistrationRepository registrationRepository,
                        CurrentUserService currentUserService) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.categoryRepository = categoryRepository;
        this.registrationRepository = registrationRepository;
        this.currentUserService = currentUserService;
    }

    public AdminStats admin(Long adminId) {
        currentUserService.requireRole(adminId, Role.ADMIN);
        List<CountByLabel> byCategory = categoryRepository.findAllByOrderByNameAsc().stream()
                .map(c -> new CountByLabel(c.getName(), eventRepository.countByCategoryId(c.getId())))
                .toList();
        return new AdminStats(
                userRepository.count(),
                userRepository.countByRole(Role.STUDENT),
                userRepository.countByRole(Role.ORGANIZER),
                eventRepository.count(),
                eventRepository.countByStatus(EventStatus.PUBLISHED),
                registrationRepository.countByStatusIn(ACTIVE),
                byCategory);
    }

    public OrganizerStats organizer(Long organizerId) {
        currentUserService.requireRole(organizerId, Role.ORGANIZER, Role.ADMIN);
        List<Event> events = eventRepository.findByOrganizerIdOrderByStartDateDesc(organizerId);

        List<EventStats> perEvent = events.stream().map(e -> {
            long confirmed = registrationRepository.countByEventIdAndStatusIn(e.getId(), List.of(CONFIRMED));
            long pending = registrationRepository.countByEventIdAndStatusIn(e.getId(), List.of(PENDING));
            return new EventStats(e.getId(), e.getTitle(), e.getStatus(), e.getStartDate(), e.getCapacity(),
                    confirmed, pending, Math.max(0, e.getCapacity() - confirmed - pending));
        }).toList();

        // Évolution : nombre d'inscriptions par jour sur les 30 derniers jours
        LocalDate since = LocalDate.now().minusDays(30);
        Map<LocalDate, Long> perDay = new TreeMap<>();
        for (Event e : events) {
            for (Registration r : registrationRepository.findByEventIdOrderByRegisteredAtAsc(e.getId())) {
                LocalDate day = r.getRegisteredAt().toLocalDate();
                if (!day.isBefore(since)) {
                    perDay.merge(day, 1L, Long::sum);
                }
            }
        }
        List<CountByLabel> byDay = perDay.entrySet().stream()
                .map(en -> new CountByLabel(en.getKey().toString(), en.getValue()))
                .toList();

        return new OrganizerStats(events.size(),
                registrationRepository.countByEventOrganizerIdAndStatusIn(organizerId, ACTIVE),
                perEvent, byDay);
    }

    public StudentStats student(Long studentId) {
        currentUserService.get(studentId);
        LocalDateTime now = LocalDateTime.now();
        List<RegistrationResponse> upcoming = registrationRepository.findByStudentIdOrderByRegisteredAtDesc(studentId)
                .stream()
                .filter(r -> ACTIVE.contains(r.getStatus()))
                .filter(r -> r.getEvent().getStatus() == EventStatus.PUBLISHED)
                .filter(r -> r.getEvent().getStartDate().isAfter(now))
                .sorted((a, b) -> a.getEvent().getStartDate().compareTo(b.getEvent().getStartDate()))
                .map(RegistrationResponse::from)
                .toList();
        long participations = registrationRepository
                .findByStudentIdAndEventStatusAndStatus(studentId, EventStatus.COMPLETED, CONFIRMED).size();
        return new StudentStats(registrationRepository.countByStudentIdAndStatusIn(studentId, ACTIVE),
                participations, upcoming);
    }
}

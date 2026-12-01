package tn.univ.unievents.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.univ.unievents.entity.Event;
import tn.univ.unievents.enums.EventStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByStatusOrderByStartDateAsc(EventStatus status);

    List<Event> findByOrganizerIdOrderByStartDateDesc(Long organizerId);

    List<Event> findAllByOrderByStartDateDesc();

    boolean existsByCategoryId(Long categoryId);

    long countByStatus(EventStatus status);

    long countByOrganizerId(Long organizerId);

    long countByCategoryId(Long categoryId);

    // Pour le scheduler : événements publiés qui commencent entre deux dates
    List<Event> findByStatusAndStartDateBetween(EventStatus status, LocalDateTime from, LocalDateTime to);

    // Pour le scheduler : événements publiés déjà terminés
    List<Event> findByStatusAndEndDateBefore(EventStatus status, LocalDateTime date);
}

package tn.univ.unievents.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.univ.unievents.model.Registration;
import tn.univ.unievents.model.EventStatus;
import tn.univ.unievents.model.RegistrationStatus;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    Optional<Registration> findByEventIdAndStudentId(Long eventId, Long studentId);

    // Places prises = inscriptions en attente + confirmées
    long countByEventIdAndStatusIn(Long eventId, Collection<RegistrationStatus> statuses);

    List<Registration> findByEventIdOrderByRegisteredAtAsc(Long eventId);

    List<Registration> findByEventIdAndStatusOrderByRegisteredAtAsc(Long eventId, RegistrationStatus status);

    List<Registration> findByEventIdAndStatusIn(Long eventId, Collection<RegistrationStatus> statuses);

    List<Registration> findByStudentIdOrderByRegisteredAtDesc(Long studentId);

    List<Registration> findByStudentIdAndEventStatusAndStatus(Long studentId, EventStatus eventStatus,
                                                             RegistrationStatus status);

    boolean existsByEventId(Long eventId);

    boolean existsByStudentId(Long studentId);

    List<Registration> findAllByOrderByRegisteredAtDesc();

    List<Registration> findByStatusOrderByRegisteredAtDesc(RegistrationStatus status);

    long countByStatusIn(Collection<RegistrationStatus> statuses);

    long countByStudentIdAndStatusIn(Long studentId, Collection<RegistrationStatus> statuses);

    long countByEventOrganizerIdAndStatusIn(Long organizerId, Collection<RegistrationStatus> statuses);
}

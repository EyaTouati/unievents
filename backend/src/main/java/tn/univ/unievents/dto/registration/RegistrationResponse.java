package tn.univ.unievents.dto.registration;

import tn.univ.unievents.entity.Registration;
import tn.univ.unievents.enums.EventStatus;
import tn.univ.unievents.enums.RegistrationStatus;

import java.time.LocalDateTime;

public record RegistrationResponse(
        Long id, RegistrationStatus status, LocalDateTime registeredAt, LocalDateTime decidedAt,
        Long studentId, String studentName, String studentEmail,
        Long eventId, String eventTitle, LocalDateTime eventStartDate, String eventLocation, EventStatus eventStatus) {

    public static RegistrationResponse from(Registration r) {
        return new RegistrationResponse(
                r.getId(), r.getStatus(), r.getRegisteredAt(), r.getDecidedAt(),
                r.getStudent().getId(), r.getStudent().getFirstName() + " " + r.getStudent().getLastName(),
                r.getStudent().getEmail(),
                r.getEvent().getId(), r.getEvent().getTitle(), r.getEvent().getStartDate(),
                r.getEvent().getLocation(), r.getEvent().getStatus());
    }
}

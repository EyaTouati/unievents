package tn.univ.unievents.dto.event;

import tn.univ.unievents.entity.Event;
import tn.univ.unievents.enums.EventStatus;
import tn.univ.unievents.enums.EventType;

import java.time.LocalDateTime;

/** Un événement tel que le frontend le reçoit, avec les places restantes calculées. */
public record EventResponse(
        Long id, String title, String description, String imageUrl,
        LocalDateTime startDate, LocalDateTime endDate, LocalDateTime registrationDeadline,
        String location, EventType type, int capacity, boolean requiresApproval, EventStatus status,
        Long categoryId, String categoryName,
        Long organizerId, String organizerName,
        long takenPlaces, long remainingPlaces) {

    public static EventResponse from(Event e, long takenPlaces) {
        return new EventResponse(
                e.getId(), e.getTitle(), e.getDescription(), e.getImageUrl(),
                e.getStartDate(), e.getEndDate(), e.getRegistrationDeadline(),
                e.getLocation(), e.getType(), e.getCapacity(), e.isRequiresApproval(), e.getStatus(),
                e.getCategory().getId(), e.getCategory().getName(),
                e.getOrganizer().getId(), e.getOrganizer().getFirstName() + " " + e.getOrganizer().getLastName(),
                takenPlaces, Math.max(0, e.getCapacity() - takenPlaces));
    }
}

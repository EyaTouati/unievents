package tn.univ.unievents.dto.event;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.univ.unievents.model.EventType;

import java.time.LocalDateTime;

public record EventRequest(
        @NotBlank @Size(max = 150) String title,
        String description,
        String imageUrl,
        @NotNull LocalDateTime startDate,
        @NotNull LocalDateTime endDate,
        @NotNull LocalDateTime registrationDeadline,
        @NotBlank String location,
        @NotNull EventType type,
        @Min(value = 1, message = "doit être au moins 1") int capacity,
        boolean requiresApproval,
        @NotNull Long categoryId) {
}

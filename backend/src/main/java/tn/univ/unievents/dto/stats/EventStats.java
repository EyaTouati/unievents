package tn.univ.unievents.dto.stats;

import tn.univ.unievents.model.EventStatus;

import java.time.LocalDateTime;

public record EventStats(Long eventId, String title, EventStatus status, LocalDateTime startDate,
                         int capacity, long confirmed, long pending, long remaining) {
}

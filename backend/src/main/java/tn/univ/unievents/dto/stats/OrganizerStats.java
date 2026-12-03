package tn.univ.unievents.dto.stats;

import java.util.List;

public record OrganizerStats(long eventsCount, long activeRegistrations,
                             List<EventStats> events, List<CountByLabel> registrationsByDay) {
}

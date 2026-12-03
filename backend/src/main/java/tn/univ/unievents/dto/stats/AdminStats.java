package tn.univ.unievents.dto.stats;

import java.util.List;

public record AdminStats(long totalUsers, long students, long organizers,
                         long totalEvents, long publishedEvents, long activeRegistrations,
                         List<CountByLabel> eventsByCategory) {
}

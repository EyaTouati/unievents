package tn.univ.unievents.dto.stats;

import tn.univ.unievents.dto.registration.RegistrationResponse;

import java.util.List;

public record StudentStats(long activeRegistrations, long participations,
                           List<RegistrationResponse> upcoming) {
}

package tn.univ.unievents.controller;

import org.springframework.web.bind.annotation.*;
import tn.univ.unievents.dto.stats.AdminStats;
import tn.univ.unievents.dto.stats.OrganizerStats;
import tn.univ.unievents.dto.stats.StudentStats;
import tn.univ.unievents.service.StatsService;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/admin")
    public AdminStats admin(@RequestParam Long userId) {
        return statsService.admin(userId);
    }

    @GetMapping("/organizer")
    public OrganizerStats organizer(@RequestParam Long userId) {
        return statsService.organizer(userId);
    }

    @GetMapping("/student")
    public StudentStats student(@RequestParam Long userId) {
        return statsService.student(userId);
    }
}

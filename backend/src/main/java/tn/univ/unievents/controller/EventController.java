package tn.univ.unievents.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.univ.unievents.dto.event.EventRequest;
import tn.univ.unievents.dto.event.EventResponse;
import tn.univ.unievents.entity.Event;
import tn.univ.unievents.enums.EventType;
import tn.univ.unievents.service.EventService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    /** Liste publique : /api/events?title=spring&categoryId=2&type=EN_LIGNE&from=2026-12-01&sort=desc */
    @GetMapping("/events")
    public List<EventResponse> search(@RequestParam(required = false) String title,
                                      @RequestParam(required = false) Long categoryId,
                                      @RequestParam(required = false) EventType type,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                      @RequestParam(defaultValue = "asc") String sort) {
        return toResponses(eventService.search(title, categoryId, type, from, to, "desc".equalsIgnoreCase(sort)));
    }

    @GetMapping("/events/{id}")
    public EventResponse get(@PathVariable Long id, @RequestParam(required = false) Long userId) {
        return toResponse(eventService.getVisible(id, userId));
    }

    @GetMapping("/events/mine")
    public List<EventResponse> mine(@RequestParam Long userId) {
        return toResponses(eventService.mine(userId));
    }

    @GetMapping("/admin/events")
    public List<EventResponse> all(@RequestParam Long userId) {
        return toResponses(eventService.all(userId));
    }

    @PostMapping("/events")
    public ResponseEntity<EventResponse> create(@RequestParam Long userId, @Valid @RequestBody EventRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(eventService.create(userId, req)));
    }

    @PutMapping("/events/{id}")
    public EventResponse update(@RequestParam Long userId, @PathVariable Long id, @Valid @RequestBody EventRequest req) {
        return toResponse(eventService.update(userId, id, req));
    }

    @PatchMapping("/events/{id}/publish")
    public EventResponse publish(@RequestParam Long userId, @PathVariable Long id) {
        return toResponse(eventService.publish(userId, id));
    }

    @PatchMapping("/events/{id}/cancel")
    public EventResponse cancel(@RequestParam Long userId, @PathVariable Long id) {
        return toResponse(eventService.cancel(userId, id));
    }

    @DeleteMapping("/events/{id}")
    public ResponseEntity<Void> delete(@RequestParam Long userId, @PathVariable Long id) {
        eventService.delete(userId, id);
        return ResponseEntity.noContent().build();
    }

    private EventResponse toResponse(Event e) {
        return EventResponse.from(e, eventService.takenPlaces(e.getId()));
    }

    private List<EventResponse> toResponses(List<Event> events) {
        return events.stream().map(this::toResponse).toList();
    }
}

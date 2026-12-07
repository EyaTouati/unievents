package tn.univ.unievents.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.univ.unievents.dto.notification.NotificationRequest;
import tn.univ.unievents.dto.notification.NotificationResponse;
import tn.univ.unievents.service.NotificationService;

import java.util.List;
import java.util.Map;

/** userId = l'utilisateur qui fait la requête. */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/me")
    public List<NotificationResponse> mine(@RequestParam Long userId,
                                           @RequestParam(defaultValue = "false") boolean unread) {
        return notificationService.listForUser(userId, unread).stream().map(NotificationResponse::from).toList();
    }

    @GetMapping("/me/unread-count")
    public Map<String, Long> unreadCount(@RequestParam Long userId) {
        return Map.of("count", notificationService.countUnread(userId));
    }

    @GetMapping("/{id}")
    public NotificationResponse get(@PathVariable Long id) {
        return NotificationResponse.from(notificationService.getById(id));
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> send(@RequestParam Long userId,
                                                     @Valid @RequestBody NotificationRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(NotificationResponse.from(notificationService.send(userId, req)));
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse markAsRead(@PathVariable Long id, @RequestParam Long userId) {
        return NotificationResponse.from(notificationService.markAsRead(id, userId));
    }

    @PatchMapping("/me/read-all")
    public ResponseEntity<Void> markAllAsRead(@RequestParam Long userId) {
        notificationService.markAllAsRead(userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @RequestParam Long userId) {
        notificationService.delete(id, userId);
        return ResponseEntity.noContent().build();
    }
}

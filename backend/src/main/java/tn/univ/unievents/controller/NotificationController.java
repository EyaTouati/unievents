package tn.univ.unievents.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.univ.unievents.dto.notification.NotificationResponse;
import tn.univ.unievents.service.CurrentUserService;
import tn.univ.unievents.service.NotificationService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final CurrentUserService currentUserService;

    public NotificationController(NotificationService notificationService, CurrentUserService currentUserService) {
        this.notificationService = notificationService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/me")
    public List<NotificationResponse> mine(@RequestParam Long userId,
                                           @RequestParam(defaultValue = "false") boolean unread) {
        currentUserService.get(userId);
        return notificationService.listForUser(userId, unread).stream().map(NotificationResponse::from).toList();
    }

    @GetMapping("/me/unread-count")
    public Map<String, Long> unreadCount(@RequestParam Long userId) {
        return Map.of("count", notificationService.countUnread(userId));
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse markAsRead(@PathVariable Long id, @RequestParam Long userId) {
        return NotificationResponse.from(notificationService.markAsRead(id, userId));
    }

    @PatchMapping("/me/read-all")
    public ResponseEntity<Void> markAllAsRead(@RequestParam Long userId) {
        currentUserService.get(userId);
        notificationService.markAllAsRead(userId);
        return ResponseEntity.noContent().build();
    }
}

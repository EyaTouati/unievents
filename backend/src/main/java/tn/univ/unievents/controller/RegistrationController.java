package tn.univ.unievents.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.univ.unievents.dto.registration.RegistrationResponse;
import tn.univ.unievents.model.RegistrationStatus;
import tn.univ.unievents.service.RegistrationService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/events/{eventId}/registrations")
    public ResponseEntity<RegistrationResponse> register(@PathVariable Long eventId, @RequestParam Long userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(RegistrationResponse.from(registrationService.register(eventId, userId)));
    }

    @GetMapping("/events/{eventId}/registrations")
    public List<RegistrationResponse> listForEvent(@PathVariable Long eventId, @RequestParam Long userId,
                                                   @RequestParam(required = false) RegistrationStatus status) {
        return registrationService.listForEvent(eventId, userId, status).stream()
                .map(RegistrationResponse::from).toList();
    }

    @GetMapping("/registrations")
    public List<RegistrationResponse> listAll(@RequestParam Long userId,
                                              @RequestParam(required = false) RegistrationStatus status) {
        return registrationService.listAll(userId, status).stream().map(RegistrationResponse::from).toList();
    }

    @GetMapping("/registrations/{id}")
    public RegistrationResponse get(@PathVariable Long id) {
        return RegistrationResponse.from(registrationService.getById(id));
    }

    @DeleteMapping("/registrations/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @RequestParam Long userId) {
        registrationService.delete(id, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/registrations/me")
    public List<RegistrationResponse> mine(@RequestParam Long userId) {
        return registrationService.mine(userId).stream().map(RegistrationResponse::from).toList();
    }

    @GetMapping("/registrations/me/history")
    public List<RegistrationResponse> history(@RequestParam Long userId) {
        return registrationService.history(userId).stream().map(RegistrationResponse::from).toList();
    }

    @PatchMapping("/registrations/{id}/cancel")
    public RegistrationResponse cancel(@PathVariable Long id, @RequestParam Long userId) {
        return RegistrationResponse.from(registrationService.cancel(id, userId));
    }

    @PatchMapping("/registrations/{id}/approve")
    public RegistrationResponse approve(@PathVariable Long id, @RequestParam Long userId) {
        return RegistrationResponse.from(registrationService.approve(id, userId));
    }

    @PatchMapping("/registrations/{id}/reject")
    public RegistrationResponse reject(@PathVariable Long id, @RequestParam Long userId) {
        return RegistrationResponse.from(registrationService.reject(id, userId));
    }
}

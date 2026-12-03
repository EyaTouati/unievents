package tn.univ.unievents.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import tn.univ.unievents.dto.user.ActiveRequest;
import tn.univ.unievents.dto.user.RoleRequest;
import tn.univ.unievents.dto.user.UpdateProfileRequest;
import tn.univ.unievents.dto.user.UserResponse;
import tn.univ.unievents.enums.Role;
import tn.univ.unievents.service.UserService;

import java.util.List;

/** userId = l'utilisateur qui fait la requête (remplacé plus tard par le JWT). */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserResponse me(@RequestParam Long userId) {
        return UserResponse.from(userService.getMe(userId));
    }

    @PutMapping("/me")
    public UserResponse updateMe(@RequestParam Long userId, @Valid @RequestBody UpdateProfileRequest req) {
        return UserResponse.from(userService.updateProfile(userId, req));
    }

    @GetMapping
    public List<UserResponse> list(@RequestParam Long userId, @RequestParam(required = false) Role role) {
        return userService.listUsers(userId, role).stream().map(UserResponse::from).toList();
    }

    @GetMapping("/{id}")
    public UserResponse get(@RequestParam Long userId, @PathVariable Long id) {
        return UserResponse.from(userService.getUser(userId, id));
    }

    @PatchMapping("/{id}/role")
    public UserResponse changeRole(@RequestParam Long userId, @PathVariable Long id,
                                   @Valid @RequestBody RoleRequest req) {
        return UserResponse.from(userService.changeRole(userId, id, req.role()));
    }

    @PatchMapping("/{id}/active")
    public UserResponse setActive(@RequestParam Long userId, @PathVariable Long id,
                                  @RequestBody ActiveRequest req) {
        return UserResponse.from(userService.setActive(userId, id, req.active()));
    }
}

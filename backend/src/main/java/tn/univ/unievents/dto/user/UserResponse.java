package tn.univ.unievents.dto.user;

import tn.univ.unievents.entity.User;
import tn.univ.unievents.enums.Role;

import java.time.LocalDateTime;

/** Ce qu'on renvoie au frontend : jamais le mot de passe. */
public record UserResponse(Long id, String firstName, String lastName, String email,
                           Role role, boolean active, LocalDateTime createdAt) {

    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getFirstName(), u.getLastName(), u.getEmail(),
                u.getRole(), u.isActive(), u.getCreatedAt());
    }
}

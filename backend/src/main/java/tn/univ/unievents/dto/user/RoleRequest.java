package tn.univ.unievents.dto.user;

import jakarta.validation.constraints.NotNull;
import tn.univ.unievents.model.Role;

public record RoleRequest(@NotNull Role role) {
}

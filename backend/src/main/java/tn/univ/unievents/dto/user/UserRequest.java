package tn.univ.unievents.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.univ.unievents.model.Role;

/**
 * Création ou modification d'un utilisateur par l'administrateur.
 * password : obligatoire à la création, facultatif à la modification (vide = inchangé).
 */
public record UserRequest(
        @NotBlank @Size(max = 50) String firstName,
        @NotBlank @Size(max = 50) String lastName,
        @NotBlank @Email String email,
        String password,
        @NotNull Role role) {
}

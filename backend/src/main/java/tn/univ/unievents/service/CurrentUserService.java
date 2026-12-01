package tn.univ.unievents.service;

import org.springframework.stereotype.Service;
import tn.univ.unievents.entity.User;
import tn.univ.unievents.enums.Role;
import tn.univ.unievents.exception.ForbiddenException;
import tn.univ.unievents.exception.ResourceNotFoundException;
import tn.univ.unievents.repository.UserRepository;

import java.util.Arrays;

/**
 * Retrouve l'utilisateur qui fait la requête et vérifie son rôle.
 * Pour l'instant, son id arrive en paramètre (?userId=3).
 * Quand on ajoutera Spring Security + JWT, seule cette classe changera :
 * l'utilisateur sera lu dans le jeton.
 */
@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User get(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        if (!user.isActive()) {
            throw new ForbiddenException("Ce compte est désactivé");
        }
        return user;
    }

    public User requireRole(Long userId, Role... roles) {
        User user = get(userId);
        if (Arrays.stream(roles).noneMatch(r -> r == user.getRole())) {
            throw new ForbiddenException("Action réservée au rôle : " + Arrays.toString(roles));
        }
        return user;
    }
}

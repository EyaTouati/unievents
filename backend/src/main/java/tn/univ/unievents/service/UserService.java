package tn.univ.unievents.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.univ.unievents.dto.user.LoginRequest;
import tn.univ.unievents.dto.user.RegisterRequest;
import tn.univ.unievents.dto.user.UpdateProfileRequest;
import tn.univ.unievents.entity.User;
import tn.univ.unievents.enums.Role;
import tn.univ.unievents.exception.BadRequestException;
import tn.univ.unievents.exception.BusinessException;
import tn.univ.unievents.exception.ForbiddenException;
import tn.univ.unievents.exception.ResourceNotFoundException;
import tn.univ.unievents.exception.UnauthorizedException;
import tn.univ.unievents.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       CurrentUserService currentUserService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserService = currentUserService;
    }

    /** Création d'un compte étudiant (règle U1 : email unique). */
    @Transactional
    public User register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("Cet email est déjà utilisé");                 // U1
        }
        User u = new User();
        u.setFirstName(req.firstName().trim());
        u.setLastName(req.lastName().trim());
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(req.password()));
        u.setRole(Role.STUDENT);
        u.setActive(true);
        u.setCreatedAt(LocalDateTime.now());
        return userRepository.save(u);
    }

    /** Connexion simple : vérifie l'email et le mot de passe haché. */
    public User login(LoginRequest req) {
        User u = userRepository.findByEmail(req.email().trim().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Email ou mot de passe incorrect"));
        if (!passwordEncoder.matches(req.password(), u.getPassword())) {
            throw new UnauthorizedException("Email ou mot de passe incorrect");
        }
        if (!u.isActive()) {
            throw new ForbiddenException("Ce compte est désactivé");
        }
        return u;
    }

    public User getMe(Long userId) {
        return currentUserService.get(userId);
    }

    @Transactional
    public User updateProfile(Long userId, UpdateProfileRequest req) {
        User u = currentUserService.get(userId);
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailAndIdNot(email, userId)) {
            throw new BusinessException("Cet email est déjà utilisé");                 // U1
        }
        u.setFirstName(req.firstName().trim());
        u.setLastName(req.lastName().trim());
        u.setEmail(email);
        if (req.newPassword() != null && !req.newPassword().isBlank()) {
            if (req.newPassword().length() < 6) {
                throw new BadRequestException("Le mot de passe doit faire au moins 6 caractères");
            }
            u.setPassword(passwordEncoder.encode(req.newPassword()));
        }
        return userRepository.save(u);
    }

    // ===== Administration =====

    public List<User> listUsers(Long adminId, Role role) {
        currentUserService.requireRole(adminId, Role.ADMIN);
        return role == null ? userRepository.findAll() : userRepository.findByRoleOrderByLastNameAsc(role);
    }

    public User getUser(Long adminId, Long id) {
        currentUserService.requireRole(adminId, Role.ADMIN);
        return findById(id);
    }

    @Transactional
    public User changeRole(Long adminId, Long id, Role role) {
        currentUserService.requireRole(adminId, Role.ADMIN);
        if (adminId.equals(id)) {
            throw new BusinessException("Vous ne pouvez pas changer votre propre rôle");
        }
        User u = findById(id);
        u.setRole(role);
        return userRepository.save(u);
    }

    @Transactional
    public User setActive(Long adminId, Long id, boolean active) {
        currentUserService.requireRole(adminId, Role.ADMIN);
        if (adminId.equals(id)) {
            throw new BusinessException("Vous ne pouvez pas désactiver votre propre compte");
        }
        User u = findById(id);
        u.setActive(active);
        return userRepository.save(u);
    }

    private User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
    }
}

package tn.univ.unievents.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.univ.unievents.dto.user.LoginRequest;
import tn.univ.unievents.dto.user.RegisterRequest;
import tn.univ.unievents.dto.user.UpdateProfileRequest;
import tn.univ.unievents.dto.user.UserRequest;
import tn.univ.unievents.model.User;
import tn.univ.unievents.model.Role;
import tn.univ.unievents.exception.BadRequestException;
import tn.univ.unievents.exception.BusinessException;
import tn.univ.unievents.exception.ResourceNotFoundException;
import tn.univ.unievents.repository.EventRepository;
import tn.univ.unievents.repository.NotificationRepository;
import tn.univ.unievents.repository.RegistrationRepository;
import tn.univ.unievents.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    public UserService(UserRepository userRepository, EventRepository eventRepository,
                       RegistrationRepository registrationRepository, NotificationRepository notificationRepository,
                       PasswordEncoder passwordEncoder, CurrentUserService currentUserService) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.notificationRepository = notificationRepository;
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
                .orElseThrow(() -> new BadRequestException("Email ou mot de passe incorrect"));
        if (!passwordEncoder.matches(req.password(), u.getPassword())) {
            throw new BadRequestException("Email ou mot de passe incorrect");
        }
        if (!u.isActive()) {
            throw new BusinessException("Ce compte est désactivé");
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

    /** Ajout d'un utilisateur de n'importe quel rôle par l'administrateur (U1 : email unique). */
    @Transactional
    public User create(Long adminId, UserRequest req) {
        currentUserService.requireRole(adminId, Role.ADMIN);
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("Cet email est déjà utilisé");                 // U1
        }
        if (req.password() == null || req.password().length() < 6) {
            throw new BadRequestException("Le mot de passe doit faire au moins 6 caractères");
        }
        User u = new User();
        u.setFirstName(req.firstName().trim());
        u.setLastName(req.lastName().trim());
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(req.password()));
        u.setRole(req.role());
        u.setActive(true);
        u.setCreatedAt(LocalDateTime.now());
        return userRepository.save(u);
    }

    /** Modification complète d'un utilisateur par l'administrateur. */
    @Transactional
    public User update(Long adminId, Long id, UserRequest req) {
        currentUserService.requireRole(adminId, Role.ADMIN);
        User u = findById(id);
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailAndIdNot(email, id)) {
            throw new BusinessException("Cet email est déjà utilisé");                 // U1
        }
        if (adminId.equals(id) && req.role() != Role.ADMIN) {
            throw new BusinessException("Vous ne pouvez pas retirer votre propre rôle d'administrateur");
        }
        u.setFirstName(req.firstName().trim());
        u.setLastName(req.lastName().trim());
        u.setEmail(email);
        u.setRole(req.role());
        if (req.password() != null && !req.password().isBlank()) {
            if (req.password().length() < 6) {
                throw new BadRequestException("Le mot de passe doit faire au moins 6 caractères");
            }
            u.setPassword(passwordEncoder.encode(req.password()));
        }
        return userRepository.save(u);
    }

    /**
     * Suppression d'un utilisateur (règle U2) : impossible s'il organise des événements
     * ou s'il a des inscriptions. Ses notifications sont supprimées avec lui.
     */
    @Transactional
    public void delete(Long adminId, Long id) {
        currentUserService.requireRole(adminId, Role.ADMIN);
        User u = findById(id);
        if (adminId.equals(id)) {
            throw new BusinessException("Vous ne pouvez pas supprimer votre propre compte");
        }
        if (eventRepository.countByOrganizerId(id) > 0) {
            throw new BusinessException("Cet utilisateur organise des événements : suppression impossible");   // U2
        }
        if (registrationRepository.existsByStudentId(id)) {
            throw new BusinessException("Cet utilisateur a des inscriptions : désactivez son compte à la place"); // U2
        }
        notificationRepository.deleteAll(notificationRepository.findByUserIdOrderByCreatedAtDesc(id));
        userRepository.delete(u);
    }

    private User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
    }
}

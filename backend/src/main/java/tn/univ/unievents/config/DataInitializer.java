package tn.univ.unievents.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tn.univ.unievents.model.Category;
import tn.univ.unievents.model.Event;
import tn.univ.unievents.model.Notification;
import tn.univ.unievents.model.NotificationType;
import tn.univ.unievents.model.Registration;
import tn.univ.unievents.model.RegistrationStatus;
import tn.univ.unievents.model.User;
import tn.univ.unievents.model.EventStatus;
import tn.univ.unievents.model.EventType;
import tn.univ.unievents.model.Role;
import tn.univ.unievents.repository.CategoryRepository;
import tn.univ.unievents.repository.EventRepository;
import tn.univ.unievents.repository.NotificationRepository;
import tn.univ.unievents.repository.RegistrationRepository;
import tn.univ.unievents.repository.UserRepository;

import java.time.LocalDateTime;

/**
 * Données de démonstration, insérées au premier démarrage seulement
 * (quand la table users est vide). Mot de passe de tous les comptes : password123
 * Ids créés : utilisateurs 1 à 6, catégories 1 à 5, événements 1 à 5, inscription 1, notification 1.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, CategoryRepository categoryRepository,
                           EventRepository eventRepository, RegistrationRepository registrationRepository,
                           NotificationRepository notificationRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        user("Admin", "Plateforme", "admin@unievents.tn", Role.ADMIN);
        User clubInfo = user("Ben Ali", "Sami", "club.info@unievents.tn", Role.ORGANIZER);
        User vieEtudiante = user("Gharbi", "Leila", "vie.etudiante@unievents.tn", Role.ORGANIZER);
        user("Ben Salah", "Amira", "amira@etud.tn", Role.STUDENT);
        User youssef = user("Trabelsi", "Youssef", "youssef@etud.tn", Role.STUDENT);
        user("Mejri", "Nour", "nour@etud.tn", Role.STUDENT);

        Category conf = category("Conférence", "Conférences et tables rondes");
        Category atelier = category("Atelier", "Ateliers pratiques");
        Category sport = category("Sport", "Tournois et activités sportives");
        Category culture = category("Culture", "Concerts, théâtre, expositions");
        category("Carrière", "Forums entreprises et recrutement");

        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
        event("Introduction à Spring Boot", "Atelier pratique : créer une API REST en 2 heures.",
                atelier, clubInfo, now.plusDays(7).withHour(14).withMinute(0), 3, "Salle B12",
                EventType.PRESENTIEL, 30, false, EventStatus.PUBLISHED);
        event("Hackathon IA 24h", "Équipes de 3 à 5, sélection sur dossier.",
                conf, clubInfo, now.plusDays(14).withHour(9).withMinute(0), 24, "Amphi A",
                EventType.PRESENTIEL, 2, true, EventStatus.PUBLISHED);
        Event webinaire = event("Webinaire : réussir son stage", "Conseils d'anciens étudiants et de recruteurs.",
                conf, vieEtudiante, now.plusDays(3).withHour(18).withMinute(0), 2, "https://meet.example.com/stage",
                EventType.EN_LIGNE, 100, false, EventStatus.PUBLISHED);
        event("Tournoi de football inter-classes", "Inscription individuelle, les équipes sont formées sur place.",
                sport, vieEtudiante, now.plusDays(10).withHour(15).withMinute(0), 4, "Terrain municipal",
                EventType.PRESENTIEL, 40, false, EventStatus.PUBLISHED);
        event("Soirée culturelle de fin d'année", "Musique, théâtre et exposition des clubs.",
                culture, vieEtudiante, now.plusDays(30).withHour(19).withMinute(0), 4, "Grande salle",
                EventType.PRESENTIEL, 150, false, EventStatus.DRAFT);

        // Une inscription et sa notification, pour que les tests aient des données liées dès le départ
        Registration r = new Registration();
        r.setStudent(youssef);
        r.setEvent(webinaire);
        r.setStatus(RegistrationStatus.CONFIRMED);
        r.setRegisteredAt(LocalDateTime.now());
        registrationRepository.save(r);

        Notification n = new Notification();
        n.setUser(youssef);
        n.setEvent(webinaire);
        n.setType(NotificationType.REGISTRATION_CONFIRMED);
        n.setMessage("Votre inscription à « " + webinaire.getTitle() + " » est confirmée.");
        n.setRead(false);
        n.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(n);
    }

    private User user(String lastName, String firstName, String email, Role role) {
        User u = new User();
        u.setLastName(lastName);
        u.setFirstName(firstName);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode("password123"));
        u.setRole(role);
        u.setActive(true);
        u.setCreatedAt(LocalDateTime.now());
        return userRepository.save(u);
    }

    private Category category(String name, String description) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(description);
        return categoryRepository.save(c);
    }

    private Event event(String title, String description, Category category, User organizer,
                       LocalDateTime start, int durationHours, String location, EventType type,
                       int capacity, boolean requiresApproval, EventStatus status) {
        Event e = new Event();
        e.setTitle(title);
        e.setDescription(description);
        e.setCategory(category);
        e.setOrganizer(organizer);
        e.setStartDate(start);
        e.setEndDate(start.plusHours(durationHours));
        e.setRegistrationDeadline(start.minusDays(1));
        e.setLocation(location);
        e.setType(type);
        e.setCapacity(capacity);
        e.setRequiresApproval(requiresApproval);
        e.setStatus(status);
        e.setCreatedAt(LocalDateTime.now());
        return eventRepository.save(e);
    }
}

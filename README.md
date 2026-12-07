# UniEvents

Plateforme de gestion des événements universitaires : les clubs et l'administration publient leurs événements,
les étudiants les découvrent, s'inscrivent et suivent leurs participations.

- `backend/` : API REST Spring Boot (Java 17+, Maven, Spring Data JPA, MySQL)
- `frontend/` : interface React (Vite, React Router, Axios)
- `docs/` : collection Postman (un dossier par entité) et script SQL de la base

## Lancer le projet

1. Démarrer MySQL (XAMPP : bouton Start de MySQL). La base `unievents` est créée automatiquement.
2. Backend : lancer `UniEventsApplication` dans IntelliJ (API sur http://localhost:8080)
   - utilisateur `root` sans mot de passe par défaut ; sinon variables `DB_USERNAME` / `DB_PASSWORD`
3. Frontend : `cd frontend`, `npm install`, puis `npm run dev` (site sur http://localhost:5173)

## Comptes de démonstration (mot de passe : password123)

| Rôle | Email |
| --- | --- |
| Administrateur | admin@unievents.tn |
| Organisateur | club.info@unievents.tn, vie.etudiante@unievents.tn |
| Étudiant | amira@etud.tn, youssef@etud.tn, nour@etud.tn |

## Équipe

| Module | Responsable |
| --- | --- |
| Utilisateurs, connexion, rôles | Étudiant 1 |
| Événements, catégories, recherche | Étudiant 2 |
| Inscriptions, notifications, statistiques | Étudiant 3 |

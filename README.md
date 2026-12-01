# UniEvents

Plateforme de gestion des événements universitaires : les clubs et l'administration publient leurs événements,
les étudiants les découvrent, s'inscrivent et suivent leurs participations.

- `backend/` : API REST Spring Boot (Java 17+, Maven, Spring Data JPA, PostgreSQL)
- `frontend/` : interface React (Vite, React Router, Axios)
- `docs/` : collection Postman

## Lancer le projet

1. Créer la base PostgreSQL : `CREATE DATABASE unievents;`
2. Backend : `cd backend` puis `mvn spring-boot:run` (API sur http://localhost:8080)
   - sans PostgreSQL : `mvn spring-boot:run -Dspring-boot.run.profiles=h2`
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

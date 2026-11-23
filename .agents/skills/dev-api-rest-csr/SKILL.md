---
name: dev-api-rest-csr
description: >-
  Procédure étape par étape pour Yassin Abida (Étudiant 2) afin de développer les DTOs,
  les contrôleurs REST (/api/v1/**), la gestion globale des erreurs REST, OpenAPI/Swagger
  et l'interface Client-Side Rendering (frontend-csr/) avec authentification JWT et i18n FR/EN/AR.
  À utiliser pour toute tâche API REST, DTO ou front-end CSR.
---

# Skill : Développement API REST, DTO & Interface CSR (Étudiant 2 — Yassin Abida)

Avant toute implémentation, consulter le contrat complet dans [contrat-api-rest.md](./references/contrat-api-rest.md) ainsi que `.agents/skills/bonus-i18n-trilingue/SKILL.md`.

## Étapes d'exécution

### Phase 1 — Couche DTO & Gestion Globale d'Erreurs (`feat/yassin-dto-exceptions`)
1. Créer les DTOs Request (avec validation Jakarta `@NotBlank`, `@Email`, `@NotNull`, `@Min`, `@Max`, `@Size`) et Response dans `com.iit.stages.dto` :
   - `AuthRequestDTO`, `AuthResponseDTO`, `UserInfoDTO`
   - `EtudiantRequestDTO`, `EtudiantResponseDTO`
   - `EnseignantRequestDTO`, `EnseignantResponseDTO`
   - `EntrepriseRequestDTO`, `EntrepriseResponseDTO`
   - `StageRequestDTO`, `StageResponseDTO`, `AffectationRequestDTO`, `AvancementRequestDTO`
   - `EtapeProgressionDTO`, `ValidationEtapeRequestDTO`, `ReunionSuiviDTO`, `ObservationDTO`, `LivrableDTO`, `EvaluationStageDTO`
   - `StatistiquesGlobalesDTO`, `PageResponseDTO<T>`, `ApiErrorDTO`
2. Créer des Mappers clairs et sans magie (`StageMapper`, `UtilisateurMapper`, `EntrepriseMapper`, `SuiviMapper`) dans `com.iit.stages.dto.mapper`.
3. Créer `GlobalRestExceptionHandler` (`@RestControllerAdvice(basePackages = "com.iit.stages.controller.rest")`) gérant :
   - `MethodArgumentNotValidException` → `400 Bad Request` + carte `fieldErrors`.
   - `ResourceNotFoundException` → `404 Not Found`.
   - `DuplicateResourceException` / `BusinessException` → `409 Conflict` / `400 Bad Request`.
   - `AccessDeniedException` → `403 Forbidden`.
   - `BadCredentialsException` → `401 Unauthorized`.
4. Créer `OpenApiConfig` dans `com.iit.stages.config` configurant Swagger UI avec authentification `Bearer JWT`.

### Phase 2 — Contrôleurs REST Core (`feat/yassin-rest-core`)
1. `AuthRestController` (`/api/v1/auth`) : `POST /login` (retourne token JWT + infos utilisateur + rôles), `GET /me` (retourne l'utilisateur courant authentifié — équivalent Stateless de `getInfosUser` de l'Atelier 6).
2. `EtudiantRestController` (`/api/v1/etudiants`), `EnseignantRestController` (`/api/v1/enseignants`), `EntrepriseRestController` (`/api/v1/entreprises`), `StageRestController` (`/api/v1/stages`) :
   - Injecter uniquement les interfaces `I...Service`.
   - Annoter les droits par rôle (`@PreAuthorize("hasRole('ADMIN')")` etc.).
   - Supporter la pagination (`page`, `size`, `motCle`) et retourner `ResponseEntity<...>`.
   - Sur `GET /api/v1/stages` et `GET /api/v1/stages/{id}`, déclarer `produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}` (clin d'œil direct Atelier 5).

### Phase 3 — Endpoints Suivi & Statistiques (`feat/yassin-rest-suivi-stats`)
1. `SuiviStageRestController` (`/api/v1/stages/{stageId}/...`) : étapes, validation d'étape, réunions, observations, livrables, déclaration d'avancement, évaluation.
2. `StatistiqueRestController` (`/api/v1/statistiques`) : synthèse KPI + répartitions pour les graphiques du client CSR.
3. Écrire des tests MockMvc (`@WebMvcTest` / `@SpringBootTest`) vérifiant codes HTTP, validation `400`, accès non authentifié `401`, accès interdit `403` et format JSON.

### Phase 4 — Interface CSR Découplée (`feat/yassin-csr-app` & `feat/yassin-csr-i18n-docker`)
1. Dans `frontend-csr/`, construire une Single Page Application propre (**React + Vite** recommandé, ou **HTML5 + Bootstrap 5 + JS ES6 modulaire** selon la préférence de Yassin) :
   - Service HTTP centralisé (`apiClient`) injectant automatiquement `Authorization: Bearer <jwt>` et gérant l'expiration `401`.
   - Écran de connexion JWT + stockage propre de session + déconnexion.
   - Interface complète pour les **3 rôles** :
     - **Admin** : Dashboard KPI + graphiques, gestion Étudiants / Enseignants / Entreprises / Stages, affectation.
     - **Enseignant** : Mes étudiants affectés, gestion réunions, observations/recommandations, validation des étapes.
     - **Étudiant** : Fiche de mon stage, barre de progression, déclaration d'avancement, dépôt de livrables, lecture des observations.
   - **Bonus i18n FR / EN / AR (+ RTL automatique)** via dictionnaires `locales/fr.json`, `en.json`, `ar.json` + bascule `document.documentElement.dir`.
   - **Bonus Dark/Light Mode** + notifications Toast sur succès/erreurs API.
2. Ajouter `frontend-csr/Dockerfile` + `frontend-csr/nginx.conf` pour intégration transparente dans `docker-compose.yml`.

## Vérification avant PR
- Tester tous les endpoints via Swagger UI (`/swagger-ui.html`) ou Postman/ARC (y compris en `Accept: application/xml` sur `GET /api/v1/stages`).
- Vérifier zéro erreur CORS entre `http://localhost:3000` (CSR) et `http://localhost:8080` (Backend).
- Lancer `mvn clean test` avant de pousser.

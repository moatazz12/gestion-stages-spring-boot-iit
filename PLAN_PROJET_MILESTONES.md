# Plan du Projet, Milestones & Backlog des Issues (GitHub Projects) — Groupe 1

Ce document sert à la fois :
1. De **feuille de route vivante** lue automatiquement par l'agent IA de chaque membre pour savoir exactement quelle tâche attaquer.
2. De **modèle prêt à créer dans GitHub (Issues, Milestones, Labels & GitHub Project Kanban)** afin de fournir des preuves irréprochables pour le **Chapitre 5 (Collaboration et intégration)** du rapport.

---

## Clarification « Qui fait quoi ? » (y compris Docker, Sécurité & Bonus)

| Composant | Responsable | Pourquoi ? |
|---|---|---|
| Squelette Maven + `.agents/` + `.github/workflows/ci-maven.yml` | **Moataz (`@moatazz12`)** — *Fait sur `main`* | Socle commun initial avant démarrage parallèle |
| Entités JPA (`JOINED` + `1-1`, `1-N`, `N-N`), Repositories, Services, `DataInitializer`, Tests `@DataJpaTest` & Services | **Moataz (`@moatazz12`)** — Étudiant 3 | Périmètre officiel Étudiant 3 du cahier des charges |
| Spring Security (Stateful SSR + Stateless JWT) | **Moataz (`@moatazz12`)** — Étudiant 3 | Socle transversal sécurité (Atelier 6) |
| **`Dockerfile` backend + `docker-compose.yml` + `.dockerignore`** | **Moataz (`@moatazz12`)** — Étudiant 3 | Cahier des charges : *« Préparer l'intégration Docker et les tests de persistance »* (branche `feat/moataz-docker-compose`) |
| Layout Thymeleaf, Bootstrap 5, **i18n SSR (FR/EN/AR + RTL)**, Dark/Light mode, Contrôleurs MVC, Vues Admin/Enseignant/Étudiant, Graphiques & Exports SSR | **Melek (`@melekrekik90`)** — Étudiant 1 | Périmètre officiel Étudiant 1 du cahier des charges |
| DTOs, Mappers, `GlobalRestExceptionHandler`, Swagger/OpenAPI, Contrôleurs REST (`/api/v1/**`, JSON/XML), **Interface CSR (`frontend-csr/`) + i18n CSR + `frontend-csr/Dockerfile`** | **Yassin (`@abida63`)** — Étudiant 2 | Périmètre officiel Étudiant 2 du cahier des charges |
| Rapport (15–20 p.), Diagrammes UML commentés & Vidéo | **Les 3 membres ensemble** (chacun rédige et présente sa partie) | Évaluation collective + individuelle en soutenance |

---

## Labels GitHub à créer (Settings / Issues → Labels)

| Label | Couleur Hex | Usage |
|---|---|---|
| `metier-jpa` | `#0E8A16` | Tâches Persistance, Services, Tests (Moataz) |
| `securite` | `#B60205` | Spring Security Stateful + JWT (Moataz) |
| `docker-devops` | `#1D76DB` | Dockerfile, Docker Compose, CI (Moataz & Yassin) |
| `ssr-thymeleaf` | `#5319E7` | Contrôleurs MVC & Vues Thymeleaf (Melek) |
| `rest-api` | `#FBCA04` | DTOs, Contrôleurs REST, Swagger (Yassin) |
| `csr-frontend` | `#D93F0B` | Application front-end CSR (Yassin) |
| `bonus-i18n` | `#006B75` | Bonus 20/20 (FR/EN/AR RTL, Stats, PDF/CSV, Dark Mode) |
| `rapport-uml` | `#C5DEF5` | Diagrammes UML, Rapport 15–20p, Vidéo |

---

## Les 4 Milestones GitHub & les 18 Issues du Projet

### Milestone 1 — `M1 : Fondations, Modèle JPA, Services & Socles UI/DTO` (Sprint 1)
> **Objectif** : Disposer de toute la couche métier/persistance testée (Moataz), du layout trilingue SSR (Melek), et des DTOs + squelette CSR (Yassin) — **les 3 avancent en parallèle dès le Jour 1 !**

- [ ] **Issue #1** — `[JPA] Modéliser les entités JPA (héritage JOINED + relations 1-1, 1-N, N-N) et les enums`
  - **Assigné** : `@moatazz12` | **Branche** : `feat/moataz-model-jpa` | **Labels** : `metier-jpa`
  - **Dépendance** : Indépendant (Démarrage immédiat Jour 1) → débloque `#2`
  - **Critères** : `Role`, `Utilisateur` (`JOINED`) → `Administrateur`/`Enseignant`/`Etudiant`, `Entreprise`, `Stage`, `EvaluationStage` (`1-1`), `EtapeProgression`, `ReunionSuivi`, `Observation`, `Livrable` + validations Jakarta.
- [ ] **Issue #2** — `[REPO] Implémenter les Repositories Spring Data JPA (@Query + Query Methods) et tests @DataJpaTest`
  - **Assigné** : `@moatazz12` | **Branche** : `feat/moataz-repositories-tests` | **Labels** : `metier-jpa`
  - **Dépendance** : Attend `#1` (`@moatazz12`) → débloque `#3`
  - **Critères** : Tous les repositories + requêtes paginées et statistiques JPQL + tests `@DataJpaTest` H2 passant 100 % en CI.
- [ ] **Issue #3** — `[SERVICE] Implémenter les interfaces I...Service, implémentations métier, DataInitializer et tests unitaires`
  - **Assigné** : `@moatazz12` | **Branche** : `feat/moataz-services-metier` | **Labels** : `metier-jpa`, `bonus-i18n`
  - **Dépendance** : Attend `#2` (`@moatazz12`) → débloque `#7`, `#8`, `#9`, `#10`, `#11`
  - **Critères** : `IEtudiantService`, `IEnseignantService`, `IEntrepriseService`, `IStageService`, `ISuiviStageService`, `IStatistiqueService`, `IExportService` (CSV/PDF) + génération auto des 5 étapes + calcul `%` avancement + `DataInitializer` + tests JUnit 5.
- [ ] **Issue #4** — `[SSR] Créer le layout Thymeleaf, thème Clair/Sombre, i18n FR/EN/AR (RTL) et pages auth/erreurs`
  - **Assigné** : `@melekrekik90` | **Branche** : `feat/melek-layout-i18n` | **Labels** : `ssr-thymeleaf`, `bonus-i18n`
  - **Dépendance** : Indépendant (Démarrage immédiat Jour 1) → débloque `#8`, `#9`, `#10`
  - **Critères** : `LocaleConfig`, `WebMvcConfig`, `messages_fr/en/ar.properties` synchronisés, `layout.html` (`thymeleaf-layout-dialect` + Bootstrap 5 LTR/RTL), `login.html`, pages `403/404/500`, `GlobalMvcExceptionHandler`.
- [ ] **Issue #5** — `[REST] Créer les DTOs Request/Response validés, GlobalRestExceptionHandler et OpenApiConfig (Swagger)`
  - **Assigné** : `@abida63` | **Branche** : `feat/yassin-dto-exceptions` | **Labels** : `rest-api`
  - **Dépendance** : Indépendant (Démarrage immédiat Jour 1) → débloque `#11`
  - **Critères** : Tous les DTOs alignés sur `contrat-api-rest.md`, `ApiErrorDTO`, `PageResponseDTO<T>`, `GlobalRestExceptionHandler`, `OpenApiConfig` (Bearer JWT).
- [ ] **Issue #6** — `[CSR] Initialiser le squelette frontend-csr (architecture, client HTTP JWT, i18n FR/EN/AR RTL, Dark Mode)`
  - **Assigné** : `@abida63` | **Branche** : `feat/yassin-csr-shell` | **Labels** : `csr-frontend`, `bonus-i18n`
  - **Dépendance** : Indépendant (Démarrage immédiat Jour 1) → débloque `#13`
  - **Critères** : Projet `frontend-csr/` prêt, dictionnaires `fr.json`/`en.json`/`ar.json`, bascule `dir="rtl"`, client HTTP `fetch` avec header `Authorization: Bearer` + `Accept-Language`.

---

### Milestone 2 — `M2 : Sécurité Duale, Interfaces SSR & API REST Complète` (Sprint 2)
> **Objectif** : Rendre fonctionnelles 100 % des fonctionnalités des 3 acteurs (Admin, Enseignant, Étudiant) en SSR et via l'API REST sécurisée.

- [ ] **Issue #7** — `[SECURITY] Configurer Spring Security 6 duale (Stateful SSR + Stateless JWT REST)`
  - **Assigné** : `@moatazz12` | **Branche** : `feat/moataz-security-jwt` | **Labels** : `securite`
  - **Dépendance** : Attend `#3` (`@moatazz12`) → débloque `#11`, `#15`
  - **Critères** : `CustomUserDetailsService`, `BCryptPasswordEncoder`, `JwtUtil` (`jjwt 0.12.6`), `JwtAuthenticationFilter`, `SecurityConfig` (`@Order(1)` `/api/**` stateless + `@Order(2)` `/**` stateful), CORS pour CSR.
- [ ] **Issue #8** — `[SSR] Développer l'espace Administrateur pédagogique (CRUD paginés, affectation, dashboard stats, export PDF/CSV)`
  - **Assigné** : `@melekrekik90` | **Branche** : `feat/melek-ssr-admin` | **Labels** : `ssr-thymeleaf`, `bonus-i18n`
  - **Dépendance** : Attend `#3` (`@moatazz12`) et `#4` (`@melekrekik90`) → débloque `#16`
  - **Critères** : Dashboard Chart.js, CRUD Étudiants/Enseignants/Entreprises/Stages avec pagination + filtres conservés + `@Valid`/`BindingResult`, affectation enseignant, exports CSV & PDF.
- [ ] **Issue #9** — `[SSR] Développer l'espace Enseignant encadrant (étudiants affectés, réunions, observations, validation d'étapes)`
  - **Assigné** : `@melekrekik90` | **Branche** : `feat/melek-ssr-enseignant` | **Labels** : `ssr-thymeleaf`
  - **Dépendance** : Attend `#3` (`@moatazz12`) et `#4` (`@melekrekik90`) → débloque `#16`
  - **Critères** : Liste étudiants affectés, fiche de suivi complète (réunions CRUD, observations/recommandations, validation étapes avec recalcul `%`, évaluation finale).
- [ ] **Issue #10** — `[SSR] Développer l'espace Étudiant stagiaire (fiche stage, avancement, livrables, observations, PDF)`
  - **Assigné** : `@melekrekik90` | **Branche** : `feat/melek-ssr-etudiant` | **Labels** : `ssr-thymeleaf`
  - **Dépendance** : Attend `#3` (`@moatazz12`) et `#4` (`@melekrekik90`) → débloque `#16`
  - **Critères** : Consultation stage, déclaration avancement, soumission d'étapes, dépôt/suppression de livrables, lecture réunions & observations, téléchargement fiche PDF.
- [ ] **Issue #11** — `[REST] Développer les contrôleurs REST Auth, Étudiants, Enseignants, Entreprises et Stages (JSON/XML)`
  - **Assigné** : `@abida63` | **Branche** : `feat/yassin-rest-core` | **Labels** : `rest-api`
  - **Dépendance** : Attend `#3` (`@moatazz12`), `#5` (`@abida63`) et `#7` (`@moatazz12`) → débloque `#12`
  - **Critères** : `AuthRestController` (`/login`, `/me`), CRUD REST paginés, affectation, négociation JSON + XML sur `GET /api/v1/stages` et `/{id}`, Mappers propres.
- [ ] **Issue #12** — `[REST] Développer les contrôleurs REST SuiviStage & Statistiques + tests MockMvc`
  - **Assigné** : `@abida63` | **Branche** : `feat/yassin-rest-suivi-stats` | **Labels** : `rest-api`
  - **Dépendance** : Attend `#11` (`@abida63`) → débloque `#13`
  - **Critères** : Endpoints étapes, réunions, observations, livrables, avancement, évaluation, `/api/v1/statistiques` + tests MockMvc (`200`, `201`, `400`, `401`, `403`, `404`).

---

### Milestone 3 — `M3 : Application CSR Finale & Conteneurisation Docker Compose` (Sprint 2–3)
> **Objectif** : Connecter intégralement l'interface CSR à l'API JWT et déployer toute l'architecture en 1 commande Docker.

- [ ] **Issue #13** — `[CSR] Connecter tous les écrans Admin, Enseignant et Étudiant à l'API REST JWT`
  - **Assigné** : `@abida63` | **Branche** : `feat/yassin-csr-app` | **Labels** : `csr-frontend`, `bonus-i18n`
  - **Dépendance** : Attend `#6` (`@abida63`) et `#12` (`@abida63`) → débloque `#14`, `#16`
  - **Critères** : Parcours complet des 3 rôles en CSR (auth JWT, CRUD, affectation, suivi, graphiques stats, i18n FR/EN/AR RTL, gestion erreurs API par toasts).
- [ ] **Issue #14** — `[DOCKER] Conteneuriser le frontend CSR avec Dockerfile + Nginx`
  - **Assigné** : `@abida63` | **Branche** : `feat/yassin-csr-docker` | **Labels** : `docker-devops`, `csr-frontend`
  - **Dépendance** : Attend `#13` (`@abida63`) → débloque `#15`
  - **Critères** : `frontend-csr/Dockerfile` + `frontend-csr/nginx.conf` (fallback SPA + port 80).
- [ ] **Issue #15** — `[DOCKER] Créer Dockerfile backend multi-stage et docker-compose.yml complet (MySQL + Backend + CSR)`
  - **Assigné** : `@moatazz12` | **Branche** : `feat/moataz-docker-compose` | **Labels** : `docker-devops`
  - **Dépendance** : Attend `#7` (`@moatazz12`) et `#14` (`@abida63` pour `frontend-csr/Dockerfile` dans `docker-compose.yml`) → débloque `#16`
  - **Critères** : `.dockerignore`, `Dockerfile` multi-stage JDK/JRE 21, `docker-compose.yml` (3 services + `healthcheck` MySQL + volume persistant), lancement validé via `docker compose up --build`.

---

### Milestone 4 — `M4 : Recette E2E, Diagrammes UML, Rapport (15–20 p.) & Vidéo` (Sprint 3)
> **Objectif** : Livrer un dossier de soutenance irréprochable digne de **20/20**.

- [ ] **Issue #16** — `[QA] Recette globale SSR + CSR + Swagger + Docker + résolution documentée d'un conflit Git`
  - **Assigné** : `@moatazz12`, `@melekrekik90`, `@abida63` | **Labels** : `docker-devops`
  - **Dépendance** : Attend `#8`, `#9`, `#10`, `#13`, `#15` → débloque `#17`, `#18`
  - **Critères** : Tous les scénarios des 3 acteurs testés en FR/EN/AR (RTL) sous `docker compose up --build`, captures CI verte + PRs + conflit résolu archivées dans `rapport/`.
- [ ] **Issue #17** — `[UML & RAPPORT] Produire les 8 diagrammes UML commentés et rédiger le rapport d'architecture (15–20 pages)`
  - **Assigné** : `@moatazz12`, `@melekrekik90`, `@abida63` | **Branche** : `docs/rapport-uml-final` | **Labels** : `rapport-uml`
  - **Dépendance** : Attend `#16` → débloque `#18`
  - **Critères** : 6 chapitres complets (17–19 pages hors annexes), diagrammes haute définition (paquetages, classes par couche, déploiement, séquences SSR & CSR) tous commentés et justifiés.
- [ ] **Issue #18** — `[VIDEO] Enregistrer la vidéo de présentation (5–7 min) répartie entre les 3 membres`
  - **Assigné** : `@moatazz12`, `@melekrekik90`, `@abida63` | **Labels** : `rapport-uml`
  - **Dépendance** : Attend `#16` et `#17` (Livrable final de soutenance)
  - **Critères** : Démo Docker + Tests + SSR (FR/EN/AR RTL + PDF) + Swagger + CSR JWT + aperçu GitHub/CI.

---

## Ordre d'Exécution & Matrice des Dépendances (Indépendant vs Bloqué)

| Issue | Titre court | Responsable | Statut de démarrage | Bloquée par (`blocked_by`) | Débloque |
|---|---|---|---|---|---|
| `#1` | Modèle JPA (`JOINED` + `1-1`, `1-N`, `N-N`) | `@moatazz12` | **Indépendant — Jour 1** | — | `#2` |
| `#4` | Layout Thymeleaf + i18n FR/EN/AR + Dark Mode | `@melekrekik90` | **Indépendant — Jour 1** | — | `#8`, `#9`, `#10` |
| `#5` | DTOs + `GlobalRestExceptionHandler` + Swagger | `@abida63` | **Indépendant — Jour 1** | — | `#11` |
| `#6` | Squelette `frontend-csr/` + `ApiClient` + i18n | `@abida63` | **Indépendant — Jour 1** | — | `#13` |
| `#2` | Repositories JPA + `@DataJpaTest` | `@moatazz12` | Suite directe Sprint 1 | `#1` | `#3` |
| `#3` | Services `I...Service` + `DataInitializer` + Export | `@moatazz12` | Suite directe Sprint 1 | `#2` | `#7`, `#8`, `#9`, `#10`, `#11` |
| `#7` | Spring Security 6 (Stateful SSR + JWT REST) | `@moatazz12` | Sprint 2 (après M1) | `#3` | `#11`, `#15` |
| `#8` | SSR Espace Administrateur + Stats + Export | `@melekrekik90` | Sprint 2 (après M1) | `#3`, `#4` | `#16` |
| `#9` | SSR Espace Enseignant encadrant | `@melekrekik90` | Sprint 2 (après M1) | `#3`, `#4` | `#16` |
| `#10` | SSR Espace Étudiant stagiaire | `@melekrekik90` | Sprint 2 (après M1) | `#3`, `#4` | `#16` |
| `#11` | REST Core (Auth + CRUD + JSON/XML) | `@abida63` | Sprint 2 (après `#7`) | `#3`, `#5`, `#7` | `#12` |
| `#12` | REST Suivi & Statistiques + MockMvc | `@abida63` | Sprint 2 (après `#11`) | `#11` | `#13` |
| `#13` | CSR connecté 100 % à l'API JWT | `@abida63` | Sprint 3 | `#6`, `#12` | `#14`, `#16` |
| `#14` | `frontend-csr/Dockerfile` + Nginx | `@abida63` | Sprint 3 | `#13` | `#15` |
| `#15` | `Dockerfile` backend + `docker-compose.yml` | `@moatazz12` | Sprint 3 | `#7`, `#14` | `#16` |
| `#16` | Recette E2E Docker + Conflit Git documenté | Équipe (3) | Soutenance (M4) | `#8`, `#9`, `#10`, `#13`, `#15` | `#17`, `#18` |
| `#17` | 8 Diagrammes UML + Rapport 15–20 pages | Équipe (3) | Soutenance (M4) | `#16` | `#18` |
| `#18` | Vidéo de présentation (5–7 min) | Équipe (3) | Soutenance (M4) | `#16`, `#17` | — |

---

## État du Tableau GitHub Projects #2 (`Suivi Mini-Projet Spring Boot — Groupe 1`)
Sur `https://github.com/users/moatazz12/projects/2` :
- **8 Labels** créés, **4 Milestones (`M1`–`M4`)** configurés.
- **18 Issues (`#1`–`#18`)** assignées (`@moatazz12`, `@melekrekik90`, `@abida63`) avec dépendances natives GitHub (`blocked_by`) et champ **`Phase / Ordre`** renseigné.
- **Preuve Chapitre 5** : faire une capture d'écran du Kanban et de la vue dépendance/roadmap pour le rapport !

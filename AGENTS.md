# Mini-Projet Spring Boot — Gestion des Stages et du Suivi des Étudiants (IIT — Groupe 1)

Ce fichier définit les règles permanentes appliquées automatiquement par tout agent IA travaillant sur ce dépôt.

## Protocole d'Identification Automatique du Membre (OBLIGATOIRE au début de chaque session)

Dès le premier échange d'une nouvelle session de travail dans ce dépôt (si le membre n'a pas encore précisé son nom) :

1. **Détecter automatiquement qui travaille** en exécutant `git config user.email` et `git branch --show-current`.
2. **Activer immédiatement le profil correspondant** :
   - `trikimoataz2@gmail.com` ou branche `feat/moataz-*` → **Moataz Triki (`@moatazz12`) — Étudiant 3** : lire `.agents/agents/etudiant3-metier-docker-moataz.md` et la skill `dev-metier-persistance`.
   - `melekrekik90@gmail.com` ou branche `feat/melek-*` → **Melek Rekik (`@melekrekik90`) — Étudiant 1** : lire `.agents/agents/etudiant1-ssr-melek.md` et les skills `dev-ssr-thymeleaf` + `bonus-i18n-trilingue`.
   - `yassin.abida00@gmail.com` ou branche `feat/yassin-*` → **Yassin Abida (`@abida63`) — Étudiant 2** : lire `.agents/agents/etudiant2-rest-csr-yassin.md` et les skills `dev-api-rest-csr` + `bonus-i18n-trilingue`.
3. **Si `git config user.email` est vide ou inconnu** : demander immédiatement à l'utilisateur *« Qui travaille dans cette session ? (1) Moataz Triki, (2) Melek Rekik ou (3) Yassin Abida ? »*, l'aider à exécuter `git config user.name` et `git config user.email`, puis activer son profil dédié.
4. **Guider proactivement** : consulter `PLAN_PROJET_MILESTONES.md` et `git status` / `git branch -a` pour saluer le membre par son prénom, lui rappeler son périmètre de fichiers et lui proposer immédiatement sa **prochaine tâche exacte** et la branche `feat/<prenom>-*` à créer ou continuer.

## Équipe & Répartition Officielle (Groupe 1 — IIT 2026/2027)

- **Dépôt GitHub** : `https://github.com/moatazz12/gestion-stages-spring-boot-iit` (Privé)

| Rôle cahier des charges | Membre | GitHub | Email | Périmètre technique principal | Branches dédiées |
|---|---|---|---|---|---|
| **Étudiant 1 — SSR & Interface Web** | **Melek Rekik** | `@melekrekik90` | `melekrekik90@gmail.com` | `controller/mvc`, `templates/`, `static/`, `messages_*.properties`, `LocaleConfig`, `WebMvcConfig`, `GlobalMvcExceptionHandler` | `feat/melek-*` |
| **Étudiant 2 — API REST & CSR** | **Yassin Abida** | `@abida63` | `yassin.abida00@gmail.com` | `controller/rest`, `dto/`, `OpenApiConfig`, `GlobalRestExceptionHandler`, `frontend-csr/` (dont `frontend-csr/Dockerfile`) | `feat/yassin-*` |
| **Étudiant 3 — Métier, Persistance & Intégration** | **Moataz Triki** | `@moatazz12` | `trikimoataz2@gmail.com` | `model/`, `repository/`, `service/`, `security/`, `DataInitializer`, exceptions métier, tests JPA/Services, `Dockerfile`, `docker-compose.yml` | `feat/moataz-*` |

## Règles Impératives (Objectif 20/20 — Cours M. Mohamed Zayeni)

1. **Fidélité pédagogique à 100 %** : Utiliser uniquement les concepts enseignés en cours et ateliers (Spring Boot 3.5.5, Java 21, Maven, IoC/DI par constructeur, Architecture multi-couches `Controllers → Services → Repositories → Entities`, JPA/Hibernate avec relations & héritage `JOINED`, Spring Data JPA `@Query` + Query Methods, Thymeleaf + Layout Dialect + Bootstrap, REST JSON/XML + DTO, Spring Security Stateful + Stateless JWT, JUnit 5, Docker/Docker Compose). **Interdiction** d'introduire des frameworks ou abstractions non enseignés (pas de WebFlux, Kafka, GraphQL, microservices éclatés, ni Lombok opaque — écrire des getters/setters/constructeurs clairs et explicables en soutenance).
2. **Séparation stricte des responsabilités** :
   - Aucun contrôleur (MVC ou REST) ne doit injecter directement un `Repository` : passer **toujours** par une interface `I...Service`.
   - Aucun contrôleur REST ne doit exposer directement une entité `@Entity` : passer **toujours** par des classes **DTO**.
   - Aucune logique métier dans les contrôleurs ou les vues Thymeleaf.
3. **Respect strict des périmètres d'équipe** : Avant de modifier un fichier, vérifier la branche Git active et l'appartenance du fichier dans `.agents/rules/architecture-et-regles.md`. Ne jamais pousser directement sur `main`.
4. **Trilingue FR / EN / AR (RTL)** : Tout texte visible à l'utilisateur (SSR Thymeleaf et CSR) doit passer par les fichiers de traduction (`fr`, `en`, `ar`) sans texte métier codé en dur.
5. **Qualité vérifiable** : Chaque modification backend doit passer `mvn test` sans erreur avant commit/PR.

## Cartographie de `.agents/`

- **Règles détaillées** :
  - `.agents/rules/architecture-et-regles.md` — Architecture, stack, périmètres, bonus 20/20.
  - `.agents/rules/conventions-cours-zayeni.md` — Patterns exacts vus en cours/ateliers + pièges Spring Boot 3.x à éviter.
  - `.agents/rules/collaboration-git-github.md` — Workflow GitHub à 3, nommage branches/commits/PR, résolution de conflits.
- **Suivi de projet & tâches** : `PLAN_PROJET_MILESTONES.md` (Milestones, Issues et ordre d'exécution).
- **Agents spécialisés** (`.agents/agents/`) : `architecte-projet.md`, `etudiant1-ssr-melek.md`, `etudiant2-rest-csr-yassin.md`, `etudiant3-metier-docker-moataz.md`, `redacteur-rapport-uml.md`.
- **Skills métier** (`.agents/skills/`) : `dev-metier-persistance`, `dev-ssr-thymeleaf`, `dev-api-rest-csr`, `bonus-i18n-trilingue`, `workflow-git-equipe`, `redaction-rapport-uml`.

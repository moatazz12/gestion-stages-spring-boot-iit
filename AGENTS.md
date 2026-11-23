# Mini-Projet Spring Boot — Gestion des Stages et du Suivi des Étudiants (IIT — Groupe 1)

Ce fichier définit les règles permanentes appliquées automatiquement par tout agent IA travaillant sur ce dépôt.

## Protocole d'Identification Automatique & Garde-Fous Git (OBLIGATOIRE au début de chaque session)

Dès le premier échange d'une nouvelle session de travail dans ce dépôt :

1. **Détecter le membre UNIQUEMENT via Git** (et **JAMAIS** depuis le compte de connexion de l'IDE / Antigravity, car un membre peut utiliser un autre compte Google/IDE) :
   - Exécuter : `git config user.email`, `git branch --show-current` et `git config core.hooksPath`.
2. **Activer automatiquement les garde-fous Git locaux** :
   - Si `git config core.hooksPath` ne vaut pas `.githooks`, exécuter immédiatement `git config core.hooksPath .githooks` (bloque automatiquement tout commit/push sur `main`, mauvais email, fichier hors périmètre, mauvais format de commit ou violation d'architecture).
3. **Activer immédiatement le profil du membre détecté** :
   - `trikimoataz2@gmail.com` → **Moataz Triki (`@moatazz12`) — Étudiant 3** : lire `.agents/agents/etudiant3-metier-docker-moataz.md` et la skill `dev-metier-persistance`.
   - `melekrekik90@gmail.com` → **Melek Rekik (`@melekrekik90`) — Étudiant 1** : lire `.agents/agents/etudiant1-ssr-melek.md` et les skills `dev-ssr-thymeleaf` + `bonus-i18n-trilingue`.
   - `yassin.abida00@gmail.com` → **Yassin Abida (`@abida63`) — Étudiant 2** : lire `.agents/agents/etudiant2-rest-csr-yassin.md` et les skills `dev-api-rest-csr` + `bonus-i18n-trilingue`.
4. **Si `git config user.email` est vide ou ne correspond à aucun des 3 membres** :
   - Demander immédiatement : *« Qui travaille dans cette session ? (1) Moataz Triki, (2) Melek Rekik ou (3) Yassin Abida ? »*
   - Configurer localement (`git config user.name` et `git config user.email` dans ce dépôt uniquement, sans modifier le global si le membre utilise un autre compte ailleurs) + activer `git config core.hooksPath .githooks`.
5. **Guider proactivement** : lire `PLAN_PROJET_MILESTONES.md` et `git branch -a`, saluer le membre par son prénom, lui rappeler son périmètre exact et lui proposer sa **prochaine tâche exacte** et sa branche `feat/<prenom>-*`.

## Équipe & Répartition Officielle (Groupe 1 — IIT 2026/2027)

- **Dépôt GitHub** : `https://github.com/moatazz12/gestion-stages-spring-boot-iit` (Privé)

| Rôle cahier des charges | Membre | GitHub | Email Git officiel | Périmètre technique principal | Branches dédiées |
|---|---|---|---|---|---|
| **Étudiant 1 — SSR & Interface Web** | **Melek Rekik** | `@melekrekik90` | `melekrekik90@gmail.com` | `controller/mvc`, `templates/`, `static/`, `messages_*.properties`, `LocaleConfig`, `WebMvcConfig`, `GlobalMvcExceptionHandler` | `feat/melek-*` |
| **Étudiant 2 — API REST & CSR** | **Yassin Abida** | `@abida63` | `yassin.abida00@gmail.com` | `controller/rest`, `dto/`, `OpenApiConfig`, `GlobalRestExceptionHandler`, `frontend-csr/` (dont `frontend-csr/Dockerfile`) | `feat/yassin-*` |
| **Étudiant 3 — Métier, Persistance & Intégration** | **Moataz Triki** | `@moatazz12` | `trikimoataz2@gmail.com` | `model/`, `repository/`, `service/`, `security/`, `DataInitializer`, exceptions métier, tests JPA/Services, `Dockerfile`, `docker-compose.yml` | `feat/moataz-*` |

## Règles Impératives (Objectif 20/20 — Cours M. Mohamed Zayeni)

1. **Fidélité pédagogique à 100 % & Code Simple et Compréhensible** :
   - Écrire **uniquement** du code propre, direct, lisible et basé sur les notions enseignées par **M. Mohamed Zayeni** (Spring Boot 3.5.5, Java 21, Maven, IoC/DI par constructeur, Architecture multi-couches `Controllers → Services → Repositories → Entities`, JPA/Hibernate relations & héritage `JOINED`, Spring Data JPA `@Query` + Query Methods, Thymeleaf + Layout Dialect + Bootstrap, REST JSON/XML + DTO, Spring Security Stateful + Stateless JWT, JUnit 5, Docker/Docker Compose).
   - **INTERDICTION STRICTE** d'introduire des frameworks, abstractions ou syntaxes complexes non vus en classe : pas de Lombok, pas de MapStruct, pas de Criteria API / `Specification<T>`, pas de Streams imbriqués illisibles, pas de Spring AOP custom, pas de WebFlux, Kafka, GraphQL, Redis, Flyway/Liquibase ni microservices éclatés. **Chaque étudiant doit comprendre et pouvoir expliquer 100 % de chaque ligne de code en soutenance.**
2. **Séparation stricte des responsabilités** :
   - Aucun contrôleur (MVC ou REST) ne doit injecter directement un `Repository` : passer **toujours** par une interface `I...Service`.
   - Aucun contrôleur REST ne doit exposer directement une entité `@Entity` : passer **toujours** par des classes **DTO** (mappers simples explicites avec getters/setters).
   - Aucune logique métier dans les contrôleurs ou les vues Thymeleaf.
3. **Respect strict des périmètres & garde-fous `.githooks/`** : Ne jamais commiter ni pousser directement sur `main`. Respecter son périmètre de fichiers.
4. **Trilingue FR / EN / AR (RTL)** : Tout texte visible à l'utilisateur (SSR Thymeleaf et CSR) passe par les fichiers de traduction (`fr`, `en`, `ar`) sans texte métier codé en dur.
5. **Qualité vérifiable** : Chaque modification backend doit passer `mvn test` sans erreur avant commit/PR.

## Cartographie de `.agents/`

- **Règles détaillées** : `.agents/rules/architecture-et-regles.md`, `.agents/rules/conventions-cours-zayeni.md`, `.agents/rules/collaboration-git-github.md`.
- **Suivi de projet & tâches** : `PLAN_PROJET_MILESTONES.md` (4 Milestones, 18 Issues).
- **Garde-fous automatiques** : `.githooks/` (`pre-commit`, `commit-msg`, `pre-push`), `setup-equipe.ps1` / `setup-equipe.sh`.
- **Agents spécialisés** (`.agents/agents/`) : `architecte-projet.md`, `etudiant1-ssr-melek.md`, `etudiant2-rest-csr-yassin.md`, `etudiant3-metier-docker-moataz.md`, `redacteur-rapport-uml.md`.
- **Skills métier** (`.agents/skills/`) : `dev-metier-persistance`, `dev-ssr-thymeleaf`, `dev-api-rest-csr`, `bonus-i18n-trilingue`, `workflow-git-equipe`, `redaction-rapport-uml`.

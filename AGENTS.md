# Mini-Projet Spring Boot — Gestion des Stages et du Suivi des Étudiants (IIT — Groupe 1)

Ce fichier définit les règles permanentes appliquées automatiquement par tout agent IA travaillant sur ce dépôt.

## Équipe & Répartition Officielle (Groupe 1 — IIT 2026/2027)

- **Dépôt GitHub** : `https://github.com/moatazz12/gestion-stages-spring-boot-iit` (Privé)

| Rôle cahier des charges | Membre | GitHub | Email | Périmètre technique principal | Branche principale dédiée |
|---|---|---|---|---|---|
| **Étudiant 1 — SSR & Interface Web** | **Melek Rekik** | `@melekrekik90` | `melekrekik90@gmail.com` | `controller/mvc`, `templates/`, `static/`, `messages_*.properties`, `LocaleConfig` | `feat/melek-*` |
| **Étudiant 2 — API REST & CSR** | **Yassin Abida** | `@abida63` | `yassin.abida00@gmail.com` | `controller/rest`, `dto/`, `GlobalRestExceptionHandler`, `frontend-csr/` | `feat/yassin-*` |
| **Étudiant 3 — Métier, Persistance & Intégration** | **Moataz Triki** | `@moatazz12` | `trikimoataz2@gmail.com` | `model/`, `repository/`, `service/`, `security/`, `config/`, `Dockerfile`, `docker-compose.yml`, tests JPA | `feat/moataz-*` |

## Règles Impératives (Objectif 20/20 — Cours M. Mohamed Zayeni)

1. **Fidélité pédagogique à 100 %** : Utiliser uniquement les concepts enseignés en cours et ateliers (Spring Boot 3.5.5, Java 21, Maven, IoC/DI par constructeur, Architecture multi-couches `Controllers → Services → Repositories → Entities`, JPA/Hibernate avec relations & héritage, Spring Data JPA `@Query` + Query Methods, Thymeleaf + Layout Dialect + Bootstrap, REST JSON/XML + DTO, Spring Security Stateful + Stateless JWT, JUnit 5, Docker/Docker Compose). **Interdiction** d'introduire des frameworks ou abstractions non enseignés (pas de WebFlux, Kafka, GraphQL, microservices éclatés, ni Lombok opaque — écrire des getters/setters/constructeurs clairs et explicables en soutenance).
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
- **Agents spécialisés** (`.agents/agents/`) : `architecte-projet.md`, `etudiant1-ssr-melek.md`, `etudiant2-rest-csr-yassin.md`, `etudiant3-metier-docker-moataz.md`, `redacteur-rapport-uml.md`.
- **Skills métier** (`.agents/skills/`) : `dev-metier-persistance`, `dev-ssr-thymeleaf`, `dev-api-rest-csr`, `bonus-i18n-trilingue`, `workflow-git-equipe`, `redaction-rapport-uml`.

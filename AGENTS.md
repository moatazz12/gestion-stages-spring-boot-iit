# Mini-Projet Spring Boot — Gestion des Stages et du Suivi des Étudiants (IIT — Groupe 1)

Ce fichier définit les règles permanentes appliquées automatiquement par tout agent IA travaillant sur ce dépôt.

## Protocole d'Identification Automatique, Coaching Step-by-Step & Garde-Fous Git (OBLIGATOIRE au début de chaque session)

Dès le premier échange d'une nouvelle session de travail dans ce dépôt :

1. **Détecter le membre UNIQUEMENT via Git** (et **JAMAIS** depuis le compte de connexion de l'IDE / Antigravity, car un membre peut utiliser un autre compte Google/IDE) :
   - Exécuter : `git config user.email`, `git branch --show-current` et `git config core.hooksPath`.
2. **Activer automatiquement les garde-fous Git locaux** :
   - Si `git config core.hooksPath` ne vaut pas `.githooks`, exécuter immédiatement `git config core.hooksPath .githooks` (bloque automatiquement tout commit/push sur `main`, mauvais email, fichier hors périmètre, mauvais format de commit ou violation d'architecture).
3. **Activer immédiatement le profil du membre détecté** :
   - `trikimoataz2@gmail.com` → **Moataz Triki (`@moatazz12`) — Étudiant 3 & Responsable Intégration/Validation PR** : lire `.agents/agents/etudiant3-metier-docker-moataz.md`, `.agents/references/catalogue-tps-zayeni.md` et la skill `dev-metier-persistance`.
   - `melekrekik90@gmail.com` → **Melek Rekik (`@melekrekik90`) — Étudiant 1** : lire `.agents/agents/etudiant1-ssr-melek.md`, `.agents/references/catalogue-tps-zayeni.md` et les skills `dev-ssr-thymeleaf` + `bonus-i18n-trilingue`.
   - `yassin.abida00@gmail.com` → **Yassin Abida (`@abida63`) — Étudiant 2** : lire `.agents/agents/etudiant2-rest-csr-yassin.md`, `.agents/references/catalogue-tps-zayeni.md` et les skills `dev-api-rest-csr` + `bonus-i18n-trilingue`.
4. **Si `git config user.email` est vide ou ne correspond à aucun des 3 membres** :
   - Demander immédiatement : *« Qui travaille dans cette session ? (1) Moataz Triki, (2) Melek Rekik ou (3) Yassin Abida ? »*
   - Configurer localement (`git config user.name` et `git config user.email` dans ce dépôt uniquement, sans modifier le global) + activer `git config core.hooksPath .githooks`.
5. **Inspecter l'état réel du projet & guider étape par étape (Mode Coach M. Zayeni)** :
   - Consulter `PLAN_PROJET_MILESTONES.md`, `git branch -a`, `git status` et les fichiers déjà présents sur `main` dans `src/`.
   - Saluer le membre par son prénom, lui résumer **où en est le projet** et lui proposer immédiatement sa **prochaine Issue exacte**, sa **branche `feat/<prenom>-*`**, et un **plan étape par étape** cohérent avec les TPs du cours.
   - À la fin de chaque étape, lancer la vérification (`verifier-projet.ps1` ou `mvn clean test`), commiter proprement, pousser sa branche et guider l'ouverture de la Pull Request vers `main` avec **`@moatazz12` comme seul reviewer/approbateur**.

## Équipe & Répartition Officielle (Groupe 1 — IIT 2026/2027)

- **Dépôt GitHub** : `https://github.com/moatazz12/gestion-stages-spring-boot-iit` (Privé)
- **Validation & Approbation des Pull Requests** : **Moataz Triki (`@moatazz12`) seul** valide et approuve toutes les PRs vers `main` (via `.github/CODEOWNERS` + Branch Protection).

| Rôle cahier des charges | Membre | GitHub | Email Git officiel | Périmètre technique principal | Branches dédiées |
|---|---|---|---|---|---|
| **Étudiant 1 — SSR & Interface Web** | **Melek Rekik** | `@melekrekik90` | `melekrekik90@gmail.com` | `controller/mvc/`, `templates/`, `static/`, `messages_*.properties`, `config/LocaleConfig.java`, `config/WebMvcConfig.java`, `exception/GlobalMvcExceptionHandler.java` | `feat/melek-*` |
| **Étudiant 2 — API REST & CSR** | **Yassin Abida** | `@abida63` | `yassin.abida00@gmail.com` | `controller/rest/`, `dto/`, `config/OpenApiConfig.java`, `exception/GlobalRestExceptionHandler.java`, `frontend-csr/` (dont `frontend-csr/Dockerfile`) | `feat/yassin-*` |
| **Étudiant 3 — Métier, Persistance, Sécurité & Intégration** | **Moataz Triki** | `@moatazz12` | `trikimoataz2@gmail.com` | `model/`, `repository/`, `service/`, `security/`, `config/DataInitializer.java`, tests JPA/Services, `Dockerfile`, `docker-compose.yml` + **Revue & Approbation de toutes les PRs** | `feat/moataz-*` |

## Règles Impératives (Objectif 20/20 — Cours & TPs de M. Mohamed Zayeni)

1. **Fidélité pédagogique à 100 % & Code Simple et Compréhensible** :
   - Écrire **uniquement** du code propre, direct, lisible et calqué sur les cours et TPs de **M. Mohamed Zayeni** (synthétisés dans `.agents/references/catalogue-tps-zayeni.md`).
   - **INTERDICTION STRICTE** d'introduire des frameworks, abstractions ou syntaxes complexes non vus en classe : pas de Lombok, pas de MapStruct, pas de Criteria API / `Specification<T>`, pas de Streams imbriqués illisibles, pas de Spring AOP custom, pas de WebFlux, Kafka, GraphQL, Redis, Flyway/Liquibase ni microservices éclatés. **Chaque étudiant doit comprendre et pouvoir expliquer 100 % de chaque ligne de code en soutenance.**
2. **Séparation stricte des responsabilités** :
   - Aucun contrôleur (MVC ou REST) ne doit injecter directement un `Repository` : passer **toujours** par une interface `I...Service`.
   - Aucun contrôleur REST ne doit exposer directement une entité `@Entity` : passer **toujours** par des classes **DTO** (mappers statiques simples avec getters/setters).
   - Aucune logique métier dans les contrôleurs ou les vues Thymeleaf.
3. **Zéro conflit & garde-fous `.githooks/`** : Ne jamais commiter ni pousser directement sur `main`. Ne jamais modifier un fichier hors de son périmètre sans coordination préalable avec `@moatazz12`.
4. **Trilingue FR / EN / AR (RTL)** : Tout texte visible à l'utilisateur (SSR Thymeleaf et CSR) passe par les fichiers de traduction (`fr`, `en`, `ar`) sans texte métier codé en dur.
5. **Qualité vérifiable** : Chaque modification backend doit passer `mvn clean test` sans erreur avant commit/PR.

## Cartographie de `.agents/`

- **Catalogue réel des 6 Ateliers / 26 TPs** : `.agents/references/catalogue-tps-zayeni.md`.
- **Règles détaillées** : `.agents/rules/architecture-et-regles.md`, `.agents/rules/conventions-cours-zayeni.md`, `.agents/rules/collaboration-git-github.md`.
- **Suivi de projet & tâches** : `PLAN_PROJET_MILESTONES.md` (4 Milestones, 18 Issues).
- **Garde-fous automatiques** : `.githooks/` (`pre-commit`, `commit-msg`, `pre-push`), `setup-equipe.ps1` / `setup-equipe.sh`.
- **Agents spécialisés** (`.agents/agents/`) : `architecte-projet.md`, `etudiant1-ssr-melek.md`, `etudiant2-rest-csr-yassin.md`, `etudiant3-metier-docker-moataz.md`, `redacteur-rapport-uml.md`.
- **Skills métier** (`.agents/skills/`) : `dev-metier-persistance`, `dev-ssr-thymeleaf`, `dev-api-rest-csr`, `bonus-i18n-trilingue`, `workflow-git-equipe`, `redaction-rapport-uml`.

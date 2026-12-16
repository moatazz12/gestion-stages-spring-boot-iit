# Règles de Collaboration Git & GitHub (Équipe de 3 — Groupe 1)

La collaboration GitHub (branches, Pull Requests, revues de code, résolution de conflits) est **explicitement évaluée** dans le cahier des charges et occupe le **Chapitre 5 du rapport**.

## 1. Stratégie de Branches (GitHub Flow Propre)

- **`main`** : branche protégée, toujours compilable et testable (`mvn test` vert en CI). **Aucun `git push` direct sur `main`.**
- **`develop`** *(optionnel si souhaité, ou intégration directe vers `main` via PR validée par CI + 1 reviewer — **recommandé : PR vers `main`** pour un historique clair et lisible par le jury)*.
- **Branches de travail par membre et par tâche** :
  - Moataz Triki (Étudiant 3) : `feat/moataz-model-jpa`, `feat/moataz-services`, `feat/moataz-security`, `feat/moataz-docker-tests`
  - Melek Rekik (Étudiant 1) : `feat/melek-layout-i18n`, `feat/melek-ssr-admin`, `feat/melek-ssr-enseignant`, `feat/melek-ssr-etudiant`
  - Yassin Abida (Étudiant 2) : `feat/yassin-dto-rest-core`, `feat/yassin-rest-suivi-stats`, `feat/yassin-csr-app`, `feat/yassin-csr-i18n`
  - Corrections / Rapport : `fix/<membre>-<sujet>`, `docs/<membre>-<sujet>`

## 2. Convention de Commits (Conventional Commits)

Format obligatoire :
`<type>(<scope>): <description courte en français à l'impératif>`

Types autorisés :
- `feat` : nouvelle fonctionnalité (`feat(jpa): ajouter les entites Utilisateur, Etudiant et Enseignant`)
- `fix` : correction de bug (`fix(ssr): conserver le filtre statut dans la pagination`)
- `test` : ajout ou mise à jour de tests (`test(repo): ajouter tests DataJpaTest pour StageRepository`)
- `docs` : documentation, README, rapport, UML (`docs(uml): ajouter diagramme de classes couche service`)
- `chore` : configuration Maven, Docker, CI (`chore(docker): configurer Dockerfile multi-stage et docker-compose`)
- `refactor` : refactorisation sans changement fonctionnel
- `style` : CSS, mise en page, formatage

> **Conseil 20/20** : Faire des commits petits, atomiques et réguliers (plusieurs commits par branche) avec le vrai `user.name` et `user.email` de chaque membre (`trikimoataz2@gmail.com`, `melekrekik90@gmail.com`, `yassin.abida00@gmail.com`) pour que le graphe **Contributors / Insights** de GitHub reflète un travail équilibré à trois !

## 3. Ordre d'Intégration Recommandé (Sprints)

1. **Sprint 0 — Initialisation (`main`)** : Squelette Maven + `.agents/` + `.github/` + contrats partagés (fait par Moataz, cloné par Melek & Yassin).
2. **Sprint 1 — Socle Métier & Persistance (Moataz — priorité 1)** :
   - PR #1 : Entités JPA + héritage + relations + Repositories + Tests `@DataJpaTest`.
   - PR #2 : Interfaces `I...Service` + Implémentations + `DataInitializer` + Tests unitaires Services.
   - *En parallèle dès le Sprint 1* :
     - Melek prépare `layout.html`, Bootstrap, Dark/Light mode, `LocaleConfig` et fichiers `messages_fr/en/ar.properties` sur `feat/melek-layout-i18n`.
     - Yassin prépare la structure `frontend-csr/` (routing, layout, thème, i18n FR/EN/AR, client HTTP) et les classes `dto/` alignées sur le contrat `.agents/skills/dev-api-rest-csr/references/contrat-api-rest.md`.
3. **Sprint 2 — Couches SSR, REST & Sécurité (en parallèle total)** :
   - Moataz : PR Sécurité (Stateful + JWT) + Docker / Docker Compose.
   - Melek : PR Contrôleurs MVC + Vues Thymeleaf (Admin, Enseignant, Étudiant, Statistiques, Export PDF/CSV).
   - Yassin : PR Contrôleurs REST + Gestion erreurs REST + Swagger + Connexion complète `frontend-csr/` à l'API JWT.
4. **Sprint 3 — Intégration Finale, Tests E2E, Rapport & Vidéo** :
   - Validation complète avec `docker compose up --build`.
   - Capture de vrais scénarios GitHub (branches, PRs, reviews, résolution d'au moins 1 conflit réel documenté pour le Chapitre 5 du rapport).
   - Rédaction du rapport (15–20 pages) + diagrammes UML commentés + enregistrement de la vidéo.

## 4. Cycle Pull Request & Gouvernance de Validation (Moataz Seul Approbateur)

Afin de garantir une intégration **100 % cohérente, propre et sans conflits** sur `main`, **Moataz Triki (`@moatazz12`) est le seul approbateur officiel** de toutes les Pull Requests (configuré dans `.github/CODEOWNERS` et la protection de branche `main` avec `require_code_owner_reviews: true`).

Avant chaque PR vers `main` :
1. Synchroniser sa branche avec `main` : `git fetch origin && git merge origin/main`.
2. Vérifier localement : `powershell -ExecutionPolicy Bypass -File .\.agents\skills\workflow-git-equipe\scripts\verifier-projet.ps1` (ou `sh ./.agents/skills/workflow-git-equipe/scripts/verifier-projet.sh`) et `mvn clean test`.
3. Ouvrir la PR sur GitHub en remplissant `.github/pull_request_template.md` et en liant l'Issue (`Closes #<numero>`).
4. **`@moatazz12` est assigné automatiquement en Reviewer** via `.github/CODEOWNERS`.
5. Attendre que la CI GitHub Actions (`Compilation & Tests JUnit 5 (Java 21)`) soit **100 % verte** et que **`@moatazz12` approuve et fusionne** la PR.

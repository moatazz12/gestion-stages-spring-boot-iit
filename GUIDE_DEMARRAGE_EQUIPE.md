# Guide de Démarrage Pas-à-Pas — Groupe 1 (GitHub, Agents IA & Sprints)

Ce guide explique **exactement** comment initialiser le dépôt GitHub, embarquer **Moataz Triki**, **Melek Rekik** et **Yassin Abida**, utiliser le dossier `.agents/` automatiquement, et dérouler le projet jusqu'au **20/20** sans conflits.

---

## Étape 1 — État d'Initialisation du Dépôt GitHub (Déjà Configuré sur `moatazz12/gestion-stages-spring-boot-iit`)

> Le dépôt GitHub privé, les **3 collaborateurs** (`@moatazz12`, `@melekrekik90`, `@abida63`), la protection de branche `main`, le tableau **Project #2** (`https://github.com/users/moatazz12/projects/2`), les **4 Milestones** et les **18 Issues assignées avec dépendances** sont déjà configurés et prêts.

### Gouvernance & Protection de `main` en place
- **`.github/CODEOWNERS`** : **Moataz Triki (`@moatazz12`)** est le seul approbateur officiel (`* @moatazz12`) de toutes les Pull Requests vers `main`.
- **`.githooks/`** : bloque localement tout commit/push sur `main`, tout email non officiel, tout fichier hors périmètre et toute violation d'architecture (`Repository` dans `controller/`, i18n désynchronisé).
- **CI GitHub Actions (3 étapes obligatoires avant merge)** :
  1. `1. Qualite Architecture, Regles Zayeni & i18n`
  2. `Compilation & Tests JUnit 5 (Java 21)` (`mvn -B clean test` + `package`)
  3. `3. Validation Docker & Front-End CSR`
- *(Note Soutenance)* : Pensez à faire des captures d'écran des règles de protection, des PRs approuvées et du tableau Project #2 pour le **Chapitre 5** du rapport !

---

## Étape 2 — Installation pour Melek Rekik et Yassin Abida (5 minutes)

Sur leurs machines respectives (prérequis : JDK 21, Maven 3.9+, Git, Docker Desktop) :

```bash
# 1. Cloner le dépôt
git clone https://github.com/moatazz12/gestion-stages-spring-boot-iit.git
cd gestion-stages-spring-boot-iit

# 2. Exécuter le script d'installation automatique (configure votre email Git + active .githooks + vérifie mvn test)
# Sous Windows (PowerShell) :
powershell -ExecutionPolicy Bypass -File .\setup-equipe.ps1
# Sous macOS / Linux / Git Bash :
sh ./setup-equipe.sh
```

> **Protection 100 % automatique activée (`.githooks/`)** : une fois `setup-equipe` exécuté (ou dès le premier message dans Antigravity), Git **bloque automatiquement** tout commit/push direct sur `main`, tout email Git incorrect, tout fichier hors périmètre, tout message non conforme aux Conventional Commits, tout contrôleur qui importe un `Repository` ou toute clé i18n manquante !

### Ouvrir dans Antigravity (Activation & Identification 100 % automatiques !)
Dès que Moataz, Melek ou Yassin ouvre le dossier du dépôt dans Antigravity :
- `AGENTS.md` et `.agents/rules/*.md` sont chargés **automatiquement**.
- Les 6 skills sous `.agents/skills/*/SKILL.md` sont découvertes **automatiquement**.
- Grâce au **Protocole d'Identification Automatique** dans `AGENTS.md`, il suffit à n'importe quel membre d'écrire simplement : *« Bonjour, je commence mon travail ! »*
  - L'agent lit automatiquement `git config user.email` et la branche active, reconnaît immédiatement **Moataz**, **Melek** ou **Yassin**, charge son agent dédié + ses skills + `PLAN_PROJET_MILESTONES.md`, et lui indique sa **prochaine tâche exacte** et sa branche `feat/<prenom>-*` !

---

## Étape 3 — Planning de Travail Parallèle en 3 Sprints (Zéro blocage, Zéro conflit)

### Sprint 1 — Fondations en parallèle
| Membre | Branche | Tâches | Dépendance |
|---|---|---|---|
| **Moataz** *(prioritaire)* | `feat/moataz-model-jpa` → Issue `#1`<br>`feat/moataz-repositories-tests` → Issue `#2`<br>`feat/moataz-services-metier` → Issue `#3` | Entités JPA (`JOINED` + `1-1`, `1-N`, `N-N`), Repositories (`@Query` + Query Methods), tests `@DataJpaTest`, Interfaces & Implémentations `Service`, `DataInitializer` | `#1` aucune (démarre immédiatement !) ; `#2` attend `#1` ; `#3` attend `#2` |
| **Melek** | `feat/melek-layout-i18n` → Issue `#4` | `LocaleConfig`, `WebMvcConfig`, `messages_fr/en/ar.properties`, `layout.html` (Bootstrap 5 + RTL arabe + Dark/Light mode), `login.html`, pages d'erreur `403/404/500`, `GlobalMvcExceptionHandler` | Aucune (démarre en même temps que Moataz !) |
| **Yassin** | `feat/yassin-dto-exceptions` → Issue `#5`<br>`feat/yassin-csr-shell` → Issue `#6` | Tous les DTOs Request/Response + validation Jakarta, `OpenApiConfig`, `GlobalRestExceptionHandler`, squelette `frontend-csr/` (layout, routeur, thème, dictionnaires `fr/en/ar.json`, client HTTP `fetch`) | Aucune (aligné sur `contrat-api-rest.md` !) |

### Sprint 2 — Intégration Métier, SSR, REST/CSR & Sécurité
*(Après merge des Issues `#1` à `#3` de Moataz sur `main`, chacun fait `git pull origin main` puis crée ses branches Sprint 2)*

| Membre | Branches | Tâches | Dépendance |
|---|---|---|---|
| **Moataz** | `feat/moataz-security-jwt` → Issue `#7` | `SecurityConfig` double chaîne (Stateful SSR + Stateless JWT), `JwtUtil`, `JwtAuthenticationFilter`, CORS pour CSR | Attend `#3` (`@moatazz12`) |
| **Melek** | `feat/melek-ssr-admin` → Issue `#8`<br>`feat/melek-ssr-enseignant` → Issue `#9`<br>`feat/melek-ssr-etudiant` → Issue `#10` | Tous les contrôleurs MVC & vues Thymeleaf (CRUD paginé + filtres + validation + affectation + suivi + stats Chart.js + export PDF/CSV) | Attendent `#3` (`@moatazz12`) et `#4` (`@melekrekik90`) |
| **Yassin** | `feat/yassin-rest-core` → Issue `#11`<br>`feat/yassin-rest-suivi-stats` → Issue `#12` | Tous les `@RestController` + Mappers + négociation JSON/XML + tests MockMvc | `#11` attend `#3`, `#5` et `#7` (`Security`); `#12` attend `#11` |

### Sprint 3 — Application CSR Finale, Docker Compose, Recette, Rapport & Vidéo
| Membre | Branches | Tâches | Dépendance |
|---|---|---|---|
| **Yassin** | `feat/yassin-csr-app` → Issue `#13`<br>`feat/yassin-csr-docker` → Issue `#14` | Connexion complète `frontend-csr/` à `/api/v1/**` (JWT) + `frontend-csr/Dockerfile` & `nginx.conf` | `#13` attend `#6` et `#12` ; `#14` attend `#13` |
| **Moataz** | `feat/moataz-docker-compose` → Issue `#15` | `.dockerignore`, `Dockerfile` backend multi-stage, `docker-compose.yml` (`mysql` + `backend` + `frontend-csr`) | Attend `#7` (et `#14` pour la stack complète) |
| **Les 3 membres** | `docs/rapport-uml-final` (Issues `#16`, `#17`, `#18`) | `#16` Recette E2E + conflit Git résolu & documenté → `#17` 8 diagrammes UML + Rapport 15–20 p. → `#18` Vidéo 5–7 min | `#16` attend `#8,#9,#10,#13,#15` ; `#17` attend `#16` ; `#18` attend `#16,#17` |

### Sprint 4 (Détail Recette, UML, Rapport & Vidéo — M4)
1. **Validation complète** : `docker compose up --build` → tester tous les scénarios des 3 acteurs sur **SSR (`:8080`)**, **Swagger (`:8080/swagger-ui.html`)** et **CSR (`:3000`)**, dans les **3 langues (FR / EN / AR RTL)** et en mode clair/sombre.
2. **Preuve de résolution de conflit Git** : documenter dans le Chapitre 5 un vrai conflit résolu proprement lors d'une PR (ex. sur `messages_fr.properties` ou `README.md` ou `pom.xml`) avec captures GitHub.
3. **Rapport & UML** : utiliser l'agent `.agents/agents/redacteur-rapport-uml.md` et la skill `redaction-rapport-uml` pour générer les 8 diagrammes UML commentés et rédiger les 6 chapitres.
4. **Vidéo (5–7 min)** : enregistrer une démonstration fluide où Moataz, Melek et Yassin présentent chacun leur contribution.

---

## Étape 4 — Commande de Vérification Avant Chaque Commit / PR

Exécuter simplement depuis la racine du projet :
```powershell
powershell -ExecutionPolicy Bypass -File .\.agents\skills\workflow-git-equipe\scripts\verifier-projet.ps1
```
Ce script vérifie automatiquement votre branche, l'absence de fichiers interdits, le respect de l'architecture multi-couches et l'exécution de `mvn test`.

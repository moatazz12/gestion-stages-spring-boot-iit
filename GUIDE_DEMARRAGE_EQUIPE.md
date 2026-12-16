# Guide de Démarrage Pas-à-Pas — Groupe 1 (GitHub, Agents IA & Sprints)

Ce guide explique **exactement** comment initialiser le dépôt GitHub, embarquer **Moataz Triki**, **Melek Rekik** et **Yassin Abida**, utiliser le dossier `.agents/` automatiquement, et dérouler le projet jusqu'au **20/20** sans conflits.

---

## Étape 1 — Création & Configuration du Dépôt GitHub (À faire par Moataz Triki)

> Le dossier local est déjà initialisé en squelette propre et validé par `mvn test`. Le dossier `Docs/` (les PDFs du cours) est exclu automatiquement par `.gitignore` pour garder le dépôt léger et propre.

### 1.1 Créer le dépôt sur GitHub.com
1. Aller sur [https://github.com/new](https://github.com/new).
2. **Repository name** : `gestion-stages-spring-boot-iit` (ou `mini-projet-spring-boot-stages`).
3. **Description** : `Mini-projet Spring Boot (IIT 2026/2027 - Groupe 1) : Gestion des stages et du suivi des étudiants (SSR + REST/CSR + Docker)`.
4. **Visibility** : `Private` (ou `Public` si demandé pour la remise au professeur).
5. **Ne cocher AUCUNE option d'initialisation** (pas de README, pas de .gitignore, pas de licence — ils existent déjà localement !).
6. Cliquer sur **Create repository**.

### 1.2 `.github/CODEOWNERS` (Gouvernance centralisée sur `@moatazz12`)
**Moataz Triki (`@moatazz12`)** est configuré comme **seul approbateur officiel** (`* @moatazz12`) de toutes les Pull Requests vers `main`, tandis que `.githooks/pre-commit` protège automatiquement le périmètre de fichiers de chacun (`@moatazz12`, `@melekrekik90`, `@abida63`).

### 1.3 Premier commit & Push sur `main`
Dans un terminal PowerShell à la racine `C:\Users\Lenovo\Desktop\Mini_projet_Spring_Boot` :
```powershell
git push -u origin main
```

### 1.4 Inviter Melek Rekik et Yassin Abida comme Collaborateurs
1. Sur GitHub (`https://github.com/moatazz12/gestion-stages-spring-boot-iit`), aller dans **Settings → Collaborators → Add people**.
2. Inviter :
   - **Melek Rekik** (`melekrekik90`) — rôle **Write**
   - **Yassin Abida** (`abida63`) — rôle **Write**
3. Melek et Yassin acceptent l'invitation sur GitHub.

### 1.5 Activer la protection de la branche `main` (Preuve en or pour le Chapitre 5 du rapport !)
> **Note GitHub (dépôt privé)** : Les règles de protection de branche sur un dépôt **Privé** nécessitent **GitHub Pro** (gratuit pour étudiants via [GitHub Education](https://education.github.com/pack)). Si votre compte est en plan Free sans GitHub Education, vous pouvez soit activer le pack étudiant, soit passer le dépôt en Public au moment de la soutenance ; dans tous les cas, respectez strictement le workflow Pull Request + validation CI verte !

1. Aller dans **Settings → Rules → Rulesets** (ou **Branches → Add classic branch protection rule**).
2. Cibler la branche `main`.
3. Cocher :
   - **Require a pull request before merging** → **Require approvals : 1**
   - **Require status checks to pass before merging** → sélectionner `Compilation & Tests JUnit 5 (Java 21)` (le job de `.github/workflows/ci-maven.yml` apparaîtra après le premier push !).
4. Enregistrer et **faire une capture d'écran** pour le Chapitre 5 du rapport !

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
| **Moataz** *(prioritaire)* | `feat/moataz-model-jpa` → PR #1<br>`feat/moataz-repositories-tests` → PR #2<br>`feat/moataz-services-metier` → PR #3 | Entités JPA (`JOINED` + `1-1`, `1-N`, `N-N`), Repositories (`@Query` + Query Methods), tests `@DataJpaTest`, Interfaces & Implémentations `Service`, `DataInitializer` | Aucune (démarre immédiatement !) |
| **Melek** | `feat/melek-layout-i18n` → PR #4 | `LocaleConfig`, `WebMvcConfig`, `messages_fr/en/ar.properties`, `layout.html` (Bootstrap 5 + RTL arabe + Dark/Light mode), `login.html`, pages d'erreur `403/404/500` | Aucune (démarre en même temps que Moataz !) |
| **Yassin** | `feat/yassin-dto-exceptions` → PR #5<br>`feat/yassin-csr-shell` → PR #6 | Tous les DTOs Request/Response + validation Jakarta, `OpenApiConfig`, `GlobalRestExceptionHandler`, squelette `frontend-csr/` (layout, routeur, thème, dictionnaires `fr/en/ar.json`, client HTTP `fetch`) | Aucune (aligné sur `contrat-api-rest.md` !) |

### Sprint 2 — Intégration Métier, SSR, REST/CSR & Sécurité
*(Après merge des PR #1 à #3 de Moataz sur `main`, chacun fait `git pull origin main` puis crée ses branches Sprint 2)*

| Membre | Branches | Tâches |
|---|---|---|
| **Moataz** | `feat/moataz-security-jwt` → PR #7<br>`feat/moataz-docker-compose` → PR #8 | `SecurityConfig` double chaîne (Stateful SSR + Stateless JWT), `JwtUtil`, `JwtAuthenticationFilter`, `Dockerfile`, `docker-compose.yml` (MySQL + Backend + CSR) |
| **Melek** | `feat/melek-ssr-admin` → PR #9<br>`feat/melek-ssr-enseignant` → PR #10<br>`feat/melek-ssr-etudiant` → PR #11 | Tous les contrôleurs MVC & vues Thymeleaf (CRUD paginé + filtres + validation + affectation + suivi + stats Chart.js + export PDF/CSV) |
| **Yassin** | `feat/yassin-rest-core` → PR #12<br>`feat/yassin-rest-suivi-stats` → PR #13<br>`feat/yassin-csr-app` → PR #14 | Tous les `@RestController` + Mappers + négociation JSON/XML + tests MockMvc + connexion complète `frontend-csr/` à `/api/v1/**` + `frontend-csr/Dockerfile` |

### Sprint 3 — Recette Globale, Rapport (15–20 p.) & Vidéo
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

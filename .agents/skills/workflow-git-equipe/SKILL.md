---
name: workflow-git-equipe
description: >-
  Procédure Git & GitHub étape par étape pour l'équipe de 3 (Moataz Triki, Melek Rekik,
  Yassin Abida) : création de branche, vérification architecturale et tests avant commit,
  ouverture de Pull Request, revue de code et résolution propre des conflits.
  À utiliser avant tout commit, push, merge ou ouverture de PR.
---

# Skill : Workflow Git & GitHub Automatisé (Groupe 1)

## Étapes obligatoires pour chaque tâche

1. **Vérifier son identité Git** (une seule fois par machine) :
   - Moataz : `git config user.name "Moataz Triki"` / `git config user.email "trikimoataz2@gmail.com"`
   - Melek : `git config user.name "Melek Rekik"` / `git config user.email "melekrekik90@gmail.com"`
   - Yassin : `git config user.name "Yassin Abida"` / `git config user.email "yassin.abida00@gmail.com"`
2. **Partir toujours d'un `main` à jour** :
   ```bash
   git checkout main
   git pull origin main
   git checkout -b feat/<prenom>-<nom-tache>
   ```
3. **Avant de commiter**, exécuter le script de vérification automatique :
   - Windows (PowerShell) : [verifier-projet.ps1](./scripts/verifier-projet.ps1)
   - macOS / Linux / Git Bash : [verifier-projet.sh](./scripts/verifier-projet.sh)
   - Il contrôle : la branche active (interdit de commiter directement sur `main`), l'absence de fichiers interdits (`Docs/`, `target/`, `.env`), la séparation des couches (aucun `Repository` dans `controller/`), et lance `mvn test`.
4. **Commiter en Conventional Commits** :
   ```bash
   git add <fichiers-de-mon-perimetre>
   git commit -m "feat(<scope>): <description claire>"
   ```
5. **Synchroniser avant Pull Request** :
   ```bash
   git fetch origin
   git merge origin/main
   mvn clean test
   git push -u origin feat/<prenom>-<nom-tache>
   ```
6. **Ouvrir une Pull Request sur GitHub** :
   - Remplir `.github/pull_request_template.md` et ajouter `Closes #<numero-issue>`.
   - **`@moatazz12` (Moataz Triki)** est assigné automatiquement en **seul Reviewer / Approbateur** via `.github/CODEOWNERS`.
   - Attendre que la CI GitHub Actions (`ci-maven.yml`) passe au vert et que **`@moatazz12` approuve et fusionne** la PR.

## Procédure de résolution de conflit (à documenter dans le Chapitre 5 du rapport)

1. Lancer `git fetch origin && git merge origin/main`.
2. Identifier les fichiers en conflit avec `git status`.
3. Ouvrir chaque fichier, conserver la fusion cohérente des deux modifications (supprimer les marqueurs `<<<<<<<`, `=======`, `>>>>>>>`).
4. Relancer `mvn clean test` pour prouver qu'aucune régression n'a été introduite.
5. Faire `git add <fichiers>` puis `git commit -m "chore(git): resoudre conflit de fusion avec main"` et `git push`.
6. Conserver une capture d'écran du conflit résolu et de la PR validée pour le rapport !

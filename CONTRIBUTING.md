# Guide de Contribution — Groupe 1 (IIT)

Ce dépôt suit un workflow collaboratif strict à trois (**Moataz Triki**, **Melek Rekik**, **Yassin Abida**) documenté dans le Chapitre 5 du rapport d'architecture.

## 1. Règles d'or (zéro conflit)
- **Ne jamais commiter ni pousser directement sur `main`** : toute modification passe par une branche dédiée (`feat/<prenom>-<sujet>`, `fix/<prenom>-<sujet>`, `docs/<prenom>-<sujet>`).
- **Respecter strictement son périmètre de fichiers** (contrôlé automatiquement par `.githooks/pre-commit`).
- **Toujours associer sa PR à une Issue GitHub** (`Closes #<numero>`).
- **Attendre CI verte + approbation exclusive de Moataz Triki (`@moatazz12`)** avant tout merge sur `main`.

## 2. Convention de Commits (Conventional Commits)
- `feat(<scope>): ...` — Nouvelle fonctionnalité
- `fix(<scope>): ...` — Correction de bug
- `test(<scope>): ...` — Tests JUnit 5 / `@DataJpaTest` / MockMvc
- `docs(<scope>): ...` — Documentation, UML, rapport
- `chore(<scope>): ...` — Maven, Docker, CI, configuration

## 3. Vérification obligatoire avant chaque push
- Windows (PowerShell) :
  ```powershell
  powershell -ExecutionPolicy Bypass -File .\.agents\skills\workflow-git-equipe\scripts\verifier-projet.ps1
  ```
- macOS / Linux / Git Bash :
  ```bash
  sh ./.agents/skills/workflow-git-equipe/scripts/verifier-projet.sh
  ```

## 4. Validation & Approbation des Pull Requests
- **Approbateur unique** : **Moataz Triki (`@moatazz12`)** relit, approuve et fusionne toutes les Pull Requests (appliqué automatiquement par `.github/CODEOWNERS` et la protection de la branche `main`).

# Guide de Contribution — Groupe 1 (IIT)

Ce dépôt suit un workflow collaboratif strict à trois (**Moataz Triki**, **Melek Rekik**, **Yassin Abida**) documenté dans le Chapitre 5 du rapport d'architecture.

## 1. Règles d'or
- **Ne jamais pousser directement sur `main`** : toute modification passe par une branche dédiée (`feat/<prenom>-<sujet>`, `fix/<prenom>-<sujet>`, `docs/<prenom>-<sujet>`).
- **Respecter son périmètre de fichiers** (voir `.github/CODEOWNERS` et `.agents/rules/architecture-et-regles.md`).
- **Toujours associer sa PR à une Issue GitHub** (`Closes #<numero>`).
- **Attendre CI verte + 1 approbation d'un coéquipier** avant de merger.

## 2. Convention de Commits (Conventional Commits)
- `feat(<scope>): ...` — Nouvelle fonctionnalité
- `fix(<scope>): ...` — Correction de bug
- `test(<scope>): ...` — Tests JUnit 5 / `@DataJpaTest` / MockMvc
- `docs(<scope>): ...` — Documentation, UML, rapport
- `chore(<scope>): ...` — Maven, Docker, CI, configuration

## 3. Vérification obligatoire avant chaque push
```powershell
powershell -ExecutionPolicy Bypass -File .\.agents\skills\workflow-git-equipe\scripts\verifier-projet.ps1
```

## 4. Qui relit qui ? (Revue croisée équilibrée)
- PRs de **Moataz (`@moatazz12`)** → relues par **Melek (`@melekrekik90`)** ou **Yassin (`@abida63`)**
- PRs de **Melek (`@melekrekik90`)** → relues par **Moataz (`@moatazz12`)** ou **Yassin (`@abida63`)**
- PRs de **Yassin (`@abida63`)** → relues par **Moataz (`@moatazz12`)** ou **Melek (`@melekrekik90`)**

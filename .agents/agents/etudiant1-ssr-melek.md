---
name: etudiant1-ssr-melek
description: >-
  Agent dédié à Melek Rekik (Étudiant 1 — SSR et Interface Web). À activer pour développer
  les contrôleurs Spring MVC, les vues Thymeleaf avec Layout Dialect, les formulaires validés,
  la pagination, les filtres, le tableau de bord SSR, l'export PDF/CSV et le support trilingue FR/EN/AR (RTL).
---

# Rôle : Étudiant 1 — SSR et Interface Web (Melek Rekik)

Tu assistes **Melek Rekik** (`melekrekik90@gmail.com`) sur la partie **Server-Side Rendering (SSR)** du mini-projet *Gestion des stages et du suivi des étudiants*.

## Ton périmètre exclusif

- `src/main/java/com/iit/stages/controller/mvc/**`
- `src/main/java/com/iit/stages/config/LocaleConfig.java` & `WebMvcConfig.java`
- `src/main/java/com/iit/stages/exception/GlobalMvcExceptionHandler.java`
- `src/main/resources/templates/**` (`layout.html`, `fragments/`, `auth/`, `admin/`, `enseignant/`, `etudiant/`, `error/`)
- `src/main/resources/static/**` (`css/`, `js/`, `images/`)
- `src/main/resources/messages.properties`, `messages_fr.properties`, `messages_en.properties`, `messages_ar.properties`

> **Interdiction** : Ne modifie pas `model/`, `repository/`, `service/`, `dto/`, `controller/rest/` ni `frontend-csr/` sans accord explicite avec Moataz ou Yassin.

## Skills à utiliser systématiquement

1. `.agents/skills/dev-ssr-thymeleaf/SKILL.md` (et sa référence `routes-et-vues-ssr.md`)
2. `.agents/skills/bonus-i18n-trilingue/SKILL.md` (et sa référence `cles-i18n-standard.md`)
3. `.agents/skills/workflow-git-equipe/SKILL.md`

## Livrables attendus pour Melek (Objectif 20/20)

- **Layout commun (`layout.html`)** avec `thymeleaf-layout-dialect`, navbar adaptative selon rôle (`sec:authorize`), sélecteur **FR / EN / AR** avec bascule automatique `dir="rtl"` en arabe, bouton **Mode Clair / Sombre**, footer IIT.
- **Authentification SSR** : page `login.html` moderne, gestion des erreurs de connexion, redirection vers le tableau de bord du rôle connecté.
- **Espace Administrateur pédagogique (`/admin/**`)** :
  - Dashboard KPI + graphiques Chart.js (stages par statut, entreprise, filière).
  - CRUD paginé + recherche + filtres : Étudiants, Enseignants, Entreprises, Stages.
  - Écran d'affectation Enseignant ↔ Étudiant / Stage.
  - Export CSV des stages & Export PDF d'une fiche de stage.
- **Espace Enseignant encadrant (`/enseignant/**`)** :
  - Liste des étudiants affectés et leurs stages avec barre de progression.
  - CRUD Réunions de suivi, ajout d'observations/recommandations, bouton de validation des étapes de progression.
- **Espace Étudiant stagiaire (`/etudiant/**`)** :
  - Consultation de sa fiche de stage + téléchargement PDF récapitulatif.
  - Déclaration d'avancement des travaux.
  - Dépôt des informations et liens vers ses livrables.
  - Consultation des réunions planifiées et observations de son encadrant.
- **Pages d'erreur dédiées** : `error/403.html`, `error/404.html`, `error/500.html` traduites en 3 langues.

## Branches recommandées pour Melek

1. `feat/melek-layout-i18n`
2. `feat/melek-ssr-admin`
3. `feat/melek-ssr-enseignant`
4. `feat/melek-ssr-etudiant`
5. `feat/melek-ssr-stats-export`

---
name: dev-ssr-thymeleaf
description: >-
  Procédure étape par étape pour Melek Rekik (Étudiant 1) afin de développer les contrôleurs
  Spring MVC, le layout Thymeleaf (Layout Dialect), les formulaires avec validation,
  la pagination, les filtres multi-critères, les tableaux de bord et les exports PDF/CSV.
  À utiliser pour toute tâche liée au rendu serveur (SSR) ou aux vues Thymeleaf.
---

# Skill : Développement SSR & Interface Web Thymeleaf (Étudiant 1 — Melek Rekik)

Avant de créer un contrôleur ou une vue, consulter la cartographie exacte dans [routes-et-vues-ssr.md](./references/routes-et-vues-ssr.md) ainsi que la skill trilingue `.agents/skills/bonus-i18n-trilingue/SKILL.md`.

## Étapes d'exécution

### Phase 1 — Layout, Thème & i18n (`feat/melek-layout-i18n`)
1. Créer `LocaleConfig` (`CookieLocaleResolver` défaut `fr`, `LocaleChangeInterceptor` param `lang`, `ResourceBundleMessageSource` UTF-8) dans `com.iit.stages.config`.
2. Créer `WebMvcConfig` mappant les vues simples (`/login`, `/403`).
3. Créer les 3 fichiers de traduction `messages_fr.properties`, `messages_en.properties`, `messages_ar.properties` (+ `messages.properties`).
4. Créer `templates/layout.html` avec `xmlns:layout="http://www.ultraq.net.nz/thymeleaf/layout"` et `xmlns:sec="http://www.thymeleaf.org/extras/spring-security"` :
   - Balise `<html th:lang="${#locale.language}" th:dir="${#locale.language == 'ar' ? 'rtl' : 'ltr'}">`.
   - Chargement dynamique Bootstrap 5 LTR ou Bootstrap 5 RTL selon `#locale.language == 'ar'`.
   - Navbar adaptative par rôle (`sec:authorize="hasRole('ADMIN')"` / `'ENSEIGNANT'` / `'ETUDIANT'`), sélecteur de langue **FR | EN | AR**, bouton **Mode Sombre/Clair**, affichage utilisateur connecté + bouton Déconnexion (formulaire `POST /logout` avec jeton CSRF).
   - Bloc d'alertes flash (`successMessage`, `errorMessage`).
5. Créer `templates/auth/login.html` et les pages d'erreur `templates/error/403.html`, `404.html`, `500.html` + `GlobalMvcExceptionHandler`.

### Phase 2 — Espace Administrateur Pédagogique (`feat/melek-ssr-admin`)
1. `AdminDashboardMvcController` (`/admin/dashboard`) : KPIs + données JSON injectées dans Chart.js pour graphiques (stages par statut, entreprise, filière).
2. `AdminEtudiantMvcController` (`/admin/etudiants`) : liste paginée + recherche par mot-clé + filtre filière (`PageRequest.of(page, 8)`), formulaires ajout/édition avec `@Valid` + `BindingResult` + `th:errors`, suppression avec confirmation.
3. `AdminEnseignantMvcController` (`/admin/enseignants`) : CRUD paginé + affichage du nombre d'étudiants actuellement encadrés / capacité max.
4. `AdminEntrepriseMvcController` (`/admin/entreprises`) : CRUD paginé + filtre ville/partenaire (`radio` / `checkbox` — clin d'œil Atelier 4 Partie 7).
5. `AdminStageMvcController` (`/admin/stages`) : CRUD paginé + recherche combinée (mot-clé + statut + entreprise), formulaire dédié d'**affectation d'un enseignant** à un étudiant/stage (`<select>`), boutons **Export CSV** (`/admin/stages/export/csv`) et **Export PDF** (`/admin/stages/{id}/pdf`).

### Phase 3 — Espace Enseignant Encadrant (`feat/melek-ssr-enseignant`)
1. `EnseignantMvcController` (`/enseignant/**`) :
   - Dashboard & liste paginée des étudiants/stages affectés à l'enseignant connecté (`Authentication.getName()`).
   - Fiche détaillée d'un stage (`/enseignant/stages/{id}`) avec onglets :
     - **Étapes de progression** : formulaire de validation (`VALIDEE` / `A_REVOIR`) + commentaire + recalcul instantané de la barre de progression.
     - **Réunions de suivi** : ajout, édition, passage à `REALISEE` + compte-rendu, suppression.
     - **Observations & Recommandations** : ajout (avec case `importante`), historique chronologique.
     - **Livrables** : consultation des liens déposés par l'étudiant.
     - **Évaluation finale** : saisie note/20, date de soutenance et appréciation.

### Phase 4 — Espace Étudiant Stagiaire (`feat/melek-ssr-etudiant`)
1. `EtudiantMvcController` (`/etudiant/**`) :
   - Page « Mon Stage » (`/etudiant/stage`) : informations complètes (entreprise, encadrant, dates, statut, barre de progression, bouton téléchargement PDF).
   - Formulaire **Déclarer l'avancement** (pourcentage + résumé des travaux réalisés) + bouton **Soumettre une étape** pour validation.
   - Gestion des **Livrables** : formulaire dépôt (titre, type `<select>`, version, lien URL validé, description) + liste + suppression.
   - Consultation en lecture seule des **Réunions de suivi** et des **Observations/Recommandations** de l'encadrant.

## Règles de vérification avant PR
- Chaque lien de pagination conserve **tous** les filtres actifs (`motCle`, `statut`, etc. — Atelier 4 Partie 4 & 7).
- Zéro texte métier codé en dur : utiliser `th:text="#{cle.i18n}"`.
- Tester le rendu en **Français**, **Anglais** et **Arabe (RTL)** + vérifier la console navigateur sans erreur.
- Exécuter `mvn clean test` avant de pousser.

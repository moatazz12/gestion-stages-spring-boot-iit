# Cartographie des Routes MVC & Vues Thymeleaf (SSR — Melek Rekik)

## 1. Routes Communes & Authentification

| Méthode & URL | Contrôleur | Template Thymeleaf | Rôle requis |
|---|---|---|---|
| `GET /` | `HomeMvcController` | Redirection selon rôle (`/dashboard` ou `/login`) | Public |
| `GET /login` | `WebMvcConfig` / `HomeMvcController` | `auth/login.html` | Public |
| `GET /dashboard` | `HomeMvcController` | Redirige vers `/admin/dashboard`, `/enseignant/dashboard` ou `/etudiant/stage` | Authentifié |
| `POST /logout` | Spring Security | Redirige `/login?logout` | Authentifié |

## 2. Espace Administrateur Pédagogique (`/admin/**` — `ROLE_ADMIN`)

| URL | Action | Template |
|---|---|---|
| `GET /admin/dashboard` | KPIs globaux + Graphiques Chart.js + stages sans encadrant | `admin/dashboard.html` |
| `GET /admin/etudiants` | Liste paginée + recherche `motCle` + filtre `filiere` | `admin/etudiants/list.html` |
| `GET /admin/etudiants/nouveau` & `POST /admin/etudiants/enregistrer` | Création étudiant (`@Valid`, `BindingResult`) | `admin/etudiants/form.html` |
| `GET /admin/etudiants/{id}/editer` & `POST /admin/etudiants/{id}/modifier` | Modification étudiant | `admin/etudiants/form.html` |
| `POST /admin/etudiants/{id}/supprimer` | Suppression étudiant + flash message | `redirect:/admin/etudiants` |
| `GET /admin/enseignants` (+ CRUD complet) | Gestion des enseignants encadrants | `admin/enseignants/list.html`, `form.html` |
| `GET /admin/entreprises` (+ CRUD complet) | Gestion des entreprises d'accueil | `admin/entreprises/list.html`, `form.html` |
| `GET /admin/stages` | Liste paginée + filtres `motCle`, `statut`, `entrepriseId` | `admin/stages/list.html` |
| `GET /admin/stages/nouveau` & `POST /admin/stages/enregistrer` | Création d'un stage | `admin/stages/form.html` |
| `GET /admin/stages/{id}/affecter` & `POST /admin/stages/{id}/affecter` | Affectation d'un enseignant encadrant à un étudiant | `admin/stages/affectation.html` |
| `GET /admin/stages/{id}` | Détail complet d'un stage (suivi, étapes, réunions, livrables) | `admin/stages/detail.html` |
| `GET /admin/stages/export/csv` | Téléchargement CSV des stages | Flux binaire `text/csv` |
| `GET /admin/stages/{id}/pdf` | Téléchargement Fiche/Attestation PDF | Flux binaire `application/pdf` |

## 3. Espace Enseignant Encadrant (`/enseignant/**` — `ROLE_ENSEIGNANT`)

| URL | Action | Template |
|---|---|---|
| `GET /enseignant/dashboard` | Vue synthèse des étudiants affectés + prochaines réunions | `enseignant/dashboard.html` |
| `GET /enseignant/stages/{id}` | Espace de suivi complet du stage d'un étudiant | `enseignant/stage-suivi.html` |
| `POST /enseignant/stages/{id}/reunions` | Créer / modifier une réunion de suivi | `redirect:/enseignant/stages/{id}` |
| `POST /enseignant/reunions/{reunionId}/supprimer` | Supprimer une réunion | `redirect:/enseignant/stages/{stageId}` |
| `POST /enseignant/stages/{id}/observations` | Ajouter une observation / recommandation | `redirect:/enseignant/stages/{id}` |
| `POST /enseignant/etapes/{etapeId}/valider` | Valider (`VALIDEE`) ou demander révision (`A_REVOIR`) | `redirect:/enseignant/stages/{stageId}` |
| `POST /enseignant/stages/{id}/evaluation` | Enregistrer l'évaluation finale (note, appréciation, date) | `redirect:/enseignant/stages/{id}` |

## 4. Espace Étudiant Stagiaire (`/etudiant/**` — `ROLE_ETUDIANT`)

| URL | Action | Template |
|---|---|---|
| `GET /etudiant/stage` | Tableau de bord de son stage (infos, progression, réunions, observations) | `etudiant/mon-stage.html` |
| `POST /etudiant/stage/avancement` | Déclarer l'avancement des travaux (`%` + commentaire) | `redirect:/etudiant/stage` |
| `POST /etudiant/etapes/{etapeId}/soumettre` | Soumettre une étape pour validation par l'encadrant | `redirect:/etudiant/stage` |
| `POST /etudiant/stage/livrables` | Déposer un nouveau livrable (titre, type, lien, version) | `redirect:/etudiant/stage` |
| `POST /etudiant/livrables/{livrableId}/supprimer` | Retirer un de ses livrables | `redirect:/etudiant/stage` |
| `GET /etudiant/stage/pdf` | Télécharger sa fiche récapitulative de stage en PDF | Flux binaire `application/pdf` |

## 5. Conventions Templates & Fragments (`src/main/resources/templates/`)

```text
templates/
├── layout.html                  # Layout principal (navbar, sélecteur FR/EN/AR, dark mode, flash, footer)
├── fragments/
│   ├── navbar.html
│   ├── pagination.html          # Fragment réutilisable conservant motCle et filtres
│   └── alerts.html
├── auth/login.html
├── admin/...
├── enseignant/...
├── etudiant/...
└── error/
    ├── 403.html
    ├── 404.html
    └── 500.html
```

# Contrat de l'API REST (`/api/v1/**`) — Yassin Abida (Étudiant 2)

Toutes les réponses sont en **JSON** (`application/json`) par défaut ; les endpoints de lecture marqués `(JSON/XML)` supportent également `Accept: application/xml` (Atelier 5).

## 1. Authentification Stateless JWT (`/api/v1/auth`)

| Verbe | Endpoint | Accès | Corps / Réponse |
|---|---|---|---|
| `POST` | `/api/v1/auth/login` | Public | Req: `{ "email", "motDePasse" }` → `200 OK`: `{ "token", "type": "Bearer", "expiresIn", "user": { id, nom, prenom, email, roles } }` |
| `GET` | `/api/v1/auth/me` | Authentifié | `200 OK`: `UserInfoDTO` de l'utilisateur courant |

## 2. Ressources Administratives (`ROLE_ADMIN` en écriture)

### Étudiants (`/api/v1/etudiants`)
- `GET /api/v1/etudiants?page=0&size=8&motCle=&filiere=` → `200 OK` `PageResponseDTO<EtudiantResponseDTO>` (`ADMIN`, `ENSEIGNANT`)
- `GET /api/v1/etudiants/{id}` → `200 OK` `EtudiantResponseDTO`
- `POST /api/v1/etudiants` → `201 Created` (`ADMIN`)
- `PUT /api/v1/etudiants/{id}` → `200 OK` (`ADMIN`)
- `DELETE /api/v1/etudiants/{id}` → `204 No Content` (`ADMIN`)

### Enseignants (`/api/v1/enseignants`)
- `GET /api/v1/enseignants?page=0&size=8&motCle=&specialite=` → `200 OK` `PageResponseDTO<EnseignantResponseDTO>`
- `GET /api/v1/enseignants/{id}` → `200 OK`
- `POST /api/v1/enseignants` → `201 Created` (`ADMIN`)
- `PUT /api/v1/enseignants/{id}` → `200 OK` (`ADMIN`)
- `DELETE /api/v1/enseignants/{id}` → `204 No Content` (`ADMIN`)

### Entreprises (`/api/v1/entreprises`)
- `GET /api/v1/entreprises?page=0&size=8&motCle=&ville=` → `200 OK` `PageResponseDTO<EntrepriseResponseDTO>`
- `GET /api/v1/entreprises/{id}` → `200 OK`
- `POST /api/v1/entreprises` → `201 Created` (`ADMIN`)
- `PUT /api/v1/entreprises/{id}` → `200 OK` (`ADMIN`)
- `DELETE /api/v1/entreprises/{id}` → `204 No Content` (`ADMIN`)

## 3. Stages & Affectations (`/api/v1/stages`)

| Verbe | Endpoint | Rôles | Description |
|---|---|---|---|
| `GET` | `/api/v1/stages?page=0&size=8&motCle=&statut=&entrepriseId=` | `ADMIN` | Liste paginée filtrée `(JSON/XML)` |
| `GET` | `/api/v1/stages/mes-etudiants` | `ENSEIGNANT` | Stages des étudiants affectés à l'encadrant connecté |
| `GET` | `/api/v1/stages/mon-stage` | `ETUDIANT` | Stage actif de l'étudiant connecté |
| `GET` | `/api/v1/stages/{id}` | `ADMIN`, encadrant concerné, étudiant concerné | Détail complet d'un stage `(JSON/XML)` |
| `POST` | `/api/v1/stages` | `ADMIN` | Créer un stage (génère auto les 5 étapes) → `201 Created` |
| `PUT` | `/api/v1/stages/{id}` | `ADMIN` | Modifier un stage → `200 OK` |
| `DELETE` | `/api/v1/stages/{id}` | `ADMIN` | Supprimer un stage → `204 No Content` |
| `PATCH` | `/api/v1/stages/{id}/affectation` | `ADMIN` | Req: `{ "enseignantId": 2 }` → affecte l'encadrant |
| `PATCH` | `/api/v1/stages/{id}/avancement` | `ETUDIANT` | Req: `{ "pourcentage": 60, "commentaire": "..." }` → déclare l'avancement |

## 4. Suivi de Stage (Étapes, Réunions, Observations, Livrables, Évaluation)

| Verbe | Endpoint | Rôles | Description |
|---|---|---|---|
| `GET` | `/api/v1/stages/{stageId}/etapes` | Authentifié (autorisé) | Liste ordonnée des étapes |
| `PATCH` | `/api/v1/etapes/{etapeId}/soumettre` | `ETUDIANT` | Soumet l'étape pour validation |
| `PATCH` | `/api/v1/etapes/{etapeId}/valider` | `ENSEIGNANT` | Req: `{ "statut": "VALIDEE"\|"A_REVOIR", "commentaire": "..." }` |
| `GET` | `/api/v1/stages/{stageId}/reunions` | Authentifié (autorisé) | Liste des réunions de suivi |
| `POST` | `/api/v1/stages/{stageId}/reunions` | `ENSEIGNANT` | Planifier une réunion → `201 Created` |
| `PUT` | `/api/v1/reunions/{id}` | `ENSEIGNANT` | Modifier / ajouter compte-rendu → `200 OK` |
| `DELETE` | `/api/v1/reunions/{id}` | `ENSEIGNANT` | Supprimer une réunion → `204 No Content` |
| `GET` | `/api/v1/stages/{stageId}/observations` | Authentifié (autorisé) | Consulter observations et recommandations |
| `POST` | `/api/v1/stages/{stageId}/observations` | `ENSEIGNANT` | Ajouter une observation/recommandation → `201 Created` |
| `DELETE` | `/api/v1/observations/{id}` | `ENSEIGNANT` | Supprimer une observation → `204 No Content` |
| `GET` | `/api/v1/stages/{stageId}/livrables` | Authentifié (autorisé) | Liste des livrables déposés |
| `POST` | `/api/v1/stages/{stageId}/livrables` | `ETUDIANT` | Déposer infos / lien livrable → `201 Created` |
| `DELETE` | `/api/v1/livrables/{id}` | `ETUDIANT`, `ADMIN` | Supprimer un livrable → `204 No Content` |
| `PUT` | `/api/v1/stages/{stageId}/evaluation` | `ENSEIGNANT`, `ADMIN` | Enregistrer l'évaluation finale (`1-1`) |

## 5. Statistiques (`/api/v1/statistiques`)
- `GET /api/v1/statistiques` (`ADMIN`) → `200 OK` :
```json
{
  "totalEtudiants": 25,
  "totalEnseignants": 6,
  "totalEntreprises": 12,
  "totalStages": 20,
  "stagesSansEncadrant": 2,
  "progressionMoyenne": 64.5,
  "stagesParStatut": { "EN_ATTENTE": 2, "EN_COURS": 12, "VALIDE": 4, "TERMINE": 2 },
  "stagesParEntreprise": { "Vermeg": 4, "Telnet": 3, "Sofrecom": 3 },
  "stagesParFiliere": { "Génie Logiciel": 12, "Data Science": 8 }
}
```

## 6. Format Uniforme d'Erreur REST (`ApiErrorDTO`)
```json
{
  "timestamp": "2026-11-24T10:15:30",
  "status": 400,
  "error": "Bad Request",
  "message": "Erreur de validation des données saisies",
  "path": "/api/v1/stages",
  "fieldErrors": {
    "titre": "Le titre du stage est obligatoire"
  }
}
```

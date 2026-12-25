# Dossier de Recette Globale E2E & Preuve de Résolution de Conflit Git — Issue #16

> **Projet** : Gestion des Stages et du Suivi des Étudiants — Groupe 1 (IIT 2026/2027)  
> **Module** : Architectures logicielles évoluées : Framework Spring — **M. Mohamed Zayeni**  
> **Équipe** : Moataz Triki (`@moatazz12`), Melek Rekik (`@melekrekik90`), Yassin Abida (`@abida63`)  
> **Date de recette** : 25 décembre 2026  
> **Environnement** : Stack Docker Compose (`stages-mysql` `:3307`, `stages-backend` `:8081`, `stages-frontend-csr` `:3001`)

---

## 1. Matrice Complète de Recette Globale E2E (`49 / 49 PASS`)

| Groupe | Scénario vérifié | Attendu | Résultat obtenu | Statut |
|---|---|---|---|---|
| **Docker** | `docker compose config --quiet` | Exit `0` | Exit `0` | PASS |
| **Docker** | 3 conteneurs actifs et healthy | `3` services | `stages-mysql`, `stages-backend`, `stages-frontend-csr` | PASS |
| **SSR i18n** | `GET /login?lang=fr` | `200` + `dir="ltr"` | `200`, `ltr=True` | PASS |
| **SSR i18n** | `GET /login?lang=en` | `200` | `200` | PASS |
| **SSR i18n** | `GET /login?lang=ar` | `200` + `dir="rtl"` + `bootstrap.rtl` | `200`, `rtl=True`, `brtl=True` | PASS |
| **SSR Auth** | `GET /register` | `200` | `200` | PASS |
| **SSR Auth** | `GET /admin/dashboard` sans session | `302` → `/login` | `302` | PASS |
| **SSR Admin** | `/admin/dashboard`, `/admin/stages`, `/admin/etudiants`, `/admin/enseignants`, `/admin/entreprises` | `200` (5/5) | `200` (5/5) | PASS |
| **SSR Admin** | `GET /admin/exports/stages.xlsx` | `200` + magic `PK` | `200`, `PK`, `5 742` octets | PASS |
| **SSR Admin** | `GET /admin/exports/stages/1/pdf` | `200` + 1 page + nom étudiant | `200`, `1 page`, `fiche-stage-1-Moataz_Triki.pdf` | PASS |
| **SSR RBAC** | Admin → `GET /etudiant/dashboard` | `403` | `403` | PASS |
| **SSR Enseignant** | `GET /enseignant/dashboard`, `GET /enseignant/stages/1` | `200` (2/2) | `200` (2/2) | PASS |
| **SSR Enseignant** | `GET /enseignant/stages/1/pdf` | `200` + 1 page | `200`, `1 page` | PASS |
| **SSR IDOR** | Enseignant (`zayani`) → stage 2 PDF (non encadré) | `403` | `403` | PASS |
| **SSR RBAC** | Enseignant → `GET /admin/dashboard` | `403` | `403` | PASS |
| **SSR Étudiant** | `GET /etudiant/dashboard` | `200` | `200` | PASS |
| **SSR Étudiant** | `GET /etudiant/stages/1/pdf` | `200` + 1 page | `200`, `1 page` | PASS |
| **SSR IDOR** | Étudiant (`moataz`) → stage 2 PDF (autre étudiant) | `403` | `403` | PASS |
| **SSR RBAC** | Étudiant → `GET /admin/dashboard` | `403` | `403` | PASS |
| **Swagger** | `GET /swagger-ui/index.html` | `200` | `200` | PASS |
| **Swagger** | `GET /v3/api-docs` | `200` + ≥ 30 endpoints | `35` routes OpenAPI documentées | PASS |
| **REST Auth** | `GET /api/v1/stages` sans JWT | `401` JSON | `401` | PASS |
| **REST Auth** | `POST /api/v1/auth/login` (Admin, Enseignant, Étudiant) | 3 tokens JWT | OK (3/3) | PASS |
| **REST Auth** | `GET /api/v1/auth/me` (3 acteurs) | `200` (3/3) | `200` (3/3) | PASS |
| **REST Format** | `GET /api/v1/stages?page=0&size=2` (`Accept: application/json`) | `200` JSON | `200`, `application/json` | PASS |
| **REST Format** | `GET /api/v1/stages?page=0&size=2` (`Accept: application/xml`) | `200` XML | `200`, `application/xml` | PASS |
| **REST Admin** | `GET /api/v1/statistiques` (ADMIN) | `200` | `200` | PASS |
| **REST RBAC** | `GET /api/v1/statistiques` (ÉTU) | `403` | `403` | PASS |
| **REST Admin** | `GET /api/v1/exports/stages.xlsx` (ADMIN) | `200` + `PK` | `200`, `PK` | PASS |
| **REST RBAC** | `GET /api/v1/exports/stages.xlsx` (ÉTU) | `403` | `403` | PASS |
| **REST Admin** | `GET /api/v1/exports/stages/1/pdf` (ADMIN) | `200` + 1 page | `200`, `1 page` | PASS |
| **REST IDOR** | `GET /api/v1/exports/stages/2/pdf` (ÉTU & ENS non affecté) | `403` (2/2) | `403` (2/2) | PASS |
| **REST Étudiant** | `GET /stages/mon-stage` + `/etapes` + `/livrables` + `/reunions` + `/observations` | `200` + 5 étapes | `id=1`, `etapes=5`, `liv=2`, `reu=1`, `obs=2` | PASS |
| **REST Enseignant** | `GET /stages/mes-etudiants` + `GET /reunions/prochaines` | `200` | `stagiaires=2`, `reunions=1` | PASS |
| **CSR** | `GET http://localhost:3001/` (`index.html?v=12`) | `200` + `?v=12` | `200`, `v12=True` | PASS |
| **CSR i18n** | `GET /locales/{fr,en,ar}.json` | `200` (3/3) | `200` (3/3) | PASS |
| **CSR Proxy Nginx** | `POST /api/v1/auth/login` via `:3001` | `200` | `200` | PASS |
| **CSR Proxy Nginx** | `GET /api/v1/exports/stages.xlsx` via `:3001` | `200` | `200` | PASS |
| **CSR Proxy Nginx** | `GET /api/v1/exports/stages/1/pdf` via `:3001` | `200` | `200` | PASS |

**Total vérifié : `49 / 49 PASS` (`0 FAIL`).**  
**Parité i18n** : CSR **`195/195/195`** et SSR **`171/171/171/171`** (`0` référence manquante, `0` clé inutilisée).  
**Fiches PDF** : **7 / 7 stages** vérifiés en live (`1 page A4 exacte`, nom d'étudiant dynamique dans le nom de fichier, barre `100 %` verte pleine largeur).

---

## 2. Bilan CI GitHub Actions & Historique des Pull Requests Mergées

### Dernières exécutions CI sur `main` (3/3 jobs `success`, `0` annotation)
- `51823880775` — `6dbb2f5` — `PR #53` (`chore/audit-cleanup-defense-ready`) → `success`
- `51820971011` — `99a4cc8` — `PR #52` (`feat/ssr-green-progress-pdf-balance`) → `success`
- `51818438645` — `68eb902` — `PR #51` (`feat/excel-export-pdf-newtab`) → `success`
- `51815670946` — `38462c3` — `PR #50` (`feat/pdf-single-page-csr-exports`) → `success`
- `51813128892` — `1f29702` — `PR #49` (`feat/polish-pdf-csv-exports`) → `success`

> **Tests automatisés CI & locaux** : `mvn clean test` → **37 / 37 tests JUnit 5 PASSED**, `0` warning de compilation.

### Répartition des Pull Requests mergées sur `main` (35 PRs : `#19` à `#53`)
- **Melek Rekik (`@melekrekik90` — Étudiant 1 : SSR & Interface Web)** :
  - `PR #27` (`#4`) : layout Thymeleaf trilingue FR/EN/AR, login et pages d'erreur
  - `PR #28` (`#8`) : dashboard Admin Chart.js, CRUD paginés, affectation et exports
  - `PR #29` (`#9`) : dashboard Enseignant, étapes, réunions, observations, évaluation
  - `PR #31` (`#10`) : espace Étudiant, fiche PDF, avancement, étapes, livrables, i18n
- **Yassin Abida (`@abida63` — Étudiant 2 : API REST & CSR)** :
  - `PR #25` (`#5`) : DTOs, `GlobalRestExceptionHandler` et `OpenApiConfig`
  - `PR #26` (`#6`) : squelette `frontend-csr`, `ApiClient` JWT, i18n RTL et thème
  - `PR #30` (`#11`) : auth JWT, mappers et contrôleurs REST core JSON/XML
  - `PR #32` (`#12`) : contrôleurs REST suivi de stage, statistiques et tests MockMvc
  - `PR #33` (`#13`) : écrans Admin, Enseignant et Étudiant connectés à l'API REST JWT
  - `PR #34` (`#14`) : conteneurisation `frontend-csr` (Dockerfile + Nginx)
- **Moataz Triki (`@moatazz12` — Étudiant 3 : Métier, Persistance, Sécurité, Docker & Intégration)** :
  - `PR #19`–`PR #24` : modèle JPA (`JOINED`), repositories + `@DataJpaTest`, services métier + `DataInitializer`, Spring Security duale Stateful/JWT, Dockerfile backend + Docker Compose
  - `PR #35` (`#15`) : stack Docker Compose 3 services avec healthchecks
  - `PR #36`–`PR #53` : correctifs CORS/Nginx, polish UI/UX SSR & CSR, vidéo IIT, verrouillage sans encadrant, livrables multipart versionnés, note d'avancement étudiant, PDF officiel 1 page A4 dynamique, export Excel `.xlsx` (Apache POI), barres vertes SSR et audit/nettoyage final.

---

## 3. Preuve Authentique de Résolution d'un Conflit Git Réel (Chapitre 5)

Un conflit réel a été provoqué volontairement entre deux branches modifiant simultanément la section **« 4. Synthèse d'intégration & jalon M4 »** de `rapport/recette-e2e.md` :
- `qa/moataz-recette-e2e` (commit `f5fa89c`) : mise à jour côté **Backend / Docker / Exports**.
- `qa/moataz-conflit-demo` (commit `030c618`) : mise à jour concurrente côté **SSR / CSR / i18n**.

### Commande déclenchant le conflit et sortie exacte
```text
$ git merge qa/moataz-conflit-demo
Auto-merging rapport/recette-e2e.md
CONFLICT (content): Merge conflict in rapport/recette-e2e.md
Automatic merge failed; fix conflicts and then commit the result.
```

### Sortie exacte de `git status`
```text
On branch qa/moataz-recette-e2e
You have unmerged paths.
  (fix conflicts and run "git commit")
  (use "git merge --abort" to abort the merge)

Unmerged paths:
  (use "git add <file>..." to mark resolution)
	both modified:   rapport/recette-e2e.md

no changes added to commit (use "git add" and/or "git commit -a")
```

### Marqueurs de conflit exacts observés dans `rapport/recette-e2e.md`
```markdown
## 4. Synthèse d'intégration & jalon M4
<<<<<<< HEAD
- Statut global : Stack Docker (MySQL 8 + Backend Spring Boot + CSR Nginx), API REST JWT/XML et exports Excel/PDF validés par Moataz Triki.
- Prochaine étape : archiver la preuve CI/PR et démarrer les Issues #17 (UML + Rapport) et #18 (Vidéo).
=======
- Statut global : Recette SSR Thymeleaf (:8081) et CSR Nginx (:3001) validée en FR, EN et AR (RTL) par Melek Rekik et Yassin Abida.
- Prochaine étape : figer les captures d'écran des deux interfaces pour le Chapitre 5 du rapport.
>>>>>>> qa/moataz-conflit-demo
```

### Stratégie de résolution appliquée
Les deux contributions étant complémentaires, elles ont été **fusionnées manuellement** dans la section 4 ci-dessous (aucune perte de travail), puis indexées (`git add rapport/recette-e2e.md`) et validées par un commit de merge conforme aux Conventional Commits (`docs(qa): resolution du conflit de synthese recette E2E`).

---

## 4. Synthèse d'intégration & jalon M4
- **Statut global (contributions fusionnées des 3 membres)** :
  - **SSR Thymeleaf (`:8081`) et CSR Nginx (`:3001`)** validés en **FR, EN et AR (RTL)** (Melek Rekik & Yassin Abida).
  - **Stack Docker (MySQL 8 + Backend Spring Boot + CSR Nginx)**, **API REST JWT / XML / Swagger** et **exports Excel (`.xlsx`) & PDF 1 page A4 dynamique** validés (Moataz Triki).
- **Prochaine étape** : archiver les captures d'écran ci-dessous pour le Chapitre 5, puis exécuter les **Issues `#17` (8 diagrammes UML + rapport 15–20 p.)** et **`#18` (script & vidéo 5–7 min)**.

### Checklist des captures d'écran à archiver pour le Chapitre 5
- [ ] SSR (`:8081`) : Login + Dashboards Admin (Chart.js), Enseignant, Étudiant (barres vertes) + bascule **AR (RTL)**.
- [ ] CSR (`:3001`) : Dashboards Admin (Excel), Enseignant, Étudiant (PDF nouvel onglet) + bascule **AR (RTL)**.
- [ ] Swagger UI (`:8081/swagger-ui.html`) montrant les `35` routes OpenAPI + un appel authentifié JWT (`200`).
- [ ] Exports : fichier `stages-iit.xlsx` ouvert dans Excel + fiche `fiche-stage-1-Moataz_Triki.pdf` (1 page A4).
- [ ] GitHub : onglet **Actions** (3/3 jobs verts), liste des **Pull Requests** mergées (`#19`–`#53`), **Kanban GitHub Projects** et **graphe Git** ci-dessous.

### Graphe Git réel après résolution (`git log --graph --oneline -n 6`)
```text
*   bf34b8c docs(qa): resolution du conflit de synthese recette E2E
|\  
| * 030c618 docs(qa): mise a jour concurrente synthese recette
* | f5fa89c docs(qa): mise a jour integration backend et docker
|/  
* e5c55d5 docs(qa): initialisation du dossier de recette E2E
*   6dbb2f5 Merge pull request #53 from moatazz12/chore/audit-cleanup-defense-ready
|\  
| * acdb019 chore(audit): nettoyage fichiers inutilises, cles i18n mortes et README
|/  
```

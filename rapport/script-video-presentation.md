# Script de la Vidéo de Présentation & Guide de Soutenance (Issue #18)

**Projet** : Gestion des Stages et du Suivi des Étudiants — Plateforme Spring Boot Multi-Couches (SSR, API REST / CSR & Docker)
**Établissement** : Institut International de Technologie de Sfax (IIT) — **3ème année GLID, Groupe 3 (Option IA Générative)** — Année 2026–2027
**Encadrant** : **M. Mohamed Zayeni**
**Équipe** : **Moataz Triki** (`@moatazz12`), **Melek Rekik** (`@melekrekik90`), **Yassin Abida** (`@abida63`)
**Durée cible** : **6 min 20 s** *(strictement dans la fenêtre 5 à 7 minutes)*

---

## 1. Checklist de Préparation Avant Tournage (à faire 10 min avant)

### A. Démarrer la stack Docker & vérifier la santé
```powershell
docker compose up -d
docker compose ps
```
Vérifier que les 3 conteneurs sont **`Up`** et **`healthy`** :
- `stages-mysql` (`3307 -> 3306` ou port configuré)
- `stages-backend` (`8080 -> 8080`, ou `8081` si `BACKEND_HOST_PORT=8081`)
- `stages-frontend-csr` (`3000 -> 80`, ou `3001` si `FRONTEND_HOST_PORT=3001`)

> **Astuce** : si vous tournez sur votre machine où les ports sont `8081` / `3001`, remplacez simplement `8080` → `8081` et `3000` → `3001` dans les URLs ci-dessous.

### B. Préparer les onglets du navigateur dans l'ordre exact
| Onglet | URL | Rôle dans la vidéo |
|---|---|---|
| **1** | `http://localhost:8080/login?lang=fr` | Démo SSR Thymeleaf (Melek) |
| **2** | `http://localhost:8080/swagger-ui.html` | Démo OpenAPI 3 / 35 routes (Yassin) |
| **3** | `http://localhost:3000/` | Démo CSR Nginx + JWT (Yassin) |
| **4** | `https://github.com/moatazz12/gestion-stages-spring-boot-iit/pulls?page=2&q=is%3Apr+is%3Aclosed` | Bilan collaboratif PRs `#21`–`#30` (Moataz) |
| **5** | `https://github.com/moatazz12/gestion-stages-spring-boot-iit/actions?page=3` | CI GitHub Actions 3/3 verte (Moataz) |

### C. Préparer le terminal PowerShell & l'IDE
- Fenêtre IDE ouverte sur `src/main/java/com/iit/stages/model/Utilisateur.java` et `src/main/java/com/iit/stages/security/SecurityConfig.java` (zoom police `140 %`).
- Terminal PowerShell prêt à la racine du dépôt (`C:\...\Mini_projet_Spring_Boot`), texte agrandi (`Ctrl + Molette`).
- **Réglages OBS Studio / Loom** : résolution **`1920×1080` (1080p)**, **`30 fps`**, notifications Windows désactivées (*Ne pas déranger*), micro testé avant le tournage.

### D. Identifiants de démonstration réels (`DataInitializer.java`)
| Rôle | Adresse e-mail | Mot de passe | État initial |
|---|---|---|---|
| **Administrateur** | `admin@iit.tn` | `Admin123!` | Accès global, statistiques & exports Excel/PDF |
| **Enseignant** | `mohamed.zayani@iit.tn` | `Enseignant123!` | 2 stagiaires affectés |
| **Étudiant** | `moataz.triki@iit.tn` | `Etudiant123!` | Stage en cours (**40 %**), livrables versionnés |

---

## 2. Conducteur Minuté (00:00 → 06:20)

| Séquence | Timing | Durée | Intervenant | Sujet principal |
|---|---|---|---|---|
| **1** | `00:00 – 00:50` | 50 s | **Moataz Triki** | Introduction, architecture & Docker |
| **2** | `00:50 – 02:15` | 1 min 25 s | **Moataz Triki** | JPA `JOINED`, services, sécurité duale & tests |
| **3** | `02:15 – 04:00` | 1 min 45 s | **Melek Rekik** | Démo SSR Thymeleaf, FR/EN/AR RTL, Excel & PDF |
| **4** | `04:00 – 05:35` | 1 min 35 s | **Yassin Abida** | Swagger UI, JSON/XML & Démo CSR JWT |
| **5** | `05:35 – 06:20` | 45 s | **Moataz Triki** | Bilan GitHub, CI 3/3, SOLID & conclusion |

---

### Séquence 1 (`00:00 – 00:50`) — Introduction & Docker *(Moataz Triki)*

**À l'écran** :
1. `00:00` : Page de garde du rapport PDF (titre, équipe, QR code GitHub) pendant 5 s.
2. `00:15` : Bascule sur le diagramme de déploiement Docker (`rapport/uml/06-diagramme-deploiement.png`).
3. `00:32` : Bascule sur PowerShell → exécuter `docker compose ps` (montrer les 3 conteneurs `healthy`).

**Texte à dire (naturel et posé)** :
> « Bonjour Monsieur Zayeni, bonjour à tous. Nous sommes Moataz Triki, Melek Rekik et Yassin Abida, étudiants en 3ème année GLID, Groupe 3, option IA Générative à l'IIT Sfax. Nous vous présentons notre mini-projet Spring Boot : une plateforme unifiée de gestion des stages et du suivi des étudiants.
>
> Notre architecture repose sur un cœur métier Spring Boot 3.5.5 et Java 21 partagé entre deux interfaces web complètes : un portail Server-Side Rendering avec Thymeleaf, et une application Client-Side Rendering servie par Nginx via une API REST sécurisée par JWT.
>
> Comme vous le voyez ici avec `docker compose ps`, toute la stack démarre en une seule commande sur trois conteneurs sains : MySQL 8.0, le backend Spring Boot exécuté sous un utilisateur non-root, et le serveur Nginx pour le client CSR. »

---

### Séquence 2 (`00:50 – 02:15`) — Modèle JPA, Architecture, Sécurité & Tests *(Moataz Triki)*

**À l'écran** :
1. `00:50` : Afficher `rapport/uml/03-diagramme-classes-model.png` (pointer `Utilisateur` → `Administrateur`/`Enseignant`/`Etudiant`, puis `Stage` et ses relations 1-N et 1-1).
2. `01:15` : Montrer rapidement `Utilisateur.java` (`@Inheritance(strategy = InheritanceType.JOINED)`), puis `SecurityConfig.java` (`@Order(1)` JWT / `@Order(2)` CSRF).
3. `01:42` : Terminal PowerShell → exécuter `mvn test` *(ou montrer le résultat déjà exécuté `Tests run: 37, Failures: 0, Errors: 0` pour ne pas perdre de temps au montage)*.

**Texte à dire** :
> « Sur la partie métier et persistance, nous avons modélisé 12 entités JPA avec un héritage `JOINED` autour de la classe abstraite `Utilisateur` : cela évite les colonnes nulles de `SINGLE_TABLE` tout en gardant des requêtes propres. L'entité centrale `Stage` compose automatiquement 5 étapes ordonnées, les réunions, les observations, les livrables versionnés et une évaluation finale en relation 1-1.
>
> Côté architecture, aucun contrôleur n'injecte directement de repository : tout passe par nos 7 interfaces `I*Service` avec injection par constructeur. Toutes les règles métier — capacité d'encadrement, dépôt de livrable bloqué sans encadrant, validation séquentielle, et évaluation débloquée à 100 % avec délai de 7 jours — vivent exclusivement dans la couche service.
>
> La sécurité suit deux chaînes `SecurityFilterChain` : `@Order(1)` sans état en JWT HMAC-SHA256 pour l'API REST, et `@Order(2)` avec session HTTP et protection CSRF pour le portail SSR.
>
> Enfin, nos 11 classes de tests JUnit 5 — persistance H2, services Mockito, sécurité et intégration MockMvc — passent à 37 sur 37 sans aucune erreur. Je laisse maintenant la parole à Melek pour le portail SSR. »

---

### Séquence 3 (`02:15 – 04:00`) — Portail SSR Thymeleaf, Trilingue & Exports *(Melek Rekik)*

**À l'écran** *(Onglet 1)* :
1. `02:15` : Page `/login` avec la vidéo IIT plein écran → se connecter en **Admin** (`admin@iit.tn` / `Admin123!`).
2. `02:30` : Montrer le **Dashboard Admin** (KPIs + graphiques Chart.js) → onglet **Stages** → cliquer sur **Exporter Excel**.
3. `02:55` : Cliquer sur le sélecteur de langue **`FR → EN → العربية`** (montrer la bascule immédiate **`dir="rtl"`**).
4. `03:15` : Revenir en `FR`, se déconnecter → se connecter en **Enseignant** (`mohamed.zayani@iit.tn` / `Enseignant123!`) → ouvrir le stage de Moataz Triki (étapes, réunions, observations).
5. `03:38` : Se déconnecter → se connecter en **Étudiant** (`moataz.triki@iit.tn` / `Etudiant123!`) → montrer la barre de progression verte (`40 %`), la note d'avancement, le dépôt de livrable → cliquer sur **Télécharger Fiche PDF** (nouvel onglet : fiche A4 **1 seule page** équilibrée).

**Texte à dire** :
> « Merci Moataz. Voici le portail SSR développé avec Spring MVC, Thymeleaf Layout Dialect et Bootstrap 5. La page de connexion intègre l'identité visuelle de l'IIT ainsi qu'un onglet d'inscription restreint au domaine `@iit.tn`.
>
> En tant qu'administrateur, j'accède au tableau de bord statistique animé par Chart.js et à la gestion paginée avec recherche multi-critères. En un clic, j'exporte la liste complète au format Microsoft Excel `.xlsx` via Apache POI. Les 171 clés de traduction assurent un support trilingue complet Français, Anglais et Arabe, avec bascule automatique droite-à-gauche RTL.
>
> Côté enseignant, je ne vois que mes stagiaires grâce au contrôle anti-IDOR. Je peux valider les étapes soumises, planifier des réunions à date future et rédiger des observations normales ou critiques.
>
> Côté étudiant, la barre de progression verte se recalcule automatiquement selon les étapes validées. Enfin, le bouton PDF génère une fiche officielle OpenPDF calibrée dynamiquement sur une seule page A4, ouverte dans un nouvel onglet et nommée selon le stagiaire. Yassin va maintenant vous montrer l'API REST et le client CSR. »

---

### Séquence 4 (`04:00 – 05:35`) — Swagger UI, JSON/XML & Client CSR JWT *(Yassin Abida)*

**À l'écran** *(Onglets 2 & 3)* :
1. `04:00` : Onglet 2 → **Swagger UI** (`http://localhost:8080/swagger-ui.html`) — défiler brièvement pour montrer les **35 routes** documentées et le bouton **Authorize**.
2. `04:20` : Terminal PowerShell (ou Swagger) → exécuter les commandes JSON vs XML (section 3 ci-dessous) sur `/api/v1/stages`.
3. `04:40` : Onglet 3 → **CSR** (`http://localhost:3000/`) → se connecter en **Admin** (`admin@iit.tn` / `Admin123!`) → montrer le Dashboard + onglet **Stages** (Exporter Excel / PDF).
4. `05:10` : Se déconnecter → se connecter en **Étudiant** (`moataz.triki@iit.tn` / `Etudiant123!`) → montrer la frise de progression horizontale, activer le **mode sombre** puis passer en **العربية (RTL)**.

**Texte à dire** :
> « Merci Melek. Notre API REST expose 35 endpoints documentés automatiquement avec OpenAPI 3 et Swagger UI, protégés par le schéma Bearer JWT. Aucune entité JPA n'est exposée : chaque réponse transite par nos DTOs et mappers statiques, et les erreurs sont normalisées via `ApiErrorDTO`.
>
> Comme le montre ce test direct, l'en-tête HTTP `Accept` permet la négociation de contenu transparente entre JSON et XML grâce à Jackson XML.
>
> Voici maintenant notre application front-end découplée CSR servie par Nginx, qui relaie `/api/**` vers le backend pour éviter tout problème CORS. Après connexion JWT, nous retrouvons exactement la même parité fonctionnelle que le portail SSR : tableau de bord administrateur, pagination, exports Excel et PDF, vue enseignant et espace étudiant avec frise de progression. Le mode sombre persistant et les 195 clés de traduction FR, EN et AR en RTL fonctionnent instantanément sans rechargement serveur. Je rends la parole à Moataz pour conclure. »

---

### Séquence 5 (`05:35 – 06:20`) — Bilan GitHub, CI & Conclusion *(Moataz Triki)*

**À l'écran** *(Onglets 4 & 5)* :
1. `05:35` : Onglet 4 → **GitHub Pull Requests** (`#21` à `#30` affichant `@abida63`, `@melekrekik90`, `@moatazz12`, badge `Collaborator`, `Approved`, `3/3`).
2. `05:50` : Onglet 5 → **GitHub Actions** (runs verts mixtes `feat/yassin-*`, `feat/melek-*`, `Merge pull request`).
3. `06:05` : Retour rapide sur la **Conclusion Générale** (ou la page de garde avec QR code GitHub) pendant les 15 dernières secondes.

**Texte à dire** :
> « Pour conclure, voici la traçabilité réelle de notre collaboration sur GitHub : 37 Pull Requests fusionnées entre nous trois, protégées par des hooks locaux `.githooks/` et une revue systématique. Nous avons également résolu un conflit Git réel sur le dossier de recette sans perte d'information, au commit `bf34b8c`.
>
> Toutes les branches passent les trois jobs verts de notre pipeline GitHub Actions — qualité d'architecture et i18n, compilation Maven avec les 37 tests JUnit 5, et validation Docker / CSR. Notre matrice de recette E2E valide 49 scénarios sur 49.
>
> Ce projet respecte rigoureusement les principes SOLID et l'ensemble des cours et ateliers de Monsieur Zayeni. Vous pouvez scanner le QR code sur la page de garde du rapport pour accéder directement au dépôt. Merci pour votre attention ! »

---

## 3. Commandes PowerShell Prêtes à Copier-Coller Pendant le Tournage

Remplacez `8080` par `8081` si votre backend tourne localement sur `8081` :

```powershell
# 1. Vérifier les 3 conteneurs Docker sains
docker compose ps

# 2. Exécuter la suite complète des 37 tests JUnit 5
mvn test

# 3. Récupérer un jeton JWT Admin et tester la négociation JSON / XML
$PORT = 8080   # Mettre 8081 si BACKEND_HOST_PORT=8081
$token = (Invoke-RestMethod -Method Post -Uri "http://localhost:$PORT/api/v1/auth/login" `
    -ContentType "application/json" `
    -Body '{"email":"admin@iit.tn","motDePasse":"Admin123!"}').token

# Réponse JSON (défaut)
curl.exe -s -H "Authorization: Bearer $token" -H "Accept: application/json" "http://localhost:$PORT/api/v1/stages?page=0&size=2"

# Réponse XML (Jackson XML)
curl.exe -s -H "Authorization: Bearer $token" -H "Accept: application/xml" "http://localhost:$PORT/api/v1/stages?page=0&size=2"
```

---

## 4. Bonus Soutenance — Top 8 Questions Probables de M. Mohamed Zayeni

1. **Pourquoi deux `SecurityFilterChain` au lieu d'une seule ?**
   *Réponse* : Parce que chaque canal a sa bonne pratique : `@Order(1)` pour `/api/**` est *Stateless* (JWT HMAC-SHA256, CSRF désactivé, `401` JSON), tandis que `@Order(2)` gère le SSR avec session HTTP, formulaire `/login` et protection CSRF active.
2. **Pourquoi l'héritage JPA `JOINED` plutôt que `SINGLE_TABLE` ou `TABLE_PER_CLASS` ?**
   *Réponse* : `JOINED` normalise le schéma en 4 tables jointes par clé primaire, respecte les contraintes `NOT NULL` spécifiques à chaque sous-type, évite les colonnes nulles inutiles de `SINGLE_TABLE` et évite les `UNION` coûteux de `TABLE_PER_CLASS`.
3. **Pourquoi ne pas injecter directement un `Repository` dans les contrôleurs ?**
   *Réponse* : Pour respecter la séparation des responsabilités (SRP) et l'inversion de dépendance (DIP). Toute règle métier (capacité, séquencement, anti-IDOR) reste ainsi unique et partagée entre SSR et REST.
4. **Comment évitez-vous d'exposer les mots de passe chiffrés en API REST ?**
   *Réponse* : Aucun contrôleur REST ne renvoie d'entité `@Entity`. Tout passe par des DTOs et des mappers statiques manuels (pas de MapStruct ni Lombok) qui sélectionnent explicitement les champs exposés.
5. **Comment empêchez-vous un étudiant de consulter ou modifier le stage d'un autre (anti-IDOR) ?**
   *Réponse* : La couche `service` vérifie systématiquement l'identité de l'utilisateur authentifié (`SecurityContext`) par rapport au propriétaire du stage ou à l'enseignant affecté, et lève `UnauthorizedActionException` (HTTP `403`).
6. **Pourquoi la fiche PDF tient-elle toujours sur une seule page A4 ?**
   *Réponse* : Le service OpenPDF applique un calibrage dynamique en trois paliers (*Confort*, *Standard*, *Compact*) en fonction du volume de réunions, observations et livrables — vérifié sur 7/7 stages initialisés.
7. **Comment avez-vous garanti l'absence de bugs de langue en FR, EN et AR (RTL) ?**
   *Réponse* : Parité stricte vérifiée automatiquement en CI : **171 clés** par langue en SSR (`messages*.properties`) et **195 clés** par langue en CSR (`locales/{fr,en,ar}.json`), avec bascule `dir="rtl"` et Bootstrap RTL.
8. **Comment votre pipeline CI évite-t-il les régressions ?**
   *Réponse* : Les hooks locaux `.githooks/` bloquent tout commit/push direct sur `main`, et GitHub Actions exécute 3 jobs obligatoires à chaque PR (qualité d'architecture/i18n, Maven + 37 tests JUnit 5, validation Docker/CSR) avant revue par `@moatazz12`.

---

## 5. Vidéo de Démonstration Live Enregistrée (`demo-realisation-gestion-stages-iit.mp4`)

La vraie capture vidéo live **`rapport/demo-realisation-gestion-stages-iit.mp4`** (`1920×1080`, `20 fps`, `H.264`, **`05:55`**, `14,10 Mo`, **sans slides ni bandeaux ajoutés**, **zéro répétition**) enregistre une chaîne continue **100 % synchronisée `0 % → 20 % → 40 %`** :
- **Acte 1 — Admin SSR (`:8081`)** : Connexion avec vidéo IIT, Dashboard Chart.js (`1 Non affecté`, `45,7 %`), bascule **FR → EN → العربية (RTL)**, puis **affectation de M. Mohamed Zayeni au stage de Yassin Abida**.
- **Acte 2 — Étudiant Yassin SSR** : Stage débloqué, **note d'avancement**, **upload réel d'un PDF** (`cahier-des-charges-yassin.pdf`) et **soumission de l'Étape 1**.
- **Acte 3 — Enseignant M. Mohamed Zayeni SSR** : **Validation de l'Étape 1 (`0 % → 20 %`)**, **planification d'une réunion future** et **ajout d'une observation critique**.
- **Acte 4 — Vérification Étudiants SSR** : Yassin voit **`20 %`**, l'Étape 1 validée, l'Étape 2 débloquée, la réunion et l'observation critique ; aperçu de **Melek Rekik (`100 %`)**.
- **Acte 5 — Swagger UI interactif** : `POST /api/v1/auth/login` → **Execute (`200 OK` JWT)** → **Authorize** → `GET /api/v1/stages` → **Execute (`200 OK` JSON réel montrant Yassin à `20 %`)**.
- **Acte 6 — Client CSR (`:3001`, suite réelle JWT `20 % → 40 %`)** : Yassin dépose le PDF de l'**Étape 2 (*Rapport intermédiaire*)** et soumet (`PATCH /soumettre`) → **M. Mohamed Zayeni valide l'Étape 2 en modale CSR (`20 % → 40 %`)** → **Admin CSR** (`0 Sans encadrant`, **`51 %` moyenne**, Yassin à **`40 %`**) + **Mode sombre & العربية (RTL)**.

Pour ajouter vos voix par-dessus si souhaité, ouvrez simplement ce fichier dans **Windows Clipchamp** ou **CapCut**, posez vos pistes audio et exportez en `1080p HD`.


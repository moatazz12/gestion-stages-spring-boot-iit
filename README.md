# Gestion des Stages et du Suivi des Étudiants — Mini-Projet Spring Boot (IIT)

> **Université Nord Américaine privée — Institut International de Technologie (IIT)**  
> **Module** : Architectures logicielles évoluées : Framework Spring — **M. Mohamed Zayeni**  
> **Année universitaire** : 2026 / 2027 — **Groupe 1**

---

## Équipe — Groupe 1

| Rôle | Membre | GitHub | Email | Périmètre principal |
|---|---|---|---|---|
| **Étudiant 1 — SSR & Interface Web** | **Melek Rekik** | `@melekrekik90` | `melekrekik90@gmail.com` | Contrôleurs MVC, vues Thymeleaf (Layout Dialect), formulaires & validation, pagination/filtres, i18n SSR (FR/EN/AR) |
| **Étudiant 2 — API REST & CSR** | **Yassin Abida** | `@abida63` | `yassin.abida00@gmail.com` | DTOs, Contrôleurs REST (`/api/v1/**`), gestion d'erreurs REST, Swagger/OpenAPI, interface CSR (`frontend-csr/`) + JWT |
| **Étudiant 3 — Métier, Persistance & Intégration** | **Moataz Triki** | `@moatazz12` | `trikimoataz2@gmail.com` | Entités JPA (héritage `JOINED`, relations `1-1`/`1-N`/`N-N`), Repositories, Services métier, Sécurité Stateful + JWT, tests, Docker Compose |

---

## Architecture & Technologies

- **Backend** : Java 21 LTS, Spring Boot 3.5.5, Maven 3.9+, Spring MVC, Spring Data JPA (Hibernate), Jakarta Validation, Spring Security 6 (Stateful SSR + Stateless JWT REST).
- **Base de données** : MySQL 8 (Docker / XAMPP) et H2 en mémoire pour les tests JUnit 5 & la CI GitHub Actions.
- **Double interface** :
  - **SSR** : Thymeleaf + Thymeleaf Layout Dialect + Bootstrap 5 (LTR & RTL).
  - **CSR** : Application cliente découplée dans `frontend-csr/` consommant `/api/v1/**` via HTTP + JWT.
- **Bonus intégrés** :
  - **Trilingue FR / EN / AR** avec bascule **RTL** automatique (`dir="rtl"`).
  - **Tableau de bord & statistiques graphiques** (Administrateur pédagogique).
  - **Calcul automatique de la progression (%)** des stages par validation d'étapes.
  - **Export PDF** (fiche officielle 1 page A4 équilibrée dynamiquement, nom incluant l'étudiant, ouverture en nouvel onglet) & **Export Excel (`.xlsx` Apache POI) / CSV**.
  - **Swagger UI / OpenAPI 3** (`/swagger-ui.html`) + négociation JSON/XML.
  - **Mode Clair / Sombre** + pages d'erreurs personnalisées + CI GitHub Actions (`mvn clean test`).

---

## Structure du Dépôt

```text
├── AGENTS.md                         # Règles permanentes & identification automatique du membre
├── GUIDE_DEMARRAGE_EQUIPE.md         # Procédure complète GitHub + sprints pour les 3 membres
├── PLAN_PROJET_MILESTONES.md         # 4 Milestones, 18 Issues & tableau Kanban (GitHub Projects)
├── CONTRIBUTING.md                   # Règles de branches, commits, PR et revues croisées
├── pom.xml                           # Configuration Maven Spring Boot 3.5.5 / Java 21
├── .agents/                          # Système d'automatisation IA (rules/, agents/, skills/)
├── .github/                          # CI GitHub Actions, PR template, Issue template, CODEOWNERS
├── src/main/java/com/iit/stages/
│   ├── GestionStagesApplication.java # Point d'entrée @SpringBootApplication
│   ├── model/                        # [Moataz] Entités JPA & Enums
│   ├── repository/                   # [Moataz] Spring Data Repositories
│   ├── service/                      # [Moataz] Interfaces & Implémentations @Service
│   ├── security/                     # [Moataz] Double chaîne Security (Stateful + JWT)
│   ├── dto/                          # [Yassin] DTOs Request/Response & Mappers
│   ├── controller/mvc/               # [Melek]  Contrôleurs SSR Thymeleaf
│   ├── controller/rest/              # [Yassin] Contrôleurs API REST (/api/v1/**)
│   ├── config/                       # Configuration i18n, WebMvc, OpenAPI, DataInitializer
│   └── exception/                    # Exceptions métier & gestionnaires globaux
├── frontend-csr/                     # [Yassin] Interface Client-Side Rendering (CSR)
└── rapport/                          # Diagrammes UML commentés & rapport (15–20 pages)
```

---

## Démarrage Rapide

### Vérifier l'installation locale (sans MySQL requis grâce à H2 en test)
```bash
mvn clean test
```

### Lancer en local avec MySQL (XAMPP sur port 3306)
```bash
mvn spring-boot:run
```

### Lancer tout l'écosystème avec Docker Compose
```bash
# Optionnel : copier .env.example en .env pour personnaliser les ports (ex: BACKEND_HOST_PORT=8081, FRONTEND_HOST_PORT=3001, MYSQL_HOST_PORT=3307)
docker compose up -d --build
```
- **SSR Thymeleaf** : `http://localhost:8080` *(ou `http://localhost:${BACKEND_HOST_PORT}`)*
- **API REST & Swagger UI** : `http://localhost:8080/swagger-ui.html`
- **Interface CSR** : `http://localhost:3000` *(ou `http://localhost:${FRONTEND_HOST_PORT}`)*

### Comptes de démonstration (`DataInitializer`)

| Rôle | Email | Mot de passe | Particularité |
|---|---|---|---|
| **Administrateur** | `admin@iit.tn` | `Admin123!` | KPI, Chart.js, CRUD, affectation, Export Excel `.xlsx` & PDF |
| **Enseignant** | `mohamed.zayani@iit.tn` | `Enseignant123!` | Encadrant de Moataz (40 %) & Aymen (100 %) |
| **Enseignant** | `mahdi.louati@iit.tn` | `Enseignant123!` | Encadrant de Melek (100 %, évaluée) & Yassine Guermazi (20 %) |
| **Enseignant** | `mohamed.manaa@iit.tn` | `Enseignant123!` | Encadrant de Mahdi (0 %) & Youssef (60 %) |
| **Étudiant** | `moataz.triki@iit.tn` | `Etudiant123!` | 40 % (2/5 validées, étape 3 à revoir, note étudiant) |
| **Étudiant** | `melek.rekik@iit.tn` | `Etudiant123!` | 100 % Terminé (évaluation `18.5 / 20` validée) |
| **Étudiant** | `yassin.abida@iit.tn` | `Etudiant123!` | 0 % En attente (sans encadrant — test du verrouillage) |
| **Étudiant** | `youssef.trabelsi@iit.tn` | `Etudiant123!` | 60 % (dossier chargé : 5 livrables, 2 réunions, 2 observations) |
| **Étudiant** | `aymen.othmen@iit.tn` | `Etudiant123!` | 100 % (prêt pour saisie d'évaluation finale) |
| **Étudiant** | `yassine.guermazi@iit.tn` | `Etudiant123!` | 20 % (étape 2 soumise en attente de validation) |
| **Étudiant** | `mahdi.zouari@iit.tn` | `Etudiant123!` | 0 % En cours (dossier léger) |

> Pour démarrer le travail collaboratif étape par étape, suivez [GUIDE_DEMARRAGE_EQUIPE.md](./GUIDE_DEMARRAGE_EQUIPE.md).

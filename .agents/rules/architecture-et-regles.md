# Architecture et Règles Permanentes du Projet

## 1. Contexte & Objectif
- **Établissement** : Université Nord Américaine privée — Institut International de Technologie (IIT), A.U. 2026/2027.
- **Matière** : Architectures logicielles évoluées : Framework Spring (Enseignant : **M. Mohamed Zayeni**).
- **Sujet** : **Gestion des stages et du suivi des étudiants** — Groupe 1 (Moataz Triki, Melek Rekik, Yassin Abida).
- **Exigence qualité** : Architecture modulaire, évolutive, propre, compréhensible ligne par ligne par chacun des 3 étudiants lors de la soutenance, visant **20/20**.

## 2. Stack Technique Figée

| Couche | Technologie exacte | Justification (Cours / Ateliers M. Zayeni) |
|---|---|---|
| Langage & Build | **Java 21 LTS** + **Maven 3.9+** | Atelier 1 (JDK 21, Maven) |
| Framework Backend | **Spring Boot 3.5.5** (`spring-boot-starter-parent`) | Cours 02–03, Atelier 2 (v3.5.5) |
| Persistance ORM | **Spring Data JPA + Hibernate** (`jakarta.persistence.*`) | Cours 05, Atelier 3 (Parties 1–12) |
| Base de données | **MySQL 8** (Docker / XAMPP local) + **H2** (tests JUnit 5 / CI) | Atelier 3–4 (`createDatabaseIfNotExist=true`) |
| Interface SSR | **Spring MVC + Thymeleaf + Thymeleaf Layout Dialect + Bootstrap 5** | Atelier 4 (Parties 1–7) |
| API REST | **Spring Web (`@RestController`) + Jackson (JSON + XML) + OpenAPI/Swagger** | Atelier 5 (Parties 1–2) + Bonus Swagger |
| Interface CSR | **Client découplé dans `frontend-csr/`** (React/Vite ou HTML5/Bootstrap/JS ES6 `fetch`) | Cours 04 (CBA/MVVM) + Cahier des charges |
| Validation | **Jakarta Bean Validation** (`spring-boot-starter-validation`, `@Valid`, `BindingResult`) | Atelier 4 Partie 4 |
| Sécurité | **Spring Security 6** : double chaîne — **Stateful** (SSR) + **Stateless JWT** (API REST) | Atelier 6 (Partie 1 Stateful + Partie 2 Stateless) |
| Tests | **JUnit 5 (`org.junit.jupiter.api.*`) + Spring Boot Test (`@DataJpaTest`, `@WebMvcTest`)** | Atelier 1 Partie 3 + Cahier des charges |
| Déploiement | **Docker** (`Dockerfile` multi-stage) + **Docker Compose** (MySQL + Backend + CSR) | Cahier des charges |

## 3. Architecture Multi-Couches & Paquetages (`com.iit.stages`)

Style architectural retenu (Cours 04) : **Architecture Multi-Couches (Layered Architecture)** couplée au patron **MVC (côté SSR)** et **Client-Serveur REST (côté CSR)** :

```text
com.iit.stages
├── GestionStagesApplication.java      # Point d'entrée @SpringBootApplication
├── model/                             # Entités JPA (@Entity, héritage JOINED, relations) + Enums
├── repository/                        # Interfaces extends JpaRepository<T, ID> (@Query + Query Methods)
├── service/                           # Interfaces I<Domaine>Service (faible couplage - Atelier 2)
│   └── impl/                          # Implémentations @Service (@Transactional, injection constructeur)
├── dto/                               # Objets de transfert Request/Response + Mappers statiques simples
├── controller/
│   ├── mvc/                           # @Controller (SSR Thymeleaf — retourne noms de vues)
│   └── rest/                          # @RestController (/api/v1/** — retourne ResponseEntity<DTO>)
├── security/                          # SecurityConfig (2 chaînes), JwtUtil, JwtAuthenticationFilter, UserDetailsService
├── config/                            # WebMvcConfig, LocaleConfig (i18n), OpenApiConfig, DataInitializer
└── exception/                         # Exceptions métier + GlobalRestExceptionHandler + GlobalMvcExceptionHandler
```

### Règles de dépendance entre couches (strictement unidirectionnelles)
1. `controller.mvc` → dépend uniquement de `service` (interfaces) et `model`/formulaires. **Jamais** de `repository`.
2. `controller.rest` → dépend uniquement de `service` (interfaces) et `dto`. **Jamais** de `repository`, et **ne retourne jamais** d'entité JPA directement.
3. `service.impl` → dépend de `repository` et `model`. Contient **toute** la logique métier, les règles d'affectation, les calculs de progression et statistiques.
4. `repository` → dépend uniquement de `model`.
5. `model` → ne dépend d'aucune autre couche applicative (POJO + annotations JPA/Validation uniquement).

## 4. Périmètre & Propriété des Fichiers par Membre

- **Moataz Triki (Étudiant 3 — Métier, Persistance, Sécurité, Docker, Tests)** :
  - `src/main/java/com/iit/stages/model/**`
  - `src/main/java/com/iit/stages/repository/**`
  - `src/main/java/com/iit/stages/service/**`
  - `src/main/java/com/iit/stages/security/**`
  - `src/main/java/com/iit/stages/config/DataInitializer.java`
  - `src/main/java/com/iit/stages/exception/` (exceptions métier)
  - `src/test/java/com/iit/stages/repository/**` & `service/**`
  - `Dockerfile`, `docker-compose.yml`, `.dockerignore`
- **Melek Rekik (Étudiant 1 — SSR & Interface Web)** :
  - `src/main/java/com/iit/stages/controller/mvc/**`
  - `src/main/java/com/iit/stages/config/LocaleConfig.java` & `WebMvcConfig.java`
  - `src/main/java/com/iit/stages/exception/GlobalMvcExceptionHandler.java`
  - `src/main/resources/templates/**`
  - `src/main/resources/static/**`
  - `src/main/resources/messages*.properties` (`messages_fr`, `messages_en`, `messages_ar`)
- **Yassin Abida (Étudiant 2 — API REST & CSR)** :
  - `src/main/java/com/iit/stages/dto/**`
  - `src/main/java/com/iit/stages/controller/rest/**`
  - `src/main/java/com/iit/stages/config/OpenApiConfig.java`
  - `src/main/java/com/iit/stages/exception/GlobalRestExceptionHandler.java`
  - `frontend-csr/**` (avec `Dockerfile` Nginx dédié)

> **Règle d'or anti-conflit** : Si un membre a besoin d'une nouvelle méthode de service ou d'un champ d'entité appartenant à un autre membre, il ouvre une **Issue GitHub** ou coordonne une PR dédiée plutôt que de modifier silencieusement le périmètre d'un coéquipier.

## 5. Fonctionnalités Obligatoires + Bonus 20/20 Validés

### Fonctionnalités obligatoires (Cahier des charges)
1. **Administrateur pédagogique** : CRUD Étudiants & Enseignants, CRUD Entreprises d'accueil, Affectation Enseignant ↔ Étudiant (création/gestion des stages), Consultation des stages et statistiques globales.
2. **Enseignant encadrant** : Consultation des étudiants affectés, CRUD Réunions de suivi, Ajout d'observations et recommandations, Validation des étapes de progression du stage.
3. **Étudiant stagiaire** : Consultation de son stage, Déclaration d'avancement des travaux, Dépôt d'informations / liens vers livrables, Consultation des observations de son encadrant.

### Fonctionnalités Bonus 20/20 (100 % cohérentes et simples à défendre)
1. **Internationalisation Trilingue (FR / EN / AR avec support RTL automatique)** : `MessageSource` + `CookieLocaleResolver` + `LocaleChangeInterceptor` côté SSR, dictionnaires `fr`/`en`/`ar` + `dir="rtl"` côté CSR.
2. **Double sécurité Spring Security (Atelier 6 complet)** : Session Stateful (login/logout/CSRF/rôles) pour le SSR + **JWT Stateless** pour l'API REST `/api/v1/**` + mots de passe chiffrés `BCrypt`.
3. **Dashboard Statistiques & Graphiques** : KPIs en temps réel + graphiques Chart.js (stages par statut, par entreprise, par filière, taux d'encadrement).
4. **Calcul automatique du taux de progression (%)** : barre de progression calculée sur les étapes validées par l'encadrant + workflow de statuts (`EN_ATTENTE`, `EN_COURS`, `VALIDE`, `TERMINE`, `ANNULE`).
5. **Export PDF & CSV** : téléchargement de la fiche/attestation de stage en PDF (OpenPDF) et export CSV de la liste des stages filtrés.
6. **Documentation interactive OpenAPI 3 / Swagger UI** (`/swagger-ui.html`) + support JSON/XML sur les endpoints de lecture (clin d'œil Atelier 5).
7. **Mode Clair / Sombre (Light/Dark Mode)** + alertes flash + pages d'erreurs personnalisées (`403`, `404`, `500`) et erreurs REST JSON normalisées (`ApiErrorDTO`).
8. **Jeu de données de démonstration réaliste (`DataInitializer`)** : comptes prêts à tester dès le lancement (`admin@iit.tn`, `enseignant@iit.tn`, `etudiant@iit.tn`).
9. **CI GitHub Actions** : compilation et exécution automatique de `mvn test` à chaque Pull Request.

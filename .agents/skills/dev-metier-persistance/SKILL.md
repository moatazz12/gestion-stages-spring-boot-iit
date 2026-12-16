---
name: dev-metier-persistance
description: >-
  Procédure étape par étape pour Moataz Triki (Étudiant 3) afin de développer la couche
  persistance JPA (entités, héritage JOINED, relations), les repositories Spring Data JPA,
  les services métier, Spring Security (Stateful + JWT), les tests de persistance et Docker Compose.
  À utiliser pour toute tâche backend métier, base de données, sécurité ou conteneurisation.
---

# Skill : Développement Métier, Persistance, Sécurité & Docker (Étudiant 3 — Moataz Triki)

Avant d'écrire la moindre classe, lire le contrat du domaine complet dans [modele-domaine-jpa.md](./references/modele-domaine-jpa.md).

## Étapes d'exécution

### Phase 1 — Modèle JPA (`feat/moataz-model-jpa`)
1. Créer les énumérations dans `com.iit.stages.model.enums` : `StatutStage`, `StatutEtape`, `TypeLivrable`, `StatutReunion`.
2. Créer `Role` et la hiérarchie `Utilisateur` (`@Inheritance(strategy = InheritanceType.JOINED)`, `@DiscriminatorColumn(name = "type_utilisateur")`) puis `Administrateur`, `Enseignant`, `Etudiant`.
3. Créer les entités métier : `Entreprise`, `Stage`, `EvaluationStage` (`@OneToOne`), `EtapeProgression`, `ReunionSuivi`, `Observation`, `Livrable`.
4. Vérifier sur chaque entité :
   - Imports `jakarta.persistence.*` et `jakarta.validation.constraints.*` uniquement.
   - Constructeur sans argument + constructeurs utiles + getters/setters explicites (sans Lombok).
   - `toString()` sans collection LAZY (éviter boucle infinie).
   - Cascades et `mappedBy` rigoureux (Cours 05 & Atelier 3 Parties 6–12).

### Phase 2 — Repositories & Tests de Persistance (`feat/moataz-repositories-tests`)
1. Créer les interfaces `*Repository extends JpaRepository<Entity, Long>` dans `com.iit.stages.repository`.
2. Combiner **Query Methods** (Atelier 3 Partie 5) et **requêtes `@Query` JPQL** avec `@Param` (Atelier 3 Partie 4) pour la recherche paginée et les statistiques.
3. Écrire les tests `@DataJpaTest` + `@ActiveProfiles("test")` (H2) dans `src/test/java/com/iit/stages/repository/` couvrant :
   - Persistance polymorphique (`JOINED`) de `Etudiant`, `Enseignant`, `Administrateur`.
   - Relations `1-1`, `1-N/N-1`, `N-N` et cascades.
   - Requêtes personnalisées de filtrage et comptages statistiques.
4. Valider avec `mvn clean test`.

### Phase 3 — Couche Service Métier & Données Démo (`feat/moataz-services-metier`)
1. Utiliser les 4 exceptions métier partagées déjà présentes dans `com.iit.stages.exception` (`ResourceNotFoundException`, `BusinessException`, `DuplicateResourceException`, `UnauthorizedActionException`).
2. Pour chaque agrégat, créer l'interface `I...Service` dans `com.iit.stages.service` et son implémentation `@Service` dans `com.iit.stages.service.impl` (injection par constructeur `private final`, `@Transactional`).
3. Implémenter les règles métier clés :
   - Création de stage → génération automatique de 5 étapes standard (`Cahier des charges`, `Conception`, `Réalisation`, `Rapport final`, `Soutenance`).
   - Validation d'une étape par l'encadrant → recalcul automatique du `pourcentageAvancement` et passage du stage à `TERMINE` si 100 %.
   - Affectation enseignant → vérification de la capacité maximale (`capaciteMaxEtudiants`).
   - Statistiques agrégées (`IStatistiqueService`) et export PDF/CSV (`IExportService`).
4. Créer `DataInitializer implements CommandLineRunner` dans `com.iit.stages.config` (profil `!test`, idempotent) avec comptes démo prêts à l'emploi.
5. Écrire les tests unitaires JUnit 5 + Mockito dans `src/test/java/com/iit/stages/service/` et valider avec `mvn clean test`.

### Phase 4 — Sécurité Duale Stateful + JWT (`feat/moataz-security-jwt`)
1. Consulter `.agents/references/catalogue-tps-zayeni.md` pour l'adaptation exacte **`jjwt 0.12.6`** (`Jwts.parser().verifyWith(secretKey)...`).
2. Implémenter `CustomUserDetailsService` lisant `UtilisateurRepository` (avec rôles `ROLE_ADMIN`, `ROLE_ENSEIGNANT`, `ROLE_ETUDIANT`) et `BCryptPasswordEncoder`.
3. Implémenter `JwtUtil` et `JwtAuthenticationFilter` (`OncePerRequestFilter`) utilisant `jjwt 0.12.6` (HS256, clé secrète externalisée dans `application.properties` / variable d'env).
4. Implémenter `SecurityConfig` (`@EnableWebSecurity`, `@EnableMethodSecurity(securedEnabled = true, prePostEnabled = true)`) avec **deux `SecurityFilterChain`** :
   - `@Order(1)` pour `/api/**` : **Stateless**, CSRF désactivé, CORS configuré pour `frontend-csr`, filtre JWT, routes publiques `/api/v1/auth/login`, `/swagger-ui/**`, `/v3/api-docs/**`.
   - `@Order(2)` pour `/**` : **Stateful**, CSRF actif, `formLogin("/login")`, `logout("/logout")`, autorisations par rôle (`/admin/**`, `/enseignant/**`, `/etudiant/**`), ressources statiques et `/css/**`, `/js/**` autorisées.

### Phase 5 — Docker & Docker Compose (`feat/moataz-docker-compose`)
1. Créer `.dockerignore` et un `Dockerfile` multi-stage (`maven:3.9-eclipse-temurin-21` → `eclipse-temurin:21-jre-alpine`).
2. Créer `docker-compose.yml` avec 3 services sur un réseau dédié `stages-network` :
   - `mysql` (`mysql:8.0`, volume persistant, healthcheck `mysqladmin ping`)
   - `backend` (Spring Boot, `SPRING_PROFILES_ACTIVE=docker`, dépend de `mysql: service_healthy`, port `8080`)
   - `frontend-csr` (Nginx servant l'interface CSR de Yassin, port `3000:80`)
3. Vérifier le démarrage complet : `docker compose up --build` puis tester SSR (`http://localhost:8080`), Swagger (`http://localhost:8080/swagger-ui.html`) et CSR (`http://localhost:3000`).

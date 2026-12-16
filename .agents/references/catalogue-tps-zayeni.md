# Catalogue des Patterns Réels des TPs de M. Mohamed Zayeni (Référence Équipe — Groupe 1)

Ce document synthétise **100 % des patterns de code vus et pratiqués en classe** (Ateliers 1 à 6 — 26 projets TPs), afin que **Moataz**, **Melek** et **Yassin** (ainsi que leurs agents IA sur leurs PC locaux) écrivent un code **100 % homogène, simple, lisible et immédiatement reconnu par M. Mohamed Zayeni**, tout en l'élevant au niveau d'architecture exigé par le mini-projet (**20/20**).

---

## 1. Correspondance Directe : TPs de Classe → Mini-Projet « Gestion des Stages »

| Atelier & TP réel vu en classe | Notions & code exacts pratiqués | Application directe dans notre Mini-Projet | Membre |
|---|---|---|---|
| **Atelier 1 — Maven & JUnit 5** (`premierProjet`, `webProjet`) | `pom.xml`, cycle `mvn clean test`, `CalculMetierTest` (`@BeforeAll`, `@Test`, `assertTrue`/`assertEquals`) | Build Maven Spring Boot 3.5.5 (Java 21), tests JUnit 5 (`@DataJpaTest`, services, MockMvc) + CI GitHub Actions | Moataz (Tests JPA/Services) & Yassin (Tests REST) |
| **Atelier 2 — IoC & DI** (`ioc`, `ioc-maven-spring-boot`) | `ICandidatDao` / `ICandidatMetier` + `@Repository` / `@Service` + `@SpringBootApplication` à la racine | Interfaces `I...Service` + implémentations `@Service` avec **injection par constructeur** (`private final`) | Moataz (Services), Melek & Yassin (consomment uniquement `I...Service`) |
| **Atelier 3 — JPA & Spring Data** (`relations-1..3`, `heritage1..4`) | POJOs `Serializable` (sans Lombok), `@OneToOne`, `@OneToMany`/`@ManyToOne`, `@ManyToMany`, héritage `JOINED` (`Personne` → `Employe`/`Responsable`), `JpaRepository`, Query Methods (`findBy...Like`, `findBy...After`, `findAllBy...IsNull`, `findByOrderBy...Asc`), `@Query` JPQL, `@Modifying` + `@Transactional` | `Utilisateur` (`JOINED`) → `Administrateur`, `Enseignant`, `Etudiant` ; `Role` (`USERS_ROLES` `N-N`) ; `Entreprise`/`Enseignant`/`Etudiant` ↔ `Stage` (`1-N`) ; `Stage` ↔ `EvaluationStage` (`1-1`) ; `Stage` ↔ `EtapeProgression`/`ReunionSuivi`/`Observation`/`Livrable` (`1-N`) ; Query Methods + `@Query` statistiques | Moataz |
| **Atelier 4 — Thymeleaf SSR** (`Thymeleaf2..7`) | `layout.html` (`thymeleaf-layout-dialect`, `layout:decorate="~{layout}"`, `layout:fragment="content"`), pagination `Page<T>` + `PageRequest.of(p, size)` + `int[] pages` + `pageCourante`, recherche `motCle` + filtres `radio`/`select`/`checkbox` conservés dans la pagination, `@Valid` + `BindingResult` + `th:errors`, `@DateTimeFormat`, confirmation & redirection `redirect:...` | Tous les contrôleurs `@Controller` (`/admin/**`, `/enseignant/**`, `/etudiant/**`), `layout.html` Bootstrap 5 + **i18n FR/EN/AR (RTL)** + Mode Sombre/Clair + Dashboard Chart.js + Export PDF/CSV | Melek |
| **Atelier 5 — Services Web REST** (`ServiceWeb-REST`, `client-rest-java`) | `@RestController`, `@GetMapping`/`@PostMapping`/`@PutMapping`/`@DeleteMapping`, `@PathVariable`, `@RequestBody`, `produces` / `consumes` JSON & XML (`jackson-dataformat-xml`), `ResponseEntity<...>` | Contrôleurs REST `/api/v1/**` utilisant des **DTOs** (zéro `@Entity` exposée, zéro récursion JSON), `GlobalRestExceptionHandler`, Swagger UI, négociation JSON + XML sur les `GET /api/v1/stages` | Yassin |
| **Atelier 6 Partie 1 — Spring Security Stateful** (`Security-Partie-01-Stateful`) | `SecurityFilterChain` Lambda DSL, `WebMVCConfig` (`addViewControllers`), `login.html` (`POST /login`, `username`, `password`), `logout` (`invalidateHttpSession(true)`), `User` + `Role` (`USERS_ROLES`), `@EnableMethodSecurity(securedEnabled = true)` + `@Secured` | Chaîne `@Order(2)` **Stateful** pour le SSR (`/**`), CSRF actif, `BCryptPasswordEncoder`, login/logout, redirection par rôle (`ADMIN`, `ENSEIGNANT`, `ETUDIANT`), `sec:authorize` dans `layout.html` | Moataz (Security) & Melek (Vues login/menu) |
| **Atelier 6 Partie 2 — Spring Security Stateless JWT & Client Front** (`backend-spring-rest-jwt`, `Security-Partie-01-Stateless`, `frontend-php-produits-jwt`) | `CustomUserDetailsService`, `JwtUtil`, `JwtAuthenticationFilter` (`OncePerRequestFilter`, header `Authorization: Bearer`), `SessionCreationPolicy.STATELESS`, `AuthController` (`/login`), `@PreAuthorize("hasRole(...)")`, `SecurityContextHolder`, client front-end centralisé `ApiClient` (`authenticate`, `get`, `post`, `put`, `delete`) | Chaîne `@Order(1)` **Stateless JWT** pour `/api/**` + CORS + `AuthRestController` (`/api/v1/auth/login`, `/me`) + client CSR `frontend-csr/` construit autour d'un module `ApiClient` (`fetch` + `Authorization: Bearer` + `Accept-Language`) | Moataz (JWT/Security) & Yassin (AuthRestController + CSR `ApiClient`) |

---

## 2. Points de Passage Propres : TPs → Mini-Projet 20/20 (Spring Boot 3.5.5)

Ces 5 ajustements sont indispensables pour passer du code rapide de TP à un mini-projet noté 20/20 **tout en restant 100 % simple** :

1. **Couche Service obligatoire (Cours 04 + Atelier 2)** : dans `Thymeleaf7` et `ServiceWeb-REST`, `ProduitController` injectait `ProduitRepository`. Dans le mini-projet, **tout contrôleur (MVC ou REST) injecte uniquement une interface `I...Service` par constructeur (`private final`)**.
2. **DTOs obligatoires côté REST (Cahier des charges)** : dans `ServiceWeb-REST`, `@JsonIgnore` masquait les boucles sur `Produit`/`Categorie`. Dans le mini-projet, l'API REST échange exclusivement des **DTOs** avec des mappers Java statiques simples (`new StageResponseDTO()` + `set...()`).
3. **Sécurité BCrypt + Double Chaîne `SecurityFilterChain`** :
   - Remplacer `NoOpPasswordEncoder` (vu dans le TP) par **`BCryptPasswordEncoder`** (vu dans `backend-spring-rest-jwt` !).
   - Combiner dans `SecurityConfig` les **2 chaînes** vues dans l'Atelier 6 : `@Order(1)` Stateless JWT pour `/api/**` (`csrf` désactivé, `cors` actif, `JwtAuthenticationFilter`) et `@Order(2)` Stateful Session pour `/**` (`csrf` actif, `formLogin`, `logout`).
4. **Adaptation `jjwt 0.12.6` (Spring Boot 3.5.5 / Java 21)** :
   Les TPs utilisaient `jjwt 0.11.5` (`Jwts.parserBuilder()`). Notre `pom.xml` utilise **`jjwt 0.12.6`** où la syntaxe officielle est :
   ```java
   private SecretKey getSigningKey() {
       return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
   }

   public String generateToken(UserDetails userDetails) {
       List<String> roles = new ArrayList<>();
       for (GrantedAuthority auth : userDetails.getAuthorities()) {
           roles.add(auth.getAuthority());
       }
       return Jwts.builder()
               .subject(userDetails.getUsername())
               .claim("roles", roles)
               .issuedAt(new Date())
               .expiration(new Date(System.currentTimeMillis() + expirationMs))
               .signWith(getSigningKey())
               .compact();
   }

   private Claims extractAllClaims(String token) {
       return Jwts.parser()
               .verifyWith(getSigningKey())
               .build()
               .parseSignedClaims(token)
               .getPayload();
   }
   ```
5. **Client CSR structuré comme `ApiClient` du TP** : dans `frontend-php-produits-jwt`, toutes les requêtes passaient par `ApiClient` (`authenticate`, `get`, `post`, `put`, `delete`). En CSR (`frontend-csr/`), Yassin crée un module `apiClient.js` exactement sur ce principe avec `fetch`, en envoyant `Authorization: Bearer <token>` et `Accept-Language: <fr|en|ar>`.

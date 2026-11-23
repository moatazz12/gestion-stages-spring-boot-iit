# Conventions Pédagogiques — Fidélité 100 % aux Cours & Ateliers de M. Mohamed Zayeni

Ce guide garantit que **chaque ligne de code** du projet reflète directement ce qui a été enseigné en classe (Cours 01–05 et Ateliers 01–06) tout en respectant la compatibilité **Spring Boot 3.5.5 / Java 21**.

## 1. Principes de Code à Respecter Systématiquement

- **Code Java lisible, explicite et 100 % explicable en soutenance** :
  - Écrire explicitement les constructeurs (dont le constructeur sans argument obligatoire pour JPA — Cours 05 p.11), getters, setters et `toString()` (sans inclure les collections `@OneToMany`/`@ManyToMany` dans `toString()` pour éviter `StackOverflowError` et requêtes LAZY involontaires).
  - **Ne pas utiliser Lombok** (`@Data`, `@Builder`, etc.) afin que chaque classe reste 100 % fidèle aux ateliers de M. Zayeni et directement compréhensible.
  - Utiliser l'**injection de dépendances par constructeur** avec `private final` (Cours 03 p.6 & p.11 : mode recommandé pour Spring Boot 3/4).
  - Déclarer une **interface + implémentation** pour chaque service métier (`IStageService` / `StageServiceImpl`, exactement comme `ICandidatMetier` / `CandidatMetierImpl` dans l'Atelier 2) pour démontrer le faible couplage (*ouvert à l'extension, fermé à la modification*).
- **Noms clairs en français métier cohérent** :
  - Entités : `Utilisateur`, `Administrateur`, `Enseignant`, `Etudiant`, `Role`, `Entreprise`, `Stage`, `EtapeProgression`, `ReunionSuivi`, `Observation`, `Livrable`.
  - Repositories : `UtilisateurRepository`, `EtudiantRepository`, `EnseignantRepository`, `EntrepriseRepository`, `StageRepository`, etc.
  - Services : `IStageService` / `StageServiceImpl`, `IEtudiantService` / `EtudiantServiceImpl`, etc.
  - Contrôleurs MVC : `AdminStageMvcController`, `EnseignantMvcController`, `EtudiantMvcController`, `HomeMvcController`.
  - Contrôleurs REST : `AuthRestController`, `StageRestController`, `EtudiantRestController`, `EnseignantRestController`, `EntrepriseRestController`, `SuiviRestController`, `StatistiqueRestController`.

## 2. Mise en Œuvre Exacte des Concepts des Ateliers

### Atelier 2 — IoC & DI
- Annotations stéréotypes strictes : `@Service`, `@Repository`, `@Controller`, `@RestController`, `@Configuration`, `@Bean`.
- Classe principale `@SpringBootApplication` placée **à la racine** `com.iit.stages` (Cours 03 p.15 : scan automatique de tous les sous-packages sans avoir besoin de `@ComponentScan` manuel).

### Atelier 3 — JPA & Spring Data JPA
- Imports **Jakarta** uniquement : `jakarta.persistence.*`, `jakarta.transaction.Transactional` (ou `org.springframework.transaction.annotation.Transactional` dans les services — préférer celui de Spring pour `readOnly = true`).
- **Clés primaires** : `@Id` + `@GeneratedValue(strategy = GenerationType.IDENTITY)` pour MySQL 8 (`AUTO_INCREMENT`, Cours 05 p.15).
- **Héritage JPA** : utiliser `@Inheritance(strategy = InheritanceType.JOINED)` + `@DiscriminatorColumn(name = "type_utilisateur")` + `@DiscriminatorValue(...)` sur `Utilisateur` (Cours 05 p.53–54 & Atelier 3 Partie 11).
- **Relations JPA** :
  - `@ManyToOne` / `@OneToMany(mappedBy = "...", cascade = ..., fetch = FetchType.LAZY)` — toujours préciser le côté maître et le côté esclave (`mappedBy`).
  - `@OneToOne` (ex. `Stage` ↔ `EvaluationStage` ou `Stage` ↔ `ConventionStage`) avec `mappedBy` côté esclave.
  - `@ManyToMany` avec `@JoinTable(name = "USERS_ROLES")` pour `Utilisateur` ↔ `Role` (exactement comme Atelier 6 Partie 1 p.15).
- **Requêtes Spring Data JPA** : combiner :
  - *Query Methods* (`findByStatut`, `findByEtudiantId`, `findByTitreContainingIgnoreCase`, `Page<Stage> findBy...(..., Pageable pageable)` — Atelier 3 Partie 5 & Atelier 4 Partie 4).
  - Requêtes **JPQL `@Query`** avec `@Param` pour les recherches multi-critères et statistiques (`COUNT`, `GROUP BY` — Atelier 3 Partie 4).
- **Dates modernes** : utiliser `LocalDate` et `LocalDateTime` (nativement supportés par JPA/Hibernate 6 et `@DateTimeFormat(pattern = "yyyy-MM-dd")`).

### Atelier 4 — Thymeleaf SSR
- Utiliser `thymeleaf-layout-dialect` (`layout:decorate="~{layout}"`, `layout:fragment="content"` — Atelier 4 Partie 6).
- **Pagination + Recherche + Filtres** : reprendre le pattern enseigné (`Page<T>`, `PageRequest.of(page, size)`, conservation des paramètres `motCle`, `statut`, `entrepriseId` dans les liens de pagination — Atelier 4 Parties 3, 4 et 7).
- **Formulaires & Validation** : `th:object`, `th:field`, `@Valid` + `BindingResult`, affichage des erreurs sous chaque champ via `th:errors="*{champ}"`, redirection post-enregistrement (`redirect:...`) avec `RedirectAttributes` pour les messages de succès/erreur.
- **Composants graphiques** : `<select>`, `<input type="checkbox">`, `<input type="radio">` (Atelier 4 Partie 7).

### Atelier 5 — Services Web REST
- `@RestController` + `@RequestMapping("/api/v1/...")`.
- Verbes HTTP stricts : `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping` + `@PathVariable`, `@RequestParam`, `@RequestBody`.
- **Jamais de suppression via `GET`** (en REST propre, utiliser uniquement `@DeleteMapping("/{id}")`).
- Retourner des `ResponseEntity<DTO>` avec codes HTTP explicites (`200 OK`, `201 Created`, `204 No Content`, `400`, `401`, `403`, `404`, `409`).
- Négociation JSON par défaut, et support optionnel XML (`produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}`) sur les endpoints de consultation principaux grâce à `jackson-dataformat-xml` (Atelier 5 Partie 1).

### Atelier 6 — Spring Security (Attention aux évolutions Spring Security 6 !)
Les ateliers ont été rédigés à l'origine sur Spring Boot 2.x/3.0 ; en **Spring Boot 3.5.5 (Spring Security 6.5)**, appliquer impérativement les équivalents modernes suivants :

| Ancienne syntaxe (Atelier 6 — supprimée en Security 6.5) | Syntaxe moderne obligatoire (Spring Boot 3.5.5) |
|---|---|
| `http.authorizeRequests().anyRequest().authenticated().and()` | `http.authorizeHttpRequests(auth -> auth.requestMatchers(...).permitAll().anyRequest().authenticated())` |
| `http.csrf().disable()` | `http.csrf(csrf -> csrf.disable())` *(uniquement sur la chaîne Stateless `/api/**`, garder CSRF actif sur SSR !)* |
| `http.formLogin().loginPage("/login").permitAll()` | `http.formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/dashboard", true).permitAll())` |
| `@EnableGlobalMethodSecurity(securedEnabled = true)` | `@EnableMethodSecurity(securedEnabled = true, prePostEnabled = true)` |
| `NoOpPasswordEncoder.getInstance()` | `new BCryptPasswordEncoder()` |
| `javax.validation.constraints.*` | `jakarta.validation.constraints.*` |
| `javax.servlet.http.*` | `jakarta.servlet.http.*` |
| `mysql:mysql-connector-java:5.1.6` + `com.mysql.jdbc.Driver` | `com.mysql:mysql-connector-j` + `com.mysql.cj.jdbc.Driver` |

## 3. Ce qu'il faut STRICTEMENT ÉVITER
- Ne pas ajouter de technologies hors programme (Kafka, RabbitMQ, Redis, GraphQL, WebFlux, Kubernetes, Microservices séparés).
- Ne pas utiliser `spring.jpa.properties.hibernate.enable_lazy_load_no_trans=true` comme béquille en production : charger les relations proprement via `@Transactional(readOnly = true)` dans la couche `Service` et des DTOs / `JOIN FETCH` JPQL.
- Ne jamais stocker de mots de passe en clair en base de données (toujours `PasswordEncoder` BCrypt).
- Ne jamais commiter `Docs/`, `target/`, `.env` ou de secrets réels dans Git.

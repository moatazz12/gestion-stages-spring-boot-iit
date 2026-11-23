# Contrat du Modèle de Domaine JPA & Services Métier

Ce document est la **source de vérité unique** partagée entre Moataz (Persistance/Services), Melek (SSR) et Yassin (REST/DTO).

## 1. Énumérations (`com.iit.stages.model.enums`)

- `StatutStage` : `EN_ATTENTE`, `EN_COURS`, `VALIDE`, `TERMINE`, `ANNULE`
- `StatutEtape` : `A_FAIRE`, `EN_COURS`, `SOUMISE`, `VALIDEE`, `A_REVOIR`
- `TypeLivrable` : `CAHIER_DES_CHARGES`, `RAPPORT_INTERMEDIAIRE`, `RAPPORT_FINAL`, `CODE_SOURCE`, `PRESENTATION`, `AUTRE`
- `StatutReunion` : `PLANIFIEE`, `REALISEE`, `ANNULEE`

## 2. Entités JPA (`com.iit.stages.model`)

### Hiérarchie Utilisateur (`@Inheritance(strategy = InheritanceType.JOINED)`)
- **`Role`** (`role` : `@Id String` ex. `ROLE_ADMIN`, `ROLE_ENSEIGNANT`, `ROLE_ETUDIANT` ; `description` : `String`).
- **`Utilisateur`** (`@Entity`, `@Table(name = "utilisateurs")`, `@Inheritance(strategy = InheritanceType.JOINED)`, `@DiscriminatorColumn(name = "type_utilisateur")`) :
  - `Long id` (`@Id @GeneratedValue(strategy = GenerationType.IDENTITY)`)
  - `String nom` (`@NotBlank`, `length = 60`)
  - `String prenom` (`@NotBlank`, `length = 60`)
  - `String email` (`@Email @NotBlank`, `unique = true`, `length = 120`)
  - `String motDePasse` (`@NotBlank`) — toujours encodé en BCrypt
  - `String telephone` (`length = 30`)
  - `boolean actif = true`
  - `LocalDateTime dateCreation`
  - `@ManyToMany(fetch = FetchType.EAGER) @JoinTable(name = "USERS_ROLES", ...)` → `Set<Role> roles`
- **`Administrateur extends Utilisateur`** (`@DiscriminatorValue("ADMIN")`) :
  - `String departement`, `String fonction`
- **`Enseignant extends Utilisateur`** (`@DiscriminatorValue("ENSEIGNANT")`) :
  - `String matricule` (`unique = true`), `String specialite`, `String grade`, `int capaciteMaxEtudiants = 10`
  - `@OneToMany(mappedBy = "enseignant", fetch = FetchType.LAZY)` → `List<Stage> stagesEncadres`
- **`Etudiant extends Utilisateur`** (`@DiscriminatorValue("ETUDIANT")`) :
  - `String numeroCarte` (`unique = true`), `String filiere` (ex. `Génie Logiciel`, `Informatique`, `Data Science`), `String niveau` (ex. `3ème année Ingénieur`), `String promotion` (ex. `2026-2027`)
  - `@OneToMany(mappedBy = "etudiant", fetch = FetchType.LAZY)` → `List<Stage> stages`

### Entités Métier Stages & Suivi
- **`Entreprise`** :
  - `Long id`, `String nom` (`@NotBlank`), `String secteur`, `String adresse`, `String ville`, `String emailContact`, `String telephone`, `String siteWeb`, `String tuteurEntreprise`, `boolean partenaire = true`
  - `@OneToMany(mappedBy = "entreprise", fetch = FetchType.LAZY)` → `List<Stage> stages`
- **`Stage`** :
  - `Long id`, `String titre` (`@NotBlank`, `length = 150`), `String description` (`@Column(length = 2000)`), `String technologies` (`length = 300`)
  - `LocalDate dateDebut`, `LocalDate dateFin`
  - `@Enumerated(EnumType.STRING) StatutStage statut = StatutStage.EN_ATTENTE`
  - `int pourcentageAvancement = 0` (`0..100`)
  - `String derniereDeclarationAvancement` (`@Column(length = 1500)`)
  - `LocalDateTime dateDernierAvancement`
  - `@ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "etudiant_id", nullable = false)` → `Etudiant etudiant`
  - `@ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "enseignant_id")` → `Enseignant enseignant` *(nullable tant que non affecté)*
  - `@ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "entreprise_id", nullable = false)` → `Entreprise entreprise`
  - `@OneToOne(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)` → `EvaluationStage evaluation`
  - `@OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)` → `List<EtapeProgression> etapes`
  - `@OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)` → `List<ReunionSuivi> reunions`
  - `@OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)` → `List<Observation> observations`
  - `@OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)` → `List<Livrable> livrables`
- **`EvaluationStage`** *(relation `1-1` démontrant `@OneToOne` — Atelier 3 Partie 8)* :
  - `Long id`, `Double noteEncadrant` (`0..20`), `String appreciationFinale` (`length = 1000`), `LocalDate dateSoutenance`, `boolean validee = false`
  - `@OneToOne @JoinColumn(name = "stage_id", unique = true, nullable = false)` → `Stage stage`
- **`EtapeProgression`** :
  - `Long id`, `int ordre`, `String titre`, `String description` (`length = 1000`), `LocalDate dateEcheance`, `LocalDateTime dateValidation`
  - `@Enumerated(EnumType.STRING) StatutEtape statut = StatutEtape.A_FAIRE`
  - `String commentaireValidation` (`length = 1000`)
  - `@ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "stage_id", nullable = false)` → `Stage stage`
- **`ReunionSuivi`** :
  - `Long id`, `LocalDateTime dateReunion`, `String sujet`, `String lieuOuLien`, `String compteRendu` (`length = 2000`)
  - `@Enumerated(EnumType.STRING) StatutReunion statut = StatutReunion.PLANIFIEE`
  - `@ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "stage_id", nullable = false)` → `Stage stage`
- **`Observation`** :
  - `Long id`, `String contenu` (`@NotBlank`, `length = 2000`), `String recommandation` (`length = 2000`), `LocalDateTime dateCreation`, `boolean importante = false`
  - `@ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "stage_id", nullable = false)` → `Stage stage`
  - `@ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "auteur_id", nullable = false)` → `Enseignant auteur`
- **`Livrable`** :
  - `Long id`, `String titre` (`@NotBlank`), `String description` (`length = 1000`), `String urlLien` (`@NotBlank`, `length = 500`)
  - `@Enumerated(EnumType.STRING) TypeLivrable type`, `LocalDateTime dateDepot`, `String version` (ex. `v1.0`)
  - `@ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "stage_id", nullable = false)` → `Stage stage`

## 3. Contrats des Interfaces Services (`com.iit.stages.service`)

Toutes les couches SSR (`Melek`) et REST (`Yassin`) consomment exclusivement ces interfaces :

- **`IEtudiantService`** : `listerPagines(motCle, filiere, Pageable)`, `listerTous()`, `trouverParId(id)`, `trouverParEmail(email)`, `creer(etudiant)`, `modifier(id, etudiant)`, `supprimer(id)`.
- **`IEnseignantService`** : `listerPagines(motCle, specialite, Pageable)`, `listerTous()`, `trouverParId(id)`, `trouverParEmail(email)`, `creer(enseignant)`, `modifier(id, enseignant)`, `supprimer(id)`, `compterStagesActifs(enseignantId)`.
- **`IEntrepriseService`** : `listerPagines(motCle, ville, Pageable)`, `listerToutes()`, `trouverParId(id)`, `creer(entreprise)`, `modifier(id, entreprise)`, `supprimer(id)`.
- **`IStageService`** : `listerPagines(motCle, statut, entrepriseId, enseignantId, Pageable)`, `trouverParId(id)`, `trouverParEtudiant(etudiantId)`, `trouverParEnseignant(enseignantId, Pageable)`, `creer(stage)`, `modifier(id, stage)`, `supprimer(id)`, `affecterEnseignant(stageId, enseignantId)`, `declarerAvancement(stageId, etudiantEmail, pourcentage, commentaire)`, `changerStatut(stageId, statut)`.
- **`ISuiviStageService`** :
  - Étapes : `listerEtapes(stageId)`, `soumettreEtape(etapeId, etudiantEmail)`, `validerEtape(etapeId, enseignantEmail, statut, commentaire)`.
  - Réunions : `listerReunions(stageId)`, `creerReunion(stageId, reunion)`, `modifierReunion(reunionId, reunion)`, `supprimerReunion(reunionId)`.
  - Observations : `listerObservations(stageId)`, `ajouterObservation(stageId, enseignantEmail, observation)`, `supprimerObservation(observationId)`.
  - Livrables : `listerLivrables(stageId)`, `deposerLivrable(stageId, etudiantEmail, livrable)`, `supprimerLivrable(livrableId, etudiantEmail)`.
  - Évaluation : `enregistrerEvaluation(stageId, evaluation)`.
- **`IStatistiqueService`** : `obtenirStatistiquesGlobales()` (total étudiants, enseignants, entreprises, stages par statut, stages sans encadrant, progression moyenne, répartition par entreprise et par filière).
- **`IExportService`** : `exporterStagesCsv(List<Stage>)`, `exporterFicheStagePdf(Long stageId)`.

## 4. Comptes Démo Standard (`DataInitializer`)

| Rôle | Email | Mot de passe (démo) |
|---|---|---|
| Administrateur pédagogique | `admin@iit.tn` | `Admin123!` |
| Enseignant encadrant 1 | `mohamed.zayani@iit.tn` | `Enseignant123!` |
| Enseignant encadrant 2 | `sami.karray@iit.tn` | `Enseignant123!` |
| Étudiant stagiaire 1 | `moataz.triki@iit.tn` | `Etudiant123!` |
| Étudiant stagiaire 2 | `melek.rekik@iit.tn` | `Etudiant123!` |
| Étudiant stagiaire 3 | `yassin.abida@iit.tn` | `Etudiant123!` |

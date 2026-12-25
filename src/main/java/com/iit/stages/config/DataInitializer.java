package com.iit.stages.config;

import com.iit.stages.model.Administrateur;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Entreprise;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.EvaluationStage;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.Role;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.StatutReunion;
import com.iit.stages.model.enums.TypeLivrable;
import com.iit.stages.repository.AdministrateurRepository;
import com.iit.stages.repository.RoleRepository;
import com.iit.stages.repository.UtilisateurRepository;
import com.iit.stages.service.IEnseignantService;
import com.iit.stages.service.IEntrepriseService;
import com.iit.stages.service.IEtudiantService;
import com.iit.stages.service.IStageService;
import com.iit.stages.service.ISuiviStageService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Initialisation idempotente des rôles, comptes de démonstration et stages réalistes
 * (désactivée sous le profil {@code test}).
 */
@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AdministrateurRepository administrateurRepository;
    private final IEnseignantService enseignantService;
    private final IEtudiantService etudiantService;
    private final IEntrepriseService entrepriseService;
    private final IStageService stageService;
    private final ISuiviStageService suiviStageService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           UtilisateurRepository utilisateurRepository,
                           AdministrateurRepository administrateurRepository,
                           IEnseignantService enseignantService,
                           IEtudiantService etudiantService,
                           IEntrepriseService entrepriseService,
                           IStageService stageService,
                           ISuiviStageService suiviStageService,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.administrateurRepository = administrateurRepository;
        this.enseignantService = enseignantService;
        this.etudiantService = etudiantService;
        this.entrepriseService = entrepriseService;
        this.stageService = stageService;
        this.suiviStageService = suiviStageService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role roleAdmin = creerRoleSiAbsent("ROLE_ADMIN", "Administrateur pédagogique");
        creerRoleSiAbsent("ROLE_ENSEIGNANT", "Enseignant encadrant");
        creerRoleSiAbsent("ROLE_ETUDIANT", "Étudiant stagiaire");

        if (utilisateurRepository.count() > 0) {
            return;
        }

        Administrateur admin = new Administrateur(
                "Direction", "Stages IIT", "admin@iit.tn",
                passwordEncoder.encode("Admin123!"), "74000100",
                "Génie Informatique", "Responsable Pédagogique");
        admin.ajouterRole(roleAdmin);
        administrateurRepository.save(admin);

        Enseignant ensZayani = enseignantService.creer(new Enseignant(
                "Zayeni", "Mohamed", "mohamed.zayani@iit.tn", "Enseignant123!",
                "74111222", "ENS-IIT-01", "Spring Boot & Architectures Logicielles", "Professeur", 10));

        Enseignant ensLouati = enseignantService.creer(new Enseignant(
                "Louati", "Mahdi", "mahdi.louati@iit.tn", "Enseignant123!",
                "74333444", "ENS-IIT-02", "Data Science & Cloud", "Maître Assistant", 8));

        Enseignant ensManaa = enseignantService.creer(new Enseignant(
                "Manaa", "Mohamed", "mohamed.manaa@iit.tn", "Enseignant123!",
                "74555666", "ENS-IIT-03", "Génie Logiciel & Systèmes Distribués", "Maître de Conférences", 8));

        Etudiant etuMoataz = etudiantService.creer(new Etudiant(
                "Triki", "Moataz", "moataz.triki@iit.tn", "Etudiant123!",
                "55100200", "IIT-2026-001", "Génie Logiciel", "3ème année Ingénieur", "2026-2027"));

        Etudiant etuMelek = etudiantService.creer(new Etudiant(
                "Rekik", "Melek", "melek.rekik@iit.tn", "Etudiant123!",
                "55200300", "IIT-2026-002", "Génie Logiciel", "3ème année Ingénieur", "2026-2027"));

        Etudiant etuYassin = etudiantService.creer(new Etudiant(
                "Abida", "Yassin", "yassin.abida@iit.tn", "Etudiant123!",
                "55300400", "IIT-2026-003", "Data Science", "3ème année Ingénieur", "2026-2027"));

        Etudiant etuMahdiZ = etudiantService.creer(new Etudiant(
                "Zouari", "Mahdi", "mahdi.zouari@iit.tn", "Etudiant123!",
                "55400500", "IIT-2026-004", "Génie Logiciel", "3ème année Ingénieur", "2026-2027"));

        Etudiant etuYassineG = etudiantService.creer(new Etudiant(
                "Guermazi", "Yassine", "yassine.guermazi@iit.tn", "Etudiant123!",
                "55500600", "IIT-2026-005", "Data Science", "3ème année Ingénieur", "2026-2027"));

        Etudiant etuYoussef = etudiantService.creer(new Etudiant(
                "Trabelsi", "Youssef", "youssef.trabelsi@iit.tn", "Etudiant123!",
                "55600700", "IIT-2026-006", "Génie Logiciel", "3ème année Ingénieur", "2026-2027"));

        Etudiant etuAymen = etudiantService.creer(new Etudiant(
                "Othmen", "Aymen", "aymen.othmen@iit.tn", "Etudiant123!",
                "55700800", "IIT-2026-007", "Cybersécurité & Cloud", "3ème année Ingénieur", "2026-2027"));

        Entreprise vermeg = entrepriseService.creer(new Entreprise(
                "Vermeg", "FinTech & Assurance", "Rue du Lac Constance, Les Berges du Lac",
                "Tunis", "stages@vermeg.com", "71111222", "Karim Ben Ali"));

        Entreprise telnet = entrepriseService.creer(new Entreprise(
                "Telnet", "Ingénierie Logicielle & Embarqué", "Technopole El Ons",
                "Sfax", "rh@telnet.tn", "74222333", "Amine Trabelsi"));

        Entreprise sofrecom = entrepriseService.creer(new Entreprise(
                "Sofrecom", "Conseil & Développement Digital", "Centre Urbain Nord",
                "Tunis", "recrutement@sofrecom.tn", "71333444", "Sarra Chaabane"));

        // 1. Moataz Triki : 2/5 validées (40%), encadré par Mohamed Zayeni
        Stage stage1 = new Stage(
                "Plateforme Cloud de Suivi des Stages (Spring Boot)",
                "Conception et développement d'une plateforme hybride SSR Thymeleaf + API REST JWT + Docker.",
                "Java 21, Spring Boot 3.5, Spring Security, MySQL, Docker",
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 6, 30),
                etuMoataz, vermeg);
        stage1.setEnseignant(ensZayani);
        stage1 = stageService.creer(stage1);

        suiviStageService.deposerLivrable(stage1.getId(), etuMoataz.getEmail(),
                new Livrable("Cahier des charges initial", "Spécifications fonctionnelles",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.CAHIER_DES_CHARGES, "v1"));
        suiviStageService.deposerLivrable(stage1.getId(), etuMoataz.getEmail(),
                new Livrable("Rapport intermédiaire & UML", "Diagrammes de classes et séquences",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.RAPPORT_INTERMEDIAIRE, "v1"));
        suiviStageService.deposerLivrable(stage1.getId(), etuMoataz.getEmail(),
                new Livrable("Dépôt GitHub Backend & Modèle JPA", "Version initiale du socle Spring Boot et tests H2",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.CODE_SOURCE, "v1"));

        List<EtapeProgression> etapesStage1 = suiviStageService.listerEtapes(stage1.getId());
        if (etapesStage1.size() >= 2) {
            suiviStageService.soumettreEtape(etapesStage1.get(0).getId(), etuMoataz.getEmail());
            suiviStageService.validerEtape(etapesStage1.get(0).getId(), ensZayani.getEmail(),
                    StatutEtape.VALIDEE, "Cahier des charges clair et complet.");
            suiviStageService.soumettreEtape(etapesStage1.get(1).getId(), etuMoataz.getEmail());
            suiviStageService.validerEtape(etapesStage1.get(1).getId(), ensZayani.getEmail(),
                    StatutEtape.VALIDEE, "Modélisation UML conforme à l'architecture en couches.");
        }

        ReunionSuivi reunion1 = new ReunionSuivi(
                LocalDateTime.now().plusDays(5).withHour(10).withMinute(0),
                "Revue Sprint 2 — API REST & Sécurité JWT",
                "Salle B12 / Google Meet",
                "");
        reunion1.setStatut(StatutReunion.PLANIFIEE);
        suiviStageService.creerReunion(stage1.getId(), reunion1);

        suiviStageService.ajouterObservation(stage1.getId(), ensZayani.getEmail(),
                new Observation(
                        "Priorité critique : sécuriser la validation des livrables et le chiffrement JWT.",
                        "Finaliser la conteneurisation Docker Compose avant la prochaine revue.",
                        true,
                        ensZayani));
        suiviStageService.ajouterObservation(stage1.getId(), ensZayani.getEmail(),
                new Observation(
                        "Code propre et bien structuré par couches.",
                        "Penser à documenter les captures d'écran dans le rapport final.",
                        false,
                        ensZayani));

        stageService.declarerAvancement(
                stage1.getId(), etuMoataz.getEmail(), 40,
                "Architecture Spring Boot + tests JUnit finalisés, démarrage du module Docker.");

        // 2. Melek Rekik : 5/5 validées (100%) + Évaluée (TERMINE), encadrée par Mahdi Louati
        Stage stage2 = new Stage(
                "Portail Web Trilingue & Accessibilité SSR",
                "Développement de l'interface serveur Thymeleaf avec internationalisation FR/EN/AR (RTL).",
                "Spring MVC, Thymeleaf, Bootstrap 5, OpenPDF",
                LocalDate.of(2026, 2, 10), LocalDate.of(2026, 6, 20),
                etuMelek, telnet);
        stage2.setEnseignant(ensLouati);
        stage2 = stageService.creer(stage2);

        deposerTousLivrablesDemo(stage2.getId(), etuMelek.getEmail(), "Portail Web Trilingue");

        List<EtapeProgression> etapesStage2 = suiviStageService.listerEtapes(stage2.getId());
        for (EtapeProgression etape : etapesStage2) {
            suiviStageService.soumettreEtape(etape.getId(), etuMelek.getEmail());
            suiviStageService.validerEtape(etape.getId(), ensLouati.getEmail(),
                    StatutEtape.VALIDEE, "Étape validée avec succès.");
        }
        suiviStageService.enregistrerEvaluation(stage2.getId(),
                new EvaluationStage(18.5, "Excellent travail et soutenance maîtrisée.", LocalDate.now().plusDays(14), true));

        // 3. Yassin Abida : sans encadrant (EN_ATTENTE) — démontre le verrouillage
        Stage stage3 = new Stage(
                "Dashboard Décisionnel & API REST Découplée",
                "Mise en place d'une API REST sécurisée par JWT consommée par une interface CSR dynamique.",
                "Spring REST, OpenAPI Swagger, JavaScript ES6, Chart.js",
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 7, 15),
                etuYassin, sofrecom);
        stageService.creer(stage3);

        // 4. Mahdi Zouari : 0/5 validées (0%), encadré par Mohamed Manaa (démarrage vierge)
        Stage stage4 = new Stage(
                "Application Mobile de Gestion de Flotte",
                "Conception d'un backend REST Spring Boot pour le suivi temps réel des véhicules.",
                "Java 21, Spring Boot, PostgreSQL, Flutter",
                LocalDate.of(2026, 2, 15), LocalDate.of(2026, 7, 1),
                etuMahdiZ, telnet);
        stage4.setEnseignant(ensManaa);
        stage4 = stageService.creer(stage4);
        suiviStageService.ajouterObservation(stage4.getId(), ensManaa.getEmail(),
                new Observation(
                        "Stage lancé : déposer le cahier des charges avant la première réunion.",
                        "Inclure le diagramme de cas d'utilisation dans le CDC v1.",
                        false,
                        ensManaa));

        // 5. Yassine Guermazi : 1/5 validées (20%), étape 2 SOUMISE en attente, encadré par Mahdi Louati
        Stage stage5 = new Stage(
                "Pipeline Analytics & Prédiction Client",
                "Industrialisation d'un modèle ML de rétention client et tableau de bord analytique.",
                "Python, Spring Boot, Chart.js, Docker",
                LocalDate.of(2026, 2, 5), LocalDate.of(2026, 6, 25),
                etuYassineG, vermeg);
        stage5.setEnseignant(ensLouati);
        stage5 = stageService.creer(stage5);

        suiviStageService.deposerLivrable(stage5.getId(), etuYassineG.getEmail(),
                new Livrable("CDC Pipeline Analytics (v1)", "Première ébauche du périmètre",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.CAHIER_DES_CHARGES, "v1"));
        suiviStageService.deposerLivrable(stage5.getId(), etuYassineG.getEmail(),
                new Livrable("CDC Pipeline Analytics (corrigé)", "Périmètre affiné avec KPI métier",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.CAHIER_DES_CHARGES, "v2"));
        suiviStageService.deposerLivrable(stage5.getId(), etuYassineG.getEmail(),
                new Livrable("Rapport intermédiaire Analytics", "Architecture ETL et métriques initiales",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.RAPPORT_INTERMEDIAIRE, "v1"));

        List<EtapeProgression> etapesStage5 = suiviStageService.listerEtapes(stage5.getId());
        suiviStageService.soumettreEtape(etapesStage5.get(0).getId(), etuYassineG.getEmail());
        suiviStageService.validerEtape(etapesStage5.get(0).getId(), ensLouati.getEmail(),
                StatutEtape.VALIDEE, "CDC v2 très clair.");
        suiviStageService.soumettreEtape(etapesStage5.get(1).getId(), etuYassineG.getEmail());

        ReunionSuivi reu5a = suiviStageService.creerReunion(stage5.getId(), new ReunionSuivi(
                LocalDateTime.now().plusDays(1).withHour(9).withMinute(30),
                "Lancement & validation des données sources", "Salle C04", ""));
        reu5a.setStatut(StatutReunion.REALISEE);
        reu5a.setCompteRendu("Jeux de données anonymisés confirmés avec Vermeg.");
        suiviStageService.modifierReunion(reu5a.getId(), reu5a);

        suiviStageService.creerReunion(stage5.getId(), new ReunionSuivi(
                LocalDateTime.now().plusDays(6).withHour(14).withMinute(0),
                "Revue du rapport intermédiaire", "Google Meet", ""));

        suiviStageService.ajouterObservation(stage5.getId(), ensLouati.getEmail(),
                new Observation(
                        "Attention critique : déséquilibre fort des classes détecté dans le dataset.",
                        "Appliquer une validation croisée stratifiée avant le prochain livrable.",
                        true,
                        ensLouati));
        suiviStageService.ajouterObservation(stage5.getId(), ensLouati.getEmail(),
                new Observation(
                        "Bonne présentation visuelle des résultats exploratoires.",
                        "Maintenir la même clarté dans le rapport final.",
                        false,
                        ensLouati));

        stageService.declarerAvancement(
                stage5.getId(), etuYassineG.getEmail(), 20,
                "Rapport intermédiaire déposé et étape 2 soumise pour validation.");

        // 6. Youssef Trabelsi : 3/5 validées (60%), étape 4 A_REVOIR, encadré par Mohamed Manaa
        Stage stage6 = new Stage(
                "Portail DevOps & Supervision CI/CD",
                "Automatisation de pipelines CI/CD avec conteneurisation Docker et monitoring Prometheus.",
                "Spring Boot, Docker, GitHub Actions, Prometheus, Grafana",
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 6, 28),
                etuYoussef, sofrecom);
        stage6.setEnseignant(ensManaa);
        stage6 = stageService.creer(stage6);

        suiviStageService.deposerLivrable(stage6.getId(), etuYoussef.getEmail(),
                new Livrable("CDC Portail DevOps", "Objectifs CI/CD et métriques",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.CAHIER_DES_CHARGES, "v1"));
        suiviStageService.deposerLivrable(stage6.getId(), etuYoussef.getEmail(),
                new Livrable("Rapport intermédiaire DevOps", "Architecture Jenkins / Actions",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.RAPPORT_INTERMEDIAIRE, "v1"));
        suiviStageService.deposerLivrable(stage6.getId(), etuYoussef.getEmail(),
                new Livrable("Dépôt scripts CI/CD & Compose", "Workflows complets + dashboards",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.CODE_SOURCE, "v1"));
        suiviStageService.deposerLivrable(stage6.getId(), etuYoussef.getEmail(),
                new Livrable("Rapport final brouillon", "Première version soumise",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.RAPPORT_FINAL, "v1"));
        suiviStageService.deposerLivrable(stage6.getId(), etuYoussef.getEmail(),
                new Livrable("Rapport final révisé", "Ajout des benchmarks de build",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.RAPPORT_FINAL, "v2"));

        List<EtapeProgression> etapesStage6 = suiviStageService.listerEtapes(stage6.getId());
        for (int i = 0; i < 3; i++) {
            suiviStageService.soumettreEtape(etapesStage6.get(i).getId(), etuYoussef.getEmail());
            suiviStageService.validerEtape(etapesStage6.get(i).getId(), ensManaa.getEmail(),
                    StatutEtape.VALIDEE, "Étape conforme et validée.");
        }
        suiviStageService.soumettreEtape(etapesStage6.get(3).getId(), etuYoussef.getEmail());
        suiviStageService.validerEtape(etapesStage6.get(3).getId(), ensManaa.getEmail(),
                StatutEtape.A_REVOIR, "Compléter le chapitre sécurité des conteneurs et la conclusion.");

        ReunionSuivi reu6a = suiviStageService.creerReunion(stage6.getId(), new ReunionSuivi(
                LocalDateTime.now().plusDays(2).withHour(16).withMinute(0),
                "Point intermédiaire annulé", "Salle A02", ""));
        reu6a.setStatut(StatutReunion.ANNULEE);
        reu6a.setCompteRendu("Reporté suite à une indisponibilité entreprise.");
        suiviStageService.modifierReunion(reu6a.getId(), reu6a);

        suiviStageService.creerReunion(stage6.getId(), new ReunionSuivi(
                LocalDateTime.now().plusDays(8).withHour(11).withMinute(0),
                "Relecture du rapport final v2", "Salle A05", ""));

        suiviStageService.ajouterObservation(stage6.getId(), ensManaa.getEmail(),
                new Observation(
                        "Critique : renforcer l'isolation des secrets dans les workflows CI.",
                        "Ne jamais commiter de tokens dans GitHub Actions.",
                        true,
                        ensManaa));
        suiviStageService.ajouterObservation(stage6.getId(), ensManaa.getEmail(),
                new Observation(
                        "Les dashboards Grafana sont lisibles et pertinents.",
                        "Exporter les captures haute résolution pour la soutenance.",
                        false,
                        ensManaa));

        // 7. Aymen Othmen : 5/5 validées (100%) SANS évaluation encore — débloque l'évaluation pour Mohamed Zayeni !
        Stage stage7 = new Stage(
                "Architecture Zero-Trust & IAM Microservices",
                "Sécurisation d'un écosystème API via OAuth2/JWT, contrôle d'accès fin et audit centralisé.",
                "Spring Security 6, OAuth2, JWT, Docker, Keycloak",
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 6, 18),
                etuAymen, telnet);
        stage7.setEnseignant(ensZayani);
        stage7 = stageService.creer(stage7);

        deposerTousLivrablesDemo(stage7.getId(), etuAymen.getEmail(), "Zero-Trust & IAM");

        List<EtapeProgression> etapesStage7 = suiviStageService.listerEtapes(stage7.getId());
        for (EtapeProgression etape : etapesStage7) {
            suiviStageService.soumettreEtape(etape.getId(), etuAymen.getEmail());
            suiviStageService.validerEtape(etape.getId(), ensZayani.getEmail(),
                    StatutEtape.VALIDEE, "Validation finale effectuée.");
        }
        suiviStageService.ajouterObservation(stage7.getId(), ensZayani.getEmail(),
                new Observation(
                        "Toutes les étapes sont validées : le stage est prêt pour l'évaluation finale.",
                        "Planifier la soutenance au minimum à J+7.",
                        false,
                        ensZayani));
    }

    private void deposerTousLivrablesDemo(Long stageId, String email, String sujet) {
        suiviStageService.deposerLivrable(stageId, email,
                new Livrable("CDC — " + sujet, "Cahier des charges validé",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.CAHIER_DES_CHARGES, "v1"));
        suiviStageService.deposerLivrable(stageId, email,
                new Livrable("Rapport intermédiaire — " + sujet, "Avancement mi-parcours",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.RAPPORT_INTERMEDIAIRE, "v1"));
        suiviStageService.deposerLivrable(stageId, email,
                new Livrable("Code source — " + sujet, "Dépôt GitHub complet",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.CODE_SOURCE, "v1"));
        suiviStageService.deposerLivrable(stageId, email,
                new Livrable("Rapport final — " + sujet, "Version finale complète",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.RAPPORT_FINAL, "v1"));
        suiviStageService.deposerLivrable(stageId, email,
                new Livrable("Présentation Canva — " + sujet, "Support de soutenance",
                        "https://www.canva.com/design/demo-iit-soutenance",
                        TypeLivrable.PRESENTATION, "v1"));
    }

    private Role creerRoleSiAbsent(String nomRole, String description) {
        return roleRepository.findById(nomRole)
                .orElseGet(() -> roleRepository.save(new Role(nomRole, description)));
    }
}

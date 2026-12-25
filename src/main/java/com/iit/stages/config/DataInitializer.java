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

        enseignantService.creer(new Enseignant(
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

        Entreprise vermeg = entrepriseService.creer(new Entreprise(
                "Vermeg", "FinTech & Assurance", "Rue du Lac Constance, Les Berges du Lac",
                "Tunis", "stages@vermeg.com", "71111222", "Karim Ben Ali"));

        Entreprise telnet = entrepriseService.creer(new Entreprise(
                "Telnet", "Ingénierie Logicielle & Embarqué", "Technopole El Ons",
                "Sfax", "rh@telnet.tn", "74222333", "Amine Trabelsi"));

        Entreprise sofrecom = entrepriseService.creer(new Entreprise(
                "Sofrecom", "Conseil & Développement Digital", "Centre Urbain Nord",
                "Tunis", "recrutement@sofrecom.tn", "71333444", "Sarra Chaabane"));

        Stage stage1 = new Stage(
                "Plateforme Cloud de Suivi des Stages (Spring Boot)",
                "Conception et développement d'une plateforme hybride SSR Thymeleaf + API REST JWT + Docker.",
                "Java 21, Spring Boot 3.5, Spring Security, MySQL, Docker",
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 6, 30),
                etuMoataz, vermeg);
        stage1.setEnseignant(ensZayani);
        stage1 = stageService.creer(stage1);

        suiviStageService.deposerLivrable(stage1.getId(), etuMoataz.getEmail(),
                new Livrable(
                        "Dépôt GitHub Backend & Modèle JPA",
                        "Version initiale du socle Spring Boot et tests H2",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.CODE_SOURCE,
                        "v1.0"));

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
                        "Architecture multi-couches très propre et couverture de tests appréciée.",
                        "Finaliser la conteneurisation Docker Compose avant la prochaine revue.",
                        true,
                        ensZayani));

        Stage stage2 = new Stage(
                "Portail Web Trilingue & Accessibilité SSR",
                "Développement de l'interface serveur Thymeleaf avec internationalisation FR/EN/AR (RTL).",
                "Spring MVC, Thymeleaf, Bootstrap 5, OpenPDF",
                LocalDate.of(2026, 2, 10), LocalDate.of(2026, 6, 20),
                etuMelek, telnet);
        stage2.setEnseignant(ensLouati);
        stage2 = stageService.creer(stage2);

        suiviStageService.deposerLivrable(stage2.getId(), etuMelek.getEmail(),
                new Livrable(
                        "Rapport Final Portail Web Trilingue",
                        "Version complète validée pour soutenance",
                        "https://github.com/moatazz12/gestion-stages-spring-boot-iit",
                        TypeLivrable.RAPPORT_FINAL,
                        "v2.0"));

        List<EtapeProgression> etapesStage2 = suiviStageService.listerEtapes(stage2.getId());
        for (EtapeProgression etape : etapesStage2) {
            suiviStageService.soumettreEtape(etape.getId(), etuMelek.getEmail());
            suiviStageService.validerEtape(etape.getId(), ensLouati.getEmail(),
                    StatutEtape.VALIDEE, "Étape validée avec succès.");
        }
        suiviStageService.enregistrerEvaluation(stage2.getId(),
                new EvaluationStage(18.5, "Excellent travail et soutenance maîtrisée.", LocalDate.now().plusDays(14), true));

        Stage stage3 = new Stage(
                "Dashboard Décisionnel & API REST Découplée",
                "Mise en place d'une API REST sécurisée par JWT consommée par une interface CSR dynamique.",
                "Spring REST, OpenAPI Swagger, JavaScript ES6, Chart.js",
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 7, 15),
                etuYassin, sofrecom);
        stageService.creer(stage3);
    }

    private Role creerRoleSiAbsent(String nomRole, String description) {
        return roleRepository.findById(nomRole)
                .orElseGet(() -> roleRepository.save(new Role(nomRole, description)));
    }
}

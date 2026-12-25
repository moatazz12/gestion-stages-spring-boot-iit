package com.iit.stages.controller.rest;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iit.stages.dto.AuthRequestDTO;
import com.iit.stages.dto.EvaluationStageDTO;
import com.iit.stages.dto.LivrableDTO;
import com.iit.stages.dto.ObservationDTO;
import com.iit.stages.dto.ReunionSuiviDTO;
import com.iit.stages.dto.ValidationEtapeRequestDTO;
import com.iit.stages.model.Administrateur;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Entreprise;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Role;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.StatutReunion;
import com.iit.stages.model.enums.TypeLivrable;
import com.iit.stages.repository.AdministrateurRepository;
import com.iit.stages.repository.EnseignantRepository;
import com.iit.stages.repository.EntrepriseRepository;
import com.iit.stages.repository.EtudiantRepository;
import com.iit.stages.repository.RoleRepository;
import com.iit.stages.repository.StageRepository;
import com.iit.stages.service.IEnseignantService;
import com.iit.stages.service.IEntrepriseService;
import com.iit.stages.service.IEtudiantService;
import com.iit.stages.service.IStageService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Tests d'intégration MockMvc pour Issue #12 :
 * SuiviStageRestController et StatistiqueRestController (codes 200, 201, 204, 400, 401, 403, 404).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SuiviAndStatistiqueRestControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private AdministrateurRepository administrateurRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @Autowired
    private StageRepository stageRepository;

    @Autowired
    private IEtudiantService etudiantService;

    @Autowired
    private IEnseignantService enseignantService;

    @Autowired
    private IEntrepriseService entrepriseService;

    @Autowired
    private IStageService stageService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String enseignantToken;
    private String etudiantToken;
    private Stage stagePrincipal;

    @BeforeEach
    void initialiser() throws Exception {
        Role roleAdmin = roleRepository.findById("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN", "Administrateur pédagogique")));

        Administrateur admin = new Administrateur(
                "Admin", "Suivi", "admin.suivi@iit.tn", passwordEncoder.encode("Admin123!"),
                "74100200", "Direction", "Admin");
        admin.ajouterRole(roleAdmin);
        administrateurRepository.save(admin);

        Enseignant enseignant = enseignantService.creer(new Enseignant(
                "Zayeni", "Mohamed", "ens.suivi@iit.tn", "Ens123!",
                "74200300", "ENS-SUIVI-01", "Spring Boot", "Maître Assistant", 10));

        Etudiant etudiant = etudiantService.creer(new Etudiant(
                "Abida", "Yassin", "etu.suivi@iit.tn", "Etu123!",
                "55300400", "ETU-SUIVI-01", "Génie Logiciel", "3ème année", "2026-2027"));

        Entreprise entreprise = entrepriseService.creer(new Entreprise(
                "Sofrecom", "Télécom & IT", "Technopole", "Sfax",
                "rh@sofrecom.tn", "74111222", "Tuteur Sofrecom"));

        Stage stage = new Stage();
        stage.setTitre("API REST & Interface CSR JWT");
        stage.setDescription("Développement complet du suivi de stage");
        stage.setTechnologies("Spring Boot, REST, JWT");
        stage.setDateDebut(LocalDate.of(2026, 2, 1));
        stage.setDateFin(LocalDate.of(2026, 6, 30));
        stage.setEtudiant(etudiant);
        stage.setEnseignant(enseignant);
        stage.setEntreprise(entreprise);
        stagePrincipal = stageService.creer(stage);

        adminToken = authentifier("admin.suivi@iit.tn", "Admin123!");
        enseignantToken = authentifier("ens.suivi@iit.tn", "Ens123!");
        etudiantToken = authentifier("etu.suivi@iit.tn", "Etu123!");
    }

    @AfterEach
    void nettoyer() {
        stageRepository.deleteAll();
        entrepriseRepository.deleteAll();
        etudiantRepository.deleteAll();
        enseignantRepository.deleteAll();
        administrateurRepository.deleteAll();
    }

    private String authentifier(String email, String motDePasse) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AuthRequestDTO(email, motDePasse))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    void testWorkflowCompletEtapesSoumissionEtValidation() throws Exception {
        // 5 étapes générées automatiquement
        MvcResult etapesResult = mockMvc.perform(get("/api/v1/stages/" + stagePrincipal.getId() + "/etapes")
                        .header("Authorization", "Bearer " + etudiantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andReturn();

        JsonNode etapesJson = objectMapper.readTree(etapesResult.getResponse().getContentAsString());
        Long premiereEtapeId = etapesJson.get(0).get("id").asLong();

        // Sans livrable déposé : 400 Bad Request
        mockMvc.perform(patch("/api/v1/etapes/" + premiereEtapeId + "/soumettre")
                        .header("Authorization", "Bearer " + etudiantToken))
                .andExpect(status().isBadRequest());

        // Dépôt d'un livrable préalable (201)
        LivrableDTO livPrealable = new LivrableDTO();
        livPrealable.setTitre("Cahier des charges v1");
        livPrealable.setUrlLien("https://github.com/moatazz12/gestion-stages-spring-boot-iit");
        livPrealable.setType(TypeLivrable.CAHIER_DES_CHARGES);
        livPrealable.setVersion("1.0");
        mockMvc.perform(post("/api/v1/stages/" + stagePrincipal.getId() + "/livrables")
                        .header("Authorization", "Bearer " + etudiantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(livPrealable)))
                .andExpect(status().isCreated());

        // L'étudiant soumet l'étape (200)
        mockMvc.perform(patch("/api/v1/etapes/" + premiereEtapeId + "/soumettre")
                        .header("Authorization", "Bearer " + etudiantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("SOUMISE"));

        // L'enseignant valide l'étape (200)
        ValidationEtapeRequestDTO validation = new ValidationEtapeRequestDTO(StatutEtape.VALIDEE, "Cahier des charges complet");
        mockMvc.perform(patch("/api/v1/etapes/" + premiereEtapeId + "/valider")
                        .header("Authorization", "Bearer " + enseignantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validation)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("VALIDEE"))
                .andExpect(jsonPath("$.commentaireValidation").value("Cahier des charges complet"));

        // Le pourcentage du stage doit être recalculé à 20% (1/5)
        mockMvc.perform(get("/api/v1/stages/" + stagePrincipal.getId())
                        .header("Authorization", "Bearer " + etudiantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pourcentageAvancement").value(20));
    }

    @Test
    void testCrudReunionsObservationsLivrablesEtEvaluation() throws Exception {
        // 1. Réunion : date passée -> 400, puis POST (201) -> GET (200) -> PUT (200) -> DELETE (204)
        ReunionSuiviDTO reunionDto = new ReunionSuiviDTO();
        reunionDto.setDateReunion(LocalDateTime.now().minusDays(2));
        reunionDto.setSujet("Réunion passée invalide");
        reunionDto.setLieuOuLien("Salle B12");
        reunionDto.setStatut(StatutReunion.PLANIFIEE);

        mockMvc.perform(post("/api/v1/stages/" + stagePrincipal.getId() + "/reunions")
                        .header("Authorization", "Bearer " + enseignantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reunionDto)))
                .andExpect(status().isBadRequest());

        reunionDto.setDateReunion(LocalDateTime.now().plusDays(5).withHour(10).withMinute(0).withSecond(0).withNano(0));
        reunionDto.setSujet("Revue architecture REST");

        MvcResult reunionRes = mockMvc.perform(post("/api/v1/stages/" + stagePrincipal.getId() + "/reunions")
                        .header("Authorization", "Bearer " + enseignantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reunionDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sujet").value("Revue architecture REST"))
                .andReturn();

        Long reunionId = objectMapper.readTree(reunionRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/v1/reunions/prochaines")
                        .header("Authorization", "Bearer " + enseignantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        reunionDto.setCompteRendu("Validation complète des DTOs et endpoints");
        reunionDto.setStatut(StatutReunion.REALISEE);
        mockMvc.perform(put("/api/v1/reunions/" + reunionId)
                        .header("Authorization", "Bearer " + enseignantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reunionDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("REALISEE"));

        // Une réunion REALISEE ne peut plus redevenir PLANIFIEE (400)
        reunionDto.setStatut(StatutReunion.PLANIFIEE);
        mockMvc.perform(put("/api/v1/reunions/" + reunionId)
                        .header("Authorization", "Bearer " + enseignantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reunionDto)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/api/v1/reunions/" + reunionId)
                        .header("Authorization", "Bearer " + enseignantToken))
                .andExpect(status().isNoContent());

        // 2. Observation : POST (201) -> GET (200) -> DELETE (204)
        ObservationDTO obsDto = new ObservationDTO();
        obsDto.setContenu("Bon avancement sur les contrôleurs REST");
        obsDto.setRecommandation("Ajouter des tests MockMvc pour XML");
        obsDto.setImportante(true);

        MvcResult obsRes = mockMvc.perform(post("/api/v1/stages/" + stagePrincipal.getId() + "/observations")
                        .header("Authorization", "Bearer " + enseignantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(obsDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.auteurNomComplet").value("Mohamed Zayeni"))
                .andReturn();

        Long obsId = objectMapper.readTree(obsRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/v1/stages/" + stagePrincipal.getId() + "/observations")
                        .header("Authorization", "Bearer " + etudiantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(delete("/api/v1/observations/" + obsId)
                        .header("Authorization", "Bearer " + enseignantToken))
                .andExpect(status().isNoContent());

        // 3. Livrable : POST par étudiant (201) -> GET (200) -> DELETE par admin (204)
        LivrableDTO livDto = new LivrableDTO();
        livDto.setTitre("Rapport intermédiaire v1");
        livDto.setUrlLien("https://github.com/moatazz12/gestion-stages-spring-boot-iit");
        livDto.setType(TypeLivrable.RAPPORT_INTERMEDIAIRE);
        livDto.setVersion("1.0");

        MvcResult livRes = mockMvc.perform(post("/api/v1/stages/" + stagePrincipal.getId() + "/livrables")
                        .header("Authorization", "Bearer " + etudiantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(livDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titre").value("Rapport intermédiaire v1"))
                .andReturn();

        Long livId = objectMapper.readTree(livRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/v1/stages/" + stagePrincipal.getId() + "/livrables")
                        .header("Authorization", "Bearer " + enseignantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(delete("/api/v1/livrables/" + livId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        // 4. Évaluation finale (1-1) : 204 avant création -> bloquée avant 100% (400)
        mockMvc.perform(get("/api/v1/stages/" + stagePrincipal.getId() + "/evaluation")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        EvaluationStageDTO evalDto = new EvaluationStageDTO();
        evalDto.setNoteEncadrant(18.5);
        evalDto.setAppreciationFinale("Excellent travail technique et méthodologique");
        evalDto.setDateSoutenance(LocalDate.now().plusDays(14));
        evalDto.setValidee(true);

        mockMvc.perform(put("/api/v1/stages/" + stagePrincipal.getId() + "/evaluation")
                        .header("Authorization", "Bearer " + enseignantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(evalDto)))
                .andExpect(status().isBadRequest());

        // Débloquer les 5 étapes avec leurs livrables correspondants puis enregistrer l'évaluation (200)
        TypeLivrable[] typesParOrdre = {
            TypeLivrable.CAHIER_DES_CHARGES,
            TypeLivrable.RAPPORT_INTERMEDIAIRE,
            TypeLivrable.CODE_SOURCE,
            TypeLivrable.RAPPORT_FINAL,
            TypeLivrable.PRESENTATION
        };
        MvcResult etapesRes = mockMvc.perform(get("/api/v1/stages/" + stagePrincipal.getId() + "/etapes")
                        .header("Authorization", "Bearer " + etudiantToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode etapesArr = objectMapper.readTree(etapesRes.getResponse().getContentAsString());
        for (int i = 0; i < 5; i++) {
            LivrableDTO l = new LivrableDTO();
            l.setTitre("Livrable étape " + (i + 1));
            l.setUrlLien("https://github.com/moatazz12/gestion-stages-spring-boot-iit");
            l.setType(typesParOrdre[i]);
            mockMvc.perform(post("/api/v1/stages/" + stagePrincipal.getId() + "/livrables")
                            .header("Authorization", "Bearer " + etudiantToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(l)))
                    .andExpect(status().isCreated());
            long eid = etapesArr.get(i).get("id").asLong();
            mockMvc.perform(patch("/api/v1/etapes/" + eid + "/soumettre")
                            .header("Authorization", "Bearer " + etudiantToken))
                    .andExpect(status().isOk());
            mockMvc.perform(patch("/api/v1/etapes/" + eid + "/valider")
                            .header("Authorization", "Bearer " + enseignantToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    new ValidationEtapeRequestDTO(StatutEtape.VALIDEE, "Validée"))))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(put("/api/v1/stages/" + stagePrincipal.getId() + "/evaluation")
                        .header("Authorization", "Bearer " + enseignantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(evalDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noteEncadrant").value(18.5))
                .andExpect(jsonPath("$.validee").value(true));

        mockMvc.perform(get("/api/v1/stages/" + stagePrincipal.getId() + "/evaluation")
                        .header("Authorization", "Bearer " + etudiantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noteEncadrant").value(18.5));

        // 5. Export CSV et Excel Admin REST
        mockMvc.perform(get("/api/v1/exports/stages.csv")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        MvcResult xlsxRes = mockMvc.perform(get("/api/v1/exports/stages.xlsx")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn();
        String xlsxContentType = xlsxRes.getResponse().getContentType();
        org.junit.jupiter.api.Assertions.assertTrue(
                xlsxContentType != null && xlsxContentType.contains("spreadsheetml.sheet"));

        mockMvc.perform(get("/api/v1/exports/stages.xlsx")
                        .header("Authorization", "Bearer " + etudiantToken))
                .andExpect(status().isForbidden());

        // 6. Export PDF REST (200 application/pdf pour Admin, Étudiant et Encadrant + nom étudiant)
        for (String tok : new String[]{adminToken, etudiantToken, enseignantToken}) {
            MvcResult pdfRes = mockMvc.perform(get("/api/v1/exports/stages/" + stagePrincipal.getId() + "/pdf")
                            .header("Authorization", "Bearer " + tok))
                    .andExpect(status().isOk())
                    .andReturn();
            String cd = pdfRes.getResponse().getHeader("Content-Disposition");
            org.junit.jupiter.api.Assertions.assertTrue(
                    cd != null && cd.contains("fiche-stage-" + stagePrincipal.getId() + "-") && cd.contains(".pdf\""));
        }
    }

    @Test
    void testStatistiquesEtCodesErreurs400_401_403_404() throws Exception {
        // 200 OK sur /api/v1/statistiques pour ADMIN
        mockMvc.perform(get("/api/v1/statistiques")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEtudiants").value(1))
                .andExpect(jsonPath("$.totalEnseignants").value(1))
                .andExpect(jsonPath("$.totalEntreprises").value(1))
                .andExpect(jsonPath("$.totalStages").value(1));

        // 401 Unauthorized sans token
        mockMvc.perform(get("/api/v1/statistiques"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        // 403 Forbidden pour un étudiant sur /api/v1/statistiques
        mockMvc.perform(get("/api/v1/statistiques")
                        .header("Authorization", "Bearer " + etudiantToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        // 403 Forbidden pour un étudiant qui tente de créer une réunion
        ReunionSuiviDTO reunionDto = new ReunionSuiviDTO();
        reunionDto.setDateReunion(LocalDateTime.now().plusDays(7));
        reunionDto.setSujet("Tentative non autorisée");
        mockMvc.perform(post("/api/v1/stages/" + stagePrincipal.getId() + "/reunions")
                        .header("Authorization", "Bearer " + etudiantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reunionDto)))
                .andExpect(status().isForbidden());

        // 400 Bad Request sur validation DTO (réunion sans date ni sujet)
        mockMvc.perform(post("/api/v1/stages/" + stagePrincipal.getId() + "/reunions")
                        .header("Authorization", "Bearer " + enseignantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ReunionSuiviDTO())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.sujet", notNullValue()));

        // 404 Not Found sur stage inexistant
        mockMvc.perform(get("/api/v1/stages/999999/etapes")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}

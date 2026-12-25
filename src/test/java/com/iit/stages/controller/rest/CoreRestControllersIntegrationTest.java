package com.iit.stages.controller.rest;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iit.stages.dto.AffectationRequestDTO;
import com.iit.stages.dto.AuthRequestDTO;
import com.iit.stages.dto.AvancementRequestDTO;
import com.iit.stages.dto.EnseignantRequestDTO;
import com.iit.stages.dto.EntrepriseRequestDTO;
import com.iit.stages.dto.EtudiantRequestDTO;
import com.iit.stages.dto.StageRequestDTO;
import com.iit.stages.model.Administrateur;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Entreprise;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Role;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.repository.AdministrateurRepository;
import com.iit.stages.repository.EnseignantRepository;
import com.iit.stages.repository.EntrepriseRepository;
import com.iit.stages.repository.EtudiantRepository;
import com.iit.stages.repository.RoleRepository;
import com.iit.stages.repository.StageRepository;
import com.iit.stages.service.IEnseignantService;
import com.iit.stages.service.IEntrepriseService;
import com.iit.stages.service.IEtudiantService;
import java.time.LocalDate;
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
 * Tests d'intégration MockMvc pour Issue #11 :
 * AuthRestController, EtudiantRestController, EnseignantRestController,
 * EntrepriseRestController et StageRestController (JSON + XML + JWT).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CoreRestControllersIntegrationTest {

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
    private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String enseignantToken;
    private String etudiantToken;
    private Etudiant etudiantPrincipal;
    private Enseignant enseignantPrincipal;
    private Entreprise entreprisePrincipale;

    @BeforeEach
    void preparerJeuDeDonnees() throws Exception {
        Role roleAdmin = roleRepository.findById("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN", "Administrateur pédagogique")));

        Administrateur admin = new Administrateur(
                "Admin", "IIT", "admin.rest@iit.tn", passwordEncoder.encode("Admin123!"),
                "74100200", "Direction des stages", "Responsable Pédagogique");
        admin.ajouterRole(roleAdmin);
        administrateurRepository.save(admin);

        enseignantPrincipal = enseignantService.creer(new Enseignant(
                "Zayeni", "Mohamed", "ens.rest@iit.tn", "Ens123!",
                "74200300", "ENS-REST-01", "Spring Boot & Architecture", "Maître Assistant", 10));

        etudiantPrincipal = etudiantService.creer(new Etudiant(
                "Abida", "Yassin", "etu.rest@iit.tn", "Etu123!",
                "55300400", "ETU-REST-01", "Génie Logiciel", "3ème année", "2026-2027"));

        entreprisePrincipale = entrepriseService.creer(new Entreprise(
                "Vermeg", "FinTech", "Lac 1", "Tunis",
                "contact@vermeg.tn", "71100200", "Tuteur Vermeg"));

        adminToken = authentifierEtRecupererToken("admin.rest@iit.tn", "Admin123!");
        enseignantToken = authentifierEtRecupererToken("ens.rest@iit.tn", "Ens123!");
        etudiantToken = authentifierEtRecupererToken("etu.rest@iit.tn", "Etu123!");
    }

    @AfterEach
    void nettoyerBase() {
        stageRepository.deleteAll();
        entrepriseRepository.deleteAll();
        etudiantRepository.deleteAll();
        enseignantRepository.deleteAll();
        administrateurRepository.deleteAll();
    }

    private String authentifierEtRecupererToken(String email, String motDePasse) throws Exception {
        AuthRequestDTO req = new AuthRequestDTO(email, motDePasse);
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    void testAuthLoginEchecEtMeSucces() throws Exception {
        AuthRequestDTO mauvais = new AuthRequestDTO("admin.rest@iit.tn", "MauvaisMotDePasse!");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mauvais)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + etudiantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("etu.rest@iit.tn"))
                .andExpect(jsonPath("$.nom").value("Abida"));
    }

    @Test
    void testCrudPagineEtudiantsEtSecuriteRole() throws Exception {
        EtudiantRequestDTO dto = new EtudiantRequestDTO();
        dto.setNom("Triki");
        dto.setPrenom("Moataz");
        dto.setEmail("moataz.crud@iit.tn");
        dto.setMotDePasse("Secret123!");
        dto.setNumeroCarte("ETU-CRUD-99");
        dto.setFiliere("Data Science");
        dto.setNiveau("3ème année");
        dto.setPromotion("2026-2027");

        // Un étudiant ne peut pas créer un autre étudiant (403)
        mockMvc.perform(post("/api/v1/etudiants")
                        .header("Authorization", "Bearer " + etudiantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());

        // Création par ADMIN (201)
        MvcResult createResult = mockMvc.perform(post("/api/v1/etudiants")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("moataz.crud@iit.tn"))
                .andReturn();

        Long idCree = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // Liste paginée avec filtre filière
        mockMvc.perform(get("/api/v1/etudiants?page=0&size=8&filiere=Data Science")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].numeroCarte").value("ETU-CRUD-99"));

        // Modification (200)
        dto.setFiliere("IA & Data");
        mockMvc.perform(put("/api/v1/etudiants/" + idCree)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.filiere").value("IA & Data"));

        // Suppression (204)
        mockMvc.perform(delete("/api/v1/etudiants/" + idCree)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void testCrudEnseignantsEtEntreprises() throws Exception {
        EnseignantRequestDTO ensDto = new EnseignantRequestDTO();
        ensDto.setNom("Ben Salah");
        ensDto.setPrenom("Sami");
        ensDto.setEmail("sami.ens@iit.tn");
        ensDto.setMotDePasse("Secret123!");
        ensDto.setMatricule("ENS-NEW-02");
        ensDto.setSpecialite("Cloud & DevOps");
        ensDto.setGrade("Professeur");
        ensDto.setCapaciteMaxEtudiants(8);

        mockMvc.perform(post("/api/v1/enseignants")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ensDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.matricule").value("ENS-NEW-02"))
                .andExpect(jsonPath("$.nombreStagesEncadres").value(0));

        // Vérifie que la liste paginée fonctionne sans LazyInitializationException
        mockMvc.perform(get("/api/v1/enseignants?page=0&size=8")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        EntrepriseRequestDTO entDto = new EntrepriseRequestDTO();
        entDto.setNom("Telnet Holding");
        entDto.setSecteur("Ingénierie Logicielle");
        entDto.setVille("Sfax");
        entDto.setEmailContact("rh@telnet.tn");
        entDto.setPartenaire(true);

        mockMvc.perform(post("/api/v1/entreprises")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(entDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Telnet Holding"));

        mockMvc.perform(get("/api/v1/entreprises?page=0&size=8&ville=Sfax")
                        .header("Authorization", "Bearer " + etudiantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void testStagesAffectationAvancementEtNegociationJsonXml() throws Exception {
        StageRequestDTO stageDto = new StageRequestDTO();
        stageDto.setTitre("Plateforme Spring Boot PFE");
        stageDto.setDescription("Développement d'une application de suivi de stages");
        stageDto.setTechnologies("Spring Boot, JPA, JWT");
        stageDto.setDateDebut(LocalDate.of(2026, 2, 1));
        stageDto.setDateFin(LocalDate.of(2026, 6, 30));
        stageDto.setStatut(StatutStage.EN_ATTENTE);
        stageDto.setEtudiantId(etudiantPrincipal.getId());
        stageDto.setEntrepriseId(entreprisePrincipale.getId());

        // Création du stage par ADMIN (201)
        MvcResult created = mockMvc.perform(post("/api/v1/stages")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(stageDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titre").value("Plateforme Spring Boot PFE"))
                .andReturn();

        Long stageId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        // Affectation de l'enseignant par ADMIN (200)
        AffectationRequestDTO affectation = new AffectationRequestDTO(enseignantPrincipal.getId());
        mockMvc.perform(patch("/api/v1/stages/" + stageId + "/affectation")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(affectation)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enseignantId").value(enseignantPrincipal.getId()))
                .andExpect(jsonPath("$.statut").value("EN_COURS"));

        // Négociation JSON sur GET /api/v1/stages
        mockMvc.perform(get("/api/v1/stages?page=0&size=8")
                        .header("Authorization", "Bearer " + adminToken)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content", hasSize(1)));

        // Négociation XML sur GET /api/v1/stages (Atelier 5)
        mockMvc.perform(get("/api/v1/stages?page=0&size=8")
                        .header("Authorization", "Bearer " + adminToken)
                        .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("Plateforme Spring Boot PFE")));

        // Négociation XML sur GET /api/v1/stages/{id} (Atelier 5)
        mockMvc.perform(get("/api/v1/stages/" + stageId)
                        .header("Authorization", "Bearer " + adminToken)
                        .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<StageResponseDTO>")));

        // Vue Enseignant : /mes-etudiants
        mockMvc.perform(get("/api/v1/stages/mes-etudiants")
                        .header("Authorization", "Bearer " + enseignantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Vue Étudiant : /mon-stage et déclaration d'avancement
        mockMvc.perform(get("/api/v1/stages/mon-stage")
                        .header("Authorization", "Bearer " + etudiantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(stageId));

        AvancementRequestDTO avancement = new AvancementRequestDTO(55, "API REST et JWT terminés");
        mockMvc.perform(patch("/api/v1/stages/" + stageId + "/avancement")
                        .header("Authorization", "Bearer " + etudiantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(avancement)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pourcentageAvancement").value(55));

        // Un autre étudiant ne peut pas consulter ce stage (403)
        etudiantService.creer(new Etudiant(
                "Autre", "Etudiant", "autre.etu@iit.tn", "Autre123!",
                "55999888", "ETU-AUTRE-02", "Génie Logiciel", "3ème année", "2026-2027"));
        String autreToken = authentifierEtRecupererToken("autre.etu@iit.tn", "Autre123!");

        mockMvc.perform(get("/api/v1/stages/" + stageId)
                        .header("Authorization", "Bearer " + autreToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void testValidationDtoRenvoie400AvecFieldErrors() throws Exception {
        StageRequestDTO invalide = new StageRequestDTO();
        invalide.setTitre("");

        mockMvc.perform(post("/api/v1/stages")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalide)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.titre", notNullValue()));
    }

    @Test
    void publicStudentRegisterReturns201WithJwtAndRejectsDuplicateEmail() throws Exception {
        EtudiantRequestDTO inscription = new EtudiantRequestDTO();
        inscription.setNom("Ben Ali");
        inscription.setPrenom("Salma");
        inscription.setEmail("outsider@gmail.com");
        inscription.setMotDePasse("Signup123!");
        inscription.setTelephone("55112233");
        inscription.setNumeroCarte("ETU-SIGNUP-01");
        inscription.setFiliere("Génie Logiciel");
        inscription.setNiveau("3ème année");
        inscription.setPromotion("2026-2027");

        // Email non institutionnel : 400 Bad Request
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inscription)))
                .andExpect(status().isBadRequest());

        inscription.setEmail("salma.signup@iit.tn");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inscription)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value("salma.signup@iit.tn"))
                .andExpect(jsonPath("$.user.roles", hasSize(1)))
                .andExpect(jsonPath("$.user.roles[0]").value("ROLE_ETUDIANT"));

        // Même email : 409 Conflict
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inscription)))
                .andExpect(status().isConflict());
    }
}

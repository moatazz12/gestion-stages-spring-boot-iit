package com.iit.stages.security;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Role;
import com.iit.stages.repository.EtudiantRepository;
import com.iit.stages.repository.RoleRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tests d'intégration MockMvc validant les deux chaînes Spring Security 6
 * (Stateless JWT pour /api/** et Stateful Session pour /**).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityConfigIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @AfterEach
    void nettoyer() {
        etudiantRepository.deleteAll();
    }

    @Test
    void testApiSansTokenRenvoie401Json() throws Exception {
        mockMvc.perform(get("/api/v1/stages"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.path").value("/api/v1/stages"));
    }

    @Test
    void testApiStatistiquesAvecRoleEtudiantRenvoie403Json() throws Exception {
        Role roleEtu = roleRepository.findById("ROLE_ETUDIANT")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ETUDIANT", "Étudiant stagiaire")));

        Etudiant etudiant = new Etudiant(
                "Abida", "Yassin", "yassin.sec@iit.tn", passwordEncoder.encode("Secret123!"),
                "55300400", "SEC-001", "Data Science", "3ème année", "2026-2027");
        etudiant.ajouterRole(roleEtu);
        etudiantRepository.save(etudiant);

        UserDetails details = userDetailsService.loadUserByUsername("yassin.sec@iit.tn");
        String token = jwtUtil.generateToken(details);

        mockMvc.perform(get("/api/v1/statistiques")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.path").value("/api/v1/statistiques"));
    }

    @Test
    void testSsrAdminSansSessionRedirigeVersLoginEtSwaggerPublic() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", containsString("/login")));

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }

    @Test
    void testCorsPreflightPourFrontendCsr() throws Exception {
        mockMvc.perform(options("/api/v1/auth/login")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
    }
}

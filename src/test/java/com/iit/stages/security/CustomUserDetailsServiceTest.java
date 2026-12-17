package com.iit.stages.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Role;
import com.iit.stages.repository.UtilisateurRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

/**
 * Tests unitaires JUnit 5 + Mockito pour {@link CustomUserDetailsService}.
 */
@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void testLoadUserByUsernameActifEtRoles() {
        Etudiant etudiant = new Etudiant(
                "Triki", "Moataz", "moataz.triki@iit.tn", "$2a$10$hash",
                "55100200", "IIT-01", "GL", "3", "2026");
        etudiant.ajouterRole(new Role("ROLE_ETUDIANT", "Étudiant"));
        etudiant.setActif(true);

        when(utilisateurRepository.findByEmailIgnoreCase("moataz.triki@iit.tn"))
                .thenReturn(Optional.of(etudiant));

        UserDetails details = userDetailsService.loadUserByUsername("moataz.triki@iit.tn");

        assertEquals("moataz.triki@iit.tn", details.getUsername());
        assertEquals("$2a$10$hash", details.getPassword());
        assertTrue(details.isEnabled());
        assertEquals(1, details.getAuthorities().size());
        assertEquals("ROLE_ETUDIANT", details.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    void testUtilisateurDesactiveEtEmailInconnu() {
        Etudiant inactif = new Etudiant(
                "Test", "Inactif", "inactif@iit.tn", "$2a$10$hash",
                "55000000", "IIT-99", "GL", "3", "2026");
        inactif.setActif(false);

        when(utilisateurRepository.findByEmailIgnoreCase("inactif@iit.tn")).thenReturn(Optional.of(inactif));
        UserDetails details = userDetailsService.loadUserByUsername("inactif@iit.tn");
        assertFalse(details.isEnabled());

        when(utilisateurRepository.findByEmailIgnoreCase("inconnu@iit.tn")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("inconnu@iit.tn"));
    }
}

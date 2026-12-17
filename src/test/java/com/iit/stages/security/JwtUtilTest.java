package com.iit.stages.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Tests unitaires JUnit 5 pour {@link JwtUtil} (jjwt 0.12.6).
 */
class JwtUtilTest {

    private static final String SECRET = "IIT-Gestion-Stages-Secret-Test-Key-Minimum-32-Caracteres-2026";

    @Test
    void testGenererExtraireEtValiderToken() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 3600000L);
        UserDetails user = User.withUsername("moataz.triki@iit.tn")
                .password("encoded")
                .authorities("ROLE_ADMIN", "ROLE_ETUDIANT")
                .build();

        String token = jwtUtil.generateToken(user);

        assertEquals("moataz.triki@iit.tn", jwtUtil.extractUsername(token));
        assertEquals(List.of("ROLE_ADMIN", "ROLE_ETUDIANT"), jwtUtil.extractRoles(token));
        assertTrue(jwtUtil.isTokenValid(token, user));
        assertTrue(jwtUtil.isTokenValid(token));

        UserDetails autreUser = User.withUsername("autre@iit.tn").password("x").authorities("ROLE_ETUDIANT").build();
        assertFalse(jwtUtil.isTokenValid(token, autreUser));
        assertFalse(jwtUtil.isTokenValid(token + "corrompu", user));
    }

    @Test
    void testRejeterTokenExpire() {
        JwtUtil jwtExpire = new JwtUtil(SECRET, -1000L);
        UserDetails user = User.withUsername("melek.rekik@iit.tn")
                .password("encoded")
                .authorities("ROLE_ETUDIANT")
                .build();

        String token = jwtExpire.generateToken(user);

        assertFalse(jwtExpire.isTokenValid(token, user));
        assertFalse(jwtExpire.isTokenValid(token));
    }
}

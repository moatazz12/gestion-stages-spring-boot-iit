package com.iit.stages;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class GestionStagesApplicationTests {

    @Test
    void contextLoads() {
        // Vérifie que le contexte Spring Boot démarre correctement avec la base H2 de test
    }
}

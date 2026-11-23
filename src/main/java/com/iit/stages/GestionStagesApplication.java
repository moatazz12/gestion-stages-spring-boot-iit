package com.iit.stages;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée principal de l'application Spring Boot
 * "Gestion des stages et du suivi des étudiants" (IIT — Groupe 1).
 *
 * Placée dans le package racine com.iit.stages afin que Spring Boot scanne
 * automatiquement tous les sous-packages (model, repository, service, dto,
 * controller, security, config, exception) conformément au principe
 * Convention over Configuration (Cours 03).
 */
@SpringBootApplication
public class GestionStagesApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionStagesApplication.class, args);
    }
}

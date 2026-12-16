package com.iit.stages.exception;

/**
 * Exception levée lorsqu'une ressource demandée (étudiant, enseignant, entreprise, stage, etc.)
 * est introuvable en base de données (HTTP 404).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String ressource, Long id) {
        super(ressource + " introuvable avec l'identifiant : " + id);
    }
}

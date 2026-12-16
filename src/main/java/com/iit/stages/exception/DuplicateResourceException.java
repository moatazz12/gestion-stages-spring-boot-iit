package com.iit.stages.exception;

/**
 * Exception levée en cas de doublon sur une donnée unique
 * (ex. email, matricule enseignant ou numéro de carte étudiant déjà utilisé — HTTP 409).
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}

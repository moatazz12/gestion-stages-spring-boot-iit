package com.iit.stages.exception;

/**
 * Exception métier levée lorsqu'une règle fonctionnelle n'est pas respectée
 * (ex. capacité maximale d'un enseignant atteinte, date fin avant date début — HTTP 400).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}

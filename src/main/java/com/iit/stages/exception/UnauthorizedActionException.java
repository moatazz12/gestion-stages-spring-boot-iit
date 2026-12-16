package com.iit.stages.exception;

/**
 * Exception levée lorsqu'un utilisateur authentifié tente d'accéder ou de modifier
 * une ressource qui ne lui appartient pas (HTTP 403).
 */
public class UnauthorizedActionException extends RuntimeException {

    public UnauthorizedActionException(String message) {
        super(message);
    }
}

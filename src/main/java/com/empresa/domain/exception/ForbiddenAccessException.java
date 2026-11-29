package com.empresa.domain.exception;

/**
 * Excepción lanzada cuando un usuario intenta operar sobre un recurso que no le pertenece.
 */
public class ForbiddenAccessException extends RuntimeException {
    public ForbiddenAccessException(String message) {
        super(message);
    }
}

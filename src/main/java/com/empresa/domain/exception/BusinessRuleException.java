package com.empresa.domain.exception;

/**
 * Excepción lanzada cuando se incumple una regla o validación de negocio del dominio.
 */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}

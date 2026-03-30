package com.bms.exception;

/**
 * =============================================
 * Bad Request Exception (400)
 * =============================================
 * Thrown when request data is invalid or business rule is violated.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}

package com.bms.exception;

/**
 * =============================================
 * Resource Not Found Exception (404)
 * =============================================
 * Thrown when a requested entity does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

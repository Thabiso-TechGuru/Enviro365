package com.enviro.assessment.junior.thabiso.exception;

/**
 * Thrown when a requested resource (Investor, Product, etc.)
 * cannot be found in the database.
 *
 * Results in a 404 NOT FOUND response via GlobalExceptionHandler.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
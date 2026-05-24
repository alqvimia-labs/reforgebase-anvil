package com.alqvimialabs.anvil.exceptions;

/**
 * Thrown when a requested resource is not found.
 * Handled by GlobalExceptionHandler to return HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

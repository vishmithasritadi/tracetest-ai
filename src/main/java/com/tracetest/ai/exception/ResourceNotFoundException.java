package com.tracetest.ai.exception;

/**
 * Thrown when a requested resource (TestCase, Bug, Execution) cannot be found by its ID.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceName, Long id) {
        super(String.format("%s not found with ID: %d", resourceName, id));
    }
}

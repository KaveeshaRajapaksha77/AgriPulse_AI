package com.agripulse.telemetry.exception;

/**
 * Exception thrown when a requested telemetry resource cannot be found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

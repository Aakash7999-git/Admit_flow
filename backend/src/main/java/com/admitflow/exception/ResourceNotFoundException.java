package com.admitflow.exception;

/**
 * Thrown when a requested resource does not exist or belongs to another institution.
 * Returning HTTP 404 prevents disclosing whether a cross-tenant record exists.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

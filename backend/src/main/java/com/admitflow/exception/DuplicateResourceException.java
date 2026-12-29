package com.admitflow.exception;

/**
 * Thrown when creating or updating a record conflicts with a uniqueness rule (HTTP 409).
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}

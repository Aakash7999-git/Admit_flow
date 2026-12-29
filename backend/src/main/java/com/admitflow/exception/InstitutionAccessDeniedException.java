package com.admitflow.exception;

/**
 * Thrown when an authenticated user lacks permission for an action within their tenant
 * or attempts to spoof an institution identifier (HTTP 403).
 */
public class InstitutionAccessDeniedException extends RuntimeException {
    public InstitutionAccessDeniedException(String message) {
        super(message);
    }
}

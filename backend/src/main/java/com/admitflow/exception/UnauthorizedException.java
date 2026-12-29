package com.admitflow.exception;

/**
 * Thrown when a request lacks valid authentication context (HTTP 401).
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}

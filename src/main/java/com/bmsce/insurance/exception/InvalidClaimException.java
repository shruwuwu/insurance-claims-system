package com.bmsce.insurance.exception;

/**
 * Custom exception thrown when a claim violates business validation rules.
 * Demonstrates Week 11 Java Concept: Custom Exceptions.
 */
public class InvalidClaimException extends RuntimeException {

    public InvalidClaimException(String message) {
        super(message);
    }
}

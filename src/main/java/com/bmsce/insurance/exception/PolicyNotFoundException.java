package com.bmsce.insurance.exception;

/**
 * Custom exception thrown when a requested insurance policy cannot be found.
 * Demonstrates Week 11 Java Concept: Custom Exceptions.
 */
public class PolicyNotFoundException extends RuntimeException {

    public PolicyNotFoundException(String message) {
        super(message);
    }

    public PolicyNotFoundException(Long policyId) {
        super("Insurance policy not found with ID: " + policyId);
    }
}

package com.bmsce.insurance.exception;

/**
 * Custom exception thrown when simulated premium payment fails.
 * Demonstrates Week 11 Java Concept: Custom Exceptions.
 */
public class PaymentFailedException extends RuntimeException {

    public PaymentFailedException(String message) {
        super(message);
    }
}

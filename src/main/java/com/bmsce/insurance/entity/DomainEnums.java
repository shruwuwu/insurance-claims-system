package com.bmsce.insurance.entity;

/**
 * Simple enumeration classes for domain statuses and categories.
 */
public final class DomainEnums {

    private DomainEnums() {
    }

    public enum Role {
        ADMIN, CUSTOMER
    }

    public enum ProductCategory {
        HEALTH, LIFE, MOTOR, TRAVEL
    }

    public enum ProductStatus {
        ACTIVE, INACTIVE
    }

    public enum PolicyStatus {
        PENDING, ACTIVE, EXPIRED, CANCELLED, REJECTED
    }

    public enum PaymentStatus {
        SUCCESS, FAILED
    }

    public enum ClaimStatus {
        SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED, SETTLED
    }

    public enum Severity {
        LOW, MEDIUM, HIGH
    }
}

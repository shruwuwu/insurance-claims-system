package com.bmsce.insurance.dto;

import com.bmsce.insurance.entity.DomainEnums.PolicyStatus;
import com.bmsce.insurance.entity.DomainEnums.ProductCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PastOrPresent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class PolicyDto {

    private PolicyDto() {
    }

    public static class QuoteRequest {
        @NotNull(message = "Product ID is required")
        private Long productId;

        @NotNull(message = "Coverage amount is required")
        @DecimalMin(value = "1000.00", message = "Coverage amount must be at least 1000")
        @Positive(message = "Coverage amount must be positive")
        private BigDecimal coverageAmount;

        @Min(value = 1, message = "Duration must be at least 1 month")
        private int durationMonths;

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public BigDecimal getCoverageAmount() {
            return coverageAmount;
        }

        public void setCoverageAmount(BigDecimal coverageAmount) {
            this.coverageAmount = coverageAmount;
        }

        public int getDurationMonths() {
            return durationMonths;
        }

        public void setDurationMonths(int durationMonths) {
            this.durationMonths = durationMonths;
        }
    }

    public static class PurchasePolicyRequest {
        @NotNull(message = "Product ID is required")
        private Long productId;

        @DecimalMin(value = "1000.00", message = "Coverage amount must be at least 1000")
        @Positive(message = "Coverage amount must be positive")
        private BigDecimal coverageAmount;
        @Min(value = 1, message = "Duration must be at least 1 month")
        private Integer durationMonths;
        @PastOrPresent(message = "Policy start date cannot be in the future")
        private LocalDate startDate;

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public BigDecimal getCoverageAmount() {
            return coverageAmount;
        }

        public void setCoverageAmount(BigDecimal coverageAmount) {
            this.coverageAmount = coverageAmount;
        }

        public Integer getDurationMonths() {
            return durationMonths;
        }

        public void setDurationMonths(Integer durationMonths) {
            this.durationMonths = durationMonths;
        }

        public LocalDate getStartDate() {
            return startDate;
        }

        public void setStartDate(LocalDate startDate) {
            this.startDate = startDate;
        }
    }

    public record PolicyResponse(
            Long policyId,
            String policyNumber,
            Long customerId,
            String customerName,
            Long productId,
            String productName,
            ProductCategory category,
            BigDecimal coverageAmount,
            BigDecimal premiumAmount,
            LocalDate startDate,
            LocalDate endDate,
            long daysRemaining,
            PolicyStatus policyStatus,
            String summaryLine,
            LocalDateTime createdAt
    ) {
    }
}

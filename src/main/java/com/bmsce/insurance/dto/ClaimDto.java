package com.bmsce.insurance.dto;

import com.bmsce.insurance.entity.DomainEnums.ClaimStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class ClaimDto {

    private ClaimDto() {
    }

    public static class SubmitClaimRequest {
        @NotNull(message = "Policy ID is required")
        private Long policyId;

        @NotNull(message = "Incident date is required")
        @PastOrPresent(message = "Incident date cannot be in the future")
        private LocalDate incidentDate;

        @NotBlank(message = "Incident description is required")
        private String incidentDescription;

        @NotNull(message = "Requested claim amount is required")
        @DecimalMin(value = "100.00", message = "Requested amount must be at least 100")
        @Positive(message = "Requested amount must be positive")
        private BigDecimal requestedAmount;

        public Long getPolicyId() {
            return policyId;
        }

        public void setPolicyId(Long policyId) {
            this.policyId = policyId;
        }

        public LocalDate getIncidentDate() {
            return incidentDate;
        }

        public void setIncidentDate(LocalDate incidentDate) {
            this.incidentDate = incidentDate;
        }

        public String getIncidentDescription() {
            return incidentDescription;
        }

        public void setIncidentDescription(String incidentDescription) {
            this.incidentDescription = incidentDescription;
        }

        public BigDecimal getRequestedAmount() {
            return requestedAmount;
        }

        public void setRequestedAmount(BigDecimal requestedAmount) {
            this.requestedAmount = requestedAmount;
        }
    }

    public static class ApproveClaimRequest {
        @NotNull(message = "Settlement amount is required")
        @DecimalMin(value = "1.00", message = "Settlement amount must be positive")
        @Positive(message = "Settlement amount must be positive")
        private BigDecimal settlementAmount;

        public BigDecimal getSettlementAmount() {
            return settlementAmount;
        }

        public void setSettlementAmount(BigDecimal settlementAmount) {
            this.settlementAmount = settlementAmount;
        }
    }

    public static class RejectClaimRequest {
        @NotBlank(message = "Rejection reason is required")
        private String rejectionReason;

        public String getRejectionReason() {
            return rejectionReason;
        }

        public void setRejectionReason(String rejectionReason) {
            this.rejectionReason = rejectionReason;
        }
    }

    public record ClaimDocumentResponse(
            Long documentId,
            String originalFilename,
            String contentType,
            long fileSize,
            boolean active,
            LocalDateTime uploadedAt
    ) {
    }

    public record ClaimResponse(
            Long claimId,
            String claimNumber,
            Long policyId,
            String policyNumber,
            String productName,
            BigDecimal policyCoverageAmount,
            Long customerId,
            String customerName,
            LocalDate incidentDate,
            String incidentDescription,
            BigDecimal requestedAmount,
            BigDecimal settlementAmount,
            ClaimStatus claimStatus,
            String rejectionReason,
            String reviewedByUsername,
            LocalDateTime reviewedAt,
            LocalDateTime createdAt,
            List<ClaimDocumentResponse> documents,
            List<String> statusTimeline
    ) {
    }
}

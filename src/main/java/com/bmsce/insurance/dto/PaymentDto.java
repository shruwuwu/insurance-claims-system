package com.bmsce.insurance.dto;

import com.bmsce.insurance.entity.DomainEnums.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class PaymentDto {

    private PaymentDto() {
    }

    public static class PaymentRequest {
        @NotNull(message = "Policy ID is required")
        private Long policyId;
        @NotBlank(message = "Payment method is required")
        @Pattern(regexp = "CARD|UPI|NET_BANKING", message = "Choose CARD, UPI, or NET_BANKING")
        private String paymentMethod = "CARD";
        private boolean simulateFailure = false;

        public Long getPolicyId() {
            return policyId;
        }

        public void setPolicyId(Long policyId) {
            this.policyId = policyId;
        }

        public String getPaymentMethod() {
            return paymentMethod;
        }

        public void setPaymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
        }

        public boolean isSimulateFailure() {
            return simulateFailure;
        }

        public void setSimulateFailure(boolean simulateFailure) {
            this.simulateFailure = simulateFailure;
        }
    }

    public record PaymentResponse(
            Long paymentId,
            Long policyId,
            String policyNumber,
            Long customerId,
            String customerName,
            String transactionRef,
            BigDecimal amount,
            String paymentMethod,
            PaymentStatus paymentStatus,
            String failureReason,
            LocalDateTime transactionDate
    ) {
    }

    public record PaymentReceipt(
            String receiptNumber,
            String transactionRef,
            String policyNumber,
            String productName,
            String customerName,
            BigDecimal amount,
            String paymentMethod,
            PaymentStatus paymentStatus,
            LocalDateTime transactionDate
    ) {
    }
}

package com.bmsce.insurance.service;

import com.bmsce.insurance.dto.PaymentDto.*;
import com.bmsce.insurance.entity.Customer;
import com.bmsce.insurance.entity.DomainEnums.PaymentStatus;
import com.bmsce.insurance.entity.DomainEnums.PolicyStatus;
import com.bmsce.insurance.entity.DomainEnums.Severity;
import com.bmsce.insurance.entity.InsurancePolicy;
import com.bmsce.insurance.entity.Payment;
import com.bmsce.insurance.exception.PaymentFailedException;
import com.bmsce.insurance.exception.PolicyNotFoundException;
import com.bmsce.insurance.repository.CustomerRepository;
import com.bmsce.insurance.repository.InsurancePolicyRepository;
import com.bmsce.insurance.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.UUID;

/**
 * Payment service implementation.
 * Demonstrates:
 * - Week 9: Implementing PaymentService interface
 * - Week 10: Exception handling (try, multiple catch blocks, finally)
 * - Week 11: Custom exception (PaymentFailedException, PolicyNotFoundException) with throw/throws
 */
@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final InsurancePolicyRepository policyRepository;
    private final CustomerRepository customerRepository;
    private final SecurityAuditService securityAuditService;
    private final NotificationQueueService notificationQueueService;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              InsurancePolicyRepository policyRepository,
                              CustomerRepository customerRepository,
                              SecurityAuditService securityAuditService,
                              NotificationQueueService notificationQueueService) {
        this.paymentRepository = paymentRepository;
        this.policyRepository = policyRepository;
        this.customerRepository = customerRepository;
        this.securityAuditService = securityAuditService;
        this.notificationQueueService = notificationQueueService;
    }

    @Override
    @Transactional(noRollbackFor = PaymentFailedException.class)
    public PaymentResponse processPayment(String username, PaymentRequest request, boolean isAdmin)
            throws PaymentFailedException {

        String statusOutcome = "PENDING";
        try {
            InsurancePolicy policy = policyRepository.findByIdWithDetails(request.getPolicyId())
                    .orElseThrow(() -> new PolicyNotFoundException(request.getPolicyId()));

            if (!isAdmin && !policy.getCustomer().getUser().getUsername().equals(username)) {
                securityAuditService.recordSecurityEvent(
                        "UNAUTHORIZED_ACCESS", Severity.HIGH, username, "127.0.0.1",
                        "/api/payments", "Customer '" + username + "' attempted to pay for another user's policy #" + policy.getPolicyId()
                );
                throw new SecurityException("You can only pay premiums for your own policies.");
            }

            if (policy.getPolicyStatus() == PolicyStatus.CANCELLED || policy.getPolicyStatus() == PolicyStatus.REJECTED) {
                throw new IllegalArgumentException("Cannot pay premium for a cancelled or rejected policy.");
            }

            String method = (request.getPaymentMethod() != null && !request.getPaymentMethod().isBlank())
                    ? request.getPaymentMethod().trim().toUpperCase()
                    : "CARD";

            Payment payment = new Payment();
            payment.setPolicy(policy);
            payment.setCustomer(policy.getCustomer());
            payment.setTransactionRef(generateTransactionRef());
            payment.setAmount(policy.getPremiumAmount());
            payment.setPaymentMethod(method);
            payment.setTransactionDate(LocalDateTime.now());

            if (request.isSimulateFailure()) {
                payment.setPaymentStatus(PaymentStatus.FAILED);
                payment.setFailureReason("Simulated payment gateway decline (" + method + ")");
                paymentRepository.save(payment);
                statusOutcome = "FAILED";

                securityAuditService.recordAudit(
                        "PAYMENT", payment.getPaymentId(), "PAYMENT_FAILED", username,
                        null, "FAILED", "Failed premium payment " + payment.getTransactionRef() + " for " + policy.getPolicyNumber()
                );
                throw new PaymentFailedException("Simulated payment failed for policy " + policy.getPolicyNumber() + ". Please retry.");
            }

            payment.setPaymentStatus(PaymentStatus.SUCCESS);
            Payment saved = paymentRepository.save(payment);

            if (policy.getPolicyStatus() == PolicyStatus.PENDING) {
                policy.setPolicyStatus(PolicyStatus.ACTIVE);
                policyRepository.save(policy);
                securityAuditService.recordAudit(
                        "POLICY", policy.getPolicyId(), "ACTIVATED", username,
                        "PENDING", "ACTIVE", "Policy activated on payment " + saved.getTransactionRef()
                );
            }

            securityAuditService.recordAudit(
                    "PAYMENT", saved.getPaymentId(), "PAYMENT_SUCCESS", username,
                    null, "SUCCESS", "Paid Rs. " + saved.getAmount() + " for policy " + policy.getPolicyNumber()
            );
            statusOutcome = "SUCCESS";
            return toDto(saved);
        } catch (PaymentFailedException ex) {
            throw ex;
        } catch (IllegalArgumentException ex) {
            statusOutcome = "INVALID_INPUT";
            throw ex;
        } finally {
            // Week 10 finally block: always push transaction completion summary to notification queue
            notificationQueueService.pushNotification("Payment attempt finished with status: " + statusOutcome);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentReceipt getReceipt(Long paymentId, String username, boolean isAdmin) {
        Payment payment = paymentRepository.findByIdWithDetails(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentId));

        if (!isAdmin && !payment.getCustomer().getUser().getUsername().equals(username)) {
            securityAuditService.recordSecurityEvent(
                    "UNAUTHORIZED_ACCESS", Severity.HIGH, username, "127.0.0.1",
                    "/api/payments/" + paymentId + "/receipt",
                    "Customer '" + username + "' attempted to view receipt for payment #" + paymentId
            );
            throw new SecurityException("You are not authorized to view this receipt.");
        }

        return new PaymentReceipt(
                "RCPT-" + payment.getPaymentId(),
                payment.getTransactionRef(),
                payment.getPolicy().getPolicyNumber(),
                payment.getPolicy().getProduct().getProductName(),
                payment.getCustomer().getFullName(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getTransactionDate()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsForUser(String username, boolean isAdmin) {
        List<Payment> payments;
        if (isAdmin) {
            payments = paymentRepository.findAllWithDetails();
        } else {
            Customer customer = customerRepository.findByUserUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Customer profile not found."));
            payments = paymentRepository.findByCustomerIdWithDetails(customer.getCustomerId());
        }
        return payments.stream().map(this::toDto).toList();
    }

    private String generateTransactionRef() {
        return "TXN-" + Year.now().getValue() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private PaymentResponse toDto(Payment p) {
        return new PaymentResponse(
                p.getPaymentId(),
                p.getPolicy().getPolicyId(),
                p.getPolicy().getPolicyNumber(),
                p.getCustomer().getCustomerId(),
                p.getCustomer().getFullName(),
                p.getTransactionRef(),
                p.getAmount(),
                p.getPaymentMethod(),
                p.getPaymentStatus(),
                p.getFailureReason(),
                p.getTransactionDate()
        );
    }
}

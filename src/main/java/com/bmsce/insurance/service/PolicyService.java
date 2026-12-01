package com.bmsce.insurance.service;

import com.bmsce.insurance.dto.PolicyDto.*;
import com.bmsce.insurance.dto.PolicyQuotation;
import com.bmsce.insurance.entity.Customer;
import com.bmsce.insurance.entity.DomainEnums.PolicyStatus;
import com.bmsce.insurance.entity.DomainEnums.ProductStatus;
import com.bmsce.insurance.entity.DomainEnums.Severity;
import com.bmsce.insurance.entity.InsurancePolicy;
import com.bmsce.insurance.entity.InsuranceProduct;
import com.bmsce.insurance.exception.PolicyNotFoundException;
import com.bmsce.insurance.repository.CustomerRepository;
import com.bmsce.insurance.repository.InsurancePolicyRepository;
import com.bmsce.insurance.repository.InsuranceProductRepository;
import com.bmsce.insurance.service.pricing.PremiumCalculator;
import com.bmsce.insurance.util.KeyValue;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Policy business logic.
 * Uses Week 11 (PolicyNotFoundException), Week 13 (KeyValue<T,U> + Wrapper autoboxing),
 * and Week 14 (ArrayList, HashSet, TreeSet, ArrayDeque notifications).
 */
@Service
public class PolicyService {

    private final InsurancePolicyRepository policyRepository;
    private final CustomerRepository customerRepository;
    private final InsuranceProductRepository productRepository;
    private final PremiumCalculator premiumCalculator;
    private final SecurityAuditService securityAuditService;
    private final NotificationQueueService notificationQueueService;

    public PolicyService(InsurancePolicyRepository policyRepository,
                         CustomerRepository customerRepository,
                         InsuranceProductRepository productRepository,
                         PremiumCalculator premiumCalculator,
                         SecurityAuditService securityAuditService,
                         NotificationQueueService notificationQueueService) {
        this.policyRepository = policyRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.premiumCalculator = premiumCalculator;
        this.securityAuditService = securityAuditService;
        this.notificationQueueService = notificationQueueService;
    }

    @Transactional(readOnly = true)
    public PolicyQuotation getQuotation(QuoteRequest request) {
        InsuranceProduct product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + request.getProductId()));
        return premiumCalculator.generateQuotation(product, request.getCoverageAmount(), request.getDurationMonths());
    }

    @Transactional
    public PolicyResponse purchasePolicy(String username, PurchasePolicyRequest request) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Only registered customer profiles can purchase policies."));

        InsuranceProduct product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + request.getProductId()));

        if (product.getStatus() != ProductStatus.ACTIVE) {
            throw new IllegalArgumentException("Selected insurance product is currently inactive.");
        }

        int months = (request.getDurationMonths() != null && request.getDurationMonths() > 0)
                ? request.getDurationMonths()
                : product.getDurationMonths();

        BigDecimal coverage = (request.getCoverageAmount() != null && request.getCoverageAmount().compareTo(BigDecimal.ZERO) > 0)
                ? request.getCoverageAmount()
                : product.getCoverageAmount();

        PolicyQuotation quote = premiumCalculator.generateQuotation(product, coverage, months);
        LocalDate startDate = request.getStartDate() != null ? request.getStartDate() : LocalDate.now();
        LocalDate endDate = startDate.plusMonths(months);

        String policyNumber = generateUniquePolicyNumber();
        InsurancePolicy policy = new InsurancePolicy(
                policyNumber,
                customer,
                product,
                quote.getCoverageAmount(),
                quote.getCalculatedPremium(),
                startDate,
                endDate,
                PolicyStatus.PENDING
        );

        InsurancePolicy saved = policyRepository.save(policy);
        securityAuditService.recordAudit(
                "POLICY", saved.getPolicyId(), "PURCHASED", username,
                null, PolicyStatus.PENDING.name(),
                "Purchased policy " + policyNumber + " for product " + product.getProductName()
        );
        notificationQueueService.pushNotification("New policy " + policyNumber + " purchased by " + customer.getFullName());
        return toDto(saved);
    }

    @Transactional
    public List<PolicyResponse> getPolicies(String username, boolean isAdmin, PolicyStatus statusFilter) {
        List<InsurancePolicy> rawPolicies;
        if (isAdmin) {
            rawPolicies = policyRepository.findAllWithDetails();
        } else {
            Customer customer = customerRepository.findByUserUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Customer profile not found."));
            rawPolicies = policyRepository.findByCustomerIdWithDetails(customer.getCustomerId());
        }

        // Week 14: ArrayList for filtered policies
        List<PolicyResponse> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (InsurancePolicy policy : rawPolicies) {
            if (policy.getPolicyStatus() == PolicyStatus.ACTIVE && policy.getEndDate().isBefore(today)) {
                policy.setPolicyStatus(PolicyStatus.EXPIRED);
                policyRepository.save(policy);
            }
            if (statusFilter == null || policy.getPolicyStatus() == statusFilter) {
                result.add(toDto(policy));
            }
        }
        return result;
    }

    @Transactional(readOnly = true)
    public PolicyResponse getPolicyById(Long policyId, String username, boolean isAdmin) throws PolicyNotFoundException {
        InsurancePolicy policy = policyRepository.findByIdWithDetails(policyId)
                .orElseThrow(() -> new PolicyNotFoundException(policyId));

        if (!isAdmin && !policy.getCustomer().getUser().getUsername().equals(username)) {
            securityAuditService.recordSecurityEvent(
                    "UNAUTHORIZED_ACCESS", Severity.HIGH, username, "127.0.0.1",
                    "/api/policies/" + policyId,
                    "Customer '" + username + "' attempted to view policy #" + policyId + " belonging to another user"
            );
            throw new SecurityException("You are not authorized to view this policy.");
        }
        return toDto(policy);
    }

    @Transactional
    public PolicyResponse renewPolicy(Long policyId, String username, boolean isAdmin) throws PolicyNotFoundException {
        InsurancePolicy policy = policyRepository.findByIdWithDetails(policyId)
                .orElseThrow(() -> new PolicyNotFoundException(policyId));

        if (!isAdmin && !policy.getCustomer().getUser().getUsername().equals(username)) {
            throw new SecurityException("You can only renew your own policies.");
        }
        if (policy.getPolicyStatus() == PolicyStatus.CANCELLED || policy.getPolicyStatus() == PolicyStatus.REJECTED) {
            throw new IllegalArgumentException("Cancelled or rejected policies cannot be renewed.");
        }

        String oldStatus = policy.getPolicyStatus().name();
        LocalDate baseDate = policy.getEndDate().isAfter(LocalDate.now()) ? policy.getEndDate() : LocalDate.now();
        policy.setEndDate(baseDate.plusMonths(policy.getProduct().getDurationMonths()));
        // Week 4: passing InsurancePolicy object to calculatePremium(InsurancePolicy)
        policy.setPremiumAmount(premiumCalculator.calculatePremium(policy));
        policy.setPolicyStatus(PolicyStatus.ACTIVE);

        InsurancePolicy saved = policyRepository.save(policy);
        securityAuditService.recordAudit(
                "POLICY", policyId, "RENEWED", username,
                oldStatus, PolicyStatus.ACTIVE.name(),
                "Renewed policy " + policy.getPolicyNumber() + " until " + policy.getEndDate()
        );
        notificationQueueService.pushNotification("Policy " + policy.getPolicyNumber() + " renewed until " + policy.getEndDate());
        return toDto(saved);
    }

    @Transactional
    public PolicyResponse cancelPolicy(Long policyId, String username, boolean isAdmin) throws PolicyNotFoundException {
        InsurancePolicy policy = policyRepository.findByIdWithDetails(policyId)
                .orElseThrow(() -> new PolicyNotFoundException(policyId));

        if (!isAdmin && !policy.getCustomer().getUser().getUsername().equals(username)) {
            throw new SecurityException("You can only cancel your own policies.");
        }
        if (policy.getPolicyStatus() == PolicyStatus.CANCELLED) {
            throw new IllegalArgumentException("Policy is already cancelled.");
        }

        String oldStatus = policy.getPolicyStatus().name();
        policy.setPolicyStatus(PolicyStatus.CANCELLED);
        InsurancePolicy saved = policyRepository.save(policy);

        securityAuditService.recordAudit(
                "POLICY", policyId, "CANCELLED", username,
                oldStatus, PolicyStatus.CANCELLED.name(),
                "Cancelled policy " + policy.getPolicyNumber()
        );
        notificationQueueService.pushNotification("Policy " + policy.getPolicyNumber() + " was cancelled");
        return toDto(saved);
    }

    @Transactional
    public PolicyResponse approveOrRejectPolicy(Long policyId, boolean approve, String adminUsername) throws PolicyNotFoundException {
        InsurancePolicy policy = policyRepository.findByIdWithDetails(policyId)
                .orElseThrow(() -> new PolicyNotFoundException(policyId));

        String oldStatus = policy.getPolicyStatus().name();
        PolicyStatus newStatus = approve ? PolicyStatus.ACTIVE : PolicyStatus.REJECTED;
        policy.setPolicyStatus(newStatus);
        InsurancePolicy saved = policyRepository.save(policy);

        securityAuditService.recordAudit(
                "POLICY", policyId, approve ? "APPROVED" : "REJECTED", adminUsername,
                oldStatus, newStatus.name(),
                "Admin " + (approve ? "approved" : "rejected") + " policy " + policy.getPolicyNumber()
        );
        notificationQueueService.pushNotification("Policy " + policy.getPolicyNumber() + " " + newStatus.name().toLowerCase());
        return toDto(saved);
    }

    /**
     * Week 13 & Week 14 demonstration: returns sorted policy numbers (TreeSet),
     * unique active policy numbers (HashSet), and generic KeyValue<String, Double> entries.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getPolicyCollectionsSummary(String username, boolean isAdmin) {
        List<PolicyResponse> policies = getPolicies(username, isAdmin, null);
        Set<String> uniqueActiveNumbers = new HashSet<>();
        Set<String> sortedPolicyNumbers = new TreeSet<>();
        List<KeyValue<String, Double>> premiumPairs = new ArrayList<>();

        for (PolicyResponse p : policies) {
            sortedPolicyNumbers.add(p.policyNumber());
            if (p.policyStatus() == PolicyStatus.ACTIVE) {
                uniqueActiveNumbers.add(p.policyNumber());
            }
            // Auto-boxing primitive double into Double wrapper inside KeyValue<String, Double>
            Double premiumBoxed = p.premiumAmount().doubleValue();
            premiumPairs.add(new KeyValue<>(p.policyNumber(), premiumBoxed));
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("uniqueActiveCount", Integer.valueOf(uniqueActiveNumbers.size()));
        summary.put("sortedPolicyNumbers", sortedPolicyNumbers);
        summary.put("policyPremiums", premiumPairs);
        return summary;
    }

    private String generateUniquePolicyNumber() {
        int year = Year.now().getValue();
        long seq = policyRepository.count() + 1;
        String candidate;
        do {
            candidate = String.format("POL-%d-%04d", year, seq++);
        } while (policyRepository.existsByPolicyNumber(candidate));
        return candidate;
    }

    private PolicyResponse toDto(InsurancePolicy p) {
        long daysRemaining = Math.max(0, ChronoUnit.DAYS.between(LocalDate.now(), p.getEndDate()));
        return new PolicyResponse(
                p.getPolicyId(),
                p.getPolicyNumber(),
                p.getCustomer().getCustomerId(),
                p.getCustomer().getFullName(),
                p.getProduct().getProductId(),
                p.getProduct().getProductName(),
                p.getProduct().getCategory(),
                p.getCoverageAmount(),
                p.getPremiumAmount(),
                p.getStartDate(),
                p.getEndDate(),
                daysRemaining,
                p.getPolicyStatus(),
                p.displayDetails(),
                p.getCreatedAt()
        );
    }
}

package com.bmsce.insurance.controller;

import com.bmsce.insurance.entity.Customer;
import com.bmsce.insurance.entity.DomainEnums.*;
import com.bmsce.insurance.entity.Employee;
import com.bmsce.insurance.entity.InsurancePolicy;
import com.bmsce.insurance.repository.*;
import com.bmsce.insurance.service.NotificationQueueService;
import com.bmsce.insurance.util.KeyValue;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ReportController {

    private final CustomerRepository customerRepository;
    private final InsuranceProductRepository productRepository;
    private final InsurancePolicyRepository policyRepository;
    private final PaymentRepository paymentRepository;
    private final ClaimRepository claimRepository;
    private final NotificationQueueService notificationQueueService;

    public ReportController(CustomerRepository customerRepository,
                            InsuranceProductRepository productRepository,
                            InsurancePolicyRepository policyRepository,
                            PaymentRepository paymentRepository,
                            ClaimRepository claimRepository,
                            NotificationQueueService notificationQueueService) {
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.policyRepository = policyRepository;
        this.paymentRepository = paymentRepository;
        this.claimRepository = claimRepository;
        this.notificationQueueService = notificationQueueService;
    }

    @GetMapping("/reports/summary")
    public ResponseEntity<Map<String, Object>> getAdminReports() {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalCustomers", customerRepository.count());
        report.put("totalProducts", productRepository.count());
        report.put("totalPolicies", policyRepository.count());
        report.put("activePolicies", policyRepository.countByPolicyStatus(PolicyStatus.ACTIVE));
        report.put("pendingPolicies", policyRepository.countByPolicyStatus(PolicyStatus.PENDING));
        report.put("totalClaims", claimRepository.count());
        report.put("submittedClaims", claimRepository.countByClaimStatus(ClaimStatus.SUBMITTED));
        report.put("underReviewClaims", claimRepository.countByClaimStatus(ClaimStatus.UNDER_REVIEW));
        report.put("approvedClaims", claimRepository.countByClaimStatus(ClaimStatus.APPROVED));
        report.put("rejectedClaims", claimRepository.countByClaimStatus(ClaimStatus.REJECTED));
        report.put("settledClaims", claimRepository.countByClaimStatus(ClaimStatus.SETTLED));
        report.put("totalRevenue", paymentRepository.sumAmountByStatus(PaymentStatus.SUCCESS));
        report.put("successfulPayments", paymentRepository.countByPaymentStatus(PaymentStatus.SUCCESS));
        report.put("failedPayments", paymentRepository.countByPaymentStatus(PaymentStatus.FAILED));

        // Week 13: Generic KeyValue<String, Integer> with Integer wrapper auto-boxing
        Map<ProductCategory, Integer> counts = new EnumMap<>(ProductCategory.class);
        for (ProductCategory cat : ProductCategory.values()) {
            counts.put(cat, 0);
        }
        for (InsurancePolicy policy : policyRepository.findAllWithDetails()) {
            ProductCategory cat = policy.getProduct().getCategory();
            counts.put(cat, counts.get(cat) + 1);
        }
        List<KeyValue<String, Integer>> categoryBreakdown = new ArrayList<>();
        counts.forEach((cat, count) -> categoryBreakdown.add(new KeyValue<>(cat.name(), count)));

        // Week 6: Employee subclass demonstration
        Employee claimsOfficer = new Employee(
                "Priya Nair", "080-26622130", "BMSCE Insurance Desk, Bengaluru",
                "EMP-101", "Claims & Risk", "Senior Claims Officer"
        );

        report.put("categoryBreakdown", categoryBreakdown);
        report.put("claimsOfficer", claimsOfficer.displayDetails());
        report.put("recentNotifications", notificationQueueService.getRecentNotifications());
        return ResponseEntity.ok(report);
    }

    @GetMapping("/dashboard/customer")
    public ResponseEntity<Map<String, Object>> getCustomerDashboard(Authentication authentication) {
        Customer customer = customerRepository.findByUserUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Customer profile not found."));

        List<InsurancePolicy> myPolicies = policyRepository.findByCustomerIdWithDetails(customer.getCustomerId());
        long activeCount = myPolicies.stream().filter(p -> p.getPolicyStatus() == PolicyStatus.ACTIVE).count();
        long pendingCount = myPolicies.stream().filter(p -> p.getPolicyStatus() == PolicyStatus.PENDING).count();
        BigDecimal totalCoverage = myPolicies.stream()
                .filter(p -> p.getPolicyStatus() == PolicyStatus.ACTIVE)
                .map(InsurancePolicy::getCoverageAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var myPayments = paymentRepository.findByCustomerIdWithDetails(customer.getCustomerId());
        BigDecimal totalPaid = myPayments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.SUCCESS)
                .map(p -> p.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var myClaims = claimRepository.findByCustomerIdWithDetails(customer.getCustomerId());
        long openClaims = myClaims.stream()
                .filter(c -> c.getClaimStatus() == ClaimStatus.SUBMITTED || c.getClaimStatus() == ClaimStatus.UNDER_REVIEW)
                .count();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("customerName", customer.getFullName());
        data.put("totalPolicies", myPolicies.size());
        data.put("activePolicies", activeCount);
        data.put("pendingPolicies", pendingCount);
        data.put("totalActiveCoverage", totalCoverage);
        data.put("totalPaid", totalPaid);
        data.put("totalClaims", myClaims.size());
        data.put("openClaims", openClaims);
        data.put("recentNotifications", notificationQueueService.getRecentNotifications());
        return ResponseEntity.ok(data);
    }
}

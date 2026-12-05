package com.bmsce.insurance;

import com.bmsce.insurance.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ContextAndDatabaseIntegrationTest {

    @Autowired private UserRepository userRepository;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private InsuranceProductRepository productRepository;
    @Autowired private InsurancePolicyRepository policyRepository;
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private ClaimRepository claimRepository;
    @Autowired private SecurityEventRepository securityEventRepository;
    @Autowired private LoginAttemptRepository loginAttemptRepository;
    @Autowired private AuditLogRepository auditLogRepository;

    @Test
    void contextLoadsAndSampleDataExists() {
        assertTrue(userRepository.count() >= 6);
        assertTrue(customerRepository.count() >= 5);
        assertTrue(productRepository.count() >= 4);
        assertTrue(policyRepository.count() >= 5);
        assertTrue(paymentRepository.count() >= 4);
        assertTrue(claimRepository.count() >= 4);
        assertTrue(securityEventRepository.count() >= 3);
        assertTrue(loginAttemptRepository.count() >= 5);
        assertTrue(auditLogRepository.count() >= 3);
    }
}

package com.bmsce.insurance;

import com.bmsce.insurance.dto.PolicyQuotation;
import com.bmsce.insurance.entity.*;
import com.bmsce.insurance.entity.DomainEnums.ProductCategory;
import com.bmsce.insurance.entity.DomainEnums.Role;
import com.bmsce.insurance.exception.InvalidClaimException;
import com.bmsce.insurance.exception.PaymentFailedException;
import com.bmsce.insurance.exception.PolicyNotFoundException;
import com.bmsce.insurance.service.pricing.*;
import com.bmsce.insurance.util.KeyValue;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class JavaConceptsTest {

    @Test
    void testInheritanceAndOverriding() {
        User u = new User("john", "john@example.com", "hash", Role.CUSTOMER);
        Person customer = new Customer(u, "John Doe", "9876543210", "Bengaluru", LocalDate.of(2000, 1, 1), "ID123");
        Person employee = new Employee("Priya Nair", "9988776655", "Bengaluru", "EMP-01", "Claims", "Claims Officer");

        assertTrue(customer.displayDetails().contains("Customer"));
        assertTrue(employee.displayDetails().contains("Employee [EMP-01]"));
    }

    @Test
    void testDynamicMethodDispatchAndOverloading() {
        PremiumCalculator calc = new PremiumCalculator();
        BigDecimal health = calc.calculatePremium(ProductCategory.HEALTH, new BigDecimal("100000.00"), 12);
        BigDecimal life = calc.calculatePremium(ProductCategory.LIFE, new BigDecimal("100000.00"), 12);
        assertEquals(new BigDecimal("3000.00"), health);
        assertEquals(new BigDecimal("1500.00"), life);

        InsuranceProduct product = new InsuranceProduct("Care Shield", ProductCategory.MOTOR, "Motor cover",
                new BigDecimal("200000.00"), new BigDecimal("6750.00"), 12);
        PolicyQuotation quote = calc.generateQuotation(product, null, 12);
        assertNotNull(quote);
        assertEquals(new BigDecimal("6750.00"), quote.getCalculatedPremium());
    }

    @Test
    void testGenericsAndCustomExceptions() {
        KeyValue<String, Double> kv = new KeyValue<>("POL-2026-0001", 3000.0);
        assertEquals("POL-2026-0001", kv.getKey());
        assertEquals(3000.0, kv.getValue());

        assertThrows(PolicyNotFoundException.class, () -> { throw new PolicyNotFoundException(99L); });
        assertThrows(InvalidClaimException.class, () -> { throw new InvalidClaimException("Invalid date"); });
        assertThrows(PaymentFailedException.class, () -> { throw new PaymentFailedException("Card declined"); });
    }

    @Test
    void testBCryptEncoding() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String adminHash = encoder.encode("Admin@123");
        String customerHash = encoder.encode("Customer@123");
        assertTrue(encoder.matches("Admin@123", adminHash));
        assertTrue(encoder.matches("Customer@123", customerHash));
    }
}

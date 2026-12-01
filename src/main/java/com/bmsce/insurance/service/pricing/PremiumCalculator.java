package com.bmsce.insurance.service.pricing;

import com.bmsce.insurance.dto.PolicyQuotation;
import com.bmsce.insurance.entity.DomainEnums.ProductCategory;
import com.bmsce.insurance.entity.InsurancePolicy;
import com.bmsce.insurance.entity.InsuranceProduct;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;

/**
 * Calculates policy premiums and quotations.
 * Demonstrates:
 * - Week 4: Method Overloading (calculatePremium) and Passing Objects as Parameters (pass-by-value)
 * - Week 5: Returning Objects (PolicyQuotation)
 * - Week 7: Dynamic Method Dispatch via AbstractInsurancePlan superclass reference
 */
@Component
public class PremiumCalculator {

    /**
     * Resolves the concrete plan using an AbstractInsurancePlan superclass reference (Week 7).
     */
    public AbstractInsurancePlan resolvePlan(ProductCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Product category is required.");
        }
        return switch (category) {
            case HEALTH -> new HealthInsurancePlan();
            case LIFE -> new LifeInsurancePlan();
            case MOTOR -> new MotorInsurancePlan();
            case TRAVEL -> new TravelInsurancePlan();
        };
    }

    /**
     * Overload 1: Calculate premium directly from category, coverage amount, and duration.
     */
    public BigDecimal calculatePremium(ProductCategory category, BigDecimal coverageAmount, int durationMonths) {
        AbstractInsurancePlan plan = resolvePlan(category); // Dynamic method dispatch
        return plan.calculatePremium(coverageAmount, durationMonths);
    }

    /**
     * Overload 2: Calculate premium by passing an InsuranceProduct object and duration.
     */
    public BigDecimal calculatePremium(InsuranceProduct product, int durationMonths) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        return calculatePremium(product.getCategory(), product.getCoverageAmount(), durationMonths);
    }

    /**
     * Overload 3: Calculate premium by passing an InsurancePolicy object (Week 4 pass-by-value demo).
     */
    public BigDecimal calculatePremium(InsurancePolicy policy) {
        if (policy == null || policy.getProduct() == null) {
            throw new IllegalArgumentException("Policy and product cannot be null.");
        }
        long months = Math.max(1, ChronoUnit.MONTHS.between(policy.getStartDate(), policy.getEndDate()));
        return calculatePremium(policy.getProduct().getCategory(), policy.getCoverageAmount(), (int) months);
    }

    /**
     * Week 5: Returns a newly constructed PolicyQuotation object.
     */
    public PolicyQuotation generateQuotation(InsuranceProduct product, BigDecimal customCoverage, int durationMonths) {
        BigDecimal coverage = (customCoverage != null && customCoverage.compareTo(BigDecimal.ZERO) > 0)
                ? customCoverage
                : product.getCoverageAmount();
        int months = durationMonths > 0 ? durationMonths : product.getDurationMonths();

        AbstractInsurancePlan plan = resolvePlan(product.getCategory());
        BigDecimal premium = plan.calculatePremium(coverage, months);

        return new PolicyQuotation(
                product.getProductId(),
                product.getProductName(),
                product.getCategory(),
                coverage,
                months,
                premium,
                plan.getFormulaDescription()
        );
    }
}

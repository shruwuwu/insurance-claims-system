package com.bmsce.insurance.service.pricing;

import com.bmsce.insurance.entity.DomainEnums.ProductCategory;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Abstract base plan defining shared validation and dynamic premium calculation.
 * Demonstrates Week 7 (Dynamic Method Dispatch) and Week 9 (Abstract Classes).
 */
public abstract class AbstractInsurancePlan {

    public abstract ProductCategory getCategory();

    public abstract BigDecimal getAnnualRateFactor();

    public abstract String getFormulaDescription();

    /**
     * Common validation shared across all insurance plans.
     */
    protected void validateInputs(BigDecimal coverageAmount, int durationMonths) {
        if (coverageAmount == null || coverageAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Coverage amount must be positive.");
        }
        if (durationMonths <= 0) {
            throw new IllegalArgumentException("Duration in months must be positive.");
        }
    }

    /**
     * Polymorphic premium calculation method overridden or specialized by each category plan.
     */
    public BigDecimal calculatePremium(BigDecimal coverageAmount, int durationMonths) {
        validateInputs(coverageAmount, durationMonths);
        BigDecimal years = BigDecimal.valueOf(durationMonths)
                .divide(BigDecimal.valueOf(12), 4, RoundingMode.HALF_UP);
        return coverageAmount.multiply(getAnnualRateFactor())
                .multiply(years)
                .setScale(2, RoundingMode.HALF_UP);
    }
}

package com.bmsce.insurance.service.pricing;

import com.bmsce.insurance.entity.DomainEnums.ProductCategory;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Health Insurance premium calculator (2.5% annual rate + fixed medical admin fee).
 * Demonstrates Week 7 Java Concept: Dynamic Method Dispatch.
 */
public class HealthInsurancePlan extends AbstractInsurancePlan {

    private static final BigDecimal RATE = new BigDecimal("0.025");
    private static final BigDecimal MEDICAL_FEE = new BigDecimal("500.00");

    @Override
    public ProductCategory getCategory() {
        return ProductCategory.HEALTH;
    }

    @Override
    public BigDecimal getAnnualRateFactor() {
        return RATE;
    }

    @Override
    public String getFormulaDescription() {
        return "Health Premium = (Coverage x 2.5% x (DurationMonths / 12)) + Rs. 500 medical processing fee";
    }

    @Override
    public BigDecimal calculatePremium(BigDecimal coverageAmount, int durationMonths) {
        return super.calculatePremium(coverageAmount, durationMonths)
                .add(MEDICAL_FEE)
                .setScale(2, RoundingMode.HALF_UP);
    }
}

package com.bmsce.insurance.service.pricing;

import com.bmsce.insurance.entity.DomainEnums.ProductCategory;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Motor Insurance premium calculator (3.2% annual rate + roadside assistance fee).
 * Demonstrates Week 7 Java Concept: Dynamic Method Dispatch.
 */
public class MotorInsurancePlan extends AbstractInsurancePlan {

    private static final BigDecimal RATE = new BigDecimal("0.032");
    private static final BigDecimal ROADSIDE_FEE = new BigDecimal("350.00");

    @Override
    public ProductCategory getCategory() {
        return ProductCategory.MOTOR;
    }

    @Override
    public BigDecimal getAnnualRateFactor() {
        return RATE;
    }

    @Override
    public String getFormulaDescription() {
        return "Motor Premium = (Coverage x 3.2% x (DurationMonths / 12)) + Rs. 350 roadside assistance";
    }

    @Override
    public BigDecimal calculatePremium(BigDecimal coverageAmount, int durationMonths) {
        return super.calculatePremium(coverageAmount, durationMonths)
                .add(ROADSIDE_FEE)
                .setScale(2, RoundingMode.HALF_UP);
    }
}

package com.bmsce.insurance.service.pricing;

import com.bmsce.insurance.entity.DomainEnums.ProductCategory;
import java.math.BigDecimal;

/**
 * Life Insurance premium calculator (1.5% annual rate).
 * Demonstrates Week 7 Java Concept: Dynamic Method Dispatch.
 */
public class LifeInsurancePlan extends AbstractInsurancePlan {

    private static final BigDecimal RATE = new BigDecimal("0.015");

    @Override
    public ProductCategory getCategory() {
        return ProductCategory.LIFE;
    }

    @Override
    public BigDecimal getAnnualRateFactor() {
        return RATE;
    }

    @Override
    public String getFormulaDescription() {
        return "Life Premium = Coverage x 1.5% x (DurationMonths / 12)";
    }
}

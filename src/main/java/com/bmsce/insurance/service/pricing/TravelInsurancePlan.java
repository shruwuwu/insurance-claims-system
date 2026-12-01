package com.bmsce.insurance.service.pricing;

import com.bmsce.insurance.entity.DomainEnums.ProductCategory;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Travel Insurance premium calculator (4.0% annual rate + international support fee).
 * Demonstrates Week 7 Java Concept: Dynamic Method Dispatch.
 */
public class TravelInsurancePlan extends AbstractInsurancePlan {

    private static final BigDecimal RATE = new BigDecimal("0.040");
    private static final BigDecimal TRAVEL_DESK_FEE = new BigDecimal("200.00");

    @Override
    public ProductCategory getCategory() {
        return ProductCategory.TRAVEL;
    }

    @Override
    public BigDecimal getAnnualRateFactor() {
        return RATE;
    }

    @Override
    public String getFormulaDescription() {
        return "Travel Premium = (Coverage x 4.0% x (DurationMonths / 12)) + Rs. 200 travel desk fee";
    }

    @Override
    public BigDecimal calculatePremium(BigDecimal coverageAmount, int durationMonths) {
        return super.calculatePremium(coverageAmount, durationMonths)
                .add(TRAVEL_DESK_FEE)
                .setScale(2, RoundingMode.HALF_UP);
    }
}

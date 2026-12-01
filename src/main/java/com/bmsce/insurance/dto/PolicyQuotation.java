package com.bmsce.insurance.dto;

import com.bmsce.insurance.entity.DomainEnums.ProductCategory;
import java.math.BigDecimal;

/**
 * Value object returned by premium quotation methods.
 * Demonstrates Week 5 Java Concept: Returning Objects from methods.
 */
public class PolicyQuotation {

    private Long productId;
    private String productName;
    private ProductCategory category;
    private BigDecimal coverageAmount;
    private int durationMonths;
    private BigDecimal calculatedPremium;
    private String formulaSummary;

    public PolicyQuotation() {
    }

    public PolicyQuotation(Long productId, String productName, ProductCategory category,
                           BigDecimal coverageAmount, int durationMonths,
                           BigDecimal calculatedPremium, String formulaSummary) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.coverageAmount = coverageAmount;
        this.durationMonths = durationMonths;
        this.calculatedPremium = calculatedPremium;
        this.formulaSummary = formulaSummary;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public ProductCategory getCategory() {
        return category;
    }

    public void setCategory(ProductCategory category) {
        this.category = category;
    }

    public BigDecimal getCoverageAmount() {
        return coverageAmount;
    }

    public void setCoverageAmount(BigDecimal coverageAmount) {
        this.coverageAmount = coverageAmount;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public void setDurationMonths(int durationMonths) {
        this.durationMonths = durationMonths;
    }

    public BigDecimal getCalculatedPremium() {
        return calculatedPremium;
    }

    public void setCalculatedPremium(BigDecimal calculatedPremium) {
        this.calculatedPremium = calculatedPremium;
    }

    public String getFormulaSummary() {
        return formulaSummary;
    }

    public void setFormulaSummary(String formulaSummary) {
        this.formulaSummary = formulaSummary;
    }
}

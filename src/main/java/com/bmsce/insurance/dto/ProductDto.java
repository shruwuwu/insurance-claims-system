package com.bmsce.insurance.dto;

import com.bmsce.insurance.entity.DomainEnums.ProductCategory;
import com.bmsce.insurance.entity.DomainEnums.ProductStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class ProductDto {

    private ProductDto() {
    }

    public static class ProductRequest {
        @NotBlank(message = "Product name is required")
        private String productName;

        @NotNull(message = "Category is required")
        private ProductCategory category;

        @NotBlank(message = "Description is required")
        private String description;

        @NotNull(message = "Coverage amount is required")
        @DecimalMin(value = "1000.00", message = "Coverage amount must be at least 1000")
        @Positive(message = "Coverage amount must be positive")
        private BigDecimal coverageAmount;

        @DecimalMin(value = "100.00", message = "Base premium must be at least 100")
        @Positive(message = "Base premium must be positive")
        private BigDecimal basePremium;

        @Min(value = 1, message = "Duration must be at least 1 month")
        private int durationMonths = 12;

        private ProductStatus status = ProductStatus.ACTIVE;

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

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public BigDecimal getCoverageAmount() {
            return coverageAmount;
        }

        public void setCoverageAmount(BigDecimal coverageAmount) {
            this.coverageAmount = coverageAmount;
        }

        public BigDecimal getBasePremium() {
            return basePremium;
        }

        public void setBasePremium(BigDecimal basePremium) {
            this.basePremium = basePremium;
        }

        public int getDurationMonths() {
            return durationMonths;
        }

        public void setDurationMonths(int durationMonths) {
            this.durationMonths = durationMonths;
        }

        public ProductStatus getStatus() {
            return status;
        }

        public void setStatus(ProductStatus status) {
            this.status = status;
        }
    }

    public record ProductResponse(
            Long productId,
            String productName,
            ProductCategory category,
            String description,
            BigDecimal coverageAmount,
            BigDecimal basePremium,
            int durationMonths,
            ProductStatus status,
            LocalDateTime createdAt
    ) {
    }
}

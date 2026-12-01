package com.bmsce.insurance.service;

import com.bmsce.insurance.dto.ProductDto.*;
import com.bmsce.insurance.entity.DomainEnums.ProductCategory;
import com.bmsce.insurance.entity.DomainEnums.ProductStatus;
import com.bmsce.insurance.entity.InsuranceProduct;
import com.bmsce.insurance.repository.InsurancePolicyRepository;
import com.bmsce.insurance.repository.InsuranceProductRepository;
import com.bmsce.insurance.service.pricing.PremiumCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final InsuranceProductRepository productRepository;
    private final InsurancePolicyRepository policyRepository;
    private final PremiumCalculator premiumCalculator;
    private final SecurityAuditService securityAuditService;

    public ProductService(InsuranceProductRepository productRepository,
                          InsurancePolicyRepository policyRepository,
                          PremiumCalculator premiumCalculator,
                          SecurityAuditService securityAuditService) {
        this.productRepository = productRepository;
        this.policyRepository = policyRepository;
        this.premiumCalculator = premiumCalculator;
        this.securityAuditService = securityAuditService;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listProducts(boolean activeOnly, ProductCategory category) {
        List<InsuranceProduct> products;
        if (category != null) {
            products = productRepository.findByCategory(category);
        } else if (activeOnly) {
            products = productRepository.findByStatus(ProductStatus.ACTIVE);
        } else {
            products = productRepository.findAll();
        }
        return products.stream()
                .filter(p -> !activeOnly || p.getStatus() == ProductStatus.ACTIVE)
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long productId) {
        InsuranceProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Insurance product not found: " + productId));
        return toDto(product);
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest req, String adminUsername) {
        String name = req.getProductName().trim();
        if (productRepository.existsByProductName(name)) {
            throw new IllegalArgumentException("A product with this name already exists.");
        }

        BigDecimal basePremium = req.getBasePremium() != null
                ? req.getBasePremium()
                : premiumCalculator.calculatePremium(req.getCategory(), req.getCoverageAmount(), req.getDurationMonths());

        InsuranceProduct product = new InsuranceProduct(
                name,
                req.getCategory(),
                req.getDescription().trim(),
                req.getCoverageAmount(),
                basePremium,
                req.getDurationMonths()
        );
        if (req.getStatus() != null) {
            product.setStatus(req.getStatus());
        }

        InsuranceProduct saved = productRepository.save(product);
        securityAuditService.recordAudit(
                "PRODUCT", saved.getProductId(), "CREATED", adminUsername,
                null, saved.getProductName(), "Created product in category " + saved.getCategory()
        );
        return toDto(saved);
    }

    @Transactional
    public ProductResponse updateProduct(Long productId, ProductRequest req, String adminUsername) {
        InsuranceProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Insurance product not found: " + productId));

        String oldName = product.getProductName();
        product.setProductName(req.getProductName().trim());
        product.setCategory(req.getCategory());
        product.setDescription(req.getDescription().trim());
        product.setCoverageAmount(req.getCoverageAmount());
        product.setDurationMonths(req.getDurationMonths());
        if (req.getBasePremium() != null) {
            product.setBasePremium(req.getBasePremium());
        } else {
            product.setBasePremium(premiumCalculator.calculatePremium(
                    req.getCategory(), req.getCoverageAmount(), req.getDurationMonths()));
        }
        if (req.getStatus() != null) {
            product.setStatus(req.getStatus());
        }

        InsuranceProduct saved = productRepository.save(product);
        securityAuditService.recordAudit(
                "PRODUCT", productId, "UPDATED", adminUsername,
                oldName, saved.getProductName(), "Updated product details"
        );
        return toDto(saved);
    }

    @Transactional
    public ProductResponse toggleStatus(Long productId, ProductStatus status, String adminUsername) {
        InsuranceProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Insurance product not found: " + productId));
        ProductStatus oldStatus = product.getStatus();
        product.setStatus(status);
        InsuranceProduct saved = productRepository.save(product);

        securityAuditService.recordAudit(
                "PRODUCT", productId, "STATUS_CHANGED", adminUsername,
                oldStatus.name(), status.name(), "Changed product status for " + product.getProductName()
        );
        return toDto(saved);
    }

    @Transactional
    public String deleteOrDeactivateProduct(Long productId, String adminUsername) {
        InsuranceProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Insurance product not found: " + productId));

        boolean hasPolicies = policyRepository.findAllWithDetails().stream()
                .anyMatch(p -> p.getProduct().getProductId().equals(productId));

        if (hasPolicies) {
            product.setStatus(ProductStatus.INACTIVE);
            productRepository.save(product);
            securityAuditService.recordAudit(
                    "PRODUCT", productId, "DEACTIVATED", adminUsername,
                    "ACTIVE", "INACTIVE", "Deactivated product with existing policies: " + product.getProductName()
            );
            return "Product has existing policies, so it was deactivated (INACTIVE) instead of deleted.";
        }

        productRepository.delete(product);
        securityAuditService.recordAudit(
                "PRODUCT", productId, "DELETED", adminUsername,
                product.getProductName(), null, "Deleted unused insurance product"
        );
        return "Product deleted successfully.";
    }

    private ProductResponse toDto(InsuranceProduct p) {
        return new ProductResponse(
                p.getProductId(),
                p.getProductName(),
                p.getCategory(),
                p.getDescription(),
                p.getCoverageAmount(),
                p.getBasePremium(),
                p.getDurationMonths(),
                p.getStatus(),
                p.getCreatedAt()
        );
    }
}

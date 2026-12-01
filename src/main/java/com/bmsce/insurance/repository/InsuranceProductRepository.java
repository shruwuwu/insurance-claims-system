package com.bmsce.insurance.repository;

import com.bmsce.insurance.entity.DomainEnums.ProductCategory;
import com.bmsce.insurance.entity.DomainEnums.ProductStatus;
import com.bmsce.insurance.entity.InsuranceProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InsuranceProductRepository extends JpaRepository<InsuranceProduct, Long> {
    List<InsuranceProduct> findByStatus(ProductStatus status);
    List<InsuranceProduct> findByCategory(ProductCategory category);
    boolean existsByProductName(String productName);
}

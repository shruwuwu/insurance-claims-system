package com.bmsce.insurance.repository;

import com.bmsce.insurance.entity.DomainEnums.PolicyStatus;
import com.bmsce.insurance.entity.InsurancePolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface InsurancePolicyRepository extends JpaRepository<InsurancePolicy, Long> {

    @Query("SELECT p FROM InsurancePolicy p JOIN FETCH p.customer c JOIN FETCH c.user JOIN FETCH p.product ORDER BY p.policyId DESC")
    List<InsurancePolicy> findAllWithDetails();

    @Query("SELECT p FROM InsurancePolicy p JOIN FETCH p.customer c JOIN FETCH c.user JOIN FETCH p.product WHERE c.customerId = :customerId ORDER BY p.policyId DESC")
    List<InsurancePolicy> findByCustomerIdWithDetails(@Param("customerId") Long customerId);

    @Query("SELECT p FROM InsurancePolicy p JOIN FETCH p.customer c JOIN FETCH c.user JOIN FETCH p.product WHERE p.policyId = :policyId")
    Optional<InsurancePolicy> findByIdWithDetails(@Param("policyId") Long policyId);

    long countByPolicyStatus(PolicyStatus status);

    boolean existsByPolicyNumber(String policyNumber);
}

package com.bmsce.insurance.repository;

import com.bmsce.insurance.entity.Claim;
import com.bmsce.insurance.entity.DomainEnums.ClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    @Query("SELECT cl FROM Claim cl JOIN FETCH cl.policy pol JOIN FETCH pol.product JOIN FETCH cl.customer c JOIN FETCH c.user LEFT JOIN FETCH cl.reviewedBy ORDER BY cl.createdAt DESC")
    List<Claim> findAllWithDetails();

    @Query("SELECT cl FROM Claim cl JOIN FETCH cl.policy pol JOIN FETCH pol.product JOIN FETCH cl.customer c JOIN FETCH c.user LEFT JOIN FETCH cl.reviewedBy WHERE c.customerId = :customerId ORDER BY cl.createdAt DESC")
    List<Claim> findByCustomerIdWithDetails(@Param("customerId") Long customerId);

    @Query("SELECT cl FROM Claim cl JOIN FETCH cl.policy pol JOIN FETCH pol.product JOIN FETCH cl.customer c JOIN FETCH c.user LEFT JOIN FETCH cl.reviewedBy WHERE cl.claimId = :claimId")
    Optional<Claim> findByIdWithDetails(@Param("claimId") Long claimId);

    List<Claim> findByPolicyPolicyIdOrderByCreatedAtDesc(Long policyId);

    long countByClaimStatus(ClaimStatus status);
}

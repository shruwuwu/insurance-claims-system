package com.bmsce.insurance.repository;

import com.bmsce.insurance.entity.ClaimDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ClaimDocumentRepository extends JpaRepository<ClaimDocument, Long> {
    List<ClaimDocument> findByClaimClaimIdOrderByUploadedAtDesc(Long claimId);
    List<ClaimDocument> findByClaimClaimIdAndActiveTrueOrderByUploadedAtDesc(Long claimId);
    Optional<ClaimDocument> findByDocumentIdAndClaimClaimId(Long documentId, Long claimId);
}

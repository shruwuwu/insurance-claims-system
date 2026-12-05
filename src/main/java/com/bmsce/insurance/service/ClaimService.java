package com.bmsce.insurance.service;

import com.bmsce.insurance.dto.ClaimDto.*;
import com.bmsce.insurance.entity.*;
import com.bmsce.insurance.entity.DomainEnums.ClaimStatus;
import com.bmsce.insurance.entity.DomainEnums.PolicyStatus;
import com.bmsce.insurance.entity.DomainEnums.Severity;
import com.bmsce.insurance.exception.InvalidClaimException;
import com.bmsce.insurance.exception.PolicyNotFoundException;
import com.bmsce.insurance.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.*;

/**
 * Claims workflow & secure file upload service.
 * Demonstrates Week 10 (try-catch-finally), Week 11 (InvalidClaimException),
 * and Week 14 (LinkedList for claim history timeline).
 */
@Service
public class ClaimService {

    private static final long MAX_FILE_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "jpg", "jpeg", "png");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf", "image/jpeg", "image/png"
    );

    private final ClaimRepository claimRepository;
    private final ClaimDocumentRepository claimDocumentRepository;
    private final InsurancePolicyRepository policyRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final SecurityAuditService securityAuditService;
    private final NotificationQueueService notificationQueueService;
    private final Path uploadRoot;

    public ClaimService(ClaimRepository claimRepository,
                        ClaimDocumentRepository claimDocumentRepository,
                        InsurancePolicyRepository policyRepository,
                        CustomerRepository customerRepository,
                        UserRepository userRepository,
                        AuditLogRepository auditLogRepository,
                        SecurityAuditService securityAuditService,
                        NotificationQueueService notificationQueueService,
                        @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.claimRepository = claimRepository;
        this.claimDocumentRepository = claimDocumentRepository;
        this.policyRepository = policyRepository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
        this.securityAuditService = securityAuditService;
        this.notificationQueueService = notificationQueueService;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional
    public ClaimResponse submitClaim(String username, SubmitClaimRequest req)
            throws PolicyNotFoundException, InvalidClaimException {

        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Customer profile not found."));

        InsurancePolicy policy = policyRepository.findByIdWithDetails(req.getPolicyId())
                .orElseThrow(() -> new PolicyNotFoundException(req.getPolicyId()));

        if (!policy.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
            securityAuditService.recordSecurityEvent(
                    "UNAUTHORIZED_ACCESS", Severity.HIGH, username, "127.0.0.1",
                    "/api/claims", "Customer '" + username + "' attempted to file a claim on another customer's policy #" + policy.getPolicyId()
            );
            throw new SecurityException("You can only submit claims on your own policies.");
        }

        if (policy.getPolicyStatus() != PolicyStatus.ACTIVE) {
            throw new InvalidClaimException("Claims can only be submitted on ACTIVE policies. Current status: " + policy.getPolicyStatus());
        }

        if (!policy.isEligibleForClaim(req.getIncidentDate())) {
            throw new InvalidClaimException("Incident date (" + req.getIncidentDate() + ") must fall within the policy coverage period ("
                    + policy.getStartDate() + " to " + policy.getEndDate() + ").");
        }

        if (req.getRequestedAmount().compareTo(policy.getCoverageAmount()) > 0) {
            throw new InvalidClaimException("Requested claim amount (" + req.getRequestedAmount()
                    + ") cannot exceed policy coverage amount (" + policy.getCoverageAmount() + ").");
        }

        Claim claim = new Claim();
        claim.setClaimNumber(generateClaimNumber());
        claim.setPolicy(policy);
        claim.setCustomer(customer);
        claim.setIncidentDate(req.getIncidentDate());
        claim.setIncidentDescription(req.getIncidentDescription().trim());
        claim.setRequestedAmount(req.getRequestedAmount());
        claim.setClaimStatus(ClaimStatus.SUBMITTED);

        Claim saved = claimRepository.save(claim);
        securityAuditService.recordAudit(
                "CLAIM", saved.getClaimId(), "SUBMITTED", username,
                null, "SUBMITTED", "Submitted claim " + saved.getClaimNumber() + " for Rs. " + saved.getRequestedAmount()
        );
        notificationQueueService.pushNotification("New claim " + saved.getClaimNumber() + " submitted by " + customer.getFullName());
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> getClaims(String username, boolean isAdmin) {
        List<Claim> claims;
        if (isAdmin) {
            claims = claimRepository.findAllWithDetails();
        } else {
            Customer customer = customerRepository.findByUserUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Customer profile not found."));
            claims = claimRepository.findByCustomerIdWithDetails(customer.getCustomerId());
        }
        return claims.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ClaimResponse getClaimById(Long claimId, String username, boolean isAdmin) {
        Claim claim = claimRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new InvalidClaimException("Claim not found: " + claimId));

        if (!isAdmin && !claim.getCustomer().getUser().getUsername().equals(username)) {
            securityAuditService.recordSecurityEvent(
                    "UNAUTHORIZED_ACCESS", Severity.HIGH, username, "127.0.0.1",
                    "/api/claims/" + claimId,
                    "Customer '" + username + "' attempted to view claim #" + claimId + " belonging to another customer"
            );
            throw new SecurityException("You can only view your own claims.");
        }
        return toDto(claim);
    }

    @Transactional
    public ClaimResponse markUnderReview(Long claimId, String adminUsername) {
        Claim claim = claimRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new InvalidClaimException("Claim not found: " + claimId));
        User admin = userRepository.findByUsername(adminUsername).orElseThrow();

        String oldStatus = claim.getClaimStatus().name();
        claim.setClaimStatus(ClaimStatus.UNDER_REVIEW);
        claim.setReviewedBy(admin);
        claim.setReviewedAt(LocalDateTime.now());
        Claim saved = claimRepository.save(claim);

        securityAuditService.recordAudit(
                "CLAIM", claimId, "UNDER_REVIEW", adminUsername,
                oldStatus, ClaimStatus.UNDER_REVIEW.name(), "Admin started reviewing claim " + claim.getClaimNumber()
        );
        notificationQueueService.pushNotification("Claim " + claim.getClaimNumber() + " moved to UNDER_REVIEW");
        return toDto(saved);
    }

    @Transactional
    public ClaimResponse approveClaim(Long claimId, ApproveClaimRequest req, String adminUsername) {
        Claim claim = claimRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new InvalidClaimException("Claim not found: " + claimId));

        if (req.getSettlementAmount().compareTo(claim.getPolicy().getCoverageAmount()) > 0) {
            throw new InvalidClaimException("Settlement amount cannot exceed policy coverage ("
                    + claim.getPolicy().getCoverageAmount() + ").");
        }
        if (req.getSettlementAmount().compareTo(claim.getRequestedAmount()) > 0) {
            throw new InvalidClaimException("Settlement amount cannot exceed requested claim amount ("
                    + claim.getRequestedAmount() + ").");
        }

        User admin = userRepository.findByUsername(adminUsername).orElseThrow();
        String oldStatus = claim.getClaimStatus().name();

        claim.setClaimStatus(ClaimStatus.APPROVED);
        claim.setSettlementAmount(req.getSettlementAmount());
        claim.setRejectionReason(null);
        claim.setReviewedBy(admin);
        claim.setReviewedAt(LocalDateTime.now());
        Claim saved = claimRepository.save(claim);

        securityAuditService.recordAudit(
                "CLAIM", claimId, "APPROVED", adminUsername,
                oldStatus, ClaimStatus.APPROVED.name(),
                "Approved claim " + claim.getClaimNumber() + " with settlement Rs. " + req.getSettlementAmount()
        );
        notificationQueueService.pushNotification("Claim " + claim.getClaimNumber() + " approved (Rs. " + req.getSettlementAmount() + ")");
        return toDto(saved);
    }

    @Transactional
    public ClaimResponse settleClaim(Long claimId, String adminUsername) {
        Claim claim = claimRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new InvalidClaimException("Claim not found: " + claimId));

        if (claim.getClaimStatus() != ClaimStatus.APPROVED) {
            throw new InvalidClaimException("Only APPROVED claims can be marked as SETTLED.");
        }

        User admin = userRepository.findByUsername(adminUsername).orElseThrow();
        claim.setClaimStatus(ClaimStatus.SETTLED);
        claim.setReviewedBy(admin);
        claim.setReviewedAt(LocalDateTime.now());
        Claim saved = claimRepository.save(claim);

        securityAuditService.recordAudit(
                "CLAIM", claimId, "SETTLED", adminUsername,
                ClaimStatus.APPROVED.name(), ClaimStatus.SETTLED.name(),
                "Marked claim " + claim.getClaimNumber() + " as SETTLED"
        );
        notificationQueueService.pushNotification("Claim " + claim.getClaimNumber() + " settled");
        return toDto(saved);
    }

    @Transactional
    public ClaimResponse rejectClaim(Long claimId, RejectClaimRequest req, String adminUsername) {
        Claim claim = claimRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new InvalidClaimException("Claim not found: " + claimId));

        if (req.getRejectionReason() == null || req.getRejectionReason().isBlank()) {
            throw new InvalidClaimException("Rejection reason must be recorded.");
        }

        User admin = userRepository.findByUsername(adminUsername).orElseThrow();
        String oldStatus = claim.getClaimStatus().name();

        claim.setClaimStatus(ClaimStatus.REJECTED);
        claim.setRejectionReason(req.getRejectionReason().trim());
        claim.setSettlementAmount(BigDecimal.ZERO);
        claim.setReviewedBy(admin);
        claim.setReviewedAt(LocalDateTime.now());
        Claim saved = claimRepository.save(claim);

        securityAuditService.recordAudit(
                "CLAIM", claimId, "REJECTED", adminUsername,
                oldStatus, ClaimStatus.REJECTED.name(),
                "Rejected claim " + claim.getClaimNumber() + ": " + claim.getRejectionReason()
        );
        notificationQueueService.pushNotification("Claim " + claim.getClaimNumber() + " rejected");
        return toDto(saved);
    }

    @Transactional
    public ClaimDocumentResponse uploadDocument(Long claimId, MultipartFile file, String username, boolean isAdmin) {
        Claim claim = claimRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new InvalidClaimException("Claim not found: " + claimId));

        if (!isAdmin && !claim.getCustomer().getUser().getUsername().equals(username)) {
            securityAuditService.recordSecurityEvent(
                    "UNAUTHORIZED_ACCESS", Severity.HIGH, username, "127.0.0.1",
                    "/api/claims/" + claimId + "/documents",
                    "Customer '" + username + "' attempted to upload file to another user's claim #" + claimId
            );
            throw new SecurityException("You can only upload documents for your own claims.");
        }

        ValidatedUpload upload = validateUpload(file, username, "/api/claims/" + claimId + "/documents");

        try {
            Files.createDirectories(uploadRoot);
            String storedFilename = UUID.randomUUID() + "." + upload.extension();
            Path target = uploadRoot.resolve(storedFilename).normalize();
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            ClaimDocument doc = new ClaimDocument();
            doc.setClaim(claim);
            doc.setOriginalFilename(upload.originalName());
            doc.setStoredFilename(storedFilename);
            doc.setContentType(upload.contentType());
            doc.setFileSize(file.getSize());
            doc.setUploadedAt(LocalDateTime.now());
            doc.setActive(true);
            ClaimDocument saved = claimDocumentRepository.save(doc);

            securityAuditService.recordAudit(
                    "CLAIM_DOCUMENT", saved.getDocumentId(), "UPLOADED", username,
                    null, upload.originalName(), "Uploaded supporting document for claim " + claim.getClaimNumber()
            );
            return toDocumentDto(saved);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to store supporting document safely.", ex);
        }
    }

    @Transactional
    public ClaimDocumentResponse replaceDocument(Long claimId, Long docId, MultipartFile file, String adminUsername) {
        ClaimDocument doc = findDocument(claimId, docId);
        if (!doc.isActive()) {
            throw new IllegalArgumentException("Inactive documents cannot be replaced.");
        }
        ValidatedUpload upload = validateUpload(file, adminUsername,
                "/api/claims/" + claimId + "/documents/" + docId);
        String oldName = doc.getOriginalFilename();
        String oldStoredFilename = doc.getStoredFilename();
        String newStoredFilename = UUID.randomUUID() + "." + upload.extension();
        try {
            Files.createDirectories(uploadRoot);
            Path target = uploadRoot.resolve(newStoredFilename).normalize();
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            doc.setOriginalFilename(upload.originalName());
            doc.setStoredFilename(newStoredFilename);
            doc.setContentType(upload.contentType());
            doc.setFileSize(file.getSize());
            doc.setUploadedAt(LocalDateTime.now());
            ClaimDocument saved = claimDocumentRepository.save(doc);
            Files.deleteIfExists(uploadRoot.resolve(oldStoredFilename).normalize());
            securityAuditService.recordAudit("CLAIM_DOCUMENT", docId, "REPLACED", adminUsername,
                    oldName, upload.originalName(), "Administrator replaced a claim document");
            return toDocumentDto(saved);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to replace supporting document safely.", ex);
        }
    }

    @Transactional
    public ClaimDocumentResponse deactivateDocument(Long claimId, Long docId, String adminUsername) {
        ClaimDocument doc = findDocument(claimId, docId);
        if (doc.isActive()) {
            doc.setActive(false);
            claimDocumentRepository.save(doc);
            securityAuditService.recordAudit("CLAIM_DOCUMENT", docId, "DEACTIVATED", adminUsername,
                    "ACTIVE", "INACTIVE", "Administrator removed the document from the claim view");
        }
        return toDocumentDto(doc);
    }

    private ValidatedUpload validateUpload(MultipartFile file, String username, String endpoint) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file cannot be empty.");
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new IllegalArgumentException("File exceeds maximum allowed size of 5 MB.");
        }
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "document";
        if (originalName.contains("..") || originalName.contains("/") || originalName.contains("\\")) {
            securityAuditService.recordSecurityEvent("INVALID_FILE_UPLOAD", Severity.HIGH, username, "127.0.0.1",
                    endpoint, "Blocked path traversal attempt in filename: " + originalName);
            throw new IllegalArgumentException("Invalid filename detected.");
        }
        String extension = extractExtension(originalName);
        String contentType = file.getContentType() != null ? file.getContentType().toLowerCase() : "";
        if (!ALLOWED_EXTENSIONS.contains(extension) || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            securityAuditService.recordSecurityEvent("INVALID_FILE_UPLOAD", Severity.MEDIUM, username, "127.0.0.1",
                    endpoint, "Blocked disallowed file upload '" + originalName + "' (contentType=" + contentType + ")");
            throw new IllegalArgumentException("Only PDF, JPG, JPEG, and PNG supporting documents are allowed.");
        }
        return new ValidatedUpload(originalName, extension, contentType);
    }

    private ClaimDocument findDocument(Long claimId, Long docId) {
        return claimDocumentRepository.findByDocumentIdAndClaimClaimId(docId, claimId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found for claim."));
    }

    private ClaimDocumentResponse toDocumentDto(ClaimDocument doc) {
        return new ClaimDocumentResponse(doc.getDocumentId(), doc.getOriginalFilename(),
                doc.getContentType(), doc.getFileSize(), doc.isActive(), doc.getUploadedAt());
    }

    @Transactional(readOnly = true)
    public LoadedDocument loadDocument(Long claimId, Long docId, String username, boolean isAdmin) {
        Claim claim = claimRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new InvalidClaimException("Claim not found: " + claimId));

        if (!isAdmin && !claim.getCustomer().getUser().getUsername().equals(username)) {
            throw new SecurityException("You are not authorized to download this document.");
        }

        ClaimDocument doc = findDocument(claimId, docId);
        if (!doc.isActive()) {
            throw new IllegalArgumentException("Document is no longer active.");
        }

        try {
            Path filePath = uploadRoot.resolve(doc.getStoredFilename()).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists()) {
                throw new IllegalArgumentException("Document file is missing from storage.");
            }
            return new LoadedDocument(doc.getOriginalFilename(), doc.getContentType(), resource);
        } catch (IOException ex) {
            throw new RuntimeException("Could not read document file.", ex);
        }
    }

    private String extractExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0 || idx == filename.length() - 1) {
            return "";
        }
        return filename.substring(idx + 1).toLowerCase();
    }

    private String generateClaimNumber() {
        return "CLM-" + Year.now().getValue() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private ClaimResponse toDto(Claim c) {
        List<ClaimDocumentResponse> docs = claimDocumentRepository.findByClaimClaimIdAndActiveTrueOrderByUploadedAtDesc(c.getClaimId())
                .stream()
                .map(this::toDocumentDto)
                .toList();

        // Week 14: LinkedList for chronological claim status history
        LinkedList<String> timeline = new LinkedList<>();
        List<AuditLog> audits = auditLogRepository.findByEntityTypeAndEntityIdOrderByCreatedAtDesc("CLAIM", c.getClaimId());
        for (AuditLog a : audits) {
            timeline.addFirst(a.getCreatedAt().toLocalDate() + " - " + a.getAction() + " by " + a.getActorUsername()
                    + (a.getDetails() != null ? " (" + a.getDetails() + ")" : ""));
        }
        if (timeline.isEmpty()) {
            timeline.add(c.getCreatedAt().toLocalDate() + " - " + c.getClaimStatus().name());
        }

        return new ClaimResponse(
                c.getClaimId(),
                c.getClaimNumber(),
                c.getPolicy().getPolicyId(),
                c.getPolicy().getPolicyNumber(),
                c.getPolicy().getProduct().getProductName(),
                c.getPolicy().getCoverageAmount(),
                c.getCustomer().getCustomerId(),
                c.getCustomer().getFullName(),
                c.getIncidentDate(),
                c.getIncidentDescription(),
                c.getRequestedAmount(),
                c.getSettlementAmount(),
                c.getClaimStatus(),
                c.getRejectionReason(),
                c.getReviewedBy() != null ? c.getReviewedBy().getUsername() : null,
                c.getReviewedAt(),
                c.getCreatedAt(),
                docs,
                timeline
        );
    }

    public record LoadedDocument(String originalFilename, String contentType, Resource resource) {
    }

    private record ValidatedUpload(String originalName, String extension, String contentType) {
    }
}

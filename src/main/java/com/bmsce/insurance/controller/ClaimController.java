package com.bmsce.insurance.controller;

import com.bmsce.insurance.dto.ClaimDto.*;
import com.bmsce.insurance.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @GetMapping
    public ResponseEntity<List<ClaimResponse>> listClaims(Authentication authentication) {
        return ResponseEntity.ok(claimService.getClaims(authentication.getName(), isAdmin(authentication)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClaimResponse> getClaim(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(claimService.getClaimById(id, authentication.getName(), isAdmin(authentication)));
    }

    @PostMapping
    public ResponseEntity<ClaimResponse> submitClaim(@Valid @RequestBody SubmitClaimRequest request,
                                                     Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(claimService.submitClaim(authentication.getName(), request));
    }

    @PutMapping("/{id}/review")
    public ResponseEntity<ClaimResponse> markUnderReview(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(claimService.markUnderReview(id, authentication.getName()));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ClaimResponse> approveClaim(@PathVariable Long id,
                                                      @Valid @RequestBody ApproveClaimRequest request,
                                                      Authentication authentication) {
        return ResponseEntity.ok(claimService.approveClaim(id, request, authentication.getName()));
    }

    @PutMapping("/{id}/settle")
    public ResponseEntity<ClaimResponse> settleClaim(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(claimService.settleClaim(id, authentication.getName()));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ClaimResponse> rejectClaim(@PathVariable Long id,
                                                     @Valid @RequestBody RejectClaimRequest request,
                                                     Authentication authentication) {
        return ResponseEntity.ok(claimService.rejectClaim(id, request, authentication.getName()));
    }

    @PostMapping("/{id}/documents")
    public ResponseEntity<ClaimDocumentResponse> uploadDocument(@PathVariable Long id,
                                                                @RequestParam("file") MultipartFile file,
                                                                Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(claimService.uploadDocument(id, file, authentication.getName(), isAdmin(authentication)));
    }

    @GetMapping("/{id}/documents/{docId}")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id,
                                                     @PathVariable Long docId,
                                                     Authentication authentication) {
        ClaimService.LoadedDocument loaded = claimService.loadDocument(
                id, docId, authentication.getName(), isAdmin(authentication));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(loaded.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + loaded.originalFilename() + "\"")
                .body(loaded.resource());
    }

    @PutMapping("/{id}/documents/{docId}")
    public ResponseEntity<ClaimDocumentResponse> replaceDocument(@PathVariable Long id,
                                                                  @PathVariable Long docId,
                                                                  @RequestParam("file") MultipartFile file,
                                                                  Authentication authentication) {
        return ResponseEntity.ok(claimService.replaceDocument(id, docId, file, authentication.getName()));
    }

    @DeleteMapping("/{id}/documents/{docId}")
    public ResponseEntity<ClaimDocumentResponse> deactivateDocument(@PathVariable Long id,
                                                                    @PathVariable Long docId,
                                                                    Authentication authentication) {
        return ResponseEntity.ok(claimService.deactivateDocument(id, docId, authentication.getName()));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}

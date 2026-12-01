package com.bmsce.insurance.controller;

import com.bmsce.insurance.dto.PolicyDto.*;
import com.bmsce.insurance.dto.PolicyQuotation;
import com.bmsce.insurance.entity.DomainEnums.PolicyStatus;
import com.bmsce.insurance.service.PolicyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    @PostMapping("/quote")
    public ResponseEntity<PolicyQuotation> quote(@Valid @RequestBody QuoteRequest request) {
        return ResponseEntity.ok(policyService.getQuotation(request));
    }

    @PostMapping
    public ResponseEntity<PolicyResponse> purchase(@Valid @RequestBody PurchasePolicyRequest request,
                                                   Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(policyService.purchasePolicy(authentication.getName(), request));
    }

    @GetMapping
    public ResponseEntity<List<PolicyResponse>> listPolicies(@RequestParam(required = false) PolicyStatus status,
                                                             Authentication authentication) {
        return ResponseEntity.ok(policyService.getPolicies(authentication.getName(), isAdmin(authentication), status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PolicyResponse> getPolicy(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(policyService.getPolicyById(id, authentication.getName(), isAdmin(authentication)));
    }

    @PutMapping("/{id}/renew")
    public ResponseEntity<PolicyResponse> renew(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(policyService.renewPolicy(id, authentication.getName(), isAdmin(authentication)));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<PolicyResponse> cancel(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(policyService.cancelPolicy(id, authentication.getName(), isAdmin(authentication)));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<PolicyResponse> approve(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(policyService.approveOrRejectPolicy(id, true, authentication.getName()));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<PolicyResponse> reject(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(policyService.approveOrRejectPolicy(id, false, authentication.getName()));
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> summary(Authentication authentication) {
        return ResponseEntity.ok(policyService.getPolicyCollectionsSummary(authentication.getName(), isAdmin(authentication)));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}

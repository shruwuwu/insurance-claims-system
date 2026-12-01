package com.bmsce.insurance.controller;

import com.bmsce.insurance.dto.SecurityDto.*;
import com.bmsce.insurance.service.SecurityAuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/security")
public class SecurityController {

    private final SecurityAuditService securityAuditService;

    public SecurityController(SecurityAuditService securityAuditService) {
        this.securityAuditService = securityAuditService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<SecurityDashboardResponse> getDashboard() {
        return ResponseEntity.ok(securityAuditService.getDashboardSummary());
    }

    @PutMapping("/events/{eventId}/investigate")
    public ResponseEntity<SecurityEventResponse> investigateEvent(@PathVariable Long eventId,
                                                                  Authentication authentication) {
        return ResponseEntity.ok(securityAuditService.markEventInvestigated(eventId, authentication.getName()));
    }

    @PutMapping("/users/{userId}/unlock")
    public ResponseEntity<Map<String, String>> unlockUser(@PathVariable Long userId,
                                                          Authentication authentication) {
        securityAuditService.unlockUserAccount(userId, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "User account unlocked successfully."));
    }
}

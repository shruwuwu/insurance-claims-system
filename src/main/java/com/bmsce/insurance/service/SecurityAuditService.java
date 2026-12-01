package com.bmsce.insurance.service;

import com.bmsce.insurance.dto.SecurityDto.*;
import com.bmsce.insurance.entity.AuditLog;
import com.bmsce.insurance.entity.DomainEnums.Severity;
import com.bmsce.insurance.entity.LoginAttempt;
import com.bmsce.insurance.entity.SecurityEvent;
import com.bmsce.insurance.entity.User;
import com.bmsce.insurance.repository.AuditLogRepository;
import com.bmsce.insurance.repository.LoginAttemptRepository;
import com.bmsce.insurance.repository.SecurityEventRepository;
import com.bmsce.insurance.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Central service for recording login attempts, security events, and audit logs.
 * All dashboard numbers are calculated directly from MySQL records.
 */
@Service
public class SecurityAuditService {

    private final SecurityEventRepository securityEventRepository;
    private final LoginAttemptRepository loginAttemptRepository;
    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public SecurityAuditService(SecurityEventRepository securityEventRepository,
                                LoginAttemptRepository loginAttemptRepository,
                                AuditLogRepository auditLogRepository,
                                UserRepository userRepository) {
        this.securityEventRepository = securityEventRepository;
        this.loginAttemptRepository = loginAttemptRepository;
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void recordLoginAttempt(String username, String ipAddress, boolean success, String failureReason) {
        LoginAttempt attempt = new LoginAttempt();
        attempt.setUsername(username != null ? username : "unknown");
        attempt.setIpAddress(ipAddress);
        attempt.setSuccess(success);
        attempt.setFailureReason(failureReason);
        attempt.setAttemptedAt(LocalDateTime.now());
        loginAttemptRepository.save(attempt);
    }

    @Transactional
    public void recordSecurityEvent(String eventType, Severity severity, String username,
                                    String ipAddress, String endpoint, String details) {
        SecurityEvent event = new SecurityEvent();
        event.setEventType(eventType);
        event.setSeverity(severity);
        event.setUsername(username);
        event.setIpAddress(ipAddress);
        event.setEndpoint(endpoint);
        event.setDetails(details);
        event.setInvestigated(false);
        securityEventRepository.save(event);
    }

    @Transactional
    public void recordAudit(String entityType, Long entityId, String action, String actorUsername,
                            String oldValue, String newValue, String details) {
        AuditLog log = new AuditLog();
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setAction(action);
        log.setActorUsername(actorUsername != null ? actorUsername : "system");
        log.setOldValue(oldValue);
        log.setNewValue(newValue);
        log.setDetails(details);
        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public SecurityDashboardResponse getDashboardSummary() {
        long failedLogins = loginAttemptRepository.countBySuccessFalse();
        long successfulLogins = loginAttemptRepository.countBySuccessTrue();
        long highSeverity = securityEventRepository.countBySeverity(Severity.HIGH);
        long mediumSeverity = securityEventRepository.countBySeverity(Severity.MEDIUM);
        long unauthorized = securityEventRepository.countByEventType("UNAUTHORIZED_ACCESS")
                + securityEventRepository.countByEventType("UNAUTHENTICATED_API_ACCESS");
        long uninvestigated = securityEventRepository.countByInvestigatedFalse();

        List<SecurityEventResponse> events = securityEventRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .limit(50)
                .map(this::toEventDto)
                .toList();

        List<LoginAttemptResponse> attempts = loginAttemptRepository.findTop50ByOrderByAttemptedAtDesc()
                .stream()
                .map(a -> new LoginAttemptResponse(
                        a.getAttemptId(), a.getUsername(), a.getIpAddress(),
                        a.isSuccess(), a.getFailureReason(), a.getAttemptedAt()))
                .toList();

        List<AuditLogResponse> audits = auditLogRepository.findTop100ByOrderByCreatedAtDesc()
                .stream()
                .map(a -> new AuditLogResponse(
                        a.getAuditId(), a.getEntityType(), a.getEntityId(), a.getAction(),
                        a.getActorUsername(), a.getOldValue(), a.getNewValue(),
                        a.getDetails(), a.getCreatedAt()))
                .toList();

        List<LockedUserResponse> lockedUsers = userRepository.findAll().stream()
                .filter(User::isAccountLocked)
                .map(u -> new LockedUserResponse(
                        u.getUserId(), u.getUsername(), u.getEmail(),
                        u.getFailedAttempts(), u.getLockUntil()))
                .toList();

        return new SecurityDashboardResponse(
                failedLogins,
                successfulLogins,
                highSeverity + mediumSeverity,
                unauthorized,
                uninvestigated,
                highSeverity,
                events,
                attempts,
                audits,
                lockedUsers
        );
    }

    @Transactional
    public SecurityEventResponse markEventInvestigated(Long eventId, String adminUsername) {
        SecurityEvent event = securityEventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Security event not found: " + eventId));
        event.setInvestigated(true);
        SecurityEvent saved = securityEventRepository.save(event);
        recordAudit("SECURITY_EVENT", eventId, "INVESTIGATED", adminUsername,
                "false", "true", "Marked security event #" + eventId + " as investigated");
        return toEventDto(saved);
    }

    @Transactional
    public void unlockUserAccount(Long userId, String adminUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        user.setAccountLocked(false);
        user.setFailedAttempts(0);
        user.setLockUntil(null);
        userRepository.save(user);
        recordAudit("USER", userId, "ACCOUNT_UNLOCKED", adminUsername,
                "LOCKED", "UNLOCKED", "Admin unlocked user account: " + user.getUsername());
    }

    public String extractClientIp(HttpServletRequest request) {
        if (request == null) {
            return "127.0.0.1";
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private SecurityEventResponse toEventDto(SecurityEvent e) {
        return new SecurityEventResponse(
                e.getEventId(), e.getEventType(), e.getSeverity(), e.getUsername(),
                e.getIpAddress(), e.getEndpoint(), e.getDetails(),
                e.isInvestigated(), e.getCreatedAt()
        );
    }
}

package com.bmsce.insurance.dto;

import com.bmsce.insurance.entity.DomainEnums.Severity;
import java.time.LocalDateTime;
import java.util.List;

public final class SecurityDto {

    private SecurityDto() {
    }

    public record SecurityEventResponse(
            Long eventId,
            String eventType,
            Severity severity,
            String username,
            String ipAddress,
            String endpoint,
            String details,
            boolean investigated,
            LocalDateTime createdAt
    ) {
    }

    public record LoginAttemptResponse(
            Long attemptId,
            String username,
            String ipAddress,
            boolean success,
            String failureReason,
            LocalDateTime attemptedAt
    ) {
    }

    public record AuditLogResponse(
            Long auditId,
            String entityType,
            Long entityId,
            String action,
            String actorUsername,
            String oldValue,
            String newValue,
            String details,
            LocalDateTime createdAt
    ) {
    }

    public record LockedUserResponse(
            Long userId,
            String username,
            String email,
            int failedAttempts,
            LocalDateTime lockUntil
    ) {
    }

    public record SecurityDashboardResponse(
            long totalFailedLogins,
            long totalSuccessfulLogins,
            long suspiciousActivities,
            long unauthorizedAccessAttempts,
            long uninvestigatedEvents,
            long highSeverityEvents,
            List<SecurityEventResponse> recentEvents,
            List<LoginAttemptResponse> recentLoginAttempts,
            List<AuditLogResponse> recentAuditLogs,
            List<LockedUserResponse> lockedUsers
    ) {
    }
}

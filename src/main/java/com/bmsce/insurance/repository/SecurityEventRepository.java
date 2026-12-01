package com.bmsce.insurance.repository;

import com.bmsce.insurance.entity.DomainEnums.Severity;
import com.bmsce.insurance.entity.SecurityEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SecurityEventRepository extends JpaRepository<SecurityEvent, Long> {
    List<SecurityEvent> findAllByOrderByCreatedAtDesc();
    long countBySeverity(Severity severity);
    long countByEventType(String eventType);
    long countByInvestigatedFalse();
}

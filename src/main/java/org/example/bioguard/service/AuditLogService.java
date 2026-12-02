
package org.example.bioguard.service;

import org.example.bioguard.entity.AuditLog;
import org.example.bioguard.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public AuditLog logEvent(
            String actorEmail,
            String action,
            String entityType,
            String entityId,
            String description,
            String status
    ) {
        AuditLog auditLog = new AuditLog();

        auditLog.setActorEmail(actorEmail);
        auditLog.setAction(action);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setDescription(description);
        auditLog.setStatus(status);

        return auditLogRepository.save(auditLog);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByActor(String actorEmail) {
        return auditLogRepository
                .findByActorEmailOrderByCreatedAtDesc(actorEmail);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByAction(String action) {
        return auditLogRepository
                .findByActionOrderByCreatedAtDesc(action);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByStatus(String status) {
        return auditLogRepository
                .findByStatusOrderByCreatedAtDesc(status);
    }
}


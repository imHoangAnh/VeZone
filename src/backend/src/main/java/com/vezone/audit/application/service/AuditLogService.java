package com.vezone.audit.application.service;

import java.util.Collection;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vezone.audit.infrastructure.persistence.AuditLogEntity;
import com.vezone.audit.infrastructure.persistence.AuditLogJpaRepository;

@Service
public class AuditLogService {

    private final AuditLogJpaRepository auditLogs;

    public AuditLogService(AuditLogJpaRepository auditLogs) {
        this.auditLogs = auditLogs;
    }

    @Transactional
    public void record(UUID actorId, Collection<String> actorRoles, String action, String targetType, String targetId, String metadata) {
        String roleText = actorRoles == null ? "" : String.join(",", actorRoles);
        auditLogs.save(new AuditLogEntity(actorId, roleText, action, targetType, targetId, metadata));
    }
}

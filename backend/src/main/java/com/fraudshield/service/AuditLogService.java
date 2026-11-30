package com.fraudshield.service;

import com.fraudshield.entity.AuditLogEntity;
import com.fraudshield.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void record(String username, String action, String resourceType, String resourceId, String details, String ip) {
        AuditLogEntity log = new AuditLogEntity();
        log.setUsername(username != null ? username : "system");
        log.setAction(action);
        log.setResourceType(resourceType);
        log.setResourceId(resourceId);
        log.setDetails(details);
        log.setIpAddress(ip);
        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public Page<AuditLogEntity> getAuditLogs(Pageable pageable) {
        return auditLogRepository.findAllByOrderByCreatedAtDesc(pageable);
    }
}

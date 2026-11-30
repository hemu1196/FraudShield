package com.fraudshield.service;

import com.fraudshield.dto.AlertDtos.*;
import com.fraudshield.entity.FraudAlertEntity;
import com.fraudshield.entity.InvestigationCaseEntity;
import com.fraudshield.exception.ResourceNotFoundException;
import com.fraudshield.repository.FraudAlertRepository;
import com.fraudshield.repository.InvestigationCaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class AlertService {

    private final FraudAlertRepository alertRepository;
    private final InvestigationCaseRepository caseRepository;
    private final AuditLogService auditLogService;
    private final RealtimeNotificationService notificationService;

    public AlertService(
            FraudAlertRepository alertRepository,
            InvestigationCaseRepository caseRepository,
            AuditLogService auditLogService,
            RealtimeNotificationService notificationService
    ) {
        this.alertRepository = alertRepository;
        this.caseRepository = caseRepository;
        this.auditLogService = auditLogService;
        this.notificationService = notificationService;
    }

    @Transactional
    public FraudAlertEntity createAlert(String txId, int score, String severity, String summary) {
        FraudAlertEntity alert = new FraudAlertEntity();
        alert.setId("ALT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        alert.setTransactionId(txId);
        alert.setRiskScore(score);
        alert.setSeverity(severity);
        alert.setStatus("OPEN");
        alert.setTriggerSummary(summary);
        alert.setCreatedAt(Instant.now());

        FraudAlertEntity saved = alertRepository.save(alert);
        notificationService.broadcastAlert(toDto(saved));
        return saved;
    }

    @Transactional(readOnly = true)
    public Page<AlertResponse> getAlerts(String status, Pageable pageable) {
        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
            return alertRepository.findByStatusOrderByRiskScoreDesc(status.toUpperCase(), pageable).map(this::toDto);
        }
        return alertRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public AlertResponse getAlertById(String id) {
        return alertRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + id));
    }

    @Transactional
    public AlertResponse assignAlert(String alertId, String analystUsername, String operatorUsername) {
        FraudAlertEntity alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + alertId));

        alert.setAssignedTo(analystUsername);
        alert.setStatus("ASSIGNED");
        FraudAlertEntity saved = alertRepository.save(alert);

        // Auto-create investigation case if not already present
        if (caseRepository.findByAlertId(alertId).isEmpty()) {
            InvestigationCaseEntity icase = new InvestigationCaseEntity();
            icase.setId("CASE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            icase.setAlertId(alertId);
            icase.setCaseNumber("INV-" + System.currentTimeMillis());
            icase.setAssignedAnalyst(analystUsername);
            icase.setStatus("IN_PROGRESS");
            icase.setCreatedAt(Instant.now());
            icase.setUpdatedAt(Instant.now());
            caseRepository.save(icase);
        }

        auditLogService.record(operatorUsername, "ASSIGN_ALERT", "ALERT", alertId, "Assigned to " + analystUsername, null);
        return toDto(saved);
    }

    @Transactional
    public AlertResponse resolveAlert(String alertId, ResolveAlertRequest request, String operatorUsername) {
        FraudAlertEntity alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + alertId));

        alert.setStatus(request.resolutionStatus() != null ? request.resolutionStatus() : "RESOLVED");
        alert.setResolvedAt(Instant.now());
        FraudAlertEntity saved = alertRepository.save(alert);

        auditLogService.record(operatorUsername, "RESOLVE_ALERT", "ALERT", alertId, request.resolutionReason(), null);
        return toDto(saved);
    }

    public AlertResponse toDto(FraudAlertEntity entity) {
        return new AlertResponse(
                entity.getId(),
                entity.getTransactionId(),
                entity.getRiskScore(),
                entity.getSeverity(),
                entity.getStatus(),
                entity.getAssignedTo(),
                entity.getTriggerSummary(),
                entity.getCreatedAt(),
                entity.getResolvedAt()
        );
    }
}

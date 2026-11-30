package com.fraudshield.service;

import com.fraudshield.engine.rule.FraudRule;
import com.fraudshield.engine.scoring.RiskScoringEngine;
import com.fraudshield.entity.FraudRuleEntity;
import com.fraudshield.entity.FraudRuleVersionEntity;
import com.fraudshield.exception.ResourceNotFoundException;
import com.fraudshield.repository.FraudRuleRepository;
import com.fraudshield.repository.FraudRuleVersionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class RuleManagementService {

    private final FraudRuleRepository ruleRepository;
    private final FraudRuleVersionRepository versionRepository;
    private final RiskScoringEngine scoringEngine;
    private final AuditLogService auditLogService;

    public RuleManagementService(
            FraudRuleRepository ruleRepository,
            FraudRuleVersionRepository versionRepository,
            RiskScoringEngine scoringEngine,
            AuditLogService auditLogService
    ) {
        this.ruleRepository = ruleRepository;
        this.versionRepository = versionRepository;
        this.scoringEngine = scoringEngine;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public List<FraudRuleEntity> getAllRules() {
        return ruleRepository.findAll();
    }

    @Transactional
    public FraudRuleEntity updateRule(String ruleId, int weight, boolean enabled, String username) {
        FraudRuleEntity entity = ruleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("Rule not found: " + ruleId));

        entity.setCurrentWeight(weight);
        entity.setEnabled(enabled);
        entity.setUpdatedAt(Instant.now());

        FraudRuleEntity saved = ruleRepository.save(entity);

        // Update in-memory engine rule
        scoringEngine.getRegisteredRules().stream()
                .filter(r -> r.getRuleId().equalsIgnoreCase(ruleId))
                .findFirst()
                .ifPresent(r -> {
                    r.setWeight(weight);
                    r.setEnabled(enabled);
                });

        auditLogService.record(username, "UPDATE_RULE", "RULE", ruleId, "Weight=" + weight + ", Enabled=" + enabled, null);
        return saved;
    }
}

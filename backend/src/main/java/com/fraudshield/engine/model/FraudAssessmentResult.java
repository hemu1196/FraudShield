package com.fraudshield.engine.model;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

/**
 * Complete explainable fraud assessment outcome for a transaction.
 */
public record FraudAssessmentResult(
        String transactionId,
        int totalRiskScore,
        RiskClassification riskCategory,
        SimulatedDecision decision,
        List<RuleHit> matchedRules,
        List<String> explanations,
        Instant processingTimestamp,
        double detectionLatencyMillis,
        String ruleConfigVersion
) implements Serializable {

    public boolean isFlagged() {
        return totalRiskScore >= 30;
    }

    public boolean isCritical() {
        return riskCategory == RiskClassification.CRITICAL;
    }
}

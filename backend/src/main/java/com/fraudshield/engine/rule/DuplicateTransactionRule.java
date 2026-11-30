package com.fraudshield.engine.rule;

import com.fraudshield.engine.algorithm.DuplicateDetector;
import com.fraudshield.engine.model.RuleHit;
import com.fraudshield.engine.model.Transaction;

import java.util.HashMap;
import java.util.Map;

/**
 * Evaluates duplicate event and duplicate payment anomalies.
 */
public class DuplicateTransactionRule implements FraudRule {

    private boolean enabled = true;
    private int weight = 85;

    @Override
    public String getRuleId() { return "RULE-001"; }

    @Override
    public String getRuleName() { return "Duplicate Transaction Rule"; }

    @Override
    public String getDescription() {
        return "Detects technical replay attacks and rapid duplicate payment attempts.";
    }

    @Override
    public int getDefaultWeight() { return weight; }

    @Override
    public boolean isEnabled() { return enabled; }

    @Override
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    @Override
    public void setWeight(int weight) { this.weight = weight; }

    @Override
    public RuleHit evaluate(Transaction transaction, EvaluationContext context) {
        long start = System.nanoTime();

        if (!enabled) {
            return RuleHit.noMatch(getRuleId(), getRuleName(), System.nanoTime() - start);
        }

        DuplicateDetector.DuplicateCheckResult check = context.getDuplicateDetector().checkAndRecord(transaction);

        if (check.type() == DuplicateDetector.DuplicateType.NONE) {
            return RuleHit.noMatch(getRuleId(), getRuleName(), System.nanoTime() - start);
        }

        Map<String, Object> evidence = new HashMap<>();
        evidence.put("duplicateType", check.type().name());
        evidence.put("originalTransactionId", check.existingTransactionId());
        evidence.put("originalTimestamp", String.valueOf(check.originalTimestamp()));

        int score = (check.type() == DuplicateDetector.DuplicateType.TECHNICAL_EVENT_DUPLICATE) ? 90 : weight;

        return RuleHit.match(
                getRuleId(),
                getRuleName(),
                score,
                check.reason(),
                evidence,
                System.nanoTime() - start
        );
    }
}

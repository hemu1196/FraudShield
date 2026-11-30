package com.fraudshield.engine.rule;

import com.fraudshield.engine.algorithm.SlidingWindowVelocityEngine;
import com.fraudshield.engine.model.RuleHit;
import com.fraudshield.engine.model.Transaction;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Detects abnormal transaction frequency across multiple sliding windows.
 */
public class HighVelocityRule implements FraudRule {

    private boolean enabled = true;
    private int weight = 65;

    @Override
    public String getRuleId() { return "RULE-002"; }

    @Override
    public String getRuleName() { return "Transaction Velocity Rule"; }

    @Override
    public String getDescription() {
        return "Identifies unusually high transaction rates within 30s, 60s, 5m, or 1h windows.";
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

        List<SlidingWindowVelocityEngine.VelocityViolation> violations =
                context.getVelocityEngine().recordAndEvaluate(transaction, null);

        if (violations.isEmpty()) {
            return RuleHit.noMatch(getRuleId(), getRuleName(), System.nanoTime() - start);
        }

        Map<String, Object> evidence = new HashMap<>();
        StringBuilder explanation = new StringBuilder("Transaction velocity exceeded: ");

        for (int i = 0; i < violations.size(); i++) {
            SlidingWindowVelocityEngine.VelocityViolation v = violations.get(i);
            evidence.put("violation_" + v.windowSpan().name(), Map.of(
                    "count", v.transactionCount(),
                    "threshold", v.threshold(),
                    "totalAmount", v.totalAmount()
            ));
            if (i > 0) explanation.append(" | ");
            explanation.append(v.explanation());
        }

        return RuleHit.match(
                getRuleId(),
                getRuleName(),
                weight,
                explanation.toString(),
                evidence,
                System.nanoTime() - start
        );
    }
}

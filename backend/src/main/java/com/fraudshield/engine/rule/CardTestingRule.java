package com.fraudshield.engine.rule;

import com.fraudshield.engine.algorithm.CardTestingDetector;
import com.fraudshield.engine.model.RuleHit;
import com.fraudshield.engine.model.Transaction;

import java.util.HashMap;
import java.util.Map;

/**
 * Detects card testing bot patterns and high failure rates.
 */
public class CardTestingRule implements FraudRule {

    private boolean enabled = true;
    private int weight = 80;

    @Override
    public String getRuleId() { return "RULE-007"; }

    @Override
    public String getRuleName() { return "Card Testing Rule"; }

    @Override
    public String getDescription() {
        return "Identifies repeated payment failures and micro-payment probing patterns.";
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

        CardTestingDetector.CardTestingAssessment assessment =
                context.getCardTestingDetector().evaluateAndRecord(transaction);

        if (!assessment.isCardTestingPattern()) {
            return RuleHit.noMatch(getRuleId(), getRuleName(), System.nanoTime() - start);
        }

        Map<String, Object> evidence = new HashMap<>();
        evidence.put("failures", assessment.recentFailures());
        evidence.put("microTransactions", assessment.recentMicroTransactions());
        evidence.put("failureRate", assessment.failureRate());

        return RuleHit.match(
                getRuleId(),
                getRuleName(),
                weight,
                assessment.explanation(),
                evidence,
                System.nanoTime() - start
        );
    }
}

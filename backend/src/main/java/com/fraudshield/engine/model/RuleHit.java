package com.fraudshield.engine.model;

import java.io.Serializable;
import java.util.Collections;
import java.util.Map;

/**
 * Result of evaluating a single fraud detection rule.
 * Includes rule metadata, match flag, score contribution, explanation, and execution time.
 */
public record RuleHit(
        String ruleId,
        String ruleName,
        boolean matched,
        int scoreContribution,
        String explanation,
        Map<String, Object> evidence,
        long executionTimeNanos
) implements Serializable {

    public static RuleHit noMatch(String ruleId, String ruleName, long executionTimeNanos) {
        return new RuleHit(ruleId, ruleName, false, 0, "No suspicious pattern detected.", Collections.emptyMap(), executionTimeNanos);
    }

    public static RuleHit match(String ruleId, String ruleName, int score, String explanation, Map<String, Object> evidence, long executionTimeNanos) {
        return new RuleHit(ruleId, ruleName, true, score, explanation, evidence, executionTimeNanos);
    }
}

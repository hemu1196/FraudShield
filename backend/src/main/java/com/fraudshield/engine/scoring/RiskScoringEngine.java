package com.fraudshield.engine.scoring;

import com.fraudshield.engine.model.*;
import com.fraudshield.engine.rule.EvaluationContext;
import com.fraudshield.engine.rule.FraudRule;

import java.io.Serializable;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * ============================================================================
 * EXPLAINABLE FRAUD RISK SCORING ENGINE
 * ============================================================================
 * Aggregates evaluations from all registered FraudRules using the Strategy Pattern.
 *
 * Anti-Double-Counting Dampening:
 * Rather than naive linear summing (which quickly explodes past 100 on multiple correlated
 * alerts like Velocity + Card Testing), the engine sorts rule hits in descending order
 * of score contribution:
 *   S_1: highest individual rule hit (full weight)
 *   S_2..S_m: secondary hits scaled by correlationDampeningFactor (e.g. 0.65, 0.42...)
 *
 * Formula:
 *   TotalScore = min(100, S_1 + sum_{i=2}^m [ S_i * (dampeningFactor ^ (i - 1)) ])
 *
 * Guarantees:
 * 1. Score is strictly normalized between 0 and 100.
 * 2. An individual Critical rule (e.g., Score 85) retains critical status.
 * 3. Multiple medium rules accumulate with diminishing returns rather than overflowing.
 */
public class RiskScoringEngine implements Serializable {

    private final List<FraudRule> rules = new CopyOnWriteArrayList<>();
    private volatile ScoringConfig config = new ScoringConfig();

    public RiskScoringEngine() {}

    public RiskScoringEngine(List<FraudRule> initialRules) {
        if (initialRules != null) {
            this.rules.addAll(initialRules);
        }
    }

    public void registerRule(FraudRule rule) {
        rules.add(rule);
    }

    public List<FraudRule> getRegisteredRules() {
        return Collections.unmodifiableList(rules);
    }

    public ScoringConfig getConfig() {
        return config;
    }

    public void updateConfig(ScoringConfig newConfig) {
        this.config = Objects.requireNonNull(newConfig, "ScoringConfig must not be null");
        // Propagate weight and enabled updates to rules
        for (FraudRule rule : rules) {
            if (config.getRuleWeights().containsKey(rule.getRuleId())) {
                rule.setWeight(config.getRuleWeights().get(rule.getRuleId()));
            }
            if (config.getRuleEnabled().containsKey(rule.getRuleId())) {
                rule.setEnabled(config.getRuleEnabled().get(rule.getRuleId()));
            }
        }
    }

    /**
     * Scores an incoming transaction across all registered rules.
     *
     * @param transaction Transaction to assess
     * @param context Shared state and algorithmic models
     * @return Fully explainable FraudAssessmentResult
     */
    public FraudAssessmentResult assess(Transaction transaction, EvaluationContext context) {
        long startTimeNanos = System.nanoTime();

        List<RuleHit> matchedHits = new ArrayList<>();
        List<String> explanations = new ArrayList<>();

        for (FraudRule rule : rules) {
            RuleHit hit = rule.evaluate(transaction, context);
            if (hit.matched()) {
                matchedHits.add(hit);
                explanations.add(String.format("[%s] %s: %s", hit.ruleId(), hit.ruleName(), hit.explanation()));
            }
        }

        // Calculate aggregated risk score with correlation dampening
        int totalScore = calculateAggregatedScore(matchedHits);

        RiskClassification classification = RiskClassification.fromScore(totalScore);
        SimulatedDecision decision = SimulatedDecision.fromClassification(classification);

        double latencyMillis = (System.nanoTime() - startTimeNanos) / 1_000_000.0;

        return new FraudAssessmentResult(
                transaction.getTransactionId(),
                totalScore,
                classification,
                decision,
                matchedHits,
                explanations,
                Instant.now(),
                latencyMillis,
                config.getConfigVersion()
        );
    }

    private int calculateAggregatedScore(List<RuleHit> hits) {
        if (hits.isEmpty()) {
            return 0;
        }

        // Sort descending by individual score
        List<RuleHit> sorted = new ArrayList<>(hits);
        sorted.sort((h1, h2) -> Integer.compare(h2.scoreContribution(), h1.scoreContribution()));

        double aggregated = sorted.get(0).scoreContribution();
        double dampening = config.getCorrelationDampeningFactor();
        double currentMultiplier = dampening;

        for (int i = 1; i < sorted.size(); i++) {
            aggregated += sorted.get(i).scoreContribution() * currentMultiplier;
            currentMultiplier *= dampening;
        }

        int finalScore = (int) Math.round(aggregated);
        return Math.max(0, Math.min(100, finalScore));
    }
}

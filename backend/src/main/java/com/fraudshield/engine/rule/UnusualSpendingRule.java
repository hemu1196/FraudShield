package com.fraudshield.engine.rule;

import com.fraudshield.engine.algorithm.WelfordSpendingProfile;
import com.fraudshield.engine.model.RuleHit;
import com.fraudshield.engine.model.Transaction;

import java.util.HashMap;
import java.util.Map;

/**
 * Evaluates spending deviation using Welford's running statistical engine.
 */
public class UnusualSpendingRule implements FraudRule {

    private boolean enabled = true;
    private int weight = 55;
    private double zScoreThreshold = 3.0;

    @Override
    public String getRuleId() { return "RULE-003"; }

    @Override
    public String getRuleName() { return "Unusual Spending Rule"; }

    @Override
    public String getDescription() {
        return "Flags transactions that deviate significantly from historical spending baseline.";
    }

    @Override
    public int getDefaultWeight() { return weight; }

    @Override
    public boolean isEnabled() { return enabled; }

    @Override
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    @Override
    public void setWeight(int weight) { this.weight = weight; }

    public void setZScoreThreshold(double threshold) { this.zScoreThreshold = threshold; }

    @Override
    public RuleHit evaluate(Transaction transaction, EvaluationContext context) {
        long start = System.nanoTime();

        if (!enabled) {
            return RuleHit.noMatch(getRuleId(), getRuleName(), System.nanoTime() - start);
        }

        WelfordSpendingProfile profile = context.getOrCreateSpendingProfile(transaction.getCustomerId());
        WelfordSpendingProfile.SpendingAnomalyResult result = profile.evaluate(transaction.getAmount(), zScoreThreshold);

        if (!result.isAnomaly()) {
            // Transaction is statistically consistent with baseline
            return RuleHit.noMatch(getRuleId(), getRuleName(), System.nanoTime() - start);
        }

        Map<String, Object> evidence = new HashMap<>();
        evidence.put("zScore", result.zScore());
        evidence.put("historicalMean", result.currentMean());
        evidence.put("historicalStdDev", result.currentStdDev());
        evidence.put("transactionAmount", result.transactionAmount());
        evidence.put("zScoreThreshold", zScoreThreshold);

        int dynamicScore = (int) Math.min(85, weight + Math.max(0, (result.zScore() - 3.0) * 8));

        return RuleHit.match(
                getRuleId(),
                getRuleName(),
                dynamicScore,
                result.explanation(),
                evidence,
                System.nanoTime() - start
        );
    }
}

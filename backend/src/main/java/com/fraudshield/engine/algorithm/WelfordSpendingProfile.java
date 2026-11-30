package com.fraudshield.engine.algorithm;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * ============================================================================
 * ALGORITHM 3: UNUSUAL SPENDING DETECTION (WELFORD'S RUNNING STATISTICAL ENGINE)
 * ============================================================================
 * Time Complexity:  O(1) to evaluate Z-score and O(1) to update profile.
 * Space Complexity: O(1) memory per customer profile (stores only count, mean, M2,
 *                   and min/max rather than unbounded raw transaction history).
 *
 * Theory & Mathematical Stability:
 * Standard calculation of variance Var = E[X^2] - (E[X])^2 suffers from severe
 * catastrophic numerical cancellation when variance is small relative to the mean.
 * Welford's Algorithm (1962) computes running mean and sample variance in a single
 * pass with guaranteed numerical stability:
 *
 *   delta  = x - mean_{k-1}
 *   mean_k = mean_{k-1} + delta / k
 *   delta2 = x - mean_k
 *   M2_k   = M2_{k-1} + delta * delta2
 *   Sample Variance s^2 = M2_k / (k - 1)
 *   Sample StdDev   s   = sqrt(s^2)
 *   Z-score             = (x - mean_{k-1}) / s
 *
 * Anti-Baseline Poisoning:
 * Suspicious transactions must NOT immediately update the baseline profile,
 * preventing an attacker from "boiling the frog" by gradually desensitizing the engine.
 */
public class WelfordSpendingProfile implements Serializable {

    private final String customerId;
    private long count;
    private double mean;
    private double m2; // Running sum of squared differences
    private double minAmount;
    private double maxAmount;

    // Minimum transaction count before statistical Z-score is considered statistically significant
    private static final int WARMUP_THRESHOLD = 5;
    // Default Z-score threshold for anomaly detection (typically 3.0 = 99.7% confidence under normality)
    private static final double DEFAULT_Z_SCORE_THRESHOLD = 3.0;

    public record SpendingAnomalyResult(
            boolean isAnomaly,
            boolean isWarmupPhase,
            double zScore,
            double currentMean,
            double currentStdDev,
            double transactionAmount,
            String explanation
    ) {}

    public WelfordSpendingProfile(String customerId) {
        this.customerId = customerId;
        this.count = 0;
        this.mean = 0.0;
        this.m2 = 0.0;
        this.minAmount = Double.MAX_VALUE;
        this.maxAmount = 0.0;
    }

    /**
     * Copy constructor for defensive snapshots.
     */
    public WelfordSpendingProfile(String customerId, long count, double mean, double m2, double minAmount, double maxAmount) {
        this.customerId = customerId;
        this.count = count;
        this.mean = mean;
        this.m2 = m2;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
    }

    /**
     * Evaluates whether the incoming amount is statistically anomalous WITHOUT
     * mutating the baseline profile (prevents baseline corruption).
     *
     * @param amount Transaction amount
     * @param zScoreThreshold Threshold (typically 2.5 - 3.5)
     * @return SpendingAnomalyResult
     */
    public synchronized SpendingAnomalyResult evaluate(BigDecimal amount, double zScoreThreshold) {
        double val = amount.doubleValue();

        if (count < WARMUP_THRESHOLD) {
            return new SpendingAnomalyResult(
                    false,
                    true,
                    0.0,
                    mean,
                    getStandardDeviation(),
                    val,
                    String.format("Customer %s is in warm-up phase (profile count: %d/%d). Baseline learning in progress.",
                            customerId, count, WARMUP_THRESHOLD)
            );
        }

        double stdDev = getStandardDeviation();

        // Edge case: All prior transactions had identical amounts (stdDev == 0)
        if (stdDev < 0.0001) {
            if (val > mean * 2.0 && val > 100.0) {
                return new SpendingAnomalyResult(
                        true,
                        false,
                        999.0, // Infinite Z-score substitute
                        mean,
                        stdDev,
                        val,
                        String.format("Zero-variance anomaly: Customer has fixed spending history ($%.2f), but attempted $%.2f.",
                                mean, val)
                );
            }
            return new SpendingAnomalyResult(false, false, 0.0, mean, stdDev, val, "Spending consistent with zero-variance baseline.");
        }

        double zScore = (val - mean) / stdDev;

        if (zScore > zScoreThreshold) {
            return new SpendingAnomalyResult(
                    true,
                    false,
                    zScore,
                    mean,
                    stdDev,
                    val,
                    String.format("Spending anomaly: Amount $%.2f exceeds historical mean $%.2f by %.2f standard deviations (Z-score: %.2f > %.2f, stdDev: $%.2f)",
                            val, mean, zScore, zScore, zScoreThreshold, stdDev)
            );
        }

        return new SpendingAnomalyResult(
                false,
                false,
                zScore,
                mean,
                stdDev,
                val,
                String.format("Spending normal: Amount $%.2f is within expected distribution (Z-score: %.2f, mean: $%.2f, stdDev: $%.2f)",
                        val, zScore, mean, stdDev)
        );
    }

    public SpendingAnomalyResult evaluate(BigDecimal amount) {
        return evaluate(amount, DEFAULT_Z_SCORE_THRESHOLD);
    }

    /**
     * Updates the running customer profile using Welford's Algorithm.
     * Should only be called for legitimate, verified, or approved transactions.
     *
     * @param amount Legitimate transaction amount
     */
    public synchronized void update(BigDecimal amount) {
        double val = amount.doubleValue();
        count++;

        double delta = val - mean;
        mean += delta / count;
        double delta2 = val - mean;
        m2 += delta * delta2;

        if (val < minAmount) minAmount = val;
        if (val > maxAmount) maxAmount = val;
    }

    public synchronized double getVariance() {
        return count > 1 ? m2 / (count - 1) : 0.0;
    }

    public synchronized double getStandardDeviation() {
        return Math.sqrt(getVariance());
    }

    public String getCustomerId() { return customerId; }
    public synchronized long getCount() { return count; }
    public synchronized double getMean() { return mean; }
    public synchronized double getM2() { return m2; }
    public synchronized double getMinAmount() { return count == 0 ? 0.0 : minAmount; }
    public synchronized double getMaxAmount() { return maxAmount; }
}

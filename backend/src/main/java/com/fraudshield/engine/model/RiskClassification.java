package com.fraudshield.engine.model;

/**
 * Risk tier categorizing fraud likelihood:
 * 0-29: LOW
 * 30-59: MEDIUM
 * 60-79: HIGH
 * 80-100: CRITICAL
 */
public enum RiskClassification {
    LOW(0, 29),
    MEDIUM(30, 59),
    HIGH(60, 79),
    CRITICAL(80, 100);

    private final int minScore;
    private final int maxScore;

    RiskClassification(int minScore, int maxScore) {
        this.minScore = minScore;
        this.maxScore = maxScore;
    }

    public int getMinScore() { return minScore; }
    public int getMaxScore() { return maxScore; }

    public static RiskClassification fromScore(int score) {
        if (score < 30) return LOW;
        if (score < 60) return MEDIUM;
        if (score < 80) return HIGH;
        return CRITICAL;
    }
}

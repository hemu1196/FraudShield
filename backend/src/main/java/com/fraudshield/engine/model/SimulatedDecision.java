package com.fraudshield.engine.model;

/**
 * Simulated actionable decision determined by the Risk Scoring Engine.
 */
public enum SimulatedDecision {
    APPROVE("Transaction approved normally."),
    APPROVE_WITH_MONITORING("Approved but flagged for post-transaction telemetry monitoring."),
    HOLD_FOR_REVIEW("Transaction queued for fraud analyst manual verification."),
    BLOCK_AND_INVESTIGATE("Transaction blocked immediately and urgent investigation triggered.");

    private final String description;

    SimulatedDecision(String description) {
        this.description = description;
    }

    public String getDescription() { return description; }

    public static SimulatedDecision fromClassification(RiskClassification classification) {
        return switch (classification) {
            case LOW -> APPROVE;
            case MEDIUM -> APPROVE_WITH_MONITORING;
            case HIGH -> HOLD_FOR_REVIEW;
            case CRITICAL -> BLOCK_AND_INVESTIGATE;
        };
    }
}

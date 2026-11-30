package com.fraudshield.engine.scoring;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Dynamic configuration for fraud scoring thresholds, rule toggles, and weights.
 */
public class ScoringConfig implements Serializable {

    private String configVersion = "v1.2.0";
    private int lowThreshold = 30;
    private int mediumThreshold = 60;
    private int highThreshold = 80;
    private double correlationDampeningFactor = 0.65; // Diminishing returns on correlated rule hits

    private final Map<String, Integer> ruleWeights = new HashMap<>();
    private final Map<String, Boolean> ruleEnabled = new HashMap<>();

    public ScoringConfig() {
        // Defaults
        ruleWeights.put("RULE-001", 85); // Duplicate
        ruleWeights.put("RULE-002", 65); // Velocity
        ruleWeights.put("RULE-003", 55); // Unusual Spending
        ruleWeights.put("RULE-004", 75); // Impossible Travel
        ruleWeights.put("RULE-005", 35); // Unknown Device
        ruleWeights.put("RULE-006", 70); // Circular
        ruleWeights.put("RULE-007", 80); // Card Testing
        ruleWeights.put("RULE-008", 50); // Syndicate Cluster
        ruleWeights.put("RULE-009", 40); // High Risk Merchant
    }

    public String getConfigVersion() { return configVersion; }
    public void setConfigVersion(String v) { this.configVersion = v; }

    public int getLowThreshold() { return lowThreshold; }
    public int getMediumThreshold() { return mediumThreshold; }
    public int getHighThreshold() { return highThreshold; }

    public double getCorrelationDampeningFactor() { return correlationDampeningFactor; }
    public void setCorrelationDampeningFactor(double factor) { this.correlationDampeningFactor = factor; }

    public Map<String, Integer> getRuleWeights() { return ruleWeights; }
    public Map<String, Boolean> getRuleEnabled() { return ruleEnabled; }
}

package com.fraudshield.engine.rule;

import com.fraudshield.engine.model.RuleHit;
import com.fraudshield.engine.model.Transaction;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Flags transactions routed through high-risk or unregulated merchant categories.
 */
public class HighRiskMerchantRule implements FraudRule {

    private boolean enabled = true;
    private int weight = 40;

    private static final Set<String> HIGH_RISK_CATEGORIES = Set.of(
            "CRYPTO_MIXER", "DARKNET", "UNREGULATED_GAMBLING", "P2P_ARBITRAGE"
    );

    @Override
    public String getRuleId() { return "RULE-009"; }

    @Override
    public String getRuleName() { return "High Risk Merchant Category Rule"; }

    @Override
    public String getDescription() {
        return "Flags transactions involving known high-risk or sanctioned merchant categories.";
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

        String category = transaction.getMerchantCategory() != null ? transaction.getMerchantCategory().toUpperCase() : "GENERAL";

        if (!HIGH_RISK_CATEGORIES.contains(category)) {
            return RuleHit.noMatch(getRuleId(), getRuleName(), System.nanoTime() - start);
        }

        Map<String, Object> evidence = new HashMap<>();
        evidence.put("merchantId", transaction.getMerchantId());
        evidence.put("merchantCategory", category);

        String explanation = String.format("High risk merchant classification: Category '%s' flagged as elevated risk.", category);

        return RuleHit.match(
                getRuleId(),
                getRuleName(),
                weight,
                explanation,
                evidence,
                System.nanoTime() - start
        );
    }
}

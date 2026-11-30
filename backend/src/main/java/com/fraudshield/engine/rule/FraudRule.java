package com.fraudshield.engine.rule;

import com.fraudshield.engine.model.RuleHit;
import com.fraudshield.engine.model.Transaction;

/**
 * Strategy interface for modular, pluggable fraud detection rules.
 * Following the Strategy Pattern, each rule encapsulates an independent
 * algorithm or heuristic without coupling to the evaluation harness.
 */
public interface FraudRule {

    String getRuleId();

    String getRuleName();

    String getDescription();

    int getDefaultWeight();

    boolean isEnabled();

    void setEnabled(boolean enabled);

    void setWeight(int weight);

    /**
     * Evaluates the transaction against the rule within the provided context.
     *
     * @param transaction The incoming transaction to evaluate
     * @param context State and algorithmic registries
     * @return RuleHit detailing whether rule triggered, score contribution, and explainable evidence.
     */
    RuleHit evaluate(Transaction transaction, EvaluationContext context);
}

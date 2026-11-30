package com.fraudshield.engine.rule;

import com.fraudshield.engine.graph.FinancialAccountGraph;
import com.fraudshield.engine.graph.GraphCycleDetector;
import com.fraudshield.engine.model.RuleHit;
import com.fraudshield.engine.model.Transaction;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Flags circular fund transfers (layering / wash transactions in directed graph).
 */
public class CircularTransactionRule implements FraudRule {

    private boolean enabled = true;
    private int weight = 70;
    private int maxHops = 5;
    private Duration maxCycleWindow = Duration.ofHours(24);

    @Override
    public String getRuleId() { return "RULE-006"; }

    @Override
    public String getRuleName() { return "Circular Transaction Rule"; }

    @Override
    public String getDescription() {
        return "Detects directed graph cycles indicative of circular layering or volume manipulation.";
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

        FinancialAccountGraph graph = context.getAccountGraph();
        // Add current transaction edge to graph first
        graph.addTransactionEdge(transaction);

        // Check if current transaction completed a cycle starting from sender account
        Optional<GraphCycleDetector.CircularPattern> cycleOpt =
                GraphCycleDetector.detectCycleForAccount(graph, transaction.getSenderAccountId(), maxHops, maxCycleWindow);

        if (cycleOpt.isEmpty()) {
            return RuleHit.noMatch(getRuleId(), getRuleName(), System.nanoTime() - start);
        }

        GraphCycleDetector.CircularPattern cycle = cycleOpt.get();

        Map<String, Object> evidence = new HashMap<>();
        evidence.put("cyclePath", cycle.accountPath());
        evidence.put("hopCount", cycle.accountPath().size() - 1);
        evidence.put("minAmount", cycle.minAmount());
        evidence.put("maxAmount", cycle.maxAmount());
        evidence.put("amountSimilarity", cycle.amountSimilarityRatio());
        evidence.put("cycleDurationMinutes", cycle.cycleDuration().toMinutes());

        return RuleHit.match(
                getRuleId(),
                getRuleName(),
                weight,
                cycle.explanation(),
                evidence,
                System.nanoTime() - start
        );
    }
}

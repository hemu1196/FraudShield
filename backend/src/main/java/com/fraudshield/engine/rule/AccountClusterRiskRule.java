package com.fraudshield.engine.rule;

import com.fraudshield.engine.graph.DisjointSetUnion;
import com.fraudshield.engine.model.RuleHit;
import com.fraudshield.engine.model.Transaction;

import java.util.HashMap;
import java.util.Map;

/**
 * Checks if sender or receiver belongs to an oversized synthetic identity cluster via Union-Find.
 */
public class AccountClusterRiskRule implements FraudRule {

    private boolean enabled = true;
    private int weight = 50;
    private int suspiciousClusterSizeThreshold = 5;

    @Override
    public String getRuleId() { return "RULE-008"; }

    @Override
    public String getRuleName() { return "Syndicate Cluster Risk Rule"; }

    @Override
    public String getDescription() {
        return "Discovers connected account components exceeding normal single-user entity boundaries.";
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

        DisjointSetUnion<String> dsu = context.getAccountClusters();
        // Union sender and receiver or shared device
        dsu.union(transaction.getSenderAccountId(), transaction.getReceiverAccountId());

        int clusterSize = dsu.getClusterSize(transaction.getSenderAccountId());

        if (clusterSize <= suspiciousClusterSizeThreshold) {
            return RuleHit.noMatch(getRuleId(), getRuleName(), System.nanoTime() - start);
        }

        Map<String, Object> evidence = new HashMap<>();
        evidence.put("clusterSize", clusterSize);
        evidence.put("threshold", suspiciousClusterSizeThreshold);
        evidence.put("clusterRoot", dsu.find(transaction.getSenderAccountId()));

        String explanation = String.format(
                "Account syndicate detected: Account %s belongs to an interconnected cluster of %d accounts (threshold: %d).",
                transaction.getSenderAccountId(), clusterSize, suspiciousClusterSizeThreshold
        );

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

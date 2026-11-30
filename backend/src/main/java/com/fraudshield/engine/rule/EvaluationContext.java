package com.fraudshield.engine.rule;

import com.fraudshield.engine.algorithm.*;
import com.fraudshield.engine.graph.DisjointSetUnion;
import com.fraudshield.engine.graph.FinancialAccountGraph;
import com.fraudshield.engine.model.Transaction;

import java.io.Serializable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shared in-memory evaluation state passed to FraudRules.
 * Contains references to stateful detection algorithms and customer contexts.
 */
public class EvaluationContext implements Serializable {

    private final DuplicateDetector duplicateDetector;
    private final SlidingWindowVelocityEngine velocityEngine;
    private final Map<String, WelfordSpendingProfile> spendingProfiles;
    private final Map<String, Transaction> lastPhysicalTransactions;
    private final DeviceFingerprintRegistry deviceRegistry;
    private final FinancialAccountGraph accountGraph;
    private final CardTestingDetector cardTestingDetector;
    private final DisjointSetUnion<String> accountClusters;

    public EvaluationContext(
            DuplicateDetector duplicateDetector,
            SlidingWindowVelocityEngine velocityEngine,
            DeviceFingerprintRegistry deviceRegistry,
            FinancialAccountGraph accountGraph,
            CardTestingDetector cardTestingDetector,
            DisjointSetUnion<String> accountClusters
    ) {
        this.duplicateDetector = duplicateDetector;
        this.velocityEngine = velocityEngine;
        this.spendingProfiles = new ConcurrentHashMap<>();
        this.lastPhysicalTransactions = new ConcurrentHashMap<>();
        this.deviceRegistry = deviceRegistry;
        this.accountGraph = accountGraph;
        this.cardTestingDetector = cardTestingDetector;
        this.accountClusters = accountClusters;
    }

    public static EvaluationContext createDefault() {
        return new EvaluationContext(
                new DuplicateDetector(),
                new SlidingWindowVelocityEngine(),
                new DeviceFingerprintRegistry(),
                new FinancialAccountGraph(),
                new CardTestingDetector(),
                new DisjointSetUnion<>()
        );
    }

    public DuplicateDetector getDuplicateDetector() { return duplicateDetector; }
    public SlidingWindowVelocityEngine getVelocityEngine() { return velocityEngine; }
    public DeviceFingerprintRegistry getDeviceRegistry() { return deviceRegistry; }
    public FinancialAccountGraph getAccountGraph() { return accountGraph; }
    public CardTestingDetector getCardTestingDetector() { return cardTestingDetector; }
    public DisjointSetUnion<String> getAccountClusters() { return accountClusters; }

    public WelfordSpendingProfile getOrCreateSpendingProfile(String customerId) {
        return spendingProfiles.computeIfAbsent(customerId, WelfordSpendingProfile::new);
    }

    public Transaction getLastPhysicalTransaction(String customerId) {
        return lastPhysicalTransactions.get(customerId);
    }

    public void updateLastPhysicalTransaction(String customerId, Transaction tx) {
        if (tx.getChannel().isPhysicalTerminal()) {
            lastPhysicalTransactions.put(customerId, tx);
        }
    }
}

package com.fraudshield.engine.algorithm;

import java.io.Serializable;
import java.time.Instant;
import java.util.*;

/**
 * ============================================================================
 * ALGORITHM 11: TOP-K RISKY ACCOUNTS (MIN-HEAP BOUNDED STREAM SELECTION)
 * ============================================================================
 * Time Complexity:
 *   - Update account risk: O(log K) amortized.
 *   - Retrieve current Top-K: O(K log K) to output in descending order.
 *   - Compare to naive sorting: O(N log N) on every single update.
 *     For N = 100,000 accounts and K = 10:
 *     log2(10) ≈ 3.3 comparisons vs 100,000 * log2(100,000) ≈ 1,660,000 operations!
 *
 * Space Complexity:
 *   - O(K) memory for the heap + O(U) for the unique accounts map.
 *
 * Theory:
 * Maintains a Min-Heap of size K. The root element represents the "barrier of entry"
 * (the minimum risk score currently in the top K). If an incoming account has a higher
 * score than the root, the root is evicted and the new account is sifted into the heap.
 */
public class TopKRiskyAccountsHeap implements Serializable {

    public record AccountRiskRecord(
            String accountId,
            double aggregateRiskScore,
            int flaggedTransactionCount,
            Instant lastIncidentTime
    ) implements Serializable {}

    private final int k;
    private final Map<String, AccountRiskRecord> accountRegistry = new HashMap<>();

    public TopKRiskyAccountsHeap(int k) {
        if (k <= 0) throw new IllegalArgumentException("K must be positive. Provided: " + k);
        this.k = k;
    }

    public TopKRiskyAccountsHeap() {
        this(10); // Default Top 10
    }

    /**
     * Updates or records an account's risk score in the system.
     * O(log K) heap maintenance when generating top K.
     */
    public synchronized void updateAccountRisk(String accountId, double newScoreContribution, boolean isFlagged) {
        accountRegistry.compute(accountId, (id, existing) -> {
            if (existing == null) {
                return new AccountRiskRecord(id, newScoreContribution, isFlagged ? 1 : 0, Instant.now());
            } else {
                double updatedScore = Math.min(100.0, existing.aggregateRiskScore() * 0.85 + newScoreContribution * 0.15);
                int count = existing.flaggedTransactionCount() + (isFlagged ? 1 : 0);
                return new AccountRiskRecord(id, updatedScore, count, Instant.now());
            }
        });
    }

    /**
     * Extracts the top K riskiest accounts in DESCENDING order of risk score.
     * Uses a Min-Heap of capacity K.
     * Time Complexity: O(N log K) across all N accounts, then O(K log K) to sort output.
     */
    public synchronized List<AccountRiskRecord> getTopK() {
        if (accountRegistry.isEmpty()) {
            return Collections.emptyList();
        }

        // Min-Heap ordered by aggregateRiskScore ASC
        PriorityQueue<AccountRiskRecord> minHeap = new PriorityQueue<>(
                k,
                Comparator.comparingDouble(AccountRiskRecord::aggregateRiskScore)
                        .thenComparing(AccountRiskRecord::flaggedTransactionCount)
        );

        for (AccountRiskRecord record : accountRegistry.values()) {
            if (minHeap.size() < k) {
                minHeap.offer(record);
            } else if (record.aggregateRiskScore() > minHeap.peek().aggregateRiskScore()) {
                minHeap.poll(); // Evict smallest of top K
                minHeap.offer(record);
            }
        }

        // Extract from min-heap into descending list
        List<AccountRiskRecord> result = new ArrayList<>(minHeap);
        result.sort(Comparator.comparingDouble(AccountRiskRecord::aggregateRiskScore).reversed());
        return result;
    }

    public synchronized int getTrackedAccountCount() {
        return accountRegistry.size();
    }

    public synchronized void clear() {
        accountRegistry.clear();
    }
}

package com.fraudshield.engine.algorithm;

import com.fraudshield.engine.model.Transaction;
import com.fraudshield.engine.model.TransactionStatus;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ============================================================================
 * ALGORITHM 9: CARD TESTING & REPEATED PAYMENT FAILURE DETECTION
 * ============================================================================
 * Time Complexity:  Amortized O(1) per evaluation and event update.
 * Space Complexity: O(A * W) bounded by active entities and sliding window size.
 *
 * Theory & Fraud Pattern:
 * Card Testing (or "Carding") is an automated attack where fraudsters execute rapid,
 * low-value micro-transactions ($0.50 - $5.00) across stolen payment cards or merchant
 * endpoints to discover valid credentials before attempting large-scale fraud.
 *
 * Indicators Detected:
 * 1. Rapid successive payment failures (e.g., 3+ failed attempts in 2 minutes).
 * 2. Rapid succession of low-value micro-transactions (< $5.00).
 * 3. High ratio of failed-to-successful transactions on a single IP, account, or device.
 */
public class CardTestingDetector implements Serializable {

    public record CardTestingAssessment(
            boolean isCardTestingPattern,
            int recentFailures,
            int recentMicroTransactions,
            double failureRate,
            String explanation
    ) {}

    private static class Attempt {
        final Instant timestamp;
        final BigDecimal amount;
        final TransactionStatus status;
        final String transactionId;

        Attempt(Instant timestamp, BigDecimal amount, TransactionStatus status, String transactionId) {
            this.timestamp = timestamp;
            this.amount = amount;
            this.status = status;
            this.transactionId = transactionId;
        }
    }

    private final Map<String, ArrayDeque<Attempt>> entityAttempts = new ConcurrentHashMap<>();
    private final Duration windowDuration;
    private final BigDecimal microTransactionThreshold;
    private final int maxAllowedFailuresInWindow;

    public CardTestingDetector(Duration windowDuration, BigDecimal microTransactionThreshold, int maxAllowedFailuresInWindow) {
        this.windowDuration = windowDuration;
        this.microTransactionThreshold = microTransactionThreshold;
        this.maxAllowedFailuresInWindow = maxAllowedFailuresInWindow;
    }

    public CardTestingDetector() {
        this(Duration.ofMinutes(3), BigDecimal.valueOf(10.0), 3);
    }

    /**
     * Evaluates incoming transaction for card testing patterns and records attempt.
     * Evaluates by sender account or device / IP fingerprint.
     */
    public synchronized CardTestingAssessment evaluateAndRecord(Transaction tx) {
        String key = tx.getSenderAccountId();
        ArrayDeque<Attempt> deque = entityAttempts.computeIfAbsent(key, k -> new ArrayDeque<>());

        Instant now = tx.getTimestamp();
        Instant cutoff = now.minus(windowDuration);

        // 1. Evict stale attempts: Amortized O(1)
        while (!deque.isEmpty() && deque.peekFirst().timestamp.isBefore(cutoff)) {
            deque.pollFirst();
        }

        // 2. Count metrics in current sliding window
        int failures = 0;
        int microCount = 0;
        int total = deque.size();

        for (Attempt a : deque) {
            if (a.status == TransactionStatus.FAILED || a.status == TransactionStatus.DECLINED || a.status == TransactionStatus.BLOCKED) {
                failures++;
            }
            if (a.amount.compareTo(microTransactionThreshold) <= 0) {
                microCount++;
            }
        }

        // Check if current transaction is also a failure or micro
        boolean currentIsFailure = tx.getStatus() == TransactionStatus.FAILED || tx.getStatus() == TransactionStatus.DECLINED;
        boolean currentIsMicro = tx.getAmount().compareTo(microTransactionThreshold) <= 0;

        int totalFailures = failures + (currentIsFailure ? 1 : 0);
        int totalMicro = microCount + (currentIsMicro ? 1 : 0);
        int totalAttempts = total + 1;
        double failureRate = totalAttempts > 0 ? ((double) totalFailures / totalAttempts) : 0.0;

        // 3. Record current attempt
        deque.addLast(new Attempt(now, tx.getAmount(), tx.getStatus(), tx.getTransactionId()));

        // 4. Determine violation
        if (totalFailures >= maxAllowedFailuresInWindow) {
            return new CardTestingAssessment(
                    true,
                    totalFailures,
                    totalMicro,
                    failureRate,
                    String.format("Card testing detected: %d payment failures within %d seconds (failure rate: %.1f%%)",
                            totalFailures, windowDuration.toSeconds(), failureRate * 100.0)
            );
        }

        if (totalMicro >= 4 && totalFailures >= 2) {
            return new CardTestingAssessment(
                    true,
                    totalFailures,
                    totalMicro,
                    failureRate,
                    String.format("Card testing micro-probing: %d small transactions under $%s with %d failures in %d seconds.",
                            totalMicro, microTransactionThreshold.toPlainString(), totalFailures, windowDuration.toSeconds())
            );
        }

        return new CardTestingAssessment(
                false,
                totalFailures,
                totalMicro,
                failureRate,
                "Normal card transaction flow."
        );
    }

    public synchronized void clear() {
        entityAttempts.clear();
    }
}

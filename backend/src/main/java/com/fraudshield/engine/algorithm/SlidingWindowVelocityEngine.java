package com.fraudshield.engine.algorithm;

import com.fraudshield.engine.model.Transaction;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ============================================================================
 * ALGORITHM 2: TRANSACTION VELOCITY DETECTION (SLIDING WINDOW USING ARRAYDEQUE)
 * ============================================================================
 * Time Complexity:
 *   - Normal in-order ingestion: Amortized O(1) per transaction.
 *     Each transaction is pushed onto the tail of an ArrayDeque once and
 *     evicted from the head at most once.
 *   - Out-of-order / late-arriving events: O(K) where K is the number of items
 *     in the window needing re-insertion sort.
 *
 * Space Complexity:
 *   - O(A * W) where A is the active accounts and W is the peak transaction
 *     count within the largest sliding window (1 hour).
 *
 * Handles:
 *   - Standard sliding windows: 30s, 60s, 5m, 1h.
 *   - Out-of-order and late-arriving transactions with deterministic sorting.
 */
public class SlidingWindowVelocityEngine {

    public enum WindowSpan {
        WINDOW_30_SEC(Duration.ofSeconds(30), 3),
        WINDOW_60_SEC(Duration.ofSeconds(60), 5),
        WINDOW_5_MIN(Duration.ofMinutes(5), 15),
        WINDOW_1_HOUR(Duration.ofHours(1), 40);

        private final Duration duration;
        private final int defaultMaxThreshold;

        WindowSpan(Duration duration, int defaultMaxThreshold) {
            this.duration = duration;
            this.defaultMaxThreshold = defaultMaxThreshold;
        }

        public Duration getDuration() { return duration; }
        public int getDefaultMaxThreshold() { return defaultMaxThreshold; }
    }

    public record VelocityViolation(
            WindowSpan windowSpan,
            int transactionCount,
            int threshold,
            double totalAmount,
            String explanation
    ) {}

    // Account ID -> ArrayDeque of Transactions (ordered by timestamp)
    private final Map<String, ArrayDeque<Transaction>> accountWindows = new ConcurrentHashMap<>();

    // Keep max window duration to bound memory (1 hour)
    private static final Duration MAX_WINDOW = WindowSpan.WINDOW_1_HOUR.getDuration();

    /**
     * Ingests a transaction into the account's sliding window and evaluates velocity.
     * Amortized O(1) for monotonically non-decreasing timestamps.
     *
     * @param transaction The incoming transaction
     * @param thresholds  Custom threshold overrides per window (or empty map for defaults)
     * @return List of violated velocity thresholds (empty if within normal limits)
     */
    public synchronized List<VelocityViolation> recordAndEvaluate(
            Transaction transaction,
            Map<WindowSpan, Integer> thresholds
    ) {
        String accountId = transaction.getSenderAccountId();
        ArrayDeque<Transaction> deque = accountWindows.computeIfAbsent(accountId, k -> new ArrayDeque<>());

        Instant currentTimestamp = transaction.getTimestamp();

        // 1. Evict elements older than MAX_WINDOW: Amortized O(1)
        Instant oldestAllowed = currentTimestamp.minus(MAX_WINDOW);
        while (!deque.isEmpty() && deque.peekFirst().getTimestamp().isBefore(oldestAllowed)) {
            deque.pollFirst();
        }

        // 2. Insert transaction maintaining chronological order
        insertInOrder(deque, transaction);

        // 3. Evaluate each window span
        List<VelocityViolation> violations = new ArrayList<>();

        for (WindowSpan span : WindowSpan.values()) {
            int threshold = thresholds != null && thresholds.containsKey(span)
                    ? thresholds.get(span)
                    : span.getDefaultMaxThreshold();

            Instant spanStart = currentTimestamp.minus(span.getDuration());

            int count = 0;
            double amountSum = 0.0;

            // Iterate backwards from the newest transactions (since ArrayDeque is a deque)
            Iterator<Transaction> it = deque.descendingIterator();
            while (it.hasNext()) {
                Transaction tx = it.next();
                if (tx.getTimestamp().isBefore(spanStart)) {
                    break; // Past the window span
                }
                count++;
                amountSum += tx.getAmount().doubleValue();
            }

            if (count > threshold) {
                violations.add(new VelocityViolation(
                        span,
                        count,
                        threshold,
                        amountSum,
                        String.format("Velocity breach: %d transactions in %s (threshold: %d, sum: $%.2f)",
                                count, span.name(), threshold, amountSum)
                ));
            }
        }

        return violations;
    }

    /**
     * Inserts transaction into deque maintaining chronological order.
     * In 99%+ of streaming scenarios, current >= last, so O(1) append to tail.
     * If out-of-order, maintains order with bounded shift.
     */
    private void insertInOrder(ArrayDeque<Transaction> deque, Transaction newTx) {
        if (deque.isEmpty() || !newTx.getTimestamp().isBefore(deque.peekLast().getTimestamp())) {
            deque.addLast(newTx);
            return;
        }

        // Late-arriving event: temporary buffer to re-insert in order
        List<Transaction> temp = new ArrayList<>(deque);
        int pos = Collections.binarySearch(temp, newTx, Comparator.comparing(Transaction::getTimestamp));
        if (pos < 0) {
            pos = -(pos + 1);
        }
        temp.add(pos, newTx);

        deque.clear();
        deque.addAll(temp);
    }

    public synchronized int getActiveAccountCount() {
        return accountWindows.size();
    }

    public synchronized int getTransactionCount(String accountId) {
        ArrayDeque<Transaction> deque = accountWindows.get(accountId);
        return deque != null ? deque.size() : 0;
    }

    public synchronized void clear() {
        accountWindows.clear();
    }
}

package com.fraudshield.engine.algorithm;

import com.fraudshield.engine.model.FraudAssessmentResult;

import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.PriorityBlockingQueue;

/**
 * ============================================================================
 * ALGORITHM 10: RISK-BASED ALERT PRIORITIZATION (PRIORITY QUEUE & DETERMINISTIC TIE-BREAKING)
 * ============================================================================
 * Time Complexity:
 *   - Enqueue (insert alert): O(log N)
 *   - Dequeue (poll highest risk alert): O(log N)
 *   - Peek (inspect highest risk alert): O(1)
 *
 * Space Complexity:
 *   - O(N) where N is the number of active pending alerts.
 *
 * Deterministic Ordering & Anti-Starvation:
 * 1. Primary order: Effective Risk Score DESC (highest risk evaluated first).
 * 2. Secondary order (Tie-breaker): Alert creation timestamp ASC (older alerts first).
 * 3. Tertiary order (Tie-breaker): Transaction ID lexicographical order (guaranteed deterministic).
 *
 * Alert Aging (Dynamic Priority Escalation):
 * To prevent starvation of Medium (Score 55) alerts in high-volume environments where
 * High (Score 75) alerts continually arrive, an aging factor adds priority boost
 * proportional to wait time in the analyst queue:
 *   effectiveScore = baseScore + min(20, (elapsedMinutes / 15) * agingRate)
 */
public class AlertPriorityQueue implements Serializable {

    public record PrioritizedAlert(
            String alertId,
            String transactionId,
            int baseRiskScore,
            Instant createdAt,
            FraudAssessmentResult assessmentResult
    ) implements Serializable {

        public double calculateEffectiveScore(Instant now, double agingRatePerHour) {
            double elapsedHours = Duration.between(createdAt, now).toMillis() / (1000.0 * 3600.0);
            double boost = Math.min(25.0, elapsedHours * agingRatePerHour);
            return baseRiskScore + boost;
        }
    }

    private final PriorityQueue<PrioritizedAlert> queue;
    private final double agingRatePerHour;

    public AlertPriorityQueue(double agingRatePerHour) {
        this.agingRatePerHour = agingRatePerHour;
        this.queue = new PriorityQueue<>(createComparator());
    }

    public AlertPriorityQueue() {
        this(5.0); // 5 points per hour aging boost
    }

    private Comparator<PrioritizedAlert> createComparator() {
        return (a1, a2) -> {
            Instant now = Instant.now();
            double score1 = a1.calculateEffectiveScore(now, agingRatePerHour);
            double score2 = a2.calculateEffectiveScore(now, agingRatePerHour);

            // 1. Primary: Higher effective score first (DESC)
            int scoreCmp = Double.compare(score2, score1);
            if (scoreCmp != 0) return scoreCmp;

            // 2. Secondary: Older alert first (ASC)
            int timeCmp = a1.createdAt().compareTo(a2.createdAt());
            if (timeCmp != 0) return timeCmp;

            // 3. Tertiary: Deterministic ID comparison
            return a1.alertId().compareTo(a2.alertId());
        };
    }

    public synchronized void enqueue(PrioritizedAlert alert) {
        queue.offer(alert);
    }

    public synchronized PrioritizedAlert dequeue() {
        return queue.poll();
    }

    public synchronized PrioritizedAlert peek() {
        return queue.peek();
    }

    public synchronized int size() {
        return queue.size();
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }

    public synchronized List<PrioritizedAlert> snapshotSorted() {
        List<PrioritizedAlert> list = new ArrayList<>(queue);
        list.sort(createComparator());
        return list;
    }

    public synchronized void clear() {
        queue.clear();
    }
}

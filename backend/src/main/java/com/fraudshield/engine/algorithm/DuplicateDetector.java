package com.fraudshield.engine.algorithm;

import com.fraudshield.engine.model.Transaction;

import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ============================================================================
 * ALGORITHM 1: DUPLICATE TRANSACTION DETECTION
 * ============================================================================
 * Time Complexity:  O(1) average hash lookup and insertion.
 * Space Complexity: O(M) where M is the number of active entries retained
 *                   within the sliding deduplication time window.
 *
 * Distinguishes between:
 * 1. Technical Event Duplication: Exact same transaction ID re-delivered
 *    (e.g., at-least-once Kafka re-delivery or network retry).
 * 2. Suspicious Payment Duplication: New transaction ID with identical sender,
 *    receiver, amount, and currency sent in rapid succession (< windowSeconds).
 *
 * Implements bounded self-cleaning in-memory storage to prevent memory leaks.
 */
public class DuplicateDetector {

    public enum DuplicateType {
        NONE,
        TECHNICAL_EVENT_DUPLICATE,
        SUSPICIOUS_PAYMENT_DUPLICATE
    }

    public record DuplicateCheckResult(
            DuplicateType type,
            String existingTransactionId,
            Instant originalTimestamp,
            String reason
    ) {
        public static DuplicateCheckResult none() {
            return new DuplicateCheckResult(DuplicateType.NONE, null, null, "No duplication detected.");
        }
    }

    private static class Entry {
        final String transactionId;
        final Instant timestamp;

        Entry(String transactionId, Instant timestamp) {
            this.transactionId = transactionId;
            this.timestamp = timestamp;
        }
    }

    // Map: transactionId -> Entry (Technical idempotency)
    private final Map<String, Entry> technicalEventIndex = new ConcurrentHashMap<>();

    // Map: businessPaymentKey (sender:receiver:amount:currency) -> Entry (Fraudulent rapid duplicate payments)
    private final Map<String, Entry> businessPaymentIndex = new ConcurrentHashMap<>();

    private final Duration windowDuration;

    public DuplicateDetector(Duration windowDuration) {
        this.windowDuration = windowDuration;
    }

    public DuplicateDetector() {
        this(Duration.ofSeconds(120));
    }

    /**
     * Checks if the transaction is a technical or business duplicate.
     * If not duplicate, records it atomically.
     *
     * @param transaction Transaction to evaluate
     * @return DuplicateCheckResult detailing the type of duplication, if any.
     */
    public DuplicateCheckResult checkAndRecord(Transaction transaction) {
        Instant now = transaction.getTimestamp();
        cleanStaleEntries(now);

        // 1. Check Technical Event Duplication by transactionId: O(1)
        Entry existingTechnical = technicalEventIndex.get(transaction.getTransactionId());
        if (existingTechnical != null) {
            return new DuplicateCheckResult(
                    DuplicateType.TECHNICAL_EVENT_DUPLICATE,
                    existingTechnical.transactionId,
                    existingTechnical.timestamp,
                    "Technical event duplicate: Transaction ID '" + transaction.getTransactionId() +
                            "' was already ingested at " + existingTechnical.timestamp
            );
        }

        // 2. Check Suspicious Business Duplicate Payment: O(1)
        String businessKey = transaction.getBusinessPaymentKey();
        Entry existingBusiness = businessPaymentIndex.get(businessKey);
        if (existingBusiness != null) {
            Duration delta = Duration.between(existingBusiness.timestamp, transaction.getTimestamp()).abs();
            if (delta.compareTo(windowDuration) <= 0) {
                return new DuplicateCheckResult(
                        DuplicateType.SUSPICIOUS_PAYMENT_DUPLICATE,
                        existingBusiness.transactionId,
                        existingBusiness.timestamp,
                        String.format("Suspicious duplicate payment: %s sent %s %s to %s again within %d seconds (previous tx: %s)",
                                transaction.getSenderAccountId(),
                                transaction.getAmount(),
                                transaction.getCurrency(),
                                transaction.getReceiverAccountId(),
                                delta.toSeconds(),
                                existingBusiness.transactionId)
                );
            }
        }

        // Record for future checks
        Entry newEntry = new Entry(transaction.getTransactionId(), transaction.getTimestamp());
        technicalEventIndex.put(transaction.getTransactionId(), newEntry);
        businessPaymentIndex.put(businessKey, newEntry);

        return DuplicateCheckResult.none();
    }

    /**
     * Evicts entries that fall outside the retention window.
     * Amortized O(1) when run periodically.
     */
    public void cleanStaleEntries(Instant currentTime) {
        Instant threshold = currentTime.minus(windowDuration.multipliedBy(2));

        Iterator<Map.Entry<String, Entry>> techIt = technicalEventIndex.entrySet().iterator();
        while (techIt.hasNext()) {
            if (techIt.next().getValue().timestamp.isBefore(threshold)) {
                techIt.remove();
            }
        }

        Iterator<Map.Entry<String, Entry>> bizIt = businessPaymentIndex.entrySet().iterator();
        while (bizIt.hasNext()) {
            if (bizIt.next().getValue().timestamp.isBefore(threshold)) {
                bizIt.remove();
            }
        }
    }

    public int getTechnicalIndexSize() {
        return technicalEventIndex.size();
    }

    public int getBusinessIndexSize() {
        return businessPaymentIndex.size();
    }

    public void clear() {
        technicalEventIndex.clear();
        businessPaymentIndex.clear();
    }
}

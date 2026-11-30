package com.fraudshield.engine.algorithm;

import com.fraudshield.engine.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Core Java DSA Fraud Detection Algorithms Tests")
public class AlgorithmTests {

    @Test
    @DisplayName("Algorithm 1: Duplicate Detection - Distinguishes technical vs business duplicates")
    void testDuplicateDetection() {
        DuplicateDetector detector = new DuplicateDetector(Duration.ofSeconds(60));
        Instant now = Instant.now();

        Transaction tx1 = Transaction.builder()
                .transactionId("TX-101")
                .senderAccountId("ACC-1")
                .receiverAccountId("ACC-2")
                .amount(150.00)
                .timestamp(now)
                .build();

        // 1. First presentation -> None
        DuplicateDetector.DuplicateCheckResult res1 = detector.checkAndRecord(tx1);
        assertEquals(DuplicateDetector.DuplicateType.NONE, res1.type());

        // 2. Technical Duplicate: Re-present exact same TX-101
        DuplicateDetector.DuplicateCheckResult res2 = detector.checkAndRecord(tx1);
        assertEquals(DuplicateDetector.DuplicateType.TECHNICAL_EVENT_DUPLICATE, res2.type());
        assertEquals("TX-101", res2.existingTransactionId());

        // 3. Suspicious Payment Duplicate: Different ID but identical sender, receiver, amount within window
        Transaction tx2 = Transaction.builder()
                .transactionId("TX-102")
                .senderAccountId("ACC-1")
                .receiverAccountId("ACC-2")
                .amount(150.00)
                .timestamp(now.plusSeconds(5))
                .build();

        DuplicateDetector.DuplicateCheckResult res3 = detector.checkAndRecord(tx2);
        assertEquals(DuplicateDetector.DuplicateType.SUSPICIOUS_PAYMENT_DUPLICATE, res3.type());
        assertTrue(res3.reason().contains("Suspicious duplicate payment"));
    }

    @Test
    @DisplayName("Algorithm 2: Sliding Window Velocity - Evaluates 30s/60s/5m/1h windows and handles late events")
    void testSlidingWindowVelocity() {
        SlidingWindowVelocityEngine engine = new SlidingWindowVelocityEngine();
        Instant baseTime = Instant.parse("2026-11-30T10:00:00Z");

        // Send 4 transactions in 10 seconds (exceeds default 30s threshold of 3)
        for (int i = 1; i <= 4; i++) {
            Transaction tx = Transaction.builder()
                    .transactionId("TX-" + i)
                    .senderAccountId("ACC-VELOCITY")
                    .receiverAccountId("MERCH-" + i)
                    .amount(50.00)
                    .timestamp(baseTime.plusSeconds(i * 2))
                    .build();
            List<SlidingWindowVelocityEngine.VelocityViolation> violations =
                    engine.recordAndEvaluate(tx, null);

            if (i <= 3) {
                assertTrue(violations.isEmpty(), "Should not violate threshold at tx " + i);
            } else {
                assertFalse(violations.isEmpty(), "Should violate 30s threshold at tx 4");
                assertEquals(SlidingWindowVelocityEngine.WindowSpan.WINDOW_30_SEC, violations.get(0).windowSpan());
            }
        }
    }

    @Test
    @DisplayName("Algorithm 3: Welford's Algorithm - Running variance, Z-score, and warmup handling")
    void testWelfordSpendingProfile() {
        WelfordSpendingProfile profile = new WelfordSpendingProfile("CUST-100");

        // During warmup (< 5 transactions), isWarmupPhase must be true
        for (int i = 0; i < 4; i++) {
            WelfordSpendingProfile.SpendingAnomalyResult res = profile.evaluate(BigDecimal.valueOf(100.0));
            assertTrue(res.isWarmupPhase());
            assertFalse(res.isAnomaly());
            profile.update(BigDecimal.valueOf(100.0));
        }

        // Add typical spending around $100
        profile.update(BigDecimal.valueOf(105.0));
        profile.update(BigDecimal.valueOf(95.0));
        profile.update(BigDecimal.valueOf(102.0));
        profile.update(BigDecimal.valueOf(98.0));

        // Mean should be ~100, variance should be small
        assertEquals(100.0, profile.getMean(), 3.0);
        assertTrue(profile.getStandardDeviation() > 0);

        // Moderate purchase ($104) should be normal within ~1.4 stdDev
        WelfordSpendingProfile.SpendingAnomalyResult normal = profile.evaluate(BigDecimal.valueOf(104.0));
        assertFalse(normal.isAnomaly());
        assertFalse(normal.isWarmupPhase());
        assertTrue(normal.zScore() < 3.0);

        // Massive anomalous purchase ($5000) should trigger high Z-score
        WelfordSpendingProfile.SpendingAnomalyResult anomaly = profile.evaluate(BigDecimal.valueOf(5000.0));
        assertTrue(anomaly.isAnomaly());
        assertTrue(anomaly.zScore() > 3.0);
    }

    @Test
    @DisplayName("Algorithm 4: Haversine Distance & Impossible Travel - Fast flight vs impossible jump")
    void testHaversineImpossibleTravel() {
        Instant t0 = Instant.parse("2026-11-30T10:00:00Z");

        // New York (JFK): 40.6413, -73.7781
        GeoLocation newYork = GeoLocation.of(40.6413, -73.7781, "New York", "US");
        // London (LHR): 51.4700, -0.4543 (Distance ~5550 km)
        GeoLocation london = GeoLocation.of(51.4700, -0.4543, "London", "GB");

        double distance = HaversineDistanceCalculator.calculateDistanceKm(newYork, london);
        assertTrue(distance > 5500 && distance < 5600, "Distance should be ~5550km, was " + distance);

        Transaction tx1 = Transaction.builder()
                .transactionId("TX-NY")
                .customerId("CUST-TRAVEL")
                .senderAccountId("ACC-TRAVEL")
                .receiverAccountId("ATM-NY")
                .channel(TransactionChannel.ATM)
                .location(newYork)
                .timestamp(t0)
                .amount(100.0)
                .build();

        // 1. Transaction 15 minutes later in London (implied speed > 20,000 km/h) -> Impossible
        Transaction tx2 = Transaction.builder()
                .transactionId("TX-LDN-IMPOSSIBLE")
                .customerId("CUST-TRAVEL")
                .senderAccountId("ACC-TRAVEL")
                .receiverAccountId("ATM-LDN")
                .channel(TransactionChannel.ATM)
                .location(london)
                .timestamp(t0.plus(Duration.ofMinutes(15)))
                .amount(100.0)
                .build();

        HaversineDistanceCalculator.TravelAssessment assessment1 =
                HaversineDistanceCalculator.assessTravel(tx1, tx2, 850.0);
        assertTrue(assessment1.isImpossibleTravel());
        assertTrue(assessment1.impliedSpeedKmh() > 20000.0);

        // 2. Transaction 8 hours later in London (implied speed ~700 km/h) -> Plausible flight
        Transaction tx3 = Transaction.builder()
                .transactionId("TX-LDN-PLAUSIBLE")
                .customerId("CUST-TRAVEL")
                .senderAccountId("ACC-TRAVEL")
                .receiverAccountId("ATM-LDN")
                .channel(TransactionChannel.ATM)
                .location(london)
                .timestamp(t0.plus(Duration.ofHours(8)))
                .amount(100.0)
                .build();

        HaversineDistanceCalculator.TravelAssessment assessment2 =
                HaversineDistanceCalculator.assessTravel(tx1, tx3, 850.0);
        assertFalse(assessment2.isImpossibleTravel());
        assertTrue(assessment2.impliedSpeedKmh() < 850.0);
    }

    @Test
    @DisplayName("Algorithm 5: Device Fingerprint Registry - Unknown device vs established trust")
    void testDeviceFingerprintRegistry() {
        DeviceFingerprintRegistry registry = new DeviceFingerprintRegistry();
        Instant now = Instant.now();

        // 1. Customer's very first device -> First device baseline
        DeviceFingerprintRegistry.DeviceAssessment first =
                registry.evaluateDevice("CUST-DEV-1", "DEV-IPHONE-15");
        assertTrue(first.isFirstCustomerDevice());
        assertFalse(first.isKnownDevice());

        // Register it
        registry.recordDeviceUsage("CUST-DEV-1", "DEV-IPHONE-15", now);

        // 2. Second access with same device -> Known device
        DeviceFingerprintRegistry.DeviceAssessment second =
                registry.evaluateDevice("CUST-DEV-1", "DEV-IPHONE-15");
        assertTrue(second.isKnownDevice());
        assertEquals(1, second.previousUsageCount());

        // 3. Sudden new device for this existing customer -> Unrecognized device
        DeviceFingerprintRegistry.DeviceAssessment third =
                registry.evaluateDevice("CUST-DEV-1", "DEV-UNKNOWN-LINUX-BOX");
        assertFalse(third.isKnownDevice());
        assertFalse(third.isFirstCustomerDevice());
    }

    @Test
    @DisplayName("Algorithm 9: Card Testing Detector - Rapid payment failures")
    void testCardTestingDetector() {
        CardTestingDetector detector = new CardTestingDetector(Duration.ofMinutes(2), BigDecimal.valueOf(10.0), 3);
        Instant now = Instant.now();

        // 2 Failures
        detector.evaluateAndRecord(Transaction.builder()
                .transactionId("FAIL-1").senderAccountId("ACC-CARD-TEST").receiverAccountId("MERCH-1")
                .amount(1.50).status(TransactionStatus.FAILED).timestamp(now).build());
        detector.evaluateAndRecord(Transaction.builder()
                .transactionId("FAIL-2").senderAccountId("ACC-CARD-TEST").receiverAccountId("MERCH-1")
                .amount(2.00).status(TransactionStatus.FAILED).timestamp(now.plusSeconds(10)).build());

        // 3rd Failure -> Trigger card testing alert
        CardTestingDetector.CardTestingAssessment assessment = detector.evaluateAndRecord(Transaction.builder()
                .transactionId("FAIL-3").senderAccountId("ACC-CARD-TEST").receiverAccountId("MERCH-1")
                .amount(1.00).status(TransactionStatus.FAILED).timestamp(now.plusSeconds(20)).build());

        assertTrue(assessment.isCardTestingPattern());
        assertEquals(3, assessment.recentFailures());
    }

    @Test
    @DisplayName("Algorithm 10: Alert Priority Queue - Deterministic tie-breaking and ordering")
    void testAlertPriorityQueue() {
        AlertPriorityQueue pq = new AlertPriorityQueue(0.0); // No dynamic aging for strict deterministic check
        Instant t1 = Instant.parse("2026-11-30T10:00:00Z");
        Instant t2 = Instant.parse("2026-11-30T10:05:00Z");

        AlertPriorityQueue.PrioritizedAlert low = new AlertPriorityQueue.PrioritizedAlert("ALT-1", "TX-1", 30, t1, null);
        AlertPriorityQueue.PrioritizedAlert high = new AlertPriorityQueue.PrioritizedAlert("ALT-2", "TX-2", 85, t2, null);
        AlertPriorityQueue.PrioritizedAlert highOlder = new AlertPriorityQueue.PrioritizedAlert("ALT-3", "TX-3", 85, t1, null);

        pq.enqueue(low);
        pq.enqueue(high);
        pq.enqueue(highOlder);

        // ALT-3 should come first (Score 85, created at t1), then ALT-2 (Score 85, created at t2), then ALT-1 (Score 30)
        assertEquals("ALT-3", pq.dequeue().alertId());
        assertEquals("ALT-2", pq.dequeue().alertId());
        assertEquals("ALT-1", pq.dequeue().alertId());
    }

    @Test
    @DisplayName("Algorithm 11: Top-K Risky Accounts Heap - Real-time bounded stream")
    void testTopKRiskyAccountsHeap() {
        TopKRiskyAccountsHeap heap = new TopKRiskyAccountsHeap(3);

        heap.updateAccountRisk("ACC-LOW", 10.0, false);
        heap.updateAccountRisk("ACC-MED", 45.0, false);
        heap.updateAccountRisk("ACC-HIGH-1", 85.0, true);
        heap.updateAccountRisk("ACC-HIGH-2", 95.0, true);
        heap.updateAccountRisk("ACC-HIGH-3", 90.0, true);

        List<TopKRiskyAccountsHeap.AccountRiskRecord> top3 = heap.getTopK();
        assertEquals(3, top3.size());
        assertEquals("ACC-HIGH-2", top3.get(0).accountId());
        assertEquals("ACC-HIGH-3", top3.get(1).accountId());
        assertEquals("ACC-HIGH-1", top3.get(2).accountId());
    }

    @Test
    @DisplayName("Algorithm 12: Binary Search - Range queries on sorted transactions")
    void testTransactionBinarySearch() {
        List<Transaction> list = new ArrayList<>();
        Instant start = Instant.parse("2026-11-30T10:00:00Z");

        for (int i = 0; i < 100; i++) {
            list.add(Transaction.builder()
                    .transactionId("TX-" + i)
                    .senderAccountId("ACC-1")
                    .receiverAccountId("ACC-2")
                    .amount(10.0 + i)
                    .timestamp(start.plusSeconds(i * 10))
                    .build());
        }

        // Query interval from second 150 to 350 (i = 15 to 35, count = 21)
        Instant qStart = start.plusSeconds(150);
        Instant qEnd = start.plusSeconds(350);

        List<Transaction> range = TransactionBinarySearch.findTransactionsInRange(list, qStart, qEnd);
        assertEquals(21, range.size());
        assertEquals("TX-15", range.get(0).getTransactionId());
        assertEquals("TX-35", range.get(range.size() - 1).getTransactionId());
    }
}

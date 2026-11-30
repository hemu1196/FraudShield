package com.fraudshield.engine;

import com.fraudshield.engine.model.*;
import com.fraudshield.engine.rule.*;
import com.fraudshield.engine.scoring.RiskScoringEngine;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("100,000 Transaction End-to-End Throughput & Accuracy Benchmark")
public class EngineBenchmarkRunnerTest {

    private static final int TOTAL_TRANSACTIONS = 100_000;
    private static final double FRAUD_INJECTION_RATE = 0.05; // 5% synthetic ground truth fraud

    @Test
    @DisplayName("Run 100,000 Transaction Benchmark Suite")
    void runBenchmark100k() {
        EvaluationContext context = EvaluationContext.createDefault();
        RiskScoringEngine engine = new RiskScoringEngine(List.of(
                new DuplicateTransactionRule(),
                new HighVelocityRule(),
                new UnusualSpendingRule(),
                new ImpossibleTravelRule(),
                new UnknownDeviceRule(),
                new CircularTransactionRule(),
                new CardTestingRule(),
                new AccountClusterRiskRule(),
                new HighRiskMerchantRule()
        ));

        // Warm up JIT compiler
        for (int i = 0; i < 5_000; i++) {
            Transaction tx = Transaction.builder()
                    .transactionId("WARM-" + i)
                    .senderAccountId("ACC-WARM-" + i)
                    .receiverAccountId("MERCH-WARM-" + i)
                    .amount(25.0)
                    .timestamp(Instant.now().minusSeconds(i * 10))
                    .build();
            engine.assess(tx, context);
        }

        // Reset state for clean benchmark
        context = EvaluationContext.createDefault();

        long[] latenciesNanos = new long[TOTAL_TRANSACTIONS];
        int truePositives = 0;
        int falsePositives = 0;
        int trueNegatives = 0;
        int falseNegatives = 0;

        Random random = new Random(42);
        Instant baseTime = Instant.parse("2026-11-30T00:00:00Z");

        System.out.println("Starting 100,000 transaction processing benchmark...");
        long totalStart = System.nanoTime();

        for (int i = 0; i < TOTAL_TRANSACTIONS; i++) {
            boolean groundTruthFraud = (random.nextDouble() < FRAUD_INJECTION_RATE);
            Transaction tx;

            if (groundTruthFraud) {
                // Injected fraud: Card testing or high velocity bursts
                tx = Transaction.builder()
                        .transactionId("BENCH-FRAUD-TX-" + i)
                        .senderAccountId("ACC-FRAUD-" + (i % 50))
                        .receiverAccountId("MERCH-HIGH-RISK")
                        .merchantCategory("CRYPTO_MIXER")
                        .amount(1.00 + (i % 3))
                        .status(TransactionStatus.FAILED)
                        .timestamp(baseTime.plusSeconds(i * 2))
                        .channel(TransactionChannel.ONLINE_WEB)
                        .build();
            } else {
                // Legitimate normal transactions spread across unique accounts and retail merchants
                String customer = "ACC-LEGIT-" + i;
                tx = Transaction.builder()
                        .transactionId("BENCH-TX-" + i)
                        .senderAccountId(customer)
                        .receiverAccountId("MERCH-RETAIL-" + (i % 200))
                        .amount(15.0 + (i % 60))
                        .channel(TransactionChannel.POS)
                        .location(GeoLocation.of(37.7749, -122.4194, "San Francisco", "US"))
                        .deviceId("DEV-KNOWN-" + customer)
                        .timestamp(baseTime.plusSeconds(i * 3))
                        .build();
                // Register device as trusted
                context.getDeviceRegistry().recordDeviceUsage(customer, "DEV-KNOWN-" + customer, baseTime);
            }

            long opStart = System.nanoTime();
            FraudAssessmentResult result = engine.assess(tx, context);
            latenciesNanos[i] = System.nanoTime() - opStart;

            boolean predictedFraud = result.isFlagged();

            if (groundTruthFraud && predictedFraud) truePositives++;
            else if (!groundTruthFraud && predictedFraud) falsePositives++;
            else if (!groundTruthFraud && !predictedFraud) trueNegatives++;
            else falseNegatives++;
        }

        long totalElapsedNanos = System.nanoTime() - totalStart;
        double totalSeconds = totalElapsedNanos / 1_000_000_000.0;
        double throughputTPS = TOTAL_TRANSACTIONS / totalSeconds;

        Arrays.sort(latenciesNanos);
        double p50Micros = (latenciesNanos[(int) (TOTAL_TRANSACTIONS * 0.50)] / 1000.0);
        double p95Micros = (latenciesNanos[(int) (TOTAL_TRANSACTIONS * 0.95)] / 1000.0);
        double p99Micros = (latenciesNanos[(int) (TOTAL_TRANSACTIONS * 0.99)] / 1000.0);

        double precision = (truePositives + falsePositives) > 0 ? (double) truePositives / (truePositives + falsePositives) : 1.0;
        double recall = (truePositives + falseNegatives) > 0 ? (double) truePositives / (truePositives + falseNegatives) : 1.0;
        double f1 = (precision + recall) > 0 ? 2 * (precision * recall) / (precision + recall) : 0.0;
        double fpr = (falsePositives + trueNegatives) > 0 ? (double) falsePositives / (falsePositives + trueNegatives) : 0.0;

        System.out.println("================================================================================");
        System.out.printf("100,000 TRANSACTION BENCHMARK COMPLETE%n");
        System.out.printf("Total Execution Time : %.3f seconds%n", totalSeconds);
        System.out.printf("Sustained Throughput : %,.0f transactions / second (Target: 500 TPS)%n", throughputTPS);
        System.out.printf("Latency (p50)        : %.2f µs%n", p50Micros);
        System.out.printf("Latency (p95)        : %.2f µs (%.3f ms) (Target: < 100 ms)%n", p95Micros, p95Micros / 1000.0);
        System.out.printf("Latency (p99)        : %.2f µs (%.3f ms)%n", p99Micros, p99Micros / 1000.0);
        System.out.printf("Confusion Matrix     : TP=%d, FP=%d, TN=%d, FN=%d%n", truePositives, falsePositives, trueNegatives, falseNegatives);
        System.out.printf("Precision            : %.2f%%%n", precision * 100.0);
        System.out.printf("Recall               : %.2f%%%n", recall * 100.0);
        System.out.printf("F1-Score             : %.2f%%%n", f1 * 100.0);
        System.out.printf("False Positive Rate  : %.2f%%%n", fpr * 100.0);
        System.out.println("================================================================================");

        assertTrue(throughputTPS > 500.0, "Throughput must exceed 500 TPS target");
        assertTrue((p95Micros / 1000.0) < 100.0, "p95 latency must be under 100 ms target");
    }
}

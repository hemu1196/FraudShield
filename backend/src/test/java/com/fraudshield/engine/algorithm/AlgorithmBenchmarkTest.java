package com.fraudshield.engine.algorithm;

import com.fraudshield.engine.graph.DisjointSetUnion;
import com.fraudshield.engine.graph.FinancialAccountGraph;
import com.fraudshield.engine.graph.GraphCycleDetector;
import com.fraudshield.engine.model.GeoLocation;
import com.fraudshield.engine.model.Transaction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Algorithm Latency & Throughput Benchmark Suite")
public class AlgorithmBenchmarkTest {

    private static final int BENCHMARK_ITERATIONS = 50_000;

    @Test
    @DisplayName("Benchmark: Hash Duplicate Lookup (50,000 ops)")
    void benchmarkDuplicateDetection() {
        DuplicateDetector detector = new DuplicateDetector();
        Instant now = Instant.now();

        long start = System.nanoTime();
        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {
            Transaction tx = Transaction.builder()
                    .transactionId("BENCH-TX-" + i)
                    .senderAccountId("ACC-" + (i % 500))
                    .receiverAccountId("MERCH-" + (i % 100))
                    .amount(10.0 + (i % 200))
                    .timestamp(now.plusMillis(i * 10))
                    .build();
            detector.checkAndRecord(tx);
        }
        long elapsedNanos = System.nanoTime() - start;
        double avgMicros = (elapsedNanos / (double) BENCHMARK_ITERATIONS) / 1000.0;
        double throughputOpsPerSec = (BENCHMARK_ITERATIONS / (double) elapsedNanos) * 1_000_000_000.0;

        System.out.printf("[BENCHMARK] Hash Duplicate Detection: Avg Latency = %.3f µs, Throughput = %,.0f ops/sec%n",
                avgMicros, throughputOpsPerSec);
        assertTrue(avgMicros < 50.0, "Duplicate detection must average < 50 µs");
    }

    @Test
    @DisplayName("Benchmark: Welford Statistical Update (50,000 ops)")
    void benchmarkWelfordAlgorithm() {
        WelfordSpendingProfile profile = new WelfordSpendingProfile("BENCH-CUST");
        BigDecimal amount = BigDecimal.valueOf(125.75);

        long start = System.nanoTime();
        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {
            profile.evaluate(amount);
            profile.update(amount);
        }
        long elapsedNanos = System.nanoTime() - start;
        double avgNanos = elapsedNanos / (double) BENCHMARK_ITERATIONS;

        System.out.printf("[BENCHMARK] Welford's Algorithm: Avg Latency = %.1f ns (%.3f µs)%n",
                avgNanos, avgNanos / 1000.0);
        assertTrue(avgNanos < 500.0, "Welford update must average < 500 ns");
    }

    @Test
    @DisplayName("Benchmark: Haversine Distance (50,000 ops)")
    void benchmarkHaversineDistance() {
        GeoLocation loc1 = GeoLocation.of(37.7749, -122.4194, "SF", "US");
        GeoLocation loc2 = GeoLocation.of(40.7128, -74.0060, "NYC", "US");

        long start = System.nanoTime();
        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {
            HaversineDistanceCalculator.calculateDistanceKm(loc1, loc2);
        }
        long elapsedNanos = System.nanoTime() - start;
        double avgNanos = elapsedNanos / (double) BENCHMARK_ITERATIONS;

        System.out.printf("[BENCHMARK] Haversine Distance: Avg Latency = %.1f ns%n", avgNanos);
        assertTrue(avgNanos < 500.0, "Haversine calculation must average < 500 ns");
    }

    @Test
    @DisplayName("Benchmark: Disjoint Set Union (50,000 ops)")
    void benchmarkDisjointSetUnion() {
        DisjointSetUnion<String> dsu = new DisjointSetUnion<>();

        long start = System.nanoTime();
        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {
            String u = "NODE-" + (i % 2000);
            String v = "NODE-" + ((i + 1) % 2000);
            dsu.union(u, v);
            dsu.connected(u, v);
        }
        long elapsedNanos = System.nanoTime() - start;
        double avgNanos = elapsedNanos / (double) BENCHMARK_ITERATIONS;

        System.out.printf("[BENCHMARK] Disjoint Set Union: Avg Latency = %.1f ns%n", avgNanos);
        assertTrue(avgNanos < 2000.0, "DSU union/find must average < 2000 ns");
    }

    @Test
    @DisplayName("Benchmark: PriorityQueue Alert Ordering (50,000 ops)")
    void benchmarkAlertPriorityQueue() {
        AlertPriorityQueue pq = new AlertPriorityQueue();
        Instant now = Instant.now();

        long start = System.nanoTime();
        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {
            pq.enqueue(new AlertPriorityQueue.PrioritizedAlert("A-" + i, "TX-" + i, i % 100, now, null));
            if (i > 1000) {
                pq.dequeue();
            }
        }
        long elapsedNanos = System.nanoTime() - start;
        double avgNanos = elapsedNanos / (double) BENCHMARK_ITERATIONS;

        System.out.printf("[BENCHMARK] Alert PriorityQueue Enqueue/Dequeue: Avg Latency = %.1f ns%n", avgNanos);
        assertTrue(avgNanos < 5000.0, "PQ ops must average < 5000 ns");
    }
}

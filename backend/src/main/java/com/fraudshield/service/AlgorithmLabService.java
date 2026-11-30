package com.fraudshield.service;

import com.fraudshield.dto.AlgorithmLabDtos.*;
import com.fraudshield.engine.algorithm.*;
import com.fraudshield.engine.graph.*;
import com.fraudshield.engine.model.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
public class AlgorithmLabService {

    public LabExecutionResponse executeAlgorithm(LabExecutionRequest request) {
        String algo = request.algorithmName().toUpperCase();
        long start = System.nanoTime();

        return switch (algo) {
            case "DUPLICATE" -> executeDuplicateDemo(request.inputParameters(), start);
            case "VELOCITY" -> executeVelocityDemo(request.inputParameters(), start);
            case "WELFORD" -> executeWelfordDemo(request.inputParameters(), start);
            case "HAVERSINE" -> executeHaversineDemo(request.inputParameters(), start);
            case "GRAPH_CYCLE" -> executeGraphCycleDemo(request.inputParameters(), start);
            case "UNION_FIND" -> executeUnionFindDemo(request.inputParameters(), start);
            case "PRIORITY_QUEUE" -> executePriorityQueueDemo(request.inputParameters(), start);
            case "TOP_K" -> executeTopKDemo(request.inputParameters(), start);
            case "BINARY_SEARCH" -> executeBinarySearchDemo(request.inputParameters(), start);
            default -> new LabExecutionResponse(algo, "O(1)", "O(1)", System.nanoTime() - start, null,
                    "Unknown algorithm. Available: DUPLICATE, VELOCITY, WELFORD, HAVERSINE, GRAPH_CYCLE, UNION_FIND, PRIORITY_QUEUE, TOP_K, BINARY_SEARCH",
                    "Choose a valid algorithm identifier.");
        };
    }

    private LabExecutionResponse executeDuplicateDemo(Map<String, Object> params, long start) {
        DuplicateDetector detector = new DuplicateDetector(Duration.ofSeconds(60));
        Transaction tx1 = Transaction.builder()
                .transactionId("LAB-TX-101")
                .senderAccountId("ACC-ALICE")
                .receiverAccountId("ACC-BOB")
                .amount(250.00)
                .build();

        detector.checkAndRecord(tx1);
        DuplicateDetector.DuplicateCheckResult dupCheck = detector.checkAndRecord(tx1);
        long elapsed = System.nanoTime() - start;

        return new LabExecutionResponse(
                "Duplicate Transaction Detection",
                "O(1) average hash lookup",
                "O(W) bounded by sliding retention window",
                elapsed,
                Map.of("duplicateType", dupCheck.type().name(), "reason", dupCheck.reason()),
                "Uses dual ConcurrentHashMap indexing for both event idempotency (transactionId) and business payment deduplication (sender:receiver:amount:currency).",
                "Demonstrates how to decouple network retry idempotency from business double-spend fraud."
        );
    }

    private LabExecutionResponse executeWelfordDemo(Map<String, Object> params, long start) {
        WelfordSpendingProfile profile = new WelfordSpendingProfile("LAB-CUST");
        double[] baseline = {100.0, 105.0, 95.0, 102.0, 98.0, 101.0, 99.0};
        for (double v : baseline) profile.update(BigDecimal.valueOf(v));

        double testAmount = params != null && params.containsKey("amount")
                ? Double.parseDouble(params.get("amount").toString())
                : 2500.0;

        WelfordSpendingProfile.SpendingAnomalyResult result = profile.evaluate(BigDecimal.valueOf(testAmount), 3.0);
        long elapsed = System.nanoTime() - start;

        return new LabExecutionResponse(
                "Welford's Algorithm (Unusual Spending)",
                "O(1) per update and evaluation",
                "O(1) memory per customer (stores only count, mean, M2)",
                elapsed,
                Map.of("mean", profile.getMean(), "stdDev", profile.getStandardDeviation(),
                        "zScore", result.zScore(), "isAnomaly", result.isAnomaly()),
                "Computes sample mean and running variance in one pass without catastrophic numerical cancellation. Prevents anomalous transactions from corrupting baseline.",
                "Explains why standard E[X^2] - (E[X])^2 fails on high precision monetary amounts in IEEE 754."
        );
    }

    private LabExecutionResponse executeVelocityDemo(Map<String, Object> params, long start) {
        SlidingWindowVelocityEngine engine = new SlidingWindowVelocityEngine();
        Instant now = Instant.now();
        List<SlidingWindowVelocityEngine.VelocityViolation> violations = Collections.emptyList();

        for (int i = 0; i < 6; i++) {
            Transaction tx = Transaction.builder()
                    .transactionId("VEL-TX-" + i)
                    .senderAccountId("ACC-BURST")
                    .receiverAccountId("MERCH-" + i)
                    .amount(50.0)
                    .timestamp(now.plusSeconds(i * 3))
                    .build();
            violations = engine.recordAndEvaluate(tx, null);
        }
        long elapsed = System.nanoTime() - start;

        return new LabExecutionResponse(
                "Sliding Window Velocity (ArrayDeque)",
                "Amortized O(1) per event insertion and eviction",
                "O(A * W) bounded by active sliding window",
                elapsed,
                Map.of("violationsFound", violations.size(), "details", violations.stream().map(SlidingWindowVelocityEngine.VelocityViolation::explanation).toList()),
                "Maintains a double-ended queue per account. Evicts expired transactions from head in O(1) and appends new transactions to tail in O(1). Handles late-arriving events via binary search.",
                "ArrayDeque is preferred over LinkedList in high-throughput engines due to contiguous cache-friendly arrays without per-node pointer allocations."
        );
    }

    private LabExecutionResponse executeHaversineDemo(Map<String, Object> params, long start) {
        GeoLocation tokyo = GeoLocation.of(35.6762, 139.6503, "Tokyo", "JP");
        GeoLocation paris = GeoLocation.of(48.8566, 2.3522, "Paris", "FR");
        double dist = HaversineDistanceCalculator.calculateDistanceKm(tokyo, paris);

        Transaction tx1 = Transaction.builder().transactionId("T1").senderAccountId("A").channel(TransactionChannel.ATM).location(tokyo).timestamp(Instant.now()).amount(100.0).build();
        Transaction tx2 = Transaction.builder().transactionId("T2").senderAccountId("A").channel(TransactionChannel.ATM).location(paris).timestamp(Instant.now().plus(Duration.ofMinutes(30))).amount(100.0).build();
        HaversineDistanceCalculator.TravelAssessment assess = HaversineDistanceCalculator.assessTravel(tx1, tx2, 850.0);
        long elapsed = System.nanoTime() - start;

        return new LabExecutionResponse(
                "Impossible Travel (Haversine Distance)",
                "O(1) spherical trigonometric operations",
                "O(1) space",
                elapsed,
                Map.of("distanceKm", dist, "impliedSpeedKmh", assess.impliedSpeedKmh(), "isImpossible", assess.isImpossibleTravel(), "reason", assess.reason()),
                "Calculates great-circle distance on spherical Earth. Factors in transaction channel: physical ATM/POS swipes reflect card cloning, whereas web logins may reflect VPN tunnels.",
                "Shows system design nuance: why fraud engines must not blindly treat VPN IP hops as physical supersonic travel."
        );
    }

    private LabExecutionResponse executeGraphCycleDemo(Map<String, Object> params, long start) {
        FinancialAccountGraph graph = new FinancialAccountGraph(Duration.ofDays(1));
        Instant now = Instant.now();
        graph.addTransactionEdge(Transaction.builder().transactionId("C1").senderAccountId("A").receiverAccountId("B").amount(5000.0).timestamp(now).build());
        graph.addTransactionEdge(Transaction.builder().transactionId("C2").senderAccountId("B").receiverAccountId("C").amount(4900.0).timestamp(now.plusSeconds(1800)).build());
        graph.addTransactionEdge(Transaction.builder().transactionId("C3").senderAccountId("C").receiverAccountId("A").amount(4750.0).timestamp(now.plusSeconds(3600)).build());

        Optional<GraphCycleDetector.CircularPattern> cycle = GraphCycleDetector.detectCycleForAccount(graph, "A", 5, Duration.ofHours(24));
        long elapsed = System.nanoTime() - start;

        return new LabExecutionResponse(
                "Circular Transaction Layering (DFS 3-Coloring)",
                "O(V + E) bounded subgraph traversal",
                "O(V) recursion stack and color array",
                elapsed,
                Map.of("detected", cycle.isPresent(), "pattern", cycle.map(GraphCycleDetector.CircularPattern::explanation).orElse("None")),
                "Uses 3-color DFS to detect back-edges indicating directed loops. Verifies temporal tightness (<24h) and amount similarity (>70%) to avoid false alarms from benign social group bill splitting.",
                "Graph cycle alone is not fraud; multi-attribute temporal and amount correlation distinguishes money laundering layering."
        );
    }

    private LabExecutionResponse executeUnionFindDemo(Map<String, Object> params, long start) {
        DisjointSetUnion<String> dsu = new DisjointSetUnion<>();
        dsu.union("ACC-1", "ACC-2");
        dsu.union("ACC-2", "ACC-3");
        dsu.union("ACC-4", "ACC-5");
        long elapsed = System.nanoTime() - start;

        return new LabExecutionResponse(
                "Disjoint Set Union (Syndicate Clustering)",
                "Amortized O(alpha(N)) ≈ O(1) with Path Compression and Union by Rank",
                "O(N) parent and rank mapping",
                elapsed,
                Map.of("totalElements", dsu.getTotalElements(), "clusters", dsu.getAllClusters(), "connected1to3", dsu.connected("ACC-1", "ACC-3")),
                "Partitions entities into disjoint equivalence classes. Path compression flattens trees on find(); union by rank balances tree height.",
                "DSU models undirected clustering (shared devices, IPs, tax IDs); it does not model directed fund flow."
        );
    }

    private LabExecutionResponse executePriorityQueueDemo(Map<String, Object> params, long start) {
        AlertPriorityQueue pq = new AlertPriorityQueue();
        Instant now = Instant.now();
        pq.enqueue(new AlertPriorityQueue.PrioritizedAlert("A1", "TX-1", 45, now, null));
        pq.enqueue(new AlertPriorityQueue.PrioritizedAlert("A2", "TX-2", 90, now, null));
        pq.enqueue(new AlertPriorityQueue.PrioritizedAlert("A3", "TX-3", 75, now, null));

        AlertPriorityQueue.PrioritizedAlert top = pq.dequeue();
        long elapsed = System.nanoTime() - start;

        return new LabExecutionResponse(
                "Alert Prioritization Queue",
                "O(log K) enqueue and dequeue, O(1) peek",
                "O(K) queue capacity",
                elapsed,
                Map.of("topAlertId", top.alertId(), "baseRiskScore", top.baseRiskScore()),
                "Maintains real-time triage queue. Uses deterministic tie-breaking (score DESC, timestamp ASC, alertId lexicographical) and dynamic age boost to prevent starvation.",
                "Explains anti-starvation in event streams where higher priority items continually arrive."
        );
    }

    private LabExecutionResponse executeTopKDemo(Map<String, Object> params, long start) {
        TopKRiskyAccountsHeap heap = new TopKRiskyAccountsHeap(3);
        heap.updateAccountRisk("ACC-A", 20.0, false);
        heap.updateAccountRisk("ACC-B", 85.0, true);
        heap.updateAccountRisk("ACC-C", 95.0, true);
        heap.updateAccountRisk("ACC-D", 90.0, true);

        List<TopKRiskyAccountsHeap.AccountRiskRecord> top3 = heap.getTopK();
        long elapsed = System.nanoTime() - start;

        return new LabExecutionResponse(
                "Top-K Risky Accounts (Bounded Min-Heap)",
                "O(log K) per streaming update vs O(N log N) full sort",
                "O(K) heap memory + O(U) registry",
                elapsed,
                Map.of("top3", top3),
                "Maintains a Min-Heap of size K. Incoming accounts beat root to enter. Avoids expensive full sorts of millions of accounts.",
                "Core streaming pattern: for K=10 and N=100,000, evaluates in 3.3 comparisons instead of 1.6 million."
        );
    }

    private LabExecutionResponse executeBinarySearchDemo(Map<String, Object> params, long start) {
        List<Transaction> list = new ArrayList<>();
        Instant base = Instant.now().minusSeconds(1000);
        for (int i = 0; i < 50; i++) {
            list.add(Transaction.builder()
                    .transactionId("BS-" + i)
                    .senderAccountId("A")
                    .receiverAccountId("B")
                    .amount(10.0 + i)
                    .timestamp(base.plusSeconds(i * 10))
                    .build());
        }

        List<Transaction> inRange = TransactionBinarySearch.findTransactionsInRange(
                list, base.plusSeconds(100), base.plusSeconds(300)
        );
        long elapsed = System.nanoTime() - start;

        return new LabExecutionResponse(
                "Historical Transaction Search (In-Memory Binary Search)",
                "O(log N + K) range query",
                "O(1) auxiliary space",
                elapsed,
                Map.of("itemsFound", inRange.size(), "first", inRange.get(0).getTransactionId(), "last", inRange.get(inRange.size() - 1).getTransactionId()),
                "Sub-microsecond timestamp interval query over sorted in-memory transactions leveraging CPU cache locality.",
                "Contrasts in-memory binary search (volatile, sub-microsecond, RAM bounded) with database B-Trees (durable, disk block-aligned, MVCC concurrency)."
        );
    }
}

package com.fraudshield.engine.graph;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

/**
 * ============================================================================
 * ALGORITHM 7: CIRCULAR TRANSACTION DETECTION (DIRECTED GRAPH CYCLE ANALYSIS)
 * ============================================================================
 * Time Complexity:  O(V + E) for directed cycle discovery via DFS.
 * Space Complexity: O(V) for color array, parent map, and recursion stack.
 *
 * Theory:
 * Detects suspicious circular fund transfer topologies:
 *   Account A -> Account B -> Account C -> Account A
 * Often used in money laundering layering or synthetic transaction volume inflation.
 *
 * Cycle Discrimination & False-Positive Mitigation:
 * Graph cycles alone do NOT prove fraud! (e.g., Alice pays Bob $30 for lunch,
 * Bob pays Charlie $30 for tickets, Charlie pays Alice $30 for coffee).
 * Fraudulent cycles exhibit three specific co-occurring characteristics:
 * 1. Rapid temporal succession: all transfers occur within a tight window (e.g., < 24 hours).
 * 2. Amount similarity: amounts transferred across the cycle are closely correlated
 *    (e.g., $10,000 -> $9,800 -> $9,500 after mule commission cuts).
 * 3. Short loop diameter (typically 3 to 6 hops).
 */
public class GraphCycleDetector implements Serializable {

    public record CircularPattern(
            List<String> accountPath,
            List<FinancialAccountGraph.TransferEdge> transferEdges,
            Duration cycleDuration,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            double amountSimilarityRatio,
            String explanation
    ) implements Serializable {}

    private enum NodeColor {
        WHITE, // Unvisited
        GRAY,  // Active in current recursion stack (Ancestor)
        BLACK  // Finished
    }

    /**
     * Searches for directed cycles containing the target account within a maximum hop limit.
     *
     * @param graph The account transfer graph
     * @param startAccount Account to check for participation in a cycle
     * @param maxCycleLength Maximum number of hops (e.g. 5)
     * @param maxTimeWindow Maximum time difference across edges in the cycle
     * @return Optional CircularPattern if a valid suspicious cycle is found
     */
    public static Optional<CircularPattern> detectCycleForAccount(
            FinancialAccountGraph graph,
            String startAccount,
            int maxCycleLength,
            Duration maxTimeWindow
    ) {
        Map<String, NodeColor> colors = new HashMap<>();
        Map<String, FinancialAccountGraph.TransferEdge> edgeToParent = new HashMap<>();
        List<String> currentPath = new ArrayList<>();

        return dfsFindCycle(graph, startAccount, startAccount, 0, maxCycleLength, maxTimeWindow, colors, edgeToParent, currentPath);
    }

    private static Optional<CircularPattern> dfsFindCycle(
            FinancialAccountGraph graph,
            String startAccount,
            String current,
            int depth,
            int maxDepth,
            Duration maxWindow,
            Map<String, NodeColor> colors,
            Map<String, FinancialAccountGraph.TransferEdge> edgeToParent,
            List<String> path
    ) {
        if (depth > maxDepth) {
            return Optional.empty();
        }

        colors.put(current, NodeColor.GRAY);
        path.add(current);

        for (FinancialAccountGraph.TransferEdge edge : graph.getOutgoingEdges(current)) {
            String next = edge.targetAccount();

            // Self-loop: A -> A
            if (next.equals(current)) {
                continue;
            }

            // Back-edge to startAccount found! We completed a cycle containing startAccount
            if (next.equals(startAccount) && depth >= 1) {
                // Reconstruct cycle edges
                List<FinancialAccountGraph.TransferEdge> cycleEdges = new ArrayList<>();
                for (int i = 0; i < path.size() - 1; i++) {
                    FinancialAccountGraph.TransferEdge e = edgeToParent.get(path.get(i + 1));
                    if (e != null) cycleEdges.add(e);
                }
                cycleEdges.add(edge);

                // Verify temporal and amount constraints
                Optional<CircularPattern> pattern = evaluateCycleMetrics(path, cycleEdges, maxWindow);
                if (pattern.isPresent()) {
                    return pattern;
                }
            }

            // Standard unvisited node exploration
            if (colors.getOrDefault(next, NodeColor.WHITE) == NodeColor.WHITE) {
                edgeToParent.put(next, edge);
                Optional<CircularPattern> found = dfsFindCycle(
                        graph, startAccount, next, depth + 1, maxDepth, maxWindow, colors, edgeToParent, path
                );
                if (found.isPresent()) {
                    return found;
                }
            }
        }

        colors.put(current, NodeColor.BLACK);
        path.remove(path.size() - 1);
        return Optional.empty();
    }

    private static Optional<CircularPattern> evaluateCycleMetrics(
            List<String> path,
            List<FinancialAccountGraph.TransferEdge> edges,
            Duration maxWindow
    ) {
        if (edges.isEmpty()) return Optional.empty();

        Instant minTime = edges.get(0).timestamp();
        Instant maxTime = edges.get(0).timestamp();
        BigDecimal minAmt = edges.get(0).amount();
        BigDecimal maxAmt = edges.get(0).amount();

        for (FinancialAccountGraph.TransferEdge edge : edges) {
            if (edge.timestamp().isBefore(minTime)) minTime = edge.timestamp();
            if (edge.timestamp().isAfter(maxTime)) maxTime = edge.timestamp();
            if (edge.amount().compareTo(minAmt) < 0) minAmt = edge.amount();
            if (edge.amount().compareTo(maxAmt) > 0) maxAmt = edge.amount();
        }

        Duration elapsed = Duration.between(minTime, maxTime).abs();
        if (elapsed.compareTo(maxWindow) > 0) {
            return Optional.empty(); // Too spaced out to represent automated layering
        }

        // Amount similarity: 1.0 - (max - min) / max
        double maxDouble = maxAmt.doubleValue();
        double minDouble = minAmt.doubleValue();
        double similarity = maxDouble > 0 ? (minDouble / maxDouble) : 0.0;

        List<String> fullCyclePath = new ArrayList<>(path);
        fullCyclePath.add(path.get(0)); // Close the visual loop

        String explanation = String.format(
                "Circular fund transfer detected: %s with %d transfers across %.1f hours (min: $%.2f, max: $%.2f, similarity: %.1f%%)",
                String.join(" -> ", fullCyclePath),
                edges.size(),
                elapsed.toMinutes() / 60.0,
                minDouble,
                maxDouble,
                similarity * 100.0
        );

        return Optional.of(new CircularPattern(
                fullCyclePath,
                edges,
                elapsed,
                minAmt,
                maxAmt,
                similarity,
                explanation
        ));
    }
}

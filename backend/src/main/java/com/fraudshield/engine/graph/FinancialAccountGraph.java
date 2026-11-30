package com.fraudshield.engine.graph;

import com.fraudshield.engine.model.Transaction;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ============================================================================
 * ALGORITHM 6: GRAPH-BASED FRAUD NETWORK ENGINE (ADJACENCY LIST DIRECTED GRAPH)
 * ============================================================================
 * Time Complexity:
 *   - Edge Insertion: O(1) average.
 *   - Degree Lookup:  O(1).
 *   - k-Hop BFS:      O(V_k + E_k) bounded by the explored subgraph.
 *   - Time Pruning:   O(V + E) periodic cleanup of expired edges.
 *
 * Space Complexity:
 *   - O(V + E) where V is accounts and E is directed transactions retained
 *     within the configured time horizon.
 *
 * Represents financial flow networks:
 *   Vertices = Account nodes
 *   Directed Edges = Transfers between accounts with amount, timestamp, txId.
 */
public class FinancialAccountGraph implements Serializable {

    public record TransferEdge(
            String transactionId,
            String sourceAccount,
            String targetAccount,
            BigDecimal amount,
            Instant timestamp
    ) implements Serializable {}

    // Account ID -> List of Outgoing Directed Transfer Edges
    private final Map<String, List<TransferEdge>> adjacencyList = new ConcurrentHashMap<>();
    // Account ID -> Inbound Edges (for bidirectional reverse traversal)
    private final Map<String, List<TransferEdge>> reverseAdjacencyList = new ConcurrentHashMap<>();
    // Set of all known unique account vertices
    private final Set<String> vertices = ConcurrentHashMap.newKeySet();

    private final Duration edgeRetentionDuration;

    public FinancialAccountGraph(Duration edgeRetentionDuration) {
        this.edgeRetentionDuration = edgeRetentionDuration;
    }

    public FinancialAccountGraph() {
        this(Duration.ofDays(7));
    }

    /**
     * Adds a transaction as a directed edge in the financial graph.
     * O(1) average insertion.
     */
    public void addTransactionEdge(Transaction tx) {
        String from = tx.getSenderAccountId();
        String to = tx.getReceiverAccountId();

        vertices.add(from);
        vertices.add(to);

        TransferEdge edge = new TransferEdge(
                tx.getTransactionId(),
                from,
                to,
                tx.getAmount(),
                tx.getTimestamp()
        );

        adjacencyList.computeIfAbsent(from, k -> Collections.synchronizedList(new ArrayList<>())).add(edge);
        reverseAdjacencyList.computeIfAbsent(to, k -> Collections.synchronizedList(new ArrayList<>())).add(edge);
    }

    public List<TransferEdge> getOutgoingEdges(String accountId) {
        List<TransferEdge> edges = adjacencyList.get(accountId);
        return edges != null ? new ArrayList<>(edges) : Collections.emptyList();
    }

    public List<TransferEdge> getIncomingEdges(String accountId) {
        List<TransferEdge> edges = reverseAdjacencyList.get(accountId);
        return edges != null ? new ArrayList<>(edges) : Collections.emptyList();
    }

    public Set<String> getAllVertices() {
        return Collections.unmodifiableSet(vertices);
    }

    public int getVertexCount() {
        return vertices.size();
    }

    public int getEdgeCount() {
        int total = 0;
        for (List<TransferEdge> edges : adjacencyList.values()) {
            total += edges.size();
        }
        return total;
    }

    /**
     * Prunes edges older than the retention horizon to avoid unbounded memory growth.
     * Time Complexity: O(V + E).
     */
    public void pruneExpiredEdges(Instant cutoffTimestamp) {
        Instant threshold = cutoffTimestamp.minus(edgeRetentionDuration);

        for (List<TransferEdge> list : adjacencyList.values()) {
            synchronized (list) {
                list.removeIf(edge -> edge.timestamp().isBefore(threshold));
            }
        }

        for (List<TransferEdge> list : reverseAdjacencyList.values()) {
            synchronized (list) {
                list.removeIf(edge -> edge.timestamp().isBefore(threshold));
            }
        }
    }

    public void clear() {
        adjacencyList.clear();
        reverseAdjacencyList.clear();
        vertices.clear();
    }
}

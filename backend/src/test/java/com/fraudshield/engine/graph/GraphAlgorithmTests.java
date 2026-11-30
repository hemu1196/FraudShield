package com.fraudshield.engine.graph;

import com.fraudshield.engine.model.Transaction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Graph-Based Fraud Network & Topology Algorithm Tests")
public class GraphAlgorithmTests {

    @Test
    @DisplayName("Algorithm 6: Financial Account Graph - BFS k-hop neighborhood & SCC")
    void testGraphTraversalAndSCC() {
        FinancialAccountGraph graph = new FinancialAccountGraph(Duration.ofDays(1));
        Instant now = Instant.now();

        // Build small ring: A -> B -> C -> A (Strongly Connected Component of size 3)
        // and branch out: C -> D -> E
        graph.addTransactionEdge(Transaction.builder().transactionId("T1").senderAccountId("A").receiverAccountId("B").amount(100.0).timestamp(now).build());
        graph.addTransactionEdge(Transaction.builder().transactionId("T2").senderAccountId("B").receiverAccountId("C").amount(100.0).timestamp(now).build());
        graph.addTransactionEdge(Transaction.builder().transactionId("T3").senderAccountId("C").receiverAccountId("A").amount(100.0).timestamp(now).build());
        graph.addTransactionEdge(Transaction.builder().transactionId("T4").senderAccountId("C").receiverAccountId("D").amount(50.0).timestamp(now).build());
        graph.addTransactionEdge(Transaction.builder().transactionId("T5").senderAccountId("D").receiverAccountId("E").amount(25.0).timestamp(now).build());

        // 1. Check BFS 2-hop neighborhood from A
        GraphTraversal.SubgraphNeighborhood neighborhood = GraphTraversal.exploreNeighborhood(graph, "A", 2);
        assertTrue(neighborhood.visitedAccounts().contains("A"));
        assertTrue(neighborhood.visitedAccounts().contains("B"));
        assertTrue(neighborhood.visitedAccounts().contains("C"));
        assertTrue(neighborhood.visitedAccounts().contains("D"));

        // 2. Kosaraju SCC
        List<List<String>> sccs = GraphTraversal.findStronglyConnectedComponents(graph);
        boolean foundCycleComponent = false;
        for (List<String> scc : sccs) {
            if (scc.size() == 3 && scc.containsAll(List.of("A", "B", "C"))) {
                foundCycleComponent = true;
                break;
            }
        }
        assertTrue(foundCycleComponent, "Should discover SCC {A, B, C}");
    }

    @Test
    @DisplayName("Algorithm 7: Circular Transaction Detection - A -> B -> C -> A with temporal similarity")
    void testCircularTransactionDetection() {
        FinancialAccountGraph graph = new FinancialAccountGraph(Duration.ofDays(2));
        Instant now = Instant.now();

        // Mule ring layering: A -> B ($10,000) -> C ($9,800) -> A ($9,500) within 3 hours
        graph.addTransactionEdge(Transaction.builder().transactionId("TX-1").senderAccountId("ACC-A").receiverAccountId("ACC-B").amount(10000.0).timestamp(now).build());
        graph.addTransactionEdge(Transaction.builder().transactionId("TX-2").senderAccountId("ACC-B").receiverAccountId("ACC-C").amount(9800.0).timestamp(now.plusSeconds(3600)).build());
        graph.addTransactionEdge(Transaction.builder().transactionId("TX-3").senderAccountId("ACC-C").receiverAccountId("ACC-A").amount(9500.0).timestamp(now.plusSeconds(7200)).build());

        Optional<GraphCycleDetector.CircularPattern> cycle =
                GraphCycleDetector.detectCycleForAccount(graph, "ACC-A", 4, Duration.ofHours(24));

        assertTrue(cycle.isPresent(), "Cycle should be detected for ACC-A");
        assertEquals(4, cycle.get().accountPath().size()); // ACC-A -> ACC-B -> ACC-C -> ACC-A
        assertTrue(cycle.get().amountSimilarityRatio() >= 0.90, "Layering similarity should be ~95%");
        assertTrue(cycle.get().explanation().contains("Circular fund transfer detected"));
    }

    @Test
    @DisplayName("Algorithm 8: Disjoint Set Union (DSU) - Path compression and union by rank")
    void testDisjointSetUnionClustering() {
        DisjointSetUnion<String> dsu = new DisjointSetUnion<>();

        // Group 1: Synthetic identity accounts {ACC-1, ACC-2, ACC-3}
        dsu.union("ACC-1", "ACC-2");
        dsu.union("ACC-2", "ACC-3");

        // Group 2: Legitimate accounts {ACC-4, ACC-5}
        dsu.union("ACC-4", "ACC-5");

        assertTrue(dsu.connected("ACC-1", "ACC-3"));
        assertTrue(dsu.connected("ACC-4", "ACC-5"));
        assertFalse(dsu.connected("ACC-1", "ACC-5"));

        assertEquals(3, dsu.getClusterSize("ACC-1"));
        assertEquals(3, dsu.getClusterSize("ACC-2"));
        assertEquals(3, dsu.getClusterSize("ACC-3"));
        assertEquals(2, dsu.getClusterSize("ACC-4"));

        Map<String, Set<String>> clusters = dsu.getAllClusters();
        assertEquals(2, clusters.size());
    }
}

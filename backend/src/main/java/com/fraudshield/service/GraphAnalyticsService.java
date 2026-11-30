package com.fraudshield.service;

import com.fraudshield.dto.GraphDtos.*;
import com.fraudshield.engine.graph.FinancialAccountGraph;
import com.fraudshield.engine.graph.GraphCycleDetector;
import com.fraudshield.engine.graph.GraphTraversal;
import com.fraudshield.entity.TransactionEntity;
import com.fraudshield.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
public class GraphAnalyticsService {

    private final FinancialAccountGraph inMemoryGraph;
    private final TransactionRepository transactionRepository;

    public GraphAnalyticsService(FinancialAccountGraph inMemoryGraph, TransactionRepository transactionRepository) {
        this.inMemoryGraph = inMemoryGraph;
        this.transactionRepository = transactionRepository;
    }

    public NetworkGraphResponse getNetworkGraph(String rootAccountId, int maxHops) {
        // If graph is empty in memory, hydrate from recent DB transactions
        if (inMemoryGraph.getVertexCount() == 0) {
            hydrateGraphFromDb();
        }

        String searchRoot = (rootAccountId != null && !rootAccountId.isBlank()) ? rootAccountId : findDefaultRoot();
        if (searchRoot == null) {
            return new NetworkGraphResponse(Collections.emptyList(), Collections.emptyList(), Collections.emptyList());
        }

        GraphTraversal.SubgraphNeighborhood neighborhood =
                GraphTraversal.exploreNeighborhood(inMemoryGraph, searchRoot, maxHops);

        List<GraphNode> nodes = new ArrayList<>();
        Map<String, Integer> txCounts = new HashMap<>();
        for (FinancialAccountGraph.TransferEdge edge : neighborhood.edges()) {
            txCounts.merge(edge.sourceAccount(), 1, Integer::sum);
            txCounts.merge(edge.targetAccount(), 1, Integer::sum);
        }

        for (String account : neighborhood.visitedAccounts()) {
            double score = account.toLowerCase().contains("mule") ? 85.0 : 15.0;
            String type = account.startsWith("MERCH") ? "MERCHANT" : (score > 60 ? "MULE" : "ACCOUNT");
            nodes.add(new GraphNode(account, account, type, score, txCounts.getOrDefault(account, 1)));
        }

        List<GraphEdge> edges = new ArrayList<>();
        for (int i = 0; i < neighborhood.edges().size(); i++) {
            FinancialAccountGraph.TransferEdge e = neighborhood.edges().get(i);
            edges.add(new GraphEdge(
                    "EDGE-" + i + "-" + e.transactionId(),
                    e.sourceAccount(),
                    e.targetAccount(),
                    e.amount(),
                    e.timestamp(),
                    e.transactionId()
            ));
        }

        // Check for cycle participation
        List<String> cycleAccounts = Collections.emptyList();
        Optional<GraphCycleDetector.CircularPattern> cycle =
                GraphCycleDetector.detectCycleForAccount(inMemoryGraph, searchRoot, 5, Duration.ofHours(24));
        if (cycle.isPresent()) {
            cycleAccounts = cycle.get().accountPath();
        }

        return new NetworkGraphResponse(nodes, edges, cycleAccounts);
    }

    private synchronized void hydrateGraphFromDb() {
        List<TransactionEntity> recent = transactionRepository.findAll();
        for (TransactionEntity tx : recent) {
            inMemoryGraph.addTransactionEdge(com.fraudshield.engine.model.Transaction.builder()
                    .transactionId(tx.getId())
                    .senderAccountId(tx.getSenderAccountId())
                    .receiverAccountId(tx.getReceiverAccountId())
                    .amount(tx.getAmount())
                    .currency(tx.getCurrency())
                    .timestamp(tx.getTimestamp())
                    .build());
        }
    }

    private String findDefaultRoot() {
        Set<String> vertices = inMemoryGraph.getAllVertices();
        return vertices.isEmpty() ? null : vertices.iterator().next();
    }
}

package com.fraudshield.engine.graph;

import java.io.Serializable;
import java.util.*;

/**
 * Traversal and connectivity algorithms on the FinancialAccountGraph:
 * - k-Hop BFS Neighborhood Exploration (Time: O(V + E), Space: O(V))
 * - Directed Path Tracing (DFS)
 * - Strongly Connected Components (SCC via Tarjan's / Kosaraju's)
 */
public class GraphTraversal implements Serializable {

    public record SubgraphNeighborhood(
            String rootAccount,
            int maxDepth,
            Set<String> visitedAccounts,
            List<FinancialAccountGraph.TransferEdge> edges
    ) {}

    /**
     * Explores k-hop neighborhood starting from rootAccount using Breadth-First Search.
     * Useful for fraud analysts investigating mule rings or blast radiuses.
     *
     * Time Complexity:  O(V_k + E_k) where V_k and E_k are nodes and edges within k hops.
     * Space Complexity: O(V_k) for the BFS queue and visited set.
     */
    public static SubgraphNeighborhood exploreNeighborhood(
            FinancialAccountGraph graph,
            String rootAccount,
            int maxHops
    ) {
        Set<String> visited = new LinkedHashSet<>();
        List<FinancialAccountGraph.TransferEdge> collectedEdges = new ArrayList<>();
        Queue<String> queue = new ArrayDeque<>();

        queue.add(rootAccount);
        visited.add(rootAccount);

        int currentDepth = 0;

        while (!queue.isEmpty() && currentDepth < maxHops) {
            int levelSize = queue.size();

            for (int i = 0; i < levelSize; i++) {
                String current = queue.poll();

                for (FinancialAccountGraph.TransferEdge edge : graph.getOutgoingEdges(current)) {
                    collectedEdges.add(edge);
                    String neighbor = edge.targetAccount();
                    if (visited.add(neighbor)) {
                        queue.add(neighbor);
                    }
                }

                // Also inspect incoming transfer sources (bidirectional neighborhood context)
                for (FinancialAccountGraph.TransferEdge edge : graph.getIncomingEdges(current)) {
                    collectedEdges.add(edge);
                    String source = edge.sourceAccount();
                    if (visited.add(source)) {
                        queue.add(source);
                    }
                }
            }
            currentDepth++;
        }

        return new SubgraphNeighborhood(rootAccount, maxHops, visited, collectedEdges);
    }

    /**
     * Computes Strongly Connected Components (SCC) using Kosaraju's Algorithm.
     * A set of accounts form an SCC if every account can reach every other account in the group.
     *
     * Time Complexity:  O(V + E) (Two DFS passes on G and G^rev)
     * Space Complexity: O(V) for stack and visited structures.
     */
    public static List<List<String>> findStronglyConnectedComponents(FinancialAccountGraph graph) {
        Set<String> allVertices = graph.getAllVertices();
        Set<String> visited = new HashSet<>();
        Deque<String> finishStack = new ArrayDeque<>();

        // Pass 1: DFS on original graph to fill finishStack
        for (String v : allVertices) {
            if (!visited.contains(v)) {
                dfsPass1(graph, v, visited, finishStack);
            }
        }

        // Pass 2: DFS on reverse graph in order of finish stack
        visited.clear();
        List<List<String>> sccList = new ArrayList<>();

        while (!finishStack.isEmpty()) {
            String v = finishStack.pop();
            if (!visited.contains(v)) {
                List<String> component = new ArrayList<>();
                dfsPass2(graph, v, visited, component);
                // We are especially interested in non-trivial SCCs (size >= 2),
                // but include all components
                sccList.add(component);
            }
        }

        return sccList;
    }

    private static void dfsPass1(
            FinancialAccountGraph graph,
            String u,
            Set<String> visited,
            Deque<String> finishStack
    ) {
        visited.add(u);
        for (FinancialAccountGraph.TransferEdge edge : graph.getOutgoingEdges(u)) {
            String neighbor = edge.targetAccount();
            if (!visited.contains(neighbor)) {
                dfsPass1(graph, neighbor, visited, finishStack);
            }
        }
        finishStack.push(u);
    }

    private static void dfsPass2(
            FinancialAccountGraph graph,
            String u,
            Set<String> visited,
            List<String> component
    ) {
        visited.add(u);
        component.add(u);
        // Follow reverse edges (G^rev)
        for (FinancialAccountGraph.TransferEdge edge : graph.getIncomingEdges(u)) {
            String source = edge.sourceAccount();
            if (!visited.contains(source)) {
                dfsPass2(graph, source, visited, component);
            }
        }
    }
}

package com.fraudshield.engine.graph;

import java.io.Serializable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ============================================================================
 * ALGORITHM 8: ACCOUNT RELATIONSHIP CLUSTERING (DISJOINT SET UNION / UNION-FIND)
 * ============================================================================
 * Time Complexity:
 *   - find(x) with Path Compression: Amortized O(alpha(N)) where alpha is the
 *     Inverse Ackermann Function (practically <= 4 for all astronomical N).
 *   - union(x, y) with Union by Rank: Amortized O(alpha(N)).
 *
 * Space Complexity:
 *   - O(N) where N is the number of accounts / entities.
 *
 * Theory & Architectural Context:
 * Disjoint Set Union models UNDIRECTED equivalence relations and entity clustering.
 * In anti-fraud operations:
 * - If Account A and Account B share Device D1, union(A, B).
 * - If Account B and Account C share IP Address IP1, union(B, C).
 * DSU instantly discovers that Accounts {A, B, C} form a single synthetic identity syndicate.
 *
 * Directed vs Undirected Distinction:
 * DSU operates on undirected connectivity. It answers: "Are accounts X and Y part
 * of the same connected network component?" It cannot determine the directed flow of funds
 * (which requires our directed FinancialAccountGraph and DFS cycle detectors).
 *
 * Limitation Documentation:
 * Standard Disjoint Set Union is an append-only / union-only data structure.
 * It DOES NOT support arbitrary dynamic edge deletions without maintaining full rollback
 * history (Persistence / Link-Cut Trees) or periodic batch reconstruction.
 */
public class DisjointSetUnion<T> implements Serializable {

    private final Map<T, T> parent = new ConcurrentHashMap<>();
    private final Map<T, Integer> rank = new ConcurrentHashMap<>();
    private final Map<T, Integer> clusterSize = new ConcurrentHashMap<>();

    /**
     * Initializes an element if not already tracked.
     */
    public synchronized void makeSet(T element) {
        if (!parent.containsKey(element)) {
            parent.put(element, element);
            rank.put(element, 0);
            clusterSize.put(element, 1);
        }
    }

    /**
     * Finds the canonical representative root of element with Path Compression.
     * Flattens the tree during lookup so subsequent calls are O(1).
     */
    public synchronized T find(T element) {
        makeSet(element);
        T root = element;
        while (!root.equals(parent.get(root))) {
            root = parent.get(root);
        }

        // Second pass: Path compression
        T curr = element;
        while (!curr.equals(root)) {
            T next = parent.get(curr);
            parent.put(curr, root);
            curr = next;
        }

        return root;
    }

    /**
     * Unions the sets containing elements x and y using Union by Rank.
     * Attaches the shallower tree under the root of the deeper tree to prevent tall branches.
     *
     * @return true if x and y were in different sets and are now merged; false if already in same set.
     */
    public synchronized boolean union(T x, T y) {
        T rootX = find(x);
        T rootY = find(y);

        if (rootX.equals(rootY)) {
            return false; // Already in the same cluster
        }

        int rankX = rank.get(rootX);
        int rankY = rank.get(rootY);
        int sizeX = clusterSize.get(rootX);
        int sizeY = clusterSize.get(rootY);

        if (rankX < rankY) {
            parent.put(rootX, rootY);
            clusterSize.put(rootY, sizeX + sizeY);
        } else if (rankX > rankY) {
            parent.put(rootY, rootX);
            clusterSize.put(rootX, sizeX + sizeY);
        } else {
            parent.put(rootY, rootX);
            rank.put(rootX, rankX + 1);
            clusterSize.put(rootX, sizeX + sizeY);
        }

        return true;
    }

    /**
     * Checks if two elements belong to the same connected cluster.
     */
    public synchronized boolean connected(T x, T y) {
        return find(x).equals(find(y));
    }

    /**
     * Returns the number of elements in the cluster containing element.
     */
    public synchronized int getClusterSize(T element) {
        T root = find(element);
        return clusterSize.getOrDefault(root, 1);
    }

    /**
     * Returns all clusters partitioned by their canonical root representative.
     */
    public synchronized Map<T, Set<T>> getAllClusters() {
        Map<T, Set<T>> clusters = new HashMap<>();
        for (T element : parent.keySet()) {
            T root = find(element);
            clusters.computeIfAbsent(root, k -> new HashSet<>()).add(element);
        }
        return clusters;
    }

    public synchronized int getTotalElements() {
        return parent.size();
    }

    public synchronized void clear() {
        parent.clear();
        rank.clear();
        clusterSize.clear();
    }
}

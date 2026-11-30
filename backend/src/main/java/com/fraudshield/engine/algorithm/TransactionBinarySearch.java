package com.fraudshield.engine.algorithm;

import com.fraudshield.engine.model.Transaction;

import java.io.Serializable;
import java.time.Instant;
import java.util.*;

/**
 * ============================================================================
 * ALGORITHM 12: HISTORICAL TRANSACTION SEARCHING (IN-MEMORY BINARY SEARCH)
 * ============================================================================
 * Time Complexity:
 *   - Binary Search exact or lower-bound: O(log N)
 *   - Range Query [t_start, t_end]: O(log N + K) where K is matching items.
 *
 * Space Complexity:
 *   - O(1) auxiliary space (operates directly over pre-sorted RandomAccess lists).
 *
 * In-Memory Binary Search vs Database Indexing (System Design & Interview Rationale):
 * 1. In-Memory Binary Search:
 *    - Operates on contiguous RAM (ArrayList / primitive arrays).
 *    - Sub-microsecond latency (< 500ns) leveraging CPU L1/L2/L3 cache lines.
 *    - Optimal for sliding-window rule evaluation inside the low-latency Kafka consumer.
 *    - Volatile: lost on JVM crash; memory bounded by JVM heap size.
 * 2. Database Indexing (PostgreSQL B-Tree):
 *    - Disk/SSD block-optimized with 8KB page alignment.
 *    - Concurrency-safe under MVCC (Multi-Version Concurrency Control) with Write-Ahead Logging (WAL).
 *    - Durable across restarts and scales to billions of transactions exceeding RAM.
 *    - Higher latency (1ms - 10ms) due to disk I/O, network sockets, and buffer cache locks.
 */
public class TransactionBinarySearch implements Serializable {

    /**
     * Finds the lower bound index: the first index where transaction timestamp >= target.
     * If all are smaller, returns list.size().
     * Time Complexity: O(log N).
     */
    public static int findLowerBoundTimestamp(List<Transaction> sortedList, Instant targetTimestamp) {
        if (sortedList == null || sortedList.isEmpty()) return 0;

        int low = 0;
        int high = sortedList.size() - 1;
        int result = sortedList.size();

        while (low <= high) {
            int mid = low + (high - low) / 2;
            Instant midTime = sortedList.get(mid).getTimestamp();

            if (!midTime.isBefore(targetTimestamp)) { // midTime >= targetTimestamp
                result = mid;
                high = mid - 1; // Search left
            } else {
                low = mid + 1; // Search right
            }
        }

        return result;
    }

    /**
     * Finds the upper bound index: the first index where transaction timestamp > target.
     * If none is greater, returns list.size().
     * Time Complexity: O(log N).
     */
    public static int findUpperBoundTimestamp(List<Transaction> sortedList, Instant targetTimestamp) {
        if (sortedList == null || sortedList.isEmpty()) return 0;

        int low = 0;
        int high = sortedList.size() - 1;
        int result = sortedList.size();

        while (low <= high) {
            int mid = low + (high - low) / 2;
            Instant midTime = sortedList.get(mid).getTimestamp();

            if (midTime.isAfter(targetTimestamp)) { // midTime > targetTimestamp
                result = mid;
                high = mid - 1; // Search left
            } else {
                low = mid + 1; // Search right
            }
        }

        return result;
    }

    /**
     * Extracts all transactions in the closed interval [startTime, endTime].
     * Time Complexity: O(log N + K) where K is number of items in range.
     */
    public static List<Transaction> findTransactionsInRange(
            List<Transaction> sortedList,
            Instant startTime,
            Instant endTime
    ) {
        if (sortedList == null || sortedList.isEmpty()) return Collections.emptyList();

        int startIdx = findLowerBoundTimestamp(sortedList, startTime);
        int endIdx = findUpperBoundTimestamp(sortedList, endTime);

        if (startIdx >= endIdx || startIdx >= sortedList.size()) {
            return Collections.emptyList();
        }

        return new ArrayList<>(sortedList.subList(startIdx, endIdx));
    }
}

package com.fraudshield.dto;

import java.io.Serializable;
import java.time.Instant;

public class SimulatorDtos {

    public record SimulatorConfig(
            int transactionsPerSecond,
            int totalTransactions,
            double fraudPercentage,
            String scenario, // ALL, NORMAL_ONLY, HIGH_VELOCITY, IMPOSSIBLE_TRAVEL, CIRCULAR_RING, CARD_TESTING, UNUSUAL_SPENDING
            long seed
    ) implements Serializable {}

    public record SimulatorStatus(
            String runId,
            boolean isRunning,
            boolean isPaused,
            int totalGenerated,
            int fraudGenerated,
            int currentTps,
            String activeScenario,
            Instant startedAt
    ) implements Serializable {}
}

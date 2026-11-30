package com.fraudshield.dto;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public class AnalyticsDtos {

    public record OverviewMetrics(
            long totalTransactions,
            long flaggedTransactions,
            long criticalRiskTransactions,
            double transactionsPerSecond,
            double averageLatencyMs,
            long openInvestigations,
            double fraudRatePercentage,
            Map<String, Long> riskDistribution,
            Map<String, Long> channelDistribution
    ) implements Serializable {}

    public record TrendPoint(
            String timeBucket,
            long totalCount,
            long flaggedCount,
            double averageRiskScore
    ) implements Serializable {}

    public record RiskyAccountDto(
            String accountId,
            double aggregateRiskScore,
            int flaggedTransactionCount,
            String lastIncidentTime
    ) implements Serializable {}
}

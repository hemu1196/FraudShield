package com.fraudshield.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class GraphDtos {

    public record GraphNode(
            String id,
            String label,
            String type, // ACCOUNT, MERCHANT, MULE
            double riskScore,
            int transactionCount
    ) implements Serializable {}

    public record GraphEdge(
            String id,
            String source,
            String target,
            BigDecimal amount,
            Instant timestamp,
            String transactionId
    ) implements Serializable {}

    public record NetworkGraphResponse(
            List<GraphNode> nodes,
            List<GraphEdge> edges,
            List<String> cycleAccounts
    ) implements Serializable {}
}

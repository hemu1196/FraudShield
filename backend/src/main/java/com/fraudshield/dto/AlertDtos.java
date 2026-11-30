package com.fraudshield.dto;

import java.io.Serializable;
import java.time.Instant;

public class AlertDtos {

    public record AlertResponse(
            String id,
            String transactionId,
            int riskScore,
            String severity,
            String status,
            String assignedTo,
            String triggerSummary,
            Instant createdAt,
            Instant resolvedAt
    ) implements Serializable {}

    public record AssignAlertRequest(
            String analystUsername
    ) implements Serializable {}

    public record ResolveAlertRequest(
            String resolutionReason,
            String resolutionStatus // RESOLVED, DISMISSED
    ) implements Serializable {}
}

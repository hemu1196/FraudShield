package com.fraudshield.dto;

import com.fraudshield.engine.model.TransactionChannel;
import com.fraudshield.engine.model.TransactionStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public class TransactionDtos {

    public record TransactionIngestRequest(
            String transactionId,
            @NotBlank(message = "Sender account ID is required") String senderAccountId,
            @NotBlank(message = "Receiver account ID is required") String receiverAccountId,
            String customerId,
            @NotNull @DecimalMin(value = "0.01", message = "Amount must be positive") BigDecimal amount,
            String currency,
            TransactionChannel channel,
            TransactionStatus status,
            String paymentMethod,
            String merchantId,
            String merchantCategory,
            String deviceId,
            String ipAddress,
            Double latitude,
            Double longitude,
            String city,
            String countryCode,
            Instant timestamp
    ) implements Serializable {}

    public record RuleHitSummary(
            String ruleId,
            String ruleName,
            int scoreContribution,
            String explanation,
            Map<String, Object> evidence
    ) implements Serializable {}

    public record TransactionResponse(
            String transactionId,
            String senderAccountId,
            String receiverAccountId,
            String customerId,
            BigDecimal amount,
            String currency,
            String channel,
            String status,
            String paymentMethod,
            String merchantId,
            String merchantCategory,
            String deviceId,
            String city,
            String countryCode,
            Instant timestamp,
            Integer riskScore,
            String riskClassification,
            String simulatedDecision,
            Double detectionLatencyMs,
            List<RuleHitSummary> ruleHits
    ) implements Serializable {}
}

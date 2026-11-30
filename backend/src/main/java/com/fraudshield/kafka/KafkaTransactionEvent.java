package com.fraudshield.kafka;

import com.fraudshield.dto.TransactionDtos.TransactionIngestRequest;
import java.io.Serializable;
import java.time.Instant;

public record KafkaTransactionEvent(
        String eventId,
        String eventType,
        Instant publishedAt,
        TransactionIngestRequest transaction
) implements Serializable {}

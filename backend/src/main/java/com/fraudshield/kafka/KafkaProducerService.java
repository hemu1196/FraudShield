package com.fraudshield.kafka;

import com.fraudshield.dto.TransactionDtos.TransactionIngestRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class KafkaProducerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaProducerService.class);
    public static final String TOPIC_INCOMING = "transactions.incoming";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaProducerService(@Autowired(required = false) KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishTransaction(TransactionIngestRequest request) {
        String eventId = UUID.randomUUID().toString();
        KafkaTransactionEvent event = new KafkaTransactionEvent(eventId, "TRANSACTION_SUBMITTED", Instant.now(), request);
        String partitionKey = request.senderAccountId();

        if (kafkaTemplate != null) {
            try {
                kafkaTemplate.send(TOPIC_INCOMING, partitionKey, event);
                log.info("Published transaction event {} to Kafka topic {} [key={}]", eventId, TOPIC_INCOMING, partitionKey);
            } catch (Exception ex) {
                log.warn("Kafka broker unreachable. Event will be processed via direct pipeline: {}", ex.getMessage());
            }
        }
    }
}

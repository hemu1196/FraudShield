package com.fraudshield.engine.scoring;

import com.fraudshield.engine.model.*;
import com.fraudshield.engine.rule.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Risk Scoring Engine & Anti-Double Counting Tests")
public class RiskScoringEngineTest {

    private RiskScoringEngine engine;
    private EvaluationContext context;

    @BeforeEach
    void setUp() {
        context = EvaluationContext.createDefault();
        engine = new RiskScoringEngine(List.of(
                new DuplicateTransactionRule(),
                new HighVelocityRule(),
                new UnusualSpendingRule(),
                new ImpossibleTravelRule(),
                new UnknownDeviceRule(),
                new CircularTransactionRule(),
                new CardTestingRule(),
                new AccountClusterRiskRule(),
                new HighRiskMerchantRule()
        ));
    }

    @Test
    @DisplayName("Legitimate transaction scores Low Risk and is approved")
    void testCleanTransaction() {
        Transaction tx = Transaction.builder()
                .transactionId("CLEAN-001")
                .senderAccountId("ACC-GOOD-1")
                .receiverAccountId("MERCH-GROCERY")
                .amount(25.50)
                .channel(TransactionChannel.POS)
                .location(GeoLocation.of(37.7749, -122.4194, "San Francisco", "US"))
                .deviceId("DEV-KNOWN-PHONE")
                .timestamp(Instant.now())
                .build();

        // Warm up customer device and profile
        context.getDeviceRegistry().recordDeviceUsage(tx.getCustomerId(), tx.getDeviceId(), Instant.now().minusSeconds(3600));

        FraudAssessmentResult result = engine.assess(tx, context);

        assertEquals(0, result.totalRiskScore());
        assertEquals(RiskClassification.LOW, result.riskCategory());
        assertEquals(SimulatedDecision.APPROVE, result.decision());
        assertFalse(result.isFlagged());
        assertTrue(result.matchedRules().isEmpty());
    }

    @Test
    @DisplayName("Correlated rules dampen score gracefully without overflowing 100")
    void testAntiDoubleCountingDampening() {
        // Trigger high velocity + duplicate
        Instant now = Instant.now();
        Transaction tx1 = Transaction.builder()
                .transactionId("ATTACK-001")
                .senderAccountId("ACC-BOT")
                .receiverAccountId("MERCH-X")
                .amount(50.00)
                .timestamp(now)
                .build();

        engine.assess(tx1, context);

        // Immediate identical transaction triggers duplicate (weight 85) + velocity
        Transaction tx2 = Transaction.builder()
                .transactionId("ATTACK-002")
                .senderAccountId("ACC-BOT")
                .receiverAccountId("MERCH-X")
                .amount(50.00)
                .timestamp(now.plusSeconds(1))
                .build();

        FraudAssessmentResult result = engine.assess(tx2, context);

        assertTrue(result.totalRiskScore() >= 80, "Score should be critical (>80)");
        assertTrue(result.totalRiskScore() <= 100, "Score must never exceed 100");
        assertEquals(RiskClassification.CRITICAL, result.riskCategory());
        assertEquals(SimulatedDecision.BLOCK_AND_INVESTIGATE, result.decision());
        assertTrue(result.isCritical());
    }
}

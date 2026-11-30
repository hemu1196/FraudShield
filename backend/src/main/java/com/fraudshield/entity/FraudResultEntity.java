package com.fraudshield.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "fraud_results")
public class FraudResultEntity implements Serializable {

    @Id
    @Column(name = "transaction_id", length = 64)
    private String transactionId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "transaction_id")
    private TransactionEntity transaction;

    @Column(name = "risk_score", nullable = false)
    private int riskScore;

    @Column(name = "risk_classification", nullable = false, length = 50)
    private String riskClassification;

    @Column(name = "simulated_decision", nullable = false, length = 50)
    private String simulatedDecision;

    @Column(name = "detection_latency_ms", nullable = false)
    private double detectionLatencyMs;

    @Column(name = "rule_config_version", nullable = false, length = 50)
    private String ruleConfigVersion;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public FraudResultEntity() {}

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public TransactionEntity getTransaction() { return transaction; }
    public void setTransaction(TransactionEntity transaction) { this.transaction = transaction; }
    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int riskScore) { this.riskScore = riskScore; }
    public String getRiskClassification() { return riskClassification; }
    public void setRiskClassification(String riskClassification) { this.riskClassification = riskClassification; }
    public String getSimulatedDecision() { return simulatedDecision; }
    public void setSimulatedDecision(String simulatedDecision) { this.simulatedDecision = simulatedDecision; }
    public double getDetectionLatencyMs() { return detectionLatencyMs; }
    public void setDetectionLatencyMs(double detectionLatencyMs) { this.detectionLatencyMs = detectionLatencyMs; }
    public String getRuleConfigVersion() { return ruleConfigVersion; }
    public void setRuleConfigVersion(String ruleConfigVersion) { this.ruleConfigVersion = ruleConfigVersion; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}

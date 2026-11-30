package com.fraudshield.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "simulation_runs")
public class SimulationRunEntity implements Serializable {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 50)
    private String status = "RUNNING"; // RUNNING, PAUSED, COMPLETED, STOPPED

    @Column(name = "total_transactions", nullable = false)
    private int totalTransactions = 0;

    @Column(name = "fraud_transactions", nullable = false)
    private int fraudTransactions = 0;

    @Column(name = "tps_target", nullable = false)
    private int tpsTarget = 50;

    @Column(name = "scenario_name", length = 100)
    private String scenarioName;

    @Column(name = "started_at", nullable = false, updatable = false)
    private Instant startedAt = Instant.now();

    @Column(name = "completed_at")
    private Instant completedAt;

    public SimulationRunEntity() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getTotalTransactions() { return totalTransactions; }
    public void setTotalTransactions(int totalTransactions) { this.totalTransactions = totalTransactions; }
    public int getFraudTransactions() { return fraudTransactions; }
    public void setFraudTransactions(int fraudTransactions) { this.fraudTransactions = fraudTransactions; }
    public int getTpsTarget() { return tpsTarget; }
    public void setTpsTarget(int tpsTarget) { this.tpsTarget = tpsTarget; }
    public String getScenarioName() { return scenarioName; }
    public void setScenarioName(String scenarioName) { this.scenarioName = scenarioName; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
}

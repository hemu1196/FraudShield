package com.fraudshield.simulator;

import com.fraudshield.dto.SimulatorDtos.*;
import com.fraudshield.dto.TransactionDtos.TransactionIngestRequest;
import com.fraudshield.entity.SimulationRunEntity;
import com.fraudshield.repository.SimulationRunRepository;
import com.fraudshield.service.TransactionProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class TransactionSimulatorService {

    private static final Logger log = LoggerFactory.getLogger(TransactionSimulatorService.class);

    private final TransactionProcessingService transactionProcessingService;
    private final SimulationRunRepository runRepository;

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private ScheduledFuture<?> simulationTask;

    private final AtomicBoolean isRunning = new AtomicBoolean(false);
    private final AtomicBoolean isPaused = new AtomicBoolean(false);
    private final AtomicInteger totalGenerated = new AtomicInteger(0);
    private final AtomicInteger fraudGenerated = new AtomicInteger(0);

    private String currentRunId = null;
    private String currentScenario = "ALL";
    private int currentTps = 20;
    private Instant startedAt = null;

    private TransactionScenarioGenerator generator = new TransactionScenarioGenerator(42);

    public TransactionSimulatorService(
            TransactionProcessingService transactionProcessingService,
            SimulationRunRepository runRepository
    ) {
        this.transactionProcessingService = transactionProcessingService;
        this.runRepository = runRepository;
    }

    public synchronized SimulatorStatus startSimulation(SimulatorConfig config) {
        if (isRunning.get()) {
            stopSimulation();
        }

        this.currentRunId = "SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.currentTps = Math.max(1, Math.min(config.transactionsPerSecond(), 200));
        this.currentScenario = config.scenario() != null ? config.scenario() : "ALL";
        this.generator = new TransactionScenarioGenerator(config.seed());
        this.totalGenerated.set(0);
        this.fraudGenerated.set(0);
        this.startedAt = Instant.now();
        this.isRunning.set(true);
        this.isPaused.set(false);

        SimulationRunEntity entity = new SimulationRunEntity();
        entity.setId(currentRunId);
        entity.setStatus("RUNNING");
        entity.setTpsTarget(currentTps);
        entity.setScenarioName(currentScenario);
        entity.setStartedAt(startedAt);
        runRepository.save(entity);

        long intervalMillis = Math.max(10, 1000 / currentTps);

        this.simulationTask = scheduler.scheduleAtFixedRate(() -> {
            if (!isRunning.get() || isPaused.get()) {
                return;
            }

            try {
                // Decide whether to produce a normal or fraud transaction
                double fraudChance = config.fraudPercentage() / 100.0;
                boolean isFraud = Math.random() < fraudChance;

                if (isFraud) {
                    injectRandomFraudScenario();
                } else {
                    TransactionIngestRequest normalTx = generator.generateNormalTransaction();
                    transactionProcessingService.processTransaction(normalTx);
                    totalGenerated.incrementAndGet();
                }

                // Check termination
                if (config.totalTransactions() > 0 && totalGenerated.get() >= config.totalTransactions()) {
                    stopSimulation();
                }
            } catch (Exception ex) {
                log.error("Error during simulation tick", ex);
            }
        }, 0, intervalMillis, TimeUnit.MILLISECONDS);

        return getStatus();
    }

    public synchronized void injectRandomFraudScenario() {
        int scenarioPick = (int) (Math.random() * 5);
        switch (scenarioPick) {
            case 0 -> {
                for (TransactionIngestRequest tx : generator.generateHighVelocityAttack()) {
                    transactionProcessingService.processTransaction(tx);
                    totalGenerated.incrementAndGet();
                    fraudGenerated.incrementAndGet();
                }
            }
            case 1 -> {
                for (TransactionIngestRequest tx : generator.generateImpossibleTravelAttack()) {
                    transactionProcessingService.processTransaction(tx);
                    totalGenerated.incrementAndGet();
                    fraudGenerated.incrementAndGet();
                }
            }
            case 2 -> {
                for (TransactionIngestRequest tx : generator.generateCircularRingAttack()) {
                    transactionProcessingService.processTransaction(tx);
                    totalGenerated.incrementAndGet();
                    fraudGenerated.incrementAndGet();
                }
            }
            case 3 -> {
                for (TransactionIngestRequest tx : generator.generateCardTestingAttack()) {
                    transactionProcessingService.processTransaction(tx);
                    totalGenerated.incrementAndGet();
                    fraudGenerated.incrementAndGet();
                }
            }
            default -> {
                TransactionIngestRequest tx = generator.generateUnusualSpendingSpike();
                transactionProcessingService.processTransaction(tx);
                totalGenerated.incrementAndGet();
                fraudGenerated.incrementAndGet();
            }
        }
    }

    public synchronized void injectScenario(String scenarioName) {
        String s = scenarioName.toUpperCase();
        switch (s) {
            case "VELOCITY" -> {
                for (TransactionIngestRequest tx : generator.generateHighVelocityAttack()) {
                    transactionProcessingService.processTransaction(tx);
                    totalGenerated.incrementAndGet();
                    fraudGenerated.incrementAndGet();
                }
            }
            case "TRAVEL" -> {
                for (TransactionIngestRequest tx : generator.generateImpossibleTravelAttack()) {
                    transactionProcessingService.processTransaction(tx);
                    totalGenerated.incrementAndGet();
                    fraudGenerated.incrementAndGet();
                }
            }
            case "CIRCULAR" -> {
                for (TransactionIngestRequest tx : generator.generateCircularRingAttack()) {
                    transactionProcessingService.processTransaction(tx);
                    totalGenerated.incrementAndGet();
                    fraudGenerated.incrementAndGet();
                }
            }
            case "CARD_TESTING" -> {
                for (TransactionIngestRequest tx : generator.generateCardTestingAttack()) {
                    transactionProcessingService.processTransaction(tx);
                    totalGenerated.incrementAndGet();
                    fraudGenerated.incrementAndGet();
                }
            }
            case "SPENDING" -> {
                TransactionIngestRequest tx = generator.generateUnusualSpendingSpike();
                transactionProcessingService.processTransaction(tx);
                totalGenerated.incrementAndGet();
                fraudGenerated.incrementAndGet();
            }
            default -> {
                TransactionIngestRequest tx = generator.generateNormalTransaction();
                transactionProcessingService.processTransaction(tx);
                totalGenerated.incrementAndGet();
            }
        }
    }

    public synchronized SimulatorStatus pauseSimulation() {
        isPaused.set(true);
        return getStatus();
    }

    public synchronized SimulatorStatus resumeSimulation() {
        isPaused.set(false);
        return getStatus();
    }

    public synchronized SimulatorStatus stopSimulation() {
        isRunning.set(false);
        isPaused.set(false);
        if (simulationTask != null) {
            simulationTask.cancel(false);
        }
        if (currentRunId != null) {
            runRepository.findById(currentRunId).ifPresent(r -> {
                r.setStatus("COMPLETED");
                r.setTotalTransactions(totalGenerated.get());
                r.setFraudTransactions(fraudGenerated.get());
                r.setCompletedAt(Instant.now());
                runRepository.save(r);
            });
        }
        return getStatus();
    }

    public SimulatorStatus getStatus() {
        return new SimulatorStatus(
                currentRunId != null ? currentRunId : "NONE",
                isRunning.get(),
                isPaused.get(),
                totalGenerated.get(),
                fraudGenerated.get(),
                isRunning.get() && !isPaused.get() ? currentTps : 0,
                currentScenario,
                startedAt
        );
    }
}

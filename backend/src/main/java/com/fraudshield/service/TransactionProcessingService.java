package com.fraudshield.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fraudshield.dto.TransactionDtos.*;
import com.fraudshield.engine.algorithm.TopKRiskyAccountsHeap;
import com.fraudshield.engine.model.*;
import com.fraudshield.engine.rule.EvaluationContext;
import com.fraudshield.engine.scoring.RiskScoringEngine;
import com.fraudshield.entity.FraudResultEntity;
import com.fraudshield.entity.FraudRuleHitEntity;
import com.fraudshield.entity.TransactionEntity;
import com.fraudshield.exception.ResourceNotFoundException;
import com.fraudshield.repository.FraudResultRepository;
import com.fraudshield.repository.FraudRuleHitRepository;
import com.fraudshield.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TransactionProcessingService {

    private final RiskScoringEngine scoringEngine;
    private final EvaluationContext evaluationContext;
    private final TopKRiskyAccountsHeap topKRiskyAccountsHeap;
    private final TransactionRepository transactionRepository;
    private final FraudResultRepository fraudResultRepository;
    private final FraudRuleHitRepository fraudRuleHitRepository;
    private final AlertService alertService;
    private final RealtimeNotificationService notificationService;
    private final ObjectMapper objectMapper;

    public TransactionProcessingService(
            RiskScoringEngine scoringEngine,
            EvaluationContext evaluationContext,
            TopKRiskyAccountsHeap topKRiskyAccountsHeap,
            TransactionRepository transactionRepository,
            FraudResultRepository fraudResultRepository,
            FraudRuleHitRepository fraudRuleHitRepository,
            AlertService alertService,
            RealtimeNotificationService notificationService,
            ObjectMapper objectMapper
    ) {
        this.scoringEngine = scoringEngine;
        this.evaluationContext = evaluationContext;
        this.topKRiskyAccountsHeap = topKRiskyAccountsHeap;
        this.transactionRepository = transactionRepository;
        this.fraudResultRepository = fraudResultRepository;
        this.fraudRuleHitRepository = fraudRuleHitRepository;
        this.alertService = alertService;
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public TransactionResponse processTransaction(TransactionIngestRequest request) {
        String txId = (request.transactionId() != null && !request.transactionId().isBlank())
                ? request.transactionId()
                : "TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Instant timestamp = request.timestamp() != null ? request.timestamp() : Instant.now();
        String customerId = (request.customerId() != null && !request.customerId().isBlank())
                ? request.customerId()
                : request.senderAccountId();

        GeoLocation location = (request.latitude() != null && request.longitude() != null)
                ? GeoLocation.of(request.latitude(), request.longitude(),
                        request.city() != null ? request.city() : "Unknown City",
                        request.countryCode() != null ? request.countryCode() : "US")
                : GeoLocation.unknown();

        Transaction domainTx = Transaction.builder()
                .transactionId(txId)
                .senderAccountId(request.senderAccountId())
                .receiverAccountId(request.receiverAccountId())
                .customerId(customerId)
                .amount(request.amount())
                .currency(request.currency() != null ? request.currency() : "USD")
                .channel(request.channel() != null ? request.channel() : TransactionChannel.ONLINE_WEB)
                .status(request.status() != null ? request.status() : TransactionStatus.SUCCESS)
                .paymentMethod(request.paymentMethod() != null ? request.paymentMethod() : "CARD")
                .merchantId(request.merchantId() != null ? request.merchantId() : "MERCH-DIRECT")
                .merchantCategory(request.merchantCategory() != null ? request.merchantCategory() : "GENERAL")
                .deviceId(request.deviceId() != null ? request.deviceId() : "DEV-WEB-DEFAULT")
                .ipAddress(request.ipAddress() != null ? request.ipAddress() : "127.0.0.1")
                .location(location)
                .timestamp(timestamp)
                .build();

        // 1. Core Java DSA Fraud Engine Scoring
        FraudAssessmentResult assessment = scoringEngine.assess(domainTx, evaluationContext);

        // 2. Persist Transaction Entity
        TransactionEntity txEntity = new TransactionEntity();
        txEntity.setId(domainTx.getTransactionId());
        txEntity.setSenderAccountId(domainTx.getSenderAccountId());
        txEntity.setReceiverAccountId(domainTx.getReceiverAccountId());
        txEntity.setCustomerId(domainTx.getCustomerId());
        txEntity.setMerchantId(domainTx.getMerchantId());
        txEntity.setAmount(domainTx.getAmount());
        txEntity.setCurrency(domainTx.getCurrency());
        txEntity.setChannel(domainTx.getChannel().name());
        txEntity.setStatus(domainTx.getStatus().name());
        txEntity.setPaymentMethod(domainTx.getPaymentMethod());
        txEntity.setDeviceId(domainTx.getDeviceId());
        txEntity.setIpAddress(domainTx.getIpAddress());
        txEntity.setLatitude(domainTx.getLocation().latitude());
        txEntity.setLongitude(domainTx.getLocation().longitude());
        txEntity.setCity(domainTx.getLocation().city());
        txEntity.setCountryCode(domainTx.getLocation().countryCode());
        txEntity.setBusinessPaymentKey(domainTx.getBusinessPaymentKey());
        txEntity.setTimestamp(domainTx.getTimestamp());
        txEntity.setCreatedAt(Instant.now());
        transactionRepository.save(txEntity);

        // 3. Persist Fraud Result Entity
        FraudResultEntity resultEntity = new FraudResultEntity();
        resultEntity.setTransaction(txEntity);
        resultEntity.setRiskScore(assessment.totalRiskScore());
        resultEntity.setRiskClassification(assessment.riskCategory().name());
        resultEntity.setSimulatedDecision(assessment.decision().name());
        resultEntity.setDetectionLatencyMs(assessment.detectionLatencyMillis());
        resultEntity.setRuleConfigVersion(assessment.ruleConfigVersion());
        resultEntity.setCreatedAt(Instant.now());
        fraudResultRepository.save(resultEntity);

        // 4. Persist Rule Hits
        List<RuleHitSummary> hitSummaries = new ArrayList<>();
        for (RuleHit hit : assessment.matchedRules()) {
            FraudRuleHitEntity hitEntity = new FraudRuleHitEntity();
            hitEntity.setTransactionId(domainTx.getTransactionId());
            hitEntity.setRuleId(hit.ruleId());
            hitEntity.setRuleName(hit.ruleName());
            hitEntity.setScoreContribution(hit.scoreContribution());
            hitEntity.setExplanation(hit.explanation());
            try {
                hitEntity.setEvidenceJson(objectMapper.writeValueAsString(hit.evidence()));
            } catch (Exception e) {
                hitEntity.setEvidenceJson("{}");
            }
            hitEntity.setExecutionTimeNanos(hit.executionTimeNanos());
            fraudRuleHitRepository.save(hitEntity);

            hitSummaries.add(new RuleHitSummary(
                    hit.ruleId(),
                    hit.ruleName(),
                    hit.scoreContribution(),
                    hit.explanation(),
                    hit.evidence()
            ));
        }

        // 5. Create Alert if Flagged (Risk Score >= 30)
        if (assessment.isFlagged()) {
            String summary = assessment.explanations().isEmpty() ? "Risk score threshold reached: " + assessment.totalRiskScore()
                    : assessment.explanations().get(0);
            alertService.createAlert(txId, assessment.totalRiskScore(), assessment.riskCategory().name(), summary);
        }

        // 6. Update Top-K Risky Accounts Heap
        topKRiskyAccountsHeap.updateAccountRisk(
                domainTx.getSenderAccountId(),
                assessment.totalRiskScore(),
                assessment.isFlagged()
        );

        // 7. Update Graph edge
        evaluationContext.getAccountGraph().addTransactionEdge(domainTx);

        // 8. Build Response DTO & Broadcast via WebSocket
        TransactionResponse response = new TransactionResponse(
                domainTx.getTransactionId(),
                domainTx.getSenderAccountId(),
                domainTx.getReceiverAccountId(),
                domainTx.getCustomerId(),
                domainTx.getAmount(),
                domainTx.getCurrency(),
                domainTx.getChannel().name(),
                domainTx.getStatus().name(),
                domainTx.getPaymentMethod(),
                domainTx.getMerchantId(),
                domainTx.getMerchantCategory(),
                domainTx.getDeviceId(),
                domainTx.getLocation().city(),
                domainTx.getLocation().countryCode(),
                domainTx.getTimestamp(),
                assessment.totalRiskScore(),
                assessment.riskCategory().name(),
                assessment.decision().name(),
                assessment.detectionLatencyMillis(),
                hitSummaries
        );

        notificationService.broadcastTransaction(response);
        return response;
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactions(Pageable pageable) {
        return transactionRepository.findAllByOrderByTimestampDesc(pageable).map(tx -> {
            FraudResultEntity res = fraudResultRepository.findById(tx.getId()).orElse(null);
            List<RuleHitSummary> hits = fraudRuleHitRepository.findByTransactionId(tx.getId()).stream()
                    .map(h -> new RuleHitSummary(h.getRuleId(), h.getRuleName(), h.getScoreContribution(), h.getExplanation(), Collections.emptyMap()))
                    .collect(Collectors.toList());

            return new TransactionResponse(
                    tx.getId(),
                    tx.getSenderAccountId(),
                    tx.getReceiverAccountId(),
                    tx.getCustomerId(),
                    tx.getAmount(),
                    tx.getCurrency(),
                    tx.getChannel(),
                    tx.getStatus(),
                    tx.getPaymentMethod(),
                    tx.getMerchantId(),
                    null,
                    tx.getDeviceId(),
                    tx.getCity(),
                    tx.getCountryCode(),
                    tx.getTimestamp(),
                    res != null ? res.getRiskScore() : 0,
                    res != null ? res.getRiskClassification() : "LOW",
                    res != null ? res.getSimulatedDecision() : "APPROVE",
                    res != null ? res.getDetectionLatencyMs() : 0.0,
                    hits
            );
        });
    }

    @Transactional(readOnly = true)
    public TransactionResponse getTransactionById(String id) {
        TransactionEntity tx = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + id));

        FraudResultEntity res = fraudResultRepository.findById(tx.getId()).orElse(null);
        List<RuleHitSummary> hits = fraudRuleHitRepository.findByTransactionId(tx.getId()).stream()
                .map(h -> new RuleHitSummary(h.getRuleId(), h.getRuleName(), h.getScoreContribution(), h.getExplanation(), Collections.emptyMap()))
                .collect(Collectors.toList());

        return new TransactionResponse(
                tx.getId(),
                tx.getSenderAccountId(),
                tx.getReceiverAccountId(),
                tx.getCustomerId(),
                tx.getAmount(),
                tx.getCurrency(),
                tx.getChannel(),
                tx.getStatus(),
                tx.getPaymentMethod(),
                tx.getMerchantId(),
                null,
                tx.getDeviceId(),
                tx.getCity(),
                tx.getCountryCode(),
                tx.getTimestamp(),
                res != null ? res.getRiskScore() : 0,
                res != null ? res.getRiskClassification() : "LOW",
                res != null ? res.getSimulatedDecision() : "APPROVE",
                res != null ? res.getDetectionLatencyMs() : 0.0,
                hits
        );
    }
}

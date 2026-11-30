package com.fraudshield.config;

import com.fraudshield.engine.algorithm.*;
import com.fraudshield.engine.graph.DisjointSetUnion;
import com.fraudshield.engine.graph.FinancialAccountGraph;
import com.fraudshield.engine.rule.*;
import com.fraudshield.engine.scoring.RiskScoringEngine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class FraudEngineConfig {

    @Bean
    public DuplicateDetector duplicateDetector() {
        return new DuplicateDetector();
    }

    @Bean
    public SlidingWindowVelocityEngine velocityEngine() {
        return new SlidingWindowVelocityEngine();
    }

    @Bean
    public DeviceFingerprintRegistry deviceRegistry() {
        return new DeviceFingerprintRegistry();
    }

    @Bean
    public FinancialAccountGraph accountGraph() {
        return new FinancialAccountGraph();
    }

    @Bean
    public CardTestingDetector cardTestingDetector() {
        return new CardTestingDetector();
    }

    @Bean
    public DisjointSetUnion<String> accountClusters() {
        return new DisjointSetUnion<>();
    }

    @Bean
    public TopKRiskyAccountsHeap topKRiskyAccountsHeap() {
        return new TopKRiskyAccountsHeap(10);
    }

    @Bean
    public EvaluationContext evaluationContext(
            DuplicateDetector duplicateDetector,
            SlidingWindowVelocityEngine velocityEngine,
            DeviceFingerprintRegistry deviceRegistry,
            FinancialAccountGraph accountGraph,
            CardTestingDetector cardTestingDetector,
            DisjointSetUnion<String> accountClusters
    ) {
        return new EvaluationContext(
                duplicateDetector,
                velocityEngine,
                deviceRegistry,
                accountGraph,
                cardTestingDetector,
                accountClusters
        );
    }

    @Bean
    public RiskScoringEngine riskScoringEngine() {
        List<FraudRule> defaultRules = List.of(
                new DuplicateTransactionRule(),
                new HighVelocityRule(),
                new UnusualSpendingRule(),
                new ImpossibleTravelRule(),
                new UnknownDeviceRule(),
                new CircularTransactionRule(),
                new CardTestingRule(),
                new AccountClusterRiskRule(),
                new HighRiskMerchantRule()
        );
        return new RiskScoringEngine(defaultRules);
    }
}

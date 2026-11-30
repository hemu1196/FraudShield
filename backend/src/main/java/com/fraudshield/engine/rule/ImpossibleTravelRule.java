package com.fraudshield.engine.rule;

import com.fraudshield.engine.algorithm.HaversineDistanceCalculator;
import com.fraudshield.engine.model.RuleHit;
import com.fraudshield.engine.model.Transaction;

import java.util.HashMap;
import java.util.Map;

/**
 * Flags physically impossible location changes between transactions.
 */
public class ImpossibleTravelRule implements FraudRule {

    private boolean enabled = true;
    private int weight = 75;
    private double speedThresholdKmh = 850.0;

    @Override
    public String getRuleId() { return "RULE-004"; }

    @Override
    public String getRuleName() { return "Impossible Travel Rule"; }

    @Override
    public String getDescription() {
        return "Calculates great-circle distance and implied velocity between consecutive locations.";
    }

    @Override
    public int getDefaultWeight() { return weight; }

    @Override
    public boolean isEnabled() { return enabled; }

    @Override
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    @Override
    public void setWeight(int weight) { this.weight = weight; }

    public void setSpeedThresholdKmh(double speed) { this.speedThresholdKmh = speed; }

    @Override
    public RuleHit evaluate(Transaction transaction, EvaluationContext context) {
        long start = System.nanoTime();

        if (!enabled) {
            return RuleHit.noMatch(getRuleId(), getRuleName(), System.nanoTime() - start);
        }

        Transaction prevTx = context.getLastPhysicalTransaction(transaction.getCustomerId());

        // Update last physical transaction for subsequent checks
        context.updateLastPhysicalTransaction(transaction.getCustomerId(), transaction);

        if (prevTx == null) {
            return RuleHit.noMatch(getRuleId(), getRuleName(), System.nanoTime() - start);
        }

        HaversineDistanceCalculator.TravelAssessment assessment =
                HaversineDistanceCalculator.assessTravel(prevTx, transaction, speedThresholdKmh);

        if (!assessment.isImpossibleTravel()) {
            return RuleHit.noMatch(getRuleId(), getRuleName(), System.nanoTime() - start);
        }

        Map<String, Object> evidence = new HashMap<>();
        evidence.put("distanceKm", assessment.distanceKm());
        evidence.put("timeDeltaHours", assessment.timeDeltaHours());
        evidence.put("impliedSpeedKmh", assessment.impliedSpeedKmh());
        evidence.put("speedThresholdKmh", assessment.speedThresholdKmh());
        evidence.put("prevLocation", prevTx.getLocation().city() + ", " + prevTx.getLocation().countryCode());
        evidence.put("currLocation", transaction.getLocation().city() + ", " + transaction.getLocation().countryCode());
        evidence.put("prevChannel", prevTx.getChannel().name());
        evidence.put("currChannel", transaction.getChannel().name());

        return RuleHit.match(
                getRuleId(),
                getRuleName(),
                weight,
                assessment.reason(),
                evidence,
                System.nanoTime() - start
        );
    }
}

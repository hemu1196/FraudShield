package com.fraudshield.engine.rule;

import com.fraudshield.engine.algorithm.DeviceFingerprintRegistry;
import com.fraudshield.engine.model.RuleHit;
import com.fraudshield.engine.model.Transaction;

import java.util.HashMap;
import java.util.Map;

/**
 * Flags transactions originating from unfamiliar or newly registered devices.
 */
public class UnknownDeviceRule implements FraudRule {

    private boolean enabled = true;
    private int weight = 35;

    @Override
    public String getRuleId() { return "RULE-005"; }

    @Override
    public String getRuleName() { return "Unknown Device Rule"; }

    @Override
    public String getDescription() {
        return "Checks customer device registry for unrecognized hardware fingerprints.";
    }

    @Override
    public int getDefaultWeight() { return weight; }

    @Override
    public boolean isEnabled() { return enabled; }

    @Override
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    @Override
    public void setWeight(int weight) { this.weight = weight; }

    @Override
    public RuleHit evaluate(Transaction transaction, EvaluationContext context) {
        long start = System.nanoTime();

        if (!enabled) {
            return RuleHit.noMatch(getRuleId(), getRuleName(), System.nanoTime() - start);
        }

        DeviceFingerprintRegistry.DeviceAssessment assessment =
                context.getDeviceRegistry().evaluateDevice(transaction.getCustomerId(), transaction.getDeviceId());

        if (assessment.isKnownDevice() || assessment.isFirstCustomerDevice()) {
            return RuleHit.noMatch(getRuleId(), getRuleName(), System.nanoTime() - start);
        }

        Map<String, Object> evidence = new HashMap<>();
        evidence.put("deviceId", transaction.getDeviceId());
        evidence.put("customerId", transaction.getCustomerId());
        evidence.put("isKnownDevice", false);

        return RuleHit.match(
                getRuleId(),
                getRuleName(),
                weight,
                assessment.explanation(),
                evidence,
                System.nanoTime() - start
        );
    }
}

package com.fraudshield.engine.algorithm;

import java.io.Serializable;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ============================================================================
 * ALGORITHM 5: UNKNOWN DEVICE DETECTION (HASH-BASED FINGERPRINT REGISTRY)
 * ============================================================================
 * Time Complexity:  O(1) average lookup and registration.
 * Space Complexity: O(C * D) where C is customers and D is known devices per customer.
 *
 * Maintains customer device trust baselines. New or unfamiliar devices contribute
 * to risk score when combined with other indicators (velocity, unusual amounts).
 */
public class DeviceFingerprintRegistry implements Serializable {

    public record DeviceMetadata(
            String deviceId,
            Instant firstSeen,
            Instant lastSeen,
            long usageCount
    ) implements Serializable {}

    public record DeviceAssessment(
            boolean isKnownDevice,
            boolean isFirstCustomerDevice,
            long previousUsageCount,
            String explanation
    ) {}

    // CustomerId -> (DeviceId -> DeviceMetadata)
    private final Map<String, Map<String, DeviceMetadata>> customerDevices = new ConcurrentHashMap<>();

    /**
     * Checks whether the device is known for the customer.
     * O(1) hash lookup.
     */
    public DeviceAssessment evaluateDevice(String customerId, String deviceId) {
        if (customerId == null || deviceId == null || deviceId.isBlank() || "DEV-UNKNOWN".equalsIgnoreCase(deviceId)) {
            return new DeviceAssessment(false, false, 0, "Missing or anonymous device fingerprint.");
        }

        Map<String, DeviceMetadata> devices = customerDevices.get(customerId);
        if (devices == null || devices.isEmpty()) {
            return new DeviceAssessment(false, true, 0, "New customer baseline: First registered device for customer " + customerId);
        }

        DeviceMetadata meta = devices.get(deviceId);
        if (meta == null) {
            return new DeviceAssessment(
                    false,
                    false,
                    0,
                    String.format("Unrecognized device '%s' for customer %s (customer has %d known device(s))",
                            deviceId, customerId, devices.size())
            );
        }

        return new DeviceAssessment(
                true,
                false,
                meta.usageCount(),
                String.format("Recognized device '%s' (used %d times, first seen: %s)",
                        deviceId, meta.usageCount(), meta.firstSeen())
        );
    }

    /**
     * Registers or updates device usage for a customer.
     * O(1) hash update.
     */
    public void recordDeviceUsage(String customerId, String deviceId, Instant timestamp) {
        if (customerId == null || deviceId == null || deviceId.isBlank() || "DEV-UNKNOWN".equalsIgnoreCase(deviceId)) {
            return;
        }

        customerDevices.compute(customerId, (k, existingMap) -> {
            Map<String, DeviceMetadata> map = existingMap != null ? existingMap : new ConcurrentHashMap<>();
            map.compute(deviceId, (dId, existingMeta) -> {
                if (existingMeta == null) {
                    return new DeviceMetadata(dId, timestamp, timestamp, 1L);
                } else {
                    return new DeviceMetadata(dId, existingMeta.firstSeen(), timestamp, existingMeta.usageCount() + 1);
                }
            });
            return map;
        });
    }

    public Set<String> getKnownDevices(String customerId) {
        Map<String, DeviceMetadata> map = customerDevices.get(customerId);
        return map != null ? map.keySet() : Set.of();
    }

    public void clear() {
        customerDevices.clear();
    }
}

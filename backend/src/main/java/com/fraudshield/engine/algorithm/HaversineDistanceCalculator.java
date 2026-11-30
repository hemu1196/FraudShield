package com.fraudshield.engine.algorithm;

import com.fraudshield.engine.model.GeoLocation;
import com.fraudshield.engine.model.Transaction;
import com.fraudshield.engine.model.TransactionChannel;

import java.time.Duration;

/**
 * ============================================================================
 * ALGORITHM 4: IMPOSSIBLE TRAVEL DETECTION (HAVERSINE DISTANCE & SPEED ANALYSIS)
 * ============================================================================
 * Time Complexity:  O(1) spherical trigonometric evaluation.
 * Space Complexity: O(1).
 *
 * Theory:
 * The Haversine formula determines the great-circle distance between two points
 * on a sphere given their longitudes and latitudes.
 * Earth mean radius R = 6371.0 km.
 *
 * Channel Awareness:
 * - Physical presence channels (POS, ATM) require human or plastic card proximity.
 *   An implied speed > 850 km/h between two physical swipes indicates card cloning.
 * - Virtual channels (ONLINE_WEB, API) may reflect VPNs, CDN edge routing, or cloud IPs;
 *   speed thresholds are adjusted or discounted accordingly to avoid false alarms.
 */
public class HaversineDistanceCalculator {

    public static final double EARTH_RADIUS_KM = 6371.0;
    public static final double DEFAULT_MAX_PHYSICAL_SPEED_KMH = 850.0; // Commercial aircraft cruise ceiling
    public static final double SUPERSONIC_IMPOSSIBLE_SPEED_KMH = 1200.0;

    public record TravelAssessment(
            boolean isImpossibleTravel,
            double distanceKm,
            double timeDeltaHours,
            double impliedSpeedKmh,
            double speedThresholdKmh,
            String reason
    ) {}

    /**
     * Calculates great-circle distance between two GeoLocations in kilometers.
     * O(1) arithmetic.
     */
    public static double calculateDistanceKm(GeoLocation loc1, GeoLocation loc2) {
        if (loc1 == null || loc2 == null || loc1.isUnknown() || loc2.isUnknown()) {
            return 0.0;
        }

        double lat1Rad = Math.toRadians(loc1.latitude());
        double lon1Rad = Math.toRadians(loc1.longitude());
        double lat2Rad = Math.toRadians(loc2.latitude());
        double lon2Rad = Math.toRadians(loc2.longitude());

        double deltaLat = lat2Rad - lat1Rad;
        double deltaLon = lon2Rad - lon1Rad;

        // Haversine formula
        double a = Math.sin(deltaLat / 2.0) * Math.sin(deltaLat / 2.0)
                + Math.cos(lat1Rad) * Math.cos(lat2Rad)
                * Math.sin(deltaLon / 2.0) * Math.sin(deltaLon / 2.0);

        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));

        return EARTH_RADIUS_KM * c;
    }

    /**
     * Evaluates whether travel between two consecutive transactions is physically impossible.
     *
     * @param prevTx Previous transaction
     * @param currTx Current transaction
     * @param maxAllowedSpeedKmh Speed threshold in km/h (e.g. 850.0)
     * @return TravelAssessment
     */
    public static TravelAssessment assessTravel(
            Transaction prevTx,
            Transaction currTx,
            double maxAllowedSpeedKmh
    ) {
        if (prevTx == null || currTx == null) {
            return new TravelAssessment(false, 0, 0, 0, maxAllowedSpeedKmh, "Insufficient transaction history.");
        }

        GeoLocation loc1 = prevTx.getLocation();
        GeoLocation loc2 = currTx.getLocation();

        if (loc1 == null || loc2 == null || loc1.isUnknown() || loc2.isUnknown()) {
            return new TravelAssessment(false, 0, 0, 0, maxAllowedSpeedKmh, "Unknown geolocation coordinates.");
        }

        double distanceKm = calculateDistanceKm(loc1, loc2);
        Duration timeDiff = Duration.between(prevTx.getTimestamp(), currTx.getTimestamp()).abs();
        double timeHours = timeDiff.toMillis() / (1000.0 * 3600.0);

        // Sub-second or identical location check
        if (distanceKm < 1.0) {
            return new TravelAssessment(false, distanceKm, timeHours, 0.0, maxAllowedSpeedKmh, "Same physical vicinity.");
        }

        // Avoid division by zero: if elapsed time is less than 5 seconds across distant locations
        if (timeHours < (5.0 / 3600.0)) {
            if (distanceKm > 50.0) {
                return new TravelAssessment(
                        true,
                        distanceKm,
                        timeHours,
                        99999.0,
                        maxAllowedSpeedKmh,
                        String.format("Teleportation anomaly: %.1f km jump in %d seconds between %s and %s.",
                                distanceKm, timeDiff.toSeconds(), loc1.city(), loc2.city())
                );
            }
            return new TravelAssessment(false, distanceKm, timeHours, 0.0, maxAllowedSpeedKmh, "Negligible time window.");
        }

        double impliedSpeed = distanceKm / timeHours;

        // Adjust threshold if both transactions are physical terminals (ATM/POS) vs online web/VPN
        boolean bothPhysical = prevTx.getChannel().isPhysicalTerminal() && currTx.getChannel().isPhysicalTerminal();
        double effectiveThreshold = bothPhysical ? maxAllowedSpeedKmh : maxAllowedSpeedKmh * 1.5;

        if (impliedSpeed > effectiveThreshold) {
            return new TravelAssessment(
                    true,
                    distanceKm,
                    timeHours,
                    impliedSpeed,
                    effectiveThreshold,
                    String.format("Impossible travel detected: Customer moved %.1f km from %s (%s) to %s (%s) in %.2f hours, implying %.1f km/h (threshold: %.1f km/h, channels: %s -> %s)",
                            distanceKm, loc1.city(), loc1.countryCode(), loc2.city(), loc2.countryCode(),
                            timeHours, impliedSpeed, effectiveThreshold, prevTx.getChannel(), currTx.getChannel())
            );
        }

        return new TravelAssessment(
                false,
                distanceKm,
                timeHours,
                impliedSpeed,
                effectiveThreshold,
                String.format("Plausible travel: %.1f km in %.2f hours (implied speed: %.1f km/h)", distanceKm, timeHours, impliedSpeed)
        );
    }
}

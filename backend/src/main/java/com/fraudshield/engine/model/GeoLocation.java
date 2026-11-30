package com.fraudshield.engine.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Geographic coordinate pair representing physical or IP-resolved location.
 */
public record GeoLocation(
        double latitude,
        double longitude,
        String city,
        String countryCode
) implements Serializable {

    public GeoLocation {
        if (latitude < -90.0 || latitude > 90.0) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90. Provided: " + latitude);
        }
        if (longitude < -180.0 || longitude > 180.0) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180. Provided: " + longitude);
        }
    }

    public static GeoLocation of(double lat, double lon, String city, String country) {
        return new GeoLocation(lat, lon, city, country);
    }

    public static GeoLocation unknown() {
        return new GeoLocation(0.0, 0.0, "UNKNOWN", "XX");
    }

    public boolean isUnknown() {
        return "UNKNOWN".equalsIgnoreCase(city) || (latitude == 0.0 && longitude == 0.0);
    }
}

package tech.hemantsharma.findmycab.driver.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record UpdateDriverLocationRequestDto(
        @NotNull(message = GEO_LATITUDE)
        @DecimalMin(value = "-90", message = GEO_LATITUDE)
        @DecimalMax(value = "90", message = GEO_LATITUDE)
        Double latitude,

        @NotNull(message = GEO_LONGITUDE)
        @DecimalMin(value = "-180", message = GEO_LONGITUDE)
        @DecimalMax(value = "180", message = GEO_LONGITUDE)
        Double longitude
) {
    private static final String GEO_LATITUDE = "Please provide a valid latitude, Latitude must be between -90 and 90";
    private static final String GEO_LONGITUDE = "Please provide a valid longitude, Longitude must be between -180 and 180";
}

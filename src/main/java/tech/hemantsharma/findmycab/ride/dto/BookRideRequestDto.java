package tech.hemantsharma.findmycab.ride.dto;

import jakarta.validation.constraints.*;
import tech.hemantsharma.findmycab.cab.CabType;

import java.util.UUID;

public record BookRideRequestDto(
        @NotNull(message = DRIVER_ID_VALIDATION_MESSAGE)
        @NotBlank(message = DRIVER_ID_VALIDATION_MESSAGE)
        UUID driverId,

        @NotNull(message = PICKUP_LATITUDE_VALIDATION_MESSAGE)
        @DecimalMin(value = "-90", message = PICKUP_LATITUDE_VALIDATION_MESSAGE)
        @DecimalMax(value = "90", message = PICKUP_LATITUDE_VALIDATION_MESSAGE)
        Double pickupLatitude,

        @NotNull(message = PICKUP_LONGITUDE_VALIDATION_MESSAGE)
        @DecimalMin(value = "-180", message = PICKUP_LONGITUDE_VALIDATION_MESSAGE)
        @DecimalMax(value = "180", message = PICKUP_LONGITUDE_VALIDATION_MESSAGE)
        Double pickupLongitude,

        @NotNull(message = DROPOFF_LATITUDE_VALIDATION_MESSAGE)
        @DecimalMin(value = "-90", message = DROPOFF_LATITUDE_VALIDATION_MESSAGE)
        @DecimalMax(value = "90", message = DROPOFF_LATITUDE_VALIDATION_MESSAGE)
        Double dropoffLatitude,

        @NotNull(message = DROPOFF_LONGITUDE_VALIDATION_MESSAGE)
        @DecimalMin(value = "-180", message = DROPOFF_LONGITUDE_VALIDATION_MESSAGE)
        @DecimalMax(value = "180", message = DROPOFF_LONGITUDE_VALIDATION_MESSAGE)
        Double dropoffLongitude,

        @NotBlank(message = CAB_TYPE_VALIDATION_MESSAGE)
        @Pattern(regexp = "MINI|SEDAN|SUV", message = CAB_TYPE_VALIDATION_MESSAGE)
        CabType cabType
) {
    private static final String DRIVER_ID_VALIDATION_MESSAGE = "driverId must be provided";
    private static final String PICKUP_LATITUDE_VALIDATION_MESSAGE = "pickupLatitude must be non-empty and between -90 and 90";
    private static final String PICKUP_LONGITUDE_VALIDATION_MESSAGE = "pickupLongitude must be non-empty and between -180 and 180";
    private static final String DROPOFF_LATITUDE_VALIDATION_MESSAGE = "dropoffLatitude must be non-empty and between -90 and 90";
    private static final String DROPOFF_LONGITUDE_VALIDATION_MESSAGE = "dropoffLongitude must be non-empty and between -180 and 180";
    private static final String CAB_TYPE_VALIDATION_MESSAGE = "cabType must be provided and chosen amongst [MINI, SEDAN, SUV]";
}

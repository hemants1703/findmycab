package tech.hemantsharma.findmycab.ride.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tech.hemantsharma.findmycab.cab.CabType;

import java.util.UUID;

public record BookRideRequestDto(
        @NotNull(message = USER_ID_ERROR_MESSAGE)
        UUID userId,

        @NotBlank(message = PICKUP_LOCATION_ERROR_MESSAGE)
        String pickupLocation,

        @NotBlank(message = DROP_LOCATION_ERROR_MESSAGE)
        String dropLocation,

        @NotNull(message = CAB_TYPE_ERROR_MESSAGE)
        CabType cabType
) {
    private static final String USER_ID_ERROR_MESSAGE = "userId cannot be blank";
    private static final String PICKUP_LOCATION_ERROR_MESSAGE = "pickupLocation cannot be blank";
    private static final String DROP_LOCATION_ERROR_MESSAGE = "dropLocation cannot be blank";
    private static final String CAB_TYPE_ERROR_MESSAGE = "cabType cannot be blank, It must be one of the following: ";
}

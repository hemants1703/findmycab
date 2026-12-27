package tech.hemantsharma.findmycab.ride.dto;

import tech.hemantsharma.findmycab.cab.CabType;
import tech.hemantsharma.findmycab.ride.model.Ride;
import tech.hemantsharma.findmycab.ride.state.RideStates;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RideResponseDto(
        UUID id,
        UUID riderId,
        UUID driverId,
        CabType cabType,
        BigDecimal distanceKm,
        BigDecimal fareAmount,
        BigDecimal surgeMultiplier,
        RideStates state,
        Instant createdAt
) {
    public RideResponseDto(Ride ride) {
        this(ride.getId(), ride.getUser().getId(), ride.getDriver().getId(),
                ride.getCabType(), ride.getDistanceKm(), ride.getFareAmount(),
                ride.getSurgeMultiplier(), ride.getState(), ride.getCreatedAt());
    }
}
package tech.hemantsharma.findmycab.ride.dto;

import java.math.BigDecimal;

public record FareEstimateResponseDto(
        BigDecimal fare,
        double distanceInKm,
        BigDecimal surgeMultiplier
) {}

package tech.hemantsharma.findmycab.driver.dto;

import tech.hemantsharma.findmycab.cab.CabType;
import tech.hemantsharma.findmycab.driver.DriverStatus;

import java.util.UUID;

public record DriverProfileResponseDto(
        UUID id,
        String vehicleNumber,
        CabType cabType,
        DriverStatus status
) {}

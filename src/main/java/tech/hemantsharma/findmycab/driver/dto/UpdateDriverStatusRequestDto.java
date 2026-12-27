package tech.hemantsharma.findmycab.driver.dto;

import jakarta.validation.constraints.NotNull;
import tech.hemantsharma.findmycab.driver.DriverStatus;

public record UpdateDriverStatusRequestDto(
        @NotNull(message = STATUS_MESSAGE)
        DriverStatus status
) {
    private static final String STATUS_MESSAGE = "Driver status can only be either " +
            "    OFFLINE,\n" +
            "    AVAILABLE,\n" +
            "    BUSY";
}

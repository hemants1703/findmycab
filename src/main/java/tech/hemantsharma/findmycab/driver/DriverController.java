package tech.hemantsharma.findmycab.driver;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tech.hemantsharma.findmycab.driver.dto.DriverLocationResponseDto;
import tech.hemantsharma.findmycab.driver.dto.UpdateDriverLocationRequestDto;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/drivers")
@RequiredArgsConstructor
public class DriverController {
    private final DriverGeoService driverGeoService;

    @PutMapping("/location")
    public ResponseEntity<DriverLocationResponseDto> updateDriverLocation(
            @RequestBody @Valid UpdateDriverLocationRequestDto updateDriverLocationRequestDto,
            Authentication authentication
    ) {
        UUID driverId = UUID.fromString(authentication.getName());
        return ResponseEntity.ok(driverGeoService.updateDriverLocation(driverId, updateDriverLocationRequestDto));
    }

    @PatchMapping("/offline")
    public ResponseEntity<DriverLocationResponseDto> updateDriverOffline(Authentication authentication) {
        UUID driverId = UUID.fromString(authentication.getName());
        return ResponseEntity.ok(driverGeoService.updateDriverToOffline(driverId));
    }
}

package tech.hemantsharma.findmycab.driver;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.hemantsharma.findmycab.driver.dto.DriverLocationResponseDto;
import tech.hemantsharma.findmycab.driver.dto.UpdateDriverLocationRequestDto;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/drivers")
@RequiredArgsConstructor
public class DriverController {
    private final DriverGeoService driverGeoService;

    @PutMapping("/{driverId}/location")
    public ResponseEntity<DriverLocationResponseDto> updateDriverLocation(
            @PathVariable("driverId")UUID driverId,
            @RequestBody @Valid UpdateDriverLocationRequestDto updateDriverLocationRequestDto
    ) {
        return ResponseEntity.ok(driverGeoService.updateDriverLocation(driverId, updateDriverLocationRequestDto));
    }

    @PatchMapping("/{driverId}/offline")
    public ResponseEntity<DriverLocationResponseDto> updateDriverOffline(@PathVariable("driverId")UUID driverId) {
        return ResponseEntity.ok(driverGeoService.updateDriverToOffline(driverId));
    }
}

package tech.hemantsharma.findmycab.driver;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.hemantsharma.findmycab.driver.dto.DriverLocationResponseDto;

import java.util.UUID;

@RestController("/api/v1/drivers")
@RequiredArgsConstructor
public class DriverController {
    private final DriverGeoService driverGeoService;

    @PutMapping("/{driverId}/location")
    public ResponseEntity<DriverLocationResponseDto> updateDriverLocation(@PathVariable("driverId")UUID driverId) {
        return ResponseEntity.ok(driverGeoService.updateDriverLocation(driverId));
    }

    @PatchMapping("/{driverId}/offline")
    public ResponseEntity<DriverLocationResponseDto> updateDriverOffline(@PathVariable("driverId")UUID driverId) {
        return ResponseEntity.ok(driverGeoService.updateDriverToOffline(driverId));
    }
}

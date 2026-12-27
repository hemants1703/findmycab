package tech.hemantsharma.findmycab.driver;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tech.hemantsharma.findmycab.driver.dto.DriverLocationResponseDto;
import tech.hemantsharma.findmycab.driver.dto.DriverProfileResponseDto;
import tech.hemantsharma.findmycab.driver.dto.UpdateDriverLocationRequestDto;
import tech.hemantsharma.findmycab.driver.dto.UpdateDriverStatusRequestDto;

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
        UUID userId = UUID.fromString(authentication.getName());
        return ResponseEntity.ok(driverGeoService.updateDriverLocation(userId, updateDriverLocationRequestDto));
    }

    @PatchMapping("/status")
    public ResponseEntity<DriverLocationResponseDto> updateDriverStatus(
            @Valid @RequestBody UpdateDriverStatusRequestDto updateDriverStatusRequestDto,
            Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        return ResponseEntity.ok(driverGeoService.updateDriverStatus(userId, updateDriverStatusRequestDto));
    }

    @GetMapping("/me")
    public ResponseEntity<DriverProfileResponseDto> getMyProfile(Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        return ResponseEntity.ok(driverGeoService.getDriverProfile(userId));
    }
}

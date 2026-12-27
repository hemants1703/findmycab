package tech.hemantsharma.findmycab.driver;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tech.hemantsharma.findmycab.driver.dto.DriverLocationResponseDto;
import tech.hemantsharma.findmycab.driver.dto.DriverProfileResponseDto;
import tech.hemantsharma.findmycab.driver.dto.UpdateDriverLocationRequestDto;
import tech.hemantsharma.findmycab.driver.dto.UpdateDriverStatusRequestDto;
import tech.hemantsharma.findmycab.driver.exception.DriverNotFoundException;
import tech.hemantsharma.findmycab.driver.exception.InvalidDriverLocationUpdateException;
import tech.hemantsharma.findmycab.driver.exception.InvalidDriverStatusUpdateException;
import tech.hemantsharma.findmycab.driver.model.Driver;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DriverGeoService {
    private final DriverRepository driverRepository;
    private final StringRedisTemplate stringRedisTemplate;
    private final String GEO_KEY = "drivers:geo:";

    public DriverLocationResponseDto updateDriverLocation(
            UUID userId,
            UpdateDriverLocationRequestDto updateDriverLocationRequestDto
    ) {
        Driver driver = driverRepository.findByUserId(userId)
                .orElseThrow(() -> new DriverNotFoundException(userId + " is an invalid Driver"));

        if (driver.getStatus() == DriverStatus.OFFLINE) {
            throw new InvalidDriverLocationUpdateException("Cannot update location in " + driver.getStatus() + " state. Set status to AVAILABLE first.");
        }

        // Longitude first because Redis uses GeoPoint which is (longitude, latitude)
        Point driversLocationAsPoint = new Point(updateDriverLocationRequestDto.longitude(), updateDriverLocationRequestDto.latitude());

        stringRedisTemplate.opsForGeo()
                .add(GEO_KEY + driver.getCabType().name(),
                        driversLocationAsPoint,
                        driver.getId().toString()
                );

        return new DriverLocationResponseDto("Driver location updated successfully");
    }

    // Transactional annotation is used to ensure that the updateDriverLocation method is executed as a single unit of work.
    // Meaning the PostgreSQL queries will run only when the entire method has completed it's work
    @Transactional
    public DriverLocationResponseDto updateDriverStatus(
            UUID userId,
            UpdateDriverStatusRequestDto updateDriverStatusRequestDto
    ) {
        Driver driver = driverRepository.findByUserId(userId)
                .orElseThrow(() -> new DriverNotFoundException(userId + " is an invalid Driver"));

        if (driver.getStatus() == DriverStatus.BUSY || updateDriverStatusRequestDto.status() == DriverStatus.BUSY) {
            throw new InvalidDriverStatusUpdateException("Drivers can only switch between AVAILABLE and OFFLINE, and not during a ride");
        }

        driver.setStatus(updateDriverStatusRequestDto.status());

        driverRepository.save(driver);

        if (updateDriverStatusRequestDto.status() == DriverStatus.OFFLINE) {
            stringRedisTemplate.opsForGeo()
                    .remove(GEO_KEY + driver.getCabType().name(), driver.getId().toString());
        }

        return new DriverLocationResponseDto("Driver location updated successfully");
    }

    public DriverProfileResponseDto getDriverProfile(UUID userId) {
        Driver driver = driverRepository.findByUserId(userId)
                .orElseThrow(() -> new DriverNotFoundException("No driver found for user: " + userId));

        return new DriverProfileResponseDto(
                driver.getId(), driver.getVehicleNumber(), driver.getCabType(), driver.getStatus());
    }
}

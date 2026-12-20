package tech.hemantsharma.findmycab.driver;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tech.hemantsharma.findmycab.driver.dto.DriverLocationResponseDto;
import tech.hemantsharma.findmycab.driver.dto.UpdateDriverLocationRequestDto;
import tech.hemantsharma.findmycab.driver.exception.DriverNotFoundException;
import tech.hemantsharma.findmycab.driver.exception.InvalidDriverLocationUpdateException;
import tech.hemantsharma.findmycab.driver.model.Driver;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DriverGeoService {
    private final DriverRepository driverRepository;
    private final StringRedisTemplate stringRedisTemplate;

    // Transactional annotation is used to ensure that the updateDriverLocation method is executed as a single unit of work.
    // Meaning the PostgreSQL queries will run only when the entire method has completed it's work
    @Transactional
    public DriverLocationResponseDto updateDriverLocation(
            UUID driverId,
            UpdateDriverLocationRequestDto updateDriverLocationRequestDto
    ) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new DriverNotFoundException(driverId + " is an invalid Driver"));

        if (driver.getStatus() == DriverStatus.BUSY) {
            throw new InvalidDriverLocationUpdateException("Cannot update location in "+ driver.getStatus() + " state");
        }

        // If the driver is offline, set it's status to available
        if (driver.getStatus() == DriverStatus.OFFLINE) {
            driver.setStatus(DriverStatus.AVAILABLE);
        }

        driverRepository.save(driver);

        // Longitude first because Redis uses GeoPoint which is (longitude, latitude)
        Point point = new Point(updateDriverLocationRequestDto.longitude(), updateDriverLocationRequestDto.latitude());

        stringRedisTemplate.opsForGeo().add("drivers:geo:" + driver.getCabType().name(),
                point,
                driverId.toString());

        return new DriverLocationResponseDto("Driver location updated successfully");
    }

    public DriverLocationResponseDto updateDriverToOffline(UUID driverId) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new DriverNotFoundException(driverId + " is an invalid Driver"));

        driver.setStatus(DriverStatus.OFFLINE);

        // TODO: Update Driver's status to offline in Database, delete it's Redis locations and send successful response to the client

        return new DriverLocationResponseDto("Driver location updated successfully");
    }
}

package tech.hemantsharma.findmycab.driver;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tech.hemantsharma.findmycab.driver.dto.DriverLocationResponseDto;
import tech.hemantsharma.findmycab.driver.exception.InvalidDriverException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DriverGeoService {
    private final DriverRepository driverRepository;

    public DriverLocationResponseDto updateDriverLocation(UUID driverId) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new InvalidDriverException(driverId + " is an invalid Driver"));

        // TODO: Update Driver's live location in Redis and send successful response to the client


        return new DriverLocationResponseDto("Driver location updated successfully");
    }

    public DriverLocationResponseDto updateDriverToOffline(UUID driverId) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new InvalidDriverException(driverId + " is an invalid Driver"));

        driver.setStatus(DriverStatus.OFFLINE);

        // TODO: Update Driver's status to offline in Database, delete it's Redis locations and send successful response to the client

        return new DriverLocationResponseDto("Driver location updated successfully");
    }
}

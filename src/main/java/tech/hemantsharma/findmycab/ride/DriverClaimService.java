package tech.hemantsharma.findmycab.ride;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tech.hemantsharma.findmycab.driver.DriverRepository;
import tech.hemantsharma.findmycab.driver.DriverStatus;
import tech.hemantsharma.findmycab.driver.exception.DriverNotFoundException;
import tech.hemantsharma.findmycab.driver.model.Driver;
import tech.hemantsharma.findmycab.ride.dto.FareEstimateRequestDto;
import tech.hemantsharma.findmycab.ride.dto.FareEstimateResponseDto;
import tech.hemantsharma.findmycab.ride.exception.RiderNotFoundException;
import tech.hemantsharma.findmycab.ride.model.Ride;
import tech.hemantsharma.findmycab.ride.state.RideStates;
import tech.hemantsharma.findmycab.user.UserRepository;
import tech.hemantsharma.findmycab.user.model.User;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DriverClaimService {
    private final UserRepository userRepository;
    private final DriverRepository driverRepository;
    private final RideRepository rideRepository;

    @Transactional
    public Optional<Ride> claimDriver(
            UUID driverId, UUID riderId,
            FareEstimateRequestDto fareEstimateRequestDto,
            FareEstimateResponseDto fareEstimateResponseDto
    ) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new DriverNotFoundException("Driver not found with id: " + driverId));

        if (driver.getStatus() != DriverStatus.AVAILABLE) {
            return Optional.empty();
        }

        User rider = userRepository.findById(riderId)
                .orElseThrow(() -> new RiderNotFoundException("Rider not found with id: " + riderId));

        driver.setStatus(DriverStatus.BUSY);
        driverRepository.saveAndFlush(driver); // version check happens here, before the ride insert

        Ride ride = new Ride(
                driver,
                rider,
                fareEstimateRequestDto.cabType(),
                fareEstimateRequestDto.pickupLatitude(),
                fareEstimateRequestDto.pickupLongitude(),
                fareEstimateRequestDto.dropoffLatitude(),
                fareEstimateRequestDto.dropoffLongitude(),
                BigDecimal.valueOf(fareEstimateResponseDto.distanceInKm()).setScale(2, RoundingMode.HALF_UP),
                fareEstimateResponseDto.fare(),
                fareEstimateResponseDto.surgeMultiplier(),
                RideStates.ACCEPTED
        );

        return Optional.of(rideRepository.save(ride));
    }
}

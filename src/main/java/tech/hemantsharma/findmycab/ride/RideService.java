package tech.hemantsharma.findmycab.ride;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tech.hemantsharma.findmycab.cab.Cab;
import tech.hemantsharma.findmycab.cab.CabFactory;
import tech.hemantsharma.findmycab.driver.DriverRepository;
import tech.hemantsharma.findmycab.driver.exception.DriverNotFoundException;
import tech.hemantsharma.findmycab.driver.model.Driver;
import tech.hemantsharma.findmycab.ride.dto.BookRideRequestDto;
import tech.hemantsharma.findmycab.ride.dto.FareEstimateRequestDto;
import tech.hemantsharma.findmycab.ride.dto.FareEstimateResponseDto;
import tech.hemantsharma.findmycab.ride.dto.TripResponseDto;
import tech.hemantsharma.findmycab.ride.exception.TripNotFoundException;
import tech.hemantsharma.findmycab.ride.model.Trip;
import tech.hemantsharma.findmycab.ride.pricing.HaversineDistanceComputer;
import tech.hemantsharma.findmycab.ride.pricing.PricingStrategy;
import tech.hemantsharma.findmycab.ride.pricing.RegularPricingStrategy;
import tech.hemantsharma.findmycab.ride.state.TripStates;
import tech.hemantsharma.findmycab.user.UserRepository;
import tech.hemantsharma.findmycab.user.exception.UserProfileNotFoundException;
import tech.hemantsharma.findmycab.user.model.User;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RideService {
    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final DriverRepository driverRepository;

    public FareEstimateResponseDto estimateFare(FareEstimateRequestDto fareEstimateRequestDto) {
        Cab cab = new CabFactory().createCab(fareEstimateRequestDto.cabType());

        PricingStrategy pricingStrategy = new RegularPricingStrategy();

        double distanceInKm = HaversineDistanceComputer.haversineKm(
                fareEstimateRequestDto.pickupLatitude(),
                fareEstimateRequestDto.pickupLongitude(),
                fareEstimateRequestDto.dropoffLatitude(),
                fareEstimateRequestDto.dropoffLongitude()
        );

        BigDecimal estimatedFare = pricingStrategy.calculatePrice(distanceInKm, cab);

        return new FareEstimateResponseDto(estimatedFare, distanceInKm);
    }

    public TripResponseDto bookRide(UUID userId, BookRideRequestDto bookRideRequestDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserProfileNotFoundException("User not found for userId: " + userId));

        Driver driver = driverRepository.findById(bookRideRequestDto.driverId())
                .orElseThrow(() -> new DriverNotFoundException("Driver not found for driverId: " + bookRideRequestDto.driverId()));

        FareEstimateResponseDto fareEstimateResponseDto = estimateFare(new FareEstimateRequestDto(
                bookRideRequestDto.pickupLatitude(),
                bookRideRequestDto.pickupLongitude(),
                bookRideRequestDto.dropoffLatitude(),
                bookRideRequestDto.dropoffLongitude(),
                bookRideRequestDto.cabType()
        ));

        Trip trip = new Trip(
                driver,
                user,
                bookRideRequestDto.pickupLatitude(),
                bookRideRequestDto.pickupLongitude(),
                bookRideRequestDto.dropoffLatitude(),
                bookRideRequestDto.dropoffLongitude(),
                fareEstimateResponseDto.distanceInKm(),
                fareEstimateResponseDto.fare().doubleValue(),
                1.0,
                TripStates.REQUESTED
        );

        return new TripResponseDto(trip);
    }

    public TripResponseDto getTrip(UUID tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new TripNotFoundException("Trip not found for tripId: " + tripId));

        return new TripResponseDto(trip);
    }
}

package tech.hemantsharma.findmycab.ride;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.geo.*;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.domain.geo.GeoReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.hemantsharma.findmycab.cab.Cab;
import tech.hemantsharma.findmycab.cab.CabFactory;
import tech.hemantsharma.findmycab.cab.CabType;
import tech.hemantsharma.findmycab.driver.DriverRepository;
import tech.hemantsharma.findmycab.driver.DriverStatus;
import tech.hemantsharma.findmycab.driver.exception.DriverNotFoundException;
import tech.hemantsharma.findmycab.driver.model.Driver;
import tech.hemantsharma.findmycab.ride.dto.BookRideRequestDto;
import tech.hemantsharma.findmycab.ride.dto.FareEstimateRequestDto;
import tech.hemantsharma.findmycab.ride.dto.FareEstimateResponseDto;
import tech.hemantsharma.findmycab.ride.dto.RideResponseDto;
import tech.hemantsharma.findmycab.ride.exception.RideNotFoundException;
import tech.hemantsharma.findmycab.ride.model.Ride;
import tech.hemantsharma.findmycab.ride.pricing.HaversineDistanceComputer;
import tech.hemantsharma.findmycab.ride.pricing.PricingStrategy;
import tech.hemantsharma.findmycab.ride.pricing.RegularPricingStrategy;
import tech.hemantsharma.findmycab.ride.pricing.SurgePricingStrategy;
import tech.hemantsharma.findmycab.ride.state.RideStateManager;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RideService {
    private final RideRepository rideRepository;
    private final StringRedisTemplate stringRedisTemplate;
    private final DriverRepository driverRepository;
    private final DemandService demandService;
    private final DriverClaimService driverClaimService;
    private final String GEO_KEY = "drivers:geo:";

    public FareEstimateResponseDto estimateFare(FareEstimateRequestDto fareEstimateRequestDto) {
        long demand = demandService.currentDemand(
                fareEstimateRequestDto.cabType(),
                fareEstimateRequestDto.pickupLatitude(),
                fareEstimateRequestDto.pickupLongitude()
        );

        int freeDrivers = findNearbyDrivers(
                fareEstimateRequestDto.pickupLatitude(),
                fareEstimateRequestDto.pickupLongitude(),
                3.0,
                10,
                fareEstimateRequestDto.cabType()
        ).size();

        return calculateFare(fareEstimateRequestDto, demand, freeDrivers);
    }

    public FareEstimateResponseDto calculateFare(FareEstimateRequestDto fareEstimateRequestDto, long demand, int freeDrivers) {
        boolean isSurge = demand >= 5 && demand >= 2L * Math.max(freeDrivers, 1);

        PricingStrategy pricingStrategy = isSurge ? new SurgePricingStrategy() : new RegularPricingStrategy();

        Cab cab = new CabFactory().createCab(fareEstimateRequestDto.cabType());
        double distanceInKm = HaversineDistanceComputer.haversineKm(
                fareEstimateRequestDto.pickupLatitude(),
                fareEstimateRequestDto.pickupLongitude(),
                fareEstimateRequestDto.dropoffLatitude(),
                fareEstimateRequestDto.dropoffLongitude()
        );

        BigDecimal estimatedFare = pricingStrategy.calculatePrice(distanceInKm, cab)
                .setScale(2, RoundingMode.HALF_UP);

        return new FareEstimateResponseDto(estimatedFare, distanceInKm, isSurge ? cab.getSurgeMultiplier() : BigDecimal.ONE);
    }

    public List<Driver> findNearbyDrivers(double latitude, double longitude, double radiusInKm, int limit, CabType cabType) {
        GeoReference<String> ref = GeoReference.fromCoordinate(new Point(longitude, latitude));
        Distance radius = new Distance(radiusInKm, Metrics.KILOMETERS);

//        Configuration to the Redis output for what is all that we require from it
        RedisGeoCommands.GeoSearchCommandArgs redisSearchRequirements = RedisGeoCommands.GeoSearchCommandArgs.newGeoSearchArgs()
                .includeDistance()
                .includeCoordinates()
                .sortAscending()
                .limit(limit);

        GeoResults<RedisGeoCommands.GeoLocation<String>> results = stringRedisTemplate.opsForGeo()
                .search(GEO_KEY + cabType.name(), ref, radius, redisSearchRequirements);

        if (results == null) {
            throw new DriverNotFoundException("No drivers found nearby");
        }

//        Since the GEO_KEY stores the ids of the Driver instead of their Entity, we only get the ids of Drivers
        List<UUID> ids = results.getContent().stream()
                .map(hit -> UUID.fromString(hit.getContent().getName()))
                .toList();

//        Creating a map of `ID: Driver`
        Map<UUID, Driver> driversById = driverRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Driver::getId, Function.identity()));

//        Cleaning the output, getting all the Drivers per ID and skipping stale Redis entries with no matching database row
        return ids.stream()
                .map(driversById::get)
                .filter(Objects::nonNull) // skips stale Redis entries with no matching database row
                .filter(driver -> driver.getStatus().equals(DriverStatus.AVAILABLE))
                .toList();
    }

    public RideResponseDto bookRide(UUID userId, BookRideRequestDto bookRideRequestDto) {
        long demand = demandService.recordRequest(
                bookRideRequestDto.cabType(),
                bookRideRequestDto.pickupLatitude(),
                bookRideRequestDto.pickupLongitude()
        );

        List<Driver> availableDriversNearby = findNearbyDrivers(
                bookRideRequestDto.pickupLatitude(),
                bookRideRequestDto.pickupLongitude(),
                3.0,
                10,
                bookRideRequestDto.cabType()
        );

        if (availableDriversNearby.isEmpty()) {
            throw new DriverNotFoundException("No drivers available nearby");
        }

        FareEstimateRequestDto fareEstimateRequestDto = new FareEstimateRequestDto(
                bookRideRequestDto.pickupLatitude(),
                bookRideRequestDto.pickupLongitude(),
                bookRideRequestDto.dropoffLatitude(),
                bookRideRequestDto.dropoffLongitude(),
                bookRideRequestDto.cabType()
        );

        FareEstimateResponseDto calculatedFare =
                calculateFare(fareEstimateRequestDto, demand, availableDriversNearby.size());

        for (Driver driver : availableDriversNearby) {      // nearest first
            try {
                Optional<Ride> ride = driverClaimService
                        .claimDriver(driver.getId(), userId, fareEstimateRequestDto, calculatedFare);

                if (ride.isPresent()) {
                    stringRedisTemplate.opsForGeo()
                            .remove(
                                    GEO_KEY + bookRideRequestDto.cabType().name(),
                                    driver.getId().toString()
                            );
                    return new RideResponseDto(ride.get());
                }
            } catch (OptimisticLockingFailureException e) {
                // another rider got this driver first, so try the next one

            }
        }

        throw new DriverNotFoundException("No drivers available nearby");
    }

//    We don't need to save() in @Transactional,
//    Hibernate will notice changes to objects it loaded and save them for us
    @Transactional
    public RideResponseDto startRide(UUID userId, UUID rideId) {
        Ride ride = findRide(rideId);

        if (!isDriver(ride, userId)) {
            throw new RideNotFoundException("Only drivers can start a ride.");
        }

        RideStateManager.from(ride.getState()).rideInProgress(ride);
        return new RideResponseDto(ride);
    }

    @Transactional
    public RideResponseDto completeRide(UUID userId, UUID rideId) {
        Ride ride = findRide(rideId);

        if (!isDriver(ride, userId)) {
            throw new RideNotFoundException("Only drivers can complete a ride.");
        }

        RideStateManager.from(ride.getState()).completeRide(ride);
        ride.getDriver().setStatus(DriverStatus.AVAILABLE);
        return new RideResponseDto(ride);
    }

    @Transactional
    public RideResponseDto cancelRide(UUID userId, UUID rideId) {
        Ride ride = findRide(rideId);

        if (!isRider(ride, userId) && !isDriver(ride, userId)) {
            throw new RideNotFoundException("Only riders and drivers can cancel a ride.");
        }

        RideStateManager.from(ride.getState()).cancelRide(ride);
        ride.getDriver().setStatus(DriverStatus.AVAILABLE);
        return new RideResponseDto(ride);
    }

    @Transactional(readOnly = true)
    public RideResponseDto getRide(UUID userId, UUID rideId) {
        Ride ride = findRide(rideId);

        if (!isRider(ride, userId) && !isDriver(ride, userId)) {
            throw new RideNotFoundException("Only riders and drivers can view a ride.");
        }

        return new RideResponseDto(ride);
    }

    @Transactional(readOnly = true)
    public Page<RideResponseDto> getRideHistory(UUID userId, Pageable pageable) {
        return rideRepository.findByUserIdOrDriverUserId(userId, userId, pageable)
                .map(RideResponseDto::new);
    }

    private Ride findRide(UUID rideId) {
        return rideRepository.findById(rideId)
                .orElseThrow(() -> new RideNotFoundException("Ride not found for rideId: " + rideId));
    }

    private boolean isRider(Ride ride, UUID userId) {
        return ride.getUser().getId().equals(userId);
    }

    private boolean isDriver(Ride ride, UUID userId) {
        return ride.getDriver().getUser().getId().equals(userId);
    }
}

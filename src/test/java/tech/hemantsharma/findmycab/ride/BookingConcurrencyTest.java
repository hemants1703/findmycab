package tech.hemantsharma.findmycab.ride;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tech.hemantsharma.findmycab.cab.CabType;
import tech.hemantsharma.findmycab.driver.DriverRepository;
import tech.hemantsharma.findmycab.driver.DriverStatus;
import tech.hemantsharma.findmycab.driver.exception.DriverNotFoundException;
import tech.hemantsharma.findmycab.driver.model.Driver;
import tech.hemantsharma.findmycab.ride.dto.BookRideRequestDto;
import tech.hemantsharma.findmycab.user.UserRepository;
import tech.hemantsharma.findmycab.user.UserType;
import tech.hemantsharma.findmycab.user.model.User;

import java.util.List;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(properties =
        "app.jwt.secret=dGVzdC1vbmx5LXNlY3JldC1rZXktZm9yLWp3dC10ZXN0cy0xMjM0NTY=")
class BookingConcurrencyTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Container
    @ServiceConnection(name = "redis")
    static GenericContainer<?> redis =
            new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);

    @Autowired RideService rideService;
    @Autowired
    UserRepository userRepository;
    @Autowired
    DriverRepository driverRepository;
    @Autowired RideRepository rideRepository;
    @Autowired
    StringRedisTemplate redisTemplate;

    @Test
    void onlyOneOfTwentyRidersGetsTheDriver() {
        User driverUser = userRepository.save(
                new User("Raju Das", "raju@test.com", "hash", UserType.DRIVER));
        Driver driver = driverRepository.save(
                new Driver(driverUser, "WB02AB1234", CabType.SEDAN, DriverStatus.AVAILABLE));
        redisTemplate.opsForGeo().add("drivers:geo:SEDAN",
                new Point(88.4220, 22.5713), driver.getId().toString());

        List<UUID> riderIds = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            riderIds.add(userRepository.save(
                    new User("Rider " + i, "rider" + i + "@test.com", "hash", UserType.RIDER)).getId());
        }

        BookRideRequestDto request = new BookRideRequestDto(
                22.5726, 88.4310, 22.5830, 88.3426, CabType.SEDAN);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger booked = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();

        try (ExecutorService pool = Executors.newFixedThreadPool(20)) {
            for (UUID riderId : riderIds) {
                pool.submit(() -> {
                    start.await();               // everyone waits here
                    try {
                        rideService.bookRide(riderId, request);
                        booked.incrementAndGet();
                    } catch (DriverNotFoundException e) {
                        rejected.incrementAndGet();
                    }
                    return null;
                });
            }
            start.countDown();                   // everyone goes at once
        }                                        // waits for all 20 to finish

        assertThat(booked.get()).isEqualTo(1);
        assertThat(rejected.get()).isEqualTo(19);
        assertThat(rideRepository.count()).isEqualTo(1);
        assertThat(driverRepository.findById(driver.getId()).orElseThrow().getStatus())
                .isEqualTo(DriverStatus.BUSY);
    }
}
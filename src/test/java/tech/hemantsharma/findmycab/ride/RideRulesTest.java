package tech.hemantsharma.findmycab.ride;

import org.junit.jupiter.api.Test;
import tech.hemantsharma.findmycab.cab.CabType;
import tech.hemantsharma.findmycab.ride.dto.FareEstimateRequestDto;
import tech.hemantsharma.findmycab.ride.exception.InvalidRideState;
import tech.hemantsharma.findmycab.ride.model.Ride;
import tech.hemantsharma.findmycab.ride.state.RideStateManager;
import tech.hemantsharma.findmycab.ride.state.RideStates;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RideRulesTest {
    private final RideService rideService = new RideService(null, null, null, null, null);
    private final FareEstimateRequestDto trip = new FareEstimateRequestDto(
            22.5726, 88.4310, 22.6547, 88.4467, CabType.SEDAN);

    @Test
    void usesRegularFareWhenDemandIsLow() {
        assertThat(rideService.calculateFare(trip, 4, 1).fare()).isEqualByComparingTo("171.24");
    }

    @Test
    void usesSurgeFareWhenDemandIsHigh() {
        assertThat(rideService.calculateFare(trip, 6, 1).fare()).isEqualByComparingTo("282.49");
    }

    @Test
    void completedRideCannotBeCancelled() {
        Ride ride = new Ride(null, null, CabType.SEDAN, 0, 0, 0, 0,
                BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, RideStates.COMPLETED);

        assertThatThrownBy(() -> RideStateManager.from(ride.getState()).cancelRide(ride))
                .isInstanceOf(InvalidRideState.class);
    }
}

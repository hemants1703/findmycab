package tech.hemantsharma.findmycab.ride.state;

import tech.hemantsharma.findmycab.ride.model.Ride;

public class InProgressState implements RideState {
    @Override
    public void completeRide(Ride ride) {
        ride.setState(RideStates.COMPLETED);
    }
}

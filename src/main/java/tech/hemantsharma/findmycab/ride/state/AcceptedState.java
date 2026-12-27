package tech.hemantsharma.findmycab.ride.state;

import tech.hemantsharma.findmycab.ride.model.Ride;

public class AcceptedState implements RideState {
    @Override
    public void rideInProgress(Ride ride) {
        ride.setState(RideStates.IN_PROGRESS);
    }

    @Override
    public void cancelRide(Ride ride) {
        ride.setState(RideStates.CANCELLED);
    }
}

package tech.hemantsharma.findmycab.ride.state;

import tech.hemantsharma.findmycab.ride.exception.InvalidRideState;
import tech.hemantsharma.findmycab.ride.model.Ride;

public interface RideState {
    public default void rideInProgress(Ride ride) {
        throw new InvalidRideState("Cannot start a ride that is " + ride.getState());
    }

    public default void completeRide(Ride ride) {
        throw new InvalidRideState("Cannot complete a ride that is " + ride.getState());
    }

    public default void cancelRide(Ride ride) {
        throw new InvalidRideState("Cannot cancel a ride that is " + ride.getState());
    }
}

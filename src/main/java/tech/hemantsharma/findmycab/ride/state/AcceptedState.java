package tech.hemantsharma.findmycab.ride.state;

import tech.hemantsharma.findmycab.ride.model.Trip;

public class AcceptedState implements TripState {
    @Override
    public void tripInProgress(Trip trip) {
        trip.setState(TripStates.IN_PROGRESS);
    }

    @Override
    public void cancelTrip(Trip trip) {
        trip.setState(TripStates.CANCELLED);
    }
}

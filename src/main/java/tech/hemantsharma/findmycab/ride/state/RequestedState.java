package tech.hemantsharma.findmycab.ride.state;

import tech.hemantsharma.findmycab.ride.model.Trip;

public class RequestedState implements TripState {
    @Override
    public void acceptTrip(Trip trip) {
        trip.setState(TripStates.ACCEPTED);
    }

    @Override
    public void cancelTrip(Trip trip) {
        trip.setState(TripStates.CANCELLED);
    }
}

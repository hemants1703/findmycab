package tech.hemantsharma.findmycab.ride.state;

import tech.hemantsharma.findmycab.ride.model.Trip;

public class InProgressState implements TripState {
    @Override
    public void completeTrip(Trip trip) {
        trip.setState(TripStates.COMPLETED);
    }

    @Override
    public void cancelTrip(Trip trip) {
        trip.setState(TripStates.CANCELLED);
    }
}

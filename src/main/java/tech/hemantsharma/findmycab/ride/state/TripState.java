package tech.hemantsharma.findmycab.ride.state;

import tech.hemantsharma.findmycab.ride.model.Trip;

public interface TripState {
    public default void requestTrip(Trip trip) {
        System.err.println("Cannot move in : " + getClass().getSimpleName() + " state");
    }

    public default void acceptTrip(Trip trip) {
        System.err.println("Cannot move in : " + getClass().getSimpleName() + " state");
    }

    public default void tripInProgress(Trip trip) {
        System.err.println("Cannot move in : " + getClass().getSimpleName() + " state");
    }

    public default void completeTrip(Trip trip) {
        System.err.println("Cannot move in : " + getClass().getSimpleName() + " state");
    }

    public default void cancelTrip(Trip trip) {
        System.err.println("Cannot move in : " + getClass().getSimpleName() + " state");
    }
}

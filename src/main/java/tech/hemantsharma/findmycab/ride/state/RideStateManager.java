package tech.hemantsharma.findmycab.ride.state;

import tech.hemantsharma.findmycab.ride.exception.InvalidRideState;

public class RideStateManager {
    public static RideState from(RideStates state) {
        return switch (state) {
            case ACCEPTED -> new AcceptedState();
            case IN_PROGRESS -> new InProgressState();
            case COMPLETED -> new CompletedState();
            case CANCELLED -> new CancelledState();
        };
    }
}

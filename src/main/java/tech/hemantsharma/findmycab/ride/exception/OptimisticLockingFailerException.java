package tech.hemantsharma.findmycab.ride.exception;

public class OptimisticLockingFailerException extends RuntimeException {
    public OptimisticLockingFailerException(String message) {
        super(message);
    }
}

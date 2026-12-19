package tech.hemantsharma.findmycab.auth.exception;

public class InvalidUserCreationRequest extends RuntimeException {
    public InvalidUserCreationRequest(String message) {
        super(message);
    }
}

package tech.hemantsharma.findmycab.common;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tech.hemantsharma.findmycab.auth.exception.InvalidCredentialsException;
import tech.hemantsharma.findmycab.auth.exception.InvalidUserCreationRequest;
import tech.hemantsharma.findmycab.driver.exception.DriverNotFoundException;
import tech.hemantsharma.findmycab.driver.exception.InvalidDriverLocationUpdateException;
import tech.hemantsharma.findmycab.driver.exception.InvalidDriverStatusUpdateException;
import tech.hemantsharma.findmycab.driver.exception.NoDriverAvailableException;
import tech.hemantsharma.findmycab.ride.exception.InvalidRideState;
import tech.hemantsharma.findmycab.ride.exception.OptimisticLockingFailerException;
import tech.hemantsharma.findmycab.ride.exception.RideNotFoundException;
import tech.hemantsharma.findmycab.ride.exception.RiderNotFoundException;
import tech.hemantsharma.findmycab.user.exception.UserProfileNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler extends RuntimeException {
    @ExceptionHandler(InvalidUserCreationRequest.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidUserCreationRequest(
            InvalidUserCreationRequest invalidUserCreationRequest,
            HttpServletRequest httpServletRequest
    ) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

        return ResponseEntity
                .status(httpStatus)
                .body(
                        ApiErrorResponse.of(
                                httpStatus,
                                invalidUserCreationRequest.getMessage(),
                                httpServletRequest
                        )
                );
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidCredentialsException(
            InvalidCredentialsException invalidCredentialsException,
            HttpServletRequest httpServletRequest
    ) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

        return ResponseEntity
                .status(httpStatus)
                .body(
                        ApiErrorResponse.of(
                                httpStatus,
                                invalidCredentialsException.getMessage(),
                                httpServletRequest
                        )
                );
    }

    @ExceptionHandler(DriverNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidDriverException(
            DriverNotFoundException driverNotFoundException,
            HttpServletRequest httpServletRequest
    ) {
        HttpStatus httpStatus = HttpStatus.NOT_FOUND;

        return ResponseEntity
                .status(httpStatus)
                .body(
                        ApiErrorResponse.of(
                                httpStatus,
                                driverNotFoundException.getMessage(),
                                httpServletRequest
                        )
                );
    }

    @ExceptionHandler(UserProfileNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleUserProfileNotFoundException(
            UserProfileNotFoundException userProfileNotFoundException,
            HttpServletRequest httpServletRequest
    ) {
        HttpStatus httpStatus = HttpStatus.NOT_FOUND;

        return ResponseEntity
                .status(httpStatus)
                .body(
                        ApiErrorResponse.of(
                                httpStatus,
                                userProfileNotFoundException.getMessage(),
                                httpServletRequest
                        )
                );
    }

    @ExceptionHandler(InvalidRideState.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidRideState(
            InvalidRideState invalidRideState,
            HttpServletRequest httpServletRequest
    ) {
        HttpStatus httpStatus = HttpStatus.CONFLICT;

        return ResponseEntity
                .status(httpStatus)
                .body(
                        ApiErrorResponse.of(
                                httpStatus,
                                invalidRideState.getMessage(),
                                httpServletRequest
                        )
                );
    }

    @ExceptionHandler(InvalidDriverLocationUpdateException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidDriverLocationUpdateException(
            InvalidDriverLocationUpdateException invalidDriverLocationUpdateException,
            HttpServletRequest httpServletRequest
    ) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

        return ResponseEntity
                .status(httpStatus)
                .body(
                        ApiErrorResponse.of(
                                httpStatus,
                                invalidDriverLocationUpdateException.getMessage(),
                                httpServletRequest
                        )
                );
    }

    @ExceptionHandler(InvalidDriverStatusUpdateException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidDriverStatusUpdateException(
            InvalidDriverStatusUpdateException invalidDriverStatusUpdateException,
            HttpServletRequest httpServletRequest
    ) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

        return ResponseEntity
                .status(httpStatus)
                .body(
                        ApiErrorResponse.of(
                                httpStatus,
                                invalidDriverStatusUpdateException.getMessage(),
                                httpServletRequest
                        )
                );
    }

    @ExceptionHandler(RideNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleRideNotFoundException(
            RideNotFoundException rideNotFoundException,
            HttpServletRequest httpServletRequest
    ) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

        return ResponseEntity
                .status(httpStatus)
                .body(
                        ApiErrorResponse.of(
                                httpStatus,
                                rideNotFoundException.getMessage(),
                                httpServletRequest
                        )
                );
    }

    @ExceptionHandler(NoDriverAvailableException.class)
    public ResponseEntity<ApiErrorResponse> handleNoDriverAvailableException(
            NoDriverAvailableException noDriverAvailableException,
            HttpServletRequest httpServletRequest
    ) {
        HttpStatus httpStatus = HttpStatus.NOT_FOUND;

        return ResponseEntity.status(httpStatus)
                .body(
                        ApiErrorResponse.of(
                                httpStatus,
                                noDriverAvailableException.getMessage(),
                                httpServletRequest
                        )
                );
    }

    @ExceptionHandler(OptimisticLockingFailerException.class)
    public ResponseEntity<ApiErrorResponse> handleOptimisticLockingFailerException(
            OptimisticLockingFailerException optimisticLockingFailerException,
            HttpServletRequest httpServletRequest
    ) {
        HttpStatus httpStatus = HttpStatus.NOT_FOUND;

        return ResponseEntity.status(httpStatus)
                .body(
                        ApiErrorResponse.of(
                                httpStatus,
                                optimisticLockingFailerException.getMessage(),
                                httpServletRequest
                        )
                );
    }

    @ExceptionHandler(RiderNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleRiderNotFoundException(
            RiderNotFoundException riderNotFoundException,
            HttpServletRequest httpServletRequest
    ) {
        HttpStatus httpStatus = HttpStatus.NOT_FOUND;

        return ResponseEntity.status(httpStatus)
                .body(
                        ApiErrorResponse.of(
                                httpStatus,
                                riderNotFoundException.getMessage(),
                                httpServletRequest
                        )
                );
    }
}

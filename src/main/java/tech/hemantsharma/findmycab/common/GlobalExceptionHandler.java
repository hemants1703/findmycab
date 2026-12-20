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
import tech.hemantsharma.findmycab.ride.exception.InvalidTripState;
import tech.hemantsharma.findmycab.ride.exception.TripNotFoundException;
import tech.hemantsharma.findmycab.user.exception.UserProfileNotFoundException;

import java.time.Instant;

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
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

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

    @ExceptionHandler(InvalidTripState.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidTripState(
            InvalidTripState invalidTripState,
            HttpServletRequest httpServletRequest
    ) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

        return ResponseEntity
                .status(httpStatus)
                .body(
                        ApiErrorResponse.of(
                                httpStatus,
                                invalidTripState.getMessage(),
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

    @ExceptionHandler(TripNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleTripNotFoundException(
            TripNotFoundException tripNotFoundException,
            HttpServletRequest httpServletRequest
    ) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

        return ResponseEntity
                .status(httpStatus)
                .body(
                        ApiErrorResponse.of(
                                httpStatus,
                                tripNotFoundException.getMessage(),
                                httpServletRequest
                        )
                );
    }
}

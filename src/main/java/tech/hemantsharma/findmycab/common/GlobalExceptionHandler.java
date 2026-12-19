package tech.hemantsharma.findmycab.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tech.hemantsharma.findmycab.auth.exception.InvalidCredentialsException;
import tech.hemantsharma.findmycab.auth.exception.InvalidUserCreationRequest;
import tech.hemantsharma.findmycab.driver.exception.InvalidDriverException;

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

    @ExceptionHandler(InvalidDriverException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidDriverException(
            InvalidDriverException invalidDriverException,
            HttpServletRequest httpServletRequest
    ) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

        return ResponseEntity
                .status(httpStatus)
                .body(
                        ApiErrorResponse.of(
                                httpStatus,
                                invalidDriverException.getMessage(),
                                httpServletRequest
                        )
                );
    }
}

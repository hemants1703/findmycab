package tech.hemantsharma.findmycab.ride;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tech.hemantsharma.findmycab.ride.dto.BookRideRequestDto;
import tech.hemantsharma.findmycab.ride.dto.FareEstimateRequestDto;
import tech.hemantsharma.findmycab.ride.dto.FareEstimateResponseDto;
import tech.hemantsharma.findmycab.ride.dto.TripResponseDto;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rides")
@RequiredArgsConstructor
public class RideController {
    private final RideService rideService;

    @GetMapping("/estimate")
    public ResponseEntity<FareEstimateResponseDto> estimateFare(@Valid @RequestBody FareEstimateRequestDto fareEstimateRequestDto) {
        return ResponseEntity.ok(rideService.estimateFare(fareEstimateRequestDto));
    }

    @PostMapping("/book")
    public ResponseEntity<TripResponseDto> bookRide(
            @Valid @RequestBody BookRideRequestDto bookRideRequestDto,
            Authentication authentication
    ) {
        UUID userId = UUID.fromString(authentication.getName());
        return ResponseEntity.ok(rideService.bookRide(userId, bookRideRequestDto));
    }

    @GetMapping("/{tripId}")
    public ResponseEntity<TripResponseDto> getTrip(@PathVariable UUID tripId) {
        return ResponseEntity.ok(rideService.getTrip(tripId));
    }
}

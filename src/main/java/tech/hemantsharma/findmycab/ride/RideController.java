package tech.hemantsharma.findmycab.ride;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tech.hemantsharma.findmycab.ride.dto.BookRideRequestDto;
import tech.hemantsharma.findmycab.ride.dto.FareEstimateRequestDto;
import tech.hemantsharma.findmycab.ride.dto.FareEstimateResponseDto;
import tech.hemantsharma.findmycab.ride.dto.RideResponseDto;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rides")
@RequiredArgsConstructor
public class RideController {
    private final RideService rideService;

    @GetMapping("/estimate")
    public ResponseEntity<FareEstimateResponseDto> estimateFare(
            @Valid @ModelAttribute FareEstimateRequestDto fareEstimateRequestDto
    ) {
        return ResponseEntity.ok(rideService.estimateFare(fareEstimateRequestDto));
    }

    @PostMapping("/book")
    public ResponseEntity<RideResponseDto> bookRide(
            @Valid @RequestBody BookRideRequestDto bookRideRequestDto,
            Authentication authentication
    ) {
        return ResponseEntity.ok(rideService.bookRide(userId(authentication), bookRideRequestDto));
    }

    @PatchMapping("/{rideId}/start")
    public ResponseEntity<RideResponseDto> startRide(@PathVariable UUID rideId, Authentication authentication) {
        return ResponseEntity.ok(rideService.startRide(userId(authentication), rideId));
    }

    @PatchMapping("/{rideId}/complete")
    public ResponseEntity<RideResponseDto> completeRide(@PathVariable UUID rideId, Authentication authentication) {
        return ResponseEntity.ok(rideService.completeRide(userId(authentication), rideId));
    }

    @PatchMapping("/{rideId}/cancel")
    public ResponseEntity<RideResponseDto> cancelRide(@PathVariable UUID rideId, Authentication authentication) {
        return ResponseEntity.ok(rideService.cancelRide(userId(authentication), rideId));
    }

    @GetMapping("/history")
    public ResponseEntity<PagedModel<RideResponseDto>> getRideHistory(
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication authentication
    ) {
        return ResponseEntity.ok(new PagedModel<>(rideService.getRideHistory(userId(authentication), pageable)));
    }

    @GetMapping("/{rideId}")
    public ResponseEntity<RideResponseDto> getRide(@PathVariable UUID rideId, Authentication authentication) {
        return ResponseEntity.ok(rideService.getRide(userId(authentication), rideId));
    }

    private UUID userId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}

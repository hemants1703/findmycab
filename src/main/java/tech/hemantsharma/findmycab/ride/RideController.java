package tech.hemantsharma.findmycab.ride;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.hemantsharma.findmycab.ride.dto.FareEstimateRequestDto;
import tech.hemantsharma.findmycab.ride.dto.FareEstimateResponseDto;

@RestController
@RequestMapping("/api/v1/rides")
@RequiredArgsConstructor
public class RideController {
    private final RideService rideService;

    @GetMapping("/fare-estimate")
    public ResponseEntity<FareEstimateResponseDto> estimateFare(@Valid @RequestBody FareEstimateRequestDto fareEstimateRequestDto) {
        return ResponseEntity.ok(rideService.estimateFare(fareEstimateRequestDto));
    }
}

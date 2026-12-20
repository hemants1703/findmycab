package tech.hemantsharma.findmycab.ride;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tech.hemantsharma.findmycab.cab.Cab;
import tech.hemantsharma.findmycab.cab.CabFactory;
import tech.hemantsharma.findmycab.ride.dto.FareEstimateRequestDto;
import tech.hemantsharma.findmycab.ride.dto.FareEstimateResponseDto;
import tech.hemantsharma.findmycab.ride.pricing.HaversineDistanceComputer;
import tech.hemantsharma.findmycab.ride.pricing.PricingStrategy;
import tech.hemantsharma.findmycab.ride.pricing.RegularPricingStrategy;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class RideService {
    private final TripRepository tripRepository;

    public FareEstimateResponseDto estimateFare(FareEstimateRequestDto fareEstimateRequestDto) {
        Cab cab = new CabFactory().createCab(fareEstimateRequestDto.cabType());

        PricingStrategy pricingStrategy = new RegularPricingStrategy();

        BigDecimal estimatedFare = pricingStrategy.calculatePrice(HaversineDistanceComputer.haversineKm(
                fareEstimateRequestDto.pickupLatitude(),
                fareEstimateRequestDto.pickupLongitude(),
                fareEstimateRequestDto.dropoffLatitude(),
                fareEstimateRequestDto.dropoffLongitude()
        ), cab);

        return new FareEstimateResponseDto(estimatedFare);
    }
}

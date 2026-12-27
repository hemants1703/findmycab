package tech.hemantsharma.findmycab.ride.pricing;

import tech.hemantsharma.findmycab.cab.Cab;

import java.math.BigDecimal;

public class SurgePricingStrategy implements PricingStrategy {
    @Override
    public BigDecimal calculatePrice(double distanceInKm, Cab cab) {
        return new BigDecimal(cab.getBaseFare())
                .add(cab.getFarePerKm()
                        .multiply(new BigDecimal(distanceInKm))
                        .multiply(cab.getSurgeMultiplier()));
    }
}

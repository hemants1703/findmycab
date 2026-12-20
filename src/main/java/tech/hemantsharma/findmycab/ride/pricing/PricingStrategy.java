package tech.hemantsharma.findmycab.ride.pricing;

import tech.hemantsharma.findmycab.cab.Cab;

import java.math.BigDecimal;

public interface PricingStrategy {
    public BigDecimal calculatePrice(double distanceInKm, Cab cab);
}

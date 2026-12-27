package tech.hemantsharma.findmycab.cab;

import java.math.BigDecimal;

public class SuvCab implements Cab {
    @Override
    public double getBaseFare() {
        return 90;
    }

    @Override
    public BigDecimal getFarePerKm() {
        return new BigDecimal(15);
    }

    @Override
    public BigDecimal getSurgeMultiplier() {
        return new BigDecimal("2.5");
    }

    @Override
    public CabType getCabType() {
        return CabType.SUV;
    }
}

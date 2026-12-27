package tech.hemantsharma.findmycab.cab;

import java.math.BigDecimal;

public class SedanCab implements Cab {
    @Override
    public double getBaseFare() {
        return 60;
    }

    @Override
    public BigDecimal getFarePerKm() {
        return new BigDecimal(12);
    }

    @Override
    public BigDecimal getSurgeMultiplier() {
        return new BigDecimal("2.0");
    }

    @Override
    public CabType getCabType() {
        return CabType.SEDAN;
    }
}

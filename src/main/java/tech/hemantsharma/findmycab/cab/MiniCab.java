package tech.hemantsharma.findmycab.cab;

import java.math.BigDecimal;

public class MiniCab implements Cab {
    @Override
    public double getBaseFare() {
        return 40;
    }

    @Override
    public BigDecimal getFarePerKm() {
        return new BigDecimal(10);
    }

    @Override
    public BigDecimal getSurgeMultiplier() {
        return new BigDecimal("1.5");
    }

    @Override
    public CabType getCabType() {
        return CabType.MINI;
    }
}

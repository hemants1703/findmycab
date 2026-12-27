package tech.hemantsharma.findmycab.cab;

import java.math.BigDecimal;

public interface Cab {
    public CabType getCabType();
    public double getBaseFare();
    public BigDecimal getFarePerKm();
    public BigDecimal getSurgeMultiplier();
}

package tech.hemantsharma.findmycab.cab;

public class CabFactory {
    public Cab createCab(CabType cabType) {
        return switch (cabType) {
            case CabType.MINI -> new MiniCab();
            case CabType.SEDAN -> new SedanCab();
            case CabType.SUV -> new SuvCab();
        };
    }
}

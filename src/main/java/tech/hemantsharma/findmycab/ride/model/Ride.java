package tech.hemantsharma.findmycab.ride.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import tech.hemantsharma.findmycab.cab.CabType;
import tech.hemantsharma.findmycab.driver.model.Driver;
import tech.hemantsharma.findmycab.ride.state.RideStates;
import tech.hemantsharma.findmycab.user.model.User;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rides")
@Getter
@EqualsAndHashCode
@ToString
@NoArgsConstructor
public class Ride {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter(AccessLevel.NONE)
    private UUID id;

    @Version
    private Long version;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rider_id", referencedColumnName = "id", nullable = false)
    private User user;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "driver_id", referencedColumnName = "id")
    private Driver driver;

    @Enumerated(EnumType.STRING)
    @Column(name = "cab_type", nullable = false)
    private CabType cabType;

    @Column(name = "pickup_latitude", nullable = false)
    private double pickupLatitude;

    @Column(name = "pickup_longitude", nullable = false)
    private double pickupLongitude;

    @Column(name = "drop_latitude", nullable = false)
    private double dropoffLatitude;

    @Column(name = "drop_longitude", nullable = false)
    private double dropoffLongitude;

    @Column(name = "distance_km", nullable = false)
    private BigDecimal distanceKm;

    @Column(name = "fare_amount", nullable = false)
    private BigDecimal fareAmount;

    @Column(name = "surge_multiplier", nullable = false)
    private BigDecimal surgeMultiplier;

    @Enumerated(EnumType.STRING)
    @Column(name = "state", nullable = false)
    @Setter
    private RideStates state;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Ride(Driver driver, User user, CabType cabType, double pickupLatitude, double pickupLongitude, double dropoffLatitude, double dropoffLongitude, BigDecimal distanceKm, BigDecimal fareAmount, BigDecimal surgeMultiplier, RideStates state) {
        this.driver = driver;
        this.user = user;
        this.cabType = cabType;
        this.pickupLatitude = pickupLatitude;
        this.pickupLongitude = pickupLongitude;
        this.dropoffLatitude = dropoffLatitude;
        this.dropoffLongitude = dropoffLongitude;
        this.distanceKm = distanceKm;
        this.fareAmount = fareAmount;
        this.surgeMultiplier = surgeMultiplier;
        this.state = state;
    }
}

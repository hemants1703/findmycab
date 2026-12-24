package tech.hemantsharma.findmycab.trip.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import tech.hemantsharma.findmycab.driver.model.Driver;
import tech.hemantsharma.findmycab.trip.state.TripStates;
import tech.hemantsharma.findmycab.user.model.User;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "trips")
@Getter
@Setter
@EqualsAndHashCode
@ToString
@NoArgsConstructor
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter(AccessLevel.NONE)
    private UUID id;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rider_id", referencedColumnName = "id", nullable = false)
    @Setter(AccessLevel.NONE)
    private User user;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "driver_id", referencedColumnName = "id")
    @Setter(AccessLevel.NONE)
    private Driver driver;

    @Column(name = "pickup_lat", nullable = false)
    private double pickupLatitude;

    @Column(name = "pickup_long", nullable = false)
    private double pickupLongitude;

    @Column(name = "drop_lat", nullable = false)
    private double dropoffLatitude;

    @Column(name = "drop_long", nullable = false)
    private double dropoffLongitude;

    @Column(name = "distance_km", nullable = false)
    private double distanceKm;

    @Column(name = "fare_amount", nullable = false)
    private double fareAmount;

    @Column(name = "surge_multiplier", nullable = false)
    private double surgeMultiplier;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "state", nullable = false)
    private TripStates state = TripStates.REQUESTED;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    @Setter(AccessLevel.NONE)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    @Setter(AccessLevel.NONE)
    private Instant updatedAt;

    public Trip(Driver driver, User user, double pickupLatitude, double pickupLongitude, double dropoffLatitude, double dropoffLongitude, double distanceKm, double fareAmount, double surgeMultiplier, TripStates state) {
        this.driver = driver;
        this.user = user;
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

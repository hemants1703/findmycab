package tech.hemantsharma.findmycab.driver.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.context.annotation.Configuration;
import tech.hemantsharma.findmycab.cab.CabType;
import tech.hemantsharma.findmycab.driver.DriverStatus;
import tech.hemantsharma.findmycab.trip.model.Trip;
import tech.hemantsharma.findmycab.user.model.User;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "drivers")
@Getter
@Setter
@EqualsAndHashCode
@ToString
@NoArgsConstructor
public class Driver {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter(AccessLevel.NONE)
    private UUID id;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToOne(fetch = FetchType.LAZY) // Don't fetch eagerly the User table row for the Driver until explicitly needed
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false, unique = true)
    @Setter(AccessLevel.NONE)
    private User user;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "driver", cascade = CascadeType.DETACH)
    @Setter(AccessLevel.NONE)
    private List<Trip> trip;

    @Column(name = "vehicle_number", nullable = false)
    private String vehicleNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "cab_type", nullable = true)
    private CabType cabType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DriverStatus status;

    @Version // Hibernate manages this value
    @Enumerated(EnumType.STRING)
    @Column(name = "version", nullable = false)
    private Long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    @Setter(AccessLevel.NONE)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    @Setter(AccessLevel.NONE)
    private Instant updatedAt;

    public Driver(User user, String vehicleNumber, CabType cabType, DriverStatus status) {
        this.user = user;
        this.vehicleNumber = vehicleNumber;
        this.cabType = cabType;
        this.status = status;
    }
}

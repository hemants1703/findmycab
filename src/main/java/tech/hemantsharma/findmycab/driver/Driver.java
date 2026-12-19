package tech.hemantsharma.findmycab.driver;

import jakarta.persistence.*;
import lombok.*;
import tech.hemantsharma.findmycab.cab.CabType;
import tech.hemantsharma.findmycab.user.User;

import java.util.UUID;

@Entity
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
@Table(name = "drivers")
public class Driver {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @ToString.Exclude
    @OneToOne(fetch = FetchType.LAZY) // Don't fetch eagerly the User table row for the Driver until explicitly needed
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false, unique = true)
    private User user;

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

    public Driver(User user, String vehicleNumber, CabType cabType, DriverStatus status) {
        this.user = user;
        this.vehicleNumber = vehicleNumber;
        this.cabType = cabType;
        this.status = status;
    }

    public Driver() {

    }
}

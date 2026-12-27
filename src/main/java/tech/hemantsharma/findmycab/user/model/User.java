package tech.hemantsharma.findmycab.user.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import tech.hemantsharma.findmycab.driver.model.Driver;
import tech.hemantsharma.findmycab.ride.model.Ride;
import tech.hemantsharma.findmycab.user.UserType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@EqualsAndHashCode
@ToString
@NoArgsConstructor
public class User {
    @Id()
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter(AccessLevel.NONE)
    private UUID id;

    @ToString.Exclude
    @OneToOne(mappedBy = "user", cascade = CascadeType.REMOVE)
    private Driver driver;

    @ToString.Exclude
    @OneToMany(mappedBy = "user", cascade = CascadeType.DETACH)
    private List<Ride> ride;

    @Column(name = "email", unique = true, nullable = false)
    private String email;

    @Column(name = "password_hash", nullable = false)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private String passwordHash;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private UserType role;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    @Setter(AccessLevel.NONE)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    @Setter(AccessLevel.NONE)
    private Instant updatedAt;

    public User(String fullName, String email, String passwordHash, UserType role) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }
}

package tech.hemantsharma.findmycab.ride;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tech.hemantsharma.findmycab.ride.model.Ride;

import java.util.UUID;

@Repository
public interface RideRepository extends JpaRepository<Ride, UUID> {
    Page<Ride> findByUserIdOrDriverUserId(UUID riderId, UUID driverUserId, Pageable pageable);
}

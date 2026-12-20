package tech.hemantsharma.findmycab.ride;

import org.springframework.data.jpa.repository.JpaRepository;
import tech.hemantsharma.findmycab.ride.model.Trip;

import java.util.UUID;

public interface TripRepository extends JpaRepository<Trip, UUID> {
}

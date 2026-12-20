package tech.hemantsharma.findmycab.driver;

import org.springframework.data.jpa.repository.JpaRepository;
import tech.hemantsharma.findmycab.driver.model.Driver;

import java.util.UUID;

public interface DriverRepository extends JpaRepository<Driver, UUID> {
}

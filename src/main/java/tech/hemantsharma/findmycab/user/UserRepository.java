package tech.hemantsharma.findmycab.user;

import org.springframework.data.jpa.repository.JpaRepository;
import tech.hemantsharma.findmycab.user.model.User;

import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    User findByEmail(String email);
}

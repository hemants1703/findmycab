package tech.hemantsharma.findmycab.user;

import org.springframework.stereotype.Service;
import tech.hemantsharma.findmycab.auth.dto.CreateUserRequestDto;
import tech.hemantsharma.findmycab.auth.exception.InvalidUserCreationRequest;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(CreateUserRequestDto createUserRequestDto) {
        if (UserType.DRIVER.compareTo(createUserRequestDto.role()) != 0 ||
                UserType.RIDER.compareTo(createUserRequestDto.role()) != 0) {
            throw new InvalidUserCreationRequest("Make sure to share correct role for user creation.");
        }

        return userRepository.save(new User(
                createUserRequestDto.fullname(),
                createUserRequestDto.email(),
                createUserRequestDto.password(),
                createUserRequestDto.role()
        ));
    }
}

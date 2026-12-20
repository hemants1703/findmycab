package tech.hemantsharma.findmycab.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tech.hemantsharma.findmycab.auth.dto.CreateUserRequestDto;
import tech.hemantsharma.findmycab.auth.exception.InvalidUserCreationRequest;
import tech.hemantsharma.findmycab.user.dto.UserProfileResponseDto;
import tech.hemantsharma.findmycab.user.exception.UserProfileNotFoundException;
import tech.hemantsharma.findmycab.user.model.User;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserProfileResponseDto createUser(CreateUserRequestDto createUserRequestDto) {
        if (UserType.DRIVER.compareTo(createUserRequestDto.role()) != 0 ||
                UserType.RIDER.compareTo(createUserRequestDto.role()) != 0) {
            throw new InvalidUserCreationRequest("Make sure to share correct role for user creation.");
        }

        User user = userRepository.save(new User(
                createUserRequestDto.fullname(),
                createUserRequestDto.email(),
                createUserRequestDto.password(),
                createUserRequestDto.role()
        ));

        return userMapper.toUserProfileResponseDto(user);
    }

    public UserProfileResponseDto getUserProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserProfileNotFoundException("User not found"));
        return userMapper.toUserProfileResponseDto(user);
    }
}

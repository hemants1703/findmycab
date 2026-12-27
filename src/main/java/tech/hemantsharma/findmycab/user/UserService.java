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

    public UserProfileResponseDto getUserProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserProfileNotFoundException("User not found"));

        return userMapper.toUserProfileResponseDto(user);
    }
}

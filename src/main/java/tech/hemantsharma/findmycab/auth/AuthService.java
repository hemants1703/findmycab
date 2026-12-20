package tech.hemantsharma.findmycab.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tech.hemantsharma.findmycab.auth.dto.AuthResponseDto;
import tech.hemantsharma.findmycab.auth.dto.CreateUserRequestDto;
import tech.hemantsharma.findmycab.auth.dto.LoginRequestDto;
import tech.hemantsharma.findmycab.auth.exception.InvalidCredentialsException;
import tech.hemantsharma.findmycab.auth.jwt.JwtService;
import tech.hemantsharma.findmycab.driver.model.Driver;
import tech.hemantsharma.findmycab.driver.DriverRepository;
import tech.hemantsharma.findmycab.driver.DriverStatus;
import tech.hemantsharma.findmycab.user.exception.UserProfileNotFoundException;
import tech.hemantsharma.findmycab.user.model.User;
import tech.hemantsharma.findmycab.user.UserRepository;
import tech.hemantsharma.findmycab.user.UserType;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final DriverRepository driverRepository;
    private final UserRepository userRepository;

    public AuthResponseDto registerUser(CreateUserRequestDto createUserRequestDto) {
        User user = new User(
                createUserRequestDto.fullname(),
                createUserRequestDto.email(),
                passwordEncoder.encode(createUserRequestDto.password()),
                createUserRequestDto.role()
        );

        userRepository.save(user);

        if (createUserRequestDto.role() == UserType.DRIVER) {
            Driver driver = new Driver(
                    user,
                    createUserRequestDto.vehicleNumber(),
                    createUserRequestDto.cabType(),
                    DriverStatus.OFFLINE
            );

            driverRepository.save(driver);
        }

        String jwtToken = jwtService.createToken(user.getId().toString(), createUserRequestDto.role().toString());

        return new AuthResponseDto(jwtToken);
    }

    public AuthResponseDto loginUser(LoginRequestDto loginRequestDto) {
        User user = userRepository.findByEmail(loginRequestDto.email());

        if (user == null) {
            throw new UserProfileNotFoundException("User not found");
        }

        String hashedPassword = passwordEncoder.encode(loginRequestDto.password());

        if (!user.getPasswordHash().equals(hashedPassword)) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        String jwtToken = jwtService.createToken(user.getId().toString(), user.getRole().toString());

        return new AuthResponseDto(jwtToken);
    }
}

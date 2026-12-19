package tech.hemantsharma.findmycab.auth.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tech.hemantsharma.findmycab.cab.CabType;
import tech.hemantsharma.findmycab.user.UserType;

public record CreateUserRequestDto(
        @NotBlank(message = FULLNAME_ERROR_MESSAGE)
        @Size(min = 2, max = 50, message = FULLNAME_ERROR_MESSAGE)
        String fullname,

        @NotBlank(message = EMAIL_ERROR_MESSAGE)
        @Email(message = EMAIL_ERROR_MESSAGE)
        String email,

        @NotBlank(message = PASSWORD_ERROR_MESSAGE)
        @Size(min = 8, max = 16, message = PASSWORD_ERROR_MESSAGE)
        String password,

        @NotBlank(message = ROLE_ERROR_MESSAGE)
        UserType role,

        CabType cabType,

        String vehicleNumber
) {
    private static final String FULLNAME_ERROR_MESSAGE = "fullname must be a string. Between 2 to 50 chars long.";
    private static final String EMAIL_ERROR_MESSAGE = "email must be valid and a string.";
    private static final String PASSWORD_ERROR_MESSAGE = "password must be a string. Between 8 to 16 chars long.";
    private static final String ROLE_ERROR_MESSAGE = "role must be valid and a string. role must be either DRIVER or RIDER.";

    @AssertTrue(message = "cabType must be provided for Drivers")
    public boolean isCabTypePresentForDrivers() {
        if (role == UserType.DRIVER && cabType != null) {
            return true;
        }

//        If the role == "USER" then we don't need to check cabType and thus the Request DTO is valid
        return true;
    }

    @AssertTrue(message = "vehicleNumber must be provided for Drivers")
    public boolean isVehicleNumberPresentForDrivers() {
        if (role == UserType.DRIVER && vehicleNumber != null) {
            return true;
        }

//        If the role == "USER" then we don't need to check vehicleNumber and thus the Request DTO is valid
        return true;
    }
}

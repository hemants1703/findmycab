package tech.hemantsharma.findmycab.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequestDto (
        @Email(message = EMAIL_ERROR_MESSAGE)
        @NotBlank(message = EMAIL_ERROR_MESSAGE)
        String email,

        @Size(min = 8)
        @NotBlank(message = PASSWORD_ERROR_MESSAGE)
        String password
) {
    private static final String EMAIL_ERROR_MESSAGE = "Email should be valid";
    private static final String PASSWORD_ERROR_MESSAGE = "Password should be valid. Minimum 8 characters long";
}

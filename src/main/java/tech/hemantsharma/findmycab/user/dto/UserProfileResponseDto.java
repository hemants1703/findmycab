package tech.hemantsharma.findmycab.user.dto;

import java.util.UUID;

public record UserProfileResponseDto(
        UUID id,
        String fullName,
        String email,
        String role
) {}

package com.levon.personaltaskmanager.dto;

import java.time.OffsetDateTime;

public record UserResponseDto(
        Long id,
        String username,
        String email,
        OffsetDateTime createdAt
) {
}

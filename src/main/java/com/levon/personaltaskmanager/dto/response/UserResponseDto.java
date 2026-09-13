package com.levon.personaltaskmanager.dto.response;

import java.time.OffsetDateTime;

public record UserResponseDto(
        Long id,
        String username,
        String email,
        OffsetDateTime createdAt
) {
}

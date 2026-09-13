package com.levon.personaltaskmanager.dto.response;

import com.levon.personaltaskmanager.enums.TaskPriority;
import com.levon.personaltaskmanager.enums.TaskStatus;

import java.time.OffsetDateTime;

public record TaskResponseDto(
        Long id,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        Long userId
) {
}

package com.levon.personaltaskmanager.dto.request;

import com.levon.personaltaskmanager.constant.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TaskCreateRequestDto(

        @Size(max = 100, message = "Max 100 symbols")
        @NotBlank(message = "Required field")
        String title,

        @Size(max = 1000, message = "Max 1000 symbols")
        String description,

        @NotNull(message = "Required field")
        TaskPriority priority,

        @NotNull(message = "Required field")
        Long userId
) {
}

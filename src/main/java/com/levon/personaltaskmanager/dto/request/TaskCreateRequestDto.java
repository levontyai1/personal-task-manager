package com.levon.personaltaskmanager.dto.request;

import com.levon.personaltaskmanager.enums.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TaskCreateRequestDto(

        @Size(max = 50)
        @NotBlank
        String title,

        @Size(max = 1000)
        String description,

        @NotNull
        TaskPriority priority,

        @NotNull
        Long userId
) {
}

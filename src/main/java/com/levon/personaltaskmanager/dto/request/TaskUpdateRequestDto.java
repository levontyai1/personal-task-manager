package com.levon.personaltaskmanager.dto.request;

import com.levon.personaltaskmanager.enums.TaskPriority;
import com.levon.personaltaskmanager.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TaskUpdateRequestDto(

        @Size(max = 50)
        @NotBlank
        String title,

        @Size(max = 1000)
        String description,

        @NotNull
        TaskStatus status,

        @NotNull
        TaskPriority priority
) {
}

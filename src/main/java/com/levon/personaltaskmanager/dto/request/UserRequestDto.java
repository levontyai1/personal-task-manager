package com.levon.personaltaskmanager.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRequestDto(

        @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Only Latin characters, numbers, and underscores are allowed")
        @Size(min = 3, max = 30, message = "Username must be between 3 and 30 symbols")
        @NotBlank(message = "Username cannot be empty")
        String username,

        @NotBlank(message = "Email obligatory")
        @Size(max = 254)
        @Email(message = "Wrong format email")
        String email
) {
}

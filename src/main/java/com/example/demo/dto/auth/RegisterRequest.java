package com.example.demo.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Username is a required field.")
        String username,

        @NotBlank(message = "Email is a required field.")
        @Email(message = "Email Address must be valid.")
        String email,

        @NotBlank(message = "Password is a required field.")
        @Size(min = 8, message = "Password must be at least 8 characters.")
        String password
) {}
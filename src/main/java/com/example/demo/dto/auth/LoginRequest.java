package com.example.demo.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Email is a required field.")
        @Email(message = "Email Address must be valid.")
        String email,

        @NotBlank(message = "Password is a required field.")
        String password
) {}
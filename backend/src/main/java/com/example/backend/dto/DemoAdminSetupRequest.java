package com.example.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DemoAdminSetupRequest(
        @NotBlank @Size(min = 32, max = 256) String setupToken,
        @NotBlank @Size(min = 1, max = 100) String username,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(min = 12, max = 72) String password) {
}

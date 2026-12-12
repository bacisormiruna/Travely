package com.travely.auth.mfa.dtos;

import jakarta.validation.constraints.NotBlank;

public record DisableMfaRequest(
        @NotBlank(message = "Password is required")
        String password,

        @NotBlank(message = "Code is required")
        String code
) {}

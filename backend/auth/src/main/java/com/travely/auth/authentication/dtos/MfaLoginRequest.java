package com.travely.auth.authentication.dtos;

import jakarta.validation.constraints.NotBlank;

public record MfaLoginRequest(
        @NotBlank(message = "Verification session is required")
        String mfaToken,

        @NotBlank(message = "Code is required")
        String code          // cod din aplicație SAU cod de rezervă
) {}

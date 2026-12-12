package com.travely.auth.mfa.dtos;

public record MfaSetupResponse(
        String secret,
        String otpAuthUri
) {}

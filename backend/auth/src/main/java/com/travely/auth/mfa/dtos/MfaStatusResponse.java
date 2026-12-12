package com.travely.auth.mfa.dtos;

public record MfaStatusResponse(boolean enabled, long remainingRecoveryCodes) {}

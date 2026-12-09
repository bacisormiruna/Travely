package com.travely.auth.passwordreset.event;

public record PasswordResetRequestedEvent(
        String email,
        String firstName,
        String token,
        int expiresInMinutes
) {}

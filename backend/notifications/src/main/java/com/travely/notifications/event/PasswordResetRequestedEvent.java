package com.travely.notifications.event;

public record PasswordResetRequestedEvent(
        String email,
        String firstName,
        String token,
        int expiresInMinutes
) {}

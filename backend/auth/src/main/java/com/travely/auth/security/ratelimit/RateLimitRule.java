package com.travely.auth.security.ratelimit;

import java.time.Duration;

public record RateLimitRule(String name, int limit, Duration window) {

    public static final RateLimitRule LOGIN_PER_IP =
            new RateLimitRule("login-ip", 10, Duration.ofMinutes(1));
    public static final RateLimitRule MFA_PER_IP =
            new RateLimitRule("mfa-ip", 10, Duration.ofMinutes(1));
    public static final RateLimitRule REGISTER_PER_IP =
            new RateLimitRule("register-ip", 5, Duration.ofHours(1));
    public static final RateLimitRule FORGOT_PASSWORD_PER_IP =
            new RateLimitRule("forgot-ip", 10, Duration.ofHours(1));
    public static final RateLimitRule REFRESH_PER_IP =
            new RateLimitRule("refresh-ip", 30, Duration.ofMinutes(1));

    public static final RateLimitRule FAILED_LOGIN_PER_EMAIL =
            new RateLimitRule("login-email", 5, Duration.ofMinutes(15));
    public static final RateLimitRule FORGOT_PASSWORD_PER_EMAIL =
            new RateLimitRule("forgot-email", 3, Duration.ofMinutes(15));

    public static final Duration LONGEST_WINDOW = Duration.ofHours(1);
}
package com.travely.auth.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import java.time.Duration;

@Component
public class RefreshTokenCookie {

    private static final String PATH = "/api/auth";

    private final String name;
    private final boolean secure;
    private final Duration maxAge;

    public RefreshTokenCookie(@Value("${travely.refresh-token.cookie-name}") String name,
                              @Value("${travely.refresh-token.cookie-secure}") boolean secure,
                              @Value("${travely.refresh-token.expiration-days}") long expirationDays) {
        this.name = name;
        this.secure = secure;
        this.maxAge = Duration.ofDays(expirationDays);
    }

    public ResponseCookie create(String rawToken) {
        return ResponseCookie.from(name, rawToken)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Strict")
                .path(PATH)
                .maxAge(maxAge)
                .build();
    }

    public ResponseCookie clear() {
        return ResponseCookie.from(name, "")
                .httpOnly(true)
                .secure(secure)
                .sameSite("Strict")
                .path(PATH)
                .maxAge(0)
                .build();
    }

    public String read(HttpServletRequest request) {
        Cookie cookie = WebUtils.getCookie(request, name);
        return cookie != null ? cookie.getValue() : null;
    }
}

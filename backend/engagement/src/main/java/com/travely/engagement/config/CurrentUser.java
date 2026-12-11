package com.travely.engagement.config;

import org.springframework.security.oauth2.jwt.Jwt;

public record CurrentUser(Long id, String name, boolean admin) {

    public static CurrentUser from(Jwt jwt) {
        String name = jwt.getClaimAsString("name");
        if (name == null || name.isBlank()) {
            name = jwt.getClaimAsString("email");   // rezervă, pentru token-uri vechi
        }
        return new CurrentUser(
                Long.valueOf(jwt.getSubject()),
                name,
                "ADMIN".equals(jwt.getClaimAsString("role"))
        );
    }
}

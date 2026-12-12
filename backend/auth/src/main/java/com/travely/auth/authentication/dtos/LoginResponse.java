package com.travely.auth.authentication.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record LoginResponse(
        boolean mfaRequired,
        String mfaToken,
        String accessToken,
        String tokenType,
        Long expiresIn,
        UserResponse user
) {
    public static LoginResponse mfaRequired(String mfaToken) {
        return new LoginResponse(true, mfaToken, null, null, null, null);
    }

    public static LoginResponse completed(AuthResponse auth) {
        return new LoginResponse(false, null, auth.accessToken(), auth.tokenType(), auth.expiresIn(), auth.user());
    }
}

package com.travely.auth.authentication.dtos;


public record AuthResult(AuthResponse response, String refreshToken) {}

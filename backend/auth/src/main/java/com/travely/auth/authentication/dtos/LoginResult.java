package com.travely.auth.authentication.dtos;


public record LoginResult(LoginResponse response, String refreshToken) {}

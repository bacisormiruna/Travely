package com.travely.auth.authentication.dtos;

import com.travely.auth.user.Role;
import com.travely.auth.user.User;

public record UserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        Role role
) {}

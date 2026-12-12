package com.travely.auth.authentication.mappers;

import com.travely.auth.authentication.dtos.UserResponse;
import com.travely.auth.user.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole()
        );
    }

}
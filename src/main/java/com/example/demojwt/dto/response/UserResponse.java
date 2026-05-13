package com.example.demojwt.dto.response;

import com.example.demojwt.entity.AppUser;
import com.example.demojwt.entity.Role;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        Role role
) {

    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }
}

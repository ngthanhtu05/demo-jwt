package com.nguyentu.spring_boot_test.auth.dto;

import java.util.Set;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UserResponse user
) {
    public record UserResponse(
            Long id,
            String email,
            String fullName,
            Set<String> roles
    ) {
    }
}

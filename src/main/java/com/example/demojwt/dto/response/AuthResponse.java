package com.example.demojwt.dto.response;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long accessTokenExpiresInMs,
        long refreshTokenExpiresInMs
) {

    public AuthResponse(
            String accessToken,
            String refreshToken,
            long accessTokenExpiresInMs,
            long refreshTokenExpiresInMs
    ) {
        this(accessToken, refreshToken, "Bearer", accessTokenExpiresInMs, refreshTokenExpiresInMs);
    }
}

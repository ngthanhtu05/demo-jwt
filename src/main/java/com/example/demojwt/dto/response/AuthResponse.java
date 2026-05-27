package com.example.demojwt.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long accessTokenExpiresInMs;
    private long refreshTokenExpiresInMs;

    public AuthResponse(
            String accessToken,
            String refreshToken,
            long accessTokenExpiresInMs,
            long refreshTokenExpiresInMs
    ) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.tokenType = "Bearer";
        this.accessTokenExpiresInMs = accessTokenExpiresInMs;
        this.refreshTokenExpiresInMs = refreshTokenExpiresInMs;
    }
}

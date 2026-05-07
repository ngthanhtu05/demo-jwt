package com.nguyentu.spring_boot_test.auth.service;

import com.nguyentu.spring_boot_test.auth.entity.RefreshToken;
import com.nguyentu.spring_boot_test.auth.entity.User;
import com.nguyentu.spring_boot_test.auth.repository.RefreshTokenRepository;
import com.nguyentu.spring_boot_test.config.JwtProperties;
import com.nguyentu.spring_boot_test.shared.exception.BadRequestException;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;

    @Transactional
    public RefreshToken createRefreshToken(User user) {
        refreshTokenRepository.deleteByUser(user);

        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiryAt(Instant.now().plusMillis(jwtProperties.getRefreshTokenExpiration()))
                .revoked(false)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional(readOnly = true)
    public RefreshToken verify(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new BadRequestException("Refresh token is invalid"));

        if (refreshToken.isRevoked() || refreshToken.getExpiryAt().isBefore(Instant.now())) {
            throw new BadRequestException("Refresh token is expired or revoked");
        }

        return refreshToken;
    }

    @Transactional
    public void revoke(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(refreshToken -> {
            refreshToken.setRevoked(true);
            refreshTokenRepository.save(refreshToken);
        });
    }

    @Transactional
    public RefreshToken rotate(RefreshToken refreshToken) {
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
        return createRefreshToken(refreshToken.getUser());
    }
}

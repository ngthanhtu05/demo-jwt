package com.nguyentu.spring_boot_test.auth.service;

import com.nguyentu.spring_boot_test.auth.dto.AuthResponse;
import com.nguyentu.spring_boot_test.auth.dto.LoginRequest;
import com.nguyentu.spring_boot_test.auth.dto.RefreshTokenRequest;
import com.nguyentu.spring_boot_test.auth.dto.RegisterRequest;
import com.nguyentu.spring_boot_test.auth.entity.RefreshToken;
import com.nguyentu.spring_boot_test.auth.entity.Role;
import com.nguyentu.spring_boot_test.auth.entity.User;
import com.nguyentu.spring_boot_test.auth.repository.UserRepository;
import com.nguyentu.spring_boot_test.config.JwtProperties;
import com.nguyentu.spring_boot_test.security.JwtService;
import com.nguyentu.spring_boot_test.shared.exception.BadRequestException;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final JwtProperties jwtProperties;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .roles(Set.of(Role.USER))
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);
        return buildAuthResponse(savedUser);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));

        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenService.verify(request.getRefreshToken());
        RefreshToken newRefreshToken = refreshTokenService.rotate(refreshToken);
        User user = newRefreshToken.getUser();

        return new AuthResponse(
                jwtService.generateAccessToken(user),
                newRefreshToken.getToken(),
                "Bearer",
                jwtProperties.getAccessTokenExpiration() / 1000,
                toUserResponse(user)
        );
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokenService.revoke(request.getRefreshToken());
    }

    private AuthResponse buildAuthResponse(User user) {
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return new AuthResponse(
                jwtService.generateAccessToken(user),
                refreshToken.getToken(),
                "Bearer",
                jwtProperties.getAccessTokenExpiration() / 1000,
                toUserResponse(user)
        );
    }

    private AuthResponse.UserResponse toUserResponse(User user) {
        return new AuthResponse.UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRoles().stream().map(Enum::name).collect(Collectors.toSet())
        );
    }
}

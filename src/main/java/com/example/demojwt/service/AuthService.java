package com.example.demojwt.service;

import com.example.demojwt.dto.request.LoginRequest;
import com.example.demojwt.dto.request.LogoutRequest;
import com.example.demojwt.dto.request.RefreshTokenRequest;
import com.example.demojwt.dto.request.RegisterRequest;
import com.example.demojwt.dto.response.AuthResponse;
import com.example.demojwt.dto.response.MessageResponse;
import com.example.demojwt.entity.AppUser;
import com.example.demojwt.entity.RefreshToken;
import com.example.demojwt.entity.Role;
import com.example.demojwt.exception.ApiException;
import com.example.demojwt.repository.UserRepository;
import com.example.demojwt.security.JwtService;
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

    @Transactional
    public MessageResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new ApiException("Email đã được sử dụng");
        }

        Role role = request.getRole() == null ? Role.USER : request.getRole();

        AppUser user = AppUser.builder()
                .fullName(request.getFullName().trim())
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .build();

        userRepository.save(user);
        return new MessageResponse("Đăng ký tài khoản " + role.name() + " thành công");
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.getEmail());

        // AuthenticationManager sẽ gọi UserDetailsService và so sánh BCrypt password.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.getPassword())
        );

        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("Không tìm thấy user"));

        String accessToken = jwtService.generateAccessToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return buildAuthResponse(accessToken, refreshToken.getToken());
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(request.getRefreshToken());
        AppUser user = refreshToken.getUser();

        // Demo này giữ nguyên refresh token và chỉ cấp access token mới.
        String newAccessToken = jwtService.generateAccessToken(user);
        return buildAuthResponse(newAccessToken, refreshToken.getToken());
    }

    @Transactional
    public MessageResponse logout(LogoutRequest request) {
        refreshTokenService.revokeRefreshToken(request.getRefreshToken());
        return new MessageResponse("Logout thành công. Refresh token đã bị thu hồi");
    }

    private AuthResponse buildAuthResponse(String accessToken, String refreshToken) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .accessTokenExpiresInMs(jwtService.getAccessTokenExpirationMs())
                .refreshTokenExpiresInMs(refreshTokenService.getRefreshTokenExpirationMs())
                .build();
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}

package com.example.demojwt.service;

import com.example.demojwt.dto.response.UserResponse;
import com.example.demojwt.entity.AppUser;
import com.example.demojwt.exception.ApiException;
import com.example.demojwt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("Không tìm thấy user hiện tại"));

        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}

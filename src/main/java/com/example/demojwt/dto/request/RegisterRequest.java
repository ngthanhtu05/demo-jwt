package com.example.demojwt.dto.request;

import com.example.demojwt.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Full name không được để trống")
    private String fullName;

    @Email(message = "Email không đúng định dạng")
    @NotBlank(message = "Email không được để trống")
    private String email;

    @Size(min = 6, message = "Password phải có ít nhất 6 ký tự")
    @NotBlank(message = "Password không được để trống")
    private String password;

    private Role role = Role.USER;
}

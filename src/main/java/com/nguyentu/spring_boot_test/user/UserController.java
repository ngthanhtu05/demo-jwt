package com.nguyentu.spring_boot_test.user;

import com.nguyentu.spring_boot_test.security.CustomUserPrincipal;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserController {

    @GetMapping("/users/me")
    public Map<String, Object> me(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return Map.of(
                "id", principal.getUser().getId(),
                "email", principal.getUser().getEmail(),
                "fullName", principal.getUser().getFullName(),
                "roles", principal.getUser().getRoles()
        );
    }

    @GetMapping("/admin/dashboard")
    public Map<String, Object> adminDashboard(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return Map.of(
                "message", "Welcome to admin dashboard",
                "email", principal.getUser().getEmail(),
                "roles", principal.getUser().getRoles()
        );
    }
}

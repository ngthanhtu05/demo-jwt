package com.nguyentu.spring_boot_test.config;

import com.nguyentu.spring_boot_test.auth.entity.Role;
import com.nguyentu.spring_boot_test.auth.entity.User;
import com.nguyentu.spring_boot_test.auth.repository.UserRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail("admin@example.com")) {
            return;
        }

        User admin = User.builder()
                .email("admin@example.com")
                .fullName("System Admin")
                .password(passwordEncoder.encode("Admin@123"))
                .roles(Set.of(Role.ADMIN, Role.USER))
                .enabled(true)
                .build();

        User user = User.builder()
                .email("user@example.com")
                .fullName("Demo User")
                .password(passwordEncoder.encode("User@123"))
                .roles(Set.of(Role.USER))
                .enabled(true)
                .build();

        userRepository.save(admin);
        userRepository.save(user);
    }
}

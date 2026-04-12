package com.nguyentu.spring_boot_test.auth.repository;

import com.nguyentu.spring_boot_test.auth.entity.RefreshToken;
import com.nguyentu.spring_boot_test.auth.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    void deleteByUser(User user);
}

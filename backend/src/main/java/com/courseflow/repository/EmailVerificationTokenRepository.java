package com.courseflow.repository;

import com.courseflow.entity.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {
    Optional<EmailVerificationToken> findByEmailIgnoreCase(String email);
    void deleteByEmailIgnoreCase(String email);
}

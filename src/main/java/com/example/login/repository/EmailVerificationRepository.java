package com.example.login.repository;

import com.example.login.entity.EmailVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailVerificationRepository extends JpaRepository<EmailVerification, Long> {
    public abstract Optional<EmailVerification> findByEmail(String email);
}

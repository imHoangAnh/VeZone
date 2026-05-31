package com.vezone.identity.application.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordService {

    private final PasswordEncoder passwordEncoder;

    public PasswordService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public void validatePolicy(String rawPassword) {
        if (rawPassword == null || rawPassword.length() < 10 || rawPassword.length() > 72) {
            throw new IllegalArgumentException("Password must be between 10 and 72 characters.");
        }
        if (!rawPassword.matches(".*[A-Z].*")
                || !rawPassword.matches(".*[a-z].*")
                || !rawPassword.matches(".*\\d.*")) {
            throw new IllegalArgumentException("Password must include uppercase, lowercase, and numeric characters.");
        }
    }

    public String hash(String rawPassword) {
        validatePolicy(rawPassword);
        return passwordEncoder.encode(rawPassword);
    }

    public boolean matches(String rawPassword, String passwordHash) {
        return passwordEncoder.matches(rawPassword, passwordHash);
    }
}

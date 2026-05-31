package com.vezone.identity.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class PasswordServiceTests {

    private final PasswordService passwordService = new PasswordService(new BCryptPasswordEncoder(10));

    @Test
    void hashesAndMatchesAcceptedPassword() {
        String hash = passwordService.hash("Str0ngPass1");

        assertThat(hash).isNotEqualTo("Str0ngPass1");
        assertThat(passwordService.matches("Str0ngPass1", hash)).isTrue();
        assertThat(passwordService.matches("WrongPass1", hash)).isFalse();
    }

    @Test
    void rejectsWeakPassword() {
        assertThatThrownBy(() -> passwordService.hash("short"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> passwordService.hash("lowercaseonly1"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

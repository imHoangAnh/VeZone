package com.vezone.identity.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RefreshTokenHasherTests {

    private final RefreshTokenHasher hasher = new RefreshTokenHasher();

    @Test
    void hashesRefreshTokensDeterministicallyWithoutStoringRawToken() {
        String hash = hasher.hash("refresh-token-value");

        assertThat(hash).hasSize(64);
        assertThat(hash).isEqualTo(hasher.hash("refresh-token-value"));
        assertThat(hash).isNotEqualTo("refresh-token-value");
    }
}

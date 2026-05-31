package com.vezone.identity.application.dto;

import java.time.Instant;

public record AuthTokens(String accessToken, String refreshToken, Instant accessTokenExpiresAt) {
}

package com.vezone.identity.api.response;

import java.time.Instant;

import com.vezone.identity.application.dto.AuthTokens;

public record TokenResponse(String accessToken, String refreshToken, Instant accessTokenExpiresAt, String tokenType) {
    public static TokenResponse from(AuthTokens tokens) {
        return new TokenResponse(tokens.accessToken(), tokens.refreshToken(), tokens.accessTokenExpiresAt(), "Bearer");
    }
}

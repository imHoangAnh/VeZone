package com.vezone.identity.api.response;

import com.vezone.identity.application.dto.AuthResult;

public record AuthResponse(SessionUserResponse user, TokenResponse tokens) {
    public static AuthResponse from(AuthResult result) {
        return new AuthResponse(SessionUserResponse.from(result.user()), TokenResponse.from(result.tokens()));
    }
}

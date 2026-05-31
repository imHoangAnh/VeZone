package com.vezone.identity.application.dto;

public record AuthResult(SessionUser user, AuthTokens tokens) {
}

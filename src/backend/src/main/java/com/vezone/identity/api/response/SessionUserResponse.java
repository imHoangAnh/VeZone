package com.vezone.identity.api.response;

import java.util.Set;
import java.util.UUID;

import com.vezone.identity.application.dto.SessionUser;

public record SessionUserResponse(UUID id, String email, Set<String> roles, Set<String> permissions) {
    public static SessionUserResponse from(SessionUser user) {
        return new SessionUserResponse(user.id(), user.email(), user.roles(), user.permissions());
    }
}

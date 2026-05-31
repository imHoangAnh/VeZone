package com.vezone.identity.api.response;

import java.util.Set;
import java.util.UUID;

import com.vezone.identity.application.dto.UserView;

public record UserResponse(UUID id, String email, boolean enabled, Set<String> roles, Set<String> permissions) {
    public static UserResponse from(UserView user) {
        return new UserResponse(user.id(), user.email(), user.enabled(), user.roles(), user.permissions());
    }
}

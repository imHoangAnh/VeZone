package com.vezone.identity.api.response;

import java.util.Set;

import com.vezone.identity.application.dto.RoleView;

public record RoleResponse(String name, Set<String> permissions) {
    public static RoleResponse from(RoleView role) {
        return new RoleResponse(role.name(), role.permissions());
    }
}

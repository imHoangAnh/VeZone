package com.vezone.identity.application.dto;

import java.util.Set;
import java.util.UUID;

public record UserView(UUID id, String email, boolean enabled, Set<String> roles, Set<String> permissions) {
}

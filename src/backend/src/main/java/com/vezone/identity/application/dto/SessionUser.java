package com.vezone.identity.application.dto;

import java.util.Set;
import java.util.UUID;

public record SessionUser(UUID id, String email, Set<String> roles, Set<String> permissions) {
}

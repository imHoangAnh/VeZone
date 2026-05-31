package com.vezone.identity.application.dto;

import java.util.Set;

public record RoleView(String name, Set<String> permissions) {
}

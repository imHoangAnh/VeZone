package com.vezone.identity.application.command;

import java.util.Set;
import java.util.UUID;

public record AssignRolesCommand(UUID targetUserId, Set<String> roleNames) {
}

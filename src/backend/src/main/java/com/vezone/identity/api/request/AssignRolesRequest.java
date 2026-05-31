package com.vezone.identity.api.request;

import java.util.Set;

import jakarta.validation.constraints.NotEmpty;

public record AssignRolesRequest(@NotEmpty Set<String> roles) {
}

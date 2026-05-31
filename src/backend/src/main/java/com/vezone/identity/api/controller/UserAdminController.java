package com.vezone.identity.api.controller;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vezone.identity.api.request.AssignRolesRequest;
import com.vezone.identity.api.response.RoleResponse;
import com.vezone.identity.api.response.UserResponse;
import com.vezone.identity.application.command.AssignRolesCommand;
import com.vezone.identity.application.service.UserAdminService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasAuthority('rbac.manage')")
public class UserAdminController {

    private final UserAdminService userAdminService;

    public UserAdminController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

    @GetMapping
    public List<UserResponse> listUsers() {
        return userAdminService.listUsers().stream().map(UserResponse::from).toList();
    }

    @GetMapping("/roles")
    public List<RoleResponse> listRoles() {
        return userAdminService.listRoles().stream().map(RoleResponse::from).toList();
    }

    @GetMapping("/permissions")
    public List<String> listPermissions() {
        return userAdminService.listPermissions();
    }

    @PutMapping("/{userId}/roles")
    public UserResponse assignRoles(
            @PathVariable UUID userId,
            @Valid @RequestBody AssignRolesRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID actorId = UUID.fromString(jwt.getClaimAsString("uid"));
        Set<String> actorRoles = Set.copyOf(jwt.getClaimAsStringList("roles"));
        return UserResponse.from(userAdminService.assignRoles(new AssignRolesCommand(userId, request.roles()), actorId, actorRoles));
    }
}

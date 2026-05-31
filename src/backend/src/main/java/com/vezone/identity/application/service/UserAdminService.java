package com.vezone.identity.application.service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vezone.audit.application.service.AuditLogService;
import com.vezone.identity.application.command.AssignRolesCommand;
import com.vezone.identity.application.dto.RoleView;
import com.vezone.identity.application.dto.UserView;
import com.vezone.identity.infrastructure.persistence.PermissionJpaRepository;
import com.vezone.identity.infrastructure.persistence.RoleEntity;
import com.vezone.identity.infrastructure.persistence.RoleJpaRepository;
import com.vezone.identity.infrastructure.persistence.UserJpaRepository;

@Service
public class UserAdminService {

    private final UserJpaRepository users;
    private final RoleJpaRepository roles;
    private final PermissionJpaRepository permissions;
    private final IdentityMapper mapper;
    private final AuditLogService auditLogService;

    public UserAdminService(
            UserJpaRepository users,
            RoleJpaRepository roles,
            PermissionJpaRepository permissions,
            IdentityMapper mapper,
            AuditLogService auditLogService
    ) {
        this.users = users;
        this.roles = roles;
        this.permissions = permissions;
        this.mapper = mapper;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public List<UserView> listUsers() {
        return users.findAll().stream().map(mapper::toUserView).toList();
    }

    @Transactional(readOnly = true)
    public List<RoleView> listRoles() {
        return roles.findAll().stream().map(mapper::toRoleView).toList();
    }

    @Transactional(readOnly = true)
    public List<String> listPermissions() {
        return permissions.findAll().stream().map(permission -> permission.getName()).sorted().toList();
    }

    @Transactional
    public UserView assignRoles(AssignRolesCommand command, UUID actorId, Set<String> actorRoles) {
        var target = users.findById(command.targetUserId())
                .orElseThrow(() -> new IllegalArgumentException("Target user was not found."));
        Set<RoleEntity> selectedRoles = roles.findByNameIn(command.roleNames()).stream().collect(Collectors.toSet());
        if (selectedRoles.size() != command.roleNames().size()) {
            throw new IllegalArgumentException("One or more roles do not exist.");
        }
        target.setRoles(selectedRoles);
        var saved = users.save(target);
        auditLogService.record(actorId, actorRoles, "identity.roles.update", "user", saved.getId().toString(), "roles=" + String.join(",", command.roleNames()));
        return mapper.toUserView(saved);
    }
}

package com.vezone.identity.application.service;

import java.util.Comparator;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.vezone.identity.application.dto.RoleView;
import com.vezone.identity.application.dto.SessionUser;
import com.vezone.identity.application.dto.UserView;
import com.vezone.identity.infrastructure.persistence.PermissionEntity;
import com.vezone.identity.infrastructure.persistence.RoleEntity;
import com.vezone.identity.infrastructure.persistence.UserEntity;

@Component
public class IdentityMapper {

    public SessionUser toSession(UserEntity user) {
        return new SessionUser(user.getId(), user.getEmail(), roleNames(user), permissionNames(user));
    }

    public UserView toUserView(UserEntity user) {
        return new UserView(user.getId(), user.getEmail(), user.isEnabled(), roleNames(user), permissionNames(user));
    }

    public RoleView toRoleView(RoleEntity role) {
        return new RoleView(role.getName(), role.getPermissions().stream()
                .map(PermissionEntity::getName)
                .collect(Collectors.toCollection(java.util.TreeSet::new)));
    }

    private Set<String> roleNames(UserEntity user) {
        return user.getRoles().stream()
                .map(RoleEntity::getName)
                .sorted()
                .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
    }

    private Set<String> permissionNames(UserEntity user) {
        return user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(PermissionEntity::getName)
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
    }
}

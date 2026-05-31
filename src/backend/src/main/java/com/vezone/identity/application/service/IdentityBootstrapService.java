package com.vezone.identity.application.service;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.vezone.identity.infrastructure.persistence.PermissionEntity;
import com.vezone.identity.infrastructure.persistence.PermissionJpaRepository;
import com.vezone.identity.infrastructure.persistence.RoleEntity;
import com.vezone.identity.infrastructure.persistence.RoleJpaRepository;
import com.vezone.identity.infrastructure.persistence.UserEntity;
import com.vezone.identity.infrastructure.persistence.UserJpaRepository;
import com.vezone.identity.infrastructure.security.IdentitySecurityProperties;

@Component
public class IdentityBootstrapService implements ApplicationRunner {

    private final PermissionJpaRepository permissions;
    private final RoleJpaRepository roles;
    private final UserJpaRepository users;
    private final PasswordService passwordService;
    private final IdentitySecurityProperties properties;

    public IdentityBootstrapService(
            PermissionJpaRepository permissions,
            RoleJpaRepository roles,
            UserJpaRepository users,
            PasswordService passwordService,
            IdentitySecurityProperties properties
    ) {
        this.permissions = permissions;
        this.roles = roles;
        this.users = users;
        this.passwordService = passwordService;
        this.properties = properties;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (String permissionName : IdentityConstants.MVP_PERMISSIONS) {
            permissions.findByName(permissionName).orElseGet(() -> permissions.save(new PermissionEntity(permissionName)));
        }
        for (var entry : IdentityConstants.ROLE_PERMISSIONS.entrySet()) {
            Set<PermissionEntity> rolePermissions = entry.getValue().stream()
                    .map(name -> permissions.findByName(name).orElseThrow())
                    .collect(Collectors.toSet());
            var role = roles.findByName(entry.getKey()).orElseGet(() -> roles.save(new RoleEntity(entry.getKey(), rolePermissions)));
            role.setPermissions(rolePermissions);
            roles.save(role);
        }
        seedAdmin();
    }

    private void seedAdmin() {
        String email = properties.bootstrapAdminEmail();
        String password = properties.bootstrapAdminPassword();
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return;
        }
        String normalizedEmail = email.trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(normalizedEmail)) {
            return;
        }
        var adminRole = roles.findByName(IdentityConstants.ROLE_ADMIN).orElseThrow();
        users.save(new UserEntity(normalizedEmail, passwordService.hash(password), Set.of(adminRole)));
    }
}

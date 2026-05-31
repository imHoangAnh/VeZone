package com.vezone.identity.application.service;

import java.time.Instant;
import java.util.Set;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vezone.audit.application.service.AuditLogService;
import com.vezone.identity.application.command.LoginCommand;
import com.vezone.identity.application.command.LogoutCommand;
import com.vezone.identity.application.command.RefreshCommand;
import com.vezone.identity.application.command.RegisterCommand;
import com.vezone.identity.application.dto.AuthResult;
import com.vezone.identity.application.dto.SessionUser;
import com.vezone.identity.infrastructure.persistence.RefreshTokenEntity;
import com.vezone.identity.infrastructure.persistence.RefreshTokenJpaRepository;
import com.vezone.identity.infrastructure.persistence.RoleJpaRepository;
import com.vezone.identity.infrastructure.persistence.UserEntity;
import com.vezone.identity.infrastructure.persistence.UserJpaRepository;

@Service
public class AuthService {

    private final UserJpaRepository users;
    private final RoleJpaRepository roles;
    private final RefreshTokenJpaRepository refreshTokens;
    private final PasswordService passwordService;
    private final TokenService tokenService;
    private final RefreshTokenHasher refreshTokenHasher;
    private final IdentityMapper mapper;
    private final AuditLogService auditLogService;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserJpaRepository users,
            RoleJpaRepository roles,
            RefreshTokenJpaRepository refreshTokens,
            PasswordService passwordService,
            TokenService tokenService,
            RefreshTokenHasher refreshTokenHasher,
            IdentityMapper mapper,
            AuditLogService auditLogService,
            AuthenticationManager authenticationManager
    ) {
        this.users = users;
        this.roles = roles;
        this.refreshTokens = refreshTokens;
        this.passwordService = passwordService;
        this.tokenService = tokenService;
        this.refreshTokenHasher = refreshTokenHasher;
        this.mapper = mapper;
        this.auditLogService = auditLogService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResult register(RegisterCommand command) {
        String email = normalizeEmail(command.email());
        if (users.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email is already registered.");
        }
        var customerRole = roles.findByName(IdentityConstants.ROLE_CUSTOMER)
                .orElseThrow(() -> new IllegalStateException("Customer role is not initialized."));
        var user = users.save(new UserEntity(email, passwordService.hash(command.password()), Set.of(customerRole)));
        auditLogService.record(user.getId(), Set.of(IdentityConstants.ROLE_CUSTOMER), "identity.register", "user", user.getId().toString(), "customer registration");
        return issueAndStore(user, "identity.register.token");
    }

    @Transactional
    public AuthResult login(LoginCommand command) {
        String email = normalizeEmail(command.email());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, command.password()));
        var user = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials."));
        auditLogService.record(user.getId(), mapper.toSession(user).roles(), "identity.login", "user", user.getId().toString(), "password login");
        return issueAndStore(user, "identity.login.token");
    }

    @Transactional
    public AuthResult refresh(RefreshCommand command) {
        var stored = activeRefreshToken(command.refreshToken());
        Instant now = Instant.now();
        stored.revoke(now);
        refreshTokens.save(stored);
        var user = stored.getUser();
        auditLogService.record(user.getId(), mapper.toSession(user).roles(), "identity.refresh", "user", user.getId().toString(), "refresh token rotation");
        return issueAndStore(user, "identity.refresh.token");
    }

    @Transactional
    public void logout(LogoutCommand command) {
        String hash = refreshTokenHasher.hash(command.refreshToken());
        refreshTokens.findByTokenHash(hash).ifPresent(token -> {
            token.revoke(Instant.now());
            refreshTokens.save(token);
            var user = token.getUser();
            auditLogService.record(user.getId(), mapper.toSession(user).roles(), "identity.logout", "user", user.getId().toString(), "refresh token revoked");
        });
    }

    @Transactional(readOnly = true)
    public SessionUser currentUser(String email) {
        return mapper.toSession(users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Current user not found.")));
    }

    private AuthResult issueAndStore(UserEntity user, String action) {
        var session = mapper.toSession(user);
        var tokens = tokenService.issue(session);
        refreshTokens.save(new RefreshTokenEntity(
                refreshTokenHasher.hash(tokens.refreshToken()),
                user,
                tokenService.refreshExpiresAt()
        ));
        auditLogService.record(user.getId(), session.roles(), action, "user", user.getId().toString(), "refresh token issued");
        return new AuthResult(session, tokens);
    }

    private RefreshTokenEntity activeRefreshToken(String rawRefreshToken) {
        var token = refreshTokens.findByTokenHash(refreshTokenHasher.hash(rawRefreshToken))
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token."));
        if (!token.isActive(Instant.now())) {
            throw new BadCredentialsException("Invalid refresh token.");
        }
        return token;
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }
        return email.trim().toLowerCase();
    }
}

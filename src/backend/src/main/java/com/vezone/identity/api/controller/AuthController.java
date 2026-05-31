package com.vezone.identity.api.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vezone.identity.api.request.LoginRequest;
import com.vezone.identity.api.request.LogoutRequest;
import com.vezone.identity.api.request.RefreshRequest;
import com.vezone.identity.api.request.RegisterRequest;
import com.vezone.identity.api.response.AuthResponse;
import com.vezone.identity.api.response.SessionUserResponse;
import com.vezone.identity.application.command.LoginCommand;
import com.vezone.identity.application.command.LogoutCommand;
import com.vezone.identity.application.command.RefreshCommand;
import com.vezone.identity.application.command.RegisterCommand;
import com.vezone.identity.application.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AuthResponse.from(authService.register(new RegisterCommand(request.email(), request.password()))));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return AuthResponse.from(authService.login(new LoginCommand(request.email(), request.password())));
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return AuthResponse.from(authService.refresh(new RefreshCommand(request.refreshToken())));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(new LogoutCommand(request.refreshToken()));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public SessionUserResponse me(@AuthenticationPrincipal Jwt jwt, Principal principal) {
        String email = jwt != null ? jwt.getSubject() : principal.getName();
        return SessionUserResponse.from(authService.currentUser(email));
    }
}

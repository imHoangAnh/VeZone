package com.vezone.identity.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Validated
@ConfigurationProperties(prefix = "vezone.identity")
public record IdentitySecurityProperties(
        @NotBlank String jwtSecret,
        @Min(1) long accessTokenMinutes,
        @Min(1) long refreshTokenDays,
        String bootstrapAdminEmail,
        String bootstrapAdminPassword
) {
}

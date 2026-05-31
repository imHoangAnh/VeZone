package com.vezone.identity.application.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.vezone.identity.application.dto.AuthTokens;
import com.vezone.identity.application.dto.SessionUser;
import com.vezone.identity.infrastructure.security.IdentitySecurityProperties;

@Service
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final IdentitySecurityProperties properties;
    private final SecureRandom secureRandom = new SecureRandom();

    public TokenService(JwtEncoder jwtEncoder, IdentitySecurityProperties properties) {
        this.jwtEncoder = jwtEncoder;
        this.properties = properties;
    }

    public AuthTokens issue(SessionUser user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(properties.accessTokenMinutes(), ChronoUnit.MINUTES);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("vezone")
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(user.email())
                .claim("uid", user.id().toString())
                .claim("roles", user.roles())
                .claim("permissions", user.permissions())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String accessToken = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new AuthTokens(accessToken, newRefreshToken(), expiresAt);
    }

    private String newRefreshToken() {
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public Instant refreshExpiresAt() {
        return Instant.now().plus(properties.refreshTokenDays(), ChronoUnit.DAYS);
    }
}

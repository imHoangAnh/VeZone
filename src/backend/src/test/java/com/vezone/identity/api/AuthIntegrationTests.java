package com.vezone.identity.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.vezone.audit.infrastructure.persistence.AuditLogJpaRepository;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:auth;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "vezone.identity.jwt-secret=test-auth-secret-with-more-than-thirty-two-bytes",
        "vezone.identity.bootstrap-admin-email=admin@example.test",
        "vezone.identity.bootstrap-admin-password=Str0ngAdmin1"
})
@AutoConfigureMockMvc
class AuthIntegrationTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    AuditLogJpaRepository auditLogs;

    @Test
    void customerCanRegisterLoginRefreshLogoutAndReadCurrentSession() throws Exception {
        JsonNode registered = postJson("/api/auth/register", Map.of(
                "email", "customer-one@example.test",
                "password", "Str0ngPass1"
        ), 201);

        assertThat(registered.at("/user/roles").toString()).contains("CUSTOMER");
        String accessToken = registered.at("/tokens/accessToken").asText();
        String refreshToken = registered.at("/tokens/refreshToken").asText();

        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("customer-one@example.test"));

        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "email", "CUSTOMER-ONE@example.test",
                                "password", "Str0ngPass1"
                        ))))
                .andExpect(status().isBadRequest());

        JsonNode login = postJson("/api/auth/login", Map.of(
                "email", "customer-one@example.test",
                "password", "Str0ngPass1"
        ), 200);
        assertThat(login.at("/tokens/accessToken").asText()).isNotBlank();

        JsonNode refreshed = postJson("/api/auth/refresh", Map.of("refreshToken", refreshToken), 200);
        String rotatedRefreshToken = refreshed.at("/tokens/refreshToken").asText();
        assertThat(rotatedRefreshToken).isNotEqualTo(refreshToken);

        mvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of("refreshToken", refreshToken))))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of("refreshToken", rotatedRefreshToken))))
                .andExpect(status().isNoContent());

        mvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of("refreshToken", rotatedRefreshToken))))
                .andExpect(status().isUnauthorized());

        assertThat(auditLogs.countByAction("identity.register")).isGreaterThanOrEqualTo(1);
        assertThat(auditLogs.countByAction("identity.login")).isGreaterThanOrEqualTo(1);
        assertThat(auditLogs.countByAction("identity.refresh")).isGreaterThanOrEqualTo(1);
        assertThat(auditLogs.countByAction("identity.logout")).isGreaterThanOrEqualTo(1);
    }

    @Test
    void userAdministrationRequiresRbacManagePermission() throws Exception {
        JsonNode customer = postJson("/api/auth/register", Map.of(
                "email", "customer-two@example.test",
                "password", "Str0ngPass1"
        ), 201);
        String customerAccessToken = customer.at("/tokens/accessToken").asText();
        UUID customerId = UUID.fromString(customer.at("/user/id").asText());

        mvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users").header("Authorization", "Bearer " + customerAccessToken))
                .andExpect(status().isForbidden());

        JsonNode admin = postJson("/api/auth/login", Map.of(
                "email", "admin@example.test",
                "password", "Str0ngAdmin1"
        ), 200);
        String adminAccessToken = admin.at("/tokens/accessToken").asText();

        mvc.perform(get("/api/users").header("Authorization", "Bearer " + adminAccessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").exists());
        mvc.perform(get("/api/users/permissions").header("Authorization", "Bearer " + adminAccessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@ == 'rbac.manage')]").exists());

        mvc.perform(put("/api/users/{userId}/roles", customerId)
                        .header("Authorization", "Bearer " + adminAccessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of("roles", Set.of("ADMIN")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles[?(@ == 'ADMIN')]").exists())
                .andExpect(jsonPath("$.permissions[?(@ == 'rbac.manage')]").exists());

        assertThat(auditLogs.countByAction("identity.roles.update")).isGreaterThanOrEqualTo(1);
    }

    private JsonNode postJson(String path, Object body, int expectedStatus) throws Exception {
        String json = mvc.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(body)))
                .andExpect(status().is(expectedStatus))
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(json);
    }
}

# US-002 Identity Auth RBAC Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the VeZone MVP identity slice with customer registration, admin bootstrap, JWT access tokens, revocable refresh tokens, permission-based admin authorization, and audit proof.

**Architecture:** Keep domain/API boundaries aligned with the modular monolith: controllers parse DTOs and call identity application services, persistence stays in infrastructure packages, and Spring Security enforces bearer JWT permissions. Refresh tokens are opaque client credentials, stored only as SHA-256 hashes, and revoked/rotated server-side.

**Tech Stack:** Java 21, Spring Boot 3.5.x, Spring Security resource server JWT, Spring Data JPA, Hibernate dev DDL, PostgreSQL locally, H2 for endpoint integration tests, React 19/Vite TypeScript frontend contracts.

---

### Task 1: Backend Security Dependencies And Configuration

**Files:**
- Modify: `src/backend/pom.xml`
- Modify: `src/backend/src/main/resources/application.yml`

- [ ] Add `spring-boot-starter-oauth2-resource-server` and test H2 dependency.
- [ ] Add identity properties for JWT secret, access-token minutes, refresh-token days, and optional bootstrap admin credentials.
- [ ] Run `mvn -f src/backend/pom.xml test` to confirm the existing context still starts.

### Task 2: Identity Persistence And Audit Persistence

**Files:**
- Create files under `src/backend/src/main/java/com/vezone/identity/infrastructure/persistence/`
- Create files under `src/backend/src/main/java/com/vezone/audit/application/service/`
- Create files under `src/backend/src/main/java/com/vezone/audit/infrastructure/persistence/`

- [ ] Add JPA entities for users, roles, permissions, and refresh tokens with unique constraints.
- [ ] Add JPA repositories for identity lookup and token hash lookup.
- [ ] Add audit log entity, repository, and service for security/admin audit records.

### Task 3: Identity Application Services

**Files:**
- Create files under `src/backend/src/main/java/com/vezone/identity/application/`

- [ ] Add command/DTO records for register, login, refresh, logout, and role assignment.
- [ ] Add password policy and BCrypt-backed password service.
- [ ] Add token service using Spring's `JwtEncoder` and random refresh-token generation.
- [ ] Add auth service with register, login, refresh, logout, and current-session flows.
- [ ] Add user admin service for user/role/permission queries and role updates.
- [ ] Add bootstrap initializer for roles, permissions, customer role, admin role, and optional env admin.

### Task 4: Spring Security Boundary

**Files:**
- Create files under `src/backend/src/main/java/com/vezone/identity/infrastructure/security/`

- [ ] Configure stateless security, CORS, public auth endpoints, public health/OpenAPI endpoints, and JWT resource-server verification.
- [ ] Map JWT `permissions` claims to authorities such as `rbac.manage` and role claims to `ROLE_ADMIN`/`ROLE_CUSTOMER`.
- [ ] Expose `PasswordEncoder`, `AuthenticationManager`, `JwtEncoder`, and `JwtDecoder` beans.

### Task 5: REST API Contracts

**Files:**
- Create files under `src/backend/src/main/java/com/vezone/identity/api/`

- [ ] Add auth request/response DTOs and `AuthController`.
- [ ] Add user admin response DTOs and `UserAdminController`.
- [ ] Protect user admin routes with `@PreAuthorize("hasAuthority('rbac.manage')")`.

### Task 6: Backend Tests

**Files:**
- Create files under `src/backend/src/test/java/com/vezone/identity/`

- [ ] Add unit tests for password policy/hashing and refresh-token hashing.
- [ ] Add MockMvc integration tests for register, login, refresh rotation, logout revocation, session state, and permission enforcement.
- [ ] Add audit assertions for auth and role-update actions.
- [ ] Run `mvn -f src/backend/pom.xml test`.

### Task 7: Frontend Contracts

**Files:**
- Modify: `src/frontend/packages/api-client/src/index.ts`
- Modify: `src/frontend/packages/features/auth/src/index.ts`

- [ ] Add typed auth request/response contracts and auth-aware `apiFetch`.
- [ ] Add session types, permission helpers, and protected-route predicate helpers.
- [ ] Run `npm run typecheck --prefix src/frontend` and `npm run build --prefix src/frontend`.

### Task 8: Harness And Final Proof

**Files:**
- Modify: `docs/stories/epics/E02-identity/US-002-identity-auth-rbac.md`
- Modify: `docs/TEST_MATRIX.md`
- Modify: `docs/stories/epics/E02-identity/US-002-identity-auth-rbac/validation.md`

- [ ] Update US-002 status and evidence only after validation passes.
- [ ] Keep matrix proof columns aligned with actual evidence.
- [ ] Run `docker compose -f infra/docker-compose.yml ps` and `git diff --check`.

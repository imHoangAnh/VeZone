# US-002 Exec Plan

## Goal

Implement the MVP identity slice with JWT access tokens, revocable refresh
tokens, customer registration, bootstrapped admin setup, permission-based admin
authorization, and audit evidence.

## Scope

In scope:

- Backend identity and audit persistence models.
- Auth endpoints for register, login, refresh, logout, and current session.
- Admin `/api/users` endpoints protected by `rbac.manage`.
- Bootstrap roles, permissions, and optional admin user from environment.
- Frontend API/auth package contracts.
- Unit and integration tests.

Out of scope:

- Password reset and email verification.
- Production Flyway migrations.
- Real admin UI screens.
- Organizer or tenant-scoped roles.

## Risk Classification

Risk flags:

- Auth.
- Authorization.
- Data model.
- Audit/security.
- Public contracts.
- Weak proof.

Hard gates:

- Auth.
- Authorization.
- Audit/security.

## Work Phases

1. Add Spring resource-server dependency and identity configuration properties.
2. Add persistence entities and repositories for users, roles, permissions,
   refresh tokens, and audit logs.
3. Add application services for passwords, token issuing, auth commands, admin
   user commands, bootstrap data, and audit writing.
4. Add security configuration and JWT authority conversion.
5. Add auth and user controllers with request/response DTOs.
6. Add backend unit and integration tests.
7. Add frontend auth/API contracts and typecheck/build proof.
8. Update story, matrix, and validation evidence.

## Stop Conditions

Pause for human confirmation if:

- A product decision requires weakening backend authorization.
- A migration would delete or rewrite existing user data.
- A production secret needs to be committed.
- OAuth/social-login scope is requested inside US-002.

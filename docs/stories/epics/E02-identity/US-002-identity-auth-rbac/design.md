# US-002 Design

## Domain Model

Identity owns users, roles, permissions, refresh tokens, and security context
translation. Users have a unique email, BCrypt password hash, enabled flag, and
roles. Roles own permissions. Permissions are string authorities such as
`events.manage`, `orders.read`, `orders.refund`, `promotions.manage`, and
`rbac.manage`.

## Application Flow

- Register validates email/password input, creates a customer user, assigns the
  `CUSTOMER` role, and audits `identity.register`.
- Login authenticates email/password through Spring Security's
  `AuthenticationManager`, issues a JWT access token, creates a hashed refresh
  token record, and audits `identity.login`.
- Refresh hashes the supplied refresh token, verifies that the stored record is
  active and unexpired, revokes it, issues a new access/refresh pair, and audits
  `identity.refresh`.
- Logout revokes the supplied refresh token and audits `identity.logout`.
- Admin user queries and role updates require `rbac.manage`.

## Interface Contract

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `GET /api/auth/me`
- `GET /api/users`
- `GET /api/users/roles`
- `GET /api/users/permissions`
- `PUT /api/users/{id}/roles`

Request DTOs live under `identity.api.request`; response DTOs live under
`identity.api.response`. Controllers call application services, not JPA
repositories.

## Data Model

Hibernate `ddl-auto=update` creates development tables for users, roles,
permissions, join tables, refresh tokens, and audit logs. Refresh token values
are generated as random URL-safe strings and only SHA-256 hashes are persisted.
Unique constraints protect user email, role name, permission name, and refresh
token hashes.

## UI / Platform Impact

The frontend API client exposes auth-aware fetch helpers and the auth feature
package exposes session types, permission helpers, and route-guard predicates.
Apps remain smoke shells for this story.

## Observability

Security-sensitive auth actions and admin role changes write product audit log
records with actor, action, target type, target id, timestamp, and metadata.

## Alternatives Considered

1. Custom servlet JWT filter: rejected because Spring Security's resource
   server support provides standard bearer-token validation.
2. Storing raw refresh tokens: rejected because a database leak would expose
   active credentials.
3. Cookie-only tokens: deferred because the current frontend contract expects
   API client token attachment and route helpers.

# US-002 Overview

## Current Behavior

The backend has Spring Security on the classpath but no VeZone identity model,
token issuing flow, stored refresh tokens, or permission-based authorization.
The frontend auth package is a placeholder.

## Target Behavior

Customers can register and log in. Admins can be bootstrapped from environment
configuration. Login returns a backend-issued JWT access token plus a revocable
server-stored refresh token. Refresh rotates tokens, logout revokes refresh
tokens, `/api/auth/me` returns the current session, and `/api/users` admin
routes enforce `rbac.manage` on the backend.

## Affected Users

- Customer.
- Admin.

## Affected Product Docs

- `docs/product/domains.md`
- `docs/product/api-contract.md`
- `docs/product/data-infra-operations.md`
- `docs/product/frontend.md`

## Non-Goals

- Social login.
- Email verification.
- Password reset.
- Organizer roles.
- Production Flyway migrations.

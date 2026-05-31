# US-002 Identity, Auth, And RBAC

## Status

implemented

## Lane

high-risk

## Product Contract

Customers and admins can authenticate with backend-issued JWT access tokens and
server-stored revocable refresh tokens. Admin APIs enforce explicit
permission-based RBAC. Frontend route guards improve UX but never replace
backend authorization.

## Relevant Product Docs

- `docs/product/domains.md`
- `docs/product/api-contract.md`
- `docs/product/data-infra-operations.md`
- `docs/product/frontend.md`

## Acceptance Criteria

- Users can register or be seeded as customer/admin according to MVP setup.
- Passwords are stored with a strong password hashing algorithm.
- Login issues JWT access tokens and refresh tokens.
- Refresh tokens are persisted server-side and can be revoked.
- Roles and permissions are modeled for customer and admin access.
- Admin endpoints require permissions such as `events.manage`, `orders.read`,
  `orders.refund`, `promotions.manage`, and `rbac.manage`.
- Security-sensitive actions produce audit records where required.

## Design Notes

- Commands: register/login/refresh/logout; admin role and permission updates.
- Queries: current session, user list, role/permission list.
- API: `/api/auth`, `/api/users`.
- Tables: users, roles, permissions, user-role joins, role-permission joins,
  refresh tokens, audit logs.
- Domain rules: backend authorization is authoritative.
- UI surfaces: customer login/register, admin login, protected route helpers,
  permission-gated admin navigation.

## Validation

| Layer | Expected proof |
| --- | --- |
| Unit | Password policy/hash service, token service, permission checks. |
| Integration | Auth endpoints, refresh token revocation, admin permission enforcement. |
| E2E | Login redirects and protected admin/customer route behavior. |
| Platform | Secrets load from environment; no secrets committed. |
| Release | Security smoke plus audit log evidence before release. |

## Harness Delta

Created high-risk implementation artifacts under
`docs/stories/epics/E02-identity/US-002-identity-auth-rbac/`.

## Evidence

- `mvn -f src/backend/pom.xml test`: passed on 2026-05-31 with tests covering
  password hashing, refresh-token hashing, register/login/me, duplicate
  registration rejection, refresh-token rotation, logout revocation, anonymous
  admin rejection, customer admin rejection, admin `rbac.manage` access, role
  assignment, and audit records.
- `npm install --prefix src/frontend`: passed on 2026-05-31.
- `npm run typecheck --prefix src/frontend`: passed on 2026-05-31.
- `npm run build --prefix src/frontend`: passed on 2026-05-31.
- Customer dev server `http://localhost:5173`: returned HTTP 200 with root
  element present on 2026-05-31.
- Admin dev server `http://localhost:5174`: returned HTTP 200 with root
  element present on 2026-05-31.
- `docker compose -f infra/docker-compose.yml up -d`: passed on 2026-05-31.
- `docker compose -f infra/docker-compose.yml ps`: showed PostgreSQL and
  MinIO running and healthy on 2026-05-31.
- `docker compose -f infra/docker-compose.yml exec -T postgres pg_isready -U vezone -d vezone`:
  returned accepting connections on 2026-05-31.
- Live backend proof against Docker PostgreSQL on 2026-05-31:
  `GET /api/health` returned HTTP 200, seeded admin login succeeded,
  `GET /api/users` succeeded for the admin token, customer registration
  succeeded, and `GET /api/users` returned forbidden for the customer token.
- `git diff --check`: passed on 2026-05-31.

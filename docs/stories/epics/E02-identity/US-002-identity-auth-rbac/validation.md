# US-002 Validation

## Proof Strategy

US-002 is complete only when backend tests prove auth flows and backend
permission enforcement, frontend packages typecheck/build, Docker-backed
PostgreSQL remains available, and no secrets are committed.

## Test Plan

| Layer | Cases |
| --- | --- |
| Unit | Password hashing/matching, password policy rejection, refresh-token hashing, permission helper behavior. |
| Integration | Register, duplicate registration rejection, login, current session, refresh token rotation, logout revocation, anonymous admin rejection, customer admin rejection, admin `rbac.manage` access. |
| E2E | App shells still build; full browser login screens are out of scope for this story. |
| Platform | PostgreSQL container healthy; JWT secret and bootstrap admin settings load from environment/test properties. |
| Performance | Not required for MVP identity foundation. |
| Logs/Audit | Register, login, refresh, logout, and role update create audit records. |

## Fixtures

- Customer email: `customer@example.test`.
- Admin email: `admin@example.test`.
- Password: `Str0ngPass!`.
- JWT secret: test-only 256-bit-plus string from test properties.

## Commands

```powershell
mvn -f src/backend/pom.xml test
npm run typecheck --prefix src/frontend
npm run build --prefix src/frontend
docker compose -f infra/docker-compose.yml ps
git diff --check
```

## Acceptance Evidence

- `mvn -f src/backend/pom.xml test`: passed on 2026-05-31. Test suite ran 6
  tests with no failures or errors.
- `npm install --prefix src/frontend`: passed on 2026-05-31 with 0
  vulnerabilities.
- `npm run typecheck --prefix src/frontend`: passed on 2026-05-31.
- `npm run build --prefix src/frontend`: passed on 2026-05-31.
- Customer dev server `http://localhost:5173`: returned HTTP 200 with root
  element present on 2026-05-31.
- Admin dev server `http://localhost:5174`: returned HTTP 200 with root
  element present on 2026-05-31.
- Browser screenshot and console QA were not run because neither `agent-browser`
  nor Playwright is installed in this workspace.
- `docker compose -f infra/docker-compose.yml up -d`: passed on 2026-05-31.
- `docker compose -f infra/docker-compose.yml ps`: showed PostgreSQL and
  MinIO healthy on 2026-05-31.
- `docker compose -f infra/docker-compose.yml exec -T postgres pg_isready -U vezone -d vezone`:
  returned accepting connections on 2026-05-31.
- Live backend proof against Docker PostgreSQL on 2026-05-31:
  `GET /api/health` returned HTTP 200, seeded admin login succeeded,
  `GET /api/users` succeeded for the admin token, customer registration
  succeeded, and `GET /api/users` returned forbidden for the customer token.
- `git diff --check`: passed on 2026-05-31.

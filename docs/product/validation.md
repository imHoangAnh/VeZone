# VeZone Validation Contract

## Validation Ladder

No application validation scripts exist yet. As implementation begins, add the
smallest proof scripts that match the stack and keep this file current.

Expected ladder:

```text
validate:quick
  format, lint, typecheck, unit tests, architecture check

test:integration
  backend, database, provider, job, and service contract checks

test:e2e
  user-visible browser flows

test:platform
  Docker Compose, deployment, and runtime smoke checks

test:release
  full suite, OpenAPI/client generation, log checks, and performance smoke
```

## Current Commands

Backend:

```powershell
mvn -f src/backend/pom.xml test
```

Frontend:

```powershell
npm install --prefix src/frontend
npm run typecheck --prefix src/frontend
npm run build --prefix src/frontend
```

Local infrastructure:

```powershell
docker compose -f infra/docker-compose.yml config
docker compose -f infra/docker-compose.yml up -d
```

The `up -d` command requires Docker Desktop or another compatible Docker daemon
to be running.

## Required Backend Proof

- Seat hold creation prevents duplicate holds.
- Expired seat holds are released.
- The same seat cannot be sold twice.
- Pending payment expiration releases seats.
- VNPay callback signature validation behavior.
- VNPay callback idempotency.
- Successful payment confirms order once.
- Ticket issuance happens once per paid order.
- QR check-in validates ticket status.
- Repeated QR check-in is rejected or handled safely.

## Required Frontend Smoke Proof

Frontend tests are optional for initial MVP implementation, but the following
flows should gain smoke coverage before the MVP is considered complete:

- Customer event browsing.
- Seat selection.
- Checkout handoff.
- VNPay return page.
- Admin check-in.

## Matrix Rules

Rows in `docs/TEST_MATRIX.md` may be `planned` before implementation. Do not
mark a story `implemented` until there is executable proof or documented manual
validation evidence.

Unit proof covers domain and application rules. Integration proof covers
backend enforcement, database integrity, provider behavior, scheduled jobs, and
service contracts. E2E proof covers user-visible browser flows. Platform proof
covers Docker, deployment, runtime, or provider-environment behavior that lower
layers cannot prove.

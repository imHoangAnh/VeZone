# US-001 Project Foundation

## Status

implemented

## Lane

normal

## Product Contract

Create the local-first VeZone project skeleton: Spring Boot backend under
`src/backend`, frontend npm workspace under `src/frontend`, Docker Compose
infrastructure under `infra`, and initial validation commands. This story does
not implement product workflows.

## Relevant Product Docs

- `docs/product/architecture.md`
- `docs/product/data-infra-operations.md`
- `docs/product/validation.md`

## Acceptance Criteria

- Backend uses Java 21+, Spring Boot 3.x, Maven, root package `com.vezone`, and
  context-oriented package structure.
- Frontend uses React 19+, TypeScript, Vite, npm workspaces, Tailwind CSS,
  shadcn/ui, and the specified app/package layout.
- Docker Compose can start PostgreSQL and MinIO locally.
- Environment templates document required local variables without secrets.
- Initial validation commands exist for backend test/build and frontend
  typecheck/build once source is scaffolded.

## Design Notes

- Commands: Maven backend build/test; npm workspace frontend build/typecheck.
- Queries: none beyond health checks.
- API: optional health endpoint only.
- Tables: none required unless framework bootstrap needs a migration baseline.
- Domain rules: none implemented in this story.
- UI surfaces: empty customer/admin shells or placeholder routes only.

## Validation

| Layer | Expected proof |
| --- | --- |
| Unit | Backend context loads or minimal smoke test after Spring Boot scaffold exists. |
| Integration | Docker Compose starts PostgreSQL and MinIO and backend can connect when configured. |
| E2E | Customer/admin app shells render when dev servers exist. |
| Platform | Docker Compose health and environment loading are verified. |
| Release | Build scripts run locally; release proof is future work. |

## Harness Delta

Add concrete validation commands to `docs/product/validation.md` and the matrix
after scripts exist.

## Evidence

- `mvn -f src/backend/pom.xml test`: passed on 2026-05-31.
- `npm install --prefix src/frontend`: passed on 2026-05-31.
- `npm run typecheck --prefix src/frontend`: passed on 2026-05-31.
- `npm run build --prefix src/frontend`: passed on 2026-05-31.
- Customer dev server `http://localhost:5173`: returned HTTP 200 on
  2026-05-31.
- Admin dev server `http://localhost:5174`: returned HTTP 200 on 2026-05-31.
- `docker compose -f infra/docker-compose.yml config`: passed on 2026-05-31.
- `docker compose -f infra/docker-compose.yml up -d`: passed on 2026-05-31
  after Docker Desktop was started.
- `docker compose -f infra/docker-compose.yml ps`: showed `vezone-postgres`
  and `vezone-minio` running and healthy on 2026-05-31.
- `docker compose -f infra/docker-compose.yml exec -T postgres pg_isready -U vezone -d vezone`:
  returned accepting connections on 2026-05-31.
- `docker compose -f infra/docker-compose.yml exec -T postgres psql -U vezone -d vezone -c "select 1;"`:
  returned one row on 2026-05-31.
- `docker compose -f infra/docker-compose.yml exec -T minio mc ready local`:
  returned the local cluster ready on 2026-05-31.
- `Invoke-WebRequest -UseBasicParsing http://localhost:9000/minio/health/live`:
  returned HTTP 200 on 2026-05-31.

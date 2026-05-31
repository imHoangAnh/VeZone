# VeZone

VeZone is an event ticketing platform for assigned-seat events in Vietnam. 

## Product Scope

Customer web supports:

- Public event browsing and filtering.
- Event details, showtime selection, and assigned-seat selection.
- Login before seat holds and checkout.
- VNPay payment redirect and return handling.
- Order confirmation, account tickets, and cancellation requests.

Admin web supports:

- Venue, seating, event, showtime, and price management.
- Order, payment, ticket, cancellation, refund, promotion, media, RBAC, and
  audit operations.
- QR ticket check-in through a simple admin screen.

MVP non-goals include organizer accounts, visual seat-map editing, real email
delivery, VNPay refund API integration, external search, multi-language UI,
multi-currency support, native mobile apps, and production-grade observability.

## Stack

Backend:

- Java 21
- Spring Boot 3
- Spring Security
- Maven
- PostgreSQL
- JPA/Hibernate
- OpenAPI through springdoc
- VNPay for payments
- S3-compatible storage, with MinIO locally

Frontend:

- React 19
- TypeScript
- Vite
- npm workspaces
- Tailwind CSS
- shadcn/ui and Radix primitives
- TanStack Query as the expected server-state layer

Local infrastructure:

- Docker Compose
- PostgreSQL
- MinIO

## Repository Layout

```text
.
|-- AGENTS.md
|-- SPEC.md
|-- docs/
|   |-- product/
|   |-- stories/
|   |-- decisions/
|   `-- templates/
|-- infra/
|   |-- docker-compose.yml
|   |-- postgres/
|   `-- minio/
|-- scripts/
|   |-- harness
|   `-- bin/harness-cli
`-- src/
    |-- backend/
    `-- frontend/
```

Backend code lives under `src/backend/src/main/java/com/vezone` and is organized
by bounded context. Frontend code lives under `src/frontend` with two apps and
shared packages.

## Backend Architecture

The backend is one Spring Boot application using modular monolith boundaries.
It is not a Maven multi-module project in the MVP.

Each bounded context should follow this shape:

```text
com.vezone.<context>/
  domain/
  application/
  infrastructure/
  api/
```

Current and planned contexts include:

- `identity`: accounts, authentication, refresh tokens, roles, permissions.
- `catalog`: venues, seating charts, events, showtimes, prices, discovery.
- `booking`: seat holds, orders, payment deadlines, cancellations.
- `payment`: VNPay URL creation, return/IPN handling, idempotency.
- `ticketing`: QR ticket issuance, display, and check-in.
- `promotion`: promo codes and discount validation.
- `media`: event image and banner metadata backed by S3-compatible storage.
- `audit`: admin, security, booking, payment, refund, and check-in audit logs.
- `shared`: cross-cutting API errors, value objects, events, and utilities.

Boundary rules:

- Domain models are not JPA entities.
- JPA entities live in infrastructure persistence packages.
- Controllers do not access persistence directly.
- Unknown input is parsed at the boundary before it reaches application or
  domain code.
- Backend authorization is authoritative; frontend route guards are only UX.

## Frontend Architecture

The frontend workspace is under `src/frontend`:

```text
src/frontend/
  apps/
    customer-web/
    admin-web/
  packages/
    ui/
    api-client/
    shared/
    features/
      auth/
      catalog/
      booking/
      payment/
      ticketing/
      promotion/
      admin/
```

Apps own routing and shell composition. Feature packages own domain hooks,
models, query keys, and workflow-specific state. `packages/ui` should stay
generic and contain no domain business logic.

## Prerequisites

- Java 21
- Maven
- Node.js and npm
- Docker Desktop or another Docker Compose-compatible daemon

## Environment

Start from the checked-in examples:

```powershell
Copy-Item .env.example .env
Copy-Item src/backend/.env.example src/backend/.env
Copy-Item src/frontend/.env.example src/frontend/.env
```

Important local defaults:

- PostgreSQL: `localhost:5432`, database `vezone`, user `vezone`.
- MinIO API: `http://localhost:9000`.
- MinIO console: `http://localhost:9001`.
- Backend API: `http://localhost:8080/api`.
- Swagger UI: `http://localhost:8080/api/docs`.
- Customer web: `http://localhost:5173`.
- Admin web: `http://localhost:5174`.

Set `VEZONE_IDENTITY_JWT_SECRET` to a local secret with enough entropy before
using identity flows. VNPay variables can stay empty until payment integration
work needs sandbox credentials.

## Local Development

Start local infrastructure:

```powershell
docker compose -f infra/docker-compose.yml up -d
```

Run the backend:

```powershell
mvn -f src/backend/pom.xml spring-boot:run
```

Install frontend dependencies:

```powershell
npm install --prefix src/frontend
```

Run the customer web app:

```powershell
npm run dev:customer --prefix src/frontend
```

Run the admin web app:

```powershell
npm run dev:admin --prefix src/frontend
```

## Validation

Backend tests:

```powershell
mvn -f src/backend/pom.xml test
```

Frontend typecheck and build:

```powershell
npm run typecheck --prefix src/frontend
npm run build --prefix src/frontend
```

Docker Compose configuration check:

```powershell
docker compose -f infra/docker-compose.yml config
```

The validation contract lives in `docs/product/validation.md`. Do not mark
stories implemented unless executable proof or documented manual validation
exists.

## Harness Workflow

This repo uses Harness to keep agent and human work aligned. Before substantial
work, read:

- `AGENTS.md`
- `docs/HARNESS.md`
- `docs/FEATURE_INTAKE.md`
- `docs/ARCHITECTURE.md`
- `docs/CONTEXT_RULES.md`

Use the repo-local Harness entrypoint:

```powershell
scripts/harness query matrix
scripts/harness query backlog
scripts/harness intake --type "<type>" --summary "<summary>" --lane "<lane>"
scripts/harness trace --summary "<summary>" --outcome "<outcome>"
```

Harness records are stored in a local SQLite database and are not the product
source of truth. Product truth lives in `SPEC.md`, `docs/product/`,
`docs/stories/`, `docs/decisions/`, and executable validation.

## Key Docs

- `SPEC.md`: original MVP product and architecture specification.
- `docs/product/overview.md`: current product overview and success criteria.
- `docs/product/architecture.md`: current stack and architecture contract.
- `docs/product/api-contract.md`: REST API groups and contract notes.
- `docs/product/workflows.md`: customer and admin workflow rules.
- `docs/stories/backlog.md`: implementation backlog.
- `docs/decisions/`: durable decisions and tradeoffs.
- `docs/TRACE_SPEC.md`: expected Harness trace detail.

## Current State

The project has the foundation for the backend, frontend workspace, local
infrastructure, Harness docs, product docs, and initial identity/auth/RBAC work.
The MVP is still in active implementation; many product areas remain story
packets or package placeholders until their implementation stories are selected.

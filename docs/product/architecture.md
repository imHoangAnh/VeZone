# VeZone Architecture Contract

## Stack

Backend:

- Java 21+.
- Spring Boot 3.x.
- Spring Security.
- Maven.
- PostgreSQL.
- JPA/Hibernate for persistence.
- OpenAPI for REST API contracts.
- VNPay as the only payment provider.
- S3-compatible object storage for media, with MinIO locally.

Frontend:

- React 19+.
- TypeScript.
- Vite.
- npm workspaces.
- Tailwind CSS.
- shadcn/ui and Radix primitives.
- TanStack Query for server state.
- Local React state or a small store only for cross-component UI workflows.

Infrastructure:

- Docker Compose for PostgreSQL and MinIO.
- Environment-driven configuration for later cloud deployment.

## Repository Layout

```text
src/
  backend/
  frontend/
infra/
```

Backend source belongs in `src/backend`. Frontend source belongs in
`src/frontend`. Local infrastructure configuration belongs in `infra`.

## Backend Shape

The backend is one Spring Boot application. It is a modular monolith, not a
Maven multi-module project in the MVP. Code is organized by bounded context
under the root package `com.vezone`.

Each bounded context follows this structure:

```text
com.vezone.<context>/
  domain/
    model/
    service/
    event/
    repository/
  application/
    command/
    query/
    service/
    dto/
  infrastructure/
    persistence/
    mapper/
    integration/
  api/
    controller/
    request/
    response/
```

`com.vezone.shared` is for cross-cutting types only: value objects, API errors,
domain event bases, money/date/time helpers, and pagination contracts.

## Backend Boundary Rules

- Domain models are not JPA entities.
- JPA entities live in infrastructure persistence packages.
- Repository interfaces belong to domain or application packages.
- Repository implementations and mappers live in infrastructure packages.
- Controllers do not access persistence directly.
- Cross-context communication goes through application services, ports, or
  internal events.
- Unknown boundary input is parsed into typed requests, commands, DTOs, or
  value objects before it reaches inner layers.

## Frontend Shape

The frontend is an npm workspace monorepo under `src/frontend` with two apps
and shared packages:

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
```

Apps own routing and shell composition. Feature packages own domain hooks,
models, query keys, and workflow-specific state. `packages/ui` has no domain
business logic.

## Deployment Direction

Local development runs PostgreSQL and MinIO through Docker Compose, while the
backend and frontend run through Maven/npm during implementation. Cloud
deployment is future work and must preserve environment-driven configuration.

Before staging or production, database management must move from Hibernate
`ddl-auto` to Flyway migrations with `ddl-auto=validate`.

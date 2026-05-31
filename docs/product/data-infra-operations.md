# VeZone Data, Infrastructure, And Operations

## System Of Record

PostgreSQL is the system of record.

Expected major data areas:

- Users, roles, permissions, refresh tokens.
- Venues, seating charts, sections, rows, seats.
- Events, showtimes, prices.
- Seat holds, orders, order seats/items.
- Payment transactions.
- Issued tickets, check-in records.
- Promotion codes, promotion usage.
- Media assets.
- Cancellation requests, manual refund records.
- Audit logs.

The schema must support idempotency, expiration, and auditability for payment,
booking, and ticketing.

## Migration Strategy

Early local development may use Hibernate `ddl-auto` for speed. This is
development-only. Before staging or production, switch to Flyway migrations and
use `ddl-auto=validate`.

## Local Infrastructure

`infra/docker-compose.yml` should provide:

- PostgreSQL.
- MinIO.

Optional later local services include Mailpit, a reverse proxy, or
observability tooling. These remain out of MVP unless a story explicitly adds
them.

## Media Storage

MVP media stores event image and banner metadata in PostgreSQL and binary
objects in S3-compatible storage. Local development uses MinIO.

## Security

- Authentication uses backend-issued JWT access tokens.
- Refresh tokens are stored server-side and must be revocable.
- Passwords use a strong password hashing algorithm.
- Admin APIs require explicit permissions.
- Customer booking APIs require authenticated customer identity.
- VNPay callbacks validate signatures.
- QR tokens are hard to guess.
- Sensitive configuration comes from environment variables.
- Frontend route guards are UX only; backend authorization is authoritative.

US-002 requires `VEZONE_IDENTITY_JWT_SECRET` to be set outside tests. The
optional `VEZONE_BOOTSTRAP_ADMIN_EMAIL` and `VEZONE_BOOTSTRAP_ADMIN_PASSWORD`
settings create the first admin user during local/dev bootstrap when both are
present.

## Logging And Audit

MVP observability includes structured application logs and audit logs for admin,
security, booking, payment, cancellation, refund, and check-in actions.

Audit records include:

- Actor id.
- Actor role or permissions where useful.
- Action name.
- Target type.
- Target id.
- Timestamp.
- Metadata.

Metrics, tracing, dashboards, and alerting are future scope.

# Test Matrix

This file maps VeZone product behavior to proof.

Rows may be planned before implementation. Do not mark a row implemented until
tests or validation evidence exist.

## Status Values

| Status | Meaning |
| --- | --- |
| planned | Accepted as intended behavior, not implemented |
| in_progress | Actively being built |
| implemented | Implemented and proof exists |
| changed | Contract changed after earlier implementation |
| retired | No longer part of the product contract |

## Matrix

| Story | Contract | Unit | Integration | E2E | Platform | Status | Evidence |
| --- | --- | --- | --- | --- | --- | --- | --- |
| US-001 | Project foundation, local PostgreSQL/MinIO, backend/frontend skeleton, initial validation scripts | yes | yes | yes | yes | implemented | Backend test, frontend typecheck/build, frontend dev-server HTTP checks, Docker Compose config, Docker Compose startup, PostgreSQL readiness/query, and MinIO readiness/health passed on 2026-05-31. |
| US-002 | Identity, JWT auth, refresh tokens, roles, permissions, backend-enforced admin/customer authorization | yes | yes | yes | yes | implemented | Backend unit/integration tests, frontend typecheck/build, frontend dev-server HTTP checks, Docker Compose health, PostgreSQL readiness, live backend auth proof, and secret-placeholder review passed on 2026-05-31. |
| US-003 | Catalog, venues, structured seating, events, showtimes, prices, public discovery filters | no | no | no | no | planned | `docs/stories/epics/E03-catalog/US-003-catalog-seating-events.md` |
| US-004 | Seat availability, holds, checkout preparation, order lifecycle, expiration cleanup, duplicate-seat prevention | no | no | no | no | planned | `docs/stories/epics/E04-booking/US-004-seat-holds-orders-checkout.md` |
| US-005 | VNPay initiation, signed return/IPN handling, transaction logging, idempotent order confirmation | no | no | no | no | planned | `docs/stories/epics/E05-payment/US-005-vnpay-idempotency.md` |
| US-006 | Ticket issuance once per paid order, QR tickets, customer tickets, admin check-in, repeated check-in safety | no | no | no | no | planned | `docs/stories/epics/E06-ticketing/US-006-ticket-issuance-check-in.md` |
| US-007 | Customer cancellation requests, admin approval/rejection, manual refund records, refund audit trail | no | no | no | no | planned | `docs/stories/epics/E07-cancellations/US-007-cancellations-refunds.md` |
| US-008 | Promotions, media metadata and MinIO integration, admin monitoring, audit log management | no | no | no | no | planned | `docs/stories/epics/E08-admin-operations/US-008-promotions-media-audit-admin.md` |

## Evidence Rules

- Unit proof covers pure domain and application rules.
- Integration proof covers backend enforcement, data integrity, provider
  behavior, jobs, or service contracts.
- E2E proof covers user-visible browser flows.
- Platform proof covers only shell, deployment, mobile, desktop, or runtime
  behavior that cannot be proven in lower layers.
- A story can be implemented without every proof column if the story packet
  explains why.

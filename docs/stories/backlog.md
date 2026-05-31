# Story Backlog

This backlog is derived from `SPEC.md` and the living product docs under
`docs/product/`. Do not split every admin screen into a packet up front. Create
new packets when a slice enters implementation or when a product decision needs
a durable home.

## Candidate Epics

| Epic | Description | Status |
| --- | --- | --- |
| E01 Foundation | Local infrastructure, backend/frontend scaffolds, shared contracts, and first validation commands. | sliced |
| E02 Identity | Authentication, refresh tokens, customer/admin roles, permissions, and route/API authorization. | sliced |
| E03 Catalog | Venues, seating charts, events, showtimes, prices, and public discovery filters. | sliced |
| E04 Booking | Seat availability, holds, order lifecycle, checkout preparation, expiration cleanup. | sliced |
| E05 Payment | VNPay initiation, return/IPN handling, signature validation, provider logs, idempotency. | sliced |
| E06 Ticketing | Ticket issuance, QR tokens, customer tickets, admin check-in. | sliced |
| E07 Cancellations | Customer cancellation requests, admin approval/rejection, manual refund records. | sliced |
| E08 Admin Operations | Promotions, media metadata, operational dashboards, audit logs, and management screens. | sliced |

## Planned Story Packets

| Story | Packet | Primary docs | Status |
| --- | --- | --- | --- |
| US-001 | `docs/stories/epics/E01-foundation/US-001-project-foundation.md` | `architecture.md`, `data-infra-operations.md`, `validation.md` | planned |
| US-002 | `docs/stories/epics/E02-identity/US-002-identity-auth-rbac.md` | `domains.md`, `api-contract.md`, `data-infra-operations.md` | planned |
| US-003 | `docs/stories/epics/E03-catalog/US-003-catalog-seating-events.md` | `domains.md`, `api-contract.md`, `frontend.md` | planned |
| US-004 | `docs/stories/epics/E04-booking/US-004-seat-holds-orders-checkout.md` | `domains.md`, `workflows.md`, `validation.md` | planned |
| US-005 | `docs/stories/epics/E05-payment/US-005-vnpay-idempotency.md` | `domains.md`, `api-contract.md`, `validation.md` | planned |
| US-006 | `docs/stories/epics/E06-ticketing/US-006-ticket-issuance-check-in.md` | `domains.md`, `workflows.md`, `validation.md` | planned |
| US-007 | `docs/stories/epics/E07-cancellations/US-007-cancellations-refunds.md` | `workflows.md`, `domains.md`, `data-infra-operations.md` | planned |
| US-008 | `docs/stories/epics/E08-admin-operations/US-008-promotions-media-audit-admin.md` | `domains.md`, `frontend.md`, `data-infra-operations.md` | planned |

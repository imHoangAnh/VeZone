# US-006 Ticket Issuance And Check-In

## Status

planned

## Lane

high-risk

## Product Contract

Successful payment issues one QR ticket per purchased seat exactly once.
Customers can view issued tickets, and admins can validate and check in tickets
by QR token.

## Relevant Product Docs

- `docs/product/domains.md`
- `docs/product/workflows.md`
- `docs/product/api-contract.md`
- `docs/product/validation.md`

## Acceptance Criteria

- Tickets are issued only after confirmed successful payment.
- Each purchased seat produces exactly one ticket.
- Each ticket has a unique hard-to-guess QR token.
- Customers can view issued tickets in their account.
- Admin can enter or scan a QR token on a simple check-in page.
- Check-in validates ticket status, showtime, and already-checked-in state.
- Repeated check-in is rejected or handled safely.
- Ticket issuance and check-in actions create audit records where required.

## Design Notes

- Commands: issue tickets for paid order, check in ticket.
- Queries: customer ticket list/detail, admin ticket monitor, check-in lookup.
- API: `/api/tickets`, `/api/check-in`.
- Tables: issued tickets, check-in records, audit logs.
- Domain rules: issuance and check-in are idempotent/safe under retries.
- UI surfaces: customer My Tickets, admin check-in, admin issued-ticket monitor.

## Validation

| Layer | Expected proof |
| --- | --- |
| Unit | Token generation uniqueness boundary, ticket status checks, repeated check-in rejection. |
| Integration | Paid order issues tickets once; check-in persists correctly. |
| E2E | Customer ticket view and admin check-in smoke flow. |
| Platform | QR rendering/scanning fallback to token entry. |
| Release | Ticket issuance and repeated check-in tests pass. |

## Harness Delta

Keep ticket issuance proof linked to payment idempotency because these stories
share the duplicate-callback risk.

## Evidence

No implementation evidence yet.

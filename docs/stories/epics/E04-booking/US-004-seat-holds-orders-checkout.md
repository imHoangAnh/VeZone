# US-004 Seat Holds, Orders, And Checkout Preparation

## Status

planned

## Lane

high-risk

## Product Contract

Authenticated customers can hold selected seats for one showtime, review a
checkout summary, and create a pending-payment order. Holds and pending payment
deadlines prevent duplicate seat sales and expire safely.

## Relevant Product Docs

- `docs/product/domains.md`
- `docs/product/workflows.md`
- `docs/product/api-contract.md`
- `docs/product/validation.md`

## Acceptance Criteria

- Login is required before creating a hold.
- One hold/order is scoped to one showtime.
- Hold duration is 10 minutes during seat selection.
- Starting checkout extends the reservation until a payment deadline, for
  example 15 minutes.
- Active holds block other customers from holding or buying the same seats.
- Expired holds are ignored for availability.
- Expired pending-payment orders release seats.
- Cleanup job releases expired holds and expires stale pending-payment orders.

## Design Notes

- Commands: create hold, release hold, prepare checkout, expire holds, expire
  pending payments, request cancellation entry point.
- Queries: seat availability, hold details, order summary.
- API: `/api/seat-holds`, `/api/orders`.
- Tables: seat holds, orders, order seats/items, expiration timestamps.
- Domain rules: seat availability is derived, not directly edited by users.
- UI surfaces: customer seat selection, hold countdown, checkout summary,
  expired/unavailable seat states.

## Validation

| Layer | Expected proof |
| --- | --- |
| Unit | Hold lifecycle, order state transitions, derived seat availability. |
| Integration | Concurrent duplicate hold/sale prevention, expiration job behavior. |
| E2E | Customer seat selection to checkout summary smoke flow. |
| Platform | Scheduled cleanup behavior can run locally. |
| Release | No duplicate-seat regression tests pass. |

## Harness Delta

Matrix row must not move past planned until concurrency proof exists.

## Evidence

No implementation evidence yet.

# VeZone Domain Contract

## Context Map

| Context | Owns | Must not own |
| --- | --- | --- |
| `identity` | Users, passwords, JWT access tokens, refresh tokens, roles, permissions, security context. | Event catalog rules, seat availability, payments, tickets. |
| `catalog` | Venues, seating charts, sections, rows, seats, events, showtimes, ticket prices, discovery filters. | Holds, orders, payment state, issued tickets. |
| `booking` | Seat holds, order lifecycle, selected seats, payment deadlines, cancellation requests, manual refund association. | VNPay signature rules, QR token generation, event authoring. |
| `payment` | VNPay payment URL creation, return/IPN handling, signature validation, transaction logging, idempotent payment updates. | Catalog setup, ticket check-in UI, refund API integration. |
| `ticketing` | Issued tickets, QR tokens, ticket display, check-in validation, check-in records. | Payment provider callbacks, catalog setup. |
| `promotion` | Event/showtime promo codes, fixed/percentage discounts, validity, usage limits, checkout validation. | Payment capture, refunds. |
| `media` | Event image metadata, banner metadata, S3-compatible object storage integration, MinIO local support. | Event publication rules beyond media references. |
| `audit` | Audit log records for admin, security, booking, payment, cancellation, refund, and check-in actions. | Business state transitions themselves. |
| `shared` | Cross-cutting value objects, errors, domain event bases, money/date/time helpers, pagination. | Context-specific business rules. |

## Seat Availability

Seat availability for a showtime is derived from:

- Base seating chart.
- Active seat holds.
- Paid or ticket-issued orders.
- Admin manual locks.
- Show-specific unavailable seats.

Effective states:

- Available.
- Held.
- Sold.
- Locked.
- Unavailable.

Users do not directly edit seat state. Actions such as hold, payment success,
expiration, cancellation, and admin lock/unlock change the records that produce
effective availability.

## Seat Holds

- A seat hold lasts 10 minutes during selection.
- Holds belong to authenticated customers.
- Holds are scoped to one showtime.
- Holds must prevent other customers from holding or buying the same seats.
- Expired holds are ignored for availability and cleaned up by a scheduled job.
- Starting VNPay checkout extends the reservation until the payment deadline.

## Orders

One order contains seats for exactly one showtime.

Success path:

```text
Held -> PendingPayment -> Paid -> TicketIssued
```

Failure and operations paths:

```text
PendingPayment -> PaymentFailed
PendingPayment -> Expired
Paid/TicketIssued -> CancellationRequested -> CancellationApproved
Paid/TicketIssued -> CancellationRequested -> CancellationRejected
CancellationApproved -> RefundRecorded
```

Payment success moves the order to paid and triggers ticket issuance. Ticket
issuance must be idempotent. Expired pending payment orders release seats.
Cancellation approval does not call a VNPay refund API in the MVP.

## Payment Idempotency

VNPay integration must:

- Store provider transaction references.
- Store the VeZone order reference sent to VNPay.
- Store callback payload metadata.
- Verify VNPay signatures.
- Safely reconcile duplicate callbacks.
- Never confirm an order twice.
- Never issue duplicate tickets for the same order.
- Never release seats after a successful payment has already been confirmed.

## Tickets And Check-In

- Tickets are issued only after successful payment.
- Each purchased seat produces one ticket.
- Each ticket has a unique hard-to-guess QR token.
- Check-in validates token existence, ticket status, showtime validity, and
  whether the ticket has already been checked in.
- Repeated check-in is rejected or handled safely without corrupting state.

## Promotions

- Promo codes can be scoped to an event or showtime.
- Discounts can be fixed amount or percentage.
- Validity is constrained by date range and usage limit.
- Promotions are not stackable in MVP.
- Usage is counted only after successful order confirmation unless a later
  decision reserves usage during pending payment.

## Audit

Audit logs are product records and must include actor, action, target type,
target id, timestamp, and relevant metadata. Full before/after diffs are not
required for MVP.

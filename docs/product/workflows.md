# VeZone Workflows

## Customer Purchase Flow

```text
Home or Event Listing
-> Event Detail
-> Select Showtime
-> Select Seats
-> Hold Seats
-> Checkout Summary
-> VNPay Redirect
-> VNPay Return
-> Order Confirmation
-> My Tickets
```

Rules:

- Public users can browse events.
- Login is required before holding seats or booking.
- Seat selection is scoped to one showtime.
- Seat selection goes directly to checkout; there is no multi-event cart.
- The hold must prevent duplicate seat sale while active.
- VNPay success confirms the order once and issues tickets once.
- Payment failure, timeout, and expired pending payment release seats only when
  a successful payment has not already been confirmed.

## Cancellation Flow

```text
My Orders or My Tickets
-> Request Cancellation
-> Admin Review
-> Cancellation Approved or Rejected
-> Manual Refund Recorded if approved
```

Rules:

- Customers request cancellation; they do not directly cancel paid tickets.
- Admin approval is required.
- Refund handling is manual in MVP.
- VNPay refund API integration is future scope.
- Approved cancellations can be associated with manual refund records.

## Admin Operations Flow

```text
Admin Login
-> Dashboard
-> Manage Venues / Seating / Events / Showtimes / Prices
-> Manage Promotions / Media
-> Monitor Orders / Payments / Tickets
-> Approve or Reject Cancellation Requests
-> Record Manual Refunds
-> Check In Tickets
-> Manage RBAC
-> Review Audit Logs
```

Rules:

- Admin APIs require explicit permissions.
- Frontend route guards are only UX; backend authorization is authoritative.
- Admin seat lock/unlock affects effective availability but does not directly
  overwrite sold ticket records.
- Admin check-in works through QR code entry or QR scanning on a simple admin
  page.

## Email And Delivery Flow

MVP ticket delivery is account-based. Tickets are visible in the customer
account after issuance. The backend may generate an email delivery record or
outbox entry after ticket issuance, but it does not send real email in the MVP.

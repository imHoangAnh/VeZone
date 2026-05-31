# VeZone Product Overview

## Product

VeZone is an English-first event ticketing platform for assigned-seat events in
Vietnam. The MVP sells event tickets only. It does not sell travel products,
tours, attraction passes, or editorial commerce.

## Users

- Customer: browses public events, selects assigned seats, pays through VNPay,
  views QR tickets, and requests cancellations.
- Admin: operates the platform through a backoffice for catalog setup, sales
  monitoring, check-in, cancellation review, manual refund records, RBAC, media,
  promotions, and audit logs.

## Goals

- Let customers discover events, pick assigned seats, pay through VNPay, and
  receive QR tickets.
- Prevent duplicate seat sales through holds, payment deadlines, concurrency
  protection, and idempotent payment/ticket handling.
- Let admins run ticket sales without direct database edits.
- Keep the backend modular and the frontend feature-oriented so future product
  areas can be added without flattening domain boundaries.
- Keep local development pragmatic with Docker Compose for PostgreSQL and MinIO.

## MVP Scope

Customer web includes event discovery, filters, event details, showtime
selection, structured seat selection, login-before-hold, checkout summary,
VNPay redirect/return, order confirmation, ticket account view, and
cancellation requests.

Admin web includes dashboard, venues, seating charts, events, showtimes,
prices, promotions, media metadata, orders, payments, issued tickets,
cancellation review, manual refund records, manual seat lock/unlock, QR
check-in, users, roles, permissions, and audit logs.

## Non-Goals

- Multi-event or multi-showtime cart.
- Event organizer accounts.
- Visual drag-and-drop seat map editor.
- Real email delivery provider integration.
- Real VNPay refund API integration.
- External search engine.
- Multi-language UI.
- Multi-currency support.
- Production-grade metrics, tracing, and monitoring stack.
- Native mobile app or dedicated scanner app.

## Market Assumptions

- UI language: English-first.
- Currency: VND.
- Default timezone: Asia/Ho_Chi_Minh.
- Payment provider: VNPay only.

## Success Criteria

- Admin can create a venue, structured seating chart, event, showtime, and price.
- Customer can browse a published event and choose assigned seats.
- The system holds selected seats and prevents another customer from buying them
  during the hold.
- Customer can pay through VNPay.
- VNPay success confirms the order exactly once.
- QR tickets are issued exactly once.
- Customer can view tickets in account.
- Admin can check in a ticket by QR code.
- Customer can request cancellation.
- Admin can approve or reject cancellation and record manual refund information.
- Admin can manage basic promotions, media, roles, permissions, and audit logs.
- PostgreSQL and MinIO can run locally through Docker Compose.

## Domain Glossary

- Assigned seat: a specific section/row/seat for one showtime.
- Seat hold: a temporary reservation owned by an authenticated customer.
- Payment deadline: the extended reservation window after VNPay checkout starts.
- Order: one showtime purchase containing one or more selected seats.
- Ticket: one issued QR credential for one purchased seat.
- Check-in: admin validation and use of a ticket QR token.
- Cancellation request: customer request reviewed by admin; it does not perform
  an automatic refund in the MVP.
- Manual refund record: admin-entered evidence of refund handling outside
  VeZone.

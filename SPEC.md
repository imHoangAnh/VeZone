# VeZone MVP Product And Architecture Specification

## 1. Overview

VeZone is an English-first event ticketing platform for assigned-seat events in Vietnam. The MVP focuses on selling event tickets only, not travel products, tours, attraction passes, or editorial commerce.

The platform has two web applications:

- Customer Web: public event discovery, seat selection, VNPay checkout, account tickets, cancellation requests.
- Admin Web: operational backoffice for managing events, venues, seating, pricing, payments, tickets, check-in, promotions, media, RBAC, and audit logs.

The MVP should be buildable as a modular monolith backend with a domain-driven design mindset and a frontend monorepo with feature-oriented domain packages.

## 2. Goals

- Let customers discover events, select an assigned seat, pay through VNPay, and receive QR tickets.
- Prevent duplicate seat sales through seat holds, payment deadlines, and idempotent payment handling.
- Give admins enough backoffice functionality to operate real ticket sales without direct database edits.
- Keep architecture modular so later versions can add organizers, visual seat map editing, real email delivery, real refunds, richer search, and larger marketplace discovery.
- Use a pragmatic local-first setup that can later move toward cloud deployment.

## 3. Non-Goals

The following are explicitly out of scope for the MVP:

- Multi-event or multi-showtime cart.
- Event organizer accounts.
- Visual drag-and-drop seat map editor.
- Real email delivery provider integration.
- Real VNPay refund API integration.
- External search engine such as Meilisearch or Elasticsearch.
- Multi-language UI.
- Multi-currency support.
- Production-grade metrics, tracing, and monitoring stack.
- Native mobile app or dedicated scanner app.

## 4. Technology Stack

Backend:

- Java 21+
- Spring Boot 3.x
- Spring Security
- Maven
- PostgreSQL
- JPA/Hibernate for persistence
- OpenAPI for REST API contracts
- VNPay as the only payment provider in MVP
- S3-compatible object storage for media, using MinIO locally

Frontend:

- React 19+
- TypeScript
- Vite
- npm workspaces
- Tailwind CSS
- shadcn/ui
- Radix primitives
- TanStack Query
- Lightweight local state using React state or a small store only when needed

Infrastructure:

- Docker Compose for PostgreSQL and MinIO.
- Local-first development with environment-driven configuration for later cloud deployment.

Database migration strategy:

- Early local development may use Hibernate `ddl-auto` for speed.
- This is dev-only. Before staging or production, the project must switch to Flyway migrations and use `ddl-auto=validate`.

## 5. Repository Layout

The project should use this top-level layout:

```text
src/
  backend/
  frontend/
infra/
```

Backend source lives in `src/backend`.

Frontend source lives in `src/frontend`.

Infrastructure configuration lives in root-level `infra`.

This specification is saved as `outputs/SPEC.md` in the current Codex workspace, but `outputs` is not part of the intended VeZone source repository layout.

## 6. Product Scope

### 6.1 Customer Scope

Customers can:

- Browse public event listings.
- Filter events by category, date, location, and simple text search.
- View event details.
- Select a showtime.
- Select assigned seats from a structured section/row/seat view.
- Log in before holding or booking seats.
- Hold selected seats for a limited period.
- Review checkout summary.
- Pay through VNPay.
- Return from VNPay to order confirmation.
- View issued QR tickets in their account.
- Request cancellation for eligible paid orders or issued tickets.

### 6.2 Admin Scope

Admins can:

- Access a dashboard.
- Manage venues.
- Manage structured seating charts with sections, rows, and seats.
- Manage events.
- Manage showtimes.
- Manage ticket prices.
- Manage event or showtime scoped promotion codes.
- Manage media and banner metadata backed by S3-compatible storage.
- Monitor orders.
- Monitor payment transactions.
- Monitor issued tickets.
- Approve or reject customer cancellation requests.
- Record manual refund information.
- Manually lock or unlock seats when needed.
- Check in tickets by QR code entry or QR scanning through a simple admin page.
- Manage users, roles, and permissions.
- Review audit logs.

### 6.3 Localization And Market

- UI language: English-first.
- Currency: VND.
- Default timezone: Asia/Ho_Chi_Minh.
- Payment provider: VNPay only.

## 7. Core User Journeys

### 7.1 Customer Purchase Flow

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
- One order contains seats for exactly one showtime.
- Seat selection goes directly to checkout; there is no multi-event cart in MVP.

### 7.2 Cancellation Flow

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

### 7.3 Admin Operations Flow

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

## 8. Backend Architecture

### 8.1 Architectural Style

The backend is a single Spring Boot application using a modular monolith architecture. It is not a Maven multi-module project in the MVP. The code is organized by bounded context under the root package `com.vezone`.

The backend follows strict DDD for domain separation:

- Domain models are not JPA entities.
- JPA persistence entities live in infrastructure packages.
- Repository interfaces belong to the domain or application side.
- Repository implementations and mappers belong to infrastructure.
- Controllers do not access persistence directly.
- Cross-context communication should go through application services, ports, or internal events, not direct entity coupling.

### 8.2 Backend Package Pattern

Each bounded context should use this internal structure:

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

Shared code belongs in `com.vezone.shared` only when it is truly cross-cutting.

### 8.3 Bounded Contexts

#### identity

Responsibilities:

- User accounts.
- Authentication.
- JWT access tokens.
- Refresh tokens.
- Roles.
- Permissions.
- Security context integration.

MVP roles:

- Customer
- Admin

Authorization model:

- Permission-based RBAC matrix.
- Roles are assigned permissions such as `events.manage`, `orders.read`, `orders.refund`, `promotions.manage`, and `rbac.manage`.
- Server-side authorization is authoritative. The frontend may hide UI based on permissions, but backend endpoints must enforce permissions.

#### catalog

Responsibilities:

- Venues.
- Seating charts.
- Sections, rows, and seats.
- Events.
- Showtimes.
- Ticket prices.
- Event discovery.
- Event listing filters.

MVP seating model:

- Structured seating only.
- No visual seat map editor.
- Admin creates sections, rows, and seats.
- Customer chooses seats from a grid or structured list.

#### booking

Responsibilities:

- Seat holds.
- Order lifecycle.
- Order lines for selected seats.
- Payment deadline coordination.
- Cancellation requests.
- Manual refund record association.

Rules:

- One order equals one showtime.
- Seat hold duration is 10 minutes during seat selection.
- When checkout starts and VNPay payment is initiated, the reservation is extended until a payment deadline, for example 15 minutes.
- Expired holds and expired pending payments release seats.
- A scheduled cleanup job releases expired holds and expires stale pending payment orders.

#### payment

Responsibilities:

- VNPay payment URL creation.
- VNPay return URL handling.
- VNPay IPN/callback handling.
- VNPay signature validation.
- Payment transaction logging.
- Idempotent payment status updates.

Rules:

- VNPay is the only provider in MVP.
- Every VNPay callback or return event should be logged with provider reference data.
- Repeated callbacks must not confirm an order twice.
- Repeated callbacks must not issue duplicate tickets.
- Payment success confirms the order and triggers ticket issuance.
- Payment failure or timeout releases seats when appropriate.

#### ticketing

Responsibilities:

- Issued tickets.
- QR code token generation.
- Ticket display.
- Ticket check-in.

Rules:

- Tickets are issued only after confirmed successful payment.
- Each purchased seat produces one ticket.
- Each ticket has a unique QR token.
- Check-in validates the QR token, ticket status, showtime, and whether it has already been checked in.
- Simple admin check-in page is included in MVP.

#### promotion

Responsibilities:

- Event or showtime scoped promo codes.
- Fixed amount discounts.
- Percentage discounts.
- Usage limit.
- Valid date range.
- Promo validation during checkout.

Rules:

- Promotions are not stackable unless explicitly added later.
- Promotion usage must be counted only after successful order confirmation, or reserved safely during pending payment if needed to prevent overuse.

#### media

Responsibilities:

- Event image metadata.
- Banner metadata.
- S3-compatible object storage integration.
- MinIO local integration.

Rules:

- MVP stores event images and banners in S3-compatible storage.
- Local development uses MinIO.

#### audit

Responsibilities:

- Audit log records for admin, security, booking, payment, cancellation, refund, and check-in actions.

Rules:

- Audit logs should include actor, action, target type, target id, timestamp, and relevant metadata.
- Full before/after entity diff is not required in MVP.

#### shared

Responsibilities:

- Shared value objects where appropriate.
- Common error types.
- Domain event base types.
- Money/date/time helpers.
- Pagination contracts.
- API error response format.

## 9. Domain State Rules

### 9.1 Seat Availability

Seat availability for a showtime is derived from:

- Base seating chart.
- Active seat holds.
- Paid or ticket-issued orders.
- Admin manual locks.
- Show-specific unavailable seats.

Effective seat states:

- Available
- Held
- Sold
- Locked
- Unavailable

Users do not directly edit seat state. Actions such as hold, payment success, expiration, cancellation, and admin lock change the underlying records that determine availability.

### 9.2 Seat Hold Rules

- Seat holds last 10 minutes during selection.
- Holds belong to an authenticated customer.
- Holds are scoped to one showtime.
- Holds must prevent other customers from holding or purchasing the same seats.
- Expired holds are ignored for availability and cleaned up by a scheduled job.
- Starting VNPay checkout extends the reservation until the payment deadline.

### 9.3 Order State Model

Core success path:

```text
Held
 -> PendingPayment
 -> Paid
 -> TicketIssued
```

Failure and operations paths:

```text
PendingPayment -> PaymentFailed
PendingPayment -> Expired
Paid/TicketIssued -> CancellationRequested -> CancellationApproved
Paid/TicketIssued -> CancellationRequested -> CancellationRejected
CancellationApproved -> RefundRecorded
```

Rules:

- Payment success moves the order to paid and triggers ticket issuance.
- Ticket issuance must be idempotent.
- Expired pending payment orders release seats.
- Cancellation approval does not call VNPay refund API in MVP.
- Manual refund records document external refund handling.

### 9.4 Payment Idempotency

VNPay integration must be strict about idempotency:

- Store provider transaction reference.
- Store VeZone order reference sent to VNPay.
- Store callback payload metadata.
- Verify VNPay signatures.
- Ignore or safely reconcile duplicate callbacks.
- Never issue duplicate tickets for the same order.
- Never release seats after a payment has already been confirmed successful.

## 10. API Strategy

The backend exposes REST JSON APIs documented through OpenAPI.

API groups should align with bounded contexts:

- `/api/auth`
- `/api/users`
- `/api/events`
- `/api/venues`
- `/api/showtimes`
- `/api/seating`
- `/api/seat-holds`
- `/api/orders`
- `/api/payments/vnpay`
- `/api/tickets`
- `/api/check-in`
- `/api/promotions`
- `/api/media`
- `/api/admin`
- `/api/audit`

OpenAPI should be used as the frontend/backend contract. A generated TypeScript API client is preferred once the API stabilizes.

## 11. Frontend Architecture

### 11.1 Frontend Layout

The frontend lives in `src/frontend` and uses npm workspaces:

```text
src/frontend/
  package.json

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

### 11.2 App Responsibilities

`apps/customer-web`:

- Customer routing.
- Public event pages.
- Seat selection flow.
- Checkout flow.
- VNPay return handling.
- Account tickets.
- Cancellation requests.

`apps/admin-web`:

- Admin routing.
- Admin shell and navigation.
- Dashboard.
- Operational screens for events, venues, seating, pricing, orders, payments, tickets, promotions, media, RBAC, audit logs, cancellation review, refund records, and check-in.

Apps should compose feature packages rather than owning domain behavior directly.

### 11.3 Package Responsibilities

`packages/ui`:

- Generic reusable UI components.
- shadcn/ui based components.
- Layout primitives.
- Form primitives.
- No domain-specific business logic.

`packages/api-client`:

- API client setup.
- Generated OpenAPI client when available.
- Fetch wrappers.
- Auth token attachment.
- API error normalization.

`packages/shared`:

- Cross-app utilities.
- Money formatting.
- Date/time helpers.
- Common validation helpers.
- Shared frontend types that are not owned by one feature.

`packages/features/auth`:

- Login/register/session models.
- Auth hooks.
- Permission helpers.
- Protected route helpers.

`packages/features/catalog`:

- Event listing models.
- Event detail models.
- Venue/showtime client models.
- Listing filters and query keys.

`packages/features/booking`:

- Seat selection state.
- Seat hold hooks.
- Checkout preparation.
- Order summary models.

`packages/features/payment`:

- VNPay initiation helpers.
- Payment return handling models.
- Payment status query hooks.

`packages/features/ticketing`:

- Ticket display.
- QR ticket models.
- Check-in client logic shared by admin screens where appropriate.

`packages/features/promotion`:

- Promo code validation models.
- Promo admin forms.
- Discount display helpers.

`packages/features/admin`:

- Admin-only orchestration patterns.
- Admin navigation metadata.
- Admin dashboard widgets.
- Shared admin table/form helpers that are domain-aware.

### 11.4 Frontend State Management

- TanStack Query owns server state.
- Local React state is used for small UI state.
- A lightweight store may be used only for cross-component UI workflows such as seat selection or checkout steps.
- API response contracts should come from `packages/api-client`.
- Feature packages own query keys, hooks, and feature-level models.

## 12. Data And Persistence

PostgreSQL is the system of record.

Expected major data areas:

- Users
- Roles
- Permissions
- Refresh tokens
- Venues
- Seating charts
- Sections
- Rows
- Seats
- Events
- Showtimes
- Prices
- Seat holds
- Orders
- Order seats/items
- Payment transactions
- Issued tickets
- Check-in records
- Promotion codes
- Promotion usage
- Media assets
- Cancellation requests
- Manual refund records
- Audit logs

The precise schema will be designed during implementation planning. The important MVP rule is that payment, booking, and ticketing data must support idempotency, expiration, and auditability.

## 13. Infrastructure

Root-level `infra` should contain local infrastructure configuration:

```text
infra/
  docker-compose.yml
  postgres/
  minio/
```

MVP Docker Compose services:

- PostgreSQL
- MinIO

Optional later local services:

- Mailpit or another local email testing service.
- Reverse proxy.
- Observability tools.

Backend and frontend may run locally through Maven/npm during development. The configuration should be environment-driven so the same app can later be containerized or deployed to cloud infrastructure.

## 14. Email And Ticket Delivery

MVP ticket delivery includes:

- QR tickets available in the customer account.
- Email delivery record or outbox entry generated after ticket issuance.

MVP does not send real emails. The email outbox/log preserves the business flow while avoiding provider integration in the first version.

Future scope:

- SMTP provider.
- Resend, SendGrid, Mailgun, or another email API.
- Retryable email outbox worker.

## 15. Search And Discovery

MVP discovery uses PostgreSQL filtering and simple text search.

Supported filters:

- Category
- Date
- Location
- Search text
- Published status

External search and advanced recommendations are future scope.

## 16. Testing Strategy

Testing is intentionally minimal for MVP, but critical backend flows must be covered.

Required backend tests:

- Seat hold creation prevents duplicate holds.
- Expired seat holds are released.
- The same seat cannot be sold twice.
- Pending payment expiration releases seats.
- VNPay callback signature validation behavior.
- VNPay callback idempotency.
- Successful payment confirms order once.
- Ticket issuance happens once per paid order.
- QR check-in validates ticket status.
- Repeated QR check-in is rejected or handled safely.

Frontend tests are optional for the initial MVP, but smoke coverage should be added later for:

- Customer event browsing.
- Seat selection.
- Checkout handoff.
- VNPay return page.
- Admin check-in.

## 17. Observability And Audit

MVP observability:

- Structured application logs.
- Audit logs for admin, security, booking, payment, cancellation, refund, and check-in actions.

Audit logs should capture:

- Actor id.
- Actor role or permissions where useful.
- Action name.
- Target type.
- Target id.
- Timestamp.
- Metadata.

Metrics, tracing, dashboards, and alerting are future scope.

## 18. Security Requirements

- Authentication uses backend-issued JWT access tokens and refresh tokens.
- Refresh tokens must be stored and revocable server-side.
- Passwords must be hashed using a strong password hashing algorithm.
- Admin APIs require explicit permissions.
- Customer booking APIs require authenticated customer identity.
- VNPay callbacks must validate signatures.
- QR tokens must be hard to guess.
- Sensitive configuration must come from environment variables.
- Frontend route guards are UX only; backend authorization is authoritative.

## 19. MVP Success Criteria

The MVP is successful when:

- Admin can create a venue, structured seating chart, event, showtime, and price.
- Customer can browse a published event and choose assigned seats.
- The system holds selected seats and prevents another customer from buying them during the hold.
- Customer can pay through VNPay.
- VNPay success confirms the order exactly once.
- QR tickets are issued exactly once.
- Customer can view tickets in account.
- Admin can check in a ticket by QR code.
- Customer can request cancellation.
- Admin can approve or reject cancellation and record manual refund information.
- Admin can manage basic promotions, media, roles, permissions, and audit logs.
- PostgreSQL and MinIO can run locally through Docker Compose.

## 20. Future Scope

Likely post-MVP improvements:

- Organizer accounts and ownership-scoped backoffice.
- Visual seat map editor.
- Real email provider and retryable email outbox worker.
- VNPay refund API integration.
- Multi-event cart.
- Multi-language UI.
- Advanced homepage curation.
- PostgreSQL full-text search or external search engine.
- Mobile-optimized scanner PWA.
- Production deployment pipeline.
- Full metrics, tracing, alerting, and dashboards.
- Flyway migrations before staging/production.

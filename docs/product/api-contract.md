# VeZone API Contract

## Style

The backend exposes REST JSON APIs documented through OpenAPI. API groups align
with bounded contexts and must not expose persistence entities directly.

OpenAPI is the frontend/backend contract. Once the API stabilizes, the frontend
should prefer a generated TypeScript client under `src/frontend/packages/api-client`.

## API Groups

| API group | Owner | Purpose |
| --- | --- | --- |
| `/api/auth` | `identity` | Login, register, refresh, logout, session state. |
| `/api/users` | `identity` | User and role administration. |
| `/api/events` | `catalog` | Public event listing, event details, admin event management. |
| `/api/venues` | `catalog` | Venue management. |
| `/api/showtimes` | `catalog` | Showtime management and public showtime reads. |
| `/api/seating` | `catalog` | Seating charts, sections, rows, seats, seat availability reads. |
| `/api/seat-holds` | `booking` | Create, inspect, and release authenticated customer holds. |
| `/api/orders` | `booking` | Checkout preparation, order reads, cancellation requests. |
| `/api/payments/vnpay` | `payment` | VNPay initiation, return handling, IPN/callback handling. |
| `/api/tickets` | `ticketing` | Customer tickets and admin issued-ticket monitoring. |
| `/api/check-in` | `ticketing` | Admin QR token validation and check-in. |
| `/api/promotions` | `promotion` | Checkout validation and admin promotion management. |
| `/api/media` | `media` | Media metadata and object storage coordination. |
| `/api/admin` | cross-context | Admin dashboard composition and operational summaries. |
| `/api/audit` | `audit` | Admin audit log reads. |

## Contract Rules

- Controllers parse request bodies, params, query strings, identity claims, and
  provider payloads at the boundary.
- Controllers call application services, not repositories or JPA entities.
- Response DTOs are stable and documented through OpenAPI.
- Errors use a common API error response format from `shared`.
- Authenticated customer APIs derive customer identity from the server-side
  security context.
- Admin APIs enforce permission checks on the backend.
- VNPay return/IPN endpoints validate signatures before mutating payment or
  booking state.
- Idempotency rules must be represented in API behavior, not only in frontend
  guards.

## Implemented Identity Endpoints

US-002 implements:

- `POST /api/auth/register`: customer registration, returns session user and
  tokens.
- `POST /api/auth/login`: password login, returns session user and tokens.
- `POST /api/auth/refresh`: rotates a persisted refresh token and returns a
  new token pair.
- `POST /api/auth/logout`: revokes a refresh token.
- `GET /api/auth/me`: returns the authenticated session user.
- `GET /api/users`: lists users; requires `rbac.manage`.
- `GET /api/users/roles`: lists roles and permissions; requires
  `rbac.manage`.
- `GET /api/users/permissions`: lists permissions; requires `rbac.manage`.
- `PUT /api/users/{userId}/roles`: replaces a user's roles; requires
  `rbac.manage`.

Access tokens are bearer JWTs. Refresh tokens are opaque client credentials and
only SHA-256 hashes are persisted.

## Frontend Client Rules

- `packages/api-client` owns fetch setup, auth token attachment, generated
  clients when available, and API error normalization.
- Feature packages own query keys and hooks for their domain.
- Apps should not create one-off fetch wrappers that bypass `api-client`.

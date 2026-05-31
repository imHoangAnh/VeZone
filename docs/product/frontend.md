# VeZone Frontend Contract

## Workspace Layout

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

## App Ownership

`apps/customer-web` owns customer routing and shell composition for public event
pages, event detail, showtime and seat selection, checkout, VNPay return,
order confirmation, account tickets, and cancellation requests.

`apps/admin-web` owns admin routing and shell composition for dashboard,
venues, seating, events, showtimes, pricing, orders, payments, tickets,
promotions, media, RBAC, audit logs, cancellation review, refund records, and
check-in.

Apps compose feature packages. They should not own domain behavior directly.

## Package Ownership

| Package | Responsibility |
| --- | --- |
| `packages/ui` | Generic reusable UI components, shadcn/ui components, layout primitives, form primitives. No domain logic. |
| `packages/api-client` | API client setup, generated OpenAPI client, fetch wrappers, auth token attachment, API error normalization. |
| `packages/shared` | Money formatting, date/time helpers, common validation helpers, shared frontend types not owned by one feature. |
| `packages/features/auth` | Login/register/session models, auth hooks, permission helpers, protected route helpers. |
| `packages/features/catalog` | Event listing/detail models, venue/showtime client models, listing filters, query keys. |
| `packages/features/booking` | Seat selection state, seat hold hooks, checkout preparation, order summary models. |
| `packages/features/payment` | VNPay initiation helpers, payment return models, payment status query hooks. |
| `packages/features/ticketing` | Ticket display, QR ticket models, check-in client logic shared by admin screens where appropriate. |
| `packages/features/promotion` | Promo validation models, promo admin forms, discount display helpers. |
| `packages/features/admin` | Admin navigation metadata, dashboard widgets, domain-aware admin table/form helpers. |

## State Rules

- TanStack Query owns server state.
- Local React state owns small UI state.
- A lightweight store may be used only for cross-component workflows such as
  seat selection or checkout steps.
- API contracts come from `packages/api-client`.
- Feature packages own query keys and feature-level models.

## Implemented Auth Contracts

US-002 adds typed auth request/response models, `authApi`, authenticated
`apiFetch`, permission helpers, role helpers, and protected-route predicates.
Apps can use these helpers for UX gating, but backend authorization remains
authoritative.

## UI Rules

- Use shadcn/ui and Radix primitives for reusable controls.
- Use tables, filters, forms, dialogs, sheets, tabs, badges, alerts, skeletons,
  and empty states consistently in admin screens.
- Customer booking and checkout flows must show loading, error, expired hold,
  unavailable seat, and confirmation states.
- Backend authorization is authoritative; frontend permission helpers only hide
  or disable UI for user experience.

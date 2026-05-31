# US-003 Catalog, Seating, Events, Showtimes, And Prices

## Status

planned

## Lane

high-risk

## Product Contract

Admins can create venues, structured seating charts, events, showtimes, and
ticket prices. Customers can browse published events, filter listings, view
event details, choose a showtime, and see structured seat availability.

## Relevant Product Docs

- `docs/product/domains.md`
- `docs/product/api-contract.md`
- `docs/product/frontend.md`
- `docs/product/workflows.md`

## Acceptance Criteria

- Admin can manage venues.
- Admin can manage seating charts with sections, rows, and seats.
- Admin can manage events and showtimes.
- Admin can manage ticket prices.
- Public listing supports category, date, location, and simple text search.
- Event details include showtimes and customer-facing seat selection entry.
- Structured seating is used; visual drag-and-drop editing is out of scope.

## Design Notes

- Commands: create/update venue, seating chart, section, row, seat, event,
  showtime, price.
- Queries: public event listing/detail, showtime seat layout, admin catalog
  tables.
- API: `/api/events`, `/api/venues`, `/api/showtimes`, `/api/seating`.
- Tables: venues, seating charts, sections, rows, seats, events, showtimes,
  prices.
- Domain rules: catalog owns base seating and event publication, not holds or
  sold state.
- UI surfaces: customer event listing/detail, admin venue/seating/event/price
  management screens.

## Validation

| Layer | Expected proof |
| --- | --- |
| Unit | Catalog validation for seating hierarchy, publication status, price rules. |
| Integration | CRUD APIs and listing filters against PostgreSQL. |
| E2E | Customer browse/detail/showtime/seat layout smoke flow. |
| Platform | MinIO not required unless media is included in the same implementation slice. |
| Release | OpenAPI/client generation once contract stabilizes. |

## Harness Delta

Split media into `US-008` unless implementation requires event images during
the first catalog slice.

## Evidence

No implementation evidence yet.

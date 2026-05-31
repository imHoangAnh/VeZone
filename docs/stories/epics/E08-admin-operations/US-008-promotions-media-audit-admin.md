# US-008 Promotions, Media, Audit, And Admin Operations

## Status

planned

## Lane

high-risk

## Product Contract

Admins can manage promotions, media metadata, operational monitoring screens,
users/roles/permissions, and audit logs. Promotions can be validated during
checkout, media uses S3-compatible storage, and audit logs preserve operational
history.

## Relevant Product Docs

- `docs/product/domains.md`
- `docs/product/frontend.md`
- `docs/product/data-infra-operations.md`
- `docs/product/api-contract.md`

## Acceptance Criteria

- Admin can manage event or showtime scoped promotion codes.
- Promotions support fixed amount and percentage discounts.
- Promotions enforce usage limits and valid date ranges.
- Promotions are not stackable in MVP.
- Promotion usage is counted only after successful order confirmation unless a
  later decision reserves usage during pending payment.
- Admin can manage event image and banner metadata.
- Media objects integrate with S3-compatible storage; MinIO works locally.
- Admin can monitor orders, payments, issued tickets, and audit logs.
- Audit records include actor, action, target type, target id, timestamp, and
  metadata.

## Design Notes

- Commands: create/update promotion, validate promo, record usage, create media
  metadata, update media metadata, write audit log.
- Queries: promotion list/detail, media list/detail, admin dashboard widgets,
  audit log reads.
- API: `/api/promotions`, `/api/media`, `/api/admin`, `/api/audit`.
- Tables: promotion codes, promotion usage, media assets, audit logs.
- Domain rules: promo usage is not counted before successful confirmation in
  the MVP unless changed by decision.
- UI surfaces: admin promotion forms, media management, dashboard widgets,
  audit log table.

## Validation

| Layer | Expected proof |
| --- | --- |
| Unit | Promotion validation and discount calculation. |
| Integration | Promotion usage counting, media metadata persistence, audit log writes/reads. |
| E2E | Admin promotion/media/audit smoke flows after screens exist. |
| Platform | MinIO-backed media object flow works locally. |
| Release | Audit log visibility and media env checks pass. |

## Harness Delta

Split this packet if promotion, media, or audit work becomes too large for one
reviewable implementation slice.

## Evidence

No implementation evidence yet.

# US-007 Cancellations And Manual Refund Records

## Status

planned

## Lane

high-risk

## Product Contract

Customers can request cancellation for eligible paid orders or issued tickets.
Admins can approve or reject requests and record manual refund information for
approved cancellations. VeZone does not call VNPay refund APIs in the MVP.

## Relevant Product Docs

- `docs/product/workflows.md`
- `docs/product/domains.md`
- `docs/product/data-infra-operations.md`
- `docs/product/api-contract.md`

## Acceptance Criteria

- Customers can request cancellation from My Orders or My Tickets.
- Customers cannot directly cancel paid tickets.
- Admin approval is required.
- Admin can approve or reject each cancellation request.
- Approved cancellations can have manual refund records.
- Manual refund records document external refund handling.
- Cancellation and refund actions create audit records.
- VNPay refund API integration remains out of scope.

## Design Notes

- Commands: request cancellation, approve request, reject request, record manual
  refund.
- Queries: customer cancellation status, admin cancellation queue, refund
  record details.
- API: `/api/orders` plus admin cancellation/refund routes under the selected
  controller grouping.
- Tables: cancellation requests, manual refund records, audit logs.
- Domain rules: cancellation approval changes business status but does not
  perform provider refund.
- UI surfaces: customer cancellation request, admin review queue, refund record
  form.

## Validation

| Layer | Expected proof |
| --- | --- |
| Unit | Cancellation state transitions and eligibility checks. |
| Integration | Customer/admin authorization, approval/rejection persistence, refund record audit. |
| E2E | Customer request to admin review smoke flow. |
| Platform | No external refund provider calls. |
| Release | Audit proof for approval/rejection/refund record. |

## Harness Delta

Record a decision if cancellation approval later releases seats, voids tickets,
or changes ticket check-in eligibility beyond the current spec.

## Evidence

No implementation evidence yet.

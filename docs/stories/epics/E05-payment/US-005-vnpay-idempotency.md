# US-005 VNPay Payment And Idempotency

## Status

planned

## Lane

high-risk

## Product Contract

VeZone initiates VNPay payment for a pending order, handles VNPay return and
IPN/callback events, validates signatures, logs provider data, confirms
successful payments exactly once, and never issues duplicate tickets.

## Relevant Product Docs

- `docs/product/domains.md`
- `docs/product/api-contract.md`
- `docs/product/workflows.md`
- `docs/product/validation.md`

## Acceptance Criteria

- VNPay is the only payment provider.
- Payment initiation generates a provider URL for a pending-payment order.
- Return and IPN/callback endpoints validate VNPay signatures.
- Every provider event is logged with provider reference data and raw metadata
  required for audit/debugging.
- Duplicate callbacks are safely ignored or reconciled.
- Payment success confirms the order once.
- Payment success triggers ticket issuance once.
- Payment failure or timeout releases seats only when success has not already
  been confirmed.

## Design Notes

- Commands: initiate VNPay payment, process return, process IPN, reconcile
  duplicate callback.
- Queries: payment transaction status, order payment status.
- API: `/api/payments/vnpay`.
- Tables: payment transactions, provider references, callback payload metadata,
  order payment status fields.
- Domain rules: idempotency is enforced in backend transaction boundaries.
- UI surfaces: checkout redirect handoff, VNPay return page, payment status
  loading/success/failure states.

## Validation

| Layer | Expected proof |
| --- | --- |
| Unit | VNPay signature validation and idempotent state transition service. |
| Integration | Duplicate callback handling, success/failure/timeout behavior, ticket issuance trigger. |
| E2E | VNPay return page smoke with simulated provider responses. |
| Platform | VNPay secret/env handling and callback URL configuration. |
| Release | Payment idempotency tests are mandatory before release. |

## Harness Delta

This story should become a high-risk story folder with detailed design before
payment implementation begins.

## Evidence

No implementation evidence yet.

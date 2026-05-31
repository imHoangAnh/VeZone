# VeZone MVP Spec Intake

Date: 2026-05-31

## Source

- User-provided project specification: `SPEC.md`.
- Scope: VeZone MVP, an English-first assigned-seat event ticketing platform
  for Vietnam.

## Project Summary

VeZone sells assigned-seat event tickets through a customer web app and gives
administrators an operational backoffice for venues, seating, events,
showtimes, pricing, bookings, VNPay payments, tickets, check-in, promotions,
media, RBAC, and audit logs.

The MVP emphasizes correctness around seat availability, payment deadlines,
VNPay idempotency, and one-time ticket issuance. It excludes travel products,
organizer accounts, multi-event carts, visual seat-map editing, real email
delivery, real VNPay refunds, external search, multi-language UI, and native
mobile apps.

## Candidate Product Docs

| File | Purpose | Source sections |
| --- | --- | --- |
| `docs/product/overview.md` | Product purpose, scope, users, goals, non-goals, and market assumptions. | 1-7, 19-20 |
| `docs/product/architecture.md` | Runtime stack, repository layout, DDD modular monolith rules, and deployment shape. | 4-5, 8, 11, 13 |
| `docs/product/domains.md` | Bounded contexts, responsibilities, and cross-context communication rules. | 8-9, 12, 14-18 |
| `docs/product/workflows.md` | Customer purchase, cancellation, and admin operations journeys. | 6-7, 9, 19 |
| `docs/product/api-contract.md` | REST groups, OpenAPI contract, generated client expectations, and API ownership. | 10-11 |
| `docs/product/frontend.md` | Frontend app/package ownership and client-side state boundaries. | 11 |
| `docs/product/data-infra-operations.md` | PostgreSQL, MinIO, migrations, logs, audit, security, and environment rules. | 12-18 |
| `docs/product/validation.md` | Test strategy and proof expectations for the MVP. | 16, 19 |

## Candidate Epics

| Epic | Description | Status |
| --- | --- | --- |
| E01 | Project foundation, local infrastructure, backend/frontend skeleton, shared contracts. | sliced |
| E02 | Identity, authentication, refresh tokens, permissions, admin/customer access control. | sliced |
| E03 | Catalog, venues, structured seating, events, showtimes, pricing, discovery filters. | sliced |
| E04 | Booking, seat availability, holds, checkout preparation, order lifecycle, expiration jobs. | sliced |
| E05 | VNPay payment initiation, return/IPN handling, signature checks, idempotent status updates. | sliced |
| E06 | Ticket issuance, QR tokens, customer ticket display, and admin check-in. | sliced |
| E07 | Cancellation requests, admin review, approval/rejection, and manual refund records. | sliced |
| E08 | Promotions, media management, audit logs, and operational admin screens. | sliced |

## Architecture Questions

- Runtime stack: Java 21+, Spring Boot 3.x, Maven, React 19+, TypeScript, Vite,
  npm workspaces, Tailwind CSS, shadcn/ui, TanStack Query.
- Product surfaces: customer web, admin web, REST JSON backend, scheduled
  cleanup jobs, VNPay return/IPN endpoints, MinIO-backed media storage.
- Storage: PostgreSQL as system of record; MinIO locally for S3-compatible
  event image and banner objects.
- External providers: VNPay only for MVP payments; no real email provider and
  no real VNPay refund API.
- Deployment target: local-first through Docker Compose plus Maven/npm; cloud
  deployment remains environment-driven future work.
- Security model: backend-issued JWT access tokens, revocable refresh tokens,
  strong password hashing, permission-based RBAC, authoritative backend
  authorization, VNPay signature validation, hard-to-guess QR tokens.

## Validation Shape

| Layer | Expected proof |
| --- | --- |
| Unit | Domain and application rules for holds, order state transitions, payment idempotency, ticket issuance, QR check-in, promotion validation, and permission checks. |
| Integration | Spring Boot API tests with PostgreSQL for concurrency, uniqueness, expiration, VNPay callback handling, media metadata, and audit persistence. |
| E2E | Browser smoke flows for customer browsing, seat selection, checkout handoff, VNPay return, ticket display, admin check-in, and cancellation review. |
| Platform | Docker Compose health for PostgreSQL and MinIO; environment-driven backend/frontend startup; later deployment smoke checks. |
| Release | Full backend test suite, frontend build/typecheck, OpenAPI contract generation, and post-deploy runtime log scan when a platform target exists. |

## Open Decisions

- Exact database schema and indexes for seat holds, sold seats, provider
  transaction references, and ticket uniqueness.
- Whether frontend apps should be deployed separately or served behind one
  platform route later.
- Whether the customer checkout flow reserves promotion usage during pending
  payment or counts usage only after successful payment.
- Whether Flyway migration setup is part of the first foundation story or a
  pre-staging hardening story.
- Which QR payload shape is stored and shown to admins during check-in.

## First Story Candidates

- `US-001`: project foundation and local infrastructure.
- `US-002`: identity, auth, and RBAC.
- `US-003`: catalog, venues, seating, events, showtimes, and pricing.
- `US-004`: seat holds, checkout preparation, and order lifecycle.
- `US-005`: VNPay payment idempotency.
- `US-006`: ticket issuance and check-in.
- `US-007`: cancellation and manual refund workflow.
- `US-008`: promotions, media, audit, and admin operations.

## Harness Delta

- Product contract files were derived from `SPEC.md`.
- Story backlog and planned validation matrix rows were created.
- Durable Harness CLI recording is blocked until `scripts/bin/harness-cli` or
  `sqlite3` is available in this Windows workspace.

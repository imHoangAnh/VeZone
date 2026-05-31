# Product Docs

These files are the living product contract for VeZone. `SPEC.md` remains the
seed specification and historical snapshot; ongoing work should update the
smaller files here instead of extending the monolithic spec.

## Contract Files

| File | Purpose |
| --- | --- |
| `spec-intake.md` | Source summary, decomposition map, candidate epics, and open decisions. |
| `overview.md` | Product scope, roles, goals, non-goals, market assumptions, and glossary. |
| `architecture.md` | Backend, frontend, infrastructure, repository, and deployment architecture rules. |
| `domains.md` | Bounded contexts, ownership, and cross-context boundaries. |
| `workflows.md` | Customer purchase, cancellation, and admin operation journeys. |
| `api-contract.md` | REST API groups, OpenAPI expectations, and frontend client contract rules. |
| `frontend.md` | Frontend monorepo, app/package responsibilities, and state management rules. |
| `data-infra-operations.md` | Persistence, local infrastructure, security, audit, and operations expectations. |
| `validation.md` | MVP validation ladder and required backend/frontend proof. |

## Update Rule

When behavior changes:

1. Update the affected product doc.
2. Update or create the story packet.
3. Update durable proof status with `scripts/harness story add` or
   `scripts/harness story update`.
4. Record a decision if the change affects architecture, scope, risk, or a
   previously settled product rule.

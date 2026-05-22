# Sprint 1 Backend Parity Plan (Developer Agents)

## Problem Summary

Frontend Slice 1 + Slice 2 is complete, but backend parity is incomplete for Sprint 1 handoff in `docs/sprint-1/sprint1.md`.

Required contracts exist only partially:
- Implemented: `POST /api/auth/google` (returns access token, sets refresh cookie).
- Not aligned: `POST /api/admin/lecturers/register` (different path/payload/response; no admin authorization guard).
- Missing: enrollment and WebAuthn registration chain:
  - `POST /auth/enrollment/submit`
  - `POST /auth/webauthn/register/options`
  - `POST /auth/webauthn/register/verify`

Critical domain/data gaps discovered:
- `app_users` has no role, no admin flag, no enrollment lifecycle fields.
- Auth filter assigns only `ROLE_USER`; no role-based authorization.
- Standard error contract (`message`, `status_code`, `errors`) is not implemented.
- No audit persistence for required fields (`actor_user_id`, `target_email`, `action`, `status`, `attempt_count`, `tx_reference`, etc.).

## Approach

Implement Sprint 1 as a coordinated multi-agent delivery across domain, application, API, and infrastructure layers while preserving clean architecture boundaries. Prioritize registration contract parity first, then enrollment + WebAuthn chain, then QA closure.

### Producer routing decision (locked)

- Do **not** use `/admin/registration/*`.
- Admin APIs in this sprint must use `/admin/*` only (with optional `/api/admin/*` compatibility alias if needed by existing backend prefixing).

## Assumptions to validate early (Day 0 decision gate)

1. Endpoint base path strategy:
   - Current API uses `/api/*`, while handoff doc lists `/auth/*` and `/admin/*`.
   - Proposed approach: keep `/api/*` canonical internally and add compatibility aliases for handoff routes if FE expects non-`/api` paths.
2. WebAuthn options/verify payload shape:
   - Handoff defines endpoints but not full JSON schema.
   - Proposed approach: lock JSON contract with FE before implementation to avoid mismatched ceremony payloads.

## Agent Workplan

### Agent A — Contract + Architecture Baseline (producer-owned kickoff)
- Convert handoff requirements into a frozen API contract (OpenAPI updates for Sprint 1 endpoints and status codes).
- Document route prefix decision (`/api` vs no prefix) and lock it.
- Define exception taxonomy and error mapping matrix to standard response shape.
- Output: signed-off contract spec and implementation checklist.

### Agent B — Data Model & Liquibase Foundation
- Add Liquibase changesets for Sprint 1 identity lifecycle, for example:
  - user role fields (`role`, optional `is_admin` derived flag if needed),
  - registration/enrollment lifecycle fields (`enrollment_id`, `enrollment_secret_hash`, `enrollment_status`, `attempt_count`, lock/invalidation metadata),
  - credential dispatch tracking (`credential_dispatch_status`),
  - audit table for identity actions.
- Update JPA entities + repository adapters + domain models (no JPA annotations in domain).
- Keep domain invariants inside aggregate methods (single-use enrollment, attempt increment, invalidation transitions).
- Output: migration scripts + mapped domain/infrastructure model parity.

### Agent C — Auth and Authorization Hardening
- Update Google login flow to enforce Sprint 1 rules:
  - allowed domains only (`@gmail.com`, `@pnb.ac.id`),
  - registered users only,
  - status mapping: `401` invalid/expired token; `403` blocked domain or non-registered user.
- Include `role` and `isAdmin` claims in issued JWT.
- Update JWT filter/security context to map claims into authorities (admin/non-admin).
- Ensure refresh flow remains valid with updated claims strategy.
- Output: compliant `/auth/google` behavior and role-aware security context.

### Agent D — Admin Registration Endpoint Parity (highest priority)
- Implement `POST /admin/users` (and `/api/admin/users` alias strategy per contract decision).
- Request DTO: `email`, `role` with validation.
- Enforce admin-only access (401/403 behavior per spec).
- Domain rules:
  - allowed email domains only,
  - duplicate user/register conflict -> `409`,
  - single-user registration only.
- Orchestrate:
  - create/register user aggregate,
  - generate enrollment credentials,
  - dispatch credentials through existing gateway/adapter,
  - return `201` with required response payload (`status`, `email`, `role`, `enrollment_id`, `credential_dispatch_status`, `message`).
- Output: fully compliant registration endpoint and response contract.

### Agent E — Enrollment Submission Flow
- Implement `POST /auth/enrollment/submit` with authenticated principal.
- Validate `enrollment_id` + `enrollment_secret` against stored hashed secret.
- Enforce retry policy: max 5 failed attempts then invalidate enrollment and require admin re-issue.
- On success:
  - keep enrollment as pending-consumption,
  - issue registration challenge reference (`challenge_id`),
  - return `{ status: "accepted", webauthn_required: true, challenge_id }`.
- Output: enrollment state machine with retry/invalidation policy.

### Agent F — WebAuthn Registration Ceremony Endpoints
- Implement:
  - `POST /auth/webauthn/register/options`
  - `POST /auth/webauthn/register/verify`
- Wire challenge repository/state to ensure challenge validity and one-time use.
- Persist credential upon successful verify.
- Mark enrollment as consumed only after successful credential registration.
- Output: complete registration chain compatible with frontend ceremony.

### Agent G — Error Contract and Audit Trail
- Replace/extend global exception handling to always emit:
  - `message`
  - `status_code`
  - `errors` (list)
- Add typed application/domain exceptions for 400/401/403/409 mapping.
- Add audit event writing on registration/enrollment/webauthn/auth events (success and failure paths), including required fields from handoff.
- Output: uniform error envelope + audit persistence coverage.

### Agent H — QA and Regression Closure
- Add focused tests:
  - controller integration tests for required status codes/contracts,
  - use case tests for registration, retry lockout, and enrollment consumption,
  - security tests for admin guard and unauthorized paths.
- Validate QA targets from handoff:
  1. non-admin registration blocked (`403`);
  2. bad domain rejected with explicit error;
  3. duplicate registration returns `409`;
  4. success returns dispatch status;
  5. enrollment + webauthn chain preserves expected statuses/errors.
- Output: passing test suite and Sprint 1 parity sign-off evidence.

## Dependency Order

1. Agent A (contract lock) -> Agent B (schema/domain baseline)
2. Agent B -> Agents C and D
3. Agent D -> Agent E
4. Agent E -> Agent F
5. Agents C/D/E/F -> Agent G
6. Agent H runs continuously, final gate after G

## Definition of Done

- All Sprint 1 endpoints exist and match locked API contract.
- No `/admin/registration/*` route exists in final API surface.
- Required authz, domain, and retry rules are enforced.
- Error responses follow the standard format consistently.
- Audit records are written for required identity actions.
- QA acceptance targets in `docs/sprint-1/sprint1.md` pass end-to-end.

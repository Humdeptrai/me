# AGENTS.md — Backend Agent Instructions

This file applies to the **BE** project only.

The current repository may contain both `BE` and `FE`, but every instruction in this file is for Backend work.
Do not modify Frontend files unless the user explicitly asks.

## Source of truth for Backend

Before implementing or modifying any Backend module, read these files:

1. `docs/copilot/09_GLOBAL_VALIDATION_STANDARD.md`
2. `docs/copilot/10_MODULE_VALIDATION_DESIGN_TEMPLATE.md`
3. `docs/copilot/11_ERROR_CODE_AND_LOGGING_STANDARD.md`
4. `docs/prompts/PROMPT_VALIDATION_GATE.md`

For Community maintenance only, also read:

- `docs/modules/community/COMMUNITY_MODULE.md`

## Validation gate is mandatory

Before coding any module, the AI Agent must produce a validation design first.

The validation design must include:

1. Endpoints and auth/role requirements.
2. Request DTO fields.
3. Required rules.
4. Format rules.
5. Range/min/max rules.
6. Business rules.
7. Permission and ownership rules.
8. State transition rules.
9. Duplicate/idempotency rules.
10. Not found rules.
11. ErrorCode additions/reuse.
12. Logging rules.
13. Bad case tests.
14. Files that must not be touched.
15. Unclear rules that require user confirmation.

Do not code before this validation design is explicit.
If a business rule is unclear, stop and ask.

## Backend scope

Implement Backend only.

Do not implement:

- Frontend UI.
- React / TypeScript / CSS.
- AI services.
- Real WebSocket unless the module explicitly asks for it.
- Unrequested refactors.

## Existing project conventions

Follow existing project style.

Use:

- Existing `ApiResponse` wrapper.
- Existing `PageResponse` wrapper.
- Existing `AppException` and `ErrorCode` enum.
- Existing `SecurityUtils.requireCurrentUser()` when current user is needed.
- Existing package style under `com.antidev.be`.
- Existing service/controller/repository naming style.

Do not introduce a second response wrapper or a second error system.

## Validation principles

Every request DTO must use Bean Validation where possible.

Every controller method with request body must use:

```java
@Valid @RequestBody SomeRequest request
```

Basic validation belongs in DTOs.
Business validation belongs in services.
Permission validation belongs in services and optionally method security.
State transition validation must be explicit.

Every predictable bad case must map to `AppException(ErrorCode.*)`.
Do not expose stack traces or technical exception names to clients.

## Logging principles

Do not log sensitive data:

- password
- passwordHash
- OTP
- authorization header
- access token
- refresh token
- reset token

Client/business errors can be logged as `WARN` when useful.
Unexpected server errors must be logged as `ERROR` internally.

## Data protection

Do not expose sensitive fields in response DTOs.

Never expose:

- passwordHash
- token
- OTP
- refresh token
- internal security details

For user-facing notification or community responses, prefer `userId` and `userName` only.
Do not expose email unless the endpoint is explicitly admin-only and requires it.

## Module completion checklist

A Backend module is done only when it has:

- Entity/database model if needed.
- Request DTOs with validation.
- Response DTOs without sensitive fields.
- Repository queries.
- Service business logic.
- Controller endpoints.
- Permission checks.
- State transition checks if applicable.
- ErrorCode mapping.
- Happy case tests when test setup exists.
- Bad case tests or at least documented bad cases when test setup does not exist.
- Successful compile/build.

## Community status

Community Backend MVP has already been implemented.
Future agents should not restart Community from scratch.
Only maintain or extend Community when explicitly requested.

Community module documentation is archived at:

```text
docs/modules/community/COMMUNITY_MODULE.md
```

## Safe behavior for AI Agent

When unsure:

1. Do not guess.
2. Do not invent business rules.
3. Do not modify Auth/User/Security unless explicitly asked.
4. Ask the user for confirmation.
5. Prefer small, safe patches over large refactors.

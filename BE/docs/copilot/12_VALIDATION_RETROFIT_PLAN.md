# 12 — Validation Retrofit Plan

This plan is for existing modules that were implemented before the global validation standard.

Do not rewrite modules blindly. Audit and patch safely.

## Phase 1 — Inventory

List all controllers:

```text
BE/src/main/java/com/antidev/be/controller
```

For each controller, check:

- Does the endpoint accept request body?
- Does it use `@Valid @RequestBody`?
- Does it return `ApiResponse`?
- Does it expose sensitive data?
- Does it rely only on frontend validation?

## Phase 2 — DTO audit

List all request DTOs:

```text
BE/src/main/java/com/antidev/be/dto/request
```

For each field, decide:

- required or optional
- format
- min/max
- enum values
- normalization
- field-level ErrorCode

## Phase 3 — Service audit

For each service method, check:

- resource exists check
- active user check
- ownership check
- role/admin check
- duplicate action check
- state transition check
- date/time check
- business invariant check

## Phase 4 — GlobalExceptionHandler audit

Check if the project handles:

- `MethodArgumentNotValidException`
- `HttpMessageNotReadableException`
- `ConstraintViolationException`
- `MethodArgumentTypeMismatchException`
- `DataIntegrityViolationException`
- `AppException`
- generic `Exception`

If not, add safe handlers without changing response wrapper.

## Phase 5 — Auth/User validation patch

Priority checks:

- `AuthController.register/request` uses `@Valid`.
- `CreateUsersRequest.dateOfBirth` has required and past validation.
- DOB business rules enforce min/max age.
- email normalized to lowercase.
- phone format validated.
- gender enum/value validated.
- password length and safe upper bound validated.

Recommended DOB rules:

```text
DOB_REQUIRED
DOB_INVALID_FORMAT
DOB_MUST_BE_IN_PAST
USER_AGE_TOO_YOUNG
USER_AGE_TOO_OLD
```

## Phase 6 — Community validation patch

Community already has many validations. Re-check:

- Post content max length.
- Comment content max length.
- Parent comment belongs to same post.
- Comment depth limit.
- One emote per user per post.
- Saved folder belongs to current user.
- Report duplicate OPEN/UNDER_REVIEW blocked.
- Notification does not expose email.

## Phase 7 — Future modules

Before starting any new module, use:

```text
docs/copilot/10_MODULE_VALIDATION_DESIGN_TEMPLATE.md
```

Do not code first.
Validation design first.

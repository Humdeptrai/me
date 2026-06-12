# 10 — Module Validation Design Template

Before coding any module, fill this document for that module.

Do not implement code until this validation design is complete.

## Module name

```text
<ModuleName>
```

## 1. Endpoints

| Method | Path | Auth required | Role | Notes |
|---|---|---:|---|---|
| POST | /example | Yes | USER | Create resource |

## 2. Request DTO validation

| DTO | Field | Required | Format | Min/Max | Normalization | ErrorCode |
|---|---|---:|---|---|---|---|
| CreateExampleRequest | name | Yes | text | 1–100 | trim | NAME_REQUIRED / NAME_TOO_LONG |

Rules:

- Use Bean Validation in DTO where possible.
- Use custom/service validation for cross-field or business rules.

## 3. Business rules

| Rule | Where to validate | ErrorCode |
|---|---|---|
| User must be active | Service | ACCOUNT_INACTIVE |
| Resource must belong to current user | Service | FORBIDDEN |

## 4. Permission rules

| Action | Who can do it | ErrorCode if invalid |
|---|---|---|
| update resource | owner only | FORBIDDEN |
| admin hide | ADMIN only | FORBIDDEN |

## 5. State transition rules

| Current status | Allowed next status | Invalid transition ErrorCode |
|---|---|---|
| REQUESTED | ACCEPTED, REJECTED, CANCELLED | INVALID_STATUS_TRANSITION |

## 6. Duplicate/idempotency rules

| Action | Duplicate behavior | ErrorCode / Behavior |
|---|---|---|
| Save post twice | Reject | ALREADY_SAVED |
| Remove non-existing emote | Idempotent success | no error |

## 7. Not found rules

| Resource | Lookup field | ErrorCode |
|---|---|---|
| Post | postId | POST_NOT_FOUND |

## 8. ErrorCode additions

| ErrorCode | HTTP status | Message | Notes |
|---|---|---|---|
| EXAMPLE_NOT_FOUND | 404 | Example not found | New |

## 9. Logging rules

| Case | Log level | Data to log | Data not to log |
|---|---|---|---|
| Validation error | WARN | errorCode, endpoint, userId | token, password |
| Unexpected error | ERROR | stack trace, requestId | token, password |

## 10. Bad case tests

| Test name | Scenario | Expected ErrorCode |
|---|---|---|
| create_whenNameBlank_shouldReturnNameRequired | Blank name | NAME_REQUIRED |

## 11. Backward compatibility

List files that must not be touched:

```text
AuthController.java
AuthServiceImpl.java
User.java
SecurityConfig.java
```

## 12. AI Agent confirmation

Before coding, AI Agent must answer:

```text
Validation design complete: YES/NO
Unclear rules: <list>
Need user confirmation before coding: YES/NO
```

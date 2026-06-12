# 09 — Global Validation Standard

## 1. Purpose

This document defines mandatory validation rules for every Backend module.

The goal is to prevent invalid, inconsistent, malicious, or garbage data from entering the system.

This applies to:

- Auth
- User/Profile
- Community
- Notification
- Wallet/Coin
- Skill
- Matching
- Session
- Review
- Report/Moderation
- Chat
- Video Call
- Admin
- Any future module

## 2. Golden rules

1. Never trust client input.
2. Every request body must be validated with `@Valid`.
3. Basic validation belongs in request DTOs.
4. Business validation belongs in services.
5. Permission validation belongs in services and optionally method security.
6. State transition validation must be explicit.
7. Every predictable bad case should use `AppException(ErrorCode.*)`.
8. Do not expose stack trace or technical exception names to clients.
9. Do not return sensitive data in response DTOs.
10. If a rule is unclear, AI Agent must ask before coding.

## 3. Validation layers

### 3.1 Request format validation

Used for syntax and parsing.

Examples:

- UUID format.
- Date format.
- Enum value.
- JSON body shape.
- Email format.
- Phone format.

Expected examples:

```text
INVALID_DATE_FORMAT
INVALID_UUID_FORMAT
INVALID_ENUM_VALUE
EMAIL_INVALID
PHONE_INVALID
MALFORMED_JSON_REQUEST
```

### 3.2 Required validation

Used for missing required fields.

Examples:

```text
EMAIL_REQUIRED
PASSWORD_REQUIRED
DOB_REQUIRED
CONTENT_REQUIRED
REASON_REQUIRED
AMOUNT_REQUIRED
SESSION_TIME_REQUIRED
```

### 3.3 Range and size validation

Used for length, number, count, amount, and boundaries.

Examples:

```text
PASSWORD_TOO_SHORT
CONTENT_TOO_LONG
COMMENT_TOO_LONG
PAGE_SIZE_TOO_LARGE
RATING_OUT_OF_RANGE
AMOUNT_MUST_BE_POSITIVE
FILE_TOO_LARGE
```

### 3.4 Business validation

Used for product/business rules.

Examples:

```text
DOB_MUST_BE_IN_PAST
USER_AGE_TOO_YOUNG
USER_AGE_TOO_OLD
CANNOT_MATCH_SELF
POST_NOT_AVAILABLE
COMMENT_PARENT_INVALID
INSUFFICIENT_COIN
REPORT_ALREADY_EXISTS
SESSION_NOT_COMPLETED
```

### 3.5 Permission validation

Used for authorization and ownership.

Examples:

```text
USER_NOT_AUTHENTICATED
FORBIDDEN
ACCOUNT_INACTIVE
ACCOUNT_SUSPENDED
ACCOUNT_BANNED
POST_ACCESS_DENIED
COMMENT_ACCESS_DENIED
FOLDER_ACCESS_DENIED
```

### 3.6 State transition validation

Used for status changes.

Examples:

```text
INVALID_STATUS_TRANSITION
REPORT_ALREADY_PROCESSED
POST_ALREADY_DELETED
SESSION_ALREADY_COMPLETED
MATCH_REQUEST_ALREADY_CANCELLED
```

## 4. Controller rules

Every endpoint with request body must use:

```java
public ApiResponse<Response> create(@Valid @RequestBody CreateRequest request)
```

Do not write:

```java
public ApiResponse<Response> create(@RequestBody CreateRequest request)
```

because Bean Validation will not run.

## 5. DTO validation rules

Use Bean Validation where possible.

Examples:

```java
@NotBlank(message = "EMAIL_REQUIRED")
@Email(message = "EMAIL_INVALID")
private String email;

@NotBlank(message = "PASSWORD_REQUIRED")
@Size(min = 8, max = 72, message = "PASSWORD_SIZE_INVALID")
private String password;

@NotNull(message = "DOB_REQUIRED")
@Past(message = "DOB_MUST_BE_IN_PAST")
private LocalDate dateOfBirth;
```

For optional update DTO fields:

```java
@Size(max = 255, message = "TITLE_TOO_LONG")
private String title;
```

Do not use `@NotBlank` on optional update fields unless the field is required.

## 6. Service validation rules

Service must validate:

- resource exists
- current user exists
- account active state
- role/permission
- ownership
- duplicate action
- business invariants
- status transition
- cross-entity consistency
- transaction safety

Example:

```java
if (!post.isAuthor(currentUser)) {
    throw new AppException(ErrorCode.POST_ACCESS_DENIED);
}
```

## 7. Date and time rules

All date/time rules must be explicit.

### Date of birth

Recommended rules:

```text
Required on register.
Format: yyyy-MM-dd.
Must be before today.
Minimum age: 13.
Maximum age: 120.
```

Config suggestion:

```yaml
user:
  age:
    min: 13
    max: 120
```

### Session time

Recommended rules:

```text
startTime required
endTime required
startTime < endTime
cannot schedule official session before intro is completed
cannot complete session before start
cannot create session too far in the past
```

## 8. Money/Coin rules

For wallet/coin module:

```text
amount must be positive unless transaction type explicitly allows negative adjustment
balance must never become negative
every balance change must have transaction log
duplicate reward must be blocked
admin adjustment requires reason
```

## 9. String normalization

Before saving user-provided strings:

- trim leading/trailing spaces
- convert blank optional strings to null
- normalize case for unique names when needed
- never store raw HTML unless sanitized

Examples:

```text
email: trim + lowercase
category name: trim
hashtag: lowercase
userName: trim, preserve display case if needed
```

## 10. Pagination rules

Every list endpoint must enforce safe pagination:

```text
page default = 1
size default = 10 or 20
size max = 100
sort fields whitelist only
```

Do not allow arbitrary sort by unsafe/internal fields.

## 11. Sensitive data rule

Never expose these fields in response DTOs:

```text
passwordHash
password
OTP
refreshToken
accessToken
googleId
resetPasswordToken
authorization header
internal security fields
```

Email should not be exposed in public/community responses unless explicitly required.

## 12. File upload validation rule

For future upload feature:

```text
validate extension
validate MIME type
validate file size
randomize stored file name
never store base64 in DB
scan/limit content if possible
no SVG/GIF/ZIP/EXE/PDF in MVP unless explicitly required
```

## 13. AI Agent rule

Before coding any module, AI Agent must produce a validation design table using:

```text
docs/copilot/10_MODULE_VALIDATION_DESIGN_TEMPLATE.md
```

If the AI Agent cannot fill a rule, it must ask the user before coding.

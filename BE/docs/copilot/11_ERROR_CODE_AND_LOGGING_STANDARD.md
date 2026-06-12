# 11 — Error Code and Logging Standard

## 1. ErrorCode principles

Use existing `ErrorCode` enum style.
Do not replace it.
Do not introduce a second error system.

Every predictable client/business failure should map to an `ErrorCode`.

## 2. ErrorCode categories

Suggested ranges. Follow the project if it already has ranges.

```text
1000–1999 Auth/Security
2000–2999 User/Profile
3000–3999 Skill/Matching/Session
4000–4999 Community
5000–5999 Wallet/Coin/Mission
6000–6999 Notification
7000–7999 Chat/Realtime
9000–9999 System/Common
```

## 3. Naming convention

Use uppercase snake case.

Good:

```text
EMAIL_REQUIRED
EMAIL_INVALID
DOB_MUST_BE_IN_PAST
USER_AGE_TOO_YOUNG
POST_NOT_FOUND
INVALID_STATUS_TRANSITION
```

Bad:

```text
BAD_REQUEST
ERROR
INVALID
SOMETHING_WRONG
```

Generic codes are allowed only as fallback.

## 4. Message convention

Messages should be user-facing and clear.

Good:

```text
Email is required
Date of birth must be before today
User must be at least 13 years old
Post not found
```

Bad:

```text
Validation failed
NullPointerException
JSON parse error at line 1 column 20
```

## 5. Field validation response

For `MethodArgumentNotValidException`, return field-level information if possible.

Recommended shape if compatible with existing `ApiResponse`:

```json
{
  "code": 9001,
  "message": "Validation failed",
  "result": {
    "errors": [
      {
        "field": "dateOfBirth",
        "code": "DOB_MUST_BE_IN_PAST",
        "message": "Date of birth must be before today"
      }
    ]
  }
}
```

If the current response wrapper cannot support details yet, still return the first specific error code/message.

## 6. JSON parse errors

For malformed JSON/date/enum values, do not expose raw Jackson stack trace.

Recommended codes:

```text
MALFORMED_JSON_REQUEST
INVALID_DATE_FORMAT
INVALID_ENUM_VALUE
INVALID_UUID_FORMAT
```

## 7. Logging standard

### 7.1 4xx expected failures

Log level: `WARN` or no log if too noisy.

Log safe fields:

```text
requestId
userId
endpoint
method
errorCode
field
shortMessage
```

Do not log:

```text
password
passwordHash
OTP
authorization header
access token
refresh token
reset token
```

### 7.2 5xx unexpected failures

Log level: `ERROR`.

Log stack trace internally.
Do not expose stack trace to client.

## 8. RequestId

If possible, add or preserve request id/correlation id in logs.

Optional future improvement:

```text
X-Request-Id
```

## 9. AI Agent rule

When adding a new validation rule, AI Agent must also decide:

1. Is a new ErrorCode required?
2. What HTTP status should it map to?
3. Should it be logged?
4. Is this DTO validation or service validation?
5. Is a bad case test required?

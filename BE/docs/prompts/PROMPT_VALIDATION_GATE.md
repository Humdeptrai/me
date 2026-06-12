# Prompt — Validation Gate Before Coding Any Module

Use this prompt before implementing any current or future backend module.

```text
Before coding this module, read:

- docs/copilot/09_GLOBAL_VALIDATION_STANDARD.md
- docs/copilot/10_MODULE_VALIDATION_DESIGN_TEMPLATE.md
- docs/copilot/11_ERROR_CODE_AND_LOGGING_STANDARD.md

Do not write code yet.

First produce a validation design for the module with:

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

Rules:

- Do not implement until validation design is explicit.
- If any business rule is unclear, ask the user before coding.
- Every request body must use @Valid.
- Every predictable bad case must map to AppException/ErrorCode.
- Do not introduce a new response wrapper.
- Do not touch Auth/User/Security unless explicitly requested.
```

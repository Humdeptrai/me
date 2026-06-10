# 01 — Preserve Existing Auth/Register/Login

Register and login are already implemented. Community implementation must not break them.

## Protected files

Treat these files as protected:

```text
BE/src/main/java/com/antidev/be/controller/AuthController.java
BE/src/main/java/com/antidev/be/service/AuthService.java
BE/src/main/java/com/antidev/be/serviceImpl/AuthServiceImpl.java
BE/src/main/java/com/antidev/be/service/UserService.java
BE/src/main/java/com/antidev/be/serviceImpl/UserServiceImpl.java
BE/src/main/java/com/antidev/be/security/**
BE/src/main/java/com/antidev/be/entity/User.java
```

Do not edit protected files unless there is no other way.

If a protected file must be changed:

1. Stop.
2. Explain exactly why the change is needed.
3. Show the smallest possible change.
4. Ask for confirmation.

## Auth regression checklist

After implementing Community Backend, verify these flows still work:

```text
POST /auth/register/request
GET  /auth/register/confirm?email=...&otp=...
POST /auth/login
POST /auth/google
POST /auth/refresh
POST /auth/forgot-password
POST /auth/reset-password
```

## No auth rewrite rule

Do not:

- Rename `/auth/*` endpoints.
- Change token response fields.
- Change refresh-token logic.
- Change email verification flow.
- Change user creation flow.
- Change password hashing.
- Replace security config.
- Replace `ApiResponse` format.

## User relation rule

Community entities should reference the existing `User` entity.

Do not add reverse collections to `User` unless needed for compilation. Prefer unidirectional relations from Community entities to `User`.

Reason: unidirectional relations reduce risk of recursion, serialization issues, and auth regression.

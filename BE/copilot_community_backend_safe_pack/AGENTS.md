# AGENTS.md — Community Backend Safe Implementation

You are a coding agent working on the repository `Humdeptrai/me`, branch `feature/register`.

The project already has register/login/authentication features. Your task is to add new Backend features without breaking existing behavior.

## Must read first

Read these files before coding:

1. `COMMUNITY_MODULE.md`
2. `docs/copilot/00_REPO_CONTEXT.md`
3. `docs/copilot/01_PRESERVE_EXISTING_AUTH.md`
4. `docs/copilot/02_COMMUNITY_BACKEND_SCOPE.md`
5. `docs/copilot/04_COMMUNITY_IMPLEMENTATION_PLAN.md`

## Current project assumptions

- Backend root: `BE/`
- Frontend root: `FE/`
- Backend package: `com.antidev.be`
- Java version in project: 17
- Existing style: Spring Boot, JPA, Security, Lombok, MapStruct, PostgreSQL, H2 test
- Existing layered folders:
  - `controller`
  - `dto`
  - `entity`
  - `exception`
  - `mapper`
  - `repository`
  - `service`
  - `serviceImpl`
  - `security`
  - `base`

## Hard scope

Implement **Community Backend only**.

Do not implement:

- Frontend.
- React components.
- FE services.
- CSS.
- AI moderation.
- Realtime post updates.
- Rich text editor.
- Hashtags/trending/user mentions unless explicitly requested.

## Preserve existing features

Do not break:

- Register request.
- Register confirm.
- Login.
- Google login.
- Refresh token.
- Forgot password.
- Reset password.
- Existing user APIs.
- Existing JWT/security behavior.

## Files you should avoid modifying

Avoid editing these unless absolutely required:

```text
BE/src/main/java/com/antidev/be/controller/AuthController.java
BE/src/main/java/com/antidev/be/service/AuthService.java
BE/src/main/java/com/antidev/be/serviceImpl/AuthServiceImpl.java
BE/src/main/java/com/antidev/be/service/UserService.java
BE/src/main/java/com/antidev/be/serviceImpl/UserServiceImpl.java
BE/src/main/java/com/antidev/be/security/**
BE/src/main/java/com/antidev/be/entity/User.java
```

If you need to touch them, stop and ask first.

## Implementation target

Create/add only Community Backend files:

- Community entities.
- Repositories.
- DTOs.
- Services and serviceImpl.
- Controllers.
- Error codes.
- Community config properties if needed.
- Tests.

## Response style

Use the existing `ApiResponse` style from the project.
Do not introduce a new response wrapper.
Do not rename existing packages.
Do not change existing endpoint paths.

## Done means

Community Backend is done only when:

- App compiles.
- Existing auth tests still pass or manual smoke checklist is documented.
- Community endpoints are implemented.
- Authorization checks exist for owner-only actions.
- Admin-only actions are protected.
- Bad cases return existing `AppException` / `ErrorCode` style.

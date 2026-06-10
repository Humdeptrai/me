# 07 — Copilot Task Prompts

Use these prompts one by one with Copilot Agent.

## Prompt 01 — Inspect only

```text
Read AGENTS.md, .github/copilot-instructions.md, docs/copilot/*.md, and COMMUNITY_MODULE.md.
Inspect the existing BE structure, especially ApiResponse, BaseEntity, User, ErrorCode, AppException, GlobalExceptionHandler, AuthController, UserController, and security conventions.
Do not code yet.
Summarize how the current auth works, how to get current user, whether API prefix /api/v1 is configured, and which files you must not touch.
```

## Prompt 02 — Compile baseline

```text
Before implementing Community, run the backend baseline check:
cd BE
./mvnw test
If tests fail due to existing environment/config, report the error clearly.
Do not modify Auth/Register/Login to make unrelated tests pass.
```

## Prompt 03 — Add Community entities and enums

```text
Implement only Community backend entities and enums from COMMUNITY_MODULE.md.
Add Post, Comment, PostEmote, SavedPost, SavedPostFolder, and Category only if no compatible Category exists.
Use existing BaseEntity if compatible.
Use UUID ID style because existing User.userId is UUID.
Reference existing User with ManyToOne, but do not modify User.java.
Do not create or modify FE files.
Do not touch AuthController/AuthService/Security.
```

## Prompt 04 — Add repositories and DTOs

```text
Add Community repositories and DTOs only.
Follow existing package conventions under BE/src/main/java/com/antidev/be.
Add request DTOs with jakarta validation.
Add response DTOs that do not expose passwordHash/googleId/token fields.
Do not return JPA entities from controllers.
```

## Prompt 05 — Add services and business rules

```text
Implement Community services and serviceImpl classes.
Business rules must live in service layer.
Implement ownership checks, post/comment status checks, nested comment validation, one-emote-per-user-per-post, one-save-per-user-per-post, and folder ownership checks.
Use AppException and extend ErrorCode using the existing int-code style.
Do not rewrite exception handling.
```

## Prompt 06 — Add controllers

```text
Implement Community controllers only:
PostController, CommentController, PostInteractionController, SavedPostFolderController, CategoryController.
Use existing ApiResponse style.
Use existing method for current authenticated user.
Keep frontend untouched.
Do not change existing /auth endpoints.
```

## Prompt 07 — Add config safely

```text
Add community config in application.yaml if needed.
Use default values from COMMUNITY_MODULE.md.
Set daily-post-reward.enabled=false for now unless Wallet module already exists.
Do not implement Wallet integration yet.
```

## Prompt 08 — Add tests and verify no regression

```text
Add tests for Community happy cases and bad cases.
Run:
cd BE
./mvnw test
Then check git diff.
Protected auth files must not be changed:
AuthController, AuthService, AuthServiceImpl, UserService, UserServiceImpl, security package, User entity.
If any protected file changed, explain why and ask before finalizing.
```

## Prompt 09 — Final review

```text
Review the implementation against docs/copilot/06_COMMUNITY_TESTING_CHECKLIST.md.
Confirm:
- FE untouched.
- Auth/Register/Login untouched.
- Community endpoints compile.
- Existing ApiResponse used.
- ErrorCode extended, not replaced.
- User entity not modified.
- No AI/realtime/rich text/trending added.
Provide final changed file list and test result.
```

# 00 — Repo Context

Repository:

```text
https://github.com/Humdeptrai/me/tree/feature/register
```

Current visible structure:

```text
BE/
FE/
COMMUNITY_MODULE.md
```

Backend structure already exists:

```text
BE/src/main/java/com/antidev/be
├── base
├── common
├── config
├── constant
├── controller
├── dataInitializer
├── dto
├── entity
├── exception
├── mapper
├── properties
├── repository
├── security
├── service
├── serviceImpl
├── utils
└── BeApplication.java
```

## Current backend stack observed

From `BE/pom.xml`:

- Spring Boot parent: `4.0.6`
- Java: `17`
- JPA
- Security
- Web
- Mail
- WebFlux
- OAuth2 Resource Server
- Validation
- PostgreSQL runtime
- Lombok
- MapStruct
- Springdoc OpenAPI
- H2 test
- Spring Security Test

From `BE/compose.yaml`:

- PostgreSQL 17
- Database: `sep_490_peer_skill_exchange_platform_db`
- Host port: `5433`

## Existing auth/user files observed

Controllers currently include:

```text
AuthController.java
UserController.java
```

Entities currently include:

```text
User.java
Role.java
RefreshToken.java
PasswordResetToken.java
TemporaryRegistration.java
```

Exception files currently include:

```text
AppException.java
ErrorCode.java
GlobalExceptionHandler.java
ValidationErrorsException.java
```

## Existing response style

Follow existing `ApiResponse` style. Do not introduce a new response wrapper.

Example shape used by existing controller:

```java
ResponseEntity.ok(ApiResponse.builder()
    .code(200)
    .message("...")
    .result(data)
    .build())
```

## Existing auth endpoints observed

`AuthController` already contains:

```text
POST /auth/login
POST /auth/google
POST /auth/refresh
POST /auth/register/request
GET  /auth/register/confirm
POST /auth/forgot-password
POST /auth/reset-password
```

Do not change these while implementing Community Backend.

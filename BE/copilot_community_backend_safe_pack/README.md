# Copilot Community Backend Safe Pack

Bộ file này dùng cho repo:

```text
https://github.com/Humdeptrai/me/tree/feature/register
```

Mục tiêu chính:

- Cho Copilot Agent triển khai **Community Backend** theo `COMMUNITY_MODULE.md`.
- Không làm ảnh hưởng chức năng đã có: register, login, refresh token, forgot/reset password, Google login.
- Không triển khai Frontend ở giai đoạn này.
- Không refactor Auth/Security/User nếu không thật sự bắt buộc.
- Bám theo cấu trúc hiện tại của repo: `BE/src/main/java/com/antidev/be/...`.

## Cách dùng

Copy toàn bộ pack này vào root repo, ngang cấp với `BE`, `FE`, `COMMUNITY_MODULE.md`.

Sau khi copy, repo nên có:

```text
.
├── AGENTS.md
├── COMMUNITY_MODULE.md
├── BE/
├── FE/
├── .github/
│   ├── copilot-instructions.md
│   └── instructions/
│       ├── backend-safe-extension.instructions.md
│       └── community-backend.instructions.md
└── docs/
    └── copilot/
        ├── 00_REPO_CONTEXT.md
        ├── 01_PRESERVE_EXISTING_AUTH.md
        ├── 02_COMMUNITY_BACKEND_SCOPE.md
        ├── 03_COMMUNITY_API_CONTRACT.md
        ├── 04_COMMUNITY_IMPLEMENTATION_PLAN.md
        ├── 05_COMMUNITY_VALIDATION_AND_SECURITY.md
        ├── 06_COMMUNITY_TESTING_CHECKLIST.md
        ├── 07_COPILOT_TASK_PROMPTS.md
        └── 08_COMMUNITY_MODULE_BACKEND_ONLY.md
```

## Lệnh nên yêu cầu Copilot chạy trước khi code

```bash
cd BE
./mvnw test
```

Nếu test hiện tại fail do môi trường local, Copilot phải báo rõ lỗi và không tự sửa Auth/Register/Login khi chưa được yêu cầu.

## Nguyên tắc quan trọng nhất

Copilot chỉ được thêm module Community Backend. Nếu cần sửa file Auth/Login/Register/Security/User core, phải giải thích lý do và hỏi lại trước.

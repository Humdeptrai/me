# PEER-TO-PEER SKILL EXCHANGE PLATFORM

**File:** `peer_to_peer_skill_exchange_system_design.md`  
**Mục đích:** Đặc tả hệ thống final để Developer / Copilot AI Agent / AI Coding Agent có thể dựa vào triển khai dự án.  
**Dự án:** Nền tảng kết nối trao đổi kỹ năng — Peer-to-Peer Skill Exchange Platform  
**Trạng thái:** Final System Design dựa trên các quyết định đã chốt trong bản `peer_to_peer_skill_exchange_chot_v2.md`.

---

## 0. Nguyên tắc đọc tài liệu này cho AI Agent

Tài liệu này được viết để AI Agent có thể triển khai theo module.

Khi code, ưu tiên theo thứ tự:

1. Đọc business rules.
2. Tạo database/entity.
3. Tạo service xử lý nghiệp vụ.
4. Tạo API endpoint.
5. Tạo validation.
6. Tạo happy case test.
7. Tạo bad case test.
8. Tạo UI sau khi API ổn định.

Không code theo giao diện trước.  
Không hard-code các giá trị coin/phí/thời lượng nếu tài liệu ghi là `CONFIGURABLE`.  
Các giá trị chưa được chốt chi tiết phải đưa vào bảng cấu hình hoặc enum để dễ sửa sau.

---

# 1. Tổng quan hệ thống

## 1.1. Mô tả ngắn

Hệ thống là nền tảng kết nối người dùng trao đổi kỹ năng với nhau.

Một người dùng có thể đồng thời là:

- Người học.
- Người dạy.
- Người tham gia cộng đồng.
- Người nhận nhiệm vụ để kiếm coin.

Ví dụ:

- User A giỏi ReactJS và muốn học tiếng Anh.
- User B giỏi tiếng Anh và muốn học ReactJS.
- Hệ thống gợi ý A và B match với nhau.
- Hai bên có một buổi gặp ban đầu không chính thức để trao đổi.
- Nếu hài lòng, hai bên tạo lịch học chính thức.
- Nếu một bên chỉ muốn học mà không dạy lại, bên đó có thể dùng coin để gửi match request học.

## 1.2. Hướng sản phẩm đã chốt

Ứng dụng đi theo hướng kết hợp:

- Trao đổi kỹ năng ngang hàng 1-1.
- Marketplace học kỹ năng có dùng coin.
- Community giống mạng xã hội ở mức cơ bản.
- Admin nâng cao để kiểm duyệt và vận hành.

## 1.3. Mục tiêu MVP

MVP cần chứng minh được các năng lực chính:

1. User có thể đăng ký, đăng nhập, xác thực tài khoản.
2. User có thể tạo hồ sơ, khai báo kỹ năng có thể dạy và kỹ năng muốn học.
3. Hệ thống có thể gợi ý match bằng thuật toán scoring.
4. User có thể gửi match request.
5. Match có thể đi qua buổi gặp ban đầu trước khi tạo lịch học chính thức.
6. User có thể dùng coin để học mà không cần dạy lại.
7. User có wallet, coin balance và transaction history.
8. User có thể nhận coin từ nhiệm vụ.
9. User có thể chat realtime.
10. User có thể video call 1-1 ở mức cơ bản.
11. User có thể review sau buổi học.
12. User có thể report người dùng/nội dung.
13. User có thể tham gia cộng đồng: post, comment, emote, save post.
14. Admin có thể quản lý user, skill, category, report, post, comment, transaction và dashboard.

---

# 2. Actor trong hệ thống

## 2.1. Guest

Người chưa đăng nhập.

Có thể:

- Xem landing page.
- Đăng ký tài khoản.
- Đăng nhập.
- Xem một số thông tin công khai nếu hệ thống cho phép.

Không thể:

- Gửi match request.
- Chat.
- Tạo bài đăng.
- Bình luận.
- Dùng coin.
- Đặt lịch học.

## 2.2. User

Một tài khoản User vừa có thể là learner vừa có thể là teacher.

Có thể:

- Quản lý hồ sơ cá nhân.
- Khai báo kỹ năng có thể dạy.
- Khai báo kỹ năng muốn học.
- Tìm kiếm skill/user.
- Nhận gợi ý match.
- Gửi match request.
- Chấp nhận/từ chối match request.
- Tạo lịch gặp ban đầu.
- Tạo lịch học chính thức.
- Chat realtime.
- Tham gia video call.
- Review sau buổi học.
- Report user/nội dung.
- Xem ví coin.
- Dùng coin để học.
- Nhận coin khi dạy hoặc hoàn thành nhiệm vụ.
- Tham gia community.

## 2.3. Admin

Người quản trị hệ thống.

Có thể:

- Quản lý user.
- Lock/unlock/suspend/ban user.
- Quản lý skill.
- Quản lý category.
- Xem và xử lý report.
- Kiểm duyệt bài đăng/comment.
- Xem transaction coin.
- Xử lý tranh chấp coin nếu cần.
- Xem dashboard thống kê.

## 2.4. System

Các xử lý tự động của hệ thống.

Có thể:

- Tính điểm matching.
- Tạo wallet mặc định cho user mới.
- Ghi transaction coin.
- Kiểm tra nhiệm vụ nhận coin.
- Gửi notification.
- Cập nhật trạng thái match/session.
- Kiểm tra quyền thao tác.
- Tự động flag nội dung nghi ngờ spam/toxic nếu có rule.

## 2.5. AI / Recommendation Engine

Trong MVP, AI không phải AI sinh nội dung phức tạp. Hệ thống dùng thuật toán scoring đơn giản trước.

Vai trò:

- Gợi ý match dựa trên skill, level, schedule, rating, trust score.
- Có thể mở rộng thành AI thật sau này.

---

# 3. Module hệ thống

## 3.1. Auth Module

Chức năng:

- Register.
- Login.
- Logout.
- Verify email.
- Forgot password.
- Refresh token.
- Role/permission guard.

## 3.2. User Profile Module

Chức năng:

- Xem profile.
- Cập nhật avatar, bio, thông tin cá nhân.
- Khai báo lịch rảnh.
- Cập nhật mục tiêu học tập.
- Xem rating, số buổi đã hoàn thành, trust score.

## 3.3. Skill Module

Chức năng:

- Thêm kỹ năng có thể dạy.
- Thêm kỹ năng muốn học.
- Cập nhật level.
- Gắn category.
- Admin quản lý skill/category.

## 3.4. Matching Module

Chức năng:

- Tìm kiếm user theo skill.
- Gợi ý match bằng scoring.
- Gửi match request.
- Chấp nhận/từ chối request.
- Hủy match.
- Xác định match dạng exchange hoặc coin-based.

## 3.5. Intro Meeting Module

Chức năng:

- Tạo lịch gặp ban đầu không chính thức sau khi match được chấp nhận.
- Hai bên gặp để trao đổi nhu cầu học/dạy.
- Sau buổi gặp, một trong hai kết quả xảy ra:
  - Cancel match nếu không phù hợp.
  - Tạo official session nếu phù hợp.

## 3.6. Official Session Module

Chức năng:

- Tạo lịch học chính thức.
- Theo dõi trạng thái buổi học.
- Bắt đầu/kết thúc buổi học.
- Xác nhận hoàn thành.
- Gắn với chat/video call/review/coin transaction.

## 3.7. Wallet/Coin Module

Chức năng bắt buộc.

- Mỗi user có wallet.
- Xem số dư coin.
- Xem lịch sử transaction.
- Dùng coin để tạo match request học.
- Nhận coin khi dạy thành công.
- Nhận coin từ nhiệm vụ.
- Ghi log mọi thay đổi coin.

## 3.8. Mission/Reward Module

Chức năng:

- Quản lý nhiệm vụ nhận coin.
- Kiểm tra điều kiện hoàn thành nhiệm vụ.
- Giới hạn nhận coin để tránh spam.
- Ghi reward transaction.

Ví dụ nhiệm vụ:

- Hoàn thành profile.
- Lần đầu tham gia exchange.
- Đăng bài đầu tiên trong ngày.

## 3.9. Community Module

Chức năng:

- Tạo bài đăng.
- Sửa bài đăng.
- Xóa bài đăng.
- Tìm kiếm bài đăng.
- Lọc bài đăng.
- Comment dạng cây.
- Emote bài đăng.
- Lưu bài đăng theo folder.
- Report bài đăng/comment.
- Admin/moderation xử lý nội dung.

## 3.10. Chat Module

Chức năng:

- Chat 1-1 realtime.
- Lưu lịch sử tin nhắn.
- Online/offline status.
- Notification tin nhắn mới.

## 3.11. Video Call Module

MVP đề xuất:

- Video call 1-1 bằng WebRTC cơ bản.
- WebSocket dùng cho signaling.
- Tạo room theo intro meeting hoặc official session.
- Bật/tắt camera.
- Bật/tắt mic.
- Join/leave room.
- Lưu thời gian bắt đầu/kết thúc nếu cần tracking.

## 3.12. Review Module

Chức năng:

- Review sau buổi học chính thức.
- Rating sao.
- Nội dung nhận xét.
- Admin có thể ẩn/xóa review vi phạm.

## 3.13. Report & Moderation Module

Chức năng:

- User report user/post/comment/review/session.
- System ghi report.
- Admin xử lý report.
- Có trạng thái report rõ ràng.

## 3.14. Notification Module

Chức năng:

- Thông báo match request mới.
- Thông báo request được accept/reject.
- Thông báo lịch gặp/lịch học.
- Thông báo nhận coin.
- Thông báo tin nhắn mới.
- Thông báo report đã xử lý nếu cần.

## 3.15. Admin Dashboard Module

Chức năng:

- Tổng số user.
- Tổng số match.
- Tổng session hoàn thành.
- Tổng transaction coin.
- Tổng report chờ xử lý.
- Thống kê bài đăng/community.
- Thống kê user bị khóa.

---

# 4. Business Rules đã chốt

## 4.1. Rule về User

- Một user không bị chia cứng thành learner/teacher.
- Một user có thể vừa dạy vừa học.
- User muốn sử dụng hệ thống đầy đủ cần đăng nhập.
- User nên hoàn thành profile để tăng khả năng match.
- User bị ban/suspend không được gửi match, chat, post hoặc tham gia session.

## 4.2. Rule về Skill

- User có hai nhóm skill:
  - Teaching skills: kỹ năng có thể dạy.
  - Learning skills: kỹ năng muốn học.
- Skill nên có level.
- Skill nên thuộc category.
- Admin có quyền ẩn/xóa skill không phù hợp.

## 4.3. Rule về Matching

Có 2 loại match chính:

### Exchange Match

Hai bên có thể dạy lại cho nhau.

Ví dụ:

- A dạy React cho B.
- B dạy English cho A.

### Coin-Based Match

Một bên muốn học nhưng không dạy lại.

Ví dụ:

- A muốn học English từ B.
- A không có kỹ năng phù hợp để dạy lại B.
- A dùng coin để gửi request học.

## 4.4. Rule về Intro Meeting

- Sau khi match request được chấp nhận, hệ thống tạo/cho phép tạo lịch gặp ban đầu.
- Buổi gặp ban đầu dùng để hai bên trao đổi, kiểm tra sự phù hợp.
- Sau buổi gặp:
  - Nếu hài lòng: tạo official session.
  - Nếu không hài lòng: hủy match.

## 4.5. Rule về Official Session

- Official session chỉ nên được tạo sau khi intro meeting đạt kết quả phù hợp.
- Official session có thể gắn với coin transaction nếu là coin-based match.
- Sau khi session hoàn thành, hai bên có thể review.

## 4.6. Rule về Wallet/Coin

- Coin là chức năng bắt buộc.
- Mỗi user có một wallet.
- Mọi thay đổi coin phải tạo transaction log.
- User có thể nhận coin khi dạy người khác.
- User có thể dùng coin để học mà không cần dạy lại.
- User có thể nhận coin từ nhiệm vụ hệ thống.
- Nhiệm vụ đăng bài mỗi ngày chỉ nên cộng coin cho bài đăng hợp lệ đầu tiên trong ngày.
- Các giá trị coin cụ thể phải để cấu hình.

## 4.7. Rule về Community

- User có thể tạo/sửa/xóa bài của mình.
- Admin có thể xóa/ẩn bài của bất kỳ user nào nếu vi phạm.
- Comment hỗ trợ dạng cây.
- User có thể sửa/xóa comment của mình.
- Admin có thể xóa/ẩn comment vi phạm.
- User có thể lưu bài đăng theo folder.
- Emote dùng danh sách cố định trong MVP.

## 4.8. Rule về Admin

- Admin có quyền xử lý vi phạm.
- Admin có quyền khóa tài khoản.
- Admin có quyền quản lý category/skill.
- Admin có quyền xử lý report.
- Admin có quyền xem transaction coin để xử lý tranh chấp.
- Admin chỉ nên xem nội dung chat khi có report/tranh chấp, không nên xem tự do toàn bộ chat trong MVP để tránh vấn đề riêng tư.

---

# 5. Các giá trị cấu hình đề xuất

Các giá trị này không nên hard-code. Nên lưu trong enum, config table hoặc constants riêng.

## 5.1. Coin Config

| Key | Ý nghĩa | Giá trị đề xuất ban đầu |
|---|---|---|
| NEW_USER_BONUS | Coin tặng user mới | CONFIGURABLE |
| PROFILE_COMPLETION_REWARD | Coin khi hoàn thành profile | CONFIGURABLE |
| FIRST_EXCHANGE_REWARD | Coin khi lần đầu exchange thành công | CONFIGURABLE |
| DAILY_FIRST_POST_REWARD | Coin cho bài đăng đầu tiên trong ngày | CONFIGURABLE |
| COIN_MATCH_REQUEST_COST | Coin để gửi request học | CONFIGURABLE |
| TEACHER_SESSION_REWARD | Coin trả cho người dạy sau buổi học | CONFIGURABLE |
| PLATFORM_FEE_PERCENT | Phí nền tảng nếu có | CONFIGURABLE |

## 5.2. Time Config

| Key | Ý nghĩa | Giá trị đề xuất ban đầu |
|---|---|---|
| INTRO_MEETING_DURATION | Thời lượng buổi gặp ban đầu | CONFIGURABLE |
| OFFICIAL_SESSION_DURATION | Thời lượng buổi học chính thức | CONFIGURABLE |
| LATE_JOIN_GRACE_MINUTES | Số phút cho phép vào trễ | CONFIGURABLE |
| CANCEL_BEFORE_MINUTES | Thời gian hủy trước giờ học | CONFIGURABLE |

## 5.3. Community Config

| Key | Ý nghĩa | Giá trị đề xuất ban đầu |
|---|---|---|
| DAILY_POST_REWARD_LIMIT | Số lần nhận coin từ post/ngày | 1 |
| MAX_COMMENT_DEPTH | Độ sâu comment dạng cây | CONFIGURABLE |
| POST_REQUIRES_APPROVAL | Bài đăng cần duyệt trước không | CONFIGURABLE |
| AVAILABLE_EMOTES | Danh sách emote | LIKE, LOVE, HAHA, WOW, SAD, ANGRY |

---

# 6. State Machine

## 6.1. User Status

```mermaid
stateDiagram-v2
    [*] --> PENDING_EMAIL_VERIFICATION
    PENDING_EMAIL_VERIFICATION --> ACTIVE
    ACTIVE --> SUSPENDED
    ACTIVE --> BANNED
    SUSPENDED --> ACTIVE
    SUSPENDED --> BANNED
```

## 6.2. Match Request Status

```mermaid
stateDiagram-v2
    [*] --> REQUESTED
    REQUESTED --> ACCEPTED
    REQUESTED --> REJECTED
    REQUESTED --> CANCELLED
    ACCEPTED --> INTRO_SCHEDULED
    INTRO_SCHEDULED --> INTRO_COMPLETED
    INTRO_COMPLETED --> OFFICIAL_SESSION_SCHEDULED
    INTRO_COMPLETED --> CANCELLED
    OFFICIAL_SESSION_SCHEDULED --> LEARNING_IN_PROGRESS
    LEARNING_IN_PROGRESS --> COMPLETED
    COMPLETED --> REVIEWED
```

## 6.3. Session Status

```mermaid
stateDiagram-v2
    [*] --> SCHEDULED
    SCHEDULED --> IN_PROGRESS
    SCHEDULED --> CANCELLED
    SCHEDULED --> NO_SHOW
    IN_PROGRESS --> COMPLETED
    IN_PROGRESS --> DISPUTED
    COMPLETED --> REVIEWED
```

## 6.4. Wallet Transaction Status

```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> COMPLETED
    PENDING --> FAILED
    PENDING --> REFUNDED
```

## 6.5. Post Status

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> PUBLISHED
    PUBLISHED --> HIDDEN
    PUBLISHED --> DELETED
    PUBLISHED --> REPORTED
    REPORTED --> HIDDEN
    REPORTED --> PUBLISHED
```

## 6.6. Report Status

```mermaid
stateDiagram-v2
    [*] --> OPEN
    OPEN --> UNDER_REVIEW
    UNDER_REVIEW --> RESOLVED
    UNDER_REVIEW --> REJECTED
```

---

# 7. Luồng hệ thống chính

## 7.1. Luồng onboarding

```mermaid
flowchart TD
    A[Guest đăng ký] --> B[System tạo User]
    B --> C[System tạo Wallet]
    C --> D[Gửi email xác thực]
    D --> E[User xác thực email]
    E --> F[User hoàn thành profile]
    F --> G[User thêm skill dạy và skill muốn học]
    G --> H[System kiểm tra nhiệm vụ hoàn thành profile]
    H --> I[Cộng coin nếu đủ điều kiện]
```

## 7.2. Luồng matching tổng quát

```mermaid
flowchart TD
    A[User tìm skill hoặc nhận gợi ý] --> B[System tính match score]
    B --> C[User xem profile đối phương]
    C --> D{Có kỹ năng dạy lại không?}
    D -->|Có| E[Gửi exchange match request]
    D -->|Không| F[Kiểm tra coin balance]
    F --> G{Đủ coin?}
    G -->|Không| H[Gợi ý làm nhiệm vụ để kiếm coin]
    G -->|Có| I[Gửi coin-based match request]
    E --> J[Receiver phản hồi]
    I --> J
    J -->|Reject| K[Đóng request]
    J -->|Accept| L[Tạo intro meeting]
```

## 7.3. Luồng intro meeting đến học chính thức

```mermaid
flowchart TD
    A[Match accepted] --> B[Tạo lịch gặp ban đầu]
    B --> C[Hai bên tham gia intro meeting]
    C --> D{Có phù hợp không?}
    D -->|Không| E[Cancel match]
    D -->|Có| F[Tạo official session]
    F --> G[Chat/Video call trong buổi học]
    G --> H[Hoàn thành session]
    H --> I[Xử lý coin nếu có]
    I --> J[Review]
```

## 7.4. Luồng coin-based learning

```mermaid
flowchart TD
    A[Learner muốn học không dạy lại] --> B[Kiểm tra ví coin]
    B --> C{Đủ coin?}
    C -->|Không| D[Không cho gửi request]
    D --> E[Gợi ý nhiệm vụ kiếm coin]
    C -->|Có| F[Tạo coin-based request]
    F --> G[Teacher accept]
    G --> H[Tạo intro meeting]
    H --> I[Tạo official session nếu phù hợp]
    I --> J[Session completed]
    J --> K[Trừ/chuyển coin theo rule]
    K --> L[Ghi transaction]
```

## 7.5. Luồng nhiệm vụ nhận coin

```mermaid
flowchart TD
    A[User thực hiện hành động] --> B[System kiểm tra nhiệm vụ]
    B --> C{Đủ điều kiện?}
    C -->|Không| D[Không cộng coin]
    C -->|Có| E[Cộng coin vào wallet]
    E --> F[Tạo wallet transaction]
    F --> G[Gửi notification]
```

## 7.6. Luồng community post

```mermaid
flowchart TD
    A[User tạo bài viết] --> B[Validate nội dung]
    B --> C{Có cần duyệt trước?}
    C -->|Có| D[Post chờ duyệt]
    C -->|Không| E[Post published]
    D --> F[Admin duyệt]
    F --> E
    E --> G[User khác comment/emote/save]
    E --> H[System kiểm tra reward bài đầu tiên trong ngày]
```

## 7.7. Luồng report & moderation

```mermaid
flowchart TD
    A[User report nội dung/người dùng] --> B[System tạo report]
    B --> C[Admin xem report]
    C --> D{Report hợp lệ?}
    D -->|Không| E[Reject report]
    D -->|Có| F[Ẩn/xóa nội dung hoặc xử lý user]
    F --> G[Cập nhật trạng thái report]
```

---

# 8. Luồng theo từng actor

## 8.1. Guest Flow

### Happy Case

1. Guest truy cập hệ thống.
2. Guest chọn đăng ký.
3. Guest nhập thông tin hợp lệ.
4. System tạo tài khoản.
5. System gửi email xác thực.
6. Guest xác thực email.
7. User được chuyển sang onboarding profile.

### Bad Case

- Email đã tồn tại.
- Password không đủ mạnh.
- Email xác thực hết hạn.
- User nhập sai mã xác thực.
- Hệ thống gửi email thất bại.

## 8.2. User Flow — Profile & Skill

### Happy Case

1. User đăng nhập.
2. User cập nhật avatar/bio.
3. User thêm skill có thể dạy.
4. User thêm skill muốn học.
5. User chọn level cho từng skill.
6. System lưu profile.
7. System kiểm tra nhiệm vụ hoàn thành profile.
8. Nếu đủ điều kiện, system cộng coin.

### Bad Case

- User chưa xác thực email.
- Skill nhập trùng.
- Level không hợp lệ.
- Category không tồn tại.
- User bị khóa nên không được cập nhật.

## 8.3. User Flow — Exchange Match

### Happy Case

1. User A muốn học English.
2. User A có thể dạy React.
3. System gợi ý User B có thể dạy English và muốn học React.
4. A gửi exchange match request cho B.
5. B accept.
6. System tạo match.
7. Hai bên tạo intro meeting.
8. Sau buổi gặp, hai bên hài lòng.
9. Hai bên tạo official session.
10. Session hoàn thành.
11. Hai bên review nhau.

### Bad Case

- B reject request.
- A hủy request trước khi B phản hồi.
- B bị suspend trước khi accept.
- Hai bên không tìm được lịch phù hợp.
- Sau intro meeting, một bên không hài lòng và hủy match.
- Một bên không tham gia session.

## 8.4. User Flow — Coin-Based Match

### Happy Case

1. User A muốn học UI/UX từ User B.
2. A không có skill phù hợp để dạy lại B.
3. A chọn học bằng coin.
4. System kiểm tra wallet của A.
5. A đủ coin.
6. A gửi coin-based match request.
7. B accept.
8. Hai bên có intro meeting.
9. Hai bên tạo official session.
10. Session hoàn thành.
11. Coin được chuyển/ghi nhận cho B.
12. Transaction được lưu.

### Bad Case

- A không đủ coin.
- Wallet bị lỗi hoặc chưa tồn tại.
- B reject request.
- B accept nhưng sau đó hủy.
- Session không hoàn thành.
- Transaction failed.
- Có tranh chấp coin.

## 8.5. User Flow — Chat

### Happy Case

1. User A và B đã có match hợp lệ.
2. A gửi tin nhắn.
3. Message được lưu database.
4. Message được gửi realtime qua WebSocket cho B.
5. B nhận notification.

### Bad Case

- Hai user chưa match nhưng cố nhắn tin.
- Một user bị block/suspend.
- WebSocket mất kết nối.
- Tin nhắn rỗng hoặc quá dài.
- Message lưu DB thất bại.

## 8.6. User Flow — Video Call

### Happy Case

1. User vào session đúng thời gian.
2. System tạo/join video room.
3. WebSocket signaling kết nối hai peer.
4. WebRTC truyền audio/video 1-1.
5. User có thể bật/tắt mic/camera.
6. User rời phòng khi kết thúc.
7. System cập nhật session duration nếu có.

### Bad Case

- User không có quyền vào room.
- User vào sai giờ.
- User từ chối quyền camera/mic.
- WebRTC connection failed.
- Một bên rớt mạng.
- Một bên no-show.

## 8.7. User Flow — Community

### Happy Case

1. User tạo bài đăng.
2. System validate nội dung.
3. Post được publish hoặc chờ duyệt tùy config.
4. User khác thả emote.
5. User khác comment dạng cây.
6. User lưu bài vào folder.
7. Nếu đây là bài đầu tiên hợp lệ trong ngày, system cộng coin nhiệm vụ.

### Bad Case

- Nội dung rỗng.
- Nội dung spam/toxic.
- User bị khóa.
- User sửa/xóa bài không phải của mình.
- Comment quá sâu so với giới hạn.
- Nhận coin nhiều lần trong cùng ngày từ post.

## 8.8. Admin Flow

### Happy Case

1. Admin đăng nhập.
2. Admin xem dashboard.
3. Admin xem danh sách report.
4. Admin mở report chi tiết.
5. Admin xác định report hợp lệ.
6. Admin ẩn/xóa nội dung hoặc khóa user.
7. System cập nhật trạng thái report.
8. System ghi audit log.

### Bad Case

- Admin không đủ quyền.
- Report đã được xử lý bởi admin khác.
- User/nội dung không còn tồn tại.
- Admin thao tác thiếu lý do xử lý.
- Cập nhật trạng thái thất bại.

---

# 9. Use Case chính

## UC-01: Đăng ký tài khoản

**Actor:** Guest  
**Goal:** Tạo tài khoản mới.  
**Precondition:** Email chưa tồn tại.  
**Main Flow:** Register → Verify email → Create wallet → Onboarding profile.  
**Exception:** Email tồn tại, password yếu, verify fail.

## UC-02: Cập nhật profile và skill

**Actor:** User  
**Goal:** Tạo hồ sơ đủ dữ liệu để match.  
**Precondition:** User đã đăng nhập.  
**Main Flow:** Update profile → Add teaching skills → Add learning skills → Save.  
**Exception:** Skill trùng, level invalid, user suspended.

## UC-03: Gửi exchange match request

**Actor:** User  
**Goal:** Gửi yêu cầu trao đổi kỹ năng 2 chiều.  
**Precondition:** Hai user có skill tương thích.  
**Main Flow:** Search/gợi ý → View profile → Send request → Receiver accept/reject.  
**Exception:** Receiver unavailable, request duplicate, receiver banned.

## UC-04: Gửi coin-based match request

**Actor:** User  
**Goal:** Học từ người khác bằng coin khi không dạy lại.  
**Precondition:** User có đủ coin.  
**Main Flow:** View teacher → Check wallet → Send coin request → Teacher accept.  
**Exception:** Không đủ coin, transaction pending failed, teacher reject.

## UC-05: Tạo intro meeting

**Actor:** User/System  
**Goal:** Tạo buổi gặp ban đầu sau khi request accept.  
**Precondition:** Match request accepted.  
**Main Flow:** Chọn thời gian → Confirm → Notify hai bên.  
**Exception:** Trùng lịch, thời gian không hợp lệ, một bên hủy.

## UC-06: Tạo official session

**Actor:** User  
**Goal:** Tạo lịch học chính thức sau intro meeting.  
**Precondition:** Intro meeting completed và hai bên hài lòng.  
**Main Flow:** Chọn lịch → Confirm → Create session → Notify.  
**Exception:** Một bên không đồng ý, trùng lịch, match cancelled.

## UC-07: Hoàn thành session và xử lý coin

**Actor:** User/System  
**Goal:** Kết thúc buổi học và xử lý coin.  
**Precondition:** Session in progress.  
**Main Flow:** End session → Confirm complete → Process coin → Create transaction → Review.  
**Exception:** Một bên không xác nhận, tranh chấp, transaction failed.

## UC-08: Thực hiện nhiệm vụ nhận coin

**Actor:** User/System  
**Goal:** Nhận coin từ nhiệm vụ.  
**Precondition:** Mission active.  
**Main Flow:** User làm hành động → System check → Reward coin → Log transaction.  
**Exception:** Đã nhận reward hôm nay, hành động không hợp lệ, spam.

## UC-09: Tạo bài đăng community

**Actor:** User  
**Goal:** Đăng bài trong cộng đồng.  
**Precondition:** User active.  
**Main Flow:** Create post → Validate → Publish/Pending approval → Reward if eligible.  
**Exception:** Content invalid, user suspended, spam.

## UC-10: Report nội dung/user

**Actor:** User  
**Goal:** Báo cáo vi phạm.  
**Precondition:** Đã đăng nhập.  
**Main Flow:** Select target → Choose reason → Submit → Admin review.  
**Exception:** Report duplicate, target not found, reason invalid.

---

# 10. Data Model đề xuất

Tên bảng có thể điều chỉnh theo convention của backend.

## 10.1. users

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| email | VARCHAR | Unique |
| password_hash | VARCHAR | Required |
| full_name | VARCHAR | Required |
| avatar_url | TEXT | Optional |
| bio | TEXT | Optional |
| status | ENUM | PENDING_EMAIL_VERIFICATION, ACTIVE, SUSPENDED, BANNED |
| email_verified_at | DATETIME | Optional |
| created_at | DATETIME | Required |
| updated_at | DATETIME | Required |

## 10.2. wallets

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| user_id | FK users | Unique |
| balance | INTEGER/DECIMAL | >= 0 |
| created_at | DATETIME | Required |
| updated_at | DATETIME | Required |

## 10.3. wallet_transactions

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| wallet_id | FK wallets | Required |
| user_id | FK users | Required |
| type | ENUM | REWARD, PAYMENT, REFUND, PENALTY, ADMIN_ADJUSTMENT |
| amount | INTEGER/DECIMAL | Positive/negative by rule |
| status | ENUM | PENDING, COMPLETED, FAILED, REFUNDED |
| reference_type | VARCHAR | MATCH, SESSION, MISSION, POST, ADMIN |
| reference_id | UUID/BIGINT | Nullable |
| description | TEXT | Optional |
| created_at | DATETIME | Required |

## 10.4. skills

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| name | VARCHAR | Unique/normalized |
| category_id | FK categories | Required |
| status | ENUM | ACTIVE, HIDDEN, DELETED |
| created_at | DATETIME | Required |

## 10.5. user_skills

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| user_id | FK users | Required |
| skill_id | FK skills | Required |
| type | ENUM | TEACHING, LEARNING |
| level | ENUM | BEGINNER, INTERMEDIATE, ADVANCED |
| description | TEXT | Optional |
| created_at | DATETIME | Required |

## 10.6. match_requests

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| requester_id | FK users | Required |
| receiver_id | FK users | Required |
| requested_skill_id | FK skills | Skill muốn học |
| offered_skill_id | FK skills | Nullable nếu coin-based |
| match_type | ENUM | EXCHANGE, COIN_BASED |
| status | ENUM | REQUESTED, ACCEPTED, REJECTED, CANCELLED, INTRO_SCHEDULED, INTRO_COMPLETED, OFFICIAL_SESSION_SCHEDULED, LEARNING_IN_PROGRESS, COMPLETED, REVIEWED |
| coin_cost | INTEGER/DECIMAL | Nullable/configurable |
| score | DECIMAL | Match score |
| message | TEXT | Optional |
| created_at | DATETIME | Required |
| updated_at | DATETIME | Required |

## 10.7. sessions

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| match_request_id | FK match_requests | Required |
| session_type | ENUM | INTRO, OFFICIAL |
| teacher_id | FK users | Required |
| learner_id | FK users | Required |
| start_time | DATETIME | Required |
| end_time | DATETIME | Required |
| status | ENUM | SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED, NO_SHOW, DISPUTED, REVIEWED |
| video_room_id | VARCHAR | Optional |
| created_at | DATETIME | Required |
| updated_at | DATETIME | Required |

## 10.8. messages

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| match_request_id | FK match_requests | Required |
| sender_id | FK users | Required |
| content | TEXT | Required |
| message_type | ENUM | TEXT, SYSTEM |
| created_at | DATETIME | Required |
| read_at | DATETIME | Optional |

## 10.9. posts

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| author_id | FK users | Required |
| title | VARCHAR | Optional |
| content | TEXT | Required |
| status | ENUM | DRAFT, PUBLISHED, PENDING_APPROVAL, HIDDEN, DELETED, REPORTED |
| category_id | FK categories | Optional |
| created_at | DATETIME | Required |
| updated_at | DATETIME | Required |

## 10.10. comments

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| post_id | FK posts | Required |
| user_id | FK users | Required |
| parent_comment_id | FK comments | Nullable, dùng cho comment cây |
| content | TEXT | Required |
| status | ENUM | ACTIVE, HIDDEN, DELETED, REPORTED |
| created_at | DATETIME | Required |
| updated_at | DATETIME | Required |

## 10.11. post_emotes

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| post_id | FK posts | Required |
| user_id | FK users | Required |
| emote_type | ENUM | LIKE, LOVE, HAHA, WOW, SAD, ANGRY |
| created_at | DATETIME | Required |

Constraint: một user chỉ có một emote active trên một post tại một thời điểm.

## 10.12. saved_post_folders

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| user_id | FK users | Required |
| name | VARCHAR | Required |
| created_at | DATETIME | Required |

## 10.13. saved_posts

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| user_id | FK users | Required |
| post_id | FK posts | Required |
| folder_id | FK saved_post_folders | Nullable/default |
| created_at | DATETIME | Required |

## 10.14. missions

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| code | VARCHAR | Unique |
| name | VARCHAR | Required |
| reward_coin | INTEGER/DECIMAL | Required |
| frequency | ENUM | ONCE, DAILY, WEEKLY |
| status | ENUM | ACTIVE, INACTIVE |
| created_at | DATETIME | Required |

## 10.15. user_mission_logs

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| user_id | FK users | Required |
| mission_id | FK missions | Required |
| reference_type | VARCHAR | Optional |
| reference_id | UUID/BIGINT | Optional |
| reward_coin | INTEGER/DECIMAL | Required |
| completed_at | DATETIME | Required |

## 10.16. reviews

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| session_id | FK sessions | Required |
| reviewer_id | FK users | Required |
| reviewee_id | FK users | Required |
| rating | INTEGER | 1-5 |
| content | TEXT | Optional |
| status | ENUM | ACTIVE, HIDDEN, DELETED |
| created_at | DATETIME | Required |

## 10.17. reports

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| reporter_id | FK users | Required |
| target_type | ENUM | USER, POST, COMMENT, REVIEW, SESSION, MESSAGE |
| target_id | UUID/BIGINT | Required |
| reason | VARCHAR | Required |
| description | TEXT | Optional |
| status | ENUM | OPEN, UNDER_REVIEW, RESOLVED, REJECTED |
| admin_id | FK users | Nullable |
| resolution_note | TEXT | Optional |
| created_at | DATETIME | Required |
| updated_at | DATETIME | Required |

## 10.18. notifications

| Field | Type | Note |
|---|---|---|
| id | UUID/BIGINT | PK |
| user_id | FK users | Required |
| type | VARCHAR | Required |
| title | VARCHAR | Required |
| content | TEXT | Optional |
| is_read | BOOLEAN | Default false |
| reference_type | VARCHAR | Optional |
| reference_id | UUID/BIGINT | Optional |
| created_at | DATETIME | Required |

---

# 11. API Endpoint gợi ý

Prefix đề xuất: `/api/v1`

## 11.1. Auth

```http
POST   /auth/register
POST   /auth/login
POST   /auth/logout
POST   /auth/refresh-token
POST   /auth/verify-email
POST   /auth/forgot-password
POST   /auth/reset-password
```

## 11.2. Profile

```http
GET    /users/me
PATCH  /users/me
GET    /users/{userId}
GET    /users/{userId}/profile
```

## 11.3. Skill

```http
GET    /skills
POST   /skills
GET    /categories
POST   /users/me/skills
PATCH  /users/me/skills/{userSkillId}
DELETE /users/me/skills/{userSkillId}
```

## 11.4. Matching

```http
GET    /matches/recommendations
GET    /matches/search
POST   /match-requests
GET    /match-requests/incoming
GET    /match-requests/outgoing
POST   /match-requests/{id}/accept
POST   /match-requests/{id}/reject
POST   /match-requests/{id}/cancel
```

## 11.5. Session

```http
POST   /sessions/intro
POST   /sessions/official
GET    /sessions/my
GET    /sessions/{id}
POST   /sessions/{id}/start
POST   /sessions/{id}/complete
POST   /sessions/{id}/cancel
POST   /sessions/{id}/no-show
```

## 11.6. Wallet/Coin

```http
GET    /wallet
GET    /wallet/transactions
POST   /wallet/transactions/admin-adjustment   # admin only
```

## 11.7. Mission

```http
GET    /missions
GET    /missions/my-logs
POST   /missions/check
```

## 11.8. Community

```http
GET    /posts
POST   /posts
GET    /posts/{id}
PATCH  /posts/{id}
DELETE /posts/{id}
POST   /posts/{id}/emotes
DELETE /posts/{id}/emotes
POST   /posts/{id}/comments
GET    /posts/{id}/comments
PATCH  /comments/{id}
DELETE /comments/{id}
POST   /posts/{id}/save
DELETE /posts/{id}/save
GET    /saved-post-folders
POST   /saved-post-folders
PATCH  /saved-post-folders/{id}
DELETE /saved-post-folders/{id}
```

## 11.9. Chat

```http
GET    /matches/{matchId}/messages
POST   /matches/{matchId}/messages
```

WebSocket:

```text
/ws/chat
/ws/notifications
/ws/video-signaling
```

## 11.10. Video Call

```http
POST   /video-rooms
GET    /video-rooms/{sessionId}
POST   /video-rooms/{roomId}/join
POST   /video-rooms/{roomId}/leave
```

## 11.11. Review

```http
POST   /sessions/{sessionId}/reviews
GET    /users/{userId}/reviews
```

## 11.12. Report

```http
POST   /reports
GET    /reports/my
GET    /admin/reports
POST   /admin/reports/{id}/resolve
POST   /admin/reports/{id}/reject
```

## 11.13. Admin

```http
GET    /admin/dashboard
GET    /admin/users
POST   /admin/users/{id}/suspend
POST   /admin/users/{id}/ban
POST   /admin/users/{id}/unlock
GET    /admin/posts
POST   /admin/posts/{id}/hide
POST   /admin/comments/{id}/hide
GET    /admin/transactions
GET    /admin/categories
POST   /admin/categories
PATCH  /admin/categories/{id}
DELETE /admin/categories/{id}
```

---

# 12. Matching Scoring đề xuất

MVP không cần AI thật. Dùng scoring rõ ràng để dễ code và dễ bảo vệ khóa luận.

## 12.1. Input

- Skill user muốn học.
- Skill đối phương có thể dạy.
- Skill đối phương muốn học.
- Skill user có thể dạy.
- Level.
- Lịch rảnh.
- Rating.
- Số session hoàn thành.
- Trust score.

## 12.2. Công thức đề xuất

```text
match_score = skill_match_score
            + reverse_skill_match_score
            + level_score
            + schedule_score
            + rating_score
            + trust_score
```

## 12.3. Rule gợi ý

| Thành phần | Điểm đề xuất |
|---|---:|
| Skill muốn học khớp với skill đối phương dạy | +40 |
| Có trao đổi ngược lại được | +25 |
| Level phù hợp | +10 |
| Lịch rảnh trùng | +10 |
| Rating tốt | +10 |
| Trust score tốt | +5 |

Nếu không có trao đổi ngược lại nhưng user đủ coin, vẫn có thể gửi coin-based request.

---

# 13. Happy Case / Bad Case tổng hợp theo module

## 13.1. Auth Module

### Happy Case

- Register thành công.
- Verify email thành công.
- Login đúng thông tin.
- Refresh token hợp lệ.

### Bad Case

- Email tồn tại.
- Password sai.
- Token hết hạn.
- Account bị suspend/ban.

## 13.2. Matching Module

### Happy Case

- Có skill phù hợp.
- Match request gửi thành công.
- Receiver accept.
- Intro meeting được tạo.

### Bad Case

- Không có skill phù hợp.
- Request trùng.
- Receiver reject.
- Receiver bị khóa.
- Không đủ coin với coin-based match.

## 13.3. Wallet/Coin Module

### Happy Case

- Wallet tự tạo khi user đăng ký.
- User nhận coin từ nhiệm vụ.
- User dùng coin gửi request học.
- Teacher nhận coin sau session thành công.
- Transaction log đầy đủ.

### Bad Case

- Wallet không tồn tại.
- Số dư không đủ.
- Transaction failed.
- Nhận reward trùng.
- User spam post để nhận coin.
- Tranh chấp coin sau session.

## 13.4. Community Module

### Happy Case

- Tạo post thành công.
- Sửa post của mình.
- Comment dạng cây.
- Emote bài viết.
- Lưu post vào folder.
- Nhận coin cho bài đầu tiên trong ngày.

### Bad Case

- Sửa/xóa post của người khác.
- Comment vào post đã ẩn.
- Content spam/toxic.
- Folder save không tồn tại.
- Nhận coin nhiều lần/ngày.

## 13.5. Session Module

### Happy Case

- Intro meeting diễn ra thành công.
- Official session được tạo.
- Video call join thành công.
- Session completed.
- Review được tạo.

### Bad Case

- Một bên không tham gia.
- Trùng lịch.
- User vào sai room.
- Session bị cancel.
- Hai bên tranh chấp kết quả.

## 13.6. Admin Module

### Happy Case

- Admin xem report.
- Admin xử lý nội dung vi phạm.
- Admin khóa user vi phạm.
- Admin xem dashboard.

### Bad Case

- Admin thiếu quyền.
- Report đã xử lý.
- Target không tồn tại.
- Admin thao tác không có audit log.

---

# 14. Validation quan trọng

## 14.1. Match Request Validation

- Requester và receiver không được là cùng một user.
- Receiver phải ACTIVE.
- Requester phải ACTIVE.
- Không được tạo request trùng đang pending.
- Nếu match type là COIN_BASED thì requester phải đủ coin.
- Nếu match type là EXCHANGE thì nên có offered_skill_id.

## 14.2. Wallet Validation

- Balance không được âm.
- Transaction phải có reference nếu liên quan tới mission/session/match.
- Không cộng reward daily post quá 1 lần/ngày.
- Không cộng reward profile completion nhiều lần.

## 14.3. Session Validation

- Không tạo official session nếu match chưa qua intro meeting.
- Không start session trước giờ quá xa.
- Không complete session nếu chưa in progress.
- Không review session nếu session chưa completed.

## 14.4. Community Validation

- Nội dung post không rỗng.
- User chỉ sửa/xóa bài của mình, trừ admin.
- Comment parent phải thuộc cùng post.
- Không cho comment vào post deleted/hidden.
- Một user chỉ có một emote trên một post.

## 14.5. Admin Validation

- Mọi action quan trọng cần audit log.
- Admin không nên tự xử lý report do chính admin tạo nếu có phân quyền nâng cao.
- Khi ban/suspend user nên có reason.

---

# 15. Security & Permission

## 15.1. Authentication

- Dùng JWT hoặc session-based auth.
- Token nên lưu bằng HttpOnly Cookie nếu triển khai web app.
- Password phải hash bằng BCrypt/Argon2.

## 15.2. Authorization

Role đề xuất:

- GUEST.
- USER.
- ADMIN.
- SUPER_ADMIN nếu cần mở rộng.

## 15.3. Permission Rule

| Action | Guest | User | Admin |
|---|---|---|---|
| Xem landing page | Yes | Yes | Yes |
| Tạo match request | No | Yes | No |
| Chat | No | Yes | No |
| Tạo post | No | Yes | No |
| Comment | No | Yes | No |
| Xử lý report | No | No | Yes |
| Quản lý category | No | No | Yes |
| Khóa user | No | No | Yes |

## 15.4. Audit Log

Nên ghi audit log cho:

- Admin ban/suspend/unlock user.
- Admin xử lý report.
- Admin chỉnh coin.
- Admin ẩn/xóa post/comment/review.
- Wallet transaction quan trọng.

---

# 16. Roadmap code cho AI Agent

## Phase 1: Foundation

1. Setup backend project.
2. Setup database.
3. Setup Auth.
4. Setup User/Profile.
5. Setup Wallet auto-create.
6. Setup Skill/Category.

## Phase 2: Matching Core

1. User skills.
2. Search users by skill.
3. Matching scoring.
4. Match request exchange.
5. Match request coin-based.
6. Match request status machine.

## Phase 3: Session Core

1. Intro meeting.
2. Official session.
3. Session status.
4. Review.
5. Basic notification.

## Phase 4: Wallet/Coin

1. Wallet balance.
2. Transaction log.
3. Coin payment for match request/session.
4. Teacher reward.
5. Mission reward.
6. Admin transaction view.

## Phase 5: Chat Realtime

1. WebSocket setup.
2. 1-1 chat by match.
3. Message persistence.
4. Online status.
5. Notification.

## Phase 6: Community

1. Post CRUD.
2. Search/filter post.
3. Comment tree.
4. Emote.
5. Save post folders.
6. Daily first post reward.
7. Report post/comment.

## Phase 7: Admin

1. Admin user management.
2. Admin report management.
3. Admin skill/category management.
4. Admin post/comment moderation.
5. Dashboard.

## Phase 8: Video Call

1. Video room entity.
2. WebSocket signaling.
3. WebRTC 1-1.
4. Join/leave room.
5. Mic/camera toggle.
6. Session duration tracking.

---

# 17. Folder structure gợi ý cho backend Spring Boot

```text
src/main/java/com/example/skillexchange
├── auth
│   ├── controller
│   ├── service
│   ├── dto
│   └── security
├── user
├── skill
├── matching
├── session
├── wallet
├── mission
├── community
├── chat
├── video
├── review
├── report
├── admin
├── notification
├── common
│   ├── exception
│   ├── response
│   ├── validation
│   └── audit
└── config
```

---

# 18. Frontend routes gợi ý

```text
/login
/register
/onboarding
/profile/:userId
/skills
/matches
/matches/:matchId
/sessions
/sessions/:sessionId
/wallet
/community
/community/posts/:postId
/saved-posts
/admin/dashboard
/admin/users
/admin/reports
/admin/categories
```

---

# 19. Checklist Definition of Done

Một module được coi là xong khi có:

- Entity/database migration.
- DTO request/response.
- Service business logic.
- Controller/API.
- Validation.
- Permission check.
- Happy case test.
- Bad case test.
- Error response rõ ràng.
- Log hoặc audit log nếu cần.
- API documentation nếu có Swagger/OpenAPI.

---

# 20. Phạm vi chưa khóa cứng, để cấu hình hoặc chốt sau

Các phần dưới đây chưa nên hard-code:

- Tên đồng coin.
- Coin tặng user mới.
- Coin cho mỗi nhiệm vụ.
- Coin cost cho match request học.
- Coin reward cho teacher.
- Platform fee.
- Thời lượng intro meeting.
- Thời lượng official session.
- Có duyệt post trước khi publish hay không.
- Độ sâu comment tree.
- Rule hoàn coin khi hủy/no-show.
- Admin xem chat ở mức nào.

Trong code, các phần này nên để:

- Config table.
- Enum.
- Application properties.
- Admin setting nếu có thời gian.

---

# 21. Kết luận

Bản đặc tả này là tài liệu final để bắt đầu triển khai dự án theo hướng kỹ thuật.

Trọng tâm hệ thống:

- Peer-to-peer skill exchange.
- Matching bằng scoring.
- Intro meeting trước official session.
- Wallet/Coin là cơ chế lõi.
- Community hỗ trợ tương tác và kiếm coin.
- Chat realtime.

Các module nên triển khai theo thứ tự:

- Auth.
- Profile & Skill.
- Matching.
- Session.
- Wallet/Coin.
- Community.
- Chat realtime.
- Video call 1-1.
- Admin nâng cao.

API response trong project đã có theo chuẩn, bất kì module nào cũng phải làm theo chuẩn đó để đảm bảo tính nhất quán.
có 2 file BE và FE, yêu cầu agent chỉ cần triển khai BE, FE không cần thiết phải triển khai.
AI Agent khi triển khai nên bắt đầu từ Auth → Profile → Skill → Wallet → Matching → Session → Chat → Community → Admin → Video Call.

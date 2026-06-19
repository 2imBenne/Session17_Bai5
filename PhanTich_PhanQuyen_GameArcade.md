# Phần 1 - Phân tích logic phân quyền nền tảng Game Arcade

## 1. Tổng quan kiến trúc phân quyền

Hệ thống Game Arcade sử dụng chiến lược phân quyền hai lớp (Defense in Depth):

- **Lớp 1 - Phân quyền dựa trên URL (`requestMatchers` trong `SecurityConfig`):** Hoạt động như hàng rào bảo vệ đầu tiên ở tầng HTTP Filter, chặn các request trước khi chúng đến được Controller.
- **Lớp 2 - Phân quyền cấp phương thức (`@PreAuthorize`, `@Secured`):** Hoạt động ở tầng Controller/Service, kiểm tra quyền chi tiết hơn dựa trên vai trò, dữ liệu đầu vào hoặc ngữ cảnh nghiệp vụ.

## 2. Phân quyền dựa trên URL (`requestMatchers`) - Khi nào sử dụng?

### Các API áp dụng

| URL Pattern | Quy tắc | Lý do |
|---|---|---|
| `/api/auth/**` | `permitAll()` | API đăng ký/đăng nhập phải mở cho tất cả mọi người, kể cả người chưa đăng nhập. |
| `/api/games/**`, `/api/profile/**` | `authenticated()` | Các tính năng cơ bản (chơi game, xem profile) chỉ yêu cầu người dùng đã đăng nhập, không phân biệt vai trò cụ thể ở lớp này. |
| `/api/moderator/**` | `hasRole('GAME_MODERATOR')` hoặc `hasRole('ADMIN')` | Toàn bộ nhóm API kiểm duyệt chỉ dành cho Moderator và Admin. Đây là quy tắc rõ ràng theo nhóm URL nên phù hợp đặt ở `SecurityConfig`. |
| `/api/admin/**` | `hasRole('ADMIN')` | Toàn bộ nhóm API quản trị chỉ dành riêng cho Admin. Quy tắc đơn giản, rõ ràng theo prefix URL. |

### Lý do chọn `requestMatchers` cho các trường hợp trên

1. **Hiệu quả về hiệu năng:** Request bị chặn sớm ở tầng Filter, không cần khởi tạo Controller hay gọi xuống Service, tiết kiệm tài nguyên.
2. **Tập trung và dễ quản lý:** Tất cả quy tắc phân quyền theo URL được khai báo tại một nơi duy nhất (`SecurityConfig`), giúp đội phát triển dễ dàng review tổng quan chính sách bảo mật.
3. **Phù hợp cho quy tắc dạng "nhóm":** Khi quy tắc áp dụng đồng nhất cho toàn bộ một nhóm URL (ví dụ: mọi endpoint bắt đầu bằng `/api/admin/**` đều yêu cầu role ADMIN), việc dùng `requestMatchers` là lựa chọn tối ưu nhất.

## 3. Phân quyền cấp phương thức (`@PreAuthorize`, `@Secured`) - Khi nào sử dụng?

### 3.1. `@Secured` - Cho các quy tắc đơn giản dựa trên vai trò

`@Secured` được sử dụng khi điều kiện phân quyền chỉ đơn giản là kiểm tra người dùng có thuộc một hoặc nhiều vai trò nhất định hay không.

**Ví dụ áp dụng:**

| Phương thức | Annotation | Lý do |
|---|---|---|
| `GameController.deleteGame()` | `@Secured({"ROLE_GAME_MODERATOR", "ROLE_ADMIN"})` | Chỉ cần kiểm tra vai trò, không có điều kiện phức tạp nào khác. `@Secured` ngắn gọn và rõ ràng cho trường hợp này. |
| `UserController.getAllUsers()` | `@Secured("ROLE_ADMIN")` | Chỉ Admin mới có quyền xem danh sách toàn bộ người dùng. Quy tắc đơn giản, một vai trò duy nhất. |

**Lý do chọn `@Secured`:**
- Cú pháp ngắn gọn, dễ đọc.
- Không cần sử dụng SpEL (Spring Expression Language).
- Phù hợp cho các quy tắc phân quyền "cứng" chỉ dựa trên vai trò.

### 3.2. `@PreAuthorize` - Cho các quy tắc phức tạp, phụ thuộc ngữ cảnh

`@PreAuthorize` được sử dụng khi điều kiện phân quyền cần logic phức tạp hơn, ví dụ: kết hợp nhiều điều kiện, kiểm tra dữ liệu đầu vào (parameter), hoặc so sánh với thông tin của người dùng hiện tại.

**Ví dụ áp dụng:**

| Phương thức | Annotation | Lý do |
|---|---|---|
| `GameController.purchaseItem()` | `@PreAuthorize("hasRole('PLAYER') and #playerId == authentication.principal.id")` | Ngoài việc kiểm tra vai trò PLAYER, còn cần đảm bảo người dùng chỉ có thể mua vật phẩm cho chính mình (so sánh `playerId` từ request với `id` trong token JWT). Đây là điều kiện phụ thuộc vào dữ liệu đầu vào mà `@Secured` không thể xử lý. |
| `GameController.submitComment()` | `@PreAuthorize("isAuthenticated() and (#comment.content.length() <= 500)")` | Kiểm tra người dùng đã đăng nhập và nội dung bình luận không vượt quá 500 ký tự. Đây là logic kết hợp giữa xác thực và validation dữ liệu đầu vào. |

**Lý do chọn `@PreAuthorize`:**
- Hỗ trợ SpEL, cho phép viết biểu thức logic phức tạp.
- Có thể truy cập trực tiếp vào tham số của phương thức (`#paramName`) và thông tin xác thực (`authentication.principal`).
- Linh hoạt cho các quy tắc phân quyền phụ thuộc vào ngữ cảnh runtime.

## 4. Chiến lược kết hợp hai phương pháp

```
Request HTTP đến
       │
       ▼
┌──────────────────────────────────┐
│  Lớp 1: SecurityConfig          │
│  (requestMatchers - URL-based)   │
│                                  │
│  • /api/auth/** → permitAll      │
│  • /api/admin/** → ADMIN only    │
│  • /api/moderator/** → MOD/ADMIN │
│  • /api/** → authenticated       │
├──────────────────────────────────┤
│         Chặn sớm nếu            │
│      không đủ quyền cơ bản      │
└──────────┬───────────────────────┘
           │ (Passed)
           ▼
┌──────────────────────────────────┐
│  Lớp 2: Controller/Service      │
│  (Method-level security)         │
│                                  │
│  • @Secured → kiểm tra vai trò  │
│    đơn giản                      │
│  • @PreAuthorize → kiểm tra     │
│    điều kiện phức tạp (SpEL)     │
├──────────────────────────────────┤
│      Kiểm tra chi tiết theo     │
│     ngữ cảnh nghiệp vụ cụ thể  │
└──────────────────────────────────┘
```

### Nguyên tắc phân chia

1. **`requestMatchers`** xử lý phân quyền "thô" theo nhóm URL: chặn toàn bộ request không hợp lệ trước khi vào Controller.
2. **`@Secured`** xử lý phân quyền "tinh" đơn giản tại từng phương thức: khi chỉ cần kiểm tra vai trò.
3. **`@PreAuthorize`** xử lý phân quyền "tinh" phức tạp: khi cần logic SpEL, kiểm tra dữ liệu đầu vào, hoặc so sánh với thông tin người dùng hiện tại.

### Lợi ích của chiến lược kết hợp

- **Defense in Depth (Bảo vệ nhiều lớp):** Ngay cả khi một lớp bị bypass hoặc cấu hình sai, lớp còn lại vẫn đảm bảo an toàn.
- **Tối ưu hiệu năng:** Request không hợp lệ bị chặn sớm ở tầng Filter mà không cần xử lý thêm.
- **Dễ bảo trì:** Quy tắc URL tập trung ở `SecurityConfig`, quy tắc nghiệp vụ chi tiết nằm ngay tại phương thức Controller tương ứng.
- **Linh hoạt mở rộng:** Khi thêm API mới, chỉ cần thêm annotation ở Controller mà không phải sửa `SecurityConfig` (nếu URL pattern đã được cover). Khi thêm nhóm API hoàn toàn mới, chỉ cần thêm một dòng `requestMatchers` vào `SecurityConfig`.

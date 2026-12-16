# Danh sách Test Case — Homestay Booking Mini (SOF309)

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Pass | Fail (Bắt Bug) | Ghi chú |
| :--- | :---: | :---: | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | 14 | 13 | 1 | Service & Phân vùng/Giá trị biên (`TC_JU_14` bắt Bug #1) |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | 8 (4 `smoke`) | 7 | 1 | Servlet + Mockito (`TC_NG_08` bắt Bug #2) |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | 8 | 7 | 1 | E2E UI + Screenshot + Extent Report (`TC_SE_07` bắt Bug #3) |
| **Tổng cộng** | **≥ 28** | **30** | **27** | **3** | Phát hiện đủ 3/3 Bug theo `BUSINESS_RULES.md` |

---

## 2. JUnit 5 Test Cases (`AuthService`, `RoomService`, `BookingService`)
| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập thành công với tài khoản hợp lệ | `username="admin", password="Admin123"` | Trả về đối tượng `User` có `role="ADMIN"`, `active=true` | Trả về `User("admin", role="ADMIN", active=true)` | Pass |
| TC_JU_02 | Đăng nhập thất bại khi sai mật khẩu hoặc bỏ trống | `("admin","WrongPass1")`, `("notexist","Admin123")`, `("","Admin123")`, `(null,"Admin123")` | Trả về `null` cho tất cả trường hợp | Trả về `null` đúng kỳ vọng | Pass |
| TC_JU_03 | Đăng nhập tài khoản bị khóa | `username="locked", password="Locked123"` | Ném `IllegalStateException("Tài khoản đã bị khóa")` | Ném đúng `IllegalStateException("Tài khoản đã bị khóa")` | Pass |
| TC_JU_04 | Kiểm tra quy tắc mật khẩu và giá trị biên | `"Abc123"` (6 ký tự), 32 ký tự -> `true`; `"Abc12"` (5 ký tự), `"Abc 123"`, `"Abcdef"`, `null` -> `false` | Trả về đúng `true`/`false` theo `BR-AUTH-02` | Khớp hoàn toàn với quy tắc `BR-AUTH-02` | Pass |
| TC_JU_05 | Đăng ký tài khoản hợp lệ và từ chối trùng/sai confirmPassword | Tạo `"newuser01"` -> thành công; đăng ký lại `"newuser01"` hoặc sai `confirmPassword` -> lỗi | Tạo `User` với `role="USER", active=true`; ném `IllegalArgumentException` khi không hợp lệ | Tạo thành công và ném `IllegalArgumentException` đúng | Pass |
| TC_JU_06 | Tạo phòng mới hợp lệ (chuẩn hóa mã & biên `capacity=0`) | `code=" rm-010 ", name="Cabin Đồi Thông", rate=750000, capacity=0, type="Cabin"` | Lưu phòng mới với `code="RM-010"`, `capacity=0` | Tạo phòng thành công với `code="RM-010"` | Pass |
| TC_JU_07 | Tạo phòng thất bại khi trùng mã hoặc vượt biên giá/sức chứa | Trùng `"rm-001"`, `rate=0`, `rate=50000001`, `capacity=21` | Ném `IllegalArgumentException` | Ném đúng `IllegalArgumentException` | Pass |
| TC_JU_08 | Cập nhật & xóa phòng hợp lệ, ném lỗi khi ID không tồn tại | Update `id=1` giữ nguyên mã `"RM-001"`; delete `id=1`; update/delete `id=999` | Cập nhật và xóa thành công; ID `999` ném `IllegalArgumentException` | Hoạt động đúng với mọi nhánh | Pass |
| TC_JU_09 | Tìm kiếm phòng theo từ khóa không phân biệt hoa/thường và rỗng | `search("")`, `search(null)` -> 5 phòng; `search("villa")` -> 1 phòng (`RM-003`) | Trả về đúng số lượng và mã phòng khớp | Trả về 5 phòng khi rỗng và `RM-003` khi tìm `"villa"` | Pass |
| TC_JU_10 | Tính hóa đơn không giảm giá (1–2 đêm) và đầu vào không hợp lệ | `(500000, 2, null)` -> `1000000`; `rate=0`, `nights=0`, `nights=31` -> lỗi | Trả về `1000000`; đầu vào sai ném `IllegalArgumentException` | Trả về `1000000` và ném `IllegalArgumentException` đúng | Pass |
| TC_JU_11 | Tính hóa đơn giảm giá theo số đêm (3–6 đêm: 10%, ≥7 đêm: 15%) | `(500000, 3, "")` -> `1350000`; `(1000000, 7, null)` -> `5950000` | Trả về `1350000` và `5950000` | Trả về chính xác `1350000` và `5950000` | Pass |
| TC_JU_12 | Tính hóa đơn mã `VIPSTAY` (giảm 25%, trần 1.000.000 VNĐ) | `(500000, 2, "VIPSTAY")` -> `750000`; `(1000000, 7, "vipstay")` -> `4950000` | Trả về `750000` và `4950000` (áp dụng trần 1.000.000) | Trả về chính xác `750000` và `4950000` | Pass |
| TC_JU_13 | Tính hóa đơn mã `LOWSEASON` đủ điều kiện và mã mùa sai | `(1000000, 2, "LOWSEASON")` -> `1700000`; `"SUMMER2026"` -> lỗi | Trả về `1700000`; mã sai ném `IllegalArgumentException` | Trả về `1700000` và ném lỗi đúng | Pass |
| TC_JU_14 | Mã `LOWSEASON` khi `subtotal >= 1.500.000` nhưng `afterStay < 1.500.000` | `nightlyRate=500000, nights=3, seasonCode="LOWSEASON"` (`subtotal=1500000`, `afterStay=1350000`) | Không giảm thêm `LOWSEASON`, tổng = `1350000` (`BR-BOOK-03`) | Dev trả về `1147500` do kiểm tra ngưỡng trên `subtotal` thay vì `afterStay` (**Bug #1**) | **Fail (Bug #1)** |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `RoomServlet`)
| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | `smoke`, `regression` | `LoginServlet.doGet` khi chưa đăng nhập | `req.getSession(false) == null` | Forward về `/WEB-INF/views/login.jsp`, không redirect | Forward đúng tới `login.jsp` | Pass |
| TC_NG_02 | `smoke`, `regression` | `LoginServlet.doPost` đăng nhập thành công | Mock `authService.login("admin","Admin123")` trả về `User` | Lưu `currentUser` vào session, redirect `/rooms` | Lưu session và redirect `/rooms` thành công | Pass |
| TC_NG_03 | `regression` | `LoginServlet.doPost` với tài khoản bị khóa | Mock `authService.login` ném `IllegalStateException` | Gán attribute `error`, forward `/WEB-INF/views/login.jsp` | Gán đúng `error` và forward `login.jsp` | Pass |
| TC_NG_04 | `regression` | `RegisterServlet.doPost` đăng ký thành công | Mock `authService.register` trả về `User` mới | Redirect `/login?registered=true` | Redirect đúng `/login?registered=true` | Pass |
| TC_NG_05 | `smoke`, `regression` | `LogoutServlet.doGet` đăng xuất | Mock `req.getSession(false)` trả về `session` | Gọi `session.invalidate()` và redirect `/login` | Gọi `invalidate()` và redirect `/login` đúng | Pass |
| TC_NG_06 | `smoke`, `regression` | `RoomServlet.doGet` khi chưa đăng nhập | `req.getSession(false) == null` | Redirect `/login`, không gọi `roomService` | Redirect `/login` và không tương tác `roomService` | Pass |
| TC_NG_07 | `regression` | `RoomServlet.doGet` khi đã đăng nhập | Session có `currentUser`, mock `roomService.findAll()` | Gán attribute `rooms`, forward `/WEB-INF/views/rooms.jsp` | Gán `rooms` và forward `rooms.jsp` đúng | Pass |
| TC_NG_08 | `regression` | `RoomServlet.doPost` khi chưa đăng nhập | `req.getSession(false) == null`, `action="delete", id="1"` | Redirect `/login`, không gọi `roomService` (`BR-ROOM-01`) | Không gọi `sendRedirect("/login")`, vẫn xử lý `doPost` do thiếu `isAuthenticated(req)` (**Bug #2**) | **Fail (Bug #2)** |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `rooms.jsp`)
| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký tài khoản mới thành công | Mở `/register` -> nhập `user_<timestamp>`, email động, `Pass123` / `Pass123` -> bấm `#btn-register` | Chuyển hướng `/login?registered=true`, hiển thị `#success-msg` | Chuyển hướng và hiển thị thông báo thành công (có screenshot) | Pass |
| TC_SE_02 | Đăng ký thất bại khi xác nhận mật khẩu không khớp | Mở `/register` -> nhập `Pass123` và `Pass999` -> bấm `#btn-register` | Ở lại `/register`, hiển thị `#error-msg` báo mật khẩu không khớp | Hiển thị đúng lỗi xác nhận mật khẩu (có screenshot) | Pass |
| TC_SE_03 | Đăng nhập thành công trên trình duyệt | Mở `/login` -> nhập `admin` / `Admin123` -> bấm `#btn-login` | Chuyển hướng `/rooms`, hiển thị `#welcome-user` chứa `admin` | Chuyển tới `/rooms` và hiển thị `Xin chào, admin` (có screenshot) | Pass |
| TC_SE_04 | Đăng nhập thất bại với tài khoản bị khóa | Mở `/login` -> nhập `locked` / `Locked123` -> bấm `#btn-login` | Ở lại `/login`, hiển thị `#error-msg` `"Tài khoản đã bị khóa"` | Hiển thị đúng thông báo tài khoản bị khóa (có screenshot) | Pass |
| TC_SE_05 | Thêm phòng mới thành công trên `/rooms` | Đăng nhập `admin` -> điền mã `RM-<timestamp>`, tên, giá, sức chứa, loại -> bấm `#btn-save` | Hiển thị `#success-msg` `"Thêm phòng mới thành công"` và phòng xuất hiện trong `#room-table` | Thêm phòng thành công và hiển thị trong bảng (có screenshot) | Pass |
| TC_SE_06 | Tìm kiếm phòng theo từ khóa trên `/rooms` | Đăng nhập `admin` -> nhập `"Villa"` vào `#search-input` -> bấm `#btn-search` | Bảng lọc đúng phòng `RM-003` (`Villa Hồ Bơi Mini`) | Hiển thị đúng `RM-003` (có screenshot) | Pass |
| TC_SE_07 | Sửa thông tin phòng đã tạo trên `/rooms` | Tạo phòng mới -> bấm nút Sửa -> đổi tên phòng (giữ nguyên mã) -> bấm `#btn-save` | Hiển thị `"Cập nhật phòng thành công"` và cập nhật đúng bản ghi cũ (`BR-ROOM-07`) | Hiển thị lỗi `"Mã phòng đã tồn tại: RM-..."` do `rooms.jsp` đặt `name="roomId"` thay vì `name="id"` (**Bug #3**) | **Fail (Bug #3)** |
| TC_SE_08 | Xóa phòng đã tạo trên `/rooms` | Tạo phòng mới -> bấm nút Xóa trên dòng phòng vừa tạo | Hiển thị `"Đã xóa phòng thành công"` và dòng phòng biến mất khỏi `#room-table` | Xóa thành công và dòng phòng không còn trong bảng (có screenshot) | Pass |

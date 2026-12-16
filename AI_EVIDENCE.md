# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Mục tiêu:** Kiểm thử tự động toàn diện ứng dụng **Homestay Booking Mini** theo đúng đặc tả nghiệp vụ trong `BUSINESS_RULES.md`, đảm bảo không chỉnh sửa mã nguồn phần DEV (`src/main/`) và phát hiện trung thực các lỗi (bug) còn tồn tại.
- **Phạm vi kiểm thử:**
  - **Unit Test (JUnit 5 — 14 TC):** `AuthService`, `RoomService`, `BookingService` (tập trung phân vùng tương đương, giá trị biên, negative test).
  - **Servlet Test (TestNG + Mockito — 8 TC, gồm 4 TC `smoke`):** `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `RoomServlet`.
  - **E2E UI Test (Selenium WebDriver POM — 8 TC):** Luồng Đăng ký (`/register`), Đăng nhập (`/login`), CRUD & Tìm kiếm phòng (`/rooms`).
- **Môi trường & Công cụ:** Java 17/21, Maven 3.9+, Embedded Tomcat 10.1, JUnit 5, TestNG 7.10, Mockito 5.14, Selenium 4.27 (Chrome Headless), Extent Reports 5.1, GitHub Actions CI.
- **Chiến lược dữ liệu test:**
  - JUnit 5 gọi `DataStore.getInstance().reset()` trong `@BeforeEach` để đảm bảo độc lập dữ liệu.
  - Selenium sinh dữ liệu động theo timestamp (`user_<6 số cuối>`, `RM-<6 số cuối>`) để chạy lặp lại nhiều lần không bị trùng dữ liệu trên RAM.
- **Tiêu chí Pass/Fail:**
  - Test Case khớp đặc tả `BUSINESS_RULES.md` -> **Pass**.
  - Test Case chỉ ra sai khác giữa code DEV và `BUSINESS_RULES.md` -> ghi nhận **Fail (phát hiện Bug)**.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Gen AI + RAG phân tích `BUSINESS_RULES.md` & Thiết kế Test Case
- **Prompt đã dùng:**
  > "Đọc toàn bộ `BUSINESS_RULES.md` và `README.md` làm ngữ cảnh chuẩn. Thiết kế 30 test case cơ bản (14 JUnit 5, 8 TestNG có group `smoke`, 8 Selenium POM) áp dụng phân vùng tương đương, giá trị biên và negative test để bao phủ đầy đủ nghiệp vụ và phát hiện bug so với đặc tả."
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI trích xuất đầy đủ các quy tắc `BR-AUTH-01..04`, `BR-ROOM-01..07`, `BR-BOOK-01..04` và lập bảng 30 test case vào `testcase.md`.
  - Sinh viên kiểm tra lại các điểm biên quan trọng (mật khẩu 5/6/32 ký tự, `capacity=0`, ngưỡng `afterStay = 1.500.000` của `LOWSEASON`, quyền truy cập `POST /rooms`) để đảm bảo đủ số lượng tối thiểu của từng công cụ.

### Giai đoạn 2: Sinh code JUnit 5 & Page Object / Test Script (Selenium)
- **Prompt đã dùng:**
  > "Viết 3 class JUnit 5 (`AuthServiceTest`, `RoomServiceTest`, `BookingServiceTest`) gọi `DataStore.getInstance().reset()` trước mỗi test, và xây dựng cấu trúc Selenium POM (`LoginPage`, `RegisterPage`, `RoomsPage`, `BaseSeleniumSetup`, `AuthSeleniumTest`, `RoomSeleniumTest`) kèm chụp ảnh màn hình và Extent Report."
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI sinh đầy đủ các class Unit Test và POM sạch, dễ đọc, dùng mã phòng và username động theo timestamp.
  - Sinh viên bổ sung cơ chế tự kiểm tra cổng `8080` trong `BaseSeleniumSetup` để tự khởi động `AppServer` nếu chưa bật, giúp chạy `mvn test -Pselenium` thuận tiện trên VS Code.

### Giai đoạn 3: Debug stack trace / lỗi khi chạy Test (Selenium & TestNG)
- **Prompt đã dùng:**
  > "Khi chạy `AuthSeleniumTest` và `RoomSeleniumTest`, test bị lỗi `AssertionFailedError` do đọc URL trước khi chuyển trang xong và `StaleElementReferenceException` sau khi bấm Xóa. Hãy phân tích stack trace và khắc phục."
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI phân tích nguyên nhân do thao tác click submit form cần chờ trình duyệt điều hướng/tải lại DOM.
  - Đã thêm `WebDriverWait` với `ExpectedConditions.urlContains(...)` trong `AuthSeleniumTest` và `ExpectedConditions.stalenessOf(...)` trong `RoomsPage`, giúp các test hợp lệ chạy ổn định 100%.

### Giai đoạn 4: Sinh & giải thích file YAML GitHub Actions (`.github/workflows/ci.yml`)
- **Prompt đã dùng:**
  > "Tạo file `.github/workflows/ci.yml` chạy tự động khi `push` / `pull_request` với JDK 17: chạy JUnit 5, chạy riêng group `smoke` của TestNG, chạy full TestNG, khởi động nền `AppServer` rồi chạy Selenium Headless Chrome, và upload toàn bộ báo cáo (`surefire-reports`, `extent-reports`, `screenshots`) lên GitHub Actions Artifacts."
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - Workflow cấu hình `continue-on-error: true` cho các suite có chứa test phát hiện bug có chủ đích (để các bước sau và bước `upload-artifact` luôn chạy đầy đủ), đồng thời giữ bước `mvn test -Ptestng -Dgroups=smoke` chạy xanh 100%.

### Giai đoạn 5: AI Code Review & Đối soát Bug thực tế
- **Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md`, không sửa code DEV):**
  1. **Bug #1 — `BookingService.calculateBill()` (`TC_JU_14`):** Theo `BR-BOOK-03`, điều kiện áp dụng mã `LOWSEASON` phải kiểm tra `afterStay >= 1_500_000` (sau khi trừ giảm giá số đêm), nhưng code DEV kiểm tra trên `subtotal` (`if (subtotal >= MIN_AFTER_STAY_FOR_LOWSEASON)`). Với `500.000 x 3 đêm + LOWSEASON`, `afterStay = 1.350.000 < 1.500.000` đáng lẽ không giảm thêm (`1.350.000`), nhưng DEV giảm thêm 15% còn `1.147.500`.
  2. **Bug #2 — `RoomServlet.doPost()` (`TC_NG_08`):** Theo `BR-ROOM-01`, mọi yêu cầu `GET` và `POST` trên `/rooms` đều bắt buộc kiểm tra đăng nhập, nếu chưa đăng nhập phải chuyển hướng `/login` và không tác động dữ liệu. Code DEV thiếu kiểm tra `isAuthenticated(req)` trong `doPost()`, cho phép request chưa đăng nhập gọi thao tác thêm/sửa/xóa phòng.
  3. **Bug #3 — `rooms.jsp` form Sửa phòng (`TC_SE_07`):** Theo `BR-ROOM-07`, khi bấm nút **Sửa** và **Lưu phòng**, hệ thống phải cập nhật đúng bản ghi hiện tại. Trong `rooms.jsp`, thẻ ẩn đặt `name="roomId"` trong khi `RoomServlet.doPost()` đọc `req.getParameter("id")`, khiến chức năng Sửa bị hiểu nhầm thành Tạo mới và báo lỗi `"Mã phòng đã tồn tại"`.
- **Quyết định tiếp thu từ AI Code Review:**
  - Giữ các test case ở mức cơ bản, rõ ràng, mỗi test case tập trung kiểm tra đúng một mục tiêu nghiệp vụ; không chỉnh sửa bất kỳ file nào trong `src/main/`.

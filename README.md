# Arrows Helper (Android 10+)

Bản thử nghiệm tự quét hình ảnh, tìm đầu mũi tên, kiểm tra đường đi và click qua Accessibility. Chỉ hoạt động trong package `com.redlionlabs.arrowsgo`. Không sửa game, không dùng root, không gửi ảnh ra ngoài. Không tích hợp dữ liệu màn chơi lấy từ APK; nhận diện từ ảnh hiện tại. Chưa kiểm thử trên Android thật, không cam kết giải mọi màn; không tự bấm nút chuyển màn/quảng cáo. Stop ngăn lệnh click mới; một thao tác đã gửi cho Android có thể hoàn thành.

## Build bằng GitHub
1. Giải nén ZIP vào máy tính. Tạo repository GitHub mới (có thể private).
2. Đẩy toàn bộ nội dung thư mục, bao gồm `.github/workflows/build.yml`, lên nhánh `main` hoặc `master`. Dùng `git add .` để không bỏ sót thư mục ẩn. 
3. Vào Actions → Build Android APK. Nếu chưa chạy, nhấn Run workflow.
4. Khi build thành công, mở run → Artifacts → ArrowsHelper-APK. Giải nén artifact để lấy `app-debug.apk`.

## Dùng
- Cài APK vừa build trên Android 10 trở lên. Bật CLICK (Trợ năng) và FLOAT (Hiển thị trên ứng dụng khác).
- Nhấn START, chấp nhận ghi màn hình. Mở màn chơi, kéo thanh nổi ra ngoài vùng chơi nếu cần rồi nhấn ▶. ■ dừng, × đóng và ngừng ghi màn hình.
- Điều chỉnh biên trên/dưới vùng quét theo điện thoại. Mặc định 20–87% chiều cao, thời gian đợi 450ms. Nếu game bị animation chậm, tăng thời gian. Tool tự chờ nếu không tìm được nước đi; cần tự chuyển màn nếu game yêu cầu.
- Không sử dụng trên ứng dụng khác. Chỉ chạy dọc. 

## Kiểm thử
GitHub Actions chạy bài test JVM nhận diện ảnh Level 3 do người dùng cung cấp trước khi build. SDK 35, Gradle 8.9, AGP 8.7.3, Java 17. Kết quả test ảnh không chứng minh hiệu quả trên toàn bộ các màn.

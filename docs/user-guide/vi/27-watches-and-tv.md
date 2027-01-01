## Đồng hồ và TV {#devices}

SandFly chạy trên đồng hồ Wear OS, Android TV và Google TV. Chương này mô tả những điểm khác biệt của SandFly trên các thiết bị đó so với điện thoại. Mọi nội dung khác trong hướng dẫn này cũng áp dụng cho các thiết bị đó, trừ những tính năng cần màn hình cảm ứng, điện thoại hoặc phần cứng mà thiết bị không có.

### Đồng hồ Wear OS {#devices-watch}

Đồng hồ có bản dựng SandFly riêng, `sandfly-wear.apk`. Bản dựng này có cùng chế độ cài đặt như trên điện thoại, trừ chế độ cài đặt cho những tính năng đồng hồ không hỗ trợ.

#### Cài đặt SandFly trên đồng hồ {#devices-watch-install}

Bạn cài đặt `sandfly-wear.apk` từ máy tính bằng adb.

1. Tải `sandfly-wear.apk` từ [bản phát hành mới nhất](https://github.com/aaron-gh/SandFly/releases/latest) xuống máy tính.
2. Trên đồng hồ, bật tùy chọn cho nhà phát triển, rồi bật **Gỡ lỗi ADB** và tính năng gỡ lỗi không dây. Các bước tuỳ thuộc vào đồng hồ. Trên hầu hết đồng hồ, hãy nhấn bảy lần vào số bản dựng trong phần cài đặt **Giới thiệu** để hiện tùy chọn cho nhà phát triển.
3. Trên máy tính, kết nối với đồng hồ bằng `adb connect` và địa chỉ hiển thị trong chế độ cài đặt gỡ lỗi không dây của đồng hồ. Một số đồng hồ cần ghép nối trước bằng `adb pair`.
4. Chạy:

   ```
   adb install sandfly-wear.apk
   ```

5. Trên đồng hồ, bật SandFly trong phần cài đặt hỗ trợ tiếp cận.

Để mở phần cài đặt SandFly trên đồng hồ, hãy mở **SandFly** trong danh sách ứng dụng của đồng hồ. Lần đầu SandFly được bật, SandFly mở phần hướng dẫn cho đồng hồ.

#### Cử chỉ trên đồng hồ {#devices-watch-gestures}

Màn hình đồng hồ theo dõi được tối đa hai ngón tay, nên không có cử chỉ ba hoặc bốn ngón tay. Thao tác vuốt bằng hai ngón tay được chuyển đến ứng dụng để cuộn.

Đồng hồ dùng cử chỉ mặc định của điện thoại, trừ:

| Cử chỉ | Lệnh trên đồng hồ |
| --- | --- |
| Nhấn đúp và giữ bằng 2 ngón tay | Mở trình đơn SandFly |
| Nhấn 3 lần và giữ bằng 2 ngón tay | Bật hoặc tắt giọng nói |
| Vuốt sang trái rồi lên trên | Nhắc lại cụm từ được nói gần đây nhất |
| Vuốt sang phải rồi lên trên | Tăng âm lượng |
| Vuốt sang phải rồi xuống dưới | Giảm âm lượng |
| Vuốt sang trái rồi xuống dưới | Chưa gán |

Về cử chỉ mặc định của điện thoại, hãy xem [](#appendix-gestures). Để thay đổi một cử chỉ, hãy chuyển đến **Cử chỉ**. Xem [](#gestures).

#### Chế độ cài đặt và tính năng trên đồng hồ {#devices-watch-settings}

Trên đồng hồ:

- Theo mặc định, chế độ điều khiển chức năng đọc có **Di chuyển** và **Âm lượng của dịch vụ Hỗ trợ tiếp cận**. Xem [](#reading).
- Trình đơn SandFly cuộn được, để có thể đến mọi mục. Theo mặc định, **Mô tả nội dung trên màn hình** không có trong trình đơn. Mục tắt SandFly có tên **Tắt**. Xem [](#commands).
- **Tính năng mới trong SandFly** có tên **Tính năng mới**.
- Không có Tạm dừng SandFly, và **Tiếp tục SandFly** không hiển thị. Xem [](#pause).
- **Thực hành cử chỉ** không hiển thị trong **Trợ giúp và phản hồi** hoặc **Cử chỉ**.
- **Hướng dẫn sử dụng**, **Luyện cử chỉ**, **Thực hành bàn phím** và **Chia sẻ nhật ký** không có trong **Trợ giúp và phản hồi**, và các màn hình cài đặt không có nút **Trợ giúp**.
- **Lịch sử phiên bản** và **Chính sách quyền riêng tư** hiển thị địa chỉ của trang khi đồng hồ không có trình duyệt.
- Macro không có các bước **Mở trang cài đặt**, **Đặt âm lượng**, **Đặt chế độ chuông**, **Nhấn phím**, **Hiện thông điệp**, **Tải đường liên kết**, **Dịch văn bản** và **Chia sẻ văn bản**. Xem [](#macros).

Các tính năng sau không có trên đồng hồ, và chế độ cài đặt của chúng không hiển thị: tập lệnh, điểm đánh dấu vị trí, tiện ích ứng dụng, lưới màn hình, NVDA Remote, chạm trực tiếp, **Nhấn đúp thực hiện thao tác nhấn trên màn hình**, nhấn mặt sau, lắc, chế độ cài đặt cử chỉ ở cạnh và góc, các cử chỉ **Giữ rồi thực hiện cử chỉ** và **Nhấn rồi vuốt**, bàn phím chữ nổi, bàn phím viết tay, bàn phím SandFly, AI trên thiết bị, **Dùng SandFly làm hình nền**, **Dùng loa ngoài khi đưa điện thoại ra xa tai**, **Đặt lại âm thanh hỗ trợ tiếp cận sau cuộc gọi**, **Phím tắt phím âm lượng khi màn hình tắt** và **Hiện hướng dẫn tắt SandFly**.

Về thông báo trên đồng hồ Samsung, hãy xem [](#notifications).

#### Bản cập nhật trên đồng hồ {#devices-watch-updates}

Đồng hồ cập nhật lên bản dựng mới dành cho đồng hồ, như mô tả trong [](#updates). Đồng hồ tải bản cập nhật xuống qua Wi-Fi của chính đồng hồ khi có Wi-Fi, không qua điện thoại, và hiển thị tiến trình trong một thông báo. Nếu lời nhắc cài đặt không mở ra, chẳng hạn như khi màn hình tắt trong lúc tải xuống, hãy nhấn vào thông báo **Đã tải bản cập nhật SandFly xuống**.

### Android TV {#devices-tv}

Tệp `sandfly.apk` dùng cho điện thoại cũng cài đặt được trên Android TV và Google TV.

#### Cài đặt SandFly trên TV {#devices-tv-install}

1. Trên TV, bật tùy chọn cho nhà phát triển và tính năng gỡ lỗi qua mạng. Các bước tuỳ thuộc vào TV.
2. Trên một máy tính cùng mạng, kết nối với TV bằng `adb connect` và địa chỉ IP của TV.
3. Tải `sandfly.apk` từ [bản phát hành mới nhất](https://github.com/aaron-gh/SandFly/releases/latest) xuống và chạy:

   ```
   adb install sandfly.apk
   ```

4. Trên TV, bật SandFly trong phần cài đặt hỗ trợ tiếp cận. Trên hầu hết TV, phần này nằm trong **Cài đặt** > **Device Preferences** > **Hỗ trợ tiếp cận**.

Trên nhiều TV, nhấn và giữ đồng thời nút Quay lại và nút Xuống trên điều khiển từ xa trong 3 giây sẽ bật hoặc tắt SandFly. Đây là phím tắt hỗ trợ tiếp cận của TV, bạn cũng có thể đặt phím tắt này trong phần cài đặt của TV.

Để mở phần cài đặt SandFly, hãy chọn **Cài đặt SandFly** trong danh sách ứng dụng trên màn hình chính của TV.

#### Dùng điều khiển từ xa {#devices-tv-remote}

Trên TV, điều khiển từ xa di chuyển tiêu điểm:

- Các nút mũi tên di chuyển tiêu điểm đến mục tiếp theo ở phía trên, dưới, trái hoặc phải.
- Nút chọn kích hoạt mục đang được lấy tiêu điểm. Khi không kích hoạt được mục đó, thao tác nhấn nút chọn được chuyển đến ứng dụng.
- Nhấn và giữ nút chọn để chạm và giữ mục đang được lấy tiêu điểm.
- Trên thanh trượt, nút chọn bắt đầu chế độ thanh trượt, và SandFly đọc “Đã bắt đầu Chế độ thanh trượt”. Khi đó, các nút mũi tên thay đổi giá trị. Nhấn lại nút chọn để kết thúc chế độ thanh trượt.
- Khi **Chế độ cài đặt cho nhà phát triển** > **Bật gỡ lỗi cây nút** bật, nút tìm kiếm ghi cây các mục trên màn hình vào nhật ký hệ thống. Xem [](#help-developer).

SandFly không xử lý nút mũi tên và nút chọn khi bàn phím ảo đang hiển thị. Về bàn phím vật lý, hãy xem [](#keyboards).

#### Chế độ cài đặt và tính năng trên TV {#devices-tv-settings}

Trên TV:

- Chế độ cài đặt cho những tính năng cần màn hình cảm ứng hoặc điện thoại không hiển thị, chẳng hạn như **Cử chỉ**, **Thực hành cử chỉ**, **Luyện cử chỉ**, **Chạm trực tiếp**, **Lưới màn hình**, **Tiện ích của ứng dụng**, **Đọc trạng thái**, **Dùng chế độ tổng quan của SandFly**, **Dùng danh sách thông báo của SandFly**, **Dùng loa ngoài khi đưa điện thoại ra xa tai** và **Mô tả hình ảnh và màn hình**. Các màn hình cài đặt **Trình đơn SandFly** và **Chế độ điều khiển chức năng đọc** cũng không hiển thị.
- Không có Tạm dừng SandFly, và **Tiếp tục SandFly** không hiển thị. Xem [](#pause).
- **Trợ giúp và phản hồi** > **Hướng dẫn về SandFly** mở phần hướng dẫn cho TV nếu TV có phần hướng dẫn. Nếu không, mục này có tên **Trợ giúp**.
- **Tính năng mới trong SandFly** không hiển thị.
- TV thường không hiện thông báo, nên thông báo cập nhật có thể không xuất hiện. Để cập nhật, hãy chuyển đến **Cập nhật và cài đặt** > **Kiểm tra bản cập nhật**. Xem [](#updates-check).

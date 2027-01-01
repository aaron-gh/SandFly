## Âm thanh, rung và đầu ra âm thanh {#sound}

SandFly phát âm thanh và rung cho các thao tác và sự kiện, chẳng hạn như di chuyển tiêu điểm, kích hoạt mục, cuộn và mở cửa sổ. **Âm thanh và kiểu rung** trong phần cài đặt SandFly bật và tắt âm thanh và rung, đặt âm lượng và cường độ, đồng thời chứa các chủ đề âm thanh và âm thanh chế độ điều khiển. **Đầu ra âm thanh** đặt nơi phát lời nói và âm thanh, mức âm lượng, và việc xảy ra với âm thanh khác và với cuộc gọi khi SandFly bật.

Để biết về công cụ chuyển văn bản sang lời nói, giọng nói, tốc độ lời nói, âm lượng lời nói và hiệu ứng giọng nói, xem [](#speech). Để biết về phím âm lượng và **Phản hồi khi đổi âm lượng**, xem [](#buttons).

### Bật hoặc tắt âm thanh {#sound-feedback}

Nhóm **Âm thanh** của **Âm thanh và kiểu rung** có các chế độ cài đặt sau:

- **Phản hồi bằng âm thanh**: phát âm thanh SandFly. Bật theo mặc định. Khi tùy chọn này tắt, rung vẫn phát.
- **Âm lượng phản hồi bằng âm thanh**: âm lượng của âm thanh, từ 5 đến 100 phần trăm theo bước 5. Mặc định là 50 phần trăm. Kích hoạt thanh trượt để nhập tỷ lệ phần trăm chính xác.
- **Chủ đề âm thanh**: mở các chủ đề âm thanh đã cài đặt, âm thanh chế độ điều khiển và âm thanh 3D. Xem [](#sound-themes).
- **Âm thanh hộp thoại và cửa sổ bật lên thay cho Thay đổi cửa sổ**: khi chủ đề âm thanh phát **Đã mở hộp thoại**, **Đã mở cửa sổ bật lên** hoặc **Đã đóng cửa sổ bật lên** cho một cửa sổ mới, âm thanh **Thay đổi cửa sổ** không phát cho cửa sổ đó. Rung **Thay đổi cửa sổ** vẫn phát. Tắt theo mặc định. Xem [](#sound-themes-event-sounds).

Lệnh **Bật hoặc tắt tính năng phản hồi bằng âm thanh (âm báo)**, trong nhóm lệnh **Lời nói**, bật hoặc tắt **Phản hồi bằng âm thanh**. Lệnh này có phím tắt mặc định. Xem [](#appendix-keyboard-shortcuts).

Để tắt một âm thanh và giữ các âm thanh còn lại, xem [](#sound-individual).

### Thay đổi rung {#sound-vibration}

Nhóm **Rung** của **Âm thanh và kiểu rung** có các chế độ cài đặt sau. Trên thiết bị không có bộ rung, nhóm này không xuất hiện.

- **Phản hồi bằng cách rung**: phát rung SandFly. Bật theo mặc định. Khi tùy chọn này tắt, âm thanh vẫn phát.
- **Cường độ rung**: độ mạnh của rung, từ 1 đến 200 phần trăm. Mặc định là 100 phần trăm. Kích hoạt thanh trượt để nhập tỷ lệ phần trăm chính xác. Chế độ cài đặt này chỉ xuất hiện trên thiết bị có bộ rung thay đổi được cường độ.
- **Kiểu rung**: cách phát rung. Danh sách chỉ hiển thị các kiểu mà bộ rung phát được, và chế độ cài đặt bị ẩn khi chỉ có một kiểu. Cho đến khi bạn chọn một kiểu, SandFly dùng kiểu đầu tiên trong danh sách.
  - **Hiệu ứng xúc giác**: các hiệu ứng tổng hợp như tiếng nhấp và tiếng tích, trên Android 11 trở lên với bộ rung hỗ trợ các hiệu ứng này.
  - **Xung rung**: rung với cường độ thay đổi, trên bộ rung thay đổi được cường độ.
  - **Chỉ bật và tắt**: bộ rung bật và tắt ở cường độ tối đa. Mọi bộ rung đều phát được kiểu này.
  - **Nhấp mạnh**: mọi kiểu rung phát dưới dạng hiệu ứng nhấp mạnh được xác định sẵn của Android, thay cho mẫu rung của kiểu đó. Các kiểu rung đang tắt vẫn tắt. **Cường độ rung** không áp dụng. Trên Android 10 trở lên.

Nếu rung yếu với **Hiệu ứng xúc giác**, chọn **Xung rung** và tăng **Cường độ rung**.

Rung SandFly phát dưới dạng rung hỗ trợ tiếp cận, nên cường độ rung phản hồi khi chạm trong phần cài đặt Android cũng thay đổi cường độ của các kiểu rung này.

Lệnh **Phản hồi bằng cách rung**, trong nhóm lệnh **Lời nói**, bật hoặc tắt **Phản hồi bằng cách rung**. Xem [](#commands).

### Âm thanh và rung {#sound-events}

Mỗi âm thanh có một kiểu rung riêng, phát cùng âm thanh và cũng phát khi **Phản hồi bằng âm thanh** tắt. Bạn có thể tắt mọi âm thanh và vẫn phân biệt các thao tác bằng rung. Một số kiểu rung, chẳng hạn như rung thông báo và rung của bàn phím chữ nổi, phát mà không có âm thanh.

Các âm thanh, theo tên hiển thị trong **Âm thanh và rung riêng lẻ** và trong danh sách âm thanh của chủ đề:

| Âm thanh | Phát khi |
| --- | --- |
| **Tập trung vào một mục** | Tiêu điểm di chuyển đến một mục. |
| **Tập trung vào một mục có thể thao tác** | Tiêu điểm di chuyển đến một mục mà bạn có thể kích hoạt. |
| **Có thao tác** | Tiêu điểm di chuyển đến một mục có thao tác của ứng dụng, chẳng hạn như Trả lời trên tin nhắn trò chuyện. Xem [](#sound-actions-available). |
| **Chạm vào vùng trống** | Ngón tay chạm vào một phần màn hình không có mục. |
| **Nhấp** | Một mục được kích hoạt. Các phím của bàn phím ảo không phát âm thanh nhấp hoặc rung. |
| **Nhấn và giữ** | Một mục được chạm và giữ. |
| **Đã bắt đầu kéo**, **Đã thả mục được kéo** và **Đã huỷ kéo** | Một ứng dụng bắt đầu, thả hoặc huỷ thao tác kéo, khi **Độ chi tiết** > **Thông báo kéo và thả** được đặt thành **Phát âm thanh** hoặc **Phát âm thanh và đọc**. Chỉ các ứng dụng dùng tính năng kéo và thả của Android mới báo thao tác này, trên Android 12L trở lên. Không có rung tích hợp. |
| **Cuộn** | Danh sách cuộn. |
| **Tiến độ đã thay đổi** | Một thanh tiến trình mà SandFly theo dõi, chẳng hạn như thanh đang có tiêu điểm, tiến lên. Cao độ tăng theo tiến trình. Phát tối đa mỗi 250 ms một lần. Không có rung tích hợp. |
| **Vào một danh sách** và **Rời khỏi một danh sách** | Tiêu điểm di chuyển vào hoặc ra khỏi danh sách. |
| **Thao tác hoàn tất hoặc đã đến cuối** | Một thao tác hoàn tất, hoặc tiêu điểm đến cuối danh sách. |
| **Thay đổi cửa sổ** | Một cửa sổ hoặc màn hình mới mở ra. |
| **Chế độ điều khiển chức năng đọc tiếp theo** và **Chế độ điều khiển chức năng đọc trước** | Một chế độ điều khiển chức năng đọc khác được chọn. |
| **Cử chỉ ở cạnh: điểm bắt đầu**, **Cử chỉ ở cạnh: giai đoạn thứ nhất** và **Cử chỉ ở cạnh: giai đoạn thứ hai** | Các giai đoạn của cử chỉ ở cạnh. Không có trên đồng hồ. |
| **Đã di chuyển điểm chèn** | Di chuyển theo ký tự, từ, dòng hoặc đoạn làm di chuyển con trỏ trong trường văn bản mà bạn chỉnh sửa. |
| **Chuyển sang hàng tiếp theo** và **Quay lại hàng trước** | Một lần vuốt di chuyển tiêu điểm đến một mục trên hàng bên dưới hoặc bên trên. |
| **Quay vòng** | Một lần vuốt đi qua mục cuối cùng đến mục đầu tiên, hoặc qua mục đầu tiên đến mục cuối cùng. Xem [](#reading-wrap). |
| **Tác nhân đã bắt đầu tác vụ**, **Tác nhân đã hoàn tất tác vụ**, **Câu hỏi của tác nhân**, **Tác nhân dừng ở một thao tác nhạy cảm** và **Tác vụ của tác nhân thất bại** | Tác nhân SandFly Pro. Chỉ có trong các bản dựng có SandFly Pro. Xem [](#pro). |
| **Lỗi chính tả** | Một từ viết sai chính tả. |
| **Đường liên kết** | Một đường liên kết trong văn bản. |
| **Văn bản được định dạng** | Văn bản được định dạng, chẳng hạn như in đậm. |
| **Trường mật khẩu** | Tiêu điểm di chuyển đến trường mật khẩu. Phát cùng âm thanh tiêu điểm. Không có rung tích hợp. |
| **Trường bắt buộc** | Tiêu điểm di chuyển đến trường mà ứng dụng đánh dấu là bắt buộc, trên Android 16 trở lên. Phát cùng âm thanh tiêu điểm. Không có rung tích hợp. |
| **Biểu tượng cảm xúc** | Sau một biểu tượng cảm xúc, khi **Độ chi tiết** > **Sau tên biểu tượng cảm xúc** được đặt thành **Phát âm thanh**. Không có rung tích hợp; chủ đề âm thanh có thể thêm rung. Xem [](#verbosity-emoji). |
| **Màn hình tắt** và **Màn hình bật** | Màn hình tắt hoặc bật, ở mọi chế độ chuông. **Màn hình tắt** phát khi **Độ chi tiết** > **Bật và tắt màn hình** > **Màn hình tắt** được đặt thành **Phát âm thanh** hoặc **Phát âm thanh và đọc**. **Màn hình bật** phát khi màn hình bật, trước khi điện thoại được mở khoá. Không có trên đồng hồ. Xem [](#verbosity-screen-on-off). |
| **Mở khoá** | Điện thoại được mở khoá, khi **Độ chi tiết** > **Bật và tắt màn hình** > **Đã mở khoá thiết bị** được đặt thành **Phát âm thanh** hoặc **Phát âm thanh và đọc**. Không có âm thanh hoặc rung tích hợp; chủ đề âm thanh có thể thêm cả hai. Không có trên đồng hồ. |
| **Đã ẩn màn hình** và **Đã hiện màn hình** | Màn hình bị ẩn, hoặc hiển thị lại. Xem [](#display). |
| **Đang tải** | Nội dung mô tả hoặc kết quả khác đang tải. |
| **Đang tải mô hình AI trên thiết bị** | Mô hình AI trên thiết bị đang tải. |
| **Bật chế độ duyệt** và **Tắt chế độ duyệt** | Chế độ duyệt web bật hoặc tắt, khi **Độ chi tiết** > **Thông báo bật hoặc tắt chế độ duyệt** được đặt thành **Phát âm thanh** hoặc **Phát âm thanh và đọc**. Xem [](#web). |
| **Bàn phím đã mở** và **Bàn phím đã đóng** | Bàn phím ảo mở hoặc đóng, khi **Độ chi tiết** > **Thông báo khi bàn phím hiện hoặc ẩn** được đặt thành **Phát âm thanh** hoặc **Phát âm thanh và đọc**. |
| **Thông báo của SandFly** | SandFly đăng thông báo trên một kênh thông báo không có âm thanh. |
| **Đã đóng thông báo** và **Đã xoá tất cả thông báo** | Bạn loại bỏ một thông báo, hoặc tất cả thông báo bằng **Xoá tất cả** trong ngăn thông báo. SandFly cần quyền truy cập thông báo. Thông báo bị xoá bởi ứng dụng của nó hoặc bởi một lần nhấn không phát gì. Không có rung tích hợp. |
| **Đã sạc đầy** | Pin đã sạc đầy, khi **Độ chi tiết** > **Thông báo khi sạc đầy** được đặt thành **Phát âm thanh** hoặc **Phát âm thanh và đọc**. Xem [](#verbosity-announcements). |
| **Đã bắt đầu sạc** và **Đã dừng sạc** | Bộ sạc được kết nối hoặc ngắt kết nối, khi **Độ chi tiết** > **Thông báo khi bắt đầu hoặc dừng sạc** được đặt thành **Phát âm thanh** hoặc **Phát âm thanh và đọc**. Không có rung tích hợp. Xem [](#verbosity-announcements). |
| **Pin yếu** | Mức pin giảm xuống ngưỡng cảnh báo pin yếu của điện thoại. Không có rung tích hợp. |
| **Tác vụ nhanh đã kết thúc** | Tác vụ nhanh kết thúc vì không có cử chỉ Tác vụ nhanh nào được thực hiện kịp thời. Phát cùng rung nhấp. Xem [](#gestures-quick-tasks). |
| **Trình đơn hình tròn** | Các mục của trình đơn hình tròn, tám nốt nhạc. |
| **Đã kết nối màn hình chữ nổi**, **Đã ngắt kết nối màn hình chữ nổi**, **Lệnh chữ nổi không thành công**, **Bật tự động cuộn chữ nổi**, **Tắt tự động cuộn chữ nổi** và **Đã hiệu chỉnh bàn phím chữ nổi** | Màn hình chữ nổi và bàn phím chữ nổi. Xem [](#braille). |
| **Âm thanh chế độ điều khiển: nút** đến **Âm thanh chế độ điều khiển: mục dạng cây** | Âm thanh chế độ điều khiển, mỗi loại chế độ điều khiển một âm thanh. Xem [](#sound-control-sounds). |

#### Âm thanh điều hướng {#sound-navigation-sounds}

SandFly không phát âm thanh khi cử chỉ bắt đầu hoặc kết thúc. Thay vào đó, các âm thanh sau cung cấp phản hồi trong khi điều hướng:

- **Chế độ điều khiển chức năng đọc tiếp theo** và **Chế độ điều khiển chức năng đọc trước** phát khi bạn chọn chế độ điều khiển chức năng đọc khác bằng cử chỉ, trình đơn hình tròn, phím tắt hoặc bàn phím chữ nổi.
- Âm thanh cử chỉ ở cạnh phát khi ngón tay chạm vào cạnh nơi cử chỉ ở cạnh bắt đầu (**Cử chỉ ở cạnh: điểm bắt đầu**, một tiếng tích trầm), khi cử chỉ đến giai đoạn thứ nhất (**Cử chỉ ở cạnh: giai đoạn thứ nhất**) và khi cử chỉ đến giai đoạn thứ hai (**Cử chỉ ở cạnh: giai đoạn thứ hai**). Trượt ngược lại phát âm thanh của giai đoạn mà ngón tay quay về. Nhấc ngón tay không phát gì. Để biết về cử chỉ ở cạnh, xem [](#gestures).
- **Chuyển sang hàng tiếp theo** phát khi một lần vuốt về phía trước di chuyển tiêu điểm đến một mục trên hàng bên dưới mục được đặt tiêu điểm, và **Quay lại hàng trước** phát khi một lần vuốt về phía sau di chuyển tiêu điểm đến một mục trên hàng bên trên. Mỗi mục danh sách là một hàng riêng. Các mục nằm cạnh nhau, chẳng hạn như biểu tượng trên màn hình chính hoặc ô trong bảng, cùng thuộc một hàng. Âm thanh phát cùng âm thanh tiêu điểm, và rung của âm thanh này thay cho rung tiêu điểm. Âm thanh không phát khi tiêu điểm di chuyển sang cửa sổ khác.
- **Quay vòng** phát khi một lần vuốt, hoặc một lần di chuyển theo tiêu đề, đường liên kết hoặc thành phần điều khiển, đi qua mục cuối cùng đến mục đầu tiên hoặc qua mục đầu tiên đến mục cuối cùng, khi **Điều hướng** > **Quay vòng** bật. Âm thanh này phát cùng âm thanh tiêu điểm thay cho **Chuyển sang hàng tiếp theo**, và rung của âm thanh này thay cho rung tiêu điểm. Âm thanh không phát khi trang web tự quay vòng.

#### Âm thanh Có thao tác {#sound-actions-available}

Âm thanh **Có thao tác** phát cho một mục có thao tác của ứng dụng ngoài các thao tác tiêu chuẩn, chẳng hạn như Trả lời và Chuyển tiếp trên tin nhắn trò chuyện trong ứng dụng nhắn tin. Kích hoạt, nhấn và giữ, cuộn, mở rộng và các thao tác tiêu chuẩn khác không được tính, nên một nút thông thường không phát âm thanh **Có thao tác**. Các phím của bàn phím ảo cũng không được tính. Các thao tác nằm trong chế độ điều khiển chức năng đọc **Thao tác** và trong Trình đơn SandFly.

Âm thanh này không có rung tích hợp; chủ đề âm thanh có thể thêm rung.

**Độ chi tiết** > **Có thao tác** đặt thời điểm phát:

- **Phát âm thanh khi mục được tập trung**: sau âm thanh tiêu điểm. Tùy chọn mặc định. Rung do chủ đề thêm vào phát thay cho rung tiêu điểm.
- **Phát âm thanh sau khi đọc mục**: khi nội dung mô tả của mục đã được đọc đến hết. Nếu bạn di chuyển tiếp trước đó, âm thanh không phát. Khi lời nói tắt hoặc bị tập lệnh tắt tiếng, âm thanh phát sau âm thanh tiêu điểm.
- **Đọc**: SandFly đọc "Có thao tác" sau mục, và âm thanh không phát. Xem [](#verbosity-items).
- **Tắt**: không phát âm thanh và không đọc.

#### Tiếng tích khi cuộn {#sound-scroll-ticks}

Khi bạn cuộn danh sách bằng hai ngón tay, SandFly phát một tiếng tích nhẹ cho mỗi mục cuộn qua, nên kéo chậm thì tiếng tích chậm và kéo nhanh thì tiếng tích nhanh. Trong danh sách không báo cáo các mục, một tiếng tích phát sau mỗi 48 dp cuộn. Tiếng tích đầu tiên phát ngay khi thao tác kéo đến ứng dụng. Âm thanh cuộn phát cùng tiếng tích, tối đa mỗi 250 ms một lần, và cao độ tăng dần từ đầu đến cuối danh sách. Thao tác cuộn do SandFly tự thực hiện chỉ phát âm thanh cuộn.

Khi nội dung nghe nhìn đang phát, thao tác cuộn không do ngón tay thực hiện không phát âm thanh cuộn. Khi một ứng dụng phát âm thanh khác, chẳng hạn như tin nhắn thoại, hoặc ghi âm từ micrô ngoài cuộc gọi, thao tác cuộn do ứng dụng tự thực hiện không phát âm thanh cuộn; thao tác cuộn của lệnh SandFly vẫn phát. Khi một nút đã bắt đầu ghi âm đang được giữ bằng cử chỉ nhấn đúp và giữ, thao tác cuộn không phát âm thanh.

### Tắt từng âm thanh và rung {#sound-individual}

**Âm thanh và kiểu rung** > **Âm thanh và rung riêng lẻ** có một nút chuyển cho mỗi âm thanh, trong **Âm thanh**, và cho mỗi kiểu rung, trong **Rung**. Mọi nút chuyển đều bật theo mặc định. Tắt một âm thanh vẫn giữ rung của âm thanh đó, và tắt một kiểu rung vẫn giữ âm thanh tương ứng. **Phản hồi bằng âm thanh** và **Phản hồi bằng cách rung** vẫn tắt mọi âm thanh hoặc mọi kiểu rung cùng lúc.

Để phát một âm thanh hoặc kiểu rung trước khi thay đổi nút chuyển:

1. Di chuyển tiêu điểm đến nút chuyển.
2. Mở trình đơn thao tác.
3. Chọn **Xem trước**.

Thay đổi nút chuyển không phát gì.

Danh sách **Rung** cũng có nút chuyển cho các kiểu rung không có âm thanh: **Thông báo**, **Cử chỉ ở cạnh: trượt ngược lại** và các kiểu rung của bàn phím chữ nổi, chẳng hạn như **Bàn phím chữ nổi: nhập một ký tự** và **Bàn phím chữ nổi: không còn gì để xoá**. Nút chuyển của một kiểu rung cũng tắt kiểu rung mà chủ đề âm thanh đặt thay vào đó.

### Chủ đề âm thanh {#sound-themes}

Chủ đề âm thanh là một bộ âm thanh và rung thay thế âm thanh và rung tích hợp. Mỗi chủ đề cũng có chế độ cài đặt **Âm thanh và rung cho chế độ điều khiển**, **Âm thanh 3D** và **Vẫn đọc loại chế độ điều khiển** riêng. Âm thanh tích hợp là chủ đề **SandFly**, không xoá được.

**Âm thanh và kiểu rung** > **Chủ đề âm thanh** có các phần sau:

- **Tạo chủ đề mới**: tạo chủ đề mới. Xem [](#sound-themes-create).
- **Chủ đề đã cài đặt**: từng chủ đề đã cài đặt. Chủ đề đang dùng hiển thị "Đang dùng" trong phần tóm tắt. Chọn một chủ đề để mở chế độ cài đặt của chủ đề đó. Xem [](#sound-themes-manage).
- **Cài đặt chủ đề**: **Từ một tệp**, **Từ một đường liên kết**, **Thư mục SandFly** và **Từ một nguồn**. Xem [](#sound-themes-install).
- **Bản cập nhật**: **Tự động cập nhật chủ đề âm thanh**, **Kiểm tra bản cập nhật** và các bản cập nhật đang chờ. Xem [](#sound-themes-updates).

#### Cài đặt chủ đề âm thanh {#sound-themes-install}

Tệp chủ đề là một tệp ZIP. Để cài đặt, dùng một trong các cách sau:

- **Từ một tệp**: chọn tệp chủ đề bằng trình chọn tệp của hệ thống.
- **Từ một đường liên kết**: nhập hoặc dán đường liên kết đến tệp chủ đề, hoặc đến kho lưu trữ GitHub chứa chủ đề, rồi chọn **Cài đặt**. Đường liên kết phải bắt đầu bằng `https`.
- **Thư mục SandFly**: các chủ đề mà người dùng SandFly đã tải lên. Chọn một chủ đề, sau đó chọn **Cài đặt**, **Bài đánh giá** (xem [](#scripts-directory-reviews)) hoặc **Báo cáo** để gửi lý do cho nhà phát triển SandFly. **Tìm kiếm** tìm chủ đề theo tên, tác giả hoặc người tải lên. **Danh mục**, **Sắp xếp theo**, đăng nhập, tải lên, danh mục của bản tải lên, **Bản tải lên của bạn** và **Thông báo về bài đánh giá** hoạt động như với tập lệnh; xem [](#scripts-directory).
- **Từ một nguồn**: danh sách kho lưu trữ trên GitHub, GitLab, Codeberg, Gitea hoặc Bitbucket. Chọn **Thêm nguồn** và nhập địa chỉ của kho lưu trữ, chẳng hạn như `github.com/owner/repository`. Chọn một nguồn để liệt kê các tệp chủ đề trong đó, và chọn một tệp chủ đề để cài đặt. Danh sách bắt đầu bằng kho lưu trữ chủ đề SandFly. **Xoá nguồn** xoá một nguồn khỏi danh sách; các chủ đề đã cài đặt từ nguồn đó vẫn được giữ.
- Mở tệp chủ đề bằng SandFly từ trình quản lý tệp hoặc từ mục tải xuống của trình duyệt, hoặc chia sẻ tệp chủ đề hay đường liên kết với SandFly từ ứng dụng khác, rồi chọn **Cài đặt chủ đề âm thanh**.

Trước khi cài đặt, SandFly hiển thị tác giả, nội dung mô tả, số lượng âm thanh và kiểu rung, giấy phép và mọi tệp bị bỏ qua. Chọn **Cài đặt và dùng** để cài đặt và dùng chủ đề, hoặc **Cài đặt** để cài đặt và giữ chủ đề đang dùng. Chủ đề có cùng tên với một chủ đề đã cài đặt sẽ thay thế chủ đề đó.

Lưu ý: Đồng hồ không có trình chọn tệp. Trên đồng hồ, cài đặt chủ đề từ đường liên kết. **Thư mục SandFly**, **Từ một nguồn** và các bản cập nhật chỉ có trên điện thoại.

#### Chọn và quản lý chủ đề {#sound-themes-manage}

1. Chuyển đến **Âm thanh và kiểu rung** > **Chủ đề âm thanh**.
2. Trong **Chủ đề đã cài đặt**, chọn một chủ đề. Chế độ cài đặt của chủ đề mở ra:
   - **Dùng chủ đề này**: chuyển sang chủ đề này, với chế độ cài đặt âm thanh chế độ điều khiển riêng. Không xuất hiện đối với chủ đề đang dùng.
   - **Âm thanh và rung cho chế độ điều khiển**, **Âm thanh 3D** và **Vẫn đọc loại chế độ điều khiển**: chế độ cài đặt âm thanh chế độ điều khiển của chủ đề. Xem [](#sound-control-sounds).
   - **Âm thanh**: các âm thanh của chủ đề. Xem [](#sound-themes-replace).
   - **Giới thiệu về chủ đề này**: hiển thị tác giả, nội dung mô tả, số lượng âm thanh và kiểu rung, giấy phép và trang web.
   - **Lưu thành tệp chủ đề**: lưu chủ đề thành tệp ZIP mà bạn có thể chia sẻ.
   - **Đặt phiên bản**: đặt phiên bản trong `theme.json` của chủ đề, chẳng hạn như `1.2`.
   - **Tải lên thư mục SandFly**: tải chủ đề lên. Với chủ đề chưa có phiên bản, SandFly yêu cầu nhập phiên bản trước. Chủ đề được nhận dạng theo tên: tài khoản đầu tiên tải lên một tên sẽ sở hữu tên đó, và mỗi lần tải lên cần phiên bản cao hơn. Chủ đề có cùng âm thanh với một chủ đề đã có trong thư mục sẽ bị từ chối, kể cả khi có tên khác.
   - **Xoá**: xoá chủ đề. Không có sẵn đối với chủ đề **SandFly**.

Bạn có thể thay đổi và nghe thử chế độ cài đặt và âm thanh của chủ đề không được dùng; chủ đề đang dùng vẫn được dùng. Trình đơn thao tác của mỗi chủ đề trong danh sách có **Dùng chủ đề này**, **Âm thanh**, **Lưu thành tệp chủ đề** và **Xoá**.

#### Cập nhật chủ đề âm thanh {#sound-themes-updates}

Mỗi ngày một lần, SandFly kiểm tra phiên bản mới hơn của các chủ đề được cài đặt từ Thư mục SandFly hoặc từ một nguồn. Một chủ đề mới hơn khi `version` trong `theme.json` cao hơn. Để kiểm tra ngay, chuyển đến **Chủ đề âm thanh** > **Kiểm tra bản cập nhật**.

Khi **Tự động cập nhật chủ đề âm thanh** bật, SandFly cài đặt phiên bản mới hơn mà không hỏi. Chủ đề đang dùng vẫn được dùng, với chế độ cài đặt của phiên bản mới. Khi tùy chọn này tắt, các phiên bản mới hơn được liệt kê trong **Bản cập nhật**; chọn một phiên bản để mở hộp thoại cài đặt. Các chủ đề được cài đặt từ tệp hoặc đường liên kết không được cập nhật.

#### Thay từng âm thanh {#sound-themes-replace}

Bạn có thể thay bất kỳ âm thanh nào của chủ đề bằng một tệp âm thanh. Để thay âm thanh mà không cần cài đặt chủ đề, dùng chủ đề **SandFly**.

1. Chuyển đến **Âm thanh và kiểu rung** > **Chủ đề âm thanh**.
2. Chọn một chủ đề, sau đó chọn **Âm thanh**.
3. Chọn một âm thanh. Tiêu đề hộp thoại hiển thị âm thanh và tên tệp của âm thanh đó, chẳng hạn như "Nhấp (tick)".
4. Chọn một trong các mục sau:
   - **Chọn một tệp âm thanh**: mở trình chọn tệp. Một âm thanh có thể có kích thước tối đa 5 MB, ở định dạng WAV, OGG, MP3 hoặc FLAC.
   - **Chọn từ thư mục**: liệt kê các tệp âm thanh và thư mục con của một thư mục. Lần đầu tiên, trình chọn thư mục mở ra để chọn thư mục. Xem [](#sound-themes-folder).
   - **Đổi thư mục**: mở trình chọn thư mục để chọn thư mục khác cho **Chọn từ thư mục**. Xuất hiện sau khi đã chọn thư mục.
   - **Nghe thử**: phát âm thanh.
   - **Không có âm thanh**: không phát âm thanh cho sự kiện.
   - **Dùng âm thanh của SandFly**: quay về âm thanh tích hợp.

Phần tóm tắt của mỗi âm thanh hiển thị **Âm thanh của SandFly**, **Âm thanh của chủ đề** hoặc **Không có âm thanh**. **Mở khoá**, vốn không có âm thanh tích hợp, hiển thị **Không có âm thanh** cho đến khi bạn chọn một tệp cho âm thanh này. Các thao tác tương tự có trong trình đơn thao tác của mỗi âm thanh, dưới dạng **Nghe thử**, **Đặt thành không có âm thanh**, **Dùng âm thanh của SandFly** và **Chọn một tệp âm thanh**. **Dùng âm thanh của SandFly cho tất cả** xoá mọi âm thanh của chủ đề và dùng âm thanh tích hợp.

Danh sách âm thanh cũng có các âm thanh không có trong **Âm thanh và rung riêng lẻ**: **Thay đổi âm lượng**, phát cho mỗi bước âm lượng khi **Phản hồi khi đổi âm lượng** được đặt thành âm báo (xem [](#buttons)), và các âm thanh nhập của bàn phím chữ nổi, phát khi **Âm thanh khi nhập** bật trong phần cài đặt bàn phím chữ nổi (xem [](#braille)).

#### Âm thanh cho các sự kiện khác {#sound-themes-event-sounds}

Bên dưới các âm thanh tích hợp, **Âm thanh** liệt kê các sự kiện không có âm thanh tích hợp. Các sự kiện này chỉ phát âm thanh mà bạn chọn hoặc chủ đề cung cấp, nên không có gì thay đổi cho đến khi bạn chọn một âm thanh. Phần tóm tắt của các sự kiện này hiển thị **Không có âm thanh** hoặc **Âm thanh của chủ đề**. **Không có âm thanh** xoá âm thanh. Các sự kiện này không có rung và không có nút chuyển trong **Âm thanh và rung riêng lẻ**.

- **Nhập**: **Đã nhập ký tự**, **Đã nhập chữ hoa**, **Đã nhập dấu cách**, **Đã nhập dòng mới**, **Đã nhập ký tự trong trường mật khẩu** và **Đã xoá ký tự**. Các âm thanh này phát cho mọi bàn phím, bàn phím ảo hoặc bàn phím vật lý, trừ bàn phím chữ nổi, vốn có âm thanh nhập riêng. Từ mà bàn phím thay thế, chẳng hạn như từ sửa lỗi hoặc từ gợi ý, không phát âm thanh nhập. Khi **Đã nhập ký tự trong trường mật khẩu** phát, SandFly không đọc "dấu chấm" cho mỗi ký tự được nhập trong trường mật khẩu.
- **Chỉnh sửa văn bản**: **Đã xoá văn bản**, khi xoá nhiều hơn một ký tự cùng lúc; **Đã cắt văn bản**, **Đã sao chép văn bản** và **Đã dán văn bản**, cho các lệnh **Cắt**, **Sao chép** và **Dán** của SandFly.
- **Di chuyển trong văn bản**: **Di chuyển theo ký tự**, **Di chuyển theo từ**, **Di chuyển theo dòng** và **Di chuyển theo đoạn**. Trong trường văn bản đang được chỉnh sửa, âm thanh phát thay cho **Đã di chuyển điểm chèn**.
- **Mục có tiêu điểm**: **Tiêu đề**, **Văn bản in đậm** và **Văn bản in nghiêng** (văn bản có phần in đậm hoặc in nghiêng), **Mục bị tắt**, **Đã đánh dấu** và **Chưa đánh dấu** (hộp kiểm và nút chọn), **Nút chuyển bật** và **Nút chuyển tắt** (nút chuyển và nút bật/tắt), và **Mục đầu tiên trong danh sách** và **Mục cuối cùng trong danh sách**. Các âm thanh này phát cùng âm thanh tiêu điểm. **Đã đánh dấu**, **Chưa đánh dấu**, **Nút chuyển bật** và **Nút chuyển tắt** cũng phát khi một lần nhấp thay đổi trạng thái, và khi một ô cài đặt nhanh báo trạng thái mới sau lần nhấp. Mục cuối cùng của danh sách chỉ được tính khi ứng dụng cung cấp số mục.
- **Thay đổi trên màn hình**: **Đã mở hộp thoại**; **Đã mở cửa sổ bật lên** và **Đã đóng cửa sổ bật lên**, cho trình đơn bật lên, danh sách thả xuống và các tuỳ chọn của một ứng dụng trên màn hình chính; **Đã mở rộng** và **Đã thu gọn**, khi một lần nhấp mở rộng hoặc thu gọn một mục; **Đã hoàn tất tiến trình**, khi một thanh tiến trình mà SandFly theo dõi đạt 100%. **Đã đóng cửa sổ bật lên** chỉ phát cho cửa sổ bật lên nằm trong cửa sổ riêng. Cửa sổ bật lên của bàn phím ảo không phát âm thanh nào trong hai âm thanh này. Khi **Âm thanh và kiểu rung** > **Âm thanh hộp thoại và cửa sổ bật lên thay cho Thay đổi cửa sổ** bật, thay đổi cửa sổ mà **Đã mở hộp thoại**, **Đã mở cửa sổ bật lên** hoặc **Đã đóng cửa sổ bật lên** phát sẽ không phát âm thanh **Thay đổi cửa sổ**.
- **SandFly**: **Đã bật SandFly** và **Đã tắt SandFly**, **Đã bật lời nói** và **Đã tắt lời nói** (lệnh **Bật hoặc tắt giọng nói**), **Đã bật chạm trực tiếp** và **Đã tắt chạm trực tiếp**, **Đã bật dịch tự động** và **Đã tắt dịch tự động** (chế độ điều khiển chức năng đọc **Dịch tự động**), và **Đã dịch lời nói**, khi tính năng dịch tự động dịch lời nói hoặc thông báo.

#### Chọn âm thanh từ thư mục {#sound-themes-folder}

**Chọn từ thư mục** liệt kê một thư mục trên điện thoại. Chọn một âm thanh, sau đó chọn **Chọn từ thư mục**. Lần đầu tiên, chọn thư mục trong trình chọn thư mục.

Danh sách hiển thị thư mục con trước, sau đó là tệp âm thanh, mỗi nhóm được sắp xếp theo tên. Mỗi thư mục liệt kê tối đa 2.000 mục.

- Tệp có tiêu điểm hỗ trợ tiếp cận sẽ phát. Di chuyển tiêu điểm khỏi tệp sẽ dừng phát.
- Chọn một tệp để dùng tệp đó cho âm thanh.
- Chọn một thư mục con để liệt kê thư mục con đó. **Thư mục mẹ** hoặc Quay lại trở về thư mục bên trên.

Nếu thư mục bị xoá hoặc SandFly không còn đọc được thư mục, trình chọn thư mục mở lại.

#### Tạo chủ đề âm thanh {#sound-themes-create}

1. Chuyển đến **Âm thanh và kiểu rung** > **Chủ đề âm thanh**.
2. Chọn **Tạo chủ đề mới**.
3. Nhập **Tên**. Tên phải khác với tên của các chủ đề đã cài đặt. **Mô tả**, **Tác giả**, **Phiên bản** và **Trang web** là không bắt buộc.
4. Chọn **OK**. Chủ đề mở ra trong danh sách âm thanh của chủ đề.
5. Đặt **Âm thanh và rung cho chế độ điều khiển**, **Âm thanh 3D** và **Vẫn đọc loại chế độ điều khiển**, và chọn một tệp âm thanh cho mỗi âm thanh bạn muốn thay.
6. Chọn **Lưu** để lưu và dùng chủ đề, hoặc **Lưu thành tệp chủ đề** để lưu chủ đề thành tệp ZIP mà không dùng.

Để rời đi mà không lưu, quay lại và chọn **Huỷ**. **Tiếp tục chỉnh sửa** quay lại chủ đề. Nếu bạn không thay đổi **Âm thanh và rung cho chế độ điều khiển**, tùy chọn này được bật khi chủ đề đã lưu có âm thanh chế độ điều khiển.

#### Tệp chủ đề {#sound-themes-files}

Tệp chủ đề là một tệp ZIP chứa tệp `theme.json` và các tệp âm thanh trong cùng một thư mục. Thư mục này cũng có thể nằm bên trong một thư mục của tệp ZIP, như trong tệp ZIP mà GitHub tạo từ một kho lưu trữ, nên một kho lưu trữ GitHub có `theme.json` và các âm thanh ở cấp trên cùng là một chủ đề. Tệp ZIP chứa âm thanh mà không có `theme.json` cũng cài đặt được, với tên của tệp.

- Đặt tên mỗi tệp âm thanh theo âm thanh mà tệp thay thế, kèm phần mở rộng của định dạng, chẳng hạn như `focus.wav` hoặc `tick.ogg`. Hộp thoại của mỗi âm thanh trong **Âm thanh** hiển thị tên tệp của âm thanh đó. Một chủ đề chỉ cần các âm thanh mà chủ đề thay đổi.
- Hỗ trợ tệp WAV, OGG, MP3, FLAC, M4A, AAC và Opus, tối đa 5 MB mỗi tệp và 50 MB cho cả chủ đề. Tệp mà Android không phát được sẽ bị bỏ qua khi cài đặt.
- `theme.json` có thể đặt tên, tác giả, nội dung mô tả, giấy phép và trang web của chủ đề, chế độ cài đặt âm thanh chế độ điều khiển, các âm thanh được đặt thành không có âm thanh và các kiểu rung. Một kiểu rung có thể có tối đa ba dạng, cho ba kiểu rung.
- Các tệp giấy phép và readme, chẳng hạn như `LICENSE.txt` hoặc `README.md`, được giữ cùng chủ đề. Các tệp khác bị bỏ qua.

Để biết định dạng tệp đầy đủ, với mọi tên âm thanh và kiểu rung, xem [Chủ đề âm thanh](https://github.com/aaron-gh/SandFly/blob/master/themes.md).

### Âm thanh và rung cho chế độ điều khiển {#sound-control-sounds}

Khi âm thanh chế độ điều khiển bật, tiêu điểm trên một chế độ điều khiển phát âm thanh và rung cho loại chế độ điều khiển đó thay cho âm thanh và rung tiêu điểm, và SandFly không đọc loại chế độ điều khiển, chẳng hạn như "nút". Có âm thanh cho nút, hộp kiểm (cả nút chuyển và nút bật/tắt), nút chọn, trường chỉnh sửa, danh sách thả xuống, thanh trượt, thanh tiến trình, hình ảnh, đồng hồ, thẻ, mục trình đơn và mục danh sách, và trên trang web, đường liên kết và mục dạng cây.

Để bật âm thanh chế độ điều khiển:

1. Chuyển đến **Âm thanh và kiểu rung** > **Chủ đề âm thanh**.
2. Chọn chủ đề đang dùng, sau đó bật **Âm thanh và rung cho chế độ điều khiển**. Tùy chọn này tắt theo mặc định.

Chế độ cài đặt của mỗi chủ đề:

- **Âm thanh và rung cho chế độ điều khiển**: phát âm thanh và rung cho chế độ điều khiển.
- **Âm thanh 3D**: thời điểm âm thanh chế độ điều khiển phát từ vị trí của chế độ điều khiển. Xem [](#sound-3d-audio).
- **Vẫn đọc loại chế độ điều khiển**: đọc loại chế độ điều khiển sau âm thanh. Bật theo mặc định đối với chủ đề **SandFly**, tắt đối với các chủ đề khác trừ khi chủ đề đặt tùy chọn này.

Một mục không phải là chế độ điều khiển, chẳng hạn như một hàng trong Cài đặt, phát âm thanh của chế độ điều khiển đầu tiên bên trong, chẳng hạn như nút chuyển, và nếu không có thì phát âm thanh của loại mục, chẳng hạn như mục danh sách. Các phím của bàn phím ảo giữ âm thanh tiêu điểm. Rung chế độ điều khiển phát khi **Phản hồi bằng âm thanh** tắt, nên bạn có thể phân biệt các chế độ điều khiển bằng rung. Loại chế độ điều khiển có âm thanh bị tắt trong **Âm thanh và rung riêng lẻ**, hoặc được chủ đề đặt thành không có âm thanh, sẽ phát âm thanh tiêu điểm, và SandFly đọc loại chế độ điều khiển.

Mỗi chủ đề giữ chế độ cài đặt âm thanh chế độ điều khiển riêng. Chuyển chủ đề sẽ chuyển các chế độ cài đặt này.

#### Âm thanh 3D {#sound-3d-audio}

Âm thanh chế độ điều khiển phát từ vị trí của chế độ điều khiển trên màn hình: từ bên trái đối với chế độ điều khiển ở bên trái, và từ cao hơn đối với chế độ điều khiển gần đầu màn hình. Với âm thanh 3D, âm thanh dùng các số đo về cách đầu người tiếp nhận âm thanh từ mỗi hướng. Không có âm thanh 3D, âm thanh chỉ di chuyển giữa trái và phải.

**Âm thanh 3D** có các tùy chọn sau:

- **Khi dùng tai nghe**: tùy chọn mặc định. Âm thanh 3D phát khi âm thanh SandFly được chuyển đến tai nghe có dây hoặc USB, tai nghe Bluetooth hoặc thiết bị trợ thính. Trên Android 13 trở lên, SandFly kiểm tra nơi phát âm thanh, nên loa Bluetooth hoặc ô tô đã kết nối nhưng không phát âm thanh SandFly không được tính. Trên các phiên bản cũ hơn, mọi tai nghe đã kết nối đều được tính.
- **Luôn luôn**: âm thanh 3D cả trên loa điện thoại.
- **Không bao giờ, chỉ trái và phải**: âm thanh chỉ di chuyển giữa trái và phải.
- **Khi dùng tai nghe, nếu không thì ở giữa**: âm thanh 3D khi dùng tai nghe, như **Khi dùng tai nghe**. Trên loa điện thoại và các đầu ra khác, âm thanh phát từ giữa, không di chuyển giữa trái và phải.

### Chế độ cài đặt đầu ra âm thanh {#sound-audio-output}

**Đầu ra âm thanh** trong phần cài đặt SandFly có các chế độ cài đặt sau:

- **Thiết bị đầu ra âm thanh**: nơi phát lời nói và âm thanh. Xem [](#sound-output-device).
- **Đổi đầu ra với các thiết bị này**: các đầu ra chuyển âm thanh SandFly sang đầu ra khác khi được kết nối. Xem [](#sound-speaker-devices).
- **Đầu ra với các thiết bị này**: nơi phát âm thanh SandFly khi một trong các đầu ra đó được kết nối. Xem [](#sound-speaker-devices).
- **Dùng loa ngoài khi đưa điện thoại ra xa tai**: chuyển cuộc gọi giữa loa thoại và loa ngoài. Xem [](#sound-calls).
- **Giữ lời nói trên điện thoại khi truyền**: xem [](#sound-casting).
- **Đặt lại âm thanh hỗ trợ tiếp cận sau cuộc gọi**: xem [](#sound-calls).
- **Kênh âm thanh SandFly**: âm lượng mà lời nói và âm thanh dùng. Xem [](#sound-speech-volume).
- **Giảm âm thanh**: xem [](#sound-ducking).
- **Mức giảm âm thanh**: xem [](#sound-ducking).
- **Giữ thiết bị Bluetooth hoạt động** và **Mức tiếng ồn giữ hoạt động**: xem [](#sound-bluetooth-keep-awake).
- **Âm thanh có độ trễ thấp**: xem [](#sound-low-latency).

### Chọn thiết bị đầu ra âm thanh {#sound-output-device}

**Đầu ra âm thanh** > **Thiết bị đầu ra âm thanh** đặt nơi phát lời nói và âm thanh SandFly:

- **Mặc định của hệ thống**: tùy chọn mặc định. Android chọn đầu ra.
- **Loa điện thoại**: loa điện thoại, kể cả khi tai nghe Bluetooth hoặc có dây đang kết nối.
- Một thiết bị đã kết nối theo tên, chẳng hạn như thiết bị Bluetooth, có dây, USB hoặc thiết bị trợ thính. Danh sách hiển thị các thiết bị đang kết nối.

Thiết bị Bluetooth mà bạn chọn nhận âm thanh qua định tuyến của Android, như với **Mặc định của hệ thống**, nên thiết bị không chuyển sang chế độ cuộc gọi. Nếu Android định tuyến âm thanh đến thiết bị khác trong khi thiết bị Bluetooth đã chọn đang kết nối, âm thanh vẫn ở thiết bị khác đó. Thiết bị có dây, USB và thiết bị trợ thính nhận âm thanh trực tiếp.

Lựa chọn được giữ khi thiết bị kết nối hoặc ngắt kết nối và khi ứng dụng khác bắt đầu phát. Khi thiết bị đã chọn không được kết nối, chế độ cài đặt hiển thị tên thiết bị kèm "(đã ngắt kết nối)", và âm thanh theo định tuyến của Android cho đến khi thiết bị kết nối lại. Trong cuộc gọi điện thoại, và khi ứng dụng khác dùng micrô cho cuộc gọi hoặc trợ lý giọng nói, Android chọn đầu ra.

Chế độ điều khiển chức năng đọc **Thiết bị đầu ra âm thanh** thay đổi chế độ cài đặt này bằng thao tác vuốt lên hoặc xuống. Xem [](#sound-reading-controls).

### Đổi đầu ra với một số thiết bị {#sound-speaker-devices}

**Đầu ra âm thanh** > **Đổi đầu ra với các thiết bị này** liệt kê các đầu ra Bluetooth, có dây và USB đang kết nối và các đầu ra đã kết nối trước đó trong khi SandFly bật. Khi một thiết bị mà bạn đánh dấu đang kết nối, SandFly phát lời nói và âm thanh trên đầu ra được đặt trong **Đầu ra với các thiết bị này**, bất kể **Thiết bị đầu ra âm thanh** được đặt thành gì. Ví dụ: đánh dấu loa Bluetooth để lời nói phát trên điện thoại trong khi nhạc phát trên loa, và không đánh dấu tai nghe nhét tai để lời nói phát qua tai nghe.

Các thiết bị được liệt kê theo tên, nên hai thiết bị cùng tên là một lựa chọn. Cho đến khi có thiết bị được kết nối, chế độ cài đặt hiển thị "Chưa kết nối thiết bị Bluetooth hoặc có dây nào".

**Đầu ra âm thanh** > **Đầu ra với các thiết bị này** đặt nơi phát lời nói và âm thanh khi một thiết bị đã đánh dấu đang kết nối:

- **Loa điện thoại**: tùy chọn mặc định.
- **Tai nghe có dây**: tai nghe có dây hoặc USB, hoặc thiết bị âm thanh USB. Ví dụ: đánh dấu loa Bluetooth và chọn **Tai nghe có dây** để lời nói phát qua tai nghe có dây trong khi nhạc phát trên loa.
- Một thiết bị đã kết nối theo tên. Danh sách hiển thị các thiết bị đang kết nối, trừ các thiết bị đã đánh dấu và thiết bị có dây.

Khi đầu ra đã chọn không được kết nối, lời nói và âm thanh phát trên loa điện thoại. Thiết bị Bluetooth mà bạn chọn nhận âm thanh qua định tuyến của Android, như trong **Thiết bị đầu ra âm thanh**. Chế độ cài đặt này không dùng được cho đến khi có thiết bị được đánh dấu trong **Đổi đầu ra với các thiết bị này**.

### Chọn kênh âm thanh SandFly {#sound-speech-volume}

**Đầu ra âm thanh** > **Kênh âm thanh SandFly** đặt âm lượng phát lời nói và âm thanh SandFly:

- **Âm lượng hỗ trợ tiếp cận**: tùy chọn mặc định.
- **Âm lượng nội dung nghe nhìn**.
- **Âm lượng chuông**: lời nói phát như nhạc chuông. Lời nói vẫn ở trên điện thoại khi nội dung nghe nhìn được truyền đến thiết bị khác, có thể phát trên loa điện thoại khi tai nghe đang kết nối, và im lặng khi chuông im lặng.
- **Âm lượng cuộc gọi, loa thoại**: lời nói phát như cuộc gọi, trên loa thoại khi không có tai nghe kết nối.

Khi **Thiết bị đầu ra âm thanh** gửi âm thanh đến loa điện thoại hoặc đến thiết bị có dây, USB hay thiết bị trợ thính, lời nói dùng âm lượng hỗ trợ tiếp cận.

Khi lời nói không dùng âm lượng hỗ trợ tiếp cận, Android phát âm thanh hỗ trợ tiếp cận của các ứng dụng khác, chẳng hạn như âm báo của tính năng nhập bằng giọng nói, ở âm lượng nội dung nghe nhìn.

Chế độ điều khiển chức năng đọc **Kênh âm thanh SandFly** chuyển giữa các mức âm lượng này, và chế độ điều khiển chức năng đọc **Âm lượng của dịch vụ Hỗ trợ tiếp cận** thay đổi âm lượng hỗ trợ tiếp cận. Xem [](#sound-reading-controls).

Lệnh **Lời nói qua loa thoại**, trong danh mục lệnh **Lời nói**, chuyển **Kênh âm thanh SandFly** sang **Âm lượng cuộc gọi, loa thoại**, và chuyển lại âm lượng đã chọn trước đó, hoặc **Âm lượng hỗ trợ tiếp cận** nếu không xác định được âm lượng đó. SandFly thông báo âm lượng đã chuyển sang. Theo mặc định, lệnh này không có cử chỉ; xem [](#gestures-change). Lệnh chỉ thay đổi nơi phát lời nói và âm thanh SandFly, không thay đổi âm thanh của ứng dụng khác.

### Giảm âm thanh khác khi SandFly đọc {#sound-ducking}

**Đầu ra âm thanh** > **Giảm âm thanh** giảm âm lượng của âm thanh khác, chẳng hạn như nhạc, khi SandFly đọc. Tùy chọn này bật theo mặc định. Chế độ điều khiển chức năng đọc **Giảm âm thanh** và lệnh **Giảm âm thanh**, trong nhóm lệnh **Lời nói**, bật và tắt tùy chọn này.

**Đầu ra âm thanh** > **Mức giảm âm thanh** đặt mức giảm âm lượng của âm thanh khác:

- **Mặc định của hệ thống** (mặc định): Android giảm âm thanh khác theo một mức cố định của Android. Một số ứng dụng tạm dừng thay vì giảm âm lượng.
- **Âm lượng nội dung nghe nhìn 90%** đến **Âm lượng nội dung nghe nhìn 5%**: khi nội dung nghe nhìn đang phát và SandFly đọc, SandFly giảm âm lượng nội dung nghe nhìn xuống tỷ lệ phần trăm đó của âm lượng hiện tại, và đặt lại âm lượng 0,5 giây sau khi lời nói kết thúc. Âm lượng nội dung nghe nhìn luôn còn ít nhất một mức. Nếu bạn hoặc một ứng dụng thay đổi âm lượng nội dung nghe nhìn trong khi âm lượng đang được giảm, âm lượng mới được giữ. Nếu SandFly dừng trong khi âm lượng đang được giảm, SandFly đặt lại âm lượng vào lần khởi động tiếp theo, trừ khi âm lượng đã thay đổi. Khi **Kênh âm thanh SandFly** là **Âm lượng nội dung nghe nhìn**, tính năng giảm âm thanh của Android được dùng thay thế, vì giảm âm lượng nội dung nghe nhìn cũng sẽ giảm lời nói. Xem [](#sound-speech-volume).

Để giữ nguyên âm lượng của âm thanh khác, tắt **Giảm âm thanh**.

Âm thanh khác giữ nguyên âm lượng khi lời nói của SandFly phát trên đầu ra khác, chẳng hạn lời nói trên loa điện thoại trong khi nhạc phát trên loa Bluetooth. Xem [](#sound-output-device) và [](#sound-speaker-devices).

### Âm thanh có độ trễ thấp {#sound-low-latency}

**Đầu ra âm thanh** > **Âm thanh có độ trễ thấp** phát âm thanh và lời nói SandFly qua đường âm thanh nhanh nhất của thiết bị, để chúng bắt đầu sớm hơn. Tùy chọn này bật theo mặc định trên điện thoại và máy tính bảng, và tắt theo mặc định trên đồng hồ. Nếu lời nói hoặc âm thanh bị ngắt quãng hoặc nghe không đúng, hãy tắt tùy chọn này.

- Lời nói dùng đường nhanh trên Android 11 trở lên. Trên các phiên bản cũ hơn, chỉ âm thanh dùng đường nhanh.
- Lời nói phát theo cách thông thường trong cuộc gọi, ngay sau khi cuộc gọi bắt đầu hoặc kết thúc, khi một ứng dụng ghi âm bằng micrô, và với các công cụ chuyển văn bản sang lời nói tự phát âm thanh. Khi có cuộc gọi đến đang đổ chuông, lời nói dùng đường nhanh, nhờ đó lời nói không phát trên loa thoại.
- Tiếp tục lời nói giữa từ sau khi tạm dừng cần **Âm thanh có độ trễ thấp**. Xem [](#speech-pause). Khi tùy chọn này tắt, hiệu ứng giọng nói chỉ hoạt động nếu thiết bị hỗ trợ hiệu ứng đó dưới dạng hiệu ứng âm thanh. Xem [](#voice-effects).

### Giữ thiết bị Bluetooth hoạt động {#sound-bluetooth-keep-awake}

Một số tai nghe và loa Bluetooth tắt âm thanh sau một khoảng thời gian không có âm thanh và cắt mất phần đầu của lời nói tiếp theo trong khi bật lại. **Đầu ra âm thanh** > **Giữ thiết bị Bluetooth hoạt động** phát một bản âm thanh gần như im lặng trong khi lời nói SandFly phát trên thiết bị Bluetooth, để thiết bị giữ âm thanh bật:

- **Tắt**: tùy chọn mặc định.
- **30 giây**, **1 phút**, **5 phút** hoặc **15 phút**: bản âm thanh phát trong khoảng thời gian đó sau lời nói hoặc âm thanh SandFly gần đây nhất. Lời nói hoặc âm thanh tiếp theo bắt đầu lại bản âm thanh.
- **Luôn luôn khi được kết nối**: bản âm thanh phát suốt thời gian âm thanh SandFly được chuyển đến thiết bị Bluetooth đã kết nối.

Bản âm thanh phát dưới dạng âm thanh nội dung nghe nhìn, ở âm lượng nội dung nghe nhìn. Bản âm thanh dừng khi nội dung nghe nhìn chuyển sang đầu ra khác, trong cuộc gọi và khi một ứng dụng ghi âm bằng micrô. Bản âm thanh không giảm âm thanh khác. SandFly không tính bản âm thanh này là nội dung nghe nhìn đang phát: điều kiện **Đang phát nội dung nghe nhìn** của quy tắc, **Khi đang phát nội dung nghe nhìn** cho thông báo và phím âm lượng hoạt động như khi không có bản âm thanh. Android và các ứng dụng khác tính bản âm thanh này là nội dung nghe nhìn đang phát, nên khi màn hình tắt, phím âm lượng thay đổi âm lượng nội dung nghe nhìn trong khi bản âm thanh phát.

**Đầu ra âm thanh** > **Mức tiếng ồn giữ hoạt động** đặt nội dung bản âm thanh phát: **Im lặng**, tùy chọn mặc định, hoặc tiếng ồn nhỏ từ -90 đến -50 dBFS. Một số thiết bị coi âm thanh rất nhỏ là im lặng và vẫn tắt âm thanh; với các thiết bị đó, hãy chọn mức cao hơn. Bắt đầu ở -90 dBFS và chọn mức tiếp theo cho đến khi lời nói bắt đầu đầy đủ. Chế độ cài đặt này hiển thị khi **Giữ thiết bị Bluetooth hoạt động** không phải là **Tắt**.

Trong khi bản âm thanh phát, điện thoại giữ kết nối âm thanh với thiết bị. Tai nghe được kết nối với hai thiết bị cùng lúc vẫn ở với điện thoại và có thể không chuyển sang âm thanh từ thiết bị kia. Kết nối được giữ mở dùng nhiều pin hơn trên điện thoại và thiết bị, nhất là với **Luôn luôn khi được kết nối**.

### Giữ lời nói trên điện thoại khi truyền {#sound-casting}

**Đầu ra âm thanh** > **Giữ lời nói trên điện thoại khi truyền** ngăn tính năng truyền màn hình và phản chiếu màn hình gửi lời nói và âm thanh SandFly đến TV hoặc loa. Khi đó, bản ghi màn hình cũng không có âm thanh SandFly. Tùy chọn này tắt theo mặc định. Cần Android 10 trở lên.

### Cuộc gọi {#sound-calls}

**Đầu ra âm thanh** có hai chế độ cài đặt cho cuộc gọi.

**Dùng loa ngoài khi đưa điện thoại ra xa tai** chuyển cuộc gọi sang loa ngoài khi bạn đưa điện thoại ra xa tai, và chuyển lại loa thoại khi bạn áp điện thoại lên tai. Tùy chọn này tắt theo mặc định và cần Android 12 trở lên. Tùy chọn chỉ hoạt động khi SandFly bật và không bị tạm dừng, và chỉ chuyển cuộc gọi giữa loa thoại và loa ngoài: tai nghe Bluetooth và tai nghe có dây vẫn được dùng. Cuộc gọi bắt đầu khi điện thoại đang ở xa tai sẽ phát qua loa ngoài.

Chế độ cài đặt này cần một quyền mà Android không cấp cho trình đọc màn hình. Cho đến khi quyền được cấp, phần tóm tắt hiển thị lệnh cấp quyền. Để cấp quyền, thực hiện một trong các thao tác sau:

- Khi Shizuku đang chạy, bật chế độ cài đặt. SandFly cấp quyền qua Shizuku. Xem [](#updates).
- Chạy lệnh bằng adb. Để sao chép lệnh, mở trình đơn thao tác trên chế độ cài đặt và chọn **Sao chép lệnh**. Sau đó quay lại **Đầu ra âm thanh**. Khi không có Shizuku, nút chuyển không dùng được cho đến khi quyền được cấp.

SandFly dùng cảm biến tiệm cận để phát hiện điện thoại đang ở gần tai.

**Đặt lại âm thanh hỗ trợ tiếp cận sau cuộc gọi** chuyển âm thanh SandFly khỏi loa thoại khi Android để âm thanh hỗ trợ tiếp cận ở loa thoại sau cuộc gọi, chẳng hạn như cuộc gọi trong ứng dụng nhắn tin. Tùy chọn này tắt theo mặc định, cần Android 13 trở lên và chạy qua Shizuku hoặc root. Khi bật, Shizuku được yêu cầu cho phép SandFly. Khi không có Shizuku, phần tóm tắt hiển thị một lệnh adb đặt lại âm thanh một lần; mở trình đơn thao tác trên chế độ cài đặt và chọn **Sao chép lệnh** để sao chép lệnh đó. Lệnh này không hoạt động trên mọi thiết bị.

### Chế độ điều khiển chức năng đọc cho âm thanh và âm lượng {#sound-reading-controls}

Các chế độ điều khiển chức năng đọc sau thay đổi chế độ cài đặt âm thanh và âm lượng bằng thao tác vuốt lên hoặc xuống. Thêm các chế độ này trong **Chế độ điều khiển chức năng đọc**. Xem [](#commands).

- **Thiết bị đầu ra âm thanh**: chuyển giữa các lựa chọn của **Thiết bị đầu ra âm thanh**.
- **Kênh âm thanh SandFly**: chuyển giữa các lựa chọn của **Kênh âm thanh SandFly**.
- **Giảm âm thanh**: bật hoặc tắt **Giảm âm thanh**.
- **Âm lượng của dịch vụ Hỗ trợ tiếp cận**: tăng hoặc giảm âm lượng hỗ trợ tiếp cận.
- **Âm lượng nội dung nghe nhìn**, **Âm lượng cuộc gọi**, **Âm lượng chuông**, **Âm lượng thông báo** và **Âm lượng chuông báo**: tăng hoặc giảm từng mức âm lượng một bước và đọc mức âm lượng mới. Thay đổi âm lượng chuông hoặc thông báo sang hoặc khỏi chế độ im lặng cần **Quyền truy cập chế độ Không làm phiền**.
- **Chế độ âm thanh**: đặt chuông thành đổ chuông, rung hoặc tắt tiếng. Bật hoặc tắt chế độ tắt tiếng cần **Quyền truy cập chế độ Không làm phiền**.

Lệnh **Bật hoặc tắt Không làm phiền**, trong **Thao tác trên hệ thống**, bật hoặc tắt chế độ Không làm phiền và đọc "Đã bật Không làm phiền" hoặc "Đã tắt Không làm phiền". Theo mặc định, lệnh này không có cử chỉ. Lệnh cần **Quyền truy cập chế độ Không làm phiền**; khi chưa có quyền, SandFly mở chế độ cài đặt cấp quyền đó. Xem [](#commands).

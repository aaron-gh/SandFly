## Hiển thị, chế độ tổng quan và cài đặt nhanh {#display}

**Hiển thị** trong phần cài đặt SandFly đặt chỉ báo lấy tiêu điểm, hiệu ứng động trên màn hình, độ sáng màn hình khi SandFly tắt và hình nền SandFly. Chương này cũng trình bày cách ẩn màn hình, độ sáng màn hình, chế độ tổng quan các ứng dụng gần đây của SandFly (**Tổng quan**), chế độ chia đôi màn hình và bảng cài đặt nhanh của SandFly (**Cài đặt nhanh**).

### Đổi chỉ báo lấy tiêu điểm {#display-focus-indicator}

Chỉ báo lấy tiêu điểm là đường viền SandFly vẽ quanh mục có tiêu điểm hỗ trợ tiếp cận. Các chế độ cài đặt của chỉ báo nằm trong **Hiển thị** > **Chỉ báo lấy tiêu điểm**, trên Android 12 trở lên:

- **Hiện chỉ báo lấy tiêu điểm**: vẽ đường viền. Mặc định bật.
- **Đường viền dày**: vẽ đường viền rộng hơn.
- **Màu**: màu của đường viền: **Mặc định**, **Đỏ**, **Cam**, **Vàng**, **Xanh lục**, **Xanh dương** hoặc **Xám**.

Lệnh **Hiện chỉ báo lấy tiêu điểm**, trong nhóm lệnh **SandFly**, bật hoặc tắt chỉ báo lấy tiêu điểm. Xem [](#commands).

### Tắt hiệu ứng động {#display-animations}

**Hiển thị** > **Tắt hiệu ứng động** tắt hiệu ứng động của cửa sổ trên toàn bộ điện thoại, để SandFly đọc màn hình mới sớm hơn. Mặc định bật. SandFly tắt hiệu ứng động trên Android 13 trở lên, và đặt lại như cũ khi bạn tắt chế độ cài đặt này hoặc tắt SandFly.

### Ẩn màn hình {#display-hide-screen}

Ẩn màn hình chuyển màn hình sang màu đen, kể cả thanh điều hướng, để người ở gần không thấy nội dung trên đó. SandFly và các ứng dụng vẫn hoạt động như bình thường.

Để ẩn màn hình:

1. Mở trình đơn SandFly. Xem [](#commands).
2. Chọn **Ẩn hoặc hiện màn hình**.
3. Trong hộp thoại **Ẩn màn hình?**, chọn **OK**.

SandFly đọc “Đã làm mờ màn hình” và phát âm thanh. Để hiện lại màn hình, chọn lại **Ẩn hoặc hiện màn hình** trong trình đơn SandFly. SandFly đọc “Đang hiện rõ màn hình”.

Bạn cũng có thể ẩn và hiện màn hình bằng:

- Lệnh **Ẩn hoặc hiện màn hình**, trong nhóm lệnh **SandFly**, mà bạn có thể gán cho một cử chỉ hoặc phím tắt. Xem [](#commands).
- Chế độ điều khiển chức năng đọc **Ẩn màn hình**, mặc định tắt. Bật chế độ này trong **Chế độ điều khiển chức năng đọc**, rồi vuốt lên hoặc xuống để ẩn hoặc hiện màn hình.

Để hộp thoại không mở mỗi lần, tắt **Luôn hiển thị cảnh báo này** trong hộp thoại. Khi đó, SandFly chỉ đọc “Đã làm mờ màn hình”, không kèm hướng dẫn hiện màn hình.

Khi màn hình bị ẩn, SandFly đặt màn hình ở độ sáng thấp nhất.

Lưu ý: Màn hình vẫn bị ẩn sau khi SandFly khởi động lại, trừ khi SandFly bị tắt chưa đầy 10 giây sau khi ẩn màn hình: ở lần khởi động tiếp theo, SandFly tắt Ẩn màn hình và đọc “Ẩn màn hình đang tắt. SandFly đã bị tắt ngay sau khi màn hình bị ẩn.” Không thể ẩn màn hình khi điện thoại đang khoá. Trước Android 14, tính năng mô tả hình ảnh không có sẵn khi màn hình bị ẩn.

Để đổi âm thanh khi ẩn và hiện màn hình, xem [](#sound). Để SandFly đọc “Đã làm mờ màn hình” khi màn hình bật, xem [](#verbosity).

### Giữ màn hình luôn bật {#display-keep-screen-on}

Lệnh **Giữ màn hình luôn bật hoặc cho phép thời gian chờ khoá màn hình**, trong nhóm lệnh **SandFly**, ngăn màn hình tắt sau thời gian chờ khoá màn hình của Android, và bật lại thời gian chờ. SandFly đọc “Đã giữ màn hình luôn bật” hoặc “Đã cho phép thời gian chờ khoá màn hình”. Gán lệnh này cho một cử chỉ, phím tắt, lần nhấn phím âm lượng, Quick Tasks hoặc trình đơn SandFly; xem [](#commands).

Khi màn hình được giữ luôn bật, phím nguồn vẫn tắt màn hình. Trên màn hình khoá, màn hình hết thời gian chờ như bình thường; sau khi bạn mở khoá thiết bị, màn hình lại được giữ luôn bật cho đến khi bạn chạy lại lệnh, tạm dừng SandFly hoặc tắt SandFly. Không cần cấp quyền.

### Đổi độ sáng màn hình {#display-brightness}

Chế độ điều khiển chức năng đọc **Độ sáng** đổi độ sáng màn hình của hệ thống, kể cả khi màn hình bị ẩn. Chế độ này mặc định bật trong **Chế độ điều khiển chức năng đọc**.

1. Vuốt lên hoặc xuống để chọn chế độ điều khiển chức năng đọc, cho đến khi SandFly đọc “Độ sáng”. Xem [](#reading).
2. Vuốt lên để làm màn hình sáng hơn, hoặc vuốt xuống để làm màn hình tối hơn.

Mỗi bước đổi độ sáng 10 phần trăm của thanh trượt độ sáng hệ thống, và SandFly đọc mức mới, chẳng hạn như “Độ sáng 40 phần trăm.” SandFly cần quyền **Sửa đổi các tùy chọn cài đặt hệ thống** để đổi độ sáng, và mở màn hình Android để cấp quyền này trong lần đầu tiên. Khi độ sáng thích ứng đang bật, SandFly đọc “Hãy tắt độ sáng thích ứng để thay đổi độ sáng.”

Khi độ sáng dưới 10 phần trăm, SandFly tăng độ sáng khi bạn tắt hoặc tạm dừng SandFly, để có thể nhìn thấy màn hình, và đặt lại độ sáng khi SandFly chạy lại. Mức được tăng lên là mức mà màn hình có trước khi chế độ điều khiển chức năng đọc **Độ sáng** hoặc thanh trượt độ sáng của bảng cài đặt nhanh SandFly giảm độ sáng lần gần nhất, nếu không thì là một nửa thanh trượt độ sáng hệ thống. Nếu bạn thay đổi độ sáng khi SandFly đang tắt, SandFly giữ mức của bạn. Để giữ nguyên độ sáng, tắt **Hiển thị** > **Tăng độ sáng khi SandFly tắt hoặc tạm dừng**. Bật theo mặc định. Không có gì thay đổi khi độ sáng thích ứng đang bật, hoặc khi không có quyền **Sửa đổi các tùy chọn cài đặt hệ thống**.

### Dùng SandFly làm hình nền {#display-wallpaper}

Một số điện thoại, chẳng hạn như điện thoại Vivo, dừng SandFly ở chế độ nền ngay cả khi SandFly được miễn tối ưu hoá pin. Android giữ cho hình nền hiện tại luôn chạy, và khởi động lại hình nền nếu hình nền dừng. SandFly có một hình nền động chạy trong chính SandFly, nên trên các điện thoại này, SandFly tiếp tục chạy khi là hình nền.

1. Chuyển đến **Hiển thị** > **Dùng SandFly làm hình nền**.
2. Trên màn hình hình nền của Android vừa mở, đặt hình nền.

Khi SandFly là hình nền, chế độ cài đặt hiển thị “SandFly đang là hình nền”. Hình nền có màu đen. Để hiển thị một hình ảnh, chuyển đến **Hiển thị** > **Ảnh hình nền** và chọn một hình ảnh. SandFly đọc “Đã đặt ảnh hình nền” hoặc “Không thể dùng hình ảnh này”.

Các chế độ cài đặt này chỉ có trên điện thoại và máy tính bảng.

### Chế độ tổng quan của SandFly {#display-overview}

Chế độ tổng quan của SandFly liệt kê các ứng dụng gần đây trong một cột hoặc lưới mà SandFly đọc theo thứ tự. Chế độ này mở thay cho chế độ tổng quan của hệ thống khi bạn bật **Tổng quan** > **Dùng chế độ tổng quan của SandFly**. Chế độ cài đặt này mặc định tắt.

Khi có Shizuku hoặc quyền root, chế độ tổng quan của SandFly liệt kê các ứng dụng gần đây của hệ thống. Xem [](#updates). Khi không có, chế độ tổng quan liệt kê 20 ứng dụng gần nhất được đưa lên phía trước kể từ khi SandFly khởi động, và mở ứng dụng bạn chọn. Các ứng dụng không có biểu tượng trên màn hình chính không có trong danh sách này, và ứng dụng trong hồ sơ công việc mở trong hồ sơ cá nhân. SandFly giữ danh sách trên thiết bị, chỉ trong bộ nhớ, và xoá danh sách khi bạn tắt SandFly. Khi danh sách có ít hơn hai ứng dụng, chế độ tổng quan của hệ thống mở, và SandFly đọc “Shizuku không chạy” hoặc “Shizuku không cho phép SandFly”. Trên màn hình khoá, chế độ tổng quan của hệ thống mở.

Các chế độ cài đặt khác trong **Tổng quan**:

- **Ứng dụng gần đây nhất ở dưới cùng**: liệt kê ứng dụng gần đây nhất ở cuối, và mở danh sách đã cuộn đến cuối. Mặc định tắt.
- **Cột**: 1 hiển thị danh sách. 2, 3 hoặc 4 hiển thị lưới với số cột đó. Mặc định là 1.

Các chế độ cài đặt này không có trên TV.

#### Dùng chế độ tổng quan {#display-overview-use}

Khi **Dùng chế độ tổng quan của SandFly** đang bật, lệnh **Tổng quan**, trong **Thao tác trên hệ thống**, mở chế độ tổng quan của SandFly thay cho chế độ tổng quan của hệ thống. Chế độ tổng quan của SandFly cũng mở bên trên chế độ tổng quan của hệ thống khi bạn mở chế độ tổng quan của hệ thống bằng cử chỉ điều hướng hoặc nút Ứng dụng gần đây.

Trong chế độ tổng quan:

- Nhấn đúp vào một ứng dụng để chuyển sang ứng dụng đó.
- Mở trình đơn Thao tác trên một ứng dụng để dùng **Đóng**, **Chia đôi màn hình** và **Thông tin ứng dụng**. **Chia đôi màn hình** hiển thị ứng dụng ở chế độ chia đôi màn hình bên cạnh ứng dụng đang mở khi bạn mở chế độ tổng quan. **Thông tin ứng dụng** mở trang Thông tin ứng dụng của Android cho ứng dụng đó.
- Trên bàn phím vật lý, nhấn Delete để đóng ứng dụng có tiêu điểm.
- **Đóng tất cả**, ở dưới cùng bên trái, đóng tất cả ứng dụng gần đây.
- **Tổng quan hệ thống**, ở dưới cùng bên phải, mở chế độ tổng quan của hệ thống.

**Đóng**, **Chia đôi màn hình**, phím Delete và **Đóng tất cả** cần Shizuku hoặc quyền root.

Chạy lại lệnh **Tổng quan** trong khi chế độ tổng quan đang mở để chuyển sang ứng dụng trước đó. Lệnh **Tổng quan hệ thống** mở chế độ tổng quan của hệ thống ngay cả khi **Dùng chế độ tổng quan của SandFly** đang bật.

#### Chuyển đổi giữa các ứng dụng gần đây {#display-switch-apps}

Các lệnh này nằm trong **Thao tác trên hệ thống**, mặc định chưa được gán. Xem [](#commands).

- **Ứng dụng trước đó**: mở ứng dụng dùng trước ứng dụng hiện tại. Chạy lại lệnh để lùi thêm. SandFly đọc tên của từng ứng dụng, và đọc “Không có ứng dụng trước đó” ở cuối danh sách.
- **Ứng dụng tiếp theo**: tiến lên lại, sau **Ứng dụng trước đó**. SandFly đọc “Không có ứng dụng tiếp theo” ở ứng dụng gần đây nhất.
- **Chuyển đến ứng dụng dùng gần nhất**: chuyển sang ứng dụng dùng trước ứng dụng hiện tại. Chạy lại lệnh để chuyển trở lại.

Thứ tự các ứng dụng được giữ nguyên cho đến khi bạn chuyển đến màn hình chính hoặc mở một ứng dụng theo cách khác. Khi đó, ứng dụng ở phía trước trở thành ứng dụng gần đây nhất.

Khi không có Shizuku hoặc quyền root, các lệnh dùng danh sách ứng dụng mô tả trong [](#display-overview). Khi danh sách đó không có ứng dụng trước đó, chẳng hạn như sau khi SandFly khởi động, **Ứng dụng trước đó** và **Chuyển đến ứng dụng dùng gần nhất** mở chế độ tổng quan của hệ thống và chuyển sang ứng dụng trước đó tại đó.

**Ứng dụng trước đó** có tên **Ứng dụng cũ hơn** trong một số phiên bản, và **Ứng dụng tiếp theo** có tên **Ứng dụng mới hơn**. Cử chỉ, phím tắt và lệnh thoại dùng các tên này vẫn hoạt động.

Khi **Dùng chế độ tổng quan của SandFly** đang bật và Shizuku đang chạy, Alt+Tab trên bàn phím vật lý chuyển đổi ứng dụng mà không mở cửa sổ:

1. Giữ Alt và nhấn Tab. SandFly đọc tên của ứng dụng trước ứng dụng hiện tại.
2. Nhấn lại Tab để chuyển đến các ứng dụng cũ hơn, hoặc Shift+Tab để quay lại.
3. Nhả Alt để chuyển sang ứng dụng SandFly vừa đọc. Để ở lại ứng dụng hiện tại, nhấn Escape trước khi nhả Alt.

Không dùng được Alt+Tab khi Alt là phím SandFly. Xem [](#keyboards).

Các màn hình SandFly, chẳng hạn như phần cài đặt SandFly, rời khỏi danh sách ứng dụng gần đây khi bạn chuyển đến màn hình chính sau khi dùng một ứng dụng khác. Trên nhiều điện thoại, **Đóng tất cả** trong danh sách ứng dụng gần đây của hệ thống kết thúc mọi ứng dụng mà nút này đóng, việc này sẽ kết thúc SandFly cho đến khi Android khởi động lại SandFly. Màn hình SandFly là ứng dụng dùng gần nhất vẫn được giữ, cũng như các cửa sổ do tập lệnh mở và các màn hình chỉnh sửa văn bản, chẳng hạn như câu trả lời cho một thông báo. Không áp dụng trên đồng hồ và TV.

#### Chia đôi màn hình {#display-split-screen}

Để mở hai ứng dụng ở chế độ chia đôi màn hình, dùng **Chia đôi màn hình** trong trình đơn Thao tác của một ứng dụng trong chế độ tổng quan của SandFly. Xem [](#display-overview-use).

Khi đang chia đôi màn hình, trình đơn SandFly có mục **Chia đôi màn hình**, gồm **Chuyển đến thanh chia** và các thao tác của thanh chia, chẳng hạn như kích thước và hoán đổi ứng dụng. Lệnh **Chia đôi màn hình**, trong **Thao tác trên hệ thống**, mở cùng trình đơn đó, và đọc “Không ở chế độ chia đôi màn hình” khi không chia đôi màn hình. Ở chế độ chia đôi màn hình, phím Quay lại và các phím bạn nhập được gửi đến ứng dụng mà bạn di chuyển tiêu điểm gần đây nhất.

### Bảng cài đặt nhanh của SandFly {#display-quick-settings}

Bảng cài đặt nhanh của SandFly là một lưới các nút chuyển, thanh trượt và nút mà bạn chọn và sắp xếp. Bảng này mở thay cho phần cài đặt nhanh của hệ thống khi bạn bật **Cài đặt nhanh** > **Dùng cài đặt nhanh của SandFly**. Chế độ cài đặt này mặc định tắt.

#### Dùng bảng cài đặt nhanh {#display-quick-settings-use}

Lệnh **Cài đặt nhanh**, trong **Thao tác trên hệ thống**, mở bảng. Nút **Cài đặt nhanh** trong danh sách thông báo của SandFly cũng mở bảng. Xem [](#notifications). Trên màn hình khoá, phần cài đặt nhanh của hệ thống mở thay thế.

Trong bảng:

- SandFly đọc hàng và cột của từng mục, tên và trạng thái của mục, chẳng hạn như mạng Wi-Fi đang kết nối.
- Nhấn đúp vào một nút chuyển để bật hoặc tắt. Nhấn đúp vào một mục có vài giá trị, chẳng hạn như **Chế độ âm thanh** hoặc **Thời gian chờ khoá màn hình**, để chuyển sang giá trị tiếp theo.
- Vuốt lên hoặc xuống trên một thanh trượt, chẳng hạn như **Độ sáng** hoặc **Âm lượng nội dung nghe nhìn**, để di chuyển thanh trượt một bước.
- Nhấn đúp và giữ một mục, hoặc dùng thao tác **Mở phần cài đặt** của mục, để mở phần cài đặt Android cho mục đó.
- **Chỉnh sửa** mở màn hình chọn các mục. Xem [](#display-quick-settings-edit).
- **Cài đặt nhanh của hệ thống** mở phần cài đặt nhanh của hệ thống.

Lệnh **Cài đặt nhanh của hệ thống** mở phần cài đặt nhanh của hệ thống ngay cả khi **Dùng cài đặt nhanh của SandFly** đang bật.

Android chỉ cho phép hệ thống và shell thay đổi một số chế độ cài đặt. Khi Shizuku đang chạy, SandFly tự bật và tắt Wi-Fi, Bluetooth, dữ liệu di động, điểm phát sóng, chế độ trên máy bay, vị trí, NFC, trình tiết kiệm pin, giao diện tối, trình tiết kiệm dữ liệu, cũng như quyền truy cập micrô và máy ảnh, và tự cấp các quyền cần thiết cho các chế độ điều khiển khác. Khi không có Shizuku, các nút chuyển này mở phần cài đặt Android tương ứng. Xem [](#updates).

SandFly kích hoạt ô của ứng dụng và ô hệ thống trong phần cài đặt nhanh của hệ thống: SandFly mở phần cài đặt nhanh, kích hoạt ô, đóng lại mà không đọc, rồi đọc trạng thái mới của ô. Khi không có Shizuku, một ô chỉ hoạt động nếu ô đó có trong phần cài đặt nhanh của hệ thống, và SandFly đọc “<tên> không có trong cài đặt nhanh của hệ thống” khi không tìm thấy ô. Khi Shizuku đang chạy, trước tiên SandFly thêm ô của ứng dụng vào phần cài đặt nhanh của hệ thống nếu ô đó chưa có, và kích hoạt ô qua Shizuku nếu không tìm thấy ô ở đó.

#### Chọn nội dung bảng hiển thị {#display-quick-settings-edit}

Chuyển đến **Cài đặt nhanh** > **Bảng cài đặt nhanh**, hoặc chọn **Chỉnh sửa** trong bảng. Màn hình liệt kê các mục trong bảng, mỗi mục kèm hàng và cột.

- **Thêm chế độ điều khiển**: liệt kê các chế độ điều khiển của SandFly chưa có trong bảng: Wi-Fi, Bluetooth, dữ liệu di động, điểm phát sóng, chế độ trên máy bay, trình tiết kiệm dữ liệu, Không làm phiền, chế độ âm thanh, đèn pin, độ sáng đèn pin, vị trí, tự động xoay, trình tiết kiệm pin, giao diện tối, Ánh sáng ban đêm, Siêu tối, đảo màu, chỉnh màu, NFC, quyền truy cập micrô, quyền truy cập máy ảnh, độ sáng, độ sáng thích ứng, thời gian chờ khoá màn hình, cỡ chữ, kích thước hiển thị, nội dung nghe nhìn, đầu ra nội dung nghe nhìn, âm lượng nội dung nghe nhìn, cuộc gọi, chuông, thông báo, chuông báo, hỗ trợ tiếp cận và hệ thống, chuông báo tiếp theo, pin, Cài đặt và trình đơn nguồn. Các chế độ điều khiển mà điện thoại không có sẽ không xuất hiện.
- **Thêm ô của ứng dụng**: liệt kê các ô cài đặt nhanh mà ứng dụng đã cài đặt cung cấp.
- **Thêm ô hệ thống**: liệt kê các ô trong phần cài đặt nhanh của hệ thống. Ô hệ thống mà SandFly có chế độ điều khiển tương ứng, chẳng hạn như Điểm phát sóng, được thêm dưới dạng chế độ điều khiển đó. Khi Shizuku đang chạy, SandFly tự cấp quyền DUMP và quyền truy cập dữ liệu sử dụng rồi đọc danh sách từ hệ thống; nếu không, SandFly tìm trong phần cài đặt nhanh của hệ thống, mất vài giây.
- **Số cột**: số cột trong lưới, từ 1 đến 4. Mặc định là 2.

Để di chuyển hoặc xoá một mục, nhấn đúp vào mục đó, hoặc dùng các thao tác của mục:

- **Di chuyển**: liệt kê các ô của lưới. Mục được đặt vào ô bạn chọn, và các mục ở giữa dịch đi một ô để nhường chỗ. SandFly đọc số mục đã di chuyển.
- **Xoá**: xoá mục khỏi bảng.

Theo mặc định, bảng có Wi-Fi, Bluetooth, dữ liệu di động, chế độ trên máy bay, Không làm phiền, chế độ âm thanh, đèn pin, vị trí, tự động xoay, trình tiết kiệm pin, độ sáng, âm lượng nội dung nghe nhìn, âm lượng chuông, âm lượng hỗ trợ tiếp cận, nội dung nghe nhìn và pin.

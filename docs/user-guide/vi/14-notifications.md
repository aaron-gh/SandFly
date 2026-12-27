## Thông báo {#notifications}

SandFly đọc thông báo mới khi thông báo đến, và có thể đọc các thông báo trong ngăn thông báo khi bạn yêu cầu hoặc vào một giờ đã đặt. **Thông báo** trong phần cài đặt SandFly đặt những thông báo nào được đọc, nội dung đọc, giọng đọc và thời điểm đọc. Mục này cũng bật danh sách thông báo của SandFly, có thể dùng thay cho ngăn thông báo.

Cuộc gọi đến luôn được đọc, bất kể chế độ cài đặt thông báo. **Độ chi tiết** > **Thông báo người gọi** đặt việc đọc người gọi một lần, hai đến năm lần, lặp lại trong khi cuộc gọi đổ chuông, hoặc không đọc. Xem [](#verbosity-announcements).

### Quyền truy cập thông báo {#notifications-access}

Một số tính năng cần quyền truy cập thông báo cho SandFly. Bạn cấp quyền này trong phần cài đặt Android:

- Đọc các thông báo mà Android không gửi tới trình đọc màn hình. Xem [](#notifications-not-announced).
- Đọc đầy đủ thông báo riêng tư khi điện thoại bị khoá.
- **Đọc thông báo được chế độ Không làm phiền cho phép**. Khi không có quyền truy cập thông báo, SandFly không đọc thông báo nào trong khi chế độ Không làm phiền đang bật với lựa chọn này.
- Dừng đọc một thông báo khi thông báo bị loại bỏ hoặc bị xoá.
- Tổng hợp các thông báo trong ngăn thông báo.
- Danh sách thông báo của SandFly.
- Kết thúc cuộc gọi đang diễn ra của một ứng dụng, chẳng hạn như WhatsApp, bằng **Kết thúc cuộc gọi** hoặc **Thao tác phụ**. Xem [](#commands-calls).
- Đọc lặp lại người gọi trong cuộc gọi của một ứng dụng bằng **Độ chi tiết** > **Thông báo người gọi**, và đọc người gọi của cuộc gọi điện thoại khi điện thoại bị khoá nếu ứng dụng điện thoại ẩn người gọi với trình đọc màn hình. Xem [](#verbosity-announcements).
- **Đọc thông báo trên màn hình khoá khi màn hình bật**. Xem [](#notifications-summary).
- **Số lượng thông báo**, được đọc khi màn hình bật. Xem [](#verbosity-screen-on-off).
- **Tua lại** và **Tua đi** trong hầu hết ứng dụng. Khi không có quyền truy cập thông báo, các lệnh này gửi phím nội dung nghe nhìn tua lại hoặc tua đi, nhưng ít ứng dụng nhận phím này.

Để cấp quyền truy cập thông báo, chọn **Bật quyền truy cập thông báo** trên màn hình **Thời điểm đọc**, **Dừng đọc** hoặc **Tổng hợp và thời gian**, rồi bật SandFly trong danh sách. Mục này chỉ hiện khi SandFly chưa có quyền truy cập thông báo. SandFly chỉ kết nối với thông báo trong khi SandFly đang bật.

### Bật hoặc tắt đọc thông báo {#notifications-speech-on-off}

**Thông báo** > **Đọc thông báo** bật hoặc tắt việc đọc thông báo mới. Chế độ này bật theo mặc định. Khi chế độ này tắt, cuộc gọi đến vẫn được đọc theo **Độ chi tiết** > **Thông báo người gọi**.

Bạn cũng có thể bật hoặc tắt đọc thông báo bằng:

- Ô cài đặt nhanh **Đọc thông báo**.
- Lệnh **Bật hoặc tắt đọc thông báo**. Bạn có thể gán lệnh này cho một cử chỉ hoặc phím tắt. SandFly đọc “Đã bật đọc thông báo” hoặc “Đã tắt đọc thông báo”.
- Một ứng dụng tự động hoá. Xem [](#notifications-automation).

### Lệnh cho thông báo {#notifications-commands}

Danh mục **Thông báo** trong **Lệnh** có:

- **Đọc thông báo**: đọc các thông báo trong ngăn thông báo theo **Tổng hợp và thời gian**. Xem [](#notifications-summary).
- **Đọc lại thông báo gần nhất**: đọc lại thông báo gần nhất mà SandFly đã đọc. Khi không có thông báo nào, SandFly đọc “Chưa đọc thông báo nào”.
- **Dừng đọc thông báo**: dừng thông báo đang đọc và các thông báo đang chờ đọc.
- **Bật hoặc tắt đọc thông báo**
- **Bật hoặc tắt thông báo giờ**: đặt **Đọc giờ sau mỗi** thành **Tắt**, hoặc trở lại khoảng thời gian trước đó, hoặc thành 1 giờ nếu chưa đặt khoảng thời gian nào. SandFly đọc “Đã bật thông báo giờ” hoặc “Đã tắt thông báo giờ”.

Bạn có thể gán các lệnh này cho cử chỉ, phím tắt và các phương thức nhập khác. Xem [](#commands).

Khi bạn dùng một cử chỉ, phím tắt hoặc phím trong lúc một thông báo đang được đọc, SandFly dừng thông báo đó và đọc chức năng của cử chỉ hoặc phím.

### Thay đổi nội dung được đọc {#notifications-reading}

**Thông báo** > **Đọc thông báo** đặt nội dung SandFly đọc cho một thông báo và cách đọc. Trong **Nội dung được đọc**:

- **Định dạng lời đọc**: văn bản SandFly đọc cho mỗi thông báo, gồm các phần giữ chỗ: `{app}`, `{title}`, `{text}`, `{content}` (toàn bộ văn bản), `{bigtext}`, `{subtext}`, `{ticker}`, `{category}` và `{time}`. Mặc định là `{category}, {title}, {text}`.
- **Nội dung đọc cho thông báo riêng tư**: nội dung SandFly đọc thay cho nội dung của thông báo riêng tư, với các phần giữ chỗ `{app}`, `{category}` và `{time}`. Mặc định là `{app}`.

Trong **Văn bản**:

- **Bỏ qua biểu tượng cảm xúc**: không đọc biểu tượng cảm xúc trong thông báo. Tắt theo mặc định.
- **Đọc chữ in hoa thành từ**: đọc các từ viết hoa thành từ. Một số công cụ chuyển văn bản thành lời nói đánh vần từng chữ cái của các từ này. Tắt theo mặc định.
- **Đọc từng chữ số của số dài**: đọc các số như mã và số điện thoại theo từng chữ số. Tắt theo mặc định. **Số dài có ít nhất** đặt số chữ số tối thiểu để một số được đọc theo cách này, từ 3 đến 10; mặc định là 5.
- **Đường liên kết**: **Đọc toàn bộ đường liên kết** (mặc định), **Chỉ đọc tên trang web**, **Đọc văn bản bên dưới** hoặc **Bỏ qua**. **Nội dung đọc thay cho đường liên kết** là văn bản dùng cho **Đọc văn bản bên dưới**.
- **Bỏ qua thông báo không có văn bản**: không đọc thông báo không có văn bản. Tắt theo mặc định.

Trong **Độ dài**, mỗi chế độ đều **Tắt** theo mặc định:

- **Số từ tối đa**: đọc tối đa 5, 10, 15, 20, 30, 50 hoặc 100 từ.
- **Số câu tối đa**: đọc tối đa 1, 2, 3 hoặc 5 câu.
- **Số ký tự tối đa**: đọc tối đa 50, 100, 200, 300, 500 hoặc 1000 ký tự.
- **Dừng đọc sau**: dừng đọc một thông báo sau 5 đến 60 giây.

Trong **Thời gian**:

- **Thời gian chờ trước khi đọc**: chờ tối đa 10 giây trước khi đọc một thông báo. **Tắt** theo mặc định.
- **Khi đang đọc thông báo khác**: cách xử lý khi một thông báo đến trong lúc đang đọc thông báo khác: **Đọc sau thông báo đang đọc** (mặc định), **Ngắt thông báo đang đọc** hoặc **Không đọc thông báo mới**.
- **Đọc lại đến khi màn hình bật**: cứ sau 1 đến 30 phút, đọc lại các thông báo đã đến trong khi màn hình tắt, cho đến khi màn hình bật. **Tắt** theo mặc định.

Về các chế độ cài đặt giọng nói trên màn hình này, xem [](#notifications-voice).

### Giọng đọc thông báo {#notifications-voice}

Trong **Thông báo** > **Đọc thông báo** > **Giọng nói**:

- **Giọng nói**: đọc thông báo bằng một trong các hồ sơ giọng nói của bạn, với mọi chế độ cài đặt của hồ sơ đó, chẳng hạn như công cụ chuyển văn bản thành lời nói khác, tốc độ và cao độ. Mặc định là **Giọng nói của SandFly**.
- **Hồ sơ giọng nói**: mở các hồ sơ giọng nói, nơi bạn tạo và thay đổi hồ sơ. Xem [](#speech-voice-profiles).
- **Đọc chồng lên lời nói của SandFly bằng giọng khác**: xem bên dưới. Tắt theo mặc định.
- **Kênh âm thanh thông báo**: âm lượng dùng để đọc thông báo: **Giống kênh âm thanh SandFly** (mặc định), **Âm lượng hỗ trợ tiếp cận**, **Âm lượng nội dung nghe nhìn**, **Âm lượng thông báo**, **Âm lượng chuông**, **Âm lượng chuông báo** hoặc **Âm lượng cuộc gọi, loa thoại**. **Giống kênh âm thanh SandFly** theo **Đầu ra âm thanh** > **Kênh âm thanh SandFly**. Xem [](#sound-speech-volume). Với âm lượng khác, thông báo đọc bằng giọng nói của SandFly được đọc trên một kết nối riêng tới công cụ chuyển văn bản thành lời nói, sau lời nói hiện tại, kể cả khi **Đọc chồng lên lời nói của SandFly bằng giọng khác** đang bật. Bản tổng hợp, giờ và mức pin đọc bằng giọng đọc thông báo được đọc trên cùng kết nối đó, trong một hàng đợi. Việc đọc thông báo không được tính là âm thanh của ứng dụng khác: việc này không dừng hoặc tắt tiếng lời nói của SandFly, **Khi đang phát nội dung nghe nhìn** không áp dụng, và ở âm lượng cuộc gọi, các phím âm lượng không hoạt động như trong cuộc gọi. Âm thanh phát trên thiết bị mà Android dùng cho âm lượng đó, không phải thiết bị đã chọn trong **Đầu ra âm thanh**, và âm thanh khác không bị giảm âm lượng trong khi phát. Âm lượng thông báo, chuông và chuông báo tuân theo chế độ im lặng và chế độ Không làm phiền như Android áp dụng cho âm lượng đó. Âm thanh trước thông báo phát ở âm lượng của âm thanh SandFly.
- **Phát hiện ngôn ngữ**: đọc mỗi thông báo bằng ngôn ngữ của thông báo đó. Chế độ này cần **Lời nói** > **Tự động chuyển ngôn ngữ**. Xem [](#speech-languages). Tắt theo mặc định.
- **Âm thanh trước thông báo**: phát một âm thanh trước mỗi thông báo. Tắt theo mặc định.

Ứng dụng và quy tắc có thể có giọng nói riêng. Xem [](#notifications-apps) và [](#notifications-rules).

Cách đọc thông báo bằng các giọng nói khác nhau:

- Thông báo dùng hồ sơ giọng nói mà SandFly đang dùng được đọc sau lời nói hiện tại, trong cùng hàng đợi lời nói.
- Thông báo dùng giọng nói khác cũng được đọc sau lời nói hiện tại, để hai giọng nói không đọc cùng lúc. Thông báo chờ tối đa 45 giây. Khi **Đọc chồng lên lời nói của SandFly bằng giọng khác** đang bật, thông báo được đọc ngay, chồng lên lời nói hiện tại.
- **Đọc chồng lên lời nói của SandFly bằng giọng khác** không áp dụng khi **Chỉ đọc tiêu điểm do người dùng di chuyển** áp dụng cho ứng dụng ở phía trước, hoặc khi trợ lý hay cuộc gọi đang phát âm thanh. Xem [](#verbosity-own-speech).
- Khi **Im lặng khi ghi âm** trong **Lời nói** đang áp dụng, không thông báo nào được đọc. Xem [](#speech).
- Khi các thông báo dùng giọng nói khác nhau đến cùng lúc, mỗi thông báo chờ thông báo trước đó.

Nếu công cụ của một hồ sơ giọng nói gặp lỗi, SandFly đọc thông báo bằng giọng nói của SandFly.

### Ứng dụng {#notifications-apps}

**Thông báo** > **Ứng dụng** đặt cách đọc thông báo của từng ứng dụng.

- **Ứng dụng khác**: cách SandFly đọc thông báo của các ứng dụng không có chế độ cài đặt riêng: **Đọc** (mặc định), **Chỉ đọc tên ứng dụng** hoặc **Không đọc**.
- **Ứng dụng**: các ứng dụng trong trình chạy ứng dụng, các ứng dụng có chế độ cài đặt riêng và các ứng dụng trong nhật ký, theo tên. Mỗi ứng dụng hiện chế độ cài đặt của ứng dụng đó.

Cho một ứng dụng:

- **Thông báo**: **Giống các ứng dụng khác** (mặc định), **Đọc**, **Chỉ đọc tên ứng dụng**, **Đọc trước** hoặc **Không đọc**. **Chỉ đọc tên ứng dụng** không bao giờ đọc nội dung thông báo. Thông báo **Đọc trước** ngắt thông báo đang được đọc.
- **Tên được đọc**: tên SandFly đọc cho ứng dụng.
- **Khoảng cách giữa các thông báo của một ứng dụng**: khoảng thời gian ngắn nhất giữa hai thông báo được đọc của ứng dụng. **Giống các ứng dụng khác** dùng chế độ cài đặt trong **Thông báo lặp lại**.
- **Định dạng lời đọc**: định dạng lời đọc cho ứng dụng. Xem [](#notifications-reading).
- **Giọng nói**: **Giống các ứng dụng khác**, **Giọng nói của SandFly** hoặc một hồ sơ giọng nói, chẳng hạn như hồ sơ dùng công cụ chuyển văn bản thành lời nói khác.
- **Đặt lại**: xoá chế độ cài đặt của ứng dụng. Chỉ hiện cho ứng dụng có chế độ cài đặt riêng.

### Từ và nội dung thay thế {#notifications-words}

**Thông báo** > **Từ và nội dung thay thế** có bốn danh sách. Mỗi mục có thể là một biểu thức chính quy.

- **Chỉ đọc thông báo có**: khi danh sách có từ, chỉ những thông báo chứa một trong các từ đó được đọc.
- **Không đọc thông báo có**: không đọc thông báo chứa một trong các từ này.
- **Chỉ đọc tên ứng dụng đối với**: với thông báo chứa một trong các từ này, chỉ đọc tên ứng dụng.
- **Đọc khác đi**: văn bản mà SandFly đọc theo cách khác, chẳng hạn như đọc “lol” thành “cười lớn”. Mỗi nội dung thay thế có **Văn bản**, **Đọc là**, **Chỉ khớp toàn bộ từ** (bật theo mặc định) và **Biểu thức chính quy**.

Để thêm một từ, chọn **Thêm từ** bên dưới danh sách, nhập văn bản, rồi chọn **OK**. Để thêm một nội dung thay thế, chọn **Thêm nội dung thay thế**. Chọn một mục để **Chỉnh sửa** hoặc **Xoá** mục đó.

### Loại thông báo {#notifications-kinds}

**Thông báo** > **Loại thông báo** bỏ qua một số loại thông báo:

- **Bỏ qua trình phát nội dung nghe nhìn**: bật theo mặc định.
- **Bỏ qua thông báo liên tục**: chẳng hạn như chỉ đường và hẹn giờ.
- **Bỏ qua thông báo ứng dụng đang chạy**: chẳng hạn như VPN hoặc trình ghi âm.
- **Bỏ qua thông báo tiến trình**
- **Bỏ qua thông báo tổng hợp nhóm**: chẳng hạn như “3 tin nhắn mới”.
- **Bỏ qua thông báo có mức ưu tiên thấp**
- **Bỏ qua thông báo hệ thống**

Tất cả, trừ **Bỏ qua trình phát nội dung nghe nhìn**, đều tắt theo mặc định.

### Thời điểm đọc {#notifications-when}

**Thông báo** > **Thời điểm đọc** đặt các điều kiện để đọc thông báo:

- **Khi màn hình bật**: bật theo mặc định.
- **Khi màn hình tắt**: tắt theo mặc định.
- **Khi điện thoại bị khoá**: bật theo mặc định.
- **Tai nghe**: **Đọc cả khi có và không có tai nghe** (mặc định), **Chỉ khi dùng tai nghe** hoặc **Chỉ khi không dùng tai nghe**.
- **Khi đang phát nội dung nghe nhìn**: **Đọc** (mặc định), **Tạm dừng nội dung nghe nhìn khi đọc** hoặc **Không đọc**.
- **Không làm phiền**: **Không đọc thông báo nào**, **Đọc thông báo được chế độ Không làm phiền cho phép** (mặc định) hoặc **Đọc tất cả**. **Đọc thông báo được chế độ Không làm phiền cho phép** cần quyền truy cập thông báo.
- **Khi đang chạm vào màn hình**: **Đọc ngay**, **Đọc khi ngừng chạm** (mặc định) hoặc **Không đọc**. Với **Đọc khi ngừng chạm**, các thông báo đến trong khi bạn chạm vào màn hình được đọc nửa giây sau khi bạn ngừng chạm, và chậm nhất 10 giây sau khi thông báo đầu tiên trong số đó đến.
- **Trong cuộc gọi**: đọc thông báo trong cuộc gọi. Tắt theo mặc định.
- **Không đọc ở chế độ im lặng**: tắt theo mặc định.
- **Không đọc ở chế độ rung**: tắt theo mặc định.
- **Không đọc ở chế độ ô tô**: chẳng hạn như khi dùng Android Auto, ứng dụng này tự đọc thông báo. Tắt theo mặc định.
- **Giờ yên lặng**: không đọc thông báo nào trong khoảng từ **Bắt đầu** đến **Kết thúc**. Tắt theo mặc định; giờ mặc định là 22:00 và 07:00.

### Quy tắc {#notifications-rules}

**Thông báo** > **Quy tắc** thay đổi cách đọc thông báo trong một số điều kiện. Một quy tắc có điều kiện và hành động: khi các điều kiện được đáp ứng, các hành động áp dụng cho thông báo. Quy tắc không có điều kiện áp dụng cho mọi thông báo. Giọng nói của quy tắc thay thế giọng nói của ứng dụng.

Để thêm một quy tắc:

1. Chọn **Thêm quy tắc**, nhập tên, rồi chọn **OK**. Hoặc chọn **Thêm quy tắc từ mẫu** rồi chọn một mẫu.
2. Trong **Khi**, chọn **Thêm điều kiện** rồi chọn một điều kiện.
3. Trong **Thì**, chọn **Thêm hành động** rồi chọn một hành động.

Một quy tắc có:

- **Tên**
- **Đã bật**
- **Điều kiện**: **Phải đáp ứng tất cả** hoặc **Phải đáp ứng ít nhất một điều kiện**.
- **Khi**: các điều kiện. Chọn một điều kiện để **Chỉnh sửa**, để **Đảo ngược** (điều kiện được đáp ứng khi điều kiện gốc không được đáp ứng, chẳng hạn như “Màn hình tắt” thay cho “Màn hình bật”), hoặc để **Xoá** điều kiện đó.
- **Thì**: các hành động. Chọn một hành động để xoá hành động đó.
- **Xoá quy tắc**

Các điều kiện là **Thiết bị Bluetooth** (một thiết bị bạn chọn hoặc **Thiết bị bất kỳ**), **Tai nghe có dây**, **Mạng Wi-Fi** (theo tên), **Thời gian trong ngày** (với **Từ**, **Đến** và **Ngày**), **Màn hình bật**, **Điện thoại bị khoá**, **Thông báo từ ứng dụng**, **Ứng dụng ở phía trước**, **Thông báo chứa** (một văn bản hoặc biểu thức chính quy), **Mức pin dưới** (một tỷ lệ phần trăm), **Đang sạc**, **Hướng ngang**, **Chế độ im lặng hoặc rung** và **Đang phát nội dung nghe nhìn**. **Thiết bị Bluetooth** cần quyền Thiết bị lân cận trên Android 12 trở lên, còn **Mạng Wi-Fi** cần quyền truy cập vị trí; SandFly yêu cầu các quyền này khi bạn thêm điều kiện.

Các hành động là: không đọc, chỉ đọc tên ứng dụng, đọc đầy đủ kể cả khi thông báo là riêng tư, dùng một định dạng lời đọc, đọc tối đa một số từ, đọc không giới hạn độ dài, giữ biểu tượng cảm xúc, đọc số liền nhau, đọc trước, đọc cả trong giờ yên lặng và những lúc khác không đọc thông báo, và đọc bằng một hồ sơ giọng nói.

Các mẫu là **Chỉ khi dùng tai nghe**, **Im lặng vào ban đêm** (22:00 đến 07:00), **Chỉ khi màn hình tắt**, **Chỉ đọc tên ứng dụng khi bị khoá** và **Đọc ngắn gọn khi không sạc** (tối đa 15 từ).

### Thông báo lặp lại {#notifications-repeats}

**Thông báo** > **Thông báo lặp lại** xử lý thông báo đến lại nhiều lần và ứng dụng đăng nhiều thông báo:

- **Thời gian bỏ qua thông báo giống nhau**: không đọc thông báo có cùng văn bản với một thông báo đã đọc trong khoảng thời gian này. Các lựa chọn là **Tắt** (mặc định), từ 10 giây đến 1 giờ, và **Đến khi SandFly khởi động lại**.
- **Coi các số khác nhau là giống nhau**: các thông báo chỉ khác nhau về số, chẳng hạn như tỷ lệ phần trăm của một lượt tải xuống, được coi là giống nhau. Tắt theo mặc định.
- **Khoảng cách giữa các thông báo của một ứng dụng**: khoảng thời gian ngắn nhất giữa hai thông báo được đọc của một ứng dụng, từ 5 giây đến 15 phút. **Tắt** theo mặc định. Mỗi ứng dụng có thể có giá trị riêng. Xem [](#notifications-apps).
- **Bỏ qua phần đầu lặp lại**: bỏ qua phần đầu lặp lại trong thông báo của một ứng dụng, chẳng hạn như tên nhóm trong ứng dụng trò chuyện. Tắt theo mặc định. **Thời gian ghi nhớ phần đầu** đặt thời gian SandFly ghi nhớ phần đầu: từ 30 giây đến 15 phút, mặc định là 1 phút.

SandFly cũng chỉ đọc một lần khi một ứng dụng đăng lại thông báo có cùng tiêu đề và văn bản trong vòng 5 giây, hoặc đăng cùng văn bản dưới dạng thông báo tổng hợp nhóm.

### Dừng đọc {#notifications-stop}

**Thông báo** > **Dừng đọc** đặt những thao tác dừng thông báo đang được đọc:

- **Lắc để dừng**: lắc điện thoại. **Độ mạnh khi lắc**: **Nhẹ**, **Vừa** (mặc định) hoặc **Mạnh**.
- **Vẫy tay để dừng**: đưa tay qua cảm biến tiệm cận. **Chế độ bỏ túi** (bật theo mặc định) ngăn cảm biến dừng việc đọc khi cảm biến đã bị che lúc bắt đầu đọc, chẳng hạn như khi điện thoại ở trong túi.
- **Nhấn cả hai phím âm lượng**
- **Dừng khi loại bỏ thông báo**: dừng thông báo khi bạn loại bỏ thông báo đó. **Kể cả khi loại bỏ trên đồng hồ** (bật theo mặc định) cũng dừng thông báo khi bạn loại bỏ thông báo trên đồng hồ đã kết nối.
- **Dừng khi ứng dụng xoá thông báo**

Tất cả, trừ **Chế độ bỏ túi** và **Kể cả khi loại bỏ trên đồng hồ**, đều tắt theo mặc định. **Dừng khi loại bỏ thông báo** và **Dừng khi ứng dụng xoá thông báo** cần quyền truy cập thông báo. Các chế độ cài đặt này cũng áp dụng khi đang đọc bản tổng hợp.

### Tổng hợp và thời gian {#notifications-summary}

**Thông báo** > **Tổng hợp và thời gian** đọc các thông báo trong ngăn thông báo và đọc giờ theo một khoảng thời gian. Trong **Tổng hợp**:

- **Bật quyền truy cập thông báo**: bản tổng hợp cần quyền này. Chỉ hiện khi SandFly chưa có quyền truy cập thông báo.
- **Đọc thông báo ngay**: đọc các thông báo trong ngăn thông báo. Cần SandFly đang bật.
- **Đọc thông báo hằng ngày**: đọc thông báo mỗi ngày vào **Thời gian**, mặc định là 08:00.
- **Đọc thông báo trên màn hình khoá khi màn hình bật**: khi màn hình bật trong lúc điện thoại bị khoá, đọc một lần các thông báo mà màn hình khoá hiển thị, theo thứ tự của ngăn thông báo, sau thông báo khi màn hình bật. Mỗi thông báo được đọc theo thứ tự ứng dụng, tiêu đề và văn bản. Thông báo liên tục bị bỏ qua, và **Ứng dụng**, **Từ và nội dung thay thế**, **Loại thông báo** và **Quy tắc** đều áp dụng. Chỉ đọc những gì chế độ cài đặt màn hình khoá của Android hiển thị: không đọc gì khi màn hình khoá không hiển thị thông báo, không đọc thông báo im lặng khi màn hình khoá ẩn chúng, và chỉ đọc ứng dụng của thông báo bị ẩn nội dung, theo **Nội dung đọc cho thông báo riêng tư**. Không đọc gì khi không có thông báo hoặc khi điện thoại được mở khoá trước. Chạm, cử chỉ, mở khoá điện thoại hoặc tắt màn hình sẽ dừng việc đọc. Tắt theo mặc định.
- **Thông báo mới nhất trước**: đọc thông báo mới nhất trước. Tắt theo mặc định.
- **Tên của bạn**: tên dùng trong lời chào ở đầu, chẳng hạn như “Chào buổi sáng. Sam.”
- **Khoảng dừng giữa các thông báo**: từ **Tắt** (mặc định) đến 5 giây.

Bản tổng hợp bắt đầu bằng lời chào và số thông báo, chẳng hạn như “Bạn có 5 thông báo.”, rồi đọc từng thông báo theo thứ tự ứng dụng, tiêu đề và văn bản. Thông báo tổng hợp nhóm và thông báo liên tục bị bỏ qua. **Ứng dụng**, **Từ và nội dung thay thế**, **Loại thông báo** và **Quy tắc** đều áp dụng, và những thông báo bị bỏ qua theo các chế độ cài đặt đó không được tính.

Trong **Thông báo giờ**:

- **Đọc giờ sau mỗi**: **Tắt** (mặc định), 15 phút, 30 phút, 1 giờ hoặc 3 giờ.
- **Bật Chuông báo và lời nhắc**: mở chế độ cài đặt Android cho phép SandFly đọc giờ đúng thời điểm. Nếu không có chế độ này, Android có thể làm chậm thông báo giờ. Chỉ hiện khi **Đọc giờ sau mỗi** không phải **Tắt** và chế độ cài đặt đó đang tắt. SandFly cũng mở chế độ cài đặt Android này khi bạn chọn một khoảng thời gian cho **Đọc giờ sau mỗi** hoặc bật **Đọc thông báo hằng ngày**, trừ khi chế độ này đã bật.
- **Định dạng thời gian**: nội dung SandFly đọc, với các phần giữ chỗ `{time}`, `{date}` và `{battery}` (tỷ lệ phần trăm pin). Mặc định là “Bây giờ là {time}”.
- **Giọng nói**: **Giọng nói cho thông báo** (mặc định), **Giọng nói của SandFly** hoặc một hồ sơ giọng nói.
- **Giờ yên lặng**: không đọc giờ theo khoảng thời gian từ **Bắt đầu** đến **Kết thúc**, mặc định là 22:00 và 07:00. **Kết thúc** có thể sớm hơn **Bắt đầu**, cho khoảng thời gian qua nửa đêm. Giờ vẫn được đọc vào lúc **Kết thúc**. Các lệnh đọc giờ không bị ảnh hưởng. Tắt theo mặc định.

Bản tổng hợp được đọc bằng giọng đọc thông báo.

Để đọc mức pin theo một khoảng thời gian, xem **Độ chi tiết** > **Mức pin** trong [](#verbosity-announcements).

### Nhật ký {#notifications-history}

**Thông báo** > **Nhật ký** liệt kê 100 thông báo gần nhất đã đến kể từ khi SandFly khởi động, kèm thời gian đến của mỗi thông báo, thông báo đã được đọc hay chưa, lý do không đọc (chẳng hạn như “Không đọc: chế độ Không làm phiền”) và nội dung SandFly đã đọc. Nhật ký chỉ được lưu trong bộ nhớ.

- **Lưu nhật ký**: bật theo mặc định.
- **Xoá nhật ký**: xoá mọi thông báo trong nhật ký, sau khi bạn xác nhận nếu có nhiều hơn một thông báo.

Chọn một thông báo để dùng các thao tác sau, hiện kèm tên ứng dụng của thông báo, chẳng hạn như Chat:

- **Không đọc thông báo của Chat**: đặt ứng dụng thành **Không đọc**.
- **Chỉ đọc tên của Chat**: đặt ứng dụng thành **Chỉ đọc tên ứng dụng**.
- **Đọc thông báo của Chat trước**: đặt ứng dụng thành **Đọc trước**.
- **Không đọc thông báo như thế này**: thêm vào **Không đọc thông báo có** một biểu thức chính quy khớp với các thông báo giống thông báo này.
- **Sao chép**: sao chép tiêu đề và văn bản của thông báo.

Để mở nhật ký từ phần cài đặt nhanh của hệ thống, thêm ô **Nhật ký thông báo**. Khi điện thoại bị khoá, ô này mở nhật ký sau khi bạn mở khoá.

### Kiểm tra chế độ cài đặt {#notifications-test}

**Thông báo** > **Gửi thông báo thử** đăng một thông báo thử của SandFly sau 5 giây, để bạn có thể tắt màn hình hoặc mở ứng dụng khác trước. SandFly đọc thông báo đó theo chế độ cài đặt thông báo của bạn. SandFly cần quyền hiển thị thông báo.

### Tự động hoá {#notifications-automation}

Các ứng dụng tự động hoá, chẳng hạn như Tasker hoặc MacroDroid, có thể điều khiển việc đọc thông báo bằng cách gửi broadcast tới SandFly. Trước tiên, bật **Thông báo** > **Cho phép ứng dụng tự động hoá**; chế độ này tắt theo mặc định, vì mọi ứng dụng đều có thể gửi broadcast. **Thông báo** > **Tự động hoá** liệt kê các thao tác, mỗi thao tác có một broadcast action: tên gói của SandFly, theo sau là một action như `.action.READ_NOTIFICATIONS`. Chọn một thao tác để sao chép broadcast action của thao tác đó:

- **Bật đọc thông báo**
- **Tắt đọc thông báo**
- **Bật hoặc tắt đọc thông báo**
- **Dừng thông báo đang đọc**
- **Đọc thông báo**

### Danh sách thông báo của SandFly {#notifications-list}

Khi **Thông báo** > **Dùng danh sách thông báo của SandFly** đang bật, lệnh **Thông báo** mở một danh sách của SandFly thay cho ngăn thông báo của hệ thống. Trên một số điện thoại, chẳng hạn như điện thoại Samsung có nhiều thông báo, ngăn thông báo của hệ thống được vẽ lại thường xuyên đến mức di chuyển trong ngăn bị chậm. Chế độ này tắt theo mặc định và cần quyền truy cập thông báo.

Trong danh sách:

- Nhấn đúp vào một thông báo để mở thông báo đó.
- Một nhóm là một mục. Nhấn đúp vào nhóm để hiện các thông báo trong nhóm.
- Mỗi thông báo có các thao tác của thông báo đó và, nếu ứng dụng hỗ trợ, một trường trả lời với nút **Gửi**.
- Thông báo nội dung nghe nhìn hiện **Đang phát** hoặc **Đã tạm dừng**, cùng với **Trước**, **Phát** hoặc **Tạm dừng**, và **Tiếp theo**.
- Thông báo không có văn bản, chẳng hạn như thông báo thời tiết có bố cục riêng, được đọc bằng văn bản trong bố cục, hoặc nếu không có thì bằng văn bản phụ, văn bản thông tin hoặc văn bản tóm tắt.
- Thông báo không có tiêu đề và không có văn bản, vốn chỉ được đọc bằng tên ứng dụng và thời gian, không có trong danh sách. Thông báo nội dung nghe nhìn vẫn có trong danh sách.
- Thông báo bị ngăn thông báo của hệ thống ẩn không có trong danh sách: thông báo của ứng dụng bị tạm ngưng, thông báo bị chế độ Không làm phiền ẩn, và trên điện thoại Xiaomi là thông báo dịch vụ trên nền trước của các ứng dụng hệ thống Xiaomi, chẳng hạn như Mi Connect.
- Văn bản dài hơn khoảng 160 ký tự bị cắt bớt. Thao tác **Hiện tất cả** đọc toàn bộ văn bản, còn **Ẩn bớt** cắt bớt văn bản lại.
- **Loại bỏ** xoá một thông báo, còn **Xoá tất cả** xoá mọi thông báo có thể xoá.
- **Cài đặt nhanh** mở phần cài đặt nhanh.

Khi điện thoại bị khoá, lệnh **Thông báo** mở ngăn thông báo của hệ thống, nơi ẩn những nội dung bạn đã chọn ẩn trên màn hình khoá. Lệnh **Ngăn thông báo của hệ thống** luôn mở ngăn thông báo của hệ thống. Danh sách của SandFly mở dưới dạng một màn hình riêng, nên ứng dụng ở phía trước bị tạm dừng. Một số ứng dụng kết thúc việc đang làm khi bị tạm dừng: việc ghép nối gỡ lỗi không dây trong Cài đặt không thành công khi bạn nhập mã ghép nối từ danh sách của SandFly. Với những trường hợp đó, hãy dùng **Ngăn thông báo của hệ thống**.

Chế độ cài đặt cho danh sách:

- **Liệt kê thông báo mới nhất trước, không nhóm**: mỗi thông báo là một mục riêng, mới nhất trước, đọc theo thứ tự ứng dụng, thời gian, tiêu đề và văn bản. Tắt theo mặc định.
- **Không đưa trình phát nội dung nghe nhìn vào danh sách thông báo**: bỏ qua thông báo của trình phát nội dung nghe nhìn. Số thông báo được đọc khi màn hình bật cũng không tính các thông báo này. Tắt theo mặc định.
- **Chi tiết thông báo**: những phần của thông báo mà danh sách đọc, và thứ tự đọc: **Tiêu đề**, **Văn bản**, **Tên ứng dụng**, **Thời gian** và **Đang phát hoặc tạm dừng**. Mỗi phần là một hộp đánh dấu, tất cả đều được đánh dấu theo mặc định, và có các thao tác **Di chuyển lên**, **Di chuyển xuống**, **Di chuyển lên đầu**, **Di chuyển xuống cuối** và **Di chuyển lên trước…**.

#### Nội dung thông báo nhạy cảm {#notifications-sensitive}

Từ Android 15, Android ẩn văn bản của các thông báo mà Android coi là nhạy cảm, chẳng hạn như thông báo có mã đăng nhập, với các ứng dụng có quyền truy cập thông báo. Một thông báo như vậy có tiêu đề là tên ứng dụng và văn bản cho biết nội dung thông báo nhạy cảm đã bị ẩn.

SandFly liệt kê toàn bộ văn bản của các thông báo này từ những gì Android báo cho trình đọc màn hình khi thông báo đến. Cách này không dùng được cho thông báo đã đến khi điện thoại bị khoá hoặc khi SandFly tắt.

**Thông báo** > **Hiện nội dung thông báo nhạy cảm** cho phép SandFly nhận toàn bộ văn bản của mọi thông báo. Bật chế độ cài đặt này sẽ cấp quyền app op qua Shizuku; xem [](#updates-shizuku). Khi không có Shizuku, chạy lệnh mà chế độ cài đặt hiển thị bằng adb, rồi mở lại phần cài đặt **Thông báo**; trình đơn thao tác của chế độ cài đặt có **Sao chép lệnh**. Chế độ cài đặt này bật khi Android cho phép và không thể tắt trong SandFly. Chế độ cài đặt này không hiện trước Android 15.

### Thông báo mà Android không thông báo {#notifications-not-announced}

Android chỉ báo cho trình đọc màn hình về một thông báo mới khi thông báo đó cảnh báo người dùng. Thông báo bị chế độ Không làm phiền giữ lại, hoặc bản cập nhật mà ứng dụng đăng không kèm cảnh báo lần nữa, chẳng hạn như ứng dụng chuông cửa thay thế cảnh báo chuyển động gần nhất, không được thông báo. Khi SandFly có quyền truy cập thông báo, SandFly cũng nhận các thông báo này và đọc theo chế độ cài đặt thông báo, nên **Thời điểm đọc** > **Không làm phiền** cũng áp dụng cho các thông báo này. Thông báo tiến trình và thông báo liên tục bị bỏ qua.

Khi điện thoại bị khoá, Android chỉ cung cấp cho trình đọc màn hình phiên bản công khai của thông báo riêng tư, và nhiều ứng dụng không có phiên bản này. Khi có quyền truy cập thông báo, SandFly đọc toàn bộ thông báo theo chế độ cài đặt thông báo, chẳng hạn như **Nội dung đọc cho thông báo riêng tư** và **Chỉ đọc tên ứng dụng khi bị khoá**.

### Hành vi khác của thông báo {#notifications-other}

- Thông báo ngắn (toast), tức các tin nhắn ngắn mà ứng dụng hiện ở cuối màn hình, vẫn được đọc khi chế độ Không làm phiền đang bật. Chế độ cài đặt Không làm phiền chỉ áp dụng cho thông báo.
- Trên màn hình khoá và trong ngăn thông báo, SandFly không đọc “đã thu gọn” cho mỗi thông báo. SandFly đọc “đã mở rộng” khi bạn mở rộng một thông báo.
- Trên những điện thoại hiện bảng của ngăn thông báo khi có thông báo cảnh báo nổi, chẳng hạn như điện thoại Vivo, SandFly không đọc tên của bảng trong vòng 3 giây sau khi thông báo đến, trừ khi sau đó bạn đã chạm vào màn hình, nhấn một phím, dùng màn hình chữ nổi hoặc ra lệnh thoại.
- Bạn có thể loại bỏ các thông báo của SandFly, chẳng hạn như thông báo về bản cập nhật hoặc về cử chỉ đã thay đổi, kể cả trên màn hình khoá. Thông báo về việc tạm dừng SandFly và về việc tải mô hình trên thiết bị xuống vẫn còn trong khi các việc đó tiếp tục.
- Trên đồng hồ Samsung, SandFly đọc thẻ thông báo theo thứ tự ứng dụng và tiêu đề, rồi đến tin nhắn, rồi đến thời gian, kể cả khi nhãn của thẻ không có tin nhắn. Xem [](#devices).
- Để dịch thông báo, xem [](#translation).

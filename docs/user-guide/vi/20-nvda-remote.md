## NVDA Remote {#nvda-remote}

NVDA Remote kết nối SandFly với NVDA trên máy tính Windows qua một máy chủ chuyển tiếp NVDA Remote, giống như Remote Access của NVDA và tiện ích bổ sung NVDA Remote. NVDA trên máy tính có thể điều khiển điện thoại, hoặc điện thoại có thể điều khiển máy tính. Các chế độ cài đặt nằm trong **NVDA Remote** trong màn hình cài đặt chính của SandFly. Đồng hồ không có NVDA Remote.

NVDA Remote hoạt động giữa điện thoại này và NVDA. Tính năng này không kết nối hai điện thoại; để làm việc đó, xem [](#pro-remote).

### Kết nối với máy tính {#nvda-remote-connect}

1. Trên máy tính, kết nối Remote Access của NVDA hoặc tiện ích bổ sung NVDA Remote với một máy chủ chuyển tiếp bằng một khoá. Để điều khiển điện thoại từ máy tính, chọn chế độ điều khiển máy tính khác. Để điều khiển máy tính từ điện thoại, chọn chế độ cho phép điều khiển máy tính này.
2. Trên điện thoại, chuyển đến **NVDA Remote**.
3. Đặt **Máy chủ chuyển tiếp** và **Cổng** thành máy chủ và cổng mà NVDA dùng.
4. Đặt **Khoá kênh** thành khoá mà NVDA dùng.
5. Đặt **Chế độ** thành **Máy tính điều khiển điện thoại này** hoặc **Điện thoại này điều khiển máy tính**.
6. Chọn **Kết nối**.

SandFly đọc “Đang kết nối với NVDA Remote”, rồi “Đã kết nối với NVDA Remote” khi đã vào kênh, và “Đã kết nối máy tính” khi NVDA ở chế độ kia vào kênh. Khi NVDA rời khỏi kênh, SandFly đọc “Đã ngắt kết nối máy tính”. Khi không có khoá kênh, SandFly đọc “Không có khoá kênh. Hãy đặt khoá trong cài đặt NVDA Remote” và không kết nối.

Khi NVDA Remote đang chạy, một thông báo hiển thị trạng thái của tính năng này, kèm **Ngắt kết nối**. Để kết thúc phiên, chọn **Ngắt kết nối** trong thông báo hoặc trong **NVDA Remote**.

Máy tính chạy máy chủ riêng trong NVDA cũng hoạt động theo cách tương tự: đặt **Máy chủ chuyển tiếp** thành địa chỉ của máy tính và **Cổng** thành cổng của máy chủ đó.

Khi máy chủ chuyển tiếp gửi một tin nhắn, SandFly đọc tin nhắn đó sau “Thông báo của máy chủ”, một lần cho mỗi tin nhắn mới từ máy chủ đó, hoặc mỗi lần nếu máy chủ đánh dấu tin nhắn cần hiển thị mọi lúc.

Các lệnh **Kết nối hoặc ngắt kết nối NVDA Remote**, **Kết nối bằng đường liên kết NVDA Remote**, **Chuyển đầu vào NVDA Remote giữa điện thoại và máy tính** và **Bật hoặc tắt phím cử chỉ NVDA Remote** nằm trong danh mục **SandFly** của **Lệnh**. Theo mặc định, các lệnh này không có cử chỉ hoặc phím. Xem [](#commands).

### Kết nối bằng đường liên kết {#nvda-remote-link}

NVDA có thể sao chép một đường liên kết đến kết nối của nó, chẳng hạn như `nvdaremote://nvdaremote.com:6837?key=abc&mode=follower`, để gửi cho người kết nối. **Kết nối bằng đường liên kết NVDA Remote** tìm đường liên kết như vậy trong văn bản của mục được đặt tiêu điểm, chẳng hạn như một tin nhắn, nếu không thì trong khay nhớ tạm, và kết nối bằng máy chủ chuyển tiếp, cổng, khoá kênh và chế độ của đường liên kết. Đường liên kết không được lưu: các chế độ cài đặt của **NVDA Remote** giữ nguyên. Phiên đang chạy sẽ kết thúc trước. Khi không có đường liên kết hợp lệ, SandFly đọc "Không có đường liên kết NVDA Remote trong mục đang có tiêu điểm hoặc trên bảng nhớ tạm".

Khi chế độ của đường liên kết cho phép máy tính điều khiển điện thoại này, SandFly hỏi trước "Cho phép" cùng máy chủ chuyển tiếp, "điều khiển điện thoại này?". **Có** sẽ kết nối; **Không** không kết nối gì. Đường liên kết cho phép điện thoại này điều khiển máy tính sẽ kết nối mà không hỏi.

### Cài đặt NVDA Remote {#nvda-remote-settings}

- **Kết nối**: kết nối bằng các chế độ cài đặt bên dưới. Khi NVDA Remote đang chạy, mục này là **Ngắt kết nối**.
- **Máy chủ chuyển tiếp**: tên máy chủ hoặc địa chỉ của máy chủ chuyển tiếp. Mặc định là `nvdaremote.com`.
- **Cổng**: cổng của máy chủ chuyển tiếp. Mặc định là 6837.
- **Khoá kênh**: khoá của kênh, giống như trong NVDA. Khoá chỉ được lưu trên điện thoại này: chế độ cài đặt được xuất, tính năng đồng bộ hoá cài đặt và hồ sơ cài đặt không chứa khoá này.
- **Chế độ**: **Máy tính điều khiển điện thoại này** hoặc **Điện thoại này điều khiển máy tính**. Mặc định là **Máy tính điều khiển điện thoại này**.
- **Hồ sơ kết nối**: các kết nối đã lưu, mỗi kết nối có máy chủ chuyển tiếp, cổng, khoá kênh và chế độ riêng. Xem [](#nvda-remote-profiles).
- **Dùng phím cử chỉ**: bật hoặc tắt phím cử chỉ khi điện thoại này điều khiển máy tính. Xem [](#nvda-remote-gesture-keys).
- **Phím cử chỉ**: phím mà mỗi cử chỉ gửi đến máy tính khi phím cử chỉ đang bật.
- **Kết nối khi SandFly khởi động**: kết nối khi SandFly khởi động, nếu đã đặt khoá kênh. Mặc định tắt.

Các thay đổi đối với chế độ cài đặt kết nối có hiệu lực ở lần kết nối NVDA Remote tiếp theo.

### Hồ sơ kết nối {#nvda-remote-profiles}

Hồ sơ kết nối lưu chế độ cài đặt của nhiều máy tính hoặc máy chủ. Trong **NVDA Remote** > **Hồ sơ kết nối**, **Thêm hồ sơ kết nối** thêm một hồ sơ với máy chủ chuyển tiếp, cổng, khoá kênh và chế độ của màn hình **NVDA Remote**. Chọn một hồ sơ để thay đổi **Máy chủ chuyển tiếp**, **Cổng**, **Khoá kênh** và **Chế độ** của hồ sơ, để **Đổi tên** hoặc **Xoá** hồ sơ, hoặc để **Kết nối** bằng hồ sơ đó.

Khi có hồ sơ kết nối, **Kết nối** trên màn hình **NVDA Remote** hỏi kết nối nào cần thực hiện: **Mặc định**, tức chế độ cài đặt của màn hình **NVDA Remote**, hoặc một hồ sơ. **Kết nối** hiển thị kết nối được chọn gần nhất. **Kết nối hoặc ngắt kết nối NVDA Remote** và **Kết nối khi SandFly khởi động** cũng dùng kết nối đó. Khoá kênh của các hồ sơ chỉ được lưu trên điện thoại này, giống như khoá kênh của màn hình **NVDA Remote**: chế độ cài đặt được xuất, tính năng đồng bộ hoá cài đặt và hồ sơ cài đặt chứa các hồ sơ nhưng không chứa khoá của chúng.

### Bảo mật {#nvda-remote-security}

SandFly kết nối với máy chủ chuyển tiếp bằng TLS. Khi Android tin cậy chứng chỉ của máy chủ cho tên của máy chủ đó, SandFly kết nối. Nếu không, SandFly không gửi gì và hiện **Chứng chỉ không đáng tin cậy** kèm vân tay SHA-256 của chứng chỉ. **Tin cậy và kết nối** lưu vân tay cho máy chủ và cổng đó rồi kết nối. Các lần kết nối sau tới máy chủ đó sẽ kết nối khi chứng chỉ của máy chủ có cùng vân tay; chứng chỉ khác sẽ hiện lại hộp thoại.

Máy chủ chuyển tiếp đọc được những gì được truyền qua máy chủ: lời nói, phím và văn bản bảng nhớ tạm đến máy chủ ở dạng văn bản thuần. Hãy dùng máy chủ chuyển tiếp mà bạn tin cậy.

Khi mất kết nối, SandFly đọc “Mất kết nối với NVDA Remote. Đang kết nối lại” và kết nối lại: lúc đầu sau tối đa 1 giây, rồi với thời gian chờ dài dần đến tối đa 5 phút, và kết nối ngay khi điện thoại chuyển mạng. Lỗi từ máy chủ chuyển tiếp kết thúc phiên, và SandFly đọc “Đã ngắt kết nối NVDA Remote. Lỗi máy chủ” kèm lỗi đó. Lỗi mà một máy khách khác gửi qua máy chủ không kết thúc phiên.

### Máy tính điều khiển điện thoại này {#nvda-remote-controlled}

Khi NVDA gửi phím tới điện thoại, mỗi phím hoạt động như một phím của bàn phím trên điện thoại. Phím tắt SandFly hoạt động với sơ đồ bàn phím được chọn trong **Phím tắt**. Các phím mà SandFly không dùng được gửi tới trường văn bản có tiêu điểm nhập:

- Trên Android 13 trở lên, mọi phím trừ Escape đều được gửi tới trường văn bản, nên các phím mũi tên, Backspace, Delete, Enter và các phím tắt như Ctrl+A hoạt động trong trường đó.
- Trên Android 12 trở xuống, chỉ ký tự, Backspace, Delete và Enter hoạt động trong trường văn bản.
- Ngoài trường văn bản, Enter kích hoạt mục có tiêu điểm SandFly.

Các phím mà SandFly không dùng sẽ quay lại và về màn hình chính như trên bàn phím được kết nối với điện thoại:

- Escape và Windows+Backspace quay lại.
- Alt+Escape và Windows+Enter chuyển đến Màn hình chính.
- Trên Android 13 trở lên, ứng dụng nhận phím mà không có trường văn bản, chẳng hạn như cửa sổ dòng lệnh, nhận Escape.

Ký tự được nhập như trên bàn phím Mỹ.

Những gì SandFly đọc được gửi tới NVDA, và NVDA đọc bằng giọng nói của chính NVDA. SandFly vẫn đọc trên điện thoại. Văn bản bảng nhớ tạm mà NVDA gửi thay thế bảng nhớ tạm của điện thoại, và SandFly đọc “Đã đặt bảng nhớ tạm từ máy tính”.

Phím từ NVDA chỉ chạy một số lệnh SandFly. Một lệnh được coi là chạy từ NVDA khi một phím từ NVDA chạy lệnh đó, hoặc khi lệnh chạy trong vòng 2 giây sau một phím từ NVDA mà từ đó đến nay không ai chạm vào điện thoại hoặc dùng bàn phím của điện thoại, chẳng hạn như một mục trình đơn được kích hoạt bằng Enter. NVDA có thể chạy:

- Các lệnh trong các danh mục **Điều hướng**, **Chế độ cài đặt cách di chuyển**, **Điều hướng đối tượng**, **Duyệt màn hình**, **Vuốt trên mục**, **Kích hoạt**, **Cuộn**, **Di chuyển theo văn bản**, **Di chuyển theo phần tử**, **Bảng**, **Web**, **Đọc**, **Chỉnh sửa văn bản**, **Thao tác trên hệ thống**, **Nội dung nghe nhìn và âm lượng** và **Thông báo**, trừ các lệnh trong đó thay đổi chế độ cài đặt, thêm nhãn, dịch, ghi âm, bắt đầu lệnh thoại, khoá màn hình, khởi động lại hoặc tắt điện thoại, hoặc mở nút hỗ trợ tiếp cận, tính năng phóng to hoặc đảo màu.
- **Tạm dừng hoặc tiếp tục giọng nói**.

Mọi lệnh khác đều bị từ chối, và SandFly đọc “Không dùng được từ NVDA Remote”: các lệnh thay đổi chế độ cài đặt SandFly, tập lệnh, macro, trình đơn tuỳ chỉnh, hồ sơ cử chỉ, hồ sơ cài đặt và hồ sơ giọng nói, ô Cài đặt nhanh, lối tắt ứng dụng và các lệnh khác dùng Shizuku, tính năng mô tả, chữ nổi, lệnh cho nhà phát triển, thao tác tạm dừng và tắt SandFly, và các lệnh NVDA Remote. Tập lệnh không nhận phím từ NVDA.

### Điện thoại này điều khiển máy tính {#nvda-remote-controls}

Khi máy tính đã vào kênh, dữ liệu đầu vào được gửi tới máy tính. Phím của bàn phím được kết nối với điện thoại được gửi tới NVDA như phím của bàn phím Windows, nên các lệnh bàn phím NVDA hoạt động, với phím NVDA được đặt trên máy tính. Các phím của chính điện thoại, chẳng hạn như phím âm lượng, Back, Home và phím nguồn, vẫn ở lại trên điện thoại.

Các lệnh sau, từ cử chỉ, phím hoặc màn hình chữ nổi, gửi phím tới máy tính:

| Lệnh | Phím |
| --- | --- |
| **Mục tiếp theo** | Mũi tên xuống |
| **Mục trước** | Mũi tên lên |
| **Tiếp theo theo chế độ cài đặt cách di chuyển** | Mũi tên phải |
| **Trước theo chế độ cài đặt cách di chuyển** | Mũi tên trái |
| **Vùng chứa tiếp theo** | Tab |
| **Vùng chứa trước đó** | Shift+Tab |
| **Kích hoạt** | Enter |
| **Chạm và giữ** | Applications |
| **Quay lại** | Escape |
| **Màn hình chính** | Windows |
| **Di chuyển về phía trước** | Page Down |
| **Cuộn lùi** | Page Up |
| **Đặt tiêu điểm vào mục đầu tiên trên màn hình** | Ctrl+Home |
| **Đặt tiêu điểm vào mục cuối cùng trên màn hình** | Ctrl+End |
| **Tạm dừng hoặc tiếp tục giọng nói** | Ctrl |

Các lệnh khác chạy trên điện thoại, các lệnh do tập lệnh và macro chạy cũng vậy.

SandFly đọc những gì NVDA đọc. Ở chỗ NVDA đổi ngôn ngữ, SandFly đọc phần đó bằng ngôn ngữ đó, khi công cụ chuyển văn bản thành giọng nói có giọng nói cho ngôn ngữ đó. Văn bản mà NVDA đánh vần được đánh vần từng ký tự một. Tiếng bíp của NVDA, chẳng hạn như tiếng bíp của thanh tiến trình, phát trên điện thoại.

**Chuyển đầu vào NVDA Remote giữa điện thoại và máy tính** giữ phím và cử chỉ trên điện thoại, hoặc gửi lại chúng tới máy tính, và SandFly đọc “Nhập vào điện thoại” hoặc “Nhập vào máy tính”. Các phím đang được giữ trên máy tính được nhả ra khi đầu vào chuyển sang điện thoại. Phím tắt của một lệnh NVDA Remote vẫn ở lại trên điện thoại, phím SandFly cũng vậy khi một trong các phím tắt đó dùng phím này. Ở chế độ kia, lệnh này đọc “Chỉ dùng được khi điện thoại này điều khiển một máy tính”.

#### Phím cử chỉ {#nvda-remote-gesture-keys}

Khi phím cử chỉ bật, cử chỉ gửi phím đến máy tính, để có thể dùng NVDA mà không cần bàn phím. Mỗi cử chỉ có phím trong **NVDA Remote** > **Phím cử chỉ** gửi phím đó thay vì chạy lệnh của cử chỉ. Cử chỉ không có phím chạy lệnh của chúng như trước. Theo mặc định:

| Cử chỉ | Phím |
| --- | --- |
| Vuốt sang phải | Mũi tên phải |
| Vuốt sang trái | Mũi tên trái |
| Vuốt lên | Mũi tên lên |
| Vuốt xuống | Mũi tên xuống |
| Nhấn đúp | Enter |
| Vuốt sang phải bằng hai ngón tay | Tab |
| Vuốt sang trái bằng hai ngón tay | Shift+Tab |
| Nhấn bằng hai ngón tay | Escape |

Để bật hoặc tắt phím cử chỉ, chạy **Bật hoặc tắt phím cử chỉ NVDA Remote**, hoặc chọn **Dùng phím cử chỉ** trong **NVDA Remote**. SandFly đọc “Phím cử chỉ đang bật” hoặc “Phím cử chỉ đang tắt”. Bật phím cử chỉ cũng gửi dữ liệu nhập đến máy tính. Khi dữ liệu nhập đi đến điện thoại, cử chỉ chạy lệnh của chúng trên điện thoại. Phím cử chỉ tắt khi máy tính rời kênh, khi mất kết nối và khi NVDA Remote ngắt kết nối.

Cử chỉ chạy một lệnh NVDA Remote luôn chạy lệnh đó trên điện thoại, kể cả khi có phím trong **Phím cử chỉ**. Để tắt phím cử chỉ bằng một cử chỉ, gán cử chỉ cho **Bật hoặc tắt phím cử chỉ NVDA Remote** trước khi bật phím cử chỉ. Khi không có cử chỉ cho một lệnh NVDA Remote, phím cử chỉ vẫn tắt, và SandFly đọc “Trước tiên, hãy gán một cử chỉ cho Bật hoặc tắt phím cử chỉ NVDA Remote”.

**Phím cử chỉ** liệt kê các cử chỉ trong các danh mục của màn hình **Cử chỉ**, trừ nhấn vào mặt sau, lắc và cử chỉ vân tay. Chọn một cử chỉ, rồi chọn một phím, sau đó chọn các phím bổ trợ được nhấn cùng: **NVDA**, **Ctrl**, **Alt**, **Shift** và **Windows**. Ví dụ, **NVDA** cùng **Mũi tên xuống** là lệnh đọc tất cả của NVDA trong bố cục máy tính để bàn. **NVDA** được gửi dưới dạng Insert. Phím bàn phím số được gửi như khi Num Lock tắt, giống cách bố cục máy tính để bàn của NVDA dùng chúng. **Chưa gán** bỏ phím khỏi cử chỉ. **Thực hiện cử chỉ** mở cử chỉ mà bạn thực hiện, và **Đặt lại phím cử chỉ** khôi phục phím mặc định cho các cử chỉ. Khi phím cử chỉ đang bật, thao tác vuốt bằng hai ngón tay có phím sẽ không được chuyển đến ứng dụng, kể cả khi **Xử lý thao tác vuốt bằng 2 ngón tay trong SandFly** tắt.

### Giới hạn {#nvda-remote-limitations}

- NVDA Remote và tính năng điều khiển từ xa của SandFly Pro không chạy cùng lúc. Trong khi điều khiển từ xa, NVDA Remote không kết nối và SandFly đọc “Không dùng được khi đang điều khiển từ xa”. Khi tính năng điều khiển từ xa bắt đầu, NVDA Remote ngắt kết nối.
- Chữ nổi không được gửi: văn bản trên màn hình chữ nổi của NVDA không đến điện thoại, và văn bản chữ nổi của SandFly không đến NVDA.
- Âm thanh và kiểu rung của SandFly không được gửi tới NVDA. Các tệp âm thanh của NVDA, chẳng hạn như âm thanh của chế độ duyệt, không phát trên điện thoại.
- Thao tác chạm trên màn hình điện thoại không được gửi tới máy tính dưới dạng thao tác chạm. Cử chỉ chỉ gửi phím qua các lệnh ở trên và phím cử chỉ.
- Tạm dừng lời nói trên máy tính sẽ dừng lời nói trên điện thoại.
- Ctrl+Alt+Delete từ NVDA không có tác dụng trên điện thoại.
- Bản thân điện thoại không chạy máy chủ chuyển tiếp.

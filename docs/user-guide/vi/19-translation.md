## Dịch {#translation}

SandFly có thể dịch nội dung đọc gần đây nhất, văn bản của một trường văn bản và, khi bật tính năng dịch tự động, mọi lời nói và thông báo bằng ngôn ngữ khác. Bản dịch được tạo trên điện thoại, hoặc bởi dịch vụ dịch hay dịch vụ AI mà bạn chọn. Các chế độ cài đặt nằm trong **Dịch**.

### Dịch cụm từ được nói gần đây nhất {#translation-last-phrase}

**Dịch cụm từ được nói gần đây nhất** dịch nội dung SandFly đọc gần đây nhất và đọc bản dịch. Khi tiêu điểm nằm trong một trường văn bản, lệnh này dịch văn bản của trường đó, trừ trường mật khẩu.

Lệnh này nằm trong danh mục **Đọc** của **Lệnh** và mặc định không có cử chỉ. Gán lệnh cho một cử chỉ hoặc một phím tại đó. Xem [](#commands).

1. Di chuyển tiêu điểm đến một mục, hoặc để SandFly đọc một nội dung.
2. Chạy **Dịch cụm từ được nói gần đây nhất**.

SandFly đọc bản dịch. Khi văn bản đã ở ngôn ngữ đích, SandFly đọc “Đã là” và tên ngôn ngữ. Với **Trên thiết bị (ML Kit)** và **Phát hiện ngôn ngữ**, văn bản có chữ cái thuộc hai hệ chữ, chẳng hạn như văn bản tiếng Anh kèm vai trò được đọc bằng tiếng Ả Rập, được dịch từ ngôn ngữ của hệ chữ chiếm phần lớn các chữ cái. Khi không có gì để dịch, SandFly đọc “Không có gì để dịch”.

Nếu bạn chạy lại lệnh ngay sau đó, SandFly dịch lại văn bản gốc, không dịch bản dịch, nên ngôn ngữ bạn đổi trong lúc đó có hiệu lực. Bản dịch được giữ lại cho đến khi văn bản hoặc chế độ cài đặt thay đổi, nên chạy lại lệnh không gửi lại văn bản đến dịch vụ.

Bản dịch được thêm vào lịch sử lời nói, nên các lệnh đọc lại, đánh vần và sao chép cụm từ được nói gần đây nhất hoạt động với bản dịch. Văn bản dài hơn 5.000 ký tự bị cắt bớt.

### Dịch văn bản bạn viết {#translation-text-field}

**Dịch trường văn bản** thay văn bản của trường văn bản có tiêu điểm bằng bản dịch của văn bản đó, do dịch vụ dịch tạo. Khi có văn bản được chọn, chỉ phần được chọn được dịch. Lệnh này không có trong trường mật khẩu.

Lệnh này nằm trong danh mục **Chỉnh sửa văn bản** của **Lệnh** và mặc định không có cử chỉ.

1. Viết văn bản trong một trường văn bản. Để dịch một phần, chọn phần đó.
2. Chạy **Dịch trường văn bản**.
3. Chọn ngôn ngữ trong danh sách. Các ngôn ngữ đã chọn trước đó đứng đầu.

SandFly đọc bản dịch. Để đưa văn bản về như cũ, hãy chạy lại lệnh trước khi bạn thay đổi văn bản hoặc chọn bất kỳ phần nào của văn bản.

Để luôn dùng cùng một ngôn ngữ, chọn ngôn ngữ đó trong **Dịch** > **Dịch trường văn bản sang**. Mặc định là **Hỏi mỗi lần**. Ngôn ngữ của văn bản được tự động phát hiện; **Dịch từ** và **Dịch sang** không áp dụng.

Văn bản dài hơn 5.000 ký tự không được dịch; hãy chọn một phần của văn bản đó. Nếu văn bản thay đổi trong khi đang được dịch, văn bản không bị thay thế.

### Chọn dịch vụ dịch {#translation-service}

1. Chuyển đến **Dịch** > **Dịch vụ dịch**.
2. Chọn công cụ dịch.

Danh sách gồm, theo thứ tự:

- **Trên thiết bị (ML Kit)**: dịch trên điện thoại bằng các ngôn ngữ đã tải xuống. Là mặc định trên điện thoại. Không có trên đồng hồ. Xem [](#translation-on-device).
- Các mô hình chỉ dùng để dịch, chẳng hạn như **Hy-MT3 1.8B**, kèm kích thước và dung lượng bộ nhớ cần thiết. Xem [](#translation-on-device-model).
- Các mô hình AI trên thiết bị đã tải xuống, chẳng hạn như **Gemma 4 E2B**. Xem [](#translation-on-device-model).
- **Giống như Dịch vụ AI**: nguồn mà **Dịch vụ AI** đang dùng: mô hình AI trên thiết bị khi **Dùng AI trên thiết bị** đang bật, nếu không thì dịch vụ AI đang dùng, chẳng hạn như SandFly Pro, Gemini hoặc Claude. Là mặc định trên đồng hồ. Xem [](#descriptions-ai-services).
- Các dịch vụ AI đã thiết lập, chẳng hạn như **Gemini** hoặc **Claude**. Sau khi chọn một dịch vụ, chọn mô hình của dịch vụ đó: **Mô hình trong cài đặt** _dịch vụ_, một mô hình trong danh sách của dịch vụ, hoặc **Nhập tên mô hình**. SandFly Pro không có lựa chọn mô hình. Dịch vụ này vẫn dịch cả khi **Dùng AI trên thiết bị** đang bật.
- **Google Cloud Translation**, **DeepL** và **Microsoft Translator**: cần khoá API của bạn từ dịch vụ.
- **LibreTranslate**: cần địa chỉ của một máy chủ LibreTranslate, chẳng hạn như `https://libretranslate.com` hoặc máy chủ của riêng bạn, và một khoá API nếu máy chủ yêu cầu.

**Dịch vụ dịch** hiển thị công cụ dịch đang dùng, kèm mô hình khi chọn một dịch vụ AI. Khi bạn chọn một dịch vụ cần khoá API hoặc địa chỉ, SandFly mở ngay hộp thoại để nhập. Sau đó, các chế độ cài đặt của dịch vụ nằm trong một danh mục riêng trên màn hình **Dịch**, chẳng hạn như **Cài đặt DeepL**:

- Mục khoá API, chẳng hạn như **Khoá API DeepL**: dán khoá rồi chọn **Lưu**. **Lấy khoá** mở trang web của dịch vụ, nơi bạn tạo khoá. Để xoá khoá, xoá nội dung trong trường rồi chọn **Lưu**.
- **Địa chỉ**, cho LibreTranslate: địa chỉ của máy chủ. Địa chỉ phải bắt đầu bằng `https://`.
- **Khu vực**, cho Microsoft Translator: khu vực Azure của tài nguyên Translator, chẳng hạn như `westeurope`. Để trống đối với tài nguyên toàn cầu (**Toàn cầu**).

Dịch vụ chưa sẵn sàng có “chưa thiết lập” sau tên. Dịch vụ AI không còn được thiết lập có “chưa thiết lập”, và dịch vụ trong **Dịch vụ AI** được dùng. Văn bản bạn dịch được gửi đến dịch vụ, trừ khi dùng **Trên thiết bị (ML Kit)**, một mô hình trên thiết bị, hoặc **Giống như Dịch vụ AI** trong khi AI trên thiết bị đang bật. Khoá API được lưu trên điện thoại: chế độ cài đặt đã xuất không bao gồm khoá API.

### Mô hình AI trên thiết bị để dịch {#translation-on-device-model}

Mô hình được chọn trong **Dịch vụ dịch** dịch trên điện thoại, dù **Dùng AI trên thiết bị** đang bật hay tắt, và không cần mô hình AI trên thiết bị nào khác. Mô hình này không được dùng cho **Mô tả hình ảnh** hoặc các yêu cầu khác, trừ khi đó cũng là mô hình của AI trên thiết bị.

Danh sách gồm các mô hình AI trên thiết bị đã tải xuống. Tải các mô hình này xuống trong **Dịch vụ AI** > **AI trên thiết bị**. Xem [](#descriptions-on-device-download). Khi mô hình đã chọn bị xoá, **Dịch vụ dịch** chuyển về **Giống như Dịch vụ AI**.

**Hy-MT3 1.8B** (1,8 GB, thử nghiệm) là mô hình dịch của Tencent cho khoảng 100 ngôn ngữ. Mô hình này cần khoảng 4 GB bộ nhớ, và có trong danh sách khi điện thoại có đủ bộ nhớ hoặc khi mô hình đã được tải xuống. Khi bạn chọn mô hình này mà mô hình chưa được tải xuống, SandFly tải mô hình xuống; khi dùng dữ liệu di động, SandFly hỏi trước. **Dịch vụ dịch** hiển thị tiến độ tải xuống, và bản dịch dùng **Giống như Dịch vụ AI** cho đến khi tải xuống xong. Xoá mô hình trong **Dịch vụ AI** > **AI trên thiết bị** > **Quản lý mô hình**.

**Hy-MT3 1.8B** chỉ nhận ngôn ngữ đích. Khi **Dịch từ** là **Phát hiện ngôn ngữ** và **Dịch văn bản ở ngôn ngữ đích sang** đặt một ngôn ngữ, SandFly xác định ngôn ngữ của văn bản trên điện thoại, như với **Trên thiết bị (ML Kit)**, và dịch văn bản đã ở ngôn ngữ đích sang ngôn ngữ đó. Văn bản dài hơn 1.500 ký tự bị cắt còn 1.500 ký tự đầu tiên.

Mỗi lần chỉ một mô hình AI trên thiết bị được tải vào bộ nhớ. Khi mô hình để dịch khác với mô hình của AI trên thiết bị, một lần dịch sẽ gỡ mô hình của AI trên thiết bị khỏi bộ nhớ và tải mô hình để dịch, và yêu cầu tiếp theo cho mô hình của AI trên thiết bị, chẳng hạn như **Mô tả hình ảnh**, lại gỡ mô hình để dịch. Mô hình đã tải vẫn ở trong bộ nhớ theo chế độ cài đặt **Giữ mô hình nhận dạng trong bộ nhớ**. Xem [](#descriptions-model-settings).

### Chọn ngôn ngữ {#translation-languages}

- **Dịch từ**: **Phát hiện ngôn ngữ** (mặc định) hoặc một ngôn ngữ.
- **Dịch sang**: **Ngôn ngữ của thiết bị** (mặc định) hoặc một ngôn ngữ.
- **Dịch văn bản ở ngôn ngữ đích sang**: ngôn ngữ thứ hai cho văn bản đã ở ngôn ngữ đích, hoặc **Không dịch** (mặc định). Ví dụ: người nói tiếng Anh đọc được tiếng Đức và tiếng Anh có thể chọn tiếng Đức tại đây. Chỉ hiển thị khi **Dịch từ** là **Phát hiện ngôn ngữ**.
- **Hoán đổi ngôn ngữ**: hoán đổi ngôn ngữ của **Dịch từ** và **Dịch sang**, rồi SandFly đọc cặp ngôn ngữ mới. Chỉ hiển thị khi **Dịch từ** là một ngôn ngữ.

Với **Trên thiết bị (ML Kit)**, danh sách hiển thị các ngôn ngữ mà tính năng dịch trên thiết bị hỗ trợ. Tính năng phát hiện ngôn ngữ chạy trên điện thoại. Tiếng Bashkir chỉ được liệt kê với **Google Cloud Translation**, **Microsoft Translator** và **Dịch vụ AI** không phải là mô hình trên điện thoại. Lần đầu tiên, SandFly có thể đọc “Tính năng phát hiện ngôn ngữ đang tải xuống. Hãy thử lại sau giây lát.”

### Ngôn ngữ trên thiết bị {#translation-on-device}

Khi **Trên thiết bị (ML Kit)** là dịch vụ dịch hoặc dịch vụ dịch tự động, danh mục **Cài đặt Trên thiết bị (ML Kit)** có các mục sau:

- **Ngôn ngữ trên thiết bị**: liệt kê các ngôn ngữ và ngôn ngữ nào đã tải xuống. Chọn một ngôn ngữ chưa tải xuống để tải xuống, khoảng 30 MB, hoặc chọn một ngôn ngữ đã tải xuống để xoá.
- **Tải xuống tất cả ngôn ngữ**: tải xuống lần lượt từng ngôn ngữ chưa tải xuống, sau một hộp thoại cho biết số lượng và dung lượng. Trong khi tải xuống, mục này hiển thị số ngôn ngữ đã xong, và SandFly thông báo mỗi khi xong một phần tư trong lúc màn hình **Dịch** đang mở. Quá trình tải xuống vẫn tiếp tục sau khi bạn rời màn hình. Chọn lại mục này để dừng.
- **Chỉ tải ngôn ngữ xuống qua Wi-Fi** (mặc định tắt): ngôn ngữ chỉ tải xuống qua Wi-Fi.

Ngôn ngữ cần dùng mà chưa tải xuống sẽ được tải xuống lần đầu tiên cần đến, cùng với tiếng Anh, là ngôn ngữ trung gian để dịch các cặp ngôn ngữ khác. SandFly đọc tên các ngôn ngữ đang tải xuống.

### Dịch tự động {#translation-automatic}

Danh mục **Dịch tự động** có các chế độ cài đặt sau:

- **Dịch tự động** (mặc định tắt): lời nói bằng ngôn ngữ khác với **Dịch sang** được dịch trước khi SandFly đọc, kể cả thông báo.
- **Dịch thông báo** (mặc định tắt): chỉ dịch thông báo, khi **Dịch tự động** đang tắt.
- **Dịch vụ dịch tự động**: **Trên thiết bị (ML Kit)**, **Google Cloud Translation**, **DeepL**, **Microsoft Translator** hoặc **LibreTranslate**. Không có các mô hình và dịch vụ AI. Mặc định là dịch vụ dịch, hoặc **Trên thiết bị (ML Kit)** khi dịch vụ dịch là một mô hình hoặc dịch vụ AI.
- **Ngôn ngữ không dịch**: các ngôn ngữ SandFly đọc nguyên văn, chẳng hạn như các ngôn ngữ bạn hiểu. Mặc định không có.

Hai chế độ cài đặt cuối có sẵn khi **Dịch tự động** hoặc **Dịch thông báo** đang bật.

Để bật và tắt tính năng dịch tự động mà không mở phần cài đặt, dùng chế độ điều khiển chức năng đọc **Dịch tự động**. Chế độ này mặc định tắt; bật chế độ này trong **Chế độ điều khiển chức năng đọc**. Lệnh **Dịch tự động**, trong danh mục **Đọc** của **Lệnh**, làm việc tương tự; lệnh này mặc định không có cử chỉ. Xem [](#commands).

#### Cách hoạt động của tính năng dịch tự động {#translation-automatic-details}

SandFly xác định ngôn ngữ của từng câu nói trên điện thoại. Văn bản ở ngôn ngữ đích, ở một ngôn ngữ trong **Ngôn ngữ không dịch**, hoặc, khi **Dịch từ** là một ngôn ngữ, ở bất kỳ ngôn ngữ nào khác, được đọc nguyên văn và không gửi đến dịch vụ. Văn bản có ít hơn ba chữ cái không được kiểm tra, văn bản được đánh dấu bằng một ngôn ngữ không dịch cũng vậy, chẳng hạn như phím bàn phím và chữ cái phiên âm.

Âm thanh và rung của câu nói phát ngay, còn lời đọc theo sau khi bản dịch sẵn sàng. Bản dịch mất hơn 3 giây, hoặc không thành công, được thay bằng văn bản gốc. SandFly giữ các bản dịch gần đây, nên khi bạn quay lại một mục, mục đó không được dịch lại.

Với **Trên thiết bị (ML Kit)**, ngôn ngữ chưa tải xuống bắt đầu tải xuống khi SandFly xác định chắc chắn ngôn ngữ đó. Trong lúc tải xuống, lời nói được đọc không dịch, và khi tải xuống xong, SandFly đọc lại mục bạn đang ở, đã dịch, trừ khi bạn đã chuyển sang mục khác. Thông báo chờ tải xuống tối đa 30 giây.

Thông báo được dịch trước khi được xếp hàng, nên vẫn giữ vị trí. Thông báo đọc bằng một hồ sơ giọng nói giữ giọng nói của hồ sơ đó. Thông báo riêng tư không được dịch, nên văn bản của chúng không bao giờ được gửi đến dịch vụ. Xem [](#notifications).

### Cách đọc bản dịch {#translation-speech}

Danh mục **Lời nói** có các chế độ cài đặt sau:

- **Dùng giọng nói cho ngôn ngữ đích** (mặc định bật): bản dịch được đánh dấu bằng ngôn ngữ của nó, nên SandFly đổi giọng nói như với văn bản khác trong ngôn ngữ đó, theo các chế độ cài đặt ngôn ngữ trong **Lời nói**. Xem [](#speech).
- **Đọc ngôn ngữ gốc** (mặc định tắt): SandFly đọc ngôn ngữ của văn bản gốc trước bản dịch, chẳng hạn như “Từ tiếng Đức:”.
- **Sao chép bản dịch vào bảng nhớ tạm** (mặc định tắt): mỗi bản dịch được sao chép vào bảng nhớ tạm.

### Thông báo lỗi khi dịch {#translation-errors}

Khi dịch không thành công, SandFly đọc lý do, ví dụ:

- Thiếu khoá API hoặc địa chỉ LibreTranslate: “Nhập khoá API DeepL trong phần cài đặt Dịch.”
- Dịch vụ không chấp nhận khoá API, hoặc đã đạt đến giới hạn sử dụng.
- Không kết nối được với dịch vụ.
- Dịch vụ không dịch ngôn ngữ đó.
- “Không phát hiện được ngôn ngữ”.
- Ngôn ngữ để dịch trên thiết bị vẫn đang tải xuống, hoặc không tải xuống được.

Với các lỗi khác, SandFly đọc rằng dịch vụ không dịch được văn bản, kèm theo thông báo của dịch vụ.

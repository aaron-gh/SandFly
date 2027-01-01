## Độ chi tiết {#verbosity}

Màn hình **Độ chi tiết** trong phần cài đặt SandFly đặt những gì SandFly đọc về mục, văn bản và ký hiệu, bảng và các thay đổi trên màn hình, cũng như những gì SandFly bỏ qua đối với các ứng dụng tự đọc. Màn hình này có các nhóm **Mục**, **Văn bản và ký hiệu**, **Bảng**, **Thông báo bằng lời nói** và **Ứng dụng có lời nói riêng**.

Cách phát âm văn bản, chẳng hạn như chữ cái theo bảng chữ cái phiên âm và từ điển lời nói, nằm trên màn hình **Lời nói**. Xem [](#speech). Đọc lại phím đã nhập nằm trên màn hình **Nhập**. Xem [](#typing).

Lệnh **Độ chi tiết** mở màn hình này. Bạn cũng có thể thêm mục **Độ chi tiết** vào Trình đơn SandFly. Xem [](#commands).

### Mục {#verbosity-items}

Nhóm **Mục** đặt những gì SandFly đọc về từng mục:

- **Nói gợi ý sử dụng**: sau khi mô tả một mục, đọc cách dùng mục đó, chẳng hạn như "Nhấn đúp để kích hoạt". Bật theo mặc định.
- **Đọc loại mục**: đọc loại của mục, chẳng hạn như "Nút" hoặc "Hộp kiểm". Bật theo mặc định.
- **Đọc loại mục không ngắt quãng**: nối tên và loại của mục bằng dấu cách thay vì khoảng ngắt. Tắt theo mặc định.
- **Loại mục cần đọc**: các loại mà **Đọc loại mục** đọc, chẳng hạn như **Nút**, **Đường liên kết**, **Tiêu đề** và **Thẻ**. Loại của mục có loại không được đánh dấu sẽ không được đọc; tên, trạng thái và gợi ý sử dụng của mục vẫn được đọc. **Loại khác** dành cho các loại mà ứng dụng gán cho mục và không có trong danh sách. Theo mặc định, mọi loại đều được đánh dấu. Có sẵn khi **Đọc loại mục** bật.
- **Có thao tác**: cho một mục có thao tác của ứng dụng, chẳng hạn như Trả lời trên tin nhắn trò chuyện: **Phát âm thanh khi mục được tập trung** (mặc định), **Phát âm thanh sau khi đọc mục**, **Đọc** hoặc **Tắt**. **Đọc** đọc "Có thao tác" sau mục, không phát âm thanh. Với **Phát âm thanh khi mục được tập trung** hoặc **Phát âm thanh sau khi đọc mục**, "Có thao tác" cũng được đọc khi âm thanh không phát: khi **Phản hồi bằng âm thanh** tắt, khi âm thanh bị tắt trong **Âm thanh và rung riêng lẻ**, hoặc khi chủ đề âm thanh không có tệp cho âm thanh đó. Hoạt động dù **Nói gợi ý sử dụng** bật hay tắt; khi gợi ý sử dụng bật, gợi ý chỉ nêu cử chỉ hiển thị các thao tác, chẳng hạn như "Hãy nhấn bằng 2 ngón tay để xem thao tác". Xem [](#sound-actions-available).
- **Đọc điểm chèn**: đọc vị trí con trỏ khi một trường văn bản nhận tiêu điểm nhập hoặc được kích hoạt: "Điểm chèn ở đầu", "Điểm chèn ở cuối" hoặc "Điểm chèn trước" từ hoặc ký tự tiếp theo. Trong trường mật khẩu, số thứ tự của ký tự được đọc thay thế, chẳng hạn như "Điểm chèn ở ký tự 3 trên 8". Tắt theo mặc định.
- **Đọc thông tin danh sách**: đọc vị trí trong danh sách và chi tiết danh sách. Bật theo mặc định.
- **Đọc thông tin lưới và bảng**: đọc hàng và cột trong lưới, bảng và trình chuyển trang được bố trí theo hàng và cột, chẳng hạn như thư mục trên màn hình chính. Bật theo mặc định. Chế độ cài đặt **Bảng** chỉ áp dụng khi tùy chọn này bật. Xem [](#verbosity-tables).
- **Thứ tự chi tiết của mục**: thứ tự của tên, nội dung mô tả, loại và trạng thái của mục. Xem [](#verbosity-item-order).
- **Đọc mã nhận dạng phần tử**: đọc mã nhận dạng của các nút không có nhãn. Tắt theo mặc định.
- **Chỉ đọc chữ số trên phím bàn phím số**: đọc các phím bàn phím số của ứng dụng Điện thoại của Samsung và Google, kể cả trong cuộc gọi, chỉ bằng chữ số, chẳng hạn như "2" cho phím có nhãn "2 ABC". Tắt theo mặc định.

#### Thay đổi thứ tự chi tiết của mục {#verbosity-item-order}

**Độ chi tiết** > **Thứ tự chi tiết của mục** liệt kê **Trạng thái**, **Tên**, **Nội dung mô tả** và **Loại** theo thứ tự SandFly đọc. Mặc định là **Trạng thái, Tên, Nội dung mô tả, Loại**.

Để di chuyển một chi tiết, thực hiện một trong các thao tác sau:

- Chạm và giữ chi tiết đó, sau đó kéo lên hoặc xuống. Khi SandFly bật, nhấn đúp và giữ chi tiết đó, sau đó kéo.
- Dùng thao tác **Di chuyển lên**, **Di chuyển xuống**, **Di chuyển lên đầu**, **Di chuyển xuống cuối** và **Di chuyển lên trước…** của chi tiết đó. **Di chuyển lên trước…** liệt kê các chi tiết khác và di chuyển chi tiết đó lên ngay trước chi tiết bạn chọn.

SandFly thông báo vị trí của chi tiết khi bạn nhấc, di chuyển và thả chi tiết.

Thứ tự này cũng áp dụng cho các hàng có hộp kiểm hoặc nút chuyển không có văn bản riêng, mà SandFly đọc thành một chế độ điều khiển với văn bản của hàng làm tên, và cho các nút và thẻ có nhãn là một mục riêng bên trong.

**Nội dung mô tả** là văn bản của hàng, nút hoặc thẻ như vậy sau văn bản đầu tiên, chẳng hạn như phần tóm tắt bên dưới tiêu đề của một hàng cài đặt; văn bản đầu tiên là tên. Ví dụ: với **Tên, Trạng thái, Nội dung mô tả, Loại**, một nút chuyển trong phần cài đặt được đọc theo thứ tự tiêu đề, trạng thái, phần tóm tắt, sau đó là "nút chuyển". Các mục khác và các mục trên trang web được đọc với nội dung mô tả là một phần của tên.

### Văn bản và ký hiệu {#verbosity-text}

Nhóm **Văn bản và ký hiệu** đặt cách đọc văn bản, dấu câu, chữ cái viết hoa và biểu tượng cảm xúc:

- **Đọc dấu câu và ký hiệu**: **Tất cả** đọc mọi dấu câu và ký hiệu. **Hầu hết** đọc hầu hết ký hiệu, chẳng hạn như & và @, nhưng để công cụ chuyển văn bản sang lời nói xử lý các dấu câu thông dụng, chẳng hạn như dấu phẩy và dấu nháy đơn. **Một số**, tùy chọn mặc định, để công cụ chuyển văn bản sang lời nói xử lý dấu câu và ký hiệu. **Không có** bỏ dấu câu và ký hiệu khỏi lời nói, trừ ký tự được đọc riêng, chẳng hạn như khi di chuyển theo ký tự. Dấu nháy đơn và dấu gạch nối bên trong từ, dấu phân cách bên trong số và dấu câu kết thúc một từ được để công cụ chuyển văn bản sang lời nói xử lý. **Tìm hiểu thêm**, trong danh sách, mở trang web về các mức dấu câu.
- **Đọc ký hiệu làm thay đổi nghĩa**, hiển thị khi **Đọc dấu câu và ký hiệu** là **Không có**: để công cụ chuyển văn bản sang lời nói xử lý các ký hiệu sau: dấu cộng hoặc dấu trừ ngay trước một số, ký hiệu độ, phần trăm, phần nghìn và tiền tệ, và + − × ÷ = < > giữa các số. Tắt theo mặc định.
- **Đọc LaTeX dưới dạng toán học**: đọc LaTeX trong văn bản dưới dạng toán học, chẳng hạn như `$x^2$` thành "x bình phương". Bật theo mặc định. Xem [](#reading-math).
- **Chữ cái viết hoa**: việc SandFly thực hiện với chữ cái viết hoa: **Không làm gì cả**, **Nói “viết hoa”** (mặc định), **Thay đổi cao độ** hoặc **Phát âm thanh**. Với bất kỳ lựa chọn nào khác **Nói “viết hoa”**, SandFly gửi chữ cái viết hoa được đọc riêng đến công cụ chuyển văn bản sang lời nói dưới dạng chữ thường. **Đánh vần cụm từ được nói gần đây nhất** áp dụng cao độ hoặc âm thanh cho từng chữ cái viết hoa mà lệnh này đánh vần, và không áp dụng cho các chữ cái khác.
- **Biểu tượng cảm xúc**, **Đếm biểu tượng cảm xúc lặp lại** và **Sau tên biểu tượng cảm xúc**: xem [](#verbosity-emoji).
- **Đếm các ký hiệu lặp lại**: số lần một ký hiệu phải lặp lại để SandFly đọc số lượng thay cho từng ký hiệu: **Tắt**, **Từ 2 trở lên**, **Từ 3 trở lên**, **Từ 4 trở lên** (mặc định) hoặc **Từ 5 trở lên**.
- **Đọc định dạng văn bản** và **Lựa chọn định dạng văn bản**: xem [](#verbosity-text-formatting).

Chế độ điều khiển chức năng đọc **Đọc dấu câu và ký hiệu** và phím tắt **Luân phiên thay đổi mức dấu câu** thay đổi mức dấu câu. Để thay ký hiệu bằng từ của riêng bạn, dùng **Lời nói** > **Từ điển ký hiệu**. Xem [](#speech-symbol-dictionary).

#### Biểu tượng cảm xúc {#verbosity-emoji}

Một số công cụ chuyển văn bản sang lời nói đọc biểu tượng cảm xúc không chính xác, dùng tên riêng hoặc không đọc. **Độ chi tiết** > **Biểu tượng cảm xúc** chọn cách SandFly đọc biểu tượng cảm xúc:

- **Do công cụ chuyển văn bản sang lời nói đọc**: tùy chọn mặc định. Công cụ chuyển văn bản sang lời nói nhận biểu tượng cảm xúc ở dạng gốc.
- **Do SandFly đọc**: thay mỗi biểu tượng cảm xúc bằng tên của biểu tượng đó trong Unicode CLDR, theo ngôn ngữ được dùng để đọc văn bản: ngôn ngữ mà ứng dụng đánh dấu, mà SandFly phát hiện hoặc mà bạn chọn trong SandFly, nếu công cụ chuyển văn bản sang lời nói có giọng cho ngôn ngữ đó; nếu không, ngôn ngữ của công cụ chuyển văn bản sang lời nói. Màu da, gia đình, cờ hoặc phím số là một biểu tượng cảm xúc có một tên. Các biểu tượng cảm xúc mà SandFly không có tên được để công cụ chuyển văn bản sang lời nói xử lý, và biểu tượng cảm xúc không có tên trong ngôn ngữ đó được đọc bằng tiếng Anh.
- **Không đọc**: bỏ qua biểu tượng cảm xúc, trừ văn bản chỉ gồm biểu tượng cảm xúc, chẳng hạn như nút bày tỏ cảm xúc, vẫn được đọc tên.

Hai chế độ cài đặt khác phụ thuộc vào **Biểu tượng cảm xúc**:

- **Đếm biểu tượng cảm xúc lặp lại**: với **Do SandFly đọc**, đọc một biểu tượng cảm xúc lặp lại liên tiếp một lần kèm số lượng, chẳng hạn như "3 mặt cười toe toét". Chọn **Tắt** (mặc định), hoặc từ **Từ 2 trở lên** đến **Từ 6 trở lên**.
- **Sau tên biểu tượng cảm xúc**: nội dung theo sau mỗi biểu tượng cảm xúc. Không có sẵn với **Không đọc**.
  - **Không có gì**: tùy chọn mặc định.
  - **Đọc “biểu tượng cảm xúc”**: đọc "biểu tượng cảm xúc" sau mỗi biểu tượng cảm xúc, chẳng hạn như "mặt cười toe toét biểu tượng cảm xúc".
  - **Phát âm thanh**: phát âm thanh **Biểu tượng cảm xúc** sau mỗi biểu tượng cảm xúc, hoặc một lần sau các biểu tượng cảm xúc đứng liền nhau. Khi đó, biểu tượng cảm xúc được đọc thành các câu nói riêng, tách khỏi văn bản xung quanh. Một giao diện âm thanh có thể thay âm thanh này, và **Âm thanh và rung riêng lẻ** có thể tắt âm thanh này. Xem [](#sound-events).

Với **Do SandFly đọc**, di chuyển theo ký tự đọc tên toàn bộ biểu tượng cảm xúc một lần, và di chuyển theo từ dừng ở biểu tượng cảm xúc. Với **Không đọc**, di chuyển theo từ bỏ qua biểu tượng cảm xúc. Sao chép hoặc đánh vần cụm từ được nói gần đây nhất cho ra biểu tượng cảm xúc, không phải tên của biểu tượng.

Chế độ điều khiển chức năng đọc **Biểu tượng cảm xúc** và lệnh **Biểu tượng cảm xúc** thay đổi chế độ cài đặt này. Giọng nói và tốc độ đọc biểu tượng cảm xúc được đặt trong **Lời nói**. Xem [](#speech-emoji).

#### Định dạng văn bản {#verbosity-text-formatting}

**Độ chi tiết** > **Đọc định dạng văn bản** thông báo các thay đổi định dạng văn bản, chẳng hạn như in đậm và in nghiêng, khi SandFly đọc văn bản. Tùy chọn này tắt theo mặc định.

**Độ chi tiết** > **Lựa chọn định dạng văn bản** có sẵn khi **Đọc định dạng văn bản** bật. Mục này có:

- **Kiểu thông báo**: **Giọng nói và âm thanh** (mặc định), **Chỉ giọng nói** hoặc **Chỉ âm thanh**. Với giọng nói, SandFly đọc thông báo như "bắt đầu in đậm, dòng tiêu đề, kết thúc in đậm".
- **Thông báo về định dạng văn bản**: các định dạng cần thông báo. **In đậm**, **In nghiêng**, **Gạch chân**, **Gạch ngang chữ**, **Tên màu chữ**, **Cỡ chữ** và **Bộ phông chữ** bật theo mặc định. **Giá trị mã màu hex của chữ** tắt theo mặc định.

Chế độ điều khiển chức năng đọc và lệnh **Đọc định dạng văn bản** bật hoặc tắt chế độ cài đặt này. Lệnh **Mô tả định dạng văn bản**, trong nhóm lệnh **Đọc**, mô tả định dạng của văn bản được đặt tiêu điểm.

### Bảng {#verbosity-tables}

Nhóm **Bảng** chỉ áp dụng khi **Đọc thông tin lưới và bảng** bật:

- **Đọc số hàng và số cột**: đọc số hàng và số cột của ô trong bảng. Bật theo mặc định. Tắt tùy chọn này để chỉ nghe các tiêu đề có tên.
- **Đọc tiêu đề cột**: **Sau dữ liệu ô** (mặc định) đọc nội dung của ô, sau đó đọc tiêu đề hoặc số của hàng và cột. **Trước dữ liệu ô** đọc tiêu đề hoặc số trước, kèm "Tiêu đề cột" hoặc "Tiêu đề hàng" cho ô tiêu đề. Tùy chọn này áp dụng cho cả lưới lẫn bảng, nên một mục trong lưới ảnh đọc hàng và cột trước. **Không đọc** bỏ qua tiêu đề cột, và chỉ đọc số cột khi **Đọc số hàng và số cột** bật.

### Thông báo bằng lời nói {#verbosity-announcements}

Nhóm **Thông báo bằng lời nói** đặt những gì SandFly đọc khi có thay đổi:

- **Tên cửa sổ**: thời điểm SandFly đọc tên cửa sổ. **Luôn luôn** đọc tên khi cửa sổ mở ra và khi tiêu điểm di chuyển vào cửa sổ từ cửa sổ khác, trước mục đầu tiên. **Luôn luôn, dừng khi đến mục đầu tiên** (mặc định) cũng làm như vậy, nhưng mục đầu tiên được đặt tiêu điểm trong cửa sổ mới sẽ dừng việc đọc tên. **Chỉ khi một cửa sổ mở ra** không đọc tên khi tiêu điểm di chuyển vào cửa sổ. **Không bao giờ** không đọc tên cửa sổ nào.
- **Tên cửa sổ chỉ khi ứng dụng thay đổi**: tên cửa sổ không được đọc khi cửa sổ thuộc cùng ứng dụng với tên cửa sổ được đọc lần trước, chẳng hạn như khi di chuyển giữa các màn hình của cùng một ứng dụng.
- **Luôn đọc số mục trong danh sách**: đọc các mục đang hiển thị sau mỗi lần cuộn. Tắt theo mặc định. Khi tùy chọn này tắt, SandFly không đọc vị trí trong danh sách khi danh sách cuộn.
- **Đọc mục mới trong danh sách**: các danh sách mà SandFly đọc mục mới khi mục được thêm vào. Xem [](#reading-new-list-items).
- **Thông báo khi sạc đầy**: một lần khi pin đầy trong lúc bộ sạc đang kết nối, **Phát âm thanh** phát âm thanh **Đã sạc đầy** và **Đọc** đọc "Pin đã sạc đầy". Mặc định là **Tắt**.
- **Thông báo khi bắt đầu hoặc dừng sạc**: khi bộ sạc được kết nối hoặc ngắt kết nối, **Phát âm thanh** phát âm thanh **Đã bắt đầu sạc** hoặc **Đã dừng sạc**, và **Đọc** (mặc định) đọc "Đã bắt đầu sạc" hoặc "Đã dừng sạc" cùng mức pin. Không phát hoặc đọc gì trong cuộc gọi.
- **Mức pin**: đọc mức pin, dù đang sạc hay không, mỗi khi mức pin đạt bội số của 5% hoặc 10%, cứ mỗi 15 phút, 30 phút hoặc một giờ, hoặc, với **Ở các mức đã chọn**, mỗi khi mức pin đạt một trong các mức đã chọn trong **Các mức pin cần thông báo**. Không có gì được đọc khi màn hình tắt: mức pin đạt được hoặc khoảng thời gian kết thúc trong lúc màn hình tắt được đọc khi màn hình bật. Tắt theo mặc định.
- **Các mức pin cần thông báo**: hiển thị khi **Mức pin** là **Ở các mức đã chọn**. Các mức, từ 5% đến 95% theo bước 5%, mà tại đó mức pin được đọc, khi pin giảm và khi đang sạc. Theo mặc định, không có mức nào được chọn.
- **Giọng đọc mức pin**: giọng nói cho **Mức pin**: **Giọng nói cho thông báo**, **Giọng nói của SandFly** (mặc định) hoặc một hồ sơ giọng nói. Xem [](#notifications-voice).
- **Thông báo người gọi**: tần suất SandFly đọc người gọi khi một cuộc gọi điện thoại hoặc cuộc gọi của ứng dụng, chẳng hạn như cuộc gọi WhatsApp, bắt đầu đổ chuông. **Một lần** (mặc định) đọc khi thông báo cuộc gọi đến. **Hai lần**, **Ba lần**, **Bốn lần** và **Năm lần** đọc tổng cộng số lần đó, tính cả thông báo cuộc gọi. **Lặp lại khi đổ chuông** đọc lại trong khi cuộc gọi đổ chuông. Các lần lặp lại cách nhau 5 giây, sau mọi lời nói đang phát, và dừng khi cuộc gọi được trả lời, bị từ chối hoặc kết thúc. Đối với cuộc gọi của ứng dụng, việc lặp lại cần quyền truy cập thông báo cho SandFly. Xem [](#notifications-access). **Tắt** không đọc thông báo cuộc gọi, và lệnh **Đọc người gọi** đọc người gọi khi bạn yêu cầu. Xem [](#commands-calls).
- **Giọng nói cho người gọi**: giọng nói đọc người gọi: **Giọng nói của SandFly** (mặc định) hoặc một hồ sơ giọng nói. Chế độ cài đặt này áp dụng cho thông báo khi thông báo cuộc gọi đến, cho các lần lặp lại khi cuộc gọi đổ chuông và cho lệnh **Đọc người gọi**. Lời nói bị tắt hoặc tắt tiếng, bộ lọc lời nói, từ điển và nhật ký lời nói đều được áp dụng. Với **Giọng nói của SandFly**, trong khi hồ sơ đang đọc thông báo, và khi đó là hồ sơ SandFly dùng để đọc, **Đọc người gọi** được đọc bằng giọng đặt trong **Lời nói** > **Giọng cho phản hồi lệnh và chỉnh sửa văn bản**, còn thông báo và các lần lặp lại được đọc bằng giọng nói của SandFly. **Kênh âm thanh cho người gọi** áp dụng cho mọi giọng nói. Xem [](#speech-voice-profiles) và [](#speech-command-feedback).
- **Kênh âm thanh cho người gọi**: âm lượng đọc người gọi, bằng giọng nói của SandFly và bằng hồ sơ giọng nói: **Giống kênh âm thanh SandFly** (mặc định), hoặc âm lượng hỗ trợ tiếp cận, âm lượng nội dung nghe nhìn hoặc âm lượng chuông. Với âm lượng chuông, bạn nghe người gọi to bằng nhạc chuông, kể cả khi lời nói được đặt nhỏ; Android có thể tắt tiếng khi điện thoại ở chế độ im lặng hoặc rung. Chế độ cài đặt này cũng áp dụng khi giọng nói của SandFly đọc người gọi thay cho hồ sơ, chẳng hạn như khi hồ sơ đang đọc thông báo hoặc không khởi động kịp. Trong cuộc gọi, bao gồm **Đọc người gọi** và thông báo cuộc gọi đến trong lúc đang gọi, người gọi được đọc trên **Kênh âm thanh SandFly**.
- **Thông báo thời lượng cuộc gọi**: khi cuộc gọi điện thoại kết thúc, đọc thời lượng cuộc gọi, tính từ lúc cuộc gọi được trả lời hoặc được quay số. Cuộc gọi không được trả lời không được thông báo. Tắt theo mặc định.
- **Thông báo khi bàn phím hiện hoặc ẩn**: **Phát âm thanh** phát âm thanh **Bàn phím đã mở** và **Bàn phím đã đóng**; **Đọc** (mặc định) đọc "Đang hiển thị" và tên bàn phím, hoặc "Đã ẩn bàn phím".
- **Hiện bàn phím sẽ ngắt lời nói**: "Đang hiển thị" và tên bàn phím ngắt lời nói đang phát, chẳng hạn như nội dung mô tả của trường văn bản vừa được nhấn đúp, thay vì được đọc sau lời nói đó. "Đã ẩn bàn phím" không thay đổi. Có sẵn khi **Thông báo khi bàn phím hiện hoặc ẩn** được đặt thành **Đọc** hoặc **Phát âm thanh và đọc**. Tắt theo mặc định.
- **Thông báo kéo và thả**: khi một ứng dụng bắt đầu, thả hoặc huỷ thao tác kéo, **Phát âm thanh** phát âm thanh **Đã bắt đầu kéo**, **Đã thả mục được kéo** hoặc **Đã huỷ kéo**, và **Đọc** (mặc định) đọc "Đã bắt đầu kéo", "Đã thả mục được kéo" hoặc "Đã huỷ thao tác kéo". Chỉ các ứng dụng dùng tính năng kéo và thả của Android mới báo thao tác này, trên Android 12L trở lên.
- **Thông báo bật hoặc tắt chế độ duyệt**: khi chế độ duyệt web bật hoặc tắt, do **Chế độ duyệt web thông minh**, do **Bật hoặc tắt chế độ duyệt web** và khi Escape dừng chỉnh sửa một trường văn bản hoặc dừng dùng một thành phần điều khiển trong nội dung web. **Phát âm thanh** phát âm thanh **Bật chế độ duyệt** và **Tắt chế độ duyệt**; **Đọc** (mặc định) đọc "Chế độ duyệt web đang bật" và "Chế độ duyệt web đang tắt". Xem [](#keyboards-browse-mode).
- **Bật và tắt màn hình**: những gì SandFly đọc khi màn hình tắt hoặc bật và khi điện thoại được mở khoá. Xem [](#verbosity-screen-on-off).
- **Định dạng thời gian**: **Dùng định dạng thời gian trên thiết bị** (mặc định), **12 giờ** hoặc **24 giờ**, cho thời gian SandFly đọc.
- **Đọc cả giây khi đọc giờ**: tắt theo mặc định.
- **Đọc cả giây khi màn hình bật**: khi **Đọc cả giây khi đọc giờ** bật, đọc cả giây trong thời gian được đọc khi màn hình bật. Bật theo mặc định.
- **Đọc trạng thái**: các mục của lệnh **Đọc trạng thái**. Xem [](#verbosity-status-readout).

**Thông báo khi sạc đầy**, **Thông báo khi bắt đầu hoặc dừng sạc**, **Thông báo khi bàn phím hiện hoặc ẩn**, **Thông báo kéo và thả** và **Thông báo bật hoặc tắt chế độ duyệt** còn có **Phát âm thanh và đọc**, tuỳ chọn này phát âm thanh và đọc thông báo. Với **Phát âm thanh**, thông báo cũng được đọc khi âm thanh của thông báo không phát: khi **Phản hồi bằng âm thanh** tắt, khi âm thanh bị tắt trong **Âm thanh và rung riêng lẻ**, hoặc khi chủ đề âm thanh không có tệp cho âm thanh đó.

Trong **Đọc ngày và giờ hiện tại** là các chế độ cài đặt của lệnh có tên đó:

- **Văn bản trước giờ** và **Văn bản sau giờ**: văn bản SandFly đọc trước và sau giờ và ngày, chẳng hạn như "Bây giờ là". Theo mặc định để trống.
- **Âm thanh**: âm thanh phát cùng giờ và ngày: **Không có** (mặc định) hoặc một trong các âm thanh được liệt kê trong **Âm thanh và kiểu rung** > **Âm thanh và rung riêng lẻ**. Chọn một âm thanh sẽ phát âm thanh đó. Chủ đề âm thanh và nút chuyển của âm thanh đó tại đó được áp dụng.

#### Bật và tắt màn hình {#verbosity-screen-on-off}

**Độ chi tiết** > **Bật và tắt màn hình** có ba nhóm: **Khi màn hình tắt**, **Khi màn hình bật** và **Khi mở khoá điện thoại**. Trên điện thoại nắp gập, đánh thức màn hình ngoài được tính là màn hình bật, và mở điện thoại ngay sau đó không đọc lại. Mỗi nhóm có cùng các mục, trừ các mục đầu tiên và **Tiện ích của ứng dụng**:

- **Màn hình tắt**: chỉ trong **Khi màn hình tắt**. **Phát âm thanh** phát âm thanh **Màn hình tắt**; **Đọc** (mặc định) đọc "Màn hình tắt".
- **Chế độ chuông**: chỉ trong **Khi màn hình tắt**. Đọc khi chuông được đặt ở chế độ rung hoặc im lặng. Bật theo mặc định.
- **Đã mở khoá thiết bị**: chỉ trong **Khi mở khoá điện thoại**. **Phát âm thanh** phát âm thanh **Mở khoá**, âm thanh chỉ có trong chủ đề âm thanh; **Đọc** (mặc định) đọc "Đã mở khóa thiết bị".
- **Giờ**: bật theo mặc định khi màn hình bật, tắt đối với hai nhóm còn lại.
- **Số lượng thông báo**: bật theo mặc định khi màn hình bật, tắt đối với hai nhóm còn lại.
- **Pin**: **Tắt** (mặc định), **Luôn luôn** hoặc **Chỉ khi đang sạc**.
- **Pin yếu**: đọc mức pin khi mức pin thấp hơn một mức: **Tắt** (mặc định), hoặc **Dưới 10%**, **Dưới 15%**, **Dưới 20%**, **Dưới 30%** hoặc **Dưới 50%**.
- **Màn hình bị ẩn**: chỉ khi màn hình bị ẩn. Tắt theo mặc định. Xem [](#display).
- **Wi-Fi**: tên mạng và cường độ tín hiệu. Tắt theo mặc định.
- **Mạng di động**: nhà mạng, loại mạng và cường độ tín hiệu. Tắt theo mặc định.
- **Chuông và Không làm phiền**: chỉ khi chuông không ở chế độ đổ chuông, hoặc khi bật Không làm phiền. Tắt theo mặc định.
- **Chế độ trên máy bay**: chỉ khi bật chế độ trên máy bay. Tắt theo mặc định.
- **Tiện ích của ứng dụng**: chỉ trong **Khi màn hình bật**, sau các mục khác, kể cả trên màn hình khoá. Đọc các tiện ích được chọn trong **Độ chi tiết** > **Đọc trạng thái** > **Tiện ích trong Đọc trạng thái**, mỗi tiện ích cùng tên của nó, với văn bản mà ứng dụng đã cung cấp gần nhất; SandFly không thể khiến ứng dụng cập nhật tiện ích. Khi một tiện ích có danh sách do ứng dụng tải, các tiện ích được đọc sau phần còn lại của thông báo, trong vòng 2,5 giây. Tắt theo mặc định. Xem [](#reading-app-widgets).

**Màn hình tắt** và **Đã mở khoá thiết bị** còn có **Phát âm thanh và đọc**, tuỳ chọn này phát âm thanh và đọc "Màn hình tắt" hoặc "Đã mở khóa thiết bị". Với **Phát âm thanh** cho **Màn hình tắt** hoặc **Đã mở khoá thiết bị**, "Màn hình tắt" hoặc "Đã mở khóa thiết bị" cũng được đọc khi âm thanh không phát: khi **Phản hồi bằng âm thanh** tắt, khi âm thanh bị tắt trong **Âm thanh và rung riêng lẻ**, hoặc khi chủ đề âm thanh không có tệp cho âm thanh đó.

**Đọc khi đang phát nội dung nghe nhìn**, phía trên các nhóm, đọc thông báo tắt màn hình và mở khoá khi nội dung nghe nhìn đang phát. Tắt theo mặc định. Thông báo bật màn hình luôn được đọc khi nội dung nghe nhìn đang phát.

#### Đọc trạng thái {#verbosity-status-readout}

**Độ chi tiết** > **Đọc trạng thái** liệt kê các mục mà lệnh **Đọc trạng thái** đọc, theo thứ tự: **Thời gian**, **Thứ trong tuần**, **Ngày**, **Số tuần**, **Pin**, **Wi-Fi**, **Mạng di động**, **Mạng dữ liệu**, **Chuông và Không làm phiền**, **Chế độ trên máy bay**, **Màn hình bị ẩn** và **Tiện ích của ứng dụng**. **Thứ trong tuần**, **Ngày**, **Số tuần**, **Mạng dữ liệu** và **Tiện ích của ứng dụng** tắt theo mặc định; các mục khác bật. **Số tuần** theo quy tắc tính tuần của ngôn ngữ và khu vực trên thiết bị, chẳng hạn như tuần ISO ở hầu hết châu Âu. **Mạng dữ liệu** nêu tên mạng mà Android dùng để gửi dữ liệu, chẳng hạn như "Dữ liệu qua dữ liệu di động" khi Wi-Fi cũng đang kết nối; khi dùng VPN, nêu mạng bên dưới VPN. Các mục ở trạng thái thông thường, chẳng hạn như chuông khi đang ở chế độ đổ chuông, được bỏ qua.

**Tiện ích của ứng dụng** đọc các tiện ích được thêm trong **Tiện ích của ứng dụng** trong phần cài đặt SandFly, mỗi tiện ích cùng tên của nó, chẳng hạn như "Xe buýt: 12:05". Khi mục này bật, hoặc **Tiện ích của ứng dụng** trong **Bật và tắt màn hình** > **Khi màn hình bật** bật, **Tiện ích trong Đọc trạng thái**, ngay sau mục này, chọn các tiện ích mà cả hai mục đọc; tất cả được chọn cho đến khi bạn thay đổi. **Đọc trạng thái** chờ các tiện ích, tối đa 2,5 giây với tiện ích có danh sách do ứng dụng tải. Xem [](#reading-app-widgets).

- Để tắt hoặc bật một mục, chọn mục đó.
- Để thay đổi thứ tự, dùng thao tác **Di chuyển lên**, **Di chuyển xuống**, **Di chuyển lên đầu**, **Di chuyển xuống cuối** và **Di chuyển lên trước…** của một mục. **Di chuyển lên trước…** liệt kê các mục khác và di chuyển mục đó lên ngay trước mục bạn chọn.

**Đọc trạng thái** không xuất hiện trên TV.

### Ứng dụng có lời nói riêng {#verbosity-own-speech}

Một số ứng dụng và bàn phím tự đọc, chẳng hạn như trợ lý đọc câu trả lời trong khi di chuyển tiêu điểm hỗ trợ tiếp cận đến từng đoạn văn bản mới, hoặc bàn phím đọc các phím. Nhóm **Ứng dụng có lời nói riêng** bỏ lời nói của SandFly đối với các ứng dụng đó, để cùng một văn bản không bị đọc hai lần. Chỉ lời nói bị bỏ qua: tiêu điểm vẫn di chuyển, âm thanh và rung vẫn phát. Các màn hình SandFly luôn được đọc.

- **Chỉ đọc tiêu điểm do người dùng di chuyển**: **Tắt** (mặc định), **Trong mọi ứng dụng** hoặc **Trong ứng dụng đã chọn**. Khi tùy chọn này áp dụng, SandFly đọc tiêu điểm mà bạn di chuyển bằng thao tác chạm, cử chỉ, phím, màn hình chữ nổi, lệnh hoặc macro. SandFly không đọc tiêu điểm do ứng dụng hoặc tập lệnh di chuyển, thông báo bằng lời nói của ứng dụng, thay đổi vùng trực tiếp, tên cửa sổ hoặc thông báo thay đổi cửa sổ. Tiêu điểm mà SandFly di chuyển sau khi cửa sổ thay đổi, sau khi cuộn, hoặc để theo tiêu điểm nhập được tính là do ứng dụng di chuyển.
- **Ứng dụng đã chọn**: các ứng dụng cho **Trong ứng dụng đã chọn**. Chỉ có sẵn khi **Chỉ đọc tiêu điểm do người dùng di chuyển** là **Trong ứng dụng đã chọn**. Chọn **Thêm ứng dụng** để thêm một ứng dụng, và chọn một ứng dụng để xoá ứng dụng đó.
- **Chỉ đọc tiêu điểm do người dùng di chuyển khi trợ lý hoặc cuộc gọi đang phát âm thanh**: làm tương tự trong mọi ứng dụng khi một ứng dụng khác phát âm thanh dưới dạng trợ lý hoặc cuộc gọi, và khi cửa sổ trợ lý, chẳng hạn như Gemini trên một ứng dụng hoặc trên màn hình khoá, đang hiển thị. Màn hình của ứng dụng trợ lý mặc định, chẳng hạn như Gemini trong ứng dụng Google, được tính khi hiển thị trên màn hình khoá, và khi đã mở khoá thì chỉ được tính khi đó là cửa sổ đang hoạt động và một ứng dụng đang ghi âm. Khi đó, nội dung đọc khi bật màn hình và khi mở khoá cũng bị bỏ qua, và lời nói dừng khi cửa sổ trợ lý mở ra. Tiêu điểm mà bạn di chuyển vẫn được đọc. Tắt theo mặc định.
- **Bàn phím có lời nói riêng**: khi một bàn phím trong danh sách này hiển thị, SandFly không đọc các phím, văn bản được nhập hoặc xoá, hay con trỏ di chuyển trong trường chỉnh sửa. Cử chỉ và lệnh vẫn hoạt động, và việc di chuyển qua văn bản bằng chế độ điều khiển chức năng đọc vẫn được đọc. Chọn **Thêm bàn phím** để thêm một bàn phím.

SandFly không bao giờ đọc thông báo bằng lời nói, thay đổi vùng trực tiếp, thay đổi cửa sổ, thông báo ngắn hoặc thông báo của com.oplus.viewtalk, một dịch vụ hỗ trợ tiếp cận trên điện thoại realme và OPPO gửi nội dung mô tả hình ảnh như "Hình ảnh có thể chứa…".

Chế độ điều khiển chức năng đọc **Chỉ đọc tiêu điểm do người dùng di chuyển** thay đổi chế độ cài đặt đầu tiên. Lệnh tương ứng tắt chế độ cài đặt này, hoặc bật lại với **Trong ứng dụng đã chọn** khi có ứng dụng đã chọn và với **Trong mọi ứng dụng** trong các trường hợp khác. Chế độ điều khiển chức năng đọc này không có trong danh sách chế độ điều khiển chức năng đọc theo mặc định. Xem [](#commands).

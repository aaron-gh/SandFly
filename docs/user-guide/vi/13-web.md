## Trang web và phần tử {#web}

Nội dung web là một trang trong trình duyệt, chẳng hạn như Chrome, hoặc một chế độ xem web bên trong ứng dụng. SandFly đọc nội dung web bằng các cử chỉ giống như trên các màn hình khác, và bổ sung các cách di chuyển theo phần tử: theo tiêu đề, đường liên kết, mốc, thành phần điều khiển của biểu mẫu, danh sách hoặc bảng. Các cách di chuyển theo phần tử này cũng hoạt động trong ứng dụng.

Để biết cách di chuyển theo mục, chế độ điều khiển chức năng đọc và đọc liên tục, xem [](#reading). Phím tắt cho trang web, bao gồm phím tắt một phím của chế độ duyệt web, được mô tả trong [](#keyboards).

### Đọc trang web {#web-read}

- Vuốt sang phải hoặc sang trái để di chuyển đến mục tiếp theo hoặc mục trước của trang. Vuốt qua mục cuối cùng của trang sẽ chuyển đến các mục sau nội dung web, chẳng hạn như thanh công cụ của trình duyệt.
- Chạm vào màn hình để đọc mục dưới ngón tay.
- Để đọc toàn bộ trang, dùng **Đọc từ trên cùng** hoặc **Đọc từ mục được đặt tiêu điểm**. Xem [](#reading-continuous).

SandFly lấy mục tiếp theo và mục trước từ các mục của trang, theo thứ tự trong trang, và chỉ yêu cầu trang cung cấp mục tiếp theo khi cần, để không bỏ qua các mục của trang vừa mở.

Khi tiêu điểm di chuyển đến một mục nằm ngoài phần đang hiển thị của trang, SandFly cuộn mục đó vào vùng hiển thị.

Khi bạn tự cuộn trang, bằng hai ngón tay hoặc bằng lệnh cuộn, và mục được đặt tiêu điểm cuộn ra khỏi vùng hiển thị, SandFly di chuyển tiêu điểm đến mục đầu tiên trong vùng hiển thị, hoặc đến mục cuối cùng trong vùng hiển thị khi bạn cuộn ngược lại. Khi trang thay đổi hoặc tải lại và mục được đặt tiêu điểm biến mất, SandFly đặt tiêu điểm vào mục hiện ở vị trí đó.

Cách đọc một số phần tử:

- Một mốc, chẳng hạn như điều hướng hoặc nội dung chính, được đọc theo loại và tên, không đọc toàn bộ nội dung bên trong.
- Hộp đánh dấu và nút chọn được đọc cùng với nhãn.
- Khi trang di chuyển tiêu điểm đến một phần tử như bài đăng, như Mastodon làm với phím J và K, SandFly đọc văn bản của các đường liên kết trong phần tử đó, chẳng hạn như tác giả, thời gian và hashtag, nhưng không đọc các nút. Khoảng trắng giữa các đường liên kết không được đọc.
- Một phương trình trong MathML là một mục, được đọc dưới dạng toán, chẳng hạn như "x bình phương cộng 1 bằng 0, toán". Để di chuyển qua các phần của phương trình, dùng **Khám phá công thức toán**. Xem [](#reading-math).
- Một biểu đồ có các điểm được gắn nhãn bằng giá trị, như biểu đồ Highcharts, có thể được đọc từng điểm bằng **Khám phá biểu đồ**. Xem [](#reading-charts).

Lưu ý: Một số công cụ chuyển văn bản thành lời nói, chẳng hạn như Gryphon, chỉ dừng giữa các đoạn văn bản mà công cụ nhận được. Nếu lời nói của mục tiếp theo bắt đầu muộn sau khi bạn vuốt khỏi một đoạn văn dài, hãy bật **Lời nói** > **Gửi văn bản dài theo từng câu**. Xem [](#speech-pronunciation).

### Di chuyển theo phần tử {#web-elements}

Để di chuyển theo một loại phần tử, chọn chế độ điều khiển chức năng đọc của loại đó, sau đó vuốt xuống để đến phần tử tiếp theo và vuốt lên để đến phần tử trước. Khi không còn phần tử nào thuộc loại đó, SandFly đọc, ví dụ, "Không có tiêu đề tiếp theo".

Các chế độ điều khiển chức năng đọc sau bật theo mặc định:

- **Đầu đề**: tiêu đề ở mọi cấp.
- **Đường liên kết**: đường liên kết.
- **Các thành phần điều khiển**: các mục bạn có thể dùng, chẳng hạn như nút, hộp đánh dấu và trường văn bản.

Bạn có thể thêm các chế độ điều khiển chức năng đọc sau trên màn hình **Chế độ điều khiển chức năng đọc**, trong **Di chuyển theo phần tử** và **Cấp độ tiêu đề**:

- **Địa danh**: các mốc, chẳng hạn như "main" hoặc "navigation".
- **Nút**
- **Hộp đánh dấu**
- **Nút chọn**
- **Trường chỉnh sửa**
- **Hộp kết hợp**: hộp kết hợp, chẳng hạn như trình đơn thả xuống.
- **Mục có thể làm tâm điểm**: các mục có thể nhận tiêu điểm nhập.
- **Hình ảnh và video**
- **Danh sách**
- **Mục trong danh sách**
- **Bảng**
- **Đường liên kết đã truy cập**: đường liên kết đến các trang bạn đã mở.
- **Đường liên kết chưa truy cập**: đường liên kết đến các trang bạn chưa mở.
- **Tiêu đề 1** đến **Tiêu đề 6**: tiêu đề ở một cấp.

Để thêm chế độ điều khiển chức năng đọc, xem [](#commands). Để chọn chế độ điều khiển chức năng đọc, xem [](#reading-controls).

Bạn cũng có thể di chuyển theo phần tử mà không cần đổi chế độ điều khiển chức năng đọc: gán cử chỉ cho các lệnh trong danh mục **Di chuyển theo phần tử**, chẳng hạn như **Tiêu đề tiếp theo**, **Tiêu đề trước** và **Tiêu đề 1 tiếp theo**. Xem [](#gestures). Trên bàn phím vật lý, mỗi phần tử có một phím tắt; xem [](#keyboards).

Lệnh **Cách di chuyển**, có thể thêm vào Trình đơn SandFly, liệt kê các kiểu di chuyển để chọn, chẳng hạn như ký tự, tiêu đề hoặc mốc. Khi lệnh này có trong Trình đơn SandFly, **Chỉnh sửa cách di chuyển**, bên dưới lệnh trên màn hình **Trình đơn SandFly**, chọn các kiểu mà lệnh liệt kê. Xem [](#commands).

#### Phần tử trong ứng dụng {#web-elements-in-apps}

Mọi chế độ điều khiển chức năng đọc, cử chỉ và phím tắt theo phần tử cũng hoạt động trong ứng dụng, để một bộ lệnh di chuyển được qua cả trang web và ứng dụng. Trong ứng dụng, các phần tử là:

| Phần tử | Trong ứng dụng |
| --- | --- |
| Đầu đề, và Tiêu đề 1 đến Tiêu đề 6 | Các mục mà ứng dụng đánh dấu là tiêu đề. Ứng dụng không báo cấp tiêu đề, nên mỗi cấp di chuyển qua mọi tiêu đề. |
| Đường liên kết | Đường liên kết trong văn bản. |
| Các thành phần điều khiển | Nút, hộp đánh dấu, nút chuyển, trường văn bản, thanh trượt và các mục khác bạn có thể dùng. |
| Địa danh | Thanh công cụ, thanh thẻ, thanh điều hướng và thanh tìm kiếm, ngăn có tiêu đề và vùng chứa có tiêu đề. |
| Nút | Nút, nút hình ảnh và nút hành động nổi. |
| Hộp đánh dấu | Hộp đánh dấu, nút chuyển và nút bật/tắt. |
| Nút chọn | Nút chọn. |
| Trường chỉnh sửa | Trường văn bản. |
| Hộp kết hợp | Danh sách thả xuống. |
| Mục có thể làm tâm điểm | Các mục có thể nhận tiêu điểm nhập. |
| Hình ảnh và video | Hình ảnh, kể cả hình ảnh bạn có thể kích hoạt. |
| Danh sách | Danh sách và tập hợp không phải bảng. |
| Mục trong danh sách | Các hàng của danh sách đang có tiêu điểm. Xem [](#reading-lists-tables). |
| Bảng | Bảng và lưới có hàng và cột. |
| Đường liên kết đã truy cập | Không có. Ứng dụng không báo đường liên kết đã truy cập, nên SandFly đọc "Không có đường liên kết đã truy cập tiếp theo". |
| Đường liên kết chưa truy cập | Mọi đường liên kết. |

Khi phần tử tiếp theo nằm ngoài màn hình, SandFly cuộn danh sách chứa phần tử đó, tối đa 10 lần.

**Chế độ điều khiển chức năng đọc** > **Chỉ dùng Đường liên kết và Chế độ điều khiển trong nội dung web**, tắt theo mặc định, bỏ chế độ điều khiển chức năng đọc **Đường liên kết** và **Các thành phần điều khiển** khỏi danh sách khi bạn ở ngoài nội dung web. Cử chỉ và phím tắt vẫn hoạt động ở mọi nơi.

Khi tính năng nhận dạng màn hình của SandFly Pro thêm phần tử cho một ứng dụng không báo các phần tử đó, các phần tử đó được đọc, tìm thấy bằng cách chạm và di chuyển đến như các mục của ứng dụng. Xem [](#pro).

### Bảng trên trang web {#web-tables}

Trên trang web, chế độ điều khiển chức năng đọc **Bảng** di chuyển từ bảng này sang bảng khác. Bên trong bảng, các chế độ điều khiển chức năng đọc **Hàng và cột**, **Hàng** và **Cột** di chuyển giữa các ô, như trong ứng dụng. Xem [](#reading-tables).

Bàn phím vật lý có thêm các lệnh cho bảng, trong danh mục **Bảng**, chẳng hạn như di chuyển đến đầu hoặc cuối hàng, cột hoặc bảng, và đọc tiêu đề hàng hoặc tiêu đề cột. Xem [](#keyboards).

### Thao tác trên trang web {#web-actions}

Khi **Chế độ điều khiển chức năng đọc** > **Tự động đổi chế độ điều khiển chức năng đọc** bật, SandFly chọn chế độ điều khiển chức năng đọc **Thao tác** khi tiêu điểm di chuyển đến một mục có thao tác. Trên trang web, SandFly chỉ chọn chế độ này trên các mục có thao tác riêng, không chọn trên văn bản hoặc trên đường liên kết bên trong văn bản, để chế độ điều khiển chức năng đọc bạn đã chọn, chẳng hạn như **Đầu đề**, vẫn được chọn trong khi bạn đọc. Ở mục tiếp theo không có thao tác, SandFly chọn lại chế độ điều khiển chức năng đọc trước đó. Khi **Thao tác** được chọn tự động và không có gì cho mục được đặt tiêu điểm, vuốt lên hoặc xuống sẽ dùng chế độ điều khiển chức năng đọc mà **Thao tác** đã thay thế.

### Chế độ duyệt web {#web-browse-mode}

Chế độ duyệt web thay đổi chức năng của các phím trên bàn phím vật lý và các lệnh của màn hình chữ nổi. Khi chế độ duyệt web bật, các phím đơn di chuyển theo phần tử, chẳng hạn như H để đến tiêu đề tiếp theo, thay vì được chuyển đến trang. Khi chế độ duyệt web tắt, các phím được chuyển đến trang, để nhập vào trường văn bản và để dùng các thành phần điều khiển dùng phím mũi tên. SandFly đọc "Chế độ duyệt web đang bật" hoặc "Chế độ duyệt web đang tắt" khi chế độ này thay đổi. **Độ chi tiết** > **Thông báo bật hoặc tắt chế độ duyệt** đặt thành **Phát âm thanh** để phát âm thanh thay vào đó, **Phát âm thanh và đọc** để có cả hai, hoặc **Tắt**.

Để bật hoặc tắt chế độ duyệt web, dùng lệnh **Bật hoặc tắt chế độ duyệt web**, trong danh mục **Web**. Bạn có thể gán lệnh này cho một cử chỉ. Mỗi sơ đồ phím cũng có một phím tắt cho lệnh này. Xem [](#keyboards).

Trong chế độ duyệt web, phím tìm kiếm nhanh cùng với một chữ cái hoặc chữ số sẽ di chuyển đến mục tiếp theo bắt đầu bằng chữ cái hoặc chữ số đó. **Phím tắt** > **Tìm kiếm nhanh** > **Phím tìm kiếm nhanh** chọn phím; phím này tắt theo mặc định. Xem [](#keyboards-fast-search).

Các chế độ cài đặt sau nằm trên màn hình **Điều hướng**:

- **Chế độ duyệt web thông minh**: bật hoặc tắt chế độ duyệt web cho mục được đặt tiêu điểm. Bật theo mặc định. SandFly bật chế độ duyệt web khi tiêu điểm di chuyển đến một mục trong nội dung web, và tắt chế độ này trên trường văn bản và trên các thành phần điều khiển dùng phím mũi tên, chẳng hạn như thanh trượt, hộp danh sách, thanh trình đơn, trình đơn, chế độ xem dạng cây, lưới, hộp kết hợp và nút xoay. Khi một lệnh bàn phím di chuyển tiêu điểm SandFly đến một trong các mục này, tiêu điểm nhập cũng di chuyển đến đó. Khi **Phím tắt** > **Hoạt động của sơ đồ bàn phím** > **Bắt đầu chỉnh sửa trường văn bản** là **Khi nhấn Tab hoặc kích hoạt** hoặc **Khi kích hoạt**, hoặc khi điều hướng bằng phím mũi tên đang bật, một trường văn bản được đến bằng bàn phím không nhận tiêu điểm nhập, và chế độ duyệt web vẫn bật cho đến khi bạn kích hoạt trường hoặc nhập vào trường; xem [](#keyboards-text-field-editing). Khi bạn tự tắt chế độ duyệt web trong nội dung web, việc di chuyển tiêu điểm trong nội dung web không bật lại chế độ này. Chế độ duyệt web cũng tắt khi tiêu điểm nhập di chuyển đến một trường văn bản hoặc thanh trượt trong ứng dụng.
- **Ghi nhớ chế độ duyệt trong từng ứng dụng**: SandFly giữ chế độ duyệt web theo lần bật hoặc tắt gần nhất của bạn trong từng ứng dụng. Trong ứng dụng mà bạn chưa bật hoặc tắt chế độ này, chế độ duyệt web tắt, trừ khi **Chế độ duyệt web thông minh** bật chế độ này trong nội dung web. Tắt theo mặc định.

### Danh sách phần tử và địa chỉ {#web-lists}

Với bàn phím vật lý, các lệnh sau trong danh mục **Web** liệt kê các phần tử của trang:

- **Hiện danh sách tiêu đề**
- **Hiện danh sách điểm mốc**
- **Hiện danh sách đường liên kết**
- **Hiện danh sách nút điều khiển**
- **Hiện danh sách bảng**

Mỗi lệnh mở tính năng tìm kiếm trên màn hình với danh sách một loại phần tử. Chọn một phần tử để di chuyển tiêu điểm đến phần tử đó. Ngoài nội dung web, danh sách đường liên kết có từng đường liên kết trong văn bản của một mục, chẳng hạn như các đường liên kết trong một tin nhắn trò chuyện, được liệt kê theo văn bản của đường liên kết. Chọn một đường liên kết sẽ di chuyển tiêu điểm đến mục đó và mở đường liên kết. Một mục có toàn bộ văn bản là một đường liên kết được liệt kê là mục đó. Khi có bàn phím vật lý được kết nối, tính năng tìm kiếm trên màn hình cũng có các nút **Tất cả**, **Tiêu đề**, **Mốc**, **Đường liên kết**, **Các chế độ kiểm soát** và **Bảng**, mỗi nút hiển thị một loại phần tử. Xem [](#reading-search).

**Đọc URL** đọc địa chỉ của đường liên kết được đặt tiêu điểm, và **Đọc URL trang web** đọc địa chỉ của trang. Cả hai đều là lệnh bàn phím. Xem [](#keyboards).

Để tìm địa chỉ web, địa chỉ email và số điện thoại được viết trong văn bản của một mục, dùng chế độ điều khiển chức năng đọc **Địa chỉ và số**. Xem [](#reading-addresses).

### Chế độ cài đặt cho nội dung web {#web-settings}

- **Điều hướng** > **Chế độ duyệt web thông minh** và **Ghi nhớ chế độ duyệt trong từng ứng dụng**: Xem [](#web-browse-mode).
- **Chế độ điều khiển chức năng đọc** > **Chỉ dùng Đường liên kết và Chế độ điều khiển trong nội dung web**: Xem [](#web-elements-in-apps).
- **Chế độ điều khiển chức năng đọc** > **Tự động đổi chế độ điều khiển chức năng đọc**: Xem [](#web-actions).
- Một hồ sơ cài đặt có thể được dùng tự động khi tiêu điểm ở trong nội dung web, ví dụ để đặt tốc độ lời nói khác cho trang web. Xem [](#profiles).

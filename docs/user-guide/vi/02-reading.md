## Khám phá và đọc màn hình {#reading}

SandFly đọc mục có tiêu điểm SandFly. Bạn di chuyển tiêu điểm bằng cách chạm vào màn hình, vuốt, dùng bàn phím hoặc màn hình chữ nổi, và SandFly đọc từng mục mà tiêu điểm di chuyển đến. Chương này mô tả cách di chuyển trên màn hình, đọc văn bản theo từng phần, đọc liên tục và cuộn, đồng thời liệt kê các chế độ cài đặt trên màn hình **Điều hướng**.

Các cử chỉ trong chương này là cử chỉ của bố cục cử chỉ mặc định, **Cử chỉ SandFly**. Khi **Cử chỉ** > **Bố cục cử chỉ** được đặt thành **Cử chỉ VoiceOver**, một số cử chỉ khác đi. Để xem mọi cử chỉ mặc định, xem [](#appendix-gestures). Để thay đổi cử chỉ, xem [](#gestures).

### Tiêu điểm SandFly {#reading-focus}

Tiêu điểm SandFly là mục mà SandFly đọc và thao tác trên đó. Một hình chữ nhật trên màn hình cho biết vị trí của tiêu điểm. Để thay đổi giao diện của hình chữ nhật này, xem [](#display).

Tiêu điểm SandFly tách biệt với tiêu điểm nhập, tức là mục nhận văn bản nhập từ bàn phím. Trường văn bản và một số nội dung web có thể có tiêu điểm nhập trong khi tiêu điểm SandFly ở chỗ khác.

Một mục có thể là nút, dòng văn bản, hàng trong danh sách, hình ảnh hoặc bất kỳ thứ gì khác mà ứng dụng hiển thị. Ứng dụng quyết định cách chia màn hình thành các mục. Khi một mục chứa văn bản khác, SandFly đọc toàn bộ thành một mục, trừ khi **Điều hướng** > **Đặt tiêu điểm riêng cho văn bản bên trong mục** đang bật. Xem [](#reading-navigation-settings).

### Khám phá bằng cách chạm {#reading-explore}

Chạm vào màn hình và di chuyển ngón tay. SandFly đặt tiêu điểm vào mục dưới ngón tay và đọc mục đó. Khi ngón tay di chuyển qua vùng trống của màn hình, SandFly phát một âm thanh.

Sau khi bạn chạm vào màn hình, SandFly chờ một khoảng thời gian ngắn để phân biệt cử chỉ với thao tác chạm, rồi mới đặt tiêu điểm vào mục dưới ngón tay. Để thay đổi thời gian chờ này, chuyển đến **Chạm** > **Độ trễ tiêu điểm**. Giá trị mặc định là 0,1 giây. Các chế độ cài đặt chạm được mô tả trong [](#touch).

- Chạm vào khoảng giữa các biểu tượng trên màn hình chính không đọc số trang, chẳng hạn như "Màn hình chính 1 trên 2". Vuốt vẫn đến được mục này.
- Cửa sổ hình trong hình, chẳng hạn như video phát trên màn hình chính, là một mục, được đặt tên theo ứng dụng và "hình trong hình". Các nút điều khiển trong cửa sổ là thao tác của mục đó. Thao tác chạm vẫn đến được từng nút điều khiển.

### Di chuyển giữa các mục {#reading-move}

- Để di chuyển đến mục tiếp theo, vuốt sang phải.
- Để di chuyển đến mục trước, vuốt sang trái.

Các mục được đọc theo thứ tự mà ứng dụng cung cấp, thường là từ trên cùng bên trái đến dưới cùng bên phải. Khi mục tiếp theo trong danh sách nằm ngoài màn hình, SandFly cuộn danh sách. Xem [](#reading-scroll).

Thao tác vuốt không di chuyển vào thanh trạng thái hoặc thanh điều hướng. Bạn đến các thanh này bằng cách chạm, hoặc bằng chế độ điều khiển chức năng đọc **Cửa sổ**. Thao tác vuốt từ ứng dụng không di chuyển vào bàn phím trên màn hình. Xem [](#typing).

Ở cuối màn hình, thao tác vuốt qua mục cuối cùng dừng tại đó và phát một âm thanh. Lần vuốt tiếp theo chuyển đến mục đầu tiên. Để thay đổi điều này, xem [](#reading-wrap).

Các lệnh sau di chuyển đến đầu và cuối màn hình. Theo mặc định, các lệnh này không có cử chỉ:

- **Đặt tiêu điểm vào mục đầu tiên trên màn hình**
- **Đặt tiêu điểm vào mục cuối cùng trên màn hình**

Để chỉ định cử chỉ hoặc phím tắt cho một lệnh, xem [](#commands).

#### Quay vòng {#reading-wrap}

Khi **Điều hướng** > **Quay vòng** bật (mặc định), thao tác vuốt qua mục cuối cùng chuyển đến mục đầu tiên, và thao tác vuốt qua mục đầu tiên chuyển đến mục cuối cùng.

- **Điều hướng** > **Dừng ở mục cuối cùng trước khi quay vòng**: Lần vuốt đầu tiên qua mục cuối cùng hoặc mục đầu tiên dừng tại đó với âm thanh kết thúc, và chỉ lần vuốt tiếp theo mới quay vòng. Bật theo mặc định. Chế độ cài đặt này không có tác dụng khi **Quay vòng** tắt.
- Khi **Quay vòng** tắt, mỗi lần vuốt hoặc nhấn phím qua mục đầu tiên hoặc cuối cùng sẽ đọc lại mục đó với âm thanh kết thúc. Di chuyển theo tiêu đề, đường liên kết hoặc thành phần điều khiển trong ứng dụng cũng dừng ở hai đầu. Trang web vẫn có thể tự quay vòng.

**Quay vòng** cũng là một chế độ điều khiển chức năng đọc. Bạn có thể thêm chế độ này trên màn hình **Chế độ điều khiển chức năng đọc** để bật hoặc tắt quay vòng bằng thao tác vuốt lên hoặc xuống. Xem [](#reading-controls).

**Điều hướng** > **Quay vòng trong chế độ điều khiển chức năng đọc** đặt việc các chế độ điều khiển chức năng đọc duyệt qua một danh sách giá trị, chẳng hạn như **Công cụ lời nói**, **Thiết bị đầu ra âm thanh**, **Thao tác**, **Địa chỉ và số** hoặc **Chế độ âm thanh**, có quay vòng từ giá trị cuối cùng về giá trị đầu tiên hay không. Khi chế độ cài đặt này tắt, thao tác vuốt qua giá trị đầu tiên hoặc cuối cùng sẽ đọc lại giá trị đó với âm thanh kết thúc. Cho đến khi bạn thay đổi, chế độ cài đặt này theo **Quay vòng**. Sau khi bạn đặt, mục và giá trị có thể quay vòng theo cách khác nhau.

### Kích hoạt mục {#reading-activate}

- Để kích hoạt mục được đặt tiêu điểm, nhấn đúp vào bất kỳ đâu trên màn hình. Đây là lệnh **Kích hoạt**.
- Để chạm và giữ mục được đặt tiêu điểm, giống như nhấn và giữ, nhấn đúp và giữ. Đây là lệnh **Chạm và giữ**.

Khi chế độ điều khiển chức năng đọc **Thao tác** được chọn, thao tác nhấn đúp thực hiện thao tác đã chọn trong chế độ đó. Xem [](#reading-controls).

Khi **Nhập** > **Nhấn đúp để chuyển con trỏ đến đầu hoặc cuối** bật, thao tác nhấn đúp vào trường văn bản bạn đang nhập sẽ chuyển con trỏ đến đầu hoặc cuối văn bản. Xem [](#typing-double-tap-cursor).

**Kích hoạt** thực hiện đúng việc mà thao tác nhấn đúp thực hiện trong tất cả các trường hợp này, bất kể cử chỉ, lệnh thoại, lệnh chữ nổi hay tập lệnh nào chạy lệnh đó.

**Kích hoạt bằng cách nhấn**, một lệnh không có cử chỉ theo mặc định, nhấn vào giữa mục được đặt tiêu điểm trên màn hình, dành cho các mục chỉ phản hồi khi có ngón tay trên màn hình. Lệnh này cần Android 11 trở lên. Trên phiên bản cũ hơn, mục được kích hoạt như bình thường.

Để kích hoạt mục bằng cách nhấc ngón tay hoặc bằng một lần nhấn, xem [](#touch).

### Chế độ điều khiển chức năng đọc {#reading-controls}

Chế độ điều khiển chức năng đọc đặt việc mà thao tác vuốt lên hoặc vuốt xuống thực hiện. Hầu hết các chế độ điều khiển chức năng đọc di chuyển theo một loại mục hoặc một phần văn bản, chẳng hạn như **Đầu đề** hoặc **Từ**. Các chế độ khác thay đổi một chế độ cài đặt, chẳng hạn như **Tốc độ lời nói**.

- Để chọn chế độ điều khiển chức năng đọc tiếp theo, vuốt xuống rồi vuốt lên, vuốt sang phải hoặc xuống bằng ba ngón tay, hoặc xoay hai ngón tay theo chiều kim đồng hồ.
- Để chọn chế độ điều khiển chức năng đọc trước, vuốt lên rồi vuốt xuống, vuốt sang trái hoặc lên bằng ba ngón tay, hoặc xoay hai ngón tay ngược chiều kim đồng hồ.
- Để chọn chế độ điều khiển chức năng đọc đầu tiên của danh sách đang dùng, chỉ định cử chỉ hoặc phím tắt cho **Chế độ điều khiển chức năng đọc đầu tiên**. Theo mặc định, lệnh này không có cử chỉ hoặc phím tắt.
- Để di chuyển theo chế độ điều khiển chức năng đọc đã chọn, vuốt xuống để đi tới và vuốt lên để quay lại. Đây là các lệnh **Chuyển chế độ điều khiển chức năng đọc xuống dưới hoặc về phía trước** và **Chuyển chế độ điều khiển chức năng đọc lên trên hoặc về phía sau**.
- Trên các chế độ điều khiển chức năng đọc thay đổi giá trị, chẳng hạn như **Điều chỉnh thanh trượt**, **Điều chỉnh giá trị** và **Tốc độ lời nói**, hướng vuốt quyết định thay đổi, bất kể thao tác vuốt chạy lệnh nào trong hai lệnh: vuốt lên hoặc sang phải tăng giá trị, vuốt xuống hoặc sang trái giảm giá trị. Điều này áp dụng cho các thao tác vuốt thẳng bằng một đến bốn ngón tay. Với ngôn ngữ viết từ phải sang trái, vuốt sang trái tăng giá trị và vuốt sang phải giảm giá trị. Với các cử chỉ khác, phím tắt và lệnh màn hình chữ nổi, **Chuyển chế độ điều khiển chức năng đọc lên trên hoặc về phía sau** tăng giá trị và **Chuyển chế độ điều khiển chức năng đọc xuống dưới hoặc về phía trước** giảm giá trị.
- Chế độ điều khiển chức năng đọc **Di chuyển** cũng theo hướng của thao tác vuốt thẳng: vuốt lên hoặc sang phải cuộn về phía trước, vuốt xuống hoặc sang trái cuộn lùi. Với ngôn ngữ viết từ phải sang trái, vuốt sang trái cuộn về phía trước và vuốt sang phải cuộn lùi. Với các cử chỉ khác, phím tắt và lệnh màn hình chữ nổi, **Chuyển chế độ điều khiển chức năng đọc lên trên hoặc về phía sau** cuộn về phía trước và **Chuyển chế độ điều khiển chức năng đọc xuống dưới hoặc về phía trước** cuộn lùi.

SandFly đọc tên của từng chế độ điều khiển chức năng đọc khi bạn chọn. Vuốt sang phải và sang trái di chuyển theo mục, bất kể chế độ điều khiển chức năng đọc nào được chọn, trừ **Hàng và cột** trong bảng.

Các chế độ điều khiển chức năng đọc chỉ dùng với một số mục, chẳng hạn như **Thao tác** trên mục có thao tác hoặc **Hàng và cột** trong bảng, chỉ xuất hiện trong danh sách ở nơi áp dụng. **Chế độ điều khiển chức năng đọc** > **Tự động đổi chế độ điều khiển chức năng đọc**, bật theo mặc định, chọn chế độ điều khiển chức năng đọc như vậy khi tiêu điểm di chuyển đến mục dùng chế độ đó, chẳng hạn như **Thao tác**, **Điều chỉnh thanh trượt**, **Điều chỉnh giá trị** hoặc **Hiệu đính**, và chọn lại chế độ điều khiển chức năng đọc trước đó khi tiêu điểm rời đi. Tắt chế độ cài đặt này để giữ chế độ điều khiển chức năng đọc bạn đã chọn. Trong bảng, **Hàng và cột** chỉ được chọn theo cách này khi **Điều hướng** > **Chuyển sang thao tác trên bảng khi vào bảng** bật.

Màn hình **Chế độ điều khiển chức năng đọc** đặt các chế độ điều khiển chức năng đọc có trong danh sách và thứ tự của chúng. Màn hình này cũng có danh sách chế độ điều khiển chức năng đọc, chế độ điều khiển chức năng đọc tùy chỉnh và các chữ cái cho **Viết chữ cái của một chế độ điều khiển chức năng đọc**, một lệnh chọn chế độ điều khiển chức năng đọc theo chữ cái bạn viết trên màn hình, chẳng hạn như H cho **Đầu đề**. Các mục này được mô tả trong [](#commands).

Theo mặc định, danh sách có các chế độ điều khiển chức năng đọc để di chuyển sau: **Ký tự**, **Từ**, **Dòng**, **Đoạn**, **Đầu đề**, **Đường liên kết**, **Các thành phần điều khiển**, **Tìm kiếm trên màn hình** và, trong bảng, **Hàng và cột**. Bạn có thể thêm các chế độ khác trên màn hình **Chế độ điều khiển chức năng đọc**.

#### Đọc văn bản theo từng phần {#reading-text}

Các chế độ điều khiển chức năng đọc sau di chuyển qua văn bản của mục được đặt tiêu điểm, rồi tiếp tục đến mục tiếp theo hoặc mục trước:

- **Ký tự**: từng ký tự một.
- **Từ**: từng từ một.
- **Dòng**: từng dòng một.
- **Câu**: từng câu một. Câu kết thúc ở dấu câu kết thúc câu, bao gồm 。！？ của tiếng Trung, và ở cuối dòng. Trên trang web, câu tiếp tục sang mục khác, chẳng hạn như đường liên kết bên trong câu, được đọc thành nhiều phần. Không có trong danh sách theo mặc định và không dùng được trong chế độ chọn. Các lệnh **Câu tiếp theo** và **Câu trước**, trong danh mục **Di chuyển theo văn bản**, di chuyển theo câu mà không cần chế độ điều khiển chức năng đọc.
- **Đoạn**: từng đoạn một.

Trong trường văn bản đang được chỉnh sửa, các chế độ điều khiển chức năng đọc này di chuyển con trỏ, và thao tác vuốt vẫn ở trong trường. Để chỉnh sửa văn bản, xem [](#typing).

SandFly cũng di chuyển qua văn bản mà ứng dụng tự vẽ và không cho phép trình đọc màn hình di chuyển qua, chẳng hạn như tin nhắn trong Telegram. Trong văn bản đó, một dòng kết thúc ở dấu ngắt dòng.

#### Di chuyển theo loại mục {#reading-kinds}

Các chế độ điều khiển chức năng đọc sau di chuyển đến mục tiếp theo hoặc mục trước của cùng một loại. Vuốt xuống để đến mục tiếp theo và vuốt lên để đến mục trước.

- **Cách di chuyển mặc định**: từng mục một, giống như vuốt sang phải và sang trái. Không có trong danh sách theo mặc định.
- **Đầu đề**, **Đường liên kết** và **Các thành phần điều khiển**: tiêu đề, đường liên kết và các mục bạn có thể dùng, chẳng hạn như nút và trường văn bản. Các chế độ này hoạt động trong ứng dụng và trên trang web.
- **Cửa sổ**: các cửa sổ khác trên màn hình, chẳng hạn như nút điều khiển âm lượng hoặc thanh điều hướng. Không có trong danh sách theo mặc định.
- **Vùng chứa**: ra khỏi vùng chứa hiện tại đến vùng chứa tiếp theo hoặc trước đó. Vùng chứa là danh sách, lưới, khung cuộn, thanh công cụ, thanh thẻ, thanh điều hướng, thanh tìm kiếm và ngăn. Một thanh nằm bên trong một thanh khác, chẳng hạn như thanh tìm kiếm trong thanh công cụ, được tính là một. Quay lại sẽ di chuyển đến đầu vùng chứa trước đó, trừ trên trang web. Không có trong danh sách theo mặc định.
- **Điều hướng dọc**: mục bên dưới hoặc bên trên. Xem [](#reading-vertical).
- **Place markers**: các mục bạn đã đánh dấu trên màn hình. Xem [](#reading-place-markers). Không có trong danh sách theo mặc định.
- **Tìm kiếm trên màn hình**: các kết quả của lần tìm kiếm trên màn hình gần nhất. Xem [](#reading-search).
- **Di chuyển**: cuộn danh sách về phía trước khi bạn vuốt lên hoặc sang phải và cuộn lùi khi bạn vuốt xuống hoặc sang trái. Khi danh sách không phản hồi thao tác cuộn, SandFly gửi một thao tác vuốt đến danh sách. Không có trong danh sách theo mặc định.

Các chế độ điều khiển chức năng đọc trong **Di chuyển theo phần tử** và **Cấp độ tiêu đề** trên màn hình **Chế độ điều khiển chức năng đọc**, chẳng hạn như **Địa danh**, **Nút**, **Trường chỉnh sửa**, **Danh sách** và **Bảng**, di chuyển theo các phần tử của trang web và cũng hoạt động trong ứng dụng. Xem [](#web).

**Chế độ điều khiển chức năng đọc** > **Chỉ dùng Đường liên kết và Chế độ điều khiển trong nội dung web**, tắt theo mặc định, bỏ **Đường liên kết** và **Các thành phần điều khiển** khỏi danh sách khi ở ngoài nội dung web. Cử chỉ và phím tắt để chuyển đến đường liên kết hoặc thành phần điều khiển tiếp theo hoặc trước đó vẫn hoạt động ở mọi nơi.

#### Di chuyển theo văn bản hoặc phần tử mà không cần chế độ điều khiển chức năng đọc {#reading-navigation-commands}

Bạn có thể chỉ định cử chỉ hoặc phím tắt để di chuyển đến ký tự, từ, dòng, đoạn, tiêu đề, đường liên kết, thành phần điều khiển, mốc, nút, hộp đánh dấu, nút chọn, trường chỉnh sửa, hộp tổ hợp, mục có thể đặt tiêu điểm, hình ảnh, danh sách, mục trong danh sách, bảng, đường liên kết đã truy cập, đường liên kết chưa truy cập hoặc tiêu đề của một cấp nhất định, tiếp theo hoặc trước đó. Các thao tác di chuyển này không thay đổi chế độ điều khiển chức năng đọc đã chọn. Trong danh sách lệnh cho một cử chỉ, các lệnh này nằm trong **Di chuyển theo văn bản** và **Di chuyển theo phần tử**. Xem [](#gestures).

### Thanh trượt {#reading-sliders}

**Điều chỉnh thanh trượt** di chuyển thanh trượt từng bước một, bằng thao tác vuốt, phím tắt, lệnh màn hình chữ nổi hoặc phím âm lượng khi **Phím âm lượng điều chỉnh thanh trượt** bật. Màn hình **Điều hướng** có các chế độ cài đặt sau trong **Thanh trượt**:

- **Bước thanh trượt**: **Theo cài đặt của ứng dụng** (mặc định; thanh trượt Android chuẩn di chuyển 5% phạm vi), **1%** hoặc **Bước nhỏ nhất của dải**: 1 trên thanh trượt số nguyên, 1% trên các thanh trượt khác. **1%** và **Bước nhỏ nhất của dải** áp dụng cho các thanh trượt mà SandFly có thể đặt giá trị. Các thanh trượt khác dùng bước của ứng dụng.
- **Bỏ qua các bước không thay đổi giá trị**: sau một bước mà giá trị được đọc vẫn như cũ, SandFly thực hiện thêm các bước theo cùng hướng cho đến khi giá trị thay đổi, thanh trượt đến cuối phạm vi hoặc đã thực hiện 200 bước. Thao tác chạm hoặc thay đổi tiêu điểm sẽ dừng quá trình này. Tắt theo mặc định.

**Nhập giá trị**, trong các thao tác của thanh trượt mà SandFly có thể đặt giá trị, mở một trường để nhập giá trị trong khoảng giữa giá trị thấp nhất và cao nhất được hiển thị.

### Đọc liên tục {#reading-continuous}

SandFly có thể đọc lần lượt từng mục và cuộn danh sách trong quá trình đọc:

- **Đọc từ trên cùng**: đọc từ mục đầu tiên trên màn hình.
- **Đọc từ mục được đặt tiêu điểm**: đọc từ mục được đặt tiêu điểm. Lệnh này có trong Trình đơn SandFly theo mặc định.
- **Đọc từ mục được đặt tiêu điểm theo chế độ điều khiển chức năng đọc**: đọc từ mục được đặt tiêu điểm, sau đó chỉ đọc các mục của chế độ điều khiển chức năng đọc đã chọn, chẳng hạn như từng tiêu đề hoặc từng đường liên kết. Chế độ điều khiển chức năng đọc không di chuyển giữa các mục cùng loại sẽ đọc mọi mục.

Các lệnh này nằm trong danh mục lệnh **Đọc** và không có cử chỉ theo mặc định. Bạn có thể chạy các lệnh này từ Trình đơn SandFly, được mở bằng thao tác nhấn bằng ba ngón tay, hoặc chỉ định chúng cho cử chỉ hoặc phím tắt. Xem [](#commands).

Trong khi SandFly đọc liên tục:

- Vuốt sang phải hoặc sang trái để chuyển đến mục tiếp theo hoặc quay lại mục trước. Quá trình đọc tiếp tục từ đó.
- Nhấn phím âm lượng để thay đổi âm lượng lời nói.
- Để dừng đọc, chạm vào màn hình hoặc dùng một cử chỉ khác.

Lần đầu tiên bạn bắt đầu đọc liên tục, SandFly hiển thị **Cách hoạt động của chế độ đọc liên tục**. Để hiển thị thông báo này mỗi lần, chọn **Luôn hiển thị thông báo này**.

SandFly giữ màn hình bật trong khi đọc. Xem [](#speech-stop).

### Cuộn {#reading-scroll}

Vuốt sang phải và sang trái tự động cuộn danh sách khi mục tiếp theo nằm ngoài màn hình. Bạn cũng có thể tự cuộn:

- Để cuộn về phía trước, vuốt sang phải rồi vuốt sang trái. Đây là **Di chuyển về phía trước**.
- Để cuộn lùi, vuốt sang trái rồi vuốt sang phải. Đây là **Cuộn lùi**. Ở đầu danh sách, **Cuộn lùi** kéo danh sách xuống, thao tác này làm mới danh sách trong hầu hết các ứng dụng. Thao tác kéo cần Android 13 trở lên.
- Để cuộn trực tiếp ứng dụng, kéo hai ngón tay trên màn hình, giống như khi kéo một ngón tay mà không có SandFly.

Trong bố cục cử chỉ mặc định, thao tác vuốt bằng hai ngón tay được chuyển đến ứng dụng và cuộn ứng dụng. Khi **Cử chỉ** > **Xử lý thao tác vuốt bằng 2 ngón tay trong SandFly** bật, như trong bố cục cử chỉ VoiceOver, thao tác vuốt bằng hai ngón tay chạy lệnh: theo mặc định là **Di chuyển lên**, **Di chuyển xuống**, **Di chuyển sang trái** và **Di chuyển sang phải**, các lệnh này di chuyển nội dung theo hướng vuốt. Các lệnh này chỉ thay đổi thanh trượt, bộ chọn số, bộ chọn ngày và bộ chọn giờ khi các mục này có tiêu điểm. Khi không có mục nào trên màn hình cuộn ngang, **Di chuyển sang trái** và **Di chuyển sang phải** gửi một thao tác vuốt bằng một ngón tay đến trình chuyển trang chứa mục được đặt tiêu điểm, chẳng hạn như các thẻ thư mục trong Solid Explorer. Bốn lệnh này cần Android 11 trở lên và không có trên đồng hồ.

Trong chế độ xem PDF không cung cấp thao tác cuộn, chẳng hạn như trình xem PDF của Google Drive và các ứng dụng khác dùng thư viện trình xem PDF của Android, **Di chuyển về phía trước**, **Cuộn lùi**, **Di chuyển lên**, **Di chuyển xuống**, **Di chuyển sang trái** và **Di chuyển sang phải** gửi một thao tác vuốt bằng một ngón tay trên chế độ xem PDF: vuốt lên cho **Di chuyển về phía trước** và **Di chuyển lên**, vuốt xuống cho **Cuộn lùi** và **Di chuyển xuống**, vuốt sang trái hoặc sang phải cho **Di chuyển sang trái** và **Di chuyển sang phải**. Thao tác vuốt đi qua phần lớn chế độ xem, nên tài liệu di chuyển gần một màn hình. Tính năng này cần Android 13 trở lên.

Trên điện thoại, nếu thao tác cuộn bằng hai ngón tay đưa mục được đặt tiêu điểm ra khỏi màn hình, SandFly có thể di chuyển tiêu điểm đến một mục hiển thị trong cùng danh sách. Khi bạn chạy **Di chuyển về phía trước** hoặc **Cuộn lùi** từ một mục trong danh sách, tiêu điểm di chuyển theo danh sách.

Khi không có gì trên màn hình có thể cuộn theo hướng đó, chẳng hạn như ở cuối danh sách, **Di chuyển về phía trước**, **Cuộn lùi** và bốn lệnh trên phát âm thanh **Thao tác hoàn tất hoặc đã đến cuối**. Ở đầu danh sách, **Cuộn lùi** và **Di chuyển xuống** kéo danh sách xuống mà không phát âm thanh. Từ màn hình chữ nổi, **Di chuyển về phía trước** và **Cuộn lùi** phát âm thanh **Lệnh chữ nổi không thành công**.

Các lệnh sau, trong danh mục **Cuộn**, không có cử chỉ theo mặc định:

- **Cuộn lên đầu** và **Cuộn xuống cuối** cuộn danh sách có tiêu điểm đến đầu hoặc cuối, mỗi lần một trang, sau đó đặt tiêu điểm vào mục đầu tiên hoặc cuối cùng. Thao tác chạm, cử chỉ hoặc nhấn phím sẽ dừng các lệnh này. Không có trên đồng hồ.
- **Làm mới** cuộn danh sách lên đầu và kéo danh sách xuống. Lệnh này cần Android 13 trở lên.
- **Zoom in** và **Zoom out** tách hai ngón tay ra hoặc chụm hai ngón tay lại trên mục được đặt tiêu điểm, hoặc ở giữa màn hình khi không có tiêu điểm, như trên bản đồ, ảnh và một số màn hình chính. Các ngón tay di chuyển dọc theo cạnh dài hơn của mục, cách nhau ít nhất 3 cm và nằm trong màn hình. Các lệnh này cần Android 11 trở lên.

Trong khi bạn cuộn bằng hai ngón tay, SandFly phát âm thanh cuộn và rung nhẹ cho mỗi mục được cuộn qua. Cao độ của âm thanh cuộn tăng dần từ đầu danh sách đến cuối danh sách. Các thao tác cuộn mà SandFly thực hiện để đến mục tiếp theo không phát âm thanh. Để biết các chế độ cài đặt âm thanh và rung, xem [](#sound).

#### Cuộn trong khi vuốt {#reading-scroll-swipes}

Các chế độ cài đặt sau trên màn hình **Điều hướng** thay đổi cách thao tác vuốt cuộn danh sách:

- **Cuộn trước đến mục tiếp theo**: Khi mục được đặt tiêu điểm là mục cuối cùng của danh sách trên màn hình, SandFly cuộn danh sách về phía trước trong khi đọc mục đó, cho đến khi mục tiếp theo xuất hiện trên màn hình, để lần vuốt tiếp theo không phải chờ cuộn. Tiêu điểm vẫn ở trên mục, và thao tác cuộn không phát âm thanh. Sau khi di chuyển lùi, SandFly cuộn lùi. SandFly không cuộn trước trong trường văn bản, trong nội dung web hoặc khi đọc liên tục, và dừng khi bạn chạm vào màn hình, nhấn phím hoặc khi cửa sổ thay đổi. Bật theo mặc định.
- **Đọc mục tiếp theo khi cuộn**: Khi thao tác vuốt phải cuộn danh sách để đến mục tiếp theo, SandFly đặt tiêu điểm vào mục đó và đọc ngay khi mục xuất hiện trên màn hình, trong khi danh sách vẫn đang di chuyển. Ở rìa của khung cuộn Android, SandFly có thể tiếp tục ngay khi xác nhận thao tác cuộn đã đến cuối. Tắt chế độ cài đặt này để chờ đến khi danh sách chậm lại. Bật theo mặc định.
- **Đọc các mục trước khi chúng được cuộn vào màn hình**: Khi thao tác vuốt di chuyển đến một mục chỉ nằm một phần trên màn hình, SandFly đọc mục đó ngay, bao gồm cả các phần vẫn nằm ngoài rìa danh sách, thay vì chờ danh sách cuộn. Tắt theo mặc định, vì một số ứng dụng giữ văn bản ẩn bên ngoài mục thay vì ẩn văn bản đó, và khi đó văn bản này sẽ được đọc.

### Danh sách và bảng {#reading-lists-tables}

Khi tiêu điểm vào hoặc rời khỏi danh sách, SandFly đọc thông tin danh sách, chẳng hạn như vị trí của mục. **Độ chi tiết** > **Đọc thông tin danh sách**, **Đọc thông tin lưới và bảng** và **Luôn đọc số mục trong danh sách** đặt nội dung được đọc. Xem [](#verbosity).

Chế độ điều khiển chức năng đọc **Mục trong danh sách**, cùng các cử chỉ và phím tắt cho mục trong danh sách, di chuyển đến mục tiếp theo hoặc mục trước của danh sách có tiêu điểm. Các thao tác này bỏ qua các nút và các phần khác bên trong từng mục, chẳng hạn như nút Chia sẻ của một bài đăng, và cuộn danh sách khi mục tiếp theo nằm ngoài màn hình. Sau mục cuối cùng, các thao tác này tiếp tục đến danh sách tiếp theo. Bên ngoài danh sách, các thao tác này di chuyển đến mục danh sách tiếp theo trên màn hình.

#### Di chuyển trong bảng {#reading-tables}

Trong bảng, chế độ điều khiển chức năng đọc **Hàng và cột** di chuyển theo ô:

- Vuốt xuống hoặc lên để di chuyển đến hàng tiếp theo hoặc hàng trước.
- Vuốt sang phải hoặc sang trái để di chuyển đến cột tiếp theo hoặc cột trước.

Khi **Hàng và cột** được chọn, vuốt sang phải và vuốt sang trái luôn di chuyển theo cột, bất kể hồ sơ cử chỉ, cử chỉ ứng dụng hoặc tập lệnh chỉ định gì cho các cử chỉ này. Khi tiêu điểm rời khỏi bảng, SandFly chọn lại chế độ điều khiển chức năng đọc trước đó.

Các chế độ điều khiển chức năng đọc **Hàng** và **Cột** chỉ di chuyển theo hàng hoặc chỉ theo cột khi vuốt xuống và lên. Các chế độ này không có trong danh sách theo mặc định. **Hàng tiếp**, **Hàng trước**, **Cột tiếp** và **Cột trước** cũng là các lệnh, trong danh mục **Bảng**, mà bạn có thể chỉ định cho cử chỉ.

**Điều hướng** > **Chuyển sang thao tác trên bảng khi vào bảng**, tắt theo mặc định, chọn **Hàng và cột** khi tiêu điểm vào một bảng.

Các chế độ điều khiển chức năng đọc cho bảng chỉ xuất hiện trong danh sách khi ở trong bảng. Trong Google Trang tính, SandFly coi lưới ô là một bảng, nên các chế độ điều khiển chức năng đọc và lệnh cho bảng di chuyển giữa các ô, và các thao tác của một ô bao gồm **Chỉnh sửa ô** và **Chèn công thức**.

Việc SandFly có đọc số hàng, số cột và tiêu đề cột với mỗi ô hay không được đặt bằng **Độ chi tiết** > **Đọc số hàng và số cột** và **Đọc tiêu đề cột**. Xem [](#verbosity). Các lệnh bàn phím đọc tiêu đề hàng và cột được mô tả trong [](#keyboards).

### Cửa sổ, vùng chứa và mục bên dưới {#reading-windows}

- Để di chuyển đến cửa sổ tiếp theo, vuốt xuống bằng bốn ngón tay. Để di chuyển đến cửa sổ trước, vuốt lên bằng bốn ngón tay. Đây là **Cửa sổ tiếp theo** và **Cửa sổ trước**.
- Để di chuyển đến vùng chứa tiếp theo, vuốt sang phải bằng bốn ngón tay. Để di chuyển đến vùng chứa trước, vuốt sang trái bằng bốn ngón tay. Đây là **Vùng chứa tiếp theo** và **Vùng chứa trước đó**, các lệnh này dừng ở cùng các vùng chứa như chế độ điều khiển chức năng đọc **Vùng chứa**.

**Điều hướng** > **Di chuyển từ thanh trạng thái và thanh điều hướng sang các cửa sổ khác**, tắt theo mặc định: Khi tiêu điểm ở trong thanh trạng thái hoặc thanh điều hướng, chẳng hạn như sau khi bạn chạm vào thanh đó, thao tác vuốt qua mục đầu tiên hoặc cuối cùng của thanh sẽ di chuyển vào ứng dụng. Khi chế độ cài đặt này tắt, thao tác vuốt quay vòng trong thanh.

#### Điều hướng dọc {#reading-vertical}

Chế độ điều khiển chức năng đọc **Điều hướng dọc** di chuyển đến mục bên dưới khi bạn vuốt xuống và mục bên trên khi bạn vuốt lên. Chế độ này bỏ qua các mục khác trong cùng hàng, chẳng hạn như các nút bên cạnh tiêu đề video hoặc tên tệp, và giữ nguyên cột của mục được đặt tiêu điểm: từ một phím trên bàn phím số, chế độ này di chuyển đến phím bên dưới hoặc bên trên. Trong danh sách, chế độ này ở trong danh sách và cuộn danh sách một trang khi không có hàng nào bên dưới hoặc bên trên trên màn hình. Ở cuối danh sách, hoặc bên ngoài danh sách, chế độ này di chuyển đến mục bên dưới hoặc bên trên trên màn hình, và phát âm thanh kết thúc khi không có mục nào.

Các lệnh **Chuyển đến mục bên dưới** và **Chuyển đến mục bên trên** thực hiện cùng các thao tác di chuyển từ cử chỉ hoặc phím tắt, mà không cần chế độ điều khiển chức năng đọc. **Chuyển đến mục bên trái** và **Chuyển đến mục bên phải** di chuyển đến mục gần nhất trên màn hình theo hướng đó. Theo mặc định, không lệnh nào trong số này có cử chỉ.

#### Place marker {#reading-place-markers}

Place marker đánh dấu một mục trên màn hình mà bạn muốn quay lại, chẳng hạn như một tiêu đề trên trang web, trường tin nhắn của cuộc trò chuyện hoặc một tin nhắn. Mỗi màn hình của ứng dụng có các place marker riêng, được đánh số từ 1 đến 10. Màn hình là một activity của ứng dụng, nên trong một số ứng dụng, chẳng hạn như WhatsApp, tất cả các cuộc trò chuyện dùng chung một bộ 10 place marker. Trên trang web trong trình duyệt, mỗi trang có bộ place marker riêng.

Các lệnh nằm trong danh mục **Place markers**. Theo mặc định, không lệnh nào có cử chỉ hoặc phím tắt.

- **Set marker** đánh dấu mục được đặt tiêu điểm bằng số còn trống đầu tiên. Khi cả 10 số đều đã dùng, lệnh này di chuyển place marker bạn dùng lâu nhất và đọc mục mà place marker đó đã đánh dấu. Trên một mục đã có place marker, lệnh này đọc số của place marker đó.
- **Set marker 1** đến **Set marker 10** đánh dấu mục được đặt tiêu điểm bằng số đó. Place marker đang có số đó di chuyển đến mục này, và mục đã có place marker khác sẽ nhận số mới.
- **Go to marker 1** đến **Go to marker 10** di chuyển đến place marker có số đó.
- **Next marker** và **Previous marker** di chuyển đến place marker tiếp theo hoặc trước đó trên màn hình. Trong danh sách, các lệnh này cuộn đến place marker ở xa hơn bên dưới hoặc bên trên khi danh sách đánh số các hàng.
- **Return from marker** quay lại mục bạn đang ở trước khi chuyển đến một place marker. Xem [](#reading-place-markers-return).
- **Delete marker** xóa place marker của mục được đặt tiêu điểm, và **Delete all markers on this screen** xóa các place marker của màn hình.
- **Manage place markers** liệt kê các place marker của mọi màn hình để xóa. Xem [](#reading-place-markers-manage).

Chế độ điều khiển chức năng đọc **Place markers** di chuyển đến place marker tiếp theo khi bạn vuốt xuống và place marker trước đó khi bạn vuốt lên, theo thứ tự trên màn hình, và phát âm thanh kết thúc khi không còn place marker nào khác. Bật chế độ này trong **Chế độ điều khiển chức năng đọc**.

Place marker được giữ lại khi ứng dụng hoặc điện thoại khởi động lại. SandFly tìm lại mục của place marker theo vị trí trên màn hình và văn bản của mục đó, nên mục vẫn được tìm thấy sau khi màn hình xoay hoặc điện thoại mở ra, và sau khi trang web tải lại, miễn là mục đó và các mục xung quanh vẫn giữ nguyên. Khi mục nằm trong danh sách và không có trên màn hình, SandFly cuộn danh sách đến mục đó. Danh sách có thể chuyển thẳng đến một hàng sẽ chuyển đến hàng chứa mục đó. Nếu không, SandFly cuộn mỗi lần một trang, phát một âm thanh nhỏ cho mỗi trang, tối đa 10 trang tính từ vị trí ban đầu của danh sách: về phía hàng của mục khi danh sách đánh số các hàng, và lên rồi xuống khi danh sách không đánh số. SandFly không chuyển trang về phía một hàng cách xa hơn 10 trang, và hoàn toàn không cuộn đối với hàng nằm sau cuối danh sách. Chạm vào màn hình hoặc nhấn phím để dừng. Khi mục không có ở đó, SandFly đọc rằng không tìm thấy place marker, đưa danh sách về vị trí ban đầu, và giữ nguyên place marker và tiêu điểm. Tiêu điểm chỉ di chuyển đến mục mà một nút khớp: tin nhắn có cùng văn bản trong cuộc trò chuyện khác không được coi là tin nhắn đã đánh dấu, và khi hai mục khớp như nhau, không mục nào được đặt tiêu điểm.

Place marker lưu văn bản của các mục được đánh dấu, nhưng không lưu nội dung đã nhập trong trường văn bản hoặc bất kỳ nội dung nào của trường mật khẩu. Place marker không có trong bản sao lưu chế độ cài đặt hoặc hồ sơ cài đặt, và không dùng được khi điện thoại bị khóa. Ngay sau khi SandFly khởi động, màn hình của ứng dụng chỉ được xác định khi ứng dụng thay đổi cửa sổ, và trong trình duyệt, trang chỉ được xác định khi thanh địa chỉ hiển thị địa chỉ của trang. Cho đến lúc đó, SandFly đọc **Screen unknown** khi bạn đặt hoặc xóa place marker.

#### Quản lý place marker {#reading-place-markers-manage}

**Place markers**, trong phần cài đặt SandFly, liệt kê các màn hình có place marker. Lệnh **Manage place markers**, trong danh mục **Place markers**, mở cùng danh sách đó với màn hình nơi lệnh được chạy ở đầu, có tên **This screen**. Các màn hình khác theo sau, màn hình dùng gần đây nhất ở trước. Mỗi màn hình hiển thị tên ứng dụng, tên màn hình và số place marker. Tên màn hình là tiêu đề của cửa sổ, hoặc của trang trong trình duyệt, tại thời điểm place marker được đặt lần cuối trên màn hình đó. Khi không có tiêu đề, tên màn hình là tên của màn hình ứng dụng, chẳng hạn như **Conversation**, hoặc **Page** trong trình duyệt.

- Nhấn đúp vào một màn hình để liệt kê các place marker của màn hình đó, cùng số và văn bản của từng place marker. Place marker trên mục không có văn bản hiển thị vai trò của mục, chẳng hạn như **Nút**.
- Nhấn đúp vào một place marker và chọn **Delete marker** để xóa place marker đó. **Delete marker** cũng có trong **Thao tác** của từng place marker.
- **Delete all markers on this screen** xóa các place marker của một màn hình. Mục này nằm ở cuối danh sách place marker của màn hình và trong **Thao tác** của từng màn hình trong danh sách.
- **Delete all markers**, ở cuối danh sách, xóa các place marker của mọi màn hình sau khi bạn xác nhận.

Không mở được danh sách khi điện thoại bị khóa.

#### Quay lại từ place marker {#reading-place-markers-return}

**Return from marker**, trong danh mục **Place markers**, quay lại mục bạn đang ở khi chuyển đến một place marker bằng **Go to marker**, **Next marker**, **Previous marker** hoặc chế độ điều khiển chức năng đọc **Place markers**: đây là vị trí để quay lại.

- Chuyển tiếp từ place marker này sang place marker khác vẫn giữ vị trí để quay lại, nên **Return from marker** đưa bạn về nơi bắt đầu.
- Khi quay lại, mục bạn rời đi trở thành vị trí để quay lại, nên chạy lệnh lần nữa sẽ đưa bạn về place marker.
- Chỉ có một vị trí để quay lại, trên màn hình của lần chuyển gần nhất. Trên màn hình khác, SandFly đọc **No position to return to on this screen**.
- SandFly tìm vị trí để quay lại giống như tìm place marker, cuộn danh sách đến vị trí đó. Khi vị trí không có ở đó, SandFly đọc **Position to return to not found** và giữ nguyên tiêu điểm.

Vị trí để quay lại không được lưu, và bị xóa khi SandFly tắt.

### Tiêu điểm khi màn hình thay đổi {#reading-screen-changes}

Khi một cửa sổ mở ra, hoặc bạn quay lại một màn hình, SandFly di chuyển tiêu điểm vào đó: đến mục bạn đang ở, đến trường văn bản có con trỏ hoặc đến mục đầu tiên. Điều này cũng áp dụng cho các trình đơn và hộp thoại của SandFly.

Sau khi bạn kích hoạt một mục trong danh sách, chẳng hạn như một thư mục trong trình quản lý tệp hoặc một trang trong Cài đặt, rồi quay lại, tiêu điểm trở về mục đó khi danh sách hiển thị lại mục trong vòng hai giây. Điều này cũng hoạt động trong các ứng dụng thay đổi danh sách mà không mở cửa sổ mới.

Để giữ nguyên tiêu điểm, tắt **Điều hướng** > **Di chuyển tiêu điểm sang cửa sổ mới**. Khi đó, SandFly chỉ đọc tên cửa sổ, và lần vuốt tiếp theo di chuyển đến mục đầu tiên. Tiêu điểm chỉ theo tiêu điểm nhập khi bạn di chuyển tiêu điểm nhập bằng phím, chẳng hạn như phím mũi tên hoặc Tab. Trên TV, tiêu điểm luôn di chuyển sang cửa sổ mới.

Khi mục được đặt tiêu điểm biến mất, chẳng hạn như quảng cáo thu gọn lại hoặc một hàng trong danh sách bị xóa, SandFly đặt tiêu điểm vào mục hiện ở vị trí đó và quá trình đọc tiếp tục từ đó.

### Tìm kiếm trên màn hình {#reading-search}

Tìm kiếm trên màn hình tìm các mục trên màn hình theo văn bản của mục.

1. Vuốt sang trái rồi xuống dưới. Đây là lệnh **Tìm kiếm trên màn hình**, trong danh mục **SandFly**.
2. Nhập một từ vào trường tìm kiếm. SandFly liệt kê các mục khớp và đọc số kết quả khớp.
3. Nhấn đúp vào một kết quả để di chuyển tiêu điểm đến kết quả đó.

Cửa sổ tìm kiếm cũng có **Màn hình tiếp theo** và **Màn hình trước**, hai nút này cuộn màn hình phía sau để tìm kiếm thêm trong danh sách, cùng với **Xóa văn bản nhập** và **Đóng tìm kiếm**.

Sau khi tìm kiếm, chế độ điều khiển chức năng đọc **Tìm kiếm trên màn hình** di chuyển giữa các kết quả: vuốt xuống để đến kết quả tiếp theo và vuốt lên để đến kết quả trước. Tìm kiếm trên màn hình không có trên đồng hồ.

### Địa chỉ và số {#reading-addresses}

Chế độ điều khiển chức năng đọc **Địa chỉ và số** liệt kê địa chỉ web, địa chỉ email, số điện thoại và mã gồm 4 đến 8 chữ số trong văn bản của mục được đặt tiêu điểm, kể cả khi ứng dụng không biến chúng thành đường liên kết, chẳng hạn như trong tin nhắn trò chuyện hoặc trong thông báo có mã dùng một lần.

1. Trên màn hình **Chế độ điều khiển chức năng đọc**, thêm **Địa chỉ và số**. Chế độ này tắt theo mặc định.
2. Đặt tiêu điểm vào mục và chọn **Địa chỉ và số**.
3. Vuốt lên hoặc xuống cho đến khi SandFly đọc địa chỉ hoặc số bạn muốn.
4. Nhấn đúp. Địa chỉ web sẽ mở, địa chỉ email mở một email mới, số điện thoại mở trong ứng dụng điện thoại (**Gọi** và số điện thoại), còn mã được sao chép (**Sao chép** và mã).

**Địa chỉ và số** cũng là một mục của Trình đơn SandFly và là một lệnh, trong danh mục **Kích hoạt**. **Chế độ điều khiển chức năng đọc** > **Các địa chỉ và số cần đưa vào** bật hoặc tắt từng loại: **Địa chỉ web**, **Địa chỉ email**, **Số điện thoại** và **Mã xác minh**.

Số điện thoại được tìm bằng trình phân loại văn bản của Android, trình phân loại này cũng tìm ngày, giờ, địa chỉ đường phố và số hiệu chuyến bay. Các chữ số trong những nội dung này, và các chữ số nối liền với một từ, tên người dùng, giờ hoặc số tiền, không được liệt kê là mã. Các số khác gồm 4 đến 8 chữ số, chẳng hạn như năm trong tiêu đề tin, được liệt kê là mã. Văn bản được đọc khi bạn vuốt chế độ điều khiển chức năng đọc hoặc mở Trình đơn SandFly, việc này có thể mất tới một giây. Trên Android 8, và khi trình phân loại văn bản không phản hồi trong vòng một giây, chỉ địa chỉ web và địa chỉ email được liệt kê.

### Sao chép văn bản từ màn hình {#reading-copy-text}

**Sao chép văn bản từ màn hình**, một lệnh trong danh mục **Chỉnh sửa văn bản** không có cử chỉ theo mặc định, mở một cửa sổ chứa văn bản trên màn hình dưới dạng danh sách hộp đánh dấu.

Cửa sổ liệt kê văn bản trên màn hình. Khi màn hình có danh sách hoặc trang cuộn được, **Di chuyển lên** phía trên danh sách và **Di chuyển xuống** phía dưới danh sách cuộn danh sách đó một trang qua phần văn bản đã liệt kê và thêm văn bản của trang đó. SandFly thông báo "Đã thêm" và số phần được thêm. Các phần đã đánh dấu vẫn được đánh dấu. Khi danh sách ở đầu hoặc cuối, SandFly đọc "Không còn văn bản". Danh sách cuộn về vị trí ban đầu khi cửa sổ đóng.

1. Chạy **Sao chép văn bản từ màn hình**.
2. Trong **Mức chi tiết**, chọn cách chia văn bản: **Địa chỉ và số**, **Ký tự**, **Từ** hoặc **Đoạn văn**. **Từ** được chọn trước.
3. Đánh dấu các phần bạn muốn. Để đánh dấu một khoảng, nhấn đúp và giữ phần đầu tiên rồi đến phần cuối cùng, hoặc dùng các thao tác **Bắt đầu chọn** và **Kết thúc chọn**. **Chọn tất cả** đánh dấu mọi phần.
4. Chọn **Sao chép**. Các phần đã đánh dấu được sao chép theo thứ tự: các từ cách nhau bằng dấu cách, các ký tự không có gì ở giữa, các đoạn văn cách nhau bằng một dòng trống, còn địa chỉ và số mỗi mục một dòng.

**Địa chỉ và số** liệt kê mọi địa chỉ web, địa chỉ email, số điện thoại và mã trên màn hình đúng như khi được viết, để bạn có thể sao chép số điện thoại thay vì gọi số đó. Mục này chỉ xuất hiện khi màn hình có ít nhất một nội dung như vậy, và liệt kê mọi loại, bất kể **Các địa chỉ và số cần đưa vào** được đặt thế nào. Việc tìm các nội dung này có thể làm cửa sổ mở chậm hơn tới một giây.

Cửa sổ chứa tối đa 1.000 phần. Khi văn bản dài hơn, SandFly đọc "Danh sách bị cắt ở" và số phần. Để biết các cách sao chép văn bản khác, xem [](#typing).

### Cài đặt điều hướng {#reading-navigation-settings}

Màn hình **Điều hướng** trong phần cài đặt SandFly có các chế độ cài đặt sau:

- **Quay vòng**: Vuốt qua mục cuối cùng sẽ chuyển đến mục đầu tiên, và vuốt qua mục đầu tiên sẽ chuyển đến mục cuối cùng. Bật theo mặc định. Xem [](#reading-wrap).
- **Dừng ở mục cuối cùng trước khi quay vòng**: Lần vuốt đầu tiên qua điểm cuối dừng tại đó, lần vuốt tiếp theo sẽ quay vòng. Bật theo mặc định.
- **Quay vòng trong chế độ điều khiển chức năng đọc**: Giá trị của chế độ điều khiển chức năng đọc quay vòng từ giá trị cuối cùng về giá trị đầu tiên. Theo **Quay vòng** cho đến khi bạn thay đổi.
- **Di chuyển từ thanh trạng thái và thanh điều hướng sang các cửa sổ khác**: Thao tác vuốt qua điểm cuối của thanh hệ thống di chuyển vào ứng dụng. Tắt theo mặc định. Xem [](#reading-windows).
- **Di chuyển tiêu điểm sang cửa sổ mới**: Tiêu điểm di chuyển vào các cửa sổ mở ra. Bật theo mặc định. Xem [](#reading-screen-changes).
- **Đọc các mục trước khi chúng được cuộn vào màn hình**: Các mục nằm một phần ngoài màn hình được đọc trước khi danh sách cuộn. Tắt theo mặc định. Xem [](#reading-scroll-swipes).
- **Cuộn trước đến mục tiếp theo**: Danh sách cuộn trước trong khi mục cuối cùng trên màn hình được đọc. Bật theo mặc định.
- **Đọc mục tiếp theo khi cuộn**: Mục tiếp theo được đọc ngay khi xuất hiện trên màn hình. Bật theo mặc định.
- **Đặt tiêu điểm riêng cho văn bản bên trong mục**: Mỗi phần văn bản và mỗi trạng thái bên trong một mục có tiêu điểm riêng, để bạn có thể đến đó bằng thao tác vuốt và chạm. Bản thân mục chỉ giữ tiêu điểm khi mục có văn bản, trạng thái hoặc thao tác riêng. Kích hoạt một phần văn bản bên trong mục sẽ kích hoạt mục đó. Tắt theo mặc định. Lệnh **Đặt tiêu điểm riêng cho văn bản bên trong mục**, trong danh mục **Điều hướng**, bật hoặc tắt chế độ cài đặt này và đọc "Đã bật Đặt tiêu điểm riêng cho văn bản bên trong mục" hoặc "Đã tắt Đặt tiêu điểm riêng cho văn bản bên trong mục".
- **Chuyển sang thao tác trên bảng khi vào bảng**: **Hàng và cột** được chọn khi tiêu điểm vào một bảng. Tắt theo mặc định. Xem [](#reading-tables).
- **Chế độ duyệt web thông minh** và **Ghi nhớ chế độ duyệt trong từng ứng dụng**: Xem [](#web).
- **Bước thanh trượt** và **Bỏ qua các bước không thay đổi giá trị**, trong **Thanh trượt**: Xem [](#reading-sliders).
- **Đọc trích dẫn trả lời trong Telegram cùng với tin nhắn**, trong **Ứng dụng**: Xem [](#reading-telegram).

#### Telegram {#reading-telegram}

Trong Telegram và các ứng dụng được xây dựng từ Telegram, chẳng hạn như Nekogram:

- Khi **Điều hướng** > **Đọc trích dẫn trả lời trong Telegram cùng với tin nhắn** bật (mặc định), SandFly đọc trích dẫn của tin nhắn được trả lời cùng với tin nhắn, sau thời gian, dưới dạng "trả lời" người gửi và văn bản. Trích dẫn không có tiêu điểm riêng. **Chuyển đến tin nhắn được trích dẫn**, trong các thao tác của tin nhắn, hiển thị tin nhắn được trích dẫn. Tắt chế độ cài đặt này để trích dẫn là một mục riêng. Khi đó, **Chuyển đến tin nhắn được trích dẫn** không được cung cấp.
- Nút Chia sẻ bên cạnh mỗi tin nhắn trong kênh không được đặt tiêu điểm khi bạn vuốt hoặc chạm vào màn hình. Nút này nằm trong các thao tác của tin nhắn, dưới tên mà Telegram đặt cho nút, chẳng hạn như **Chia sẻ**.

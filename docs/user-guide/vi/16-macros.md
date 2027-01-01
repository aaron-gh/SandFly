## Macro {#macros}

Macro là một danh sách các bước có tên mà SandFly chạy lần lượt: lệnh, thao tác nhấn vào mục, văn bản cần nhập, thời gian chờ, và các bước kiểm tra màn hình rồi lặp lại hoặc bỏ qua các bước khác. Mỗi macro là một lệnh, nên một cử chỉ, phím tắt, mục trình đơn, lệnh thoại hoặc lối tắt trên màn hình chính có thể chạy macro đó.

Bạn tạo macro trong **Macro** trong phần cài đặt SandFly, bằng cách thêm các bước hoặc ghi lại những gì bạn làm. Trên đồng hồ, macro không có các bước cần bản dựng cho điện thoại; xem [](#devices-watch-settings). Về tập lệnh, có thể làm nhiều việc hơn macro, xem [](#scripts).

### Tạo macro {#macros-add}

1. Trong phần cài đặt SandFly, chọn **Macro**.
2. Chọn **Thêm macro** rồi nhập tên. SandFly mở màn hình của macro mới.
3. Chọn **Thêm bước**, chọn loại bước, rồi điền thông tin cho bước đó. Xem [](#macros-steps).
4. Lặp lại bước 3 cho mỗi bước.
5. Để thử macro, chọn **Chạy ngay**.
6. Để chạy macro bằng cử chỉ hoặc phím tắt, chọn **Cử chỉ và phím tắt**. Xem [](#commands-assign).

Để tạo các bước bằng cách thực hiện chúng, xem [](#macros-record).

Để tạo một macro chỉ chạy trong ứng dụng ở phía trước, mở trình đơn SandFly và chọn **Thêm macro cho ứng dụng này**, hoặc chạy lệnh cùng tên. SandFly mở danh sách macro của ứng dụng đó trong **Macro** và hỏi tên của macro mới. Mục này không hiện trên màn hình khoá hoặc khi SandFly ở phía trước. **Thêm macro** trong danh mục **Macro** trên màn hình của một ứng dụng trong **Cử chỉ** > **Cử chỉ trong ứng dụng** làm việc tương tự cho ứng dụng đó; xem [](#gestures-in-apps).

### Màn hình Macro {#macros-screen}

Màn hình **Macro** có:

- **Thêm macro**: tạo một macro cho mọi ứng dụng.
- **Thêm thư mục**: tạo một thư mục cho macro và mở thư mục đó. Xem [](#macros-folders).
- **Thêm ứng dụng**: chọn một ứng dụng và mở danh sách macro của ứng dụng đó, nơi **Thêm macro** tạo một macro chỉ chạy trong ứng dụng đó.
- **Nhập từ tệp** và **Xuất ra tệp**: đọc macro từ một tệp, hoặc lưu mọi macro vào một tệp. Trong danh sách của một ứng dụng, **Xuất ra tệp** lưu các macro của ứng dụng đó. Xem [](#api-item-files).
- **Thư mục SandFly**: các macro do người dùng SandFly tải lên. Xem [](#profiles-item-directory).
- **Hiển thị dưới dạng**: hiển thị thư mục, ứng dụng và macro trên các màn hình Macro dưới dạng **Danh sách** hoặc **Lưới**. Mặc định là danh sách. Trong lưới, các mục này là ô; tiêu đề và thao tác trải hết chiều ngang màn hình.
- **Cột**: khi **Hiển thị dưới dạng** là **Lưới**, số ô trong một hàng: **Tự động**, hoặc từ 2 đến 6. **Tự động** (mặc định) cho hai ô, hoặc ba ô trên màn hình rộng ít nhất 600 dp.
- **Thư mục**: các thư mục chứa macro cho mọi ứng dụng, kèm số macro trong mỗi thư mục.
- **Tất cả ứng dụng**: các macro cho mọi ứng dụng không nằm trong thư mục nào.
- **Ứng dụng**: mỗi ứng dụng có macro, kèm số macro của ứng dụng đó. Chọn một ứng dụng để mở danh sách của ứng dụng đó.

Danh sách của một ứng dụng có **Thêm macro**, **Thêm thư mục**, **Xuất ra tệp**, các thư mục chứa macro của ứng dụng đó và các macro của ứng dụng không nằm trong thư mục nào.

Mỗi macro trong danh sách có các thao tác hỗ trợ tiếp cận **Di chuyển lên**, **Di chuyển xuống**, **Di chuyển lên đầu**, **Di chuyển xuống cuối** và **Di chuyển lên trước…**, các thao tác này di chuyển macro trong danh sách đó. **Di chuyển lên trước…** liệt kê các macro khác của danh sách và di chuyển macro đến ngay trước macro bạn chọn. Macro được di chuyển sẽ đứng ngay trước hoặc sau macro mà nó vượt qua, kể cả trong trình đơn **Thao tác**, trình đơn của thư mục chứa nó và danh mục **Macro** của **Lệnh**.

Macro cũng được lưu trong bản sao lưu chế độ cài đặt. Xem [](#profiles).

#### Thư mục {#macros-folders}

Thư mục sắp xếp các macro của một danh sách. Các macro cho mọi ứng dụng và các macro của từng ứng dụng có thư mục riêng. Cử chỉ, phím tắt, lệnh thoại, trình đơn và lối tắt trên màn hình chính vẫn chạy macro nằm trong thư mục như trước. Một thư mục cũng là một lệnh, mở trình đơn gồm các macro trong thư mục. Xem [](#macros-folder-command).

Để đưa một macro vào thư mục, chọn **Thư mục** trên màn hình của macro, rồi chọn thư mục. **Không có thư mục** đưa macro ra khỏi thư mục, còn **Thêm thư mục** tạo một thư mục và đưa macro vào đó. Khi thay đổi **Ứng dụng** của một macro, macro được đưa ra khỏi thư mục.

Màn hình của một thư mục có:

- **Thêm macro**: tạo một macro trong thư mục.
- **Xuất ra tệp**: lưu các macro trong thư mục. Xem [](#api-item-files).
- **Cử chỉ và phím tắt**: các cử chỉ, phím tắt và trình đơn mở trình đơn của thư mục. Xem [](#macros-folder-command).
- **Hiển thị trình đơn dưới dạng**: hiển thị trình đơn của thư mục dưới dạng **Danh sách** hoặc **Lưới**. Khi là **Lưới**, **Cột** xuất hiện bên dưới và đặt số cột. Xem [](#commands-menu-grid).
- **Đổi tên**: đổi tên thư mục. Khi đổi tên thành tên của một thư mục khác trong danh sách, các macro được chuyển vào thư mục đó; các cử chỉ, phím và trình đơn của thư mục được đổi tên bị xoá.
- **Xoá thư mục**: xoá thư mục, sau khi bạn xác nhận. Các macro trong thư mục không bị xoá mà được đưa ra khỏi thư mục. Các cử chỉ, phím và trình đơn mở thư mục bị xoá.
- Các macro trong thư mục.

Thư mục được lưu trong tệp mục, bản sao lưu chế độ cài đặt và **Đồng bộ hoá cài đặt**. Một macro được nhập từ tệp mà không có thư mục sẽ ở lại thư mục của macro mà nó thay thế. Bản tải lên thư mục SandFly không gồm thư mục macro.

#### Chạy macro từ một thư mục {#macros-folder-command}

Mỗi thư mục là một lệnh trong danh mục **Macro**: **Thư mục macro** và tên thư mục, và với thư mục của một ứng dụng, thêm tên ứng dụng sau đó. Lệnh này mở trình đơn gồm các macro trong thư mục, theo thứ tự trên màn hình của thư mục. Chọn một macro để chạy macro đó. Thư mục không có macro sẽ đọc “Không có mục trong trình đơn.”

Để gán cử chỉ hoặc phím tắt cho một thư mục:

1. Trong phần cài đặt SandFly, chọn **Macro**, rồi chọn thư mục. Với thư mục của một ứng dụng, chọn ứng dụng trước.
2. Chọn **Cử chỉ và phím tắt**.
3. Chọn **Thêm cử chỉ**, hoặc chọn **Phím tắt**. Xem [](#commands-assign).

Trên cùng màn hình đó, **Thêm vào trình đơn SandFly** và **Thêm vào trình đơn cạnh** thêm thư mục vào một trình đơn. Trong trình đơn SandFly và trong trình đơn tuỳ chỉnh, một thư mục là trình đơn con gồm các macro của thư mục. Thư mục cũng có trong danh mục **Macro** của **Lệnh**, và của danh sách lệnh cho trình đơn, chế độ điều khiển chức năng đọc tuỳ chỉnh và lệnh thoại.

Trình đơn liệt kê các macro trong thư mục khi mở, nên các macro được thêm vào thư mục sau đó cũng có trong trình đơn. Khi đổi tên thư mục, các cử chỉ, phím và trình đơn của thư mục vẫn được giữ.

### Màn hình của một macro {#macros-macro-screen}

Màn hình của một macro có:

- **Chạy ngay**: chạy macro. Khi SandFly đang tắt, mục này hiện “SandFly đang tắt”.
- **Thêm bước**: thêm một bước. Bên dưới mục này, SandFly hiện vị trí của bước: **Ở cuối**, **Ở đầu** hoặc sau một bước. Bước mới được đặt sau bước bạn thêm gần nhất, để các bước thêm sau **Nếu** hoặc một vòng lặp nằm trong khối của bước đó.
- **Ghi các bước**: ghi các bước vào vị trí mà **Thêm bước** thêm bước. Xem [](#macros-record).
- **Chỉ chạy khi**: một điều kiện phải được đáp ứng để macro chạy. **Luôn luôn** theo mặc định. Khi điều kiện không được đáp ứng, macro không làm gì, và **Chạy ngay** thông báo “Macro không chạy. Chỉ chạy khi: chưa đáp ứng”. Xem [](#macros-conditions).
- **Ứng dụng**: ứng dụng mà macro chạy trong đó, hoặc **Tất cả ứng dụng** (mặc định). Macro gắn với một ứng dụng chỉ chạy khi ứng dụng đó ở phía trước; ở nơi khác, **Chạy ngay** thông báo “Chưa chạy macro. Macro chỉ chạy trong” và tên ứng dụng.
- **Thư mục**: thư mục chứa macro, hoặc **Không có thư mục**. Xem [](#macros-folders).
- **Chạy khi một thiết bị âm thanh kết nối** và **Chạy khi một thiết bị âm thanh ngắt kết nối**: chạy macro khi một thiết bị âm thanh kết nối hoặc ngắt kết nối: **Thiết bị bất kỳ**, **Thiết bị Bluetooth**, **Tai nghe có dây** (gồm cả thiết bị âm thanh USB), hoặc một thiết bị theo tên. Danh sách có tên các thiết bị đang kết nối và các thiết bị đã từng kết nối. **Tắt** theo mặc định. Xem [](#macros-audio-devices).
- **Hiện trong Thao tác**: đưa macro vào trình đơn **Thao tác** và chế độ điều khiển chức năng đọc **Thao tác** của mọi mục trong ứng dụng của macro, hoặc trong mọi ứng dụng với **Tất cả ứng dụng**, sau các thao tác của ứng dụng. Chọn macro ở đó để chạy macro. Tắt theo mặc định.
- **Chỉ hiện trong Thao tác khi**: hiện khi **Hiện trong Thao tác** đang bật. Một điều kiện phải được đáp ứng để mục đang được lấy tiêu điểm liệt kê macro. Khi có điều kiện, macro được tính là một thao tác của mục cho **Tự động đổi chế độ điều khiển chức năng đọc**, nên chế độ điều khiển chức năng đọc **Thao tác** được chọn trên mục đó; khi không có điều kiện thì không.
- **Dừng không thông báo khi Không tìm thấy hoặc Hết thời gian chờ**: macro dừng mà không đọc gì khi không tìm thấy mục của một bước hoặc khi **Chờ đến khi** hết thời gian. Tắt theo mặc định.
- **Các bước**: các bước theo thứ tự. Các bước nằm trong **Nếu** hoặc một vòng lặp được thụt lề.
- **Cử chỉ và phím tắt**: các cử chỉ, phím mũi tên, ô chữ nổi và phím tắt chạy macro.
- **Thêm vào màn hình chính**: thêm một lối tắt trên màn hình chính để chạy macro trên màn hình mà bạn mở lối tắt. Khi đổi tên macro, lối tắt cũng được đổi tên; khi xoá macro, lối tắt bị vô hiệu hoá. Không phải trình chạy ứng dụng nào cũng hỗ trợ lối tắt.
- **Đổi tên**, **Xuất ra tệp**, **Tải lên thư mục SandFly** và **Xoá macro**. Bản tải lên gồm cả các macro mà macro này chạy. Xem [](#profiles-item-directory).

Chọn một bước để dùng các thao tác sau, đây cũng là các thao tác hỗ trợ tiếp cận trên bước: **Chỉnh sửa**, **Thêm bước sau**, **Di chuyển lên**, **Di chuyển xuống**, **Di chuyển lên đầu**, **Di chuyển xuống cuối**, **Di chuyển lên trước…** và **Xoá**. **Di chuyển lên trước…** liệt kê các bước khác và di chuyển bước này lên ngay trước bước bạn chọn. Khi xoá **Nếu** hoặc một vòng lặp, SandFly cũng xoá các bước **Nếu không thì nếu**, **Nếu không** và bước kết thúc của khối, và giữ lại các bước bên trong. Một macro có tối đa 200 bước.

Khi các khối của một macro không khớp nhau, chẳng hạn như **Nếu** không có **Hết nếu**, màn hình hiện bước đó và vấn đề trong **Các bước**, và macro không chạy.

### Các bước {#macros-steps}

**Thêm bước** có các bước sau:

- **Chạy lệnh**: chạy bất kỳ lệnh nào trừ macro. Chọn một danh mục, rồi chọn lệnh.
- **Nhấn vào mục**: kích hoạt mục đầu tiên trên màn hình có văn bản hoặc nội dung mô tả chứa một văn bản, không phân biệt chữ hoa và chữ thường. Mục có toàn bộ văn bản là văn bản đó được ưu tiên. SandFly chờ mục xuất hiện, mặc định là 3 giây, đặt bằng **Số giây chờ mục**.
- **Nhấn tại vị trí**: nhấn vào màn hình tại một toạ độ X và Y tính bằng pixel từ góc trên cùng bên trái. Cần Android 11 trở lên.
- **Chạm và giữ mục**: chạm vào tâm của một mục trong **Số giây giữ** (mặc định là 1 giây), rồi nhấc ngón tay tại chỗ, hoặc trượt lên, xuống, sang trái hay sang phải một khoảng tính bằng dp trước khi nhấc. Dùng cho các nút hoạt động trong khi được giữ, chẳng hạn như nút tin nhắn thoại của ứng dụng trò chuyện. Cần Android 11 trở lên.
- **Đặt tiêu điểm vào mục**: tìm một mục như **Nhấn vào mục** và di chuyển tiêu điểm hỗ trợ tiếp cận đến mục đó, SandFly đọc mục đó.
- **Đọc mục**: tìm một mục như **Nhấn vào mục** và đọc tên của mục mà không di chuyển tiêu điểm.
- **Nhấn và giữ hoặc cuộn một mục**: nhấn và giữ, cuộn tới hoặc cuộn lùi một mục một số lần. Với mục không thực hiện được thao tác đó, SandFly dùng mục gần nhất xung quanh có thể thực hiện, chẳng hạn như thanh tua. Thao tác cuộn không có văn bản của mục sẽ cuộn danh sách lớn nhất trên màn hình.
- **Đọc văn bản**: đọc một văn bản.
- **Nhập văn bản**: nhập một văn bản vào trường chỉnh sửa đang được lấy tiêu điểm, tại con trỏ. Với **Thay văn bản trong trường**, văn bản này thay thế văn bản của trường.
- **Mở ứng dụng**: mở một ứng dụng.
- **Bước khác**: các bước thực hiện bên ngoài màn hình. Xem [](#macros-more-steps).
- **Chờ**: chờ một số giây, tối đa 600.
- **Chờ đến khi**: chờ đến khi một điều kiện được đáp ứng. **Số giây chờ** mặc định là 10; macro dừng khi hết thời gian.
- **Nếu**, **Nếu không thì nếu**, **Nếu không** và **Hết nếu**: chạy các bước của nhánh đầu tiên có điều kiện được đáp ứng. Xem [](#macros-if).
- **Lặp lại**, **Lặp lại khi**, **Hết lặp lại** và **Thoát vòng lặp**: chạy các bước nhiều lần. Xem [](#macros-repeat).
- **Dừng macro**: dừng macro.

Khi một bước không thành công, SandFly đọc “Macro đã dừng. Thất bại:” và bước đó, rồi macro dừng. Khi không tìm thấy mục của một bước, SandFly đọc “Macro đã dừng. Không tìm thấy:” và văn bản của mục. Khi **Chờ đến khi** hết thời gian, SandFly đọc “Macro đã dừng. Hết thời gian chờ:” và bước đó. Khi **Dừng không thông báo khi Không tìm thấy hoặc Hết thời gian chờ** bật, macro dừng mà không đọc gì trong hai trường hợp này.

#### Tìm mục {#macros-find-items}

Các bước và điều kiện tìm một mục có các trường sau:

- **Văn bản của mục**: văn bản cần tìm.
- **Biểu thức chính quy**: xử lý **Văn bản của mục** như một biểu thức chính quy, khớp ở bất kỳ vị trí nào trong văn bản và không phân biệt chữ hoa và chữ thường. Nhóm lặp lại không thể chứa phép lặp hoặc `|`, chẳng hạn như `(a+)+`. Xem [](#speech-regular-expressions).
- **Khớp trong**: nơi tìm. **Mọi văn bản** (mặc định), hoặc chỉ **Văn bản**, **Nội dung mô tả**, **Gợi ý**, **Trạng thái**, **Chú giải công cụ** hoặc **ID tài nguyên**. ID tài nguyên khớp dù có hay không có tên gói, nên `send` khớp với `com.example:id/send`.
- **Loại mục**, trừ trong **Tiêu điểm nằm trong một mục**: **Mọi loại** (mặc định), hoặc chỉ các mục **Có thể nhấp**, **Có thể nhấn giữ**, **Có thể chỉnh sửa**, **Có thể cuộn**, **Có thể điều chỉnh**, **Có thể đánh dấu**, **Đã đánh dấu**, **Đã chọn**, **Tiêu đề** hoặc **Đã bật**. Với **Có thể nhấp**, **Nhấn vào mục** nhấn vào nút chứ không nhấn vào tiêu đề có cùng văn bản. Các điều kiện hỏi loại mục sau văn bản.

Để xem một mục có gì trong mỗi trường và thuộc những loại mục nào, dùng **Kiểm tra mục đang có tiêu điểm**. Xem [](#macros-inspect).

#### Bước khác {#macros-more-steps}

- **Phát âm thanh**: phát một trong các âm thanh của SandFly.
- **Rung** và **Phát âm báo**.
- **Sao chép văn bản**: sao chép một văn bản vào bảng nhớ tạm.
- **Mở đường liên kết**: mở một địa chỉ.
- **Mở trang cài đặt**: mở một trang trong phần cài đặt Android, chẳng hạn như Wi-Fi, Bluetooth hoặc Pin.
- **Chia sẻ văn bản**: mở màn hình chia sẻ với một văn bản.
- **Đặt âm lượng**: đặt âm lượng của một luồng âm thanh theo tỷ lệ phần trăm, chẳng hạn như nội dung nghe nhìn, chuông hoặc hỗ trợ tiếp cận.
- **Đặt chế độ chuông**: bình thường, rung hoặc im lặng.
- **Cài đặt thiết bị**: thay đổi một tuỳ chọn điều khiển trong bảng cài đặt nhanh của SandFly, chẳng hạn như Wi-Fi, đèn pin, chế độ Không làm phiền hoặc độ sáng: **Bật**, **Tắt** hoặc **Bật hoặc tắt** cho nút chuyển; một số, một tỷ lệ phần trăm như 50%, hoặc +1 hay -1 cho thanh trượt; một lựa chọn, hoặc lựa chọn tiếp theo, cho mục có nhiều lựa chọn. Xem [](#display).
- **Phím nội dung nghe nhìn**: **Phát hoặc tạm dừng**, **Phát**, **Tạm dừng**, **Tiếp theo**, **Trước**, **Dừng**, **Tua lại** hoặc **Tua đi**.
- **Đặt hẹn giờ**: một số giây, tối đa 86.400, kèm nhãn không bắt buộc.
- **Đặt báo thức**: một giờ như 08:30, kèm nhãn không bắt buộc.
- **Gọi**: gọi đến một số điện thoại.
- **Gửi tin nhắn**: soạn tin nhắn tới một số điện thoại.
- **Mở máy ảnh**: để chụp ảnh hoặc quay video.
- **Nhấn phím**: nhấn các phím, chẳng hạn như `tab enter`. Cần Shizuku. Xem [](#updates).
- **Hiện thông điệp**: hiện một hộp thoại có văn bản và chờ đến khi bạn đóng hộp thoại.
- **Đặt giá trị**: lưu một văn bản dưới dạng giá trị có tên.
- **Tải đường liên kết**: lưu văn bản tại một địa chỉ https dưới dạng giá trị.
- **Dịch văn bản**: dịch một văn bản sang ngôn ngữ của thiết bị và lưu dưới dạng giá trị. Xem [](#translation).
- **Hỏi AI**: gửi một văn bản, chẳng hạn như `Tóm tắt nội dung này: {clipboard}`, tới dịch vụ AI đang dùng và lưu câu trả lời dưới dạng giá trị. Chỉ gửi văn bản, không gửi ảnh chụp màn hình. Với SandFly Pro, yêu cầu được tính vào hạn mức hằng tháng. Khi không có dịch vụ AI hoặc yêu cầu không thành công, macro dừng. Xem [](#descriptions-ai-services).

Tên giá trị dùng chữ cái, chữ số, dấu chấm, dấu gạch ngang và dấu gạch dưới. Giá trị được giữ giữa các lần chạy, dùng chung cho mọi macro của bạn.

Văn bản của **Đọc văn bản**, **Nhập văn bản** và các bước ở trên có thể chứa giá trị dưới dạng `{name}`, và các giá trị sau có ở mọi lần chạy: `{item}`, văn bản của mục đang được lấy tiêu điểm; `{clipboard}`; `{time}`; `{date}`; `{battery}`, mức pin; `{audio}`, tên của các thiết bị âm thanh đang kết nối, chẳng hạn như tai nghe Bluetooth, phân tách bằng dấu phẩy; và `{device.wifi}` cùng các giá trị tương tự, trạng thái của một chế độ cài đặt thiết bị.

Để thêm một giá trị vào văn bản, chọn **Chèn giá trị** bên dưới trường văn bản, rồi chọn giá trị. Các giá trị mà các bước của bạn lưu được liệt kê trước. SandFly nhập tên của giá trị tại con trỏ, trong dấu ngoặc nhọn. Một văn bản có thể có tối đa 10.000 ký tự, và một giá trị cũng vậy.

### Điều kiện {#macros-conditions}

Một điều kiện là một danh sách các phép kiểm tra. **Nếu**, **Nếu không thì nếu**, **Lặp lại khi**, **Chờ đến khi**, **Chỉ chạy khi** và **Chỉ hiện trong Thao tác khi** đều có một điều kiện. Chọn bước, hoặc chế độ cài đặt, để mở điều kiện của bước hoặc chế độ cài đặt đó.

Màn hình điều kiện có **Thêm điều kiện** và **Điều kiện**, và với **Chờ đến khi** thì có thêm **Số giây chờ**. Điều kiện không có phép kiểm tra nào luôn được đáp ứng.

Các phép kiểm tra là:

- **Mục trên màn hình**: trên màn hình có một mục có văn bản, và thuộc một loại mục nếu bạn chọn. Xem [](#macros-find-items).
- **Mục có tiêu điểm**: mục có tiêu điểm hỗ trợ tiếp cận, hoặc các mục bên trong mục đó, có một văn bản, một loại mục, hoặc cả hai. Văn bản là không bắt buộc.
- **Tiêu điểm nằm trong một mục**: mục đang được lấy tiêu điểm nằm trong một mục có văn bản, hoặc chính là mục đó, chẳng hạn như trình phát video được tìm theo ID tài nguyên.
- **Ứng dụng ở phía trước**: một ứng dụng đang ở phía trước.
- **Bàn phím đang hiện**: bàn phím ảo đang hiện.
- **Màn hình đã khoá**: màn hình khoá đang hiện.
- **Giá trị**: một giá trị chứa một văn bản, hoặc, khi **Chứa** để trống, giá trị đã được đặt. Tên cũng có thể là một trong các giá trị có ở mọi lần chạy, không có dấu ngoặc nhọn, chẳng hạn như `battery`, `audio` hoặc `device.bluetooth`; một chế độ cài đặt thiết bị dạng nút chuyển có giá trị `on` hoặc `off`, nên `device.bluetooth` cho biết Bluetooth có bật hay không, chứ không cho biết có thiết bị nào đang kết nối hay không. `audio` được đặt khi có thiết bị âm thanh đang kết nối. Với **Biểu thức chính quy**, văn bản là một biểu thức chính quy, được tìm ở bất kỳ vị trí nào trong giá trị và không phân biệt chữ hoa và chữ thường. Xem [](#speech-regular-expressions).

Khi một điều kiện đã có phép kiểm tra, **Thêm điều kiện** trước tiên hỏi **Nối bằng và** hoặc **Nối bằng hoặc**. Chọn một phép kiểm tra để dùng các thao tác sau:

- **Chỉnh sửa**.
- **Đổi thành**: đảo ngược phép kiểm tra, chẳng hạn như **Bàn phím đang ẩn**, **Màn hình đã mở khoá**, **Không có mục trên màn hình** hoặc **Ứng dụng không ở phía trước**.
- **Nối bằng và** hoặc **Nối bằng hoặc**, cho các phép kiểm tra sau phép kiểm tra đầu tiên.
- **Di chuyển lên**, **Di chuyển xuống**, **Di chuyển lên đầu**, **Di chuyển xuống cuối**, **Di chuyển lên trước…** và **Xoá**.

“Và” được xét trước “hoặc”: điều kiện được đáp ứng khi mọi phép kiểm tra trong một nhóm bất kỳ do “hoặc” ngăn cách đều được đáp ứng. Một điều kiện có tối đa 20 phép kiểm tra.

#### Nếu {#macros-if}

**Thêm bước** > **Nếu** hỏi một phép kiểm tra rồi thêm **Nếu** cùng **Hết nếu** của bước đó. Các bước bạn thêm tiếp theo nằm giữa hai bước này. **Nếu không thì nếu** thêm một nhánh khác có điều kiện, còn **Nếu không** thêm một nhánh cho trường hợp không điều kiện nào trước đó được đáp ứng. **Nếu không thì nếu** hoặc **Nếu không** thêm ngay sau **Hết nếu** được đặt trước **Hết nếu**.

#### Lặp lại {#macros-repeat}

- **Lặp lại**: chạy các bước cho đến **Hết lặp lại** một số lần, từ 1 đến 1.000.
- **Lặp lại khi**: chạy các bước cho đến **Hết lặp lại** trong khi một điều kiện được đáp ứng, tối đa 1.000 lần trong một lần chạy macro. Sau 1.000 lần, SandFly đọc “Macro đã dừng. Đã lặp lại 1000 lần:” và bước đó, rồi macro dừng. Khi một bước có mục không thành công bên trong **Lặp lại khi** và điều kiện không còn được đáp ứng, vòng lặp kết thúc và macro tiếp tục sau **Hết lặp lại**.
- **Thoát vòng lặp**: tiếp tục sau **Hết lặp lại** của vòng lặp chứa bước này.

**Thêm bước** thêm một vòng lặp cùng **Hết lặp lại** của vòng lặp đó, và các bước bạn thêm tiếp theo nằm bên trong vòng lặp.

Để cuộn một danh sách cho đến khi một mục xuất hiện rồi mở mục đó:

1. Thêm **Lặp lại khi** với phép kiểm tra **Mục trên màn hình**, văn bản của mục, rồi dùng **Đổi thành** để phép kiểm tra thành **Không có mục trên màn hình**.
2. Thêm **Nhấn và giữ hoặc cuộn một mục**, **Di chuyển về phía trước**, không có văn bản của mục.
3. Sau **Hết lặp lại**, thêm **Nhấn vào mục** với văn bản của mục.

### Ghi macro {#macros-record}

SandFly có thể ghi các bước của một macro khi bạn thực hiện chúng trong ứng dụng.

Để ghi một macro mới:

1. Đi đến màn hình nơi macro bắt đầu.
2. Dùng lệnh **Ghi macro** trong danh mục **Macro**. Trước tiên, hãy gán lệnh này cho một cử chỉ hoặc thêm lệnh vào trình đơn SandFly. Xem [](#commands-assign) và [](#commands-edit-menu).
3. SandFly tạo một macro có tên “Bản ghi” kèm ngày giờ, và hiện thông báo **Đang ghi các bước của macro**.
4. Thực hiện các bước.
5. Để dừng, dùng lại **Ghi macro**, dùng **Dừng macro**, hoặc mở thông báo. SandFly mở macro và liệt kê các bước đã ghi.
6. Chọn **Lưu** để thêm các bước, **Ghi lại lần nữa** để bắt đầu lại, hoặc **Huỷ**. **Huỷ** xoá macro.

Để ghi các bước vào một macro có sẵn, chọn **Ghi các bước** trên màn hình của macro đó. SandFly quay lại ứng dụng đã mở trước phần cài đặt, hoặc mở ứng dụng của macro, rồi ghi. Các bước được đặt ở vị trí mà **Thêm bước** thêm bước.

SandFly ghi các thao tác nhấn và nhấn giữ trên mục, bằng cách chạm hoặc bằng SandFly, thao tác cuộn, văn bản đã nhập, ứng dụng mở từ trình chạy ứng dụng, và các lệnh **Quay lại**, **Màn hình chính**, **Tổng quan**, **Thông báo**, **Cài đặt nhanh**, **Tất cả ứng dụng**, **Chọn tất cả**, **Sao chép**, **Cắt** và **Dán**. Lệnh thông báo, Cài đặt nhanh, tổng quan hoặc tất cả ứng dụng dùng để dừng ghi ở cuối bị bỏ qua. Văn bản nhập trong trường mật khẩu và các màn hình của SandFly không được ghi.

Các bước đã ghi cũng chứa những gì mà các thao tác ngụ ý:

- Thao tác cuộn trong danh sách theo sau là thao tác nhấn vào một mục trong danh sách đó trở thành **Lặp lại khi** cuộn cho đến khi mục có trên màn hình, rồi đến thao tác nhấn.
- Một thao tác, hoặc một chuỗi thao tác, thực hiện nhiều lần liên tiếp trở thành **Lặp lại**, hoặc **Lặp lại khi** mục đầu tiên được nhấn có trên màn hình, nếu mục đó đã biến mất sau lần cuối.
- Thao tác nhấn bật hoặc tắt nút chuyển hay hộp đánh dấu chỉ chạy khi nút đó đang tắt hoặc đang bật.
- Thao tác nhấn trong trình chạy ứng dụng để mở một ứng dụng trở thành **Mở ứng dụng**.
- Khi thao tác đầu tiên diễn ra trong ứng dụng ở phía trước lúc bắt đầu, macro mở ứng dụng đó trước nếu ứng dụng không ở phía trước.

Các bước đã ghi tìm mục theo toàn bộ văn bản, dưới dạng biểu thức chính quy. Chỉnh sửa các bước sau đó để tìm mục theo một phần văn bản.

### Chạy macro {#macros-run}

- Một cử chỉ, phím tắt, phím mũi tên hoặc ô chữ nổi được gán cho macro. Xem [](#commands-assign).
- Một mục trình đơn: thêm macro vào trình đơn SandFly, một trình đơn tuỳ chỉnh hoặc một chế độ điều khiển chức năng đọc tuỳ chỉnh từ danh mục **Macro**. Xem [](#commands).
- Trình đơn hoặc chế độ điều khiển chức năng đọc **Thao tác**, khi **Hiện trong Thao tác** đang bật.
- Một lối tắt trên màn hình chính, bằng **Thêm vào màn hình chính**.
- Một lệnh thoại: nói tên của macro, hoặc “chạy macro” và tên. Một lệnh thoại tuỳ chỉnh cũng có thể chạy macro. Xem [](#voice-commands).
- Một thiết bị âm thanh kết nối hoặc ngắt kết nối, với **Chạy khi một thiết bị âm thanh kết nối** hoặc **Chạy khi một thiết bị âm thanh ngắt kết nối**. Xem [](#macros-audio-devices).
- **Chạy ngay** trên màn hình của macro.

Trong danh mục **Macro** của danh sách lệnh, chẳng hạn như khi bạn thêm cử chỉ, phím tắt hoặc phím của màn hình chữ nổi, các macro được liệt kê theo thư mục và ứng dụng, theo thứ tự sau:

- Mỗi thư mục chứa macro cho mọi ứng dụng, có tên là **Thư mục macro** và tên thư mục.
- **Tất cả ứng dụng**: các macro cho mọi ứng dụng không nằm trong thư mục nào.
- Với mỗi ứng dụng: từng thư mục của ứng dụng, có tên là **Thư mục macro**, tên thư mục và tên ứng dụng, sau đó là ứng dụng, với các macro của ứng dụng không nằm trong thư mục nào.
- **Macro**: các lệnh thư mục, **Dừng macro** và **Ghi macro**.

Khi bắt đầu một macro, macro đang chạy sẽ dừng. Lệnh **Dừng macro** dừng macro đang chạy. Khi xoá một macro, SandFly xoá macro đó khỏi các cử chỉ, phím và trình đơn chạy macro.

### Chạy macro khi một thiết bị âm thanh kết nối {#macros-audio-devices}

Để chạy một macro khi tai nghe kết nối, chẳng hạn như macro có bước **Đọc văn bản** đọc `{battery}` và bước chạy lệnh **Đọc thông báo**:

1. Mở macro.
2. Chọn **Chạy khi một thiết bị âm thanh kết nối**.
3. Chọn **Thiết bị bất kỳ**, **Thiết bị Bluetooth**, **Tai nghe có dây** hoặc tên của thiết bị.

Macro chạy khoảng 1,5 giây sau khi thiết bị kết nối, khi màn hình bật hoặc tắt, và cả khi điện thoại bị khoá. Một thiết bị ngắt kết nối rồi kết nối lại trong khoảng thời gian đó không chạy macro. Macro không chạy cho các thiết bị đã kết nối lúc SandFly khởi động, khi SandFly tạm dừng hoặc khi một macro khác đang chạy. **Chỉ chạy khi** và **Ứng dụng** vẫn áp dụng. Khi một thiết bị chạy nhiều macro, các macro chạy lần lượt.

Một lần chạy bắt đầu theo cách này có các giá trị sau: `{audio.device}`, tên của thiết bị; `{audio.type}`, `bluetooth` hoặc `wired`; và `{audio.connected}`, `on` khi thiết bị kết nối và `off` khi thiết bị ngắt kết nối.

### Kiểm tra mục cho macro {#macros-inspect}

**Kiểm tra mục đang có tiêu điểm**, một lệnh trong danh mục **Chế độ cài đặt cho nhà phát triển**, mở **Chi tiết mục** cho mục đang được lấy tiêu điểm. Cửa sổ có các tiêu đề sau:

- **Văn bản**: văn bản, nội dung mô tả, gợi ý và trạng thái của mục, đặt tên như trong **Khớp trong**.
- **Loại mục**: các loại mục mà mục thuộc về, chẳng hạn như **Có thể nhấp** hoặc **Tiêu đề**.
- **Mục bên trong**: văn bản của các mục bên trong mục đó.
- **Chi tiết cho tập lệnh**: ID tài nguyên, vai trò, lớp và các chi tiết khác mà tập lệnh dùng.
- **Thuộc tính**: các trạng thái, chẳng hạn như đã đánh dấu, có thể lấy tiêu điểm hoặc mật khẩu; các thao tác, với nhãn mà ứng dụng đặt cho chúng; hàng và cột trong danh sách hoặc bảng; đường viền trên màn hình; loại và tiêu đề của cửa sổ; số mục nằm trực tiếp bên trong; và độ sâu, tức số mục mà mục này nằm bên trong.
- **Ứng dụng**: ứng dụng, hoạt động và cửa sổ.

Kích hoạt một dòng để sao chép giá trị của dòng đó. **Sao chép tất cả** sao chép mọi chi tiết dưới dạng văn bản. Trong các bản dựng có tập lệnh, **Thêm quy tắc cho mục này** mở trình tạo tập lệnh với mục đó. Xem [](#scripts).

**Sao chép chi tiết mục** sao chép cùng các chi tiết đó mà không mở cửa sổ, và đọc “Đã sao chép chi tiết mục”. **Sao chép cây màn hình** sao chép mọi mục trên màn hình dưới dạng văn bản, mỗi mục một dòng với lớp, ID, vai trò, trạng thái và văn bản của mục, để viết tập lệnh.

Có thể thêm **Kiểm tra mục đang có tiêu điểm**, **Sao chép chi tiết mục** và **Sao chép cây màn hình** vào trình đơn SandFly; các lệnh này tắt theo mặc định. Để kiểm tra một mục, di chuyển tiêu điểm đến mục đó, rồi mở trình đơn SandFly và chọn **Kiểm tra mục đang có tiêu điểm**: cửa sổ hiện mục có tiêu điểm trước khi mở trình đơn.

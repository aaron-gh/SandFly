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

### Màn hình Macro {#macros-screen}

Màn hình **Macro** có:

- **Thêm macro**: tạo một macro cho mọi ứng dụng.
- **Thêm ứng dụng**: chọn một ứng dụng và mở danh sách macro của ứng dụng đó, nơi **Thêm macro** tạo một macro chỉ chạy trong ứng dụng đó.
- **Nhập từ tệp** và **Xuất ra tệp**: đọc macro từ một tệp, hoặc lưu mọi macro vào một tệp. Trong danh sách của một ứng dụng, **Xuất ra tệp** lưu các macro của ứng dụng đó. Xem [](#api-item-files).
- **SandFly directory**: các macro do người dùng SandFly tải lên. Xem [](#profiles-item-directory).
- **Tất cả ứng dụng**: các macro chạy trong mọi ứng dụng.
- **Ứng dụng**: mỗi ứng dụng có macro, kèm số macro của ứng dụng đó. Chọn một ứng dụng để mở danh sách của ứng dụng đó.

Macro cũng được lưu trong bản sao lưu chế độ cài đặt. Xem [](#profiles).

### Màn hình của một macro {#macros-macro-screen}

Màn hình của một macro có:

- **Chạy ngay**: chạy macro. Khi SandFly đang tắt, mục này hiện “SandFly đang tắt”.
- **Thêm bước**: thêm một bước. Bên dưới mục này, SandFly hiện vị trí của bước: **Ở cuối**, **Ở đầu** hoặc sau một bước. Bước mới được đặt sau bước bạn thêm gần nhất, để các bước thêm sau **Nếu** hoặc một vòng lặp nằm trong khối của bước đó.
- **Ghi các bước**: ghi các bước vào vị trí mà **Thêm bước** thêm bước. Xem [](#macros-record).
- **Chỉ chạy khi**: một điều kiện phải được đáp ứng để macro chạy. **Luôn luôn** theo mặc định. Khi điều kiện không được đáp ứng, macro không làm gì, và **Chạy ngay** thông báo “Macro không chạy. Chỉ chạy khi: chưa đáp ứng”. Xem [](#macros-conditions).
- **Ứng dụng**: ứng dụng mà macro chạy trong đó, hoặc **Tất cả ứng dụng** (mặc định). Macro gắn với một ứng dụng chỉ chạy khi ứng dụng đó ở phía trước; ở nơi khác, **Chạy ngay** thông báo “Chưa chạy macro. Macro chỉ chạy trong” và tên ứng dụng.
- **Hiện trong Thao tác**: đưa macro vào trình đơn **Thao tác** và chế độ điều khiển chức năng đọc **Thao tác** của mọi mục trong ứng dụng của macro, hoặc trong mọi ứng dụng với **Tất cả ứng dụng**, sau các thao tác của ứng dụng. Chọn macro ở đó để chạy macro. Tắt theo mặc định.
- **Chỉ hiện trong Thao tác khi**: hiện khi **Hiện trong Thao tác** đang bật. Một điều kiện phải được đáp ứng để mục đang được lấy tiêu điểm liệt kê macro. Khi có điều kiện, macro được tính là một thao tác của mục cho **Tự động đổi chế độ điều khiển chức năng đọc**, nên chế độ điều khiển chức năng đọc **Thao tác** được chọn trên mục đó; khi không có điều kiện thì không.
- **Các bước**: các bước theo thứ tự. Các bước nằm trong **Nếu** hoặc một vòng lặp được thụt lề.
- **Cử chỉ và phím tắt**: các cử chỉ, phím mũi tên, ô chữ nổi và phím tắt chạy macro.
- **Thêm vào màn hình chính**: thêm một lối tắt trên màn hình chính để chạy macro trên màn hình mà bạn mở lối tắt. Khi đổi tên macro, lối tắt cũng được đổi tên; khi xoá macro, lối tắt bị vô hiệu hoá. Không phải trình chạy ứng dụng nào cũng hỗ trợ lối tắt.
- **Đổi tên**, **Xuất ra tệp**, **Upload to the SandFly directory** và **Xoá macro**. Bản tải lên gồm cả các macro mà macro này chạy. Xem [](#profiles-item-directory).

Chọn một bước để dùng các thao tác sau, đây cũng là các thao tác hỗ trợ tiếp cận trên bước: **Chỉnh sửa**, **Thêm bước sau**, **Di chuyển lên**, **Di chuyển xuống** và **Xoá**. Khi xoá **Nếu** hoặc một vòng lặp, SandFly cũng xoá các bước **Nếu không thì nếu**, **Nếu không** và bước kết thúc của khối, và giữ lại các bước bên trong. Một macro có tối đa 200 bước.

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

Khi một bước không thành công, SandFly đọc “Macro đã dừng. Thất bại:” và bước đó, rồi macro dừng. Khi không tìm thấy mục của một bước, SandFly đọc “Macro đã dừng. Không tìm thấy:” và văn bản của mục. Khi **Chờ đến khi** hết thời gian, SandFly đọc “Macro đã dừng. Hết thời gian chờ:” và bước đó.

#### Tìm mục {#macros-find-items}

Các bước và điều kiện tìm một mục có các trường sau:

- **Văn bản của mục**: văn bản cần tìm.
- **Biểu thức chính quy**: xử lý **Văn bản của mục** như một biểu thức chính quy, khớp ở bất kỳ vị trí nào trong văn bản và không phân biệt chữ hoa và chữ thường. Nhóm lặp lại không thể chứa phép lặp hoặc `|`, chẳng hạn như `(a+)+`.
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

Tên giá trị dùng chữ cái, chữ số, dấu chấm, dấu gạch ngang và dấu gạch dưới. Giá trị được giữ giữa các lần chạy, dùng chung cho mọi macro của bạn.

Văn bản của **Đọc văn bản**, **Nhập văn bản** và các bước ở trên có thể chứa giá trị dưới dạng `{name}`, và các giá trị sau có ở mọi lần chạy: `{item}`, văn bản của mục đang được lấy tiêu điểm; `{clipboard}`; `{time}`; `{date}`; `{battery}`, mức pin; và `{device.wifi}` cùng các giá trị tương tự, trạng thái của một chế độ cài đặt thiết bị.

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
- **Giá trị**: một giá trị chứa một văn bản, hoặc, khi **Chứa** để trống, giá trị đã được đặt. Với **Biểu thức chính quy**, văn bản là một biểu thức chính quy.

Khi một điều kiện đã có phép kiểm tra, **Thêm điều kiện** trước tiên hỏi **Nối bằng và** hoặc **Nối bằng hoặc**. Chọn một phép kiểm tra để dùng các thao tác sau:

- **Chỉnh sửa**.
- **Đổi thành**: đảo ngược phép kiểm tra, chẳng hạn như **Bàn phím đang ẩn**, **Màn hình đã mở khoá**, **Không có mục trên màn hình** hoặc **Ứng dụng không ở phía trước**.
- **Nối bằng và** hoặc **Nối bằng hoặc**, cho các phép kiểm tra sau phép kiểm tra đầu tiên.
- **Di chuyển lên**, **Di chuyển xuống** và **Xoá**.

“Và” được xét trước “hoặc”: điều kiện được đáp ứng khi mọi phép kiểm tra trong một nhóm bất kỳ do “hoặc” ngăn cách đều được đáp ứng. Một điều kiện có tối đa 20 phép kiểm tra.

#### Nếu {#macros-if}

**Thêm bước** > **Nếu** hỏi một phép kiểm tra rồi thêm **Nếu** cùng **Hết nếu** của bước đó. Các bước bạn thêm tiếp theo nằm giữa hai bước này. **Nếu không thì nếu** thêm một nhánh khác có điều kiện, còn **Nếu không** thêm một nhánh cho trường hợp không điều kiện nào trước đó được đáp ứng. **Nếu không thì nếu** hoặc **Nếu không** thêm ngay sau **Hết nếu** được đặt trước **Hết nếu**.

#### Lặp lại {#macros-repeat}

- **Lặp lại**: chạy các bước cho đến **Hết lặp lại** một số lần, từ 1 đến 1.000.
- **Lặp lại khi**: chạy các bước cho đến **Hết lặp lại** trong khi một điều kiện được đáp ứng, tối đa 1.000 lần trong một lần chạy macro. Sau 1.000 lần, SandFly đọc “Macro đã dừng. Đã lặp lại 1000 lần:” và bước đó, rồi macro dừng.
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
6. Chọn **Lưu** để thêm các bước, **Ghi lại lần nữa** để bắt đầu lại, hoặc **Hủy**. **Hủy** xoá macro.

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
- **Chạy ngay** trên màn hình của macro.

Khi bắt đầu một macro, macro đang chạy sẽ dừng. Lệnh **Dừng macro** dừng macro đang chạy. Khi xoá một macro, SandFly xoá macro đó khỏi các cử chỉ, phím và trình đơn chạy macro.

### Kiểm tra mục cho macro {#macros-inspect}

**Kiểm tra mục đang có tiêu điểm**, một lệnh trong danh mục **Chế độ cài đặt cho nhà phát triển**, mở **Chi tiết mục** cho mục đang được lấy tiêu điểm. Cửa sổ có các tiêu đề sau:

- **Văn bản**: văn bản, nội dung mô tả, gợi ý và trạng thái của mục, đặt tên như trong **Khớp trong**.
- **Loại mục**: các loại mục mà mục thuộc về, chẳng hạn như **Có thể nhấp** hoặc **Tiêu đề**.
- **Mục bên trong**: văn bản của các mục bên trong mục đó.
- **Chi tiết cho tập lệnh**: ID tài nguyên, vai trò, lớp và các chi tiết khác mà tập lệnh dùng.
- **Ứng dụng**: ứng dụng, hoạt động và cửa sổ.

Kích hoạt một dòng để sao chép giá trị của dòng đó. **Sao chép tất cả** sao chép mọi chi tiết dưới dạng văn bản. Trong các bản dựng có tập lệnh, **Thêm quy tắc cho mục này** mở trình tạo tập lệnh với mục đó. Xem [](#scripts).

**Sao chép chi tiết mục** sao chép cùng các chi tiết đó mà không mở cửa sổ, và đọc “Đã sao chép chi tiết mục”. **Sao chép cây màn hình** sao chép mọi mục trên màn hình dưới dạng văn bản, mỗi mục một dòng với lớp, ID, vai trò, trạng thái và văn bản của mục, để viết tập lệnh.

Có thể thêm **Kiểm tra mục đang có tiêu điểm**, **Sao chép chi tiết mục** và **Sao chép cây màn hình** vào trình đơn SandFly; các lệnh này tắt theo mặc định. Để kiểm tra một mục, di chuyển tiêu điểm đến mục đó, rồi mở trình đơn SandFly và chọn **Kiểm tra mục đang có tiêu điểm**: cửa sổ hiện mục có tiêu điểm trước khi mở trình đơn.

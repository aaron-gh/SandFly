## Bắt đầu {#getting-started}

SandFly là trình đọc màn hình cho Android. SandFly đọc nội dung trên màn hình bằng tính năng chuyển văn bản thành lời nói, phát âm thanh và rung, đồng thời thay đổi cách hoạt động của cử chỉ chạm để bạn có thể dùng thiết bị mà không cần nhìn màn hình. SandFly cũng có thể hiển thị màn hình trên màn hình chữ nổi và nhận dữ liệu nhập từ bàn phím chữ nổi trên màn hình hoặc bàn phím vật lý.

### Thiết bị và phiên bản Android {#getting-started-devices}

SandFly chạy trên:

- Điện thoại và máy tính bảng chạy Android 8 trở lên.
- Đồng hồ Wear OS. Xem [](#devices-watch).
- Android TV và Google TV. Xem [](#devices-tv).

Một số tính năng cần phiên bản Android mới hơn, và một số cần Shizuku hoặc root. Shizuku và root cấp cho SandFly các quyền mà Android chỉ cấp qua adb. Các mục mô tả những tính năng đó có ghi rõ điều này. Xem [](#updates-shizuku). SandFly Pro là gói thuê bao bổ sung các tính năng AI. Xem [](#pro).

### Cài đặt SandFly {#getting-started-install}

SandFly được phát hành dưới dạng tệp APK trên [trang bản phát hành SandFly](https://github.com/aaron-gh/SandFly/releases/latest). `sandfly.apk` dành cho điện thoại, máy tính bảng và TV, còn `sandfly-wear.apk` dành cho đồng hồ.

Bản dựng phát triển và các bản phát hành sau 0.8.0 còn có một APK nhỏ hơn cho mỗi loại bộ xử lý (ABI): `sandfly-arm64-v8a.apk`, `sandfly-armeabi-v7a.apk` và `sandfly-x86_64.apk`, và cho đồng hồ là `sandfly-wear-` theo sau là các tên tương tự. Hầu hết điện thoại dùng arm64-v8a. APK cho ABI khác không cài đặt được.

Để cài đặt SandFly trên điện thoại hoặc máy tính bảng:

1. Trên điện thoại, mở [bản phát hành mới nhất](https://github.com/aaron-gh/SandFly/releases/latest) trong trình duyệt.
2. Tải `sandfly.apk` xuống.
3. Mở tệp đã tải xuống.
4. Nếu Android yêu cầu, cho phép trình duyệt hoặc trình quản lý tệp cài đặt ứng dụng, sau đó quay lại và mở lại tệp.
5. Chọn **Cài đặt**.

SandFly được cài đặt thành một ứng dụng riêng, với chế độ cài đặt riêng, bên cạnh mọi trình đọc màn hình khác trên thiết bị. Sau đó, SandFly tự cài đặt các bản cập nhật. Xem [](#updates).

Lưu ý: Trên Android 13 trở lên, Android có thể chặn các dịch vụ hỗ trợ tiếp cận được cài đặt từ trình duyệt hoặc trình quản lý tệp. Nếu không bật được SandFly trong phần cài đặt hỗ trợ tiếp cận, hãy mở thông tin ứng dụng của SandFly trong phần cài đặt Android, mở trình đơn **Tùy chọn khác** và chọn **Cho phép chế độ cài đặt bị hạn chế**. Tên của các mục này có thể khác trên một số điện thoại.

#### Cài đặt từ máy tính {#getting-started-install-computer}

Trang [sandfly.dev/install](https://sandfly.dev/install) cài đặt SandFly qua cáp USB từ Chrome hoặc Edge trên máy tính, hoặc từ Chrome trên một điện thoại Android khác có bộ chuyển đổi USB OTG. Trang này cần bật **Gỡ lỗi qua USB** trong **Tùy chọn cho nhà phát triển** trên điện thoại; trang liệt kê các bước. Trang hiển thị bằng ngôn ngữ của trình duyệt; để dùng ngôn ngữ khác, hãy chọn ngôn ngữ đó trong **Ngôn ngữ** rồi chọn **Đổi ngôn ngữ**. Trang có các tùy chọn sau:

- **Cài đặt SandFly**, với **Bản phát hành ổn định** hoặc **Bản dựng phát triển**. Bật theo mặc định.
- **Gỡ phiên bản mới hơn đã cài đặt**: cần thiết để chuyển từ bản dựng phát triển sang bản phát hành ổn định. Tùy chọn này xóa chế độ cài đặt và các tệp đã tải xuống của SandFly; để giữ chế độ cài đặt, hãy xuất chế độ cài đặt trước. Xem [](#profiles-export).
- **Cấp quyền adb**: cấp các quyền mà Android chỉ cấp qua adb, chẳng hạn như thay đổi chế độ cài đặt bảo mật. Bật theo mặc định. Xem [](#updates-adb).
- **Bật SandFly và tắt các trình đọc màn hình khác**.
- **Hiển thị là được cài đặt từ Google Play**. Xem [](#updates-play-installer).
- **Phím tắt phím âm lượng**: **Không thay đổi** (mặc định), **SandFly**, hoặc **Shortcut Menu**. **Shortcut Menu** cài đặt Shortcut Menu, một trình đơn bật và tắt trình đọc màn hình.
- **Tắt Gỡ lỗi qua USB** và **Tắt Tùy chọn cho nhà phát triển** khi cài đặt xong. Bật theo mặc định.

Chọn **Kết nối và cài đặt**, sau đó cho phép gỡ lỗi qua USB trên điện thoại.

### Bật SandFly {#getting-started-turn-on}

Tắt mọi trình đọc màn hình khác trước khi bật SandFly. Nếu hai trình đọc màn hình cùng bật, cả hai đều đọc màn hình và cả hai đều xử lý cử chỉ.

1. Mở ứng dụng **Cài đặt** của Android.
2. Chuyển đến **Hỗ trợ tiếp cận**. Trên một số điện thoại, SandFly nằm trong mục con như **Ứng dụng đã cài đặt** hoặc **Ứng dụng đã tải xuống**.
3. Chọn **SandFly**.
4. Bật nút chuyển, sau đó xác nhận.

SandFly đọc "SandFly đang bật". Lần đầu tiên, SandFly mở hộp thoại bố cục cử chỉ và phần hướng dẫn. Xem [](#getting-started-first-start).

#### Bật và tắt SandFly bằng phím tắt hỗ trợ tiếp cận {#getting-started-shortcut}

Android có thể bật và tắt SandFly bằng phím tắt hỗ trợ tiếp cận, chẳng hạn như giữ cả hai phím âm lượng trong vài giây, hoặc bằng nút hỗ trợ tiếp cận. Để thiết lập phím tắt, chuyển đến **Cài đặt** > **Hỗ trợ tiếp cận** > **SandFly** trong phần cài đặt Android và bật phím tắt cho SandFly. Các phím tắt có sẵn tùy thuộc vào phiên bản Android và điện thoại.

### Những gì xảy ra trong lần đầu tiên {#getting-started-first-start}

Lần đầu tiên SandFly được bật, SandFly mở các màn hình sau theo thứ tự:

1. Hộp thoại **Chọn cử chỉ**, trên thiết bị có màn hình cảm ứng. Xem [](#getting-started-gesture-layout).
2. Phần hướng dẫn về SandFly. Xem [](#getting-started-tutorial).

Nếu bạn đã dùng phiên bản SandFly cũ hơn, SandFly mở các trang về tính năng mới của bản cập nhật thay cho phần hướng dẫn. Xem [](#getting-started-new-features).

Nếu Backtalk Aaron đã được cài đặt, trước tiên SandFly sao chép chế độ cài đặt và nhãn tùy chỉnh của Backtalk Aaron. Xem [](#getting-started-backtalk).

#### Chọn bố cục cử chỉ {#getting-started-gesture-layout}

Hộp thoại **Chọn cử chỉ** có hai nút:

- **Cử chỉ SandFly**: các cử chỉ mặc định của SandFly. Cử chỉ vuốt bằng hai ngón tay được chuyển đến ứng dụng, nơi chúng cuộn nội dung.
- **Cử chỉ VoiceOver**: các cử chỉ giống VoiceOver trên iPhone. Cử chỉ vuốt bằng hai ngón tay chạy lệnh SandFly, chẳng hạn như đọc từ đầu màn hình.

Đóng hộp thoại mà không chọn sẽ chọn cử chỉ SandFly. Nếu bạn rời hộp thoại bằng nút Màn hình chính, hộp thoại mở lại vào lần tiếp theo SandFly khởi động. Phần hướng dẫn mở sau khi bạn chọn và dạy các cử chỉ của bố cục bạn đã chọn.

Để thay đổi bố cục sau này, chuyển đến **Cử chỉ** > **Bố cục cử chỉ**. Xem [](#gestures).

#### Phần hướng dẫn về SandFly {#getting-started-tutorial}

Phần hướng dẫn về SandFly dạy các cử chỉ cơ bản bằng các bài học mà bạn thực hành trên màn hình. Phần hướng dẫn mở lần đầu tiên SandFly được bật. Để mở lại, chuyển đến **Trợ giúp và phản hồi** > **Hướng dẫn về SandFly**, hoặc dùng lệnh **Mở hướng dẫn**.

Phần hướng dẫn có 16 bài học trong năm chương:

- **Cơ bản**: Chào mừng, Khám phá bằng cách chạm, Di chuyển giữa các mục, Kích hoạt mục, Tạm dừng lời nói.
- **Đọc**: Chế độ điều khiển chức năng đọc, Đầu đề, Đọc liên tục.
- **Chế độ điều khiển và văn bản**: Cuộn danh sách, Thanh trượt, Thao tác, Nhập.
- **Di chuyển**: Quay lại, Màn hình chính và thông báo, Trình đơn SandFly, Lệnh hữu ích.
- **Thực hành**: Thực hành cử chỉ.

Mỗi bài học đưa ra một chỉ dẫn, chờ đến khi bạn thực hiện xong bằng cử chỉ của mình, sau đó đưa ra chỉ dẫn tiếp theo. Chỉ dẫn là mục đầu tiên sau tên bài học. SandFly đọc từng chỉ dẫn, kể cả khi âm thanh khác đang phát, và đọc lại chỉ dẫn sau 25 giây không có cử chỉ hoặc thao tác chạm, tối đa ba lần. Các chỉ dẫn nêu tên cử chỉ được chỉ định cho từng thao tác trong phần cài đặt cử chỉ của bạn. Nếu một thao tác không có cử chỉ, bước đó nêu rõ điều này, và **Bỏ qua bước** chuyển tiếp mà không cần thao tác đó.

Khi hoàn tất một bài học, SandFly đọc cử chỉ bắt đầu bài học tiếp theo và di chuyển tiêu điểm đến **Bài học tiếp theo**, theo sau là tên bài học. Bài học cuối cùng có **Hoàn tất hướng dẫn**.

Trong một bài học, các cử chỉ có thể rời khỏi phần hướng dẫn, chẳng hạn như Quay lại, Màn hình chính, ứng dụng gần đây và thông báo, không rời khỏi phần hướng dẫn. SandFly đọc việc mà cử chỉ đó lẽ ra đã thực hiện. Tắt lời nói và tạm dừng SandFly cũng hoạt động như vậy. Quay lại vẫn đóng bàn phím và trình đơn. Để chọn bài học khác hoặc rời khỏi phần hướng dẫn, dùng **Mục lục**. **Mục lục** liệt kê các bài học, cho biết bài nào đã xong và mở bất kỳ bài nào. **Đóng hướng dẫn** trong **Mục lục** đóng phần hướng dẫn.

Phần hướng dẫn chỉ tự mở vào lần đầu tiên SandFly khởi động. Khi mở lại, phần hướng dẫn bắt đầu ở bài học bạn đang học, hoặc ở bài học tiếp theo nếu bài đó đã xong.

Trong **Thực hành cử chỉ**, mỗi cử chỉ đọc tên của cử chỉ và lệnh được chỉ định cho cử chỉ đó, nhưng không chạy lệnh. Di chuyển đến mục tiếp theo và mục trước, và kích hoạt vẫn hoạt động để bạn có thể đến **Kết thúc thực hành**. Để mở trực tiếp bài học này, dùng **Trợ giúp và phản hồi** > **Thực hành cử chỉ**, hoặc **Thực hành cử chỉ** ở đầu màn hình **Cử chỉ**.

Lưu ý: Phần hướng dẫn chỉ nhận các cử chỉ mà SandFly nhận dạng. Nếu **Điều khiển cử chỉ trong SandFly** tắt trong **Chế độ cài đặt cho nhà phát triển**, Android nhận dạng cử chỉ, và các cử chỉ điều hướng của Android có thể rời khỏi phần hướng dẫn. Các bài học về thanh trượt và thao tác cần **Chế độ điều khiển chức năng đọc** > **Tự động đổi chế độ điều khiển chức năng đọc**, tùy chọn này bật theo mặc định.

#### Hướng dẫn dùng bàn phím {#getting-started-keyboard-tutorial}

Trên thiết bị có bàn phím vật lý và không có màn hình cảm ứng, lần đầu tiên SandFly mở **Hướng dẫn về bàn phím SandFly**. Phần này dạy các phím tắt trong sơ đồ phím của bạn qua 15 bài học, bao gồm **Danh sách phím tắt**, **Chế độ duyệt web** cho trang web và **Thực hành bàn phím**. Khi thiết bị có cả màn hình cảm ứng và bàn phím vật lý, **Hướng dẫn về SandFly** mở hộp thoại với **Hướng dẫn dùng màn hình cảm ứng** và **Hướng dẫn dùng bàn phím**. Xem [](#keyboards).

Đồng hồ và TV có phần hướng dẫn riêng. Xem [](#devices).

#### Trang tính năng mới {#getting-started-new-features}

Sau một bản cập nhật có thêm tính năng, SandFly mở các trang mô tả các tính năng đó vào lần khởi động tiếp theo. Để đọc lại, chọn **Tính năng mới trong SandFly** ở đầu màn hình cài đặt SandFly chính.

### Cử chỉ cơ bản {#getting-started-basics}

Đây là các cử chỉ của bố cục SandFly. Bố cục VoiceOver chỉ định một số cử chỉ khác. Để xem mọi cử chỉ mặc định, xem [](#appendix-gestures). Để thay đổi cử chỉ, xem [](#gestures).

- **Khám phá bằng cách chạm**: Di chuyển một ngón tay trên màn hình. SandFly đọc mục dưới ngón tay.
- **Di chuyển đến mục tiếp theo hoặc mục trước**: Vuốt sang phải hoặc vuốt sang trái.
- **Kích hoạt mục**: Nhấn đúp vào bất kỳ đâu trên màn hình. Nhấn đúp và giữ để chạm và giữ mục.
- **Cuộn**: Vuốt lên hoặc xuống bằng hai ngón tay. SandFly cũng cuộn danh sách khi bạn vuốt qua mục cuối cùng trên màn hình.
- **Dừng lời nói**: Nhấn bằng hai ngón tay. Nhấn lại bằng hai ngón tay để tiếp tục. Nhấn đúp bằng ba ngón tay để tắt và bật lời nói.
- **Chế độ điều khiển chức năng đọc**: Vuốt xuống bằng ba ngón tay, hoặc xoay hai ngón tay theo chiều kim đồng hồ trên màn hình, để chọn chế độ điều khiển chức năng đọc tiếp theo, chẳng hạn như **Từ**, **Đầu đề** hoặc **Tốc độ lời nói**. Vuốt lên bằng ba ngón tay, hoặc xoay hai ngón tay ngược chiều kim đồng hồ, để chọn chế độ trước. Sau đó vuốt xuống hoặc lên để di chuyển theo mục đã chọn hoặc thay đổi chế độ cài đặt đã chọn. Xem [](#reading).
- **Trình đơn SandFly**: Nhấn bằng ba ngón tay, vuốt lên rồi sang phải, hoặc vuốt xuống rồi sang phải. Xem [](#commands).
- **Quay lại**: Vuốt xuống rồi sang trái, hoặc chà qua lại bằng hai ngón tay.
- **Màn hình chính**: Vuốt lên rồi sang trái, hoặc vuốt lên từ cạnh dưới.
- **Ứng dụng gần đây**: Vuốt sang trái rồi lên trên.
- **Thông báo**: Vuốt sang phải rồi xuống dưới.
- **Tìm kiếm trên màn hình**: Vuốt sang trái rồi xuống dưới.

Để biết cách SandFly đọc và cách di chuyển qua văn bản, danh sách và trang web, xem [](#reading) và [](#web).

### Mở phần cài đặt SandFly {#getting-started-settings}

Để mở phần cài đặt SandFly, thực hiện một trong các thao tác sau:

- Mở **SandFly** trong danh sách ứng dụng của thiết bị. Biểu tượng ứng dụng mở phần cài đặt dù SandFly đang bật hay tắt, nên bạn có thể thay đổi chế độ cài đặt trước khi bật SandFly.
- Chọn **Cài đặt SandFly** trong Trình đơn SandFly.
- Trong phần cài đặt Android, chuyển đến **Hỗ trợ tiếp cận** > **SandFly** > **Cài đặt**.

Màn hình cài đặt chính liệt kê các màn hình cài đặt: Lời nói, Độ chi tiết, Âm thanh và kiểu rung, Đầu ra âm thanh, Chạm, Cử chỉ, Phím tắt, Phím âm lượng, Lệnh, Chế độ điều khiển chức năng đọc, Trình đơn SandFly, Trình đơn tuỳ chỉnh, Macro, Lệnh thoại, Điều hướng, Nhập, Chữ nổi, Hiển thị, Thông báo, Dịch, Mô tả hình ảnh và màn hình, Dịch vụ AI, SandFly Pro, Điều khiển từ xa, NVDA Remote, Tập lệnh, Nhãn tùy chỉnh, Điểm đánh dấu vị trí, Lưới màn hình, Cài đặt nhanh, Tổng quan, Tạm dừng và tắt, Hồ sơ cài đặt, Sao lưu và khôi phục, Cập nhật và cài đặt, Shizuku và root, Trợ giúp và phản hồi và Chế độ cài đặt cho nhà phát triển. Một số màn hình không xuất hiện trên đồng hồ và TV, hoặc trên thiết bị thiếu phần cứng mà tính năng cần.

**Cài đặt hỗ trợ tiếp cận của Android**, sau **Shizuku và root**, mở **Hỗ trợ tiếp cận** trong phần cài đặt Android. Quay lại sẽ trở về phần cài đặt SandFly.

#### Tìm kiếm trong phần cài đặt {#getting-started-search}

Trường **Tìm kiếm** ở đầu màn hình cài đặt chính tìm các chế độ cài đặt và lệnh trên mọi màn hình cài đặt. Trường này giữ nguyên vị trí khi danh sách cuộn.

1. Nhấn đúp vào **Tìm kiếm** và nhập một hoặc nhiều từ.
2. Chọn một kết quả.

Khi bạn nhập, danh sách dưới trường hiển thị kết quả thay cho các màn hình cài đặt, và SandFly đọc số kết quả tìm thấy. Phím **Tìm kiếm** của bàn phím đóng bàn phím. Xóa nội dung của trường để xem lại các màn hình cài đặt.

Một kết quả chứa mọi từ bạn đã nhập trong tiêu đề hoặc nội dung mô tả, kể cả bên trong một từ. Chữ hoa, chữ thường và dấu được bỏ qua. Các kết quả có tiêu đề khớp nhất đứng trước: tiêu đề đúng như bạn nhập, tiêu đề bắt đầu bằng nội dung đó, tiêu đề chứa mỗi từ dưới dạng từ nguyên vẹn, sau đó là tiêu đề chứa mỗi từ bên trong một từ, rồi đến các kết quả có từ trong nội dung mô tả. Từ có bốn chữ cái trở lên cũng được tìm thấy khi có lỗi đánh máy, chẳng hạn như một chữ cái sai, thiếu, thừa hoặc bị đổi chỗ (hai chữ cái với từ có tám chữ cái trở lên); các kết quả này đứng cuối. Mỗi kết quả hiển thị tiêu đề và các màn hình, danh mục dẫn đến kết quả đó, chẳng hạn như **Lời nói** > **Dừng lời nói**. Chọn một chế độ cài đặt sẽ mở màn hình của chế độ cài đặt đó với tiêu điểm đặt trên chế độ cài đặt. Chọn một lệnh sẽ mở lệnh đó trong **Lệnh**. Khi quay lại màn hình cài đặt chính, tiêu điểm nằm trên kết quả bạn đã chọn.

**Cử chỉ**, **Phím tắt**, **Lệnh**, danh sách lệnh cho một cử chỉ và danh sách **Thêm lệnh** của các trình đơn có trường **Tìm kiếm** riêng, hoạt động theo cùng cách. Trên **Cử chỉ** và **Phím tắt**, trường này tìm cử chỉ hoặc phím tắt theo tên hoặc theo lệnh được chỉ định.

### Hướng dẫn sử dụng {#getting-started-user-guide}

Hướng dẫn này mở từ **Trợ giúp và phản hồi** > **Hướng dẫn sử dụng** trong phần cài đặt SandFly. Hướng dẫn bắt đầu bằng mục lục, và các đường liên kết trong văn bản chuyển đến các mục mà chúng nêu tên. Hướng dẫn hiển thị bằng ngôn ngữ của SandFly. Các chương chưa được dịch sang ngôn ngữ đó hiển thị bằng tiếng Anh.

Hầu hết màn hình cài đặt SandFly có **Trợ giúp** trong thanh ứng dụng, sau tiêu đề màn hình. **Trợ giúp** mở mục của hướng dẫn này về màn hình đó. Đường liên kết đến các mục khác trong mục đó mở các mục tương ứng, và **Quay lại mục lục** mở toàn bộ hướng dẫn.

### Chuyển từ Backtalk Aaron {#getting-started-backtalk}

SandFly thay thế Backtalk Aaron. Backtalk Aaron không còn nhận bản cập nhật. Bản dựng cuối cùng của Backtalk Aaron cung cấp SandFly dưới dạng bản cập nhật, với thông báo hoặc hộp thoại **Backtalk Aaron giờ là SandFly**.

1. Trong Backtalk Aaron, nhấn vào thông báo cập nhật, hoặc chọn **Kiểm tra bản cập nhật**, sau đó chọn **Cài đặt**.
2. SandFly được cài đặt bên cạnh Backtalk Aaron, và phần cài đặt hỗ trợ tiếp cận của Android mở ra.
3. Bật SandFly. SandFly sao chép chế độ cài đặt và nhãn tùy chỉnh của Backtalk Aaron, và Backtalk Aaron tự tắt.
4. Nhấn vào thông báo **Đã sao chép chế độ cài đặt từ Backtalk Aaron** để gỡ cài đặt Backtalk Aaron.

SandFly nhận các bản phát hành ổn định. Để nhận cả bản dựng phát triển, bật **Cập nhật và cài đặt** > **Bản dựng phát triển**. Xem [](#updates-channels).

Các mô hình AI trên thiết bị không được sao chép. Tải lại các mô hình đó trong SandFly. Xem [](#descriptions). Nếu bạn đã dùng bàn phím chữ nổi, hãy bật lại bàn phím đó cho SandFly. Xem [](#braille).

Nếu bạn dùng phím tắt hỗ trợ tiếp cận, hãy cấp cho SandFly quyền thay đổi chế độ cài đặt bảo mật trước khi bật SandFly. Khi đó, SandFly chuyển các phím tắt hỗ trợ tiếp cận và bàn phím chữ nổi từ Backtalk Aaron sang SandFly. Từ máy tính, chạy:

```
adb shell pm grant io.github.aaron_gh.sandfly android.permission.WRITE_SECURE_SETTINGS
```

Nếu không có quyền này, hãy đặt lại phím tắt cho SandFly trong phần cài đặt hỗ trợ tiếp cận của Android.

Để dùng tệp cài đặt được xuất từ Backtalk, xem [](#profiles).

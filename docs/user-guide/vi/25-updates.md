## Bản cập nhật, Shizuku và root {#updates}

SandFly tự cập nhật từ các bản dựng SandFly trên sandfly.dev, hoặc từ các bản phát hành SandFly trên GitHub khi không kết nối được với sandfly.dev. Chế độ cài đặt cho bản cập nhật nằm trong **Cập nhật và cài đặt**.

Một số tính năng cần những quyền mà Android chỉ cấp qua adb, Android Debug Bridge. SandFly có thể nhận các quyền này qua Shizuku, hoặc qua root trên thiết bị đã root. Chế độ cài đặt cho root nằm trong **Shizuku và root**.

### Bản phát hành ổn định và bản dựng phát triển {#updates-channels}

SandFly được phát hành dưới hai loại bản dựng:

- Bản phát hành ổn định, được đặt tên theo phiên bản, chẳng hạn như SandFly 0.6.0. Các bản này có trên [trang phát hành SandFly](https://github.com/aaron-gh/SandFly/releases).
- Bản dựng phát triển, được dựng từ mỗi thay đổi của SandFly. Các bản này nhận thay đổi sớm hơn bản phát hành ổn định và được kiểm thử ít hơn.

Mỗi bản dựng có một số bản dựng, tăng lên sau mỗi thay đổi. **Cập nhật và cài đặt** > **Kiểm tra bản cập nhật** hiển thị phiên bản và số bản dựng của SandFly đã cài đặt, chẳng hạn như “Phiên bản 0.6.1, bản dựng 1234”.

Theo mặc định, SandFly chỉ cung cấp bản phát hành ổn định. Để nhận cả bản dựng phát triển, hãy bật **Cập nhật và cài đặt** > **Bản dựng phát triển**. Khi đó, SandFly cung cấp bản dựng mới hơn, dù là bản dựng phát triển hay bản phát hành ổn định, và kiểm tra bản cập nhật khoảng mỗi giờ một lần thay vì mỗi ngày một lần.

### Kiểm tra bản cập nhật {#updates-check}

1. Chuyển đến **Cập nhật và cài đặt**.
2. Chọn **Kiểm tra bản cập nhật**.

SandFly hiển thị “Đang kiểm tra bản cập nhật”, rồi một trong các kết quả sau:

- “SandFly là phiên bản mới nhất”.
- Hộp thoại **Đã có bản dựng SandFly** *số*, kèm các thay đổi trong bản dựng mới. Với bản phát hành ổn định, các thay đổi là ghi chú phát hành. Với bản dựng phát triển, đó là các thay đổi kể từ bản dựng đã cài đặt. Chọn **Cài đặt** để cài đặt bản dựng, hoặc **Huỷ**.
- “Không kiểm tra được bản cập nhật”, khi không kết nối được với cả sandfly.dev lẫn GitHub. Hãy thử lại sau.

Trong khi một bản dựng phát triển mới đang được phát hành, quá trình kiểm tra chờ bản dựng đó và thử lại, trong tối đa một phút.

### Tự động kiểm tra bản cập nhật {#updates-automatic}

Theo mặc định, **Cập nhật và cài đặt** > **Tự động kiểm tra bản cập nhật** bật. Khi SandFly bật, SandFly kiểm tra bản dựng mới 30 giây sau khi khởi động, rồi mỗi ngày một lần, hoặc mỗi giờ một lần khi **Bản dựng phát triển** bật. Khi có bản dựng mới, SandFly hiện thông báo **Đã có bản cập nhật SandFly**, kèm các thay đổi. Mỗi bản dựng chỉ được thông báo một lần.

SandFly cần quyền hiện thông báo để hiện thông báo này. Nếu thông báo của SandFly đang tắt, bản dựng sẽ được thông báo khi bạn bật thông báo.

Tắt **Tự động kiểm tra bản cập nhật** để chỉ kiểm tra bằng **Kiểm tra bản cập nhật**.

### Tự động cài đặt bản cập nhật {#updates-auto-install}

**Cập nhật và cài đặt** > **Tự động cài đặt bản cập nhật** tải xuống và cài đặt bản dựng mới mà không hiện thông báo **Đã có bản cập nhật SandFly**. Theo mặc định, chế độ cài đặt này tắt. Khi SandFly bật, SandFly kiểm tra bản dựng mới tối đa mỗi giờ một lần khi thiết bị đang sạc và không hoạt động, màn hình tắt và đang dùng mạng không đo lưu lượng như Wi-Fi, rồi cài đặt bản dựng trong khi màn hình vẫn tắt. **Bản dựng phát triển** được áp dụng như với các lần kiểm tra khác.

Bản dựng chỉ được cài đặt theo cách này khi Android cài đặt mà không hiện lời nhắc cài đặt: trên Android 12 trở lên sau khi SandFly đã cài đặt một bản cập nhật của chính SandFly, hoặc khi Shizuku đang chạy. Nếu không, SandFly hiện thông báo **Đã có bản cập nhật SandFly**, như sau một lần tự động kiểm tra.

### Cài đặt bản cập nhật {#updates-install}

1. Nhấn vào thông báo **Đã có bản cập nhật SandFly**, hoặc chọn **Cài đặt** trong hộp thoại của **Kiểm tra bản cập nhật**.
2. Lần đầu tiên, Android mở chế độ cài đặt cho phép SandFly cài đặt ứng dụng, và SandFly hiển thị “Hãy cho phép SandFly cài đặt ứng dụng rồi thử cập nhật lại”. Bật chế độ cài đặt đó, quay lại, rồi lặp lại bước 1.
3. SandFly hiển thị “Đang tải bản cập nhật xuống” và tiến trình tải xuống trong một thông báo: phần trăm, và sau vài giây là thời gian còn lại, chẳng hạn như “40%, còn 1 phút 20 giây”.
4. Khi tải xuống xong, lời nhắc cài đặt của Android mở ra. Chọn **Cập nhật** hoặc **Cài đặt**. Trên Android 12 trở lên, khi SandFly đã cài đặt một bản cập nhật của chính SandFly, các bản cập nhật sau được cài đặt mà không hiện lời nhắc.

Khi Shizuku đang chạy và cho phép SandFly, SandFly cài đặt bản cập nhật qua Shizuku, không có bước 2 và 4. Cách này cũng hoạt động ở nơi Android từ chối cài đặt hoặc cập nhật ứng dụng từ nhà phát triển chưa được xác minh. Nếu cài đặt qua Shizuku không thành công, SandFly cài đặt như trên.

SandFly khởi động lại với bản dựng mới, giữ nguyên chế độ cài đặt. Nếu lời nhắc cài đặt không mở ra, chẳng hạn như khi màn hình tắt trong lúc tải xuống, hãy nhấn vào thông báo **Đã tải bản cập nhật SandFly xuống**. Thông báo này biến mất sau 10 phút.

SandFly tải tệp APK cho bộ xử lý của thiết bị từ dl.sandfly.dev xuống, và kiểm tra tệp đó với tổng kiểm tra SHA-256 mà sandfly.dev liệt kê; tệp tải xuống không khớp sẽ bị xoá. Khi sandfly.dev không có tệp APK cho thiết bị, SandFly tải từ GitHub tệp APK chạy được trên mọi thiết bị. SandFly chỉ cài đặt bản dựng SandFly được ký bằng khoá SandFly. Nếu tệp tải xuống là tệp khác, SandFly hiển thị “Tệp đã tải xuống không phải là bản dựng của ứng dụng này nên chưa được cài đặt”. Khi mất kết nối, SandFly thử lại tối đa năm lần và tiếp tục tải xuống từ vị trí đã dừng. Nếu vẫn không tải xuống được, SandFly hiển thị “Không tải được bản cập nhật”. Cài đặt lại cùng bản dựng trước khi SandFly khởi động lại sẽ tiếp tục quá trình tải xuống.

Bản dựng SandFly do bạn tự dựng được ký bằng một khoá khác. Android không cài đặt bản phát hành SandFly đè lên bản dựng đó, và ngược lại. Hãy gỡ cài đặt một bản trước khi cài đặt bản kia.

Trên đồng hồ, hãy xem [](#devices-watch-updates).

### Hiển thị là được cài đặt từ Google Play {#updates-play-installer}

Một số ứng dụng, chẳng hạn như một số ứng dụng ngân hàng, tắt các dịch vụ hỗ trợ tiếp cận mà Android ghi nhận là được cài đặt từ nguồn khác ngoài Google Play. **Cập nhật và cài đặt** > **Hiển thị là được cài đặt từ Google Play** khiến Android ghi nhận Google Play là trình cài đặt SandFly, để các ứng dụng đó giữ SandFly ở trạng thái bật. Theo mặc định, chế độ cài đặt này tắt và cần Shizuku hoặc root. Chế độ cài đặt này bật khi Android ghi nhận Google Play là trình cài đặt, chẳng hạn như sau khi cài đặt từ [sandfly.dev/install](https://sandfly.dev/install) với **Hiển thị là được cài đặt từ Google Play** được chọn.

Khi bạn bật chế độ cài đặt này, SandFly cài đặt lại tệp APK của chính SandFly qua Shizuku, với Google Play là trình cài đặt. SandFly khởi động lại trong khi cài đặt, nên lời nói dừng trong giây lát. Ứng dụng và chế độ cài đặt của ứng dụng giữ nguyên. Chỉ thông tin về trình cài đặt được cung cấp cho ứng dụng khác thay đổi. Ứng dụng vẫn có thể biết theo cách khác rằng SandFly không được cài đặt từ Google Play.

Khi chế độ cài đặt này bật:

- SandFly cài đặt bản cập nhật qua Shizuku, để Google Play vẫn là trình cài đặt được ghi nhận. Nếu không được, SandFly cài đặt bản cập nhật bằng lời nhắc cài đặt của Android.
- Nếu trình cài đặt khác được ghi nhận, chẳng hạn như khi bản cập nhật được cài đặt lúc Shizuku không chạy, SandFly ghi nhận lại Google Play vào lần tiếp theo Shizuku cho phép SandFly. Cho đến lúc đó, chế độ cài đặt hiển thị “Đang bật, nhưng Google Play chưa được ghi nhận là trình cài đặt. SandFly sẽ đặt khi có Shizuku.”
- Trên một số điện thoại, Android ghi nhận trình cài đặt khác ngay cả sau khi SandFly tự cài đặt lại qua Shizuku. Khi đó, chế độ cài đặt hiển thị “Đang bật, nhưng Android không ghi nhận Google Play là trình cài đặt khi SandFly tự cài đặt lại qua Shizuku.” SandFly thử lại với bản dựng tiếp theo.

Khi tắt chế độ cài đặt này, SandFly ghi nhận lại trình cài đặt trước đó.

Khi không có Shizuku, chế độ cài đặt này không thay đổi được trình cài đặt. Thao tác **Sao chép lệnh** của chế độ cài đặt sao chép một lệnh adb làm việc tương tự từ máy tính, trong thư mục có `sandfly.apk`:

```
adb install -r -i com.android.vending sandfly.apk
```

Để ghi nhận lại trình cài đặt như một lần cài đặt thông thường, hãy chạy `adb install -r sandfly.apk`.

### Shizuku {#updates-shizuku}

[Shizuku](https://shizuku.rikka.app) là một ứng dụng chạy lệnh cho ứng dụng khác với quyền của adb. Khi Shizuku đang chạy và cho phép SandFly, SandFly tự cấp cho mình những quyền mà Android chỉ cấp qua adb, và chạy những lệnh mà chỉ adb chạy được. SandFly cần Shizuku phiên bản 11 trở lên. Shizuku 13.6.0 không khởi động được dịch vụ của SandFly trên một số điện thoại MediaTek và Transsion, khi đó SandFly đọc "Shizuku không khởi động được dịch vụ của SandFly"; Shizuku 13.5.4 hoạt động trên các điện thoại này.

#### Thiết lập Shizuku {#updates-shizuku-setup}

1. Cài đặt và khởi động Shizuku theo mô tả trong ứng dụng Shizuku. Trên Android 11 trở lên, Shizuku có thể khởi động bằng tính năng gỡ lỗi không dây, không cần máy tính. Trên thiết bị đã root, Shizuku cũng có thể khởi động bằng root.
2. Bật SandFly, nếu SandFly đang tắt.
3. Khi Shizuku đang chạy trong lúc SandFly bật, Shizuku hiện hộp thoại để cho phép SandFly. Chọn cho phép.

SandFly chỉ tự yêu cầu quyền truy cập Shizuku một lần. Sau đó, hộp thoại Shizuku mở ra khi bạn bật một tính năng cần Shizuku. Nếu bạn đã chọn từ chối SandFly và không hỏi lại, hãy cho phép SandFly trong ứng dụng Shizuku.

Shizuku được khởi động bằng tính năng gỡ lỗi không dây hoặc adb sẽ dừng khi thiết bị khởi động lại. Hãy khởi động lại Shizuku trong ứng dụng Shizuku.

#### Tính năng dùng Shizuku hoặc root {#updates-shizuku-features}

Khi không có Shizuku hoặc root, các tính năng sau không dùng được hoặc chỉ hoạt động hạn chế, như mô tả trong chương tương ứng:

- **Chạm** > **Sửa lỗi khám phá bằng cách chạm bị treo**, theo mặc định bật, cần quyền DUMP để sửa lỗi khám phá bằng cách chạm khi Android giữ một điểm chạm ở trạng thái nhấn. Khi không có quyền này, SandFly chỉ đọc rằng tính năng khám phá bằng cách chạm có thể bị treo. Xem [](#touch).
- **Đầu ra âm thanh** > **Dùng loa ngoài khi đưa điện thoại ra xa tai** cần quyền quản lý cuộc gọi. Yêu cầu Android 12 trở lên. Xem [](#sound).
- **Đầu ra âm thanh** > **Đặt lại âm thanh hỗ trợ tiếp cận sau cuộc gọi** chỉ hoạt động qua Shizuku hoặc root. Yêu cầu Android 13 trở lên. Xem [](#sound).
- **Phím âm lượng** > **Phím tắt phím âm lượng khi màn hình tắt** chỉ hoạt động qua Shizuku, không qua root. Xem [](#buttons).
- **Tổng quan** > **Dùng chế độ tổng quan của SandFly** đọc các ứng dụng gần đây của hệ thống và đóng ứng dụng qua Shizuku hoặc root. Khi không có Shizuku hoặc root, chế độ tổng quan của SandFly, **Ứng dụng trước đó** và **Ứng dụng tiếp theo** dùng các ứng dụng được đưa lên phía trước kể từ khi SandFly khởi động. Alt+Tab và mở ứng dụng ở chế độ chia đôi màn hình cũng cần Shizuku hoặc root. Xem [](#display).
- Các nút chuyển của bảng cài đặt nhanh SandFly, chẳng hạn như Wi-Fi, Bluetooth, dữ liệu di động và chế độ trên máy bay, cùng các chế độ điều khiển độ sáng, tự động xoay, ánh sáng ban đêm, siêu tối, màu sắc và kích thước hiển thị. Khi không có Shizuku hoặc root, một số nút chuyển mở phần cài đặt của hệ thống thay thế. Xem [](#display).
- Nhật ký bảng nhớ tạm chỉ thêm văn bản được sao chép trong ứng dụng khác qua Shizuku hoặc root, với **Thêm nội dung sao chép từ ứng dụng khác** trong **Cài đặt** của nhật ký. Xem [](#typing).
- Gboard chỉ phát phản hồi phím của Gboard, chẳng hạn như **Rung khi nhấn phím**, trong khi bạn khám phá các phím của Gboard qua Shizuku hoặc root. Xem [](#typing).
- Các lệnh chạy phím tắt hỗ trợ tiếp cận của một dịch vụ hỗ trợ tiếp cận khác. Dịch vụ hỗ trợ tiếp cận không dùng nút hỗ trợ tiếp cận, chẳng hạn như TalkBack, được bật và tắt mà không cần Shizuku khi SandFly có quyền thay đổi chế độ cài đặt bảo mật. Xem [](#commands).
- Các lệnh **Ô của ứng dụng** và **Ô hệ thống**, và **Thêm ô hệ thống** trong chế độ cài đặt bảng cài đặt nhanh. Khi không có Shizuku hoặc root, một ô chỉ hoạt động nếu ô đó có trong phần cài đặt nhanh của hệ thống, và **Thêm ô hệ thống** tìm các ô bằng cách duyệt qua phần cài đặt nhanh của hệ thống. Xem [](#commands-categories) và [](#display-quick-settings).
- Lối tắt ứng dụng mà ứng dụng thêm trong khi chạy, và lối tắt mà chỉ ứng dụng màn hình chính được mở, chỉ được liệt kê qua Shizuku hoặc root. Xem [](#gestures-app-shortcuts).
- Tập lệnh và macro nhấn phím hoặc nhập văn bản ở nơi không có trường văn bản, và các bước macro thay đổi những chế độ điều khiển cài đặt nhanh nêu ở trên. Xem [](#scripts) và [](#macros).
- **Thông báo** > **Hiện nội dung thông báo nhạy cảm**. Yêu cầu Android 15 trở lên. Xem [](#notifications-sensitive).
- **Nhập** > **Đọc phím mật khẩu khi không có tai nghe** cần quyền thay đổi chế độ cài đặt bảo mật. Xem [](#typing-password-keys).
- Các lệnh **Khởi động lại điện thoại** và **Tắt điện thoại**. Khi không có Shizuku hoặc root, các lệnh này mở trình đơn nguồn. Xem [](#commands-categories).
- Chế độ chạm của tính năng điều khiển từ xa SandFly Pro gửi thao tác chạm đến màn hình của điện thoại được điều khiển, cùng toàn bộ âm thanh và micrô của điện thoại đó, chỉ khi điện thoại đó có Shizuku hoặc root. Xem [](#pro-remote).
- Tác nhân SandFly Pro nhập văn bản trong ứng dụng không có trường văn bản, và nhấn các phím khác ngoài Quay lại, Màn hình chính và Enter, chỉ qua Shizuku. Xem [](#pro-agent-limits).
- **Cập nhật và cài đặt** > **Hiển thị là được cài đặt từ Google Play**. Xem [](#updates-play-installer).
- **Chế độ cài đặt cho nhà phát triển** > **Biên dịch với hồ sơ ART**. Xem [](#help-developer).

Khi SandFly khởi động với Shizuku hoặc root được cho phép, SandFly tự cấp cho mình những quyền mà các tính năng bạn đã bật cần.

#### Cấp quyền bằng adb {#updates-adb}

Khi không có Shizuku, một chế độ cài đặt cần quyền adb hiển thị lệnh adb trong phần mô tả, và thao tác **Sao chép lệnh** của chế độ cài đặt đó sao chép lệnh vào bảng nhớ tạm. Hãy chạy lệnh từ một máy tính có adb, với thiết bị đã kết nối và tính năng gỡ lỗi qua USB hoặc gỡ lỗi không dây đang bật, rồi quay lại chế độ cài đặt.

Các lệnh là:

- Cho **Sửa lỗi khám phá bằng cách chạm bị treo**:

  ```
  adb shell pm grant io.github.aaron_gh.sandfly android.permission.DUMP
  ```

- Cho **Dùng loa ngoài khi đưa điện thoại ra xa tai**:

  ```
  adb shell appops set io.github.aaron_gh.sandfly MANAGE_ONGOING_CALLS allow
  ```

- Cho **Hiện nội dung thông báo nhạy cảm**:

  ```
  adb shell appops set io.github.aaron_gh.sandfly RECEIVE_SENSITIVE_NOTIFICATIONS allow
  ```

- Cho **Đọc phím mật khẩu khi không có tai nghe**, để chuyển phím tắt hỗ trợ tiếp cận từ Backtalk Aaron, xem [](#getting-started-backtalk), và để bật và tắt dịch vụ hỗ trợ tiếp cận mà không cần Shizuku:

  ```
  adb shell pm grant io.github.aaron_gh.sandfly android.permission.WRITE_SECURE_SETTINGS
  ```

**Đặt lại âm thanh hỗ trợ tiếp cận sau cuộc gọi** không có quyền nào mà adb cấp được. Khi không có Shizuku, chế độ cài đặt này hiển thị một lệnh adb đặt lại đầu ra âm thanh hỗ trợ tiếp cận một lần, dùng khi lời nói phát qua loa thoại sau cuộc gọi. Lệnh này có tên tệp APK đã cài đặt, nên hãy sao chép lại lệnh sau khi SandFly cập nhật.

### Dùng root thay cho Shizuku {#updates-root}

Trên thiết bị đã root, SandFly có thể chạy lệnh bằng root thay vì Shizuku. Bật **Shizuku và root** > **Dùng root thay cho Shizuku**. Theo mặc định, chế độ cài đặt này tắt.

Khi đó, SandFly chạy lệnh qua `su`, dưới dạng người dùng shell, là người dùng mà adb và Shizuku dùng. Trình quản lý root của thiết bị, chẳng hạn như Magisk hoặc KernelSU, hiện hộp thoại để cấp quyền root cho SandFly. Các tính năng cần Shizuku dùng root khi chế độ cài đặt này bật, trừ **Phím tắt phím âm lượng khi màn hình tắt**, không hiển thị ở chế độ root. Khi `su` không cấp quyền root, chế độ tổng quan và chế độ chia đôi màn hình đọc “Không có quyền root”.

Lưu ý: Nếu `su` trên thiết bị không chạy được lệnh dưới dạng người dùng shell, SandFly chạy lệnh dưới dạng root. Khi đó, tính năng thêm nội dung sao chép từ ứng dụng khác vào nhật ký bảng nhớ tạm và nút chuyển điểm phát sóng không hoạt động.

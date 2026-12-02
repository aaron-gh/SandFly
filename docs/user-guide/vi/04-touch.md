## Chạm {#touch}

**Chạm** trong phần cài đặt SandFly đặt cách thao tác chạm vào màn hình đặt tiêu điểm và kích hoạt các mục, thời điểm khoá cảm ứng và những ứng dụng nhận thao tác chạm trực tiếp. Cử chỉ được mô tả trong [](#gestures), còn cách đọc màn hình bằng thao tác chạm được mô tả trong [](#reading).

### Đặt tiêu điểm và kích hoạt mục {#touch-activation}

Theo mặc định, chạm vào một mục sẽ đặt tiêu điểm vào mục đó và SandFly đọc mục đó, còn nhấn đúp vào bất kỳ đâu trên màn hình sẽ kích hoạt mục đang có tiêu điểm. Các chế độ cài đặt trong mục này thay đổi cách hoạt động đó.

#### Độ trễ tiêu điểm {#touch-focus-delay}

**Chạm** > **Độ trễ tiêu điểm** đặt thời gian ngón tay nằm trên một mục trước khi SandFly đặt tiêu điểm vào mục đó và đọc mục đó, từ **Không trễ** (0,01 giây) đến 2 giây. Giá trị mặc định là 0,1 giây. Độ trễ ngắn hơn làm SandFly đọc sớm hơn sau khi bạn chạm vào màn hình. Cử chỉ vuốt bắt đầu di chuyển trong thời gian trễ vẫn là cử chỉ vuốt; với 0,05 giây trở xuống, chuyển động 0,4 mm trong thời gian trễ đã được tính là vuốt. Các độ trễ ngắn này không bao giờ ngắn hơn thời gian màn hình cảm ứng cần để báo rằng ngón tay của cử chỉ vuốt đã di chuyển. SandFly đo thời gian này từ các cử chỉ vuốt mà SandFly nhận dạng; trên một số điện thoại, thời gian này khoảng 0,05 giây. Chọn độ trễ ngắn hơn 0,1 giây sẽ bật **Nhấn một lần để kích hoạt** sau một cảnh báo, vì lần nhấn đầu tiên của cử chỉ nhấn đúp đã đặt tiêu điểm vào mục dưới ngón tay. Cần Android 13 trở lên.

**Độ trễ tiêu điểm** cũng là một chế độ điều khiển chức năng đọc, tắt theo mặc định; xem [](#commands).

#### Nhấn một lần để kích hoạt {#touch-single-tap}

Khi **Chạm** > **Nhấn một lần để kích hoạt** bật, một lần nhấn trên hoặc gần mục đang có tiêu điểm sẽ chạy lệnh của cử chỉ nhấn đúp, còn nhấn đúp không làm gì. Giữ yên ngón tay tại đó trong thời gian nhấn và giữ của Android sẽ chạy lệnh của cử chỉ nhấn đúp và giữ. Lần nhấn thứ hai trong khoảng **Thời gian giữa các lần nhấn bằng một ngón tay** sau lần nhấn đầu tiên không làm gì, nên cử chỉ nhấn đúp theo thói quen chỉ chạy lệnh một lần. Lần nhấn ở chỗ khác được đọc khi ngón tay nhấc lên, không chờ lần nhấn thứ hai. Chế độ này tắt theo mặc định. Chế độ này cần tính năng khám phá bằng cách chạm và không có trên TV.

- **Khoảng cách nhấn một lần**: khoảng cách tính từ mục đang có tiêu điểm mà lần nhấn vẫn được tính: **Trên mục**, 0,5 cm, 1 cm, 1,5 cm hoặc 2 cm. Giá trị mặc định là 0,5 cm. Xung quanh một mục chiếm hơn nửa màn hình, chỉ các lần nhấn trên mục được tính. Lần nhấn vào một mục khác trong khoảng cách đó, hoặc vào một thành phần điều khiển bên trong mục đang có tiêu điểm, sẽ đặt tiêu điểm vào mục đó. Chỉ mục do bạn tự đặt tiêu điểm mới được tính, không tính mục mà SandFly hoặc ứng dụng đặt tiêu điểm, chẳng hạn như mục đầu tiên của màn hình mới, và chỉ khi mục đó vẫn hiển thị cùng một mục.
- **Nhấn một lần chỉ trong thời gian giữa các lần nhấn**: lần nhấn chỉ được tính trong khoảng **Thời gian giữa các lần nhấn bằng một ngón tay** sau lần chạm trước đó; lần nhấn muộn hơn sẽ đặt tiêu điểm vào mục dưới ngón tay. Chế độ này tắt theo mặc định.

#### Nhấc ngón tay để kích hoạt {#touch-lift-to-activate}

Với tính năng nhấc ngón tay để kích hoạt, nhấc ngón tay sau khi chạm vào một mục sẽ kích hoạt mục đó, giống như nhấc ngón tay sẽ nhập một phím trên bàn phím ảo. **Chạm** > **Nhấc ngón tay để kích hoạt** có ba lựa chọn:

- **Đã tắt**: giá trị mặc định.
- **Chỉ trên thanh điều hướng**: chỉ các nút Quay lại, Màn hình chính và Tổng quan.
- **Toàn bộ màn hình**: mọi mục.

**Nhấc ngón tay để kích hoạt** cũng là một chế độ điều khiển chức năng đọc, tắt theo mặc định, nên bạn có thể thay đổi chế độ này bằng cách vuốt lên hoặc xuống; xem [](#commands).

#### Huỷ kích hoạt khi nhấc ngón tay {#touch-lift-cancel}

Khi **Nhấc ngón tay để kích hoạt** bật, có hai cách nhấc ngón tay mà không kích hoạt mục:

- Trượt ngón tay ra khỏi cạnh dưới màn hình. Nhấc ngón tay trong phạm vi 3,5 mm cuối màn hình không kích hoạt gì, kể cả các phím trên bàn phím nhập khi bạn nhấc ngón tay. SandFly phát âm thanh và rung khi ngón tay đến cạnh dưới.
- Giữ ngón tay trên mục. **Chạm** > **Giữ để hủy** đặt thời gian giữ: **1 giây**, **2 giây**, **3 giây** hoặc **5 giây**. Sau thời gian đó trên một mục, nhấc ngón tay không kích hoạt gì, và SandFly phát cùng âm thanh và kiểu rung. Giá trị mặc định là **Tắt**. Các phím trên bàn phím nhập khi bạn nhấc ngón tay giữ nguyên thao tác chạm và giữ riêng.

#### Nhấn để kích hoạt {#touch-tap-to-activate}

Khi **Chạm** > **Nhấn để kích hoạt** bật, một lần nhấn nhanh nhấc lên trước khi mục dưới ngón tay được đặt tiêu điểm sẽ kích hoạt mục đó. Nếu tiêu điểm đã di chuyển trong 3 giây vừa qua, lần nhấn sẽ chờ lần nhấn thứ hai trước, nên cử chỉ nhấn đúp vẫn kích hoạt mục đang có tiêu điểm. Chế độ này tắt theo mặc định.

#### Nút trên thanh điều hướng {#touch-navigation-bar}

Khi **Chạm** > **Nhấn để kích hoạt các nút trên thanh điều hướng** bật, thao tác chạm trên thanh điều hướng được chuyển thẳng đến Android: một lần nhấn sẽ nhấn một nút, và giữ nút Màn hình chính sẽ giữ nút đó. Chế độ này tắt theo mặc định và cần Android 11 trở lên. Khi chế độ này bật, **Nhấc ngón tay để kích hoạt** không áp dụng cho thanh điều hướng.

SandFly không đọc các nút khi bạn chạm vào, nhưng đọc nút mà lần nhấn đã nhấn, chẳng hạn như "Quay lại" hoặc "Màn hình chính". Để tắt tính năng này, tắt **Chạm** > **Đọc các nút trên thanh điều hướng**, chế độ này bật theo mặc định.

#### Kích hoạt bằng cách nhấn {#touch-activate-with-tap}

Một số thành phần điều khiển bỏ qua thao tác kích hoạt mà SandFly gửi và chỉ phản hồi khi có ngón tay trên màn hình. Lệnh **Kích hoạt bằng cách nhấn**, chưa được chỉ định theo mặc định, sẽ nhấn vào giữa mục đang có tiêu điểm. Chỉ định lệnh này cho một cử chỉ hoặc phím tắt; xem [](#gestures). Một tập lệnh có thể làm tương tự cho các mục đã chọn mỗi khi các mục đó được kích hoạt; xem [](#scripts). Cả hai đều cần Android 11 trở lên; nếu không, mục được kích hoạt như bình thường.

Đối với các ứng dụng mà việc kích hoạt một mục không có tác dụng, bật ứng dụng đó trong **Chạm** > **Nhấn đúp thực hiện thao tác nhấn trên màn hình**, hoặc chạy lệnh **Nhấn đúp thực hiện thao tác nhấn trên màn hình trong ứng dụng này**, chưa được chỉ định theo mặc định, trong ứng dụng. Khi đó, kích hoạt một mục trong ứng dụng đó sẽ nhấn vào mục. Lệnh này đọc "Đã bật Nhấn đúp thực hiện thao tác nhấn trên màn hình" hoặc "Đã tắt Nhấn đúp thực hiện thao tác nhấn trên màn hình", hoặc "Không có ứng dụng nào ở phía trước" khi không có ứng dụng nào ở phía trước. Tính năng này cũng cần Android 11 trở lên và không có trên đồng hồ hoặc TV.

#### Lời nói khi bạn chạm vào màn hình {#touch-speech}

Theo mặc định, chạm vào màn hình sẽ dừng lời nói. Để lời nói tiếp tục cho đến khi thao tác chạm đặt tiêu điểm vào một mục, tắt **Lời nói** > **Dừng lời nói** > **Dừng lời nói khi chạm vào màn hình**. Khi chế độ cài đặt này tắt, cử chỉ chạy lệnh vẫn dừng lời nói, trừ các lệnh điều chỉnh lời nói hoặc âm thanh, chẳng hạn như âm lượng, tốc độ lời nói, cao độ, tạm dừng hoặc tiếp tục, và việc chọn hoặc điều chỉnh chế độ điều khiển chức năng đọc thay đổi lời nói hoặc âm thanh. Xem [](#speech).

### Khoá cảm ứng {#touch-lock}

Khi cảm ứng bị khoá, thao tác chạm và cử chỉ trên màn hình không có tác dụng, và không có gì được chuyển đến ứng dụng. Phím, lệnh phím âm lượng, cử chỉ vân tay, thao tác gõ mặt sau và lắc vẫn hoạt động. Các lệnh chạm vào màn hình, chẳng hạn như **Kích hoạt bằng cách nhấn**, **Giữ chạm trên mục đang có tiêu điểm** và thao tác chạm trong macro, vẫn được chuyển đến ứng dụng. Tính năng khoá cảm ứng cần Android 13 trở lên và **Chế độ cài đặt cho nhà phát triển** > **Điều khiển cử chỉ trong SandFly**.

Để khoá hoặc mở khoá cảm ứng, dùng lệnh **Khoá hoặc mở khoá cảm ứng**. SandFly đọc "Đã khoá cảm ứng" hoặc "Đã mở khoá cảm ứng". Chỉ định lệnh này cho một lần nhấn phím âm lượng, một phím tắt hoặc thao tác gõ mặt sau để bạn có thể mở khoá cảm ứng mà không cần màn hình; xem [](#buttons) và [](#gestures-back-tap). Nhấn đồng thời cả hai phím âm lượng luôn mở khoá cảm ứng.

**Chạm** > **Tự động khoá cảm ứng** khoá cảm ứng mà không cần lệnh:

- **Không bao giờ**: giá trị mặc định.
- **Khi màn hình bật**: mỗi lần màn hình bật. Mở khoá bằng lệnh hoặc cả hai phím âm lượng.
- **Trên màn hình khoá**: cho đến khi bạn mở khoá điện thoại.
- **Khi cảm biến tiệm cận bị che**: khi màn hình bật và có vật che cảm biến tiệm cận, chẳng hạn như tai hoặc túi.

SandFly không đọc gì khi cảm ứng tự động khoá.

**Chạm** > **Thao tác chạm khi cảm ứng bị khoá** đặt phản hồi khi chạm vào màn hình đã khoá: **Không có gì** (giá trị mặc định), **Âm thanh** hoặc **Rung**.

Tập lệnh cũng có thể khoá cảm ứng trong tối đa 10 giây; xem [](#scripts).

### Tắt khám phá bằng cách chạm {#touch-explore-by-touch-off}

Lệnh **Turn explore by touch on or off**, trong danh mục **SandFly**, tắt tính năng khám phá bằng cách chạm mà không có hộp thoại xác nhận, và bật lại. Khi tính năng này tắt, SandFly vẫn đọc, thao tác chạm được chuyển đến ứng dụng như khi không có trình đọc màn hình nào bật, và cử chỉ chạm không có tác dụng. Phím, lệnh phím âm lượng, cử chỉ vân tay, thao tác gõ mặt sau và lắc vẫn hoạt động, vì vậy hãy chỉ định lệnh này cho một lần nhấn phím âm lượng hoặc một phím tắt để bật lại tính năng khám phá bằng cách chạm; xem [](#buttons). Tính năng khám phá bằng cách chạm bật lại khi SandFly tắt rồi bật. Chế độ cài đặt **Khám phá bằng cách chạm** trong **Chế độ cài đặt cho nhà phát triển** không thay đổi. Lệnh này không có trên đồng hồ hoặc TV.

### Chạm trực tiếp {#touch-direct-touch}

Một số ứng dụng, chẳng hạn như trò chơi âm thanh, cần nhận thao tác chạm ngay khi thực hiện, nhưng tính năng khám phá bằng cách chạm nhận các lần nhấn và vuốt trước. Với tính năng chạm trực tiếp, SandFly chuyển thao tác chạm thẳng đến các ứng dụng bạn chọn, trong khi SandFly vẫn bật và vẫn đọc. Tính năng chạm trực tiếp cần Android 11 trở lên và không có trên đồng hồ hoặc TV.

#### Bật chạm trực tiếp cho một ứng dụng {#touch-direct-touch-apps}

1. Chuyển đến **Chạm** > **Chạm trực tiếp**.
2. Trong **Ứng dụng**, bật từng ứng dụng nhận thao tác chạm trực tiếp.

Khi một ứng dụng bạn đã chọn chuyển lên phía trước, SandFly đọc "Đã bật chạm trực tiếp", và khi thao tác chạm trở lại SandFly, SandFly đọc "Đã tắt chạm trực tiếp".

Màn hình **Chạm trực tiếp** có:

- **Chạm trực tiếp**: bật hoặc tắt tính năng cho mọi ứng dụng. Bật theo mặc định.
- **Đọc khi chạm trực tiếp thay đổi**: bật theo mặc định.
- **Rung khi chạm trực tiếp thay đổi**: tắt theo mặc định.
- **Sao lưu chế độ cài đặt** và **Khôi phục chế độ cài đặt**: lưu chế độ cài đặt chạm trực tiếp vào tệp và tải chế độ cài đặt từ tệp, chẳng hạn như trên thiết bị khác.
- **Ứng dụng**: các ứng dụng và bàn phím ảo, mỗi mục có một hộp đánh dấu.

Lệnh **Bật hoặc tắt chạm trực tiếp cho ứng dụng này** thêm ứng dụng ở phía trước vào danh sách hoặc xoá ứng dụng đó khỏi danh sách, và bật **Chạm trực tiếp** khi lệnh bật một ứng dụng. Chỉ định lệnh này cho một lần nhấn phím âm lượng để người hỗ trợ nhìn được có thể dùng một ứng dụng không hoạt động với SandFly trong khi SandFly vẫn đọc, và bạn có thể tắt chạm trực tiếp mà không cần chạm vào màn hình. Khi SandFly hoặc ngăn thông báo ở phía trước, SandFly đọc "Không có ứng dụng để chạm trực tiếp".

Để tắt rồi bật lại chạm trực tiếp mà không rời khỏi ứng dụng, thêm ô **Chạm trực tiếp** vào phần cài đặt nhanh.

#### Khi SandFly lấy lại thao tác chạm {#touch-direct-touch-return}

Thao tác chạm trở lại SandFly khi một hộp thoại mở ra, một ứng dụng khác mở ở trên cùng, ngăn thông báo hoặc phần cài đặt nhanh che từ nửa màn hình trở lên, một trường văn bản được đặt tiêu điểm hoặc màn hình tắt. Thao tác chạm trở lại ứng dụng khi các thành phần đó không còn. Bàn phím ảo luôn thuộc về SandFly, nên bạn có thể khám phá bàn phím trong khi phần còn lại của màn hình dùng chạm trực tiếp.

#### Nhập trực tiếp {#touch-direct-typing}

Đối với ứng dụng tự vẽ bàn phím riêng, hãy bật tính năng nhập trực tiếp: trong danh sách **Ứng dụng**, mở các thao tác của ứng dụng và chọn **Bật nhập trực tiếp**. Khi đó, vùng bàn phím cũng nhận thao tác chạm trực tiếp, và ứng dụng trong danh sách hiển thị "Đã bật nhập trực tiếp". **Tắt nhập trực tiếp** tắt tính năng này.

#### Bàn phím tự đọc {#touch-direct-touch-keyboards}

Bàn phím tự đọc, chẳng hạn như ứng dụng bàn phím chữ nổi, cần nhận thao tác chạm trong mọi ứng dụng. Bật bàn phím đó trong danh sách **Ứng dụng**. Khi bàn phím hiển thị, thao tác chạm trên bàn phím được chuyển thẳng đến bàn phím trong mọi ứng dụng, và phần còn lại của màn hình vẫn thuộc về SandFly. Bàn phím vẽ các phím trong lớp phủ hỗ trợ tiếp cận và có dịch vụ hỗ trợ tiếp cận riêng đang bật sẽ giữ vùng chạm mà bàn phím đó đặt, mà không cần có trong danh sách.

#### Ứng dụng tự chọn vùng nhận chạm trực tiếp {#touch-direct-touch-areas}

Một ứng dụng có thể khai báo rằng ứng dụng cần chạm trực tiếp. SandFly bật ứng dụng đó vào lần đầu tiên ứng dụng chuyển lên phía trước; bạn có thể tắt ứng dụng trong danh sách **Ứng dụng**. Một ứng dụng cũng có thể chỉ nhận chạm trực tiếp trên một phần màn hình, chẳng hạn như bàn cờ trong trò chơi, trong khi tính năng khám phá bằng cách chạm hoạt động trên phần còn lại, và có thể tự dừng chạm trực tiếp. Các ứng dụng này chỉ hoạt động khi được bật trong danh sách **Ứng dụng**. Giao diện dành cho nhà phát triển được mô tả trong [](#api-direct-touch).

### Sửa lỗi khám phá bằng cách chạm bị treo {#touch-stuck}

Trên một số điện thoại, sau thao tác chạm bằng nhiều ngón tay, Android có thể dừng tính năng khám phá bằng cách chạm cho mọi trình đọc màn hình cho đến khi điện thoại khởi động lại. Cử chỉ vuốt và nhấn vẫn hoạt động, nhưng di chuyển ngón tay trên màn hình không đọc gì.

**Chạm** > **Sửa lỗi khám phá bằng cách chạm bị treo**, bật theo mặc định, phát hiện tình trạng này từ các thao tác chạm khám phá không tìm thấy mục nào. Để sửa lỗi, SandFly cần quyền DUMP:

- Khi Shizuku đang chạy, SandFly cấp quyền khi SandFly khởi động và khi bạn bật chế độ cài đặt này; lần đầu tiên, Shizuku hiển thị yêu cầu cho phép SandFly. Xem [](#updates).
- Nếu không có Shizuku, cấp quyền một lần bằng adb. Khi chưa có quyền, chế độ cài đặt hiển thị lệnh, và thao tác **Sao chép lệnh** của chế độ cài đặt sẽ sao chép lệnh:

```
adb shell pm grant io.github.aaron_gh.sandfly android.permission.DUMP
```

Khi có quyền, SandFly đọc "Đang sửa lỗi khám phá bằng cách chạm", kết thúc các thao tác chạm mà Android để ở trạng thái nhấn, và đọc "Đã sửa lỗi khám phá bằng cách chạm". Thao tác chạm trong khi sửa lỗi được chuyển thẳng đến ứng dụng. Tính năng này hoạt động trên các điện thoại liệt kê những thao tác chạm này trong `dumpsys input`, chẳng hạn như điện thoại Samsung.

Nếu không có quyền, hoặc trên các điện thoại khác, SandFly chỉ có thể thông báo rằng tính năng khám phá bằng cách chạm có thể bị treo, và bạn cần khởi động lại điện thoại. Khám phá một vùng không có gì để đọc, chẳng hạn như trò chơi, cũng không tìm thấy mục nào, nên cảnh báo có thể sai, tối đa một lần mỗi 10 phút.

Khi màn hình tắt trong lúc chạm, Android có thể giữ các ngón tay đã nhấc ở trạng thái nhấn, và khi đó chỉ tính năng khám phá bằng cách chạm hoạt động: cử chỉ và nhấn đúp không có tác dụng. SandFly phát hiện tình trạng này khi màn hình tắt trong lúc chạm, hoặc khi hai thao tác chạm liên tiếp kết thúc bằng khám phá bằng cách chạm, rồi tắt và bật lại tính năng khám phá bằng cách chạm. Thao tác chạm kết thúc do ngón tay tiếp theo chạm xuống, như khi nhập nhanh, không được tính. Tính năng này không phụ thuộc vào **Sửa lỗi khám phá bằng cách chạm bị treo** hoặc quyền DUMP.

### Đặt lại mọi chế độ cài đặt độ trễ {#touch-reset-delays}

**Chạm** > **Đặt lại mọi chế độ cài đặt độ trễ** đặt lại các chế độ cài đặt sau về giá trị mặc định, sau hộp thoại **Đặt lại chế độ cài đặt độ trễ?**:

- **Chạm** > **Nhấn một lần để kích hoạt** và **Độ trễ tiêu điểm**.
- **Hiển thị** > **Tắt hiệu ứng động**.
- **Nhập** > **Phương thức nhập**, **Độ trễ của thao tác chạm và giữ khi nhập**, **Độ trễ tiêu điểm khi nhập** và **Thông báo các phím trên bàn phím nhanh hơn**.
- **Điều hướng** > **Đọc các mục trước khi chúng được cuộn vào màn hình**.
- Việc các chế độ điều khiển chức năng đọc **Độ trễ tiêu điểm** và **Độ trễ tiêu điểm khi nhập** có hiển thị hay không.

Xem [](#typing) để biết các chế độ cài đặt nhập.

## Lệnh thoại {#voice-commands}

Lệnh thoại chạy các lệnh của SandFly bằng lời nói: di chuyển tiêu điểm, đọc, chỉnh sửa văn bản, mở ứng dụng, kích hoạt mục trên màn hình, gọi cho một người liên hệ, gửi tin nhắn hoặc mô tả màn hình. Một lệnh thoại có thể chứa nhiều lệnh nối tiếp nhau. **Lệnh thoại** trong phần cài đặt SandFly bật AI cho các lệnh mà SandFly không hiểu, đặt giới hạn thời gian chỉnh sửa bằng giọng nói, chứa các lệnh thoại bạn tạo và liệt kê các cụm từ mà SandFly không hiểu.

Để xem danh sách đầy đủ các cụm từ, xem [](#appendix-voice-commands).

### Bắt đầu lệnh thoại {#voice-commands-start}

1. Dùng lệnh **Bắt đầu lệnh thoại**. Trong bố cục cử chỉ SandFly, vuốt sang phải rồi lên. Xem [](#appendix-gestures).
2. Nói lệnh.

SandFly hiện **Dùng lệnh thoại để điều khiển SandFly** cùng các ví dụ về những gì bạn có thể nói. Chọn **Dùng lệnh thoại** để bắt đầu ghi âm. Để hộp thoại này không hiện lại, bỏ đánh dấu **Luôn hiển thị thông báo này**.

Lệnh thoại cần quyền dùng micrô. SandFly ghi âm bằng trình nhận dạng lời nói đã chọn trong **Nhập** > **Nhập bằng giọng nói**. Xem [](#typing).

Không dùng được lệnh thoại khi màn hình bị khoá hoặc trong khi thiết lập thiết bị. Khi màn hình bị khoá, SandFly thông báo điều này và đọc tên cử chỉ mở trình đơn SandFly.

Để liệt kê các lệnh, nói “Trợ giúp” hoặc “Tôi có thể nói gì”. SandFly mở **Tổng quan về lệnh thoại**.

Lệnh **Bắt đầu lệnh thoại** cũng có trong danh mục **Thao tác trên hệ thống**, nên một phím tắt hoặc một mục trình đơn có thể chạy lệnh này. Để thêm lệnh này vào trình đơn SandFly, xem [](#commands-edit-menu).

### Nhập lệnh {#voice-commands-typed}

**Nhập lệnh bằng chữ nổi** và **Nhập lệnh trên bàn phím**, trong nhóm **Thao tác trên hệ thống** của **Lệnh**, nhận lệnh thoại dưới dạng văn bản thay vì lời nói. Theo mặc định, cả hai lệnh đều không có cử chỉ hoặc phím tắt. Văn bản chạy giống như khi nói cùng các từ đó, với cùng phản hồi bằng lời nói: tên lệnh, tên của macro, trình đơn tuỳ chỉnh và lệnh tập lệnh, lệnh thoại tuỳ chỉnh, các mẫu cụm từ như "gọi Anna" hoặc "mở Telegram", chuỗi lệnh, và dịch vụ AI khi **Hiểu lệnh thoại bằng AI** bật. Xem [](#voice-commands-phrases). Lệnh được nhập không cần micrô, và không dùng được khi màn hình bị khoá.

- **Nhập lệnh bằng chữ nổi** hiển thị bề mặt chữ nổi trên toàn bộ màn hình. Xem [](#braille-commands-command-line).
- **Nhập lệnh trên bàn phím** mở một trường ở đầu màn hình cho bàn phím vật lý. SandFly thông báo từng ký tự được nhập. Backspace xoá ký tự cuối cùng, Mũi tên lên và Mũi tên xuống chuyển đến các lệnh cũ hơn và mới hơn đã nhập trước đó, và Enter chạy lệnh. Escape đóng trường mà không chạy lệnh, và SandFly thông báo "Đã đóng mục nhập lệnh". Khi trường đang mở, các phím không được chuyển đến ứng dụng trên màn hình, trừ các phím được nhấn cùng Phím SandFly, Ctrl, Meta hoặc Alt trái. Chạm vào màn hình, một ứng dụng khác mở ra và màn hình tắt sẽ đóng trường.

SandFly giữ 20 lệnh gần nhất được nhập bằng chữ nổi hoặc trên bàn phím cho đến khi SandFly dừng. Các lệnh này không được lưu.

### Những gì bạn có thể nói {#voice-commands-phrases}

SandFly xử lý những gì bạn nói theo thứ tự sau:

1. Lệnh thoại tuỳ chỉnh, theo cụm từ của lệnh đó. Xem [](#voice-commands-custom).
2. Tên của bất kỳ lệnh nào, như SandFly hiện trên màn hình **Lệnh**, chẳng hạn như “Đọc từ trên cùng”, “Mô tả hình ảnh” hoặc “Tiêu đề tiếp theo”. Tên các macro, trình đơn tuỳ chỉnh và lệnh tập lệnh của bạn cũng được tính. Tên của một ứng dụng, chẳng hạn như “Gmail”, mở ứng dụng đó, trừ khi có một lệnh mang tên đó. Xem [](#commands-list).
3. Một mẫu cụm từ, chẳng hạn như “mở Chrome”, “nhấn Cài đặt”, “gọi cho Sam” hoặc “nhập xin chào”. Xem [](#voice-commands-sandfly).
4. Một trong các lệnh thoại gốc, chẳng hạn như “Tìm lưu”, “Di chuyển theo từ”, “nói nhanh hơn” hoặc “Sao chép”. Xem [](#appendix-voice-commands).
5. Khi **Hiểu lệnh thoại bằng AI** đang bật, dịch vụ AI. Xem [](#voice-commands-ai).

Chữ hoa, chữ thường và dấu câu do trình nhận dạng lời nói thêm vào không ảnh hưởng. Các từ như “vui lòng”, “làm ơn”, “bạn có thể”, “tôi muốn” và “bây giờ” ở đầu, và “vui lòng”, “nhé”, “giúp tôi” và “ngay bây giờ” ở cuối, được bỏ qua.

Khi SandFly không hiểu một lệnh, SandFly đọc “Không thể nhận ra lệnh này” và cách xem danh sách lệnh. Lần thứ ba SandFly không hiểu cùng một cụm từ, SandFly cũng đọc “Đã thêm vào Cụm từ không hiểu được”. Xem [](#voice-commands-not-understood).

#### Ứng dụng, mục và văn bản {#voice-commands-sandfly}

- **Mở ứng dụng**: “mở”, “mở ứng dụng”, “khởi chạy”, “bắt đầu” hoặc “chuyển sang”, rồi tên ứng dụng. SandFly chọn ứng dụng có đúng toàn bộ tên đó, nếu không có thì chọn ứng dụng có tên bắt đầu bằng tên đó, nếu vẫn không có thì chọn ứng dụng có tên chứa một từ trong đó. Khi không có ứng dụng nào khớp, hoặc nhiều ứng dụng khớp như nhau, SandFly chạy lệnh có tên đó, chẳng hạn như “mở thông báo”; nếu không có lệnh nào như vậy, lệnh thoại không được hiểu.
- **Kích hoạt mục trên màn hình**: “nhấn”, “nhấn vào”, “nhấn đúp vào”, “bấm”, “bấm vào”, “kích hoạt” hoặc “chọn”, rồi văn bản của mục. SandFly kích hoạt mục đầu tiên có toàn bộ văn bản là văn bản đó, nếu không có thì kích hoạt mục đầu tiên có văn bản chứa văn bản đó. Khi không có mục nào, SandFly đọc “Không tìm thấy” và văn bản. “Nhấn enter” chạy lệnh **Dòng mới**. “Chọn” cùng một văn bản có trong trường văn bản đang được lấy tiêu điểm sẽ chọn văn bản đó. Xem [](#voice-commands-text).
- **Nhập văn bản**: “nhập”, “gõ” hoặc “viết”, rồi văn bản. SandFly nhập văn bản vào trường chỉnh sửa đang được lấy tiêu điểm và đọc văn bản đã nhập, trừ trong trường mật khẩu.
- **Chạy lệnh**: “chạy” hoặc “thực hiện” rồi tên một lệnh, hoặc “chạy macro” rồi tên một macro, chẳng hạn như “chạy macro buổi sáng”.
- **Chờ**: “chờ”, “chờ một giây”, hoặc “chờ” rồi một số giây, tối đa 60, chẳng hạn như “chờ 5 giây”. Dùng lệnh này giữa các lệnh trong một chuỗi.

#### Văn bản trong trường văn bản {#voice-commands-text}

Các cụm từ này áp dụng cho văn bản của trường văn bản có tiêu điểm nhập.

- **Di chuyển con trỏ**: một số và “ký tự”, “từ”, “câu”, “dòng” hoặc “đoạn”, rồi “tiếp theo”, “kế tiếp”, “trước” hoặc “trước đó”; hoặc “sang phải”, “sang trái”, “tiến”, “lùi” hoặc “quay lại”, rồi số và đơn vị. Ví dụ: “3 từ tiếp theo”, “di chuyển sang trái năm từ” hoặc “lùi hai dòng”. Có thể nói “di chuyển”, “di chuyển con trỏ” hoặc “đi” ở đầu. SandFly di chuyển con trỏ và đọc văn bản mà con trỏ đi qua.
- **Đầu và cuối**: “đầu” hoặc “cuối”, rồi “từ”, “câu”, “dòng”, “đoạn” hoặc “văn bản”, chẳng hạn như “cuối dòng” hoặc “đi đến đầu câu”. “Đến đầu” và “đến cuối” là đầu và cuối văn bản. SandFly di chuyển con trỏ đến đó và đọc văn bản mà con trỏ đi qua. Khi con trỏ đã ở đầu hoặc cuối, con trỏ di chuyển đến đầu của đơn vị trước đó hoặc cuối của đơn vị tiếp theo.
- **Chọn, sao chép, cắt hoặc xoá**: “chọn”, “sao chép”, “cắt” hoặc “xóa”, rồi một trong các cụm từ ở trên, chẳng hạn như “xóa năm từ tiếp theo”, “sao chép 2 câu trước”, “chọn dòng tiếp theo”, “xóa từ trước” hoặc “xóa đến cuối dòng”. SandFly đọc “Văn bản được chọn” và văn bản đã chọn, “đã sao chép” và văn bản đã sao chép, “đã cắt” và văn bản đã cắt, hoặc “Đã xóa” và văn bản đã xoá. Thao tác sao chép không di chuyển con trỏ.
- **Chọn, sao chép, cắt hoặc xoá một văn bản**: “chọn”, “sao chép”, “cắt” hoặc “xóa”, rồi một văn bản trong trường, chẳng hạn như “chọn cá sấu”. SandFly tìm văn bản gần con trỏ nhất, bỏ qua chữ hoa, chữ thường và dấu câu giữa các từ, rồi thực hiện thao tác trên văn bản đó. Khi trường không có văn bản đó, SandFly đọc “Không tìm thấy” và văn bản.

Số là từ 1 đến 20, nói bằng chữ hoặc chữ số; nếu không có số, cụm từ áp dụng cho một đơn vị, như trong “chọn từ trước”. Từ, câu, dòng hoặc đoạn chứa con trỏ được tính là đơn vị đầu tiên, tính từ con trỏ. Từ được đếm không kể dấu câu. Một dòng kết thúc ở dấu ngắt dòng. Khi xoá toàn bộ từ, câu, dòng hoặc đoạn, SandFly cũng xoá dấu cách hoặc dấu ngắt dòng còn lại. Khi không còn gì để di chuyển qua, SandFly đọc “Phần đầu của trường” hoặc “Phần cuối của trường”.

Tên lệnh được ưu tiên: “Từ tiếp theo” và “Ký tự trước” chạy các lệnh đó. Xem [](#voice-commands-phrases).

Khi không có trường văn bản nào có tiêu điểm nhập, “chọn” cùng một văn bản sẽ kích hoạt mục có văn bản đó, còn các cụm từ khác được xử lý như các lệnh thoại gốc. “Chọn” cùng một văn bản cũng kích hoạt mục khi trường văn bản đang được lấy tiêu điểm là trường mật khẩu hoặc không có văn bản đó. Với các cụm từ khác, trong trường mật khẩu, SandFly đọc “Không có trong trường mật khẩu”.

#### Cuộc gọi và tin nhắn {#voice-commands-calls}

- **Gọi**: “gọi cho”, “gọi điện cho”, “gọi” hoặc “quay số”, rồi tên một người liên hệ hoặc một số điện thoại. SandFly đọc “Đang gọi” và tên, rồi bắt đầu cuộc gọi. Lần đầu tiên, SandFly yêu cầu quyền gọi điện thoại; hãy nói lại lệnh sau khi bạn cho phép. Nếu không có quyền này, ứng dụng điện thoại mở với số đó.
- **Gửi tin nhắn**: chẳng hạn như “gửi tin nhắn cho Sam nội dung tôi đang đến”, “nhắn tin cho Sam tôi đang đến”, “gửi tin nhắn cho Sam qua WhatsApp nội dung xin chào” hoặc “nói với Sam qua Signal xin chào”. Nếu không có văn bản, SandFly đọc “Tin nhắn cho” và tên, rồi ghi âm văn bản.

Để dùng tên người liên hệ, SandFly cần quyền đọc danh bạ và yêu cầu quyền này lần đầu tiên. Khi nhiều người liên hệ có cùng tên, SandFly đọc “Có nhiều liên hệ tên” và tên đầy đủ của họ; hãy nói tên đầy đủ. Khi không có người liên hệ nào có tên đó, SandFly đọc “Không có liên hệ tên” và tên.

Tin nhắn được gửi qua ứng dụng SMS mặc định, trừ khi bạn nêu tên một ứng dụng. Với SMS hoặc WhatsApp, SandFly mở cuộc trò chuyện với văn bản, đọc “Gửi cho”, tên và văn bản, rồi ghi âm câu trả lời. Nói “có”, “gửi”, “ok” hoặc “đồng ý”, SandFly nhấn **Gửi** và đọc “Đã nhấn Gửi”. Với câu trả lời khác, hoặc không có câu trả lời, tin nhắn không được gửi và vẫn ở trong ứng dụng, SandFly đọc “Chưa gửi tin nhắn”. Các ứng dụng khác mở màn hình chia sẻ với văn bản, nơi bạn chọn cuộc trò chuyện.

#### Mô tả {#voice-commands-describe}

- **Mô tả màn hình**: “mô tả màn hình” hoặc “trên màn hình có gì”.
- **Mô tả hình ảnh đang được lấy tiêu điểm**: “mô tả hình ảnh này”, “mô tả ảnh” hoặc “trong bức ảnh có gì”.
- **Sao chép**: “sao chép nó”, “sao chép cái đó” hoặc “sao chép mô tả” sao chép nội dung mô tả của lệnh trước, nếu không có thì sao chép cụm từ gần nhất mà SandFly đã đọc.
- **Gửi**: “gửi nó cho Sam”, “chia sẻ với Sam” hoặc “gửi nó cho Sam qua WhatsApp” gửi nội dung mô tả của lệnh trước dưới dạng tin nhắn, nếu không có thì gửi cụm từ gần nhất mà SandFly đã đọc. “Gửi mô tả hình ảnh cho Sam” và “gửi mô tả màn hình cho Sam” mô tả và gửi trong một lệnh; SandFly đọc “Gửi cho” và tên trước khi nhấn **Gửi**.

Các lệnh này dùng dịch vụ AI hoặc tính năng mô tả trên thiết bị được thiết lập trong **Mô tả hình ảnh và màn hình** và **Dịch vụ AI**. Xem [](#descriptions).

### Nối các lệnh {#voice-commands-chains}

Một lệnh thoại có thể chứa nhiều lệnh, nối bằng “rồi”, “sau đó”, “và sau đó”, “tiếp theo” hoặc “xong thì”, chẳng hạn như “mở Messages rồi gọi cho Sam”. “Và” cũng nối các lệnh khi mỗi phần là một lệnh: “về màn hình chính và mở Chrome” là hai lệnh, còn “nhấn Muối và tiêu” là một lệnh. SandFly chạy lần lượt từng lệnh, có một khoảng dừng ngắn sau mỗi lệnh làm thay đổi màn hình.

Khi một lệnh không thành công, chẳng hạn như không tìm thấy mục, SandFly đọc lý do và dừng. Một phần không phải là lệnh được xử lý như một lệnh thoại gốc; nếu cũng không phải lệnh thoại gốc, SandFly đọc “Không hiểu” và phần đó.

Để dừng một lệnh thoại đang chạy, bắt đầu một lệnh thoại khác và nói “dừng”, “hủy”, “thoát” hoặc “thôi”. Việc bắt đầu một lệnh thoại khác cũng dừng lệnh đang chạy.

### Chỉnh sửa bằng giọng nói {#voice-commands-editing}

**Bắt đầu chỉnh sửa bằng giọng nói**, trong danh mục **Chỉnh sửa văn bản**, ghi âm lần lượt các lệnh thoại cho trường văn bản đang được lấy tiêu điểm, không cần cử chỉ cho mỗi lệnh. Lệnh này không có cử chỉ theo mặc định. Xem [](#commands-list).

1. Di chuyển tiêu điểm đến một trường văn bản.
2. Chạy **Bắt đầu chỉnh sửa bằng giọng nói**. SandFly đọc “Đã bật chỉnh sửa bằng giọng nói”, và một tiếng chuông phát khi bắt đầu ghi âm.
3. Nói một lệnh. SandFly chạy lệnh, đọc kết quả và ghi âm lại khi đọc xong. Tiếng chuông phát lại khi bắt đầu ghi âm sau một lệnh.

Chỉnh sửa bằng giọng nói chỉ chạy các lệnh sau:

- Các lệnh trong danh mục **Chỉnh sửa văn bản** và **Di chuyển theo văn bản**, theo tên, chẳng hạn như “Chọn tất cả”, “Sao chép”, “Dán”, “Xóa văn bản”, “Di chuyển con trỏ đến cuối”, “Từ tiếp theo” hoặc “Ký tự trước”. **Nhập bằng giọng nói** và **Bắt đầu chỉnh sửa bằng giọng nói** không chạy. Xem [](#typing-editing-commands).
- “Nhập”, “gõ” hoặc “viết” cùng một văn bản; SandFly nhập văn bản đó tại con trỏ và đọc văn bản.
- “Dòng mới”, “đoạn mới” hoặc “nhấn enter”, các cụm từ này chạy **Dòng mới**.
- Các cụm từ cho văn bản trong trường văn bản, chẳng hạn như “xóa năm từ tiếp theo”, “cuối dòng” hoặc “chọn cá sấu”. Ở đây, “chọn” cùng một văn bản luôn áp dụng cho văn bản của trường. Xem [](#voice-commands-text).
- Các cụm từ chỉnh sửa văn bản của lệnh thoại gốc, chẳng hạn như “Chọn”, “Hoàn tất thao tác chọn”, “Xóa”, “Cắt” hoặc “Đánh vần VĂN BẢN”. Ở đây, các cụm từ này phải khớp với toàn bộ lệnh. Xem [](#appendix-voice-commands-text-editing).
- Các lệnh thoại tuỳ chỉnh chạy một trong các lệnh này hoặc một macro. Xem [](#voice-commands-custom).
- Chuỗi các lệnh này, chẳng hạn như “chọn tất cả rồi cắt”. Xem [](#voice-commands-chains).

Mọi nội dung khác đều không được chạy: SandFly đọc “Không hiểu” và những gì bạn nói, rồi ghi âm lại. Văn bản không phải lệnh không được nhập; hãy nói “nhập” trước văn bản.

Chỉnh sửa bằng giọng nói kết thúc, và SandFly đọc “Đã tắt chỉnh sửa bằng giọng nói”, khi:

- Bạn chạy lại **Bắt đầu chỉnh sửa bằng giọng nói**.
- Bạn nói “dừng chỉnh sửa”, “dừng chỉnh sửa bằng giọng nói”, “kết thúc chỉnh sửa”, “kết thúc chỉnh sửa bằng giọng nói”, “tắt chỉnh sửa bằng giọng nói”, “bắt đầu chỉnh sửa bằng giọng nói”, “dừng”, “hủy”, “thoát” hoặc “thôi”.
- Tiêu điểm rời khỏi trường văn bản.
- Đã hết **Lệnh thoại** > **Giới hạn thời gian chỉnh sửa bằng giọng nói** kể từ khi bắt đầu chỉnh sửa bằng giọng nói: 5, 10, 20 hoặc 30 phút, mặc định là 10.
- Nhận dạng lời nói không thành công ba lần liên tiếp, hoặc thiếu quyền dùng micrô.

Lời nói bị tắt tiếng trong khi SandFly ghi âm, để lời nói không bị ghi lại. Khi bạn không nói gì, việc ghi âm bắt đầu lại mà không có tiếng chuông. Chỉnh sửa bằng giọng nói ghi âm bằng trình nhận dạng lời nói đã chọn trong **Nhập** > **Nhập bằng giọng nói**, không có tính năng sửa lỗi bằng AI. **Nhập bằng giọng nói**, **Nhập bằng giọng nói, phát hoặc tạm dừng nội dung nghe nhìn** và **Bắt đầu lệnh thoại** kết thúc chỉnh sửa bằng giọng nói mà không đọc “Đã tắt chỉnh sửa bằng giọng nói”.

### Hiểu lệnh thoại bằng AI {#voice-commands-ai}

**Lệnh thoại** > **Hiểu lệnh thoại bằng AI** gửi lệnh thoại mà SandFly không hiểu, hoặc chuỗi lệnh không được hiểu hoàn toàn, tới dịch vụ AI đang dùng. Dịch vụ AI chuyển nội dung đó thành các lệnh. SandFly gửi những gì bạn nói, tên các lệnh và văn bản của các mục trên màn hình. Tắt theo mặc định.

Nút chuyển này cần một dịch vụ AI được thiết lập trong **Dịch vụ AI**: AI trên thiết bị, SandFly Pro hoặc một dịch vụ khác có khoá. Xem [](#descriptions) và [](#pro). Câu trả lời của AI có thể chạy lệnh, kích hoạt mục, mở ứng dụng, nhập văn bản, chờ, gọi điện, gửi tin nhắn, mô tả màn hình hoặc hình ảnh, sao chép hoặc đọc một câu trả lời ngắn.

### Lệnh thoại tuỳ chỉnh {#voice-commands-custom}

Lệnh thoại tuỳ chỉnh là một cụm từ chạy một lệnh. Lệnh thoại tuỳ chỉnh được ưu tiên hơn mọi lệnh thoại khác.

1. Trong phần cài đặt SandFly, chọn **Lệnh thoại**.
2. Trong **Lệnh thoại tuỳ chỉnh**, chọn **Thêm lệnh thoại**.
3. Nhập cụm từ, tối đa 200 ký tự.
4. Chọn một danh mục, rồi chọn lệnh.

Chọn một lệnh thoại tuỳ chỉnh để dùng **Đổi cụm từ**, **Đổi lệnh** và **Xoá**. Hai lệnh thoại tuỳ chỉnh không thể có cùng cụm từ.

**Xuất ra tệp** lưu các lệnh thoại tuỳ chỉnh vào một tệp, còn **Nhập từ tệp** thêm các lệnh thoại tuỳ chỉnh từ một tệp. Xem [](#api-item-files).

Lệnh thoại tuỳ chỉnh có thể chạy bất kỳ lệnh nào, kể cả macro hoặc trình đơn tuỳ chỉnh. Để chạy nhiều bước bằng một cụm từ, hãy tạo một macro và gán cho macro đó một cụm từ. Xem [](#macros).

### Cụm từ không hiểu được {#voice-commands-not-understood}

SandFly đếm các lệnh thoại mà SandFly không hiểu. Một cụm từ không được hiểu ba lần sẽ có trong danh sách **Lệnh thoại** > **Cụm từ không hiểu được**, và SandFly đọc “Đã thêm vào Cụm từ không hiểu được”.

Để biến một cụm từ trong danh sách thành lệnh thoại tuỳ chỉnh:

1. Trong phần cài đặt SandFly, chọn **Lệnh thoại**.
2. Trong **Cụm từ không hiểu được**, chọn cụm từ.
3. Chọn **Thêm lệnh thoại**.
4. Chọn một danh mục, rồi chọn lệnh.

Cụm từ đó bị xoá khỏi danh sách. **Xoá** xoá một cụm từ khỏi danh sách mà không tạo lệnh thoại.

Cụm từ được đếm theo cách khớp lệnh thoại tuỳ chỉnh: chữ hoa, chữ thường, dấu câu và các từ như “vui lòng” ở đầu hoặc cuối không ảnh hưởng. Chỉ toàn bộ lệnh thoại được tính, không tính một phần của chuỗi lệnh. Không được tính:

- Lệnh thoại nói khi trường mật khẩu có tiêu điểm nhập.
- Cụm từ bắt đầu bằng “nhập”, “gõ” hoặc “viết”.
- Cụm từ dài hơn 200 ký tự.
- Lệnh nói trong khi chỉnh sửa bằng giọng nói.

Số lần đếm bị xoá 7 ngày sau lần gần nhất cụm từ không được hiểu, và cụm từ trong danh sách bị xoá sau 30 ngày. SandFly lưu tối đa 50 cụm từ. Các cụm từ chỉ được lưu trên thiết bị, không có trong tệp cài đặt hoặc hồ sơ cài đặt.

**Lưu cụm từ không hiểu được** bật và tắt việc đếm. Bật theo mặc định. Khi tắt, SandFly xoá số lần đếm và danh sách.

### Ngôn ngữ {#voice-commands-languages}

Lệnh thoại dùng ngôn ngữ của thiết bị. Cụm từ của các lệnh thoại gốc, các mẫu cụm từ và các từ nối được dịch cùng với SandFly, và tên lệnh được nhận dạng theo ngôn ngữ mà SandFly hiển thị. Các cụm từ trong [](#appendix-voice-commands) là các cụm từ mà phiên bản tiếng Việt của SandFly chấp nhận.

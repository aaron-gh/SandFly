## Cử chỉ {#gestures}

SandFly chạy một lệnh cho mỗi cử chỉ bạn thực hiện trên màn hình cảm ứng: vuốt, nhấn, trượt từ cạnh màn hình, xoay hai ngón tay và nhiều cử chỉ khác. Hầu hết các cử chỉ có thể chạy bất kỳ lệnh nào, và bạn có thể thay đổi chúng trong **Cử chỉ**. Chương này mô tả các loại cử chỉ, các chế độ cài đặt trên màn hình **Cử chỉ**, cử chỉ trong từng ứng dụng và hồ sơ cử chỉ.

Các lệnh mà mỗi cử chỉ chạy theo mặc định được liệt kê trong [](#appendix-gestures). Bản thân các lệnh được mô tả trong [](#commands).

### Cách SandFly nhận dạng cử chỉ {#gestures-recognition}

Thao tác chạm đặt yên trên màn hình hoặc di chuyển chậm là khám phá bằng cách chạm: SandFly đọc mục dưới ngón tay. Thao tác chạm di chuyển nhanh, hoặc thao tác nhấn, là cử chỉ. Xem [](#reading) để biết về khám phá bằng cách chạm.

Trên Android 13 trở lên, SandFly tự nhận dạng cử chỉ. Nhiều cử chỉ trong chương này cần điều này: núm xoay, cử chỉ cạnh, cử chỉ góc, chà, chụm và tách, vuốt và giữ, vuốt ba đoạn, vuốt hai nét, nhấn rồi vuốt, cử chỉ giữ, cử chỉ tạo góc bằng hai ngón tay, nhấn 3 lần và nhấn 4 lần bằng một ngón tay, nhấn 4 lần bằng ba ngón tay, nhấn đúp bằng hai ngón tay ở phía trên và phía dưới màn hình, và nhấn bằng bốn ngón tay vào nửa trên hoặc nửa dưới màn hình. Các chế độ cài đặt thời gian trên màn hình **Cử chỉ** cũng cần điều này. Cử chỉ bằng hai ngón tay trở lên cần Android 11 trở lên.

Việc SandFly nhận dạng cử chỉ được điều khiển bằng **Chế độ cài đặt cho nhà phát triển** > **Điều khiển cử chỉ trong SandFly**, bật theo mặc định. Khi bạn tắt chế độ cài đặt này, Android nhận dạng cử chỉ, và các cử chỉ cùng chế độ cài đặt nêu trên không dùng được. Tắt rồi bật lại SandFly sau khi thay đổi chế độ cài đặt này.

### Nhấn {#gestures-taps}

- **Một ngón tay**: nhấn đúp kích hoạt mục được đặt tiêu điểm, và nhấn đúp và giữ sẽ chạm và giữ mục đó; xem **Nhấn đúp và giữ** trong [](#gestures-timing). Không thay đổi được các cử chỉ này. **Nhấn 3 lần** và **Nhấn 4 lần**, trong danh mục **1 ngón tay**, không làm gì theo mặc định và hoạt động ở bất kỳ đâu trên màn hình. Các cử chỉ này không có trên đồng hồ.
- **Hai, ba và bốn ngón tay**: nhấn, nhấn đúp và nhấn 3 lần với mỗi số ngón tay, và nhấn đúp và giữ. Hai và ba ngón tay còn có nhấn 3 lần và giữ, và ba ngón tay có nhấn và giữ cùng nhấn 4 lần.
- **Hai ngón tay ở phía trên và phía dưới**: **Nhấn đúp bằng 2 ngón tay, phía trên và phía dưới** là một cử chỉ riêng. Khi cử chỉ này có lệnh, thao tác nhấn đúp bằng hai ngón tay với một ngón ở một phần ba trên cùng của màn hình và ngón kia ở một phần ba dưới cùng sẽ chạy lệnh đó thay cho **Nhấn đúp bằng 2 ngón tay**. Phía trên và phía dưới là hai đầu của thiết bị khi cầm dọc: trên điện thoại, đó là đầu có loa thoại và đầu có cổng sạc, kể cả khi màn hình xoay ngang.
- **Bốn ngón tay trên một nửa màn hình**: **Nhấn bằng 4 ngón tay vào nửa trên** và **Nhấn bằng 4 ngón tay vào nửa dưới** là các cử chỉ riêng. Khi một trong hai cử chỉ có lệnh, thao tác nhấn bằng bốn ngón tay với cả bốn ngón tay trên nửa đó sẽ chạy lệnh này thay cho **Nhấn bằng 4 ngón tay**. Thao tác nhấn bằng bốn ngón tay có ngón tay trên cả hai nửa là **Nhấn bằng 4 ngón tay**.

Thao tác nhấn bằng hai, ba hoặc bốn ngón tay chạy lệnh khi các ngón tay nhấc lên, trừ khi một cử chỉ dài hơn bắt đầu bằng cùng các lần nhấn có lệnh, chẳng hạn như thêm một lần nhấn, nhấn và giữ, hoặc nhấn rồi vuốt. Khi đó, SandFly chờ lần nhấn tiếp theo. Khi bất kỳ ngón tay nào di chuyển trong lúc nhấn bằng nhiều ngón tay, thao tác chạm không còn là thao tác nhấn. Nhấn 4 lần bằng ba ngón tay luôn chạy ngay.

Nhấn đúp bằng một ngón tay chạy khi ngón tay nhấc lên, trừ khi **Nhấn 3 lần** hoặc **Nhấn 4 lần** có lệnh. Khi đó, SandFly chờ thêm một lần nhấn, và nhấn đúp kích hoạt sau thời gian chờ đó. Nhấn 3 lần chỉ chờ khi **Nhấn 4 lần** có lệnh. Ở một góc có cử chỉ góc, các lần nhấn là nhấn góc. Xem [](#gestures-corners).

**Thời gian giữa các lần nhấn bằng một ngón tay** đặt thời gian SandFly chờ thêm một lần nhấn bằng một ngón tay. Xem [](#gestures-timing).

### Vuốt {#gestures-swipes}

Thao tác vuốt di chuyển một hoặc nhiều ngón tay nhanh qua màn hình theo một hướng. Vuốt sang trái và sang phải bằng một ngón tay di chuyển đến mục trước và mục tiếp theo, còn vuốt lên và xuống thay đổi giá trị của chế độ điều khiển chức năng đọc hiện tại. Xem [](#reading).

Thao tác vuốt bằng hai ngón tay cuộn ứng dụng hoặc chạy lệnh SandFly. Xem [](#gestures-two-finger-swipes). Thao tác vuốt bằng ba và bốn ngón tay chạy lệnh SandFly.

#### Cử chỉ tiến lùi và cử chỉ tạo góc {#gestures-two-direction}

Cử chỉ tiến lùi vuốt theo một hướng rồi quay lại mà không nhấc ngón tay, chẳng hạn như **Vuốt lên rồi vuốt xuống**. Cử chỉ tạo góc vuốt theo một hướng rồi rẽ vuông góc, chẳng hạn như **Vuốt xuống rồi sang phải**. Các cử chỉ này nằm trong danh mục **Cử chỉ tiến lùi bằng 1 ngón tay** và **Cử chỉ tạo góc bằng 1 ngón tay** của màn hình **Cử chỉ**.

**Cử chỉ tạo góc bằng 2 ngón tay** có tám cử chỉ tạo góc bằng hai ngón tay, chẳng hạn như **Vuốt lên rồi sang phải bằng 2 ngón tay**. Các cử chỉ này không làm gì theo mặc định, chỉ hoạt động khi **Xử lý thao tác vuốt bằng 2 ngón tay trong SandFly** bật và bị ẩn khi chế độ cài đặt đó tắt. Di chuyển hai ngón tay theo một hướng rồi quay lại là cử chỉ chà, nên không có cử chỉ tiến lùi bằng hai ngón tay.

**Nhận dạng thao tác vuốt trước khi nhấc ngón tay** tắt và ẩn các cử chỉ tiến lùi và cử chỉ tạo góc bằng một ngón tay, cùng các cử chỉ tạo góc bằng hai ngón tay. Xem [](#gestures-swipes-before-lift).

#### Vuốt ba đoạn {#gestures-three-part}

Thao tác vuốt ba đoạn di chuyển một ngón tay theo ba hướng mà không nhấc ngón tay, mỗi đoạn rẽ khỏi đoạn trước, chẳng hạn như **Vuốt sang phải, lên rồi sang phải** hoặc **Vuốt lên, xuống rồi lên**. 36 cử chỉ này nằm trong danh mục **Vuốt ba đoạn** của màn hình **Cử chỉ**. Các cử chỉ này không làm gì theo mặc định, và thao tác vuốt ba đoạn không có lệnh sẽ không được nhận dạng. Mỗi đoạn cần độ dài bằng một đoạn của cử chỉ tạo góc. **Nhận dạng thao tác vuốt trước khi nhấc ngón tay** tắt và ẩn các cử chỉ này. Không có trên đồng hồ.

#### Vuốt và giữ {#gestures-swipe-and-hold}

Mỗi thao tác vuốt bằng một ngón tay, vuốt tiến lùi và vuốt tạo góc có một phiên bản kết thúc với ngón tay đặt yên trên màn hình, chẳng hạn như **Vuốt sang phải và giữ** hoặc **Vuốt sang trái rồi lên trên và giữ**. Vuốt, rồi giữ yên ngón tay: lệnh chạy khi hết thời gian giữ, trước khi bạn nhấc ngón tay. Nhấc ngón tay sớm hơn sẽ thành thao tác vuốt thông thường. Sau khi lệnh chạy, khi **Khám phá sau các cử chỉ chạy trước khi nhấc ngón tay** bật, di chuyển chính ngón tay đó sẽ khám phá màn hình, chẳng hạn như ứng dụng mà lệnh đã mở, và với **Nhấc ngón tay để kích hoạt**, nhấc ngón tay sẽ kích hoạt mục dưới ngón tay; khi lệnh đã mở trình đơn vòng tròn, ngón tay di chuyển trong trình đơn.

**Chạy vuốt và giữ sau khi nhấc ngón tay** chạy lệnh khi bạn nhấc ngón tay sau thời gian giữ, và ngón tay không khám phá gì trước khi nhấc lên. Di chuyển ngón tay sau thời gian giữ không thay đổi cử chỉ. Nút chuyển này nằm trên màn hình **Cử chỉ**, và trên mỗi hồ sơ cử chỉ, mỗi ứng dụng trong **Cử chỉ trong ứng dụng** và mỗi quy tắc của **Cử chỉ trên mục**, nơi nút chuyển ban đầu giống như trên màn hình **Cử chỉ**. Thao tác vuốt và giữ theo nút chuyển của hồ sơ, ứng dụng hoặc quy tắc cung cấp lệnh cho thao tác đó; với lệnh từ màn hình **Cử chỉ** hoặc từ tập lệnh, hồ sơ cử chỉ đang dùng quyết định. Tắt theo mặc định.

**Khám phá sau các cử chỉ chạy trước khi nhấc ngón tay** áp dụng cho mọi cử chỉ không phải thao tác vuốt mà chạy lệnh khi ngón tay vẫn đặt trên màn hình, chẳng hạn như vuốt và giữ hoặc nhấn đúp và giữ được đặt thành **Lệnh đã gán**. Khi chế độ này bật, di chuyển ngón tay sau khi lệnh chạy sẽ khám phá màn hình. Thao tác vuốt chạy trước khi bạn nhấc ngón tay, chẳng hạn như với **Nhận dạng thao tác vuốt trước khi nhấc ngón tay**, không bao giờ khám phá bằng phần còn lại của thao tác chạm. Khi chế độ này tắt, phần còn lại của thao tác chạm không làm gì cho đến khi bạn nhấc ngón tay. Khi lệnh đã mở trình đơn vòng tròn, ngón tay di chuyển trong trình đơn trong cả hai trường hợp. Nút chuyển này nằm trên cùng các màn hình như **Chạy vuốt và giữ sau khi nhấc ngón tay** và theo cùng thứ tự. Bật theo mặc định.

Một lần dừng ngắn hơn thời gian giữ tại chỗ rẽ của thao tác vuốt tạo góc hoặc vuốt tiến lùi vẫn là một phần của thao tác vuốt đó. Một lần dừng dài hơn là vuốt và giữ theo hướng đầu tiên, khi cử chỉ đó có lệnh.

16 cử chỉ này nằm ở cuối các danh mục **1 ngón tay**, **Cử chỉ tiến lùi bằng 1 ngón tay** và **Cử chỉ tạo góc bằng 1 ngón tay** và không làm gì theo mặc định. Thao tác vuốt và giữ không có lệnh sẽ không được nhận dạng, nên thao tác vuốt vẫn hoạt động như trước cho đến khi bạn chỉ định lệnh. **Thời gian giữ sau khi vuốt** đặt thời gian đặt yên ngón tay. Xem [](#gestures-timing). Không có trên đồng hồ.

#### Vuốt hai nét {#gestures-two-stroke}

Thao tác vuốt hai nét là hai lần vuốt bằng một ngón tay, nhấc ngón tay giữa hai lần, chẳng hạn như **Vuốt sang phải, nhấc tay rồi vuốt lên**. Mỗi lần vuốt có thể là vuốt một hướng, vuốt tiến lùi hoặc vuốt tạo góc, chẳng hạn như **Vuốt lên rồi sang trái, nhấc tay rồi vuốt sang phải** hoặc **Vuốt lên, nhấc tay rồi vuốt sang phải rồi xuống dưới**, tổng cộng 256 cử chỉ, bao gồm cả cùng một thao tác vuốt hai lần. Các cử chỉ này không làm gì theo mặc định. Trên màn hình **Cử chỉ**, 16 cử chỉ gồm các thao tác vuốt một hướng nằm trong danh mục **Vuốt hai nét**, các cử chỉ bắt đầu bằng vuốt một hướng và kết thúc bằng vuốt tiến lùi hoặc vuốt tạo góc nằm trong **Vuốt hai nét kết thúc bằng cử chỉ qua lại hoặc theo góc**, và các cử chỉ còn lại nằm trong một danh mục cho mỗi lần vuốt đầu tiên, chẳng hạn như **Vuốt hai nét bắt đầu bằng Vuốt lên rồi sang trái**.

Các cử chỉ này chỉ hoạt động khi **Thời gian giữa hai nét vuốt** được đặt. Xem [](#gestures-timing). Khi chế độ cài đặt này là **Tắt**, các danh mục vuốt hai nét bị ẩn. Lần vuốt thứ hai phải bắt đầu trong khoảng thời gian đó sau khi lần vuốt đầu tiên nhấc lên. Sau một lần vuốt, SandFly chỉ chờ lần vuốt thứ hai khi một thao tác vuốt hai nét bắt đầu bằng lần vuốt đó có lệnh, trong bố cục cử chỉ, hồ sơ cử chỉ đang dùng hoặc cử chỉ của ứng dụng. Các thao tác vuốt khác chạy ngay. Khi hết thời gian, hoặc khi thao tác chạm tiếp theo là nhấn, khám phá bằng cách chạm hoặc cử chỉ có nhiều ngón tay hơn, lần vuốt đầu tiên chạy như một thao tác vuốt thông thường.

Thao tác vuốt hai nét bắt đầu bằng vuốt tiến lùi hoặc vuốt tạo góc không làm thao tác vuốt một hướng nào phải chờ lần vuốt thứ hai, nên có thể đặt lệnh cho các thao tác vuốt hai nét trong khi các thao tác vuốt một hướng vẫn chạy ngay. Thao tác vuốt tiến lùi hoặc vuốt tạo góc trong một thao tác vuốt hai nét có lệnh vẫn được nhận dạng, kể cả khi bản thân thao tác đó không có lệnh. **Nhận dạng thao tác vuốt trước khi nhấc ngón tay** tắt và ẩn các thao tác vuốt hai nét có vuốt tiến lùi hoặc vuốt tạo góc. Không có trên đồng hồ.

### Núm xoay {#gestures-rotor}

Xoay hai ngón tay trên màn hình như xoay một núm vặn để chọn chế độ điều khiển chức năng đọc: theo chiều kim đồng hồ để chọn chế độ tiếp theo và ngược chiều kim đồng hồ để chọn chế độ trước. Sau đó vuốt lên hoặc xuống để thay đổi giá trị. Chế độ điều khiển chức năng đọc được mô tả trong [](#commands).

Mỗi bước xoay chuyển một chế độ điều khiển chức năng đọc, nên bạn có thể tiếp tục xoay để chuyển xa hơn. **Cử chỉ** > **Góc xoay cho mỗi bước của núm xoay**, trong **2 ngón tay**, đặt bước từ 15 đến 60 độ. Giá trị mặc định là 30 độ, tức một phần mười hai vòng. Chọn bước lớn hơn nếu bạn thường xoay qua chế độ điều khiển chức năng đọc bạn muốn. Cuộn bằng hai ngón tay không xoay núm xoay.

Bạn có thể chỉ định các lệnh khác cho **Xoay theo chiều kim đồng hồ bằng 2 ngón tay** và **Xoay ngược chiều kim đồng hồ bằng 2 ngón tay**.

### Chà, chụm và tách {#gestures-scrub-pinch-spread}

Để chà, di chuyển nhanh hai ngón tay qua màn hình theo một hướng rồi quay lại, mỗi nét dài khoảng một centimet. Theo mặc định, cử chỉ chà thực hiện thao tác quay lại. Di chuyển hai ngón tay chỉ theo một hướng vẫn cuộn. Khi vẫn có thể là cử chỉ chà, thao tác cuộn ngang bằng hai ngón tay có thể chờ tới khoảng nửa giây trước khi bắt đầu.

**Chụm bằng 2 ngón tay**, **Tách bằng 2 ngón tay** và các cử chỉ tương tự bằng 3 và 4 ngón tay không làm gì theo mặc định. Thao tác chụm hoặc tách được tính khi các ngón tay đã di chuyển khoảng nửa centimet về phía hoặc ra xa điểm giữa của chúng, mà không cùng di chuyển hoặc xoay nhiều. Khi thao tác chụm hoặc tách bằng hai ngón tay có lệnh, chuyển động hai ngón tay mà chụm nhiều hơn di chuyển sẽ chờ trước khi đến ứng dụng, nên các ứng dụng thu phóng bằng hai ngón tay có thể không thu phóng cho đến khi cả hai cử chỉ được đặt thành **Chưa gán**.

Chà, chụm và tách không có trên đồng hồ.

### Cử chỉ cạnh {#gestures-edges}

Cử chỉ cạnh bắt đầu ở sát cạnh màn hình, chẳng hạn như trên thanh điều hướng bằng cử chỉ hoặc thanh trạng thái. Các cử chỉ này nằm trong danh mục **Cạnh màn hình** của màn hình **Cử chỉ** và không có trên đồng hồ. **Dùng cử chỉ điều hướng của Android** tắt và ẩn các cử chỉ này. Xem [](#gestures-android-navigation).

#### Trượt vào từ cạnh {#gestures-edges-slide-in}

Trượt một ngón tay vào từ một cạnh:

- **Vuốt lên từ cạnh dưới**: sau khoảng 1 cm, SandFly phát một tiếng tách giống nút màn hình chính. Nhấc ngón tay tại đó để chuyển đến màn hình chính. Tiếp tục trượt thêm khoảng 4 cm đến tiếng tách thứ hai, và nhấc ngón tay tại đó để chạy **Vuốt dài lên từ cạnh dưới**, cử chỉ này mở ứng dụng gần đây.
- **Vuốt xuống từ góc trên bên trái** mở thông báo và **Vuốt xuống từ góc trên bên phải** mở cài đặt nhanh, sau cùng tiếng tách đầu tiên. **Vuốt dài xuống từ góc trên bên trái** và **Vuốt dài xuống từ góc trên bên phải**, ở tiếng tách thứ hai, không làm gì theo mặc định.
- Sang phải từ cạnh trái và sang trái từ cạnh phải. Nửa trên và nửa dưới của mỗi cạnh bên là các cử chỉ riêng, mỗi cử chỉ có một thao tác vuốt ngắn và một thao tác vuốt dài, chẳng hạn như **Vuốt sang phải từ nửa trên của cạnh trái**. Các cử chỉ này không làm gì theo mặc định.

Chỉ các thao tác trượt có lệnh mới phát tiếng tách. Thao tác trượt không có lệnh ở tiếng tách đầu tiên vẫn là thao tác vuốt thông thường cho đến tiếng tách thứ hai. Thao tác vuốt dài không có lệnh không có tiếng tách thứ hai. Nhấc ngón tay trước tiếng tách đầu tiên sẽ thành thao tác vuốt thông thường.

Trượt lùi từ tiếng tách thứ hai về tiếng tách đầu tiên phát một tiếng gõ ngắn, và trượt lùi về cạnh phát hai tiếng. Nhấc ngón tay ở cạnh sẽ hủy cử chỉ. Chạm vào cạnh, tiếng tách đầu tiên và tiếng tách thứ hai mỗi lần phát một âm thanh cao dần theo từng giai đoạn. Có thể tắt các âm thanh và kiểu rung này trong **Âm thanh và rung riêng lẻ**. Xem [](#sound).

Thao tác trượt bắt đầu cách xa cạnh, hoặc mất hơn khoảng nửa giây để đến tiếng tách đầu tiên, là thao tác vuốt thông thường hoặc khám phá bằng cách chạm. Ngón tay đặt yên ở cạnh trong 0,2 giây sẽ bắt đầu khám phá bằng cách chạm.

Ở một góc, hướng trượt quyết định cử chỉ. Thao tác trượt khớp với hai cử chỉ sẽ dùng cạnh trên hoặc cạnh dưới, và thao tác trượt vào được ưu tiên hơn thao tác trượt dọc theo cạnh.

#### Trượt dọc theo cạnh {#gestures-edges-slide-along}

Bạn cũng có thể trượt một ngón tay dọc theo một cạnh: lên hoặc xuống dọc cạnh trái hoặc cạnh phải, hoặc sang trái hoặc sang phải dọc cạnh trên hoặc cạnh dưới, chẳng hạn như **Vuốt lên dọc theo cạnh trái**. Bắt đầu ở sát cạnh và giữ ngón tay gần cạnh. Lệnh chạy khi bạn nhấc ngón tay sau khi trượt hết khoảng cách đến tiếng tách đầu tiên. Các cử chỉ này không làm gì theo mặc định và không phát âm thanh hoặc rung của cạnh.

#### Cuộn dọc theo cạnh {#gestures-edges-scroll}

Để cuộn ứng dụng bằng một ngón tay dọc theo một cạnh, bật **Cuộn bằng một ngón tay dọc theo cạnh trái**, **Cuộn bằng một ngón tay dọc theo cạnh phải**, **Cuộn bằng một ngón tay dọc theo cạnh trên** hoặc **Cuộn bằng một ngón tay dọc theo cạnh dưới** trong **Cạnh màn hình**. Tất cả đều tắt theo mặc định. Khi đó, thao tác trượt dọc theo cạnh đó di chuyển nội dung của ứng dụng theo ngón tay, giống như thao tác trượt bằng hai ngón tay: lên và xuống dọc cạnh trái và cạnh phải, sang trái và sang phải dọc cạnh trên và cạnh dưới.

Khi một cạnh dùng để cuộn, các cử chỉ trượt dọc theo cạnh đó không được dùng. Thao tác trượt vào từ cạnh vẫn là cử chỉ, và thao tác trượt lên và xuống từ các góc cũng vậy.

#### Trình đơn cạnh {#gestures-edge-menus}

Mỗi cạnh trái, phải, trên và dưới có thể là một trình đơn lệnh. Để thiết lập trình đơn cạnh:

1. Chuyển đến **Cử chỉ** > **Cạnh màn hình** > **Trình đơn cạnh trái**, **Trình đơn cạnh phải**, **Trình đơn cạnh trên** hoặc **Trình đơn cạnh dưới**.
2. Bật **Dùng cạnh trái làm trình đơn**, hoặc nút chuyển của cạnh đó.
3. Chọn **Thêm lệnh**, và chọn một lệnh trong cùng danh sách như cho cử chỉ. Các lệnh đã có trong trình đơn không được liệt kê. Danh sách vẫn mở, nên bạn có thể chọn thêm lệnh; quay lại khi xong. Một trình đơn có tối đa 20 lệnh.

Mỗi lệnh có **Thay đổi lệnh**, **Di chuyển lên**, **Di chuyển xuống**, **Di chuyển lên đầu**, **Di chuyển xuống cuối**, **Di chuyển lên trước…** và **Xoá**. **Di chuyển lên trước…** liệt kê các mục khác của trình đơn và di chuyển lệnh lên ngay trước mục bạn chọn. Sau khi di chuyển, SandFly thông báo vị trí mới, chẳng hạn như "Vị trí 1/15".

Để dùng trình đơn, bắt đầu ở sát cạnh và trượt dọc theo cạnh: lên hoặc xuống dọc cạnh trái và cạnh phải, sang trái hoặc sang phải dọc cạnh trên và cạnh dưới. Các lệnh chia đều chiều dài của cạnh, tính từ phía trên hoặc từ bên trái, nên mỗi lệnh luôn ở cùng một vị trí. SandFly đọc tên của từng lệnh kèm một tiếng tích khi ngón tay đến lệnh đó, và nhấc ngón tay sẽ chạy lệnh dưới ngón tay. Các lệnh thay đổi hồ sơ hoặc mở ứng dụng bắt đầu bằng tên, chẳng hạn như "Tiếng Tây Ban Nha, hồ sơ giọng nói" hoặc "Gmail", và các lệnh danh sách web bỏ chữ "Hiện", chẳng hạn như "Danh sách đường liên kết". Di chuyển vào trong từ cạnh quá ba lần độ rộng cạnh, và ít nhất 1,5 cm, sẽ đọc "Huỷ", và nhấc ngón tay tại đó không chạy lệnh nào. Di chuyển trở lại cạnh sẽ quay lại các lệnh.

Trình đơn của cạnh trái và cạnh phải bắt đầu cách xa các góc, vì các góc thuộc về cạnh trên và cạnh dưới. Trình đơn của cạnh trên và cạnh dưới bắt đầu ở bất kỳ đâu dọc theo cạnh, kể cả các góc.

Khi một cạnh là trình đơn, các cử chỉ trượt dọc theo cạnh đó và thao tác cuộn dọc theo cạnh đó không được dùng. Thao tác trượt vào từ cạnh đó vẫn là cử chỉ, trừ khi trình đơn đi vào từ cạnh, như mô tả bên dưới. Thao tác trượt bắt đầu trên bàn phím không phải là trình đơn, nên các phím ở cạnh vẫn nhập như bình thường, kể cả với trình đơn cạnh dưới.

Để trượt vào từ cạnh, bật **Trượt vào từ cạnh** trên cùng màn hình. Có thể thay đổi chế độ cài đặt này khi cạnh đang là trình đơn. Mỗi cạnh có nút chuyển riêng, tắt theo mặc định. Bắt đầu ở sát cạnh và trượt vào về phía giữa màn hình. Trình đơn bắt đầu ở khoảng cách đến tiếng tách đầu tiên, và các lệnh chia đều phần còn lại của chiều rộng, hoặc chiều cao đối với cạnh trên và cạnh dưới, từ khoảng cách đến tiếng tách đầu tiên đến cạnh còn lại của màn hình, nên mỗi lệnh luôn ở cùng một vị trí. Trượt lùi về phía cạnh sẽ đi ngược qua các lệnh. Di chuyển ngang qua hướng trượt quá ba lần độ rộng cạnh, và ít nhất 1,5 cm, sẽ đọc "Huỷ", và nhấc ngón tay tại đó không chạy lệnh nào. Di chuyển trở lại sẽ quay lại các lệnh. Khi đó, trình đơn thay thế các thao tác trượt vào từ cạnh đó, kể cả từ các góc của cạnh, cùng các cử chỉ và tập lệnh dùng các thao tác này, chẳng hạn như Màn hình chính và Tổng quan từ cạnh dưới hoặc ngăn thông báo từ cạnh trên. Ở một góc, thao tác trượt vào từ cạnh bên có cử chỉ được ưu tiên hơn trình đơn dọc theo cạnh trên hoặc cạnh dưới. Các cử chỉ trượt dọc theo cạnh và thao tác cuộn dọc theo cạnh hoạt động trở lại. Khi thao tác cuộn dọc theo cạnh đó bật, thao tác trượt vào mà sớm lệch dọc theo cạnh sẽ cuộn.

#### Chia trình đơn cạnh bên thành hai nửa {#gestures-edge-menu-halves}

Trình đơn cạnh trái và cạnh phải có thể được chia thành nửa trên và nửa dưới, mỗi nửa có các lệnh riêng:

1. Chuyển đến **Cử chỉ** > **Cạnh màn hình** > **Trình đơn cạnh trái** hoặc **Trình đơn cạnh phải**.
2. Bật **Chia thành nửa trên và nửa dưới**. Có thể thay đổi chế độ cài đặt này khi cạnh đang là trình đơn.

Khi đó, màn hình hiển thị **Nửa trên** và **Nửa dưới**, mỗi nửa có các lệnh và trình đơn con của nửa đó, **Thêm lệnh** và **Thêm trình đơn con**. Các lệnh mà trình đơn đã có trước đó được đưa vào nửa trên. Mỗi nửa chứa tối đa 20 mục. Khi tắt nút chuyển, nửa dưới được giữ lại và chỉ nửa trên được dùng.

Khi **Trượt vào từ cạnh** bật, thao tác trượt vào từ nửa trên của cạnh đi qua các lệnh của nửa trên, và thao tác trượt vào từ nửa dưới đi qua các lệnh của nửa dưới. Thao tác trượt vào từ một nửa không có lệnh là cử chỉ cạnh, chẳng hạn như **Vuốt sang phải từ nửa dưới của cạnh trái**. Khi **Trượt vào từ cạnh** tắt, các lệnh của nửa trên chia đều nửa trên của cạnh, và các lệnh của nửa dưới chia đều nửa dưới; trượt dọc theo cạnh sẽ đi từ nửa này sang nửa kia.

**Thêm vào trình đơn cạnh** trên màn hình của một lệnh liệt kê riêng từng nửa, chẳng hạn như **Trình đơn cạnh trái** > **Nửa trên**. Trình đơn con được mở từ một trong hai nửa, hoặc từ cạnh còn lại, dùng toàn bộ cạnh cho đến khi cạnh trở về trình đơn của mình.

#### Trình đơn con của cạnh {#gestures-edge-submenus}

Trình đơn cạnh có thể chứa trình đơn con, và trình đơn con có thể chứa lệnh và các trình đơn con khác. Chọn **Thêm trình đơn con** trên màn hình của trình đơn và nhập tên. Trình đơn con chứa tối đa 20 mục và là một trong 20 mục của trình đơn chứa nó. Mỗi trình đơn con có **Mở**, các thao tác di chuyển giống như một lệnh, **Đổi tên** và **Xoá**. Màn hình của trình đơn con có **Mở ở cạnh còn lại**, tắt theo mặc định, **Thêm lệnh**, **Thêm trình đơn con**, **Đổi tên** và **Xoá**.

SandFly đọc trình đơn con với chữ "Trình đơn" trước tên, chẳng hạn như "Trình đơn Âm nhạc". Nhấc ngón tay trên trình đơn con sẽ mở trình đơn con đó:

- Khi **Mở ở cạnh còn lại** tắt, các mục của trình đơn con thay thế các mục trên cùng cạnh.
- Khi **Mở ở cạnh còn lại** bật, các mục của trình đơn con nằm ở cạnh đối diện: cạnh phải cho cạnh trái, cạnh dưới cho cạnh trên, và ngược lại. Cạnh đó hiển thị các mục này kể cả khi cạnh không phải là trình đơn. Cạnh nơi chọn trình đơn con giữ nguyên các mục của mình.

Sau đó SandFly đọc trình đơn con và cạnh của trình đơn con, chẳng hạn như "Trình đơn Âm nhạc, cạnh phải". Các mục chia cạnh giống như các lệnh của chính trình đơn, và đi dọc theo cạnh hoặc vào từ cạnh giống như trình đơn nơi mở trình đơn con. Nhấc ngón tay trên một lệnh sẽ chạy lệnh đó, và cả hai cạnh trở về trình đơn của mình. Nhấc ngón tay ở nơi SandFly đọc "Huỷ" sẽ đưa cạnh đó về trình đơn trước và đọc tên trình đơn đó. Bất kỳ thao tác chạm nào khác, chẳng hạn như vuốt hoặc khám phá bằng cách chạm, sẽ đóng mọi trình đơn con đang mở. Trình đơn con không có lệnh nào bị bỏ khỏi trình đơn.

#### Cài đặt cạnh {#gestures-edge-settings}

Trong **Cạnh màn hình** trên màn hình **Cử chỉ**:

- **Độ rộng cạnh**: khoảng cách tối đa tính từ cạnh mà thao tác chạm có thể bắt đầu, từ 0,2 đến 2 cm. Giá trị mặc định là 0,5 cm.
- **Khoảng cách đến tiếng tách đầu tiên**: khoảng cách bạn trượt vào từ cạnh, hoặc dọc theo cạnh, đến tiếng tách đầu tiên, từ 0,5 đến 2 cm. Giá trị mặc định là 1 cm.
- **Khoảng cách từ tiếng tách thứ nhất đến thứ hai**: khoảng cách bạn trượt tiếp đến tiếng tách thứ hai, từ 1 đến 5 cm. Giá trị mặc định là 4 cm.
- **Đọc lệnh ở mỗi lần nhấp**: ở mỗi tiếng tách của thao tác trượt vào từ cạnh, SandFly đọc lệnh sẽ chạy khi nhấc ngón tay tại đó, chẳng hạn như "Màn hình chính". Tắt theo mặc định.

### Cử chỉ góc {#gestures-corners}

Mỗi góc màn hình có năm cử chỉ bằng một ngón tay, trong **Góc màn hình**: nhấn, nhấn đúp, nhấn 3 lần, nhấn đúp và giữ, và nhấn 3 lần và giữ, chẳng hạn như **Nhấn đúp góc trên bên trái**. Các cử chỉ này không làm gì theo mặc định. **Dùng cử chỉ điều hướng của Android** tắt và ẩn các cử chỉ này. Xem [](#gestures-android-navigation).

Góc không được chỉ định lệnh hoạt động như bình thường. Ở góc được chỉ định lệnh, các lần nhấn mà SandFly không dùng là thao tác nhấn thông thường: nhấn đúp vẫn kích hoạt. Nhấn đúp chỉ chờ lần nhấn thứ ba khi góc có lệnh nhấn 3 lần. Thao tác chạm di chuyển, thêm ngón tay hoặc đặt yên mà không có cử chỉ giữ là thao tác chạm thông thường, nên thao tác vuốt và cử chỉ cạnh từ góc vẫn hoạt động. Cử chỉ góc không bắt đầu trên bàn phím.

- **Kích thước góc**: kích thước hình vuông ở mỗi góc, từ 0,5 đến 2 cm. Giá trị mặc định là **Giống độ rộng cạnh**, tức ít nhất 0,5 cm.
- **Giới hạn thời gian nhấn góc**: thời gian tối đa một lần nhấn ở góc có thể giữ trước khi được tính là giữ, từ 0,15 đến 0,5 giây. Giá trị mặc định là **Mặc định của hệ thống**. Lần nhấn có cử chỉ giữ được chỉ định lệnh sẽ thành thao tác giữ đó sau **Thời gian nhấn và giữ** khi thời gian này ngắn hơn.

Không có trên đồng hồ.

### Nhấn rồi vuốt {#gestures-tap-then-swipe}

Danh mục **Nhấn rồi vuốt** có các cử chỉ nhấn một, hai hoặc ba lần bằng hai, ba hoặc bốn ngón tay rồi vuốt bằng cùng số ngón tay, chẳng hạn như **Nhấn đúp rồi vuốt lên bằng 2 ngón tay**, trong các danh mục **2 ngón tay**, **3 ngón tay** và **4 ngón tay** bên trong. Danh mục **Nhấn bằng 2 ngón tay, vuốt bằng 1 ngón tay** của danh mục này có các cử chỉ nhấn bằng hai ngón tay rồi vuốt bằng một ngón tay, chẳng hạn như **Nhấn bằng 2 ngón tay rồi vuốt lên bằng 1 ngón tay**. Các cử chỉ này không làm gì theo mặc định.

Thao tác vuốt là thao tác chạm tiếp theo sau lần nhấn cuối cùng và phải bắt đầu trong vòng 0,25 giây sau lần nhấn đó. Khi một trong các cử chỉ này có lệnh, các lần nhấn mà cử chỉ bắt đầu sẽ chờ thao tác vuốt. Không có trên đồng hồ.

### Cử chỉ giữ {#gestures-hold}

Cử chỉ giữ là giữ một ngón tay trên màn hình trong khi các ngón tay khác nhấn hoặc vuốt, chẳng hạn như **Giữ rồi vuốt sang phải bằng 1 ngón tay**. Ngón tay được giữ vẫn đặt trên màn hình, nên có thể lặp lại cử chỉ: giữ một ngón tay, vuốt sang phải bằng một ngón tay khác, rồi vuốt sang phải lần nữa. Danh mục **Giữ rồi thực hiện cử chỉ** có các cử chỉ này trong các danh mục **1 ngón tay**, **2 ngón tay**, **3 ngón tay**, **Cạnh màn hình** và **Góc màn hình** bên trong:

- Bằng 1, 2 hoặc 3 ngón tay: nhấn, nhấn đúp và nhấn 3 lần, vuốt lên, xuống, sang trái và sang phải, cùng các thao tác vuốt tiến lùi và vuốt tạo góc, chẳng hạn như **Giữ rồi vuốt lên rồi sang trái bằng 2 ngón tay**.
- Bằng 2 ngón tay: **Giữ rồi xoay theo chiều kim đồng hồ bằng 2 ngón tay** và **Giữ rồi xoay ngược chiều kim đồng hồ bằng 2 ngón tay**. Hai ngón tay xoay quanh nhau, như với núm xoay. Bước đầu tiên đến sau khi xoay 20 độ, và mỗi bước tiếp theo sau **Góc xoay cho mỗi bước của núm xoay**, trong khi các ngón tay vẫn đặt trên màn hình.
- Cạnh màn hình: vuốt vào từ mỗi cạnh và vuốt dọc theo mỗi cạnh, chẳng hạn như **Giữ rồi vuốt lên từ cạnh dưới** và **Giữ rồi vuốt xuống dọc theo cạnh phải**. Thao tác vuốt bắt đầu trong vùng cạnh. Xem [](#gestures-edge-settings).
- Góc màn hình: nhấn, nhấn đúp và nhấn 3 lần ở mỗi góc, chẳng hạn như **Giữ rồi nhấn góc trên bên trái**. Kích thước góc giống như của cử chỉ góc.

Các cử chỉ này không làm gì theo mặc định. SandFly chỉ nhận dạng các cử chỉ này khi một trong số đó có lệnh, và chỉ khi ngón tay được giữ đã đặt trên màn hình, ngoài bàn phím và không vuốt, trong **Thời gian giữa các lần nhấn bằng một ngón tay** cộng 0,05 giây, mặc định là 0,3 giây, trước khi ngón tay tiếp theo chạm xuống. Cử chỉ chạy khi các ngón tay của cử chỉ nhấc lên. Khi các ngón tay khác đang đặt trên màn hình, và sau khi một cử chỉ chạy cho đến khi ngón tay được giữ di chuyển khoảng 1 cm, ngón tay được giữ không di chuyển tiêu điểm hỗ trợ tiếp cận, và nhấc ngón tay đó lên không kích hoạt gì.

Mỗi cử chỉ này cũng có thể có lệnh cho ngón tay được giữ ở một nửa hoặc một góc phần tư của màn hình, trong các danh mục **Giữ ở nửa trên rồi thực hiện cử chỉ**, **Giữ ở nửa dưới rồi thực hiện cử chỉ**, **Giữ ở nửa bên trái rồi thực hiện cử chỉ**, **Giữ ở nửa bên phải rồi thực hiện cử chỉ**, **Giữ ở góc phần tư trên bên trái rồi thực hiện cử chỉ**, **Giữ ở góc phần tư trên bên phải rồi thực hiện cử chỉ**, **Giữ ở góc phần tư dưới bên trái rồi thực hiện cử chỉ** và **Giữ ở góc phần tư dưới bên phải rồi thực hiện cử chỉ**, chẳng hạn như **Giữ ở nửa trên rồi vuốt sang phải bằng 1 ngón tay**. Vị trí của ngón tay được giữ khi các ngón tay khác chạm xuống quyết định. Lệnh của góc phần tư chạy trước; nếu không có, lệnh của nửa trên hoặc nửa dưới, rồi của nửa bên trái hoặc nửa bên phải, rồi lệnh của **Giữ rồi thực hiện cử chỉ**.

Nhấn bằng một ngón tay là nhấn tách, thao tác này kích hoạt mục dưới ngón tay được giữ, trừ khi **Giữ rồi nhấn bằng 1 ngón tay** có lệnh. Không có trên đồng hồ.

Để luyện cử chỉ giữ, dùng các nhóm **Giữ rồi thực hiện cử chỉ** và **Giữ ở một nửa hoặc một góc phần tư rồi thực hiện cử chỉ** của công cụ luyện cử chỉ, hoặc **Thử cử chỉ** trong danh sách lệnh của một cử chỉ giữ. Xem [](#gestures-trainer).

### Nhấn vào mặt sau {#gestures-back-tap}

Nhấn vào mặt sau điện thoại hai, ba hoặc bốn lần bằng một ngón tay để chạy **Nhấn đúp vào mặt sau**, **Nhấn 3 lần vào mặt sau** hoặc **Nhấn 4 lần vào mặt sau**, trong **Nhấn vào mặt sau** trên màn hình **Cử chỉ**. Các cử chỉ này không làm gì theo mặc định. SandFly phát hiện các lần nhấn bằng gia tốc kế, chỉ khi màn hình bật, SandFly không bị tạm dừng và một cử chỉ nhấn vào mặt sau có lệnh hoặc được một tập lệnh đang chạy dùng. Các lần nhấn trong khi bạn chạm vào màn hình không được tính.

**Độ nhạy khi nhấn vào mặt sau** đặt độ mạnh cần thiết của một lần nhấn: **Thấp** cần các lần nhấn mạnh nhất, **Cao** cần các lần nhấn nhẹ nhất. Giá trị mặc định là **Vừa**. Tăng độ nhạy nếu các lần nhấn bị bỏ sót, và giảm độ nhạy nếu cử chỉ nhấn vào mặt sau chạy khi bạn đặt điện thoại xuống hoặc mang theo điện thoại. Đây là một chế độ cài đặt chung cho mọi cử chỉ nhấn vào mặt sau, cũng hiển thị trong danh mục **Nhấn vào mặt sau** của mỗi hồ sơ cử chỉ, và trên màn hình của một ứng dụng trong **Cử chỉ trong ứng dụng** hoặc của một quy tắc trong **Cử chỉ trên mục** có cử chỉ nhấn vào mặt sau.

Các lần nhấn chỉ chờ lần nhấn tiếp theo khi một cử chỉ có nhiều lần nhấn hơn có lệnh hoặc được một tập lệnh đang chạy dùng: nhấn đúp chạy sớm hơn khi **Nhấn 3 lần vào mặt sau** và **Nhấn 4 lần vào mặt sau** không có lệnh. Nhấn vào mặt sau không có trên đồng hồ hoặc TV. Cử chỉ nhấn vào mặt sau vẫn hoạt động khi thao tác chạm bị khóa. Xem [](#touch).

### Lắc {#gestures-shake}

Lắc nhanh điện thoại qua lại để chạy **Lắc**, trong **Lắc** trên màn hình **Cử chỉ**. Cử chỉ này không làm gì theo mặc định. Một lần lắc là ít nhất hai lần đưa qua mỗi hướng trong khoảng hai phần ba giây. Lắc liên tục chỉ chạy **Lắc** một lần. Lần lắc tiếp theo được tính sau khi điện thoại đứng yên trong giây lát. SandFly phát hiện lắc bằng gia tốc kế, chỉ khi màn hình bật, SandFly không bị tạm dừng và **Lắc** có lệnh hoặc được một tập lệnh đang chạy dùng.

**Độ nhạy khi lắc** đặt độ mạnh cần thiết khi lắc điện thoại: **Thấp** cần lắc mạnh nhất, **Cao** cần lắc nhẹ nhất. Giá trị mặc định là **Vừa**. Đây là một chế độ cài đặt chung cho mọi thao tác lắc, cũng hiển thị trong danh mục **Lắc** của mỗi hồ sơ cử chỉ, và trên màn hình của một ứng dụng trong **Cử chỉ trong ứng dụng** hoặc của một quy tắc trong **Cử chỉ trên mục** có **Lắc**.

Lắc không có trên đồng hồ hoặc TV, và hoạt động khi thao tác chạm bị khóa.

### Cử chỉ vân tay {#gestures-fingerprint}

Trên điện thoại có cảm biến vân tay báo cáo thao tác vuốt, danh mục **Cử chỉ vân tay** có **Vuốt lên trên cảm biến vân tay**, **Vuốt xuống trên cảm biến vân tay**, **Vuốt sang trái trên cảm biến vân tay** và **Vuốt sang phải trên cảm biến vân tay**. Danh mục này bị ẩn trên các điện thoại khác. Hồ sơ cử chỉ không thay đổi cử chỉ vân tay.

### Màn hình Cử chỉ {#gestures-screen}

**Cử chỉ** trong phần cài đặt SandFly có, từ trên xuống:

- **Tìm kiếm**: một trường luôn ở đầu màn hình khi danh sách cuộn. Khi bạn nhập, trường này liệt kê các cử chỉ có từng từ bạn nhập trong tên hoặc trong lệnh mà cử chỉ chạy, thay cho danh sách của màn hình, và SandFly cho biết đã tìm thấy bao nhiêu cử chỉ. Chọn một cử chỉ sẽ mở danh sách lệnh của cử chỉ đó. Xoá nội dung trường để xem lại danh sách của màn hình. Xem [](#getting-started-search).
- **Thực hiện cử chỉ**: mở danh sách lệnh của cử chỉ bạn thực hiện. Xem [](#gestures-perform).
- **Thực hành cử chỉ**: mở một trang nơi SandFly đọc việc mà mỗi cử chỉ bạn thực hiện sẽ làm. Xem [](#gestures-practice).
- **Luyện cử chỉ**: xem [](#gestures-trainer).
- **Đặt lại chế độ cài đặt cử chỉ**: xem [](#gestures-reset).
- **Xuất ra tệp** và **Nhập từ tệp**: xem [](#gestures-files).
- **Bố cục cử chỉ** và **Xử lý thao tác vuốt bằng 2 ngón tay trong SandFly**: xem [](#gestures-layout) và [](#gestures-two-finger-swipes).
- Các chế độ cài đặt thời gian: xem [](#gestures-timing).
- **Nhận dạng thao tác vuốt trước khi nhấc ngón tay**: xem [](#gestures-swipes-before-lift).
- **Dùng cử chỉ điều hướng của Android**: xem [](#gestures-android-navigation).
- **Đảo cử chỉ trong ngôn ngữ viết từ phải sang trái**: xem [](#gestures-mirror-rtl).
- **Cử chỉ trong ứng dụng**, **Cử chỉ trên mục**, **Hồ sơ cử chỉ**, **Thứ tự cử chỉ**, **Tác vụ nhanh** và **Lối tắt ứng dụng**: xem [](#gestures-in-apps), [](#gestures-on-items), [](#gestures-profiles), [](#gestures-order), [](#gestures-quick-tasks) và [](#gestures-app-shortcuts).
- Các danh mục cử chỉ: **1 ngón tay**, **Cử chỉ tiến lùi bằng 1 ngón tay**, **Cử chỉ tạo góc bằng 1 ngón tay**, **Cạnh màn hình**, **Góc màn hình**, **2 ngón tay**, **Cử chỉ tạo góc bằng 2 ngón tay**, **3 ngón tay**, **4 ngón tay**, **Nhấn rồi vuốt** (với **2 ngón tay**, **3 ngón tay**, **4 ngón tay** và **Nhấn bằng 2 ngón tay, vuốt bằng 1 ngón tay** bên trong), **Giữ rồi thực hiện cử chỉ** và một danh mục **Giữ ở … rồi thực hiện cử chỉ** cho mỗi nửa và mỗi góc phần tư của màn hình (mỗi danh mục có **1 ngón tay**, **2 ngón tay**, **3 ngón tay**, **Cạnh màn hình** và **Góc màn hình** bên trong), **Cử chỉ vân tay**, **Nhấn vào mặt sau**, **Lắc**, **Vuốt ba đoạn**, **Vuốt hai nét**, **Vuốt hai nét kết thúc bằng cử chỉ qua lại hoặc theo góc** và một danh mục **Vuốt hai nét bắt đầu bằng** cho mỗi thao tác vuốt tiến lùi và vuốt tạo góc.

Các danh mục được thu gọn mỗi lần màn hình mở. Kích hoạt một danh mục để mở rộng. Mỗi cử chỉ trong danh mục hiển thị lệnh mà cử chỉ đó chạy. Khi quay lại từ danh sách lệnh của một cử chỉ, kể cả danh sách được mở bằng **Thực hiện cử chỉ**, danh mục của cử chỉ được mở rộng và tiêu điểm ở trên cử chỉ đó. Khi quay lại các cử chỉ mà **Tìm kiếm** đã tìm thấy, tiêu điểm ở trên cử chỉ bạn đã chọn.

Trên đồng hồ, màn hình này còn có **Dành cử chỉ cho Vibration Watch**. Xem [](#devices).

#### Chọn cử chỉ bằng cách thực hiện cử chỉ {#gestures-perform}

**Thực hiện cử chỉ** chọn một cử chỉ bằng cách thực hiện cử chỉ đó, thay vì tìm cử chỉ trong danh sách. Mục này nằm ở đầu:

- **Chọn cử chỉ** và **Chọn cử chỉ Tác vụ nhanh** trên màn hình của một lệnh trong **Lệnh**. Khi đó, SandFly hỏi có chỉ định cử chỉ đó hay thay thế lệnh mà cử chỉ đó chạy không. Xem [](#commands-assign).
- **Chọn cử chỉ** trên màn hình của một quy tắc trong **Cử chỉ trên mục**. Khi đó, danh sách danh mục lệnh mở ra, với tên của cử chỉ làm tiêu đề. Xem [](#gestures-on-items).
- Màn hình **Cử chỉ**, màn hình của một hồ sơ cử chỉ, màn hình của một ứng dụng trong **Cử chỉ trong ứng dụng** và **Cử chỉ** > **Tác vụ nhanh**. Khi đó, danh sách lệnh của cử chỉ mở ra.
- **Cử chỉ** trong **Mặc định khi chia sẻ** trên màn hình của một lệnh của tập lệnh được tạo. Khi đó, SandFly hỏi có đặt cử chỉ đó làm cử chỉ mặc định không. Xem [](#scripts-builder-commands).

Sau khi bạn chọn **Thực hiện cử chỉ**, hộp thoại **Thực hiện cử chỉ** mở ra. Thực hiện cử chỉ. Lệnh của cử chỉ không chạy.

Cử chỉ không có trong danh sách cũng không chạy lệnh. SandFly đọc "Không gán được" và tên của cử chỉ, rồi chờ cử chỉ tiếp theo. Nhấn đúp vẫn kích hoạt như bình thường, để bạn có thể kích hoạt **Huỷ**. Hộp thoại đóng sau 10 giây không có cử chỉ, và SandFly đọc "Không có cử chỉ trong 10 giây". Hộp thoại cũng đóng khi chọn **Huỷ**, khi nhấn nút Quay lại, khi một cửa sổ khác hiện ra phía trước hoặc khi màn hình tắt.

Khi hộp thoại đang mở, SandFly nhận dạng mọi cử chỉ trong danh sách, kể cả các cử chỉ không có lệnh, chẳng hạn như cử chỉ cạnh, chụm, vuốt và giữ, nhấn vào mặt sau và lắc. **Nhấn bằng 4 ngón tay vào nửa trên**, **Nhấn bằng 4 ngón tay vào nửa dưới** và **Nhấn đúp bằng 2 ngón tay, phía trên và phía dưới** chỉ được nhận dạng khi có lệnh; nếu không, đó là nhấn bằng bốn ngón tay và nhấn đúp bằng hai ngón tay. Không thực hiện được tại đây các thao tác vuốt bằng hai ngón tay khi chúng cuộn trong ứng dụng; hãy chọn chúng trong danh sách. Cử chỉ vân tay chỉ được nhận dạng khi một trong số đó có lệnh. Trên cạnh là trình đơn cạnh, trình đơn mở ra và không cử chỉ nào được chọn.

**Thực hiện cử chỉ** chỉ dùng được khi SandFly đang bật.

#### Bố cục cử chỉ {#gestures-layout}

**Bố cục cử chỉ** chọn các cử chỉ mà màn hình **Cử chỉ** bắt đầu:

- **Cử chỉ SandFly**: các cử chỉ mặc định của SandFly.
- **Cử chỉ VoiceOver**: các cử chỉ của VoiceOver trên iPhone, chẳng hạn như nhấn bằng hai ngón tay để tạm dừng lời nói, nhấn đúp bằng hai ngón tay cho **Nhập bằng giọng nói, phát hoặc tạm dừng nội dung nghe nhìn**, vuốt bằng ba ngón tay để cuộn và nhấn bằng ba ngón tay cho **Đọc vị trí**. Các cử chỉ mà VoiceOver không có được đặt thành **Chưa gán**, và bạn có thể chỉ định lệnh cho chúng.
- **Cử chỉ BlackBerry**: các cử chỉ tương tự cử chỉ của BlackBerry 10 Screen Reader (BlackBerry 10 OS 10.3). Không phải cử chỉ nào cũng giống. Vuốt sang phải và sang trái di chuyển theo chế độ cài đặt điều hướng, và vuốt lên và xuống chọn chế độ cài đặt điều hướng tiếp theo và trước đó, chẳng hạn như ký tự, từ hoặc dòng. Vuốt xuống rồi sang trái tạm dừng lời nói, vuốt xuống rồi sang phải bắt đầu Tác vụ nhanh, vuốt xuống rồi vuốt lên đọc giờ và ngày, và vuốt lên rồi vuốt xuống đọc trạng thái. Nhấn bằng hai ngón tay đọc tiêu đề màn hình, nhấn đúp bằng hai ngón tay là **Nhập bằng giọng nói, phát hoặc tạm dừng nội dung nghe nhìn**, lệnh này trả lời và kết thúc cuộc gọi, và nhấn đúp và giữ bằng hai ngón tay kết thúc cuộc gọi. Vuốt lên và xuống bằng hai ngón tay cuộn lùi và cuộn về phía trước, và vuốt xuống rồi sang trái bằng hai ngón tay bật hoặc tắt lời nói. Vuốt xuống bằng ba ngón tay đọc từ trên cùng, và vuốt sang phải và sang trái bằng ba ngón tay cuộn sang phải và sang trái. **Vuốt xuống từ góc trên bên trái** và **Vuốt xuống từ góc trên bên phải** mở cài đặt nhanh, và các thao tác vuốt dài mở thông báo. Các cử chỉ mà BlackBerry 10 Screen Reader không có được đặt thành **Chưa gán**, và bạn có thể chỉ định lệnh cho chúng. Xem [](#gestures-quick-tasks). Các cử chỉ này có thể xa lạ nếu bạn chưa từng dùng BlackBerry 10, nên chọn bố cục này sẽ mở hộp thoại **Sử dụng cử chỉ BlackBerry?**. Chọn **Sử dụng** để xác nhận. Bố cục này không có trong hộp thoại **Chọn cử chỉ**.

Lần đầu tiên SandFly khởi động, SandFly mở hộp thoại **Chọn cử chỉ**, nơi bạn chọn **Cử chỉ SandFly** hoặc **Cử chỉ VoiceOver**. Mỗi bố cục giữ các thay đổi riêng, nên khi chuyển lại, các cử chỉ được khôi phục như bạn đã đặt. Chọn một bố cục sẽ bật **Xử lý thao tác vuốt bằng 2 ngón tay trong SandFly** cho **Cử chỉ VoiceOver** và **Cử chỉ BlackBerry**, và tắt chế độ này cho **Cử chỉ SandFly**. Với **Cử chỉ VoiceOver** và **Cử chỉ BlackBerry**, **Màn hình chính** trên màn hình khóa gửi một thao tác vuốt lên, thao tác này mở khóa điện thoại hoặc hiển thị mã PIN, hình mở khóa hoặc mật khẩu. Cử chỉ trong ứng dụng và hồ sơ cử chỉ áp dụng cho mọi bố cục.

#### Tác vụ nhanh {#gestures-quick-tasks}

**Tác vụ nhanh** tương tự chế độ Quick Tasks của BlackBerry 10 Screen Reader. SandFly đọc "Tác vụ nhanh", và trong 3 giây, các cử chỉ của **Cử chỉ** > **Tác vụ nhanh** chạy các lệnh được đặt tại đó. Theo mặc định, các cử chỉ này chạy các lệnh sau:

| Cử chỉ | Lệnh |
| --- | --- |
| Vuốt lên, vuốt xuống | Tăng âm lượng, giảm âm lượng |
| Vuốt sang phải, vuốt sang trái | Tăng tốc độ lời nói, giảm tốc độ lời nói |
| Vuốt lên bằng 2 ngón tay | Nhắc lại cụm từ được nói gần đây nhất |
| Vuốt xuống bằng 2 ngón tay | Đánh vần cụm từ được nói gần đây nhất |
| Nhấn bằng 2 ngón tay | Ẩn hoặc hiện màn hình |

Mỗi cử chỉ này cho thêm 3 giây. Bất kỳ cử chỉ nào khác sẽ kết thúc Tác vụ nhanh và chạy lệnh của cử chỉ đó. Khi hết thời gian, SandFly phát âm thanh **Tác vụ nhanh đã kết thúc** và điện thoại rung. Trong bố cục BlackBerry, Tác vụ nhanh là vuốt xuống rồi sang phải. Trong các bố cục khác, hãy chỉ định cử chỉ cho lệnh này trên màn hình **Cử chỉ**. Lệnh này nằm trong **SandFly** trên màn hình **Lệnh**.

**Cử chỉ** > **Tác vụ nhanh** liệt kê các cử chỉ trong các danh mục của màn hình **Cử chỉ**, trừ nhấn vào mặt sau, lắc và cử chỉ vân tay. Các thao tác vuốt bằng hai ngón tay và các cử chỉ **Cử chỉ tạo góc bằng 2 ngón tay** cũng được liệt kê khi **Xử lý thao tác vuốt bằng 2 ngón tay trong SandFly** tắt. Kích hoạt một cử chỉ để chọn lệnh của cử chỉ đó trong Tác vụ nhanh, hoặc dùng **Thực hiện cử chỉ** ở đầu màn hình. Xem [](#gestures-perform). **Không có trong Tác vụ nhanh**, ở đầu danh sách, đưa cử chỉ ra khỏi Tác vụ nhanh. **Chưa gán** làm cử chỉ không làm gì khi Tác vụ nhanh đang bật. **Đặt lại Tác vụ nhanh** khôi phục các cử chỉ mặc định. Để chọn các cử chỉ Tác vụ nhanh của một lệnh, dùng nhóm **Tác vụ nhanh** của lệnh đó trên màn hình **Lệnh**. Xem [](#commands-assign). Khi Tác vụ nhanh có thao tác vuốt bằng hai ngón tay hoặc cử chỉ tạo góc bằng 2 ngón tay đang bật, SandFly nhận các thao tác vuốt bằng hai ngón tay, kể cả khi **Xử lý thao tác vuốt bằng 2 ngón tay trong SandFly** tắt. Thao tác vuốt bằng hai ngón tay không thuộc Tác vụ nhanh sẽ kết thúc Tác vụ nhanh, giống như các cử chỉ khác. Xem [](#gestures-two-finger-swipes).

#### Xử lý thao tác vuốt bằng 2 ngón tay trong SandFly {#gestures-two-finger-swipes}

Khi **Xử lý thao tác vuốt bằng 2 ngón tay trong SandFly** tắt, thao tác vuốt bằng hai ngón tay được chuyển đến ứng dụng, ứng dụng cuộn theo các thao tác này, và bốn thao tác vuốt bằng hai ngón tay trên màn hình **Cử chỉ** hiển thị "không tùy chỉnh được", trừ khi Tác vụ nhanh có thao tác vuốt bằng hai ngón tay đang bật. Xem [](#gestures-quick-tasks). Khi chế độ cài đặt này bật, thao tác vuốt bằng hai ngón tay chạy các lệnh được chỉ định, và các cử chỉ **Cử chỉ tạo góc bằng 2 ngón tay** dùng được. Trên các trang của màn hình chính, **Di chuyển sang trái** và **Di chuyển sang phải** gửi một thao tác hất bằng một ngón tay đến ứng dụng màn hình chính, giúp chuyển trang nhanh hơn. Chế độ cài đặt này cần Android 11 trở lên.

Mỗi hồ sơ cử chỉ, mỗi ứng dụng trong **Cử chỉ trong ứng dụng** và mỗi quy tắc của **Cử chỉ trên mục** cũng có **Xử lý thao tác vuốt bằng 2 ngón tay trong SandFly**, ban đầu giống như trên màn hình **Cử chỉ**. SandFly quyết định khi mỗi thao tác chạm bắt đầu: trong số hồ sơ cử chỉ đang dùng, quy tắc có điều kiện mà mục được đặt tiêu điểm đáp ứng và ứng dụng đang hiển thị, mục đầu tiên theo thứ tự của **Thứ tự cử chỉ** có nút chuyển được đặt khác với màn hình **Cử chỉ** sẽ quyết định. Xem [](#gestures-order). Màn hình của hồ sơ, ứng dụng hoặc quy tắc liệt kê các thao tác vuốt bằng hai ngón tay và các cử chỉ **Cử chỉ tạo góc bằng 2 ngón tay** khi nút chuyển của nó bật. Các nút chuyển này cần SandFly nhận dạng cử chỉ. Xem [](#gestures-recognition). Với tính năng nhận dạng cử chỉ của Android, nút chuyển trên màn hình **Cử chỉ** áp dụng ở mọi nơi.

Trên màn hình khóa và màn hình chính, các lệnh cuộn gửi thao tác vuốt, bất kể cử chỉ nào chạy các lệnh này. Cử chỉ cho **Di chuyển lên** gửi một thao tác vuốt lên, thao tác này mở khóa điện thoại, hiển thị mã PIN, hình mở khóa hoặc mật khẩu, hoặc mở danh sách ứng dụng. Trên màn hình chính, cử chỉ cho **Di chuyển xuống** gửi một thao tác vuốt xuống, thao tác này mở bảng thông báo ở nơi ứng dụng màn hình chính hỗ trợ việc đó, còn **Di chuyển sang trái** và **Di chuyển sang phải** gửi một thao tác vuốt ngang màn hình ở nơi không còn trang nào để cuộn đến, chẳng hạn như trang bên trái trang đầu tiên trong One UI Home. **Di chuyển về phía trước** và **Cuộn lùi** trên một thao tác vuốt thẳng thực hiện giống lệnh cuộn theo hướng của thao tác vuốt đó, chẳng hạn như **Di chuyển lên** cho thao tác vuốt lên bằng ba ngón tay của bố cục cử chỉ VoiceOver. Các danh sách trong ứng dụng màn hình chính, chẳng hạn như danh sách ứng dụng, danh sách tiện ích và phần cài đặt, cuộn như trong các ứng dụng khác, và danh sách trên màn hình khóa, chẳng hạn như thông báo, cũng vậy cho đến khi đến cuối danh sách.

#### Cài đặt thời gian {#gestures-timing}

- **Thời gian giữa các lần nhấn bằng một ngón tay**: thời gian SandFly chờ thêm một lần nhấn trước khi xác định cử chỉ nhấn bằng một ngón tay đã kết thúc, từ 0,1 đến 2 giây. Giá trị mặc định là 0,25 giây. Thời gian ngắn hơn giúp nhấn đúp bằng một ngón tay phản hồi nhanh hơn, nhưng khi đó, nhấn đúp chậm có thể được tính là hai lần nhấn. Với thời gian dài hơn, hai lần nhấn vào một mục trong khoảng thời gian đó sẽ kích hoạt mục, và các lần nhấn góc cùng thao tác nhấn một lần bằng nhiều ngón tay sẽ chờ lâu hơn. Với thời gian dài hơn 0,3 giây, một lần nhấn đặt tiêu điểm vào mục dưới ngón tay 0,25 giây sau khi ngón tay nhấc lên, và lần nhấn thứ hai trong khoảng thời gian đó vẫn kích hoạt mục. Các lần nhấn bằng hai ngón tay trở lên luôn cho phép ít nhất 0,25 giây giữa các lần nhấn.
- **Thời gian nhấn một ngón tay dài nhất**: thời gian tối đa ngón tay có thể giữ trên màn hình ở mỗi lần nhấn của cử chỉ nhấn đúp, nhấn 3 lần hoặc nhấn đúp và giữ bằng một ngón tay: **Mặc định của hệ thống**, 0,15, 0,2 hoặc 0,25 giây. Giá trị mặc định, **Mặc định của hệ thống**, là thời gian chờ nhấn của Android, 0,1 giây trên hầu hết điện thoại. Lần nhấn giữ lâu hơn không phải là thao tác nhấn, nên nhấn đúp có lần nhấn đó sẽ không làm gì. Chọn thời gian dài hơn nếu công cụ luyện cử chỉ cho biết ngón tay giữ quá lâu khi nhấn. Với thời gian dài hơn, ngón tay giữ yên chỉ bắt đầu khám phá bằng cách chạm sau thời gian đó, trừ trên bàn phím.
- **Thời gian giữ sau khi vuốt**: thời gian ngón tay đặt yên sau thao tác vuốt cho cử chỉ vuốt và giữ, từ 0,1 đến 0,5 giây. Giá trị mặc định là 0,25 giây. Xem [](#gestures-swipe-and-hold).
- **Chạy vuốt và giữ sau khi nhấc ngón tay**: cử chỉ vuốt và giữ chạy khi ngón tay nhấc lên thay vì khi hết thời gian giữ. Tắt theo mặc định. Xem [](#gestures-swipe-and-hold).
- **Khám phá sau các cử chỉ chạy trước khi nhấc ngón tay**: di chuyển ngón tay sau khi một cử chỉ chạy trước khi nhấc ngón tay sẽ khám phá màn hình. Bật theo mặc định. Xem [](#gestures-swipe-and-hold).
- **Thời gian nhấn và giữ**: thời gian lần nhấn cuối cùng của cử chỉ nhấn và giữ phải giữ trước khi cử chỉ chạy, chẳng hạn như nhấn đúp và giữ bằng một ngón tay để chạm và giữ mục được đặt tiêu điểm, **Nhấn đúp và giữ bằng 2 ngón tay** hoặc nhấn đúp và giữ ở góc, từ 0,2 đến 2 giây. Giá trị mặc định, **Mặc định của hệ thống**, là độ trễ chạm và giữ của Android. Thao tác giữ bằng 2, 3 hoặc 4 ngón tay kéo dài ít nhất 0,25, 0,35 hoặc 0,45 giây. Việc giữ 2 ngón tay trong 5 giây để tắt SandFly không thay đổi.
- **Nhấn đúp và giữ**: việc mà thao tác nhấn đúp và giữ bằng một ngón tay thực hiện. **Nhấn và giữ rồi kéo**, giá trị mặc định, giữ một thao tác chạm trên mục được đặt tiêu điểm trong suốt thời gian ngón tay đặt trên màn hình, nên di chuyển ngón tay sẽ kéo mục đó. **Lệnh đã gán** chạy lệnh của cử chỉ, **Chạm và giữ**, lệnh này nhấn và giữ mục mà không kéo. Khi điều khiển từ xa chuyển dữ liệu nhập đến điện thoại kia ở chế độ lệnh hoặc chế độ màn hình, nhấn đúp và giữ luôn chạy lệnh.
- **Thời gian bắt đầu cử chỉ**: thời gian tối đa một thao tác vuốt bằng một ngón tay có thể dùng để di chuyển centimet đầu tiên, hoặc 8,5 mm trên đồng hồ, trước khi thao tác chạm trở thành khám phá bằng cách chạm, từ 0,15 đến 2 giây. Giá trị mặc định là 0,15 giây. Chọn thời gian dài hơn nếu thao tác vuốt chậm bắt đầu khám phá bằng cách chạm.
- **Thời gian giữa hai nét vuốt**: thời gian tối đa sau một lần vuốt mà lần vuốt thứ hai của thao tác vuốt hai nét có thể bắt đầu: **Tắt**, 0,25, 0,5, 1, 1,5 hoặc 2 giây. Giá trị mặc định là **Tắt**, giá trị này tắt thao tác vuốt hai nét và ẩn các danh mục của chúng. Xem [](#gestures-two-stroke).

Các chế độ cài đặt này cần SandFly nhận dạng cử chỉ. Xem [](#gestures-recognition). **Thời gian giữ sau khi vuốt**, **Chạy vuốt và giữ sau khi nhấc ngón tay**, **Khám phá sau các cử chỉ chạy trước khi nhấc ngón tay**, **Thời gian nhấn và giữ**, **Nhấn đúp và giữ** và **Thời gian giữa hai nét vuốt** không có trên đồng hồ.

#### Nhận dạng thao tác vuốt trước khi nhấc ngón tay {#gestures-swipes-before-lift}

Khi **Nhận dạng thao tác vuốt trước khi nhấc ngón tay** bật, thao tác vuốt bằng một ngón tay chạy lệnh ngay khi ngón tay đã di chuyển 1 cm, trước khi bạn nhấc ngón tay. Cử chỉ tiến lùi và cử chỉ tạo góc bắt đầu giống một thao tác vuốt đơn, nên chế độ cài đặt này tắt và ẩn các danh mục **Cử chỉ tiến lùi bằng 1 ngón tay**, **Cử chỉ tạo góc bằng 1 ngón tay**, **Vuốt ba đoạn** và **Cử chỉ tạo góc bằng 2 ngón tay**, cùng các danh mục vuốt hai nét có vuốt tiến lùi và vuốt tạo góc. Thao tác vuốt vẫn chờ nhấc ngón tay khi thao tác vuốt và giữ theo hướng đó có lệnh, hoặc khi vẫn có thể là cử chỉ cạnh. Tắt theo mặc định.

Khi chế độ cài đặt này tắt, thao tác vuốt cũng chạy trước khi nhấc ngón tay khi không có cử chỉ nào bắt đầu theo hướng đó có lệnh: không có cử chỉ tiến lùi hoặc cử chỉ tạo góc, không có thao tác vuốt và giữ của các cử chỉ đó, và không có thao tác vuốt ba đoạn. Với **Cử chỉ SandFly**, các cử chỉ tiến lùi có lệnh. Với **Cử chỉ VoiceOver**, không cử chỉ nào trong số này có lệnh.

Mỗi hồ sơ cử chỉ có thể tự bật hoặc tắt chế độ cài đặt này. Xem [](#gestures-profiles). Không có trên đồng hồ.

#### Dùng cử chỉ điều hướng của Android {#gestures-android-navigation}

Khi **Dùng cử chỉ điều hướng của Android** bật, các thao tác chạm bắt đầu trong vùng điều hướng bằng cử chỉ của Android ở cạnh dưới, cạnh trái và cạnh phải màn hình được chuyển đến Android mà không có khám phá bằng cách chạm. Khi đó, cử chỉ điều hướng của Android hoạt động trong mọi ứng dụng, kể cả SandFly: vuốt lên từ cạnh dưới để chuyển đến **Màn hình chính**, vuốt lên từ cạnh dưới và giữ để mở **Ứng dụng gần đây**, và vuốt vào từ cạnh trái hoặc cạnh phải để **Quay lại**. Thao tác nhấn trong các vùng này có thể kích hoạt mục dưới ngón tay mà không đặt tiêu điểm trước. Android đặt kích thước của các vùng này.

Chế độ cài đặt này tắt và ẩn các danh mục **Cạnh màn hình** và **Góc màn hình**, cùng các nhóm cạnh và góc của công cụ luyện cử chỉ. Chế độ cài đặt này áp dụng bất kể Android dùng chế độ điều hướng nào. Với chế độ điều hướng bằng ba nút, thao tác nhấn trên thanh điều hướng được chuyển đến Android mà không có khám phá bằng cách chạm. Tắt theo mặc định. Cần Android 11 trở lên. Không có trên đồng hồ hoặc TV.

#### Đảo cử chỉ trong ngôn ngữ viết từ phải sang trái {#gestures-mirror-rtl}

Với ngôn ngữ viết từ phải sang trái, chẳng hạn như tiếng Do Thái hoặc tiếng Ả Rập, SandFly đảo chiều cử chỉ như khi màn hình được đảo chiều: vuốt sang trái chạy lệnh của **Vuốt sang phải** trên màn hình **Cử chỉ**, vuốt sang phải chạy lệnh của **Vuốt sang trái**, và điều tương tự áp dụng cho vuốt sang trái rồi sang phải, vuốt sang phải rồi sang trái, và thao tác vuốt và giữ của từng cử chỉ. Khi đó, vuốt sang trái tăng giá trị và cuộn về phía trước. Xem [](#reading-controls). Tắt **Cử chỉ** > **Đảo cử chỉ trong ngôn ngữ viết từ phải sang trái** để mỗi cử chỉ chạy lệnh của chính nó, như với ngôn ngữ viết từ trái sang phải. Bật theo mặc định và không thay đổi gì với ngôn ngữ viết từ trái sang phải. Không có trên TV.

### Thay đổi việc cử chỉ thực hiện {#gestures-change}

1. Chuyển đến **Cử chỉ**.
2. Kích hoạt danh mục của cử chỉ, chẳng hạn như **3 ngón tay**, để mở rộng.
3. Kích hoạt cử chỉ. Một danh sách lệnh mở ra.
4. Chọn một lệnh. **Chưa gán** làm cử chỉ không làm gì.

Trường **Tìm kiếm** ở đầu danh sách tìm lệnh theo tên hoặc danh mục; chọn một lệnh sẽ chỉ định lệnh đó. Danh sách bắt đầu bằng **Thử cử chỉ** và **Chưa gán**, theo sau là các danh mục lệnh. **Thử cử chỉ** mở công cụ luyện cử chỉ ở bài tập của cử chỉ đó. Quay lại sẽ trở về danh sách. Mục này chỉ hiển thị cho các cử chỉ mà công cụ luyện cử chỉ có bài tập với các chế độ cài đặt đang dùng. Xem [](#gestures-trainer). Danh sách lệnh của hồ sơ cử chỉ, của ứng dụng trong **Cử chỉ trong ứng dụng**, của **Tác vụ nhanh** và của quy tắc trong **Cử chỉ trên mục** cũng bắt đầu bằng **Thử cử chỉ**. Mỗi danh mục được thu gọn khi danh sách mở, trừ danh mục chứa lệnh mà cử chỉ hiện đang chạy, danh mục này được mở rộng với tiêu điểm ở trên lệnh đó. Để tìm cử chỉ theo lệnh mà cử chỉ chạy, dùng **Tìm kiếm** ở đầu màn hình **Cử chỉ**.

Bạn cũng có thể chỉ định cử chỉ cho một lệnh từ màn hình **Lệnh**. Xem [](#commands).

### Đặt lại cử chỉ {#gestures-reset}

**Cử chỉ** > **Đặt lại chế độ cài đặt cử chỉ** đặt mọi cử chỉ của bố cục cử chỉ đang dùng về lệnh mặc định, sau hộp thoại **Đặt lại cử chỉ?**. Chọn **Đặt lại** để xác nhận. Cử chỉ trong ứng dụng, hồ sơ cử chỉ và các chế độ cài đặt khác trên màn hình không thay đổi.

### Xuất và nhập cử chỉ {#gestures-files}

**Cử chỉ** > **Xuất ra tệp** lưu mọi cử chỉ của bố cục cử chỉ đang dùng vào một tệp mục, dưới dạng hồ sơ cử chỉ được đặt tên theo bố cục, chẳng hạn như **Cử chỉ SandFly**. Mọi cử chỉ trong tệp đều có lệnh, nên có thể chia sẻ tệp, hoặc nhập tệp dưới dạng hồ sơ trên **Cử chỉ** > **Hồ sơ cử chỉ**.

**Cử chỉ** > **Nhập từ tệp** mở hộp thoại **Thay thế cử chỉ?**. Chọn **Nhập từ tệp**, sau đó chọn tệp. Các cử chỉ của hồ sơ cử chỉ đầu tiên trong tệp thay thế các cử chỉ của bố cục cử chỉ đang dùng. Các cử chỉ mà tệp bỏ qua, hoặc đặt thành **Mặc định**, không thay đổi. Các hồ sơ cử chỉ khác trong tệp không được nhập. Các mục khác, chẳng hạn như macro, được nhập. Xem [](#profiles-item-files).

### Cử chỉ trong ứng dụng {#gestures-in-apps}

Một cử chỉ hoặc phím tắt có thể chạy lệnh khác trong một ứng dụng, khi ứng dụng đó ở phía trước. Trong ngăn thông báo, cài đặt nhanh và màn hình khóa, các cử chỉ của ứng dụng System UI được áp dụng. Cửa sổ phóng to và các cửa sổ System UI khác nằm trên một ứng dụng mà không nhận dữ liệu nhập vẫn giữ ứng dụng đó ở phía trước.

Để thêm cử chỉ cho một ứng dụng:

1. Chuyển đến **Cử chỉ** > **Cử chỉ trong ứng dụng**.
2. Chọn **Thêm ứng dụng**, và chọn ứng dụng.
3. Thay đổi các cử chỉ bạn muốn, như trên màn hình **Cử chỉ**. Các cử chỉ nằm trong các danh mục của màn hình **Cử chỉ**, được thu gọn mỗi lần màn hình mở. **Thực hiện cử chỉ**, ở đầu màn hình của ứng dụng, mở danh sách lệnh của cử chỉ bạn thực hiện. Xem [](#gestures-perform).

Ban đầu, mỗi cử chỉ trên màn hình của ứng dụng là **Mặc định**, và chạy lệnh của cử chỉ trên màn hình **Cử chỉ**. Cử chỉ được đặt thành một lệnh sẽ chạy lệnh đó trong ứng dụng; **Chưa gán** làm cử chỉ không làm gì trong ứng dụng. Danh sách lệnh có **Mặc định** ở đầu, mục này đưa cử chỉ ra khỏi ứng dụng. Màn hình của ứng dụng cũng có **Chạy vuốt và giữ sau khi nhấc ngón tay** và **Khám phá sau các cử chỉ chạy trước khi nhấc ngón tay** cho các cử chỉ của ứng dụng, xem [](#gestures-swipe-and-hold), và **Xử lý thao tác vuốt bằng 2 ngón tay trong SandFly** cho ứng dụng, xem [](#gestures-two-finger-swipes). Trong **Phím tắt**, **Thêm phím tắt** ghi lại phím cho ứng dụng theo cách tương tự. Xem [](#keyboards). **Xóa ứng dụng** xóa mọi cử chỉ và phím tắt của ứng dụng, sau khi bạn xác nhận nếu có nhiều hơn một.

Lệnh **Cử chỉ cho ứng dụng này** mở màn hình của ứng dụng đang ở phía trước, để bạn có thể thêm cử chỉ trong khi dùng ứng dụng.

Danh mục **Macro** trên màn hình của một ứng dụng liệt kê các macro chỉ chạy trong ứng dụng đó. Xem [](#macros). **Thêm macro** yêu cầu nhập tên, tạo một macro chỉ chạy trong ứng dụng, thêm ứng dụng vào **Cử chỉ trong ứng dụng** và mở màn hình của macro. Mỗi macro mở màn hình của nó và hiển thị các cử chỉ và phím tắt chạy macro khi ứng dụng ở phía trước: các cử chỉ và phím tắt trên màn hình của ứng dụng, và các cử chỉ và phím tắt được đặt ở nơi khác mà ứng dụng không thay đổi. Đặt cử chỉ của macro trong **Cử chỉ và phím tắt** trên màn hình của macro. Xem [](#commands-assign). **Xóa ứng dụng** không xoá các macro của ứng dụng.

**Xuất ra tệp** và **Nhập từ tệp** lưu cử chỉ của các ứng dụng vào tệp và đọc lại từ tệp. Xem [](#api-item-files). **Thư mục SandFly** liệt kê cử chỉ và phím tắt của ứng dụng mà người dùng SandFly đã tải lên. Trên màn hình của một ứng dụng, mục này liệt kê cử chỉ và phím tắt của ứng dụng đó. **Tải lên thư mục SandFly** trên màn hình của một ứng dụng tải lên cử chỉ và phím tắt của ứng dụng, cùng với các macro mà chúng chạy. Xem [](#profiles-item-directory). Theo mặc định, hồ sơ cử chỉ, tập lệnh và cử chỉ trên mục được ưu tiên hơn cử chỉ trong ứng dụng. Xem [](#gestures-order).

### Cử chỉ trên mục {#gestures-on-items}

Một cử chỉ có thể chạy lệnh khác khi mục được đặt tiêu điểm đáp ứng một điều kiện, chẳng hạn như một nút có ID tài nguyên, các mục của một danh sách trong một ứng dụng hoặc các mục của ngăn thông báo. Mỗi quy tắc của **Cử chỉ** > **Cử chỉ trên mục** có một điều kiện, **Áp dụng khi**, và các cử chỉ chạy lệnh khác khi điều kiện được đáp ứng. Cử chỉ không có trong quy tắc nào cho mục được đặt tiêu điểm chạy lệnh của cử chỉ đó trong ứng dụng hoặc trên màn hình **Cử chỉ**. Theo mặc định, hồ sơ cử chỉ và tập lệnh được ưu tiên hơn quy tắc. Xem [](#gestures-order).

Để thêm quy tắc cho một mục:

1. Di chuyển tiêu điểm đến mục.
2. Chạy lệnh **Cử chỉ cho mục này**, hoặc mở Trình đơn SandFly và chọn **Cử chỉ cho mục này**. Mục này tắt trong Trình đơn SandFly theo mặc định. Xem [](#commands-edit-menu).
3. Màn hình của quy tắc mở ra, được đặt tên theo nội dung mô tả, văn bản hoặc ID tài nguyên của mục. Nếu một quy tắc có cùng điều kiện, màn hình của quy tắc đó mở ra thay cho quy tắc mới.
4. Trong **Cử chỉ**, chọn **Thêm cử chỉ**, rồi chọn một danh mục của màn hình **Cử chỉ** và một cử chỉ trong danh mục đó, hoặc chọn **Thực hiện cử chỉ** và thực hiện cử chỉ. Xem [](#gestures-perform).
5. Chọn một danh mục lệnh, rồi chọn một lệnh. **Chưa gán** làm cử chỉ không làm gì trên mục. **Thử cử chỉ**, ở đầu danh sách, mở công cụ luyện cử chỉ ở bài tập của cử chỉ đó. Quay lại sẽ trở về danh sách.

Điều kiện của quy tắc mới có các phép kiểm tra sau:

- **Ứng dụng ở phía trước**, với ứng dụng của mục, khi mục nằm trong cửa sổ ứng dụng. Các mục của ngăn thông báo, thanh trạng thái và thanh điều hướng nằm trong cửa sổ System UI và không có phép kiểm tra này.
- **Mục có tiêu điểm**, với ID tài nguyên của mục dưới dạng biểu thức chính quy chỉ khớp với ID đó. Mục không có ID tài nguyên dùng nội dung mô tả, hoặc nếu không có thì văn bản, thay cho ID.
- **Tiêu điểm nằm trong một mục**, với ID tài nguyên của danh sách chứa mục, khi mục nằm trong một danh sách có ID tài nguyên.

Để thêm quy tắc không có mục, chuyển đến **Cử chỉ** > **Cử chỉ trên mục**, chọn **Thêm quy tắc**, và nhập tên hoặc giữ tên được đề xuất. Sau đó chọn **Áp dụng khi** và thêm các phép kiểm tra.

Màn hình của một quy tắc có:

- **Áp dụng khi**: điều kiện. Các phép kiểm tra có thể là **Mục có tiêu điểm**, **Tiêu điểm nằm trong một mục**, **Ứng dụng ở phía trước**, **Bàn phím đang hiện** và **Màn hình đã khoá**, và được thêm và thay đổi như trong macro. Xem [](#macros-conditions). Quy tắc không có phép kiểm tra nào không áp dụng ở đâu cả.
- **Đổi tên**, **Di chuyển lên**, **Di chuyển xuống** và **Xoá quy tắc**.
- **Chạy vuốt và giữ sau khi nhấc ngón tay** và **Khám phá sau các cử chỉ chạy trước khi nhấc ngón tay** cho các cử chỉ của quy tắc. Xem [](#gestures-swipe-and-hold).
- **Xử lý thao tác vuốt bằng 2 ngón tay trong SandFly** khi điều kiện được đáp ứng. Xem [](#gestures-two-finger-swipes).
- **Cử chỉ**: **Thêm cử chỉ**, và từng cử chỉ của quy tắc cùng lệnh của cử chỉ đó. Kích hoạt một cử chỉ để có **Chọn lệnh** và **Xoá**.

Có thể có tối đa 100 quy tắc. Khi có nhiều quy tắc cho mục được đặt tiêu điểm có cùng một cử chỉ, quy tắc ở vị trí cao hơn trong danh sách quyết định. Để tìm ID tài nguyên của một mục và của các mục xung quanh, dùng **Kiểm tra mục đang có tiêu điểm**. Xem [](#macros-inspect). Để giới hạn quy tắc cho một nút của thanh điều hướng chỉ trong thanh điều hướng, thêm **Tiêu điểm nằm trong một mục** với ID tài nguyên của thanh, trong **Khớp trong** > **ID tài nguyên**.

### Hồ sơ cử chỉ {#gestures-profiles}

Hồ sơ cử chỉ là một bộ cử chỉ chạy các lệnh khác khi hồ sơ đang được dùng. **Mặc định** là không có hồ sơ.

SandFly có sẵn ba hồ sơ cử chỉ, **Di chuyển theo văn bản**, **Điều hướng đối tượng** và **Chế độ điều khiển chức năng đọc**, trừ trên đồng hồ và TV. Bạn có thể thay đổi hoặc xoá các hồ sơ này; SandFly không thêm lại hồ sơ đã xoá. Cả ba hồ sơ đều tắt **Nhận dạng thao tác vuốt trước khi nhấc ngón tay**.

| Cử chỉ | Di chuyển theo văn bản | Điều hướng đối tượng | Chế độ điều khiển chức năng đọc |
| --- | --- | --- | --- |
| Vuốt sang phải hoặc sang trái | Ký tự tiếp theo hoặc ký tự trước | Chuyển tới đối tượng con đầu tiên, hoặc tới đối tượng chứa | Chuyển chế độ điều khiển chức năng đọc xuống dưới hoặc về phía trước, hoặc lên trên hoặc về phía sau |
| Vuốt xuống hoặc lên | Dòng tiếp theo hoặc dòng trước | Chuyển tới đối tượng tiếp theo hoặc đối tượng trước | Chế độ điều khiển chức năng đọc tiếp theo hoặc trước |
| Vuốt sang phải rồi sang trái, hoặc sang trái rồi sang phải | Từ tiếp theo hoặc từ trước | Mặc định | Mặc định |
| Vuốt sang phải rồi xuống, hoặc sang trái rồi lên | Đoạn tiếp theo hoặc đoạn trước | Mặc định | Mặc định |
| Vuốt lên rồi xuống, hoặc xuống rồi lên | Đầu hoặc cuối văn bản | Mặc định | Mặc định |
| Vuốt lên rồi sang phải | Bắt đầu hoặc kết thúc chế độ lựa chọn | Mặc định | Mặc định |
| Vuốt sang phải rồi lên | Sao chép | Mặc định | Mặc định |
| Vuốt sang trái rồi xuống | Dùng hồ sơ cử chỉ Mặc định | Dùng hồ sơ cử chỉ Mặc định | Dùng hồ sơ cử chỉ Mặc định |

Với **Chế độ điều khiển chức năng đọc**, vuốt xuống hoặc lên để chọn một chế độ điều khiển chức năng đọc, chẳng hạn như **Ký tự** hoặc **Tốc độ lời nói**, rồi vuốt sang phải hoặc sang trái để di chuyển theo chế độ đó hoặc thay đổi giá trị. Vuốt sang phải tăng giá trị và vuốt sang trái giảm giá trị. Xem [](#reading-controls). Để di chuyển theo mục trong hồ sơ này, thêm **Cách di chuyển mặc định** vào chế độ điều khiển chức năng đọc. Xem [](#reading-kinds).

Trong một hồ sơ cử chỉ, các lệnh di chuyển theo ký tự, từ, dòng, câu hoặc đoạn vẫn ở trong mục được đặt tiêu điểm: khi đã qua đầu hoặc cuối văn bản của mục, mỗi lần vuốt phát âm thanh **Thao tác hoàn tất hoặc đã đến cuối**. Để di chuyển đến mục khác, dùng hồ sơ cử chỉ khác hoặc chạm vào màn hình. Văn bản mà SandFly không di chuyển qua được sẽ chuyển sang mục tiếp theo hoặc mục trước, như với chế độ điều khiển chức năng đọc.

Để thêm hồ sơ cử chỉ:

1. Chuyển đến **Cử chỉ** > **Hồ sơ cử chỉ**.
2. Chọn **Thêm hồ sơ cử chỉ**, và nhập tên hoặc giữ tên được đề xuất.
3. Mở hồ sơ, và thay đổi các cử chỉ bạn muốn, như trên màn hình **Cử chỉ**. **Thực hiện cử chỉ**, ở đầu màn hình của hồ sơ, mở danh sách lệnh của cử chỉ bạn thực hiện. Xem [](#gestures-perform).

Ban đầu, mỗi cử chỉ trong hồ sơ là **Mặc định**, và chạy lệnh mà cử chỉ chạy khi không có hồ sơ: lệnh của cử chỉ trên màn hình **Cử chỉ**, trong **Cử chỉ trong ứng dụng**, trong **Cử chỉ trên mục** hoặc trong một tập lệnh. Cử chỉ được đặt thành một lệnh sẽ chạy lệnh đó, theo mặc định trước tập lệnh, cử chỉ trên mục và cử chỉ trong ứng dụng. Xem [](#gestures-order). Danh sách lệnh có **Mặc định** ở đầu.

Màn hình **Hồ sơ cử chỉ** cũng có **Nhập từ tệp**, **Xuất ra tệp**, mục này lưu mọi hồ sơ, và **Thư mục SandFly**, với các hồ sơ cử chỉ mà người dùng SandFly đã tải lên. Xem [](#profiles-item-files). Màn hình của một hồ sơ cũng có **Đổi tên**, **Di chuyển lên**, **Di chuyển xuống**, **Xuất ra tệp**, **Tải lên thư mục SandFly** và **Xoá hồ sơ cử chỉ**, cùng các nút chuyển **Nhận dạng thao tác vuốt trước khi nhấc ngón tay**, **Chạy vuốt và giữ sau khi nhấc ngón tay**, **Khám phá sau các cử chỉ chạy trước khi nhấc ngón tay** và **Xử lý thao tác vuốt bằng 2 ngón tay trong SandFly** riêng, các nút này theo màn hình **Cử chỉ** cho đến khi bạn thay đổi.

Để thay đổi hồ sơ đang dùng:

- **Cử chỉ** > **Hồ sơ cử chỉ** > **Hồ sơ cử chỉ đang dùng**.
- Mục **Hồ sơ cử chỉ** trong Trình đơn SandFly và chế độ điều khiển chức năng đọc **Hồ sơ cử chỉ**, hiển thị khi đã có hồ sơ. Chế độ điều khiển chức năng đọc này tắt theo mặc định.
- Các lệnh **Chọn hồ sơ cử chỉ**, **Hồ sơ cử chỉ tiếp theo** và **Hồ sơ cử chỉ trước**, cùng **Dùng hồ sơ cử chỉ** cho từng hồ sơ và **Mặc định**. Bạn có thể chỉ định các lệnh này cho cử chỉ, kể cả cử chỉ trong hồ sơ, và cho phím tắt.

SandFly đọc tên hồ sơ khi hồ sơ thay đổi. Tiếp theo và trước đi qua **Mặc định** rồi đến các hồ sơ theo thứ tự trên màn hình **Hồ sơ cử chỉ**. Hồ sơ không thay đổi cử chỉ vân tay hoặc phím tắt. Hồ sơ cài đặt, thay đổi các chế độ cài đặt khác, được mô tả trong [](#profiles).

### Thứ tự cử chỉ {#gestures-order}

Khi nhiều nguồn trong số hồ sơ cử chỉ đang dùng, một tập lệnh đang chạy, **Cử chỉ trên mục** và **Cử chỉ trong ứng dụng** cung cấp lệnh cho một cử chỉ, nguồn đứng đầu trong **Cử chỉ** > **Thứ tự cử chỉ** chạy lệnh đó. Màn hình **Cử chỉ** đứng sau tất cả các nguồn này. Thứ tự mặc định là **Hồ sơ cử chỉ**, **Tập lệnh**, **Cử chỉ trên mục**, **Cử chỉ trong ứng dụng**.

Mỗi mục có **Di chuyển lên**, **Di chuyển xuống**, **Di chuyển lên đầu**, **Di chuyển xuống cuối** và **Di chuyển lên trước…**, và có thể kéo được. Cử chỉ được chỉ định cho **Bật hoặc tắt tất cả tập lệnh** không được giao cho tập lệnh.

### Liệt kê cử chỉ {#gestures-list}

Lệnh **Liệt kê cử chỉ** mở danh sách các cử chỉ có lệnh, theo các danh mục của màn hình **Cử chỉ**, mỗi cử chỉ kèm lệnh của nó, chẳng hạn như "Vuốt lên rồi sang phải: Đọc từ trên cùng". Khi một hồ sơ cử chỉ đang được dùng, các cử chỉ của hồ sơ thay thế các cử chỉ của màn hình **Cử chỉ**, và tiêu đề danh sách nêu tên hồ sơ. Lệnh **Liệt kê cử chỉ trong ứng dụng này** chỉ liệt kê các cử chỉ của ứng dụng đang ở phía trước trong **Cử chỉ trong ứng dụng**, kể cả các cử chỉ được đặt thành **Chưa gán**. Khi ứng dụng không có cử chỉ nào, SandFly đọc "Không có cử chỉ nào trong ứng dụng này". Kích hoạt một cử chỉ trong một trong hai danh sách để đóng danh sách và chạy lệnh của cử chỉ đó trong ứng dụng. Cả hai lệnh nằm trong danh mục **SandFly** và không có cử chỉ theo mặc định.

### Lối tắt ứng dụng {#gestures-app-shortcuts}

Danh mục lệnh **Lối tắt ứng dụng** liệt kê các lối tắt hiển thị khi chạm và giữ biểu tượng ứng dụng trên màn hình chính, chẳng hạn như tin nhắn mới, và các lối tắt bạn thêm trên màn hình **Lối tắt ứng dụng**. Các lối tắt mà ứng dụng thêm trong khi chạy, chẳng hạn như cuộc trò chuyện gần đây, và các lối tắt mà chỉ ứng dụng màn hình chính được mở chỉ được liệt kê từ Android 12, khi Shizuku được khởi động qua adb hoặc gỡ lỗi không dây, hoặc khi có root. Danh sách lệnh đọc các lối tắt này mỗi lần mở. Bạn có thể chỉ định các lối tắt này cho cử chỉ, trình đơn cạnh và phím tắt.

Để thêm một lối tắt mà ứng dụng tạo cho màn hình chính, chẳng hạn như một người liên hệ hoặc một macro của ứng dụng khác:

1. Chuyển đến **Cử chỉ** > **Lối tắt ứng dụng**.
2. Chọn **Thêm lối tắt ứng dụng**, và chọn loại lối tắt.
3. Hoàn tất màn hình mà ứng dụng mở.

Lối tắt được thêm vào danh sách, nơi bạn có thể đổi tên hoặc xóa lối tắt. Xem [](#commands) để biết các lệnh mở ứng dụng và lối tắt.

### Thực hành cử chỉ {#gestures-practice}

**Cử chỉ** > **Thực hành cử chỉ** mở một trang nơi bạn có thể thử bất kỳ cử chỉ nào. SandFly đọc việc mà cử chỉ thực hiện thay vì chạy cử chỉ đó. Lệnh **Thực hành cử chỉ** mở cùng trang này.

### Luyện cử chỉ {#gestures-trainer}

**Cử chỉ** > **Luyện cử chỉ** và **Trợ giúp và phản hồi** > **Luyện cử chỉ** đo cử chỉ so với các giới hạn mà SandFly dùng với chế độ cài đặt của bạn. Tính năng này cần Android 13 trở lên và không có trên đồng hồ hoặc TV.

1. Chọn một nhóm, chẳng hạn như **Một ngón tay**, **Trình đơn cạnh** hoặc **Nhấn vào mặt sau**.
2. Đọc nội dung mô tả cử chỉ, và chọn **Bắt đầu**.
3. Thực hiện cử chỉ 3 lần. Kết quả của mỗi lần thử được đọc.

Trong khi thực hiện các lần thử, mỗi thao tác chạm là một lần thử, và cử chỉ không chạy lệnh. Thao tác chạm mà Android hủy trước khi nhấc lên, như Android làm với thao tác chạm được coi là lòng bàn tay, không phải là cử chỉ, và kết quả của lần thử cho biết điều này. Sau lần thử cuối cùng, màn hình liệt kê số đo của từng lần thử, những gì cần thay đổi, và các chế độ cài đặt thay đổi giới hạn, mỗi chế độ có một nút. **Lặp lại** thực hiện lại các lần thử, **Bài tập tiếp theo** chuyển đến cử chỉ tiếp theo, và **Mục lục** liệt kê các bài tập của nhóm.

**Thống kê**, trên màn hình kết quả và danh sách nhóm, liệt kê các lần thử đã thực hiện kể từ khi mở công cụ luyện cử chỉ, theo loại cử chỉ và số ngón tay: số lần thử và số lần thử được nhận dạng, cùng thời gian ngắn nhất, trung vị và dài nhất từ khi ngón tay đầu tiên chạm xuống đến khi ngón tay cuối cùng nhấc lên. Với cử chỉ gồm nhiều lần chạm, chẳng hạn như nhấn đúp, mục này cũng cho biết thời gian của từng lần chạm. Thống kê bị xóa khi công cụ luyện cử chỉ đóng.

**Giữ rồi thực hiện cử chỉ** có một bài tập cho mỗi cử chỉ giữ với ngón tay được giữ ở bất kỳ đâu. **Giữ ở một nửa hoặc một góc phần tư rồi thực hiện cử chỉ** có một bài tập cho mỗi nửa và mỗi góc phần tư của màn hình: nhấn bằng một ngón tay trong khi giữ ngón tay ở đó. **Thử cử chỉ** cho một cử chỉ giữ ở một nửa hoặc một góc phần tư mở nhóm đó với cử chỉ này thay cho thao tác nhấn của nửa hoặc góc phần tư của cử chỉ. Trong công cụ luyện cử chỉ, SandFly nhận dạng cử chỉ giữ của bài tập mà không cần lệnh. Kết quả cho biết khi các ngón tay khác chạm xuống quá sớm sau ngón tay được giữ, khi ngón tay được giữ nhấc lên trước khi các ngón tay khác hoàn tất, và khi ngón tay được giữ ở một nửa hoặc góc phần tư khác.

Một nhóm bỏ qua các cử chỉ mà chế độ cài đặt của bạn tắt, và cho biết chế độ cài đặt nào. Nhóm **Trình đơn cạnh** luyện trình đơn cạnh trái và cạnh phải. Cạnh không có trình đơn cạnh được luyện bằng các mục mẫu, các mục này không chạy lệnh. Trình đơn cạnh có **Trượt vào từ cạnh** bật được luyện bằng cách trượt vào từ cạnh, và **Vuốt từ cạnh** bỏ qua các thao tác vuốt vào từ cạnh đó.

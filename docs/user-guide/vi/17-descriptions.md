## Mô tả hình ảnh và màn hình {#descriptions}

SandFly có thể mô tả hình ảnh đang được lấy tiêu điểm, toàn bộ màn hình và khung cảnh của camera sau, đồng thời trả lời câu hỏi về các nội dung đó. Nội dung mô tả đến từ một trong các nguồn sau:

- Một dịch vụ AI, chẳng hạn như Gemini, Claude hoặc OpenAI, với khoá API của riêng bạn. Xem [](#descriptions-ai-services).
- SandFly Pro, không cần khoá API. Xem [](#pro).
- Một mô hình chạy trên điện thoại, không gửi gì qua mạng. Xem [](#descriptions-on-device).

Văn bản trong hình ảnh được nhận dạng trên điện thoại và không cần đến các nguồn trên.

Cài đặt cho nội dung mô tả nằm trên hai màn hình: **Mô tả hình ảnh và màn hình** bật tính năng mô tả và mở Nhận dạng trực tiếp; **Dịch vụ AI** chọn nguồn tạo nội dung mô tả. Tính năng mô tả cần điện thoại hoặc máy tính bảng: tính năng này không có trên đồng hồ và TV.

### Thiết lập tính năng mô tả hình ảnh và màn hình {#descriptions-set-up}

1. Thiết lập một dịch vụ AI, SandFly Pro hoặc AI trên thiết bị. Xem [](#descriptions-set-up-service), [](#pro) hoặc [](#descriptions-on-device-download).
2. Chuyển đến **Mô tả hình ảnh và màn hình** rồi bật **Mô tả chi tiết về hình ảnh**.
3. Đọc hộp thoại về nội dung được gửi và nơi nhận, rồi chọn **Bật**.

Nếu bạn chạy **Mô tả hình ảnh** khi **Mô tả chi tiết về hình ảnh** đang tắt, SandFly hiện hộp thoại **Dùng thử tính năng Mô tả chi tiết về hình ảnh?**. **Bật** bật chế độ cài đặt này và mô tả hình ảnh; **Không, cảm ơn** giữ chế độ này ở trạng thái tắt, và SandFly chỉ đọc văn bản trong hình ảnh.

Lần đầu bạn chạy **Mô tả nội dung trên màn hình**, SandFly hiện hộp thoại **Mô tả nội dung trên màn hình** về ảnh chụp màn hình được gửi đi. Chọn **Bật** để mô tả màn hình.

### Cài đặt Mô tả hình ảnh và màn hình {#descriptions-settings}

**Mô tả hình ảnh và màn hình** có các chế độ cài đặt sau:

- **Mô tả chi tiết về hình ảnh** (mặc định tắt): **Mô tả hình ảnh** gửi hình ảnh đang được lấy tiêu điểm tới dịch vụ AI dùng cho nội dung mô tả, hoặc tới mô hình trên thiết bị, để lấy nội dung mô tả đầy đủ.
- **Dịch vụ AI cho nội dung mô tả**: dịch vụ AI và mô hình mô tả hình ảnh và màn hình, trả lời câu hỏi về chúng và mô tả khung cảnh camera trong Nhận dạng trực tiếp. Xem [](#descriptions-service-per-use).
- **Lưu nội dung mô tả** (mặc định bật): SandFly lưu trên điện thoại các nội dung mô tả mà **Mô tả hình ảnh** và **Mô tả nội dung trên màn hình** nhận được, và đưa lại nội dung mô tả đã lưu cho cùng hình ảnh hoặc màn hình mà không gửi yêu cầu. Xem [](#descriptions-describe-image).
- **Xoá nội dung mô tả đã lưu**: xoá mọi nội dung mô tả đã lưu.
- **Tự động mô tả văn bản có trong hình ảnh**: SandFly đọc văn bản trong hình ảnh khi tiêu điểm chuyển đến hình ảnh đó. Chọn **Tất cả hình ảnh**, **Chỉ những hình ảnh chưa gắn nhãn** (mặc định) hoặc **Không mô tả hình ảnh**. Văn bản được nhận dạng trên điện thoại.
- **Hệ chữ nhận dạng văn bản**: hệ chữ mà tính năng nhận dạng văn bản trên điện thoại đọc cho các ngôn ngữ không có mô hình nhận dạng văn bản: **Tự động** (mặc định), **Chữ Latinh**, **Chữ Devanagari**, **Chữ Trung Quốc**, **Chữ Nhật Bản** hoặc **Chữ Hàn Quốc**. Xem [](#descriptions-text-models).
- **Mô hình nhận dạng văn bản**: tải xuống và xoá các mô hình nhận dạng văn bản cho những ngôn ngữ viết bằng chữ Kirin, chữ Ả Rập, chữ Do Thái, chữ Hy Lạp, chữ Thái và các hệ chữ khác. Xem [](#descriptions-text-models). Không có trên đồng hồ.
- **Nhận dạng trực tiếp**: mở màn hình Nhận dạng trực tiếp. Xem [](#descriptions-live-recognition). Chỉ có trên thiết bị có camera.
- **Chụp ảnh và mô tả** > **Hướng dẫn căn khung hình** (mặc định tắt) và **Bật đèn pin khi trời tối** (mặc định tắt): xem [](#descriptions-take-picture-framing). Chỉ có trên thiết bị có camera.

### Mô hình nhận dạng văn bản {#descriptions-text-models}

Tính năng nhận dạng văn bản trên điện thoại đọc chữ cái Latinh, chữ Trung Quốc, chữ Nhật Bản, chữ Hàn Quốc và chữ Devanagari. Chữ Trung Quốc, Nhật Bản, Hàn Quốc hoặc Devanagari được đọc khi ngôn ngữ lời nói hoặc một ngôn ngữ điện thoại được viết bằng hệ chữ đó. Khi tất cả các ngôn ngữ này đều viết bằng chữ cái Latinh, ngôn ngữ đầu tiên trong **Lời nói** > **Giọng nói theo ngôn ngữ** hoặc của một bàn phím đã bật được viết bằng một trong bốn hệ chữ này sẽ quyết định hệ chữ, chẳng hạn như tiếng Nepal cho chữ Devanagari. Chữ cái Latinh được đọc cùng với mỗi hệ chữ đó. Để đọc một trong các hệ chữ này bất kể ngôn ngữ nào, hãy chọn hệ chữ đó trong **Mô tả hình ảnh và màn hình** > **Hệ chữ nhận dạng văn bản**; **Tự động** (mặc định) chọn hệ chữ theo ngôn ngữ. Với các hệ chữ khác, tính năng này dùng một mô hình cho ngôn ngữ đó, mà bạn cần tải xuống trước. Có mô hình cho:

- Chữ Kirin: tiếng Nga, tiếng Ukraina, tiếng Belarus, tiếng Bulgaria, tiếng Serbia, tiếng Macedonia, tiếng Kazakh, tiếng Kyrgyz, tiếng Tajik, tiếng Mông Cổ, tiếng Tatar, và tiếng Uzbek và tiếng Azerbaijan viết bằng chữ Kirin. Các ngôn ngữ khác viết bằng chữ Kirin dùng mô hình tiếng Nga.
- Chữ Ả Rập: tiếng Ả Rập, tiếng Ba Tư, tiếng Urdu, tiếng Pashto, tiếng Sindhi và tiếng Duy Ngô Nhĩ.
- Chữ Do Thái: tiếng Do Thái và tiếng Yiddish.
- Các hệ chữ Nam Á và Đông Nam Á: tiếng Bangla, tiếng Assam, tiếng Punjab, tiếng Gujarat, tiếng Odia, tiếng Tamil, tiếng Telugu, tiếng Kannada, tiếng Malayalam, tiếng Sinhala, tiếng Thái, tiếng Lào, tiếng Khmer, tiếng Miến Điện, tiếng Tây Tạng, tiếng Dzongkha và tiếng Dhivehi.
- Các hệ chữ khác: tiếng Hy Lạp, tiếng Armenia, tiếng Gruzia, tiếng Amharic, tiếng Tigrinya, tiếng Syriac, tiếng Cherokee và tiếng Inuktitut.

SandFly dùng mô hình của ngôn ngữ lời nói, hoặc của ngôn ngữ điện thoại đầu tiên, được viết bằng một trong các hệ chữ này, kể cả khi **Hệ chữ nhận dạng văn bản** được đặt thành một hệ chữ. Khi không có mô hình, SandFly chỉ đọc chữ cái Latinh, hoặc hệ chữ được chọn trong **Hệ chữ nhận dạng văn bản**, và thông báo một lần rằng mô hình chưa được tải xuống.

1. Chuyển đến **Mô tả hình ảnh và màn hình** > **Mô hình nhận dạng văn bản**.
2. Chọn ngôn ngữ. Dung lượng mô hình của ngôn ngữ đó hiển thị bên dưới. Mô hình được tải xuống, lần đầu cùng với mô hình chữ cái Latinh, để văn bản ở cả hai hệ chữ đều được đọc. Khi dùng dữ liệu di động, một hộp thoại xác nhận cùng dung lượng mở ra trước.

Để dừng tải xuống, chọn lại ngôn ngữ đó. Để xoá một mô hình, chọn một ngôn ngữ đã tải xuống, rồi chọn **Xoá**. Mô hình chữ cái Latinh bị xoá cùng với ngôn ngữ cuối cùng.

Các mô hình này đến từ dự án Tesseract OCR và được Tesseract đọc trên điện thoại. Quá trình nhận dạng chậm hơn so với các hệ chữ khác.

### Mô tả hình ảnh {#descriptions-describe-image}

1. Di chuyển tiêu điểm đến một hình ảnh.
2. Chạy **Mô tả hình ảnh**. Lệnh này có trong trình đơn SandFly, và bạn có thể gán lệnh này cho một cử chỉ hoặc một phím. Xem [](#descriptions-commands).

SandFly mở cửa sổ **Mô tả hình ảnh** với nội dung mô tả và văn bản tìm thấy trong hình ảnh. Trong cửa sổ này, bạn có thể sao chép nội dung mô tả, đánh giá nội dung đó và đặt câu hỏi về hình ảnh. Xem [](#descriptions-questions).

Khi không tạo được nội dung mô tả chi tiết, SandFly đọc văn bản trong hình ảnh và thông báo lý do, chẳng hạn như “Không lấy được nội dung mô tả hình ảnh chi tiết hơn” kèm lý do, hoặc “Hãy kết nối với Internet để xem nội dung mô tả chi tiết hơn về hình ảnh.”

Để nghe đọc nội dung mô tả mà không mở cửa sổ, hãy chạy **Đọc nội dung mô tả hình ảnh**.

Với một dịch vụ AI hoặc SandFly Pro, **Mô tả hình ảnh**, **Đọc nội dung mô tả hình ảnh**, **Mô tả nội dung trên màn hình** và **Đọc nội dung mô tả màn hình** đọc nội dung mô tả từng câu một khi nội dung đến. Cửa sổ mở ra khi có văn bản đầu tiên và được bổ sung khi phần còn lại đến; văn bản và biểu tượng được nhận dạng trên điện thoại được thêm vào cuối. Một thao tác vuốt hoặc một lệnh dừng lời nói sẽ dừng các câu còn lại, nhưng cửa sổ vẫn nhận toàn bộ nội dung mô tả, và toàn bộ nội dung mô tả được lưu. Câu trả lời cho câu hỏi, Nhận dạng trực tiếp và AI trên thiết bị đưa ra toàn bộ câu trả lời cùng một lúc.

Khi **Lưu nội dung mô tả** đang bật, SandFly lưu từng nội dung mô tả trên điện thoại. Khi bạn chạy lại **Mô tả hình ảnh**, **Đọc nội dung mô tả hình ảnh**, **Mô tả nội dung trên màn hình** hoặc **Đọc nội dung mô tả màn hình** trên chính xác cùng hình ảnh hoặc màn hình, SandFly hiện hoặc đọc ngay nội dung mô tả đã lưu, mà không gửi yêu cầu tới dịch vụ AI, SandFly Pro hoặc mô hình trên thiết bị. Một hình ảnh chỉ được coi là giống nhau khi mọi điểm ảnh đều giống nhau, nên cùng một bức ảnh hiển thị ở kích thước khác, hoặc một màn hình có thay đổi ở bất kỳ chỗ nào ngoài thanh trạng thái và thanh điều hướng, sẽ nhận nội dung mô tả mới. Nội dung mô tả đã lưu chỉ được đưa ra khi **Ngôn ngữ của câu trả lời AI** giống như lúc nội dung đó được tạo.

Để nhận nội dung mô tả mới thay cho nội dung đã lưu, hãy chạy lại lệnh trong vòng 2 phút. Nội dung mô tả mới thay thế nội dung đã lưu. SandFly lưu tối đa 2.000 nội dung mô tả; khi vượt quá, SandFly xoá trước những nội dung ít được dùng nhất. Câu hỏi về hình ảnh hoặc màn hình luôn được gửi đi.

### Mô tả màn hình {#descriptions-describe-screen}

Chạy **Mô tả nội dung trên màn hình**. SandFly chụp màn hình, gửi ảnh chụp cùng các mục trên màn hình, rồi mở cửa sổ **Mô tả nội dung trên màn hình** với nội dung mô tả màn hình. Bạn có thể đặt câu hỏi về màn hình trong cửa sổ này. Xem [](#descriptions-questions).

Để nghe đọc nội dung mô tả mà không mở cửa sổ, hãy chạy **Đọc nội dung mô tả màn hình**.

**Mô tả nội dung trên màn hình** chỉ có trong những ngôn ngữ điện thoại mà lệnh này hỗ trợ. Không chụp được màn hình của các cửa sổ bảo mật, chẳng hạn như một số ứng dụng ngân hàng.

### Đọc văn bản trong hình ảnh hoặc trên màn hình {#descriptions-read-text}

**Đọc văn bản trong hình ảnh** đọc văn bản trong mục có tiêu điểm, và **Đọc văn bản trên màn hình** đọc văn bản trên toàn bộ màn hình. SandFly chụp màn hình, nhận dạng văn bản trên điện thoại và đọc văn bản đó, từ trên xuống dưới. Văn bản chữ Kirin, chữ Ả Rập, chữ Do Thái, chữ Hy Lạp, chữ Thái và các hệ chữ khác cần mô hình của ngôn ngữ đó. Xem [](#descriptions-text-models).

Dịch vụ AI cho nội dung mô tả, SandFly Pro hoặc mô hình trên thiết bị chép lại ảnh chụp màn hình thay cho điện thoại:

- khi không nhận dạng được văn bản nào trên điện thoại
- ngay từ đầu, khi ngôn ngữ lời nói, ngôn ngữ của SandFly hoặc ngôn ngữ điện thoại được viết bằng một hệ chữ không được nhận dạng trên điện thoại: một hệ chữ có mô hình chưa được tải xuống, chẳng hạn như chữ Ả Rập trước khi tải mô hình xuống, hoặc một hệ chữ không có mô hình

SandFly phát âm thanh tiến trình cho đến khi văn bản được đọc. Ảnh chụp màn hình chỉ được gửi đi sau khi bạn đã đồng ý gửi hình ảnh, với **Đọc văn bản trong hình ảnh**, hoặc ảnh chụp màn hình, với **Đọc văn bản trên màn hình**: bật **Mô tả chi tiết về hình ảnh**, hoặc chọn **Bật** trong hộp thoại **Mô tả nội dung trên màn hình**. Xem [](#descriptions-set-up). Với AI trên thiết bị, không có gì được gửi đi. Khi không có văn bản, hoặc không nguồn nào trong số này chép lại được, SandFly đọc “Không tìm thấy văn bản”.

Cả hai lệnh đều cần Android 11 trở lên. Không chụp được màn hình của các cửa sổ bảo mật, chẳng hạn như một số ứng dụng ngân hàng.

### Đọc phụ đề {#descriptions-subtitles}

**Đọc phụ đề** bật hoặc tắt tính năng đọc phụ đề. Khi tính năng này đang bật, SandFly chụp màn hình khoảng mỗi giây một lần, nhận dạng văn bản ở một phần ba phía dưới màn hình trên điện thoại, và đọc những dòng không có trong ảnh chụp màn hình trước. Văn bản giống như trước, hoặc chỉ khác vài chữ cái, không được đọc lại. Các dòng không có chữ cái, chẳng hạn như thời gian của video, không được đọc.

**Đọc phụ đề trong mục có tiêu điểm** làm việc tương tự trong mục có tiêu điểm, chẳng hạn như một trình phát video không chiếm toàn màn hình. Hãy di chuyển tiêu điểm đến mục đó trước.

SandFly đọc “Đã bật đọc phụ đề” và “Đã tắt đọc phụ đề”. Tính năng đọc phụ đề dừng khi bạn chạy lại một trong hai lệnh, khi một ứng dụng khác chuyển lên phía trước hoặc khi màn hình tắt. Khi **Dịch tự động** đang bật, phụ đề được dịch. Xem [](#translation-automatic).

Văn bản được nhận dạng như với **Đọc văn bản trên màn hình**, không dùng dịch vụ AI. Cả hai lệnh đều cần Android 11 trở lên. Các ứng dụng chặn ảnh chụp màn hình, chẳng hạn như một số ứng dụng phát video trực tuyến, không hiển thị văn bản. Trên Android 14 trở lên, SandFly đọc “Ứng dụng này chặn ảnh chụp màn hình nên không đọc được phụ đề của ứng dụng” khi tính năng đọc phụ đề bắt đầu trong một ứng dụng như vậy hoặc khi một màn hình của ứng dụng đó chuyển lên phía trước.

### Đặt câu hỏi về hình ảnh hoặc màn hình {#descriptions-questions}

Câu hỏi được gửi tới cùng dịch vụ AI hoặc mô hình trên thiết bị đã tạo nội dung mô tả.

Trong cửa sổ **Mô tả hình ảnh** hoặc **Mô tả nội dung trên màn hình**:

- **Hỏi bằng giọng nói** ghi âm câu hỏi bằng trình nhận dạng lời nói được chọn trong **Nhập** > **Nhập bằng giọng nói**, gửi câu hỏi đi và đọc câu trả lời. **Dừng nghe** kết thúc ghi âm. Xem [](#typing).
- **Nhập câu hỏi** mở một trường văn bản. Nhập câu hỏi rồi chọn **Hỏi**.

Mỗi câu trả lời được giữ lại trong cửa sổ, nên bạn có thể hỏi tiếp về cùng hình ảnh hoặc màn hình.

Để hỏi mà không mở nội dung mô tả trước, hãy chạy **Hỏi về hình ảnh** hoặc **Hỏi về màn hình**:

1. Với **Hỏi về hình ảnh**, di chuyển tiêu điểm đến một hình ảnh.
2. Chạy lệnh. SandFly chụp ảnh hình ảnh đó hoặc màn hình và bắt đầu ghi âm.
3. Nói câu hỏi. Quá trình ghi âm dừng sau một khoảng ngừng trong lời nói, hoặc khi bạn chạy lại lệnh.

SandFly gửi câu hỏi và đọc câu trả lời. Khi không bắt đầu ghi âm được, một trường văn bản mở ra: nhập câu hỏi rồi chọn **Hỏi**. Cho đến khi bạn đồng ý gửi ảnh chụp màn hình tới dịch vụ AI, các lệnh này chạy **Mô tả hình ảnh** hoặc **Mô tả nội dung trên màn hình**, là các lệnh hiện hộp thoại để bạn đồng ý.

### Lệnh dùng cho tính năng mô tả {#descriptions-commands}

Các lệnh sau có trong danh mục **Mô tả hình ảnh và màn hình** của **Lệnh**, nơi bạn có thể gán chúng cho cử chỉ và phím, và thêm chúng vào trình đơn SandFly. Xem [](#commands).

- **Chụp ảnh và mô tả**: chụp ảnh bằng camera sau và mô tả ảnh đó. Xem [](#descriptions-take-picture).
- **Mô tả hình ảnh**, **Đọc nội dung mô tả hình ảnh** và **Hỏi về hình ảnh**: mô tả hình ảnh đang được lấy tiêu điểm trong một cửa sổ, đọc to nội dung mô tả, hoặc trả lời một câu hỏi bằng giọng nói về hình ảnh đó.
- **Mô tả nội dung trên màn hình**, **Đọc nội dung mô tả màn hình** và **Hỏi về màn hình**: tương tự, cho toàn bộ màn hình.
- **Đọc văn bản trong hình ảnh** và **Đọc văn bản trên màn hình**: đọc văn bản trong mục có tiêu điểm hoặc trên toàn bộ màn hình. Xem [](#descriptions-read-text).
- **Đọc phụ đề** và **Đọc phụ đề trong mục có tiêu điểm**: bật hoặc tắt tính năng đọc phụ đề. Xem [](#descriptions-subtitles).
- **Chia sẻ hình ảnh của mục được đặt tiêu điểm** và **Chia sẻ ảnh chụp màn hình**: chụp ảnh mục đang được lấy tiêu điểm hoặc toàn bộ màn hình, rồi mở bảng chia sẻ của Android với ảnh đó để gửi sang ứng dụng khác. Cần Android 11 trở lên. Cửa sổ bảo mật có màu đen trong ảnh chụp.
- **Lưu ảnh chụp màn hình của mục đang có tiêu điểm**: lưu ảnh chụp màn hình của mục được đặt tiêu điểm dưới dạng hình ảnh PNG trong Pictures/Screenshots, nơi thư viện ảnh hiển thị ảnh đó cùng các ảnh chụp màn hình khác. SandFly đọc "Đã lưu ảnh chụp màn hình" hoặc "Không chụp được ảnh màn hình". Cần Android 11 trở lên. Trên Android 14 trở lên, SandFly đọc "Ứng dụng này chặn chụp ảnh màn hình" thay vì lưu hình ảnh của cửa sổ bảo mật; trước Android 14, cửa sổ bảo mật có màu đen trong hình ảnh.
- **Báo cáo câu trả lời của AI**: mở một báo cáo sự cố với văn bản gần nhất mà mô hình AI đưa ra, chẳng hạn như một nội dung mô tả hoặc một câu trả lời. Xem [](#help).

Với SandFly Pro, danh mục này còn có các lệnh SandFly Pro: các lệnh nhận dạng màn hình, **Khám phá màn hình**, **Khám phá hình ảnh**, **Nhập tác vụ cho tác nhân AI**, **Tạo tập lệnh bằng SandFly Pro** và các lệnh điều khiển từ xa. **Bắt đầu hoặc dừng tác vụ của tác nhân AI** nằm trong danh mục **SandFly**. Xem [](#pro).

Danh mục **Nhận dạng trực tiếp** có một lệnh cho mỗi chế độ Nhận dạng trực tiếp, chẳng hạn như **Nhận dạng trực tiếp: Cảnh**, và lệnh **Dừng nhận dạng trực tiếp**. Xem [](#descriptions-live-recognition).

Về cử chỉ và phím tắt mặc định, xem [](#appendix-gestures) và [](#appendix-keyboard-shortcuts).

#### Chế độ điều khiển chức năng đọc Thao tác AI {#descriptions-ai-actions}

Chế độ điều khiển chức năng đọc **Thao tác AI** chạy **Mô tả nội dung trên màn hình**, **Đọc nội dung mô tả màn hình**, **Hỏi về màn hình**, **Mô tả hình ảnh**, **Đọc nội dung mô tả hình ảnh**, **Hỏi về hình ảnh**, **Đọc văn bản trong hình ảnh**, **Đọc văn bản trên màn hình**, **Chia sẻ hình ảnh của mục được đặt tiêu điểm** và **Chia sẻ ảnh chụp màn hình**, và với SandFly Pro, **Khám phá màn hình**, **Khám phá hình ảnh**, **Bắt đầu hoặc dừng tác vụ của tác nhân AI** và **Nhập tác vụ cho tác nhân AI**. Chế độ này cần Android 11 trở lên.

1. Chọn chế độ điều khiển chức năng đọc **Thao tác AI**.
2. Vuốt lên hoặc xuống để chọn một thao tác.
3. Nhấn đúp để chạy thao tác đó.

Nhấn đúp chạy thao tác mà chế độ điều khiển chức năng đọc đã thông báo, cho đến khi tiêu điểm di chuyển. **Các thao tác AI cần đưa vào**, trong **Chế độ điều khiển chức năng đọc**, chọn những thao tác mà chế độ điều khiển này cung cấp; theo mặc định, mọi thao tác đều được đưa vào. Các thao tác không có sẵn bị bỏ qua. Về chế độ điều khiển chức năng đọc, xem [](#commands).

### Chụp ảnh và mô tả ảnh {#descriptions-take-picture}

**Chụp ảnh và mô tả** mở một màn hình chụp một ảnh bằng camera sau và mô tả ảnh đó giống như **Mô tả hình ảnh**, với cùng cửa sổ để đặt câu hỏi. Lệnh này chỉ có trên thiết bị có camera.

1. Chạy **Chụp ảnh và mô tả**. SandFly đọc “Giữ yên điện thoại” và chụp ảnh.
2. Đọc nội dung mô tả, và đặt câu hỏi về ảnh nếu cần.
3. Để chụp ảnh khác, chọn **Chụp ảnh khác**.

Lần đầu, SandFly yêu cầu quyền truy cập camera.

#### Hướng dẫn căn khung hình {#descriptions-take-picture-framing}

Khi **Hướng dẫn căn khung hình** đang bật, trong **Mô tả hình ảnh và màn hình** > **Chụp ảnh và mô tả**, SandFly tìm văn bản trong khung cảnh camera trước khi chụp ảnh và thông báo cách di chuyển điện thoại:

1. Chạy **Chụp ảnh và mô tả**. SandFly đọc “Hướng máy ảnh vào văn bản”.
2. Làm theo hướng dẫn: “Di chuyển sang trái”, “Di chuyển sang phải”, “Di chuyển lên”, “Di chuyển xuống”, “Đưa lại gần hơn”, “Đưa ra xa hơn” hoặc “Giữ yên”. Lên và xuống là hướng về phía trên cùng và dưới cùng của màn hình. Một hướng dẫn được đọc khi hướng dẫn thay đổi, nhiều nhất mỗi 1,5 giây một lần.
3. Khi văn bản nằm trong khung hình và điện thoại đứng yên khoảng một giây, SandFly phát âm thanh và chụp ảnh.

**Chụp ảnh** chụp ảnh vào bất kỳ lúc nào. Khi không tìm thấy văn bản trong vòng 5 giây, SandFly đọc “Không tìm thấy văn bản” một lần; sau đó ảnh chỉ được chụp bằng **Chụp ảnh**, hoặc khi tìm thấy văn bản và văn bản nằm trong khung hình.

Hộp kiểm **Hướng dẫn căn khung hình**, dưới nút trên màn hình Chụp ảnh và mô tả, bật hoặc tắt chế độ cài đặt này. Khi hộp kiểm thay đổi trước lúc chụp ảnh, camera khởi động lại có hoặc không có hướng dẫn, và SandFly đọc “Hướng máy ảnh vào văn bản” hoặc “Giữ yên điện thoại”.

Phần hướng dẫn dùng văn bản mà tính năng nhận dạng văn bản tìm thấy trên điện thoại, vài khung hình mỗi giây; không có gì được gửi đi cho đến khi ảnh được mô tả. Phần hướng dẫn không nhận biết được mép trang giấy, hay văn bản nằm hoàn toàn ngoài khung cảnh. Khi không có tính năng nhận dạng văn bản, SandFly đọc “Giữ yên điện thoại” và chụp ảnh như khi không có hướng dẫn.

**Bật đèn pin khi trời tối** hoạt động khi **Hướng dẫn căn khung hình** đang bật: khi cảm biến ánh sáng đo được dưới 10 lux, SandFly bật đèn pin. Đèn pin tắt khi ảnh được chụp hoặc khi bạn rời khỏi màn hình.

### Dịch vụ AI {#descriptions-ai-services}

**Dịch vụ AI**, trong màn hình cài đặt chính của SandFly, chọn nguồn mô tả hình ảnh và màn hình và trả lời câu hỏi về chúng. Cùng dịch vụ này được dùng cho Nhận dạng trực tiếp, cho tính năng dịch với **Giống như Dịch vụ AI** và cho các tính năng khác dùng AI. Tính năng mô tả và tính năng dịch có thể dùng dịch vụ riêng; xem [](#descriptions-service-per-use).

Màn hình này có các mục sau:

- **Dịch vụ AI**: dịch vụ đang dùng. Danh sách chỉ gồm các dịch vụ đã thiết lập, và **Không có**.
- Một mục cài đặt cho mỗi dịch vụ: **Cài đặt SandFly Pro**, **Cài đặt Gemini**, **Cài đặt Claude**, **Cài đặt OpenAI (ChatGPT)**, **Cài đặt Mistral**, **Cài đặt Groq**, **Cài đặt OpenRouter**, **Cài đặt Ollama Cloud**, **Cài đặt Qwen**, **Cài đặt Zhipu GLM**, **Cài đặt Baichuan**, **Cài đặt DeepSeek**, **Cài đặt Kimi**, **Cài đặt Hunyuan**, **Cài đặt SiliconFlow** và **Cài đặt Dịch vụ khác**. Mục của dịch vụ đang dùng hiển thị **Đang sử dụng**; mục của dịch vụ chưa thiết lập hiển thị **Chưa thiết lập**. **Cài đặt SandFly Pro** có trong các bản dựng có SandFly Pro và mở màn hình SandFly Pro. Xem [](#pro).
- **Ngôn ngữ của câu trả lời AI**: ngôn ngữ của nội dung mô tả, câu trả lời cho câu hỏi, kết quả Nhận dạng trực tiếp, phản hồi cho lệnh thoại và tin nhắn của tác nhân SandFly Pro. **Ngôn ngữ của thiết bị** (mặc định); **Ngôn ngữ của câu hỏi hoặc văn bản**, tức ngôn ngữ của câu hỏi, hoặc với nội dung mô tả không kèm câu hỏi, ngôn ngữ của văn bản trên màn hình hoặc trong hình ảnh, và ngôn ngữ của thiết bị khi không có văn bản; hoặc một ngôn ngữ trong danh sách. Mô hình trên thiết bị không hỗ trợ ngôn ngữ đó sẽ trả lời bằng tiếng Anh, được dịch trên điện thoại. Tính năng dịch dùng ngôn ngữ đích riêng; xem [](#translation).
- **AI trên thiết bị**: xem [](#descriptions-on-device).
- **Giữ mô hình nhận dạng trong bộ nhớ** và **Máy chủ tải mô hình xuống**: xem [](#descriptions-model-settings).

#### Thiết lập một dịch vụ {#descriptions-set-up-service}

1. Chuyển đến **Dịch vụ AI** rồi mở phần cài đặt của một dịch vụ, chẳng hạn như **Cài đặt Claude**.
2. Với **Dịch vụ khác**, chọn **Địa chỉ** rồi nhập địa chỉ của một dịch vụ có API trò chuyện tương thích với OpenAI và hỗ trợ dữ liệu đầu vào là hình ảnh. Địa chỉ phải bắt đầu bằng `https://`.
3. Chọn mục khoá API, chẳng hạn như **Khoá API Claude**. Chọn **Lấy khoá** để mở trang web của dịch vụ và tạo khoá, nếu dịch vụ cung cấp. Mỗi mục khoá API nhận nhiều khoá, mỗi khoá một ô. **Dán khoá** thêm các khoá trong khay nhớ tạm, mỗi dòng một khoá, mỗi khoá vào một ô riêng. Khi một khoá đạt giới hạn sử dụng, SandFly dùng khoá tiếp theo; khoá đã đạt giới hạn hằng ngày được dùng lại sau nửa đêm theo giờ Thái Bình Dương. Giới hạn áp dụng cho từng dự án của một dịch vụ, nên các khoá từ cùng một dự án dùng chung một giới hạn. Điều khoản của một số dịch vụ không cho phép dùng thêm khoá hoặc tài khoản để vượt qua giới hạn. Chọn **Lưu**.
4. Chọn mục mô hình, chẳng hạn như **Mô hình Claude**. SandFly lấy danh sách mô hình cho khoá của bạn. Chọn một mô hình, hoặc chọn **Nhập tên mô hình** rồi nhập tên. Khi không lấy được danh sách, SandFly hiện lý do và mở một trường để nhập tên mô hình.

Trường **Tìm mô hình** phía trên danh sách, ở đây và trong **Cài đặt Gemini**, chỉ hiển thị các mô hình có tên hoặc mã chứa mọi từ bạn nhập, và SandFly đọc số mô hình tìm thấy. **Tự động**, **Không có** và **Nhập tên mô hình** chỉ có trong danh sách khi trường này trống.

Danh sách chỉ gồm các mô hình trả lời yêu cầu trò chuyện và, nếu dịch vụ cho biết mô hình nào nhận hình ảnh, chỉ gồm các mô hình nhận hình ảnh. Các mô hình dùng cho lời nói, chép lời, tạo hình ảnh, embedding và kiểm duyệt không có trong danh sách. Mô hình đang dùng luôn có trong danh sách. Để dùng một mô hình không có trong danh sách, chọn **Nhập tên mô hình**.

Một dịch vụ được thiết lập khi có địa chỉ, khoá API và mô hình. Nếu chưa có dịch vụ nào khác đang dùng, SandFly dùng một dịch vụ ngay khi dịch vụ đó được thiết lập. Để xoá một khoá, xoá nội dung ô của khoá đó rồi chọn **Lưu**. Khi dịch vụ đang dùng mất khoá hoặc mô hình, SandFly dùng dịch vụ tiếp theo đã được thiết lập, hoặc **Không có**.

Khoá API chỉ lưu trên điện thoại: chế độ cài đặt được xuất ra không chứa khoá API. Xem [](#profiles).

#### Chọn dịch vụ AI {#descriptions-choose-service}

1. Chuyển đến **Dịch vụ AI** > **Dịch vụ AI**.
2. Chọn một dịch vụ, hoặc **Không có** để tắt tính năng mô tả bằng AI.

Khi chưa thiết lập dịch vụ nào, SandFly đọc “Chưa thiết lập dịch vụ AI nào. Hãy thiết lập một dịch vụ trong phần cài đặt bên dưới.”

Chế độ điều khiển chức năng đọc **Dịch vụ AI**, mặc định tắt, thay đổi cùng chế độ cài đặt này. Vuốt lên hoặc xuống để chuyển giữa các dịch vụ đã thiết lập; SandFly đọc tên dịch vụ. **Không có** và SandFly Pro khi chưa có giấy phép không có trong chế độ điều khiển này. Khi có ít hơn hai dịch vụ được thiết lập, SandFly đọc “Chỉ thiết lập một dịch vụ AI” hoặc “Chưa thiết lập dịch vụ AI nào” và chế độ cài đặt giữ nguyên. Thêm chế độ điều khiển này trong **Chế độ điều khiển chức năng đọc**; xem [](#commands). Các lệnh **Dịch vụ AI: giá trị tiếp theo** và **Dịch vụ AI: giá trị trước**, trong **Giá trị cài đặt**, làm việc tương tự mà không cần chọn chế độ điều khiển chức năng đọc.

#### Dịch vụ AI cho tính năng mô tả và dịch {#descriptions-service-per-use}

Tính năng mô tả và tính năng dịch có thể dùng một dịch vụ khác với dịch vụ trong **Dịch vụ AI** > **Dịch vụ AI**, chẳng hạn như Gemini cho tính năng mô tả và DeepSeek cho tính năng dịch:

1. Chuyển đến **Mô tả hình ảnh và màn hình** > **Dịch vụ AI cho nội dung mô tả**. Với tính năng dịch, chọn dịch vụ trong **Dịch** > **Dịch vụ dịch**; xem [](#translation-service).
2. Chọn **Giống như Dịch vụ AI** (mặc định), hoặc một dịch vụ đã thiết lập.
3. Với một dịch vụ, chọn mô hình: **Mô hình trong cài đặt** _dịch vụ_, một mô hình trong danh sách của dịch vụ, hoặc **Nhập tên mô hình**. SandFly Pro không có lựa chọn mô hình.

Khi dịch vụ đã chọn không còn được thiết lập, chế độ cài đặt hiển thị “chưa thiết lập”, và dịch vụ trong **Dịch vụ AI** được dùng. Khi **Dùng AI trên thiết bị** đang bật, mô hình trên thiết bị được dùng cho tính năng mô tả, và cho tính năng dịch với **Giống như Dịch vụ AI**. Các tính năng khác, chẳng hạn như lệnh thoại dùng AI, dùng dịch vụ trong **Dịch vụ AI**. Chế độ điều khiển chức năng đọc **Dịch vụ AI** chỉ thay đổi dịch vụ trong **Dịch vụ AI**.

#### Cài đặt Gemini {#descriptions-gemini}

**Cài đặt Gemini** có ba mục:

- **Khoá API Gemini**: khoá từ Google AI Studio. **Lấy khoá** mở trang tạo khoá.
- **Mô hình Gemini**: **Tự động** (mặc định) dùng Gemini Flash, và **Mô hình Gemini dự phòng** khi Flash đang bận. Bạn có thể chọn mô hình khác trong danh sách mà Google cung cấp cho khoá của bạn; SandFly gửi yêu cầu tới **Mô hình Gemini dự phòng** khi mô hình đó đang bận hoặc phản hồi quá lâu. Danh sách chỉ gồm các mô hình Gemini mô tả được hình ảnh, và mô hình đang dùng.
- **Mô hình Gemini dự phòng**: **Tự động** (mặc định) dùng Gemini Flash-Lite khi **Mô hình Gemini** đang bận, chạm đến giới hạn sử dụng hoặc phản hồi quá lâu. Chọn **Không có** để dừng sau **Mô hình Gemini**, hoặc chọn mô hình khác trong danh sách mà Google cung cấp cho khoá của bạn.

Ở gói miễn phí của Gemini API, Google có thể lưu giữ nội dung nhận được và dùng nội dung đó để cải thiện sản phẩm của Google.

#### Nội dung được gửi đi {#descriptions-privacy}

Hình ảnh, ảnh chụp màn hình và câu hỏi mà bạn gửi được gửi tới dịch vụ đang dùng. Trước khi hình ảnh đầu tiên được gửi tới một dịch vụ, SandFly hiện hộp thoại với địa chỉ của dịch vụ đó, chẳng hạn như api.anthropic.com; điều khoản và chính sách quyền riêng tư của dịch vụ đó được áp dụng. Khi **Dùng AI trên thiết bị** đang bật, không có gì được gửi đi.

### AI trên thiết bị {#descriptions-on-device}

AI trên thiết bị mô tả hình ảnh và màn hình bằng một mô hình thị giác trên điện thoại, không cần khoá API và không gửi gì qua mạng sau khi tải xuống. Tính năng này chậm hơn dịch vụ AI và tốn pin hơn. Tính năng này cần điện thoại có bộ xử lý ARM 64 bit và đủ bộ nhớ cho mô hình, và không có trên đồng hồ.

Khi **Dùng AI trên thiết bị** đang bật, **Mô tả hình ảnh**, **Mô tả nội dung trên màn hình**, câu hỏi, Nhận dạng trực tiếp và tính năng dịch với **Giống như Dịch vụ AI** dùng mô hình trên điện thoại thay cho dịch vụ AI. **Mô tả chi tiết về hình ảnh** cũng phải được bật. Tính năng dịch có thể dùng một mô hình khác đã tải xuống, kể cả khi **Dùng AI trên thiết bị** đang tắt; xem [](#translation-on-device-model).

#### Tải mô hình xuống {#descriptions-on-device-download}

1. Chuyển đến **Dịch vụ AI** > **AI trên thiết bị**.
2. Chọn **Mô hình**, rồi chọn một mô hình. Danh sách hiển thị kích thước của từng mô hình, dung lượng bộ nhớ cần thiết và một ghi chú ngắn, đồng thời đánh dấu các mô hình **đã tải xuống** hoặc **thử nghiệm**. Danh sách chỉ gồm các mô hình mà điện thoại có đủ bộ nhớ, và các mô hình đã tải xuống.
3. Chọn **Tải mô hình xuống**, mục này hiển thị dung lượng tải xuống. Khi dùng dữ liệu di động, SandFly hỏi trước.
4. Khi tải xuống xong, bật **Dùng AI trên thiết bị**.

**Gemma 4 E2B** là mô hình được đề xuất, và là mô hình mặc định trên điện thoại có đủ bộ nhớ cho mô hình này. Trên các điện thoại khác, mô hình mặc định là mô hình lớn nhất vừa với bộ nhớ. Các mô hình thử nghiệm có thể hoạt động không tốt.

Các mô hình chỉ dùng để dịch, chẳng hạn như **Hy-MT3 1.8B**, không có trong danh sách này. Chọn các mô hình đó trong **Dịch** > **Dịch vụ dịch**. Xem [](#translation-on-device-model).

**LFM3-VL 2B** thay thế **LFM2.5-VL 1.6B** và **LFM2.5-VL 3B**, hai mô hình không còn trong danh sách. Khi một trong hai mô hình đó là mô hình đã chọn, **Mô hình** hiển thị **LFM3-VL 2B**, và mô hình LFM2.5-VL đã tải xuống mô tả hình ảnh cho đến khi **LFM3-VL 2B** được tải xuống. Sau đó SandFly xoá mô hình LFM2.5-VL. **LFM3-VL 2B** cần khoảng 6 GB bộ nhớ. Trên điện thoại có ít bộ nhớ hơn, **LFM2.5-VL 1.6B** đã tải xuống vẫn được dùng cho đến khi bạn xoá mô hình đó trong **Quản lý mô hình**; nếu không có mô hình đó, mô hình mặc định là mô hình lớn nhất vừa với bộ nhớ, chẳng hạn như **Qwen2-VL 2B** trên điện thoại có 4 GB và **LLaVA-OneVision 0.5B** trên điện thoại có 3 GB.

**LFM2.5-VL 450M** (0,4 GB) vẫn có trong danh sách như một mô hình nhỏ hơn bên cạnh **LFM3-VL 2B**. Việc tải **LFM3-VL 2B** xuống không xoá mô hình này.

Một số mô hình chỉ hỗ trợ một số ngôn ngữ. Ví dụ: các mô hình **SmolVLM2** chỉ hỗ trợ tiếng Anh, còn **LFM3-VL 2B** không hỗ trợ tiếng Hà Lan. Khi mô hình không hỗ trợ ngôn ngữ điện thoại và ngôn ngữ đó đã được tải xuống trong **Dịch** > **Ngôn ngữ trên thiết bị**, SandFly dịch câu hỏi sang tiếng Anh trên điện thoại và dịch câu trả lời về ngôn ngữ điện thoại, cho **Mô tả hình ảnh**, **Mô tả nội dung trên màn hình**, câu hỏi và Nhận dạng trực tiếp. Khi chưa tải ngôn ngữ xuống, câu hỏi và câu trả lời được gửi tới mô hình mà không dịch. Xem [](#translation-on-device).

Trong khi mô hình tải xuống, mục này hiển thị tiến độ và thời gian còn lại, SandFly thông báo sau mỗi phần tư dung lượng tải xuống và đọc “Đã tải mô hình xuống” khi xong. Một thông báo hiển thị tiến độ. Nhấn vào mục này để dừng; khi bạn bắt đầu lại, quá trình tải xuống tiếp tục từ chỗ đã dừng. SandFly kiểm tra tệp đã tải xuống và xoá tệp đó nếu tệp không khớp với mô hình.

Để dùng một tệp mà bạn tự tải xuống, chọn **Dùng tệp mô hình trong bộ nhớ** rồi chọn một tệp Gemma 4 `.litertlm`. SandFly đọc “Đã cài đặt mô hình” hoặc thông báo rằng tệp đó không phải là mô hình được hỗ trợ.

#### Cài đặt AI trên thiết bị {#descriptions-on-device-settings}

- **Dùng AI trên thiết bị** (mặc định tắt): mô tả bằng mô hình trên điện thoại. Có sẵn khi đã tải xuống một mô hình.
- **Mô hình**: mô hình được dùng.
- **Tải mô hình xuống**: tải mô hình đã chọn xuống. Hiển thị cho đến khi mô hình được tải xuống.
- **Quản lý mô hình**: liệt kê các mô hình đã tải xuống và các lượt tải xuống chưa xong, cùng dung lượng bộ nhớ mà chúng dùng. Chọn một mục rồi chọn **Xoá** để giải phóng bộ nhớ.
- **Dùng tệp mô hình trong bộ nhớ**: cài đặt một tệp mô hình từ bộ nhớ.
- **Giới hạn thời gian trả lời**: thời gian SandFly chờ câu trả lời, từ 1 đến 10 phút. Mặc định là 3 phút. **Mô tả nội dung trên màn hình** mất nhiều thời gian hơn **Mô tả hình ảnh**.
- **Mô tả màn hình ngắn hơn** (mặc định tắt): **Mô tả nội dung trên màn hình** yêu cầu ít chi tiết hơn, nên câu trả lời đến sớm hơn.
- **Bộ xử lý**: **CPU**, **GPU** hoặc **NPU**. Chỉ hiển thị trên điện thoại mà mô hình chạy được trên GPU hoặc NPU. Với **NPU**, SandFly dùng mô hình được xây dựng cho NPU đó, và không thay đổi được **Mô hình**.

Trong khi mô hình tải và xử lý, SandFly phát một âm thanh lặp lại. Bạn có thể tắt các âm thanh này trong **Âm thanh và kiểu rung** > **Âm thanh và rung riêng lẻ**. Xem [](#sound).

#### Bộ nhớ {#descriptions-on-device-memory}

Mô hình được tải vào bộ nhớ ở yêu cầu đầu tiên và chạy trong tiến trình riêng. Trước khi tải một mô hình, SandFly kiểm tra xem điện thoại có đủ bộ nhớ trống không, và nếu không, SandFly đọc “Không đủ bộ nhớ trống” kèm tên mô hình. Nếu Android dừng mô hình do thiếu bộ nhớ, SandFly thông báo điều đó. Trong cả hai trường hợp, hãy đóng một số ứng dụng hoặc chọn mô hình nhỏ hơn.

**Bỏ qua giới hạn bộ nhớ của AI trên thiết bị**, trong **Chế độ cài đặt cho nhà phát triển**, liệt kê mọi mô hình, cho phép bạn chọn bất kỳ mô hình nào đã tải xuống và tải mô hình đó vào bộ nhớ mà không kiểm tra bộ nhớ trống.

### Cài đặt mô hình {#descriptions-model-settings}

Hai chế độ cài đặt sau có trong **Dịch vụ AI** và trong **Nhập** > **Nhập bằng giọng nói**, và áp dụng cho các mô hình AI trên thiết bị và các mô hình nhận dạng lời nói của tính năng nhập bằng giọng nói:

- **Giữ mô hình nhận dạng trong bộ nhớ**: thời gian mô hình ở lại trong bộ nhớ sau khi dùng: **Giải phóng sau khi dùng** (mặc định), **5 phút**, **15 phút**, **30 phút** hoặc **Cho đến khi SandFly dừng**. Mô hình AI trên thiết bị luôn ở lại trong bộ nhớ ít nhất 2 phút sau một yêu cầu. Với **Cho đến khi SandFly dừng**, mô hình AI trên thiết bị được tải vào bộ nhớ khi SandFly khởi động.
- **Máy chủ tải mô hình xuống**: **Hugging Face** (mặc định) hoặc **hf-mirror.com**, cho những nơi không truy cập được Hugging Face.

### Nhận dạng trực tiếp {#descriptions-live-recognition}

Màn hình **Nhận dạng trực tiếp** mô tả những gì camera sau thu được. Mở màn hình này từ **Mô tả hình ảnh và màn hình** > **Nhận dạng trực tiếp**, hoặc bằng chế độ điều khiển chức năng đọc hay các lệnh **Nhận dạng trực tiếp**. Tính năng này không có trên thiết bị không có camera, trên đồng hồ hoặc trên TV.

Mỗi chế độ bật và tắt riêng, bằng một hộp kiểm trên màn hình:

- **Cảnh**: mô tả những gì camera thu được.
- **Văn bản**: đọc văn bản trong khung cảnh camera. Văn bản được nhận dạng trên điện thoại.
- **Chỉ và đọc**: đọc văn bản tại đầu ngón tay của bạn trong khung cảnh camera. Chọn **Đọc phía trên đầu ngón tay** (mặc định) hoặc **Đọc phía dưới đầu ngón tay**.
- **Phát hiện người**: mô tả người trong khung cảnh camera.
- **Phát hiện cửa**: mô tả cửa trong khung cảnh camera.
- **Hỏi**: trả lời một câu hỏi hoặc yêu cầu về mỗi khung cảnh camera mới, chẳng hạn như “Đèn có đang bật không?” hoặc “Báo cho tôi khi thấy biển báo trạm xe buýt”. Xem [](#descriptions-live-recognition-ask).
- **Phát hiện màu sắc**: đọc tên các màu ở giữa khung cảnh camera, chẳng hạn như “xanh dương đậm”, “xám nhạt” hoặc “đỏ và trắng”, hoặc đọc “nhiều màu lẫn lộn” khi không có màu nào chiếm đủ diện tích. Một màu được đọc khi màu đó thay đổi và giữ nguyên khoảng nửa giây. Mức sáng và tối phụ thuộc vào ánh sáng và chế độ phơi sáng tự động của camera. Màu sắc được nhận dạng trên điện thoại.
- **Mức ánh sáng**: đọc mức ánh sáng từ cảm biến ánh sáng: **Tối**, **Ánh sáng yếu**, **Ánh sáng bình thường**, **Ánh sáng mạnh** hoặc **Ánh sáng rất mạnh**. Chế độ này không dùng camera.
- **Âm báo mức ánh sáng**: phát một âm liên tục có cao độ tăng theo độ sáng của khung cảnh camera sau, từ 200 Hz trong bóng tối đến 1600 Hz dưới ánh nắng. Âm này phát ở âm lượng của âm thanh SandFly, và dừng khi chế độ này tắt hoặc khi bạn rời khỏi màn hình.

Dòng trạng thái hiển thị **Camera bật** hoặc **Camera tắt**. Lần đầu một chế độ cần camera, SandFly yêu cầu quyền truy cập camera.

Trên thiết bị có đèn flash camera, hai hộp kiểm nằm sau các chế độ. Xem [](#descriptions-live-recognition-torch).

Nội dung mô tả có thể sai. Đừng dựa vào nội dung mô tả để di chuyển an toàn. Người và cửa chỉ được mô tả dựa trên hình ảnh, không có khoảng cách.

#### Dùng Nhận dạng trực tiếp {#descriptions-live-recognition-use}

1. Chọn chế độ điều khiển chức năng đọc **Nhận dạng trực tiếp**. Chế độ này cần Android 11 trở lên.
2. Vuốt lên hoặc xuống để chọn một chế độ. SandFly đọc tên chế độ và trạng thái bật hay tắt.
3. Nhấn đúp để bật hoặc tắt chế độ. Màn hình Nhận dạng trực tiếp mở ra nếu chưa mở.

Khi màn hình đang mở:

- Nhấn bằng hai ngón tay: dừng lời nói và đọc kết quả tiếp theo.
- Chà bằng hai ngón tay: tắt mọi chế độ và đóng màn hình.

Kết quả được đọc bằng giọng nói của SandFly, kể cả khi âm thanh khác đang phát. Micrô chỉ được dùng bởi **Nhập câu hỏi bằng giọng nói**. Khi bạn rời khỏi màn hình, khoá điện thoại, tạm dừng SandFly hoặc tắt mọi chế độ, camera tắt.

#### Đèn pin {#descriptions-live-recognition-torch}

Màn hình Nhận dạng trực tiếp có hai hộp kiểm cho đèn pin của camera sau. Các hộp kiểm này chỉ có trên thiết bị có đèn flash camera.

- **Đèn pin**: bật hoặc tắt đèn pin khi camera đang bật. Không đánh dấu được hộp kiểm này khi camera tắt. Đèn pin giữ nguyên trạng thái đã đặt cho đến khi camera tắt, hoặc cho đến khi **Mức ánh sáng** hoặc **Âm báo mức ánh sáng** được bật.
- **Bật đèn pin khi trời tối** (mặc định tắt): khi camera đang bật, SandFly bật đèn pin khi cảm biến ánh sáng đo được dưới 10 lux, và tắt đèn pin khi số đo đạt 50 lux. SandFly đọc “Đèn pin, bật” hoặc “Đèn pin, tắt” khi thực hiện. Chọn **Đèn pin** theo cách thủ công sẽ dừng hành vi này cho đến khi camera tắt. Đèn pin không tự bật khi **Mức ánh sáng** hoặc **Âm báo mức ánh sáng** đang bật, vì ánh sáng của đèn pin làm thay đổi kết quả đo của các chế độ này, và bật một trong hai chế độ này sẽ tắt đèn pin.

Đèn pin tắt cùng camera: khi bạn rời khỏi màn hình, khoá điện thoại, khi SandFly tạm dừng hoặc dừng, hoặc khi mọi chế độ dùng camera đều tắt.

#### Hỏi {#descriptions-live-recognition-ask}

Khi **Hỏi** đang bật, màn hình Nhận dạng trực tiếp hiển thị trường **Câu hỏi** bên dưới, với hai nút:

- **Đặt câu hỏi**: đặt văn bản trong trường làm câu hỏi. **Xong** trên bàn phím có tác dụng tương tự.
- **Nhập câu hỏi bằng giọng nói**: ghi âm câu hỏi bằng tính năng nhập bằng giọng nói của SandFly, tính năng này dừng sau một khoảng ngừng trong lời nói, rồi đặt câu hỏi. **Dừng nhập bằng giọng nói** dừng ghi âm. Lần đầu, SandFly yêu cầu quyền truy cập micrô.

Câu hỏi được gửi cùng mỗi hình ảnh camera, với cùng tần suất như **Cảnh**, và câu trả lời được đọc. Cùng một câu trả lời không được đọc lại trong 30 giây, và không có gì được đọc khi khung cảnh không trả lời được câu hỏi. Kết quả không được đọc trong khi câu hỏi đang được ghi âm. Câu hỏi mới có hiệu lực ngay, và được giữ cho đến khi bạn thay đổi, kể cả sau khi đóng màn hình. Xoá nội dung trường rồi chọn **Đặt câu hỏi** sẽ xoá câu hỏi.

Khi **Hỏi** được bật, SandFly đọc câu hỏi, hoặc **Chưa đặt câu hỏi**. Khi chưa có câu hỏi, **Hỏi** không gửi gì.

#### Nguồn mô tả khung cảnh camera {#descriptions-live-recognition-ai}

**Cảnh**, **Chỉ và đọc**, **Phát hiện người**, **Phát hiện cửa** và **Hỏi** dùng cùng nguồn với **Mô tả hình ảnh**:

- Khi **Dùng AI trên thiết bị** đang bật, mô hình trên điện thoại. Không có gì rời khỏi điện thoại.
- Nếu không, dịch vụ AI đang dùng, chẳng hạn như SandFly Pro hoặc Claude, nhận một hình ảnh camera vài giây một lần.
- Khi Gemini là dịch vụ AI, Gemini Live API nhận một hình ảnh camera vài giây một lần. SandFly đọc văn bản của câu trả lời.

Trước khi hình ảnh camera đầu tiên được gửi tới một dịch vụ, SandFly hiện hộp thoại **Gửi hình ảnh camera tới Gemini?**, hoặc với các dịch vụ khác là **Gửi hình ảnh camera tới** kèm địa chỉ của dịch vụ, chẳng hạn như api.anthropic.com. Chọn **Gửi hình ảnh**. Khi khoá API bị từ chối, giới hạn sử dụng đã hết hoặc lỗi lặp lại nhiều lần, các chế độ dùng AI sẽ tắt và SandFly thông báo điều đó.

### Thông báo lỗi {#descriptions-errors}

Khi tạo nội dung mô tả hoặc câu trả lời không thành công, SandFly thông báo lỗi, ví dụ:

- Dịch vụ không chấp nhận khoá API. Kiểm tra khoá trong **Dịch vụ AI**.
- Đã đạt đến giới hạn sử dụng của dịch vụ hoặc của khoá API.
- Dịch vụ đang bận, hoặc phản hồi quá lâu.
- Không có kết nối Internet.
- “Chưa có dịch vụ AI nào được sử dụng. Hãy thiết lập hoặc chọn một dịch vụ trong phần cài đặt Dịch vụ AI.”

Với các lỗi khác, SandFly đọc mã lỗi và câu đầu tiên trong thông báo của dịch vụ, bằng tiếng Anh.

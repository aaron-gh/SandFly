## Tập lệnh và nhãn tùy chỉnh {#scripts}

Tập lệnh thay đổi cách SandFly hoạt động trong một ứng dụng hoặc trong mọi ứng dụng, hoặc thêm lệnh vào SandFly. Tập lệnh có thể gắn nhãn lại hoặc ẩn mục, thay đổi nội dung SandFly đọc, thêm thao tác, cử chỉ và phím tắt, và chạy các bước khi có sự kiện trên màn hình. Bạn có thể cài đặt tập lệnh do người khác viết, hoặc tự tạo tập lệnh trong trình tạo tập lệnh mà không cần viết mã.

Nhãn tùy chỉnh là tên bạn đặt cho một mục không có tên hoặc có tên sai, chẳng hạn như một nút chưa được gắn nhãn.

Tập lệnh chỉ chạy trên điện thoại và máy tính bảng. Trên đồng hồ và TV, SandFly đọc “Thiết bị này không hỗ trợ tập lệnh”.

Để viết tập lệnh bằng Lua, xem [](#api-scripting).

### Tập lệnh {#scripts-overview}

**Tập lệnh** trong phần cài đặt SandFly liệt kê các tập lệnh đã cài đặt theo hai nhóm:

- **Tập lệnh ứng dụng**: các tập lệnh chạy trong những ứng dụng mà tập lệnh nêu tên.
- **Trình bổ trợ chung**: các tập lệnh chạy trong mọi ứng dụng.

Mỗi tập lệnh cho biết tập lệnh đang bật hay không, chạy ở đâu và phiên bản. Chọn một tập lệnh để mở trang của tập lệnh đó. Xem [](#scripts-manage).

Màn hình **Tập lệnh** còn có:

- **Tắt tất cả tập lệnh**: dừng mọi tập lệnh. Các tập lệnh vẫn được cài đặt và giữ nút chuyển riêng.
- **Tập lệnh mới**: tạo tập lệnh trong trình tạo tập lệnh. Xem [](#scripts-builder).
- **Tập lệnh mới từ mã**: cài đặt tập lệnh mà bạn nhập dưới dạng mã. Xem [](#scripts-code).
- **Tạo tập lệnh bằng SandFly Pro**: SandFly Pro viết tập lệnh theo nội dung bạn mô tả. Xem [](#scripts-builder-pro).
- **Nhập tập lệnh**: cài đặt một tệp tập lệnh. Xem [](#scripts-install).
- **Thư mục SandFly**: các tập lệnh do người dùng SandFly tải lên. Xem [](#scripts-directory).
- **Nguồn tập lệnh**: liệt kê các nơi tìm tập lệnh. Xem [](#scripts-sources).
- **Tự động cập nhật tập lệnh** và **Kiểm tra bản cập nhật**. Xem [](#scripts-updates).
- **Thêm tập lệnh mẫu**: cài đặt một tập lệnh đọc tên của từng ứng dụng bạn chuyển sang, làm điểm khởi đầu. Mục này hiển thị cho đến khi bạn cài đặt tập lệnh mẫu.

Tập lệnh không thay đổi các màn hình của SandFly, chẳng hạn như phần cài đặt SandFly. Tập lệnh dừng khi màn hình tắt, trừ các tập lệnh bạn cho phép tiếp tục chạy, và khi SandFly bị tạm dừng.

### Cài đặt tập lệnh {#scripts-install}

Tập lệnh là một tệp `.lua` có kích thước tối đa 1 MB, hoặc một tệp `.zip` có kích thước tối đa 5 MB chứa tệp `main.lua`.

Để cài đặt một tệp tập lệnh:

1. Chuyển đến **Tập lệnh** > **Nhập tập lệnh**.
2. Chọn tệp `.lua` hoặc `.zip`.
3. Xem lại hộp thoại cài đặt, rồi chọn **Cài đặt**. Xem [](#scripts-install-dialog).

Bạn cũng có thể mở hoặc chia sẻ một tệp tập lệnh, hoặc một đường liên kết `https` đến tệp đó, bằng **Cài đặt tập lệnh SandFly**, chẳng hạn như từ một ứng dụng nhắn tin, một trình quản lý tệp hoặc mục tải xuống của trình duyệt. Với đường liên kết do ứng dụng khác gửi, SandFly hiển thị địa chỉ và chỉ tải tập lệnh xuống sau khi bạn chọn **Tải xuống**. Đường liên kết đến toàn bộ kho lưu trữ không dùng được: mở tập lệnh trong kho lưu trữ, rồi chia sẻ đường liên kết của tập lệnh đó.

#### Tìm tập lệnh trong nguồn tập lệnh {#scripts-sources}

Nguồn tập lệnh là một kho lưu trữ tập lệnh công khai trên GitHub, GitLab, Codeberg, Gitea hoặc Bitbucket. **Tập lệnh** > **Nguồn tập lệnh** liệt kê các nguồn. Kho lưu trữ tập lệnh SandFly có trong danh sách theo mặc định.

Để thêm một nguồn:

1. Chuyển đến **Tập lệnh** > **Nguồn tập lệnh** > **Thêm nguồn**.
2. Nhập địa chỉ của kho lưu trữ, hoặc của một nhánh hay thư mục trong đó, chẳng hạn như `github.com/owner/repository`.
3. Chọn **Thêm**.

Chọn một nguồn để liệt kê các tập lệnh của nguồn đó. Chọn một tập lệnh để tải xuống và mở hộp thoại cài đặt. Nếu không tải được danh sách, chọn **Thử lại**. **Xoá nguồn** xoá nguồn khỏi danh sách; các tập lệnh đã cài đặt từ nguồn đó vẫn được giữ lại.

#### Thư mục SandFly {#scripts-directory}

Thư mục SandFly chứa tập lệnh, chủ đề âm thanh và các mục SandFly như macro do người dùng SandFly tải lên; về các mục, xem [](#profiles-item-directory). **Tập lệnh** > **Thư mục SandFly** liệt kê các tập lệnh trong thư mục, kèm phiên bản, SandFly đã ký hay chưa, người tải lên, danh mục, điểm xếp hạng và nội dung mô tả. **Tìm kiếm** tìm tập lệnh theo tên, tác giả hoặc người tải lên. **Danh mục** liệt kê các tập lệnh của một danh mục, hoặc các tập lệnh không có danh mục. **Sắp xếp theo** sắp xếp danh sách: **Tên, từ A đến Z**, **Tên, từ Z đến A**, **Thêm mới nhất**, **Cập nhật gần đây**, **Xếp hạng cao nhất** hoặc **Tải xuống nhiều nhất**; thứ tự này áp dụng cho mọi danh sách trong thư mục. **Hiển thị thêm** tải 50 mục tiếp theo.

Chọn một tập lệnh, rồi chọn:

- **Cài đặt**: tải tập lệnh xuống và mở hộp thoại cài đặt.
- **Bài đánh giá**: liệt kê các bài đánh giá của tập lệnh; xem [](#scripts-directory-reviews).
- **Báo cáo**: gửi lý do đến nhà phát triển SandFly, chẳng hạn như phần mềm độc hại hoặc nội dung không phù hợp với thư mục.

Để tải một tập lệnh lên, mở trang của tập lệnh trong **Tập lệnh** và chọn **Tải lên thư mục SandFly**. Việc tải lên cần có tài khoản SandFly; nếu chưa đăng nhập, SandFly yêu cầu bạn đăng nhập trước. Xem [](#sandfly-account).

Trước mỗi lần tải lên, SandFly hiển thị thông báo về quyền phân phối. Chỉ tải lên nội dung bạn tạo, hoặc nội dung bạn được phép chia sẻ. Để tải lên, chọn **Đồng ý và tải lên**. Bản tải lên chứa tệp mà SandFly liệt kê là không thuộc sở hữu của người tải lên, chẳng hạn như âm thanh của một trình đọc màn hình khác, sẽ bị từ chối và tài khoản sẽ nhận một cảnh báo.

Tập lệnh được xác định bằng `id` trong tệp kê khai. Tài khoản đầu tiên tải lên một `id` sở hữu `id` đó; chỉ tài khoản đó mới có thể tải lên phiên bản mới hơn. Mỗi lần tải lên cần có `version` cao hơn các phiên bản trước. Bản tải lên giống với một tập lệnh đã có trong thư mục sẽ bị từ chối, ngay cả khi có `id` hoặc tên khác.

Sau khi tải lên một mục không có danh mục, chọn **Chọn danh mục** để xếp mục đó vào một danh mục. Nhà phát triển SandFly quản lý danh sách danh mục và có thể chuyển một bản tải lên sang danh mục khác. Phiên bản mới giữ danh mục của phiên bản trước.

Trong **Bản tải lên**, **Tài khoản SandFly** dùng để đăng nhập, đổi tên hiển thị trên bản tải lên hoặc đăng xuất. **Bản tải lên của bạn** liệt kê những gì bạn đã tải lên, kèm danh mục, số lượt tải xuống và điểm xếp hạng; chọn một mục, rồi chọn **Bài đánh giá** để đọc các bài đánh giá, **Danh mục** để đổi danh mục, hoặc **Xoá** để xoá mục đó khỏi thư mục. Các bản đã cài đặt vẫn được giữ lại. **Thông báo về bài đánh giá** liệt kê thông báo của tài khoản đang đăng nhập; xem [](#scripts-directory-reviews).

Nhà phát triển SandFly có thể ký tập lệnh trong thư mục, xoá bản tải lên và cấm tài khoản tải lên. Tài khoản bị cấm vẫn dùng được cho **Đồng bộ hoá cài đặt**. Phiên bản mới của một tập lệnh chưa được ký cho đến khi nhà phát triển SandFly ký. Xem [](#scripts-updates).

Khi nhà phát triển SandFly xoá, khôi phục, ký hoặc huỷ chữ ký bản tải lên của bạn, bạn nhận được email tại địa chỉ của tài khoản SandFly. **Bản tải lên của bạn** hiển thị lý do xoá.

#### Đánh giá trong thư mục SandFly {#scripts-directory-reviews}

Mọi tập lệnh, chủ đề âm thanh và mục trong thư mục SandFly đều có thể được xếp hạng từ 1 đến 5 sao và đánh giá. Các danh sách hiển thị điểm xếp hạng trung bình và số bài đánh giá của mỗi bản tải lên. **Bài đánh giá** liệt kê các bài đánh giá của một bản tải lên, mới nhất trước, mỗi bài kèm điểm xếp hạng, tác giả, ngày, phiên bản được đánh giá và phản hồi của người tải lên.

- **Viết bài đánh giá**: chọn **Xếp hạng** và nhập **Nội dung đánh giá**, có thể để trống. Bài đánh giá cần có tài khoản SandFly; mỗi tài khoản chỉ có một bài đánh giá cho mỗi bản tải lên. Bạn không thể đánh giá bản do chính mình tải lên. Sau khi viết, **Bài đánh giá của bạn** được liệt kê đầu tiên.
- Chọn một bài đánh giá để mở. Chọn lại bài đánh giá để dùng **Chỉnh sửa bài đánh giá** và **Xoá bài đánh giá** (bài của bạn), **Phản hồi** (người tải lên mục đó), hoặc **Báo cáo**. Trong mục **Phản hồi**, người tải lên chỉnh sửa hoặc xoá phản hồi của mình, còn người khác báo cáo phản hồi đó.
- Mọi lần chỉnh sửa đều được lưu. **Các bản sửa đổi bài đánh giá** và **Các bản sửa đổi phản hồi** liệt kê mọi phiên bản của một bài đánh giá hoặc phản hồi, kèm ngày và điểm xếp hạng; các phiên bản do nhà phát triển SandFly viết có ghi **SandFly đã chỉnh sửa**.
- Khi bạn xoá bài đánh giá hoặc phản hồi, các phiên bản trước của bài đó cũng bị xoá. Phản hồi của một bài đánh giá đã xoá cũng bị xoá theo.

Nhà phát triển SandFly có thể chỉnh sửa và xoá bài đánh giá và phản hồi, cũng như xoá các phiên bản trước của chúng. Bài đánh giá hoặc phản hồi bị SandFly xoá hiển thị với tác giả là **SandFly đã xoá** kèm lý do, và không thể chỉnh sửa hoặc viết lại.

**Thông báo về bài đánh giá**, trong **Bản tải lên**, liệt kê:

- bài đánh giá mới và đã chỉnh sửa về bản tải lên của bạn;
- phản hồi mới và đã chỉnh sửa cho bài đánh giá của bạn;
- các thay đổi nhà phát triển SandFly đã thực hiện với bài đánh giá và phản hồi của bạn, kèm lý do.

Chọn một thông báo để mở bài đánh giá. Khi SandFly đang bật và có tài khoản đăng nhập, SandFly kiểm tra thông báo mới mỗi giờ và hiển thị từng thông báo dưới dạng thông báo Android trong kênh **Thư mục SandFly**; nếu có hơn 5 thông báo cùng lúc, chúng được hiển thị thành một thông báo. Các thông báo có trước khi tài khoản đăng nhập trên điện thoại này được liệt kê nhưng không hiển thị. Mở **Thông báo về bài đánh giá** sẽ đánh dấu các thông báo là đã đọc.

#### Xem lại tập lệnh trước khi cài đặt {#scripts-install-dialog}

Trước khi SandFly cài đặt tập lệnh, hộp thoại cài đặt hiển thị:

- Nguồn gốc của tập lệnh: một tệp, một đường liên kết, một nguồn tập lệnh, thư mục SandFly, hoặc **Đi kèm với SandFly.**
- SandFly đã ký tập lệnh hay chưa. SandFly ký các tập lệnh trong kho lưu trữ của chính SandFly, và các tập lệnh trong thư mục SandFly mà nhà phát triển SandFly đã kiểm tra. Tập lệnh đã ký hiển thị **Đã được SandFly ký.** bất kể nguồn gốc. Các tập lệnh khác hiển thị **Chưa được SandFly ký.** Tập lệnh đã ký nhưng bị thay đổi sau khi ký sẽ cho biết chữ ký không khớp. Tác giả ghi trong tập lệnh là do người viết tự ghi; chỉ chữ ký mới cho biết tập lệnh đến từ SandFly.
- **Tập lệnh này có thể:** các quyền tập lệnh cần. Các quyền được đánh dấu “Chỉ cho phép đối với tập lệnh đáng tin cậy” cho phép tập lệnh truy cập dữ liệu nhạy cảm hoặc toàn bộ SandFly. Xem [](#scripts-permissions).
- **Tập lệnh này thêm:** các lệnh tập lệnh thêm vào, kèm cử chỉ, phím, mục trình đơn SandFly và chế độ điều khiển chức năng đọc.

Nếu tập lệnh được tạo cho một phiên bản SandFly khác, hộp thoại cho biết một số phần có thể không hoạt động, và nút có tên **Vẫn cài đặt**.

Nhập một tập lệnh đã cài đặt sẽ cập nhật tập lệnh đó và giữ dữ liệu cũng như chế độ cài đặt của tập lệnh. Hộp thoại cho biết phiên bản bị thay thế, liệt kê các quyền mới và cảnh báo khi phiên bản mới có tác giả khác.

### Cập nhật tập lệnh {#scripts-updates}

Khi **Tự động cập nhật tập lệnh** đang bật, SandFly kiểm tra phiên bản mới hơn của các tập lệnh đã cài đặt trong nguồn của chúng mỗi ngày một lần. Để kiểm tra ngay, chuyển đến **Tập lệnh** > **Kiểm tra bản cập nhật**.

Khi **Tự động cập nhật tập lệnh** đang bật, SandFly cài đặt phiên bản mới hơn mà không hỏi khi phiên bản đó có cùng tác giả, không cần quyền mới, được tạo cho phiên bản SandFly này và đến từ nguồn của tập lệnh. Phiên bản mới hơn từ kho lưu trữ SandFly hoặc thư mục SandFly chỉ được cài đặt mà không hỏi nếu SandFly đã ký, và khi đó có thể có tác giả khác.

Các tập lệnh đã cài đặt từ kho lưu trữ SandFly được cập nhật từ thư mục SandFly khi thư mục có một tập lệnh cùng ID đã được SandFly ký. Các tập lệnh SandFly đã phát hành được người khác duy trì ở đó. **Tự động cập nhật tập lệnh** mặc định bật.

Các phiên bản mới hơn khác được liệt kê trong **Bản cập nhật** trên màn hình **Tập lệnh**. Chọn một phiên bản để mở hộp thoại cài đặt.

### Quản lý tập lệnh đã cài đặt {#scripts-manage}

Chuyển đến **Tập lệnh** và chọn tập lệnh. Trang của tập lệnh có:

- **Bật**: bật hoặc tắt tập lệnh.
- **Tiếp tục chạy khi tắt màn hình**: giữ tập lệnh chạy khi màn hình tắt, chẳng hạn như cho đồng hồ báo giờ bằng lời nói. Chỉ hiển thị với các tập lệnh có tùy chọn này, và tắt khi bạn cài đặt tập lệnh.
- Tên, nội dung mô tả, phiên bản và tác giả của tập lệnh, cùng nơi tập lệnh chạy.
- **Xem mã**: hiển thị tệp `main.lua` của tập lệnh, kèm tệp kê khai. Xem [](#scripts-code).
- **Chỉnh sửa mã**: thay đổi mã của tập lệnh. Không hiển thị với các tập lệnh tạo trong trình tạo tập lệnh. Xem [](#scripts-code).
- **Chỉnh sửa trong trình tạo tập lệnh**, cho tập lệnh tạo trong trình tạo tập lệnh, hoặc **Sao chép vào trình tạo tập lệnh** cho các tập lệnh khác. Xem [](#scripts-builder-manage).
- **Thay đổi bằng SandFly Pro**: hiển thị cho tập lệnh tạo trong trình tạo tập lệnh, khi có SandFly Pro. Xem [](#scripts-builder-pro).
- **Chia sẻ**: gửi tệp tập lệnh đến ứng dụng khác qua trang chia sẻ của Android: một tệp `.lua`, hoặc một tệp `.zip` đối với tập lệnh gồm nhiều tệp. Tệp này được cài đặt bằng **Nhập tập lệnh**.
- **Khả năng tương thích**: hiển thị khi tập lệnh được tạo cho một phiên bản SandFly khác.
- **Mở trang chủ**: mở trang web của tập lệnh, sau khi bạn xác nhận địa chỉ.
- **Cài đặt**: các chế độ cài đặt của tập lệnh, nếu có. Chế độ cài đặt dạng lệnh mở danh sách các lệnh dùng cho cử chỉ, có chức năng tìm kiếm, với các lựa chọn riêng của tập lệnh ở đầu.
- **Quyền**: một nút chuyển cho mỗi quyền tập lệnh cần. Xem [](#scripts-permissions).
- **Lệnh**: các lệnh của tập lệnh, kèm cử chỉ và phím. Xem [](#scripts-commands).
- **Chạy sớm hơn** và **Chạy muộn hơn**: thứ tự của các tập lệnh thay đổi cùng một lời nói. Tập lệnh ứng dụng chạy trước.
- **Nhật ký**: đầu ra và lỗi của tập lệnh từ khi SandFly khởi động. Xem [](#scripts-log).
- **Xoá dữ liệu đã lưu**: xoá dữ liệu tập lệnh đã lưu, sau khi bạn xác nhận.
- **Xoá**: xoá tập lệnh, cùng mã, dữ liệu và chế độ cài đặt, sau khi bạn xác nhận.

#### Xem và chỉnh sửa mã của tập lệnh {#scripts-code}

**Xem mã**, trên trang của một tập lệnh, hiển thị tệp `main.lua` của tập lệnh, với tệp kê khai ở đầu, dưới dạng văn bản mà bạn có thể đọc theo dòng, từ và ký tự, và chọn.

**Chỉnh sửa mã**, trên trang của một tập lệnh không tạo trong trình tạo tập lệnh, mở cùng tệp đó trong một trường văn bản. **Lưu** kiểm tra mã giống như **Nhập tập lệnh** kiểm tra một tệp tập lệnh và thay thế mã của tập lệnh đã cài đặt. Tập lệnh giữ nút chuyển, quyền, cử chỉ, phím, chế độ cài đặt và dữ liệu đã lưu, rồi chạy lại với mã mới. `id` trong tệp kê khai phải giữ nguyên. Nếu mã yêu cầu những quyền mà tập lệnh trước đó không yêu cầu, hộp thoại cài đặt liệt kê các quyền đó trước. Xem [](#scripts-install-dialog). Các tệp khác của tập lệnh từ tệp `.zip` được giữ nguyên.

**Tập lệnh mới từ mã**, trên màn hình **Tập lệnh**, mở một trường văn bản trống. Nhập toàn bộ tệp `main.lua`, với `local manifest = { ... }` trước mã, rồi chọn **Lưu**. SandFly kiểm tra mã giống như kiểm tra một tệp tập lệnh và hiển thị hộp thoại cài đặt. Tệp kê khai có `id` của một tập lệnh đã cài đặt sẽ cập nhật tập lệnh đó.

Nếu không cài đặt được mã, **Chưa lưu tập lệnh** hiển thị lý do, và mã vẫn mở để bạn thay đổi. Nếu bạn quay lại khi có thay đổi chưa lưu, **Bỏ thay đổi?** mở ra: chọn **Bỏ thay đổi** hoặc **Tiếp tục chỉnh sửa**.

Khi **Tự động cập nhật tập lệnh** đang bật, phiên bản mới hơn từ nguồn của tập lệnh sẽ thay thế mã đã thay đổi bằng **Chỉnh sửa mã**. Xem [](#scripts-updates).

Để viết tập lệnh, xem [](#api-scripting).

#### Quyền của tập lệnh {#scripts-permissions}

Tập lệnh chỉ có thể dùng các quyền được liệt kê trong tập lệnh. Trên trang của một tập lệnh, trong **Quyền**, bạn có thể tắt từng quyền. Khi tắt một quyền, các phần của tập lệnh cần quyền đó sẽ dừng.

Các quyền:

- **Đọc màn hình**
- **Nhấp, cuộn, nhập và di chuyển tiêu điểm**
- **Nghe và thay đổi lời nói của SandFly**
- **Đọc trường mật khẩu**: quyền này cũng bao gồm mật khẩu đã sao chép mà ứng dụng đánh dấu là nhạy cảm. Khi không có quyền này, macro của tập lệnh dừng ở bước dùng `{clipboard}` hoặc kiểm tra khay nhớ tạm khi SandFly tìm thấy mật khẩu như vậy ở đó. Với tập lệnh được tạo trong trình tạo tập lệnh, thêm quyền này trong **Mã** > **Quyền bổ sung**.
- **Thêm cử chỉ, phím, mục trình đơn và chế độ điều khiển chức năng đọc, cũng như chạy các lệnh của SandFly**
- **Sử dụng Internet**
- **Đọc và thay đổi bảng nhớ tạm**
- **Quay lại hoặc về màn hình chính, mở thông báo, liệt kê và mở ứng dụng, mở phần cài đặt và đường liên kết, gửi intent đến ứng dụng, thay đổi âm lượng, chế độ chuông và các cài đặt thiết bị như Wi-Fi và đèn pin, điều khiển nội dung nghe nhìn, đặt bộ hẹn giờ và báo thức, bắt đầu cuộc gọi và tin nhắn**
- **Đọc và thay đổi thông báo được đọc to**
- **Xem mọi hoạt động trong mọi ứng dụng, kể cả nội dung nhập**
- **Hiện hộp thoại trên mọi ứng dụng**: tập lệnh cũng có thể mở cửa sổ riêng, với tên của tập lệnh trong danh sách ứng dụng gần đây.
- **Đọc, thay đổi và xóa tệp trong bộ nhớ dùng chung**: lần đầu bạn dùng một phần của tập lệnh cần quyền này, một hộp thoại hiển thị “Tập lệnh này cần “Quyền truy cập vào tất cả tệp” cho SandFly.” Chọn **Mở phần cài đặt**, rồi bật Quyền truy cập vào tất cả tệp cho SandFly trong phần cài đặt Android. Các tập lệnh chạy mã Java cũng nhận quyền truy cập này, và hộp thoại liệt kê các tập lệnh đó. Thư mục của các ứng dụng không được tính. Cần Android 11 trở lên.
- **Chạy mã Java với toàn bộ quyền truy cập của SandFly, trong mọi ứng dụng**: không quyền nào khác giới hạn tập lệnh có quyền này.

Chỉ cho phép các quyền về Internet, bảng nhớ tạm, mật khẩu, thao tác hệ thống, thông báo, mọi hoạt động, hộp thoại, bộ nhớ dùng chung và mã Java đối với tập lệnh của những người bạn tin tưởng.

#### Lệnh của tập lệnh {#scripts-commands}

Tập lệnh có thể thêm lệnh, mà bạn có thể chạy bằng cử chỉ, phím tắt, trình đơn SandFly hoặc chế độ điều khiển chức năng đọc. Lệnh của các tập lệnh đã cài đặt cũng có trong nhóm **Tập lệnh** của **Lệnh**, nơi bạn có thể gán chúng như các lệnh khác. Xem [](#commands). Các danh sách lệnh, chẳng hạn như danh sách cho một cử chỉ, **Cử chỉ trong ứng dụng**, phím tắt, trình đơn, macro và lệnh thoại, hiển thị các tập lệnh trong **Tập lệnh**, mỗi tập lệnh kèm các lệnh của nó. Ở những nơi khác, chẳng hạn như trong lệnh mà một cử chỉ chạy và trong kết quả tìm kiếm, lệnh của tập lệnh có tên dạng “Tên tập lệnh: lệnh”.

Tập lệnh cũng có thể thêm chế độ điều khiển chức năng đọc liệt kê các thao tác cho mục đang có tiêu điểm, chẳng hạn như các nút điều khiển phát cho tin nhắn thoại. **Chế độ điều khiển chức năng đọc** liệt kê các chế độ này trong **Tập lệnh**, nơi bạn có thể thêm, xoá và di chuyển chúng. Xem [](#commands-reading-control-groups).

Để thay đổi cử chỉ và phím của một lệnh tập lệnh:

1. Chuyển đến **Tập lệnh**, chọn tập lệnh, rồi chọn lệnh trong **Lệnh**.
2. Chọn một trong các mục sau:
   - Một cử chỉ hoặc phím trong danh sách: **Tắt** giữ lệnh SandFly của cử chỉ hoặc phím đó. **Xoá** xoá cử chỉ hoặc phím khỏi lệnh.
   - **Thực hiện cử chỉ hoặc nhấn phím**: gán cử chỉ tiếp theo bạn thực hiện, hoặc các phím bạn nhấn cùng phím bổ trợ SandFly.
   - **Chọn cử chỉ**: liệt kê các cử chỉ.
   - **Nhập phím**: nhập các phím như `sf+shift+n`, `sf+t`, `s` hoặc `shift+n`.
   - **Khôi phục mặc định**: khôi phục cử chỉ và phím của tập lệnh. Hiển thị sau khi bạn thay đổi chúng.

Khi tập lệnh chạy, phím của tập lệnh được ưu tiên hơn phím của SandFly, và cử chỉ của tập lệnh được ưu tiên hơn cử chỉ của SandFly theo thứ tự trong **Cử chỉ** > **Thứ tự cử chỉ**; xem [](#gestures-order). Một số tập lệnh chỉ tải khi chạy một lệnh; lệnh của các tập lệnh đó chỉ có trong **Lệnh**. Nếu bạn chạy lệnh của một tập lệnh không chạy trên màn hình hiện tại, SandFly đọc “Tập lệnh không chạy trên màn hình này”.

#### Nhật ký và lỗi của tập lệnh {#scripts-log}

**Nhật ký**, trên trang của một tập lệnh, liệt kê đầu ra và lỗi của tập lệnh từ khi SandFly khởi động, kèm thời gian của từng mục. **Sao chép nhật ký** sao chép nhật ký, chẳng hạn như để gửi cho tác giả tập lệnh. **Xoá nhật ký** xoá nội dung nhật ký.

Tập lệnh gặp lỗi lặp lại sẽ bị tắt, và SandFly đọc “Đã tắt <tên> sau nhiều lần gặp lỗi. Hãy xem nhật ký của tập lệnh này trong mục Tập lệnh.”

### Tắt tập lệnh {#scripts-turn-off}

- Để tắt một tập lệnh, tắt **Bật** trên trang của tập lệnh đó.
- Để tắt mọi tập lệnh, bật **Tập lệnh** > **Tắt tất cả tập lệnh**. Mỗi tập lệnh giữ nút chuyển riêng cho lần bạn bật lại tập lệnh.

Lệnh **Bật hoặc tắt tất cả tập lệnh**, trong nhóm lệnh **SandFly**, có tác dụng giống **Tắt tất cả tập lệnh**, và đọc “Đã tắt tập lệnh” hoặc “Đã bật tập lệnh”. Dùng lệnh này nếu một tập lệnh khiến bạn không dùng được một ứng dụng. Xem [](#commands).

### Tạo tập lệnh {#scripts-builder}

Trình tạo tập lệnh tạo tập lệnh mà không cần mã. Để bắt đầu:

1. Chuyển đến **Tập lệnh** > **Tập lệnh mới**.
2. Nhập tên, rồi chọn **OK**.

Trình tạo tập lệnh mở ra. Mỗi thay đổi được lưu và áp dụng ngay. Các phần của tập lệnh được chia thành nhóm trên màn hình:

- **Tên**: tên của tập lệnh.
- **Ứng dụng**: các ứng dụng mà tập lệnh chạy trong đó. Khi không có ứng dụng nào, tập lệnh chạy trong **Mọi ứng dụng**. **Thêm ứng dụng** thêm một ứng dụng; mỗi ứng dụng có thể được giới hạn bằng **Chỉ trong hoạt động** hoặc **Chỉ trong cửa sổ**.
- **Quy tắc**: thay đổi mục. Xem [](#scripts-builder-rules).
- **Chế độ điều khiển chức năng đọc**: các chế độ điều khiển chức năng đọc di chuyển giữa các mục cùng loại. **Thêm chế độ điều khiển chức năng đọc** thêm một chế độ, kèm mục mà chế độ đó di chuyển đến.
- **Lệnh**: các bước chạy từ cử chỉ, phím, trình đơn SandFly hoặc chế độ điều khiển chức năng đọc. Xem [](#scripts-builder-commands).
- **Trình kích hoạt**: các bước tự chạy. Xem [](#scripts-builder-triggers).
- **Thay đổi lời nói**: thay đổi nội dung SandFly đọc. Xem [](#scripts-builder-speech).
- **Cài đặt**, **Giới thiệu** và **Mã**. Xem [](#scripts-builder-settings).
- **Tập lệnh**: **Xuất tập lệnh** và **Nhân bản tập lệnh**. Xem [](#scripts-builder-manage).

**Trang tập lệnh** mở trang của tập lệnh, với nút chuyển, quyền và nhật ký. Phần chưa hoàn tất cho biết những gì còn thiếu, chẳng hạn như “Không dùng: đặt mục”, và không được đưa vào tập lệnh cho đến khi hoàn tất.

#### Quy tắc {#scripts-builder-rules}

Quy tắc nêu tên một mục và thay đổi mục đó. Chọn **Thêm quy tắc** để thêm quy tắc.

**Mục** nêu tên các mục mà quy tắc áp dụng, với các tiêu chí giống như macro: văn bản với **Khớp trong** và **Biểu thức chính quy**, loại mục, **Văn bản chính xác**, **ID tài nguyên**, **ID tài nguyên mục mẹ**, **Tên lớp**, **Vai trò**, **Trạng thái**, **Bên trong một mục** và **Có mục bên trong**. Xem [](#macros). **Dùng mục đã kiểm tra** điền các tiêu chí này từ mục hiển thị gần đây nhất bằng **Kiểm tra mục đang có tiêu điểm** hoặc **Sao chép chi tiết mục**. Xem [](#scripts-inspect).

**Thay đổi** đặt những gì quy tắc thực hiện với mục:

- **Nhãn**, **Đọc thay thế**, **Gợi ý sử dụng**, **Trạng thái**, **Vai trò** và **Tiêu đề**.
- **Ẩn**: **Ẩn mục**, hoặc **Ẩn mục và các mục bên trong**.
- **Không đọc thay đổi**: SandFly không đọc các thay đổi của mục, hoặc cả của các mục bên trong.
- **Đọc như một mục**: đọc mục và các mục bên trong như một mục.
- **Thứ tự đọc**: **Đọc trước một mục** hoặc **Đọc sau một mục**.
- **Mục kích hoạt khi nhấn đúp** là một mục khác, **Nhấc ngón tay để kích hoạt**, **Nhấn và giữ sau (ms)** và **Nhấn trên màn hình để kích hoạt**.
- **Thay đổi lời nói**: xoá, thay thế hoặc sắp xếp lại nội dung SandFly đọc cho mục. Xem [](#scripts-builder-speech).
- **Sắp xếp nội dung được đọc**: chọn các phần SandFly đọc cho mục, theo thứ tự. **Thêm phần** thêm một văn bản của mục, văn bản riêng của mục, hoặc một mục bên trong.

**Thao tác** thêm mục vào trình đơn Thao tác của mục. **Thêm thao tác** chọn **Chức năng**: **Nhấp vào một mục**, **Nhấn giữ một mục**, **Đặt tiêu điểm vào một mục**, **Cuộn một mục về phía trước**, **Cuộn một mục về phía sau**, **Đọc văn bản** hoặc **Đọc văn bản của một mục**, và thao tác nằm trước hay sau các thao tác của ứng dụng. **Các nút bên trong làm thao tác** biến các nút bên trong mục thành thao tác của mục, với **Các nút cần bỏ qua**.

Để ghi một thao tác:

1. Trong **Thao tác**, chọn **Ghi một thao tác**. Ứng dụng của tập lệnh mở ra.
2. Nhấn hoặc nhấn giữ mục mà quy tắc nêu tên, rồi từng mục sau đó, chẳng hạn như các mục của một trình đơn mở ra, bằng SandFly hoặc bằng cách chạm. Các lệnh trong **Thao tác trên hệ thống** mà bạn chạy bằng cử chỉ, phím hoặc trình đơn SandFly, chẳng hạn như **Cài đặt nhanh**, **Thông báo**, **Quay lại** và **Màn hình chính**, cũng là các bước.
3. Mở thông báo **Đang ghi thao tác**.
4. Chọn **Lưu**, hoặc **Ghi lại lần nữa**.

Các lần nhấn và lệnh trước lần nhấn vào mục của quy tắc không được ghi; khi mục của quy tắc không được nhấn, quá trình ghi kết thúc với **Chưa ghi bước nào**. Khi mục của quy tắc có trên màn hình nhưng không nhấn được, chẳng hạn như một biểu tượng trên thanh trạng thái, quá trình ghi bắt đầu từ lệnh hoặc lần nhấn đầu tiên. Các lần nhấn trong SandFly, giao diện người dùng hệ thống và ứng dụng màn hình chính cũng không được ghi, trừ khi mục của quy tắc nằm trong một trong số đó, và lần nhấn vào thông báo **Đang ghi thao tác** không bao giờ được ghi. Các lần nhấn trong giao diện người dùng hệ thống được ghi sau một lệnh mở ngăn thông báo hoặc Cài đặt nhanh, nên một thao tác có thể mở Cài đặt nhanh và nhấn vào một ô. Các lần nhấn trong ứng dụng khác, chẳng hạn như trang chia sẻ, được ghi. Lần nhấn vào một mục không có ID hoặc nhãn không được ghi, vì thao tác không thể tìm lại mục đó; khi đó, các bước đã ghi kết thúc bằng một ghi chú. Các lệnh mở ngăn thông báo, Cài đặt nhanh, ứng dụng gần đây hoặc tất cả ứng dụng ở cuối quá trình ghi không được giữ, vì đó là cách kết thúc quá trình ghi, và **Quay lại** chạy ngay trước khi quá trình ghi kết thúc cũng vậy. Trước khi quá trình ghi bắt đầu, các lệnh chạy trên màn hình SandFly, chẳng hạn như **Màn hình chính** để rời khỏi SandFly, không bắt đầu quá trình ghi, trừ các lệnh mở ngăn thông báo hoặc Cài đặt nhanh. **Khởi động lại điện thoại**, **Tắt điện thoại** và các thao tác hệ thống mở một cửa sổ SandFly không được ghi.

Khi một thao tác chạy, mỗi bước chờ mục của bước đó tối đa 2 giây, và một bước sau một lệnh chờ tối đa 3 giây. Một bước nhấn vào mục nằm bên trong mục của quy tắc sẽ tìm trên toàn màn hình khi mục của quy tắc không còn nữa, như sau một bước đã mở màn hình khác. Khi một bước không tìm thấy mục, thao tác dừng và phát một âm thanh, Quay lại đóng những gì các bước trước đã mở, và nhật ký của tập lệnh nêu tên bước đó.

Khi quy tắc nêu tên mục bạn đã kiểm tra, nhóm **Mục đã kiểm tra** có **Đọc như một mục, với các nút của mục làm thao tác** và **Chọn nội dung được đọc**, liệt kê các phần SandFly đọc cho mục: các phần bỏ chọn bị xoá khỏi mọi mục tương tự. **Quy tắc cho** chọn quy tắc nêu tên **Mỗi hàng giống hàng chứa mục này** hay **Mỗi mục giống mục đã kiểm tra**.

**Nhân bản quy tắc** sao chép quy tắc trong cùng tập lệnh, **Sao chép quy tắc vào tập lệnh** sao chép quy tắc sang một tập lệnh đã tạo khác, và **Xoá quy tắc** xoá quy tắc.

#### Lệnh {#scripts-builder-commands}

**Thêm lệnh** thêm một lệnh có tiêu đề. Trên màn hình của một lệnh:

- **Các bước**: các bước lệnh chạy, tạo trong cùng trình chỉnh sửa với các bước của macro. Xem [](#macros).
- **Cử chỉ và phím tắt**: gán lệnh trên điện thoại này. Xem [](#scripts-commands).
- **Mặc định khi chia sẻ**: cử chỉ, phím, **Trong trình đơn SandFly** và **Dưới dạng chế độ điều khiển chức năng đọc** mà lệnh có ở nơi tập lệnh được cài đặt. **Thực hiện cử chỉ**, ở đầu danh sách **Cử chỉ**, chọn cử chỉ bạn thực hiện; xem [](#gestures-perform).
- **Đổi tên** và **Xoá**.

#### Trình kích hoạt {#scripts-builder-triggers}

**Thêm trình kích hoạt** thêm các bước tự chạy:

- **Khi tiêu điểm chuyển đến một mục**
- **Khi ứng dụng mở** và **Khi ứng dụng đóng**
- **Khi một cửa sổ thay đổi**
- **Khi thông báo bằng lời nói chứa văn bản** và **Khi thông báo chứa văn bản**
- **Khi văn bản thay đổi**, **Khi màn hình thay đổi**, **Khi một danh sách cuộn**, **Khi con trỏ di chuyển**, **Khi một mục được nhấp**, **Khi một mục được nhấn giữ** và **Khi một trường chỉnh sửa nhận tiêu điểm nhập**, cho mọi mục hoặc một mục
- **Sau mỗi số phút nhất định** và **Hằng ngày vào một thời điểm**
- **Khi nhấn một chế độ cài đặt dạng nút**
- **Khi một thiết bị âm thanh kết nối** và **Khi một thiết bị âm thanh ngắt kết nối**, với **Tên thiết bị**, một văn bản có trong tên của thiết bị, hoặc để trống cho mọi thiết bị. Các bước có các giá trị `{audio.device}`, `{audio.type}` và `{audio.connected}`, như trong [](#macros-audio-devices).

Trình kích hoạt theo thời gian và trình kích hoạt thiết bị âm thanh chỉ chạy khi tập lệnh đang chạy. Để chạy các trình kích hoạt này khi tắt màn hình, bật **Tiếp tục chạy khi tắt màn hình** trong **Giới thiệu**, rồi trên trang của tập lệnh.

Trình kích hoạt không chạy khi một macro đang chạy, chẳng hạn như một lệnh có bước đầu tiên đã mở cửa sổ hoặc di chuyển tiêu điểm. Lệnh hoặc chế độ cài đặt dạng nút dừng macro đang chạy.

#### Thay đổi lời nói {#scripts-builder-speech}

**Thêm thay đổi lời nói** thay đổi nội dung SandFly đọc. **Lời nói được thay đổi** chọn **Lời nói cho một mục**, **Thông báo**, có thể chỉ của một **Ứng dụng**, **Thông báo bằng lời nói** hoặc **Mọi lời nói**, với **Chứa văn bản (để trống: mọi văn bản)**.

**Chỉnh sửa** áp dụng các thay đổi sau theo thứ tự: **Xoá văn bản**, **Thay văn bản**, **Xoá phần lặp lại**, **Xoá phần có văn bản**, **Giữ các phần đầu**, **Nói thay thế**, **Nói trước**, **Nói sau** và **Không nói gì**. Các phần là những đoạn nằm giữa các dấu phẩy. Trong **Nói thay thế**, **Nói trước** và **Nói sau**, `{text}` là nội dung SandFly sẽ đọc. **Xem trước trên mục đã kiểm tra** hiển thị kết quả cho mục bạn kiểm tra gần đây nhất.

#### Cài đặt, Giới thiệu và Mã {#scripts-builder-settings}

- **Cài đặt** > **Thêm chế độ cài đặt**: thêm **Nút chuyển**, **Danh sách**, **Văn bản**, **Số**, **Nút** hoặc **Lệnh** vào trang của tập lệnh. Các bước dùng giá trị của một chế độ cài đặt, và một nút chạy một trình kích hoạt. Chế độ cài đặt dạng lệnh cho phép người dùng chọn một lệnh SandFly như khi chọn cho cử chỉ, với các tùy chọn riêng của chế độ cài đặt ở đầu; **Mã Lua** có thể chạy lệnh đó bằng `sf.commands.run`.
- **Giới thiệu**: **Mô tả**, **Phiên bản**, **Trang chủ**, **Chỉ tải khi chạy lệnh** và **Tiếp tục chạy khi tắt màn hình**.
- **Mã**: **Mã Lua** được thêm vào cuối tập lệnh, SandFly kiểm tra lỗi trước khi lưu, và **Quyền bổ sung** mà mã cần.

#### Xuất, nhân bản và sao chép tập lệnh {#scripts-builder-manage}

- **Xuất tập lệnh**, trong trình tạo tập lệnh, lưu tập lệnh dưới dạng tệp `.zip`. **Nhập tập lệnh** cài đặt tệp đó, và tập lệnh vẫn có thể thay đổi trong trình tạo tập lệnh.
- **Nhân bản tập lệnh** tạo một bản sao của tập lệnh.
- **Sao chép vào trình tạo tập lệnh**, trên trang của một tập lệnh không tạo trong trình tạo tập lệnh, tạo một bản sao mà bạn có thể thay đổi trong trình tạo tập lệnh.
- **Chỉnh sửa trong trình tạo tập lệnh**, trên trang của một tập lệnh đã tạo, mở tập lệnh trong trình tạo tập lệnh.

#### Tạo tập lệnh bằng SandFly Pro {#scripts-builder-pro}

Khi có SandFly Pro, **Tạo tập lệnh bằng SandFly Pro**, trên màn hình **Tập lệnh**, viết tập lệnh theo nội dung bạn mô tả về chức năng của tập lệnh. **Thay đổi bằng SandFly Pro**, trên trang của một tập lệnh đã tạo và trong trình tạo tập lệnh, thay đổi tập lệnh. SandFly Pro đọc màn hình đang hiển thị và kiểm thử tập lệnh. Trong thông báo của mình, SandFly Pro hiển thị yêu cầu mở màn hình khác hoặc thử các phần của tập lệnh; chọn **Xong** hoặc **Trả lời** tại đó khi bạn đã thực hiện.

Sau đó, tập lệnh mở trong trình tạo tập lệnh trong **Do SandFly Pro viết**, kèm bản tóm tắt, **Chấp nhận**, **Yêu cầu thay đổi** và **Huỷ**. Cho đến khi bạn chấp nhận, tập lệnh chạy mà không có quyền Internet, quyền bộ nhớ dùng chung và quyền mã Java. Tạo tập lệnh dùng nhiều hạn mức sử dụng hằng tháng của SandFly Pro hơn nhiều so với các tác vụ khác. Xem [](#pro-scripts).

### Kiểm tra mục {#scripts-inspect}

Các lệnh này hiển thị các chi tiết mà tập lệnh và macro dùng để nêu tên mục. Các lệnh nằm trong nhóm lệnh **Chế độ cài đặt cho nhà phát triển**, mặc định chưa được gán, và có thể thêm vào trình đơn SandFly. Xem [](#commands).

- **Kiểm tra mục đang có tiêu điểm**: mở cửa sổ **Chi tiết mục** cho mục có tiêu điểm, với **Văn bản**, **Loại mục**, **Mục bên trong**, **Chi tiết cho tập lệnh**, **Thuộc tính** và **Ứng dụng**. Nhấn đúp vào một dòng để sao chép giá trị của dòng đó. **Sao chép tất cả** sao chép mọi chi tiết. **Thêm quy tắc cho mục này** thêm quy tắc cho mục vào một tập lệnh đã tạo, hoặc vào một tập lệnh mới cho ứng dụng của mục, rồi mở quy tắc đó.
- **Sao chép chi tiết mục**: sao chép cùng các chi tiết đó dưới dạng văn bản, và đọc “Đã sao chép chi tiết mục”.
- **Sao chép cây màn hình**: sao chép mọi mục trên màn hình dưới dạng văn bản, mỗi mục một dòng, và đọc số mục đã sao chép.

SandFly đọc “Không có mục nào có tiêu điểm” khi không có mục để kiểm tra.

### Nhãn tùy chỉnh {#scripts-labels}

Nhãn tùy chỉnh thay thế tên của một mục, chẳng hạn như một nút chưa được gắn nhãn trong ứng dụng. SandFly đọc nhãn mỗi khi đọc mục đó. Bạn có thể gắn nhãn cho các mục có ID tài nguyên trong ứng dụng, và các nút điều khiển chưa được gắn nhãn không có ID tài nguyên.

Nhãn cho một nút điều khiển không có ID tài nguyên được lưu theo vị trí của nút điều khiển: đường dẫn từ mục gần nhất phía trên nút điều khiển có ID tài nguyên, hoặc từ đầu cửa sổ, kèm loại của từng mục trên đường dẫn và vị trí của mục đó giữa các mục cùng loại. Hộp thoại **Thêm nhãn** hiển thị vị trí này. SandFly chỉ đọc nhãn như vậy khi nút điều khiển không có văn bản riêng. Nhãn không còn được đọc khi ứng dụng thay đổi các mục giữa nút điều khiển và mục đó, và được đọc cho một nút điều khiển khác khi ứng dụng thêm hoặc xoá các mục cùng loại trước nút điều khiển, hoặc hiển thị một nút điều khiển khác ở cùng vị trí. Không thể gắn nhãn theo cách này cho các nút điều khiển trong trang web.

#### Thêm hoặc chỉnh sửa nhãn {#scripts-labels-add}

1. Di chuyển tiêu điểm đến mục.
2. Chạy lệnh **Thêm hoặc chỉnh sửa nhãn**, trong nhóm lệnh **Kích hoạt**. Xem [](#commands).
3. Trong hộp thoại **Thêm nhãn** hoặc **Chỉnh sửa nhãn**, nhập nhãn, rồi chọn **OK**.

Để xoá một nhãn, chạy **Thêm hoặc chỉnh sửa nhãn** trên mục, rồi chọn **Xóa nhãn**. SandFly đọc “Không gắn nhãn được” khi không thể gắn nhãn cho mục.

Để gắn nhãn cho mục từ trình đơn SandFly, bật **Thêm hoặc chỉnh sửa nhãn** trong **Trình đơn SandFly**. Mục này mặc định tắt. Khi đó, trình đơn SandFly có **Nhãn** cho các mục có thể gắn nhãn. Khi tiêu điểm nằm trên một mục chưa được gắn nhãn, SandFly thông báo có thể gắn nhãn.

#### Quản lý nhãn tùy chỉnh {#scripts-labels-manage}

**Nhãn tùy chỉnh**, trong phần cài đặt SandFly, liệt kê các ứng dụng có nhãn tùy chỉnh. Chọn một ứng dụng để liệt kê các nhãn của ứng dụng đó, kèm thời gian thay đổi gần đây nhất của từng nhãn. Chọn một nhãn để chỉnh sửa hoặc xoá nhãn đó.

#### Xuất và nhập nhãn tùy chỉnh {#scripts-labels-export}

**Sao lưu và khôi phục** > **Xuất chế độ cài đặt** bao gồm nhãn tùy chỉnh. Xem [](#profiles-export). Để chỉ chia sẻ nhãn, hãy xuất nhãn ra một tệp.

- **Xuất nhãn tùy chỉnh**: lưu mọi nhãn tùy chỉnh vào một tệp và mở trang chia sẻ của Android, nơi bạn chọn nơi gửi hoặc lưu tệp. SandFly đọc “Không có nhãn để xuất. Bạn chưa thêm bất kỳ nhãn nào” khi không có nhãn.
- **Nhập nhãn tùy chỉnh**: đọc một tệp nhãn. Trong hộp thoại **Nhập nhãn tùy chỉnh vào SandFly**, chọn **Ghi đè** để thay nhãn của bạn bằng nhãn trong tệp khi cả hai cùng gắn nhãn cho một mục, hoặc **Bỏ qua** để giữ nhãn của bạn.
- **Khôi phục nhãn đã nhập**: xoá các nhãn đã nhập và khôi phục các nhãn bị thay thế khi nhập. Mục này hiển thị sau khi nhập.

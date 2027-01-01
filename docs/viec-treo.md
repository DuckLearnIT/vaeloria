# Lỗi và việc treo

Chụp ngày 1/1/2027, theo jar 0.4.1. Bản sống là [bảng quản lý](https://claude.ai/artifact/NcqDFMFHamWKGvB5xu8HGm) của Hoa, có thể bạn không mở được. Sửa xong mục nào thì xóa dòng đó trong cùng pull request.

## Lỗi trong mã

| Việc | Phần | Trong mã | Trong thiết kế hoặc lore | Cần làm |
|---|---|---|---|---|
| Phép Hóa Dòng chưa chui qua được khe hẹp | Pháp Sư |  |  | Cho người chơi lọt khe khi đang hóa dòng |
| 8 phép lớn nổ cùng lúc làm FPS giảm khoảng một phần ba | Pháp Sư | Máy thử không có card đồ họa, từ 12 xuống 8 tới 9 FPS |  | Đo lại trên máy của Hoa |
| RAM cao hơn mức đặt ra | Hiệu năng | Khoảng 3,5 GB khi đặt giới hạn 3 GB cho Java | 2,4 GB | Xem lại sau mỗi class mới |
| Phá phép của Vaelen chưa lần nào thành công khi thử | Pháp Sư |  |  | Mod đang sửa trong jar Kiếm Sĩ |
| Đại Kiếm Của Vaelen không lấy được | Vật phẩm | Có món đồ nhưng chỉ nằm trên tay Vaelen |  | Cho rơi, hoặc ghi rõ là đồ trưng bày |
| Mô tả trong mods.toml đã cũ | Jar | Ghi 61 người dân | Hiện có 88 nhân vật | Sửa ở jar tới |

## Chưa ai thử

| Việc | Phần | Trong mã | Trong thiết kế hoặc lore | Cần làm |
|---|---|---|---|---|
| Âm thanh chưa ai nghe | Thế giới | Máy thử không có loa |  | Hoa nghe thử và báo tiếng nào khó chịu |
| FPS trên máy có card đồ họa | Hiệu năng |  |  | Hoa xem FPS ở Bạch Thành và lúc đánh nhau |
| Chơi nhiều người | Thế giới |  |  | Thử hai người cùng một thế giới |
| Chơi liền mạch bằng tay từ đầu tới hết hồi 2 | Nhiệm vụ | Mới đi từng đoạn bằng lệnh và dịch chuyển |  | Một lượt chơi trọn vẹn, nhất là mở đầu bằng Pháp Sư |
| Né, đỡ và tuyệt kỹ đúng nhịp khi đánh thật | Chiến đấu |  |  | Hoa chơi thử, chỉnh cửa sổ thời gian nếu quá khó |
| Độ khó của Vaelen và Thạch Vệ | Quái và boss | Thạch Vệ chưa được đánh tới cùng ở độ khó thường |  | Đánh tới cùng ở đúng cấp |
| Hươu Gai, Cóc Bùn và Ưng Cánh Sắt chưa đánh thật | Quái và boss |  |  | Đánh ở chế độ sinh tồn |
| Phần lớn phép mới đo bằng lệnh | Pháp Sư | Bảng đo 100 phép không qua tay vẽ |  | Vẽ tay mỗi hệ vài phép |
| Nhiệm vụ Nét Trên Bia chưa có ghi nhận thử | Nhiệm vụ |  |  | Nhận việc từ Soren và làm tới hết |

## Cần Hoa chọn

| Việc | Phần | Trong mã | Trong thiết kế hoặc lore | Cần làm |
|---|---|---|---|---|
| Rorik Hai Đao, Mẹ Bọ Đầm Lầy và Thạch Bộc chưa xuất hiện ở đâu | Quái và boss | Có đủ chiêu và đồ rơi nhưng không có điểm xuất hiện | Không có trong lore | Hoa chọn đặt chúng vào bản đồ hoặc bỏ |
| 12 món đồ khác có mã mà chưa dùng | Vật phẩm | Ví dụ bản đồ của Lyra, tay quay cửa đập và ngựa gỗ |  | Gắn vào nhiệm vụ hoặc bỏ |
| Hai chiêu cùng tên Khóa Tay | Class | Chưa làm | Xích chùy của Tiên Phong và Kim châm của Trị Liệu Sư | Đổi tên một chiêu |
| Tên Mắt Bão dùng hai lần | Class | Một phép của Pháp Sư | Tuyệt kỹ Xích chùy của Tiên Phong | Đổi tên tuyệt kỹ |

## Mã, thiết kế và lore lệch nhau

| Việc | Phần | Trong mã | Trong thiết kế hoặc lore | Cần làm |
|---|---|---|---|---|
| Vị trí 16 khu dân cư khác với bản đồ lore | Nơi chốn | Ví dụ Bạch Thành ở phía bắc Solbrook | Bạch Thành ở phía nam Solbrook | Mod theo mạch truyện. Sửa bản đồ lore cho khớp nếu Hoa muốn |
| Công của bốn bậc vũ khí | Chiến đấu | 10, 28, 55 và 85 | 0, 8, 18 và 30 | Chọn một bảng rồi sửa bên còn lại |
| Thủ của giáp bậc 3 | Chiến đấu | 54 | 55 | Sửa cho bằng nhau |
| Hệ số đòn nặng | Chiến đấu | 2,65 | 2,2 | Mã mới hơn, cập nhật bản thiết kế |
| Số nhát để hạ quái thường | Chiến đấu | 5 | 4 | Mã mới hơn, cập nhật bản thiết kế |
| Phím mở sổ tay | Thế giới | J | H | Cập nhật bảng phím, thêm cả M cho bản đồ và G cho skill |
| Mana của vài phép | Pháp Sư | 36 cho hình Giáng, 26 cho hình Trồi, 18 cho Vòng Nhật và 16 cho Ảnh Giả | 40, 28, 24 và 12 | Mã đã cân lại, cập nhật bản thiết kế |
| Cấp của Vaelen | Quái và boss | 4 | 5 | Chọn một số |
| Đồ bậc 2 rèn ở đâu | Vật phẩm | Đồ Bạch Thạch bậc 2, rèn ở Aurelia | Bậc 2 là Ngọc Thép của Kazenori | Chốt trước khi làm Kazenori |
| Năm Vaelen theo Cassian | Cốt truyện | 398 | Niên biểu ghi 381, hồ sơ nhân vật ghi 398 | Sửa niên biểu thành 398 |
| Ba nhiệm vụ phụ trong lore thành nhiệm vụ chính | Nhiệm vụ | Chuyến Xe Đèn Cuối, Bông Lúa Trắng và Ba Chìa Khóa Cửa Đập là tuyến chính | Là chuỗi phụ của từng làng | Ghi lại trong lore nếu Hoa đồng ý |
| Số nhiệm vụ ở Aurelia | Nhiệm vụ | 14 chính và 8 phụ | 10 chính và 8 phụ | Cập nhật bản thiết kế |
| Lợn Rừng và Người Dệt Lại không có trong bảng quái của lore | Quái và boss | Có 2 loài thêm | 6 loài mỗi vương quốc | Thêm vào lore |
| Hươu Gai có thêm 2 điểm xuất hiện | Quái và boss | 3 điểm, 1 điểm cấp 6 và 2 điểm cấp 8 | Chỉ có một con cấp 6 | Giữ hoặc đổi 2 điểm kia sang con khác |

Chỗ lệch nào cũng hỏi Hoa trước khi đổi số trong mã hoặc đổi lore. Trong lúc chờ thì giữ số trong mã, vì đó là bản đã chơi thử.

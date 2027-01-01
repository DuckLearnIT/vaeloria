# Vaeloria: bản thiết kế và kế hoạch phát triển

> Bản kế hoạch tổng, chép từ tài liệu gốc ngày 1/1/2027. Chỗ nào khác với mã đang chạy thì xem bảng lệch số ở [viec-treo.md](viec-treo.md).

Cập nhật 31/12/2026. Nền tảng đã chốt là Java, Minecraft 1.20.1 và Forge 47.4.32. Bạn đã duyệt hướng cốt truyện, 4 vương quốc, 4 phương tiện và lộ trình chia bước của Giai đoạn 0. Các số liệu dưới đây đã sửa theo 5 chốt của bạn.

## Đọc trước: 7 điều cần biết

1.  **Dùng được thư viện thật:** GeckoLib, Curios và TerraBlender đều có bản Forge 1.20.1. Mục 3.3 ghi dùng cái nào và từ khi nào.

2.  **Bản đồ cố định làm được:** Minecraft 1.20.1 cho mod đăng ký nguồn biome, hàm độ cao và kiểu đặt công trình riêng. Phần này chưa chạy thử trên máy bạn.

3.  **Phiên bản đã ghim:** Minecraft 1.20.1, Forge 47.4.32 và Java 17. Không đổi bản giữa giai đoạn.

4.  **Tốc độ 18 đến 22 block mỗi giây chỉ an toàn khi đã sinh sẵn cả bản đồ:** máy 8 GB RAM vừa sinh địa hình vừa bay nhanh sẽ giật.

5.  **Ốc Mạch và Cá Voi Mây là thú riêng của mod:** Minecraft 1.20.1 có ngựa và lạc đà nhưng chưa có ốc anh vũ và happy ghast, nên hai con này tự viết và làm hình bằng GeckoLib.

6.  **Công trình cố định bám theo chunk:** tọa độ chính xác tới ô 16 block, phần lẻ chỉnh bên trong công trình.

7.  **4 vương quốc là khối lượng rất lớn cho một người:** riêng Aurelia khoảng 10 đến 12 giờ chơi. Làm xong 100% Aurelia rồi mới mở vùng kế.

### Khác gì so với ghi chú cũ

- Phá và đặt block ngoài vùng bảo vệ đổi từ Không sang Có, theo yêu cầu mới của bạn.

- Thêm 4 phương tiện, ranh giới bản đồ và vùng cấm sinh.

- Vân (mana) quay lại làm tài nguyên cho tuyệt kỹ. Phép vẽ ấn slow-mo vẫn để sau.

- Lưu dữ liệu, đồng bộ và lệnh debug được làm ngay từ giai đoạn 0.

- Bảng săn tinh anh được đưa lại từ danh sách để sau, vì game 40 đến 50 giờ cần nó.

## Phần 1. Thế giới và 4 vương quốc

### 1.1 Tên và cốt truyện chính

Tên dự án: **Vaeloria: Dư Âm Đại Lục**.

400 năm trước, Triều đại Dệt Trời dẫn các dòng năng lượng gọi là Vân Mạch chạy dưới lục địa và khóa chúng bằng các Trụ Ấn. Nay Vân Mạch sắp đứt. Đại pháp sư Cassian tin rằng chỉ có ru cả lục địa vào giấc Tĩnh Miên mới giữ được mọi người sống. Đêm hội Thả Đèn, Hội Tịch Mạch của ông làm nửa làng Solbrook ngủ đông.

Bạn là người học việc của thợ rèn Garrick. Cùng người vẽ bản đồ Lyra, bạn đi qua 4 vương quốc, lấy 4 mảnh Ấn và tới Vết Nứt Aether để đánh thức mọi người. Mỗi vương quốc trả lời một câu hỏi, nên Cassian dần hiện ra là người có lý do chứ không chỉ là kẻ ác.

### 1.2 Bản đồ

- **Kích thước:** 3.072 x 3.072 block, tức 192 x 192 chunk và khoảng 9 km². Tâm là (0, 0), bắc là hướng Z âm. Đi ngựa xuyên bản đồ mất khoảng 5 phút, đi bộ khoảng 12 phút.

- **Ranh giới:** vành biển bão rộng 128 block quanh mép, phần chơi được nằm trong khoảng -1408 đến 1408. Ra quá xa thì sóng đẩy ngược, sét đánh và phương tiện bị ép quay lại, kể cả khi bay.

- **Khu dân cư:** mỗi vương quốc 4 khu gồm 1 kinh đô, 1 thị trấn và 2 làng, cả game 16 khu. Tất cả nằm trong phạm vi ±1.150, tức trong mức ±1.600 bạn đặt.

- **Tọa độ:** chưa chốt. Bước 0.7 vẽ ảnh phân vùng biome trước, sau đó mới đặt tọa độ. Mỗi khu cách ranh giới vương quốc ít nhất 200 block và cách khu khác ít nhất 300 block.

- **Ngăn giữa các vùng:** vực sông, vách đá và đèo có cổng cốt truyện. Cổng mở khi hạ boss vùng trước.

```
                     BIỂN BÃO
+-------------------------------------------------+
| CÁNH ĐỒNG       SKJOLD (bắc)      THUNG SƯƠNG   |
| XƯƠNG 40-45        32-45          GIÁ 34-42     |
|                                                 |
| QASIR (tây)       VẾT NỨT        KAZENORI (đông)|
|   20-34             45               10-22      |
|                                                 |
| ĐỒI MUỐI        AURELIA (nam)     RỪNG GÃY      |
| HOANG 22-34        1-12             14-22       |
+-------------------------------------------------+
                     BIỂN BÃO
```

| Thứ tự | Vương quốc                 | Hệ sinh thái                    | Cấp       | Phương tiện                | Boss                  |
|--------|----------------------------|---------------------------------|-----------|----------------------------|-----------------------|
| 1      | Aurelia, Bạch Thành        | Đồng lúa, đồi thấp, rừng lá thu | 1 đến 12  | Ngựa Đèn (bộ)              | Thạch Vệ Bạch Thành   |
| 2      | Kazenori, Sơn quốc Sương   | Núi đá vôi, rừng tre, sông sâu  | 10 đến 22 | Ốc Mạch (nước)             | Thiên Cẩu Không Diện  |
| 3      | Qasir, Liên bang Sa Hải    | Sa mạc, hẻm đỏ, biển cát lún    | 20 đến 34 | Lạc Đà Cát (địa hình hiểm) | Xà Vương Hổ Phách     |
| 4      | Skjold, Lãnh địa Sương Sắt | Rừng thông tuyết, vách băng     | 32 đến 45 | Cá Voi Mây (bay)           | Người Gác Chuông Băng |

### 1.3 Quỹ giờ chơi và mật độ bản đồ

Đi chính tuyến mất khoảng 22 giờ, chơi đủ cả 4 vương quốc khoảng 49 giờ, trong đó Aurelia khoảng 11 đến 12 giờ. Mỗi vương quốc ít nhiệm vụ hơn nhưng mỗi cái sâu hơn. Đây là ước tính từ số nhiệm vụ nhân số phút dự kiến, phải đo lại khi chơi thử.

| Việc, mỗi vương quốc                     | Số lượng | Giờ         |
|------------------------------------------|----------|-------------|
| Nhiệm vụ chính, 30 phút mỗi cái          | 10       | 5           |
| Nhiệm vụ phụ nhiều tầng, 20 phút mỗi cái | 8        | 2,7         |
| Hầm ngục cố định phụ, 45 phút            | 1        | 0,75        |
| Hầm ngục ghép, 12 phút mỗi hầm           | 4        | 0,8         |
| Điểm khám phá khác, 2 phút mỗi điểm      | 26       | 0,9         |
| Săn tinh anh, 10 phút mỗi cuộc           | 4        | 0,7         |
| Rèn, gom nguyên liệu, đi lại             |          | 1           |
| Tổng                                     |          | khoảng 11,8 |

Bốn vương quốc khoảng 47 giờ, cộng Vết Nứt Aether khoảng 2 giờ thành khoảng 49 giờ, chưa tính vùng ngoài và phần sau kết.

**Cách để bản đồ không rỗng:**

- Đất liền được chia thành ô 224 x 224 block. Mỗi ô trống có đúng một điểm đáng ghé, đặt lệch ngẫu nhiên theo seed. Đi ngựa sang ô kế vẫn mất khoảng 20 giây.

- Phần chơi được có khoảng 158 ô. Trừ Vết Nứt khoảng 4, khu dân cư 16, hầm cố định khoảng 8, còn rào chắn, nước sâu và đường khoảng 10 thì còn khoảng 120 ô.

- Cả bản đồ có khoảng 120 điểm ngẫu nhiên, 16 khu dân cư, 10 hầm ngục cố định và 28 cảnh thiên nhiên có tên.

- Mỗi vương quốc có 30 điểm: 4 hầm ngục ghép, 6 trại, 10 phế tích hoặc đền, 7 mỏ và 3 điểm đặc biệt.

- Hai điểm cạnh nhau không cùng loại.

- Giờ chơi đến từ chiều sâu (hầm nhiều tầng, chuỗi làng, quay lại bằng phương tiện mới) chứ không từ quãng đường.

**Lý do để chơi lâu:**

- **Đánh thức Solbrook:** mỗi mảnh ấn đánh thức thêm một nhóm dân, mở thêm quầy và dịch vụ. Garrick tỉnh cuối cùng.

- **Chuỗi làng:** mỗi khu dân cư có 2 nhiệm vụ nhiều tầng nối nhau và thay đổi thấy được sau khi xong.

- **Bảng săn:** 16 tinh anh có dấu vết riêng và chiến lợi phẩm để rèn.

- **Khe nứt Vân Mạch:** sau mỗi mảnh ấn, khe nứt mở ở vùng cũ vài ngày một lần, quái theo cấp người chơi.

- **Quay lại:** mỗi vương quốc có 2 đến 3 chỗ chỉ tới được bằng phương tiện lấy sau.

Nhiệm vụ phụ theo 6 khuôn: săn theo dấu, điều tra, hộ tống, giải đố di tích, giữ làng và tìm người mất tích. Cái nào cũng có chuyện, không có kiểu giết 10 con cho đủ.

Đây là khối lượng của cả một nhóm làm game. Cách làm được một mình là làm theo khuôn: mỗi vương quốc một bộ khoảng 20 mảnh nhà, 20 phòng hầm, 6 kiểu trại, 8 kiểu phế tích, 6 quái thường và 4 tinh anh. Riêng Aurelia khoảng 10 đến 12 giờ, đủ phát hành như một game hoàn chỉnh.

### 1.4 Aurelia, Bạch Thành (làm trước)

- **Phe phái:** triều đình Bạch Thành muốn giấu chuyện Giếng Sâu. Hội Tịch Mạch áo tro muốn ru ngủ cả nước. Dân Solbrook chỉ muốn người thân tỉnh lại.

- **Cốt truyện 3 chương:** chương 1 là đêm Thả Đèn, Giếng Sâu và Đội trưởng Vaelen (cấp 1 đến 5, khoảng 2 giờ). Chương 2 đưa bạn tới Bạch Thành, nơi phát hiện Aurelia và Kazenori từng bịt giếng để giấu việc Trụ Ấn hút cạn đất. Chương 3 xuống hầm dưới thành, hạ Thạch Vệ, lấy mảnh ấn đầu và mở Đèo Sương.

- **Kiến trúc:** đá trắng, cột cao, mái ngói xám. Làng quê dùng gỗ sồi và đá cuội.

- **Mở khóa Ngựa Đèn:** sau nhiệm vụ đầu với Garrick, sửa xe đèn cho Trạm Ngựa và nhận còi gọi ngựa.

| Tiểu vùng và cấp             | Địa hình, thiên nhiên                  | Khu dân cư         | Điểm nhấn                                               |
|------------------------------|----------------------------------------|--------------------|---------------------------------------------------------|
| Thung lũng Solbrook, 1 đến 4 | Thung lũng suối, cối xay nước, vách ấm | Làng Solbrook      | Hầm Mộ Giếng Sâu 3 tầng, Đỉnh Hương Ấn                  |
| Đồng Lúa Vàng, 3 đến 6       | Đồng bằng, ruộng bậc thấp              | Làng Đồng Vàng     | Trại lính đào ngũ, chuỗi cối xay                        |
| Sông Liễu, 4 đến 7           | Sông rộng, bãi bồi, rặng liễu          | Thị trấn Bến Liễu  | Câu đố cửa đập, chợ sông                                |
| Rừng Phong Lâm, 5 đến 8      | Rừng lá đỏ dày, thác nhỏ               | không              | Săn Hươu Gai, mộ cổ trong rừng                          |
| Cao Nguyên Cối Gió, 6 đến 9  | Đồi trọc lộng gió, vách đá             | không              | Tháp canh đổ, trại cướp trên vách                       |
| Đầm Sậy, 7 đến 10            | Đầm lầy, lau sậy, sương                | không              | Hầm phụ: Cống Ngầm Cổ                                   |
| Đồi Đá Trắng, 8 đến 12       | Đồi đá vôi, hẻm mỏ, đường cái quan     | Kinh đô Bạch Thành | Mỏ sắt bỏ hoang. Hầm chính: Hầm Bạch Thành với Thạch Vệ |

- Công trình cố định khác: Giếng Cổ, Trạm Ngựa, Đồi Bia Rêu và cổng Đèo Sương. Tọa độ đặt sau bước 0.7.

- Quay lại sau: đền chìm dưới Sông Liễu (cần Ốc Mạch), khe nứt trong mỏ đá (cần Lạc Đà Cát lướt qua) và tổ đại bàng trên Cao Nguyên (cần Cá Voi Mây).

### 1.5 Kazenori, Sơn quốc Sương

- **Phe phái:** Thủ Đền Sương do Renji dẫn đầu giữ Trụ Ấn. Phường chài sống trên sông bị họ cấm xuống đáy.

- **Cốt truyện:** đền chính đã chìm. Dưới đó có ghi chép cho thấy Cassian từng là học giả trẻ cảnh báo về Giếng Cổ và không ai nghe.

- **Kiến trúc:** gỗ đỏ, cổng torii, cầu cong, đèn giấy.

- **Mở khóa Ốc Mạch:** cứu con ốc mắc lưới cho phường chài. Ốc bơi ngược dòng xiết và cho thở dưới nước.

| Tiểu vùng và cấp               | Địa hình, thiên nhiên        | Khu dân cư        | Điểm nhấn                                    |
|--------------------------------|------------------------------|-------------------|----------------------------------------------|
| Bậc Thang Trà, 10 đến 13       | Đồi chè bậc thang, sương sớm | Làng Trà Mây      | Thủy tặc cướp chè                            |
| Rừng Trúc Khê, 11 đến 14       | Rừng tre dày, suối nông      | không             | Mê lộ tre, săn Sói Trúc                      |
| Sông Sương, 12 đến 16          | Sông sâu giữa vách đá vôi    | Làng Chài Sương   | Bến ốc, thuyền đắm                           |
| Lò Gốm Đỏ, 13 đến 16           | Đất đỏ, khói lò, bãi sét     | không             | Xưởng gốm bỏ hoang                           |
| Thạch Lâm Ngọc Thép, 15 đến 19 | Rừng cột đá, hang ngọc       | không             | Hầm phụ: Hang Ngọc                           |
| Đầm Đèn Giấy, 16 đến 19        | Đầm và hồ, đèn nổi           | Thị trấn Đèn Giấy | Hội đèn, đua thuyền                          |
| Đỉnh Torii, 18 đến 22          | Núi mây, đền treo            | Kinh đô Torii     | Hầm chính: Đền Chìm với Thiên Cẩu Không Diện |

- **Quay lại sau:** khe đá sau Lò Gốm (cần Lạc Đà Cát) và đỉnh các cột đá ở Thạch Lâm (cần Cá Voi Mây).

### 1.6 Qasir, Liên bang Sa Hải

- **Phe phái:** Thương hội Hổ Phách của Zara bán tinh thể Vân Mạch. Dân du mục biết việc khai thác làm mạch đứt nhanh hơn.

- **Cốt truyện:** bạn chọn đứng về phe nào khi đóng mỏ. Lựa chọn đổi giá mua bán và lời thoại, không rẽ nhánh cốt truyện.

- **Kiến trúc:** mái vòm cát vàng, chợ có mái che, hồ ốc đảo.

- **Mở khóa Lạc Đà Cát:** thắng cuộc đua của dân du mục. Lạc đà đi trên cát lún và lướt qua khe hẹp.

| Tiểu vùng và cấp              | Địa hình, thiên nhiên     | Khu dân cư       | Điểm nhấn                        |
|-------------------------------|---------------------------|------------------|----------------------------------|
| Hẻm Đá Đỏ, 20 đến 23          | Hẻm sâu, mỏm đá đỏ        | không            | Phục kích trong hẻm              |
| Thảo Nguyên Du Mục, 21 đến 24 | Đồng cỏ khô, gò thấp      | Tiền đồn Du Mục  | Đua lạc đà                       |
| Vườn Chà Là, 22 đến 26        | Ốc đảo nhỏ, rặng chà là   | Làng Chà Là      | Tranh nước giữa hai họ           |
| Đất Chợ Vòm, 24 đến 27        | Đất sét nứt, giếng cổ     | Thị trấn Chợ Vòm | Chuỗi nhiệm vụ thương hội        |
| Biển Cát Lún, 26 đến 30       | Đụn cát, xoáy cát, bão    | không            | Hầm phụ: Thuyền Chôn Cát         |
| Đồng Muối Trắng, 27 đến 30    | Mặt muối phẳng, ảo ảnh    | không            | Bão muối, đoàn lữ hành mất tích  |
| Lòng Hổ Phách, 29 đến 34      | Ốc đảo lớn, vách hổ phách | Kinh đô Hổ Phách | Hầm chính: Giếng Mỏ với Xà Vương |

- **Quay lại sau:** đỉnh các núi bàn đá đỏ (cần Cá Voi Mây) và hồ ngầm dưới Lòng Hổ Phách (cần Ốc Mạch).

### 1.7 Skjold, Lãnh địa Sương Sắt

- **Phe phái:** các tộc Lò Sưởi do Torvald đứng đầu giữ lửa sưởi cho người ngủ. Một nhánh đã theo Cassian.

- **Cốt truyện:** người Tĩnh Miên không già đi, nhưng mạch chết thì không bao giờ tỉnh. Kế hoạch của Cassian có lỗ hổng.

- **Kiến trúc:** thành lũy gỗ thông, nhà dài, hải đăng tuyết.

- **Mở khóa Cá Voi Mây:** thắp lại 3 đèn hiệu trên vách băng ở Vịnh Băng, khoảng giữa vùng. Ban đầu chỉ bay trong Skjold, đủ 4 mảnh ấn mới bay ra các vương quốc cũ và xuyên bão vào Vết Nứt.

| Tiểu vùng và cấp            | Địa hình, thiên nhiên            | Khu dân cư                 | Điểm nhấn                                        |
|-----------------------------|----------------------------------|----------------------------|--------------------------------------------------|
| Rừng Thông Tuyết, 32 đến 35 | Rừng kim tuyết dày               | Tiền đồn Thông             | Dấu chân thú lớn                                 |
| Thung Suối Nóng, 33 đến 36  | Suối bốc hơi, cỏ xanh giữa tuyết | Làng Suối Nóng             | Trại tị nạn, chuỗi chữa bệnh                     |
| Đồng Săn Trắng, 34 đến 38   | Đồng tuyết rộng, bão             | không                      | Săn Gấu Sương                                    |
| Vịnh Băng, 36 đến 40        | Vịnh hẹp, băng trôi              | Thị trấn Hải Đăng          | 3 đèn hiệu, tàu kẹt trong băng                   |
| Cao Nguyên Rune, 37 đến 41  | Cao nguyên đá khắc chữ           | không                      | Hầm phụ: Lò Rèn Cổ                               |
| Sông Băng Chuông, 39 đến 43 | Sông băng nứt, hang xanh         | không                      | Hầm chính: Tháp Chuông với Người Gác Chuông Băng |
| Lò Sưởi, 40 đến 45          | Pháo đài trên mỏm núi            | Pháo đài Lò Sưởi (kinh đô) | Giữ thành đêm cuối                               |

- **Quay lại sau:** đảo trời phía trên Cao Nguyên Rune (cần Cá Voi Mây bản nâng cấp).

### 1.8 Vùng ngoài 4 vương quốc

| Vùng            | Vị trí, cấp                        | Mở khi                                                                  | Có gì                                        |
|-----------------|------------------------------------|-------------------------------------------------------------------------|----------------------------------------------|
| Rừng Gãy        | đông nam, 14 đến 22                | qua Đèo Sương                                                           | Rừng đổ vì mạch nứt, boss hoang 1            |
| Đồi Muối Hoang  | tây nam, 22 đến 34                 | vào Qasir                                                               | Bãi xương thú lớn, boss hoang 2              |
| Thung Sương Giá | đông bắc, 34 đến 42                | vào Skjold                                                              | Mỏ sắt sương, boss hoang 3                   |
| Cánh Đồng Xương | tây bắc, 40 đến 45                 | vào Skjold                                                              | Chiến trường cũ, boss hoang 4                |
| Mạch Ngầm       | dưới lòng đất, theo vùng phía trên | dần theo mảnh ấn, đoạn chui qua rào chỉ mở sau khi cổng trên mặt đất mở | Đường hầm nối các hầm lớn, đi tắt và mỏ hiếm |
| Đảo ven bờ      | sát vành biển bão                  | có Ốc Mạch                                                              | Kho báu thủy tặc, bia ký ức                  |
| Đảo Trời        | trên cao                           | bản cập nhật sau                                                        | Nguyên liệu bậc cao nhất                     |
| Vết Nứt Aether  | tâm (0, 0), bán kính 256, cấp 45   | đủ 4 mảnh ấn                                                            | Tháp Dệt Trời và Cassian                     |

Boss hoang mạnh hơn boss cùng cấp và không bắt buộc. Vùng ngoài không tính vào quỹ 40 đến 50 giờ và làm sau cùng. Đảo Trời, tháp thử thách 20 tầng và tái đấu boss bản Dư Âm để bản cập nhật sau.

## Phần 2. Lối chơi và cân bằng

### 2.1 Ba trụ cột và vòng lặp 5 phút

1.  Khám phá di tích theo chiều dọc, phương tiện mở đường tới di tích mới.

2.  Chiến đấu né đòn và quản lý thể lực.

3.  Săn nguyên liệu tinh anh và boss để rèn vũ khí.

| Chặng       | Người chơi làm gì                              | Thời gian |
|-------------|------------------------------------------------|-----------|
| Khám phá    | Theo manh mối và la bàn tới di tích            | 1 phút 30 |
| Thử thách   | 2 đến 3 trận né đòn hoặc một quái tinh anh     | 2 phút    |
| Phần thưởng | Lấy nguyên liệu và mảnh ký ức                  | 30 giây   |
| Nâng cấp    | Rèn vũ khí ở đe                                | 45 giây   |
| Mở rộng     | Vũ khí hoặc phương tiện mới mở được lối đi mới | 15 giây   |

### 2.2 Bảy chỉ số

| Chỉ số   | Ý nghĩa                                             | Cấp 1      | Mỗi cấp                     |
|----------|-----------------------------------------------------|------------|-----------------------------|
| Máu      | Hết thì gục                                         | 100        | +8                          |
| Thể lực  | Né, đỡ, đòn nặng                                    | 100        | giữ nguyên                  |
| Vân      | Dùng tuyệt kỹ, chỉ tích khi đánh trúng hoặc đỡ đúng | 0 trên 100 | giữ nguyên                  |
| Công     | Sức sát thương, cộng thêm vũ khí                    | 12         | +1,2                        |
| Thủ      | Giảm sát thương, cộng thêm giáp                     | 10         | +1                          |
| Chí mạng | Tỉ lệ đòn gây 1,5 lần                               | 5%         | chỉ tăng nhờ đồ, tối đa 35% |
| Phá thế  | Làm đầy thanh choáng của địch                       | 10         | chỉ tăng nhờ đồ             |

Giáp là một bộ mặc cả người, chỉ cộng Thủ, không cộng Công hay Máu. Vũ khí và giáp đều có 4 bậc, rèn ở lò rèn. Mỗi nấc từ +1 đến +5 cộng 3% tổng Công (vũ khí) hoặc tổng Thủ (giáp), tức +5 là thêm 15%. Cấp tối đa 45. Máu chỉ tăng khoảng 4,5 lần cả game nên chỉ số không phình.

| Bậc | Cấp chuẩn | Vũ khí, cộng Công | Giáp, cộng Thủ |
|-----|-----------|-------------------|----------------|
| 1   | 1 đến 11  | 0                 | 10             |
| 2   | 12 đến 22 | 8                 | 30             |
| 3   | 23 đến 34 | 18                | 55             |
| 4   | 35 đến 45 | 30                | 85             |

### 2.3 Công thức sát thương và cấp quái

```
Sát thương = Công x Hệ số đòn x 100 / (100 + Thủ bên bị đánh) x Khắc hệ x Chí mạng
Cấp quái = kẹp(cấp người chơi, cấp thấp nhất của vùng, cấp cao nhất của vùng)
Máu quái = 40 x (1 + 0,12 x (cấp - 1)), tinh anh x 3, boss x 20
Thủ quái = 10 + (cấp - 1)
Công quái = Máu chuẩn x (100 + Thủ chuẩn) / 100 / Số đòn mục tiêu
Máu chuẩn = 100 + 8 x (cấp - 1)
Thủ chuẩn = 10 + (cấp - 1) + Thủ của giáp đúng bậc
Số đòn mục tiêu = quái thường 6, tinh anh 4,5, boss 3,5
```

Cấp quái kẹp theo tiểu vùng ở Phần 1. Boss có cấp cố định bằng cấp cao nhất của tiểu vùng nơi nó đứng. Kinh nghiệm chính tuyến đủ đưa bạn tới cấp thấp nhất của vùng kế, nhiệm vụ phụ đưa tới cấp cao. Đòn thường có hệ số 1, đòn nặng của người chơi 2,2. Đòn nặng của quái có báo trước và nhân 1,5. Quái không chí mạng. Bảng dưới đếm số đòn khi người chơi đúng cấp, đúng bậc và chưa nâng cấp:

| Cấp và bậc | Bạn hạ quái thường | Quái thường hạ bạn | Tinh anh hạ bạn | Boss hạ bạn |
|------------|--------------------|--------------------|-----------------|-------------|
| 1, bậc 1   | 4                  | 6                  | 5               | 4           |
| 12, bậc 2  | 4                  | 7                  | 5               | 4           |
| 23, bậc 3  | 4                  | 7                  | 5               | 4           |
| 35, bậc 4  | 4                  | 6                  | 5               | 4           |
| 45, bậc 4  | 5                  | 7                  | 5               | 4           |

Đòn nặng của quái thường hạ bạn sau 4 đến 5 đòn, của boss sau 3 đòn. Giáp chậm một bậc thì ở vài mốc chịu ít hơn 1 đòn. Giáp +5 giúp chịu thêm tối đa 1 đòn.

### 2.4 Chiến đấu

| Thao tác     | Phím           | Thể lực | Ghi chú                      |
|--------------|----------------|---------|------------------------------|
| Chuỗi 3 đòn  | Chuột trái     | 0       | +8 Vân mỗi đòn trúng         |
| Đòn nặng     | Giữ chuột trái | 30      | Phá thế x 2,5                |
| Đỡ đúng nhịp | Chuột phải     | 15      | Cửa sổ 0,2 giây, +25 Vân     |
| Né           | Left Alt       | 25      | Bất tử 0,25 giây             |
| Tuyệt kỹ     | R              | 0       | Tốn 50 Vân                   |
| Gọi thú cưỡi | V              | 0       | Hồi 10 giây                  |
| Sổ tay       | H              | 0       | Nhiệm vụ, bản đồ và trang bị |

Né là Left Alt vì Left Shift là phím rón rén của game và cũng làm bạn xuống thú. Minecraft 1.20.1 không gán sẵn Left Alt, R, V và H nên bốn phím này dùng được. Nếu cài mod shader thì kiểm lại R, vì một số mod shader dùng phím này để nạp lại shader. Bước 1.4 thử lại Left Alt trong game. Không bao giờ gán K.

- **Thể lực:** hồi 30 mỗi giây sau 0,8 giây không tiêu.

- **Khắc hệ:** Hỏa khắc Băng, Băng khắc Phong, Phong khắc Hỏa. Khắc được 1,25 lần, bị khắc 0,8 lần.

- **Trạng thái:** Cháy (mất máu dần), Buốt (chậm 30%), Chảy máu (mất thêm khi di chuyển) và Choáng (đứng yên, nhận thêm 50%).

- **Boss:** mọi đòn lớn báo trước ít nhất 0,6 giây, viền đỏ phải né, viền trắng đỡ được. Mỗi boss có 2 đến 3 giai đoạn, đổi bộ đòn ở 70% và 35% máu. Gục thì boss hồi đầy, bạn hồi sinh ở cửa đấu trường.

### 2.5 Vanilla Contract

Vùng bảo vệ gồm công trình cốt lõi, hầm ngục, đấu trường, rào chắn giữa vùng, khu boss hoang và bãi tinh anh ngoài trời.

| Cơ chế gốc                                            | Được không | Luật                                                                                                                          | Cách chặn trên Forge                                     |
|-------------------------------------------------------|------------|-------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------|
| Phá block trong vùng bảo vệ                           | Không      | Chỉ quặng và thùng đồ được đánh dấu                                                                                           | sự kiện BreakEvent                                       |
| Đặt block trong vùng bảo vệ                           | Không      | Trừ đuốc                                                                                                                      | sự kiện EntityPlaceEvent                                 |
| Phá và đặt ở vùng hoang                               | Có         | Trừ rào chắn, khu boss hoang và bãi tinh anh ở hai dòng cuối bảng                                                             | sự kiện BreakEvent và EntityPlaceEvent                   |
| Xô nước, xô dung nham, giàn giáo, TNT                 | Không      | Đây là các mẹo leo và phá tường                                                                                               | bỏ công thức và sự kiện PlayerInteractEvent              |
| Nổ và quái phá địa hình                               | Không      | Vẫn gây sát thương                                                                                                            | sự kiện ExplosionEvent và EntityMobGriefingEvent         |
| Thanh đói tự hồi máu                                  | Không      | Thanh đói khóa ở 17 trên 20, món ăn hồi máu dần                                                                               | luật game naturalRegeneration và khóa thanh đói mỗi tick |
| Giáp và vũ khí gốc                                    | Không      | Công thức RPG bỏ qua chỉ số đồ gốc                                                                                            | sự kiện LivingHurtEvent và bỏ công thức                  |
| Chế tạo                                               | Một phần   | Chỉ công thức trong danh sách cho phép                                                                                        | bỏ công thức bằng datapack của mod                       |
| Phù phép và đe gốc                                    | Không      | Thay bằng lò rèn                                                                                                              | sự kiện EnchantmentLevelSetEvent và AnvilUpdateEvent     |
| Thuốc pha gốc                                         | Không      | Chỉ thuốc RPG                                                                                                                 | sự kiện PotionBrewEvent                                  |
| Rơi đồ khi chết                                       | Không      | Mất 10% đồng, hồi sinh ở đền nghỉ                                                                                             | luật game keepInventory và sự kiện hồi sinh              |
| Kinh nghiệm và buôn bán gốc                           | Không      | Dùng cấp và đồng của RPG                                                                                                      | sự kiện PlayerXpEvent và chặn mở giao dịch với dân làng  |
| Nether, End, ender pearl, elytra                      | Không      | Mở sau nếu cốt truyện cần                                                                                                     | sự kiện EntityTravelToDimensionEvent và bỏ công thức     |
| Cưỡi khi chưa mở khóa                                 | Không      | Ngựa, lạc đà và thuyền hoang đều tính                                                                                         | sự kiện EntityMountEvent                                 |
| Quái sinh tự nhiên                                    | Một phần   | Có ở vùng hoang theo cấp, không có trong công trình cốt lõi                                                                   | sự kiện MobSpawnEvent                                    |
| Đào hầm hoặc bắc cầu qua rào chắn giữa vùng           | Không      | Khóa phá và đặt suốt chiều cao Y từ -64 đến 320. Dải rào không sinh hang, cổng chưa mở thì người chơi bị đẩy lại ở mọi độ cao | sự kiện phá, sự kiện đặt và kiểm tra vị trí mỗi tick     |
| Đặt block ở khu boss hoang và bãi tinh anh ngoài trời | Không      | Chặn xếp cột đánh an toàn: khóa đặt trong bán kính 48 quanh boss hoang và 24 quanh bãi tinh anh                               | sự kiện EntityPlaceEvent                                 |

### 2.6 Chống phá trình tự

- Nhiệm vụ đọc sự thật của thế giới (đã hạ boss, đang giữ đồ, đã tới nơi) chứ không đếm sự kiện sau khi nhận.

- Khi nhận nhiệm vụ, game kiểm ngay điều kiện cũ. Đã làm rồi thì NPC có câu thoại riêng và trả thưởng.

- Đồ cốt truyện không vứt được, không rơi và không nhân đôi.

- Cửa boss đọc cờ cốt truyện, nên đào hay bay tới cũng không vào được.

- Mỗi bước nhiệm vụ có một lối thoát khi kẹt: nói lại với NPC để tạo lại mục tiêu.

### 2.7 Công trình ngẫu nhiên theo vùng

| Vùng     | Hầm ngục ghép          | Trại cướp             | Phế tích và đền buff  | Mỏ hiếm      | Riêng                |
|----------|------------------------|-----------------------|-----------------------|--------------|----------------------|
| Aurelia  | Hầm mộ đá 2 đến 3 tầng | Trại lính đào ngũ     | Tháp canh đổ, bia rêu | Sắt Solbrook | Cối xay hoang        |
| Kazenori | Hang đền ngập nước     | Ổ thủy tặc            | Am sương, cổng gãy    | Ngọc thép    | Thuyền đắm trên sông |
| Qasir    | Lăng mộ dưới cát       | Trại buôn lậu         | Cột đá, giếng cầu mưa | Hổ phách bão | Xác đoàn lữ hành     |
| Skjold   | Hang băng nhiều tầng   | Trại thợ săn phản bội | Đá rune, lò lửa cổ    | Sắt sương    | Tàu kẹt trong băng   |

Mỗi vương quốc có 4 hầm ngục ghép, 6 trại, 10 phế tích hoặc đền, 7 mỏ và 3 điểm riêng, mỗi ô trống 224 x 224 block một điểm.

### 2.8 Luật phương tiện

| Phương tiện | Tốc độ mục tiêu (block mỗi giây) | Đặc điểm                      |
|-------------|----------------------------------|-------------------------------|
| Ngựa Đèn    | 11, nâng cấp 12,5                | Leo bậc 1,25 block            |
| Ốc Mạch     | 9, nâng cấp 11                   | Ngược dòng xiết, lặn          |
| Lạc Đà Cát  | 8, nâng cấp 10                   | Đi trên cát lún, lướt qua khe |
| Cá Voi Mây  | 10, nâng cấp 16                  | Trần bay Y 200                |

- Gọi bằng V, hồi 10 giây. Khóa khi đang giao chiến (8 giây sau đòn cuối), trong hầm ngục và đấu trường.

- Cất đi thì thực thể biến mất, chỉ số và cấp nâng cấp lưu theo người chơi.

- Nâng cấp ở bến cố định bằng nguyên liệu vùng đó.

- Đường chính được dọn tán cây thấp để không bị vướng.

- Tốc độ là mục tiêu, phải đo trong game rồi mới chỉnh chỉ số.

### 2.9 Để bản cập nhật sau

Câu cá, xây nhà, thuần hóa thú, trồng trọt, kết hôn, phép vẽ ấn slow-mo, 8 nhánh thiên phú, Lyra đánh cùng, bài Vân Ấn và mini game mở khóa.

## Phần 3. Kiến trúc kỹ thuật trên Forge 1.20.1

### 3.1 Loại mod và phiên bản

- Viết **mod Forge bằng Java 17** cho Minecraft 1.20.1. Luật và số liệu nằm trong phần mã thuần Java để test chạy nhanh mà không cần mở game.

- Nội dung (block, item, biome, công trình, bảng rơi đồ, loại quái) đặt trong thư mục data dưới dạng JSON.

- Ghim Forge 47.4.32 trong file build. Mỗi lần bạn đẩy mã lên GitHub, Actions chạy test rồi build ra file jar.

### 3.2 Forge 1.20.1 làm được gì

Có nghĩa là Minecraft 1.20.1 hoặc Forge có sẵn chỗ để làm, chưa chạy thử trên máy bạn.

| Cần                         | Công cụ trong Minecraft và Forge                                                              | Mức                                |
|-----------------------------|-----------------------------------------------------------------------------------------------|------------------------------------|
| Biome theo ảnh              | đăng ký BiomeSource riêng                                                                     | Có                                 |
| Hình lục địa theo ảnh       | đăng ký DensityFunction hoặc ChunkGenerator riêng                                             | Có, cần thử ghép với Overworld     |
| Công trình ở tọa độ cố định | đăng ký StructurePlacement riêng, liệt kê đúng chunk                                          | Có                                 |
| Vùng cấm sinh               | StructurePlacement riêng, rải theo lưới và bỏ ô chạm vùng cấm                                 | Có                                 |
| Hầm ngục ghép               | công trình jigsaw trong datapack của mod                                                      | Có, cần thử                        |
| Lưu và đồng bộ dữ liệu      | capability cho người chơi và chunk, SavedData cho thế giới, SimpleChannel để gửi về máy khách | Có                                 |
| Lệnh, phím, HUD, màn hình   | RegisterCommandsEvent, RegisterKeyMappingsEvent và API giao diện                              | Có                                 |
| Chặn luật vanilla           | các sự kiện của Forge ở mục 2.5                                                               | Có                                 |
| Cưỡi và điều khiển thú      | EntityMountEvent và đặt thuộc tính                                                            | Có cho ngựa và lạc đà              |
| Leo bậc 1,1 block trở lên   | thuộc tính step_height_addition của Forge                                                     | Có, cần thử                        |
| Loại quái và boss riêng     | lớp quái viết bằng Java, hình và hoạt ảnh bằng GeckoLib                                       | Có                                 |
| Thú cưỡi kiểu mới hoàn toàn | lớp thú cưỡi viết bằng Java, hình và hoạt ảnh bằng GeckoLib                                   | Có, dùng cho Ốc Mạch và Cá Voi Mây |
| Sinh sẵn bản đồ             | lệnh /forge generate có sẵn của Forge                                                         | Có, cần thử                        |

### 3.3 Các thư viện Java

| Bạn nêu      | Dùng trong mod                                                                 |
|--------------|--------------------------------------------------------------------------------|
| TerraBlender | Có bản Forge 1.20.1 nhưng chưa dùng, vì bản đồ có nguồn biome riêng đọc từ ảnh |
| GeckoLib     | Dùng từ bước 0.10b cho Ốc Mạch và Cá Voi Mây, sau đó cho boss và NPC           |
| Curios       | Dùng khi làm ô trang sức                                                       |
| Architectury | Không cần vì mod chỉ chạy trên Forge                                           |
| Jigsaw       | Có sẵn trong Minecraft                                                         |

### 3.4 Thế giới lai: ảnh thành biome, công trình cố định, vùng cấm

1.  Vẽ 3 ảnh PNG 768 x 768, mỗi pixel bằng ô 4 x 4 block: ảnh biome, ảnh độ cao và ảnh vùng bảo vệ (lõi, đường, rào chắn).

2.  Ảnh nằm ngay trong mod và Java đọc thẳng file PNG, nên đổi ảnh rồi build lại là đủ.

3.  Nguồn biome vaeloria:continent đọc pixel biome tại mỗi ô.

4.  Hàm độ cao vaeloria:height đọc pixel độ cao, nội suy giữa các pixel. Địa hình vẫn dùng lớp bề mặt và hang của vanilla. Nếu không ghép được thì tự viết chunk generator.

5.  Kiểu đặt vaeloria:fixed trả về đúng chunk của từng làng, thị trấn, kinh đô và hầm cố định. Ảnh độ cao vẽ sẵn nền phẳng dưới mỗi công trình để không lơ lửng hay bị chôn.

6.  Kiểu đặt vaeloria:grid chia đất liền thành ô 224 block, mỗi ô chọn một vị trí lệch ngẫu nhiên theo seed. Nhờ vậy không có khoảng trống lớn và thế giới mới vẫn khác nhau.

7.  Bán kính cấm sinh là 150 block quanh kinh đô, 130 quanh thị trấn, 100 quanh làng và hầm cố định. Ô nào chạm vùng cấm thì dời điểm hoặc bỏ. Khoảng cách phải tính bằng bán kính cấm cộng bán kính công trình, và thêm 20 block mỗi bên đường chính.

8.  Đường chính tô bằng biome đường không có cây. Không đưa công trình vanilla vào thế giới.

### 3.5 Cấu trúc mã và dữ liệu

```
mods/vaeloria/
src/world/ biome, độ cao, đặt công trình, vùng cấm
src/rules/ Vanilla Contract
src/combat/ chỉ số, sát thương, né, boss
src/save/ attachment và phiên bản dữ liệu
src/net/ gói tin client và server
src/mount/ phương tiện
src/quest/ nhiệm vụ và hội thoại
src/ui/ HUD và màn hình
src/debug/ lệnh rpgdebug
data/vaeloria/ mọi con số và nội dung
```

Mọi con số cân bằng nằm trong data và mod đọc thật từ đó qua registry datapack. Bản cũ có file data nhưng mod không đọc, ta không lặp lại.

### 3.6 Lưu trữ và đồng bộ

| Dữ liệu                                               | Lưu ở                    | Tự reset               |
|-------------------------------------------------------|--------------------------|------------------------|
| Cấp, đồng, đồ, nhiệm vụ, phương tiện                  | người chơi, giữ khi chết | Không                  |
| Boss đã hạ, cổng mở, trạm dịch chuyển, công trình lõi | thế giới                 | Không                  |
| Quái thường và trại cướp                              | chunk                    | Sau 3 ngày trong game  |
| Mỏ tài nguyên                                         | chunk                    | Sau 2 ngày trong game  |
| Hầm ngục thường                                       | chunk                    | Khi vào lại sau 3 ngày |

Server quyết định mọi kết quả. Client chỉ gửi ý định (né, tuyệt kỹ, gọi thú, chọn thoại) và nhận số liệu để vẽ HUD. Mỗi bản lưu có số phiên bản để đổi cấu trúc không làm hỏng save cũ.

### 3.7 Chunk và hiệu năng

- Sinh sẵn một lần bằng lệnh /forge generate cho vùng 192 x 192 chunk quanh tâm, khoảng 37.000 chunk. Sau đó game chỉ đọc từ ổ đĩa. Dung lượng ước khoảng 0,2 đến 0,5 GB, đo ở bước 0.11.

- RAM khi chơi phụ thuộc tầm nhìn chứ không phụ thuộc cỡ bản đồ. Ở 20 block mỗi giây và tầm nhìn 8, game cần nạp khoảng 21 chunk mới mỗi giây. Ta đo ở bước 0.11 rồi mới chốt tốc độ Cá Voi Mây.

- Ngân sách giữ từ handoff: RAM game tối đa 2,4 GB, VRAM 1,5 GB. Mức này đo trên Horizon và Java thường tốn RAM hơn, nên bước 0.11 đo lại rồi chốt.

### 3.8 Lệnh debug

| Lệnh                            | Việc                            |
|---------------------------------|---------------------------------|
| /rpgdebug tp <tên công trình> | Dịch chuyển tới công trình lõi  |
| /rpgdebug mount <loại>        | Gọi phương tiện, bỏ qua mở khóa |
| /rpgdebug level <số>          | Chỉnh cấp                       |
| /rpgdebug flag list, get, set   | Xem và sửa cờ nhiệm vụ          |
| /rpgdebug boss reset            | Đặt lại boss                    |
| /rpgdebug where                 | Tọa độ, vùng, biome và cấp quái |

### 3.9 Vì sao dùng Forge

Bạn chọn Java và Minecraft 1.20.1 ngày 31/12. GeckoLib, Curios và TerraBlender cho 1.20.1 đều phát hành bản Forge, nên mod dùng Forge thay vì NeoForge. Code Rust cũ chỉ còn để tham khảo cốt truyện, hình ảnh và ý tưởng. Ngay sau bước 0.11 có điểm chốt Go/No-Go ở Phần 4.

## Phần 4. Lộ trình

Mỗi bước đi theo đúng một vòng: viết, build, bạn chơi thử, sửa, commit, rồi mới sang bước sau. Build chạy trên GitHub Actions, còn chơi thử trên máy Windows của bạn.

### Giai đoạn 0: nền móng và lõi thế giới

| Bước  | Làm gì                                                                          | Xong khi                                                                                    |
|-------|---------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------|
| 0.1   | Instance mới, Minecraft 1.20.1 và Forge 47.4.32                                 | Vào được thế giới, F3 ghi 1.20.1 và Java 17                                                 |
| 0.2   | Mod trống                                                                       | Hiện trong danh sách mod, không cảnh báo                                                    |
| 0.3   | Dòng chào tiếng Việt                                                            | Thấy đúng dấu trong game                                                                    |
| 0.4   | Build bằng GitHub Actions                                                       | Ra file jar, lỗi hiện rõ file và dòng                                                       |
| 0.5   | /rpgdebug where và tp                                                           | Đứng đúng tọa độ gõ vào                                                                     |
| 0.6   | Lưu và đồng bộ một bộ đếm                                                       | Thoát game vào lại vẫn đúng số                                                              |
| 0.7   | Nguồn biome từ ảnh thử 4 màu, rồi vẽ ảnh phân vùng biome thật                   | Đúng 4 biome ở 4 góc, bạn duyệt ảnh phân vùng và đã đặt tọa độ 16 khu                       |
| 0.8   | Độ cao từ ảnh                                                                   | Thấy đúng một ngọn núi và một vịnh đã vẽ                                                    |
| 0.9   | Đặt một cột mốc ở tọa độ cố định                                                | Tạo 3 thế giới đều đúng chỗ                                                                 |
| 0.9b  | Một hầm jigsaw thử 3 phòng                                                      | 3 seed đều ghép đủ phòng                                                                    |
| 0.10  | Rải điểm theo lưới và vùng cấm sinh                                             | 3 seed đều đủ mỗi ô trống một điểm, không điểm nào trong vùng cấm, đếm được số ô trống thật |
| 0.10b | /rpgdebug mount gọi 4 thú: ngựa và lạc đà có sẵn, Ốc Mạch và Cá Voi Mây bản thử | Ghi cảm giác lái, tốc độ, hitbox, leo bậc bằng step_height, lặn và bay của từng con         |
| 0.11  | Sinh sẵn bản đồ 3.072 và đo                                                     | Ghi được thời gian, dung lượng, RAM và FPS                                                  |
| 0.12  | Khóa phá và đặt trong vùng bảo vệ                                               | Thử đào tường và xếp cột đều bị chặn                                                        |

**Tiêu chí qua giai đoạn:** ảnh đổi thì thế giới đổi theo, công trình đúng chỗ và save giữ được.

**Điểm chốt Go/No-Go, ngay sau bước 0.11.** Bốn tính năng cốt lõi phải chạy ổn định trên Forge 1.20.1:

| Tính năng                 | Đạt khi                                              | Thử ở bước |
|---------------------------|------------------------------------------------------|------------|
| Biome và độ cao từ ảnh    | Đúng ảnh ở 3 thế giới mới                            | 0.7 và 0.8 |
| Công trình jigsaw         | Ghép đủ phòng ở 3 seed                               | 0.9b       |
| step_height               | Thú cưỡi trên cạn leo bậc 1,1 block không kẹt        | 0.10b      |
| Pregen trong máy 8 GB RAM | Sinh xong không crash, chơi lại RAM game dưới 2,4 GB | 0.11       |

Quá 2 tính năng không ổn định thì dừng và đánh giá lại cách làm. Nếu riêng biome và độ cao hỏng, mình vẫn hỏi bạn trước khi đi tiếp vì cả bản đồ dựa vào nó.

### Giai đoạn 1: chiến đấu, chỉ số và lưu

| Bước | Làm gì                                           | Xong khi                                     |
|------|--------------------------------------------------|----------------------------------------------|
| 1.1  | Phần còn lại của Vanilla Contract, từng dòng một | Mỗi dòng có một lần thử lách và bị chặn      |
| 1.2  | 7 chỉ số và công thức                            | Test tự động ra đúng bảng ở mục 2.3          |
| 1.3  | HUD máu, thể lực, Vân                            | Số khớp server                               |
| 1.4  | Né và thể lực                                    | Né xuyên được đòn, hết thể lực không né được |
| 1.5  | Đỡ đúng nhịp                                     | Đúng nhịp không mất máu, sai nhịp mất        |
| 1.6  | Một loại quái có đòn báo trước                   | Đọc được đòn và né được                      |
| 1.7  | Cấp, kinh nghiệm, cấp quái theo vùng             | Qua ranh vùng thì cấp quái đổi đúng          |
| 1.8  | Kiếm và giáp đầu tiên, công thức rèn             | Rèn xong Công và Thủ tăng đúng               |
| 1.9  | Chết và hồi sinh                                 | Giữ đồ, mất 10% đồng                         |
| 1.10 | Lưu đủ và phiên bản dữ liệu                      | Thoát giữa trận vào lại không mất gì         |

**Tiêu chí qua giai đoạn:** đánh 10 phút thấy vui và không có lỗi lưu.

### Giai đoạn 2A: lát cắt Chương 1 ở Solbrook

| Bước | Làm gì                                    | Xong khi                                   |
|------|-------------------------------------------|--------------------------------------------|
| 2.1  | Vẽ bản đồ Thung lũng Solbrook và Đồng Lúa | Đi bộ hết vùng không thấy lỗi địa hình lớn |
| 2.2  | Solbrook, từng nhà một                    | Không nhà nào lơ lửng hay chôn             |
| 2.3  | Garrick đứng đúng chỗ                     | Vào lại không nhân đôi                     |
| 2.4  | Hội thoại có lựa chọn                     | Chọn gì cũng không kẹt                     |
| 2.5  | Một nhiệm vụ trọn vẹn                     | Làm trước khi nhận vẫn trả được            |
| 2.6  | Ngựa Đèn                                  | Gọi, cưỡi, cất và lưu đúng, leo bậc mượt   |
| 2.7  | Một hầm ngục ghép ngẫu nhiên              | 5 seed đều đi được tới cuối                |
| 2.8  | Hầm Mộ Giếng Sâu cố định                  | Đi hết 3 tầng                              |
| 2.9  | Boss Vaelen 2 giai đoạn                   | Hạ được, chết thì boss hồi đúng            |
| 2.10 | Sổ tay, la bàn, trạm dịch chuyển          | Không cần gõ lệnh nào                      |
| 2.11 | Bạn chơi trọn chương và ghi lỗi           | Hết lỗi chặn đường                         |

**Tiêu chí qua giai đoạn:** người mới chơi khoảng 2 giờ từ đầu tới khi hạ Vaelen mà không cần bạn chỉ.

### Giai đoạn 2B: Aurelia đầy đủ

| Bước | Làm gì                                           | Xong khi                                           |
|------|--------------------------------------------------|----------------------------------------------------|
| 2.12 | Bộ khuôn Aurelia: nhà, phòng hầm, trại, phế tích | Ghép được một làng và một hầm mới mà không viết mã |
| 2.13 | 5 tiểu vùng còn lại, từng vùng một               | Đúng bảng ở mục 1.4                                |
| 2.14 | Rải điểm và đo mật độ                            | Đi ngựa 5 phút theo 4 hướng không gặp quãng trống  |
| 2.15 | Bạch Thành, Bến Liễu và làng Đồng Vàng           | Mỗi nơi có chuỗi nhiệm vụ và đổi thấy được         |
| 2.16 | Chương 2 và 3, Thạch Vệ, mở Đèo Sương            | Chơi trọn từ đầu tới đèo                           |
| 2.17 | Nhiệm vụ phụ, bảng săn, khe nứt                  | Đủ số ở mục 1.3                                    |
| 2.18 | Đo giờ chơi thật                                 | Ghi số giờ từng việc và sửa bảng quỹ giờ           |

**Tiêu chí qua giai đoạn:** Aurelia chơi được khoảng 10 đến 12 giờ và đóng gói phát hành riêng được.

### Giai đoạn 3: ba vương quốc còn lại

| Bước | Làm gì                                              | Xong khi                            |
|------|-----------------------------------------------------|-------------------------------------|
| 3.1  | Kazenori và Ốc Mạch                                 | Cùng bộ tiêu chí của Aurelia        |
| 3.2  | Qasir và Lạc Đà Cát                                 | Cùng bộ tiêu chí của Aurelia        |
| 3.3  | Skjold và Cá Voi Mây                                | Không bay vượt được cổng cốt truyện |
| 3.4  | Hoang địa biên giới và Mạch Ngầm, mở theo từng vùng | Mỗi nơi có lý do để tới             |
| 3.5  | Vết Nứt Aether, kết và phần sau kết                 | Chơi trọn từ đầu tới cuối           |

Mỗi vương quốc làm và chốt xong mới sang cái kế.

### Giai đoạn 4: trau chuốt và tối ưu

| Bước | Làm gì                                 | Xong khi                               |
|------|----------------------------------------|----------------------------------------|
| 4.1  | Model và hoạt ảnh bằng GeckoLib        | Boss và NPC chính có model riêng       |
| 4.2  | Âm thanh, hiệu ứng, tiếng Việt         | Không còn chữ tiếng Anh                |
| 4.3  | Shader và mod cộng đồng, thêm từng cái | Mỗi cái đo lại FPS và RAM              |
| 4.4  | Tối ưu tick server và nạp chunk        | Giữ 20 tick mỗi giây khi đi nhanh nhất |
| 4.5  | Đóng gói bản phát hành                 | Cài máy sạch chơi được ngay            |

## Phần 5. Rủi ro và QA

| Rủi ro                           | Dấu hiệu                                  | Phòng                                                       | Cách thử                               |
|----------------------------------|-------------------------------------------|-------------------------------------------------------------|----------------------------------------|
| Forge hoặc thư viện đổi bản      | Mod không build sau khi cập nhật          | Ghim bản, chỉ cập nhật giữa giai đoạn                       | Build lại trên bản sạch                |
| Biome và độ cao lệch nhau        | Biển trên đồi, đất chìm dưới nước         | Vẽ hai ảnh cùng lớp, công cụ tự kiểm                        | Bay dọc bờ biển                        |
| Công trình lơ lửng hoặc bị chôn  | Móng hở, cửa nằm dưới đất                 | Nền phẳng trong ảnh độ cao                                  | tp tới từng công trình                 |
| Hầm ngục đè làng hoặc đường      | Tường lạ trong Solbrook                   | Cộng bán kính công trình vào vùng cấm                       | Kiểm 10 seed                           |
| Thú cưỡi nhanh hơn nạp chunk     | Khựng, rơi vào khoảng trống               | Sinh sẵn bản đồ, trần tốc độ                                | Chạy xuyên bản đồ ở tốc độ tối đa      |
| Thú cưỡi giật lùi                | Client và server tính khác nhau           | Hàm điều khiển chỉ phụ thuộc đầu vào                        | Thử trên LAN hoặc server riêng         |
| Mất hoặc nhân đôi thú            | Hai con ngựa sau khi vào lại              | Lưu theo người chơi, xóa thực thể khi thoát                 | Thoát, chết, dịch chuyển khi đang cưỡi |
| Xuống thú giữa trời              | Rơi chết                                  | Cá Voi Mây chỉ cho xuống khi gần đất                        | Bấm xuống ở độ cao lớn                 |
| Lách luật block                  | Bắc cầu qua rào, đánh boss từ trên cao    | Rào khóa suốt Y, khóa đặt ở khu boss và bãi tinh anh        | Thử xô, piston, cát rơi, thuyền        |
| Kẹt nhiệm vụ                     | NPC không nhận dù đã làm                  | Đọc sự thật thế giới, lệnh debug cờ                         | Làm ngược thứ tự từng nhiệm vụ         |
| Hỏng save khi đổi dữ liệu        | Mất cấp hoặc đồ                           | Số phiên bản và test đọc save cũ                            | Mở save của bước trước                 |
| Hết RAM 8 GB                     | Giật khi vào làng                         | Đo sau mỗi bước, thêm mod từng cái                          | Ghi RAM và FPS vào nhật ký             |
| Nội dung quá nhiều cho một người | Làm mãi chưa xong vùng đầu                | Làm theo khuôn, Aurelia chơi được độc lập                   | Đếm số bước xong mỗi tuần              |
| Vùng trống hoặc lặp lại          | Đi lâu không gặp gì, hoặc gặp mãi một thứ | Lưới mỗi ô một điểm, hai ô kề khác loại                     | Đi ngựa 5 phút theo 4 hướng và ghi lại |
| Nhiệm vụ phụ nhàm                | Toàn đánh và nhặt                         | 6 khuôn, mỗi nhiệm vụ có chuyện và đổi thứ gì đó trong làng | Người khác chơi rồi kể lại được        |

**Mỗi bước chỉ xong khi đủ 4 việc:** build 0 lỗi, bạn thử đúng tiêu chí, không có lỗi mới trong log và đã commit. Công thức và luật lưu có test tự động. Địa hình, cưỡi và boss thì bắt buộc chơi thử bằng tay.

## Cần bạn duyệt

- **Đã duyệt:** hướng cốt truyện, 4 vương quốc, 4 phương tiện và lộ trình chia bước của Giai đoạn 0.

- **Đã sửa theo 5 chốt, chờ bạn xem:** bản đồ 3.072 và 16 khu (1.2), quỹ 40 đến 50 giờ (1.3), 2 luật mới (2.5), số chiến đấu, giáp và phím (2.2 đến 2.4), bước 0.9b, 0.10b và Go/No-Go (Phần 4).

- **Đã đổi ngày 31/12:** từ Horizon sang Java, Minecraft 1.20.1 và Forge 47.4.32 (2.4, 2.5, Phần 3 và Phần 4).

- **Việc tiếp theo:** build lần đầu trên GitHub Actions và bước 0.1 trên máy Windows của bạn.

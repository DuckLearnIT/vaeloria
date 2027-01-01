# Vaeloria: toàn bộ cốt truyện và thoại

Xuất từ bản mod 0.4.1. Gồm 3 phần: hướng dẫn cho người sửa, cốt truyện để hiểu bối cảnh, và toàn bộ chữ đang có trong game để sửa.

# Phần 1. Hướng dẫn cho AI sửa thoại

Bạn sẽ viết lại chữ trong một game RPG tiếng Việt, làm trên Minecraft 1.20.1. Chủ dự án thấy thoại hiện tại hơi sến và nghe giống tiểu thuyết. Cốt truyện giữ nguyên, chỉ đổi cách nói.

**Mục tiêu**

- Nghe như người thật nói chuyện: ngắn, thẳng, có lúc cụt, có lúc lạc đề.
- Ít ví von, ít câu triết lý, ít câu chốt kêu. Một người nói một câu hay trong cả game thì đáng nhớ, câu nào cũng hay thì thành sến.
- Nhân vật nói việc của họ, không tự giải thích cảm xúc của mình.
- Bỏ lối tả kiểu truyện xen giữa lời thoại, ví dụ: "Ông nhắm mắt, cần câu đặt trên đùi." Cần thì giữ tối đa vài chữ.
- Mỗi người một giọng. Garrick cộc và ít lời, Lyra nhanh và tò mò, trẻ con nói như trẻ con, quan chức nói dè chừng. Nông dân, lính và thương nhân không nói giống nhau.
- Câu người chơi chọn phải ngắn và trung tính, để ai chơi cũng thấy hợp.
- Câu dẫn truyện chỉ nói cái mắt thấy, tai nghe.

**Luật bắt buộc để đưa lại được vào game**

1. Chỉ sửa chữ nằm sau mã trong ngoặc vuông, ví dụ `[TH. tên người . mã câu]`. Giữ nguyên mã, không thêm, không bỏ, không gộp mã.
2. Mỗi mã nằm trọn trên một dòng. Dấu ¶ là chỗ xuống đoạn trong khung thoại, được thêm hoặc bỏ tùy ý.
3. Giữ mũi tên và phần sau nó ở cuối dòng, như `→ tới TH.garrick._toi`. Nó cho biết câu trả lời dẫn tới đâu.
4. Độ dài: thoại tối đa 300 ký tự, câu người chơi chọn tối đa 60, phụ đề cảnh cắt tối đa 110, việc cần làm tối đa 60. Ngắn hơn càng tốt.
5. Giữ nguyên tên người, tên đất, con số, năm tháng, phím bấm, và mọi manh mối giúp người chơi biết phải làm gì.
6. Không thêm tình tiết mới. Không để ai biết chuyện họ chưa thể biết ở thời điểm đó.
7. Trả về nguyên các dòng có mã của Phần 3, cả câu không đổi. Nếu dài quá thì làm từng mục 3.1, 3.2 và tiếp theo.

**Cách đọc**

- `hiện khi: dem:2` nghĩa là câu đó hiện ở bước thứ 3 của nhiệm vụ dem (đếm từ 0).
- `f:mist`, `f:seal_1` và tương tự là chuyện đã xảy ra. Dấu ! là chưa xảy ra.
- `t:night`, `t:rain` là ban đêm, trời mưa.

**Loại mã:** NV nhiệm vụ, CC cảnh cắt, TH thoại, VH câu nói vặt, TL thư và sổ, VV đồ vật, DD địa danh, VP vật phẩm, MA câu dẫn khác.

# Phần 2. Cốt truyện và nhân vật (chỉ để đọc, không sửa)

Cốt truyện gồm 5 hồi. Game hiện mới làm hồi 1 và hồi 2, nên phần chữ cần sửa ở Phần 3 chỉ thuộc hai hồi này. Chỗ nào trong game khác tài liệu lore thì giữ theo game.

## Tổng Quan Cốt Truyện Chính và Bốn Câu Hỏi Triết Lý

> *"Một kẻ phản diện hay không phải kẻ muốn hủy diệt thế giới. Hắn là kẻ đã nhìn thấy thế giới đang chết sớm hơn tất cả mọi người — và bị buộc phải đứng một mình quá lâu đến mức lời giải duy nhất hắn còn tin là một nhà tù êm ái."*

---

### 1. Cấu Trúc Kịch Bản 5 Hồi (Tuyến Tính Nhưng Đầy Bất Ngờ Tâm Lý)

Toàn bộ chiến dịch chính của **Vaeloria: Dư Âm Đại Lục** kéo dài khoảng **22 giờ chính tuyến** (và **49+ giờ** nếu đi đủ nhiệm vụ phụ, hầm ngục, bảng săn 16 tinh anh và quay lại các điểm ẩn bằng 4 phương tiện).

Điều làm cốt truyện Vaeloria khác biệt với các RPG tuyến tính thông thường là **đường cong lật ngược nhận thức về phản diện Cassian** qua bốn vương quốc:

| Hồi | Vùng đất | Câu hỏi trung tâm | Cách người chơi nhìn Cassian ở cuối hồi |
| --- | --- | --- | --- |
| **Hồi 1 & 2** | **Aurelia** *(Solbrook → Bạch Thành)* | *“Sự bình yên có đáng được mua bằng một lời nói dối chôn dưới giếng?”* | **Kẻ thù máu lạnh** đã đóng băng nửa làng Solbrook — nhưng Bạch Thành rõ ràng cũng đang che giấu một tội ác bẩn thỉu không kém. |
| **Hồi 3** | **Kazenori** *(Sông Sương → Đền Chìm)* | *“Khi một người cảnh báo thảm họa từ sớm nhưng bị bịt miệng, ai mới là kẻ gây ra thảm họa?”* | **Nạn nhân bị phản bội:** Dưới Đền Chìm, bạn đọc nhật ký của Cassian tuổi 24 — một học giả tận tụy từng quỳ xin các vương quốc cứu đất đai trước khi quá muộn. |
| **Hồi 4** | **Qasir** *(Sa Hải → Giếng Mỏ)* | *“Khi lòng tham biến máu của đất thành vàng, liệu con người có tự nguyện dừng lại không?”* | **Kẻ thực tế đến tuyệt vọng:** Nhìn cảnh Thương hội Hổ Phách vẫn khoan rút dù sa mạc đang nuốt làng mạc, bạn bắt đầu hiểu *tại sao* Cassian mất niềm tin vào sự tự giác của loài người. |
| **Hồi 5** | **Skjold & Vết Nứt Aether** | *“Một giấc ngủ không già đi nhưng vĩnh viễn không thể tỉnh — là cứu rỗi hay là cái chết dịu dàng?”* | **Bi kịch hoàn chỉnh:** Bạn tìm ra **lỗ hổng chí mạng** trong Thuật Tĩnh Miên. Bạn không hạ Cassian vì căm hận — bạn đánh bại ông để **ngăn ông vô tình giết chết chính những người ông đang cố cứu.** |

---

### 2. Sợi Dây Kết Nối Cá Nhân: Hành Trình Đánh Thức Solbrook

Để người chơi không cảm thấy mình đang đi "nhặt 4 viên đá ma thuật" vô hồn, mỗi **Mảnh Ấn** đều đem lại một **thay đổi hữu hình, đầy xúc động ngay tại quê nhà Làng Solbrook**:

1. **Sau Hồi 1 (Hạ Đội trưởng Vaelen ở Giếng Sâu):** Dòng sương xám quanh làng tan bớt; **nhóm 1** (bà chủ quán trọ, người giữ trạm ngựa, tiều phu) tỉnh lại — Solbrook sáng đèn trở lại, mở khóa **Ngựa Đèn** và bảng săn cơ bản.
2. **Sau Mảnh Ấn #1 (Aurelia — Bạch Thành):** **Nhóm 2** (dược sư, thợ cối xay, hai đứa trẻ song sinh của làng) tỉnh lại — mở quầy thuốc RPG cao cấp và chuỗi sửa cối xay.
3. **Sau Mảnh Ấn #2 (Kazenori — Đền Chìm):** **Nhóm 3** (người bán cá sông, nghệ nhân gốm, nhạc công quán trọ) tỉnh lại — mở quầy thực phẩm bậc 2–3 và âm nhạc quán trọ đổi sang giai điệu ấm áp hơn.
4. **Sau Mảnh Ấn #3 (Qasir — Giếng Mỏ):** **Nhóm 4** (thương nhân biên giới, trưởng làng) tỉnh lại — Solbrook đông vui như trước Đêm Thả Đèn, nhưng **lò rèn ở trung tâm làng vẫn còn lạnh lẽo vì Garrick vẫn ngủ**.
5. **Sau Mảnh Ấn #4 (Skjold — Tháp Chuông):** **Thợ rèn Garrick tỉnh lại cuối cùng** (vì đêm ấy ông đã hứng trọn luồng Tĩnh Miên nặng nhất để che chắn cho bạn). Cuộc trò chuyện giữa hai thầy trò bên lò rèn đỏ lửa trước khi bạn cưỡi **Cá Voi Mây** xuyên bão vào **Vết Nứt Aether** là đỉnh điểm cảm xúc ấm áp nhất trước trận chiến cuối.

---

### 3. Lựa Chọn Đạo Đức & Nguyên Tắc Không Phá Trình Tự

- **Không rẽ nhánh giả tạo:** Cốt truyện chính có một đường xương sống vững chắc dẫn tới Vết Nứt Aether, nhưng các lựa chọn lớn (như đứng về phe **Zara** hay **Dân Du Mục** ở Qasir, hay cách bạn trả lời **Vaelen** và **Cassian**) thay đổi giá cả thị trường, lời thoại nhân vật, danh hiệu và chi tiết trong đoạn kết hậu truyện.
- **Anti-sequence-breaking (Tôn trọng người thích khám phá trước):** Nếu bạn tự đi tìm một di tích hay hạ một con tinh anh trước khi NPC giao nhiệm vụ, NPC sẽ ngạc nhiên thật sự và có nhánh thoại riêng ghi nhận hành động của bạn thay vì bắt bạn đi làm lại từ đầu.

---

### 4. Kết Cục Chính & Thế Giới Hậu Truyện

Tại đỉnh **Tháp Dệt Trời**, thay vì dùng 4 Mảnh Ấn để đóng lại khung cửi như Triều đại Dệt Trời hay khóa chặt Tĩnh Miên như Cassian, bạn cùng **Lyra** (dùng bản đồ mạch sống mà cô đã vẽ suốt 4 vương quốc) và **sự chấp thuận phút cuối của Cassian** thực hiện nghi thức **Giải Khung (Unweaving)**:
- Phá hủy cơ chế van một chiều của 4 Trụ Ấn.
- Trả dòng Vân Mạch tự do trở lại tầng đất mặt khắp đại lục.
- Toàn bộ người ngủ trên khắp Vaeloria tỉnh giấc — kể cả những người đã ngủ hàng chục năm ở Skjold.
- **Cái giá thật sự:** Mùa màng sẽ không còn "phép màu nhân tạo", bầu trời Vết Nứt vẫn để lại vết sẹo tím nhạt nhắc nhớ 400 năm cũ, và các **Khe Nứt Dư Âm** nhỏ thỉnh thoảng vẫn mở ra ở các vùng đất — tạo lý do tự nhiên cho **phần chơi Hậu Truyện** (săn 4 Boss Hoang ở 4 hoang địa góc, mở Đảo Trời, và chinh phục Mạch Ngầm).

---

## Hồi 1 — Đêm Thả Đèn và Bóng Tối Dưới Giếng Sâu (Aurelia · Chương 1, Cấp 1–5)

> *"Học việc, nghe cho rõ: sắt muốn cứng phải qua lửa, nhưng người muốn sống thì đừng bao giờ ngoái lại nhìn tro lạnh. Cầm lấy búa — và chạy!"*  
> — **Lời cuối của Thợ rèn Garrick trước khi đóng sập cửa lò rèn đêm 15 tháng Chín**

---

### 1. Mở Màn: Đêm 15 Tháng Chín Năm 402 ĐT (Làng Solbrook)

Trò chơi mở ra không bằng một trận chiến lớn, mà bằng **một buổi tối bình yên đến nhói lòng** tại **Làng Solbrook** (Thung lũng Solbrook, nam Aurelia).

- Cối xay nước ven suối quay kẽo kẹt; mùi bánh mì vỏ tro và táo nướng bay dọc con đường lát đá cuội; những đứa trẻ cầm đèn giấy chạy qua sân lò rèn gọi bạn đi xem thả đèn.
- **10 phút đầu là phần chơi nhập vai tự nhiên (không tutorial cứng nhắc):**
  - Bạn giúp **Garrick** tôi nốt mẻ lưỡi kiếm tập luyện (học cách dùng đe & cảm giác đánh/né cơ bản ở sân tập).
  - Bạn mang chiếc đèn lồng đồng mới sửa lên đồi đưa cho **Lyra** — cô gái vẽ bản đồ lập dị đang ngồi đo gió cạnh bờ suối vì *“gió tối nay thổi ngược từ miệng Giếng Cổ lên, lạ lắm”*.
  - Đúng giờ Tý, trưởng làng thắp ngọn đèn đầu tiên. Hàng trăm đốm sáng vàng ấm bay lên bầu trời đêm thu.

#### Biến Cố Đêm Thả Đèn
Bất chợt, tiếng chuông đồng trên **Đỉnh Hương Ấn** (ngọn đồi phía sau làng) ngân lên **một hồi trầm đục không ai gióng**. Một làn sương màu xám bạc — không lạnh cắt da mà êm như tiếng ru — tràn từ Đỉnh Hương Ấn xuống thung lũng theo lòng suối.
- Đèn giấy trên trời đồng loạt tắt phụt và rơi xuống như tuyết đen.
- Người đứng ngoài đường từ từ khuỵu gối, gục đầu xuống bậc thềm như vừa ngủ thiếp sau một ngày dài. Không tiếng thét, không máu chảy — chỉ có **sự im lặng rợn người**.
- Giữa làn sương xuất hiện những bóng người mặc **áo choàng vải tro không phù hiệu** (**Hội Tịch Mạch**). Kẻ dẫn đầu cao lớn, giáp sắt xám khắc vết rạn băng — **Đội trưởng Vaelen** — ra lệnh: *“Không làm ai bị thương. Đưa người ngủ vào trong nhà, đắp chăn cho trẻ nhỏ. Đừng để ai chết cóng.”* (Chi tiết gây bối rối ngay từ phút đầu: bọn chúng không hành xử như quân cướp!)
- Tại xưởng rèn, sương xám tràn qua khe cửa. **Garrick** nhận ra ngọn lửa lò rèn đang đẩy lùi làn sương trong bán kính hai bước chân. Ông đẩy mạnh bạn ngã ra sau bệ than đang cháy đỏ, ném chiếc búa rèn cũ vào tay bạn, rồi tự mình bước ra chắn khung cửa gỗ để ngăn gió lùa dập lửa. Khi ngọn lửa tàn xuống cũng là lúc bình minh lên — **Garrick đứng dựa vào cột gỗ, mắt nhắm nghiền, hơi thở kéo dài hai phút một nhịp.**

---

### 2. Sáng Hôm Sau: Ba Mục Tiêu Đầu Tiên Của Hành Trình

Bạn bước ra khỏi xưởng rèn trong ánh nắng vàng nhạt nhưng kỳ lạ thay cả ngôi làng gần như không một tiếng gà gáy.
1. **Gặp lại Lyra bên bờ suối:** Lyra thoát nạn vì đang nấp trong hốc đá sát dòng nước chảy xiết (dòng nước động phá vỡ sự ngưng tụ của sương Tĩnh Miên). Cô cho bạn xem tấm bản đồ Solbrook vẽ dở: toàn bộ làn sương đêm qua không phải phép gọi từ trên trời, mà được **bơm lên từ Giếng Cổ dưới chân Đỉnh Hương Ấn**.
2. **Mở khóa Ngựa Đèn (Nhiệm vụ Trạm Ngựa):** Để kịp đuổi theo đoàn xe áo tro đang rút về hướng Giếng Sâu, bạn giúp lão quản ngựa **Bram** (một trong số ít người còn thức vì ngủ cạnh chuồng ngựa ấm) sửa lại **Xe Đèn Solbrook** bằng thanh sắt Garrick để lại. Đổi lại, Bram trao bạn chiếc **Còi Gọi Ngựa Đèn** và con ngựa đầu tiên — bờm nó lấp lánh ánh vàng ấm mỗi khi tiến gần dòng mạch lành.
3. **Thăm dò Đồi Bia Rêu & Đỉnh Hương Ấn:** Bạn tìm thấy dấu vết bùn đất của Hội Tịch Mạch dẫn thẳng xuống **Hầm Mộ Giếng Sâu** (hầm ngục cố định 3 tầng đầu tiên của game).

---

### 3. Hầm Mộ Giếng Sâu (3 Tầng — Câu Chuyện Kể Qua Kiến Trúc)

Hầm Mộ Giếng Sâu vốn không phải lăng mộ vua chúa — nó là **Trạm Xả Mạch Số 4 của Triều đại Dệt Trời**, về sau được triều đình Aurelia xây tường gạch phủ lên trên để giả làm hầm mộ cũ.

- **Tầng 1 — Tầng Mộ Giả (Cấp 1–2):** Quan tài đá rỗng, cờ rách mang gia huy Aurelia, và vài binh sĩ tuần tra áo tro canh giữ lối xuống. Trên tường có những mảnh giấy ghi chép của chính Hội Tịch Mạch: *“Liều lượng tại Solbrook nhẹ hơn dự tính 12%. Có một thợ rèn tự nguyện đón luồng sương để che cho đệ tử — ghi tên ông vào danh sách theo dõi nhiệt độ hằng tuần.”*
- **Tầng 2 — Hành Lang Van Cổ (Cấp 2–4):** Bức tường gạch Aurelia bị Hội Tịch Mạch đập vỡ để lộ ra kiến trúc hắc diện và ống đồng khổng lồ của Triều đại Dệt Trời. Dọc hành lang là **những bộ xương kỹ sư cổ bị xích bên cạnh bánh xe van** — bằng chứng đầu tiên cho thấy triều đình xưa từng giết người bịt miệng dưới này. (Câu đố nhỏ: xoay 3 van đồng theo thứ tự dòng chảy để hạ mực nước đen chặn lối xuống tầng 3.)
- **Tầng 3 — Đáy Giếng Sâu & Đấu Trường Đội Trưởng Vaelen (Cấp 5):** Một giếng tròn khổng lồ nơi một sợi Vân Mạch xanh lam đang rò rỉ yếu ớt như dây đàn sắp đứt. Chính giữa là **Đội trưởng Vaelen**, tay cầm thanh đại kiếm sắt phủ sương bạc.

---

### 4. Trận Đấu Với Đội Trưởng Vaelen & Bước Ngoặt Kết Chương 1

Trước khi giao chiến, Vaelen không chửi rủa bạn. Ông tháo mũ trụ, để lộ gương mặt người đàn ông khoảng 40 tuổi với hai vết sẹo bỏng lạnh trên gò má:
> *"Ta biết cậu là học trò của thợ rèn Garrick. Ta cũng từng có một đứa con gái nhỏ bằng tuổi cậu lúc nó mới tới làng. Nó chết ở Đầm Sậy năm 398 vì chứng Héo Mạch — hai tuần liền không thể uống nổi một ngụm nước vì đất dưới chân nhà đã chết. Ngài Cassian cho ta thấy: nếu ta không ru Solbrook ngủ đêm nay, mùa đông năm sau cả thung lũng này sẽ chết cạn như con gái ta. Rút kiếm đi, cậu bé — nếu cậu thắng ta, ta sẽ đưa chìa khóa Đỉnh Hương cho cậu. Nhưng hãy nhớ: đánh thức họ dậy nghĩa là cậu phải tìm cách cứu họ thật sự."*

- **Cơ chế Boss 2 giai đoạn:**
  - *Giai đoạn 1 (100%–70% máu):* Kiếm pháp kỵ sĩ Bạch Thành chuẩn mực — đòn chém ngang chậm có báo trước (viền trắng, đỡ đúng nhịp +25 Vân để phá thế).
  - *Giai đoạn 2 (dưới 70% máu):* Vaelen cắm kiếm xuống mạch băng dưới đáy giếng, phủ lớp sương Buốt lên lưỡi kiếm; xuất hiện đòn quét sóng băng viền đỏ bắt buộc né bằng `Left Alt`.
- **Kết cục Chương 1:** Khi gục xuống, Vaelen không chết ngay. Ông ném cho bạn **Chìa Khóa Van Xả** và **Bức Thư Niêm Phong Mang Dấu Triều Đình Aurelia** mà Hội Tịch Mạch đánh cắp được: *“Đem cái này tới Bạch Thành. Hỏi bọn chúng xem 300 năm nay bọn chúng đã chôn gì dưới Đồi Đá Trắng.”* Trước khi bạn kịp hỏi thêm, một luồng sương dịch chuyển của Hội Tịch Mạch kéo Vaelen biến mất khỏi đáy giếng.

#### Dư Âm Trở Về Solbrook
Bạn xoay Van Xả Đáy Giếng. Một luồng khí ấm yếu ớt dâng lên mặt đất. Khi bạn và Lyra chạy về làng, **nhóm dân đầu tiên của Solbrook bắt đầu cựa mình tỉnh dậy** — bà chủ quán trọ bật khóc khi thấy ánh mặt trời. Nhưng **Garrick vẫn chưa tỉnh**. Lyra kiểm tra mạch cổ tay ông và phát hiện: luồng Tĩnh Miên trên người Garrick không nối về Giếng Sâu Solbrook, mà nối thẳng tới **4 Trụ Ấn lớn của 4 vương quốc**.

Để đánh thức Garrick và cứu cả đại lục khỏi cái chết cạn mà Vaelen vừa nhắc tới, hai người buộc phải lên đường về phía Bắc thung lũng — hướng tới **Kinh đô Bạch Thành**.

---

## Hồi 2 — Bạch Thành và Lời Nói Dối Dưới Đồi Đá Trắng (Aurelia · Chương 2–3, Cấp 5–12)

> *"Mọi người đều khen tường thành Bạch Thành trắng như ngà voi. Không ai để ý rằng càng gần chân tường, cỏ càng mọc thưa và rễ cây đều mọc ngược ra ngoài — như thể mặt đất đang cố chạy trốn khỏi tòa thành này."*  
> — **Lyra, khi đứng trên đường cái quan Đồi Đá Trắng**

---

### 1. Chương 2: Hành Trình Qua Lòng Aurelia (Cấp 5–9)

Rời Thung lũng Solbrook, bạn và Lyra men theo đường cái quan đi sâu vào trung tâm **Vương quốc Aurelia**. Hành trình cố tình dẫn bạn đi qua năm tiểu vùng mang năm sắc thái hoàn toàn khác nhau của cùng một đất nước đang dần suy kiệt bên dưới lớp vỏ phồn hoa:

1. **Đồng Lúa Vàng & Làng Đồng Vàng (Cấp 3–6):** Từng là vựa lúa nuôi cả miền Nam, nhưng năm nay nửa cánh đồng phía tây có bông lúa trắng bệch không hạt. Tại đây bạn chạm trán **Trại Lính Đào Ngũ** — những người lính Bạch Thành bỏ ngũ sau khi bị ép đi niêm phong các giếng làng đang khô cạn. Viên đội trưởng đào ngũ hé lộ: *“Triều đình bảo chúng tôi đất khô là do trời hạn, nhưng tại sao cứ chỗ nào có cột đá trắng mới dựng là giếng cạn trước?”*
2. **Sông Liễu & Thị Trấn Bến Liễu (Cấp 4–7):** Quê hương của Lyra — một thị trấn sông náo nhiệt với chợ nổi và những rặng liễu rủ kín mặt nước. Cửa đập cổ của thị trấn đột ngột kẹt cứng khiến mực nước dâng bất thường. Khi giải câu đố **Cửa Đập Sông Liễu**, bạn phát hiện bên trong trục đá có khắc ký hiệu **cùng một thợ đúc đã làm Giếng Sâu Solbrook** — và dưới đáy sông sâu có một ngôi đền nhỏ chìm nghỉm (chưa xuống được, ghi chú trên bản đồ để sau có **Ốc Mạch** quay lại!).
3. **Rừng Phong Lâm (Cấp 5–8) & Cao Nguyên Cối Gió (Cấp 6–9):** Rừng lá đỏ nơi thú rừng bắt đầu nhiễm năng lượng rò rỉ (tinh anh **Hươu Gai Phong Lâm**), và cao nguyên gió lớn nơi các tháp canh cũ của Aurelia đã bỏ hoang từ đời vua trước.
4. **Đầm Sậy & Hầm Ngục Phụ: Cống Ngầm Cổ (Cấp 7–10):** Bức thư Vaelen để lại chỉ thẳng đến một nhà kho kín giấu trong hệ thống thoát nước cổ dưới Đầm Sậy. Đây là nơi **Elena — em gái của Cassian** — từng làm dược sư trước khi mất năm 374 ĐT. Trong căn phòng đá ẩm ướt cuối Cống Ngầm Cổ, bạn tìm thấy **hồ sơ bệnh án chứng Héo Mạch** và **nửa đầu Bản Hiệp Ước Đèo Sương (năm 124 ĐT)** có đóng dấu sáp đỏ của cả **Aurelia lẫn Kazenori**: hai nước đã đồng ý giấu nhẹm việc các Trụ Ấn vẫn đang hút cạn đất đai để giữ ngai vàng và tránh làn sóng bỏ thành di cư.

---

### 2. Chương 3: Kinh Đô Bạch Thành & Cuộc Đối Chất Với Tể Tướng (Cấp 9–12)

**Kinh đô Bạch Thành** hiện ra uy nghi trên đỉnh **Đồi Đá Trắng**: cột đá cẩm thạch cao vút, mái ngói xám xếp lớp, kỵ sĩ áo choàng trắng đứng dọc đại lộ. Mọi thứ sạch sẽ, trật tự và rực rỡ đến mức khó tin rằng cách đó vài dặm là những cánh đồng đang khô mạch.

#### Cuộc Gặp Với Tể Tướng Aldric
Nhờ giấy thông hành cổ của Lyra và bức thư niêm phong từ Vaelen, bạn được đưa vào sảnh đá trắng gặp **Tể tướng Aldric** — người nắm thực quyền thay nhà vua già yếu.
- Aldric không hề hoảng loạn khi thấy bản sao Hiệp Ước Câm Lặng. Ngược lại, ông mời bạn trà nóng và nói bằng giọng điềm tĩnh đến lạnh sống lưng:
  > *"Ta biết cậu nghĩ mình vừa vạch trần một âm mưu xấu xa. Vậy ta hỏi cậu: nếu ngày mai ta treo bản hiệp ước này giữa quảng trường và nói với ba vạn dân Bạch Thành rằng mặt đất dưới chân họ sẽ chết trong bốn mươi năm nữa, cậu nghĩ chuyện gì sẽ xảy ra? Lương thực bị vơ vét, người giết người tranh mảnh đất cuối cùng, vương quốc sụp đổ trong một mùa đông — sớm hơn cả cái chết của Vân Mạch. Ta nói dối để họ có thêm ba trăm năm làm lễ cưới, sinh con, và ăn bánh mì ấm. Cậu có giải pháp nào tốt hơn không?"*
- **Điểm đắt giá của kịch bản:** Aldric không phải tên bạo chúa ngu ngốc — lý lẽ của ông có sức nặng thực sự. Nhưng khi bạn chỉ ra rằng chính vì sự che giấu ấy mà một học giả trẻ tên Cassian bị dồn tới bước đường cùng và chọn ru ngủ cả nhân loại, Aldric im lặng rất lâu rồi giao cho bạn **Ấn Ký Xuống Hầm Bạch Thành**: *“Nếu cậu thực sự muốn lấy Mảnh Ấn thứ nhất để mở Đèo Sương và tìm cách khác, hãy tự xuống Hầm Bạch Thành mà chứng minh mình đủ sức đứng trước thứ mà Triều đại Dệt Trời để lại.”*

---

### 3. Hầm Bạch Thành & Trận Chiến Với Thạch Vệ Bạch Thành (Boss Vùng, Cấp 12)

Bên dưới sảnh đá trắng hoa lệ là **Hầm Bạch Thành** — nơi kiến trúc triều đình kết thúc đột ngột ở độ sâu 30 thước, nhường chỗ cho một đại sảnh hắc diện khổng lồ với **Trụ Ấn Phương Nam** cắm thẳng xuống lòng đất như một cây kim bạc dài trăm thước. Quanh chân trụ, đá trắng đã bị hút cạn màu, hóa thành cát xám vụn.

Người canh giữ Trụ Ấn là **Thạch Vệ Bạch Thành** — cỗ tượng đá khổng lồ cao gần bốn trượng do Triều đại Dệt Trời đúc để bảo vệ van mạch. Gương mặt nó không có mắt, chỉ có khe nứt dọc phát sáng ánh vàng nhạt; trên vai nó vẫn còn khắc dòng chữ cổ: *"Giữ yên khung cửi, chớ để kẻ phàm chạm kim."*

- **Cơ chế Boss 3 giai đoạn:**
  - *Giai đoạn 1 (100%–70%):* Đòn đập cột đá chậm nhưng nặng (báo trước 0,8s, viền trắng đỡ đúng nhịp để tích Vân & đập nứt lớp giáp đá ở gối).
  - *Giai đoạn 2 (70%–35%):* Thạch Vệ rút năng lượng từ Trụ Ấn, tạo sóng chấn động lan tròn trên mặt sàn (viền đỏ phải né) và gọi các mảnh đá rơi theo nhịp.
  - *Giai đoạn 3 (dưới 35%):* Lõi ngực hở ra, các đòn đánh nhanh hơn nhưng mỗi lần bạn phá thế choáng sẽ gây sát thương cực lớn.

---

### 4. Lấy Mảnh Ấn Thứ Nhất & Mở Cổng Đèo Sương

Khi Thạch Vệ sụp đổ thành đống đá lặng im, lõi Trụ Ấn mở ra, để lộ **Mảnh Ấn Thứ Nhất (Mảnh Địa Mạch — Sắc Vàng Đất)**. Bạn tách được phần lõi điều khiển mà không làm sập Trụ Ấn — lập tức áp suất hút tại Aurelia giảm đi một phần tư.

- **Quay về Làng Solbrook (Nhóm 2 tỉnh dậy):** Dược sư, thợ cối xay nước và hai đứa trẻ song sinh của làng mở mắt tỉnh dậy. Mạch suối Solbrook chảy mạnh trở lại; lò bánh mì đỏ lửa; cánh đồng quanh làng xanh tươi rõ rệt hơn.
- **Mở Cổng Đèo Sương:** Mang Mảnh Ấn Thứ Nhất tới **Cổng Đèo Sương** ở ranh giới Đông–Nam (cánh cổng đá từng đóng chặt suốt mấy chục năm từ sau vụ bất đồng với Kazenori). Mảnh Ấn cộng hưởng với ổ khóa cổ, cánh cổng nặng nề mở ra trong màn sương trắng dày đặc — phía bên kia là những bậc thang trà xanh mướt và tiếng sáo tre vẳng lại từ **Sơn quốc Sương Kazenori**.

---

## Hồi 3 — Sơn Quốc Sương và Bóng Hình Cassian Tuổi Trẻ (Kazenori, Cấp 10–22)

> *"Người ta nhớ đến Cassian như kẻ mặc áo tro tắt hết đèn làng Solbrook. Nhưng ở Kazenori, vẫn còn một bà lão làm gốm nhớ đến cậu thanh niên gầy gò năm 356 từng lội mưa suốt ba đêm chỉ để cứu một gốc trà cổ khỏi sạt lở."*  
> — **Ghi chép của Lyra tại Làng Trà Mây**

---

### 1. Bước Qua Đèo Sương: Một Thế Giới Của Nước, Tre Và Sự Câm Lặng

Vừa bước qua **Cổng Đèo Sương**, cảnh sắc thay đổi hoàn toàn so với đồng bằng nắng vàng của Aurelia: những đồi chè bậc thang xanh mướt uốn quanh vách đá vôi dựng đứng, mái nhà gỗ đỏ uốn cong, đèn lồng giấy treo dày đặc trên các cây cầu cong bắc qua **Sông Sương**.

Nhưng đằng sau vẻ thanh bình như tranh thủy mặc là một cuộc xung đột ngầm âm ỉ hàng thế kỷ giữa hai phe phái:
- **Thủ Đền Sương** (do đạo trưởng **Renji** đứng đầu, đóng trên **Đỉnh Torii**): Tầng lớp giữ đền mặc áo lam sẫm, mang mặt nạ gỗ sơn trắng khi hành lễ. Họ thi hành **Lệnh Cấm Đáy Sông** cực kỳ khắc nghiệt: bất kỳ ai lặn xuống vực sâu gần **Đền Chìm** đều bị tịch thu thuyền và trục xuất.
- **Phường Chài Sông Sương** (đóng tại **Làng Chài Sương**): Những người sống trọn đời trên mặt nước. Mười năm gần đây cá sông ngày càng ít, nước dưới đáy thỉnh thoảng nổi bọt lạnh như băng, nhưng Thủ Đền Sương vẫn khăng khăng đó là *"cơn giận của Thần Sương vì dân chài bất kính"*.

---

### 2. Hành Trình Mở Khóa Ốc Mạch & Bảy Tiểu Vùng Kazenori

1. **Bậc Thang Trà & Làng Trà Mây (Cấp 10–13):** Bạn giúp dân làng đánh đuổi toán **Thủy Tặc Cướp Chè** trốn từ sông lên đồi. Trưởng nhóm thủy tặc trước khi bỏ chạy cười khẩy: *“Bọn Thủ Đền cứ giả vờ thanh cao, chính bọn chúng mới khóa sạch kho gạo dưới Đền Chìm!”*
2. **Rừng Trúc Khê (Cấp 11–14):** Mê lộ tre dày đặc nơi sương làm sai lệch phương hướng — bạn phải lắng nghe tiếng gió qua ống tre rỗng để tìm lối ra và săn tinh anh **Sói Trúc** đang quấy phá tiều phu.
3. **Sông Sương & Làng Chài Sương — Mở Khóa Ốc Mạch (Cấp 12–16):** Tại bến thuyền, một con **Ốc Mạch** khổng lồ màu ngọc lam bị mắc kẹt trong lưới sắt có đóng dấu của Thủ Đền Sương (họ giăng lưới cố tình không cho loài ốc bơi ngược dòng về phía Đền Chìm). Bạn cùng người đứng đầu phường chài phá lưới cứu con ốc giữa trận phục kích của đám tuần đền. Cảm kích hơi ấm Vân Mạch trên tay bạn, con Ốc Mạch cho phép bạn cưỡi lên vỏ xoắn của nó — **mở khóa phương tiện thứ 2**: lướt ngược dòng xiết Sông Sương và tạo màng khí cho phép **lặn sâu thở dưới nước**!
4. **Lò Gốm Đỏ (Cấp 13–16) & Thạch Lâm Ngọc Thép — Hầm Phụ Hang Ngọc (Cấp 15–19):** Giữa rừng cột đá vôi cao chọc trời là **Hang Ngọc**, nơi khai thác quặng **Ngọc Thép** (nguyên liệu rèn vũ khí & giáp Bậc 2!). Trong phòng sâu nhất của Hang Ngọc, bạn tìm thấy một chiếc hũ gốm đỏ bị chôn kín có khắc tên **“Cassian · 357 ĐT”** — bên trong là chiếc la bàn đồng cũ và bức thư chưa gửi cho em gái Elena.
5. **Đầm Đèn Giấy & Thị Trấn Đèn Giấy (Cấp 16–19):** Bạn tới đúng dịp **Hội Đèn Giấy** và cuộc đua thuyền trên đầm. Đây là nơi bạn đối mặt trực tiếp với **Thủ Đền Renji** lần đầu tiên.

---

### 3. Cuộc Đối Đầu Ý Thức Hệ Với Renji (Kinh Đô Torii, Cấp 18–22)

Trên bậc đá dẫn lên **Kinh đô Torii** giữa biển mây, **Renji** chặn đường bạn cùng đội hộ đền. Khác với sự lạnh lùng chính trị của Tể tướng Aldric ở Aurelia, Renji là một người đàn ông kiệt sức vì gánh vác một lời thề truyền qua bảy đời sư phụ:
> *"Ngươi mang theo Mảnh Ấn của Aurelia, nghĩa là triều đình phương Nam đã phản bội Hiệp Ước Đèo Sương rồi sao? Mười bốn năm trước, một thằng nhóc học giả từ Bạch Thành tên Cassian cũng từng đứng đúng chỗ ngươi đứng hôm nay. Nó lén lặn xuống Đền Chìm, đọc sạch bia đá của tổ sư, rồi gào lên trước đại điện rằng chúng ta đang giết chết con cháu mình. Ta đã nghe lời trưởng lão trục xuất nó — và giờ nó biến thành con quái vật mặc áo tro đi ru ngủ cả làng mạc! Ngươi nghĩ ta sẽ để thêm một kẻ nữa chạm vào Đền Chìm sao?"*

Bạn không cần giết Renji. Sau một trận tỷ thí thử thách danh dự ngay trên cầu gỗ đỏ trước cổng Torii (hoặc khi bạn đưa chiếc hũ gốm của Cassian cùng bằng chứng nước sông đang đóng băng từ đáy lên), Renji hạ đoản đao xuống. Ông thừa nhận nỗi hối hận lớn nhất đời mình:
> *"Đêm ta đuổi Cassian xuống núi, trời đổ mưa lớn. Nó quay lại nói một câu mà mười bốn năm nay ta không ngủ nổi: ‘Nếu các ông nhất quyết khóa miệng giếng để người sống khỏi sợ, một ngày nào đó tôi sẽ khóa cả thế giới này lại để nó khỏi chết.’ Ta tưởng nó chỉ dọa…"*

Renji mở phong ấn mặt hồ, cho phép bạn cưỡi **Ốc Mạch** lặn xuống **Đền Chìm**.

---

### 4. Đền Chìm & Trận Chiến Với Thiên Cẩu Không Diện (Boss Vùng, Cấp 22)

**Đền Chìm** là một quần thể đền gỗ đỏ và cột đá vôi đã sụt xuống đáy hồ từ năm 210 ĐT, nhưng nhờ bong bóng khí của **Trụ Ấn Phương Đông**, các sảnh chính bên trong vẫn khô ráo một cách kỳ dị — ánh sáng mặt trời lọc qua mặt nước xanh rì đổ xuống những chiếc đèn giấy đã hóa thạch thành muối khoáng.

Dọc hành lang dẫn vào chính điện là **những trang nhật ký khắc vội trên cột đá của Cassian năm 356–358 ĐT**, cho thấy hình ảnh một con người hoàn toàn khác với kẻ phản diện bạn gặp ở Solbrook:
- Ông từng ghi chép tỉ mỉ tên từng đứa trẻ ở Làng Chài Sương bị ho ra sương lạnh.
- Ông từng thử thiết kế **ba bản vẽ sửa lại Trụ Ấn** mà không cần Tĩnh Miên — nhưng cả ba bản vẽ đều bị Hội đồng Bạch Thành và Thủ Đền cũ bác bỏ vì *"cần đóng cửa giao thương suốt năm năm để thực hiện"*.
- Trang cuối cùng viết bằng nét dao rạch sâu vào đá: *“Không ai muốn hy sinh năm năm thịnh vượng để mua năm trăm năm sống sót. Nếu họ không chịu dừng bước, ta buộc phải ru họ ngủ.”*

#### Boss: Thiên Cẩu Không Diện (*Faceless Tengu*)
Trong chính điện ngập sương là **Thiên Cẩu Không Diện** — nguyên là vị Đại Thủ Đền đời thứ ba của Kazenori, người đã tự nguyện hòa linh hồn vào Trụ Ấn Phương Đông để ngăn Đền Chìm sụp hoàn toàn xuống Mạch Ngầm năm 210 ĐT. Trải qua hai trăm năm bị dòng mạch rò rỉ ăn mòn, ông chỉ còn là một bóng hình khổng lồ khoác áo lông vũ đen xám, đeo chiếc mặt nạ gỗ trắng trơn không vẽ mắt mũi, cầm song phiến tạo gió cắt (hệ **Phong**).
- **Cơ chế chiến đấu:** Bay lướt cực nhanh giữa các cột gỗ, tạo lốc xoáy gây **Chảy máu** (khắc chế tốt bằng đòn hệ **Băng**); ở giai đoạn 2, mặt nạ vỡ làm đôi để lộ luồng ánh sáng xanh của Trụ Ấn, chuyển sang liên hoàn chém gió tầm trung có báo trước viền đỏ/trắng rõ rệt.

---

### 5. Mảnh Ấn Thứ Hai & Con Đường Sang Tây

Hạ gục Thiên Cẩu Không Diện giải thoát linh hồn vị Đại Thủ Đền cũ; ông cúi đầu tạ ơn trước khi tan thành những mảnh giấy đèn bay ngược lên mặt hồ. Bạn thu nhận **Mảnh Ấn Thứ Hai (Mảnh Thủy Sương — Sắc Lam Ngọc)**.

- **Tác động ở Kazenori:** Renji bãi bỏ vĩnh viễn Lệnh Cấm Đáy Sông; Phường Chài và Thủ Đền lần đầu tiên sau 200 năm cùng nhau thả đèn trên Sông Sương.
- **Quay về Làng Solbrook (Nhóm 3 tỉnh dậy):** Người bán cá sông, nghệ nhân gốm và nhạc công quán trọ tỉnh lại; quán trọ Solbrook bắt đầu vang lên khúc đàn sáo ấm áp.
- **Hướng đi tiếp theo:** Từ tấm bản đồ cũ tìm thấy trong Đền Chìm, Lyra chỉ ra rằng Trụ Ấn thứ ba nằm sâu trong **Giếng Mỏ của Liên bang Sa Hải Qasir** — nơi dòng Vân Mạch đang chảy ngược điên cuồng nhất toàn đại lục vì bị khai thác quá độ.

---

## Hồi 4 — Sa Hải Hổ Phách và Cái Giá Của Lòng Tham (Qasir, Cấp 20–34)

> *"Aurelia giấu sự thật vì sợ mất trật tự. Kazenori giấu sự thật vì giữ lời thề cổ. Còn ở Qasir, chẳng ai thèm giấu điều gì cả — họ biết đất đang chết, và họ đem bán từng mảnh xương của nó với giá cao nhất trước khi trời tối."*  
> — **Trưởng tộc Du Mục Tariq, bên đống lửa Thảo Nguyên Du Mục**

---

### 1. Bước Vào Liên Bang Sa Hải Qasir

Nếu Aurelia là sự giả tạo trang nhã và Kazenori là nỗi ân hận âm thầm, thì **Qasir** là một cú tát thẳng mặt bằng ánh nắng thiêu đốt, mùi gia vị cay nồng và tiếng leng keng của tiền bạc.

Vượt qua **Hẻm Đá Đỏ** (Cấp 20–23) — nơi những toán cướp sa mạc phục kích từ trên vách đá cao — bạn bước ra vùng cát rộng lớn đang bị xé đôi bởi cuộc xung đột gay gắt giữa hai thế lực:
- **Thương Hội Hổ Phách** (do nữ chủ hội sắc sảo **Zara** điều hành tại **Thị trấn Chợ Vòm** và **Kinh đô Hổ Phách**): Nắm độc quyền khai thác và buôn bán **Tinh Thể Vân Mạch** (Hổ Phách Bão) đào từ **Giếng Mỏ**. Chính thứ đá phát sáng này thắp đèn không khói cho ba vương quốc còn lại, tạo nên sự giàu có khổng lồ cho Qasir.
- **Các Bộ Tộc Du Mục** (đóng tại **Tiền đồn Du Mục** và **Làng Chà Là**): Những người chứng kiến từng giếng nước sa mạc khô cạn và **Biển Cát Lún** phình to thêm nửa dặm mỗi năm. Họ biết việc đào Hổ Phách Bão đang rút kiệt lớp da cuối cùng giữ chặt cát sa mạc.

---

### 2. Hành Trình Mở Khóa Lạc Đà Cát & Chạm Vào Sự Thật Sa Mạc

1. **Thảo Nguyên Du Mục & Tiền Đồn Du Mục — Mở Khóa Lạc Đà Cát (Cấp 21–24):** Để đi qua **Biển Cát Lún** tới Kinh đô Hổ Phách, Ngựa Đèn không thể bước nổi hai thước trên cát xoáy. Bạn tham gia **Cuộc Đua Lạc Đà Truyền Thống** của dân du mục (thử thách tốc độ + nhảy qua khe đá). Chiến thắng giúp bạn giành được sự tôn trọng của tộc trưởng và nhận con **Lạc Đà Cát** — loài thú có màng đệm khí ở móng, đi êm trên cát lún và **lướt vọt qua những khe đá hẹp**!
2. **Vườn Chà Là & Làng Chà Là (Cấp 22–26):** Hai dòng họ trong làng đang cầm gươm tranh nhau chiếc giếng ốc đảo cuối cùng chưa cạn. Khi điều tra, bạn phát hiện không phải họ kia trộm nước — mà một ống dẫn bí mật của Thương hội Hổ Phách đang hút nước ngầm về để làm mát máy khoan ở Giếng Mỏ!
3. **Đất Chợ Vòm & Thị Trấn Chợ Vòm (Cấp 24–27):** Khu chợ có mái vòm cát vàng rực rỡ nhất đại lục, nơi bạn gặp **Zara** lần đầu tiên. Không giống hình mẫu thương nhân béo phì tham lam sáo rỗng, Zara là một người phụ nữ khoảng 35 tuổi, từng lớn lên trong nạn đói sa mạc thời nhỏ:
   > *"Cậu học việc ạ, đám du mục bảo tôi đang giết sa mạc. Vậy cậu nhìn quanh Chợ Vòm này xem: hai nghìn đứa trẻ đang có cơm ăn, có trường học, có nước sạch mua từ sông Aurelia bằng tiền bán hổ phách. Đóng mỏ hôm nay, ngày mai một nửa thành phố này chết đói trước khi Vân Mạch kịp đứt. Tôi biết cái giếng đó đang hút cạn đất — tôi chỉ không tin có ai khác chịu nuôi dân Qasir nếu tôi dừng khoan!"*
4. **Biển Cát Lún (Hầm Phụ: Thuyền Chôn Cát, Cấp 26–30) & Đồng Muối Trắng (Cấp 27–30):**
   - Trong **Thuyền Chôn Cát** (xác một con tàu vận tải khổng lồ thời Triều đại Dệt Trời mắc cạn khi biển xưa rút đi), bạn tìm thấy **Sổ Giao Dịch Mật Của Hội Tịch Mạch**: hóa ra trước khi ra tay ở Solbrook, **Cassian từng đích thân tới Qasir thương lượng mua lại Giếng Mỏ để đóng vĩnh viễn** — nhưng Zara từ chối vì Hội đồng Liên bang không chịu từ bỏ nguồn thu. Chính khoảnh khắc bị từ chối ở Qasir đã đóng chiếc đinh cuối cùng vào niềm tin của Cassian đối với con người.
   - Trên **Đồng Muối Trắng** phẳng như gương, ảo ảnh nắng nóng hiện lên bóng dáng đoàn lữ hành mất tích — dẫn tới manh mối về lối vào bí mật phía sau **Lòng Hổ Phách**.

---

### 3. Lòng Hổ Phách, Giếng Mỏ & Xà Vương Hổ Phách (Boss Vùng, Cấp 34)

**Kinh đô Hổ Phách** được xây dọc theo vách một hố sụt khổng lồ có màu vàng cam rực rỡ như mật ong dưới nắng chiều. Chính giữa lòng hố là **Giếng Mỏ** — nơi hàng chục tầng giàn giáo gỗ dựng xung quanh **Trụ Ấn Phương Tây** đang bị thợ mỏ đẽo gọt trực tiếp vào lớp vỏ ngoài để lấy Hổ Phách Bão!

Vì lớp vỏ bảo vệ Trụ Ấn bị đẽo vỡ quá sâu, năng lượng Hỏa–Phong rò rỉ ra ngoài đã nuôi lớn một sinh vật cổ đại ngủ yên dưới đáy mỏ từ thời tiền sử: **Xà Vương Hổ Phách** — con rắn khổng lồ thân kết vảy pha lê hổ phách trong suốt, bên trong lồng ngực vẫn thấy rõ những mảng năng lượng Vân Mạch sôi sùng sục màu đỏ vàng.
- **Cơ chế chiến đấu:** Chui xuống nền cát rồi trồi lên theo vòng báo trước viền đỏ, phun luồng cát nóng gây **Cháy**, và dùng đuôi quét rộng (đỡ đúng nhịp để làm vỡ từng đốt vảy hổ phách, lộ thịt mềm gây sát thương chí mạng).

---

### 4. Lựa Chọn Khi Đóng Giếng Mỏ & Mảnh Ấn Thứ Ba

Sau khi hạ Xà Vương Hổ Phách và lấy **Mảnh Ấn Thứ Ba (Mảnh Sa Hỏa — Sắc Hổ Phách)**, Giếng Mỏ bắt đầu sập nhẹ và nguồn khai thác đại trà chấm dứt. Ngay cửa mỏ, **Zara** và **Tộc trưởng Du Mục** cùng chờ quyết định của bạn về **quyền kiểm soát phần tinh thể đã khai thác còn lại trong kho mỏ**:

- **Lựa chọn A — Giao kho dự trữ cho Thương hội Zara (Chuyển đổi mềm):** Zara dùng số tinh thể còn lại làm vốn chuyển đổi Chợ Vòm sang buôn gia vị, lụa và nước ngọt, giữ cho dân thành phố không đói trong năm đầu. → *Giá mua đồ và nguyên liệu rèn tại Chợ Vòm giảm 20%; dân du mục tỏ ra dè chừng và thất vọng nhưng không thù địch.*
- **Lựa chọn B — Trả kho dự trữ cho Dân Du Mục chôn lại xuống mạch cát (Phục hồi tự nhiên):** Dân du mục dùng tinh thể làm dịu các xoáy cát lún quanh Vườn Chà Là, cứu sống ba ốc đảo đang chết. → *Mở giảm giá đặc biệt cho nâng cấp Lạc Đà Cát & dược phẩm du mục; Zara thẳng thắn nói cô hiểu lựa chọn của bạn dù Chợ Vòm sẽ trải qua một mùa đông khốn đốn.*

*(Cả hai lựa chọn đều giữ nguyên đường chính tuyến sang Skjold, nhưng thay đổi rõ rệt không khí Qasir, giá giao dịch và câu thoại kết game!)*

- **Quay về Làng Solbrook (Nhóm 4 tỉnh dậy):** Trưởng làng và thương nhân biên giới tỉnh lại. Cả ngôi làng Solbrook gần như đã trở về nhịp sống xưa — chỉ còn **một căn nhà duy nhất vẫn tắt đèn: Xưởng Rèn của Garrick.**
- **Hướng về phương Bắc:** Chỉ còn một Trụ Ấn cuối cùng nằm trong vùng tuyết vĩnh cửu **Skjold** — nơi chính **Hội Tịch Mạch** đã từng thử nghiệm giấc Tĩnh Miên đầu tiên mười năm trước.

---

## Hồi 5 — Lãnh Địa Sương Sắt, Lỗ Hổng Tĩnh Miên và Đỉnh Tháp Dệt Trời (Skjold & Vết Nứt Aether, Cấp 32–45)

> *"Người Tĩnh Miên không già đi, cậu học việc ạ. Nhưng nhìn bàn tay cha tôi kìa — đầu ngón tay ông ấy bắt đầu đóng muối trắng rồi. Giấc ngủ này không giữ ông ấy sống. Nó chỉ làm cái chết diễn ra đủ chậm để kẻ ru ngủ tưởng mình đã thắng."*  
> — **Thủ lĩnh Torvald, trước Lò Sưởi chung của Pháo đài Skjold**

---

### 1. Bước Vào Skjold: Nơi Lửa Là Danh Dự

Vượt qua ranh giới phương Bắc, gió lạnh mang theo tinh thể tuyết sắc như mảnh thủy tinh đón bạn vào **Lãnh địa Sương Sắt Skjold** — vùng đất của rừng thông ngập tuyết, những nhà dài gỗ thông mùi nhựa cháy và các ngọn hải đăng đá đen soi xuyên bão tuyết.

Tại đây, bạn chứng kiến **hậu quả dài hạn đầu tiên của Thuật Tĩnh Miên**:
- Năm 395 ĐT (bảy năm trước Đêm Thả Đèn ở Solbrook), Cassian từng thuyết phục một nhánh của các tộc Skjold cho phép ông ru ngủ những người già và thương binh không qua khỏi mùa đông.
- **Tộc Lò Sưởi** (do thủ lĩnh râu bạc **Torvald** dẫn đầu) vẫn ngày đêm giữ ngọn lửa lớn giữa pháo đài để sưởi ấm cho những người đang ngủ, kiên quyết từ chối gia nhập Hội Tịch Mạch.
- **Nhánh Ly Khai** (những người từng đi theo Cassian) thì tin rằng chỉ khi cả đại lục ngủ hết thì lò lửa mới không bao giờ tắt.

---

### 2. Hành Trình Qua Skjold & Mở Khóa Cá Voi Mây (Cấp 32–42)

1. **Rừng Thông Tuyết & Tiền Đồn Thông (Cấp 32–35):** Những dấu chân khổng lồ in sâu trên tuyết dẫn vào khu rừng nơi thú dữ đã biến đổi vì rò rỉ mạch Băng.
2. **Thung Suối Nóng & Làng Suối Nóng (Cấp 33–36):** Một ốc đảo cỏ xanh kỳ diệu bốc hơi ấm giữa trời tuyết, hiện là trại tị nạn của những người chạy trốn khỏi các làng biên giới bị bão tuyết nuốt chửng. Tại đây, khi giúp các thầy thuốc địa phương kiểm tra một cụ già đã ngủ Tĩnh Miên suốt 7 năm, **Lyra phát hiện sự thật chấn động nhất cả game (Lỗ Hổng Tĩnh Miên):**
   - Tĩnh Miên không đóng băng sự sống bằng hư không — nó **rút một sợi Vân Mạch rất mảnh mỗi đêm** để duy trì thân nhiệt và hình hài người ngủ.
   - Bảy năm trước, khi Vân Mạch còn đủ dày, người ngủ trông như bất tử. Nhưng hai tháng gần đây, khi Vân Mạch tụt xuống ngưỡng nguy hiểm, **bàn tay của những người ngủ lâu nhất bắt đầu kết tinh thành muối lạnh không thể đảo ngược!**
   - **Nghĩa là kế hoạch của Cassian tự mâu thuẫn chết người:** nếu ông ru ngủ toàn bộ đại lục mà không phá bỏ Trụ Ấn, mạch vẫn sẽ cạn dần về 0 — và toàn nhân loại sẽ lặng lẽ hóa đá vĩnh viễn trong giấc mơ mà không có lấy một người thức để cứu!
3. **Đồng Săn Trắng (Cấp 34–38):** Cuộc đi săn tinh anh **Gấu Sương** giữa cơn bão tuyết mù mịt để lấy nguyên liệu rèn giáp bậc 4 chống lạnh.
4. **Vịnh Băng & Thị Trấn Hải Đăng — Mở Khóa Cá Voi Mây (Cấp 36–40):** Bến cảng băng nơi một con tàu cổ mắc kẹt trong sông băng xanh. Ba ngọn hải đăng trên vách đá cao đã tắt vì bão. Bạn leo vách băng thắp lại **3 Đèn Hiệu Vịnh Băng** — ánh lửa cam bùng lên gọi một đàn **Cá Voi Mây** khổng lồ màu lam trắng hạ xuống từ tầng mây. Con đầu đàn cho bạn cưỡi lên lưng — **mở khóa phương tiện thứ 4 (Bay, trần Y 200)**. Ban đầu vì gió rào cản vẫn mạnh, Cá Voi Mây chỉ bay an toàn trong bầu trời Skjold.
5. **Cao Nguyên Rune & Hầm Phụ Lò Rèn Cổ (Cấp 37–41):** Xưởng rèn huyền thoại nơi các thợ rèn phương Bắc 284 năm trước đã rèn cây búa đập vỡ Con Thoi Chính trong Đêm Đứt Khung Cửi. Bạn tìm thấy **công thức rèn vũ khí Bậc 4 (Sắt Sương)** và biết được **cách duy nhất để tháo Trụ Ấn mà không làm nổ Vết Nứt**: phải đưa đủ 4 Mảnh Ấn về trung tâm Tháp Dệt Trời cùng một lúc để giải áp đồng bộ!

---

### 3. Đêm Giữ Thành Lò Sưởi & Tháp Chuông Sông Băng (Cấp 40–45)

Biết bạn sắp chạm tay vào Mảnh Ấn cuối cùng, toàn bộ lực lượng **Hội Tịch Mạch** (do **Đội trưởng Vaelen** đã bình phục chỉ huy) mở cuộc tập kích đêm vào **Pháo đài Lò Sưởi** — không phải để tàn sát, mà để dập tắt Lò Sưởi chung và ru ngủ toàn bộ pháo đài trước khi bạn kịp lấy Mảnh Ấn #4.
- **Nhiệm vụ Giữ Thành Đêm Cuối:** Bạn cùng **Torvald** và chiến binh Skjold bảo vệ ba cửa gỗ thông suốt đêm bão tuyết. Khi bạn đưa cho Vaelen xem **mẫu muối lạnh đóng trên tay người ngủ 7 năm** và bản tính toán của Lyra, Vaelen sững người. Lần đầu tiên ông nghi ngờ chính Đại pháp sư của mình và ra lệnh rút quân: *“Nếu thứ ngươi cầm là thật… hãy mang nó thẳng lên Tháp Dệt Trời cho ngài Cassian thấy. Chính tay ông ấy phải nhìn thấy nó.”*

#### Hầm Chính: Tháp Chuông & Boss Người Gác Chuông Băng (Cấp 45)
Nằm giữa khe nứt xanh ngọc của **Sông Băng Chuông** là một tòa tháp chuông cao vút bị đóng băng nửa thân, nơi **Trụ Ấn Phương Bắc** nằm ngay bên trong quả chuông đồng khổng lồ. Người canh giữ là **Người Gác Chuông Băng** — một đại sư già từng là bạn đồng môn của Cassian, người tự trói mình vào dây chuông để tiếng ngân siêu trầm của nó giữ chặt mảnh băng không nứt vỡ.
- **Cơ chế chiến đấu:** Mỗi tiếng chuông gióng lên tạo sóng âm lan khắp đấu trường (phải nấp sau cột đá hoặc né chuẩn khung 0,25s); đòn búa chuông nặng xen kẽ mưa tinh thể băng (khắc chế cực tốt bằng vũ khí/tuyệt kỹ hệ **Hỏa**).

---

### 4. Garrick Tỉnh Giấc & Xuyên Bão Vào Vết Nứt Aether

Với **Mảnh Ấn Thứ Tư (Mảnh Hàn Chung — Sắc Băng Bạc)** trong tay, bạn trở về **Làng Solbrook** lần cuối trước trận chiến định mệnh.
- Cả bốn Mảnh Ấn rung lên đồng bộ khi bạn bước vào xưởng rèn. Lớp tro lạnh trên vai **Garrick** vỡ vụn thành ánh sáng ấm.
- Ông mở mắt, nhìn bàn tay chai sạn đầy sẹo chiến đấu của bạn — không còn là cậu học việc lóng ngóng đêm Thả Đèn nữa — rồi mỉm cười khàn giọng: *“Lò nguội lâu quá rồi. Nào, nhóm lại lửa đi — ta giúp con tôi lần cuối cây vũ khí trước khi con đi gặp Cassian.”* (Garrick mở dịch vụ rèn/cường hóa **+5 tối đa** và tặng bạn một mảnh **Bùa Than Ấm Solbrook**.)
- Đủ 4 Mảnh Ấn giúp **Cá Voi Mây** cộng hưởng toàn bộ bầu trời: giờ bạn có thể bay tự do ra cả 4 vương quốc cũ (tới những điểm quay lại trên đỉnh núi/cao nguyên) và **bay xuyên qua tường gió tím để đáp xuống Vết Nứt Aether tại tâm lục địa `(0, 0)`!**

---

### 5. Tháp Dệt Trời, Cuộc Đối Thoại Cuối Với Cassian & Kết Cục

**Vết Nứt Aether** là một hố thiên thạch năng lượng rộng 512 block, nơi đất đá vỡ vụn trôi lơ lửng giữa những tia sét tím trắng. Chính giữa là **Tháp Dệt Trời** — tòa tháp vỡ đôi của Triều đại Dệt Trời, nơi **Đại pháp sư Cassian** đứng một mình trước khung cửi hỏng, bao quanh là hàng chục ngọn đèn giấy tắt lửa ông tự tay nhặt về từ Solbrook.

#### Đối Thoại Trước Trận Chiến
Cassian không quay lưng kiêu ngạo. Ông trông già hơn tuổi 70 rất nhiều — hai bàn tay ông cũng đã bắt đầu đóng lớp muối trắng vì ông tự buộc mạch sống của mình làm "pin dự phòng" giữ cho dân Solbrook khỏi hóa đá:
> *"Cậu tới nhanh hơn ta tưởng, học trò của Garrick. Vaelen đã gửi bản ghi chép từ Skjold lên cho ta cách đây hai giờ. Ta đã kiểm tra lại… và con bé vẽ bản đồ đi cùng cậu tính đúng rồi. Mười năm nữa, không phải một trăm năm. Ta đã tính sai tốc độ suy kiệt."*
>
> *"Nhưng cậu nhìn bốn vương quốc cậu vừa đi qua mà xem: Aurelia vẫn giấu giếng, Kazenori vẫn sợ quá khứ, Qasir vẫn muốn bán đất. Nếu ta mở hết Tĩnh Miên và để cậu đập vỡ Khung Cửi, có chắc họ sẽ không lặp lại sai lầm của 400 năm trước không? Nếu cậu muốn đánh thức họ — hãy chứng minh cho ta thấy ý chí của thế hệ còn thức mạnh hơn nỗi tuyệt vọng của ta!"*

#### Trận Chiến Cuối: Đại Pháp Sư Cassian (3 Giai Đoạn — Tổng Hợp Toàn Bộ Kỹ Năng)
- **Giai đoạn 1 (100%–70% — Băng & Sương Tĩnh Miên):** Các vòng sương đóng chậm và thương băng tầm trung (đòi hỏi giữ thể lực & đỡ chuẩn).
- **Giai đoạn 2 (70%–35% — Dư Âm Ba Vương Quốc):** Cassian triệu hồi dư âm đòn đánh của 3 yếu tố Hỏa – Băng – Phong xoay vòng theo chu kỳ, buộc người chơi đọc màu báo trước và đổi nhịp tấn công.
- **Giai đoạn 3 (Dưới 35% — Khung Cửi Tan Vỡ):** Đấu trường nứt sáng ánh vàng lam; Cassian không còn giữ khoảng cách mà đánh cận chiến quyết liệt bằng cây trượng con thoi như một người muốn trao lại gánh nặng nếu bạn thực sự xứng đáng.

#### Cái Kết: Bình Minh Sau Đêm Dài
Khi Cassian quỳ xuống bên khung cửi vỡ, ông không xin tha cũng không trốn chạy. Ông nhìn bốn Mảnh Ấn phát sáng trên tay bạn và giao lại **Chìa Khóa Con Thoi Cuối Cùng**:
> *"Có lẽ lỗi lớn nhất của ta… là đã nghĩ chỉ một mình ta mới đủ sức thương thế giới này. Hãy làm đi — hãy để trời sáng."*

Bạn đặt 4 Mảnh Ấn vào lõi Tháp và kích hoạt **Nghi Thức Giải Khung**. Bốn cột sáng từ bốn phương cùng vươn lên trời rồi vỡ tan thành một cơn mưa bụi vàng ấm trải khắp 3.072 × 3.072 block lục địa. Cassian mỉm cười nghe tiếng chuông bình minh đầu tiên từ Solbrook vọng qua gió — rồi tan vào dòng Vân Mạch đang tự do chảy trở lại như một cái giá cuối cùng để vá kín tâm Vết Nứt.

#### Thế Giới Hậu Truyện (Post-Game)
- Toàn bộ người Tĩnh Miên ở Solbrook và Skjold đều tỉnh giấc.
- Cổng nối vào **4 Hoang địa góc** mở hoàn toàn để săn **4 Boss Hoang** và khám phá toàn bộ **Mạch Ngầm**.
- Lyra vẽ xong trang đầu tiên của **Tấm Bản Đồ Thời Đại Mới** — để trống rìa ngoài Biển Bão, vì lần đầu tiên sau 400 năm, bầu trời phía ngoài đại dương bắt đầu hửng một vệt sáng nhỏ.

---

## Bộ Ba Trung Tâm: Người Học Việc, Lyra và Thợ Rèn Garrick

---

### 1. Người Học Việc — Nhân Vật Chính (*The Apprentice*)

- **Tuổi:** Khoảng 19–20 tuổi (năm 402 ĐT).
- **Xuất thân:** Không phải hoàng tử thất lạc, không phải "người được chọn" mang tiên tri thần thánh. Bạn là một đứa trẻ mồ côi khoảng 2 tuổi bị bỏ lại trong một chiếc giỏ tre bên bờ suối gần rìa **Đầm Sậy** vào mùa thu năm 384 ĐT — khi chứng Héo Mạch giết chết nhiều cư dân biên giới — và được **Garrick** bế về nuôi tại Làng Solbrook.
- **Đặc điểm nhận dạng:**
  - Lòng bàn tay chai sạn từ năm 12 tuổi vì quai búa và kéo ống bễ lò rèn; mu bàn tay trái có một vết sẹo bỏng nhỏ hình lưỡi liềm từ lần đầu tự tôi dao hỏng.
  - Luôn mang bên hông **Chiếc Đèn Lồng Đồng Nhỏ** và cuốn **Sổ Tay Lữ Khách** đóng bìa da do Garrick khâu tay.
- **Lý do bạn đặc biệt (Nhưng hoàn toàn hợp lý với quy luật thế giới):**
  - Không phải vì "dòng máu phép thuật", mà vì **suốt 18 năm sống ngay cạnh ngọn lửa lò rèn trên miệng Giếng Sâu Solbrook**, cơ thể bạn đã quen tự nhiên với nhịp rung của cả **Hỏa** (lò rèn) lẫn **Vân Mạch** rò rỉ từ dưới giếng. Khi Garrick đẩy bạn vào sau lò lửa Đêm Thả Đèn, hơi nóng lò và sức bền của đôi tay rèn đã giúp bạn kháng cự lại làn sương Băng Tĩnh Miên.
- **Cung tâm lý (Character Arc):**
  - *Đầu game (Solbrook):* Chỉ có một mục tiêu giản dị và cá nhân nhất — **đánh thức ông thầy Garrick và những người hàng xóm mình yêu quý**.
  - *Giữa game (Aurelia → Qasir):* Khi tận mắt thấy lời nói dối của Bạch Thành, nỗi ân hận của Kazenori và lòng tham ở Qasir, bạn dần hiểu thế giới không chia rạch ròi thành "người tốt – kẻ xấu".
  - *Cuối game (Skjold → Vết Nứt):* Từ một thợ học việc sợ mất gia đình nhỏ, bạn trở thành **người cầm búa rèn lại nhịp chảy cho cả đại lục** — không phải bằng quyền uy vua chúa, mà bằng sự bền bỉ của người lao động bình thường từ chối buông tay.

---

### 2. Lyra — Người Vẽ Bản Đồ Của Những Vùng Đất Bị Xóa

- **Tuổi:** 23 tuổi · **Quê quán:** Thị trấn Bến Liễu (Sông Liễu, Aurelia).
- **Ngoại hình:** Dáng mảnh, tóc buộc gọn bằng dây da cũ hay gài kèm hai chiếc bút chì than, áo choàng vải xanh chàm bạc màu nắng, luôn đeo ống đựng bản đồ bằng đồng sau lưng và một cặp kính lúp đồng treo trước ngực. Ngón tay trỏ tay phải luôn lấm mực xanh không bao giờ rửa sạch hẳn.
- **Tính cách:** Tò mò đến liều lĩnh, nói nhanh khi gặp điều mới lạ, cực kỳ ghét bị ai bảo *"chuyện đó không cần biết đâu"*. Bề ngoài hay đùa tếu để giấu căng thẳng, nhưng hễ nhắc đến bản đồ hay gia đình, giọng cô lập tức trầm hẳn xuống.
- **Quá khứ ẩn (Hé lộ khi quay lại Đền Chìm Sông Liễu bằng Ốc Mạch):**
  - Cha mẹ Lyra vốn là **kỹ sư thủy lợi của Bến Liễu**. Năm 389 ĐT (khi Lyra 10 tuổi), họ phát hiện mực nước Sông Liễu tụt bất thường vào ban đêm và lén lặn xuống tìm hiểu khe nứt dưới Cửa Đập Cổ — họ không bao giờ ngoi lên nữa. Triều đình Bạch Thành kết luận đó là "tai nạn đuối nước" và ra lệnh đóng khóa ngăn hầm đập.
  - Từ ngày đó, Lyra quyết tâm **vẽ lại mọi con sông, mọi giếng cổ và mọi vết rạn của Vaeloria** để chứng minh cha mẹ cô không chết vì bất cẩn.
- **Vai trò trong hành trình (Đồng hành cốt truyện & bản đồ):**
  - Là bộ não phân tích của hai người: dịch bia cổ Triều đại Dệt Trời, cập nhật bản đồ 4 vương quốc, ghi chép Sổ Tay Lữ Khách và là người tính ra **Lỗ Hổng Tĩnh Miên** tại Làng Suối Nóng Skjold.
  - **Cung tâm lý:** Ban đầu Lyra đi theo bạn vì muốn tìm câu trả lời cho cái chết của cha mẹ và thỏa cơn khát sự thật; dần dần cô nhận ra **bản đồ không chỉ để ghi lại những gì đã mất, mà để dẫn đường cho những người còn sống bước tiếp.**
- **Câu thoại đặc trưng:** *"Nếu một vùng đất bị xóa khỏi bản đồ của nhà vua, điều đó chỉ có nghĩa là dưới lớp cỏ ở đó chắc chắn có thứ rất đáng để chúng ta đào lên."*

---

### 3. Thợ Rèn Garrick — Người Giữ Than Cuối Cùng Của Solbrook

- **Tuổi:** 54 tuổi · **Nghề nghiệp:** Thợ rèn trưởng Làng Solbrook.
- **Ngoại hình:** Cao lớn, vai rộng hơi gù vì bốn mươi năm đứng trước đe, râu ngắn lốm đốm bạc, tạp dề da bò cháy sém nhiều chỗ. Cánh tay trái có một hình xăm cũ đã bị ông tự dùng sắt nung xóa mờ từ lâu — dấu ấn của **Xưởng Đúc Hoàng Gia Bạch Thành**.
- **Tính cách:** Nói ít, nghiêm khắc khi dạy rèn (*“đập lệch một li thì khi ra trận lệch một mạng”*), nhưng đêm đông nào cũng lén bỏ thêm ổ bánh mì vỏ tro vào túi áo khoác của bạn. Ông không bao giờ khen thẳng mặt; lời khen lớn nhất của ông chỉ là một cái gật đầu và câu: *"Tạm được rồi. Đem đi tôi nước đi."*
- **Bí mật quá khứ (Hé lộ qua các mảnh thư ở Bạch Thành & Cao Nguyên Rune):**
  - Ba mươi năm trước, Garrick từng là **thợ rèn giỏi nhất của Xưởng Đúc Hoàng Gia Bạch Thành**. Năm 372 ĐT, Tể tướng tiền nhiệm ra lệnh cho ông rèn **những cánh cửa khóa sắt khổng lồ** để bịt kín Giếng Sâu số 4 ở Solbrook và nhốt luôn một nhóm thợ mỏ vừa phát hiện ra Mạch Ngầm bên dưới.
  - Garrick từ chối, đập nát bản vẽ ngay trước mặt quan giám sát, tự nung mờ dấu hoàng gia trên cánh tay và bỏ trốn về phía Nam — chọn sống phần đời còn lại ngay tại **Làng Solbrook**, trên chính miệng Giếng Sâu ấy, như một cách chuộc lỗi thầm lặng: *“Ta không phá được cái giếng đó, thì ta ở đây canh chừng cho dân làng này sống yên ổn.”*
  - Năm 384 ĐT, khi đi gom sắt vụn gần Đầm Sậy, ông nhặt được bạn — đứa trẻ duy nhất còn khóc giữa một xóm nhỏ vừa chết vì Héo Mạch — và đặt bạn nằm cạnh lò than ấm của mình.
- **Ý nghĩa của việc Garrick tỉnh dậy CUỐI CÙNG:**
  - Trong Đêm Thả Đèn, Garrick không bị bất ngờ. Ông nhận ra ngay mùi sương từ Giếng Sâu. Ông cố tình đứng chắn cửa và hít trọn luồng áp suất nặng nhất để lò lửa không tắt và bạn được sống.
  - Khi đủ 4 Mảnh Ấn đánh thức ông trước trận chiến cuối cùng, cảnh ông lần đầu tiên gọi bạn là **"bậc thầy rèn"** thay vì "học việc" và cùng bạn đập những nhát búa cuối lên vũ khí Bậc 4 +5 là điểm neo cảm xúc mạnh nhất toàn bộ trò chơi.
- **Câu thoại đặc trưng:** *"Thép không sợ lửa mạnh, chỉ sợ lửa chập chờn. Làm người cũng vậy."*

---

## Đại Pháp Sư Cassian, Đội Trưởng Vaelen và Hội Tịch Mạch

---

### 1. Đại Pháp Sư Cassian — Kẻ Ru Ngủ Thế Giới (*The Archivist of Stillness*)

- **Tuổi:** 70 tuổi (nhưng trông như ngoài 80 vì tự rút sinh lực nuôi giấc ngủ Solbrook).
- **Ngoại hình:** Dáng cao gầy hơi mảnh, mặc áo choàng dài màu xám tro viền chỉ bạc sờn mép — không hề có vương miện hay trang sức hào nhoáng. Mắt sâu màu xám nhạt, giọng nói trầm, chậm và kỳ lạ thay luôn mang sự kiên nhẫn của một người thầy cũ. Trong trận cuối tại Tháp Dệt Trời, nếu nhìn kỹ khi ông giơ tay cầm cây trượng Con Thoi, **cả mười đầu ngón tay ông đã đóng lớp tinh thể muối trắng lạnh**.
- **Hành trình tha hóa bi tráng (Vì sao ông KHÔNG phải kẻ ác rỗng tuếch):**
  1. **Tuổi 24–36 (Học giả tận tụy):** Xuất thân từ gia đình thường dân ở Bến Liễu, Cassian vào Học viện Lưu Trữ Bạch Thành nhờ trí nhớ phi thường. Khi phát hiện Vân Mạch đang cạn, ông đi bộ suốt 12 năm qua cả 4 vương quốc, tự tay vẽ ba phương án cải tạo Trụ Ấn hoàn toàn hòa bình.
  2. **Tuổi 36 (Bị bịt miệng):** Hội đồng Bạch Thành đốt báo cáo của ông; Thủ Đền Kazenori trục xuất ông khỏi Đỉnh Torii trong đêm mưa; Thương hội Qasir cười vào đề nghị đóng mỏ của ông.
  3. **Tuổi 42 (Nỗi đau cá nhân — Cái chết của Elena):** Em gái ruột **Elena** — người duy nhất tin tưởng ông — qua đời ở Đầm Sậy vì chứng Héo Mạch khi mới 29 tuổi. Cassian ôm thi thể em gái suốt hai ngày trong Cống Ngầm Cổ và nhận ra: *“Triều đình không cứu được em ấy. Các vị thần không cứu được em ấy. Sự tử tế của ta cũng không cứu được em ấy.”*
  4. **Tuổi 49–70 (Kiến trúc sư của Tĩnh Miên):** Cassian đi tới kết luận tàn nhẫn nhưng lạnh lùng hợp logic: **con người không thể tự dừng lòng tham để cứu mình; cách duy nhất để giữ họ sống qua cơn hấp hối của Vân Mạch là đặt cả lục địa vào một giấc ngủ không đau, không già, tiêu thụ tối thiểu năng lượng — chờ vài trăm năm cho đất tự hồi phục.**
- **Điểm mù bi kịch (Sai lầm chí mạng của người thiên tài cô độc):**
  - Vì quá đau lòng và cắt đứt liên lạc với thế giới bên ngoài suốt hai mươi năm sống ở Vết Nứt, Cassian tin vào mô hình toán học năm 395 ĐT của mình — bỏ sót sự thật rằng **4 Trụ Ấn cũ không hề dừng hút mạch khi dân chúng ngủ**, nên tốc độ suy kiệt vẫn nhanh gấp mười lần ông tính!
  - Khi nhận ra mình sai ở Hồi 5, ông vẫn đấu với bạn một trận thật sự — không phải vì cố chấp, mà vì **ông cần chắc chắn rằng thế hệ người thức đủ mạnh để làm điều mà cả đời ông đã thất bại: buộc 4 vương quốc thay đổi.**
- **Câu thoại đắt giá nhất:** *"Đừng gọi ta là kẻ cướp đi giấc mơ của họ. Ta là kẻ duy nhất quỳ xuống nhặt những chiếc đèn giấy tắt lửa trên mặt đất khi tất cả các ngươi chỉ biết nhìn lên trời."*

---

### 2. Đội Trưởng Vaelen — Thanh Kiếm Áo Tro

- **Tuổi:** 42 tuổi · **Xuất thân:** Cựu Đội trưởng Kỵ sĩ Tuần Tra Bạch Thành (Aurelia).
- **Ngoại hình:** Cao lớn, giáp tấm sắt xám cũ đã cạo sạch phù hiệu hoa lúa của hoàng gia Aurelia; nửa gò má trái mang hai vết sẹo bỏng lạnh do từng lao vào cứu người trong một vụ rò rỉ mạch ở Đầm Sậy.
- **Động cơ sâu xa:** Năm 398 ĐT, con gái 8 tuổi của Vaelen (**Mira**) mắc chứng Héo Mạch. Vaelen quỳ trước Sảnh Trắng xin Tể tướng mở kho dược phẩm và chuyển dân rời khỏi vùng rò rỉ, nhưng bị từ chối với lý do *"không được gây hoang mang trước mùa thu thuế"*. Sau khi Mira mất, Vaelen cởi áo choàng trắng của Bạch Thành, tìm đến Cassian và thề bảo vệ kế hoạch Tĩnh Miên bằng thanh kiếm của mình.
- **Nguyên tắc cá nhân:** Vaelen đặt ra **Điều Luật Không Đổ Máu Vô Ích** cho đội tuần tra Hội Tịch Mạch: khi ru ngủ một ngôi làng, phải đưa người ngủ vào trong nhà, đắp chăn và kiểm tra bếp lửa để không xảy ra hỏa hoạn.
- **Cung tâm lý xuyên 5 hồi:**
  - *Hồi 1 (Giếng Sâu):* Đối thủ đầu tiên đáng gờm của bạn — thua nhưng ném lại bức thư mật của Bạch Thành để bạn tự đi kiểm chứng sự thật.
  - *Hồi 5 (Pháo đài Lò Sưởi):* Khi thấy tận mắt vết muối lạnh trên tay người ngủ Skjold, Vaelen chọn **lương tri thay vì lòng trung thành mù quáng**, rút quân và gửi báo cáo thẳng lên Tháp Dệt Trời cho Cassian.
  - *Hậu truyện:* Vaelen ở lại **Làng Suối Nóng Skjold** giúp chăm sóc người tị nạn và dạy kiếm pháp cho lính gác trẻ để chuộc lỗi cho Đêm Thả Đèn ở Solbrook.

---

### 3. Học Sĩ Mirella — Cánh Tay Trái Của Cassian

- **Tuổi:** 38 tuổi · **Xuất thân:** Cựu nữ đạo sĩ lưu trữ bị khai trừ khỏi Đỉnh Torii (Kazenori).
- **Vai trò:** Người trực tiếp vận hành các **Đỉnh Hương Ấn** và quản lý sổ sách theo dõi thân nhiệt của toàn bộ người Tĩnh Miên. Khác với Vaelen thiên về hành động, Mirella là người cuồng tín nhất với toán học của Cassian — cô tin cảm xúc là thứ khiến con người yếu đuối.
- **Xung đột nội bộ trong Hội Tịch Mạch:** Sau khi Vaelen gửi báo cáo từ Skjold lên Tháp Dệt Trời, Mirella cố giấu không cho Cassian đọc vì sợ ông dao động; chính sự xung đột giữa Vaelen (người muốn cứu sống dân thường) và Mirella (người muốn bảo vệ sự hoàn hảo của kế hoạch) làm Hội Tịch Mạch rạn nứt ngay trước trận chiến cuối cùng.

---

### 4. Cấu Trúc & Quy Tắc Của Hội Tịch Mạch (*Order of the Still Vein*)

- **Thành phần:** Khoảng 120–150 thành viên rải rác khắp 4 vương quốc — phần lớn là **nạn nhân cũ của bốn chế độ**: nông dân mất ruộng ở Aurelia, dân chài bị trục xuất ở Kazenori, thợ mỏ phổi hỏng ở Qasir, và nhánh tộc mất người thân trong bão băng ở Skjold.
- **Trang phục:** Áo choàng vải thô màu tro bếp (không nhuộm, để biểu thị sự từ bỏ màu cờ 4 vương quốc), thắt lưng buộc một chiếc chuông nhỏ đã tháo quả lắc (chuông không kêu — biểu tượng của *Tĩnh Miên*).
- **Mật ngữ chào nhau:** *"Đêm dài sắp qua."* — *"Hãy giữ đèn nhỏ."*

---

## Các Lãnh Tụ Vương Quốc và Nhân Vật Then Chốt

> *Mỗi vị lãnh tụ đại diện cho một cách phản ứng rất "người" trước khủng hoảng sinh tồn: che giấu để giữ trật tự (Aldric), bám víu truyền thống trong hối hận (Renji), đánh đổi tương lai lấy cơm ăn hôm nay (Zara), và kiên cường chống chọi bằng danh dự (Torvald).*

---

### 1. Tể Tướng Aldric — Người Gác Cửa Của Lời Nói Dối (Aurelia)

- **Tuổi:** 58 tuổi · **Địa điểm:** Sảnh Trắng, Kinh đô Bạch Thành.
- **Ngoại hình:** Áo lễ trắng viền vàng phẳng phiu không một nếp nhăn, tóc chải ngược gọn gàng, luôn đeo một chiếc nhẫn ấn bằng đá vôi trắng khắc hình bông lúa gãy nửa.
- **Bản chất tâm lý:** Không phải kẻ tham ô hay tàn bạo vì khoái cảm. Aldric sống cực kỳ khắc khổ (bữa tối của ông chỉ có bánh mì khô và súp cải), làm việc 16 tiếng mỗi ngày vì tin sâu sắc rằng **con người không chịu nổi sự thật trần trụi**. Ông coi mình là "người gánh tội thay cho ba vạn dân lành" để họ được sống yên bình thêm vài thập kỷ nữa.
- **Điểm yếu:** Coi thường khả năng tự đứng dậy của dân thường. Khi bạn hạ **Thạch Vệ Bạch Thành** và đưa ánh sáng trở lại Solbrook, lần đầu tiên trong đời Aldric thừa nhận: *“Có lẽ ta đã già đến mức chỉ còn thấy nỗi sợ của con người mà quên mất lòng dũng cảm của họ.”*

---

### 2. Đại Thủ Đền Renji — Người Đeo Mặt Nạ Của Bảy Đời Lời Thề (Kazenori)

- **Tuổi:** 47 tuổi · **Địa điểm:** Kinh đô Torii, Đỉnh Torii.
- **Ngoại hình:** Cao thanh thoát, mặc áo lam sẫm thêu hoa văn sóng nước bạc, lưng giắt song đoản đao Ngọc Thép. Khi tiếp khách lạ luôn đeo chiếc mặt nạ gỗ sơn trắng chỉ khoét hai khe mắt; chỉ tháo mặt nạ khi nói sự thật.
- **Quá khứ:** Từng là bạn cùng bàn trà với Cassian trong ba tháng ngắn ngủi năm 356 ĐT khi Cassian tới Kazenori tra cứu sử liệu. Chính Renji năm đó (lúc mới 33 tuổi, vừa nhậm chức Thủ Đền) đã tự tay ký lệnh trục xuất Cassian dưới áp lực của Hội đồng Trưởng lão Đỉnh Torii.
- **Nỗi dằn vặt:** Mỗi tối mưa, Renji vẫn pha hai chén trà Sương — một chén đặt trước cửa đền nhìn xuống Sông Sương, nơi ông từng đuổi người bạn duy nhất dám nói sự thật.
- **Sau Hồi 3:** Trở thành đồng minh vững chắc nhất của bạn ở phương Đông, mở kho Ngọc Thép của Đỉnh Torii để giúp rèn trang bị Bậc 2 và hòa giải 200 năm thù hận với Phường Chài.

---

### 3. Nữ Chủ Hội Zara — Con Buôn Biết Đếm Giá Của Một Mạng Người (Qasir)

- **Tuổi:** 35 tuổi · **Địa điểm:** Thị trấn Chợ Vòm & Kinh đô Hổ Phách.
- **Ngoại hình:** Da rám nắng, khăn choàng lụa đỏ chàm quấn khéo léo chống bụi cát, tay đeo ba chiếc vòng đồng khắc vạch chia trọng lượng (cô có thể cân chính xác một viên Hổ Phách chỉ bằng cách tung nhẹ trên lòng bàn tay).
- **Quá khứ:** Sinh ra trong một gia đình vận chuyển nước nghèo ở rìa Đồng Muối Trắng. Năm 11 tuổi, cha mẹ cô chết khát trong một cơn bão muối khi thương đoàn lớn bỏ rơi họ giữa đường. Zara thề hai điều: *một là không bao giờ để bản thân nghèo nữa, hai là xây cho Chợ Vòm những giếng nước và trường học để không đứa trẻ nào phải chết khát như gia đình mình.*
- **Nghịch lý đạo đức:** Cô biết rõ Giếng Mỏ đang giết chết sa mạc, nhưng cô cũng biết rõ nếu đóng mỏ đột ngột mà không có nguồn thu thay thế, nửa dân số Chợ Vòm sẽ chết đói trong một năm. Vì thế cô phản ứng cực kỳ sắc bén với những lời dạy đạo đức suông — và chỉ thực sự nể bạn khi bạn tự tay hạ **Xà Vương Hổ Phách** và đưa ra giải pháp phân bổ kho dự trữ rõ ràng.

---

### 4. Tộc Trưởng Tariq — Tiếng Nói Của Cát Và Nước (Qasir)

- **Tuổi:** 61 tuổi · **Địa điểm:** Tiền đồn Du Mục (Thảo Nguyên Du Mục).
- **Ngoại hình:** Gầy gò rắn rỏi như cành keo khô, khăn trùm đầu màu cát bạc, đôi mắt nheo lại vì sáu mươi năm nhìn đường chân trời nắng gắt.
- **Vai trò:** Người dẫn dắt liên minh các bộ tộc Du Mục và là bậc thầy thuần dưỡng **Lạc Đà Cát**. Ông không ghét sự giàu có của Chợ Vòm — ông chỉ nhắc đi nhắc lại một chân lý giản đơn: *“Vàng không trồng ra chà là, và hổ phách không uống thay nước được.”*

---

### 5. Thủ Lĩnh Torvald — Ngọn Lửa Không Tắt Của Skjold

- **Tuổi:** 52 tuổi · **Địa điểm:** Pháo đài Lò Sưởi (Skjold).
- **Ngoại hình:** Vạm vỡ như gấu núi, râu bạc tết hai bím kẹp khuyên sắt, khoác áo lông sói sương dày, vai phải mang vết chém cũ của Gấu Sương. Luôn cầm chiếc rìu rèn từ **Sắt Sương** mà ông đặt tên là *“Ấm Tay”*.
- **Bi kịch gia đình:** Cha ruột của Torvald — vị thủ lĩnh cũ đáng kính — đã tự nguyện bước vào **Nhà Ngủ Đêm Đông** năm 395 ĐT khi bị thương nặng trong trận bão băng, tin vào lời hứa của Cassian rằng ông sẽ ngủ yên chờ ngày lành bệnh. Suốt bảy năm, đêm nào Torvald cũng tự tay bỏ thêm củi thông vào lò sưởi cạnh giường cha — cho đến đêm ông nhìn thấy **những tinh thể muối trắng đầu tiên mọc lên trên đốt ngón tay cha mình**.
- **Động lực:** Cơn giận của Torvald không phải thù hận mù quáng, mà là nỗi đau của một người con nhận ra mình đã đặt niềm tin nhầm chỗ. Trong đêm giữ thành Pháo đài Lò Sưởi, ông chiến đấu vai kề vai cùng bạn và trở thành điểm tựa tinh thần vững chắc nhất ở chương cuối.

---

## Dân Làng Solbrook và Hành Trình Tỉnh Giấc (12 NPC Có Tên)

> *Làng Solbrook không phải một cụm NPC bán hàng vô hồn — đó là **trái tim cảm xúc của cả trò chơi**. Mỗi lần bạn mang một Mảnh Ấn trở về, ngôi làng thật sự thay đổi: thêm cửa sổ sáng đèn, thêm tiếng búa, thêm mùi bánh, thêm nhạc quán trọ, và thêm những câu chuyện riêng nối dài.*

---

### Nhóm 0 — Những Người Còn Thức Sau Đêm Thả Đèn (Ngay Từ Đầu Game)

#### 1. Bram — Lão Quản Ngựa Của Trạm Ngựa Solbrook
- **Lý do thoát Tĩnh Miên:** Ngủ quên ngay trong chuồng ngựa ấm mùi rơm và hơi thở đàn **Ngựa Đèn** (bờm phát sáng của loài ngựa này tự đẩy nhẹ luồng sương Băng ra ngoài).
- **Tính cách & câu chuyện:** 60 tuổi, chân hơi khập khiễng từ thời trẻ đi chở sắt lên Bạch Thành. Luôn càu nhàu nhưng cực thương động vật; ông coi mỗi con Ngựa Đèn như con cháu.
- **Vai trò gameplay:** Giao nhiệm vụ sửa Xe Đèn mở khóa **Ngựa Đèn** và mở dịch vụ nâng cấp tốc độ/yên ngựa.
- **Câu thoại:** *"Ngựa khôn hơn người nhiều, nhóc ạ. Đêm qua sương vừa tràn xuống là cả chuồng nó dậm chân báo động — chỉ có con người mải ngửa cổ ngắm đèn nên chẳng ai nghe."*

#### 2. Bà Maren — Trưởng Làng Lớn Tuổi (Nửa Thức Nửa Mệt)
- **Lý do thoát Tĩnh Miên:** Đang ngồi cầu nguyện trước bếp lửa giữ hương trong nhà thờ tổ của làng; chỉ bị nhiễm nhẹ nên yếu sức suốt Chương 1.
- **Tính cách & câu chuyện:** 68 tuổi, nhớ tên từng đứa trẻ sinh ra ở Solbrook suốt năm mươi năm. Bà là người giữ **Sổ Cư Dân Solbrook** ghi lại chính xác ai đang ngủ ở nhà nào.
- **Vai trò gameplay:** Nơi theo dõi tiến trình **Đánh Thức Solbrook** (nhận thưởng cộng đồng mỗi khi một nhóm dân tỉnh dậy) và giao bảng săn cơ bản.

---

### Nhóm 1 — Tỉnh Dậy Sau Khi Hạ Đội Trưởng Vaelen (Cuối Hồi 1 · Giếng Sâu)

#### 3. Cô Hilda — Bà Chủ Quán Trọ Đèn Lồng
- **Câu chuyện:** Đêm Thả Đèn đang chạy ra gọi con trai nhỏ vào nhà thì gục ngay bậc thềm quán trọ. Khi tỉnh dậy, việc đầu tiên cô làm là chạy vào bếp nhóm lại nồi súp củ cải vì *"người đi đánh nhau dưới giếng về mà không có bát nóng là không được"*.
- **Dịch vụ mở khóa:** Bán **Món Ăn Hồi Máu Dần Bậc 1** (*Bánh Mì Vỏ Tro, Súp Củ Cải*), cho nghỉ hồi đầy máu/thể lực và kể tin đồn mới từ lữ khách.

#### 4. Tiều Phu Orin — Người Đốn Củi Rìa Rừng Phong
- **Câu chuyện:** Từng suýt chết lạc trong Rừng Phong Lâm lúc trẻ và được Garrick vác về; luôn cảm thấy mắc nợ ông thợ rèn.
- **Dịch vụ mở khóa:** Bán gỗ xây sửa, mũi tên và cung cấp manh mối về dấu vết **Tinh Anh Hươu Gai** cùng các trại cướp quanh Cao Nguyên Cối Gió.

---

### Nhóm 2 — Tỉnh Dậy Sau Mảnh Ấn #1 (Aurelia · Bạch Thành)

#### 5. Dược Sư Elara — Học Trò Cũ Của Elena (Em Gái Cassian!)
- **Câu chuyện bí mật cực hay:** Elara (42 tuổi) từng học nghề bào chế thuốc hai năm dưới tay **Elena** ở Đầm Sậy trước khi Elena qua đời năm 374 ĐT! Khi tỉnh dậy và nghe bạn kể về Cống Ngầm Cổ và cái tên Cassian, mắt Elara đỏ hoe: *“Anh trai cô Elena… hồi đó năm nào anh ấy cũng gửi trà Kazenori về cho em gái, còn dặn tôi nhớ nhắc cô ấy mặc áo ấm. Sao người đàn ông đó lại biến thành thế này?”*
- **Dịch vụ mở khóa:** Pha chế **Thuốc RPG Bậc 1–2** (Hồi máu nhanh, giải Cháy/Buốt/Chảy máu) và mở nhiệm vụ phụ tìm cuốn *Dược Thảo Đầm Sậy* của Elena.

#### 6. Thợ Cối Xay Tomas
- **Câu chuyện:** Cha của hai đứa trẻ song sinh (Milo & Mina). Suốt thời gian ông ngủ, ba cối xay nước Solbrook ngừng quay làm làng thiếu bột mì.
- **Thay đổi hữu hình trong làng:** Khi Tomas tỉnh dậy, **cả 3 cối xay nước bắt đầu quay trở lại** và tiếng nước đập rì rào vang khắp thung lũng!

#### 7 & 8. Hai Đứa Trẻ Song Sinh Milo & Mina (9 Tuổi)
- **Câu chuyện:** Sáng tỉnh dậy sau mấy tuần Tĩnh Miên, hai đứa hoàn toàn không biết thời gian đã trôi qua, cứ ngơ ngác hỏi: *“Anh ơi, đèn giấy đêm qua bay cao đến đâu rồi ạ?”*
- **Thay đổi hữu hình:** Ban ngày hai đứa chạy chơi quanh quảng trường, tối lại tự làm đèn giấy nhỏ treo trước cổng xưởng rèn chờ chú Garrick tỉnh.

---

### Nhóm 3 — Tỉnh Dậy Sau Mảnh Ấn #2 (Kazenori · Đền Chìm)

#### 9. Ngư Dân Kaito — Người Kazenori Di Cư Về Solbrook
- **Câu chuyện:** Vốn là dân chài Sông Sương bị Thủ Đền cũ đuổi khỏi Kazenori 15 năm trước vì lỡ lặn sâu quá quy định; ông dạt về Solbrook lấy vợ và sống đời đánh cá suối. Khi nghe bạn kể Renji đã bãi bỏ Lệnh Cấm Đáy Sông, ông lặng lẽ khóc và tặng bạn công thức món **Cá Nướng Muối Gốm** cực ngon.
- **Dịch vụ mở khóa:** Bán nguyên liệu & món ăn hồi phục Bậc 2–3.

#### 10. Nhạc Công Lữ Hành Fenn
- **Câu chuyện:** Tới Solbrook đúng dịp lễ Thả Đèn để biểu diễn đàn dây rồi kẹt luôn trong giấc ngủ.
- **Thay đổi hữu hình:** Quán Trọ Đèn Lồng vang lên những bản nhạc mới; Fenn sưu tầm **Dân Ca Bốn Vương Quốc** — cứ mỗi lần bạn mang về một mảnh nhạc cổ từ hầm ngục, anh ta sẽ đệm đàn hát lại ngay trong quán!

---

### Nhóm 4 — Tỉnh Dậy Sau Mảnh Ấn #3 (Qasir · Giếng Mỏ)

#### 11. Thương Nhân Biên Giới Lin
- **Câu chuyện:** Chuyên gom sắt Solbrook đổi lấy gia vị Qasir và trà Kazenori; có mối quan hệ làm ăn trực tiếp với Chợ Vòm của Zara.
- **Dịch vụ mở khóa:** Mở **Quầy Trao Đổi Tài Nguyên Xuyên Vương Quốc** ngay tại Solbrook (mua bán vật liệu rèn cơ bản, đổi chiến lợi phẩm thừa lấy Đồng).

---

### Nhóm 5 — Tỉnh Dậy Cuối Cùng Sau Mảnh Ấn #4 (Skjold · Tháp Chuông)

#### 12. Thợ Rèn Garrick — Người Cuối Cùng Mở Mắt
- **Khoảnh khắc đỉnh cao:** Toàn bộ dân Solbrook đứng lặng ngoài sân xưởng rèn khi 4 Mảnh Ấn rung lên. Ống khói xưởng rèn — cái ống khói duy nhất tắt lạnh suốt cả hành trình — cuối cùng lại **tỏa cột khói ấm lên bầu trời xanh**.
- **Dịch vụ mở khóa:** Cường hóa trang bị tối đa lên **+5** không tốn thêm công phí, mở khóa công thức rèn đặc biệt **Lưỡi Gươm Tro Ấm** (vũ khí mang ký ức Solbrook để đối đầu Cassian!).

---

## Mười Kỳ Nhân và NPC Đặc Biệt Xuyên Đại Lục

> *Để thế giới 40–50 giờ thật sự có chiều sâu và bất ngờ khi khám phá, ngoài 16 khu dân cư chính còn có **10 nhân vật đặc biệt** — những kẻ sống ngoài lề quyền lực, di chuyển giữa các vùng đất, hoặc canh giữ một bí mật nhỏ nhưng ám ảnh lâu dài.*

---

### 1. Lão Thợ Đúc Mù Oren *(Xuất hiện gần các Lò Rèn & Hầm Cố Định)*
- **Ngoại hình:** Mắt bịt bằng dải vải lanh thấm dầu, luôn ngồi cạnh đống than nhỏ, nhận diện vũ khí bằng cách **gõ đầu móng tay vào sống kiếm để nghe âm vang**.
- **Câu chuyện:** Từng là đệ tử của nhóm thợ rèn cổ Skjold bị mù khi thử nung mảnh hợp kim rơi ra từ Vết Nứt Aether. Ông có thể nghe ra lịch sử của một món vũ khí chỉ qua tiếng ngân của nó.
- **Vai trò gameplay:** Nơi thẩm định cổ vật cổ đại và trao nhiệm vụ săn 4 mảnh hợp kim Dệt Trời rải rác ở 4 vương quốc.
- **Câu thoại:** *"Thanh kiếm này cậu tự rèn à? Tiếng ngân còn hơi gấp gáp… nhưng lưỡi thẳng. Người thầy dạy cậu chắc chắn là người tử tế."*

### 2. Soren — Người Chép Bia Dư Âm *(Lần lượt gặp ở 4 Vương Quốc)*
- **Ngoại hình:** Học giả gầy gò đeo ba lô đầy giấy than và cục mực khô, đi đâu cũng mải mê cọ giấy lên các bia đá rêu phong để in lại chữ cổ.
- **Câu chuyện:** Từng là bạn học chung khóa với Cassian tại Học viện Bạch Thành nhưng năm 368 ĐT đã hèn nhát không dám đứng lên bênh vực ông trước Hội đồng. Ba mươi bốn năm nay Soren đi khắp đại lục chép lại từng dòng sự thật bị xóa để chuộc lại sự im lặng ngày ấy.
- **Vai trò gameplay:** Đổi các **Bia Ký Ức** bạn tìm được trong hầm ngục và Đảo Ven Bờ lấy Đồng, điểm kinh nghiệm và mở khóa chương bí mật trong Sổ Tay.

### 3. Bà Lão Gốm Đỏ Kinu *(Làng Trà Mây & Lò Gốm Đỏ, Kazenori)*
- **Ngoại hình:** Lưng còng, hai bàn tay lúc nào cũng đỏ quạch màu đất sét Kazenori, sống một mình bên chiếc lò bầu vẫn còn ấm.
- **Câu chuyện:** Người đã cho cậu học giả trẻ **Cassian** trú mưa suốt ba đêm năm 356 ĐT và tặng ông chiếc hũ gốm đỏ sau này bạn tìm thấy trong Hang Ngọc. Bà vẫn giữ một chiếc bát gốm có nét vẽ vụng về của Cassian trên kệ và không bao giờ tin ông là ác quỷ: *“Cái thằng nhóc ăn hết hai bát cháo nóng rồi còn rửa sạch bát úp lên giàn tre ấy… làm sao tự dưng thành quái vật được?”*

### 4. Kaelen — Kẻ Săn Dấu Vết *(Người Chủ Trì Bảng Săn 16 Tinh Anh)*
- **Ngoại hình:** Áo choàng da thú chắp vá từ da của đủ 4 vùng (lông hươu Aurelia, vảy cá sông Kazenori, da rắn Qasir, lông gấu Skjold), gương mặt đầy vết cào nhưng luôn cười bình thản.
- **Câu chuyện:** Cựu thợ săn hoàng gia bị cắt chức vì từ chối săn thú để làm tiêu bản trưng bày cho quý tộc; nay tự lập **Bảng Săn Tinh Anh** để tiêu diệt các quái thú biến dị do Khe Nứt Vân Mạch sinh ra trước khi chúng tấn công làng mạc.
- **Vai trò gameplay:** Quản lý tiến độ **16 Tinh Anh**, hướng dẫn cách đọc dấu vết ngoài thiên nhiên và thưởng trang bị săn bắn đặc biệt ở mốc 4 / 8 / 12 / 16 con.

### 5. Vesper — Thương Nhân Mộng Du *(Xuất hiện ngẫu nhiên lúc chạng vạng trên đường chính)*
- **Ngoại hình:** Đẩy một chiếc xe gỗ nhỏ treo đầy chuông gió đồng, mắt luôn lim dim như sắp ngủ.
- **Câu chuyện:** Là **người duy nhất trên Vaeloria từng tự thoát ra khỏi giấc Tĩnh Miên bằng ý chí** — nhưng đổi lại anh ta bị kẹt vĩnh viễn ở trạng thái nửa tỉnh nửa mơ, thường nói lảm nhảm những ký ức của người khác mà mình nghe lỏm được trong Vân Mạch!
- **Vai trò gameplay:** Bán những vật phẩm kỳ lạ không shop nào có (bùa nhỏ đổi hiệu ứng hình ảnh, bản đồ kho báu dẫn tới điểm khám phá bí mật trên lưới 224×224).

### 6. Đứa Trẻ Gác Đèn Biển — Nori *(Thị Trấn Hải Đăng, Vịnh Băng Skjold)*
- **Ngoại hình:** Cậu bé 13 tuổi khoác chiếc áo bông quá khổ của cha mình, luôn ôm một chiếc kính viễn vọng đồng bị nứt một góc.
- **Câu chuyện:** Cha Nori là thuyền trưởng con tàu bị kẹt trong tảng băng Vịnh Băng khi cố ra ngoài tìm đường vượt Biển Bão. Cậu bé ngày nào cũng trèo lên vách đá lau kính Ngọn Hải Đăng thứ ba vì tin *"nếu đèn tắt thì cha tìm không ra lối về"*.
- **Vai trò gameplay:** Nhân vật dẫn dắt chuỗi nhiệm vụ thắp **3 Đèn Hiệu Vịnh Băng** mở khóa **Cá Voi Mây**.

### 7. Harek — Cựu Kỹ Sư Cửa Đập *(Thị Trấn Bến Liễu, Aurelia)*
- **Ngoại hình:** Ông lão đầu hói, lúc nào cũng mang theo thanh thước đồng dài và nói chuyện bằng thuật ngữ áp suất nước.
- **Câu chuyện:** Từng là đồng nghiệp cũ của cha mẹ Lyra trước khi họ mất tích dưới Cửa Đập Cổ. Vì sợ bị triều đình bịt miệng, ông giả điên ngồi câu cá suông suốt mười ba năm — cho đến khi thấy bạn và Lyra quay lại mở khóa trục đập, ông mới đưa chiếc **Chìa Khóa Đập Số 2** ông đã giấu trong ống cần câu suốt hơn một thập kỷ!

### 8. Safiya — Người Đếm Sao Sa Mạc *(Đồng Muối Trắng, Qasir)*
- **Ngoại hình:** Nữ thiên văn học du mục mặc áo choàng chàm đính hạt muối phản quang, dựng lều một mình giữa Đồng Muối Trắng không bóng người.
- **Câu chuyện:** Cô đo độ sáng của bầu trời trên Vết Nứt Aether mỗi đêm suốt mười năm và là người duy nhất ghi lại biểu đồ cho thấy **cường độ sét tím trên tâm lục địa đang tăng 4% mỗi năm** — chứng minh đồng hồ sinh tử của Vaeloria không còn lâu nữa.

### 9. Cựu Binh Bạch Thành Không Tên *(Trại Lính Đào Ngũ, Đồng Lúa Vàng)*
- **Câu chuyện:** Từng là cấp dưới thân cận của **Đội trưởng Vaelen** trước khi Vaelen rời Bạch Thành. Anh ta bỏ ngũ khi được lệnh xây tường bịt giếng làng Đồng Vàng nhưng lại từ chối gia nhập Hội Tịch Mạch vì *"không muốn đánh đổi tội ác này lấy một tội ác khác"*. Nếu bạn chọn nói chuyện thay vì tàn sát trại đào ngũ, anh ta sẽ trở thành người cung cấp tin tình báo quý giá ở Bạch Thành.

### 10. Bóng Dư Âm Của Kiến Trúc Sư Solon *(Chỉ gặp ở Mạch Ngầm sâu & Đảo Trời)*
- **Bản chất:** Không phải ma quỷ cũng không phải người sống — là một **Ký Ức Tái Hiện** được Vân Mạch lưu giữ tự động tại các trạm trung tâm Mạch Ngầm.
- **Câu chuyện:** Ghi lại lời thú nhận cay đắng của chính người sáng lập Triều đại Dệt Trời trước khi ông chết già năm 38 ĐT: ông đã sớm nhận ra các hậu duệ của mình đang vặn công suất 4 Trụ Ấn quá giới hạn an toàn, nhưng ngay cả chính người xây ra Khung Cửi cũng không còn quyền tắt nó nữa.

---

# Phần 3. Chữ trong game (phần cần sửa)

## 3.1 Hồi 1, nhiệm vụ chính

### Nhiệm vụ dem: Đêm Thả Đèn (chính, cấp 1, người giao: Garrick)

[NV.dem.ten] Đêm Thả Đèn
[NV.dem.gioithieu] Tối 15 tháng Chín năm 402. Cả Solbrook sắp thả đèn tiễn dư âm người đã khuất. Garrick còn một mẻ kiếm tập phải tôi cho xong.

**Việc cần làm, hiện ở góc màn hình**

- [NV.dem.0] Nói chuyện với Garrick bên đe
- [NV.dem.1] Tôi 3 lưỡi kiếm tập trong máng nước
  - Chữ trên nút: [NV.dem.1.nut] Nhúng lưỡi kiếm vào máng nước tôi
- [NV.dem.2] Ra sân tập cạnh lò, chém hình nhân bằng chuột trái
- [NV.dem.3] Né sang bên: giữ phím đi rồi bấm Alt trái
- [NV.dem.4] Quay lại chỗ Garrick
- [NV.dem.5] Mang chiếc đèn lồng đồng ra bờ suối cho Lyra
- [NV.dem.6] Tới quảng trường gặp bà Maren
- [NV.dem.7] Ngắm đèn bay lên trời đêm
- [NV.dem.8] Sương đang tràn xuống! Chạy về lò rèn
- [NV.dem.9] Nấp sau bệ than đang cháy

**Cảnh cắt: le**

(Chữ lớn giữa màn hình)
[CC.le.2] Đêm Thả Đèn
[CC.le.2.dongphu] Giờ Tý, ngày 15 tháng Chín năm 402

Bà Maren:
[CC.le.3] Người đi thì để dư âm bay lên trời, đừng vướng lại dưới giếng.

Milo:
[CC.le.4] Bay rồi! Đèn hai con cá của em bay rồi!

Mina:
[CC.le.5] Cao hơn ống khói bác Garrick rồi kìa!

Fenn:
[CC.le.6] Thả một ngọn đèn qua suối sâu, gió thu mang lửa đi về đâu?

Fenn:
[CC.le.7] Đừng rơi xuống giếng, giếng sâu lắm, đá lạnh trăm năm chẳng thấy màu.

Bà cụ xóm trên:
[CC.le.8] Ông nó ơi, bay cho cao nhé.

Fenn:
[CC.le.9] Giữ lấy than hồng bên bệ sắt, sáng mai cối nước lại quay đều.

Garrick:
[CC.le.10] Hừm. Tạm được.

Cô Hilda:
[CC.le.11] Con ơi! Vào quàng khăn đã!

Người dẫn:
[CC.le.15] Từ Đỉnh Hương Ấn, chuông đồng ngân lên một hồi trầm đục. Không ai gióng.

Bà Maren:
[CC.le.16] Chuông đó… có ai kéo đâu.

Người dẫn:
[CC.le.21] Đèn trên trời đồng loạt tắt, rơi xuống như tuyết đen.

Người dẫn:
[CC.le.24] Sương xám bạc tràn xuống theo lòng suối. Không lạnh. Êm như tiếng ru.

Garrick:
[CC.le.25] HỌC VIỆC! Vào đây! Vào chỗ có lửa!

Vaelen:
[CC.le.27] Không làm ai bị thương. Đưa người ngủ vào trong nhà, đắp chăn cho trẻ nhỏ. Đừng để ai chết cóng.

**Cảnh cắt: chan_cua**

Garrick:
[CC.chan_cua.1] Sương sợ lửa. Hai bước chân, không hơn. Ra sau bệ than, mau!

Người dẫn:
[CC.chan_cua.3] Ông đẩy mạnh bạn ngã ra sau bệ than, ném chiếc búa rèn cũ vào tay bạn.

Garrick:
[CC.chan_cua.4] Học việc, nghe cho rõ: sắt muốn cứng phải qua lửa, nhưng người muốn sống thì đừng bao giờ ngoái lại nhìn tro lạnh.

Garrick:
[CC.chan_cua.5] Cầm lấy búa — và chạy!

Người dẫn:
[CC.chan_cua.8] Nhưng ông không chạy. Ông bước ra, lấy thân mình chắn khung cửa để gió khỏi lùa tắt lửa.

(Chữ lớn giữa màn hình)
[CC.chan_cua.15] Solbrook không tiếng gà
[CC.chan_cua.15.dongphu] Sáng 16 tháng Chín

**Đối thoại**

Garrick (hiện khi: dem:0):
[TH.garrick.a] Học việc. Mấy giờ rồi mà còn đứng đó ngắm lửa? ¶ Lũ trẻ sắp kéo ra quảng trường cả rồi. Mà mẻ kiếm tập này còn ba lưỡi chưa tôi.
- Người chơi: [TH.garrick.a.1] Để con làm nốt.  → tới TH.garrick._toi
- Người chơi: [TH.garrick.a.2] Tối nay thầy có ra thả đèn không?  → tới TH.garrick._den

Garrick:
[TH.garrick._toi] Ba lưỡi. Kẹp ở sống, nhúng một hơi, đừng khuấy. Thép không sợ lửa mạnh, chỉ sợ lửa chập chờn. Làm người cũng vậy. ¶ Máng nước ở góc kia.
- Người chơi: [TH.garrick._toi.1] Vâng.

Garrick:
[TH.garrick._den] Để xem đã. ¶ Lò còn đỏ thì ta còn đứng đây. Con thì đi. Trẻ con mà không thả đèn thì phí mất một mùa thu.
- Người chơi: [TH.garrick._den.1] Con hai mươi rồi thầy.  → xem TH.garrick._toi

Bà Maren (hiện khi: dem:0-5):
[TH.maren.b] Chưa tới giờ đâu cháu. Xong việc cho Garrick rồi hãy ra.

Garrick (hiện khi: dem:1):
[TH.garrick.b] Một hơi thôi. Nghe nó xèo cho tới lúc im hẳn.

Garrick (hiện khi: dem:2):
[TH.garrick.c] Đập lệch một li thì khi ra trận lệch một mạng. Ra sân mà thử. Hình nhân nó không biết giận đâu.

Garrick (hiện khi: dem:3):
[TH.garrick.d] Chém giỏi mà đứng im thì cũng thành hình nhân. Tập né đi.

Garrick (hiện khi: dem:4):
[TH.garrick.e] … ¶ Tạm được rồi.
- Người chơi: [TH.garrick.e.1] Thầy vừa khen con đấy ạ?  → tới TH.garrick._khen
- Người chơi: [TH.garrick.e.2] Còn việc gì nữa không thầy?  → tới TH.garrick._dem

Garrick:
[TH.garrick._khen] Ta bảo tạm được. Đem cái đèn này đi.
- Người chơi: [TH.garrick._khen.1] Đèn của ai vậy thầy?  → tới TH.garrick._dem

Garrick:
[TH.garrick._dem] Đèn của con bé Lyra. Quai đồng gãy, ta hàn lại rồi. Nó đang ngồi bờ suối phía sau lò, từ chiều tới giờ, đo gió với đo giếc gì đó. ¶ Đưa xong thì ra quảng trường luôn. Khỏi quay lại đây.
- Người chơi: [TH.garrick._dem.1] Con đi đây.

Garrick (hiện khi: dem:5):
[TH.garrick.f] Bờ suối, phía sau lò. Đừng để đèn va vào đá, ta không hàn lại lần nữa đâu.

Lyra (hiện khi: dem:5):
[TH.lyra.a] Đứng yên! Đừng bước qua sợi chỉ đó. Rồi, cảm ơn, giờ thì thở đi. ¶ Bạn thấy không? Sợi chỉ bay về phía mình. Gió tối nay thổi ngược từ miệng Giếng Cổ lên, lạ lắm.
- Người chơi: [TH.lyra.a.1] Đèn của bạn đây. Thầy tôi hàn lại quai rồi.  → tới TH.lyra._den
- Người chơi: [TH.lyra.a.2] Gió thổi ngược thì sao?  → tới TH.lyra._gio

Lyra:
[TH.lyra._den] Ôi, hàn còn đẹp hơn lúc mới! Bác ấy có càu nhàu không? Có chứ gì. ¶ Bạn ra quảng trường trước đi, sắp tới giờ Tý rồi. Tôi đo nốt chỗ này. Nếu có gì lạ tôi sẽ hét lên.
- Người chơi: [TH.lyra._den.1] Đừng ngồi sát mép nước quá.

Lyra:
[TH.lyra._gio] Thì giếng đang thở ra. Mà giếng thì không thở, đúng không? ¶ Tôi hỏi bà Maren, bà bảo chuyện dưới giếng cứ để nắp đá lo. Tôi ghét câu đó kinh khủng.
- Người chơi: [TH.lyra._gio.1] Đèn của bạn đây.  → xem TH.lyra._den

Garrick (hiện khi: dem:6):
[TH.garrick.g] Đi đi. Ta tắt bễ rồi ra sau.

Bà Maren (hiện khi: dem:6):
[TH.maren.a] Học việc của Garrick đây rồi. Lại gần để bà nhìn. Lớn quá. ¶ Năm mươi năm nay năm nào bà cũng thắp ngọn đầu tiên. Lửa giữ hương nhà thờ tổ, chuyền tay qua đây. Cháu đứng cạnh bà nhé?
- Người chơi: [TH.maren.a.1] Cháu sẵn sàng rồi ạ.  → tới TH.maren._thap
- Người chơi: [TH.maren.a.2] Cháu đi dạo thêm một vòng đã.

Bà Maren:
[TH.maren._thap] Người đi thì để dư âm bay lên trời, đừng vướng lại dưới giếng. ¶ Nào. Giờ Tý.
- Người chơi: [TH.maren._thap.1] Thắp đèn.

### Nhiệm vụ sang: Buổi Sáng Không Tiếng Gà (chính, cấp 1, người giao: Lyra)

[NV.sang.ten] Buổi Sáng Không Tiếng Gà
[NV.sang.gioithieu] Lửa lò đã tàn. Cả làng ngủ, không ai chết, cũng không ai tỉnh. Garrick đứng dựa cột, hơi thở kéo dài hai phút một nhịp.

**Việc cần làm, hiện ở góc màn hình**

- [NV.sang.0] Tới bên Garrick
- [NV.sang.1] Nhặt chiếc búa rèn cũ
  - Chữ trên nút: [NV.sang.1.nut] Nhặt chiếc búa Garrick ném cho bạn
- [NV.sang.2] Tìm Lyra trong hốc đá ven suối

**Đối thoại**

Lyra (hiện khi: sang:0-1):
[TH.lyra.c] Bạn… bạn còn thức. Ơn trời. Bác Garrick đâu?

Lyra (hiện khi: sang:2):
[TH.lyra.d] Bạn còn thức! Đưa tay đây. Ấm. Là người thật. ¶ Tôi nấp trong hốc đá này cả đêm. Sương trôi tới sát mép nước chảy xiết thì tan ra, như muối. Chỗ này, chỗ này, và chỗ này nữa.
- Người chơi: [TH.lyra.d.1] Cả làng ngủ hết rồi. Thầy tôi cũng vậy.  → tới TH.lyra._ho
- Người chơi: [TH.lyra.d.2] Bọn áo tro là ai?  → tới TH.lyra._ao

Lyra:
[TH.lyra._ho] …Tôi xin lỗi. ¶ Nhìn cái này đi. Tôi vẽ suốt đêm, tay run nên hơi xấu. Sương không phải từ trên trời xuống. Nó được bơm lên, từ Giếng Cổ dưới chân Đỉnh Hương Ấn. Có ống, có người đứng canh.
- Người chơi: [TH.lyra._ho.1] Vậy thì có thể tắt nó.  → tới TH.lyra._tat

Lyra:
[TH.lyra._tat] Đó là câu đầu tiên hôm nay tôi thích nghe. ¶ Đoàn xe của họ đang rút về hướng Giếng Sâu. Đi bộ thì không kịp đâu. Lão Bram ngủ quên trong chuồng ngựa nên thoát, tôi vừa nghe ông ấy chửi con Đèn. Xuống Trạm Ngựa đi, tôi canh ở đây.
- Người chơi: [TH.lyra._tat.1] Tôi quay lại ngay.

Lyra:
[TH.lyra._ao] Tôi không biết tên họ. Tôi chỉ thấy họ bế từng người vào nhà. Có một người quay lại nhặt chiếc giày của thằng bé Milo, xỏ vào chân cho nó, rồi mới đi tiếp. ¶ Cướp mà làm vậy sao?
- Người chơi: [TH.lyra._ao.1] Cả làng ngủ hết rồi. Thầy tôi cũng vậy.  → xem TH.lyra._ho

### Nhiệm vụ xe_den: Chuyến Xe Đèn Cuối (chính, cấp 1, người giao: Bram)

[NV.xe_den.ten] Chuyến Xe Đèn Cuối
[NV.xe_den.gioithieu] Đoàn xe áo tro đang rút về phía Giếng Sâu. Muốn đuổi kịp thì phải có ngựa, mà Trạm Ngựa chỉ còn một chiếc xe gãy trục.

**Việc cần làm, hiện ở góc màn hình**

- [NV.xe_den.0] Tới Trạm Ngựa gặp lão Bram
- [NV.xe_den.1] Đánh đuổi toán cướp giữ trục sắt trên sườn đồi phía đông
- [NV.xe_den.2] Lấy lại trục sắt
  - Chữ trên nút: [NV.xe_den.2.nut] Vác trục sắt lên
- [NV.xe_den.3] Về lò rèn lấy thanh sắt Garrick để lại
  - Chữ trên nút: [NV.xe_den.3.nut] Cầm thanh sắt còn dấu búa của Garrick
- [NV.xe_den.4] Lắp trục và nẹp thanh sắt vào Xe Đèn
  - Chữ trên nút: [NV.xe_den.4.nut] Sửa Xe Đèn Solbrook
- [NV.xe_den.5] Báo cho lão Bram

**Cảnh cắt: sua_xe**

Người dẫn:
[CC.sua_xe.1] Trục vào khớp. Thanh sắt nẹp vừa khít, như thể Garrick đã đo sẵn cho đôi tay bạn.

**Đối thoại**

Bram (hiện khi: xe_den:0):
[TH.bram.a] Ngựa khôn hơn người nhiều, nhóc ạ. Đêm qua sương vừa tràn xuống là cả chuồng nó dậm chân báo động — chỉ có con người mải ngửa cổ ngắm đèn nên chẳng ai nghe.
- Người chơi: [TH.bram.a.1] Lão thoát được nhờ ngủ trong chuồng?  → tới TH.bram._ngu
- Người chơi: [TH.bram.a.2] Cháu cần một con ngựa.  → tới TH.bram._ngua

Bram:
[TH.bram._ngu] Say rồi lăn ra ngủ thì có! Bờm chúng nó sáng lên, sương cứ dạt ra. Lão mở mắt thấy mình nằm giữa bốn cái bờm vàng, tưởng chết rồi cơ.
- Người chơi: [TH.bram._ngu.1] Cháu cần một con ngựa.  → tới TH.bram._ngua

Bram:
[TH.bram._ngua] Con Đèn chỉ chịu người nào nó tin. Mà nó tin người biết làm việc. ¶ Xe Đèn kia gãy trục. Trục sắt mới thì bị bọn đào ngũ cuỗm mất hôm kia, chúng dựng lều trên sườn đồi phía đông. Lấy trục về, qua lò lấy thanh sắt nẹp Garrick chừa sẵn cho lão, rồi sửa cái xe. Xong thì ta nói chuyện ngựa.
- Người chơi: [TH.bram._ngua.1] Cháu đi lấy.

Bram (hiện khi: xe_den:1|xe_den:2):
[TH.bram.b] Sườn đồi phía đông, thấy khói là tới. Chuột phải để đỡ, đúng lúc lưỡi nó lóe trắng. Còn nếu người nó đỏ lên thì né, đừng cãi.

Bram (hiện khi: xe_den:3|xe_den:4):
[TH.bram.c] Thanh sắt ở cạnh máng nước trong lò, Garrick để riêng ra đó. Xe thì ngay trước chuồng.

Bram (hiện khi: xe_den:5):
[TH.bram.d] Để lão đẩy thử. …Êm. Đường búa này nhìn là biết học trò ai. ¶ Lại đây. Đứng yên cho nó ngửi. Đấy, nó gật đầu rồi, thấy chưa? Cầm lấy cái còi. Bấm V là nó tới, xa mấy cũng tới.
- Người chơi: [TH.bram.d.1] Chào Đèn. Đi với tôi nhé.

Lyra (hiện khi: xe_den):
[TH.lyra.e] Tôi đang nối lại các vệt sương trên bản đồ. Bạn lấy được ngựa chưa?

### Nhiệm vụ dau_bun: Dấu Bùn Trên Bậc Đá (chính, cấp 1, người giao: Lyra)

[NV.dau_bun.ten] Dấu Bùn Trên Bậc Đá
[NV.dau_bun.gioithieu] Sương không gọi từ trời xuống. Nó được bơm lên từ Giếng Cổ. Phải có người lên Đỉnh Hương Ấn xem ai đã làm việc đó, và họ đi đâu.

**Việc cần làm, hiện ở góc màn hình**

- [NV.dau_bun.0] Lên Đồi Bia Rêu xem tấm bia lớn
  - Chữ trên nút: [NV.dau_bun.0.nut] Gạt rêu trên mặt bia
- [NV.dau_bun.1] Lên Đỉnh Hương Ấn, đuổi toán tuần tra áo tro
- [NV.dau_bun.2] Xem bàn hương dưới quả chuông
  - Chữ trên nút: [NV.dau_bun.2.nut] Xem thứ họ để lại trên bàn hương
- [NV.dau_bun.3] Lần theo ống đồng xuống Giếng Cổ
  - Chữ trên nút: [NV.dau_bun.3.nut] Cúi nhìn xuống Giếng Cổ
- [NV.dau_bun.4] Gặp Lyra trước cửa Hầm Mộ Giếng Sâu

**Cảnh cắt: xem_bia**

Người dẫn:
[CC.xem_bia.1] Rêu bong ra từng mảng. Chữ cổ bên dưới đã mòn gần hết, chỉ còn một vệt bùn đen in ngang mặt đá, vẫn ướt.

Người dẫn:
[CC.xem_bia.2] Dấu giày vòng qua chân bia rồi đi ngược lên Đỉnh Hương Ấn.

**Cảnh cắt: xem_huong**

Người dẫn:
[CC.xem_huong.1] Tro trong lư còn ấm. Dây kéo chuông không có. Đêm qua chẳng ai gióng nó cả.

Người dẫn:
[CC.xem_huong.2] Dưới chân chuông, một ống đồng cắm thẳng xuống sườn đồi, về phía Giếng Cổ.

**Cảnh cắt: xem_gieng**

Người dẫn:
[CC.xem_gieng.1] Hơi lạnh phả lên từng nhịp, đều như có ai đang thở. Rất sâu bên dưới, đồng rền lên khe khẽ.

Người dẫn:
[CC.xem_gieng.2] Dấu bùn từ thành giếng đi về phía nghĩa trang. Lyra đang vẫy bạn ở cửa hầm mộ.

**Đối thoại**

Lyra (hiện khi: dau_bun:0|dau_bun:1):
[TH.lyra.f] Đường bậc đá sau đền dẫn lên Đỉnh Hương Ấn. Đồi Bia Rêu ở bên trái, thấp hơn. Trên bản đồ tôi đánh dấu cả rồi.

Lyra (hiện khi: dau_bun:4):
[TH.lyra.g] Dấu bùn đi vào đây. Mười hai người vào, không ai ra. ¶ Mà nhìn cái cửa này xem. Hầm mộ quý tộc thì phải có tên dòng họ. Ở đây chỉ có chỗ đục sẵn mà không ai khắc gì.
- Người chơi: [TH.lyra.g.1] Mộ giả à?  → tới TH.lyra._gia

Lyra:
[TH.lyra._gia] Nếu một vùng đất bị xóa khỏi bản đồ của nhà vua, điều đó chỉ có nghĩa là dưới lớp cỏ ở đó chắc chắn có thứ rất đáng để chúng ta đào lên. ¶ Tôi ở trên này trông đường. Nếu có xe quay lại tôi sẽ thổi còi. Cầm thêm thuốc này.
- Người chơi: [TH.lyra._gia.1] Cảm ơn Lyra.

### Nhiệm vụ gieng_sau: Hầm Mộ Giếng Sâu (chính, cấp 1, người giao: Lyra)

[NV.gieng_sau.ten] Hầm Mộ Giếng Sâu
[NV.gieng_sau.gioithieu] Hầm mộ sau nghĩa trang không phải lăng mộ. Dấu bùn của Hội Tịch Mạch đi thẳng xuống dưới.

**Việc cần làm, hiện ở góc màn hình**

- [NV.gieng_sau.0] Xuống tầng một
- [NV.gieng_sau.1] Tìm giấy tờ của Hội Tịch Mạch ở tầng mộ
- [NV.gieng_sau.2] Tìm lối xuống tầng hai
- [NV.gieng_sau.3] Mở 3 van đồng theo chiều nước chảy, ít khoanh đồng trước
- [NV.gieng_sau.4] Xuống đáy giếng
- [NV.gieng_sau.5] Đối mặt Đội trưởng Vaelen
- [NV.gieng_sau.6] Đánh bại Vaelen
- [NV.gieng_sau.7] Nghe Vaelen nói
- [NV.gieng_sau.8] Dùng chìa khóa mở Van Xả ở đáy giếng
  - Chữ trên nút: [NV.gieng_sau.8.nut] Tra chìa, xoay Van Xả

**Cảnh cắt: vaelen_2**

Người dẫn:
[CC.vaelen_2.2] Vaelen cắm kiếm xuống mạch băng dưới đáy giếng. Lưỡi kiếm phủ sương Buốt.

Người dẫn:
[CC.vaelen_2.3] Viền đỏ là sóng băng: né bằng Alt trái, đừng đỡ.

**Cảnh cắt: vaelen_di**

Vaelen:
[CC.vaelen_di.0] Cassian… không phải kẻ ác, cậu bé. Đó mới là điều—

Người dẫn:
[CC.vaelen_di.4] Một luồng sương dịch chuyển kéo Vaelen biến mất khỏi đáy giếng.

**Cảnh cắt: van_xong**

Người dẫn:
[CC.van_xong.1] Ba khoanh đồng rền lên cùng lúc. Nước đen rút khỏi cầu thang.

**Cảnh cắt: het_hoi**

(Chữ lớn giữa màn hình)
[CC.het_hoi.0] Đêm Thả Đèn và Bóng Tối Dưới Giếng Sâu
[CC.het_hoi.0.dongphu] Hết Hồi 1

Lyra:
[CC.het_hoi.1] Bạch Thành ở phía bắc, qua Đồng Vàng và Bến Liễu. Khi nào sẵn sàng thì ta đi.

**Cảnh cắt: xa_mach**

Người dẫn:
[CC.xa_mach.2] Van Xả quay hết vòng. Sợi Vân Mạch xanh lam sáng dần lên, và một luồng khí ấm yếu ớt dâng về phía mặt đất.

Người dẫn:
[CC.xa_mach.4] Đâu đó trên cao, rất xa, có tiếng gà gáy.

(Chữ lớn giữa màn hình)
[CC.xa_mach.8] Solbrook
[CC.xa_mach.8.dongphu] Nhóm đầu tiên tỉnh lại

**Đối thoại**

Vaelen (hiện khi: gieng_sau:5):
[TH.vaelen.a] Vaelen tháo mũ trụ, đặt xuống phiến đá. Hai vết sẹo bỏng lạnh chạy dọc gò má. ¶ "Ta biết cậu là học trò của thợ rèn Garrick. Ta cũng từng có một đứa con gái nhỏ bằng tuổi cậu lúc nó mới tới làng."
- Người chơi: [TH.vaelen.a.1] Con gái ông…  → tới TH.vaelen._con
- Người chơi: [TH.vaelen.a.2] Ông đã làm gì thầy tôi?  → tới TH.vaelen._thay

Vaelen:
[TH.vaelen._con] "Nó chết ở Đầm Sậy năm 398 vì chứng Héo Mạch — hai tuần liền không thể uống nổi một ngụm nước vì đất dưới chân nhà đã chết. Ngài Cassian cho ta thấy: nếu ta không ru Solbrook ngủ đêm nay, mùa đông năm sau cả thung lũng này sẽ chết cạn như con gái ta."
- Người chơi: [TH.vaelen._con.1] Tôi phải đánh thức họ.  → tới TH.vaelen._rut

Vaelen:
[TH.vaelen._rut] "Rút kiếm đi, cậu bé — nếu cậu thắng ta, ta sẽ đưa chìa khóa Đỉnh Hương cho cậu. Nhưng hãy nhớ: đánh thức họ dậy nghĩa là cậu phải tìm cách cứu họ thật sự."
- Người chơi: [TH.vaelen._rut.1] Rút kiếm.
- Người chơi: [TH.vaelen._rut.2] Khoan đã.

Vaelen:
[TH.vaelen._thay] "Ông ấy tự bước ra chắn cửa. Ta chưa từng thấy ai làm vậy. Ta đã bảo họ đắp áo cho ông."
- Người chơi: [TH.vaelen._thay.1] Vì sao ông làm chuyện này?  → xem TH.vaelen._con

Vaelen (hiện khi: gieng_sau:6 !f:vaelen_down):
[TH.vaelen.b] "Còn đứng dậy được. Tốt. Garrick dạy cậu không uổng."
- Người chơi: [TH.vaelen.b.1] Rút kiếm lần nữa.
- Người chơi: [TH.vaelen.b.2] Để tôi thở đã.

Vaelen (hiện khi: gieng_sau:7):
[TH.vaelen.c] Vaelen quỳ một gối, kiếm cắm xuống lớp băng đang tan. Ông tháo từ cổ một chiếc chìa khóa đồng và một phong thư dấu sáp đỏ. ¶ "Đem cái này tới Bạch Thành. Hỏi bọn chúng xem 300 năm nay bọn chúng đã chôn gì dưới Đồi Đá Trắng."
- Người chơi: [TH.vaelen.c.1] Khoan, Cassian là ai?

Lyra (hiện khi: gieng_sau):
[TH.lyra.h] Chưa thấy xe nào quay lại. Cẩn thận nhé, nước dưới đó đen lắm.

### Nhiệm vụ du_am: Dư Âm Trở Về (chính, cấp 1, người giao: Cô Hilda)

[NV.du_am.ten] Dư Âm Trở Về
[NV.du_am.gioithieu] Một luồng khí ấm yếu ớt dâng lên mặt đất. Trên làng có người vừa cựa mình.

**Việc cần làm, hiện ở góc màn hình**

- [NV.du_am.0] Về làng. Quán Trọ Đèn Lồng có người đang khóc
- [NV.du_am.1] Lyra đang ở bên Garrick
- [NV.du_am.2] Báo tin cho bà Maren ghi vào Sổ Cư Dân

**Đối thoại**

Cô Hilda (hiện khi: du_am:0):
[TH.hilda.a] Nắng… có nắng này cháu. Nắng thật. ¶ Hilda ngồi trên bậc thềm, hai tay úp mặt, khóc như trẻ con.
- Người chơi: [TH.hilda.a.1] Cô ngủ một đêm và gần hết một ngày.  → tới TH.hilda._ngay

Cô Hilda:
[TH.hilda._ngay] Cô nhớ cô đang chạy ra gọi thằng nhỏ. Rồi… ấm lắm. Như ai đắp chăn cho. ¶ Mà cháu từ dưới giếng lên đấy à? Người đầy bụi thế kia. Người đi đánh nhau dưới giếng về mà không có bát nóng là không được. Ngồi xuống!
- Người chơi: [TH.hilda._ngay.1] Cháu ăn xong rồi đi ngay.  → tới TH.hilda._an

Cô Hilda:
[TH.hilda._an] Ăn từ từ. Con bé Lyra đang ở lò rèn với Garrick. Nó bảo cô đừng vào vội, nên chắc là… ông ấy chưa dậy. ¶ Cầm thêm bánh. Vỏ tro, nướng bằng than lò nhà cháu đấy.
- Người chơi: [TH.hilda._an.1] Cháu qua đó.

Lyra (hiện khi: du_am:1):
[TH.lyra.i] Tôi bắt mạch cho bác ấy ba lần rồi. Lại đây. ¶ Hilda, Orin và những người kia, sợi Tĩnh Miên của họ nối về Giếng Sâu. Bạn xả giếng, sợi đứt, họ tỉnh. Còn của bác Garrick thì không. Nó chia làm bốn.
- Người chơi: [TH.lyra.i.1] Bốn?  → tới TH.lyra._bon

Lyra:
[TH.lyra._bon] Bốn Trụ Ấn của bốn vương quốc. Aurelia, Kazenori, Qasir, Skjold. Ai đó đã buộc bác ấy vào cả bốn. ¶ Và lá thư Vaelen đưa bạn có dấu triều đình. Câu trả lời đầu tiên nằm ở Bạch Thành, phía bắc thung lũng.
- Người chơi: [TH.lyra._bon.1] Vậy ta đi Bạch Thành.  → tới TH.lyra._di

Lyra:
[TH.lyra._di] Ta đi Bạch Thành. ¶ Trước hết báo cho bà Maren đã. Bà ấy ghi tên từng người đang ngủ, để không ai bị quên. Hôm nay bà được gạch bớt vài dòng.
- Người chơi: [TH.lyra._di.1] Tôi qua chỗ bà.

Bà Maren (hiện khi: du_am:2):
[TH.maren.d] Bà nghe tiếng Hilda khóc từ tận đây. Lần đầu trong đời bà mừng vì nghe người ta khóc. ¶ Để bà gạch. Hilda. Orin. Sáu người nữa ở xóm trên, xóm dưới. Còn Garrick…
- Người chơi: [TH.maren.d.1] Thầy cháu phải chờ thêm ạ.  → tới TH.maren._cho

Bà Maren:
[TH.maren._cho] Vậy thì chờ. Tên nó bà viết ở dòng cuối, chữ to. ¶ Hôm qua bà Hilda với thằng Orin mở rương sau lò. Bộ giáp này Garrick rèn cho cháu, định đưa sau đêm hội. Mặc vào đi. Đường lên Bạch Thành không hiền đâu.
- Người chơi: [TH.maren._cho.1] Cháu sẽ mang câu trả lời về.

## 3.2 Hồi 2, nhiệm vụ chính

### Nhiệm vụ bong_lua: Bông Lúa Trắng (chính, cấp 1, người giao: Bà Thea)

[NV.bong_lua.ten] Bông Lúa Trắng
[NV.bong_lua.gioithieu] Trên đường lên Bạch Thành phải qua Đồng Lúa Vàng. Nửa cánh đồng phía tây ra bông trắng bệch, không có hạt, và ba cối gió đứng im.

**Việc cần làm, hiện ở góc màn hình**

- [NV.bong_lua.0] Tới Đồng Vàng gặp bà Thea
- [NV.bong_lua.1] Xem ruộng lúa trắng phía tây làng
  - Chữ trên nút: [NV.bong_lua.1.nut] Bóp thử một bông lúa trắng
- [NV.bong_lua.2] Tìm nguồn nước của thửa ruộng ấy
  - Chữ trên nút: [NV.bong_lua.2.nut] Nhìn xuống giếng cạn cạnh cột đá trắng
- [NV.bong_lua.3] Hỏi chuyện người lính ở Trại Lính Đào Ngũ. Đừng rút kiếm
- [NV.bong_lua.4] Mang ba trục sắt về cho Falk ở cối gió lớn
- [NV.bong_lua.5] Báo cho bà Thea

**Cảnh cắt: xem_lua**

Người dẫn:
[CC.xem_lua.1] Vỏ lúa vỡ vụn thành bụi trắng. Bên trong không có hạt. Đất dưới gốc xám và tơi như tro.

Người dẫn:
[CC.xem_lua.2] Luống lúa bạc nhất hướng về phía một cây cột đá trắng.

**Cảnh cắt: xem_gieng_can**

Người dẫn:
[CC.xem_gieng_can.1] Giếng cạn tới đáy bùn. Thành giếng đang bị xây bịt dở, gạch còn đóng dấu Bạch Thành.

Người dẫn:
[CC.xem_gieng_can.2] Áp tay vào cột đá, bạn thấy nó rung rất khẽ, như có gì đó đang chảy đi.

**Cảnh cắt: coi_quay**

Người dẫn:
[CC.coi_quay.1] Hai cánh cối phía xa giật nhẹ, rên một tiếng dài rồi quay.

Falk:
[CC.coi_quay.4] Quay rồi! Bà Thea ơi, quay rồi!

**Đối thoại**

Bà Thea (hiện khi: bong_lua:0):
[TH.thea.a] Cô cậu từ Solbrook lên hả? Tôi nghe rồi. Cả làng ngủ một đêm. Trời ơi. ¶ Ở đây thì không ai ngủ, nhưng lúa thì có. Nửa ruộng phía tây ra bông trắng bệch, bóp vào chỉ có vỏ.
- Người chơi: [TH.thea.a.1] Từ bao giờ vậy bà?  → tới TH.thea._gio

Bà Thea:
[TH.thea._gio] Từ độ người ta dựng cái cột đá trắng ngoài đó. Triều đình bảo là do trời hạn. Nhưng nửa ruộng phía đông cũng cùng một ông trời mà. ¶ Cậu ra xem giúp tôi. Mắt tôi kém, người trẻ nhìn khác.
- Người chơi: [TH.thea._gio.1] Để cháu ra xem.

Bà Thea (hiện khi: bong_lua:1|bong_lua:2):
[TH.thea.b] Ra khỏi làng, đi về phía tây, thấy trắng là tới.

Bà Thea (hiện khi: bong_lua:3):
[TH.thea.c] Mấy cậu lính ngoài kia lấy trục cối của làng. Lạ là họ để lại tờ giấy xin lỗi. Cậu nói chuyện với họ giúp tôi, đừng đánh nhau.

Người lính không tên (hiện khi: bong_lua:3):
[TH.cuu_binh.a] "Cậu ra tận giếng cạn rồi mới tới đây. Vậy là cậu chịu nhìn." ¶ Anh đẩy bát canh củ cải về phía bạn. "Triều đình bảo chúng tôi đất khô là do trời hạn, nhưng tại sao cứ chỗ nào có cột đá trắng mới dựng là giếng cạn trước?"
- Người chơi: [TH.cuu_binh.a.1] Làng đang đói vì thiếu ba cái trục đó.  → tới TH.cuu_binh._doi
- Người chơi: [TH.cuu_binh.a.2] Trả trục đi, không thì đánh.  → tới TH.cuu_binh._danh

Người lính không tên:
[TH.cuu_binh._doi] Anh nhìn đống trục rất lâu. ¶ "Tôi giữ chúng để xe gạch không có bột mà đi. Tôi quên mất là xe gạch luôn được ăn trước dân." Anh đứng dậy, tự tay buộc ba cái trục lại. "Đem về đi. Bảo với bà Thea là tôi có lau dầu."
- Người chơi: [TH.cuu_binh._doi.1] Cảm ơn anh.

Người lính không tên:
[TH.cuu_binh._danh] Không ai trong trại đụng tới vũ khí. Người nấu bếp vẫn khuấy nồi. ¶ "Cậu đánh được. Nhưng đánh xong thì cái giếng kia vẫn cạn."
- Người chơi: [TH.cuu_binh._danh.1] …Xin lỗi. Làng đang đói.  → xem TH.cuu_binh._doi

Falk (hiện khi: bong_lua:4):
[TH.falk.a] Trục! Ba cái, còn lau dầu nữa chứ. Ai lau vậy?
- Người chơi: [TH.falk.a.1] Mấy người lính ngoài trại.  → tới TH.falk._linh

Falk:
[TH.falk._linh] Lính bỏ ngũ mà lau trục cối cho làng… Đời lạ thật. ¶ Tránh ra xa một chút. Hai cái lắp xong ngay đây. Cái phía đông phải chờ, gỗ ở kho thóc mà đêm tôi không dám ra đó.
- Người chơi: [TH.falk._linh.1] Vì sao?  → tới TH.falk._so
- Người chơi: [TH.falk._linh.2] Nghe tiếng cối quay cũng sướng tai.

Falk:
[TH.falk._so] Cướp trên cao nguyên xuống dòm kho mấy hôm nay. Cậu hỏi Joss, nó giữ kho.
- Người chơi: [TH.falk._so.1] Tôi sẽ hỏi.

Bà Thea (hiện khi: bong_lua:5):
[TH.thea.d] Cối quay rồi. Tôi đứng đây nghe từ nãy tới giờ, không dám vào nhà sợ nó dừng. ¶ Cậu tìm được gì ngoài ruộng?
- Người chơi: [TH.thea.d.1] Cột đá dựng tới đâu, giếng cạn tới đó.  → tới TH.thea._cot

Bà Thea:
[TH.thea._cot] …Tôi cũng nghĩ vậy, mà không dám nói thành lời. Nói ra thì ba trăm miệng ăn ở đây biết đi đâu. ¶ Cậu lên Bạch Thành thì hỏi họ giúp tôi một câu: lúa trắng này, ai ăn?
- Người chơi: [TH.thea._cot.1] Cháu sẽ hỏi.

Lyra (hiện khi: bong_lua):
[TH.lyra.dv] Tôi vẽ xong cánh đồng rồi. Nửa đông vàng, nửa tây trắng, ranh giới thẳng như kẻ thước. Lúa thì không tự mọc thẳng hàng như vậy.

### Nhiệm vụ ba_chia: Ba Chìa Khóa Cửa Đập (chính, cấp 1, người giao: Liv)

[NV.ba_chia.ten] Ba Chìa Khóa Cửa Đập
[NV.ba_chia.gioithieu] Cửa đập cổ của Bến Liễu kẹt cứng, nước dâng ngập Chợ Sông. Hầm đập bị triều đình khóa từ năm 389, ổ khóa có ba lỗ.

**Việc cần làm, hiện ở góc màn hình**

- [NV.ba_chia.0] Tới Bến Liễu gặp thị trưởng Liv
- [NV.ba_chia.1] Xin chìa thứ ba ở đền của thầy Oswin
- [NV.ba_chia.2] Hỏi ông lão câu suông về chìa số 2
- [NV.ba_chia.3] Lên Cửa Đập Cổ, tra ba chìa vào hầm đập
  - Chữ trên nút: [NV.ba_chia.3.nut] Tra ba chìa khóa vào ổ
- [NV.ba_chia.4] Quay tay quay cho ba bầu nước bằng nhau
- [NV.ba_chia.5] Xem trục đá phía sau tay quay
  - Chữ trên nút: [NV.ba_chia.5.nut] Gạt gỉ đồng trên trục đá
- [NV.ba_chia.6] Về báo cho Liv

**Cảnh cắt: dap_xong**

Người dẫn:
[CC.dap_xong.2] Ba bầu nước đứng ngang nhau. Cửa giữa rên lên, rồi nhả ra một hơi thở dài mười ba năm.

Người dẫn:
[CC.dap_xong.5] Phía Bến Liễu, nước đang rút khỏi Chợ Sông.

**Cảnh cắt: mo_hop_dap**

Người dẫn:
[CC.mo_hop_dap.2] Con dấu triều đình năm 389 gãy đôi. Ba bầu nước trên tường: trái đầy ba nấc, giữa cạn, phải đầy ba nấc.

**Cảnh cắt: xem_truc**

Người dẫn:
[CC.xem_truc.1] Dưới lớp gỉ là dấu của thợ đúc. Cùng một dấu với những cái van dưới Giếng Sâu Solbrook.

Người dẫn:
[CC.xem_truc.2] Nước rút để lộ một mái ngói nhỏ dưới đáy vực, bên trong có đốm sáng. Sâu quá, chưa xuống được. Bạn đánh dấu lên bản đồ.

**Đối thoại**

Lyra (hiện khi: ba_chia:0-2):
[TH.lyra.bl] Về nhà rồi. Mà nhà tôi đang ngập tới mắt cá. ¶ Tìm cô Liv đi, cô ấy hay đứng ở quảng trường này. Còn ông Harek thì… nhẹ nhàng với ông ấy nhé.

Liv (hiện khi: ba_chia:0):
[TH.liv.a] Cẩn thận chân! Kè này đáng ra phải khô. ¶ Cửa giữa ngoài đập kẹt cứng, nước cứ dâng. Tôi viết ba lá thư lên Bạch Thành xin mở hầm đập. Trả lời đúng một chữ: cấm.
- Người chơi: [TH.liv.a.1] Hầm đập có ba ổ khóa.  → tới TH.liv._ba

Liv:
[TH.liv._ba] Ba ổ, ba chìa. Tòa thị trưởng giữ chìa số một, đây. Chìa số ba thì cha cũ của đền giữ, giờ chắc trong tay thầy Oswin. ¶ Còn chìa số hai, sổ ghi là "thất lạc". Mà cứ nhắc tới nó thì ông Harek ngoài kia lại cười to hơn bình thường.
- Người chơi: [TH.liv._ba.1] Tôi đi tìm.

Liv (hiện khi: ba_chia:1-5):
[TH.liv.b] Chợ sông chèo thuyền vào tận sạp cá. Khách cười, Pella thì không.

Thầy Oswin (hiện khi: ba_chia:1):
[TH.oswin.a] Chìa khóa cửa đập? Có, treo sau tượng. Thầy trước dặn tôi: ai tới hỏi mà chân ướt thì đưa. ¶ Thầy Oswin nhìn xuống đôi giày sũng nước của bạn, rồi đi lấy chìa.
- Người chơi: [TH.oswin.a.1] Cảm ơn thầy.

Harek (hiện khi: ba_chia:2):
[TH.harek.a] "Lại cậu. Cá hôm nay vẫn không cắn. Cá bận." ¶ Ông liếc hai chiếc chìa đồng trong tay bạn. Tiếng cười nhỏ dần.
- Người chơi: [TH.harek.a.1] Chìa số hai ở chỗ ông.  → tới TH.harek._hai

Harek:
[TH.harek._hai] "Chìa nào? Lão điên mà. Người điên thì không giữ chìa." ¶ Bàn tay ông đặt lên cán cần câu, không buông.
- Người chơi: [TH.harek._hai.1] Lyra đang đợi ngoài kia. Nhà cô ấy ngập rồi.  → tới TH.harek._lyra

Harek:
[TH.harek._lyra] Rất lâu, chỉ có tiếng nước. ¶ Harek vặn đuôi cần câu. Bên trong ống tre, bọc trong vải dầu, là chiếc chìa thứ hai. ¶ "Mười ba năm. Giả điên mệt lắm, cậu ạ. Mệt hơn làm kỹ sư." Giọng ông không còn run nữa. "Ba bầu nước. Mỗi tay quay rót một nấc sang bầu bên phải nó, bầu cuối rót về bầu đầu. Ba bầu bằng nhau thì cửa giữa mới thở ra."
- Người chơi: [TH.harek._lyra.1] Ông có gì muốn nhắn cho Lyra không?  → tới TH.harek._nhan
- Người chơi: [TH.harek._lyra.2] Tôi sẽ mở cửa đập.

Harek:
[TH.harek._nhan] "Chưa. Khi nào con bé tự xuống được đáy sông thì lão mới có mặt mũi mà nói. Bảo nó… vẽ tiếp."
- Người chơi: [TH.harek._nhan.1] Tôi sẽ mở cửa đập.

Harek (hiện khi: ba_chia:3|ba_chia:4):
[TH.harek.b] "Hai, hai, hai. Đừng tham. Rót quá tay thì rót tiếp cho nó chạy hết vòng."

Liv (hiện khi: ba_chia:6):
[TH.liv.c] Nghe không? Kè kêu lách tách. Đá đang khô đấy! ¶ Cậu thấy gì dưới hầm đập?
- Người chơi: [TH.liv.c.1] Dấu thợ đúc giống hệt cái giếng ở Solbrook.  → tới TH.liv._dau

Liv:
[TH.liv._dau] Hai nơi cách nhau nửa ngày ngựa, cùng một tay thợ… ¶ Cha mẹ Lyra từng nói với tôi y câu đó. Năm 389. Một tháng sau thì họ mất. Đừng để con bé đi một mình lên Bạch Thành nhé.
- Người chơi: [TH.liv._dau.1] Tôi đi cùng cô ấy.

Lyra (hiện khi: ba_chia):
[TH.lyra.bl2] Tôi canh mực nước ở đây. Khi nào bạn quay đúng, tôi sẽ thấy trước cả bạn.

### Nhiệm vụ ao_choang: Chiếc Áo Choàng Trắng (chính, cấp 1, người giao: Lyra)

[NV.ao_choang.ten] Chiếc Áo Choàng Trắng
[NV.ao_choang.gioithieu] Vaelen từng là kỵ sĩ của Bạch Thành. Lyra muốn biết vì sao ông bỏ đi trước khi hai người bước vào chính nơi ông đã rời bỏ.

**Việc cần làm, hiện ở góc màn hình**

- [NV.ao_choang.0] Gặp Lyra trước quán trọ Bến Liễu
- [NV.ao_choang.1] Tìm Mộ Cổ Kỵ Sĩ trong Rừng Phong Lâm
- [NV.ao_choang.2] Lên Cao Nguyên Cối Gió, gặp người thợ săn ở Tháp Canh Đổ
- [NV.ao_choang.3] Lên đỉnh tháp xem hai thanh kiếm gỉ
  - Chữ trên nút: [NV.ao_choang.3.nut] Xem hai thanh kiếm cắm chéo

**Đối thoại**

Lyra (hiện khi: ao_choang:0):
[TH.lyra.ao] Nước rút rồi, nghe chợ ồn chưa kìa! ¶ Tôi đang nghĩ về Vaelen. Ông ấy bảo mình đem thư tới Bạch Thành, mà chính ông ấy lại từ đó bỏ đi. Tôi muốn biết vì sao, trước khi mình gõ cửa.
- Người chơi: [TH.lyra.ao.1] Bắt đầu từ đâu?  → tới TH.lyra._dau

Lyra:
[TH.lyra._dau] Rừng Phong Lâm. Có một ngôi mộ kỵ sĩ đời đầu, người ta đồn gần đó có bộ giáp hoàng gia bỏ lại. ¶ Rồi lên cao nguyên. Thợ săn Kaelen ở Tháp Canh Đổ thuộc từng lối mòn dưới Đầm Sậy. Tôi xuống đầm trước, hẹn bạn ở cửa cống.
- Người chơi: [TH.lyra._dau.1] Hẹn gặp ở đầm.

Kaelen (hiện khi: ao_choang:2):
[TH.kaelen.a] Người mặc áo choàng vá bằng da của bốn vùng đất đang nhìn xuống cao nguyên. Mặt anh đầy vết cào, và anh đang cười. ¶ "Hai người đi từ mộ kỵ sĩ lên. Bùn đỏ của rừng phong, dính ở mép giày. Tìm ai?"
- Người chơi: [TH.kaelen.a.1] Tìm đường xuống Đầm Sậy.  → tới TH.kaelen._dam
- Người chơi: [TH.kaelen.a.2] Anh có biết Vaelen không?  → tới TH.kaelen._va

Kaelen:
[TH.kaelen._dam] "Đi theo mép đá trắng, thấy sậy cao quá đầu thì rẽ về phía có mùi sắt. Có cái cửa cống. Dân áo tro vẫn ra vào đó ban đêm, họ đi mười hai người và luôn bước nhẹ." ¶ Anh gõ vào tấm bảng gỗ sau lưng. "Còn khi nào rảnh tay thì ngó cái bảng này. Mỗi con ở đây đều là một vết thương biết thở của vùng đất."
- Người chơi: [TH.kaelen._dam.1] Tôi sẽ quay lại xem bảng.

Kaelen:
[TH.kaelen._va] "Biết. Năm 398 ông ấy quỳ trước Sảnh Trắng xin mở kho thuốc. Họ bảo không được gây hoang mang trước mùa thu thuế." ¶ Nụ cười của anh tắt một chút. "Tôi bỏ việc trước ông ấy vài năm. Lý do nhỏ hơn nhiều: họ bắt tôi săn thú để nhồi bông."
- Người chơi: [TH.kaelen._va.1] Còn đường xuống Đầm Sậy?  → xem TH.kaelen._dam

### Nhiệm vụ cong_co: Cống Ngầm Cổ (chính, cấp 1, người giao: Lyra)

[NV.cong_co.ten] Cống Ngầm Cổ
[NV.cong_co.gioithieu] Bức thư Vaelen để lại chỉ tới một nhà kho kín trong hệ thống thoát nước cổ dưới Đầm Sậy.

**Việc cần làm, hiện ở góc màn hình**

- [NV.cong_co.0] Gặp Lyra trước cửa cống ở Đầm Sậy
- [NV.cong_co.1] Châm chậu dầu bên trái cửa cống
  - Chữ trên nút: [NV.cong_co.1.nut] Châm đuốc vào chậu dầu
- [NV.cong_co.2] Châm chậu dầu bên phải
  - Chữ trên nút: [NV.cong_co.2.nut] Châm đuốc vào chậu dầu
- [NV.cong_co.3] Xuống lòng cống
- [NV.cong_co.4] Lao qua đám khí, châm chậu dầu trong hốc tường
  - Chữ trên nút: [NV.cong_co.4.nut] Châm đuốc vào chậu dầu
- [NV.cong_co.5] Tới bể lắng, châm chậu dầu cuối
  - Chữ trên nút: [NV.cong_co.5.nut] Châm đuốc vào chậu dầu
- [NV.cong_co.6] Dọn toán canh trong nhà kho kín
- [NV.cong_co.7] Vào căn phòng cuối cống, xem tấm bảng than
  - Chữ trên nút: [NV.cong_co.7.nut] Đọc bảng than
- [NV.cong_co.8] Đọc lá thư trên bàn
- [NV.cong_co.9] Mở hộc tủ đá khóa kín
  - Chữ trên nút: [NV.cong_co.9.nut] Dùng búa của Garrick gõ vào ổ khóa đá
- [NV.cong_co.10] Đọc nửa bản hiệp ước
- [NV.cong_co.11] Nói chuyện với Lyra

**Cảnh cắt: cong_mo**

Người dẫn:
[CC.cong_mo.1] Lửa liếm dọc khe cửa. Khí hăng bùng lên một vệt xanh rồi tắt.

Người dẫn:
[CC.cong_mo.5] Cửa cống gỉ từ từ thụt vào tường.

**Cảnh cắt: khi_tan**

Người dẫn:
[CC.khi_tan.1] Khí vàng cháy phụt một vệt dài dưới vòm gạch, rồi không gian trong trở lại.

**Cảnh cắt: khi_tan_2**

Người dẫn:
[CC.khi_tan_2.3] Bể lắng sáng bừng. Song sắt phía cuối rút lên. Có tiếng người bên trong.

**Cảnh cắt: xem_bang**

Người dẫn:
[CC.xem_bang.0] Tấm bảng ghi theo ngày, nét phấn mỗi dòng một yếu hơn. Dòng cuối chỉ còn nửa chữ.

Người dẫn:
[CC.xem_bang.1] Hồ sơ bệnh án ghim phía sau dẫn tới một hộc tủ đá khóa kín bên tường.

**Cảnh cắt: mo_tu**

Người dẫn:
[CC.mo_tu.2] Một nhát, đúng mạch đá. Mặt tủ nứt làm đôi. Bên trong là một cuộn da cháy góc, hai dấu sáp đỏ.

**Đối thoại**

Lyra (hiện khi: cong_co:0):
[TH.lyra.co] Đây rồi. Lá thư của Vaelen nói "kho kín, dưới sậy, sau cửa gỉ". ¶ Đừng hít sâu. Khí trong này nặng, nó nằm sát mặt nước. Nhưng nó sợ lửa. Thấy hai chậu dầu kia không?
- Người chơi: [TH.lyra.co.1] Đưa tôi mấy cây đuốc.

Lyra (hiện khi: cong_co:1-3):
[TH.lyra.co2] Châm cả hai chậu, khí trước cửa sẽ cháy hết. Vào trong mà thấy không khí ngả vàng thì chạy, đừng đi.

Lyra (hiện khi: cong_co:7-10):
[TH.lyra.kham] Tôi vào được rồi, lửa cháy hết khí. Căn phòng này… có người từng ở đây rất lâu, và rất tử tế.

Lyra (hiện khi: cong_co:11):
[TH.lyra.kham2] Để tôi đọc lại. "Bất kỳ ai tiết lộ cơ chế hút mạch của Trụ Ấn cho thứ dân đều bị ghép tội phản loạn." ¶ Họ biết. Hai trăm bảy mươi tám năm, họ biết.
- Người chơi: [TH.lyra.kham2.1] Elena là em gái của Cassian.  → tới TH.lyra._em
- Người chơi: [TH.lyra.kham2.2] Cha mẹ bạn cũng tìm ra chuyện này?  → tới TH.lyra._cha

Lyra:
[TH.lyra._em] Và cô ấy chết trong căn phòng này, trong khi bản hiệp ước nằm ngay dưới hộc tủ. ¶ Tôi vẫn giận ông ta. Nhưng giờ tôi biết mình đang giận ai.
- Người chơi: [TH.lyra._em.1] Ta mang cái này lên Bạch Thành.  → tới TH.lyra._len

Lyra:
[TH.lyra._len] Thang ở góc phòng dẫn thẳng lên Xóm Bỏ Hoang. Tôi có giấy thông hành cũ của cha mẹ, chắc còn dùng được. ¶ Lên thôi. Tôi cần nắng.
- Người chơi: [TH.lyra._len.1] Đi.

Lyra:
[TH.lyra._cha] Tôi không biết. Người ta bảo họ chết đuối. ¶ Tôi chưa bao giờ tin. Cha tôi bơi giỏi hơn cá.
- Người chơi: [TH.lyra._cha.1] Elena là em gái của Cassian.  → xem TH.lyra._em

### Nhiệm vụ sanh_trang: Sảnh Đá Trắng (chính, cấp 1, người giao: Aldric)

[NV.sanh_trang.ten] Sảnh Đá Trắng
[NV.sanh_trang.gioithieu] Hai dấu sáp đỏ: Aurelia và Kazenori. Người duy nhất ở Bạch Thành có thể trả lời là Tể tướng Aldric.

**Việc cần làm, hiện ở góc màn hình**

- [NV.sanh_trang.0] Lên kinh đô Bạch Thành
- [NV.sanh_trang.1] Xin quản gia Sybil cho vào Sảnh Trắng
- [NV.sanh_trang.2] Đưa bản hiệp ước cho Tể tướng Aldric

**Cảnh cắt: mo_san**

Aldric:
[CC.mo_san.0] Sybil. Cho mọi người lui ra.

Người dẫn:
[CC.mo_san.4] Bông lúa khắc giữa sàn tách làm đôi. Gió lạnh thổi lên từ một cầu thang đá trắng.

Lyra:
[CC.mo_san.5] Ba trăm năm uống trà ngay trên miệng nó…

**Đối thoại**

Lyra (hiện khi: sanh_trang:0-1):
[TH.lyra.bt] Mọi người đều khen tường thành Bạch Thành trắng như ngà voi. Không ai để ý rằng càng gần chân tường, cỏ càng mọc thưa và rễ cây đều mọc ngược ra ngoài. ¶ Cứ như mặt đất đang cố chạy trốn khỏi tòa thành này.

Sybil (hiện khi: sanh_trang:1):
[TH.sybil.a] Tể tướng không tiếp khách sau giờ Ngọ. Cũng không tiếp trước giờ Ngọ. ¶ Bà đọc tờ giấy thông hành Lyra đưa, lật lại, đọc lần nữa. Rồi bà thấy phong thư dấu sáp đỏ.
- Người chơi: [TH.sybil.a.1] Đội trưởng Vaelen gửi.  → tới TH.sybil._va

Sybil:
[TH.sybil._va] Tay bà khựng lại đúng một nhịp. ¶ "Đi thẳng, đừng giẫm lên bông lúa khắc giữa sàn. Ngài ấy đang uống trà."
- Người chơi: [TH.sybil._va.1] Cảm ơn bà.

Lyra (hiện khi: sanh_trang:2):
[TH.lyra.sanh] Nói đi. Tôi đứng ngay sau bạn.

Aldric (hiện khi: sanh_trang:2):
[TH.aldric.a] Aldric đọc hết bản hiệp ước, không bỏ dòng nào, rồi đặt nó xuống cạnh ấm trà. Ông rót thêm hai chén. ¶ "Trà còn nóng. Ngồi đi."
- Người chơi: [TH.aldric.a.1] Ngài biết chuyện này từ bao giờ?  → tới TH.aldric._noi

Aldric:
[TH.aldric._noi] "Ta biết cậu nghĩ mình vừa vạch trần một âm mưu xấu xa. Vậy ta hỏi cậu: nếu ngày mai ta treo bản hiệp ước này giữa quảng trường và nói với ba vạn dân Bạch Thành rằng mặt đất dưới chân họ sẽ chết trong bốn mươi năm nữa, cậu nghĩ chuyện gì sẽ xảy ra?"
- Người chơi: [TH.aldric._noi.1] …  → tới TH.aldric._noi2

Aldric:
[TH.aldric._noi2] "Lương thực bị vơ vét, người giết người tranh mảnh đất cuối cùng, vương quốc sụp đổ trong một mùa đông — sớm hơn cả cái chết của Vân Mạch. Ta nói dối để họ có thêm ba trăm năm làm lễ cưới, sinh con, và ăn bánh mì ấm. Cậu có giải pháp nào tốt hơn không?"
- Người chơi: [TH.aldric._noi2.1] Bà Thea hỏi: lúa trắng này, ai ăn?  → tới TH.aldric._lua
- Người chơi: [TH.aldric._noi2.2] Có một học giả từng mang giải pháp tới đây.  → tới TH.aldric._cass

Aldric:
[TH.aldric._lua] Ông xoay chiếc nhẫn đá vôi khắc bông lúa gãy nửa trên ngón tay. Bữa tối trên khay cạnh ông là bánh mì khô và súp cải. ¶ "Ta. Từ mùa xuân tới giờ." Ông không nói thêm.
- Người chơi: [TH.aldric._lua.1] Có một học giả từng mang giải pháp tới đây.  → tới TH.aldric._cass

Aldric:
[TH.aldric._cass] Tay Aldric dừng trên quai ấm.
- Người chơi: [TH.aldric._cass.1] Các ngài đốt bản vẽ của Cassian. Rồi em gái ông ấy chết vì chính thứ các ngài giấu.  → tới TH.aldric._im

Aldric:
[TH.aldric._im] Aldric im lặng rất lâu. Ngoài cửa sổ, chuông thánh đường điểm hết một hồi. ¶ Ông mở hộc bàn, lấy ra một phiến ấn đá trắng, đưa cho bạn bằng cả hai tay. ¶ "Nếu cậu thực sự muốn lấy Mảnh Ấn thứ nhất để mở Đèo Sương và tìm cách khác, hãy tự xuống Hầm Bạch Thành mà chứng minh mình đủ sức đứng trước thứ mà Triều đại Dệt Trời để lại."
- Người chơi: [TH.aldric._im.1] Mở cửa đi.

### Nhiệm vụ duoi_dat: Dưới Chân Cung Điện Trắng (chính, cấp 1, người giao: Aldric)

[NV.duoi_dat.ten] Dưới Chân Cung Điện Trắng
[NV.duoi_dat.gioithieu] Cầu thang mở ra ngay trước ngai. Bên dưới là thứ mà Triều đại Dệt Trời để lại.

**Việc cần làm, hiện ở góc màn hình**

- [NV.duoi_dat.0] Xuống Hầm Bạch Thành
- [NV.duoi_dat.1] Bốn cặp kỵ sĩ quay lưng lại cửa ấn. Xoay cho tất cả nhìn vào
- [NV.duoi_dat.2] Bước qua cửa ấn
- [NV.duoi_dat.3] Xuống chân Trụ Ấn Phương Nam và chạm vào nó
  - Chữ trên nút: [NV.duoi_dat.3.nut] Đặt tay lên Trụ Ấn
- [NV.duoi_dat.4] Đánh bại Thạch Vệ Bạch Thành
- [NV.duoi_dat.5] Tách mảnh ấn khỏi lõi trụ
  - Chữ trên nút: [NV.duoi_dat.5.nut] Tách Mảnh Địa Mạch
- [NV.duoi_dat.6] Trở lên gặp Aldric

**Cảnh cắt: tuong_xong**

Người dẫn:
[CC.tuong_xong.1] Tám kỵ sĩ đá cùng nhìn về một phía, lần đầu tiên sau ba trăm năm.

Người dẫn:
[CC.tuong_xong.3] Khe vàng trên cửa ấn sáng lên. Phiến đá đen trượt sang hai bên.

**Cảnh cắt: guardian_2**

Người dẫn:
[CC.guardian_2.2] Thạch Vệ rút mạch từ Trụ Ấn. Sóng chấn động lan trên sàn: né bằng Alt trái đúng lúc nó tới chân bạn.

**Cảnh cắt: guardian_3**

Người dẫn:
[CC.guardian_3.2] Giáp ngực vỡ, lõi vàng hở ra. Nó đánh nhanh hơn. Đỡ cho nó choáng rồi chém vào lõi.

**Cảnh cắt: thay_tru**

Người dẫn:
[CC.thay_tru.2] Một cây kim bạc cắm xuyên từ trần xuống lòng đất. Quanh chân nó, đá trắng đã hóa thành cát xám.

**Cảnh cắt: ve_day**

Người dẫn:
[CC.ve_day.2] Trụ Ấn lạnh ngắt, rồi bỗng rung. Pho tượng quỳ trong bóng tối phía sau đứng dậy.

Thạch Vệ:
[CC.ve_day.3] Giữ yên khung cửi, chớ để kẻ phàm chạm kim.

Người dẫn:
[CC.ve_day.6] Viền trắng thì đỡ để đập nứt giáp gối. Viền đỏ thì né.

**Cảnh cắt: lay_an**

Người dẫn:
[CC.lay_an.3] Mảnh ấn rời khỏi trụ, ấm nhẹ như nắm đất sau mưa chiều. Trụ Ấn không sập. Nó chỉ thôi rên.

(Chữ lớn giữa màn hình)
[CC.lay_an.4] Mảnh Địa Mạch
[CC.lay_an.4.dongphu] Mảnh Ấn thứ nhất

Người dẫn:
[CC.lay_an.5] Áp suất hút tại Aurelia giảm đi một phần tư.

**Đối thoại**

Lyra (hiện khi: duoi_dat:0-5):
[TH.lyra.ham] Tôi giữ cửa trên này. Bốn trăm năm không ai xuống, nên tôi không hứa là cầu thang còn đủ bậc đâu. ¶ Xuống tới nơi có đèn thì nhìn kỹ mấy pho tượng. Người ta không tạc tượng quay lưng lại vô cớ.

Aldric (hiện khi: duoi_dat:0-5):
[TH.aldric.b] "Ta đã đứng trước cầu thang này nhiều lần. Chưa lần nào ta bước xuống."

Lyra (hiện khi: duoi_dat:6):
[TH.lyra.ham2] Bạn lên rồi. Bạn… đang cầm nó đấy à? Ấm thật. ¶ Đưa cho ông ấy xem đi.

Aldric (hiện khi: duoi_dat:6):
[TH.aldric.c] Aldric nhìn mảnh ấn trong tay bạn, rồi nhìn ra cửa sổ. Dưới chân tường thành, có thứ gì đó đang ngả sang xanh. ¶ "Có lẽ ta đã già đến mức chỉ còn thấy nỗi sợ của con người mà quên mất lòng dũng cảm của họ."
- Người chơi: [TH.aldric.c.1] Ngài sẽ nói thật với họ chứ?  → tới TH.aldric._that

Aldric:
[TH.aldric._that] "Cho ta một mùa đông để dọn đủ thóc vào kho. Rồi ta sẽ tự đứng giữa quảng trường mà đọc nó, từng chữ một." ¶ Ông cúi đầu. Rất thấp. "Đèo Sương ở phía đông nam. Đi đi, trước khi ta kịp sợ trở lại."
- Người chơi: [TH.aldric._that.1] Tôi sẽ quay lại nghe ngài đọc.

### Nhiệm vụ guong_quay: Guồng Nước Quay Lại (chính, cấp 1, người giao: Elara)

[NV.guong_quay.ten] Guồng Nước Quay Lại
[NV.guong_quay.gioithieu] Áp suất hút tại Aurelia giảm đi một phần tư. Ở Solbrook, thêm những người khác mở mắt.

**Việc cần làm, hiện ở góc màn hình**

- [NV.guong_quay.0] Về Solbrook. Nhà thuốc sáng đèn
- [NV.guong_quay.1] Tới cối nước gặp Tomas
- [NV.guong_quay.2] Hai đứa song sinh đang tìm bạn
- [NV.guong_quay.3] Lyra ngồi cạnh Garrick

**Đối thoại**

Lyra (hiện khi: guong_quay:0-2):
[TH.lyra.lang] Tôi ngồi với bác Garrick. Bạn đi gặp mọi người đi, họ hỏi bạn suốt.

Elara (hiện khi: guong_quay:0):
[TH.elara.a] Khoan, để tôi hỏi trước. Hôm nay ngày mấy? …Trời đất. ¶ Ngồi xuống, đưa tay đây. Mạch cậu có mùi đầm lầy. Cậu đã đi đâu vậy?
- Người chơi: [TH.elara.a.1] Cống Ngầm Cổ. Phòng khám của Elena.  → tới TH.elara._elena

Elara:
[TH.elara._elena] Elara đặt cối thuốc xuống. Mắt cô đỏ hoe. ¶ "Tôi học cô ấy hai năm. Hồi đó tôi còn bé, đứng trên ghế mới với tới kệ thuốc."
- Người chơi: [TH.elara._elena.1] Anh trai cô ấy tên là Cassian.  → tới TH.elara._cass

Elara:
[TH.elara._cass] "Anh trai cô Elena… hồi đó năm nào anh ấy cũng gửi trà Kazenori về cho em gái, còn dặn tôi nhớ nhắc cô ấy mặc áo ấm. Sao người đàn ông đó lại biến thành thế này?"
- Người chơi: [TH.elara._cass.1] Tôi cũng muốn hỏi ông ấy câu đó.

Tomas (hiện khi: guong_quay:1):
[TH.tomas.a] Khoan đã, đừng nói gì. Nghe đi. ¶ …Ba guồng. Cả ba. Tôi ngủ mà cứ mơ nghe thấy nó, tỉnh ra thì nó im, tôi chạy xuống tới nơi thì nó bắt đầu quay.
- Người chơi: [TH.tomas.a.1] Nước suối mạnh lên rồi.  → tới TH.tomas._nuoc

Tomas:
[TH.tomas._nuoc] Cậu làm phải không? Con bé Lyra kể hết rồi. Tôi chẳng biết cảm ơn kiểu gì ngoài bột. ¶ Mà này, hai đứa nhỏ nhà tôi chưa biết đã ngủ bao lâu. Cậu nói nhẹ thôi nhé.
- Người chơi: [TH.tomas._nuoc.1] Tôi hiểu.

Milo (hiện khi: guong_quay:2):
[TH.milo.a] Anh ơi, đèn giấy đêm qua bay cao đến đâu rồi ạ?
- Người chơi: [TH.milo.a.1] Cao lắm. Qua khỏi Đỉnh Hương Ấn.  → tới TH.milo._cao

Milo:
[TH.milo._cao] Mina! Anh bảo đèn hai con cá qua khỏi núi rồi! ¶ Thế sao chú Garrick vẫn ngủ ạ? Chú ngủ đứng. Em với Mina treo đèn ở cửa rồi, để chú dậy là thấy liền.
- Người chơi: [TH.milo._cao.1] Treo cho sáng vào nhé.

Lyra (hiện khi: guong_quay:3):
[TH.lyra.lang2] Tôi bắt mạch lại rồi. Bốn sợi, giờ còn ba. ¶ Tay bác ấy ấm hơn hôm qua. Tôi không tưởng tượng đâu, tôi có ghi số.
- Người chơi: [TH.lyra.lang2.1] Ba mảnh nữa.  → tới TH.lyra._ba

Lyra:
[TH.lyra._ba] Hiệp ước có hai con dấu. Dấu thứ hai là của Kazenori, bên kia Đèo Sương. Cổng đèo khóa bằng ấn. ¶ Mà bạn thì đang cầm một mảnh ấn.
- Người chơi: [TH.lyra._ba.1] Hẹn bạn ở cổng đèo.

### Nhiệm vụ deo_suong: Cổng Đèo Sương (chính, cấp 1, người giao: Lyra)

[NV.deo_suong.ten] Cổng Đèo Sương
[NV.deo_suong.gioithieu] Cổng đá ở ranh giới Đông Nam đóng chặt đã mấy chục năm. Ổ khóa của nó đúng bằng mảnh ấn trong tay bạn.

**Việc cần làm, hiện ở góc màn hình**

- [NV.deo_suong.0] Tới Cổng Đèo Sương, cuối đường cái quan phía đông
- [NV.deo_suong.1] Đặt Mảnh Địa Mạch vào ổ khóa cổ
  - Chữ trên nút: [NV.deo_suong.1.nut] Áp Mảnh Địa Mạch vào ổ khóa
- [NV.deo_suong.2] Bước qua cổng

**Cảnh cắt: mo_deo**

Người dẫn:
[CC.mo_deo.1] Mảnh Địa Mạch ngân lên. Ổ khóa trả lời bằng đúng nốt ấy.

Người dẫn:
[CC.mo_deo.7] Cánh cổng nặng nề mở ra trong màn sương trắng dày đặc.

Lyra:
[CC.mo_deo.8] Nghe không? Tiếng sáo tre.

**Cảnh cắt: het_hoi_2**

(Chữ lớn giữa màn hình)
[CC.het_hoi_2.0] Bạch Thành và Lời Nói Dối Dưới Đồi Đá Trắng
[CC.het_hoi_2.0.dongphu] Hết Hồi 2

Lyra:
[CC.het_hoi_2.1] Sơn quốc Sương Kazenori. Đường mòn này còn đi được một đoạn, rồi sương dày lắm. Mình nghỉ ở đây đã nhé.

**Đối thoại**

Lyra (hiện khi: deo_suong:0):
[TH.lyra.deo] Nghe thử đi. Áp tai vào cửa ấy. ¶ Bên kia có gió. Và có mùi trà. Cánh cửa này đóng từ trước khi tôi sinh ra.
- Người chơi: [TH.lyra.deo.1] Tôi mở nhé.

Lyra (hiện khi: deo_suong):
[TH.lyra.deo2] Ổ khóa ở ngay chính giữa. Tay tôi run nên bạn làm đi.

Lyra (hiện khi: f:deo_suong):
[TH.lyra.deo3] Bản đồ của tôi hết giấy ở đúng chỗ này. Sang bên kia tôi phải vẽ tờ mới.

## 3.3 Nhiệm vụ phụ

### Nhiệm vụ doi_thoc: Đêm Đòi Thóc (phụ, cấp 5, người giao: Joss)

[NV.doi_thoc.ten] Đêm Đòi Thóc
[NV.doi_thoc.gioithieu] Toán cướp trên Cao Nguyên Cối Gió nhắn xuống: đêm nay chúng tới lấy thóc.

**Việc cần làm, hiện ở góc màn hình**

- [NV.doi_thoc.0] Gặp Joss khi đã sẵn sàng, đêm sẽ xuống ngay
- [NV.doi_thoc.1] Giữ kho thóc qua ba đợt cướp
- [NV.doi_thoc.2] Nói chuyện với Joss

**Cảnh cắt: thoc_dem**

(Chữ lớn giữa màn hình)
[CC.thoc_dem.3] Đêm Đòi Thóc
[CC.thoc_dem.3.dongphu] Đồng Vàng

Joss:
[CC.thoc_dem.4] Có đuốc trên sườn đồi. Tốp đầu tới rồi!

**Cảnh cắt: thoc_xong**

Người dẫn:
[CC.thoc_xong.3] Trời sáng. Cả năm cối gió của Đồng Vàng cùng quay.

**Đối thoại**

Joss (hiện khi: doi_thoc:0):
[TH.joss.b] Chúng đi ba tốp. Tốp đầu nhử, tốp sau mới có cung. ¶ Cậu gật là tôi tắt đèn, chúng thấy tối sẽ xuống ngay.
- Người chơi: [TH.joss.b.1] Tắt đèn đi.
- Người chơi: [TH.joss.b.2] Khoan đã.

Joss (hiện khi: doi_thoc:1):
[TH.joss.c] Tôi giữ cửa! Cậu giữ sân!

Joss (hiện khi: doi_thoc:2):
[TH.joss.d] Hết rồi? Hết thật rồi? ¶ Tôi đâm trúng được một đứa đấy nhé. Trúng cái mũ. ¶ Gỗ trong kho còn nguyên. Sáng mai Falk lắp nốt cối thứ năm, bánh cả làng giảm nửa giá!
- Người chơi: [TH.joss.d.1] Ngủ một giấc đi Joss.

Joss (hiện khi: can:doi_thoc):
[TH.joss.a] Này, cậu có kiếm. Tốt. Toán cướp trên cao nguyên nhắn xuống: đêm nay tới lấy thóc. ¶ Làng có mỗi tôi với cái chĩa.
- Người chơi: [TH.joss.a.1] Tôi ở lại đêm nay.
- Người chơi: [TH.joss.a.2] Để tôi chuẩn bị đã.

### Nhiệm vụ so_thuoc: Cuốn Sổ Thảo Dược Của Elena (phụ, cấp 6, người giao: Elara)

[NV.so_thuoc.ten] Cuốn Sổ Thảo Dược Của Elena
[NV.so_thuoc.gioithieu] Elena có một cuốn sổ tên Dược Thảo Đầm Sậy. Elara nhớ cô hay ghi nó ở một xóm nhỏ rìa đầm.

**Việc cần làm, hiện ở góc màn hình**

- [NV.so_thuoc.0] Tìm cuốn sổ ở Xóm Bỏ Hoang, rìa Đầm Sậy
  - Chữ trên nút: [NV.so_thuoc.0.nut] Nhặt cuốn sổ bọc vải dầu
- [NV.so_thuoc.1] Mang sổ về cho Elara

**Đối thoại**

Elara (hiện khi: so_thuoc:0):
[TH.elara.e] Xóm Bỏ Hoang, rìa Đầm Sậy. Tìm chỗ hiên có nắng ấy.
- Người chơi: [TH.elara.e.1] Mua bán

Elara (hiện khi: so_thuoc:1):
[TH.elara.b] Bọc vải dầu… đúng kiểu cô ấy gói. Đưa tôi. ¶ Trang này là chữ tôi. Chữ "sậy" viết sai ba lần, cô ấy khoanh đỏ cả ba.
- Người chơi: [TH.elara.b.1] Trong sổ có gì dùng được không?  → tới TH.elara._so

Elara:
[TH.elara._so] Hoa xanh Đầm Sậy. Cô ấy tìm ra cách trồng ở đất thường, chỉ thiếu nước ấm. Mà suối mình giờ ấm rồi. ¶ Tối nay cậu ra sau nhà tôi mà xem.
- Người chơi: [TH.elara._so.1] Tôi sẽ ra xem.

Elara (hiện khi: can:so_thuoc):
[TH.elara.d] Cô Elena có một cuốn sổ, tên là Dược Thảo Đầm Sậy. Trong phòng khám không có phải không? ¶ Vậy thì nó ở xóm rìa đầm. Cô ấy hay ngồi ghi ở hiên một nhà ngoài đó, vì có nắng.
- Người chơi: [TH.elara.d.1] Tôi đi tìm.
- Người chơi: [TH.elara.d.2] Mua thuốc
- Người chơi: [TH.elara.d.3] Để hôm khác.

### Nhiệm vụ mat_tich: Vụ Mất Tích Ở Học Viện (phụ, cấp 7, người giao: Isolde)

[NV.mat_tich.ten] Vụ Mất Tích Ở Học Viện
[NV.mat_tich.gioithieu] Một sinh viên lén đọc hồ sơ cũ của Cassian. Ba hôm nay không ai thấy cậu ấy nữa.

**Việc cần làm, hiện ở góc màn hình**

- [NV.mat_tich.0] Xem chồng hồ sơ cậu sinh viên đọc dở
  - Chữ trên nút: [NV.mat_tich.0.nut] Lật chồng hồ sơ
- [NV.mat_tich.1] Lần theo vệt sáp nến trên sàn
  - Chữ trên nút: [NV.mat_tich.1.nut] Đẩy chồng sách sang bên
- [NV.mat_tich.2] Xuống tầng hầm, đánh lui nhóm áo tím
- [NV.mat_tich.3] Đọc thứ họ đang viết dở
- [NV.mat_tich.4] Mở cũi sắt
  - Chữ trên nút: [NV.mat_tich.4.nut] Đập ổ khóa cũi
- [NV.mat_tich.5] Nói chuyện với cậu sinh viên
- [NV.mat_tich.6] Báo cho Isolde

**Cảnh cắt: xem_ho_so**

Người dẫn:
[CC.xem_ho_so.1] Bản vẽ một cây trụ, ký tên Cassian, mép giấy cháy sém. Có người giật nó khỏi lửa.

Người dẫn:
[CC.xem_ho_so.2] Vệt sáp nến tím nhỏ giọt từ bàn tới chồng sách sát tường.

**Đối thoại**

Isolde (hiện khi: mat_tich:0-5):
[TH.isolde.b] Chồng hồ sơ vẫn để nguyên trên bàn trong góc. Áo khoác cậu ấy cũng còn đó.

Cậu sinh viên (hiện khi: mat_tich:5):
[TH.sinh_vien.a] Các… các người không mặc áo tím. Tốt. Tốt quá. ¶ Tôi chỉ đọc có hai trang. Cassian không hề điên. Ông ấy tính đúng hết, chỉ là không ai chịu nghe.
- Người chơi: [TH.sinh_vien.a.1] Đám áo tím là ai?  → tới TH.sinh_vien._ai

Cậu sinh viên:
[TH.sinh_vien._ai] Họ gọi mình là Hội Dệt Lại. Họ ghét Cassian, nhưng cần bản vẽ của ông ấy. Họ muốn dựng lại Tháp Dệt Trời, kéo Đảo Trời xuống. ¶ Họ hỏi tôi về một cậu thợ rèn đi gỡ Mảnh Ấn. Tôi bảo không quen. Tôi… không quen thật.
- Người chơi: [TH.sinh_vien._ai.1] Giờ thì quen rồi. Lên thôi.

Isolde (hiện khi: mat_tich:6):
[TH.isolde.c] Tôi thấy cậu ấy rồi. Vừa vào đã đòi mượn sách. Cảm ơn cậu. ¶ Tầng hầm ngay dưới chân tôi mà mười năm nay tôi không biết. Từ mai tôi đếm cả sàn nhà.
- Người chơi: [TH.isolde.c.1] Khóa nắp hầm lại nhé.

Isolde (hiện khi: can:mat_tich):
[TH.isolde.a] Suỵt. Lại gần đây. ¶ Có cậu sinh viên hay ngồi bàn trong góc. Ba hôm trước cậu ấy mượn hồ sơ cũ của một học giả tên Cassian. Hồ sơ đáng ra đã đốt hết. Từ đó không ai thấy cậu ấy nữa.
- Người chơi: [TH.isolde.a.1] Cô báo lính chưa?  → tới TH.isolde._linh
- Người chơi: [TH.isolde.a.2] Tôi đi tìm.

Isolde:
[TH.isolde._linh] Tôi báo rồi. Họ ghi vào sổ là "bỏ học". ¶ Người bỏ học thì mang theo áo khoác chứ.
- Người chơi: [TH.isolde._linh.1] Tôi đi tìm.

### Nhiệm vụ con_moi: Con Mồi Trên Đồi Đá Trắng (phụ, cấp 8, người giao: Borin)

[NV.con_moi.ten] Con Mồi Trên Đồi Đá Trắng
[NV.con_moi.gioithieu] Mỏ sắt hoàng gia đóng cửa, Xưởng Đúc tắt lò. Thợ mỏ nói nghe tiếng cánh đập trên nóc hầm.

**Việc cần làm, hiện ở góc màn hình**

- [NV.con_moi.0] Xem biển cấm ở Mỏ Sắt Bỏ Hoang
  - Chữ trên nút: [NV.con_moi.0.nut] Xem đôi cánh ai đó vẽ thêm lên biển
- [NV.con_moi.1] Lên cao nguyên, xem cánh cối bị cào
  - Chữ trên nút: [NV.con_moi.1.nut] Đo vết cào trên cánh cối
- [NV.con_moi.2] Tìm lông ánh kim quanh Tháp Canh Đổ
  - Chữ trên nút: [NV.con_moi.2.nut] Nhặt chiếc lông ánh kim
- [NV.con_moi.3] Trở lại miệng mỏ, hạ Ưng Cánh Sắt
- [NV.con_moi.4] Báo cho Borin ở Xưởng Đúc Hoàng Gia

**Cảnh cắt: nhom_lo**

Người dẫn:
[CC.nhom_lo.2] Lò cao nuốt than, gầm lên. Trên ống khói Xưởng Đúc Hoàng Gia, khói trắng bay lên lần đầu sau nhiều năm.

**Cảnh cắt: xem_cao**

Người dẫn:
[CC.xem_cao.1] Ba vết song song, sâu hai đốt tay. Gỗ sồi mà như bơ. Vuốt kéo từ trên xuống.

**Đối thoại**

Borin (hiện khi: con_moi:0-3):
[TH.borin.c] Cẩn thận, nó đánh từ trên cao xuống. Bóng nó tới trước nó.
- Người chơi: [TH.borin.c.1] Mở lò rèn
- Người chơi: [TH.borin.c.2] Ráp và sửa trượng

Borin (hiện khi: con_moi:4):
[TH.borin.a] Tôi nghe tin rồi, chạy ra mở cửa xưởng trước cả cậu! ¶ Bốn năm trời lò lạnh. Có sắt mỏ là có lửa. Đứng lui ra, tôi nhóm đây.
- Người chơi: [TH.borin.a.1] Nhóm đi bác.

Borin (hiện khi: can:con_moi):
[TH.borin.b] Xưởng Đúc Hoàng Gia đằng kia kìa, thấy ống khói không khói không? Mỏ sắt đóng thì xưởng đóng. ¶ Thợ bảo có tiếng cánh đập trên nóc hầm rồi đất nứt. Quan trên bảo thợ say. Tôi thì tin thợ.
- Người chơi: [TH.borin.b.1] Tôi đi xem con gì.
- Người chơi: [TH.borin.b.2] Mở lò rèn
- Người chơi: [TH.borin.b.3] Ráp và sửa trượng
- Người chơi: [TH.borin.b.4] Để sau.

### Nhiệm vụ san_lon: Dấu Lợn Rừng Đá Cuội (phụ, cấp 5, người giao: Kaelen)

[NV.san_lon.ten] Dấu Lợn Rừng Đá Cuội
[NV.san_lon.gioithieu] Luống lúa bị cày nát thành đường thẳng rộng hai thước, dọc đường rơi mảnh đá vôi.

**Việc cần làm, hiện ở góc màn hình**

- [NV.san_lon.0] Tìm vệt lúa bị cày ở phía nam Đồng Vàng
  - Chữ trên nút: [NV.san_lon.0.nut] Xem mảnh đá vôi bong ra
- [NV.san_lon.1] Đi dọc theo vệt cày
  - Chữ trên nút: [NV.san_lon.1.nut] Xem dấu chân cuối vệt
- [NV.san_lon.2] Hạ con thú
- [NV.san_lon.3] Báo cho Kaelen ở Tháp Canh Đổ

**Đối thoại**

Kaelen (hiện khi: san_lon:3):
[TH.kaelen.x_san_lon] "Vảy đá trên lưng dày vậy à? Nó ăn phải rễ lúa khô mạch. Đất bệnh thì thú bệnh theo."
- Người chơi: [TH.kaelen.x_san_lon.1] Đây là phần của nó.

Kaelen (hiện khi: f:san_lon f:san_huou f:san_coc f:san_ung !f:thuong_4):
[TH.kaelen.bon] Bốn con ở Aurelia, đủ cả bốn. Tôi treo bảng này sáu năm, cậu là người đầu tiên gạch hết một hàng. ¶ Cầm lấy. Dao của tôi hồi còn đi săn cho nhà vua. Nó chưa từng dùng để làm tiêu bản.
- Người chơi: [TH.kaelen.bon.1] Tôi sẽ giữ nó cẩn thận.

### Nhiệm vụ san_huou: Dấu Hươu Gai (phụ, cấp 6, người giao: Kaelen)

[NV.san_huou.ten] Dấu Hươu Gai
[NV.san_huou.gioithieu] Lá phong rụng bị gai gỗ đóng thành hàng lên thân cây.

**Việc cần làm, hiện ở góc màn hình**

- [NV.san_huou.0] Tìm thân cây bị đóng lá trong Rừng Phong Lâm
  - Chữ trên nút: [NV.san_huou.0.nut] Xem hàng gai đóng trên vỏ cây
- [NV.san_huou.1] Theo hàng gai tới thân cây cuối
  - Chữ trên nút: [NV.san_huou.1.nut] Ngửi mùi nhựa khét
- [NV.san_huou.2] Hạ con thú
- [NV.san_huou.3] Báo cho Kaelen ở Tháp Canh Đổ

**Đối thoại**

Kaelen (hiện khi: san_huou:3):
[TH.kaelen.x_san_huou] "Gạc mọc trùm cả mắt… Nó không giận ai đâu, nó chỉ không nhìn thấy gì nữa. Cậu làm vậy là tốt cho nó."
- Người chơi: [TH.kaelen.x_san_huou.1] Đây là phần của nó.

### Nhiệm vụ san_coc: Dấu Cóc Bùn (phụ, cấp 9, người giao: Kaelen)

[NV.san_coc.ten] Dấu Cóc Bùn
[NV.san_coc.gioithieu] Bọt khí xám bạc nổi dày dọc mép sậy, mùi nước sắt nồng.

**Việc cần làm, hiện ở góc màn hình**

- [NV.san_coc.0] Tìm chỗ sủi bọt xám gần cửa cống Đầm Sậy
  - Chữ trên nút: [NV.san_coc.0.nut] Xem đám bọt khí xám bạc
- [NV.san_coc.1] Lần theo mùi nước sắt
  - Chữ trên nút: [NV.san_coc.1.nut] Xem vệt bùn kéo dài
- [NV.san_coc.2] Hạ con thú
- [NV.san_coc.3] Báo cho Kaelen ở Tháp Canh Đổ

**Đối thoại**

Kaelen (hiện khi: san_coc:3):
[TH.kaelen.x_san_coc] "Túi họng còn sôi. Đem cho dược sư, đừng tự mở." Anh nghiêng đầu ngửi. "Cũng đừng đứng gần bếp."
- Người chơi: [TH.kaelen.x_san_coc.1] Đây là phần của nó.

### Nhiệm vụ net_tren_bia: Nét Trên Bia (phụ, cấp 2, người giao: Soren)

[NV.net_tren_bia.ten] Nét Trên Bia
[NV.net_tren_bia.gioithieu] Ông lão chép bia trên Đồi Bia Rêu nói chữ trên đá không phải để đọc. Chúng là những nét vẽ, và vẽ lại cho đúng thì đất sẽ trả lời.

**Việc cần làm, hiện ở góc màn hình**

- [NV.net_tren_bia.0] Cầm trượng, giữ chuột phải rồi vẽ hình tam giác, xong thì thả ra
- [NV.net_tren_bia.1] Vẽ tam giác rồi vẽ tiếp một nét thẳng từ dưới lên
- [NV.net_tren_bia.2] Vẽ lại hai nét đó, ngắm vào khoảng trống rồi bấm chuột trái
- [NV.net_tren_bia.3] Vẽ tam giác rồi vẽ vòng tròn, bấm chuột trái để mặc áo phép
- [NV.net_tren_bia.4] Hai Tàn Giáp vừa trồi lên. Hạ chúng bằng phép
- [NV.net_tren_bia.5] Nói chuyện với Soren

**Đối thoại**

Soren (hiện khi: net_tren_bia:0-3):
[TH.soren.b] Giữ chuột phải, vẽ, rồi thả. Mỗi lần thả là xong một nét. Quên nét thì cứ giữ chuột mà đừng vẽ, bảng nét sẽ hiện ra. ¶ Vẽ méo cũng được. Méo quá thì nó xịt thôi, chưa chết ai.
- Người chơi: [TH.soren.b.1] Cháu làm rơi mất trượng.
- Người chơi: [TH.soren.b.2] Vâng.

Soren (hiện khi: net_tren_bia:4):
[TH.soren.c] Chúng nghe thấy nét vẽ đấy! Đừng để chúng lại gần, phép cần khoảng trống mới vẽ kịp.

Soren (hiện khi: net_tren_bia:5):
[TH.soren.d] Ra hình ra dáng. Cậu cầm luôn cây gậy ấy đi. ¶ Giờ thì nói tôi nghe: cậu muốn sống bằng nghề này, hay chỉ học thêm cho biết?
- Người chơi: [TH.soren.d.1] Cháu theo nghề Pháp Sư.  → tới TH.soren._chinh
- Người chơi: [TH.soren.d.2] Cháu chỉ muốn học thêm.  → tới TH.soren._phu

Soren:
[TH.soren._chinh] Vậy thì nhớ ba điều. ¶ Mana cạn mà cố vẽ thì nét sẽ lấy máu cậu. Phép lớn làm nứt trượng, trượng gãy giữa phép thì nổ. Và phép nào cũng phải dùng cho được việc mới quen tay, bắn lên trời thì không tính. ¶ Sổ phép nằm trong sổ tay của cậu rồi.
- Người chơi: [TH.soren._chinh.1] Cháu nhớ rồi.

Soren:
[TH.soren._phu] Cũng hay. Học thêm thì phép yếu hơn một chút và không hòa được hai hệ. Khi nào đổi ý cứ quay lại.
- Người chơi: [TH.soren._phu.1] Cảm ơn ông.

Soren (hiện khi: can:net_tren_bia):
[TH.soren.a] Khẽ thôi. Tôi đang in dở. ¶ Ông lão áp tờ giấy lên mặt đá, cọ cục mực khô qua lại. Một hình tam giác hiện ra, trắng trên nền đen. ¶ Người ta cứ tưởng đây là chữ. Ba mươi bốn năm tôi mới hiểu: chúng là nét vẽ.
- Người chơi: [TH.soren.a.1] Vẽ để làm gì ạ?  → tới TH.soren._gi
- Người chơi: [TH.soren.a.2] Xin lỗi, cháu đi ngay.

Soren:
[TH.soren._gi] Nét thứ nhất gọi một hệ. Nét thứ hai bảo nó phải làm gì. ¶ Tay tôi run rồi, vẽ không ra nữa. Tay cậu thì còn vững. Muốn thử không? Cầm lấy cây gậy này.
- Người chơi: [TH.soren._gi.1] Cháu thử.
- Người chơi: [TH.soren._gi.2] Để khi khác ạ.

Soren (hiện khi: net_tren_bia+):
[TH.soren.idle] Tấm thứ sáu. Còn ba tấm nữa là xong ngọn đồi này. ¶ Ông nhìn xuống cây trượng của bạn trước khi nhìn bạn.
- Người chơi: [TH.soren.idle.1] Hỏi về các nét  → tới TH.soren._net
- Người chơi: [TH.soren.idle.2] Ráp và sửa trượng
- Người chơi: [TH.soren.idle.3] Cháu muốn theo hẳn nghề Pháp Sư.
- Người chơi: [TH.soren.idle.4] Cháu cần một cây trượng tập khác.
- Người chơi: [TH.soren.idle.5] Hai hệ vẽ chồng lên nhau thì sao ạ?  → tới TH.soren._hoa
- Người chơi: [TH.soren.idle.6] Cháu đi đây.

Soren:
[TH.soren._net] Tám nét gọi hệ: tam giác là Hỏa, chữ W là Băng, lượn sóng là Phong, chữ U là Thủy, ô vuông là Thổ, chữ h là Mộc, chữ Z là Lôi, ngôi sao là Quang. ¶ Mười nét gọi hình thì cậu tự ghép. Ghép đúng là phép ra, không cần ai dạy.
- Người chơi: [TH.soren._net.1] Hình thì có những gì ạ?  → tới TH.soren._hinh

Soren:
[TH.soren._hinh] Thẳng lên là bắn, lượn sóng là tỏa ra, xoắn ốc là xoáy. Chữ V thì rơi xuống, lật ngược lại thì trồi lên. Vòng tròn để hộ thân, nét ngang để dựng tường, chữ M để đặt bẫy, móc câu để trói, số tám nằm để lướt đi.
- Người chơi: [TH.soren._hinh.1] Cháu sẽ thử.  → xem TH.soren._net

Soren:
[TH.soren._hoa] Thì cậu có một thứ mới, hoặc mất một bên lông mày. ¶ Mỗi hệ phải quen tay hai phép đã. Rồi vẽ nét hệ này, nét hệ kia, cuối cùng mới tới nét hình. Có Phong thì vẽ Phong trước. ¶ Tôi từng thấy một phiến bia khắc Hỏa với Phong và một cái xoắn ốc. Phiến khác là Mộc với Quang, mũi nhọn chỉ lên trời.
- Người chơi: [TH.soren._hoa.1] Cháu ghi lại rồi.

## 3.4 Thoại ngoài nhiệm vụ của từng người

### Bernd, Nông dân (bernd)

Bernd:
[TH.bernd.idle] Đi theo bờ ruộng giúp tôi. Giẫm một bông là mất một thìa bột.
- Người chơi: [TH.bernd.idle.1] Bù nhìn có tác dụng không?  → tới TH.bernd._more

Bernd:
[TH.bernd._more] Với quạ thì không. Với con trai tôi thì có, nó không dám ra ruộng ban đêm nữa.

### Runa, Chủ quán Bông Lúa (runa)

Runa:
[TH.runa.idle] Ngồi đâu cũng được, trừ cái ghế ba chân kia.
- Người chơi: [TH.runa.idle.1] Sao không sửa ghế?  → tới TH.runa._more
- Người chơi: [TH.runa.idle.2] Mua bán

Runa:
[TH.runa._more] Đó là ghế của khách thiếu tiền. Họ trả đủ rất nhanh.
- Người chơi: [TH.runa._more.1] Mua bán

### Anders, Người nuôi ong (anders)

Anders:
[TH.anders.idle] Mật còn ấm. Tổ rơm giữ ấm tốt hơn tổ gỗ đấy.
- Người chơi: [TH.anders.idle.1] Bạn bị đốt nhiều không?  → tới TH.anders._more

Anders:
[TH.anders._more] Mỗi mùa một lần. Bọn nó nhớ mặt tôi, và chắc cũng nhớ ngày.

### Greta, Thợ dệt rơm (greta)

Greta:
[TH.greta.idle] Mũ bạn đâu? Nắng ở đây không đùa đâu.
- Người chơi: [TH.greta.idle.1] Bạn làm mũ à?  → tới TH.greta._more

Greta:
[TH.greta._more] Mũ, giỏ, và cả tấm lợp mái. Cả làng này đội rơm của tôi.

### Lars, Thợ săn (lars)

Lars:
[TH.lars.idle] Lợn rừng phá ruộng khoai đêm qua. Dấu chân to bằng cái đĩa.
- Người chơi: [TH.lars.idle.1] Chúng ở đâu?  → tới TH.lars._more

Lars:
[TH.lars._more] Bìa rừng phía bắc. Đi một mình thì đừng đuổi quá con suối.

### Mika, Con gái Runa (mika)

Mika:
[TH.mika.idle] Con mèo nhà em biết đếm! Đếm tới một.
- Người chơi: [TH.mika.idle.1] Rồi nó làm gì?  → tới TH.mika._more

Mika:
[TH.mika._more] Rồi nó ngủ. Một là đủ rồi.

### Sơ Ilse, Người giữ đền (ilse)

Sơ Ilse:
[TH.ilse.idle] Mệt thì ngồi. Chưa mệt cũng ngồi được.
- Người chơi: [TH.ilse.idle.1] Đền này ai quét dọn?  → tới TH.ilse._more
- Người chơi: [TH.ilse.idle.2] Nghỉ tới sáng

Sơ Ilse:
[TH.ilse._more] Tôi, và ngọn gió. Gió quét kém hơn.
- Người chơi: [TH.ilse._more.1] Nghỉ tới sáng

### Brok, Phu bến tàu (brok)

Brok:
[TH.brok.idle] Đứng xa cái móc ra. Nó không biết xin lỗi.
- Người chơi: [TH.brok.idle.1] Thùng nào nặng nhất?  → tới TH.brok._more

Brok:
[TH.brok._more] Thùng lông vũ. Người ta luôn nhét đầy quá mức vì tưởng nó nhẹ.

### Sander, Chủ quán Mái Chèo (sander)

Sander:
[TH.sander.idle] Giày ướt để ngoài, chuyện buồn để trong. Uống gì?
- Người chơi: [TH.sander.idle.1] Quán có gì đặc biệt?  → tới TH.sander._more
- Người chơi: [TH.sander.idle.2] Mua bán
- Người chơi: [TH.sander.idle.3] Thuê phòng tới sáng (12 đồng)

Sander:
[TH.sander._more] Canh cá nấu từ sáng tới tối. Tôi chưa từng rửa cái nồi đó, và đó là bí quyết.
- Người chơi: [TH.sander._more.1] Mua bán
- Người chơi: [TH.sander._more.2] Thuê phòng tới sáng (12 đồng)

### Noor, Thợ nhuộm (noor)

Noor:
[TH.noor.idle] Đừng bắt tay tôi. Hôm nay tôi màu chàm tới khuỷu.
- Người chơi: [TH.noor.idle.1] Màu nào khó nhất?  → tới TH.noor._more

Noor:
[TH.noor._more] Màu trắng. Ai cũng tưởng nó là không làm gì.

### Berta, Thợ bánh (berta)

Berta:
[TH.berta.idle] Bánh cuộn quế, bánh cá, bánh cuộn cá. Cái cuối là tai nạn mà bán chạy.
- Người chơi: [TH.berta.idle.1] Lấy cho tôi thứ bình thường.  → tới TH.berta._more
- Người chơi: [TH.berta.idle.2] Mua bán

Berta:
[TH.berta._more] Bánh mì đây. Bình thường mà ngon thì khó lắm đấy.
- Người chơi: [TH.berta._more.1] Mua bán

### Anselm, Thầy thuốc bến sông (anselm)

Anselm:
[TH.anselm.idle] Lại rơi xuống sông à? Không? Hiếm đấy.
- Người chơi: [TH.anselm.idle.1] Người ta hay bị gì ở đây?  → tới TH.anselm._more
- Người chơi: [TH.anselm.idle.2] Mua bán

Anselm:
[TH.anselm._more] Ngón tay kẹt dây neo, mũi kẹt chuyện người khác.
- Người chơi: [TH.anselm._more.1] Mua bán

### Jonas, Thủ kho (jonas)

Jonas:
[TH.jonas.idle] Kho này có bốn trăm mười hai món. Đừng chạm vào, tôi vừa đếm xong.
- Người chơi: [TH.jonas.idle.1] Có gì thú vị không?  → tới TH.jonas._more

Jonas:
[TH.jonas._more] Một thùng không ghi tên người nhận. Ba năm rồi. Tôi chào nó mỗi sáng.

### Finn, Cậu bé câu cá (finn)

Finn:
[TH.finn.idle] Em từng câu được con cá to bằng cái thuyền!
- Người chơi: [TH.finn.idle.1] Thuyền nào?  → tới TH.finn._more

Finn:
[TH.finn._more] Thuyền giấy. Nhưng vẫn tính!

### Odile, Cô bé bến sông (odile)

Odile:
[TH.odile.idle] Em đang đếm thuyền. Suỵt, sắp tới số to rồi.
- Người chơi: [TH.odile.idle.1] Em đếm tới mấy rồi?  → tới TH.odile._more

Odile:
[TH.odile._more] Bảy. Với em bảy là to.

### Perrin, Vệ binh cổng bắc (perrin)

Perrin:
[TH.perrin.idle] Đi chậm qua cổng, đá trơn lắm.
- Người chơi: [TH.perrin.idle.1] Đứng gác có chán không?  → tới TH.perrin._more

Perrin:
[TH.perrin._more] Tôi đặt tên cho từng con bồ câu trên tháp. Con mập là Đại úy.

### Edda, Vệ binh cổng bắc (edda)

Edda:
[TH.edda.idle] Bạch Thành đó. Lên hết dốc là tới quảng trường.
- Người chơi: [TH.edda.idle.1] Có quán trọ không?  → tới TH.edda._more

Edda:
[TH.edda._more] Phía đông, mái đỏ. Nói Edda gửi tới, họ sẽ tính giá y như cũ.

### Osric, Vệ binh cổng nam (osric)

Osric:
[TH.osric.idle] Đường xuống đèo hay lở đá. Nhìn lên trước khi nhìn xuống.
- Người chơi: [TH.osric.idle.1] Anh gác ở đây lâu chưa?  → tới TH.osric._more

Osric:
[TH.osric._more] Từ hồi cái cột kia còn thẳng.

### Wynn, Vệ binh cổng nam (wynn)

Wynn:
[TH.wynn.idle] Osric kể chuyện cái cột chưa? Rồi à. Vậy là bạn đã được chào mừng.
- Người chơi: [TH.wynn.idle.1] Ngoài kia có gì?  → tới TH.wynn._more

Wynn:
[TH.wynn._more] Đồng cỏ, rồi núi, rồi gió. Mang áo dày.

### Roderic, Đội trưởng vệ binh (roderic)

Roderic:
[TH.roderic.idle] Kiếm để trên giá, ủng để ngoài cửa. Luật của doanh trại.
- Người chơi: [TH.roderic.idle.1] Tôi tập ở đây được không?  → tới TH.roderic._more

Roderic:
[TH.roderic._more] Hình nộm trước sân thì đánh thoải mái. Đánh trúng cột thì tự sửa.

### Cadoc, Lính canh doanh trại (cadoc)

Cadoc:
[TH.cadoc.idle] Hôm nay tôi được nghỉ. Ngày mai cũng vậy, nếu Đội trưởng không nhìn thấy tôi.
- Người chơi: [TH.cadoc.idle.1] Bạn trốn việc à?  → tới TH.cadoc._more

Cadoc:
[TH.cadoc._more] Tôi canh gác một cách kín đáo.

### Đức bà Beatrix, Người coi thánh đường (beatrix)

Đức bà Beatrix:
[TH.beatrix.idle] Buổi chiều nắng qua kính, sàn nhà có màu như dưới nước.
- Người chơi: [TH.beatrix.idle.1] Kính màu do ai làm vậy?  → tới TH.beatrix._more

Đức bà Beatrix:
[TH.beatrix._more] Một người thợ mù màu. Cô ấy xếp theo tiếng gõ của từng mảnh.

### Lucan, Ca viên (lucan)

Lucan:
[TH.lucan.idle] Suỵt, tôi đang giữ nốt cao trong đầu.
- Người chơi: [TH.lucan.idle.1] Bạn hát được không?  → tới TH.lucan._more

Lucan:
[TH.lucan._more] Ở đây tiếng vang bảy lần. Hát sai một nốt là sai bảy lần.

### Tobren, Học giả (tobren)

Tobren:
[TH.tobren.idle] Tôi tới tìm một chữ. Đó là chuyện của tháng trước.
- Người chơi: [TH.tobren.idle.1] Tìm thấy chưa?  → tới TH.tobren._more

Tobren:
[TH.tobren._more] Tìm thấy bốn trăm chữ khác. Chữ kia chắc đang tìm tôi.

### Gaston, Bếp trưởng (gaston)

Gaston:
[TH.gaston.idle] Ra khỏi bếp! À khoan, nếm thử cái này đã.
- Người chơi: [TH.gaston.idle.1] Thiếu muối.  → tới TH.gaston._more

Gaston:
[TH.gaston._more] Ai cũng nói vậy. Tôi giấu lọ muối để Tể tướng ăn nhạt.

### Emeric, Thư lại (emeric)

Emeric:
[TH.emeric.idle] Chép xong ba bản rồi mới thấy sai ở dòng đầu.
- Người chơi: [TH.emeric.idle.1] Rồi sao nữa?  → tới TH.emeric._more

Emeric:
[TH.emeric._more] Rồi dòng đầu trở thành luật mới. Chuyện thường.

### Orla, Chủ quán Ngọn Tháp (orla)

Orla:
[TH.orla.idle] Phòng nhìn ra tháp đắt hơn hai đồng. Phòng nhìn ra bếp thì thơm hơn.
- Người chơi: [TH.orla.idle.1] Tôi nên lấy phòng nào?  → tới TH.orla._more
- Người chơi: [TH.orla.idle.2] Mua bán
- Người chơi: [TH.orla.idle.3] Thuê phòng tới sáng (15 đồng)

Orla:
[TH.orla._more] Phòng nào có chăn. Đêm trên đồi lạnh.
- Người chơi: [TH.orla._more.1] Mua bán
- Người chơi: [TH.orla._more.2] Thuê phòng tới sáng (15 đồng)

### Lise, Bán hoa (lise)

Lise:
[TH.lise.idle] Hoa trắng để xin lỗi, hoa vàng để cảm ơn, hoa đỏ thì tự hiểu.
- Người chơi: [TH.lise.idle.1] Còn hoa tím?  → tới TH.lise._more

Lise:
[TH.lise._more] Để tặng người bán hoa. Chẳng ai chịu hỏi câu đó cả.

### Dorin, Bán vải (dorin)

Dorin:
[TH.dorin.idle] Sờ thử đi! Sờ không mất tiền, trừ khi tay bẩn.
- Người chơi: [TH.dorin.idle.1] Vải này từ đâu tới?  → tới TH.dorin._more

Dorin:
[TH.dorin._more] Từ xưởng của Noor ở Bến Liễu. Màu chàm của cô ấy không phai, tôi giặt mười lần rồi.

### Cosima, Phu nhân phố Đông (cosima)

Cosima:
[TH.cosima.idle] Đài phun nước mới được cọ rửa. Trông trẻ ra mười tuổi, như tôi.
- Người chơi: [TH.cosima.idle.1] Bà sống ở đây lâu chưa?  → tới TH.cosima._more

Cosima:
[TH.cosima._more] Đủ lâu để nhớ hồi quảng trường này còn là chỗ buộc dê.

### Taliesin, Người hát rong (taliesin)

Taliesin:
[TH.taliesin.idle] Một đồng một bài. Hai đồng thì tôi ngừng hát.
- Người chơi: [TH.taliesin.idle.1] Hát bài vui đi.  → tới TH.taliesin._more

Taliesin:
[TH.taliesin._more] Bài vui duy nhất tôi biết nói về một con vịt. Bạn sẽ nhớ nó cả tuần đấy.

### Pip, Cậu bé quảng trường (pip)

Pip:
[TH.pip.idle] Em thả thuyền trong đài phun nước. Chú lính bảo không được, nên em thả tàu.
- Người chơi: [TH.pip.idle.1] Khác nhau chỗ nào?  → tới TH.pip._more

Pip:
[TH.pip._more] Tàu thì có em làm thuyền trưởng.

### Sơ Selene, Người giữ đền (selene)

Sơ Selene:
[TH.selene.idle] Kinh đô ồn, nên ngọn đèn này nói rất khẽ.
- Người chơi: [TH.selene.idle.1] Nó nói gì?  → tới TH.selene._more
- Người chơi: [TH.selene.idle.2] Nghỉ tới sáng

Sơ Selene:
[TH.selene._more] Nói bạn uống nước đi. Hoặc đó là tôi nói.
- Người chơi: [TH.selene._more.1] Nghỉ tới sáng

### Người dẫn (khi bấm vào người đang ngủ) (_asleep)

Người dẫn:
[TH._asleep.start] Hơi thở rất chậm và đều. Trên người có tấm chăn ai đó đã đắp ngay ngắn, góc chăn gài dưới vai để khỏi tuột.

### Người dẫn (khi bấm vào người đang ngủ) (_bed)

Người dẫn:
[TH._bed.start] Đang ngủ say. Để sáng mai hãy hỏi.

### Người dẫn (khi bấm vào người đang ngủ) (_none)

Người dẫn:
[TH._none.start] Chào bạn.

### Garrick, Thợ rèn trưởng (garrick)

Garrick (hiện khi: f:le_dang):
[TH.garrick.h] Đèn của con vẽ hình cái búa à? ¶ …Vẽ xấu quá.

Garrick (hiện khi: f:mist):
[TH.garrick.i] Ra sau bệ than! Ngay!

Garrick (hiện khi: f:seal_4):
[TH.garrick.done] Lửa còn, người còn.
- Người chơi: [TH.garrick.done.1] Mở lò rèn
- Người chơi: [TH.garrick.done.2] Ráp và sửa trượng

Garrick:
[TH.garrick.idle] Lò còn đỏ là còn việc.
- Người chơi: [TH.garrick.idle.1] Mở lò rèn
- Người chơi: [TH.garrick.idle.2] Ráp và sửa trượng

Garrick:
[TH.garrick._mien] Garrick đứng dựa vào cột gỗ, mắt nhắm nghiền. Bàn tay vẫn nắm mép cửa, như thể gió còn đang lùa. ¶ Bạn đếm. Hai phút mới có một nhịp thở.

### Bà Maren, Trưởng làng (maren)

Bà Maren (hiện khi: f:le_dang):
[TH.maren.le] Đẹp quá. Năm nào bà cũng tưởng mình sẽ quen.

Bà Maren (hiện khi: f:morning !f:w1):
[TH.maren.c] Vào đi cháu. Bà ngồi giữ hương trong nhà thờ tổ nên chỉ ngấm một ít. Chân tay cứ như của ai. ¶ Bà đang ghi Sổ Cư Dân. Ai ngủ, ngủ ở nhà nào. Ba mươi tám người. Áo tro họ xếp ngay ngắn lắm, bà chỉ việc đi đọc tên.
- Người chơi: [TH.maren.c.1] Kho chung của làng còn gì không ạ?
- Người chơi: [TH.maren.c.2] Bà nghỉ đi ạ.  → tới TH.maren._nghi
- Người chơi: [TH.maren.c.3] Cho cháu xem sổ.

Bà Maren:
[TH.maren._nghi] Nghỉ thì bà cũng thành một dòng trong sổ này mất. Cháu cứ đi. Làng còn bà.

Bà Maren:
[TH.maren.idle] Ở Solbrook này đứa nào sinh ra bà cũng nhớ tên. Cháu thì Garrick đặt, nên bà nhớ hai lần.
- Người chơi: [TH.maren.idle.1] Kho chung của làng
- Người chơi: [TH.maren.idle.2] Xem Sổ Cư Dân

### Bram, Lão quản ngựa (bram)

Bram (hiện khi: !f:morning):
[TH.bram.le] Ngắm đèn hả? Lão ở đây với chúng nó. Con Đèn hôm nay dở chứng, cứ dậm chân suốt.

Bram (hiện khi: f:w1):
[TH.bram.w] Con Đèn sáng nay ăn hết hai máng cỏ. Nó biết trước cả lão là có người tỉnh.
- Người chơi: [TH.bram.w.1] Kể cháu nghe hồi trẻ đi.  → tới TH.bram._tre

Bram:
[TH.bram._tre] Chở sắt lên Bạch Thành, mười hai chuyến. Chuyến cuối lật xe, gãy cái chân này. Con ngựa đứng canh lão suốt đêm. ¶ Từ đó lão không cãi nhau với ngựa nữa.

Bram:
[TH.bram.idle] Đi vòng ra trước nó. Đừng đứng sau lưng ngựa, kể cả khi nó quý cháu.

### Vaelen, Đội trưởng Hội Tịch Mạch (vaelen)

Vaelen:
[TH.vaelen.idle] "Lùi lại, cậu bé. Chuyện ở đây chưa phải của cậu."

### Cô Hilda, Chủ Quán Trọ Đèn Lồng (hilda)

Cô Hilda (hiện khi: !f:morning):
[TH.hilda.le] Súp củ cải sắp chín rồi. Có thấy thằng nhỏ nhà cô đâu không? Bảo nó vào quàng khăn đã rồi hẵng đi thả đèn!

Cô Hilda:
[TH.hilda.idle] Vào đi, còn bàn cạnh lò sưởi. Bát nào ở đây cũng nóng.
- Người chơi: [TH.hilda.idle.1] Mua bán
- Người chơi: [TH.hilda.idle.2] Thuê phòng tới sáng (10 đồng)
- Người chơi: [TH.hilda.idle.3] Dạo này có tin gì không cô?  → tới TH.hilda._tin

Cô Hilda:
[TH.hilda._tin] Khách từ Đồng Vàng kể mấy tay lính đào ngũ lạ lắm: không cướp lương dân thường, chỉ chặn xe chở gạch xây giếng của triều đình. ¶ Còn khách Bạch Thành thì chẳng kể gì. Hỏi tới giếng là họ gọi thêm rượu.
- Người chơi: [TH.hilda._tin.1] Mua bán

### Orin, Tiều phu (orin)

Orin (hiện khi: !f:morning):
[TH.orin.le] Chẻ nốt đống này cho lò của Garrick rồi ra. Tôi nợ ông ấy một mạng, trả bằng củi cả đời chưa hết.

Orin:
[TH.orin.idle] Tôi tỉnh rồi. Garrick thì chưa. Vậy thì tôi chẻ sẵn củi, ông ấy mở mắt là có lửa.
- Người chơi: [TH.orin.idle.1] Mua củi, tên
- Người chơi: [TH.orin.idle.2] Trong rừng có gì lạ không?  → tới TH.orin._rung

Orin:
[TH.orin._rung] Rừng Phong Lâm phía tây. Có con hươu, gạc mọc gai đỏ như máu. Thấy lá rung mà không có gió thì đứng im. ¶ Hồi trẻ tôi lạc trong đó ba ngày. Garrick vác tôi về, vừa đi vừa mắng.

### Mina, Con gái Tomas (mina)

Mina (hiện khi: !f:morning):
[TH.mina.le] Con to là em chứ. Milo là con cá nhỏ đang khóc.

Mina:
[TH.mina.idle] Tối nào tụi em cũng treo một cái đèn trước lò rèn. Để chú Garrick dậy là thấy liền.

### Kaito, Ngư dân (kaito)

Kaito (hiện khi: !f:morning):
[TH.kaito.le] Ở quê tôi, đèn thả xuôi sông chứ không thả lên trời. Kiểu nào thì cũng là tiễn người.

Kaito:
[TH.kaito.idle] Nước suối này hiền. Sông quê tôi thì không.

### Fenn, Nhạc công lữ hành (fenn)

Fenn (hiện khi: !f:morning):
[TH.fenn.le] Thả một ngọn đèn qua suối sâu, gió thu mang lửa đi về đâu… Bạn hát được không? Không sao, hát dở mới vui.
- Người chơi: [TH.fenn.le.1] Cho tôi xem lời bài hát.

Fenn:
[TH.fenn.idle] Tôi vẫn còn nhớ mình đang hát dở câu nào.
- Người chơi: [TH.fenn.idle.1] Cho tôi xem lời bài hát.

### Lin, Thương nhân biên giới (lin)

Lin (hiện khi: !f:morning):
[TH.lin.le] Sắt Solbrook đổi gia vị Qasir, gia vị Qasir đổi trà Kazenori, trà Kazenori đổi lấy một đêm ngủ ngon ở đây. Buôn bán là vậy.

Lin:
[TH.lin.idle] Hàng của tôi đi xa hơn tôi.

### Thợ bánh,  (dan_banh)

Thợ bánh (hiện khi: !f:morning):
[TH.dan_banh.le] Bánh vỏ tro phải nướng cạnh than lò rèn mới đúng vị. Nên cả làng này nợ Garrick tiền than.

Thợ bánh:
[TH.dan_banh.idle] Mẻ bánh tôi ủ đêm đó nở tràn cả khay.

### Thợ dệt,  (dan_det)

Thợ dệt (hiện khi: !f:morning):
[TH.dan_det.le] Giấy đèn năm nay tôi hồ hai lớp. Bay cao hơn, lâu cháy hơn.

Thợ dệt:
[TH.dan_det.idle] Sợi vải dệt dở vẫn nằm nguyên trên khung.

### Người nuôi ong,  (dan_ong)

Người nuôi ong (hiện khi: !f:morning):
[TH.dan_ong.le] Ba hôm nay ong không bay về phía đồi. Chắc trở trời.

Người nuôi ong:
[TH.dan_ong.idle] Ong lại bay về phía đồi rồi.

### Thợ săn,  (dan_san)

Thợ săn (hiện khi: !f:morning):
[TH.dan_san.le] Thú trong rừng dạt cả xuống đồng. Có gì đó đuổi chúng.

Thợ săn:
[TH.dan_san.idle] Tôi mơ thấy mình đi săn, đi mãi không thấy con nào.

### Thợ đá,  (dan_da)

Thợ đá (hiện khi: !f:morning):
[TH.dan_da.le] Nắp Giếng Cổ ấy, ba tấc đá, một khối liền. Ai lại bảo nó rên được.

Thợ đá:
[TH.dan_da.idle] Ba tấc đá mà họ nhấc như không. Tôi nghĩ mãi không ra.

### Người làm vườn,  (dan_ruong)

Người làm vườn (hiện khi: !f:morning):
[TH.dan_ruong.le] Bắp cải năm nay ngọt. Chỉ có luống sát đồi là vàng hết lá.

Người làm vườn:
[TH.dan_ruong.idle] Tôi tỉnh dậy, việc đầu tiên là chạy ra xem bắp cải. Vợ tôi giận tới giờ.

### Bà cụ xóm trên,  (dan_ba)

Bà cụ xóm trên (hiện khi: !f:morning):
[TH.dan_ba.le] Đèn này bà viết tên ông nhà bà. Chữ bà xấu, mà ông ấy đọc quen rồi.

Bà cụ xóm trên:
[TH.dan_ba.idle] Bà mơ thấy ông nhà bà. Ông không nói gì, chỉ ngồi đan rổ. Dậy thấy nhớ.

### Ông cụ xóm dưới,  (dan_cu)

Ông cụ xóm dưới (hiện khi: !f:morning):
[TH.dan_cu.le] Ngồi đây từ chiều để giữ chỗ. Năm ngoái bị thằng Tomas đứng chắn mất.

Ông cụ xóm dưới:
[TH.dan_cu.idle] Cả làng ngủ một giấc mà lưng ta vẫn đau. Bất công.

### Cô thợ giặt,  (dan_co)

Cô thợ giặt (hiện khi: !f:morning):
[TH.dan_co.le] Giặt nốt chậu này rồi thay váy đi hội. Nước hôm nay lạnh hơn mọi hôm.

Cô thợ giặt:
[TH.dan_co.idle] Chậu đồ hôm đó khô cong trên đá. Ít ra không ai lấy.

### Người chở nước,  (dan_anh)

Người chở nước (hiện khi: !f:morning):
[TH.dan_anh.le] Mười hai gánh rồi. Nước giếng làng vơi đi một gang so với hè.

Người chở nước:
[TH.dan_anh.idle] Nước giếng lên lại rồi. Một đốt ngón tay thôi, nhưng lên.

### Cậu bé xóm trên,  (dan_nho_a)

Cậu bé xóm trên (hiện khi: !f:morning):
[TH.dan_nho_a.le] Em chém hình nhân được bảy nhát! Bác Garrick bảo em cầm ngược kiếm.

Cậu bé xóm trên:
[TH.dan_nho_a.idle] Em ngủ lâu nhất xóm! Em thắng!

### Cô bé xóm trên,  (dan_nho_b)

Cô bé xóm trên (hiện khi: !f:morning):
[TH.dan_nho_b.le] Đèn em vẽ con ngựa nuốt đèn lồng. Anh biết chuyện đó không?

Cô bé xóm trên:
[TH.dan_nho_b.idle] Mẹ em ôm em chặt quá, em không thở được.

### Người áo tro, Hội Tịch Mạch (ao_tro_0)

Người áo tro:
[TH.ao_tro_0.idle] Người áo tro khẽ lắc đầu, đặt một ngón tay lên môi, rồi kéo chăn đắp cho người đang ngủ.

### Người áo tro, Hội Tịch Mạch (ao_tro_1)

Người áo tro:
[TH.ao_tro_1.idle] Người áo tro nhìn chiếc búa trong tay bạn. "Về chỗ có lửa đi," họ nói nhỏ. "Đêm nay lạnh."

### Người áo tro, Hội Tịch Mạch (ao_tro_2)

Người áo tro:
[TH.ao_tro_2.idle] Người áo tro khẽ lắc đầu, đặt một ngón tay lên môi, rồi kéo chăn đắp cho người đang ngủ.

### Người áo tro, Hội Tịch Mạch (ao_tro_3)

Người áo tro:
[TH.ao_tro_3.idle] Người áo tro nhìn chiếc búa trong tay bạn. "Về chỗ có lửa đi," họ nói nhỏ. "Đêm nay lạnh."

### Người áo tro, Hội Tịch Mạch (ao_tro_4)

Người áo tro:
[TH.ao_tro_4.idle] Người áo tro khẽ lắc đầu, đặt một ngón tay lên môi, rồi kéo chăn đắp cho người đang ngủ.

### Người áo tro, Hội Tịch Mạch (ao_tro_5)

Người áo tro:
[TH.ao_tro_5.idle] Người áo tro nhìn chiếc búa trong tay bạn. "Về chỗ có lửa đi," họ nói nhỏ. "Đêm nay lạnh."

### Lính bỏ ngũ,  (linh_a)

Lính bỏ ngũ:
[TH.linh_a.idle] Từ trên này thấy được khói lò Solbrook. Hôm nào không thấy là tôi mất ngủ.

### Lính nấu bếp,  (linh_b)

Lính nấu bếp:
[TH.linh_b.idle] Củ cải của dân cho đấy, không phải cướp. Tôi có ghi sổ, có cả chữ ký.

### Lính bỏ ngũ trẻ,  (linh_c)

Lính bỏ ngũ trẻ:
[TH.linh_c.idle] Cái giếng này tôi xây bịt lại tháng trước. Tháng này tôi đục ra. Lần đầu tiên trong đời tôi thấy mình làm việc có ích.

### Thợ đẽo đá,  (tho_da_a)

Thợ đẽo đá:
[TH.tho_da_a.idle] Đá trắng này xây được mọi thứ trừ cái nhà của thợ đá. Nhà tôi lợp rơm.

### Chị đốc công,  (tho_da_b)

Chị đốc công:
[TH.tho_da_b.idle] Cột này đặt cho một cái giếng nào đó dưới đồng. Giếng mà cần cột cao hai trượng, bạn thấy lạ không? Tôi thì tôi đẽo thôi.
- Người chơi: [TH.tho_da_b.idle.1] Còn mỏ sắt kia?  → tới TH.tho_da_b._mo

Chị đốc công:
[TH.tho_da_b._mo] Đóng rồi. Thợ xuống nghe tiếng cánh đập trên nóc hầm, rồi đất nứt. Bên kia khe còn nguyên đồ nghề của họ, mà không ai nhảy qua nổi.

### Lyra, Người vẽ bản đồ (lyra)

Lyra (hiện khi: f:le_dang):
[TH.lyra.b] Từ đây nhìn đèn đẹp hơn ở quảng trường đấy. Suỵt. Gió lại đổi rồi.

Lyra (hiện khi: f:w1 !f:lyra_nghi):
[TH.lyra.j] Bác ấy vẫn ấm. Tôi thay phiên ngồi đây với Hilda. ¶ Sẵn sàng thì ta lên đường về phía bắc.

Lyra:
[TH.lyra.idle] Trên bản đồ của tôi có một chấm nhỏ là bạn. Đừng đi lạc khỏi giấy nhé.

### Bà Thea, Trưởng làng Đồng Vàng (thea)

Bà Thea (hiện khi: f:seal_1):
[TH.thea.e] Sáng nay ra ruộng tây, tôi thấy mạ xanh. Xanh thật, tôi bắt cả làng ra sờ. ¶ Cậu là người hỏi giúp tôi câu đó phải không?

Bà Thea:
[TH.thea.idle] Lúa năm nay cao tới vai tôi. Mà tôi thì thấp, nên đừng mừng vội.
- Người chơi: [TH.thea.idle.1] Làng mình trồng những gì?  → tới TH.thea._more

Bà Thea:
[TH.thea._more] Lúa mì phía tây, khoai với cà rốt phía đông. Ông Bernd trồng bí, nhưng ông ấy gọi đó là nghệ thuật.

### Falk, Người giữ cối xay gió (falk)

Falk (hiện khi: f:thoc_xong):
[TH.falk.b] Năm cối cùng quay. Cả đời tôi mới nghe được hai lần. Ra mà lấy bánh đi, bột nhiều quá giá phải hạ rồi!

Falk (hiện khi: f:coi_quay):
[TH.falk.c] Bốn cái quay, một cái hóng. Nghe Joss nói chuyện kho thóc chưa?

Falk:
[TH.falk.idle] Cẩn thận cái trục. Nó quay chậm nhưng không bao giờ nhường ai.
- Người chơi: [TH.falk.idle.1] Hôm nào không có gió thì sao?  → tới TH.falk._more

Falk:
[TH.falk._more] Thì tôi ngủ. Nghề này công bằng lắm.

### Người lính không tên, Cựu binh Bạch Thành (cuu_binh)

Người lính không tên:
[TH.cuu_binh.idle] Người lính ngẩng lên khỏi tấm bản đồ. Trên ngực áo còn vết chỉ của một phù hiệu đã tháo. ¶ "Không phải lính đi bắt chúng tôi. Lính thật thì đã hô từ ngoài cổng. Ngồi đi."
- Người chơi: [TH.cuu_binh.idle.1] Vì sao các ông bỏ ngũ?  → tới TH.cuu_binh._vi
- Người chơi: [TH.cuu_binh.idle.2] Mấy cái trục sắt kia là của cối xay Đồng Vàng?  → tới TH.cuu_binh._truc
- Người chơi: [TH.cuu_binh.idle.3] Ông biết Vaelen không?  → tới TH.cuu_binh._vaelen
- Người chơi: [TH.cuu_binh.idle.4] Tôi chỉ đi ngang.

Người lính không tên:
[TH.cuu_binh._vi] "Triều đình bảo chúng tôi đất khô là do trời hạn, nhưng tại sao cứ chỗ nào có cột đá trắng mới dựng là giếng cạn trước?" ¶ Anh hất cằm về phía mấy viên gạch vứt cạnh giếng. "Lệnh cuối cùng của tôi là xây tường bịt giếng làng Đồng Vàng. Tôi đọc lệnh, gấp lại, rồi đi."
- Người chơi: [TH.cuu_binh._vi.1] Vậy sao không theo áo tro?  → tới TH.cuu_binh._ao

Người lính không tên:
[TH.cuu_binh._ao] "Họ có tới hỏi. Tôi nói tôi không muốn đánh đổi tội ác này lấy một tội ác khác."
- Người chơi: [TH.cuu_binh._ao.1] Tôi hiểu.

Người lính không tên:
[TH.cuu_binh._truc] "Phải. Xe gạch xây giếng đi bằng bột của làng ấy. Cối dừng thì xe dừng." ¶ Anh im một lúc. "Tôi biết dân làng cũng đói theo. Khi nào có người tới nói chuyện cho ra nhẽ, tôi sẽ trả."
- Người chơi: [TH.cuu_binh._truc.1] Tôi sẽ nhớ câu này.

Người lính không tên:
[TH.cuu_binh._vaelen] "Tôi từng đi sau lưng ông ấy hai bước, suốt nhiều năm. Ông ấy không bao giờ ăn trước lính." ¶ Anh nhìn xuống tay mình. "Nếu cậu đã gặp ông ấy mà còn đứng đây, thì ông ấy muốn vậy."
- Người chơi: [TH.cuu_binh._vaelen.1] Có lẽ thế.

### Liv, Thị trưởng Bến Liễu (liv)

Liv (hiện khi: f:dap_xong):
[TH.liv.d] Thuyền buôn cập lại rồi. Tôi vừa ký sổ bến ba lần trong một buổi sáng, sướng tay quá.

Liv:
[TH.liv.idle] Chào mừng tới Bến Liễu. Đừng dựa lan can cầu tàu số hai.
- Người chơi: [TH.liv.idle.1] Thị trấn này đông thật.  → tới TH.liv._more

Liv:
[TH.liv._more] Sông mang người tới, quán của Sander giữ họ lại. Tôi chỉ lo phần giấy tờ.

### Thầy Oswin, Người giữ đền (oswin)

Thầy Oswin:
[TH.oswin.idle] Ngồi đây nghe được cả tiếng sông lẫn tiếng cãi nhau ở chợ cá.
- Người chơi: [TH.oswin.idle.1] Thầy thích tiếng nào hơn?  → tới TH.oswin._more
- Người chơi: [TH.oswin.idle.2] Nghỉ tới sáng

Thầy Oswin:
[TH.oswin._more] Chợ cá. Sông không bao giờ mặc cả.
- Người chơi: [TH.oswin._more.1] Nghỉ tới sáng

### Harek, Ông già câu suông (harek)

Harek (hiện khi: f:dap_xong):
[TH.harek.c] "Nghe chưa? Nó thở ra rồi." Ông nhắm mắt, cần câu đặt trên đùi. Lần đầu tiên, bạn thấy ở đầu cần có buộc dây.

Harek:
[TH.harek.idle] Ông lão hói đầu ngồi thẳng lưng, cần câu không có dây. ¶ "Áp suất bên trái hai bầu rưỡi. Bên phải ba. Ở giữa kẹt. Cá không cắn, vì cá biết đọc đồng hồ."
- Người chơi: [TH.harek.idle.1] Ông câu gì vậy?  → tới TH.harek._ca
- Người chơi: [TH.harek.idle.2] Cửa giữa kẹt lâu chưa ông?  → tới TH.harek._ket
- Người chơi: [TH.harek.idle.3] Ông có biết cha mẹ Lyra không?  → xem TH.harek._lyra

Harek:
[TH.harek._ca] "Câu nước. Nước nhiều lắm, mà chẳng con nào chịu lên." ¶ Ông cười khanh khách, rồi liếc rất nhanh về phía con dấu triều đình trên hầm đập.
- Người chơi: [TH.harek._ca.1] Chúc ông may mắn.

Harek:
[TH.harek._ket] "Kẹt? Ai bảo kẹt? Nó đang nín thở thôi. Ai nín thở lâu cũng tím mặt cả." ¶ Cây thước đồng trong tay ông chỉ đúng vào ổ khóa thứ hai, rồi quay đi chỗ khác.
- Người chơi: [TH.harek._ket.1] …Vâng.

Harek:
[TH.harek._ve] Ông gật đầu mãi, quay mặt ra sông. ¶ "Ừ. Thế thì nước còn chảy đúng chiều."

### Kaelen, Kẻ săn dấu vết (kaelen)

Kaelen:
[TH.kaelen.bang] "Đừng coi tinh anh là con quái to hơn bình thường. Đọc vết cào trên vỏ cây, mùi bùn, màu lá, rồi hãy rút kiếm."
- Người chơi: [TH.kaelen.bang.1] Lợn Rừng Đá Cuội, Đồng Lúa Vàng (cấp 5)
- Người chơi: [TH.kaelen.bang.2] Hươu Gai, Rừng Phong Lâm (cấp 6)
- Người chơi: [TH.kaelen.bang.3] Cóc Bùn, Đầm Sậy (cấp 9)
- Người chơi: [TH.kaelen.bang.4] Còn con thứ tư?  → tới TH.kaelen._ung
- Người chơi: [TH.kaelen.bang.5] Để lần khác.

Kaelen:
[TH.kaelen._ung] "Ưng Cánh Sắt. Nó từng làm tổ trên chính cái tháp này, rồi dời về phía Đồi Đá Trắng. Hỏi Borin ở kinh đô, ông ấy mất lò rèn vì nó."
- Người chơi: [TH.kaelen._ung.1] Tôi sẽ hỏi.

### Sybil, Quản gia cung (sybil)

Sybil:
[TH.sybil.idle] Bạn có hẹn không? Không sao, không ai có cả.
- Người chơi: [TH.sybil.idle.1] Trong cung có bao nhiêu phòng?  → tới TH.sybil._more

Sybil:
[TH.sybil._more] Mười hai phòng có người, và một phòng chỉ có ghế. Đừng hỏi tôi về phòng ghế.

### Aldric, Tể tướng Aurelia (aldric)

Aldric (hiện khi: f:seal_1):
[TH.aldric.d] "Ta đang viết lại bài đọc. Bản đầu dài mười trang, toàn lời giải thích. Bản này còn một trang."

Aldric:
[TH.aldric.idle] Đứng thẳng lên, bạn không phải quỳ. Sàn này lạnh lắm.
- Người chơi: [TH.aldric.idle.1] Ngài ngồi ở đây cả ngày à?  → tới TH.aldric._more

Aldric:
[TH.aldric._more] Buổi sáng nghe dân, buổi chiều đọc sổ, buổi tối tìm kính. Kính luôn ở trên đầu.

### Elara, Dược sư (elara)

Elara (hiện khi: f:vuon_xanh):
[TH.elara.c] Hoa nở rồi đấy, ban đêm nhìn rõ hơn. Thuốc hoa xanh tôi để ngăn trên.
- Người chơi: [TH.elara.c.1] Mua thuốc
- Người chơi: [TH.elara.c.2] Cô Elena là người thế nào?  → tới TH.elara._ng

Elara:
[TH.elara._ng] Cô ấy đếm số viên thuốc bằng cách hát. Hát sai nhịp là đếm lại từ đầu. Tôi vẫn làm vậy tới giờ.

Elara (hiện khi: !f:morning):
[TH.elara.le] Trà lá sậy đây, uống cho ấm bụng rồi đi xem đèn. Hôm nay miễn phí, hôm nay ngày hội.

Elara:
[TH.elara.idle] Đưa tay tôi xem mạch. Ừ, chảy đều.
- Người chơi: [TH.elara.idle.1] Mua bán

### Tomas, Thợ cối xay (tomas)

Tomas (hiện khi: !f:morning):
[TH.tomas.le] Ba cái cối quay từ sáng, bột đủ cho cả làng làm bánh hội. Anh có thấy hai đứa song sinh nhà tôi không? Nghe tiếng cười thì đi về hướng đó.

Tomas:
[TH.tomas.idle] Nước đập vào guồng nghe đã tai thật. Cả đời tôi chưa bao giờ thèm nghe nó tới vậy.

### Milo, Con trai Tomas (milo)

Milo (hiện khi: !f:morning):
[TH.milo.le] Đèn tụi em vẽ hai con cá! Con to là em!

Milo:
[TH.milo.idle] Anh ơi, đèn giấy đêm qua bay cao đến đâu rồi ạ?

### Joss, Người giữ kho (joss)

Joss:
[TH.joss.idle] Cỏ khô bên trái, củ bên phải, tôi ở giữa.
- Người chơi: [TH.joss.idle.1] Kho này có chuột không?  → tới TH.joss._more

Joss:
[TH.joss._more] Có một con. Tôi gọi nó là kiểm kê.

### Oda, Chủ sạp chợ (oda)

Oda (hiện khi: f:thoc_xong):
[TH.oda.a] Bột về đầy sạp. Bánh hôm nay nửa giá, ai mua ba cái tôi cho thêm nụ cười.
- Người chơi: [TH.oda.a.1] Mua bán

Oda:
[TH.oda.idle] Cải mới nhổ sáng nay, đất còn ướt đây này.
- Người chơi: [TH.oda.idle.1] Có gì mang đi đường được?  → tới TH.oda._more
- Người chơi: [TH.oda.idle.2] Mua bán

Oda:
[TH.oda._more] Bánh mì và táo. Đừng mang cải, nó sẽ trả thù cái túi của bạn.
- Người chơi: [TH.oda._more.1] Mua bán

### Isolde, Thủ thư (isolde)

Isolde:
[TH.isolde.idle] Sách mượn được, trừ sách đang có người ngủ gục lên.
- Người chơi: [TH.isolde.idle.1] Có sách gì hay?  → tới TH.isolde._more

Isolde:
[TH.isolde._more] Kệ cuối tầng trên, một cuốn chỉ toàn ghi chú bên lề. Hay hơn cả bản gốc.

### Cậu sinh viên, Học Viện Lưu Trữ (sinh_vien)

Cậu sinh viên:
[TH.sinh_vien.idle] Tôi đang chép lại hai trang đó trước khi quên. Chép thành bốn bản.

### Borin, Thợ rèn kinh đô (borin)

Borin (hiện khi: f:xuong_mo):
[TH.borin.d] Nghe tiếng búa chưa? Garrick từng đứng đúng chỗ tôi đang đứng. Trên bàn còn tờ lệnh năm 372, cậu nên đọc.
- Người chơi: [TH.borin.d.1] Mở lò rèn
- Người chơi: [TH.borin.d.2] Ráp và sửa trượng

Borin:
[TH.borin.idle] Garrick ở Solbrook dạy tôi cầm búa. Ông ấy vẫn chê tay trái của tôi.
- Người chơi: [TH.borin.idle.1] Bác nhận rèn không?  → tới TH.borin._more
- Người chơi: [TH.borin.idle.2] Mở lò rèn
- Người chơi: [TH.borin.idle.3] Ráp và sửa trượng

Borin:
[TH.borin._more] Mang nguyên liệu tới đây, tôi lo phần đổ mồ hôi.
- Người chơi: [TH.borin._more.1] Mở lò rèn
- Người chơi: [TH.borin._more.2] Ráp và sửa trượng

### Nela, Người ghi thuyền (nela)

Nela (hiện khi: f:dap_xong !t:night):
[TH.nela.het] Sổ thuyền sáng nay kín một trang rưỡi. Tôi phải kẻ thêm dòng.

Nela:
[TH.nela.idle] Tên thuyền, tên người, chở gì. À, bạn đi bộ. Vậy chỉ cần tên.
- Người chơi: [TH.nela.idle.1] Một ngày có mấy thuyền?  → tới TH.nela._more

Nela:
[TH.nela._more] Chín, mười. Mùa nước lớn thì tôi hết mực trước khi hết thuyền.

### Pella, Bán cá (pella)

Pella (hiện khi: f:dap_xong !t:night):
[TH.pella.het] Sạp khô rồi! Cá thì vẫn ướt, như cá nên thế.
- Người chơi: [TH.pella.het.1] Mua bán

Pella:
[TH.pella.idle] Cá sáng! Cá tươi! Cá này còn đang giận tôi đây!
- Người chơi: [TH.pella.idle.1] Con nào ngon nhất?  → tới TH.pella._more
- Người chơi: [TH.pella.idle.2] Mua bán

Pella:
[TH.pella._more] Con chép đỏ. Nướng với lá liễu, thêm chút muối, rồi im lặng mà ăn.
- Người chơi: [TH.pella._more.1] Mua bán

### Yorick, Lái đò già (yorick)

Yorick (hiện khi: f:dap_xong !t:night):
[TH.yorick.het] Bến khô, thuyền nổi. Đúng thứ tự rồi đấy.

Yorick:
[TH.yorick.idle] Sông này hiền ở giữa, dữ ở hai bờ. Ngược với người.
- Người chơi: [TH.yorick.idle.1] Bác chèo bao lâu rồi?  → tới TH.yorick._more

Yorick:
[TH.yorick._more] Lâu tới mức cái mái chèo này là cái thứ mười một. Tay thì vẫn hai cái cũ.

### Soren, Người chép bia dư âm (soren)

Soren:
[TH.soren.start] Khẽ thôi, mực chưa khô. ¶ Ông lão cọ cục mực khô lên tờ giấy áp vào mặt đá. Từng nét trắng hiện dần ra.
- Người chơi: [TH.soren.start.1] Cháu không làm phiền nữa.

## 3.5 Câu nói vặt khi đi ngang

### Chào người chơi

(Solbrook, khi: !mist !morning)
[VH.greet.0.a] Chào học việc! Tối nay nhớ ra quảng trường nhé.

(Solbrook, khi: !mist !morning)
[VH.greet.1.a] Áo cháu dính muội than kìa. Mà thôi, đêm hội ai nhìn.

(Solbrook, khi: !mist !morning)
[VH.greet.2.a] Garrick cho cháu nghỉ sớm à? Chuyện lạ đấy.

(Solbrook, Trẻ con, khi: !mist !morning)
[VH.greet.3.a] Anh ơi, đèn của anh vẽ hình gì?

(Solbrook, Trẻ con, khi: !mist !morning)
[VH.greet.4.a] Tối nay em được thức khuya!

(khi: morning t:morning)
[VH.greet.5.a] Chào buổi sáng.

(khi: morning t:morning)
[VH.greet.6.a] Sáng nay trời trong quá.

(khi: morning t:morning)
[VH.greet.7.a] Đi đường xa à? Uống ngụm nước đã.

(khi: morning t:day)
[VH.greet.8.a] Chào bạn. Hôm nay đông người nhỉ.

(khi: morning t:day)
[VH.greet.9.a] Ghé chợ chưa? Trưa là hết đồ ngon.

(khi: morning t:day)
[VH.greet.10.a] Đường xa vất vả rồi.

(khi: morning t:eve)
[VH.greet.11.a] Trời sắp tối rồi, đừng đi xa.

(khi: morning t:eve)
[VH.greet.12.a] Tối ấm nhé.

(khi: t:night)
[VH.greet.13.a] Đêm nay đường tối, bạn cầm đèn theo.

(Trẻ con, khi: morning)
[VH.greet.14.a] Đuổi theo em nè!

(Trẻ con, khi: morning)
[VH.greet.15.a] Anh cao ghê!

(Trẻ con, khi: morning)
[VH.greet.16.a] Anh có ngựa không? Cho em sờ bờm với!

(Lính gác)
[VH.greet.17.a] Đi đứng cẩn thận.

(Lính gác)
[VH.greet.18.a] Giữ trật tự.

(Lính gác)
[VH.greet.19.a] Vũ khí để trong vỏ khi vào chợ.

(khi: t:rain)
[VH.greet.20.a] Mưa thế này mà bạn còn đi.

(khi: t:rain)
[VH.greet.21.a] Vào hiên trú đi, ướt hết rồi.

(Bà Maren, khi: morning !w1)
[VH.greet.22.a] Nhẹ chân thôi cháu. Cả làng đang ngủ.

(Bà Maren, khi: morning !w1)
[VH.greet.23.a] Bà vừa đọc tới nhà cuối xóm dưới.

(Bà Maren, khi: w1)
[VH.greet.24.a] Ăn gì chưa cháu?

(Bà Maren, khi: w1)
[VH.greet.25.a] Lại đây bà nhìn mặt cái nào.

(Bram, khi: morning !w1)
[VH.greet.26.a] Con Đèn cứ ngóng về phía đồi. Nó ngửi thấy gì đó.

(Bram, khi: morning !w1)
[VH.greet.27.a] Bốn máng cỏ mà có mình lão đổ. Yên quá.

(Bram, khi: w1)
[VH.greet.28.a] Đi vòng ra trước nó, nhóc.

(Bram, khi: w1)
[VH.greet.29.a] Bờm nó hôm nay sáng hơn hôm qua đấy.

(Lyra, khi: w1)
[VH.greet.30.a] Cẩn thận sợi chỉ dưới chân!

(Lyra, khi: w1)
[VH.greet.31.a] Đợi chút, tôi vẽ nốt khúc suối này.

(Người lính không tên)
[VH.greet.32.a] Giáp để ngoài cổng, kiếm để trong vỏ. Vậy là vào được.

(Lính bỏ ngũ)
[VH.greet.33.a] Đứng đó. …À, dân làng. Qua đi.

(Lính nấu bếp)
[VH.greet.34.a] Ngửi thấy chưa? Hành với củ cải đấy.

(Lính bỏ ngũ trẻ)
[VH.greet.35.a] Đừng dẫm lên mấy viên gạch đó. Tôi vác chúng ra đây cho hả giận.

(Harek)
[VH.greet.36.a] Suỵt! Cá đang ngủ trưa.

(Harek)
[VH.greet.37.a] Hai bầu rưỡi bên trái, ba bầu bên phải… Chào cá.

(Chị đốc công)
[VH.greet.38.a] Đi vòng bên phải, đá đang treo trên đầu đấy.

(Thợ đẽo đá)
[VH.greet.39.a] Bụi đấy, nheo mắt lại.

(Kaelen)
[VH.greet.40.a] Giày cậu kể chuyện nhiều hơn miệng cậu đấy.

### Hai người nói với nhau

(Solbrook, khi: !mist !morning)
[VH.pairs.0.a] Thả một ngọn đèn qua suối sâu…
[VH.pairs.0.b] …gió thu mang lửa đi về đâu?

(Solbrook, khi: !mist !morning)
[VH.pairs.1.a] Năm nay đèn nhà tôi vẽ cánh đồng lúa.
[VH.pairs.1.b] Thì năm nào chị chẳng vẽ cánh đồng lúa.

(Solbrook, khi: !mist !morning)
[VH.pairs.2.a] Gió tối nay đổi chiều, bác thấy không?
[VH.pairs.2.b] Gió suối ấy mà. Mặc thêm áo vào.

(Solbrook, khi: !mist !morning)
[VH.pairs.3.a] Bánh vỏ tro ra lò chưa?
[VH.pairs.3.b] Ra rồi, mà lũ trẻ ăn hết nửa mẻ.

(Solbrook, Trẻ con, khi: !mist !morning)
[VH.pairs.4.a] Cậu thả đèn cho ai?
[VH.pairs.4.b] Cho bà. Bà thích đèn to.

(Trẻ con)
[VH.pairs.5.a] Đố chị bắt được em!
[VH.pairs.5.b] Đứng lại! Đèn của chị!

(Trẻ con)
[VH.pairs.6.a] Ngày xưa có chú ngựa trắng nuốt đốm than vàng vào bờm…
[VH.pairs.6.b] …rồi chạy đi soi đường cho dân làng về nhà! Kể mãi!

(khi: morning)
[VH.pairs.7.a] Nghe nói thợ rèn Garrick hồi trẻ từng đập nát khuôn đúc ngay trước mặt quan Bạch Thành rồi bỏ đi biệt tích đấy.
[VH.pairs.7.b] Suỵt, nói nhỏ thôi.

(khi: morning)
[VH.pairs.8.a] Đừng có dại mà chui vào Đầm Sậy lúc chạng vạng — có con cóc to bằng cái cối xay lúa phun bùn lạnh buốt.
[VH.pairs.8.b] Thế nên tôi có đi đâu.

(khi: morning)
[VH.pairs.9.a] Mấy tay lính đào ngũ ở Đồng Lúa Vàng lạ lắm, bọn nó không cướp lương dân thường, chỉ chặn xe chở gạch xây giếng của triều đình.
[VH.pairs.9.b] Ừ. Mà ai dám hỏi họ vì sao.

(khi: morning)
[VH.pairs.10.a] Con bé Lyra ở Bến Liễu lại đi vẽ bản đồ chỗ cấm nữa rồi. Giống hệt tính bướng của bố mẹ nó hồi xưa.
[VH.pairs.10.b] Ở bến này ai chẳng thương nó.

(khi: morning)
[VH.pairs.11.a] Ngựa Đèn dạo này cứ tới gần Đồi Đá Trắng là bồn chồn không chịu đi thẳng — bảo sao lúa năm nay lép hết nửa ruộng.
[VH.pairs.11.b] Lúa vỏ trắng. Chuyện dưới giếng cứ để nắp đá lo.

(khi: morning)
[VH.pairs.12.a] Ông quản ngựa Bram bảo đêm Thả Đèn đàn ngựa dậm chuồng ầm ĩ trước khi sương tràn xuống tới nửa khắc.
[VH.pairs.12.b] Ngựa khôn hơn mình thật.

(Bạch Thành)
[VH.pairs.13.a] Trắng ở tường thành…
[VH.pairs.13.b] …xám ở đáy giếng. Đừng nói ở đây.

(Bến Liễu)
[VH.pairs.14.a] Hôm nay cá lên giá nữa à?
[VH.pairs.14.b] Nước rút, cá cũng rút. Bác trả bao nhiêu?

(Đồng Vàng, khi: !coi_quay)
[VH.pairs.15.a] Ba cái cối vẫn đứng im.
[VH.pairs.15.b] Trục sắt còn trong tay bọn đào ngũ thì quay sao được.

(Đồng Vàng)
[VH.pairs.16.a] Bông này nhẹ quá. Bóp thử xem.
[VH.pairs.16.b] Lép. Toàn vỏ trắng, không có ruột.

(Đồng Vàng, khi: coi_quay)
[VH.pairs.17.a] Cối kêu suốt đêm, ngủ không được.
[VH.pairs.17.b] Ba tháng im ru bác cũng than ngủ không được.

(Đồng Vàng, khi: thoc_xong)
[VH.pairs.18.a] Bánh có hai đồng thôi á?
[VH.pairs.18.b] Bột đầy kho, không bán thì để mọt nó ăn à.

(Bến Liễu, khi: !dap_xong)
[VH.pairs.19.a] Nước tới bậc thứ ba rồi.
[VH.pairs.19.b] Hôm qua mới bậc thứ hai. Dọn hàng lên lầu thôi.

(Bến Liễu, khi: dap_xong)
[VH.pairs.20.a] Kè khô rồi, ra mà xem!
[VH.pairs.20.b] Khô thật! Thấy lại cả viên gạch tôi làm vỡ năm ngoái.

(Bạch Thành, khi: seal_1)
[VH.pairs.21.a] Đêm qua Sảnh Trắng rung ầm ầm.
[VH.pairs.21.b] Nghe bảo sửa sàn. Sửa gì mà chuông tự kêu.

(Bạch Thành, khi: seal_1)
[VH.pairs.22.a] Chân tường mọc cỏ rồi, thấy chưa?
[VH.pairs.22.b] Bốn mươi tuổi đầu tôi mới thấy lần đầu.

(Solbrook, khi: seal_1)
[VH.pairs.23.a] Suối ấm lên rồi, thò tay thử đi.
[VH.pairs.23.b] Ấm thật. Như có ai nhóm bếp dưới đó.

(Bạch Thành, khi: xuong_mo)
[VH.pairs.24.a] Xưởng Đúc có khói lại rồi!
[VH.pairs.24.b] Phơi đồ đừng phơi phía đó nữa nhé.

### Nói một mình

(Harek)
[VH.solo.0.a] Ba khoanh ngược, một khoanh xuôi. Không, cái đó là của năm kia.

(Harek)
[VH.solo.1.a] Nước không nói dối. Người ghi mực nước thì có.

(Chị đốc công)
[VH.solo.2.a] Mười chín khối nữa là đủ chuyến.

(khi: mist)
[VH.solo.3.a] Sương gì mà… êm thế này…

(aotro)
[VH.solo.4.a] Nhẹ tay thôi. Đầu bà cụ gối lên áo tôi đây.

(aotro)
[VH.solo.5.a] Đứa nhỏ này còn cầm đèn. Đừng gỡ khỏi tay nó.

(aotro)
[VH.solo.6.a] Nhà này ba người. Đủ chăn rồi.

(aotro)
[VH.solo.7.a] Đóng cửa sổ lại, gió lùa đấy.

(Garrick, khi: !mist !morning)
[VH.solo.8.a] Một nhát lệch, một mạng lệch…

(Lyra)
[VH.solo.9.a] Gió đổi hướng nữa. Từ miệng giếng?

(Lyra)
[VH.solo.10.a] Sáu… bảy… bảy bước rưỡi.

(Bram)
[VH.solo.11.a] Ngoan nào, Đèn. Ăn đi con.

(Bram)
[VH.solo.12.a] Cái chân này lại báo mưa rồi.

(Cô Hilda, khi: w1)
[VH.solo.13.a] Củ cải, muối, thêm nắm hành…

(Tomas, khi: seal_1)
[VH.solo.14.a] Hôm nay cối nước chạy đều thật.

(khi: t:rain)
[VH.solo.15.a] Mưa thế này lúa lại đổ.

(khi: morning t:day)
[VH.solo.16.a] Mùi bánh vỏ tro kìa…

(khi: morning t:day)
[VH.solo.17.a] Lại quên mất chìa khóa.

(khi: morning t:day)
[VH.solo.18.a] Phải sửa cái mái trước mùa đông.

(khi: morning t:day)
[VH.solo.19.a] Mùa thu năm nay dài ghê.

(Kaelen)
[VH.solo.20.a] Bước nhẹ… vết này mới, còn ướt.

(Kaelen)
[VH.solo.21.a] Gió đổi. Nó ở phía dưới gió.

## 3.6 Thư, sổ và bia

### Báo Cáo Theo Dõi Nhiệt Độ Solbrook (Hầm Mộ Giếng Sâu, tầng một)

[TL.nhiet_do.ten] Báo Cáo Theo Dõi Nhiệt Độ Solbrook
[TL.nhiet_do.0] Đêm 15/9/402 ĐT. Tổng số cư dân vào Tĩnh Miên: 38 người. Không có thương vong vật lý. ¶ Lưu ý đặc biệt: đối tượng #14 (Thợ rèn Garrick, 54 tuổi) chủ động hứng trực tiếp luồng sương đậm đặc tại cửa lò rèn để bảo vệ người học việc. ¶ Mức mạch tiêu thụ gấp 3 lần bình thường — đề xuất chuyển thẳng mạch giữ ấm của ông ấy vào đường truyền phụ của Đại Pháp Sư.

### Mảnh ghi chép ghim trên tường (Hầm Mộ Giếng Sâu, tầng một)

[TL.lieu_luong.ten] Mảnh ghi chép ghim trên tường
[TL.lieu_luong.0] Liều lượng tại Solbrook nhẹ hơn dự tính 12%. ¶ Có một thợ rèn tự nguyện đón luồng sương để che cho đệ tử — ghi tên ông vào danh sách theo dõi nhiệt độ hằng tuần.

### Khúc Thả Đèn Solbrook (Dân ca Aurelia, Fenn chép lại)

[TL.khuc_tha_den.ten] Khúc Thả Đèn Solbrook
[TL.khuc_tha_den.0] Thả một ngọn đèn qua suối sâu, ¶¶ Gió thu mang lửa đi về đâu? ¶¶ Đừng rơi xuống giếng, giếng sâu lắm, ¶¶ Đá lạnh trăm năm chẳng thấy màu. ¶¶ Giữ lấy than hồng bên bệ sắt, ¶¶ Sáng mai cối nước lại quay đều.

### Chuyện Con Ngựa Nuốt Đèn Lồng (Sách của Milo và Mina)

[TL.ngua_nuot_den.ten] Chuyện Con Ngựa Nuốt Đèn Lồng
[TL.ngua_nuot_den.0] Thuở xưa có chú ngựa trắng thấy một ngôi làng bị tắt hết lửa. ¶ Chú nuốt một đốm than vàng vào bờm rồi chạy đi, soi đường cho dân làng về nhà. ¶ (Bên lề, nét bút chì của trẻ con: hai con cá, một con to, một con nhỏ.)

### Sổ Cư Dân Solbrook (Bà Maren giữ)

[TL.so_cu_dan.ten] Sổ Cư Dân Solbrook
[TL.so_cu_dan.0] Đêm 15 tháng Chín năm 402. Người ngủ, ngủ ở nhà nào. ¶ Hilda, quán trọ. ¶¶ Orin tiều phu, nhà đầu xóm trên. ¶¶ Elara dược sư, nhà thuốc. ¶¶ Tomas, cối lớn. ¶¶ Milo và Mina con Tomas, lò bánh. ¶¶ Kaito, nhà ven suối.
[TL.so_cu_dan.1] Fenn, khách đàn hát, quán trọ. ¶¶ Lin, khách buôn, quán trọ. ¶ Còn lại ghi ở trang sau, đủ ba mươi tám người. Không ai bị thương. Ai cũng có chăn. ¶ Garrick. ¶¶ Đứng ở lò rèn. Không ai dám dời ông ấy đi.

### Dòng chữ khắc trên cột lò rèn (Lò rèn Garrick)

[TL.garrick_day.ten] Dòng chữ khắc trên cột lò rèn
[TL.garrick_day.0] Kiếm rèn từ sắt chết chỉ cắt được thịt. ¶ Muốn cắt được lời nói dối bốn trăm năm, thép phải nhớ được vùng đất đã sinh ra nó.

### Đơn Xin Bỏ Ngũ (Trại Lính Đào Ngũ, viết trên vỏ bao gạo)

[TL.don_bo_ngu.ten] Đơn Xin Bỏ Ngũ
[TL.don_bo_ngu.0] Thưa chỉ huy, tôi cầm giáo để đánh cướp bảo vệ ruộng lúa, không phải để cầm búa xây tường bịt giếng nước của chính cha mẹ mình. ¶ Tôi để lại áo giáp ở cổng làng.

### Lá thư bỏ lại trong giáp hoàng gia (Mộ Cổ Kỵ Sĩ, Rừng Phong Lâm)

[TL.thu_vaelen.ten] Lá thư bỏ lại trong giáp hoàng gia
[TL.thu_vaelen.0] Ta trả lại áo choàng trắng cho Sảnh Trắng. ¶ Chiếc áo này quá sạch để chôn con gái ta.

### Phiến bia dưới gốc phong trắng (Rừng Phong Lâm)

[TL.bia_phong.ten] Phiến bia dưới gốc phong trắng
[TL.bia_phong.0] (Không có tên. Chỉ khắc một chiếc búa rèn nhỏ.) ¶ Nơi ta học cách không sợ bóng tối.

### Hiệp Ước Đèo Sương (trích đoạn bị đốt góc) (Phòng khám của Elena, Cống Ngầm Cổ)

[TL.hiep_uoc.ten] Hiệp Ước Đèo Sương (trích đoạn bị đốt góc)
[TL.hiep_uoc.0] Nhân danh Vương quốc Aurelia và Thủ Đền Sương Kazenori, năm 124 ĐT: ¶ Sau khi khảo sát đáy bốn giếng, hai bên đồng thuận rằng sự suy giảm Vân Mạch là không thể đảo ngược trong một đời người.
[TL.hiep_uoc.1] Bất kỳ ai tiết lộ cơ chế hút mạch của Trụ Ấn cho thứ dân đều bị ghép tội phản loạn. ¶ Đèo Sương sẽ đóng khóa ngay khi xuất hiện dịch bệnh khô mạch quy mô lớn.

### Mệnh Lệnh Xưởng Đúc Hoàng Gia số 72 (Xưởng Đúc Hoàng Gia, Bạch Thành)

[TL.lenh_72.ten] Mệnh Lệnh Xưởng Đúc Hoàng Gia số 72
[TL.lenh_72.0] Năm 372 ĐT. Gửi Thợ Rèn Trưởng Garrick: ¶ Đúc gấp sáu cánh cửa sắt đặc dày bốn tấc, không chừa lỗ thông khí, chuyển ngay xuống Giếng Sâu số 4 phía Nam. ¶ Ghi chú: Không chờ đội thợ mỏ tầng ba rút lên nếu họ từ chối ký giấy giữ bí mật.
[TL.lenh_72.1] (Viết bằng than nguệch ngoạc, đè lên dấu sáp đỏ:) ¶ Tự đi mà đúc. — G.

### Bức Thư Cuối Của Elena (Phòng khám Cống Ngầm Cổ)

[TL.thu_elena.ten] Bức Thư Cuối Của Elena
[TL.thu_elena.0] Anh hai ơi, đừng giận mấy ông quan trên Bạch Thành nữa nhé. ¶ Hôm nay em dạy cô bé Elara cách nấu nước lá sậy ấm để giảm ho cho mấy cụ già trong xóm — con bé thông minh lắm, nhớ tên thuốc nhanh hơn cả em hồi xưa.
[TL.thu_elena.1] Em chỉ hơi buồn ngủ một chút thôi. ¶ Nếu mùa thu tới anh có ghé qua Solbrook, nhớ thả giúp em một chiếc đèn giấy thật to nhé.

### Mật Thư Của Hội Dệt Lại (Tầng hầm Học Viện Bạch Thành)

[TL.mat_thu.ten] Mật Thư Của Hội Dệt Lại
[TL.mat_thu.0] Lão Cassian là kẻ hèn nhát muốn đưa nhân loại vào quan tài băng. ¶ Khi cậu thợ rèn kia gỡ bốn Mảnh Ấn về Vết Nứt, chỉ cần cướp lấy con thoi trước khi nó bị giải khung — chúng ta sẽ kéo Đảo Trời xuống làm kinh đô mới!

### Bia Dư Âm năm 115 ĐT (Hầm Bạch Thành)

[TL.bia_115.ten] Bia Dư Âm năm 115 ĐT
[TL.bia_115.0] Năm 115 ĐT. ¶ Các học giả tầng dưới phát hiện đất đai đã rỗng gần một phần ba. ¶ Một nhóm thợ rèn và kỹ sư đòi mở van xả ở các Giếng Sâu để trả mạch về cho đất.
[TL.bia_115.1] (Mảnh sự thật thứ nhất về đêm Tháp Dệt Trời sụp đổ. Còn hai mảnh nữa ở nơi khác.)

## 3.7 Khi bấm vào đồ vật

Chữ trên nút: [VV.doc_nhietdo.nut] Đọc bản báo cáo

Chữ trên nút: [VV.doc_lieu.nut] Đọc mảnh giấy ghim trên tường

Chữ trên nút: [VV.van_1.nut] Xoay van (1 khoanh đồng)

Chữ trên nút: [VV.van_2.nut] Xoay van (2 khoanh đồng)

Chữ trên nút: [VV.van_3.nut] Xoay van (3 khoanh đồng)

Chữ trên nút: [VV.don_bo_ngu.nut] Đọc tờ đơn viết trên vỏ bao gạo

Chữ trên nút: [VV.truc_coi.nut] Xem đống trục sắt
[VV.truc_coi] Trục cối xay gió, ba cái, lau dầu cẩn thận. Không ai định bán chúng.

Chữ trên nút: [VV.gieng_duc.nut] Nhìn xuống giếng
[VV.gieng_duc] Nước trong vắt. Quanh thành giếng còn vết vữa mới bị đục ra.

Chữ trên nút: [VV.xe_gach.nut] Xem xe gạch
[VV.xe_gach] Gạch đá trắng đóng dấu Bạch Thành. Vận đơn ghi: xây bịt giếng, làng Đồng Vàng.

Chữ trên nút: [VV.hop_dap.nut] Xem hầm đập bị khóa
[VV.hop_dap] Nắp sắt quấn xích, có con dấu triều đình năm 389. Ổ khóa có ba lỗ chìa.

Chữ trên nút: [VV.den_chim.nut] Nhìn xuống đáy sông
[VV.den_chim] Dưới đáy vực có một mái ngói và một đốm sáng. Sâu quá, chưa lặn tới được.

Chữ trên nút: [VV.giap_vaelen.nut] Đọc lá thư nhét trong giáp

Chữ trên nút: [VV.bia_phong.nut] Đọc phiến bia không tên

Chữ trên nút: [VV.ban_co.nut] Xem bàn cờ
[VV.ban_co] Chín quân còn trên bàn. Bên đen đi thêm một nước là thắng, nhưng không ai đi nước đó.

Chữ trên nút: [VV.coi_hong.nut] Xem cánh cối bị cào
[VV.coi_hong] Vết cào sâu như đục vào sắt. Dưới đất có mấy chiếc lông ánh kim.

Chữ trên nút: [VV.cua_cong.nut] Đẩy cửa cống gỉ
[VV.cua_cong] Cửa không nhúc nhích. Hai chậu dầu hai bên đã tắt từ lâu, khí trong này hăng và nặng.

Chữ trên nút: [VV.gio_tre.nut] Nhặt chiếc giỏ tre
[VV.gio_tre] Một chiếc giỏ tre đủ cho một đứa trẻ nằm. Bên trong còn mảnh chăn có vết muội than.

Chữ trên nút: [VV.mo_dong.nut] Đọc biển cấm
[VV.mo_dong] Mỏ sắt đã đóng. Có người dùng than vẽ thêm một đôi cánh lên góc biển.

Chữ trên nút: [VV.khe_nut.nut] Nhìn qua khe nứt
[VV.khe_nut] Khe rộng chín bước, không thấy đáy. Bên kia có ánh đèn và một cái rương.

Chữ trên nút: [VV.cot_ren.nut] Đọc dòng chữ khắc

Chữ trên nút: [VV.sach_nho.nut] Xem cuốn sách tranh

Chữ trên nút: [VV.chuong_cam.nut] Lắc thử quả chuông nhỏ
[VV.chuong_cam] Chuông không kêu. Lưỡi chuông đã bị tháo, quấn vải cẩn thận rồi đặt bên cạnh.

Chữ trên nút: [VV.bia_reu.nut] Chạm vào bia rêu

Chữ trên nút: [VV.den_nghi.nut] Ngồi nghỉ bên đèn tới sáng

Chữ trên nút: [VV.thu_elena.nut] Đọc lá thư chưa gửi

Chữ trên nút: [VV.tu_da_doc.nut] Mở cuộn da có hai dấu sáp

Chữ trên nút: [VV.benh_an.nut] Xem bảng than
[VV.benh_an] Mỗi ngày một dòng. Tay lạnh, khát, ho ra sương. Dòng cuối chỉ còn nửa chữ.

Chữ trên nút: [VV.lenh_72.nut] Đọc tờ lệnh cũ có vết than

Chữ trên nút: [VV.mat_thu.nut] Đọc tờ giấy viết dở

Chữ trên nút: [VV.bia_115.nut] Chạm vào Bia Dư Âm

Chữ trên nút: [VV.thang_thoat.nut] Trèo thang lên mặt đất

Chữ trên nút: [VV.len_dam.nut] Trèo xuống phòng khám của Elena

Chữ trên nút: [VV.dap_1.nut] Rót một nấc: trái sang giữa

Chữ trên nút: [VV.dap_2.nut] Rót một nấc: giữa sang phải

Chữ trên nút: [VV.dap_3.nut] Rót một nấc: phải sang trái

Chữ trên nút: [VV.tuong_1.nut] Xoay cặp tượng kỵ sĩ (cặp kề bên xoay theo)

Chữ trên nút: [VV.tuong_2.nut] Xoay cặp tượng kỵ sĩ (cặp kề bên xoay theo)

Chữ trên nút: [VV.tuong_3.nut] Xoay cặp tượng kỵ sĩ (cặp kề bên xoay theo)

Chữ trên nút: [VV.tuong_4.nut] Xoay cặp tượng kỵ sĩ (cặp kề bên xoay theo)

Chữ trên nút: [VV.ve_lai.nut] Chạm vào Trụ Ấn lần nữa

Chữ trên nút: [VV.cua_an.nut] Đẩy cửa ấn
[VV.cua_an] Cửa không có tay nắm. Trên đá khắc: kẻ nào quay lưng thì không được vào.

Chữ trên nút: [VV.cot_trang.nut] Áp tay vào cột đá trắng
[VV.cot_trang] Cột rung rất khẽ, như có gì đang chảy đi.

Chữ trên nút: [VV.bao_cat.nut] Xem bờ bao cát
[VV.bao_cat] Bao cát xếp ba lớp. Nước vẫn rỉ qua chân.

Chữ trên nút: [VV.cua_sat.nut] Xem hai cánh cửa sắt
[VV.cua_sat] Cửa đặc, dày bốn tấc, không có lỗ thông khí. Đúc dở rồi bỏ.

Chữ trên nút: [VV.hai_kiem.nut] Xem hai thanh kiếm gỉ
[VV.hai_kiem] Hai thanh kiếm cắm chéo vào nhau. Trên chuôi khắc năm 388 và vết răng sói.

## 3.8 Địa danh

[DD.dinh_huong.ten] Đỉnh Hương Ấn
[DD.dinh_huong] Quả chuông đồng không ai gióng

[DD.gieng_co.ten] Giếng Cổ
[DD.gieng_co] Nắp đá ba tấc đã bị kéo lệch

[DD.doi_bia_reu.ten] Đồi Bia Rêu
[DD.doi_bia_reu] Chín tấm bia, chữ đã mòn

[DD.giengsau.ten] Hầm Mộ Giếng Sâu
[DD.giengsau] Ngôi mộ không có tên dòng họ

[DD.trai_dao_ngu.ten] Trại Lính Đào Ngũ
[DD.trai_dao_ngu] Giáp để lại ngoài cổng

[DD.cua_dap.ten] Cửa Đập Cổ
[DD.cua_dap] Nước Sông Liễu nín thở ở cửa giữa

[DD.mo_co.ten] Mộ Cổ Kỵ Sĩ Đời Đầu
[DD.mo_co] Rừng Phong Lâm

[DD.phong_trang.ten] Gốc Phong Trắng
[DD.phong_trang] Cây duy nhất không đỏ

[DD.thap_canh.ten] Tháp Canh Đổ
[DD.thap_canh] Ván cờ còn chín quân

[DD.trai_cuop.ten] Trại Cướp Vách Đá
[DD.trai_cuop] Sàn gỗ chìa ra vực

[DD.to_dai_bang.ten] Tổ Đại Bàng Đá
[DD.to_dai_bang] Cột đá cô lập, chưa leo lên được

[DD.coi_hong.ten] Cối Gió Bị Cào
[DD.coi_hong] Vết móng sâu như đục sắt

[DD.xom_hoang.ten] Xóm Bỏ Hoang
[DD.xom_hoang] Rìa Đầm Sậy

[DD.cong_ngam.ten] Cửa Cống Ngầm Cổ
[DD.cong_ngam] Mùi bùn sắt, tiếng nước nhỏ giọt

[DD.mo_da.ten] Mỏ Đá Trắng
[DD.mo_da] Nơi Bạch Thành được đẽo ra

[DD.mo_dong.ten] Mỏ Sắt Bỏ Hoang
[DD.mo_dong] Lệnh đóng cửa của Xưởng Đúc Hoàng Gia

[DD.cong_co.ten] Cống Ngầm Cổ
[DD.cong_co] Nước ngập mắt cá, tiếng nhỏ giọt đều đặn

[DD.phong_elena.ten] Phòng Khám Của Elena
[DD.phong_elena] Kệ thuốc vỡ, chiếc khăn sờn

[DD.ham_bach.ten] Hầm Bạch Thành
[DD.ham_bach] Tượng kỵ sĩ quay lưng

[DD.tru_an_nam.ten] Trụ Ấn Phương Nam
[DD.tru_an_nam] Ba mươi thước dưới Sảnh Trắng

[DD.xuong_duc.ten] Xưởng Đúc Hoàng Gia
[DD.xuong_duc] Nơi Garrick từng làm thợ rèn trưởng

[DD.cong_deo.ten] Cổng Đèo Sương
[DD.cong_deo] Đóng chặt đã mấy chục năm

[DD.cot_trang.ten] Giếng Cạn Đồng Vàng
[DD.cot_trang] Cột đá trắng dựng ngay miệng giếng

## 3.9 Mô tả vật phẩm

[VP.apprentice_sword.ten] Kiếm Học Việc
[VP.apprentice_sword] Kiếm tập của lò rèn Solbrook. Hơi cong nhưng còn tốt.
[VP.solbrook_blade.ten] Kiếm Thép Solbrook
[VP.solbrook_blade] Sắt đỏ của thung lũng, tôi bằng nước suối.
[VP.deserter_cleaver.ten] Đao Của Rorik
[VP.deserter_cleaver] Nặng, mẻ và từng thuộc về một người lính tốt.
[VP.oathbreaker.ten] Đại Kiếm Của Vaelen
[VP.oathbreaker] Sắt xám phủ sương bạc. Huy hiệu trên chuôi đã bị cạo sạch.
[VP.whitestone_sword.ten] Kiếm Bạch Thạch
[VP.whitestone_sword] Lưỡi pha bột đá trắng, nhẹ và rất bén.
[VP.apprentice_garb.ten] Áo Da Học Việc
[VP.apprentice_garb] Áo da bò của thợ rèn, có mùi khói và dầu.
[VP.solbrook_mail.ten] Giáp Lữ Khách Solbrook
[VP.solbrook_mail] Áo da nẹp tấm sắt ngực, kiểu lữ khách miền Nam.
[VP.whitestone_plate.ten] Giáp Bạch Thành
[VP.whitestone_plate] Giáp kiểu vệ binh Bạch Thành, dát đồng ở vai.
[VP.solbrook_iron.ten] Sắt Solbrook
[VP.solbrook_iron] Sắt lẫn đồng đỏ, chỉ có ở thung lũng này.
[VP.whitestone_ingot.ten] Thỏi Bạch Thạch
[VP.whitestone_ingot] Đá trắng nung chảy với sắt. Lò của Garrick phải đỏ cả đêm.
[VP.moss_bone.ten] Mảnh Giáp Mộ
[VP.moss_bone] Mảnh sắt gỉ rơi từ Tàn Giáp Hầm Mộ.
[VP.deserter_badge.ten] Huy Hiệu Bị Gạch
[VP.deserter_badge] Huy hiệu vệ binh Aurelia, có một vết rạch chéo.
[VP.boar_tusk.ten] Nanh Thú
[VP.boar_tusk] Của lợn rừng hoặc sói. Thợ da hay dùng làm khuy.
[VP.maple_resin.ten] Nhựa Phong
[VP.maple_resin] Nhựa đỏ cam của Rừng Phong Lâm, đông lại như hổ phách.
[VP.reed_fiber.ten] Sợi Sậy
[VP.reed_fiber] Sậy phơi khô, dai như dây cung.
[VP.grey_cloth.ten] Vải Áo Tro
[VP.grey_cloth] Vải thô màu tro, không phù hiệu.
[VP.stone_shard.ten] Mảnh Đá Khắc
[VP.stone_shard] Vỡ ra từ Thạch Bộc, ký hiệu vẫn còn sáng mờ.
[VP.crawler_shell.ten] Da Đỉa Bùn
[VP.crawler_shell] Dai và trơn. Phơi khô thì gió không lọt.
[VP.thorn_antler.ten] Gạc Gai Mạch Đỏ
[VP.thorn_antler] Gạc gỗ của con hươu chúa, bên trong vẫn chảy một sợi mạch đỏ.
[VP.rorik_ring.ten] Nhẫn Của Rorik
[VP.rorik_ring] Mặt trong khắc tên một người vợ.
[VP.broodmother_eye.ten] Mắt Mẹ Bọ
[VP.broodmother_eye] Vẫn nhìn theo bạn khi xoay nó.
[VP.servitor_core.ten] Lõi Thạch Bộc
[VP.servitor_core] Đập đều như tim, chậm hơn mỗi ngày một chút.
[VP.guardian_core.ten] Lõi Thạch Vệ
[VP.guardian_core] Mảnh vàng trong ngực cỗ tượng. Bốn trăm năm vẫn chưa nguội.
[VP.vaelen_insignia.ten] Huy Hiệu Cạo Mờ Của Vaelen
[VP.vaelen_insignia] Khi danh dự triều đình trở thành lời nói dối, cạo sạch nó đi mới là giữ danh dự.
[VP.memory_shard.ten] Mảnh Ký Ức
[VP.memory_shard] Chạm vào thì nghe tiếng một người đã khuất.
[VP.festival_lantern.ten] Đèn Lồng Đồng Của Lyra
[VP.festival_lantern] Quai vừa được Garrick hàn lại. Đường hàn đẹp hơn lúc mới.
[VP.well_key.ten] Chìa Khóa Van Xả
[VP.well_key] Đồng rỉ xanh, Vaelen tháo từ cổ mình ra.
[VP.cassian_letter.ten] Thư Niêm Phong Dấu Triều Đình
[VP.cassian_letter] Dấu sáp đỏ của triều đình Aurelia. Phải mang tới Bạch Thành.
[VP.royal_writ.ten] Chiếu Thông Hành
[VP.royal_writ] Con dấu của triều đình Bạch Thành.
[VP.well_record.ten] Sổ Giếng
[VP.well_record] Ghi mực nước các giếng cổ suốt 200 năm. Trang cuối bị xé.
[VP.lyra_map.ten] Bản Đồ Của Lyra
[VP.lyra_map] Còn nhiều chỗ trắng. Lyra bảo đó là chỗ thú vị nhất.
[VP.mill_gear.ten] Bánh Răng Cối Xay
[VP.mill_gear] Gỗ sồi, thiếu đúng một răng.
[VP.locket.ten] Mặt Dây Chuyền
[VP.locket] Bên trong có hai bức vẽ nhỏ.
[VP.sluice_handle.ten] Tay Quay Cửa Đập
[VP.sluice_handle] Ai đó đã cố ý tháo nó ra.
[VP.toy_horse.ten] Ngựa Gỗ
[VP.toy_horse] Đẽo vụng, nhưng tai rất giống thật.
[VP.seal_aurelia.ten] Mảnh Địa Mạch
[VP.seal_aurelia] Mảnh Ấn thứ nhất, sắc vàng đất. Ấm nhẹ như nắm đất sau mưa chiều.
[VP.stone_back.ten] Giáp Lưng Đá Cuội
[VP.stone_back] Mảng da lưng hóa đá của con lợn rừng ăn phải rễ lúa khô mạch.
[VP.mist_sac.ten] Túi Sương Đầm Sậy
[VP.mist_sac] Túi họng của Cóc Bùn. Áp tai vào còn nghe tiếng sôi rất khẽ.
[VP.iron_feather.ten] Lông Cánh Sắt
[VP.iron_feather] Cứng như thép mỏng. Gió từ Đồi Đá Trắng thổi suốt mới thành.
[VP.dam_key.ten] Chìa Khóa Cửa Đập
[VP.dam_key] Ba chìa, ba người giữ. Răng chìa mang dấu cùng một thợ đúc.
[VP.elena_file.ten] Hồ Sơ Héo Mạch
[VP.elena_file] Bệnh án Elena ghi tới ngày không còn cầm được bút.
[VP.pass_treaty.ten] Nửa Hiệp Ước Đèo Sương
[VP.pass_treaty] Năm 124 ĐT, hai dấu sáp đỏ của Aurelia và Kazenori. Một góc đã cháy.
[VP.vault_sigil.ten] Ấn Ký Xuống Hầm
[VP.vault_sigil] Đá vôi trắng khắc bông lúa. Aldric đưa nó bằng cả hai tay.
[VP.elena_book.ten] Dược Thảo Đầm Sậy
[VP.elena_book] Sổ thuốc của Elena, có hai nét chữ: một của cô, một của học trò.
[VP.elena_tonic.ten] Thuốc Hoa Xanh
[VP.elena_tonic] Bài thuốc trong sổ của Elena. Uống vào thấy ấm từ lòng bàn chân.
[VP.hunter_knife.ten] Dao Săn Của Kaelen
[VP.hunter_knife] Thưởng cho người hạ đủ bốn tinh anh Aurelia. Nhẹ và nhanh.
[VP.horse_whistle.ten] Còi Gọi Ngựa Đèn
[VP.horse_whistle] Bấm V để gọi Ngựa Đèn, ở nơi thoáng và không giao chiến.
[VP.tilda_bread.ten] Bánh Mì Vỏ Tro
[VP.tilda_bread] Nướng ngay cạnh than lò rèn, vỏ giòn thơm mùi khói gỗ sồi.
[VP.apple_tart.ten] Táo Nướng
[VP.apple_tart] Táo nguyên quả vùi than, thơm khắp con đường lát cuội.
[VP.hunter_stew.ten] Súp Củ Cải
[VP.hunter_stew] Củ cải và cá trê Sông Liễu, bát nào cũng nóng.
[VP.willow_tonic.ten] Thuốc Lá Sậy
[VP.willow_tonic] Nước lá sậy sắc đặc. Đắng tới mức quên cả đau.
[VP.garrick_hammer.ten] Búa Rèn Cũ Của Garrick
[VP.garrick_hammer] Cán mòn vẹt đúng chỗ tay ông nắm.
[VP.iron_axle.ten] Trục Sắt
[VP.iron_axle] Nặng hơn vẻ ngoài, lau dầu cẩn thận.
[VP.garrick_bar.ten] Thanh Sắt Nẹp
[VP.garrick_bar] Garrick để riêng cho lão Bram, trên mặt có dấu búa của ông.
[VP.apprentice_staff.ten] Trượng Tập Chép
[VP.apprentice_staff] Cây gậy sồi Soren dùng để chống khi leo đồi, đầu gắn một mẩu đá mài nhẵn.
[VP.solbrook_staff.ten] Trượng Đồng Solbrook
[VP.solbrook_staff] Gỗ phong sẫm bọc đồng đỏ. Cầm lâu thấy ấm tay.
[VP.whitestone_staff.ten] Trượng Bạch Thạch
[VP.whitestone_staff] Gỗ tẩy trắng khảm bột đá Bạch Thành, nét vẽ ra nghe như chuông.

## 3.10 Vài câu dẫn khác

[MA.van_1] Đường ống rung lên. Nước chảy tới một khoanh đồng, rồi dừng ở hai khoanh.
[MA.van_2] Nước đen rút thêm một gang. Còn một van nữa.
[MA.van_sai] Hơi lạnh phụt ngược. Các van bật về chỗ cũ, phải mở theo chiều nước chảy.
[MA.bau_can] Tay quay trượt không. Bầu này đã cạn.
[MA.bau_day] Tay quay cứng ngắc. Bầu bên kia đầy tới miệng rồi.
[MA.bien_gioi] Sương dày tới mức đi mãi vẫn về chỗ cũ. Cổng đèo chưa mở.

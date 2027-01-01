# Hồi 2 — Bạch Thành và Lời Nói Dối Dưới Đồi Đá Trắng. Lời Aldric, Elena, các văn bản 02, 03, 06, 17 lấy nguyên từ sách lore của Hoa. Chạy bên trong story.py.
Q['du_am']['next'] = 'bong_lua'
def truoc(who, **nodes):
    """Chèn các nút mới lên trước những câu đã có, để câu của hồi này được xét trước."""
    old = D.pop(who, {}); talk(who, **nodes); D[who].update({k: v for k, v in old.items() if k not in nodes})
def tram(id, *st_): NPC[id]['stations'][:0] = st_
DUOC = 'Châm đuốc vào chậu dầu'
quest('bong_lua', 'Bông Lúa Trắng', 'thea', 'Trên đường lên Bạch Thành phải qua Đồng Lúa Vàng. Nửa cánh đồng phía tây ra bông trắng bệch, không có hạt, và ba cối gió đứng im.', [
 st('talk', 'thea', 'Tới Đồng Vàng gặp bà Thea', at='truong_door', set=['l_dv']),
 st('use', 'ruong_bac', 'Xem ruộng lúa trắng phía tây làng', prompt='Bóp thử một bông lúa trắng', play='xem_lua'),
 st('use', 'gieng_can', 'Tìm nguồn nước của thửa ruộng ấy', prompt='Nhìn xuống giếng cạn cạnh cột đá trắng', play='xem_gieng_can'),
 st('talk', 'cuu_binh', 'Hỏi chuyện người lính ở Trại Lính Đào Ngũ. Đừng rút kiếm', give=['iron_axle*3']),
 st('talk', 'falk', 'Mang ba trục sắt về cho Falk ở cối gió lớn', take=['iron_axle*3'], play='coi_quay'),
 st('talk', 'thea', 'Báo cho bà Thea')], level=1, main=True, xp=380, copper=70, items=['hunter_stew*3'], next='ba_chia')
quest('ba_chia', 'Ba Chìa Khóa Cửa Đập', 'liv', 'Cửa đập cổ của Bến Liễu kẹt cứng, nước dâng ngập Chợ Sông. Hầm đập bị triều đình khóa từ năm 389, ổ khóa có ba lỗ.', [
 st('talk', 'liv', 'Tới Bến Liễu gặp thị trưởng Liv', give=['dam_key'], set=['l_bl']),
 st('talk', 'oswin', 'Xin chìa thứ ba ở đền của thầy Oswin', give=['dam_key']),
 st('talk', 'harek', 'Hỏi ông lão câu suông về chìa số 2', give=['dam_key']),
 st('use', 'hop_dap', 'Lên Cửa Đập Cổ, tra ba chìa vào hầm đập', prompt='Tra ba chìa khóa vào ổ', take=['dam_key*3'], play='mo_hop_dap'),
 st('flag', 'dap_xong', 'Quay tay quay cho ba bầu nước bằng nhau', at='dap_2'),
 st('use', 'truc_dap', 'Xem trục đá phía sau tay quay', prompt='Gạt gỉ đồng trên trục đá', play='xem_truc'),
 st('talk', 'liv', 'Về báo cho Liv')], main=True, xp=480, copper=90, items=['willow_tonic*2'], next='ao_choang')
quest('ao_choang', 'Chiếc Áo Choàng Trắng', 'lyra', 'Vaelen từng là kỵ sĩ của Bạch Thành. Lyra muốn biết vì sao ông bỏ đi trước khi hai người bước vào chính nơi ông đã rời bỏ.', [
 st('talk', 'lyra', 'Gặp Lyra trước quán trọ Bến Liễu', set=['l_rung']),
 st('doc', 'thu_vaelen', 'Tìm Mộ Cổ Kỵ Sĩ trong Rừng Phong Lâm', at='giap_vaelen'),
 st('talk', 'kaelen', 'Lên Cao Nguyên Cối Gió, gặp người thợ săn ở Tháp Canh Đổ'),
 st('use', 'hai_kiem', 'Lên đỉnh tháp xem hai thanh kiếm gỉ', prompt='Xem hai thanh kiếm cắm chéo')], main=True, xp=360, copper=60, set=['l_cong'], next='cong_co')
quest('cong_co', 'Cống Ngầm Cổ', 'lyra', 'Bức thư Vaelen để lại chỉ tới một nhà kho kín trong hệ thống thoát nước cổ dưới Đầm Sậy.', [
 st('talk', 'lyra', 'Gặp Lyra trước cửa cống ở Đầm Sậy', give=['minecraft:torch*8']),
 st('use', 'chau_1', 'Châm chậu dầu bên trái cửa cống', prompt=DUOC, set=['chau_1']),
 st('use', 'chau_2', 'Châm chậu dầu bên phải', prompt=DUOC, set=['chau_2'], play='cong_mo'),
 st('reach', 'cong_1', 'Xuống lòng cống', radius=6),
 st('use', 'chau_3', 'Lao qua đám khí, châm chậu dầu trong hốc tường', prompt=DUOC, set=['chau_3'], play='khi_tan'),
 st('use', 'chau_4', 'Tới bể lắng, châm chậu dầu cuối', prompt=DUOC, set=['chau_4'], play='khi_tan_2'),
 st('clear', 'enc_kho', 'Dọn toán canh trong nhà kho kín', at='enc_kho'),
 st('use', 'benh_an', 'Vào căn phòng cuối cống, xem tấm bảng than', prompt='Đọc bảng than', play='xem_bang'),
 st('doc', 'thu_elena', 'Đọc lá thư trên bàn', at='thu_elena'),
 st('use', 'tu_da', 'Mở hộc tủ đá khóa kín', prompt='Dùng búa của Garrick gõ vào ổ khóa đá', give=['elena_file', 'pass_treaty'], play='mo_tu'),
 st('doc', 'hiep_uoc', 'Đọc nửa bản hiệp ước', at='tu_da'),
 st('talk', 'lyra', 'Nói chuyện với Lyra')], level=1, main=True, xp=820, copper=140, items=['willow_tonic*2'], set=['cong_xong'], next='sanh_trang')
quest('sanh_trang', 'Sảnh Đá Trắng', 'aldric', 'Hai dấu sáp đỏ: Aurelia và Kazenori. Người duy nhất ở Bạch Thành có thể trả lời là Tể tướng Aldric.', [
 st('reach', 'bt_plaza', 'Lên kinh đô Bạch Thành', radius=26, play='toi_bach_thanh', set=['l_bt']),
 st('talk', 'sybil', 'Xin quản gia Sybil cho vào Sảnh Trắng', set=['l_sanh']),
 st('talk', 'aldric', 'Đưa bản hiệp ước cho Tể tướng Aldric', take=['cassian_letter'], give=['vault_sigil'], play='mo_san')], main=True, xp=320, copper=60, next='duoi_dat')
quest('duoi_dat', 'Dưới Chân Cung Điện Trắng', 'aldric', 'Cầu thang mở ra ngay trước ngai. Bên dưới là thứ mà Triều đại Dệt Trời để lại.', [
 st('reach', 'ham_trang', 'Xuống Hầm Bạch Thành', radius=7),
 st('flag', 'tuong_xong', 'Bốn cặp kỵ sĩ quay lưng lại cửa ấn. Xoay cho tất cả nhìn vào', at='enc_tuong'),
 st('reach', 'ban_cong', 'Bước qua cửa ấn', radius=5, play='thay_tru'),
 st('use', 'tru_an', 'Xuống chân Trụ Ấn Phương Nam và chạm vào nó', prompt='Đặt tay lên Trụ Ấn', set=['ve_goi'], play='ve_day'),
 st('flag', 've_down', 'Đánh bại Thạch Vệ Bạch Thành', at='enc_thach_ve'),
 st('use', 'loi_tru', 'Tách mảnh ấn khỏi lõi trụ', prompt='Tách Mảnh Địa Mạch', take=['vault_sigil'], give=['seal_aurelia'], play='lay_an'),
 st('talk', 'aldric', 'Trở lên gặp Aldric')], main=True, xp=1450, copper=260, items=['whitestone_ingot*4'], next='guong_quay')
quest('guong_quay', 'Guồng Nước Quay Lại', 'elara', 'Áp suất hút tại Aurelia giảm đi một phần tư. Ở Solbrook, thêm những người khác mở mắt.', [
 st('talk', 'elara', 'Về Solbrook. Nhà thuốc sáng đèn', set=['l_lang']),
 st('talk', 'tomas', 'Tới cối nước gặp Tomas'),
 st('talk', 'milo', 'Hai đứa song sinh đang tìm bạn'),
 st('talk', 'lyra', 'Lyra ngồi cạnh Garrick')], main=True, xp=420, copper=80, set=['l_deo'], next='deo_suong')
quest('deo_suong', 'Cổng Đèo Sương', 'lyra', 'Cổng đá ở ranh giới Đông Nam đóng chặt đã mấy chục năm. Ổ khóa của nó đúng bằng mảnh ấn trong tay bạn.', [
 st('talk', 'lyra', 'Tới Cổng Đèo Sương, cuối đường cái quan phía đông'),
 st('use', 'o_khoa', 'Đặt Mảnh Địa Mạch vào ổ khóa cổ', prompt='Áp Mảnh Địa Mạch vào ổ khóa', play='mo_deo'),
 st('reach', 'ben_kia', 'Bước qua cổng', radius=6, play='het_hoi_2')], main=True, xp=520, copper=120, set=['hoi_2'])

# ---------------------------------------------------------------- nhiệm vụ phụ
quest('doi_thoc', 'Đêm Đòi Thóc', 'joss', 'Toán cướp trên Cao Nguyên Cối Gió nhắn xuống: đêm nay chúng tới lấy thóc.', [
 st('talk', 'joss', 'Gặp Joss khi đã sẵn sàng, đêm sẽ xuống ngay'), st('flag', 'thoc_het', 'Giữ kho thóc qua ba đợt cướp', at='enc_thoc'), st('talk', 'joss', 'Nói chuyện với Joss', play='thoc_xong')], level=5, requires=['bong_lua'], xp=420, copper=110, items=['tilda_bread*6'])
quest('so_thuoc', 'Cuốn Sổ Thảo Dược Của Elena', 'elara', 'Elena có một cuốn sổ tên Dược Thảo Đầm Sậy. Elara nhớ cô hay ghi nó ở một xóm nhỏ rìa đầm.', [
 st('use', 'so_elena', 'Tìm cuốn sổ ở Xóm Bỏ Hoang, rìa Đầm Sậy', prompt='Nhặt cuốn sổ bọc vải dầu', give=['elena_book']), st('talk', 'elara', 'Mang sổ về cho Elara', take=['elena_book'], set=['vuon_xanh'])], level=6, requires=['f:seal_1'], xp=380, copper=60, items=['elena_tonic*3'])
quest('mat_tich', 'Vụ Mất Tích Ở Học Viện', 'isolde', 'Một sinh viên lén đọc hồ sơ cũ của Cassian. Ba hôm nay không ai thấy cậu ấy nữa.', [
 st('use', 'ho_so_cassian', 'Xem chồng hồ sơ cậu sinh viên đọc dở', prompt='Lật chồng hồ sơ', play='xem_ho_so'), st('use', 'nap_ham', 'Lần theo vệt sáp nến trên sàn', prompt='Đẩy chồng sách sang bên', set=['nap_ham_mo']),
 st('clear', 'enc_dietlai', 'Xuống tầng hầm, đánh lui nhóm áo tím', at='enc_dietlai'), st('doc', 'mat_thu', 'Đọc thứ họ đang viết dở', at='mat_thu_17'), st('use', 'cui_hv', 'Mở cũi sắt', prompt='Đập ổ khóa cũi', set=['hv_tha']), st('talk', 'sinh_vien', 'Nói chuyện với cậu sinh viên'), st('talk', 'isolde', 'Báo cho Isolde')], level=7, requires=['cong_co'], xp=460, copper=130)
quest('con_moi', 'Con Mồi Trên Đồi Đá Trắng', 'borin', 'Mỏ sắt hoàng gia đóng cửa, Xưởng Đúc tắt lò. Thợ mỏ nói nghe tiếng cánh đập trên nóc hầm.', [
 st('use', 'mo_dong', 'Xem biển cấm ở Mỏ Sắt Bỏ Hoang', prompt='Xem đôi cánh ai đó vẽ thêm lên biển'), st('use', 'coi_hong', 'Lên cao nguyên, xem cánh cối bị cào', prompt='Đo vết cào trên cánh cối', play='xem_cao'), st('use', 'vet_ung_2', 'Tìm lông ánh kim quanh Tháp Canh Đổ', prompt='Nhặt chiếc lông ánh kim'),
 st('clear', 'enc_ung', 'Trở lại miệng mỏ, hạ Ưng Cánh Sắt', at='enc_ung', set=['san_ung']), st('talk', 'borin', 'Báo cho Borin ở Xưởng Đúc Hoàng Gia', at='borin_xuong')], level=8, requires=['bong_lua'], xp=560, copper=180, items=['whitestone_ingot*2'])
for id_, ten, moc, about, v1, v2, txt1, txt2, p1, p2, enc, lv, xp_ in (
 ('san_lon', 'Dấu Lợn Rừng Đá Cuội', 'Đồng Lúa Vàng', 'Luống lúa bị cày nát thành đường thẳng rộng hai thước, dọc đường rơi mảnh đá vôi.', 'vet_lon_1', 'vet_lon_2', 'Tìm vệt lúa bị cày ở phía nam Đồng Vàng', 'Đi dọc theo vệt cày', 'Xem mảnh đá vôi bong ra', 'Xem dấu chân cuối vệt', 'enc_lonchua', 5, 240),
 ('san_huou', 'Dấu Hươu Gai', 'Rừng Phong Lâm', 'Lá phong rụng bị gai gỗ đóng thành hàng lên thân cây.', 'vet_huou_1', 'vet_huou_3', 'Tìm thân cây bị đóng lá trong Rừng Phong Lâm', 'Theo hàng gai tới thân cây cuối', 'Xem hàng gai đóng trên vỏ cây', 'Ngửi mùi nhựa khét', 'enc_huouchua', 6, 270),
 ('san_coc', 'Dấu Cóc Bùn', 'Đầm Sậy', 'Bọt khí xám bạc nổi dày dọc mép sậy, mùi nước sắt nồng.', 'vet_coc_1', 'vet_coc_2', 'Tìm chỗ sủi bọt xám gần cửa cống Đầm Sậy', 'Lần theo mùi nước sắt', 'Xem đám bọt khí xám bạc', 'Xem vệt bùn kéo dài', 'enc_coc', 9, 380)):
    quest(id_, ten, 'kaelen', about, [st('use', v1, txt1, prompt=p1), st('use', v2, txt2, prompt=p2), st('clear', enc, 'Hạ con thú', at=enc), st('talk', 'kaelen', 'Báo cho Kaelen ở Tháp Canh Đổ')], level=lv, requires=['bong_lua'], xp=xp_, copper=90, set=[id_])

# ---------------------------------------------------------------- người mới và chỗ đứng mới
npc('kaelen', 'Kaelen', 'Kẻ săn dấu vết', [S('thap_canh', 'folded')], voice='rieng'); npc('sinh_vien', 'Cậu sinh viên', 'Học Viện Lưu Trữ', [S('scholar', 'read', 'mat_tich_xong'), S('sinh_vien', 'sit', 'nap_ham_mo')], voice='rieng')
tram('lyra', S('lyra_deo', 'read', 'l_deo'), S('ben_garrick', 'folded', 'l_lang'), S('lyra_sanh', 'read', 'l_sanh'), S('palace_door', 'read', 'l_bt'), S('lyra_kham', 'read', 'chau_4'), S('cong_ngam', 'read', 'l_cong'), S('inn_door_benlieu', 'read', 'l_bl'), S('dv_plaza', 'read', 'l_dv'))
tram('joss', S('barn', 'guard', 'thoc_1 !thoc_xong'))
tram('borin', S('borin_xuong', 'folded', 'san_ung !xuong_mo'), S('borin_xuong', 'hammer', 'xuong_mo !t:night'))

# ---------------------------------------------------------------- hội thoại
truoc('lyra',
 dv=('bong_lua', 'Tôi vẽ xong cánh đồng rồi. Nửa đông vàng, nửa tây trắng, ranh giới thẳng như kẻ thước. Lúa thì không tự mọc thẳng hàng như vậy.'),
 bl=('ba_chia:0-2', 'Về nhà rồi. Mà nhà tôi đang ngập tới mắt cá.\n\nTìm cô Liv đi, cô ấy hay đứng ở quảng trường này. Còn ông Harek thì… nhẹ nhàng với ông ấy nhé.'), bl2=('ba_chia', 'Tôi canh mực nước ở đây. Khi nào bạn quay đúng, tôi sẽ thấy trước cả bạn.'),
 ao=('ao_choang:0', 'Nước rút rồi, nghe chợ ồn chưa kìa!\n\nTôi đang nghĩ về Vaelen. Ông ấy bảo mình đem thư tới Bạch Thành, mà chính ông ấy lại từ đó bỏ đi. Tôi muốn biết vì sao, trước khi mình gõ cửa.', o('Bắt đầu từ đâu?', '_dau')),
 _dau=(None, 'Rừng Phong Lâm. Có một ngôi mộ kỵ sĩ đời đầu, người ta đồn gần đó có bộ giáp hoàng gia bỏ lại.\n\nRồi lên cao nguyên. Thợ săn Kaelen ở Tháp Canh Đổ thuộc từng lối mòn dưới Đầm Sậy. Tôi xuống đầm trước, hẹn bạn ở cửa cống.', o('Hẹn gặp ở đầm.', act='next:ao_choang')),
 co=('cong_co:0', 'Đây rồi. Lá thư của Vaelen nói "kho kín, dưới sậy, sau cửa gỉ".\n\nĐừng hít sâu. Khí trong này nặng, nó nằm sát mặt nước. Nhưng nó sợ lửa. Thấy hai chậu dầu kia không?', o('Đưa tôi mấy cây đuốc.', act='next:cong_co')),
 co2=('cong_co:1-3', 'Châm cả hai chậu, khí trước cửa sẽ cháy hết. Vào trong mà thấy không khí ngả vàng thì chạy, đừng đi.'),
 kham=('cong_co:7-10', 'Tôi vào được rồi, lửa cháy hết khí. Căn phòng này… có người từng ở đây rất lâu, và rất tử tế.'),
 kham2=('cong_co:11', 'Để tôi đọc lại. "Bất kỳ ai tiết lộ cơ chế hút mạch của Trụ Ấn cho thứ dân đều bị ghép tội phản loạn."\n\nHọ biết. Hai trăm bảy mươi tám năm, họ biết.', o('Elena là em gái của Cassian.', '_em'), o('Cha mẹ bạn cũng tìm ra chuyện này?', '_cha')),
 _cha=(None, 'Tôi không biết. Người ta bảo họ chết đuối.\n\nTôi chưa bao giờ tin. Cha tôi bơi giỏi hơn cá.', o('Elena là em gái của Cassian.', '_em')),
 _em=(None, 'Và cô ấy chết trong căn phòng này, trong khi bản hiệp ước nằm ngay dưới hộc tủ.\n\nTôi vẫn giận ông ta. Nhưng giờ tôi biết mình đang giận ai.', o('Ta mang cái này lên Bạch Thành.', '_len')),
 _len=(None, 'Thang ở góc phòng dẫn thẳng lên Xóm Bỏ Hoang. Tôi có giấy thông hành cũ của cha mẹ, chắc còn dùng được.\n\nLên thôi. Tôi cần nắng.', o('Đi.', act='next:cong_co')),
 bt=('sanh_trang:0-1', 'Mọi người đều khen tường thành Bạch Thành trắng như ngà voi. Không ai để ý rằng càng gần chân tường, cỏ càng mọc thưa và rễ cây đều mọc ngược ra ngoài.\n\nCứ như mặt đất đang cố chạy trốn khỏi tòa thành này.'),
 sanh=('sanh_trang:2', 'Nói đi. Tôi đứng ngay sau bạn.'), ham=('duoi_dat:0-5', 'Tôi giữ cửa trên này. Bốn trăm năm không ai xuống, nên tôi không hứa là cầu thang còn đủ bậc đâu.\n\nXuống tới nơi có đèn thì nhìn kỹ mấy pho tượng. Người ta không tạc tượng quay lưng lại vô cớ.'), ham2=('duoi_dat:6', 'Bạn lên rồi. Bạn… đang cầm nó đấy à? Ấm thật.\n\nĐưa cho ông ấy xem đi.'),
 lang=('guong_quay:0-2', 'Tôi ngồi với bác Garrick. Bạn đi gặp mọi người đi, họ hỏi bạn suốt.'),
 lang2=('guong_quay:3', 'Tôi bắt mạch lại rồi. Bốn sợi, giờ còn ba.\n\nTay bác ấy ấm hơn hôm qua. Tôi không tưởng tượng đâu, tôi có ghi số.', o('Ba mảnh nữa.', '_ba')),
 _ba=(None, 'Hiệp ước có hai con dấu. Dấu thứ hai là của Kazenori, bên kia Đèo Sương. Cổng đèo khóa bằng ấn.\n\nMà bạn thì đang cầm một mảnh ấn.', o('Hẹn bạn ở cổng đèo.', act='next:guong_quay')),
 deo=('deo_suong:0', 'Nghe thử đi. Áp tai vào cửa ấy.\n\nBên kia có gió. Và có mùi trà. Cánh cửa này đóng từ trước khi tôi sinh ra.', o('Tôi mở nhé.', act='next:deo_suong')), deo2=('deo_suong', 'Ổ khóa ở ngay chính giữa. Tay tôi run nên bạn làm đi.'),
 deo3=('f:deo_suong', 'Bản đồ của tôi hết giấy ở đúng chỗ này. Sang bên kia tôi phải vẽ tờ mới.'))
truoc('thea',
 a=('bong_lua:0', 'Cô cậu từ Solbrook lên hả? Tôi nghe rồi. Cả làng ngủ một đêm. Trời ơi.\n\nỞ đây thì không ai ngủ, nhưng lúa thì có. Nửa ruộng phía tây ra bông trắng bệch, bóp vào chỉ có vỏ.', o('Từ bao giờ vậy bà?', '_gio')),
 _gio=(None, 'Từ độ người ta dựng cái cột đá trắng ngoài đó. Triều đình bảo là do trời hạn. Nhưng nửa ruộng phía đông cũng cùng một ông trời mà.\n\nCậu ra xem giúp tôi. Mắt tôi kém, người trẻ nhìn khác.', o('Để cháu ra xem.', act='next:bong_lua')),
 b=('bong_lua:1|bong_lua:2', 'Ra khỏi làng, đi về phía tây, thấy trắng là tới.'), c=('bong_lua:3', 'Mấy cậu lính ngoài kia lấy trục cối của làng. Lạ là họ để lại tờ giấy xin lỗi. Cậu nói chuyện với họ giúp tôi, đừng đánh nhau.'),
 d=('bong_lua:5', 'Cối quay rồi. Tôi đứng đây nghe từ nãy tới giờ, không dám vào nhà sợ nó dừng.\n\nCậu tìm được gì ngoài ruộng?', o('Cột đá dựng tới đâu, giếng cạn tới đó.', '_cot')),
 _cot=(None, '…Tôi cũng nghĩ vậy, mà không dám nói thành lời. Nói ra thì ba trăm miệng ăn ở đây biết đi đâu.\n\nCậu lên Bạch Thành thì hỏi họ giúp tôi một câu: lúa trắng này, ai ăn?', o('Cháu sẽ hỏi.', act='next:bong_lua')),
 e=('f:seal_1', 'Sáng nay ra ruộng tây, tôi thấy mạ xanh. Xanh thật, tôi bắt cả làng ra sờ.\n\nCậu là người hỏi giúp tôi câu đó phải không?'))
truoc('falk',
 a=('bong_lua:4', 'Trục! Ba cái, còn lau dầu nữa chứ. Ai lau vậy?', o('Mấy người lính ngoài trại.', '_linh')),
 _linh=(None, 'Lính bỏ ngũ mà lau trục cối cho làng… Đời lạ thật.\n\nTránh ra xa một chút. Hai cái lắp xong ngay đây. Cái phía đông phải chờ, gỗ ở kho thóc mà đêm tôi không dám ra đó.', o('Vì sao?', '_so'), o('Nghe tiếng cối quay cũng sướng tai.', act='next:bong_lua')),
 _so=(None, 'Cướp trên cao nguyên xuống dòm kho mấy hôm nay. Cậu hỏi Joss, nó giữ kho.', o('Tôi sẽ hỏi.', act='next:bong_lua')),
 b=('f:thoc_xong', 'Năm cối cùng quay. Cả đời tôi mới nghe được hai lần. Ra mà lấy bánh đi, bột nhiều quá giá phải hạ rồi!'), c=('f:coi_quay', 'Bốn cái quay, một cái hóng. Nghe Joss nói chuyện kho thóc chưa?'))
truoc('cuu_binh', a=('bong_lua:3', '"Cậu ra tận giếng cạn rồi mới tới đây. Vậy là cậu chịu nhìn."\n\nAnh đẩy bát canh củ cải về phía bạn. "Triều đình bảo chúng tôi đất khô là do trời hạn, nhưng tại sao cứ chỗ nào có cột đá trắng mới dựng là giếng cạn trước?"', o('Làng đang đói vì thiếu ba cái trục đó.', '_doi'), o('Trả trục đi, không thì đánh.', '_danh')),
 _danh=(None, 'Không ai trong trại đụng tới vũ khí. Người nấu bếp vẫn khuấy nồi.\n\n"Cậu đánh được. Nhưng đánh xong thì cái giếng kia vẫn cạn."', o('…Xin lỗi. Làng đang đói.', '_doi')),
 _doi=(None, 'Anh nhìn đống trục rất lâu.\n\n"Tôi giữ chúng để xe gạch không có bột mà đi. Tôi quên mất là xe gạch luôn được ăn trước dân." Anh đứng dậy, tự tay buộc ba cái trục lại. "Đem về đi. Bảo với bà Thea là tôi có lau dầu."', o('Cảm ơn anh.', act='next:bong_lua')))
truoc('liv',
 a=('ba_chia:0', 'Cẩn thận chân! Kè này đáng ra phải khô.\n\nCửa giữa ngoài đập kẹt cứng, nước cứ dâng. Tôi viết ba lá thư lên Bạch Thành xin mở hầm đập. Trả lời đúng một chữ: cấm.', o('Hầm đập có ba ổ khóa.', '_ba')),
 _ba=(None, 'Ba ổ, ba chìa. Tòa thị trưởng giữ chìa số một, đây. Chìa số ba thì cha cũ của đền giữ, giờ chắc trong tay thầy Oswin.\n\nCòn chìa số hai, sổ ghi là "thất lạc". Mà cứ nhắc tới nó thì ông Harek ngoài kia lại cười to hơn bình thường.', o('Tôi đi tìm.', act='next:ba_chia')),
 b=('ba_chia:1-5', 'Chợ sông chèo thuyền vào tận sạp cá. Khách cười, Pella thì không.'),
 c=('ba_chia:6', 'Nghe không? Kè kêu lách tách. Đá đang khô đấy!\n\nCậu thấy gì dưới hầm đập?', o('Dấu thợ đúc giống hệt cái giếng ở Solbrook.', '_dau')),
 _dau=(None, 'Hai nơi cách nhau nửa ngày ngựa, cùng một tay thợ…\n\nCha mẹ Lyra từng nói với tôi y câu đó. Năm 389. Một tháng sau thì họ mất. Đừng để con bé đi một mình lên Bạch Thành nhé.', o('Tôi đi cùng cô ấy.', act='next:ba_chia')),
 d=('f:dap_xong', 'Thuyền buôn cập lại rồi. Tôi vừa ký sổ bến ba lần trong một buổi sáng, sướng tay quá.'))
truoc('oswin', a=('ba_chia:1', 'Chìa khóa cửa đập? Có, treo sau tượng. Thầy trước dặn tôi: ai tới hỏi mà chân ướt thì đưa.\n\nThầy Oswin nhìn xuống đôi giày sũng nước của bạn, rồi đi lấy chìa.', o('Cảm ơn thầy.', act='next:ba_chia')))
truoc('harek',
 a=('ba_chia:2', '"Lại cậu. Cá hôm nay vẫn không cắn. Cá bận."\n\nÔng liếc hai chiếc chìa đồng trong tay bạn. Tiếng cười nhỏ dần.', o('Chìa số hai ở chỗ ông.', '_hai')),
 _hai=(None, '"Chìa nào? Lão điên mà. Người điên thì không giữ chìa."\n\nBàn tay ông đặt lên cán cần câu, không buông.', o('Lyra đang đợi ngoài kia. Nhà cô ấy ngập rồi.', '_lyra')),
 _lyra=(None, 'Rất lâu, chỉ có tiếng nước.\n\nHarek vặn đuôi cần câu. Bên trong ống tre, bọc trong vải dầu, là chiếc chìa thứ hai.\n\n"Mười ba năm. Giả điên mệt lắm, cậu ạ. Mệt hơn làm kỹ sư." Giọng ông không còn run nữa. "Ba bầu nước. Mỗi tay quay rót một nấc sang bầu bên phải nó, bầu cuối rót về bầu đầu. Ba bầu bằng nhau thì cửa giữa mới thở ra."', o('Ông có gì muốn nhắn cho Lyra không?', '_nhan'), o('Tôi sẽ mở cửa đập.', act='next:ba_chia')),
 _nhan=(None, '"Chưa. Khi nào con bé tự xuống được đáy sông thì lão mới có mặt mũi mà nói. Bảo nó… vẽ tiếp."', o('Tôi sẽ mở cửa đập.', act='next:ba_chia')),
 b=('ba_chia:3|ba_chia:4', '"Hai, hai, hai. Đừng tham. Rót quá tay thì rót tiếp cho nó chạy hết vòng."'), c=('f:dap_xong', '"Nghe chưa? Nó thở ra rồi." Ông nhắm mắt, cần câu đặt trên đùi. Lần đầu tiên, bạn thấy ở đầu cần có buộc dây.'))
truoc('kaelen',
 bon=('f:san_lon f:san_huou f:san_coc f:san_ung !f:thuong_4', 'Bốn con ở Aurelia, đủ cả bốn. Tôi treo bảng này sáu năm, cậu là người đầu tiên gạch hết một hàng.\n\nCầm lấy. Dao của tôi hồi còn đi săn cho nhà vua. Nó chưa từng dùng để làm tiêu bản.', o('Tôi sẽ giữ nó cẩn thận.', act='give:hunter_knife set:thuong_4')),
 a=('ao_choang:2', 'Người mặc áo choàng vá bằng da của bốn vùng đất đang nhìn xuống cao nguyên. Mặt anh đầy vết cào, và anh đang cười.\n\n"Hai người đi từ mộ kỵ sĩ lên. Bùn đỏ của rừng phong, dính ở mép giày. Tìm ai?"', o('Tìm đường xuống Đầm Sậy.', '_dam'), o('Anh có biết Vaelen không?', '_va')),
 _va=(None, '"Biết. Năm 398 ông ấy quỳ trước Sảnh Trắng xin mở kho thuốc. Họ bảo không được gây hoang mang trước mùa thu thuế."\n\nNụ cười của anh tắt một chút. "Tôi bỏ việc trước ông ấy vài năm. Lý do nhỏ hơn nhiều: họ bắt tôi săn thú để nhồi bông."', o('Còn đường xuống Đầm Sậy?', '_dam')),
 _dam=(None, '"Đi theo mép đá trắng, thấy sậy cao quá đầu thì rẽ về phía có mùi sắt. Có cái cửa cống. Dân áo tro vẫn ra vào đó ban đêm, họ đi mười hai người và luôn bước nhẹ."\n\nAnh gõ vào tấm bảng gỗ sau lưng. "Còn khi nào rảnh tay thì ngó cái bảng này. Mỗi con ở đây đều là một vết thương biết thở của vùng đất."', o('Tôi sẽ quay lại xem bảng.', act='next:ao_choang')),
 **{f'x_{k}': (f'{k}:3', t, o('Đây là phần của nó.', act=f'next:{k}')) for k, t in (('san_lon', '"Vảy đá trên lưng dày vậy à? Nó ăn phải rễ lúa khô mạch. Đất bệnh thì thú bệnh theo."'), ('san_huou', '"Gạc mọc trùm cả mắt… Nó không giận ai đâu, nó chỉ không nhìn thấy gì nữa. Cậu làm vậy là tốt cho nó."'), ('san_coc', '"Túi họng còn sôi. Đem cho dược sư, đừng tự mở." Anh nghiêng đầu ngửi. "Cũng đừng đứng gần bếp."'))})
_cu = D.pop('kaelen'); talk('kaelen', **{'bang': (None, '"Đừng coi tinh anh là con quái to hơn bình thường. Đọc vết cào trên vỏ cây, mùi bùn, màu lá, rồi hãy rút kiếm."', o('Lợn Rừng Đá Cuội, Đồng Lúa Vàng (cấp 5)', act='accept:san_lon', when='can:san_lon'), o('Hươu Gai, Rừng Phong Lâm (cấp 6)', act='accept:san_huou', when='can:san_huou'), o('Cóc Bùn, Đầm Sậy (cấp 9)', act='accept:san_coc', when='can:san_coc'), o('Còn con thứ tư?', '_ung', when='!f:san_ung'), o('Để lần khác.')), '_ung': (None, '"Ưng Cánh Sắt. Nó từng làm tổ trên chính cái tháp này, rồi dời về phía Đồi Đá Trắng. Hỏi Borin ở kinh đô, ông ấy mất lò rèn vì nó."', o('Tôi sẽ hỏi.'))}); D['kaelen'] = {**_cu, **D['kaelen']}
truoc('sybil', a=('sanh_trang:1', 'Tể tướng không tiếp khách sau giờ Ngọ. Cũng không tiếp trước giờ Ngọ.\n\nBà đọc tờ giấy thông hành Lyra đưa, lật lại, đọc lần nữa. Rồi bà thấy phong thư dấu sáp đỏ.', o('Đội trưởng Vaelen gửi.', '_va')),
 _va=(None, 'Tay bà khựng lại đúng một nhịp.\n\n"Đi thẳng, đừng giẫm lên bông lúa khắc giữa sàn. Ngài ấy đang uống trà."', o('Cảm ơn bà.', act='next:sanh_trang')))
truoc('aldric',
 a=('sanh_trang:2', 'Aldric đọc hết bản hiệp ước, không bỏ dòng nào, rồi đặt nó xuống cạnh ấm trà. Ông rót thêm hai chén.\n\n"Trà còn nóng. Ngồi đi."', o('Ngài biết chuyện này từ bao giờ?', '_noi')),
 _noi=(None, '"Ta biết cậu nghĩ mình vừa vạch trần một âm mưu xấu xa. Vậy ta hỏi cậu: nếu ngày mai ta treo bản hiệp ước này giữa quảng trường và nói với ba vạn dân Bạch Thành rằng mặt đất dưới chân họ sẽ chết trong bốn mươi năm nữa, cậu nghĩ chuyện gì sẽ xảy ra?"', o('…', '_noi2')),
 _noi2=(None, '"Lương thực bị vơ vét, người giết người tranh mảnh đất cuối cùng, vương quốc sụp đổ trong một mùa đông — sớm hơn cả cái chết của Vân Mạch. Ta nói dối để họ có thêm ba trăm năm làm lễ cưới, sinh con, và ăn bánh mì ấm. Cậu có giải pháp nào tốt hơn không?"', o('Bà Thea hỏi: lúa trắng này, ai ăn?', '_lua'), o('Có một học giả từng mang giải pháp tới đây.', '_cass')),
 _lua=(None, 'Ông xoay chiếc nhẫn đá vôi khắc bông lúa gãy nửa trên ngón tay. Bữa tối trên khay cạnh ông là bánh mì khô và súp cải.\n\n"Ta. Từ mùa xuân tới giờ." Ông không nói thêm.', o('Có một học giả từng mang giải pháp tới đây.', '_cass')),
 _cass=(None, 'Tay Aldric dừng trên quai ấm.', o('Các ngài đốt bản vẽ của Cassian. Rồi em gái ông ấy chết vì chính thứ các ngài giấu.', '_im')),
 _im=(None, 'Aldric im lặng rất lâu. Ngoài cửa sổ, chuông thánh đường điểm hết một hồi.\n\nÔng mở hộc bàn, lấy ra một phiến ấn đá trắng, đưa cho bạn bằng cả hai tay.\n\n"Nếu cậu thực sự muốn lấy Mảnh Ấn thứ nhất để mở Đèo Sương và tìm cách khác, hãy tự xuống Hầm Bạch Thành mà chứng minh mình đủ sức đứng trước thứ mà Triều đại Dệt Trời để lại."', o('Mở cửa đi.', act='next:sanh_trang')),
 b=('duoi_dat:0-5', '"Ta đã đứng trước cầu thang này nhiều lần. Chưa lần nào ta bước xuống."'),
 c=('duoi_dat:6', 'Aldric nhìn mảnh ấn trong tay bạn, rồi nhìn ra cửa sổ. Dưới chân tường thành, có thứ gì đó đang ngả sang xanh.\n\n"Có lẽ ta đã già đến mức chỉ còn thấy nỗi sợ của con người mà quên mất lòng dũng cảm của họ."', o('Ngài sẽ nói thật với họ chứ?', '_that')),
 _that=(None, '"Cho ta một mùa đông để dọn đủ thóc vào kho. Rồi ta sẽ tự đứng giữa quảng trường mà đọc nó, từng chữ một."\n\nÔng cúi đầu. Rất thấp. "Đèo Sương ở phía đông nam. Đi đi, trước khi ta kịp sợ trở lại."', o('Tôi sẽ quay lại nghe ngài đọc.', act='next:duoi_dat')),
 d=('f:seal_1', '"Ta đang viết lại bài đọc. Bản đầu dài mười trang, toàn lời giải thích. Bản này còn một trang."'))
truoc('elara',
 a=('guong_quay:0', 'Khoan, để tôi hỏi trước. Hôm nay ngày mấy? …Trời đất.\n\nNgồi xuống, đưa tay đây. Mạch cậu có mùi đầm lầy. Cậu đã đi đâu vậy?', o('Cống Ngầm Cổ. Phòng khám của Elena.', '_elena')),
 _elena=(None, 'Elara đặt cối thuốc xuống. Mắt cô đỏ hoe.\n\n"Tôi học cô ấy hai năm. Hồi đó tôi còn bé, đứng trên ghế mới với tới kệ thuốc."', o('Anh trai cô ấy tên là Cassian.', '_cass')),
 _cass=(None, '"Anh trai cô Elena… hồi đó năm nào anh ấy cũng gửi trà Kazenori về cho em gái, còn dặn tôi nhớ nhắc cô ấy mặc áo ấm. Sao người đàn ông đó lại biến thành thế này?"', o('Tôi cũng muốn hỏi ông ấy câu đó.', act='next:guong_quay give:willow_tonic*2')),
 b=('so_thuoc:1', 'Bọc vải dầu… đúng kiểu cô ấy gói. Đưa tôi.\n\nTrang này là chữ tôi. Chữ "sậy" viết sai ba lần, cô ấy khoanh đỏ cả ba.', o('Trong sổ có gì dùng được không?', '_so')),
 _so=(None, 'Hoa xanh Đầm Sậy. Cô ấy tìm ra cách trồng ở đất thường, chỉ thiếu nước ấm. Mà suối mình giờ ấm rồi.\n\nTối nay cậu ra sau nhà tôi mà xem.', o('Tôi sẽ ra xem.', act='next:so_thuoc')),
 c=('f:vuon_xanh', 'Hoa nở rồi đấy, ban đêm nhìn rõ hơn. Thuốc hoa xanh tôi để ngăn trên.', o('Mua thuốc', act='shop:elara_2'), o('Cô Elena là người thế nào?', '_ng')),
 _ng=(None, 'Cô ấy đếm số viên thuốc bằng cách hát. Hát sai nhịp là đếm lại từ đầu. Tôi vẫn làm vậy tới giờ.'),
 d=('can:so_thuoc', 'Cô Elena có một cuốn sổ, tên là Dược Thảo Đầm Sậy. Trong phòng khám không có phải không?\n\nVậy thì nó ở xóm rìa đầm. Cô ấy hay ngồi ghi ở hiên một nhà ngoài đó, vì có nắng.', o('Tôi đi tìm.', act='accept:so_thuoc'), o('Mua thuốc', act='shop:elara'), o('Để hôm khác.')), e=('so_thuoc:0', 'Xóm Bỏ Hoang, rìa Đầm Sậy. Tìm chỗ hiên có nắng ấy.', BUY('elara')))
truoc('tomas', a=('guong_quay:1', 'Khoan đã, đừng nói gì. Nghe đi.\n\n…Ba guồng. Cả ba. Tôi ngủ mà cứ mơ nghe thấy nó, tỉnh ra thì nó im, tôi chạy xuống tới nơi thì nó bắt đầu quay.', o('Nước suối mạnh lên rồi.', '_nuoc')), _nuoc=(None, 'Cậu làm phải không? Con bé Lyra kể hết rồi. Tôi chẳng biết cảm ơn kiểu gì ngoài bột.\n\nMà này, hai đứa nhỏ nhà tôi chưa biết đã ngủ bao lâu. Cậu nói nhẹ thôi nhé.', o('Tôi hiểu.', act='next:guong_quay give:tilda_bread*3')))
truoc('milo', a=('guong_quay:2', 'Anh ơi, đèn giấy đêm qua bay cao đến đâu rồi ạ?', o('Cao lắm. Qua khỏi Đỉnh Hương Ấn.', '_cao')), _cao=(None, 'Mina! Anh bảo đèn hai con cá qua khỏi núi rồi!\n\nThế sao chú Garrick vẫn ngủ ạ? Chú ngủ đứng. Em với Mina treo đèn ở cửa rồi, để chú dậy là thấy liền.', o('Treo cho sáng vào nhé.', act='next:guong_quay')))
truoc('joss', a=('can:doi_thoc', 'Này, cậu có kiếm. Tốt. Toán cướp trên cao nguyên nhắn xuống: đêm nay tới lấy thóc.\n\nLàng có mỗi tôi với cái chĩa.', o('Tôi ở lại đêm nay.', act='accept:doi_thoc'), o('Để tôi chuẩn bị đã.')), b=('doi_thoc:0', 'Chúng đi ba tốp. Tốp đầu nhử, tốp sau mới có cung.\n\nCậu gật là tôi tắt đèn, chúng thấy tối sẽ xuống ngay.', o('Tắt đèn đi.', act='next:doi_thoc play:thoc_dem'), o('Khoan đã.')), c=('doi_thoc:1', 'Tôi giữ cửa! Cậu giữ sân!'),
 d=('doi_thoc:2', 'Hết rồi? Hết thật rồi?\n\nTôi đâm trúng được một đứa đấy nhé. Trúng cái mũ.\n\nGỗ trong kho còn nguyên. Sáng mai Falk lắp nốt cối thứ năm, bánh cả làng giảm nửa giá!', o('Ngủ một giấc đi Joss.', act='next:doi_thoc')))
truoc('oda', a=('f:thoc_xong', 'Bột về đầy sạp. Bánh hôm nay nửa giá, ai mua ba cái tôi cho thêm nụ cười.', o('Mua bán', act='shop:oda_re')))
truoc('isolde', a=('can:mat_tich', 'Suỵt. Lại gần đây.\n\nCó cậu sinh viên hay ngồi bàn trong góc. Ba hôm trước cậu ấy mượn hồ sơ cũ của một học giả tên Cassian. Hồ sơ đáng ra đã đốt hết. Từ đó không ai thấy cậu ấy nữa.', o('Cô báo lính chưa?', '_linh'), o('Tôi đi tìm.', act='accept:mat_tich')), _linh=(None, 'Tôi báo rồi. Họ ghi vào sổ là "bỏ học".\n\nNgười bỏ học thì mang theo áo khoác chứ.', o('Tôi đi tìm.', act='accept:mat_tich')),
 b=('mat_tich:0-5', 'Chồng hồ sơ vẫn để nguyên trên bàn trong góc. Áo khoác cậu ấy cũng còn đó.'), c=('mat_tich:6', 'Tôi thấy cậu ấy rồi. Vừa vào đã đòi mượn sách. Cảm ơn cậu.\n\nTầng hầm ngay dưới chân tôi mà mười năm nay tôi không biết. Từ mai tôi đếm cả sàn nhà.', o('Khóa nắp hầm lại nhé.', act='next:mat_tich set:mat_tich_xong')))
truoc('sinh_vien', a=('mat_tich:5', 'Các… các người không mặc áo tím. Tốt. Tốt quá.\n\nTôi chỉ đọc có hai trang. Cassian không hề điên. Ông ấy tính đúng hết, chỉ là không ai chịu nghe.', o('Đám áo tím là ai?', '_ai')), _ai=(None, 'Họ gọi mình là Hội Dệt Lại. Họ ghét Cassian, nhưng cần bản vẽ của ông ấy. Họ muốn dựng lại Tháp Dệt Trời, kéo Đảo Trời xuống.\n\nHọ hỏi tôi về một cậu thợ rèn đi gỡ Mảnh Ấn. Tôi bảo không quen. Tôi… không quen thật.', o('Giờ thì quen rồi. Lên thôi.', act='next:mat_tich')), idle=(None, 'Tôi đang chép lại hai trang đó trước khi quên. Chép thành bốn bản.'))
truoc('borin', a=('con_moi:4', 'Tôi nghe tin rồi, chạy ra mở cửa xưởng trước cả cậu!\n\nBốn năm trời lò lạnh. Có sắt mỏ là có lửa. Đứng lui ra, tôi nhóm đây.', o('Nhóm đi bác.', act='next:con_moi play:nhom_lo')), b=('can:con_moi', 'Xưởng Đúc Hoàng Gia đằng kia kìa, thấy ống khói không khói không? Mỏ sắt đóng thì xưởng đóng.\n\nThợ bảo có tiếng cánh đập trên nóc hầm rồi đất nứt. Quan trên bảo thợ say. Tôi thì tin thợ.', o('Tôi đi xem con gì.', act='accept:con_moi'), o('Mở lò rèn', act='forge'), o('Để sau.')), c=('con_moi:0-3', 'Cẩn thận, nó đánh từ trên cao xuống. Bóng nó tới trước nó.', o('Mở lò rèn', act='forge')), d=('f:xuong_mo', 'Nghe tiếng búa chưa? Garrick từng đứng đúng chỗ tôi đang đứng. Trên bàn còn tờ lệnh năm 372, cậu nên đọc.', o('Mở lò rèn', act='forge')))
for who, hoi in (('nela', 'Sổ thuyền sáng nay kín một trang rưỡi. Tôi phải kẻ thêm dòng.'), ('pella', 'Sạp khô rồi! Cá thì vẫn ướt, như cá nên thế.'), ('yorick', 'Bến khô, thuyền nổi. Đúng thứ tự rồi đấy.')): truoc(who, het=('f:dap_xong !t:night', hoi, *([BUY('pella')] if who == 'pella' else [])))

# ---------------------------------------------------------------- đoạn diễn
play('xem_lua', B_(0, 'sound', text='minecraft:block.crop.break', at='ruong_bac', value=100), sub(.3, '', 'Vỏ lúa vỡ vụn thành bụi trắng. Bên trong không có hạt. Đất dưới gốc xám và tơi như tro.', 100), sub(5.8, '', 'Luống lúa bạc nhất hướng về phía một cây cột đá trắng.', 80))
play('xem_gieng_can', B_(0, 'sound', text='vaeloria:event.hush', at='gieng_can', value=60), sub(.3, '', 'Giếng cạn tới đáy bùn. Thành giếng đang bị xây bịt dở, gạch còn đóng dấu Bạch Thành.', 100), sub(5.8, '', 'Áp tay vào cột đá, bạn thấy nó rung rất khẽ, như có gì đó đang chảy đi.', 90))
play('coi_quay', B_(0, 'sound', text='minecraft:block.anvil.use', at='miller2', value=100), sub(.4, '', 'Hai cánh cối phía xa giật nhẹ, rên một tiếng dài rồi quay.', 80), B_(1.4, 'set', text='coi_quay'), B_(1.4, 'sound', text='minecraft:block.wood.place', value=150), B_(4, 'say', who='falk', text='Quay rồi! Bà Thea ơi, quay rồi!'))
play('mo_hop_dap', B_(0, 'sound', text='minecraft:block.chain.break', at='hop_dap', value=150), B_(.2, 'set', text='hop_dap_mo'), sub(.4, '', 'Con dấu triều đình năm 389 gãy đôi. Ba bầu nước trên tường: trái đầy ba nấc, giữa cạn, phải đầy ba nấc.', 120))
play('dap_xong', B_(0, 'cue', text='shake', value=60), B_(0, 'sound', text='vaeloria:event.bell', at='fx_dap', value=80), sub(.3, '', 'Ba bầu nước đứng ngang nhau. Cửa giữa rên lên, rồi nhả ra một hơi thở dài mười ba năm.', 110), B_(1.5, 'sound', text='minecraft:entity.generic.splash', at='fx_dap', value=300), B_(3, 'set', text='dap_xong'), sub(6.5, '', 'Phía Bến Liễu, nước đang rút khỏi Chợ Sông.', 70))
play('xem_truc', B_(0, 'sound', text='minecraft:item.brush.brushing.generic', at='truc_dap', value=100), sub(.3, '', 'Dưới lớp gỉ là dấu của thợ đúc. Cùng một dấu với những cái van dưới Giếng Sâu Solbrook.', 100), sub(5.8, '', 'Nước rút để lộ một mái ngói nhỏ dưới đáy vực, bên trong có đốm sáng. Sâu quá, chưa xuống được. Bạn đánh dấu lên bản đồ.', 120))
play('cong_mo', B_(0, 'sound', text='minecraft:item.firecharge.use', at='chau_2', value=120), sub(.3, '', 'Lửa liếm dọc khe cửa. Khí hăng bùng lên một vệt xanh rồi tắt.', 80), B_(2.5, 'cue', text='shake', value=30), B_(2.5, 'sound', text='minecraft:block.iron_door.open', at='van_cong', value=250), B_(2.6, 'set', text='cong_mo'), sub(4.6, '', 'Cửa cống gỉ từ từ thụt vào tường.', 60))
play('khi_tan', B_(0, 'sound', text='minecraft:item.firecharge.use', at='chau_3', value=150), sub(.2, '', 'Khí vàng cháy phụt một vệt dài dưới vòm gạch, rồi không gian trong trở lại.', 90))
play('khi_tan_2', B_(0, 'sound', text='minecraft:item.firecharge.use', at='chau_4', value=150), B_(.6, 'cue', text='shake', value=25), B_(.6, 'sound', text='minecraft:block.iron_trapdoor.open', at='enc_kho', value=200), sub(.4, '', 'Bể lắng sáng bừng. Song sắt phía cuối rút lên. Có tiếng người bên trong.', 90))
play('xem_bang', sub(.2, '', 'Tấm bảng ghi theo ngày, nét phấn mỗi dòng một yếu hơn. Dòng cuối chỉ còn nửa chữ.', 100), sub(5.8, '', 'Hồ sơ bệnh án ghim phía sau dẫn tới một hộc tủ đá khóa kín bên tường.', 80), B_(1, 'accept', text='cong_co') if 0 else B_(1, 'sound', text='vaeloria:event.hush', at='benh_an', value=40))
play('mo_tu', B_(0, 'sound', text='minecraft:block.anvil.land', at='tu_da', value=100), B_(.3, 'set', text='tu_da_mo'), sub(.4, '', 'Một nhát, đúng mạch đá. Mặt tủ nứt làm đôi. Bên trong là một cuộn da cháy góc, hai dấu sáp đỏ.', 110))
play('toi_bach_thanh', B_(5.2, 'title', who='Kinh đô Aurelia', text='Bạch Thành', value=100), sub(13.0, 'Lyra', 'Đẹp nhỉ. Giờ đi tìm người nói dối nào.', 66))
play('mo_san', sub(.5, 'Aldric', 'Sybil. Cho mọi người lui ra.', 50), B_(3, 'cue', text='shake', value=60), B_(3, 'sound', text='minecraft:block.piston.contract', at='regent', value=250), B_(3.2, 'set', text='ham_mo'), sub(4, '', 'Bông lúa khắc giữa sàn tách làm đôi. Gió lạnh thổi lên từ một cầu thang đá trắng.', 100), sub(9.4, 'Lyra', 'Ba trăm năm uống trà ngay trên miệng nó…', 80))
play('tuong_xong', B_(0, 'cue', text='shake', value=40), sub(.3, '', 'Tám kỵ sĩ đá cùng nhìn về một phía, lần đầu tiên sau ba trăm năm.', 80), B_(1.5, 'sound', text='minecraft:block.end_portal_frame.fill', at='cua_an', value=200), sub(4.5, '', 'Khe vàng trên cửa ấn sáng lên. Phiến đá đen trượt sang hai bên.', 80))
play('thay_tru', B_(0, 'sound', text='vaeloria:event.bell', at='fx_tru', value=90), B_(0, 'cue', text='hush'), sub(6, '', 'Một cây kim bạc cắm xuyên từ trần xuống lòng đất. Quanh chân nó, đá trắng đã hóa thành cát xám.', 110))
play('ve_day', B_(0, 'cue', text='shake', value=90), B_(0, 'sound', text='vaeloria:event.bell', at='fx_tru', value=200), sub(.3, '', 'Trụ Ấn lạnh ngắt, rồi bỗng rung. Pho tượng quỳ trong bóng tối phía sau đứng dậy.', 80), sub(4.6, 'Thạch Vệ', 'Giữ yên khung cửi, chớ để kẻ phàm chạm kim.', 90), B_(6, 'set', text='ve_fight'), B_(6, 'heal'), sub(9.4, '', 'Viền trắng thì đỡ để đập nứt giáp gối. Viền đỏ thì né.', 80))
play('guardian_2', B_(0, 'cue', text='shake', value=60), B_(0, 'sound', text='vaeloria:event.bell', at='fx_tru', value=140), sub(.2, '', 'Thạch Vệ rút mạch từ Trụ Ấn. Sóng chấn động lan trên sàn: né bằng Alt trái đúng lúc nó tới chân bạn.', 110))
play('guardian_3', B_(0, 'cue', text='shake', value=80), B_(0, 'sound', text='minecraft:block.glass.break', at='enc_thach_ve', value=200), sub(.2, '', 'Giáp ngực vỡ, lõi vàng hở ra. Nó đánh nhanh hơn. Đỡ cho nó choáng rồi chém vào lõi.', 100))
play('lay_an', B_(0, 'cue', text='shake', value=100), B_(0, 'sound', text='minecraft:block.beacon.activate', at='fx_tru', value=200), B_(.4, 'set', text='seal_1'), sub(.5, '', 'Mảnh ấn rời khỏi trụ, ấm nhẹ như nắm đất sau mưa chiều. Trụ Ấn không sập. Nó chỉ thôi rên.', 110), B_(6.4, 'title', who='Mảnh Ấn thứ nhất', text='Mảnh Địa Mạch'), sub(11, '', 'Áp suất hút tại Aurelia giảm đi một phần tư.', 70), B_(15, 'cue', text='fade', value=100), B_(16.8, 'tp', at='len_sanh'))
play('mo_deo', B_(0, 'sound', text='minecraft:block.beacon.power_select', at='o_khoa', value=200), sub(.2, '', 'Mảnh Địa Mạch ngân lên. Ổ khóa trả lời bằng đúng nốt ấy.', 70), B_(3.6, 'cue', text='shake', value=110), B_(3.6, 'sound', text='minecraft:block.piston.contract', at='o_khoa', value=300), B_(5, 'set', text='deo_suong'), B_(5, 'puff', at='o_khoa', value=120), B_(5.2, 'puff', at='ben_kia', value=120), sub(5.6, '', 'Cánh cổng nặng nề mở ra trong màn sương trắng dày đặc.', 80), sub(10.4, 'Lyra', 'Nghe không? Tiếng sáo tre.', 60))
play('het_hoi_2', B_(1.5, 'title', who='Hết Hồi 2', text='Bạch Thành và Lời Nói Dối Dưới Đồi Đá Trắng', value=130), sub(9, 'Lyra', 'Sơn quốc Sương Kazenori. Đường mòn này còn đi được một đoạn, rồi sương dày lắm. Mình nghỉ ở đây đã nhé.', 130))
play('thoc_dem', B_(0, 'cue', text='fade', value=60), B_(1.4, 'time', value=14200), B_(1.6, 'set', text='thoc_1'), B_(2.4, 'title', who='Đồng Vàng', text='Đêm Đòi Thóc'), sub(5.4, 'Joss', 'Có đuốc trên sườn đồi. Tốp đầu tới rồi!', 60))
play('thoc_xong', B_(0, 'cue', text='fade', value=80), B_(1.6, 'time', value=200), B_(1.8, 'set', text='thoc_xong'), sub(3.4, '', 'Trời sáng. Cả năm cối gió của Đồng Vàng cùng quay.', 80))
play('xem_ho_so', B_(0, 'sound', text='minecraft:item.book.page_turn', at='ho_so_cassian', value=100), sub(.2, '', 'Bản vẽ một cây trụ, ký tên Cassian, mép giấy cháy sém. Có người giật nó khỏi lửa.', 90), sub(5.2, '', 'Vệt sáp nến tím nhỏ giọt từ bàn tới chồng sách sát tường.', 80))
play('xem_cao', B_(0, 'sound', text='minecraft:item.axe.scrape', at='coi_hong', value=100), sub(.2, '', 'Ba vết song song, sâu hai đốt tay. Gỗ sồi mà như bơ. Vuốt kéo từ trên xuống.', 90))
play('nhom_lo', B_(.5, 'sound', text='minecraft:item.firecharge.use', at='borin_xuong', value=200), B_(.8, 'set', text='xuong_mo'), sub(1, '', 'Lò cao nuốt than, gầm lên. Trên ống khói Xưởng Đúc Hoàng Gia, khói trắng bay lên lần đầu sau nhiều năm.', 110))

# ---------------------------------------------------------------- văn bản
doc('hiep_uoc', 'Hiệp Ước Đèo Sương (trích đoạn bị đốt góc)', 'thu', 'Phòng khám của Elena, Cống Ngầm Cổ', 'Nhân danh Vương quốc Aurelia và Thủ Đền Sương Kazenori, năm 124 ĐT:\n\nSau khi khảo sát đáy bốn giếng, hai bên đồng thuận rằng sự suy giảm Vân Mạch là không thể đảo ngược trong một đời người.', 'Bất kỳ ai tiết lộ cơ chế hút mạch của Trụ Ấn cho thứ dân đều bị ghép tội phản loạn.\n\nĐèo Sương sẽ đóng khóa ngay khi xuất hiện dịch bệnh khô mạch quy mô lớn.')
doc('lenh_72', 'Mệnh Lệnh Xưởng Đúc Hoàng Gia số 72', 'thu', 'Xưởng Đúc Hoàng Gia, Bạch Thành', 'Năm 372 ĐT. Gửi Thợ Rèn Trưởng Garrick:\n\nĐúc gấp sáu cánh cửa sắt đặc dày bốn tấc, không chừa lỗ thông khí, chuyển ngay xuống Giếng Sâu số 4 phía Nam.\n\nGhi chú: Không chờ đội thợ mỏ tầng ba rút lên nếu họ từ chối ký giấy giữ bí mật.', '(Viết bằng than nguệch ngoạc, đè lên dấu sáp đỏ:)\n\nTự đi mà đúc. — G.')
doc('thu_elena', 'Bức Thư Cuối Của Elena', 'thu', 'Phòng khám Cống Ngầm Cổ', 'Anh hai ơi, đừng giận mấy ông quan trên Bạch Thành nữa nhé.\n\nHôm nay em dạy cô bé Elara cách nấu nước lá sậy ấm để giảm ho cho mấy cụ già trong xóm — con bé thông minh lắm, nhớ tên thuốc nhanh hơn cả em hồi xưa.', 'Em chỉ hơi buồn ngủ một chút thôi.\n\nNếu mùa thu tới anh có ghé qua Solbrook, nhớ thả giúp em một chiếc đèn giấy thật to nhé.')
doc('mat_thu', 'Mật Thư Của Hội Dệt Lại', 'thu', 'Tầng hầm Học Viện Bạch Thành', 'Lão Cassian là kẻ hèn nhát muốn đưa nhân loại vào quan tài băng.\n\nKhi cậu thợ rèn kia gỡ bốn Mảnh Ấn về Vết Nứt, chỉ cần cướp lấy con thoi trước khi nó bị giải khung — chúng ta sẽ kéo Đảo Trời xuống làm kinh đô mới!')
doc('bia_115', 'Bia Dư Âm năm 115 ĐT', 'bia', 'Hầm Bạch Thành', 'Năm 115 ĐT.\n\nCác học giả tầng dưới phát hiện đất đai đã rỗng gần một phần ba.\n\nMột nhóm thợ rèn và kỹ sư đòi mở van xả ở các Giếng Sâu để trả mạch về cho đất.', '(Mảnh sự thật thứ nhất về đêm Tháp Dệt Trời sụp đổ. Còn hai mảnh nữa ở nơi khác.)')
cham('thu_elena', 'thu_elena', 'Đọc lá thư chưa gửi', 'doc:thu_elena', sound=GIAY, spark=True); cham('tu_da_doc', 'tu_da', 'Mở cuộn da có hai dấu sáp', 'doc:hiep_uoc', when='f:tu_da_mo', sound=GIAY, spark=True); cham('benh_an', 'benh_an', 'Xem bảng than', 'sub:Mỗi_ngày_một_dòng._Tay_lạnh,_khát,_ho_ra_sương._Dòng_cuối_chỉ_còn_nửa_chữ.', when='cong_co:8-11|f:cong_xong')
cham('lenh_72', 'lenh_72', 'Đọc tờ lệnh cũ có vết than', 'doc:lenh_72', sound=GIAY, spark=True); cham('mat_thu', 'mat_thu_17', 'Đọc tờ giấy viết dở', 'doc:mat_thu', sound=GIAY, spark=True); cham('bia_115', 'du_am_115', 'Chạm vào Bia Dư Âm', 'doc:bia_115', sound='minecraft:block.amethyst_block.chime', spark=True)
cham('thang_thoat', 'thang_thoat', 'Trèo thang lên mặt đất', 'tp:len_dam', when='f:tu_da_mo', sound='minecraft:block.ladder.step'); cham('len_dam', 'len_dam', 'Trèo xuống phòng khám của Elena', 'tp:thang_thoat', when='f:cong_xong', sound='minecraft:block.ladder.step')
for i in (1, 2, 3): cham(f'dap_{i}', f'dap_{i}', ('Rót một nấc: trái sang giữa', 'Rót một nấc: giữa sang phải', 'Rót một nấc: phải sang trái')[i-1], f'dam:{i}', when='f:hop_dap_mo !f:dap_xong')
for i in (1, 2, 3, 4): cham(f'tuong_{i}', f'tuong_{i}', 'Xoay cặp tượng kỵ sĩ (cặp kề bên xoay theo)', f'flip:tuong-{i}-4', when='f:ham_mo !f:tuong_xong')
cham('ve_lai', 'tru_an', 'Chạm vào Trụ Ấn lần nữa', 'set:ve_fight heal:0', when='f:ve_goi !f:ve_fight !f:ve_down'); cham('cua_an', 'cua_an', 'Đẩy cửa ấn', 'sub:Cửa_không_có_tay_nắm._Trên_đá_khắc:_kẻ_nào_quay_lưng_thì_không_được_vào.', when='!f:tuong_xong'); cham('cot_trang', 'cot_trang', 'Áp tay vào cột đá trắng', 'sub:Cột_rung_rất_khẽ,_như_có_gì_đang_chảy_đi.', when='!f:seal_1'); cham('bao_cat', 'bao_cat', 'Xem bờ bao cát', 'sub:Bao_cát_xếp_ba_lớp._Nước_vẫn_rỉ_qua_chân.', when='!f:dap_xong')
cham('cua_sat', 'cua_sat', 'Xem hai cánh cửa sắt', 'sub:Cửa_đặc,_dày_bốn_tấc,_không_có_lỗ_thông_khí._Đúc_dở_rồi_bỏ.')
del USE['truc_dap'], USE['hai_kiem']; cham('hai_kiem', 'hai_kiem', 'Xem hai thanh kiếm gỉ', 'sub:Hai_thanh_kiếm_cắm_chéo_vào_nhau._Trên_chuôi_khắc_năm_388_và_vết_răng_sói.', when='!ao_choang:3')

# ---------------------------------------------------------------- quái, khí độc, cửa hàng
nhom('enc_cong_a', 8, 'crawler*3', spread=7, days=4, when='chau_3', near=26); nhom('enc_cong_b', 8, 'crawler*3', spread=5, days=4, when='cong_mo', near=22); nhom('enc_kho', 9, 'cultist*5', spread=5, days=0, when='chau_4', near=22); nhom('enc_dietlai', 9, 'reweaver*4', spread=4, days=0, when='nap_ham_mo', near=16)
nhom('enc_thach_ve', 12, 'guardian*1', spread=0, days=0, when='ve_fight', flag='ve_down', near=36)
nhom('enc_thoc1', 5, 'deserter*3', at='enc_thoc', spread=7, days=0, when='thoc_1', flag='thoc_2', near=40); nhom('enc_thoc2', 5, 'deserter*2', 'deserter_archer*2', at='enc_thoc', spread=9, days=0, when='thoc_2', flag='thoc_3', near=40); nhom('enc_thoc3', 6, 'deserter*3', 'deserter_archer*2', at='enc_thoc', spread=9, days=0, when='thoc_3', flag='thoc_het', near=40)
nhom('enc_lonchua', 5, 'stone_boar*1', days=6, near=30); nhom('enc_coc', 9, 'mud_toad*1', days=6, near=30); nhom('enc_huouchua', 6, 'thorn_stag*1', days=6, near=30); nhom('enc_ung', 11, 'iron_hawk*1', days=6, near=32)
hz = json.dumps([dict(at='khi_1', size=[8, 5, 9], when='!chau_3', warn='Khí độc! Lao tới chậu dầu trong hốc tường và châm lửa.'), dict(at='khi_2', size=[11, 5, 11], when='cong_mo !chau_4', warn='Khí độc! Chậu dầu cuối nằm giữa bể lắng.')], ensure_ascii=False); open(OUT+'/hazards.json', 'w').write(hz)
shop('elara_2', 'Tủ thuốc Elara, ngăn trên', willow_tonic=16, elena_tonic=34); shop('oda_re', 'Sạp nông sản của Oda', tilda_bread=2, apple_tart=5)
TRADE['buys'].update({'vaeloria:'+k: v for k, v in dict(stone_back=60, mist_sac=80, iron_feather=110, thorn_antler=60, guardian_core=200).items()})
TRADE['recipes'][:] = [r for r in TRADE['recipes'] if 'whitestone' not in r['item']]
recipe('whitestone_sword', 160, when='xuong_mo', whitestone_ingot=6, thorn_antler=1, iron_feather=1); recipe('whitestone_plate', 200, when='xuong_mo', whitestone_ingot=8, stone_back=1, crawler_shell=8); recipe('elena_tonic*6' if 0 else 'elena_tonic', 10, when='vuon_xanh', mist_sac=1)

# ---------------------------------------------------------------- lời vu vơ theo thay đổi
for l_ in list(CHAT['pairs']):
    if l_['a'].startswith('Ba cái cối vẫn đứng im'): l_['when'] = '!coi_quay'
doi('Cối kêu suốt đêm, ngủ không được.', 'Ba tháng im ru bác cũng than ngủ không được.', when='coi_quay', town='Đồng Vàng'); doi('Bánh có hai đồng thôi á?', 'Bột đầy kho, không bán thì để mọt nó ăn à.', when='thoc_xong', town='Đồng Vàng'); doi('Nước tới bậc thứ ba rồi.', 'Hôm qua mới bậc thứ hai. Dọn hàng lên lầu thôi.', when='!dap_xong', town='Bến Liễu'); doi('Kè khô rồi, ra mà xem!', 'Khô thật! Thấy lại cả viên gạch tôi làm vỡ năm ngoái.', when='dap_xong', town='Bến Liễu')
doi('Đêm qua Sảnh Trắng rung ầm ầm.', 'Nghe bảo sửa sàn. Sửa gì mà chuông tự kêu.', when='seal_1', town='Bạch Thành'); doi('Chân tường mọc cỏ rồi, thấy chưa?', 'Bốn mươi tuổi đầu tôi mới thấy lần đầu.', when='seal_1', town='Bạch Thành'); doi('Suối ấm lên rồi, thò tay thử đi.', 'Ấm thật. Như có ai nhóm bếp dưới đó.', when='seal_1', town=SOL); doi('Xưởng Đúc có khói lại rồi!', 'Phơi đồ đừng phơi phía đó nữa nhé.', when='xuong_mo', town='Bạch Thành')
mot('Bước nhẹ… vết này mới, còn ướt.', 'Gió đổi. Nó ở phía dưới gió.', who='kaelen'); chao('Giày cậu kể chuyện nhiều hơn miệng cậu đấy.', who='kaelen')

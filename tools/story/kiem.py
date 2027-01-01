# Nghề Kiếm Sĩ: người lính không tên ở Trại Lính Đào Ngũ dạy trường kiếm và liễu kiếm. Chạy bên trong story.py, sau mage.py.
# Lời ở đây viết theo tools/loi-thoai/huong-dan.md: ngắn, đời thường. Câu cũ của người khác thì không đụng; lựa chọn mới chỉ thêm ở cuối.
quest('duong_kiem', 'Cầm Kiếm Cho Ra Hồn', 'cuu_binh', 'Người lính trong lều bản đồ ở Trại Lính Đào Ngũ chịu dạy kiếm. Anh ta chê cách cầm kiếm của bạn trước đã.', [
 st('cut', 'left', 'Bấm chuột trái rồi vẩy chuột sang trái', 2),
 st('cut', 'down', 'Bấm chuột trái rồi vẩy chuột xuống dưới', 2),
 st('cut', 'thrust', 'Bấm chuột trái và giữ yên chuột để đâm', 2),
 st('talk', 'cuu_binh', 'Quay lại chỗ người lính'),
 st('turn', 'any', 'Bấm chuột phải, vẩy về phía đòn tới để đỡ', 2, at='xe_gach'),
 st('clear', 'enc_duong_kiem', 'Hạ hết bọn cướp', at='xe_gach'),
 st('talk', 'cuu_binh', 'Nói chuyện với người lính')], level=2, requires=['sang'], xp=120, copper=30)
ENC['enc_duong_kiem'] = dict(at='xe_gach', spread=5, level=3, mobs=['deserter*2'], days=0, near=30, quest='duong_kiem:4-5')
_MUON = o('Tôi mất kiếm rồi.', act='lend:apprentice_sword')
truoc('cuu_binh',
 kiem_a=('can:duong_kiem !bong_lua:3', 'Cậu cầm kiếm kiểu đó thì chém được mỗi cỏ thôi.\n\nAi dạy cậu đấy?', o('Chưa ai dạy.', '_kiem_thu'), o('Kệ tôi.')),
 _kiem_thu=(None, 'Thế thì vung thử tôi xem. Sang trái, bổ xuống, rồi đâm.\n\nBấm chuột trái xong vẩy tay về bên muốn chém. Giữ yên là đâm.', o('Được.', act='accept:duong_kiem lend:apprentice_sword'), o('Để sau.')),
 kiem_b=('duong_kiem:0-2', 'Cứ vung đi, tôi đang xem.\n\nĐừng vội. Chờ kiếm về hết đà rồi chém tiếp thì đỡ mệt.', _MUON, o('Ừ.')),
 kiem_c=('duong_kiem:3', 'Tạm được. Giờ tới đỡ.\n\nNó giơ kiếm bên nào thì cậu bấm chuột phải rồi vẩy về bên đó. Đỡ trúng là nó chới với, chém thoải mái.\n\nMà có người để thử đây. Bọn cướp lại mò tới lấy thóc.', o('Để tôi.', act='next:duong_kiem')),
 kiem_d=('duong_kiem:4-5', 'Chỗ xe gạch ấy. Nhìn tay nó, đừng nhìn mặt.', _MUON, o('Ừ.')),
 kiem_e=('duong_kiem:6', 'Khá hơn tôi tưởng.\n\nCậu định sống bằng nghề này hay học cho biết?', o('Tôi theo nghề kiếm.', '_kiem_chinh'), o('Học cho biết thôi.', '_kiem_phu')),
 _kiem_chinh=(None, 'Vậy nhớ cái này đã: trái, phải, bổ xuống. Ba nhát liền nhau, nhát cuối đau nhất.\n\nCòn lại thì gặp ai đánh hay, đỡ trúng chiêu đó ba lần là cậu học được. Tôi cũng học kiểu đấy.', o('Nhớ rồi.', act='next:duong_kiem job:kiem_si art:tam_lien_tram')),
 _kiem_phu=(None, 'Cũng được. Học một chiêu thôi vậy: trái, phải, bổ xuống.\n\nĐổi ý thì quay lại.', o('Cảm ơn anh.', act='next:duong_kiem side:kiem_si art:tam_lien_tram')),
 _kiem_day=(None, 'Hỏi lẹ đi, nồi canh sắp cạn.\n\nLiễu kiếm thì phải có cây liễu kiếm trong tay mới tập được. Lò rèn dưới làng đánh được cho cậu.',
  o('Trường kiếm: Phá Thủ', '_kiem_pha', when='!a:pha_thu'), o('Liễu kiếm: Liễu Rủ', '_kiem_ru', when='!a:lieu_ru'), o('Liễu kiếm: Lùi Bóng', '_kiem_lui', when='!a:lui_bong'), o('Mấy chiêu khác thì học ở đâu?', '_kiem_pho'), o('Thôi.')),
 _kiem_pha=(None, 'Bổ xuống hai nhát cho nó giơ tay lên đỡ. Rồi đâm vào giữa.', o('Hiểu rồi.', '_kiem_day', act='art:pha_thu')),
 _kiem_ru=(None, 'Né sang trái, đâm hai nhát liền. Chân chưa dừng thì tay phải ra rồi.', o('Hiểu rồi.', '_kiem_day', act='art:lieu_ru')),
 _kiem_lui=(None, 'Nó lao tới thì né lùi, hất lên rồi đâm. Nó tự chạy vào mũi kiếm cậu.', o('Hiểu rồi.', '_kiem_day', act='art:lui_bong')),
 _kiem_pho=(None, 'Người đời trước hay khắc thế kiếm lên đá. Mộ kỵ sĩ trong rừng phong có một hình. Mấy tháp canh cũ cũng có.\n\nHình mòn hết thứ tự rồi, cậu phải tự chém thử.', o('Để tôi đi tìm.', '_kiem_day')),
 _kiem_la=(None, 'Của lính nước khác bỏ lại. Cầm thử trong trại thì được, ra cổng là phải trả.\n\nCây nào?', o('Kiếm rút vỏ', act='yard:yard_drawblade'), o('Song kiếm', act='yard:yard_twins'), o('Đại kiếm', act='yard:yard_greatsword'), o('Cho tôi một người tập cùng.', act='spar:deserter', when='p:yard'), o('Trả anh này.', act='yard:', when='p:yard'), o('Thôi.')))
D['cuu_binh']['idle']['options'] += [o('Dạy tôi thêm chiêu đi.', '_kiem_day', when='duong_kiem+'), o('Mấy cây kiếm lạ kia là của ai?', '_kiem_la', when='duong_kiem+'), o('Tôi muốn theo hẳn nghề kiếm.', act='job:kiem_si art:tam_lien_tram', when='duong_kiem+ !job:kiem_si'), o('Cho tôi mượn cây kiếm tập.', act='lend:apprentice_sword', when='duong_kiem+')]
_K = 'job:kiem_si|side:kiem_si'
recipe('willow_rapier', 80, job=_K, solbrook_iron=4, reed_fiber=4, maple_resin=2); recipe('whitestone_rapier', 240, job=_K, when='xuong_mo', whitestone_ingot=5, iron_feather=1)
recipe('whetstone', 6, reed_fiber=1)
# kiếm phổ: hình khắc chỉ có tư thế, thứ tự phải tự chém thử
def pho(art, at, place, text):
    doc('pho_'+art, 'Hình khắc trên đá', 'bia', place, text); cham('pho_'+art, at, 'Xem hình khắc cầm kiếm', f'doc:pho_{art} flag:pho:{art}', spark=True)
pho('to_lieu', 'phong_trang', 'Gốc Phong Trắng', 'Ba hình người cầm liễu kiếm, khắc nông.\n\nMột hình đâm. Một hình cứa sang trái. Một hình đang né sang phải.\n\nCó vòng khuyết ở chỗ cái khiên: lưỡi kiếm uốn qua nó.')
pho('mua_bui', 'mo_co', 'Mộ Cổ Kỵ Sĩ Đời Đầu', 'Một kỵ sĩ cầm liễu kiếm lao tới trước.\n\nBên cạnh có hai hình đâm giống hệt nhau và sáu chấm nhỏ.')
pho('canh_cong', 'thap_canh', 'Tháp Canh Đổ', 'Khắc bằng mũi dao lên gạch, nét vội.\n\nMột hình hất lên. Một hình cứa sang phải. Một hình né sang trái.\n\nDưới chân là một thanh kiếm rơi.')
pho('gio_luon', 'chan_cot', 'Chân Tổ Đại Bàng Đá', 'Ba hình người, xen giữa là hai kẻ địch.\n\nMột hình đâm, một hình né sang phải, một hình cứa sang trái.')
pho('ran_nuoc', 'bl_quay', 'Bến Liễu, bờ kè', 'Khắc dưới mép kè, nước lên là ngập.\n\nMột hình cứa phải, một hình cứa trái, một hình lao tới trước. Kẻ địch bị quấn mất cổ tay.')
pho('diem_mach', 'xom_hoang', 'Xóm Bỏ Hoang', 'Khắc trên cột nhà.\n\nMột hình đâm, một hình né lùi, một hình bổ xuống. Kẻ địch đứng im như tượng.')
pho('hoi_phong', 'thap_dinh', 'Đỉnh Tháp Canh Đổ', 'Ba nhát ngang của trường kiếm, khắc thành một vòng tròn.\n\nHai nhát sang trái, một nhát sang phải.')
pho('ha_son', 'mo_da', 'Mỏ Đá Trắng', 'Thợ đá khắc chơi lúc nghỉ trưa.\n\nMột hình hất lên, một hình bổ xuống, một hình chém sang phải. Người trong hình đang ở trên không.')

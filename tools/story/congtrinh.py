# Ngoại Thành và các chỗ dừng dọc đường: hàng quán, ba hội, đấu trường, ngục, học viện, nhà hát, trạm xe, tiền đồn.
# Chạy bên trong story.py, sau mọi file khác. Lời viết theo tools/loi-thoai/huong-dan.md: ngắn, đời thường. Dịch vụ do gói Java city lo.
def ke(ten, moc, dx, dz):
    """Mốc mới nằm cạnh một mốc có sẵn, để điểm chạm không trùng chỗ người đứng. Tính theo tọa độ trong game."""
    a = an[moc]; an[ten] = MOC[ten] = [a[0]+dx, a[1], a[2]+dz, a[3] if len(a) > 3 else 0]
ke('yen_xe', 'phu_xe', -3, -1); ke('giay_covat', 'che_covat', -2, -1); ke('ong_ban_do', 'thu_thu_hv', -2, -1); ke('cho_ao_tro', 'doc_cong', -3, 1); ke('xe_muoi', 'san_1', -2, 3)
SQUARE['nt'] = ('nt_quang', 'khach_maohiem')
# ---------------------------------------------------------------- người đứng yên một chỗ
for k_, at_, pose_ in (('tu_a', 'buong_2b', 'sit'), ('tu_b', 'buong_3n', 'folded'), ('hanae', 'su_gia', 'folded'), ('linh_ham', 'linh_ham', 'guard'), ('so_dau', 'so_dau', 'read'), ('rowena', 'giam_dau', 'hips'), ('hobb', 'tram_truong', 'folded'), ('tarn', 'hoi_maohiem', 'folded'), ('ottilie', 'bang_gui', 'read')):
    NPC[k_]['stations'] = [S(at_, pose_)]
npc('ivo', 'Ivo', 'Kế toán', [S('khach_thuongnhan', 'folded', 'ivo_thoat'), S('buong_2n', 'sit')], skin='jonas', voice='rieng')
for i_, (k_, ten_, sk_, nu_, chao_, hoi_, dap_) in enumerate((
 ('td_1', 'Hạ sĩ Renn', 'linh_nt1', 0, 'Từ đây về Cổng Bắc đi thêm một quãng nữa. Trời tối thì ngủ lại.', 'Ở đây có yên không?', 'Ban ngày thì yên. Ban đêm thì tôi không ngủ nên không biết.'),
 ('td_2', 'Hạ sĩ Ada', 'linh_nt2', 1, 'Trên kia là Đèo Sương. Mây thấp thế này thì đừng rời đường.', 'Chị gác một mình à?', 'Có hai người. Người kia đang ngủ, hoặc giả vờ.'),
 ('td_3', 'Hạ sĩ Knut', 'linh_gb1', 0, 'Lúa bên kia cao quá, cướp nấp trong đó tôi không thấy.', 'Sao không cắt bớt?', 'Anh thử nói câu đó với bà Thea đi.'),
 ('td_4', 'Hạ sĩ Vera', 'linh_gb2', 1, 'Gió ở đây thổi bay mất hai cái lều rồi. Cái này là cái thứ ba.', 'Trên kia có gì?', 'Cối gió, tháp đổ, với bọn cướp ở vách đá.'))):
    npc(k_+'_linh', ten_, 'Trưởng tiền đồn', [S(k_+'_linh', 'guard', hand='minecraft:iron_sword')], slim=bool(nu_), skin=sk_, voice='linh'); chat(k_+'_linh', chao_, hoi_, dap_, o('Xin ít đồ ăn.', act='shop:tien_don'))
npc('pd_chi_huy', 'Đại úy Torvald', 'Chỉ huy Pháo Đài Gió Mòn', [S('phao_dai', 'folded')], skin='roderic', voice='linh'); npc('pd_linh1', 'Lính pháo đài', None, [S('phao_dai_linh1', 'guard', hand='minecraft:iron_sword')], skin='cadoc', voice='linh'); npc('pd_linh2', 'Lính pháo đài', None, [S('phao_dai_linh2', 'guard', hand='minecraft:iron_sword')], skin='osric', voice='linh')
npc('pd_bep', 'Lính nấu bếp', None, [S('phao_dai_bep', 'work')], skin='gaston', voice='linh')
chat('pd_linh1', 'Đèo Cát khóa rồi. Tới đây là hết đường.', 'Bao giờ mở?', 'Khi nào lệnh xuống. Lệnh đi bộ nên lâu.'); chat('pd_linh2', 'Cát bay vào giày suốt. Mà đây còn chưa phải sa mạc.', 'Sao không đổi ca?', 'Đổi rồi. Đây là ca tốt.'); chat('pd_bep', 'Cháo đặc đứng được cái thìa. Ăn không?', 'Trong đó có gì?', 'Đừng hỏi. Ăn đi.', o('Mua đồ ăn.', act='shop:tien_don'))
for k_, ten_, sk_, nu_, chao_, hoi_, dap_ in (('qn_1', 'Marta', 'runa', 1, 'Vào đi, cửa kẹt thì đẩy bằng vai. Súp còn nóng.', 'Quán này tên gì?', 'Quán Nửa Đường. Nửa đường tới đâu thì tùy anh đi hướng nào.'), ('qn_2', 'Ruben', 'sander', 0, 'Khách lên kinh đô hả? Ăn ở đây đi, trên đó đắt gấp đôi.', 'Có tin gì mới không?', 'Dân đổ về Ngoại Thành đông lắm. Ruộng trắng thì người ta đi thôi.')):
    npc(k_+'_chu', ten_, 'Chủ quán nghỉ', [S(k_+'_innkeeper', 'hips')], slim=bool(nu_), skin=sk_); chat(k_+'_chu', chao_, hoi_, dap_, o('Mua bán', act='shop:quan_nghi'), o('Thuê phòng tới sáng (12 đồng)', act='rest:12', when='gold:12'))
npc('tho_san_a', 'Brida', 'Thợ săn', [S('qn_1_cho', 'folded', t=(12000, 24000)), S('san_1', 'work')], slim=True, skin='greta'); chat('tho_san_a', 'Nói nhỏ thôi. Bầy lợn rừng vừa ăn phía dưới.', 'Chị săn ở đây lâu chưa?', 'Ba mùa. Chòi kia tôi dựng, leo lên mà ngồi.')

# ---------------------------------------------------------------- hàng quán
shop('giap', 'Giáp trụ nhà Halden', apprentice_garb=45, solbrook_mail=190)
shop('vukhi', 'Vũ khí của Joska', apprentice_sword=30, solbrook_blade=150, willow_rapier=190, hunter_shortbow=170, solbrook_longbow=195, solbrook_staff=200, whetstone=9, **{'minecraft:arrow*8': 7})
shop('thuoc', 'Thảo dược của Mirel', willow_tonic=17, **{'minecraft:honey_bottle': 9, 'minecraft:milk_bucket': 8})
shop('daquy', 'Đá quý của Anwar', whitestone_ingot=30, **{'minecraft:amethyst_shard': 10, 'minecraft:lapis_lazuli': 6, 'minecraft:emerald': 34, 'minecraft:quartz': 7})
shop('hiem', 'Nguyên liệu của Tobin', solbrook_iron=11, maple_resin=11, reed_fiber=4, crawler_shell=10, boar_tusk=8, moss_bone=10)
shop('xa', 'Hàng phương xa', **{'minecraft:spyglass': 42, 'minecraft:compass': 20, 'minecraft:lantern': 6, 'minecraft:firework_rocket*3': 12, 'minecraft:glow_berries*4': 9})
shop('tien_don', 'Kho tiền đồn', tilda_bread=5, hunter_stew=13, willow_tonic=20, **{'minecraft:torch*4': 4, 'minecraft:arrow*8': 8})
shop('quan_nghi', 'Bếp quán nghỉ', hunter_stew=12, tilda_bread=4, apple_tart=9, willow_tonic=19)

# ---------------------------------------------------------------- ba hội: bảng việc mỗi ngày
def viec(ten, note, type, target, count, copper, points, level=1, rank=1): return dict(name=ten, note=note, type=type, target=target, count=count, copper=copper, points=points, level=level, rank=rank)
GUILD = dict(
 maohiem=dict(name='Hội Mạo Hiểm', ranks=['Người ngoài', 'Tập sự', 'Hạng Đồng', 'Hạng Bạc', 'Hạng Vàng'], jobs=dict(
  lon=viec('Lợn rừng phá ruộng', 'Hạ 5 con lợn rừng, ở đâu cũng được.', 'kill', 'boar', 5, 26, 3), lon2=viec('Cả bầy lợn rừng', 'Nhà nông mất hai luống khoai. Hạ 9 con.', 'kill', 'boar', 9, 46, 5, 3),
  cuop=viec('Cướp đường', 'Hạ 4 tên lính đào ngũ đi cướp.', 'kill', 'deserter|deserter_archer', 4, 30, 4, 2), cuop2=viec('Ổ cướp', 'Hạ 8 tên. Bọn bắn cung cũng tính.', 'kill', 'deserter|deserter_archer', 8, 58, 7, 5, 2),
  soi=viec('Sói gần làng', 'Hạ 5 con sói trong Rừng Phong.', 'kill', 'wolf', 5, 40, 5, 4), dia=viec('Đỉa ở bến', 'Hạ 6 con đỉa bùn.', 'kill', 'crawler', 6, 48, 5, 4), dia2=viec('Dọn Đầm Sậy', 'Hạ 10 con đỉa bùn cho dân cắt sậy vào được.', 'kill', 'crawler', 10, 78, 8, 7, 2),
  tro=viec('Áo tro lảng vảng', 'Hạ 4 tên tuần tra áo tro.', 'kill', 'cultist', 4, 52, 6, 6, 2), to=viec('Con to nhất', 'Hạ một con thú chúa bất kỳ.', 'kill', 'stone_boar|thorn_stag|mud_toad|iron_hawk', 1, 95, 12, 7, 3), tim=viec('Người áo tím', 'Hạ 3 tên Dệt Lại. Đừng hỏi ai trả tiền.', 'kill', 'reweaver', 3, 85, 11, 9, 3))),
 thuongnhan=dict(name='Hội Thương Nhân', ranks=['Người ngoài', 'Học việc', 'Tay buôn', 'Chủ xe', 'Chủ kho'], jobs=dict(
  banh=viec('Bánh cho trạm xe', 'Nộp 6 ổ bánh mì.', 'bring', 'vaeloria:tilda_bread', 6, 34, 3), sup=viec('Bữa tối cho lính gác', 'Nộp 4 phần món hầm.', 'bring', 'vaeloria:hunter_stew', 4, 62, 4), tao=viec('Tiệc nhỏ ở phố Đông', 'Nộp 4 bánh táo.', 'bring', 'vaeloria:apple_tart', 4, 46, 4),
  soi=viec('Sợi sậy', 'Nộp 10 bó sợi sậy.', 'bring', 'vaeloria:reed_fiber', 10, 36, 4, 2), nhua=viec('Nhựa phong', 'Nộp 6 cục nhựa phong.', 'bring', 'vaeloria:maple_resin', 6, 56, 5, 4), nanh=viec('Nanh lợn rừng', 'Nộp 8 chiếc nanh. Người ta mua về treo cửa.', 'bring', 'vaeloria:boar_tusk', 8, 50, 5, 2),
  thuoc=viec('Thuốc cho quán nghỉ', 'Nộp 5 lọ thuốc liễu.', 'bring', 'vaeloria:willow_tonic', 5, 108, 7, 4, 2), vai=viec('Vải xám', 'Nộp 6 mảnh vải xám. Khách không nói để làm gì.', 'bring', 'vaeloria:grey_cloth', 6, 52, 7, 6, 2), gac=viec('Gạc gai', 'Một chiếc gạc hươu còn nguyên.', 'bring', 'vaeloria:thorn_antler', 1, 92, 11, 7, 3))),
 thoren=dict(name='Hội Thợ Rèn', ranks=['Người ngoài', 'Kéo bễ', 'Thợ phụ', 'Thợ chính', 'Thợ cả'], jobs=dict(
  sat=viec('Sắt cho lò', 'Nộp 8 thỏi sắt Solbrook.', 'bring', 'vaeloria:solbrook_iron', 8, 72, 4), sat2=viec('Sắt cho Cổng Bắc', 'Nộp 14 thỏi sắt Solbrook.', 'bring', 'vaeloria:solbrook_iron', 14, 130, 7, 4, 2), than=viec('Than', 'Nộp 16 cục than.', 'bring', 'minecraft:coal', 16, 34, 3),
  vo=viec('Vỏ cứng', 'Nộp 8 mảnh vỏ đỉa để lót giáp.', 'bring', 'vaeloria:crawler_shell', 8, 60, 5, 4), xuong=viec('Xương rêu', 'Nộp 6 khúc xương rêu, nghiền làm khuôn.', 'bring', 'vaeloria:moss_bone', 6, 46, 5, 4), trang=viec('Đá trắng đã luyện', 'Nộp 4 thỏi đá trắng.', 'bring', 'vaeloria:whitestone_ingot', 4, 82, 8, 7, 2),
  dong=viec('Đồng thô', 'Nộp 12 cục đồng thô.', 'bring', 'minecraft:raw_copper', 12, 38, 4, 2), lung=viec('Lưng đá', 'Một tấm lưng lợn đá cuội.', 'bring', 'vaeloria:stone_back', 1, 90, 11, 6, 3))))
# ---------------------------------------------------------------- sàn đấu giá: món, giá gõ đầu, mức khách quen thấy đáng, một dòng kể
AUCTION = [dict(item=i if ':' in i else 'vaeloria:'+i, start=a, worth=b, note=n) for i, a, b, n in (
 ('whitestone_ingot*3', 40, 78, 'Lấy từ mái một nhà thờ sập.'), ('iron_feather', 60, 128, 'Người bán không nói ai nhổ.'), ('thorn_antler', 40, 84, 'Treo trong quán rượu mười năm.'), ('stone_back', 38, 82, 'Nặng. Người mua tự khiêng.'), ('mist_sac', 50, 104, 'Đừng bóp.'),
 ('elena_tonic*3', 45, 98, 'Nhãn viết tay, chữ rất đẹp.'), ('solbrook_mail', 80, 168, 'Chủ cũ bỏ lính, bỏ luôn giáp.'), ('whitestone_shortbow', 130, 300, 'Chưa ai bắn.'), ('whitestone_rapier', 130, 300, 'Đồ thừa của một đám cưới hụt.'), ('whitestone_sword', 150, 330, 'Khắc tên người khác ở chuôi.'),
 ('solbrook_iron*10', 45, 92, 'Cả thùng, không tách lẻ.'), ('maple_resin*8', 34, 70, 'Mùa này hiếm.'), ('willow_tonic*5', 45, 82, 'Hạn còn tới mùa đông.'), ('minecraft:spyglass', 20, 48, 'Của một lính gác tháp đã nghỉ.'), ('minecraft:saddle', 15, 40, 'Ngồi hơi lệch trái.'))]

# ---------------------------------------------------------------- hội: gia nhập và thử lên hạng
def quay_hoi(who, g, ten, moi, vao, *cu):
    """Nút của người ở quầy hội: mời vào, rồi mở bảng việc."""
    truoc(who, hoi_moi=(f'!p:{g}_1', moi, o('Cho tôi vào hội.', act=vao, to='_hoi_vao'), o('Để tôi nghĩ đã.')),
      _hoi_vao=(None, 'Xong. Tên ghi rồi, sai chính tả thì chịu.\n\nBảng ở kia, mỗi sáng thay việc. Nhận ba việc một lúc là cùng. Làm xong mang về đây.', o('Xem bảng việc.', act='hoi:'+g), o('Được.')))
    for k in ('idle', '_more'): D[who][k].setdefault('options', []).insert(0, o('Xem bảng việc.', act='hoi:'+g, when=f'p:{g}_1'))
quay_hoi('tarn', 'maohiem', 'Hội Mạo Hiểm', 'Người mới à? Vào hội không mất tiền. Ra hội thì thường mất một ngón tay.\n\nKý tên đây.', 'hang:maohiem:1 accept:vao_hoi')
D['tarn']['idle']['options'].insert(0, o('Việc đầu tiên tôi nên làm gì?', act='accept:vao_hoi', when='p:maohiem_1 can:vao_hoi'))
quay_hoi('merrow', 'thuongnhan', 'Hội Thương Nhân', 'Cậu biết đếm không? Biết thì vào hội được rồi.\n\nChúng tôi cần người mang hàng tới nơi, đúng số, đúng ngày.', 'hang:thuongnhan:1')
quay_hoi('hesk', 'thoren', 'Hội Thợ Rèn', 'Hội này không cần cậu rèn giỏi. Cần cậu mang được sắt về.\n\nVào thì ký, không thì tránh ra, tro đang bay.', 'hang:thoren:1')
quest('vao_hoi', 'Tờ Giấy Trên Bảng', 'tarn', 'Hội Mạo Hiểm nhận bạn rồi. Giờ phải làm xong một việc trên bảng.', [
 st('guild', 'maohiem', 'Nhận một việc trên bảng của hội, làm xong thì về nộp', at='hoi_maohiem'), st('talk', 'ysolt', 'Lên lầu gặp trưởng hội')], level=2, xp=130, copper=30)
truoc('ysolt', vh=('vao_hoi:1', 'Việc đầu tiên mà về đủ tay chân là tốt.\n\nĐủ điểm thì xuống hỏi Tarn bài thử lên hạng. Hạng cao thì việc nặng hơn, tiền cũng nặng hơn.', o('Cảm ơn bà.', act='next:vao_hoi danh:4')))
# Mạo Hiểm
quest('mh_2', 'Cuốn Sổ Việc Bị Cướp', 'tarn', 'Bọn cướp lấy mất sổ ghi công của hội. Chúng đang nghỉ ở Xóm Bỏ Hoang.', [
 st('clear', 'enc_mh2', 'Tới Xóm Bỏ Hoang, hạ bọn cướp', at='xom_hoang'), st('use', 'xom_hoang', 'Tìm cuốn sổ trong xóm', prompt='Nhặt cuốn sổ dính bùn'), st('talk', 'tarn', 'Mang sổ về cho Tarn')], level=4, xp=260, copper=70)
quest('mh_3', 'Đèn Trong Mỏ Đá', 'tarn', 'Thợ đá thấy có đèn trong mỏ lúc nửa đêm. Không phải đèn của họ.', [
 st('talk', 'tho_da_b', 'Hỏi chị đốc công ở Mỏ Đá Trắng'), st('clear', 'enc_mh3', 'Hạ nhóm áo tro trong mỏ', at='mo_da'), st('use', 'cho_ao_tro', 'Xem thứ họ để lại', prompt='Xem tấm bản đồ đường hầm'), st('talk', 'tarn', 'Báo cho Tarn')], level=8, xp=420, copper=140)
quest('mh_4', 'Mười Hai Lượt', 'ysolt', 'Hạng Vàng chỉ có một bài thử: trụ đủ mười hai lượt ở Sân Sinh Tồn của Đấu Trường. Cộng dồn cũng được.', [
 st('survive', 'any', 'Trụ cộng lại đủ 12 lượt ở Sân Sinh Tồn', 12, at='giam_dau'), st('talk', 'ysolt', 'Lên gặp Ysolt')], level=10, xp=700, copper=260)
# Thương Nhân
quest('tn_2', 'Ba Chữ Ký', 'merrow', 'Muốn mở đường hàng mới thì phải có chữ ký của người bán ở hai nơi.', [
 st('talk', 'oda', 'Xin chữ ký của Oda ở chợ Đồng Vàng'), st('talk', 'pella', 'Xin chữ ký của Pella ở chợ Bến Liễu'), st('talk', 'merrow', 'Mang giấy về cho Merrow')], level=3, xp=240, copper=80)
quest('tn_3', 'Xe Hàng Ở Quán Nửa Đường', 'merrow', 'Xe chở muối không về tới nơi. Người đánh xe đang ngồi ở Quán Nửa Đường.', [
 st('talk', 'qn_1_chu', 'Hỏi chủ Quán Nửa Đường'), st('clear', 'enc_tn3', 'Lấy lại xe hàng ở bãi săn gần quán', at='san_1'), st('use', 'xe_muoi', 'Kiểm lại bao muối', prompt='Đếm bao muối'), st('talk', 'merrow', 'Báo cho Merrow')], level=6, xp=380, copper=150)
quest('tn_4', 'Mua Rẻ, Bán Đúng', 'merrow', 'Chủ kho phải mua được đá trắng với giá tốt, ở chợ, ở sàn đấu giá hay đâu cũng được.', [
 st('collect', 'whitestone_ingot', 'Gom 8 thỏi đá trắng', 8), st('talk', 'merrow', 'Nộp đá trắng cho Merrow', take=['whitestone_ingot*8'])], level=9, xp=560, copper=330)
# Thợ Rèn
_DO = '|'.join(sorted({r['item'] for r in TRADE['recipes'] if any(k in r['item'] for k in ('blade', 'mail', 'garb', 'sword', 'plate', 'rapier', 'bow', 'staff')) and 'bowstring' not in r['item']}))
quest('tr_2', 'Món Đầu Tay', 'hesk', 'Thợ phụ phải đứng lò làm ra được một món hẳn hoi.', [
 st('forge', _DO, 'Rèn một vũ khí hoặc bộ giáp ở lò bất kỳ'), st('talk', 'hesk', 'Mang cho Hesk xem')], level=3, xp=240, copper=60)
quest('tr_3', 'Ba Lần Nung Lại', 'hesk', 'Thợ chính phải biết nung lại đồ cũ mà không làm nó giòn.', [
 st('upgrade', 'any', 'Nâng nấc đồ 3 lần ở lò rèn', 3), st('talk', 'hesk', 'Nói với Hesk')], level=6, xp=380, copper=120)
quest('tr_4', 'Chữ Ký Dưới Chuôi', 'hesk', 'Thợ cả thì Dagny phải gật đầu. Bà ấy ít khi gật.', [
 st('collect', 'iron_feather', 'Tìm một chiếc Lông Cánh Sắt'), st('talk', 'dagny', 'Đưa cho Dagny ở Lò Rèn Hoàng Gia', take=['iron_feather']), st('talk', 'hesk', 'Về báo Hesk')], level=9, requires=['lua_hoang_gia'], xp=600, copper=280)
ENC['enc_mh2'] = dict(at='xom_hoang', spread=6, level=5, mobs=['deserter*3', 'deserter_archer*1'], days=0, near=34, quest='mh_2:0')
ENC['enc_mh3'] = dict(at='mo_da', spread=7, level=9, mobs=['cultist*4'], days=0, near=40, quest='mh_3:1')
ENC['enc_tn3'] = dict(at='san_1', spread=6, level=7, mobs=['deserter*3', 'deserter_archer*2'], days=0, near=36, quest='tn_3:1')
def thu(who, g, n, q, loi, nhan, *cho):
    """Bài thử lên hạng n: q là nhiệm vụ, loi là lời giao, nhan là lời khi xong."""
    last = len(Q[q]['stages'])-1
    truoc(who, **{f'thu{n}x': (f'{q}:{last}', nhan, o('Cảm ơn.', act=f'next:{q} hang:{g}:{n}')), f'thu{n}': (f'p:{g}_thu_{n} can:{q}', loi, o('Tôi nhận.', act='accept:'+q), o('Xem bảng việc.', act='hoi:'+g), o('Để sau.'))})
thu('tarn', 'maohiem', 3, 'mh_3', 'Cậu đủ điểm lên Hạng Bạc rồi. Có việc này, không dán lên bảng được.\n\nMỏ Đá Trắng ban đêm có đèn. Thợ đá thề là không phải họ.', 'Bản đồ đường hầm à? Đưa đây, tôi cất. Cậu coi như chưa thấy.\n\nHạng Bạc. Đừng khoe ở quán rượu.')
thu('tarn', 'maohiem', 2, 'mh_2', 'Đủ điểm rồi đấy. Hạng Đồng thì phải làm một việc không có tiền trên bảng.\n\nBọn cướp lấy mất sổ ghi công của hội. Nghe nói chúng ở Xóm Bỏ Hoang, gần Đầm Sậy.', 'Đúng nó rồi. Trang nợ của tôi vẫn còn nguyên, tiếc thật.\n\nHạng Đồng nhé.')
thu('ysolt', 'maohiem', 4, 'mh_4', 'Hạng Vàng chỉ có sáu người. Hai người trong đó đã nghỉ.\n\nXuống Đấu Trường, trụ mười hai lượt ở Sân Sinh Tồn. Gục thì đứng dậy làm lại, tôi cho cộng dồn.', 'Rowena cho người lên báo rồi. Mười hai lượt.\n\nVậy giờ có bảy người. Cầm lấy.')
thu('merrow', 'thuongnhan', 4, 'tn_4', 'Chủ kho thì khác tay buôn ở một chỗ: biết lúc nào nên mua.\n\nMang về cho tôi tám thỏi đá trắng. Cậu mua giá nào là việc của cậu, tôi trả một giá thôi.', 'Tám. Đếm hai lần rồi.\n\nCậu lời hay lỗ? Thôi đừng nói, nhìn mặt là biết. Từ nay cậu là chủ kho.')
thu('merrow', 'thuongnhan', 3, 'tn_3', 'Xe muối đi Bến Liễu bốn hôm rồi chưa tới. Người đánh xe thì ngồi ở Quán Nửa Đường, không dám về.\n\nCậu đi hỏi xem muối đâu.', 'Thiếu một bao. Một bao thì tính vào hao hụt.\n\nChủ xe nhé. Cậu chưa có xe thì coi như có chữ trước.')
thu('merrow', 'thuongnhan', 2, 'tn_2', 'Làm tay buôn thì phải có người chịu bán cho cậu.\n\nXin cho tôi hai chữ ký. Oda ở chợ Đồng Vàng, Pella ở chợ Bến Liễu.', 'Chữ của Pella dính vảy cá. Được, thế mới là thật.\n\nCậu là tay buôn rồi đấy.')
thu('hesk', 'thoren', 4, 'tr_4', 'Thợ cả thì tôi không tự phong được. Phải có Dagny.\n\nTìm một chiếc Lông Cánh Sắt, đưa bà ấy. Bà ấy uốn thử, không gãy là cậu đạt.', 'Dagny gật rồi à? Gật thật hay là ngủ gật?\n\nThôi, thợ cả. Búa của cậu giờ được để trên bàn này.')
thu('hesk', 'thoren', 3, 'tr_3', 'Ai cũng rèn được đồ mới. Nung lại đồ cũ mới khó.\n\nNâng nấc đồ ba lần, lò nào cũng được, rồi về đây.', 'Cạnh còn đều. Không cháy chỗ nào.\n\nThợ chính. Lên đây đứng cạnh tôi.')
thu('hesk', 'thoren', 2, 'tr_2', 'Kéo bễ đủ rồi. Giờ tự làm một món xem nào.\n\nKiếm, giáp, cung, trượng gì cũng được. Cong cũng được, miễn là cậu làm.', 'Hơi cong. Tôi nói trước rồi, cong cũng được.\n\nThợ phụ nhé.')
for k_, q_, loi_, cau_ in (('tho_da_b', 'mh_3:0', 'Đèn hả? Ừ, ba đêm nay. Đi thành hàng, áo xám.\n\nThợ tôi không ai đi thành hàng cả.', 'Để tôi vào xem.'), ('oda', 'tn_2:0', 'Merrow hả? Ông ta còn nợ tôi hai rổ cải. Thôi, tôi ký, mà ghi cả hai rổ cải vào đây.', 'Tôi ghi rồi.'), ('pella', 'tn_2:1', 'Ký vào đâu? Chỗ này à? Xin lỗi, tay tôi đang mổ cá.', 'Không sao.'),
                          ('qn_1_chu', 'tn_3:0', 'Anh đánh xe ngồi góc kia, uống ba ngày rồi. Anh ấy bảo bọn cướp kéo xe vào bãi săn, ngay phía dưới.', 'Tôi đi lấy về.'), ('dagny', 'tr_4:1', 'Hừm. Cong được. Bật lại được. Không nứt.\n\nVề bảo Hesk là tôi gật.', 'Cảm ơn bà.')):
    truoc(k_, **{'ct_'+q_.split(':')[0]: (q_, loi_, o(cau_, act='next:'+q_.split(':')[0]))})

# ---------------------------------------------------------------- Đấu Trường Đá Trắng
quest('vao_san', 'Ghi Tên Vào Sổ Đấu', 'rowena', 'Rowena ở cửa Đấu Trường cho người mới đấu thử. Ba lượt, hạ hết là thắng.', [
 st('cup', '1|2|3|4', 'Ghi tên với Rowena, thắng một giải đấu', at='giam_dau'), st('talk', 'rowena', 'Nói chuyện với Rowena')], level=3, xp=180, copper=40)
_DAU = [o('Giải Người Mới, cấp 3 (10 đồng)', act='dau:1', when='gold:10'), o('Giải Đồng, cấp 6 (25 đồng)', act='dau:2', when='gold:25 p:giai_1'), o('Giải Bạc, cấp 9 (50 đồng)', act='dau:3', when='gold:50 p:giai_2'), o('Giải Vàng, cấp 12 (90 đồng)', act='dau:4', when='gold:90 p:giai_3'), o('Sân Sinh Tồn (không mất tiền)', act='dau:0', when='p:giai_1'), o('Thôi, để sau.')]
truoc('rowena', dau_x=('vao_san:1', 'Tốt. Khán giả chưa ai bỏ về, thế là hay rồi.\n\nThắng giải nào thì mở giải kế. Mỗi ngày mỗi giải chỉ trả đủ tiền một lần thôi, tôi không có mỏ vàng.', o('Hiểu rồi.', act='next:vao_san danh:4')), dau_a=('can:vao_san', 'Mới tới à? Đấu thử Giải Người Mới đi, mười đồng một lượt, thắng thì được bốn lăm.\n\nBước ra khỏi sân là thua. Gục thì có người khiêng, không mất đồng nào.', o('Ghi tên tôi.', act='accept:vao_san', to='_dau'), o('Để tôi xem đã.')),
      _dau=(None, 'Đấu giải nào?', *_DAU))
D['rowena']['idle']['options'].insert(0, o('Tôi muốn đấu.', '_dau'))

# ---------------------------------------------------------------- Doanh trại: sân tập và dạy chiêu nâng cao
quest('tap_ba', 'Ngã Ba Lần', 'marcella', 'Marcella ở sân tập Ngoại Thành chịu dạy, với điều kiện là bạn đấu với lính của chị trước.', [
 st('clear', 'enc_tap', 'Hạ hai người lính tập ở giữa sân', at='san_dau_tap'), st('talk', 'marcella', 'Nói chuyện với Marcella')], level=4, xp=220, copper=0)
ENC['enc_tap'] = dict(at='san_dau_tap', spread=3, level=5, mobs=['deserter*2'], days=0, near=20, quest='tap_ba:0')
_KS = 'job:kiem_si|side:kiem_si'
_CH = (('nang_nguyet', 'Nâng Nguyệt', 40, 'Hất từ dưới lên, lúc nó vừa dồn chân trước.'), ('xuyen_tam', 'Xuyên Tâm', 60, 'Ba nhát đâm trên một đường thẳng. Vai đi trước, tay đi sau.'), ('cat_gan', 'Cắt Gân', 60, 'Nhắm chân. Không đẹp, nhưng nó không đuổi được cậu.'), ('ngan_to', 'Ngàn Tơ', 80, 'Cái này của liễu kiếm. Nhẹ tay, nhiều nhát, đừng dừng.'))
truoc('marcella', tap_x=('tap_ba:1', 'Khá. Hai đứa nó đang cãi nhau xem ai ngã trước.\n\nTừ nay muốn tập lúc nào thì gọi. Mỗi ngày trận đầu tiên tôi chấm cho tử tế.', o('Cảm ơn chị.', act='next:tap_ba danh:3')), tap_a=('can:tap_ba', 'Cậu đứng kiểu đó, tôi đẩy nhẹ là ngã.\n\nVào sân đánh với hai đứa kia đi. Kiếm, cung, phép gì cũng được. Xong rồi nói chuyện.', o('Được.', act='accept:tap_ba'), o('Để sau.')),
      _day=(None, 'Học chiêu thì trả tiền khiên. Tôi dạy, cậu đánh, khiên vỡ.', *[o(f'{t} ({g} đồng)', '_d_'+a, when=f'gold:{g} !a:{a} {_KS}') for a, t, g, _ in _CH], o('Thôi.')),
      **{'_d_'+a: (None, l, o('Hiểu rồi.', '_day', act=f'tra:{g} art:{a}')) for a, t, g, l in _CH})
D['marcella']['idle']['options'] += [o('Cho tôi một người tập cùng.', act='tap:deserter', when='tap_ba+'), o('Cho tôi người đánh khó hơn.', act='tap:reweaver', when='tap_ba+ p:giai_2'), o('Dạy tôi chiêu kiếm khó hơn.', '_day', when=f'tap_ba+ {_KS}')]

# ---------------------------------------------------------------- Ngục Muối
quest('buong_ba', 'Người Tù Buồng Số Ba', 'merrow', 'Kế toán của hội bị bắt vì đếm đúng. Cậu ấy đang ngồi trong Ngục Muối.', [
 st('talk', 'ivo', 'Xuống Ngục Muối, gặp Ivo'), st('doc', 'so_kho', 'Tìm cuốn sổ kho Ivo giấu ở Trạm Xe', at='yen_xe'), st('talk', 'hobb', 'Hỏi Hobb về mấy chuyến xe'), st('clear', 'enc_nguc', 'Có kẻ xuống hầm tìm Ivo. Chặn chúng lại', at='linh_ham'),
 st('use', 'cuoi_ham', 'Mở lỗ muối ở cuối hầm cho Ivo ra', prompt='Đẩy thùng, gạt tấm ván', set=['ivo_thoat']), st('talk', 'merrow', 'Về gặp Merrow')], level=5, xp=420, copper=150)
doc('so_kho', 'Sổ kho, trang gấp góc', 'giay', 'Trạm Xe Bốn Ngả', 'Ngày mùng ba. Giấy ghi gửi mười xe lúa.\n\nCổng thành đếm được sáu.', 'Ngày mười một. Giấy ghi mười hai xe.\n\nCổng thành đếm được bảy.', 'Tôi hỏi phó kho Dreis. Ông ấy bảo tôi đếm nhầm.\n\nTôi đếm lại ba lần rồi.')
cham('so_kho', 'yen_xe', 'Xem cuốn sổ kẹp dưới yên xe', 'doc:so_kho', when=None, spark=True)
ENC['enc_nguc'] = dict(at='linh_ham', spread=3, level=6, mobs=['deserter*2', 'deserter_archer*1'], days=0, near=22, quest='buong_ba:3')
talk('ivo', a=('buong_ba:0', 'Anh không phải lính à? May quá.\n\nTôi chỉ đếm xe thôi. Giấy ghi mười, cổng đếm sáu. Tôi đem hỏi thì họ bắt tôi.', o('Có gì chứng minh không?', '_so')), _so=(None, 'Sổ gốc tôi giấu ở Trạm Xe, kẹp dưới yên một cỗ xe chưa ai sửa.\n\nĐọc xong thì hỏi ông Hobb. Ông ấy nhớ từng chuyến.', o('Tôi đi tìm.', act='next:buong_ba')),
     b=('buong_ba:1-3', 'Ông Dreis biết tôi còn giữ sổ. Tối nào cũng có người xuống đây nhìn.'), c=('buong_ba:4', 'Cuối hầm có cái lỗ hồi xưa người ta đổ muối. Lính không ai biết, tôi nghe gã say kể.'), d=('f:ivo_thoat', 'Tôi về làm rồi. Merrow bắt tôi đếm lại hết kho, tôi vui lắm.', o('Vui thật à?', '_vui')), _vui=(None, 'Thật. Lần này số nào ra số đó.'), idle=(None, 'Tôi chỉ đếm xe thôi mà.'))
truoc('hobb', bb=('buong_ba:2', 'Mười xe? Không. Sáu thôi, tôi nhớ vì con ngựa nâu cắn người ở xe thứ sáu.\n\nBốn xe kia chưa hề đóng. Ai ghi mười là người đó ăn bốn. Mà khoan, lúc nãy có ba gã hỏi đường xuống ngục.', o('Hỏi để làm gì?', act='next:buong_ba')))
truoc('merrow', bb_x=('buong_ba:5', 'Ivo về tới kho trước cậu. Người đầy muối.\n\nSổ tôi gửi thẳng lên cung rồi. Phó kho Dreis bỏ trốn từ sáng, để lại cái mũ.', o('Thế là xong.', act='next:buong_ba danh:10')), bb=('can:buong_ba p:thuongnhan_1', 'Nhờ cậu việc này, nói nhỏ thôi.\n\nIvo, kế toán của tôi, bị nhốt dưới Ngục Muối. Tội đếm đúng. Cậu xuống hỏi nó xem đầu đuôi thế nào.', o('Tôi xuống xem.', act='accept:buong_ba'), o('Xem bảng việc.', act='hoi:thuongnhan'), o('Để sau.')))

D['merrow'] = {k: v for k, v in sorted(D['merrow'].items(), key=lambda t: (t[0] == 'idle' or t[0][0] == '_')*2+(t[0] == 'bb'))}      # lời mời thử lên hạng đứng trước việc của Ivo
# ---------------------------------------------------------------- Nhà hát Đèn Nghiêng
quest('den_nghieng', 'Chùm Đèn Rơi', 'lisette', 'Chùm đèn nhà hát rơi giữa buổi tập, suýt trúng kép chính. Lisette không tin là do dây cũ.', [
 st('use', 'lo_ban_cong', 'Lên ban công xem chỗ buộc dây đèn', prompt='Xem đầu dây bị đứt'), st('talk', 'nerine', 'Hỏi bà Nerine ở hậu trường'), st('talk', 'florian', 'Hỏi Florian trên sân khấu'), st('talk', 'lisette', 'Nói với Lisette ai cắt dây'), st('clear', 'enc_nha_hat', 'Chặn người soi đèn và đồng bọn', at='san_khau'), st('talk', 'lisette', 'Báo cho Lisette')], level=4, xp=340, copper=110)
ENC['enc_nha_hat'] = dict(at='san_khau', spread=4, level=6, mobs=['deserter*2', 'deserter_archer*1'], days=0, near=24, quest='den_nghieng:4')
truoc('lisette', dn_x=('den_nghieng:5', 'Cậu soi đèn nợ tiền bọn đó. Chúng bảo làm sập buổi diễn thì xóa nợ.\n\nTối nay vẫn diễn. Ba tiếng rưỡi. Cậu có vé, ngồi hàng đầu.', o('Tôi… cảm ơn.', act='next:den_nghieng danh:8')), dn_c=('den_nghieng:4', 'Nó chạy lên sân khấu rồi! Có mấy gã nữa.'),
      dn_b=('den_nghieng:3', 'Thế là ai?', o('Bà Nerine. Dây cắt bằng kéo của bà ấy.', '_dn_sai1'), o('Florian. Anh ta tự dàn cảnh.', '_dn_sai2'), o('Cậu soi đèn. Cậu ấy mượn kéo hôm qua.', '_dn_dung'), o('Để tôi nghĩ thêm.')),
      _dn_sai1=(None, 'Nerine run tay lắm, leo ban công sao nổi. Với lại kéo của bà ấy mất từ hôm qua, bà ấy bảo cả nhà hát rồi.', o('Để tôi nghĩ lại.', 'dn_b')), _dn_sai2=(None, 'Florian mà dám đứng dưới chùm đèn sắp rơi à? Anh ta sợ cả con bướm.', o('Để tôi nghĩ lại.', 'dn_b')),
      _dn_dung=(None, 'Cậu soi đèn? Nó mới vào làm tháng trước…\n\nKhoan, nó đang đứng trên sân khấu kìa. Mấy gã kia là ai?', o('Để tôi.', act='next:den_nghieng')),
      dn_0=('den_nghieng:0-2', 'Ban công bên phải, chỗ gần cửa sổ. Còn nguyên khúc dây ở đó.'), dn=('can:den_nghieng', 'Xin lỗi, hôm nay không bán vé. Chùm đèn rơi giữa buổi tập, cách đầu Florian một gang tay.\n\nAi cũng bảo dây cũ. Dây tôi mới thay tháng trước.', o('Để tôi xem chỗ đó.', act='accept:den_nghieng'), o('Chúc may mắn.')))
truoc('nerine', dn=('den_nghieng:1', 'Vết cắt có răng cưa à? Kéo của tôi mẻ một răng đấy. Mà nó mất từ hôm qua rồi.\n\nCậu soi đèn mượn để cắt bấc. Nó bảo trả rồi, tôi thì chưa thấy.', o('Cảm ơn bà.', act='next:den_nghieng')))
truoc('florian', dn=('den_nghieng:2', 'Tôi đang đọc đoạn hay nhất thì nghe ai huýt sáo trên ban công. Rồi rầm!\n\nHuýt sáo trong nhà hát là xui lắm. Dân trong nghề không ai làm thế. Người đó chắc mới vào.', o('Mới vào à?', act='next:den_nghieng')))

# ---------------------------------------------------------------- Vườn Thượng Uyển: chuyện ngoại giao
quest('tra_nguoi', 'Sáu Tuần Uống Trà', 'hanae', 'Sứ giả Kazenori chờ sáu tuần mà không ai trả lời chị một câu. Chị nhờ bạn hỏi cho ra.', [
 st('talk', 'sybil', 'Hỏi bà Sybil trong cung vì sao thư chưa được trả lời'), st('doc', 'thu_deo', 'Đọc bản thảo thư bỏ quên trên bàn ngoài vườn', at='vuon_ban'), st('talk', 'edmar', 'Hỏi người làm vườn đã nghe được gì'), st('talk', 'hanae', 'Trả lời Hanae')], level=6, xp=400, copper=60)
doc('thu_deo', 'Bản thảo thư, chưa gửi', 'thu', 'Vườn Thượng Uyển', 'Kính gửi sứ giả,\n\nVề việc mở lại Đèo Sương, chúng tôi đang xem xét.', '(gạch đi) Chúng tôi không có đủ lính để giữ đèo.\n\n(gạch đi) Chúng tôi không biết sương từ đâu tới.', 'Chúng tôi đang xem xét.')
cham('thu_deo', 'vuon_ban', 'Xem tờ giấy kẹp dưới chén trà', 'doc:thu_deo', spark=True)
truoc('hanae', tn_x=('tra_nguoi:3', 'Anh hỏi được rồi à? Nói tôi nghe.', o('Họ thiếu lính, và không biết sương từ đâu ra.', '_tn_that'), o('Thư đang viết dở. Chị chờ thêm ít hôm.', '_tn_kheo')),
      _tn_that=(None, 'Vậy là họ sợ, chứ không phải khinh chúng tôi. Nghe thế dễ chịu hơn nhiều.\n\nTôi sẽ viết về nhà đúng như vậy. Có khi bên tôi cho mượn lính gác đèo.', o('Tốt quá.', act='next:tra_nguoi flag:tra_that danh:14')), _tn_kheo=(None, 'Anh nói giống người trong cung rồi đấy.\n\nThôi được, tôi chờ. Cầm lấy, công anh đi hỏi.', o('Xin lỗi chị.', act='next:tra_nguoi flag:tra_kheo danh:6 give:whitestone_ingot*3')),
      tn_1=('tra_nguoi:0-2', 'Cứ hỏi thẳng. Tôi uống hết trà của họ rồi.'), tn_0=('can:tra_nguoi', 'Anh có vẻ không phải người trong cung. Hay quá.\n\nTôi mang thư hỏi chuyện Đèo Sương tới đây sáu tuần rồi. Họ mời trà, cho xem hoa, rồi thôi. Anh hỏi giúp tôi được không?', o('Để tôi hỏi.', act='accept:tra_nguoi'), o('Tôi không quen ai trong đó.')))
truoc('sybil', tn=('tra_nguoi:0', 'Thư của cô Hanae à? Ngài Tể tướng bảo để trên bàn. Bàn nào thì ngài không nói.\n\nHôm kia ngài ngồi viết ngoài vườn. Cậu ra đó tìm thử.', o('Cảm ơn bà.', act='next:tra_nguoi')))
truoc('edmar', tn=('tra_nguoi:2', 'Ngài ấy ngồi đó cả buổi chiều. Viết, gạch, viết, gạch.\n\nRồi ngài hỏi tôi: nếu không biết câu trả lời thì nói sao cho phải. Tôi bảo thì nói là không biết.', o('Rồi ngài nói gì?', '_tn2')), _tn2=(None, 'Ngài bảo cây này cắt đẹp đấy.', o('…', act='next:tra_nguoi')))

# ---------------------------------------------------------------- Học Viện Mạch Thuật
quest('chu_vien', 'Chữ Viết Bên Lề', 'maelis', 'Maelis đang ghép lại một bài giảng cũ bị xé làm ba. Ba mảnh vẫn nằm đâu đó trong Học Viện.', [
 st('doc', 'bg_1', 'Tìm mảnh thứ nhất ở phòng bản đồ tầng trệt', at='ong_ban_do'), st('doc', 'bg_2', 'Tìm mảnh thứ hai trong phòng sách trên lầu', at='sach_cam'), st('doc', 'bg_3', 'Tìm mảnh thứ ba ở bàn phục chế cổ vật', at='giay_covat'),
 st('use', 'hv_san', 'Vẽ lại vòng tròn theo ba mảnh giấy', prompt='Vẽ vòng tròn lên nền sân'), st('talk', 'maelis', 'Nói chuyện với Maelis')], level=5, xp=420, copper=80)
doc('bg_1', 'Bài giảng, mảnh thứ nhất', 'giay', 'Học Viện Mạch Thuật', 'Mạch chảy dưới đất như nước chảy dưới băng. Ta vẽ phép là khoét một lỗ nhỏ trên băng.\n\n(chữ bên lề) Khoét nhiều lỗ quá thì sao?')
doc('bg_2', 'Bài giảng, mảnh thứ hai', 'giay', 'Học Viện Mạch Thuật', 'Vòng tròn giữ cho lỗ không rộng thêm. Vẽ xong phải khép vòng.\n\n(chữ bên lề) Thầy không trả lời câu hỏi của tôi.')
doc('bg_3', 'Bài giảng, mảnh thứ ba', 'giay', 'Học Viện Mạch Thuật', 'Ai hỏi nhiều thì ra ngoài sân mà tự vẽ.\n\n(chữ bên lề) Tôi ra sân. Vẽ xong thì tuyết quanh vòng tròn tan hết, mà trong vòng thì không.')
for i_, at_, p_ in ((1, 'ong_ban_do', 'Xem mảnh giấy kẹp trong ống bản đồ'), (2, 'sach_cam', 'Xem mảnh giấy rơi dưới kệ'), (3, 'giay_covat', 'Xem mảnh giấy lót dưới đồ cổ')): cham(f'bg_{i_}', at_, p_, f'doc:bg_{i_}', spark=True)
truoc('maelis', cv_x=('chu_vien:4', 'Cỏ trong vòng vẫn xanh, cỏ ngoài vòng héo một khoanh. Đúng như người viết bên lề ghi.\n\nTôi dạy hai mươi năm mà chưa ai hỏi câu đó. Pell sẽ cho cậu dùng bàn phục chế. Cậu đáng được.', o('Ai viết bên lề vậy?', '_cv2')), _cv2=(None, 'Không ký tên. Chữ nghiêng, viết vội. Người như thế thường không ở lại trường lâu.', o('Tôi hiểu.', act='next:chu_vien danh:8')),
      cv_1=('chu_vien:0-3', 'Ba mảnh. Một ở phòng bản đồ, một trên lầu, một chắc Pell đem lót đồ.'), cv=('can:chu_vien', 'Cậu biết chữ không? Tốt.\n\nTôi có một bài giảng cũ bị xé làm ba. Người xé chắc không thích mấy câu viết bên lề. Tôi thì chỉ quan tâm mấy câu đó.', o('Tôi tìm giúp.', act='accept:chu_vien'), o('Để sau.')))

# ---------------------------------------------------------------- Lò Rèn Hoàng Gia
quest('lua_hoang_gia', 'Lửa Của Người Trước', 'dagny', 'Lò cao hoàng gia cháy lại nhưng chưa đủ nóng. Dagny cần đá trắng và một tấm lưng đá để lót lòng lò.', [
 st('collect', 'whitestone_ingot', 'Gom 5 thỏi đá trắng', 5), st('collect', 'stone_back', 'Lấy một tấm lưng của Lợn Rừng Đá Cuội'), st('talk', 'dagny', 'Đưa cho Dagny', take=['whitestone_ingot*5', 'stone_back']), st('use', 'ren_lon', 'Đập nhát búa đầu tiên', prompt='Cầm búa, đập xuống đe'), st('talk', 'dagny', 'Nói chuyện với Dagny')], level=7, requires=['con_moi'], xp=520, copper=120)
truoc('dagny', lh_x=('lua_hoang_gia:4', 'Nghe chưa? Tiếng trong. Lò nhận cậu rồi.\n\nTừ giờ đồ đã nâng đủ nấc, mang tới đây tôi khắc Dấu Hoàng Gia cho. Mỗi món một dấu thôi.', o('Cảm ơn bà.', act='next:lua_hoang_gia danh:10')), lh_2=('lua_hoang_gia:2', 'Đủ rồi đấy. Để tôi lót lò.\n\nCái lưng này dày thật. Con gì to thế? Mà thôi, xong rồi. Nhát đầu để cậu đập.', o('Tôi á?', act='next:lua_hoang_gia')),
      lh_1=('lua_hoang_gia:0-1|lua_hoang_gia:3', 'Năm thỏi đá trắng, một tấm lưng đá. Chợ có bán đá trắng, lưng đá thì phải đi săn.', o('Mở lò rèn', act='forge')), lh=('can:lua_hoang_gia', 'Mỏ sắt mở lại là nhờ cậu hả? Vậy giúp nốt việc này.\n\nLò cao ấm rồi nhưng chưa nóng. Lòng lò nứt. Tôi cần năm thỏi đá trắng và một tấm lưng lợn đá để lót.', o('Tôi tìm cho.', act='accept:lua_hoang_gia'), o('Mở lò rèn', act='forge'), o('Để sau.')))

# ---------------------------------------------------------------- tiền đồn và pháo đài
quest('lua_hieu', 'Bốn Đống Lửa', 'brannoc', 'Đường dài ra mà tiền đồn không đốt lửa hiệu thì đoàn xe đi đêm không biết đường. Brannoc nhờ bạn đi thắp lại.', [
 st('use', 'td_1_lua', 'Thắp lửa ở tiền đồn trên đường Bến Liễu, gần kinh đô', prompt='Châm lửa hiệu', set=['lua_td_1']), st('use', 'td_4_lua', 'Thắp lửa ở tiền đồn trên đường lên cối gió', prompt='Châm lửa hiệu', set=['lua_td_4']), st('use', 'td_3_lua', 'Thắp lửa ở tiền đồn giữa Đồng Vàng và Bến Liễu', prompt='Châm lửa hiệu', set=['lua_td_3']),
 st('use', 'td_2_lua', 'Thắp lửa ở tiền đồn dưới chân Đèo Sương', prompt='Châm lửa hiệu', set=['lua_td_2']), st('talk', 'brannoc', 'Về báo Brannoc')], level=4, xp=520, copper=160)
truoc('brannoc', lh_x=('lua_hieu:4', 'Đứng trên tháp là thấy đủ bốn chấm. Đẹp thật.\n\nCòn một chỗ nữa, mà đó là Pháo Đài Gió Mòn, Đại úy Torvald giữ. Khi nào rảnh thì ghé ông ấy.', o('Tôi sẽ ghé.', act='next:lua_hieu danh:10')), lh_1=('lua_hieu:0-3', 'Trèo thang lên chòi, châm vào đống củi. Đừng đứng ngược gió.'), lh=('can:lua_hieu', 'Xe đi đêm lạc mất hai cỗ tuần này rồi. Tiền đồn nào cũng có củi mà không ai đốt, họ bảo chờ lệnh.\n\nĐây, lệnh đây. Cậu cầm đi thắp giúp tôi bốn chỗ.', o('Đưa tôi.', act='accept:lua_hieu'), o('Để sau.')))
quest('gio_mon', 'Cát Trong Giày', 'pd_chi_huy', 'Pháo Đài Gió Mòn bị quấy phá mỗi đêm. Torvald muốn đánh một trận cho xong.', [
 st('clear', 'enc_pd', 'Đánh lui bọn cướp trước cổng pháo đài', at='phao_dai_xe'), st('use', 'phao_dai_lua', 'Lên mặt tường thắp lửa hiệu', prompt='Châm lửa hiệu', set=['lua_phao_dai']), st('talk', 'pd_chi_huy', 'Báo cho Đại úy Torvald')], level=8, requires=['lua_hieu'], xp=620, copper=240)
ENC['enc_pd'] = dict(at='phao_dai_xe', spread=8, level=10, mobs=['deserter*4', 'deserter_archer*2'], days=0, near=44, quest='gio_mon:0')
truoc('pd_chi_huy', gm_x=('gio_mon:2', 'Lửa lên rồi. Bên kia đèo cũng có một đốm vừa sáng. Không biết của ai.\n\nChuyện đó để mai tính. Cầm lấy, lính tôi góp.', o('Cảm ơn Đại úy.', act='next:gio_mon danh:14')), gm_1=('gio_mon:0-1', 'Chúng ở ngay ngoài cổng. Tôi giữ tường, cậu giữ đường.'), gm=('can:gio_mon', 'Brannoc nhắn là cậu sẽ tới. Ông ấy bảo cậu được việc.\n\nĐêm nào bọn cướp cũng tới gõ cổng rồi chạy. Lính tôi ba đêm chưa ngủ. Đánh một trận cho xong đi.', o('Mở cổng ra.', act='accept:gio_mon'), o('Để tôi chuẩn bị.')),
      idle=(None, 'Gió Mòn không có gì để xem đâu. Cát, tường, với tôi.', o('Ở đây giữ cái gì?', '_more')), _more=(None, 'Giữ cho người ta khỏi đi qua. Lệnh nói thế. Qua để làm gì thì lệnh không nói.', o('Mua đồ dự trữ.', act='shop:tien_don')))

# ---------------------------------------------------------------- Trạm Xe và thánh đường
_XE = [o('Solbrook (24 đồng)', act='xe:ao_tro_0:24', when='gold:24 sang+'), o('Đồng Vàng (18 đồng)', act='xe:dv_plaza:18', when='gold:18'), o('Bến Liễu (12 đồng)', act='xe:bl_plaza:12', when='gold:12'), o('Quán Nửa Đường (18 đồng)', act='xe:qn_1:18', when='gold:18'), o('Pháo Đài Gió Mòn (16 đồng)', act='xe:phao_dai_xe:16', when='gold:16 lua_hieu+'), o('Chân Đèo Sương (30 đồng)', act='xe:td_2:30', when='gold:30 deo_suong+'), o('Thôi, tôi đi bộ.')]
talk('hobb', _xe=(None, 'Đi đâu? Trả tiền trước, tới nơi thì đừng chê xóc.', *_XE)); D['hobb']['idle']['options'].insert(0, o('Tôi muốn đi xe.', '_xe'))
for k_ in ('qn_1_chu', 'qn_2_chu'): D[k_]['idle']['options'].append(o('Có xe về Ngoại Thành không? (12 đồng)', act='xe:xe_cho:12', when='gold:12'))
D['beatrix']['idle']['options'] += [o('Xin nước tẩy uế.', act='chua:tay'), o('Xin phước lành (15 đồng)', act='chua:phuoc', when='gold:15'), o('Có ai nhặt được đồng của tôi không?', act='chua:hon')]

# ---------------------------------------------------------------- Cung Bạch Thành: phòng hội đồng, khu hoàng gia, đền nghỉ Ngoại Thành
SHRINE['shrine_ngoaithanh'] = 'Đền Nghỉ Ngoại Thành'
npc('so_cung', 'Sơ Lene', 'Người giữ đền', [S('shrine_keeper_ngoaithanh', 'pray')], slim=True, skin='ilse'); chat('so_cung', 'Đèn mới thắp mùa này thôi. Còn khói một chút.', 'Sao giờ mới có đền ở đây?', 'Trước đây ngoài tường chẳng có ai ở. Giờ thì đông quá, phải có chỗ ngồi chứ.')
npc('dorian', 'Ngài Dorian', 'Coi việc đường sá', [S('hoi_dong', 'folded')], skin='dell'); npc('ingrid', 'Bà Ingrid', 'Coi kho lúa', [S('hoi_dong_2', 'hips')], slim=True, skin='marn'); npc('petra', 'Nadia', 'Hầu phòng', [S('hoang_gia', 'work')], slim=True, skin='odette')
chat('petra', 'Cậu đi nhầm phòng rồi. Mà thôi, đứng đó, đừng ngồi lên giường.', 'Ai ở phòng này?', 'Không ai cả. Sáng nào tôi cũng thay hoa, tối nào cũng phủi bụi. Lệnh là giữ như có người.')
quest('la_phieu', 'Lá Phiếu Thứ Ba', 'dorian', 'Hội đồng còn hai người, mỗi người một ý. Họ cần một người ngoài bỏ lá phiếu thứ ba.', [
 st('talk', 'ingrid', 'Nghe bà Ingrid nói về kho lúa'), st('doc', 'so_chi', 'Đọc sổ chi trên bàn họp', at='hoi_dong_so'), st('talk', 'dorian', 'Bỏ phiếu: sửa đường hay mở kho lúa')], level=6, xp=380, copper=90)
doc('so_chi', 'Sổ chi của Hội đồng', 'so', 'Cung Bạch Thành', 'Còn lại trong quỹ: đủ cho một việc.\n\nKhông đủ cho hai việc. Đã đếm lại.', 'Sửa đường cái: xe chạy nhanh hơn, tiền xe rẻ đi.\n\nMở kho lúa: quán dọc đường có gạo, người đi đường ngủ rẻ hơn.', '(ghi nhỏ ở góc) Họp lần thứ mười bốn. Trà nguội.')
cham('so_chi', 'hoi_dong_so', 'Xem sổ chi trên bàn', 'doc:so_chi', spark=True)
talk('ingrid', a=('la_phieu:0', 'Ngoài ruộng trắng cả, mà trong kho còn lúa. Để đó cho chuột à?\n\nMở kho thì mấy quán dọc đường có cái mà nấu. Người ta đi đường cũng đỡ.', o('Tôi hiểu rồi.', act='next:la_phieu')), b=('p:hd_lua', 'Xe lúa đầu tiên đi từ sáng nay. Cảm ơn cậu đã giơ tay.'), c=('p:hd_duong', 'Đường thì đẹp đấy. Mong là có gạo mà chở trên đó.'), idle=(None, 'Họp mười bốn lần rồi. Lần nào cũng hết trà trước khi hết chuyện.', o('Họp chuyện gì vậy?', '_more')), _more=(None, 'Chuyện tiền. Chuyện nào rồi cũng là chuyện tiền.'))
talk('dorian', a=('la_phieu:2', 'Nghe cả hai bên rồi chứ? Vậy cậu giơ tay cho bên nào?', o('Sửa đường. Xe trạm sẽ rẻ đi.', act='next:la_phieu flag:hd_duong danh:6', to='_d'), o('Mở kho lúa. Quán nghỉ sẽ rẻ đi.', act='next:la_phieu flag:hd_lua danh:6', to='_l'), o('Để tôi nghĩ thêm.')), _d=(None, 'Hai trên ba. Xong!\n\nTừ nay xe ở Trạm Xe lấy của cậu hai phần ba tiền thôi, tôi dặn Hobb rồi.'), _l=(None, 'Hai trên ba. Thôi được, tôi thua.\n\nMấy quán nghỉ dọc đường sẽ lấy cậu nửa tiền phòng. Đường thì… đi chậm thôi.'),
     b=('la_phieu:0-1', 'Cứ nghe bà ấy nói, rồi xem sổ. Sổ ở trên bàn.'), c=('can:la_phieu', 'Cậu không thuộc phe nào trong cung đúng không? Hay lắm.\n\nHội đồng giờ còn hai người. Tôi muốn sửa đường, bà Ingrid muốn mở kho lúa. Lần nào cũng một đều. Cậu bỏ giúp lá phiếu thứ ba đi.', o('Tôi bỏ phiếu được à?', '_duoc'), o('Việc này lớn quá.')), _duoc=(None, 'Ngài Tể tướng bảo ai cũng được, miễn là họp xong trước bữa tối.', o('Để tôi nghe cả hai bên.', act='accept:la_phieu')), idle=(None, 'Đường từ đây về Solbrook dài gấp rưỡi hồi tôi còn trẻ. Chắc do ổ gà.'))
for k_ in ('qn_1_chu', 'qn_2_chu'):
    for x_ in D[k_]['idle']['options']:
        if (x_.get('act') or '') == 'rest:12': x_['when'] = 'gold:12 !p:hd_lua'
    D[k_]['idle']['options'].append(o('Thuê phòng tới sáng (6 đồng)', act='rest:6', when='gold:6 p:hd_lua'))
# ---------------------------------------------------------------- địa danh, thú hoang, lời vu vơ
PLACE_MOI = (('ngoai_thanh', 'Quảng Trường Ngoại Thành', 'Chợ, hội, đấu trường', 'nt_quang', 26, None), ('cho_da_trang', 'Khu Chợ Đá Trắng', 'Sáu gian, mỗi gian một thứ', 'cho_loi', 22, None), ('dau_truong', 'Đấu Trường Đá Trắng', 'Mỏ đá cũ kê ghế lên xem', 'dau_truong', 28, None), ('nguc_muoi', 'Ngục Muối', 'Hầm muối bỏ không', 'linh_ham', 30, 86), ('hoi_dong', 'Phòng Hội Đồng', 'Hai người, ba cái ghế', 'hoi_dong_so', 7, None), ('hoang_gia', 'Khu Hoàng Gia', 'Hoa thay mỗi sáng', 'hoang_gia', 6, None), ('hoc_vien_mt', 'Học Viện Mạch Thuật', 'Sân lát đá chịu lửa', 'hv_san', 16, None),
 ('nha_hat', 'Nhà Hát Đèn Nghiêng', 'Vở Người Đốt Đèn, ba tiếng rưỡi', 'khan_gia1', 16, None), ('lo_ren_hg', 'Lò Rèn Hoàng Gia', 'Lò cao ba tầng lửa', 'tho_hoang_gia', 15, None), ('vuon_tu', 'Vườn Thượng Uyển', 'Nói gì ở đây người làm vườn cũng nghe', 'vuon_ho', 40, None), ('tram_xe', 'Trạm Xe Bốn Ngả', 'Con ngựa nâu cắn', 'xe_cho', 14, None),
 ('phao_dai', 'Pháo Đài Gió Mòn', 'Giữ đường lên Đèo Cát', 'phao_dai', 32, None), ('quan_1', 'Quán Nửa Đường', 'Giữa Solbrook và Bến Liễu', 'qn_1', 18, None), ('quan_2', 'Quán Ruben', 'Trên đường lên kinh đô', 'qn_2', 18, None))
for i_, (lv_, m_) in enumerate(((3, ['boar*3']), (7, ['wolf*3']), (8, ['wolf*3']), (5, ['boar*4'])), 1): ENC[f'enc_san_{i_}'] = dict(at=f'enc_san_{i_}', spread=10, level=lv_, mobs=m_, days=1, near=46)
NT = 'Ngoại Thành'
chao('Chợ bên kia kìa, mái xanh ấy.', 'Coi chừng xe, họ không phanh đâu.', 'Mới lên kinh đô hả? Ở trọ thì vào trong thành.', town=NT, when='t:day'); doi('Hôm nay ai đấu?', 'Một ông thợ may. Tôi đặt cửa con lợn rừng.', town=NT); doi('Gạo lại lên giá.', 'Lên thì ăn khoai.', town=NT); doi('Nhà hát diễn gì?', 'Vẫn cái vở đèn đóm đó.', town=NT); doi('Nghe nói có ma dưới ngục.', 'Ma nào. Ông say hát đấy.', town=NT); mot('Ba xe muối, hai xe lúa… hay hai xe muối?', 'Hội bảo sáng mai có việc.', town=NT)
bay('ngua_1', 'horse', 1, 0); bay('ngua_2', 'horse', 1, 0); bay('ngua_3', 'horse', 1, 0); bay('nt_quang', 'cat', 2, 8); bay('vuon_ho', 'tropical_fish', 3, 2); bay('qn_1_ngua', 'horse', 1, 0); bay('qn_2_ngua', 'horse', 1, 0); bay('phao_dai_san', 'horse', 1, 2); bay('ham_nguc', 'bat', 2, 2)
# tự kiểm: món của hội và sàn đấu giá phải có thật, quái phải có loại
_L = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/vaeloria/lang/vi_vn.json')))
for i_ in [a['item'] for a in AUCTION]+[j['target'] for g in GUILD.values() for j in g['jobs'].values() if j['type'] == 'bring']:
    assert not i_.startswith('vaeloria:') or 'item.'+i_.split('*')[0].replace(':', '.') in _L, i_

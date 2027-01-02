# Năm loại vũ khí của Tiên Phong: bốn mươi chiêu và năm tuyệt kỹ. Ghi ra data/vaeloria/combat/holds.json và phần style trong combat.json. Chạy từ gốc dự án.
# load là số nấc Lực Dồn chiêu tốn. power tính theo một nhát thường của chính vũ khí đó.
import json
H = {}
def a(style, id, name, keys, about, **args):
    assert id not in H, id
    H[id] = dict(name=name, style=style, keys=keys, about=about, hint='', stamina=0, learn=[], args={k: float(v) for k, v in args.items()})
def u(style, id, name, about, **args): a(style, id, name, '', about, **args)

s = 'khien_bua'
a(s, 'tieng_de', 'Tiếng Đe', 'Đang thủ, đứng yên, bấm chuột trái', 'Búa gõ vào khiên. Quái quanh đó quay sang bạn.', load=1, power=0.7, radius=10, near=3.2, time=140)
a(s, 'huc_khien', 'Húc Khiên', 'Đang chạy nhanh thì thủ', 'Xô ngã con đầu tiên.', power=1.3, speed=1.05, time=9, stun=26, rest=70)
a(s, 'tra_bua', 'Trả Búa', 'Đang thủ, giữ phím tiến, bấm chuột trái', 'Nhát búa mạnh theo đòn vừa chặn.', load=2, power=2.1, more=0.9, push=1.1)
a(s, 'doi_chuong', 'Dội Chuông', 'Giữ chuột trái rồi thả', 'Cả vùng quanh bạn chao đảo.', load=3, power=1.9, radius=5, daze=70, hold=14)
a(s, 'dong_coc', 'Đóng Cọc', 'Nhảy lên rồi bấm chuột trái', 'Nện quái lún chân.', power=1.55, root=30, radius=2.2)
a(s, 'gat_cua', 'Gạt Cửa', 'Đang thủ, giữ phím trái hoặc phải, bấm chuột trái', 'Mở khiên quái ra, để hở sườn.', power=1.1, open=44, crack=70)
a(s, 'che_lung', 'Che Lưng', 'Nhìn vào đồng đội, dân làng hay con ngựa rồi né', 'Lao tới đứng chắn trước họ.', far=12, time=80, ward=0.5)
a(s, 'ham_khien', 'Hâm Khiên', 'Thủ, đứng yên hai giây', 'Khiên nóng, quái đánh vào thì bỏng.', hold=40, time=140, burn=0.3)
u(s, 'lo_mo_cua', 'Lò Mở Cửa', 'Xả hết lực thành một vòng lửa rèn, quái trong vòng bị đẩy ra ngoài.', power=2.6, more=0.9, radius=6.5, push=2.4)

s = 'khien_giao'
a(s, 'dam_qua_khe', 'Đâm Qua Khe', 'Đang thủ, đứng yên, bấm chuột trái', 'Đâm mà không phải hạ khiên.', power=0.85)
a(s, 'cam_khien', 'Cắm Khiên', 'Ngồi xuống rồi thủ', 'Khiên đứng thành tường, bạn rảnh tay.', time=160, half=1.2, rest=240)
a(s, 'chong_don', 'Chông Đón', 'Thủ, đứng yên, chờ quái lao tới', 'Quái tự lao vào mũi giáo.', power=1.9, rest=50)
a(s, 'ba_nhip', 'Ba Nhịp', 'Đâm ba lần đều tay', 'Nhát thứ ba đẩy lùi.', load=1, power=1.55, push=1.5)
a(s, 'mai_che', 'Mái Che', 'Ngửa lên trời mà thủ', 'Chặn tên và đá rơi cho cả nhóm.', pitch=35, radius=4)
a(s, 'lan_buoc', 'Lấn Bước', 'Thủ rồi đi tới liên tục', 'Vừa đi vừa đẩy cả hàng quái.', load=2, power=0.4, time=36, hold=12)
a(s, 'quet_chan', 'Quét Chân', 'Đang thủ, giữ phím trái hoặc phải, bấm chuột trái', 'Quét ngang, quái vấp.', power=0.9, stun=24, rest=50)
a(s, 'phong_giao', 'Phóng Giáo', 'Giữ chuột trái rồi thả', 'Ném giáo đi, bấm chuột trái để giật về.', load=2, power=2.3, back=1.1, far=22, hold=12)
u(s, 'tuong_trang', 'Tường Trắng', 'Dựng tường khiên dài bảy khối trong sáu giây. Đồng đội bắn xuyên qua được, quái thì không.', time=120, half=3.5, power=1.6)

s = 'gang_sat'
a(s, 'muon_luc', 'Mượn Lực', 'Thủ đúng lúc đòn vừa chạm', 'Bắt tay quái và quật xuống.', power=1.8, more=0.5, stun=26)
a(s, 'tom_nem', 'Tóm Ném', 'Áp sát quái, giữ chuột trái rồi thả', 'Nhấc lên rồi ném theo hướng nhìn.', power=2.2, hit=1.1, speed=1.25, hold=7, most=60)
a(s, 'khien_song', 'Khiên Sống', 'Đang tóm quái thì thủ', 'Dùng con quái đỡ đòn.', share=0.6)
a(s, 'dam_don', 'Đấm Dồn', 'Đánh liền bốn cái', 'Cú cuối đẩy lùi.', power=1.7, push=1.2)
a(s, 'nen_dat', 'Nện Đất', 'Nhảy lên rồi bấm chuột trái', 'Đất rung, quái nhỏ nảy lên.', load=2, power=1.7, radius=4, lift=16)
a(s, 'vat_nga', 'Vật Ngã', 'Né tới rồi đánh', 'Ôm chân quật ngã.', power=1.5, stun=28, rest=60)
a(s, 'cho_sau', 'Chỏ Sau', 'Quái ở sau lưng thì bấm chuột trái', 'Đánh con đang tới sau lưng.', power=1.3, push=1)
a(s, 'xoay_coi', 'Xoay Cối', 'Đang tóm quái thì bước ngang', 'Quay quái đánh bật những con khác.', load=3, power=0.55, time=30, radius=3.2)
u(s, 'nui_ngoi', 'Núi Ngồi', 'Năm giây không gì đẩy được bạn, mọi đòn chặn được đều tự bị bắt và quật lại.', time=100)

s = 'xich_chuy'
a(s, 'vong_xich', 'Vòng Xích', 'Giữ chuột trái', 'Ai bước vào vòng đều bị đánh bật. Quay càng lâu vòng càng rộng.', power=0.62, small=2.2, wide=4.3, grow=46, every=8)
a(s, 'keo_ve', 'Kéo Về', 'Đang quay, nhắm vào quái ở xa rồi thả', 'Quấn và kéo quái tới trước mặt.', power=1.2, far=13)
a(s, 'chuy_roi', 'Chùy Rơi', 'Nhảy lên rồi thả', 'Nện từ trên xuống.', power=2.1, radius=2.6)
a(s, 'quan_tay', 'Quấn Tay', 'Thủ đúng lúc đòn vừa chạm', 'Xích quấn vũ khí, giật nó đi.', power=0.9)
a(s, 'cot_chan', 'Cột Chân', 'Ngồi xuống rồi thả', 'Quấn chân, quái ngã.', power=1, root=46, far=7)
a(s, 'bac_cau', 'Bắc Cầu', 'Đang quay, nhắm vào cột, cây hay vách rồi thả', 'Đu qua khe và lao vào quái.', far=18, power=1.3, rest=40)
a(s, 'doi_chieu', 'Đổi Chiều', 'Đang quay thì bấm chuột phải', 'Vòng xích đổi chiều, đánh lần nữa.', power=1.1, rest=34)
a(s, 'xich_nong', 'Xích Nóng', 'Quay khi đã dồn đủ ba nấc lực', 'Xích đỏ rực, chạm là cháy.', load=3, time=90, more=0.2)
u(s, 'tam_bao_cat', 'Tâm Bão Cát', 'Kéo mọi quái trong vùng vào giữa rồi quật tung ra.', power=3.6, pull=0.3, radius=8, time=30)

s = 'riu_chien'
a(s, 'chiu_mot_doi_mot', 'Chịu Một Đổi Một', 'Đang giữ chuột trái thì để quái đánh trúng', 'Nhận đòn nhẹ hơn và chém trả ngay.', power=1.9, taken=0.55, rest=30)
a(s, 'che_cui', 'Chẻ Củi', 'Giữ chuột trái rồi thả', 'Bổ dọc, làm nứt giáp.', power=2.5, crack=100, hold=14)
a(s, 'gam', 'Gầm', 'Đang gồng thì bấm chuột trái', 'Quái yếu chùn lại, bạn bớt đau.', load=1, radius=7, time=110, ward=0.72, daze=50)
a(s, 'quang_riu', 'Quăng Rìu', 'Ngồi xuống, giữ chuột trái rồi thả', 'Ném rìu, rìu quay về.', power=1.5, far=14)
a(s, 'liem_vet', 'Liếm Vết', 'Hạ được một con', 'Lấy lại một phần máu vừa mất.', part=0.35, most=0.1, rest=100)
a(s, 'cuong_buoc', 'Cuồng Bước', 'Né khi máu còn dưới bốn phần mười', 'Né tốn ít sức hơn.', cost=0.4, low=0.4)
a(s, 'moc_khien', 'Móc Khiên', 'Đang gồng, giữ phím trái hoặc phải, bấm chuột trái', 'Móc rìu kéo khiên quái xuống.', power=1.1, open=44)
a(s, 'don_ca_hang', 'Đốn Cả Hàng', 'Bước ngang mà bấm chuột trái khi đủ ba nấc lực', 'Chém rộng, thêm mỗi con trúng là mạnh hơn.', load=3, power=1.9, more=0.16)
u(s, 'mau_nong', 'Máu Nóng', 'Năm giây không thể gục. Hết giờ mà không hạ được con nào thì bạn còn rất ít máu.', time=100, left=0.1, fast=0.25)

json.dump(H, open('src/main/resources/data/vaeloria/combat/holds.json', 'w'), ensure_ascii=False, indent=1)

f = 'src/main/resources/data/vaeloria/combat/combat.json'
d = json.load(open(f))
def st(id, name, reach, *use): d['styles'][id] = dict(name=name, job='tien_phong', kind='hold', reach=reach, power=1, poise=12, right='none', use=list(use))
st('khien_bua', 'Khiên và búa', 3, 'Giữ chuột phải: thủ. Đứng yên, tiến, lùi hay bước ngang lúc đòn chạm là bốn thế khác nhau.', 'Chặn được đòn thì dồn lực, khiên nóng dần lên.', 'Chuột trái: nện búa. Vừa thủ vừa bấm: xả lực.')
st('khien_giao', 'Khiên tháp và giáo', 4, 'Giữ chuột phải: thủ. Khiên tháp đỡ được nhiều nhất.', 'Chuột trái: đâm, kể cả khi đang thủ.', 'Giữ chuột trái rồi thả: phóng giáo.')
st('gang_sat', 'Găng sắt', 2.8, 'Giữ chuột phải: thủ bằng tay. Bấm đúng lúc đòn chạm thì bắt được tay quái.', 'Chuột trái: đấm. Giữ: tóm, thả ra là ném.')
st('xich_chuy', 'Xích chùy', 3.4, 'Giữ chuột trái: quay xích, vòng rộng dần.', 'Thả ra: quăng chùy vào chỗ đang nhìn.', 'Chuột phải: thủ. Đang quay thì đổi chiều.')
st('riu_chien', 'Rìu chiến', 3.2, 'Giữ chuột phải: gồng mình chịu đòn, lực dồn lại.', 'Chuột trái: chém. Máu càng thấp chém càng nhanh.', 'Giữ rồi thả: bổ dọc.')
d['jobs']['tien_phong'] = dict(name='Tiên Phong', color='E8A060', styles=['khien_bua', 'khien_giao', 'gang_sat', 'xich_chuy', 'riu_chien'], about='Chặn đòn để dồn lực, rồi trả lại. Con quái càng mạnh thì bạn càng có nhiều sức.')
json.dump(d, open(f, 'w'), ensure_ascii=False, indent=2)
for k in ('khien_bua', 'khien_giao', 'gang_sat', 'xich_chuy', 'riu_chien'):
    n = [h for h in H.values() if h['style'] == k]; assert len(n) == 9 and sum(not h['keys'] for h in n) == 1, k
print(len(H), 'chiêu')

# Năm loại vũ khí của Cung Thủ: bốn mươi chiêu và năm tuyệt kỹ. Ghi ra data/vaeloria/combat/hunts.json. Chạy từ gốc dự án.
# Chiêu của Cung Thủ không phải chuỗi phím mà là tình huống: keys là cách ra chiêu viết bằng chữ, rỗng là tuyệt kỹ.
import json
H = {}
def a(style, id, name, keys, about, **args):
    assert id not in H, id
    H[id] = dict(name=name, style=style, keys=keys, about=about, hint='', stamina=0, learn=[], args={k: float(v) for k, v in args.items()})
def u(style, id, name, about, **args): a(style, id, name, '', about, **args)

s = 'truong_cung'
a(s, 'nin_tho', 'Nín Thở', 'Chờ vòng ngắm nhỏ nhất lần thứ hai rồi mới thả', 'Mũi tên nặng hơn và con trúng khựng nửa giây.', power=1.2, slow=12)
a(s, 'quy_ban', 'Quỳ Bắn', 'Ngồi xuống, kéo căng rồi thả', 'Tay vững, tên bay xa và đau hơn.', power=1.14)
a(s, 'da_lui', 'Đá Lui', 'Quái áp sát thì bấm chuột trái', 'Đạp nó ra và nhảy lùi một bước.', power=0.5, push=1.6, back=0.75, poise=22)
a(s, 'xuyen_hang', 'Xuyên Hàng', 'Ngồi bắn khi hai con đứng thẳng hàng', 'Mũi tên đi xuyên hết hàng.', count=3, keep=0.85)
a(s, 'cau_vong', 'Cầu Vồng', 'Ngắm lên trời, kéo căng rồi thả', 'Sáu mũi tên rơi xuống đầu đám quái phía trước.', power=0.36, count=6, radius=3.2)
a(s, 'dong_dinh', 'Đóng Đinh', 'Bắn khi quái đứng sát tường hay thân cây', 'Ghim nó vào đó một lúc.', root=36)
a(s, 'ten_noi_ten', 'Tên Nối Tên', 'Bắn trúng lại đúng chỗ vừa trúng', 'Mũi sau đau hơn mũi trước, tối đa hai lần.', more=0.16, time=200)
a(s, 'don_duong', 'Đón Đường', 'Bắn trước mặt con đang chạy', 'Nó vấp tên mà ngã.', stun=28, power=1.1)
u(s, 'mot_hoi', 'Một Hơi', 'Nín một hơi dài năm giây: chỗ yếu của quái sáng lên, ba mũi kế không bao giờ run.', time=100, count=3, power=1.7)

s = 'doan_cung'
a(s, 'ba_mui_lien', 'Ba Mũi Liền', 'Né ngang rồi bắn ngay', 'Ba mũi nối đuôi nhau.', power=0.5, count=3)
a(s, 'xoay_nguoi', 'Xoay Người', 'Né tới, vòng ra sau lưng quái rồi bắn', 'Mũi tên vào lưng đau hơn hẳn.', power=1.35)
a(s, 'nhay_ban', 'Nhảy Bắn', 'Kéo cung lúc đang ở trên không', 'Rơi chậm lại, bắn hai mũi.', power=0.72, count=2)
a(s, 'chay_vong', 'Chạy Vòng', 'Vừa chạy ngang vừa bắn liên tục', 'Càng bắn tay càng nhanh.', faster=0.08, most=5)
a(s, 'truot_goi', 'Trượt Gối', 'Đang chạy nhanh thì ngồi xuống', 'Trượt dài trên gối, đạn bay qua đầu, mũi bắn lúc trượt đau hơn.', power=1.2, speed=0.95, time=14)
a(s, 'ngoai_lai', 'Ngoái Lại', 'Trên lưng ngựa, ngắm ra sau mà bắn', 'Kẻ đuổi theo ăn trọn.', power=1.3)
a(s, 'ba_ngon', 'Ba Ngón', 'Kéo căng rồi giữ thêm một nhịp', 'Ba mũi xòe ra như ba ngón tay.', power=0.6, count=3, spread=9)
a(s, 'rut_ten_cu', 'Rút Tên Cũ', 'Chạy sát qua con đang cắm tên', 'Giật tên ra, vết thương toác thêm.', power=0.2)
u(s, 'gio_cuon', 'Gió Cuốn', 'Sáu giây chạy như gió, kéo cung nhanh gấp đôi và không tốn sức.', time=120)

s = 'phi_dao'
a(s, 'phi_thang', 'Phi Thẳng', 'Bấm nhanh chuột phải', 'Một dao bay thẳng.', power=0.34)
a(s, 'xoe_quat', 'Xòe Quạt', 'Giữ chuột phải rồi thả', 'Ba dao một lúc.', power=0.55, count=3, spread=8)
a(s, 'goi_dao', 'Gọi Dao', 'Chuột trái', 'Dao bay về tay, cắt mọi thứ trên đường về.', power=0.5)
a(s, 'theo_dao', 'Theo Dao', 'Nhắm vào một con dao đang cắm rồi bấm né', 'Lướt tới chỗ con dao.', far=16)
a(s, 'nay_tuong', 'Nảy Tường', 'Ném dao vào đá', 'Dao bật ra tìm con gần nhất.', power=0.8, far=9)
a(s, 'day_manh', 'Dây Mảnh', 'Hai dao cắm xuống đất gần nhau', 'Sợi dây giữa hai dao làm quái vấp.', far=6, stun=24, power=0.3)
a(s, 'cam_bong', 'Cắm Bóng', 'Dao cắm xuống ngay chân quái', 'Cắm vào cái bóng, nó đi chậm hẳn.', slow=60)
a(s, 'chup_dao', 'Chụp Dao', 'Bấm chuột phải đúng lúc dao về tới tay', 'Bắt được đà, dao ném tiếp mạnh hơn.', power=1.5)
u(s, 'dan_en', 'Đàn Én', 'Sáu dao bay vòng quanh người rồi cùng lao ra.', time=50, power=0.5, last=1.0)

s = 'no'
a(s, 'ban_gan', 'Bắn Gần', 'Nạp một nấc', 'Mũi ngắn, hất quái lùi lại.', power=0.72, push=1.6, far=9)
a(s, 'pha_giap', 'Phá Giáp', 'Nạp hai nấc', 'Nứt giáp, đòn sau đau hơn.', power=1.6, crack=90)
a(s, 'ten_ho_phach', 'Tên Hổ Phách', 'Nạp đủ ba nấc', 'Mũi tên cắm vào rồi mới nổ.', power=2.0, burst=1.15, radius=2.6, delay=24)
a(s, 'nap_nhip', 'Nạp Nhịp', 'Bấm chuột trái đúng lúc dây khớp nấc', 'Lên luôn nấc kế, khỏi phải kéo.', window=3)
a(s, 'tua_no', 'Tựa Nỏ', 'Đứng sau bức tường thấp mà bắn', 'Nỏ có chỗ tựa, không giật, mũi đi thẳng và đau hơn.', power=1.16)
a(s, 'giat_lui', 'Giật Lùi', 'Né lùi rồi bắn', 'Lực giật đẩy mình ra xa thêm.', back=0.9, power=1.08)
a(s, 'hai_canh', 'Hai Cánh', 'Đủ ba nấc rồi giữ nạp thêm một nhịp', 'Hai mũi bay một lượt.', power=0.62, spread=5, extra=14)
a(s, 'ban_neo', 'Bắn Neo', 'Bắn bằng Tên Dây', 'Mũi neo giữ con quái, hoặc kéo mình tới chỗ nó cắm.', time=70)
u(s, 'mat_troi_nho', 'Mặt Trời Nhỏ', 'Một mũi hổ phách lớn, hai giây sau nổ rộng.', power=5.2, radius=5.5, delay=40)

s = 'tho_bay'
a(s, 'bay_kep', 'Bẫy Kẹp', 'Ngồi xuống, chuột phải xuống đất', 'Kẹp chân con đầu tiên giẫm vào.', power=1.1, root=44)
a(s, 'phong_lao', 'Phóng Lao', 'Giữ chuột phải rồi thả', 'Cây lao nặng, trúng đau.', power=1.9)
a(s, 'giat_day', 'Giật Dây', 'Chuột trái', 'Mọi bẫy đang đặt bật lên cùng lúc.', power=0.8, radius=2.4)
a(s, 'day_treo', 'Dây Treo', 'Đặt dưới cành cây hay mái che', 'Treo ngược nó lên.', power=0.8, lift=40)
a(s, 'ho_chong', 'Hố Chông', 'Đặt trên đất mềm', 'Con giẫm vào sụp chân, chảy máu. Hố tự lấp lại.', power=1.25, bleed=0.14, time=4)
a(s, 'moi_thom', 'Mồi Thơm', 'Đặt ở chỗ thoáng', 'Quái quanh đó mò tới ăn.', radius=14, time=120)
a(s, 'lao_neo', 'Lao Neo', 'Phóng lao lúc vòng ngắm nhỏ nhất', 'Sợi dây buộc nó vào chỗ trúng, chạy không thoát.', far=4, time=90)
a(s, 'lua_thu', 'Lùa Thú', 'Phóng trúng con đang yếu', 'Nó hoảng, chạy thẳng về phía cái bẫy gần nhất.', below=0.4, time=60)
u(s, 'bai_san', 'Bãi Săn', 'Tám giây, cả vùng quanh bạn giăng đầy dây bẫy.', time=160, radius=8, power=0.66, every=26)

json.dump(H, open('src/main/resources/data/vaeloria/combat/hunts.json', 'w', encoding='utf8'), ensure_ascii=False, indent=1)
print(len(H), 'chiêu Cung Thủ')
# bảng nhánh vũ khí
P = 'src/main/resources/data/vaeloria/combat/combat.json'
c = json.load(open(P, encoding='utf8'))
c['jobs']['cung_thu'] = dict(name='Cung Thủ', color='9CC87A', about='Nhịp thở, chỗ trúng và đầu tên: ba thứ quyết định một phát bắn.', styles=['truong_cung', 'doan_cung', 'phi_dao', 'no', 'tho_bay'])
def st(id, name, use): c['styles'][id] = dict(name=name, job='cung_thu', kind='hunt', reach=3, power=1, poise=10, right='none', use=use)
st('truong_cung', 'Trường cung', ['Giữ chuột phải: kéo cung. Vòng ngắm co vào thở ra, thả lúc nhỏ nhất.', 'Lăn chuột lúc đang kéo: đổi đầu tên.', 'Chuột trái khi quái áp sát: đạp ra.'])
st('doan_cung', 'Đoản cung', ['Giữ chuột phải: kéo cung, vừa chạy vừa bắn được.', 'Lăn chuột lúc đang kéo: đổi đầu tên.', 'Né ngang, né tới, nhảy, trượt: mỗi kiểu ra một chiêu.'])
st('phi_dao', 'Phi đao', ['Chuột phải: ném một dao. Giữ rồi thả: ba dao.', 'Chuột trái: gọi dao về, cắt trên đường bay.', 'Nhắm vào dao đang cắm rồi né: lướt tới đó.'])
st('no', 'Nỏ', ['Giữ chuột phải: nạp, đủ ba nấc.', 'Bấm chuột trái đúng lúc dây khớp nấc: nạp nhanh gấp đôi.', 'Chuột trái: bắn. Lăn chuột: đổi đầu tên.'])
st('tho_bay', 'Thợ bẫy', ['Giữ chuột phải rồi thả: phóng lao.', 'Ngồi xuống, chuột phải xuống đất: đặt bẫy. Lăn chuột: đổi loại bẫy.', 'Chuột trái: giật dây cho mọi bẫy bật lên.'])
json.dump(c, open(P, 'w', encoding='utf8'), ensure_ascii=False, indent=2)

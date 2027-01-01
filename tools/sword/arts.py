# Năm loại kiếm: bốn mươi chiêu và năm tuyệt kỹ. Ghi ra data/vaeloria/combat/arts.json.
# keys: T trái, P phải, B bổ, H hất, D đâm; < > ^ v là né trái, phải, tới, lùi. Kiếm rút vỏ: * đón nhịp, ! gõ chuôi, ~ tra kiếm.
# Song kiếm: P là tay phải, T là tay trái.
import json, os
ARTS = {}
def a(style, id, name, keys, about, stamina=14, hint='', learn=None, **args):
    assert id not in ARTS, id
    ARTS[id] = dict(name=name, style=style, keys=keys, about=about, hint=hint, stamina=stamina, learn=learn or [], args={k: float(v) for k, v in args.items()})
def u(style, id, name, about, **args): a(style, id, name, '', about, 0, **args)

s = 'truong_kiem'
a(s, 'tam_lien_tram', 'Tam Liên Trảm', 'TPB', 'Ba nhát nối nhau, nhát cuối nặng.', 10, 'Gió đưa sang trái, gió trả sang phải, rồi trời sập.', ['deserter:chem'], power=1.95, poise=18)
a(s, 'pha_thu', 'Phá Thủ', 'BBD', 'Gạt thế thủ rồi đâm vào chỗ trống. Giáp dày cũng thủng.', 14, 'Hai lần gõ cửa từ trên cao, lần thứ ba bước thẳng vào.', ['tomb_husk:chem'], power=1.75, poise=24, armor=1.25)
a(s, 'hoi_phong', 'Hồi Phong', 'TPT', 'Xoay người chém hết xung quanh.', 18, 'Trái, phải, rồi trái nữa: người thành cơn lốc.', ['rorik:song_dao'], power=1.3, reach=3.9, poise=14)
a(s, 'nang_nguyet', 'Nâng Nguyệt', 'TTH', 'Hất quái lên không.', 16, 'Hai lần quét lá sang trái, rồi nâng trăng dậy.', ['boar:hat'], power=1.45, lift=16, poise=14)
a(s, 'xuyen_tam', 'Xuyên Tâm', 'DDD', 'Mũi kiếm đi hết cánh tay, xuyên hai con đứng thẳng hàng.', 14, 'Một đường thẳng, ba lần.', ['reweaver:dam'], power=1.7, reach=5.2, poise=14)
a(s, 'ha_son', 'Hạ Sơn', 'HPB', 'Nhảy lên rồi bổ xuống, đất quanh chân rung.', 18, 'Nâng lên, vòng phải, cho núi rơi.', ['servitor:tat'], power=2.0, splash=0.9, radius=2.4, poise=26)
a(s, 'cat_gan', 'Cắt Gân', 'PPT', 'Cứa ngang chân, quái đi chậm hẳn.', 12, 'Hai lần sang phải cho nó nhìn theo, lần ba lấy chân trái.', ['cultist:chem'], power=1.6, slow=80, poise=12)
a(s, 'thu_kiem', 'Thu Kiếm', 'PTH', 'Lùi một bước và lấy lại thể lực.', 0, 'Phải, trái, hất lên che mặt, rồi thở.', ['vaelen:tram'], power=1.25, back=0.75, rest=34, poise=10)
u(s, 'bach_quang', 'Bạch Quang', 'Năm nhát theo đủ năm hướng trong một hơi.', power=0.95, last=1.6, reach=4.2, poise=10)

s = 'lieu_kiem'
a(s, 'lieu_ru', 'Liễu Rủ', '<DD', 'Vòng ra sau lưng rồi đâm.', 8, 'Bước trái như cành rủ, hai mũi vào lưng.', [], power=1.2, poise=12)
a(s, 'to_lieu', 'Tơ Liễu', '>TD', 'Lưỡi uốn qua khiên, giáp không cản được.', 8, 'Sang phải, gạt trái, lưỡi tự tìm khe.', [], power=1.15, armor=1.3, poise=10)
a(s, 'mua_bui', 'Mưa Bụi', '^DD', 'Sáu mũi đâm rất nhanh.', 12, 'Lao vào như mưa xiên, đừng đếm.', [], power=0.25, count=6, poise=4)
a(s, 'lui_bong', 'Lùi Bóng', 'vHD', 'Lùi để nó lao tới, rồi đón bằng mũi kiếm.', 8, 'Lùi lại, nâng lưỡi, chờ nó tự bước vào.', [], power=1.1, charge=1.5, poise=18)
a(s, 'canh_cong', 'Cành Cong', '<PH', 'Gạt vũ khí khỏi tay, đòn đang ra thì hỏng.', 10, 'Bước trái, móc phải, hất cho cành bật.', [], power=1.0, daze=70, poise=20)
a(s, 'gio_luon', 'Gió Luồn', '>DT', 'Lách qua giữa hai con và chém cả hai.', 12, 'Sang phải, đâm, rồi để gió đi qua kẽ.', [], power=1.0, reach=4.6, poise=10)
a(s, 'ran_nuoc', 'Rắn Nước', '^TP', 'Quấn tay quái, đòn kế của nó hụt.', 10, 'Tiến tới, trái rồi phải, như nước quấn chân cầu.', [], power=1.0, daze=90, poise=10)
a(s, 'diem_mach', 'Điểm Mạch', 'vBD', 'Đâm đúng huyệt, quái khựng lại.', 12, 'Lùi, gõ xuống, rồi chấm một điểm.', [], power=1.0, stun=30, poise=16)
u(s, 'ngan_to', 'Ngàn Tơ', 'Trong 4 giây, mỗi lần né tự trả một mũi đâm.', time=80, power=1.25, reach=5)

s = 'kiem_rut_vo'
a(s, 'nhat_tram', 'Nhất Trảm', 'T', 'Một đường dài cắt ngang.', 10, 'Tra kiếm, chờ, một đường sang trái.', [], power=1.0, reach=5, cone=0.5, poise=18)
a(s, 'la_roi', 'Lá Rơi', 'P', 'Cắt một vòng quanh người.', 12, 'Tra kiếm, chờ, xoay theo lá sang phải.', [], power=0.66, reach=4, poise=14)
a(s, 'doan_mua', 'Đoạn Mưa', 'B', 'Vệt chém bay ra xa.', 12, 'Tra kiếm, chờ, chém đứt hạt mưa từ trên xuống.', [], power=1.1, far=13, poise=12)
a(s, 'nguoc_trang', 'Ngược Trăng', 'H', 'Chém đôi tên và phép đang bay tới.', 10, 'Tra kiếm, chờ, hất ngược vầng trăng.', [], power=0.95, guard=9, poise=16)
a(s, 'xuyen_suong', 'Xuyên Sương', 'D', 'Lướt xuyên qua, vết chém hiện sau lưng quái.', 14, 'Tra kiếm, chờ, đi thẳng qua màn sương.', [], power=1.0, dash=6.5, poise=16)
a(s, 'don_nhip', 'Đón Nhịp', '*', 'Rút đúng lúc quái ra đòn: chặn đòn và chém đau.', 6, 'Đừng rút khi muốn. Rút khi nó muốn.', [], power=1.35, poise=34)
a(s, 'go_chuoi', 'Gõ Chuôi', '!', 'Gõ chuôi kiếm làm quái khựng.', 10, 'Chưa cần tới lưỡi.', [], power=0.35, stun=16, poise=18, rest=50)
a(s, 'tra_kiem', 'Tra Kiếm', '~', 'Tra vỏ ngay sau nhát trúng thì vết chém mở ra thêm một lần.', 0, 'Tiếng cạch của vỏ mới là nhát cuối.', [], power=0.4)
u(s, 'lang_suong', 'Lặng Sương', 'Mọi thứ tối đi một nhịp, rồi các vết chém cùng hiện.', power=4.8, radius=7, delay=16)

s = 'song_kiem'
a(s, 'bao_cat', 'Bão Cát', 'PTPT', 'Lướt qua nhiều con liên tiếp.', 12, 'Tay này rồi tay kia, chân không dừng.', [], power=0.95, count=3, reach=5, poise=8)
a(s, 'keo_cat', 'Kéo Cắt', 'PPTT', 'Hai lưỡi đan chéo, gây chảy máu.', 10, 'Hai của tay phải, hai của tay trái, khép lại như kéo.', [], power=1.2, bleed=0.14, time=4, poise=10)
a(s, 'canh_o', 'Cánh Ó', 'TTPP', 'Nhảy xoay lên và chém xuống.', 14, 'Hai của tay trái đạp gió, hai của tay phải bổ mồi.', [], power=1.55, radius=2.4, poise=18)
a(s, 'vong_cat', 'Vòng Cát', 'PTTP', 'Xoay quanh thân, gạt đòn nhẹ.', 14, 'Phải, trái, trái, phải: vẽ một vòng quanh mình.', [], power=0.9, reach=3.6, ward=20, poise=8)
a(s, 'mua_dao', 'Mưa Dao', 'TPTP', 'Càng chém càng nhanh tới khi hết sức.', 6, 'Trái trước. Rồi đừng dừng.', [], power=0.42, count=9, drain=6, poise=4)
a(s, 'moi_nhu', 'Mồi Nhử', 'PPPT', 'Tay phải dụ, tay trái đâm lén.', 10, 'Ba lần khoe tay phải.', [], power=1.45, poise=12)
a(s, 'moc_chan', 'Móc Chân', 'TTTP', 'Làm quái ngã.', 12, 'Ba lần tay trái cúi thấp, rồi móc.', [], power=1.1, stun=36, poise=22)
a(s, 'bong_nang', 'Bóng Nắng', 'TPPT', 'Để lại một bóng cho quái đánh.', 14, 'Trái, phải, phải, trái: nắng đứng đó, người đã đi.', [], power=1.0, time=60, back=0.9, poise=8)
u(s, 'mat_bao_cat', 'Mắt Bão Cát', 'Chém tới từng con trong tầm, mỗi con hai nhát.', power=1.1, radius=9, hits=6, poise=8)

s = 'dai_kiem'
a(s, 'bo_nui', 'Bổ Núi', 'BB', 'Nhát mạnh nhất, phá thế.', 14, 'Hai lần từ trên xuống. Lần hai mới là thật.', [], power=1.5, splash=0.6, radius=2.6, poise=60)
a(s, 'quet_rung', 'Quét Rừng', 'TP', 'Quét rộng hai lần.', 16, 'Đốn hàng bên trái, rồi hàng bên phải.', [], power=0.66, count=2, reach=4.8, poise=22)
a(s, 'nhac_da', 'Nhấc Đá', 'HB', 'Hất lên rồi nện xuống.', 16, 'Nhấc tảng đá lên, rồi trả nó cho đất.', [], power=1.25, lift=14, poise=36)
a(s, 'huc_cua', 'Húc Cửa', 'DH', 'Đẩy quái lùi cả hàng.', 14, 'Húc thẳng, rồi bẩy tung bản lề.', [], power=1.25, push=3.2, reach=5, poise=34)
a(s, 'chat_cay', 'Chặt Cây', 'PB', 'Làm nứt giáp, đòn sau đau hơn.', 14, 'Một nhát ngang thân, một nhát xuống gốc.', [], power=1.2, crack=120, poise=30)
a(s, 'coi_xay', 'Cối Xay', 'TT', 'Xoay vòng tới khi hết thể lực.', 8, 'Sang trái, rồi cứ để lưỡi kéo mình đi.', [], power=0.42, count=8, drain=11, reach=4.4, poise=10)
a(s, 'cam_co', 'Cắm Cờ', 'BD', 'Cắm kiếm xuống đất và nấp sau lưỡi.', 12, 'Bổ xuống, cắm thẳng, đứng sau nó.', [], power=1.25, ward=44, taken=0.25, poise=24)
a(s, 'truc_bang', 'Trục Băng', 'HH', 'Vết nứt chạy thẳng về phía trước.', 18, 'Bẩy một lần cho đất lỏng, lần hai cho nó vỡ.', [], power=1.05, far=11, poise=30)
u(s, 'chuong_do', 'Chuông Đổ', 'Nhảy cao nện xuống, cả vùng chấn động.', power=5.4, radius=6.5, poise=80)

os.makedirs('src/main/resources/data/vaeloria/combat', exist_ok=True)
json.dump(ARTS, open('src/main/resources/data/vaeloria/combat/arts.json', 'w', encoding='utf8'), ensure_ascii=False, indent=1)
print(len(ARTS), 'chiêu')

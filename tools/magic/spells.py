"""Bảng 100 phép. Muốn thêm phép: thêm một dòng p(...) rồi chạy python3 spells.py.

p(số, mã, tên, tác dụng, hệ, hình, cách ra, sát thương, trạng thái, hình khối, mana=, hoi= (giây), hao=, **số riêng)
  hệ      một hoặc hai trong: fire ice wind water earth wood thunder light
  cách ra tên các hàm trong magic/Ops.java
  sát thương tính theo đòn kiếm thường = 1
  trạng thái root freeze stun slow wet daze lose crack (tick), lift (lực:tick), bleed seed burn shock (giây)
"""
import json, os
O = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data/vaeloria/combat/spells.json')
# mana, hồi (giây), hao trượng của từng hình; phép hòa hệ tốn gấp đôi mana
SHAPE = dict(bolt=(10, 1.5, 0), spread=(16, 4, 1), swirl=(24, 10, 3), fall=(36, 14, 6), rise=(26, 8, 3), guard=(18, 22, 1), wall=(20, 15, 1), trap=(16, 6, 0), bind=(18, 10, 1), rush=(12, 5, 0))
SOUND = dict(fire=('minecraft:item.firecharge.use', .9), ice=('minecraft:block.glass.place', 1.5), wind=('minecraft:entity.phantom.flap', 1.3), water=('minecraft:entity.player.splash.high_speed', 1.2),
             earth=('minecraft:block.rooted_dirt.break', .6), wood=('minecraft:block.azalea_leaves.place', .8), thunder=('minecraft:entity.lightning_bolt.impact', 1.7), light=('minecraft:block.amethyst_block.chime', 1.2))
spells, props = {}, {}

def khoi(name, *blocks, to=1., dac=False, quay=0., sang=False, nhon=1.):
    """Hình khối tạm: các khối chồng từ dưới lên; dac là chặn được người, quái và đạn."""
    props[name] = dict(blocks=[b if ':' in b else 'minecraft:'+b for b in blocks], scale=to, solid=dac, spin=quay, glow=sang, taper=nhon)

def p(no, id, name, about, el, shape, run, power=0., woes=None, prop=None, mana=None, hoi=None, hao=None, **args):
    el = el.split(); m, c, w = SHAPE[shape]; two = len(el) > 1
    s, pitch = SOUND[el[0]]
    assert id not in spells and no == len(spells)+1, (no, id)
    spells[id] = dict(no=no, name=name, about=about, elements=el, shape=shape, mana=mana or round(m*(2 if two and m < 30 else 1.7 if two else 1)), cooldown=round(20*(hoi or c*(1.6 if two else 1))),
                      wear=hao if hao is not None else max(2, w*2) if two else w, power=power, run=run, woes=woes, prop=prop, sound=s, pitch=pitch, args={k: round(float(v), 3) for k, v in args.items()})

khoi('da_chay', 'magma_block', to=2.2, quay=9, sang=True); khoi('tan_lua', 'magma_block', to=.45, sang=True)
khoi('nui_lua', 'blackstone', 'magma_block', to=1.5, sang=True, nhon=.6); khoi('nhu_bang', 'blue_ice', 'packed_ice', 'packed_ice', to=.62, nhon=.6)
khoi('nhu_roi', 'packed_ice', to=.6, quay=12); khoi('vach_bang', 'ice', 'packed_ice', dac=True); khoi('bang_noi', 'packed_ice', dac=True); khoi('chan_bang', 'ice', to=.85)
khoi('quan_tai', 'blue_ice', 'ice', to=1.1); khoi('mat_bang', 'light_blue_stained_glass', to=.25); khoi('bong_nuoc', 'light_blue_stained_glass', to=1.5, quay=2)
khoi('hon_da', 'cobblestone', to=.7, quay=11); khoi('vien_da', 'mossy_cobblestone', to=.45, quay=8); khoi('tang_nui', 'stone', to=3, quay=5); khoi('cot_da', 'cobblestone', 'stone', 'andesite', dac=True, nhon=.92)
khoi('luy_dat', 'packed_mud', 'packed_mud', dac=True); khoi('hom_dat', 'rooted_dirt', to=.7); khoi('gai', 'sweet_berry_bush[age=3]', to=1.1); khoi('go_lon', 'oak_log[axis=y]', to=1.2, quay=6)
khoi('rao_song', 'mangrove_roots', 'flowering_azalea_leaves[persistent=true]', dac=True); khoi('hoa_thit', 'moss_block', 'flowering_azalea', to=.7)
khoi('re', 'mangrove_roots', to=.9); khoi('cau_sam', 'sea_lantern', to=.8, quay=14, sang=True); khoi('coc_set', 'cut_copper', 'lightning_rod', 'lightning_rod', to=.55)
khoi('guong', 'tinted_glass', 'glass', dac=True, sang=True); khoi('lang_kinh', 'amethyst_block', 'light_blue_stained_glass', 'light_blue_stained_glass', sang=True, nhon=.7); khoi('den_moi', 'lantern', to=1.1, sang=True)
khoi('bong_sang', 'yellow_stained_glass', 'white_stained_glass', 'white_stained_glass', 'ochre_froglight', to=.48, sang=True)
khoi('tui_gio', 'white_wool', to=.5, quay=6); khoi('min', 'sea_lantern', to=.35, quay=10, sang=True); khoi('nam', 'red_mushroom', to=1.2, sang=True)
khoi('cay_den', 'birch_log', 'birch_log', 'birch_log', 'ochre_froglight', to=.75, sang=True); khoi('tinh_the', 'amethyst_cluster[facing=up]', to=1.2, sang=True); khoi('ho_dien', 'light_blue_stained_glass', to=.3, sang=True)

# ---- Hỏa
p(1, 'hoa_cau', 'Hỏa Cầu', 'Quả cầu lửa nổ khi chạm.', 'fire', 'bolt', 'shot', 1.9, burst=2)
p(2, 'hoi_tho_lo_ren', 'Hơi Thở Lò Rèn', 'Giữ chuột trái để phun lửa liên tục.', 'fire', 'spread', 'breath', tick=.32, every=5, time=40, reach=6, cone=.74, upkeep=1.4)
p(3, 'loc_tan_tro', 'Lốc Tàn Tro', 'Cột lửa quay tại chỗ, to dần lên.', 'fire', 'swirl', 'zone', tick=.26, radius=2.4, time=110, grow=.5, swirl=1)
p(4, 'thien_thach', 'Thiên Thạch', 'Tảng đá cháy rơi sau hai giây, để lại hố lửa.', 'fire', 'fall', 'fall', 3.5, prop='da_chay', delay=40, radius=3.4, leave=60, ember=.1)
p(5, 'mach_phun', 'Mạch Phun', 'Dung nham bắn lên dưới chân quái.', 'fire', 'rise', 'erupt', 2.5, prop='tan_lua', delay=10, radius=2.1)
p(6, 'ao_than_hong', 'Áo Than Hồng', 'Đỡ đau một chút, ai đánh gần bạn thì bị bỏng.', 'fire', 'guard', 'armor', taken=.82, reflect=.45, time=200)
p(7, 'rao_lua', 'Rào Lửa', 'Đi qua là cháy, đạn bay tới cũng bị đốt.', 'fire', 'wall', 'wall', **{'pass': .36}, length=6, time=140, tall=2)
p(8, 'an_moi_lua', 'Ấn Mồi Lửa', 'Quái giẫm vào thì nổ, các ấn gần nhau nổ dây chuyền.', 'fire', 'trap', 'trap', 1.9, prop='tan_lua', chain=1, radius=2.6)
p(9, 'roi_lua', 'Roi Lửa', 'Quấn một mục tiêu rồi giật nó ngã về phía bạn.', 'fire', 'bind', 'bind', 1.3, 'stun:16', pull=1, time=12)
p(10, 'buoc_tan_lua', 'Bước Tàn Lửa', 'Lao tới, để lại vệt cháy sau lưng.', 'fire', 'rush', 'dash', .8, leave=60, ember=.1, radius=1.4)
# ---- Băng
p(11, 'mui_bang', 'Mũi Băng', 'Ba mảnh băng nhọn, trúng đủ ba thì quái khựng lại.', 'ice', 'bolt', 'shot', .78, count=3, spread=2.2, full=3, fullstun=16, look=.55, speed=1.6, poise=5)
p(12, 'hoi_suong_gia', 'Hơi Sương Giá', 'Làm buốt cả đám, mặt đất trơn trượt một lúc.', 'ice', 'spread', 'cone', 1.5, 'slow:70', leave=80, ember=0, radius=2.6)
p(13, 'bao_tuyet_nho', 'Bão Tuyết Nhỏ', 'Vùng tuyết mù, quái bên trong mất dấu bạn.', 'ice', 'swirl', 'zone', 0, 'lose:25', tick=.24, radius=3.8, time=120)
p(14, 'mua_nhu_bang', 'Mưa Nhũ Băng', 'Nhũ băng rơi liên tiếp rồi cắm lại dưới đất.', 'ice', 'fall', 'fall', 1.05, prop='nhu_roi', count=7, gap=5, delay=18, radius=1.9, scatter=2.6, stay=60, poise=5)
p(15, 'gai_bang', 'Gai Băng', 'Hàng gai mọc thẳng về phía trước.', 'ice', 'rise', 'erupt', 2.6, prop='nhu_bang', line=8, radius=2.2, stay=40)
p(16, 'vo_bang', 'Vỏ Băng', 'Chịu trọn một đòn rồi vỡ, văng mảnh ra quanh.', 'ice', 'guard', 'armor', 1.3, absorb=1, burst=3, time=260)
p(17, 'vach_bang', 'Vách Băng', 'Tường trong suốt, phép của bạn vẫn bắn xuyên qua.', 'ice', 'wall', 'wall', prop='vach_bang', length=5, time=160, tall=2)
p(18, 'mat_ho_gia', 'Mặt Hồ Giả', 'Mặt băng mỏng, quái giẫm lên thì sụp và kẹt chân.', 'ice', 'trap', 'trap', 1.5, 'root:36', 'mat_bang', radius=2.4)
p(19, 'cum_bang', 'Cùm Băng', 'Đóng băng mục tiêu, đánh mạnh vào thì vỡ và đau thêm.', 'ice', 'bind', 'bind', 1.1, 'freeze:56', 'chan_bang', time=56)
p(20, 'truot_bang', 'Trượt Băng', 'Chạy trên đường băng của mình, lướt được cả mặt nước.', 'ice', 'rush', 'slide', prop='bang_noi', time=100)
# ---- Phong
p(21, 'phong_nhan', 'Phong Nhận', 'Lưỡi gió xuyên nhiều mục tiêu, gây chảy máu.', 'wind', 'bolt', 'shot', 1.75, 'bleed:4', pierce=1, speed=1.7)
p(22, 'cuong_phong', 'Cuồng Phong', 'Thổi bay cả đám, đẩy xuống vực được.', 'wind', 'spread', 'cone', 1.5, push=2.4, reach=7, wave=1)
p(23, 'voi_rong', 'Vòi Rồng', 'Nhấc bổng quái nhẹ lên không.', 'wind', 'swirl', 'zone', 0, 'lift:0.55:26', tick=.3, radius=2.5, time=90, swirl=1, pull=.05)
p(24, 'ap_khi', 'Áp Khí', 'Khối gió đè xuống, ghim quái bay xuống đất.', 'wind', 'fall', 'fall', 3.6, 'slow:60 stun:10', delay=18, radius=3)
p(25, 'cot_gio', 'Cột Gió', 'Hất tung mục tiêu. Bạn hoặc đồng đội đứng vào thì nhảy vọt lên.', 'wind', 'rise', 'erupt', 2, 'lift:0.8:30', delay=6, radius=2.2, boost=1)
p(26, 'man_gio', 'Màn Gió', 'Làm lệch tên và đạn bay tới.', 'wind', 'guard', 'armor', deflect=1, taken=.92, time=200)
p(27, 'tuong_gio', 'Tường Gió', 'Chặn đạn từ phía trước, đạn của bạn bay qua thì mạnh thêm.', 'wind', 'wall', 'wall', boost=1, length=6, time=220, tall=3)
p(28, 'tui_gio', 'Túi Gió', 'Giẫm vào thì bị bắn ngược lên trời.', 'wind', 'trap', 'trap', 1.5, 'lift:1.0:34', 'tui_gio', radius=2.3)
p(29, 'gong_khi', 'Gông Khí', 'Giữ mục tiêu lơ lửng trong vài giây.', 'wind', 'bind', 'bind', 1.2, 'lift:0.45:56', time=56)
p(30, 'dap_gio', 'Đạp Gió', 'Bật nhảy thêm lần nữa giữa không trung, rơi không đau.', 'wind', 'rush', 'leap', up=.95, feather=110)
# ---- Thủy
p(31, 'thuy_dan', 'Thủy Đạn', 'Viên nước nén, làm mục tiêu ướt.', 'water', 'bolt', 'shot', 2.3, burst=1.3, push=.5)
p(32, 'song_do', 'Sóng Đổ', 'Con sóng cuốn quái lùi lại và dập lửa.', 'water', 'spread', 'cone', 1.7, push=1.7, reach=7, wave=1)
p(33, 'xoay_nuoc', 'Xoáy Nước', 'Hút quái vào giữa.', 'water', 'swirl', 'zone', tick=.32, radius=4, time=100, pull=.1)
p(34, 'mua_goi', 'Mưa Gọi', 'Mưa cả vùng nhỏ trong 20 giây, quái bên trong đều ướt và chậm.', 'water', 'fall', 'zone', 0, 'slow:30', mana=26, hoi=24, hao=3, tick=.12, every=20, radius=6.5, time=400, rain=1, douse=1, range=20)
p(35, 'suoi_phun', 'Suối Phun', 'Cột nước đẩy quái lên và để lại vũng nước.', 'water', 'rise', 'erupt', 2.6, 'lift:0.6:22', delay=8, radius=2.1, leave=70, ember=.05)
p(36, 'mang_nuoc', 'Màng Nước', 'Giảm đau, xóa cháy và rửa sạch độc.', 'water', 'guard', 'armor', taken=.8, cleanse=1, time=200)
p(37, 'thac_chan', 'Thác Chắn', 'Màn nước chặn đạn và làm chậm ai đi qua.', 'water', 'wall', 'wall', 0, 'slow:40', **{'pass': .14}, length=6, time=220, tall=3)
p(38, 'vung_lay', 'Vũng Lầy', 'Quái lún dần, càng ở lâu càng đau.', 'water', 'trap', 'trap', .7, 'slow:40', leave=100, ember=.14, radius=2.8, prop='ho_dien')
p(39, 'nguc_nuoc', 'Ngục Nước', 'Nhốt mục tiêu trong quả cầu nước.', 'water', 'bind', 'bind', .9, 'root:60', 'bong_nuoc', time=70, tick=.25)
p(40, 'hoa_dong', 'Hóa Dòng', 'Tan thành nước, lướt qua giữa đám quái mà không trúng đòn.', 'water', 'rush', 'dash', .5, speed=1.2, time=8, safe=9, hoi=7)
# ---- Thổ
p(41, 'nem_da', 'Ném Đá', 'Nhổ một khối đá dưới chân rồi phóng đi.', 'earth', 'bolt', 'shot', 2.5, prop='hon_da', thrown=1, gravity=.03, look=1, speed=1.3, poise=20, push=.7)
p(42, 'dia_chan', 'Địa Chấn', 'Mặt đất rung thành sóng, làm ngã quái đang chạy.', 'earth', 'spread', 'cone', 1.7, 'stun:12', wave=1, reach=7, poise=20)
p(43, 'vanh_da', 'Vành Đá', 'Đá bay quanh bạn, bấm chuột trái để bắn từng viên.', 'earth', 'swirl', 'orbit', 1.05, prop='vien_da', thrown=1, look=1, count=4, tick=.1, time=240)
p(44, 'nui_lo', 'Núi Lở', 'Khối đá lớn rơi xuống, phá thế cực mạnh.', 'earth', 'fall', 'fall', 4.2, prop='tang_nui', delay=34, radius=3, poise=60)
p(45, 'cot_da', 'Cột Đá', 'Cột đá trồi lên hất quái. Ngắm xuống chân mình thì nó nâng bạn lên.', 'earth', 'rise', 'pillar', 2.8, 'lift:0.6:20', 'cot_da', radius=1.9, stay=120)
p(46, 'giap_da', 'Giáp Đá', 'Rất cứng nhưng đi chậm.', 'earth', 'guard', 'armor', taken=.62, heavy=1, time=200)
p(47, 'luy_dat', 'Lũy Đất', 'Tường dày, đứng lâu.', 'earth', 'wall', 'wall', prop='luy_dat', length=5, time=260, tall=2)
p(48, 'ho_sut', 'Hố Sụt', 'Đất sập khi quái đi qua.', 'earth', 'trap', 'trap', 1.8, 'root:28', 'hom_dat', radius=2.2, poise=24)
p(49, 'chon_chan', 'Chôn Chân', 'Đất ngậm lấy chân mục tiêu.', 'earth', 'bind', 'bind', 1.4, 'root:70', 'hom_dat', time=70)
p(50, 'don_tho', 'Độn Thổ', 'Chui xuống đất và trồi lên phía trước.', 'earth', 'rush', 'burrow', .9, range=8, hoi=8)
# ---- Mộc
p(51, 'hat_gai', 'Hạt Gai', 'Hạt cắm vào quái rồi nảy mầm, rút máu dần cho bạn.', 'wood', 'bolt', 'shot', 1.35, 'seed:5', leech=.012, look=.6, speed=1.6)
p(52, 'phan_me', 'Phấn Mê', 'Phấn hoa làm quái lơ mơ, hay đánh trượt.', 'wood', 'spread', 'cone', 1, 'daze:90', reach=7)
p(53, 'bao_la', 'Bão Lá', 'Lá sắc bay quanh một vùng.', 'wood', 'swirl', 'zone', tick=.34, radius=3.2, time=110, swirl=1)
p(54, 'co_thu_do', 'Cổ Thụ Đổ', 'Thân cây lớn đổ xuống theo hướng bạn nhìn.', 'wood', 'fall', 'topple', 3.6, 'stun:14', 'go_lon', delay=22, length=8, poise=40)
p(55, 'rung_gai', 'Rừng Gai', 'Bụi gai mọc nhanh, quái đứng trong đó đau liên tục.', 'wood', 'rise', 'erupt', .9, 'slow:30', 'gai', delay=6, radius=3, many=7, stay=110, leave=100, ember=.2)
p(56, 'vo_cay', 'Vỏ Cây', 'Da hóa vỏ cây, hồi máu chậm.', 'wood', 'guard', 'armor', taken=.86, mend=.01, time=240)
p(57, 'rao_song', 'Rào Sống', 'Hàng cây dày, đứng rất lâu.', 'wood', 'wall', 'wall', prop='rao_song', length=5, time=300, tall=2)
p(58, 'hoa_an_thit', 'Hoa Ăn Thịt', 'Bông hoa nằm im, ngoạm con quái đầu tiên tới gần.', 'wood', 'trap', 'trap', 2.9, 'root:20', 'hoa_thit', single=1, trigger=1.9, radius=2.2, time=900, leech=.02)
p(59, 're_quan', 'Rễ Quấn', 'Rễ trói nhiều con cùng lúc.', 'wood', 'bind', 'bind', 1, 'root:46', 're', many=4, radius=3.6, time=50)
p(60, 'du_day_leo', 'Đu Dây Leo', 'Phóng dây leo bám vào cây hoặc vách đá rồi kéo mình tới.', 'wood', 'rush', 'grapple', range=18)
# ---- Lôi
p(61, 'loi_tien', 'Lôi Tiễn', 'Tia chớp tới ngay lập tức.', 'thunder', 'bolt', 'ray', 2.05, range=22)
p(62, 'chuoi_set', 'Chuỗi Sét', 'Nhảy qua nhiều con, xa hơn nếu chúng bị ướt.', 'thunder', 'spread', 'chain', 1.75, hops=4)
p(63, 'qua_cau_sam', 'Quả Cầu Sấm', 'Cầu sét trôi chậm, giật mọi thứ ở gần.', 'thunder', 'swirl', 'zone', prop='cau_sam', tick=.33, radius=2.7, time=110, drift=.05, tall=1)
p(64, 'thien_loi', 'Thiên Lôi', 'Sét đánh thẳng xuống, mạnh nhất lúc trời bão.', 'thunder', 'fall', 'fall', 3.7, 'stun:10', bolt=1, delay=14, radius=2.5)
p(65, 'cot_thu_loi', 'Cột Thu Lôi', 'Cắm cọc sét, các phép Lôi sau tự chạy về đó.', 'thunder', 'rise', 'rod', 1.6, prop='coc_set', time=300, radius=2.4)
p(66, 'ao_dien', 'Áo Điện', 'Ai chạm vào bạn thì bị giật bật ra.', 'thunder', 'guard', 'armor', taken=.88, reflect=.35, bounce=1.3, time=200)
p(67, 'luoi_dien', 'Lưới Điện', 'Hai cọc nối nhau bằng dây sét.', 'thunder', 'wall', 'wall', prop='coc_set', posts=1, **{'pass': .34}, length=6, time=160, tall=2)
p(68, 'min_sam', 'Mìn Sấm', 'Nổ choáng và làm quái lảo đảo đánh trượt.', 'thunder', 'trap', 'trap', 1.7, 'stun:22 daze:70', 'min', radius=2.5)
p(69, 'te_liet', 'Tê Liệt', 'Mục tiêu giật từng hồi, không ra nổi đòn nặng.', 'thunder', 'bind', 'bind', 1, 'stun:12', time=82, tick=.2)
p(70, 'chop_buoc', 'Chớp Bước', 'Dịch chuyển ngay một đoạn ngắn.', 'thunder', 'rush', 'blink', .6, range=7, hoi=6)
# ---- Quang
p(71, 'tia_rang', 'Tia Rạng', 'Giữ chuột trái: luồng sáng xuyên thẳng, càng lâu càng nóng.', 'light', 'bolt', 'beam', hoi=3, tick=.33, every=5, time=40, range=20, upkeep=1.3)
p(72, 'loa_mat', 'Lóa Mắt', 'Chớp sáng làm cả đám mù vài giây.', 'light', 'spread', 'cone', 1, 'daze:80 lose:30', reach=7, cone=.5)
p(73, 'vong_nhat', 'Vòng Nhật', 'Đĩa sáng bay đi rồi quay về tay.', 'light', 'swirl', 'shot', 1.7, pierce=1, back=1, life=28, speed=.9, look=1.3, mana=18, hoi=6, hao=1)
p(74, 'cot_nang', 'Cột Nắng', 'Cột nắng thiêu quái, bóng ma đau hơn hẳn.', 'light', 'fall', 'fall', 3.3, delay=16, radius=2.6, leave=80, ember=.12)
p(75, 'mach_sang', 'Mạch Sáng', 'Vân Mạch dưới đất sáng lên rồi vỡ thành tia.', 'light', 'rise', 'erupt', 2.5, prop='tinh_the', line=9, radius=2.2, stay=24)
p(76, 'hao_quang', 'Hào Quang', 'Soi sáng, xóa lời nguyền và làm rát quái đứng gần.', 'light', 'guard', 'armor', taken=.86, cleanse=1, aura=.09, radius=3, see=1, time=240)
p(77, 'guong_sang', 'Gương Sáng', 'Phản lại đạn bắn vào.', 'light', 'wall', 'wall', prop='guong', block=2, length=4, time=120, tall=2)
p(78, 'den_moi', 'Đèn Mồi', 'Ngọn đèn giả dụ quái tới rồi chớp nổ.', 'light', 'trap', 'trap', 1.7, 'daze:60', 'den_moi', lure=1, radius=2.8)
p(79, 'xich_sang', 'Xích Sáng', 'Buộc hai con quái vào nhau, đánh một con thì con kia cũng đau.', 'light', 'bind', 'bind', 1.3, 'root:20', many=2, radius=6, link=1, time=160)
p(80, 'anh_gia', 'Ảnh Giả', 'Bạn vụt đi, để lại một bóng sáng cho quái đánh.', 'light', 'rush', 'decoy', prop='bong_sang', time=90, hoi=12, mana=16)
# ---- Hòa hệ
p(81, 'man_hoi_nuoc', 'Màn Hơi Nước', 'Sương nóng che mắt cả vùng.', 'fire ice', 'spread', 'zone', 0, 'lose:30 daze:40', tick=.2, radius=4.8, time=150, range=10, bare=1)
p(82, 'soc_nhiet', 'Sốc Nhiệt', 'Làm giáp quái nứt, đòn sau đau hơn.', 'fire ice', 'bolt', 'shot', 3, 'crack:120', hoi=5, look=1)
p(83, 'bao_lua', 'Bão Lửa', 'Lốc lửa tự đi về phía quái.', 'fire wind', 'swirl', 'zone', tick=.34, radius=3, time=140, chase=.14, swirl=1)
p(84, 'canh_phuong', 'Cánh Phượng', 'Bay lên và lượn một đoạn.', 'fire wind', 'rush', 'leap', .9, up=1.05, glide=80, feather=140, radius=2.6, hoi=12)
p(85, 'nui_lua_con', 'Núi Lửa Con', 'Miệng núi nhỏ phun đá cháy trong 8 giây.', 'fire earth', 'rise', 'erupt', 1.6, prop='nui_lua', delay=10, radius=3, again=8, every=20, tick=.42)
p(86, 'giap_dung_nham', 'Giáp Dung Nham', 'Cứng như đá và làm bỏng kẻ đánh.', 'fire earth', 'guard', 'armor', taken=.64, reflect=.5, heavy=1, time=220)
p(87, 'nam_no', 'Nấm Nổ', 'Nấm mọc thêm theo thời gian rồi nổ cả đám.', 'fire wood', 'trap', 'trap', 2.1, prop='nam', grow=1, radius=3.3, time=1200)
p(88, 'thien_phat', 'Thiên Phạt', 'Sét đánh xuống và nổ thành vòng lửa.', 'fire thunder', 'fall', 'fall', 4.4, bolt=1, delay=20, radius=4, leave=50, ember=.12)
p(89, 'bao_tuyet_lon', 'Bão Tuyết Lớn', 'Phủ trắng một vùng rộng, quái đứng lâu thì đông cứng.', 'ice wind', 'swirl', 'zone', 0, 'slow:40', tick=.22, radius=6, time=180, chill=7)
p(90, 'song_dong_cung', 'Sóng Đông Cứng', 'Sóng ập tới rồi hóa băng ngay khi trúng.', 'ice water', 'spread', 'cone', 2, 'freeze:40', reach=8, wave=1)
p(91, 'lang_kinh', 'Lăng Kính', 'Một phép Bắn bay qua tách thành bảy tia.', 'ice light', 'wall', 'wall', prop='lang_kinh', split=7, block=0, length=3, time=300, tall=2.4)
p(92, 'quan_tai_bang', 'Quan Tài Băng', 'Nhốt một mục tiêu lớn, boss thì chỉ chậm đi.', 'ice earth', 'bind', 'bind', 2, 'freeze:80', 'quan_tai', time=80)
p(93, 'mat_bao', 'Mắt Bão', 'Gọi mây giông, sét đánh theo nơi bạn nhìn.', 'wind thunder', 'fall', 'fall', 1.2, bolt=1, follow=1, count=6, gap=12, delay=10, radius=2.2, scatter=.8, poise=8)
p(94, 'van_la_xuyen', 'Vạn Lá Xuyên', 'Lá sắc bay nối nhau theo hướng bạn nhìn.', 'wind wood', 'bolt', 'shot', .32, 'bleed:3', count=12, gap=1, spread=8, look=.45, speed=1.7, poise=3, hoi=5)
p(95, 'bao_cat', 'Bão Cát', 'Mù mắt và mài mòn giáp.', 'wind earth', 'spread', 'cone', 1.9, 'daze:70 crack:100', reach=8, wave=1)
p(96, 'ho_dien', 'Hồ Điện', 'Vũng nước tích điện, giật mọi con bước vào.', 'water thunder', 'trap', 'trap', 1.6, prop='ho_dien', leave=130, ember=.24, radius=3)
p(97, 'suoi_nguon', 'Suối Nguồn', 'Vòng cỏ hoa hồi máu cho cả nhóm.', 'water wood', 'guard', 'zone', 0, here=1, tick=0, radius=4.5, time=200, mend=.02, douse=1, bare=1)
p(98, 'cat_lun', 'Cát Lún', 'Cả vùng đất hóa lỏng và hút xuống.', 'water earth', 'swirl', 'zone', 0, 'slow:30', tick=.3, radius=4.8, time=140, pull=.08)
p(99, 'cay_den_troi', 'Cây Đèn Trời', 'Cây sáng mọc lên, hồi mana cho người đứng gần.', 'wood light', 'rise', 'lanterntree', prop='cay_den', mana=30, hoi=60, time=200, give=42, tick=.1, radius=4.5)
p(100, 'thuong_binh_minh', 'Thương Bình Minh', 'Ngọn thương sáng cực mạnh, gần như chắc chắn nứt trượng.', 'thunder light', 'bolt', 'ray', 7.5, mana=60, hoi=45, hao=40, range=30, pierce=1, burst=2.5)

assert len(spells) == 100
json.dump(dict(spells=spells, props=props), open(O, 'w'), ensure_ascii=False, indent=1)
print(len(spells), 'phép,', len(props), 'hình')

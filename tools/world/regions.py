"""Bảng vùng đất của Vaeloria. Mọi script vẽ bản đồ và sinh file biome đều đọc từ đây."""
# Toàn bộ bản đồ được vẽ ở KHUNG GỐC, Aurelia nằm phía đông. Khi ghi file cho game, orient.py xoay cả thế giới một phần tư vòng
# (đông thành nam) để đúng lore: Aurelia phía nam, Kazenori đông, Qasir tây, Skjold bắc.
# K: (a, b, m): u là hướng ra biển, v là hướng ngang, m = -1 là lật ngang để cửa ải nằm đúng góc.
# Hệ số giãn khoảng cách mỗi chiều. Muốn đổi cỡ đại lục thì chỉ sửa GIAN (nên là bội của 0,125), rồi chạy lại từ worldmap.py.
# Mọi tọa độ viết tay trong tools/world vẫn theo bản vẽ gốc 3072; gian.py lo việc dời từng cụm tới chỗ mới, nhà cửa giữ nguyên cỡ.
import os
GIAN = 1 if os.environ.get('GOC') else 2.0
GOC_SIZE = 3072
SIZE = int(round(GOC_SIZE * GIAN))
HALF = SIZE // 2
SEA = 63
K = dict(aurelia=(1, 0, 1), kazenori=(0, -1, -1), qasir=(0, 1, 1), skjold=(-1, 0, -1))

# id: (tên, vương quốc, cấp thấp, cấp cao, (u, v) các điểm gieo, đáy thung lũng, độ nhô của núi đồi, độ gắt vách 0..1, dự phòng)
R = {
 'solbrook':   ('Thung lũng Solbrook', 'aurelia', 1, 4, [(1080, -480), (1190, -560)], 66, 32, 0.08, 0),
 'wheat':      ('Đồng Lúa Vàng', 'aurelia', 3, 6, [(790, -350), (900, -260), (690, -300)], 67, 13, 0, 0),
 'willow':     ('Sông Liễu', 'aurelia', 4, 7, [(930, -30), (760, -90), (1130, -60)], 65, 11, 0, 0),
 'maple':      ('Rừng Phong Lâm', 'aurelia', 5, 8, [(1190, 210), (1080, 260)], 69, 60, 0.25, 0),
 'windhill':   ('Cao Nguyên Cối Gió', 'aurelia', 6, 9, [(520, -200), (560, -60)], 78, 82, 0.85, 0),
 'reedmarsh':  ('Đầm Sậy', 'aurelia', 7, 10, [(1080, 560), (1190, 480)], 64, 5, 0, 0),
 'whitestone': ('Đồi Đá Trắng', 'aurelia', 8, 12, [(700, 340), (820, 470), (560, 200)], 72, 88, 0.75, 0),
 'tea':        ('Bậc Thang Trà', 'kazenori', 10, 13, [(1100, -480)], 72, 66, 0.3, 0),
 'bamboo':     ('Rừng Trúc Khê', 'kazenori', 11, 14, [(860, -400)], 70, 58, 0.2, 0),
 'mistriver':  ('Sông Sương', 'kazenori', 12, 16, [(820, 0), (1120, 0)], 67, 62, 0.7, 0),
 'redkiln':    ('Lò Gốm Đỏ', 'kazenori', 13, 16, [(1130, 420)], 70, 44, 0.4, 0),
 'jadekarst':  ('Thạch Lâm Ngọc Thép', 'kazenori', 15, 19, [(830, 400)], 70, 40, 0.8, 0),
 'lanternlake':('Đầm Đèn Giấy', 'kazenori', 16, 19, [(560, 250)], 64, 8, 0, 0),
 'torii':      ('Đỉnh Torii', 'kazenori', 18, 22, [(520, -160)], 88, 135, 0.6, 0),
 'redgorge':   ('Hẻm Đá Đỏ', 'qasir', 20, 23, [(1120, -460)], 72, 92, 1, 0),
 'nomad':      ('Thảo Nguyên Du Mục', 'qasir', 21, 24, [(840, -380)], 70, 18, 0, 0),
 'datepalm':   ('Vườn Chà Là', 'qasir', 22, 26, [(1150, 0)], 66, 10, 0, 0),
 'claybazaar': ('Đất Chợ Vòm', 'qasir', 24, 27, [(780, 0)], 70, 16, 0.35, 0),
 'quicksand':  ('Biển Cát Lún', 'qasir', 26, 30, [(1090, 480)], 70, 10, 0, 0),
 'saltflat':   ('Đồng Muối Trắng', 'qasir', 27, 30, [(800, 420)], 67, 3, 0, 0),
 'amberheart': ('Lòng Hổ Phách', 'qasir', 29, 34, [(520, 80)], 72, 60, 0.8, 0),
 'snowpine':   ('Rừng Thông Tuyết', 'skjold', 32, 35, [(1100, 420)], 70, 72, 0.3, 0),
 'hotspring':  ('Thung Suối Nóng', 'skjold', 33, 36, [(850, 430)], 69, 56, 0.4, 0),
 'whitehunt':  ('Đồng Săn Trắng', 'skjold', 34, 38, [(780, 60)], 72, 16, 0, 0),
 'icebay':     ('Vịnh Băng', 'skjold', 36, 40, [(1200, -20)], 65, 34, 0.6, 0),
 'runeplateau':('Cao Nguyên Rune', 'skjold', 37, 41, [(900, -380)], 86, 84, 0.95, 0),
 'bellglacier':('Sông Băng Chuông', 'skjold', 39, 43, [(1130, -430)], 78, 120, 0.6, 0),
 'hearth':     ('Lò Sưởi', 'skjold', 40, 45, [(530, -60)], 86, 125, 0.6, 0),
}
OUT = {  # bốn hoang địa ở góc chéo, đúng hướng trong sách lore 03/05: Rừng Gãy đông nam, Đồi Muối tây nam, Thung Sương Giá đông bắc, Cánh Đồng Xương tây bắc
 # (khung nguồn: orient.py xoay (x, z) thành (-z, x) trong game). Bốn số cuối giữ theo góc để không đổi dáng núi Aurelia.
 'brokenwood': ('Rừng Gãy', 'wild', 14, 22, (1, -1), 70, 96, 0.5, 0),
 'saltbones':  ('Đồi Muối Hoang', 'wild', 22, 34, (1, 1), 68, 62, 0.4, 0),
 'frostvale':  ('Thung Sương Giá', 'wild', 34, 42, (-1, -1), 70, 48, 0.3, 0),
 'bonefield':  ('Cánh Đồng Xương', 'wild', 40, 45, (-1, 1), 68, 52, 0.4, 0),
}
EXTRA = {
 'rift':   ('Vết Nứt Aether', 'rift', 45, 45),
 'storm':  ('Biển Bão', 'sea', 1, 45),
 'river':  ('Dòng sông', 'sea', 1, 45),
 'road':   ('Đường cái', 'road', 1, 45),
 'town':   ('Khu dân cư', 'road', 1, 45),
}
IDS = list(R) + list(OUT) + list(EXTRA)
INDEX = {k: i for i, k in enumerate(IDS)}

# Khu dân cư: id: (tên, vương quốc, loại, (u, v), bán kính nền phẳng, cao nền hoặc None)
T = {
 'solbrook':   ('Làng Solbrook', 'aurelia', 'village', (1090, -480), 62, 68),
 'dongvang':   ('Làng Đồng Vàng', 'aurelia', 'village', (790, -340), 56, 71),
 'benlieu':    ('Thị trấn Bến Liễu', 'aurelia', 'town', (930, -40), 74, 67),
 'bachthanh':  ('Kinh đô Bạch Thành', 'aurelia', 'capital', (716, 350), 118, 94),
 'tramay':     ('Làng Trà Mây', 'kazenori', 'village', (1080, -470), 56, 78),
 'chaisuong':  ('Làng Chài Sương', 'kazenori', 'village', (1060, 60), 56, 66),
 'dengiay':    ('Thị trấn Đèn Giấy', 'kazenori', 'town', (640, 300), 74, 66),
 'torii':      ('Kinh đô Torii', 'kazenori', 'capital', (560, -170), 118, 118),
 'dumuc':      ('Tiền đồn Du Mục', 'qasir', 'village', (860, -390), 56, 78),
 'chala':      ('Làng Chà Là', 'qasir', 'village', (1130, 10), 56, 70),
 'chovom':     ('Thị trấn Chợ Vòm', 'qasir', 'town', (800, 0), 74, 74),
 'hophach':    ('Kinh đô Hổ Phách', 'qasir', 'capital', (500, 90), 110, 78),
 'thong':      ('Tiền đồn Thông', 'skjold', 'village', (1060, 430), 56, 78),
 'suoinong':   ('Làng Suối Nóng', 'skjold', 'village', (740, 380), 56, 74),
 'haidang':    ('Thị trấn Hải Đăng', 'skjold', 'town', (1120, 0), 74, 67),
 'losuoi':     ('Pháo đài Lò Sưởi', 'skjold', 'capital', (540, -60), 110, 112),
}

def world(kingdom, u, v):
    a, b, m = K[kingdom]; v = v * m
    return (a * u - b * v, b * u + a * v)

# Lớp phủ mặt đất theo độ dốc: 'mix' là pha loang mảng, 'bands' là các lớp ngang theo độ cao.
COVER = {
 'rock': dict(bands=['stone']*7+['andesite']*4+['stone']*6+['tuff']*2+['stone']*5+['andesite']*3),
 'moss': dict(bands=['stone']*6+['andesite']*4+['stone']*7+['mossy_cobblestone']+['tuff']*3+['stone']*5),
 'white': dict(bands=['calcite']*8+['diorite']*3+['calcite']*6+['smooth_sandstone']*2+['calcite']*5+['diorite']*2),
 'red':    dict(bands=['terracotta', 'red_sandstone', 'orange_terracotta', 'terracotta', 'brown_terracotta', 'red_sandstone', 'yellow_terracotta', 'terracotta', 'red_terracotta', 'orange_terracotta']),
 'amber':  dict(bands=['sandstone', 'smooth_sandstone', 'sandstone', 'cut_sandstone', 'yellow_terracotta', 'sandstone', 'smooth_sandstone', 'orange_terracotta']),
 'clay':   dict(bands=['terracotta', 'orange_terracotta', 'granite', 'terracotta', 'brown_terracotta', 'granite']),
 'ice':    dict(bands=['packed_ice', 'packed_ice', 'blue_ice', 'packed_ice', 'snow_block', 'packed_ice', 'stone']),
 'dark': dict(bands=['stone']*5+['deepslate']*4+['tuff']*3+['deepslate']*4+['andesite']*2),
 'void':   dict(bands=['blackstone', 'deepslate', 'smooth_basalt', 'blackstone', 'obsidian', 'deepslate', 'basalt']),
 'scree': dict(mix=['stone', 'andesite', 'gravel', 'gravel', 'gravel', 'gravel', 'coarse_dirt', 'grass_block']),
 'alpine': dict(mix=['stone', 'gravel', 'grass_block', 'grass_block', 'grass_block', 'grass_block', 'coarse_dirt']),
 'snow':   dict(mix=['stone', 'snow_block', 'snow_block', 'snow_block', 'snow_block', 'snow_block']),
 'pebble': dict(mix=['andesite', 'gravel', 'gravel', 'gravel', 'gravel', 'grass_block', 'grass_block', 'grass_block']),
 'bed':    dict(mix=['clay', 'gravel', 'gravel', 'gravel', 'stone', 'gravel', 'sand', 'sand']),
 'beach':  dict(mix=['sand', 'sand', 'sand', 'gravel', 'sand', 'sand']),
}

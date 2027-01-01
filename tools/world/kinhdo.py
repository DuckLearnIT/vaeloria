"""Ngoại Thành Bạch Thành: vòng thành mới phía tây, xây sau năm 398 cho người chạy sương. Tọa độ của cụm bachthanh.
Mỗi nhà có lý do để ở đó: phiên chợ dời ra ngoài vì trong thành hết chỗ, đấu trường là mỏ đá cũ, nhà ngục là hầm muối bỏ không."""
from aurelia import *
from house import Room

RED = Style(wall=PLASTER2, base=ASHLAR, trim='dark_oak', post='stripped_dark_oak_log', beam='dark_oak_log', plank='oak', door='dark_oak', **TILE)
WHT = lambda **k: Style(wall=MARBLE, base=ASHLAR, post='quartz_pillar', beam='stripped_dark_oak_log', trim='dark_oak', plank='dark_oak', door='dark_oak', **(k or SHINGLE))
STN = lambda: Style(wall=ASHLAR, base=ASHLAR, post='stripped_dark_oak_log', beam='dark_oak_log', trim='dark_oak', plank='spruce', door='dark_oak', **SLATE)
SAN = Patch(('sand', 5), ('coarse_dirt', 2), ('packed_mud', 1), ('gravel', 1), cell=5)
BAN = lambda: Style(wall=PLASTER, base=ASHLAR, trim='birch', post='stripped_birch_log', beam='birch_log', plank='birch', door='birch', **SHINGLE)
WALL2 = [(646, 268), (612, 264), (566, 246), (530, 240), (470, 240), (432, 274), (432, 316), (432, 424), (470, 464), (606, 464), (642, 428)]

def giap(f, x, y, z, face, k):
    m = dict(iron='iron', gold='golden', chain='chainmail', diamond='diamond')[k]; f.entity(x, y, z, 'armor_stand', face, 'NoBasePlate:1b,DisabledSlots:4144959,ArmorItems:['+','.join('{id:"minecraft:%s_%s",Count:1b}' % (m, p) for p in ('boots', 'leggings', 'chestplate', 'helmet'))+']')

# ------------------------------------------------------------------ thành và cổng
def cau_keo(w, x, z, n=10):
    """Hào nước trước Cổng Bắc và cầu kéo bằng gỗ sồi, xích treo lên hai tháp."""
    g = w.ground(x, z)
    if w.dry: return
    for X in range(x-34, x+35):
        for Z in range(z-n-4, z-3):
            d = max(abs(X-x)-30, 0)+max(z-n-1-Z, 0)*.9+max(Z-(z-5), 0)*.9
            if d > 3.4: continue
            gr = w.ground(X, Z); bot = g-5
            if d < 2: [w.put(X, y, Z, 'water' if y <= g-2 else 'air') for y in range(bot+1, max(gr, g)+3)]; w.put(X, bot, Z, Patch(('gravel', 3), ('clay', 2), ('mossy_cobblestone', 2), cell=3))
            else: [w.put(X, y, Z, COBBLE if y < g else 'polished_andesite') for y in range(bot, g+1)]; [w.put(X, y, Z, 'air') for y in range(g+1, gr+2)]
    for Z in range(z-n-4, z-2):
        for a in range(-2, 3): w.put(x+a, g, Z, log('stripped_dark_oak_log', 'x') if Z % 5 == 0 else 'dark_oak_planks'); [w.put(x+a, q, Z, 'air') for q in range(g+1, g+5)]
        if z-n-2 <= Z <= z-5:
            for a in (-3, 3): w.put(x+a, g, Z, stairs('dark_oak', 'east' if a < 0 else 'west', 'top'))
    for a in (-3, 3):
        for i in range(n): w.put(x+a, g+2+i*7//n, z-n-2+i, 'chain[axis=z]' if i % 2 else 'chain[axis=y]')
        w.put(x+a, g+1, z-n-3, 'chiseled_stone_bricks'); w.put(x+a, g+2, z-n-3, 'lantern[hanging=false]')
def thanh(w, t):
    rampart(w, WALL2)
    for i, (x, z) in enumerate([(612, 264), (566, 246), (470, 240), (432, 274), (432, 370), (432, 424), (470, 464), (540, 464), (606, 464)]):
        k = f'nt{i}'
        if w.dry: w.sites[k] = w.natural(x-3, z-3, x+3, z+3)+1; continue
        big = i not in (4, 7); f = Frame(w, x, w.sites[k], z, 0, Style(**SHINGLE)); round_tower(f, 0, 0, 4 if big else 3.4, 14 if big else 11, WALLW, WALLW, 'cone' if big else 'crown', (8,), m='dark_prismarine', h=9); f.p(0, 10, 0, 'lantern[hanging=false]')
    for nm, x, z, r in (('gB', 530, 240, 0), ('gT', 432, 316, 3), ('gTr', 620, 311, 3)):
        a, b = (12, 7) if r % 2 == 0 else (7, 12)
        if w.dry: w.sites[nm] = w.natural(x-5, z-3, x+5, z+4)+1; w.pad(x-a, z-b, x+a, z+b, w.sites[nm]-1, 8); w.busy.setdefault('street', []).append((x, z, 14)); continue
        f = Frame(w, *((x, w.sites[nm], z-2) if r == 0 else (x-2, w.sites[nm], z)), r); gatehouse(f); t.A.update({f'{nm}_{k}': v for k, v in f.anchors.items()})
        # thang từ trong thành leo lên mặt tường, cạnh tháp cổng
        for y in range(0, 12): f.p(-10, y, 6, 'ladder[facing=south]') if f.g(-10, y, 5).split('[')[0] not in ('air', 'dirt') else None
    cau_keo(w, 530, 238)

# ------------------------------------------------------------------ chợ, ngân hàng, hội
def cho_lon(f):
    """Khu Chợ Đá Trắng: nhà chợ mái vòm một gian thông, mỗi góc một quầy chuyên một thứ. 41 x 25."""
    f.s = WHT(); f.foundation(0, 0, 40, 24, floor=PAVE, clear=26); f.box(0, 1, 0, 40, 8, 24, 'air')
    for x in range(0, 41, 5):
        for z in (0, 24): f.box(x, 1, z, x, 7, z, 'quartz_pillar[axis=y]'); f.p(x, 1, z, 'chiseled_quartz_block')
        for z in (8, 16): f.box(x, 1, z, x, 9, z, 'stripped_dark_oak_log[axis=y]') if x not in (20,) else None
    for z in range(0, 25, 4):
        for x in (0, 40): f.box(x, 1, z, x, 7, z, 'quartz_pillar[axis=y]')
    for x in (0, 40): f.box(x, 1, 0, x, 2, 24, MARBLE); f.box(x, 1, 11, x, 3, 13, 'air')
    for z in (0, 24): f.box(0, 8, z, 40, 8, z, log('stripped_dark_oak_log', 'x')); [f.p(x+d, 7, z, stairs('dark_oak', 'west' if d > 0 else 'east', 'top')) for x in range(0, 41, 5) for d in (1, -1) if 0 < x+d < 40]
    for x in (0, 40): f.box(x, 8, 0, x, 8, 24, log('stripped_dark_oak_log', 'z'))
    for z in (8, 16): f.box(0, 9, z, 40, 9, z, log('stripped_dark_oak_log', 'x'))
    f.gable(0, 0, 40, 24, 9, ridge='x', over=2)
    for x in (10, 20, 30): f.p(x, 9, 12, F_('chandelier')); f.box(x, 10, 12, x, 14, 12, 'chain[axis=y]'); f.p(x, 7, 4, 'lantern[hanging=true]') if f.g(x, 8, 4) != 'air' else None
    f.box(1, 0, 11, 39, 0, 13, 'polished_andesite'); [f.p(x, 1, 12, 'light_gray_carpet' if x % 2 else 'white_carpet') for x in range(2, 39)]
    def gian(x0, z0, mau, ten, nguoi, mat, tuong):
        """Một gian 9 x 6: quầy quay ra lối giữa, tủ hàng sau lưng, mái bạt màu."""
        N = z0 < 12; zq = z0+5 if N else z0; zb = z0 if N else z0+5; d = 'south' if N else 'north'; s_ = -1 if N else 1
        for x in range(x0, x0+9):
            f.p(x, 1, zq, 'dark_oak_planks' if x in (x0, x0+8) else V('counter', 'dark_oak', d))
            f.p(x, 5, zq, f'{mau}_wool' if x % 2 else 'white_wool'); f.p(x, 5, zq+s_, f'{mau}_wool' if x % 2 else 'white_wool')
        f.p(x0+1, 1, zq, 'dark_oak_trapdoor[facing=%s,half=top,open=false]' % d)
        for x in (x0, x0+8): f.box(x, 2, zq, x, 4, zq, 'dark_oak_fence'); f.box(x, 1, zb, x, 4, zb, 'dark_oak_fence')
        for i, k in enumerate(mat): f.p(x0+2+i, 2, zq, F_(k, d) if ':' not in k else k[1:])
        for i, k in enumerate(tuong):
            if callable(k): k(x0+i, zb, d)
            elif k: f.p(x0+i, 1, zb, k if ':' in k or '[' in k else F_(k, d))
        f.p(x0+4, 5, zq+s_*2, slab('dark_oak', 'top')); f.p(x0+4, 4, zq+s_*2, 'lantern[hanging=true]')
        f.sign(x0+(2 if N else 6), 1, zq-s_, d, (list(ten)+['']*4)[:4], 'dark_oak'); f.mark(nguoi, x0+4, 1, zq+s_*2, 0 if N else 180); f.mark('mua_'+nguoi, x0+4, 1, zq-s_*2, 180 if N else 0)
    A_ = lambda k: (lambda x, z, d: giap(f, x, 1, z, d, k))
    gian(3, 2, 'blue', ('', 'GIÁP TRỤ', 'nhà Halden'), 'cho_giap', ['notes', 'candlestick'], [None, A_('chain'), None, A_('iron'), None, A_('gold'), None, 'royal_armor'])
    gian(15, 2, 'red', ('', 'VŨ KHÍ', 'kiếm, cung, thương'), 'cho_vukhi', ['rusty_swords', 'notes'], [None, 'weapon_rack', 'weapon_rack', None, 'weapon_rack', 'weapon_rack', 'training_dummy', 'weapon_rack'])
    gian(28, 2, 'green', ('', 'THẢO DƯỢC', 'và thuốc'), 'cho_thuoc', ['potions', 'mortar', 'flowers_vase', 'potions'], [None, V('bookcase', 'dark_oak', 'south'), 'basket_laundry', V('bookcase', 'dark_oak', 'south'), None, 'skep', V('dresser', 'dark_oak', 'south')])
    gian(3, 17, 'cyan', ('', 'ĐÁ QUÝ', 'xem bằng mắt'), 'cho_daquy', ['candlestick', 'notes', ':amethyst_cluster[facing=up]', ':small_amethyst_bud[facing=up]'], [None, 'minecraft:amethyst_block', None, 'minecraft:emerald_block', None, 'minecraft:lapis_block', 'chest[facing=north]'])
    gian(15, 17, 'orange', ('', 'NGUYÊN LIỆU', 'hiếm, không thử'), 'cho_hiem', ['broken_jars', 'honey_jars', 'oil_bowl'], [None, 'crate_ore', 'crate_coal', None, 'sack_pile', 'keg', 'barrel[facing=up]', 'crate_ore'])
    gian(28, 17, 'yellow', ('', 'ĐỒ KHO XA', 'bốn vương quốc'), 'cho_xa', ['cloth_bolts', 'incense_burner', 'paper_lantern_low', 'jug'], [None, 'cloth_bolts', 'basket_wool', None, 'saddle_stand', 'basket_apples', 'crate_fish'])
    for x, z in ((1, 9), (1, 15), (39, 9), (39, 15)): f.p(x, 1, z, V('bench', 'dark_oak', 'east' if x < 9 else 'west'))
    f.p(13, 1, 2, F_('sack_flour')); f.p(25, 1, 2, F_('keg')); f.p(26, 1, 2, F_('crate_carrots')); f.p(13, 1, 22, 'barrel[facing=up]'); f.p(25, 1, 22, F_('crate_cabbage'))
    f.mark('cho_loi', 20, 1, 12, 180); f.mark('cho_dao1', 11, 1, 12, 90); f.mark('cho_dao2', 31, 1, 11, 270); f.mark('cho_tuan', 20, 0, 27, 0)

def ngan_hang(f):
    """Nhà Băng Ấn Đồng: sảnh giao dịch, sàn đấu giá phía sau, hầm két dưới đất. 23 x 25, cửa nhìn bắc."""
    f.s = WHT(**SLATE); f.foundation(0, 0, 22, 24, floor='polished_andesite', clear=24); f.storey(0, 1, 0, 22, 6, 24, every=5); f.gable(0, 0, 22, 24, 7, ridge='z')
    f.box(1, 6, 1, 21, 6, 12, 'dark_oak_planks'); f.double(10, 1, 0, 'north'); steps_down(f, 8, 13, -1)
    for x in (8, 14): f.box(x, 1, -2, x, 5, -2, 'quartz_pillar[axis=y]')
    f.box(7, 6, -2, 15, 6, -1, 'smooth_quartz'); [f.p(x, 7, -2, 'stone_brick_wall') for x in range(7, 16)]
    for x in (3, 18): arch(f, x, 2, 0, 'north', 2, 3)
    for z in (4, 9, 16, 21): arch(f, 0, 2, z, 'west', 2, 3); arch(f, 22, 2, z, 'east', 2, 3)
    f.box(1, 1, 13, 21, 6, 13, PLASTER2); f.double(10, 1, 13, 'south')
    # sảnh: quầy có song sắt, hai bàn ghi sổ, ghế chờ
    for x0, x1, k in ((2, 7, 'bang_gui'), (15, 20, 'bang_doi')):
        for x in range(x0, x1+1): f.p(x, 1, 8, V('counter', 'dark_oak', 'north')); f.p(x, 2, 8, 'iron_bars' if x % 2 else F_('notes') if x % 4 == 0 else 'air'); f.p(x, 3, 8, 'iron_bars'); f.p(x, 4, 8, slab('dark_oak', 'top'))
        f.mark(k, (x0+x1)//2, 1, 10, 180); f.mark('khach_'+k, (x0+x1)//2, 1, 5, 0)
        for x in range(x0, x1+1, 2): f.p(x, 1, 12, V('bookcase', 'dark_oak', 'north')); f.p(x, 2, 12, V('bookcase', 'dark_oak', 'north'))
    f.sign(4, 4, 7, 'north', ['', 'GỬI KÉT', 'và LẤY RA', ''], 'dark_oak'); f.sign(17, 4, 7, 'north', ['', 'ĐỔI TIỀN', 'bốn vương quốc', ''], 'dark_oak')
    for x in (9, 13): f.p(x, 1, 3, 'potted_azalea_bush'); f.p(x, 1, 6, V('bench', 'dark_oak', 'east' if x < 10 else 'west'))
    [f.p(11, 5, z, F_('chandelier')) for z in (4, 9)]; f.rug(10, 1, 12, 11, 1, 'blue', 'yellow'); f.p(11, 1, 12, 'air')
    # sàn đấu giá: bục, búa, ghế xếp bậc
    f.box(7, 1, 21, 15, 1, 23, 'dark_oak_planks'); [f.p(x, 1, 20, stairs('dark_oak', 'south')) for x in range(7, 16)]; f.p(11, 2, 21, 'lectern[facing=north]'); f.p(9, 2, 22, 'dark_oak_planks'); f.p(9, 3, 22, 'decorated_pot[facing=north]'); f.p(13, 2, 22, 'dark_oak_planks'); f.p(13, 3, 22, 'light_blue_stained_glass')
    for z in (15, 17, 19):
        for x in (3, 4, 5, 6, 8, 9, 13, 14, 16, 17, 18, 19): f.p(x, 1, z, V('bench', 'dark_oak', 'south'))
    [f.p(x, 5, 18, F_('chandelier')) or f.box(x, 6, 18, x, 9, 18, 'chain[axis=y]') for x in (6, 16)]; f.box(8, 3, 23, 14, 6, 23, 'red_wool'); f.mark('dau_gia', 11, 2, 22, 180); f.mark('dau_khach1', 5, 1, 16, 0); f.mark('dau_khach2', 17, 1, 18, 0); f.mark('dau_dung', 11, 1, 18, 0)
    # hầm két
    f.box(1, -6, 2, 12, -6, 12, 'polished_deepslate'); f.box(0, -6, 1, 13, -1, 13, 'deepslate_tiles'); f.box(1, -5, 2, 12, -2, 12, 'air')
    f.box(1, 0, 10, 1, 0, 11, 'air')
    for i in range(6): f.p(1, -i, 11-i, stairs('deepslate_tile', 'south')); f.box(1, -i+1, 11-i, 1, 0 if i < 5 else -1, 11-i, 'air'); f.box(1, -6, 11-i, 1, -i-1, 11-i, 'deepslate_tiles')
    f.box(1, 0, 7, 1, 0, 11, 'air'); f.p(1, 0, 11, stairs('dark_oak', 'south'))
    for x in range(3, 13, 3):
        for z in (2, 12): f.p(x, -5, z, 'iron_block'); f.p(x, -4, z, 'chest[facing=%s]' % ('south' if z == 2 else 'north')); f.p(x+1, -5, z, 'chiseled_deepslate') if x < 12 else None
    f.box(6, -5, 5, 8, -5, 7, 'polished_deepslate'); f.p(7, -4, 6, 'gold_block'); f.p(6, -4, 6, F_('notes')); [f.p(x, -2, z, 'soul_lantern[hanging=true]') for x, z in ((4, 4), (10, 4), (4, 10), (10, 10))]; [f.p(x, -2, 7, 'lantern[hanging=true]') for x in (3, 7, 11)]; f.mark('ham_ket', 7, -5, 9, 0)

def tru_so(f, kieu):
    """Trụ sở hội: sảnh bảng việc, quầy tiếp, phòng trưởng hội trên lầu. 21 x 15, cửa nhìn bắc."""
    M = dict(maohiem=('green', 'GUILD', 'hunter'), thuongnhan=('yellow', '', 'scribe'), thoren=('red', '', 'mason'))[kieu]; c = M[0]; sd = dict(maohiem=710, thuongnhan=720, thoren=730)[kieu]
    f.s = dict(maohiem=STN(), thuongnhan=BAN(), thoren=RED)[kieu]; s = f.s; f.foundation(0, 0, 20, 14, clear=26); f.storey(0, 1, 0, 20, 5, 14, wall=ASHLAR if kieu != 'thuongnhan' else None, every=5); f.box(1, 5, 1, 19, 5, 13, s.plank+'_planks'); f.storey(0, 6, 0, 20, 9, 14, wall=PLASTER2, every=5); f.gable(0, 0, 20, 14, 10, ridge='x', over=1)
    f.double(9, 1, 0, 'north'); steps_down(f, 8, 11, -1); [f.window(x, 2, 0, 'north', 2, 2) for x in (3, 6, 13, 16)]; [f.window(x, 7, z, d, 2, 2, shutters=False) for x in (3, 8, 13, 17) for z, d in ((0, 'north'), (14, 'south'))]; [f.window(x, 2, z, d, 2, 2) for z in (4, 9) for x, d in ((0, 'west'), (20, 'east'))]
    banner(f, 8, 4, -1, 'north', c); banner(f, 11, 4, -1, 'north', c)
    R = Room(f, 1, 1, 19, 13, 1, sd, 4); R.door(9, 1, 'north'); R.door(10, 1, 'north'); f.stairway(19, 1, 12, 'north', 5, s.trim, clear=4); f.box(18, 6, 7, 18, 6, 12, s.trim+'_fence'); R.rect(17, 5, 19, 13)
    for x in range(6, 14): f.p(x, 1, 9, V('counter', s.trim, 'north'))      # quầy tiếp
    f.p(7, 2, 9, F_('notes')); f.p(9, 2, 9, F_('writing_set')); f.p(12, 2, 9, F_('candlestick')); R.rect(5, 7, 14, 13); f.mark(f'hoi_{kieu}', 10, 1, 11, 180); f.mark(f'khach_{kieu}', 10, 1, 6, 0)
    for x in range(7, 13): f.p(x, 1, 13, V('bookcase', s.trim, 'north')); f.p(x, 2, 13, V('bookcase', s.trim, 'north'))
    f.p(1, 2, 7, F_('note_wall', 'east')); f.p(1, 2, 8, F_('note_wall', 'east')); R.block((1, 7), (1, 8)); f.mark(f'bang_{kieu}', 3, 1, 7, 90)
    R.hearth(['west'], 3); R.table(s.trim, long=True); R.walls(M[2], 5); R.kit('tavern', items=['keg', 'keg']) if kieu == 'maohiem' else R.kit('store') if kieu == 'thuongnhan' else R.kit('mason')
    f.p(10, 4, 5, F_('chandelier')); R.rug(c if c != 'yellow' else 'orange', 'light_gray')
    if kieu == 'maohiem': [f.p(x, 1, 1, F_('weapon_rack', 'south')) for x in (2, 17)]; f.p(5, 3, 13, F_('wall_map', 'north')); f.p(14, 1, 12, F_('training_dummy'))
    if kieu == 'thuongnhan': f.p(5, 1, 13, F_('easel_map')); f.p(14, 1, 13, F_('crate_ore')); f.p(4, 1, 13, 'chest[facing=north]'); f.p(15, 1, 13, F_('cloth_bolts'))
    if kieu == 'thoren': f.p(5, 1, 13, 'anvil[facing=east]'); f.p(14, 1, 13, 'smithing_table'); f.p(4, 1, 13, F_('crate_coal'))
    U = Room(f, 1, 1, 17, 13, 6, sd+1, 3); U.rect(16, 6, 17, 13); f.box(11, 6, 1, 11, 8, 13, PLASTER); f.door(11, 6, 10, 'west'); U.rect(9, 9, 13, 11)
    U1 = Room(f, 1, 1, 10, 13, 6, sd+2, 3); U1.rect(8, 9, 10, 11); U1.kit('study'); U1.kit('scribe'); U1.bed(); U1.table(s.trim); U1.walls('scribe', 4); U1.curtains(); U1.rug()
    U2 = Room(f, 12, 1, 17, 6, 6, sd+3, 3); U2.kit('books'); U2.kit('store'); U2.lamp(); f.mark(f'truong_{kieu}', 6, 6, 6, 180)

# ------------------------------------------------------------------ quân sự
def dau_truong(w, t, cx, cz, R=21):
    """Đấu trường: mỏ đá trắng cũ được kê ghế quanh. Sân cát trũng, bốn bậc ngồi, hai cửa, ô của Viên Giám Đấu."""
    if w.dry: w.sites['dt'] = y = w.natural(cx-R, cz-R, cx+R, cz+R); w.pad(cx-R-6, cz-R-6, cx+R+6, cz+R+6, y, 7, True); w.busy.setdefault('street', []).append((cx, cz, R+8)); return
    G = w.sites['dt']; T = math.atan2; WD = 2
    for a, b in disk(R+6.4):
        d = math.hypot(a, b); x, z = cx+a, cz+b; gate = abs(a) <= WD and b > 0 or abs(a) <= 1 and b < 0
        if d <= R-6:
            for y in range(G-2, G+1): w.put(x, y, z, 'air')
            w.put(x, G-3, z, SAN); w.put(x, G-4, z, 'packed_mud')
        elif d <= R+4:
            lv = int((d-(R-6))//2)        # bậc ngồi: 0..4
            for y in range(G-4, G+1+lv): w.put(x, y, z, ASHLAR if y < G+lv else PAVE)
            w.put(x, G+1+lv, z, slab('smooth_stone', 'bottom') if int(d-(R-6)) % 2 == 0 and lv < 4 and not gate else 'air')
            if d < R-5.2 and not gate: w.put(x, G+1, z, 'stone_brick_wall')
            if gate:
                for y in range(G-2, G+6): w.put(x, y, z, 'air')
                k = max(0, min(3, int((R+4-d)//2.2))); w.put(x, G-k, z, PAVE); [w.put(x, y, z, ASHLAR) for y in range(G-4, G-k)]
                if d > R-4 : w.put(x, G+4, z, ASHLAR); w.put(x, G+5, z, PAVE)
        else:
            if gate: w.put(x, G, z, PAVE); continue
            top = 9 if d > R+5.3 else 8
            for y in range(w.ground(x, z)-1, G+top): w.put(x, y, z, WALLW)
            if d > R+5.3: ang = int((T(b, a)+math.pi)*(R+6)/2.2); w.put(x, G+top, z, WALLW if ang % 2 else 'air')
            else: w.put(x, G+5, z, 'air'), w.put(x, G+6, z, 'air'), w.put(x, G+7, z, 'air')
    f = Frame(w, cx, G, cz)
    for k in range(8):       # cột cờ và đuốc quanh sân
        an = k*math.tau/8+.39; a, b = round(math.cos(an)*(R+5)), round(math.sin(an)*(R+5)); f.box(a, 8, b, a, 13, b, 'dark_oak_log[axis=y]'); q = out(-a, -b); dx, dz = VEC[q]; f.p(a+dx, 13, b+dz, f'{"blue" if k % 2 else "white"}_wall_banner[facing={q}]'); f.p(a, 14, b, 'lantern[hanging=false]')
        a, b = round(math.cos(an+.39)*(R-5.6)), round(math.sin(an+.39)*(R-5.6)); f.p(a, 2, b, 'lantern[hanging=false]') if f.g(a, 1, b).startswith('stone_brick_wall') else None
    for a, b in ((-5, -6), (6, 4), (-7, 5), (5, -7)): f.box(a, -2, b, a, -1+(a+b) % 2, b, WALLW); f.p(a+1, -2, b, 'stone_brick_slab[type=bottom]')    # cột nấp trong sân
    for a in (-1, 0, 1): f.box(a, -2, -(R-6)+0, a, 0, -(R-6)+0, 'iron_bars')    # cửa thú
    # ô giám đấu ở phía tây, mái vải
    bx = -(R+1); f.box(bx-2, 4, -3, bx+2, 4, 3, 'polished_andesite'); [f.box(a, 5, b, a, 7, b, 'dark_oak_fence') for a in (bx-2, bx+2) for b in (-3, 3)]; [f.p(a, 8, b, 'blue_wool' if b % 2 else 'white_wool') for a in range(bx-2, bx+3) for b in range(-3, 4)]
    f.p(bx, 5, 0, F_('armchair', 'east')); f.p(bx, 5, 2, F_('keg', 'east')); f.p(bx, 5, -2, F_('notes', 'east')); f.mark('giam_dau_ngoi', bx+1, 5, 0, 270)
    t.A.update(f.anchors); t.A['dau_truong'] = [cx+.5, G-2, cz+.5, 180]; t.A['san_dau'] = [cx+.5, G-2, cz+3.5, 180]; t.A['cua_dau'] = [cx+3.5, G+1, cz+R+8.5, 0]; t.A['giam_dau'] = [cx-4.5, G+1, cz+R+8.5, 0]; t.A['so_dau'] = [cx+6.5, G+1, cz+R+8.5, 0]
    g = Frame(w, cx, G+1, cz+R+7); g.p(-3, 0, 0, V('desk', 'dark_oak', 'south')); g.p(-3, 1, 0, F_('notes', 'south')); g.p(5, 0, 0, 'dark_oak_fence'); g.p(5, 1, 0, 'dark_oak_planks'); g.sign(5, 1, 1, 'south', ['', 'ĐẤU TRƯỜNG', 'Đá Trắng', 'báo danh bên trái'], 'dark_oak'); g.p(6, 0, 0, F_('weapon_rack', 'south'))

def doanh_trai(f):
    """Trại Lính Mới: nhà dài ngủ tập thể, phòng quản khí. Cùng khuôn với nhà vệ binh trong thành."""
    barracks(f); f.anchors = {dict(captain='quan_khi', barracks_guard='linh_gac_trai').get(k, k): v for k, v in f.anchors.items()}
def san_tap(f, W=29, D=23):
    """Sân tập: vòng đấu tay đôi, hàng hình nộm, trường bắn, xà nhảy. Người dạy chiêu nâng cao đứng ở đây."""
    if f.w.dry: a, b = f.T(0, 0), f.T(W-1, D-1); f.w.pad(*a, *b, f.w.natural(*a, *b), 6); f.w.sites['stap', f.x, f.z] = f.w.natural(*a, *b); return
    f.y = f.w.sites['stap', f.x, f.z]+1; f.box(0, -1, 0, W-1, -1, D-1, SAN)
    f.fence([(0, 0), (W-1, 0), (W-1, D-1), (0, D-1), (0, 0)], 'dark_oak', gate={(13, 0), (14, 0), (15, 0)})
    for a, b in rim(5): f.p(8+a, -1, 11+b, 'polished_andesite')
    for x in range(3, 15, 3): f.p(x, 0, 20, F_('training_dummy'))
    for x, hh in ((19, 2), (22, 2), (25, 2)): f.box(x, 0, 2, x, hh, 2, 'hay_block[axis=x]'); f.p(x, 1, 3, 'target'); f.p(x, 1, 2, 'target') ; f.p(x, 1, 3, 'air')
    f.box(18, 0, 14, 26, 0, 14, 'dark_oak_fence'); [f.p(x, 0, 16, F_('weapon_rack', 'north')) for x in (19, 22, 25)]; f.p(27, 0, 19, 'barrel[facing=up]'); f.p(26, 0, 20, F_('keg')); f.p(20, 0, 20, V('bench', 'dark_oak', 'north')); f.p(21, 0, 20, V('bench', 'dark_oak', 'north'))
    for x, z in ((1, 1), (W-2, 1), (1, D-2), (W-2, D-2)): f.box(x, 0, z, x, 3, z, 'dark_oak_fence'); f.p(x, 4, z, 'lantern[hanging=false]')
    f.mark('thay_tap', 8, 0, 6, 180); f.mark('san_dau_tap', 8, 0, 11, 180); f.mark('thay_cung', 22, 0, 15, 0); f.mark('linh_tap1', 5, 0, 18, 0); f.mark('linh_tap2', 11, 0, 18, 0); f.mark('ban_tap', 22, 0, 12, 180)
def nha_nguc(f):
    """Ngục Muối: hầm muối cũ của thành. Trên là phòng lính canh, dưới là hai dãy buồng giam, cuối hầm có lỗ muối thông ra ngoài tường."""
    f.s = STN(); f.foundation(0, 0, 16, 10, floor='polished_andesite', clear=18); f.storey(0, 1, 0, 16, 5, 10, wall=RUBBLE, every=5); f.gable(0, 0, 16, 10, 6, ridge='x'); f.door(4, 1, 0, 'north'); step(f, 3, 5, -1)
    [f.p(x, 3, 0, 'iron_bars') for x in (8, 9, 12, 13)]; [f.p(x, 3, 10, 'iron_bars') for x in (3, 4, 12, 13)]
    R = Room(f, 1, 1, 15, 9, 1, 741, 4); R.door(4, 1, 'north'); R.rect(9, 5, 15, 9); R.kit('hunter', items=['arms', 'arms', 'chest']); R.table('dark_oak'); R.bed('light_gray'); R.walls('hunter', 4); R.lamp(5, 4); f.mark('cai_nguc', 7, 1, 3, 180); f.mark('so_nguc', 12, 1, 3, 180)
    f.p(12, 1, 1, V('desk', 'dark_oak', 'south')); f.p(12, 2, 1, F_('open_book', 'south'))
    # cầu thang xuống hầm
    Y = -10; S_ = Patch(('calcite', 5), ('diorite', 2), ('smooth_quartz', 2), ('stone_bricks', 1), cell=4); L = 34
    f.box(-1, Y-1, 8, L, Y+5, 22, S_); f.box(0, Y, 13, L-1, Y+3, 17, 'air'); f.box(0, Y-1, 13, L-1, Y-1, 17, Patch(('stone_bricks', 4), ('calcite', 2), ('gravel', 1), cell=3))
    for i in range(10):      # mười bậc, hai bên kè đá
        x = 14-i; f.box(x, 1-i, 7, x, 4-i+(i > 0), 8, 'air'); [f.p(x, -i, z, stairs('stone_brick', 'east')) for z in (7, 8)]; f.box(x, -i-2, 7, x, -i-1, 8, ASHLAR); [f.box(x, -i, z, x, -1, z, ASHLAR) for z in (6, 9)] if i else None
    f.box(2, Y, 7, 4, Y+3, 12, 'air'); f.box(2, Y-1, 7, 4, Y-1, 12, 'stone_bricks'); f.box(1, Y, 6, 1, Y+3, 12, S_); f.box(2, Y, 6, 4, Y+3, 6, S_); f.box(5, Y, 9, 5, Y+3, 12, S_); f.box(2, Y+4, 7, 4, Y+4, 12, S_); f.box(2, 1, 10, 4, 3, 12, None); f.box(8, 1, 6, 15, 1, 6, 'dark_oak_fence'); f.box(15, 1, 7, 15, 1, 8, 'air'); f.p(15, 1, 6, 'dark_oak_fence_gate[facing=north]')
    for i, x in enumerate(range(0, 30, 6)):      # buồng giam hai bên lối
        for z0, z1, zb, d in ((9, 11, 12, 'north'), (19, 21, 18, 'south')):
            if z0 == 9 and x < 9: continue
            f.box(x, Y, z0, x+3, Y+2, z1, 'air'); f.box(x, Y-1, z0, x+3, Y-1, z1, 'coarse_dirt'); f.box(x, Y, zb, x+3, Y+2, zb, 'iron_bars'); f.p(x+2, Y+2, zb, 'iron_bars'); f.p(x+1, Y, zb, f'iron_door[facing={d},half=lower,hinge=left,open=false]'); f.p(x+1, Y+1, zb, f'iron_door[facing={d},half=upper,hinge=left,open=false]')
            e = z0 if z0 == 9 else z1; f.p(x, Y, e, 'hay_block[axis=x]'); f.p(x+1, Y, e, 'light_gray_carpet'); f.p(x+3, Y, e, F_(['bucket', 'broken_jars', 'bucket'][i % 3])); f.p(x+2, Y+1, e, 'chain[axis=y]') if i % 2 else None
            f.mark(f'buong_{i}{"b" if z0 == 9 else "n"}', x+2, Y, (z0+z1)//2, 0 if z0 == 9 else 180)
    for x in range(3, L, 7): f.p(x, Y+3, 15, 'soul_lantern[hanging=true]' if x > 20 else 'lantern[hanging=true]')
    # lỗ muối: cuối hầm, sau tấm ván, bò ra chân tường nam
    f.box(L-1, Y, 13, L-1, Y+2, 13, 'barrel[facing=up]'); f.p(L-2, Y, 17, F_('sack_pile')); f.mark('cuoi_ham', L-3, Y, 15, 270); f.mark('ham_nguc', 3, Y, 12, 0); f.mark('linh_ham', 9, Y, 15, 90)

# ------------------------------------------------------------------ học viện, lò rèn, nhà hát, trạm xe
def hoc_vien(f):
    """Học Viện Mạch Thuật: sân vẽ phép giữa hai dãy phòng, tháp quan sát ở góc. 27 x 27, cửa nhìn bắc."""
    f.s = WHT(); s = f.s; f.foundation(0, 0, 26, 26, floor=PAVE, clear=34); W2 = Patch(('calcite', 6), ('polished_diorite', 2), cell=5)
    for x0, x1 in ((0, 8), (18, 26)): f.storey(x0, 1, 0, x1, 5, 26, every=5); f.box(x0+1, 5, 1, x1-1, 5, 25, 'dark_oak_planks'); f.storey(x0, 6, 0, x1, 9, 26, every=5); f.gable(x0, 0, x1, 26, 10, ridge='z')
    f.box(9, 1, 0, 17, 6, 0, MARBLE); f.box(11, 1, 0, 15, 4, 0, 'air'); f.p(11, 4, 0, stairs('stone_brick', 'west', 'top')); f.p(15, 4, 0, stairs('stone_brick', 'east', 'top')); f.box(9, 7, 0, 17, 7, 0, 'stone_brick_wall'); steps_down(f, 10, 16, -1)
    f.box(9, 1, 26, 17, 5, 26, MARBLE); f.box(9, 6, 26, 17, 6, 26, 'stone_brick_wall')
    for z in (4, 10, 15, 21):
        for y in (2, 7): arch(f, 0, y, z, 'west', 2, 2); arch(f, 26, y, z, 'east', 2, 2); arch(f, 8, y, z, 'east', 2, 2); arch(f, 18, y, z, 'west', 2, 2)
    # sân: vòng vẽ phép khắc trên đá, bốn bia
    for a, b in disk(4.2): d = math.hypot(a, b); f.p(13+a, 0, 12+b, 'chiseled_quartz_block' if d < 1 else 'lapis_block' if 3.4 < d else 'smooth_quartz' if int(d) % 2 else 'polished_diorite')
    for a, b in ((-3, -3), (3, -3), (-3, 3), (3, 3)): f.p(13+a, 1, 12+b, 'polished_blackstone_brick_wall'); f.p(13+a, 2, 12+b, 'amethyst_cluster[facing=up]')
    for x, z in ((10, 2), (16, 2), (10, 22), (16, 22)): f.p(x, 0, z, 'grass_block'); f.p(x, 1, z, 'flowering_azalea')
    f.p(13, 1, 20, 'polished_diorite'); f.p(13, 2, 20, F_('knight_statue')); f.mark('hv_san', 13, 1, 16, 180); f.mark('hv_cua', 13, 1, 2, 180)
    for x0, x1, dx, side in ((1, 7, 8, 'east'), (19, 25, 18, 'west')):
        for z in (7, 19): f.door(dx, 1, z, side)
        for y in (1, 6): f.box(x0, y, 13, x1, y+3, 13, PLASTER2); f.door((x0+x1)//2, y, 13, 'south') if y == 6 else None
        f.stairway(x1 if x0 < 9 else x0, 1, 25, 'north', 5, 'dark_oak', clear=4)
    def phong(x0, z0, x1, z1, y, sd, kits, wall, rug, dz=None):
        R = Room(f, x0, z0, x1, z1, y, sd, 4 if y == 1 else 3); ex = x1 if x0 < 9 else x0
        if z1 > 13: R.rect(min(ex, ex-1 if x0 < 9 else ex), 18, max(ex, ex+1 if x0 > 9 else ex), 25)
        if y == 1: R.door(ex, 7 if z0 < 13 else 19, 'east' if x0 < 9 else 'west')
        else: R.rect((x0+x1)//2, 11, (x0+x1)//2, 15)
        [R.kit(k) for k in kits]; R.table('dark_oak', long=True); R.walls(wall, 4); R.curtains(rug); R.rug(rug if rug not in ('plum', 'cream') else 'purple' if rug == 'plum' else 'white', 'light_gray'); return R
    phong(1, 1, 7, 12, 1, 751, ('books', 'study'), 'study', 'blue'); phong(1, 14, 7, 25, 1, 752, ('healer',), 'healer', 'green'); phong(19, 1, 25, 12, 1, 753, ('scribe', 'books'), 'scribe', 'plum'); phong(19, 14, 25, 25, 1, 754, ('mason',), 'mason', 'red')
    phong(1, 1, 7, 12, 6, 755, ('books', 'books', 'study'), 'study', 'cream'); phong(1, 14, 7, 25, 6, 756, ('night', 'study'), 'night', 'blue').bed('purple'); phong(19, 1, 25, 12, 6, 757, ('books', 'books'), 'study', 'blue'); phong(19, 14, 25, 25, 6, 758, ('night',), 'night', 'green').bed('cyan')
    # bàn chế cổ vật ở phòng đông nam
    f.p(22, 1, 17, 'enchanting_table'); f.p(23, 1, 17, 'smithing_table'); f.p(21, 1, 17, V('desk', 'dark_oak', 'north')); f.p(21, 2, 17, F_('seal_core'))
    round_tower(f, 26, 26, 4, 20, MARBLE, ASHLAR, 'crown', (5, 10, 15)); f.p(26, 22, 26, 'lightning_rod[facing=up]')
    f.mark('vien_truong', 4, 1, 4, 90); f.mark('thay_phep', 13, 1, 7, 180); f.mark('thu_thu_hv', 22, 1, 5, 180); f.mark('che_covat', 22, 1, 19, 180); f.mark('hoc_tro1', 11, 1, 15, 180); f.mark('hoc_tro2', 16, 1, 9, 90); f.mark('sach_cam', 22, 6, 6, 0)

def lo_ren_hg(f):
    """Lò Rèn Hoàng Gia: lò cao ba tầng lửa, bệ đe lớn, kho quặng, phòng trưởng xưởng. 27 x 19, mặt trước mở, nhìn bắc."""
    f.s = STN(); f.foundation(0, 0, 26, 18, floor=Patch(('polished_andesite', 4), ('stone_bricks', 3), ('deepslate_tiles', 2), cell=3), clear=28); f.storey(0, 1, 0, 26, 6, 18, wall=RUBBLE, every=6); f.gable(0, 0, 26, 18, 7, ridge='x')
    for x0 in (2, 8, 20): f.box(x0, 1, 0, x0+3, 4, 0, 'air'); f.p(x0, 4, 0, stairs('stone_brick', 'west', 'top')); f.p(x0+3, 4, 0, stairs('stone_brick', 'east', 'top'))
    f.box(14, 1, 0, 17, 4, 0, 'air'); steps_down(f, 2, 23, -1)
    # lò cao
    B = Patch(('bricks', 4), ('deepslate_bricks', 2), ('polished_blackstone_bricks', 2), cell=3); f.box(9, 1, 13, 17, 6, 18, B); f.box(11, 1, 14, 15, 3, 16, 'air'); f.box(11, 0, 14, 15, 0, 16, 'magma_block'); f.box(11, 1, 15, 15, 1, 16, 'campfire[lit=true,facing=north]'); f.box(11, 1, 13, 15, 3, 13, 'air'); f.box(11, 1, 13, 15, 1, 13, 'iron_bars')
    for y in range(7, 21): r_ = 3 if y < 12 else 2; [f.p(13+a, y, 15+b, B if (a, b) in set(rim(r_)) else 'air') for a, b in disk(r_)]
    f.p(13, 12, 15, 'campfire[lit=true,facing=north,signal_fire=true]'); [f.p(x, 2, 12, F_('bellows', 'south')) for x in (10, 16)]
    f.box(12, 0, 7, 14, 0, 9, 'polished_blackstone'); f.p(13, 1, 8, 'anvil[facing=east]'); f.p(11, 1, 8, 'smithing_table'); f.p(15, 1, 8, 'grindstone[face=floor,facing=west]'); f.p(13, 1, 10, 'water_cauldron[level=3]'); f.p(9, 1, 9, 'blast_furnace[facing=north,lit=true]'); f.p(17, 1, 9, 'blast_furnace[facing=north,lit=true]')
    f.mark('tho_hoang_gia', 13, 1, 6, 180); f.mark('ren_lon', 13, 1, 4, 0); f.mark('tho_phu', 18, 1, 7, 90); f.mark('kho_quang', 4, 1, 12, 0)
    for x in range(1, 7, 2): f.p(x, 1, 17, F_('crate_ore')); f.p(x+1, 1, 17, F_('crate_coal')); f.p(x, 1, 16, 'raw_iron_block' if x < 3 else 'coal_block' if x < 5 else 'raw_copper_block')
    f.p(1, 1, 10, 'chest[facing=east]'); f.p(1, 1, 8, F_('axle_pile', 'east')); [f.p(1, 2, z, F_('hook_tools', 'east')) for z in (4, 6)]; [f.p(x, 1, 5, 'dark_oak_planks') for x in (4, 5)]; f.p(4, 2, 5, F_('hammer_ground')); f.p(5, 2, 5, F_('notes'))
    f.box(19, 1, 10, 19, 5, 17, PLASTER2); f.box(20, 1, 10, 25, 5, 10, PLASTER2); f.door(22, 1, 10, 'north'); R = Room(f, 20, 11, 25, 17, 1, 761, 4); R.door(22, 11, 'north'); R.kit('study'); R.bed('red'); R.kit('night'); R.walls('mason', 3); R.lamp(); R.rug('red', 'gray')
    [f.p(25, 1, z, F_('weapon_rack', 'west')) for z in (3, 5, 7)]; giap(f, 22, 1, 8, 'north', 'iron'); giap(f, 24, 1, 8, 'north', 'gold'); [f.p(x, 5, 6, F_('chandelier')) for x in (6, 20)]; f.p(6, 6, 6, 'chain[axis=y]'); f.p(20, 6, 6, 'chain[axis=y]')

def nha_hat(f):
    """Nhà hát Đèn Nghiêng: sân khấu, hai ban công, hậu trường và một lối hẹp sau phông. 23 x 31, cửa nhìn bắc."""
    f.s = Style(wall=PLASTER2, base=ASHLAR, post='stripped_dark_oak_log', beam='dark_oak_log', trim='dark_oak', plank='dark_oak', door='dark_oak', **TILE); f.foundation(0, 0, 22, 30, floor='dark_oak_planks', clear=28); f.storey(0, 1, 0, 22, 9, 30, every=5); f.gable(0, 0, 22, 30, 10, ridge='z')
    f.double(9, 1, 0, 'north'); f.double(12, 1, 0, 'north'); steps_down(f, 8, 14, -1); [arch(f, x, 2, 0, 'north', 2, 3) for x in (4, 17)]; [arch(f, x, 6, 0, 'north', 2, 2) for x in (4, 10, 17)]
    for x in (7, 15): f.box(x, 1, -2, x, 5, -2, 'quartz_pillar[axis=y]')
    f.box(6, 6, -2, 16, 6, -1, 'smooth_quartz'); banner(f, 8, 4, -1, 'north', 'red'); banner(f, 14, 4, -1, 'north', 'red')
    f.box(1, 1, 5, 21, 4, 5, PLASTER); f.box(10, 1, 5, 12, 3, 5, 'air'); f.p(2, 1, 3, V('counter', 'dark_oak', 'east')); f.p(2, 1, 2, V('counter', 'dark_oak', 'east')); f.p(2, 2, 2, F_('notes', 'east')); f.mark('ban_ve', 1, 1, 4, 270); f.p(20, 1, 4, V('bench', 'dark_oak', 'north'))
    for z in range(8, 18, 2): [f.p(x, 1, z, V('bench', 'dark_oak', 'south')) for x in [*range(3, 10), *range(13, 20)]]
    f.box(10, 1, 6, 12, 1, 19, 'red_carpet')
    for x0, x1, fx in ((1, 4, 4), (18, 21, 18)): f.box(x0, 5, 6, x1, 5, 19, 'dark_oak_planks'); f.box(fx, 6, 6, fx, 6, 19, 'dark_oak_fence'); [f.p(x0+(1 if fx == 4 else 2), 6, z, V('bench', 'dark_oak', 'east' if fx == 4 else 'west')) for z in range(8, 19, 3)]
    f.box(1, 5, 1, 21, 5, 6, 'dark_oak_planks'); f.box(5, 6, 6, 17, 6, 6, 'dark_oak_fence')
    f.stairway(15, 1, 1, 'east', 5, 'dark_oak', clear=4)
    # sân khấu
    f.box(2, 1, 20, 20, 2, 25, 'spruce_planks'); [f.p(x, 2, 19, 'dark_oak_trapdoor[facing=north,half=top,open=true]') for x in range(5, 18)]; f.box(1, 3, 20, 2, 9, 20, 'red_wool'); f.box(20, 3, 20, 21, 9, 20, 'red_wool'); f.box(1, 8, 20, 21, 9, 20, 'red_wool'); f.box(3, 3, 20, 3, 7, 20, 'red_wool'); f.box(19, 3, 20, 19, 7, 20, 'red_wool')
    [f.p(x, 1, 18, stairs('dark_oak', 'south')) or f.p(x, 1, 19, 'dark_oak_planks') or f.p(x, 2, 19, stairs('dark_oak', 'south')) for x in (5, 17)]; f.box(1, 1, 26, 21, 8, 26, PLASTER); f.box(4, 3, 26, 18, 7, 26, 'light_blue_wool'); [f.p(x, 4+(x*7 % 3), 26, 'white_wool') for x in (6, 7, 8, 13, 14, 16)]
    for x in (4, 11, 18): f.p(x, 3, 20, 'lantern[hanging=false]')
    f.p(6, 3, 24, F_('toy_horse')); f.p(15, 3, 24, F_('armchair', 'north')); f.p(16, 3, 25, 'potted_azalea_bush'); [f.box(x, 8, 13, x, 10, 13, 'chain[axis=y]') or f.p(x, 7, 13, F_('chandelier')) for x in (8, 14)]
    f.door(3, 3, 26, 'north') ; f.box(2, 1, 27, 4, 2, 27, 'dark_oak_planks'); f.p(5, 2, 27, stairs('dark_oak', 'west')); f.p(5, 1, 27, 'dark_oak_planks'); f.p(6, 1, 27, stairs('dark_oak', 'west'))
    R = Room(f, 7, 27, 21, 29, 1, 771, 4); R.kit('night', ['south']); R.kit('weaver', ['south']); R.kit('pot'); R.walls('night', 4); R.lamp(10, 28); R.lamp(17, 28); f.mark('hau_truong', 14, 1, 28, 180); f.mark('san_khau', 11, 3, 23, 180); f.mark('kep_hat', 8, 3, 22, 180); f.mark('khan_gia1', 5, 1, 9, 0); f.mark('khan_gia2', 16, 1, 11, 0); f.mark('lo_ban_cong', 20, 6, 12, 90)

def tram_xe(f):
    """Trạm Xe Bốn Ngả: nhà vé, tám ô ngựa, mái che xe. Nối Ngoại Thành với các làng và các đèo. 33 x 17, nhìn bắc."""
    f.s = Style(wall=PLASTER, base=COBBLE, post='stripped_spruce_log', beam='spruce_log', trim='spruce', plank='spruce', door='spruce', **THATCH); f.foundation(0, 0, 32, 16, floor=PATH, clear=18)
    f.storey(0, 1, 0, 10, 5, 16, every=5); f.box(1, 0, 1, 9, 0, 15, 'spruce_planks'); f.gable(0, 0, 10, 16, 6, ridge='z'); f.door(5, 1, 0, 'north'); step(f, 4, 6, -1); f.window(2, 2, 0, 'north', 2, 2); f.window(7, 2, 0, 'north', 2, 2); [f.window(0, 2, z, 'west', 2, 2) for z in (4, 10)]
    R = Room(f, 1, 1, 9, 15, 1, 781, 4); R.door(5, 1, 'north'); R.door(9, 8, 'east'); f.door(10, 1, 8, 'east'); [f.p(x, 1, 5, V('counter', 'spruce', 'north')) for x in range(2, 8)]; f.p(3, 2, 5, F_('notes')); f.p(6, 2, 5, F_('candlestick')); R.rect(2, 2, 8, 7); R.hearth(['west']); R.kit('scribe'); R.table('spruce'); R.bed(); R.walls('scribe', 4); f.p(5, 4, 3, 'lantern[hanging=true]') if f.g(5, 5, 3) != 'air' else None; f.mark('tram_truong', 5, 1, 7, 180); f.mark('mua_ve', 5, 1, 3, 0)
    for z in (0, 8, 16): [f.box(x, 1, z, x, 4, z, log('stripped_spruce_log')) for x in (11, 16, 21, 26, 32)]; f.box(11, 5, z, 32, 5, z, log('spruce_log', 'x'))
    f.gable(11, 0, 32, 16, 6, ridge='x', over=1, ends=(False, True)); f.box(11, 1, 9, 32, 1, 9, 'air')
    for x in range(12, 32, 5):
        f.box(x+4, 1, 9, x+4, 2, 16, 'spruce_fence') if x+4 < 32 else None; f.box(x, 0, 9, x+3, 0, 15, Patch(('hay_block[axis=x]', 2), ('coarse_dirt', 4), ('podzol', 2), cell=2)); f.box(x, 1, 16, x+3, 3, 16, 'spruce_planks'); f.p(x, 1, 15, F_('trough')); f.p(x+3, 1, 15, 'hay_block[axis=x]'); f.p(x+1, 1, 9, 'spruce_fence'); f.p(x+2, 1, 9, 'spruce_fence_gate[facing=north]'); f.p(x, 1, 9, 'spruce_fence'); f.p(x+3, 1, 9, 'spruce_fence'); f.p(x+2, 4, 8, 'lantern[hanging=true]')
    cart(f, 14, 1, 4); cart(f, 24, 1, 3, 'barrel[facing=up]'); [f.p(30, 1, z, F_('saddle_stand', 'west')) for z in (2, 4, 6)]; f.p(12, 1, 1, F_('crate_ore')); f.p(12, 1, 2, F_('sack_pile')); [f.mark(f'ngua_{i}', x+2, 1, 12, 180) for i, x in enumerate(range(12, 32, 5))]; f.mark('phu_xe', 20, 1, 5, 180); f.mark('xe_cho', 18, 0, -3, 180)

def vuon(w, t, x0, z0, x1, z1):
    """Vườn Thượng Uyển sau thành: đường tỉa, hồ sen, nhà hóng, mê cung thấp. Nơi vương quốc tiếp sứ giả mà không muốn ai nghe."""
    if w.dry: w.sites['vuon'] = y = w.natural(x0+8, z0+8, x1-8, z1-8); w.pad(x0, z0, x1, z1, y, 8); return
    G = w.sites['vuon']; f = Frame(w, x0, G+1, z0); W, D = x1-x0, z1-z0; LA = 'azalea_leaves[persistent=true]'; cx, cz = W//2, D//2
    for x in range(W+1):
        for z in range(D+1):
            if x in (0, W) or z in (0, D):
                if x == W and abs(z-8) < 2: f.p(x, -1, z, PAVE); continue
                f.box(x, -2, z, x, 2, z, WALLW); f.p(x, 3, z, 'stone_brick_wall' if (x+z) % 4 else 'chiseled_stone_bricks')
    P = lambda pts, wd=3: path(w, [(x0+a, z0+b) for a, b in pts], wd, PAVE)
    P([(W, 8), (cx+12, 8), (cx, cz-8)]); P([(6, cz), (W-8, cz)]); P([(cx, 5), (cx, D-5)]); P([(6, 6), (6, D-6), (W-8, D-6), (W-8, 10)], 2)
    for a, b in disk(7.3):      # hồ sen
        d = math.hypot(a, b); f.p(cx+a, -1, cz+b, 'smooth_quartz' if d > 6.2 else 'air'); f.p(cx+a, 0, cz+b, slab('smooth_quartz') if d > 6.2 else 'air')
        if d <= 6.2: f.p(cx+a, -3, cz+b, 'clay'); f.p(cx+a, -2, cz+b, 'water'); (f.p(cx+a, -1, cz+b, 'lily_pad') if h(x0+a, 1, z0+b) < .2 and d > 2 else None)
    f.box(cx, -2, cz, cx, 0, cz, 'polished_diorite'); f.p(cx, 1, cz, F_('knight_statue'))
    for q, (a, b) in enumerate(((16, 10), (16, D-10), (W-18, D-10))):      # khu cắt tỉa: ô vuông hàng rào thấp, giữa là hoa
        for i in range(-5, 6):
            for k in range(-4, 5):
                e = max(abs(i)/5, abs(k)/4); f.p(a+i, 0, b+k, LA if e > .98 and not (k == 0 or i == 0) else ['allium', 'blue_orchid', 'white_tulip', 'oxeye_daisy', 'azure_bluet'][int(h(i, q, k)*5)] if .25 < e < .9 and h(i, 9, k, q) < .6 else None)
        tree(w, x0+a, z0+b, 'cherry', 8, 3, 90+q) if q != 1 else tree(w, x0+a, z0+b, 'birch', 9, 3, 95)
    # nhà hóng mát tám cột
    gx, gz = W-18, 11; [f.p(gx+a, -1, gz+b, 'polished_diorite') for a, b in disk(4.4)]; [f.box(gx+a, 0, gz+b, gx+a, 3, gz+b, 'quartz_pillar[axis=y]') for a, b in ((4, 2), (4, -2), (-4, 2), (-4, -2), (2, 4), (-2, 4), (2, -4), (-2, -4))]; cone(f, gx, gz, 5, 4, 6, 'dark_prismarine'); f.table(gx-1, gz, gx+1, gz, 0, 'birch'); f.p(gx, 1, gz, F_('flowers_vase')); f.p(gx-1, 1, gz, F_('mugs')); [f.chair(gx+a, 0, gz+b, d, 'birch') for a, b, d in ((-1, -1, 'south'), (1, -1, 'south'), (0, 1, 'north'))]; f.p(gx, 3, gz, 'lantern[hanging=true]') if f.g(gx, 4, gz) != 'air' else None
    for a, b in ((cx-10, cz-3), (cx-10, cz+3), (cx+10, cz+3), (cx+10, cz-3)): f.p(a, 0, b, F_('bench_birch', 'east' if a < cx else 'west'))
    lamps(w, [(x0+a, z0+b) for a, b in ((cx-3, 8), (cx+3, D-8), (10, cz-3), (W-10, cz+3), (W-3, 11), (8, 8))], 'dark_oak'); scatter(w, x0+1, z0+1, x1-1, z1-1, .12, seed=66)
    for nm, a, b, yw in (('vuon_cua', W+3, 8, 90), ('su_gia', gx+2, gz+2, 90), ('lam_vuon', 16, 16, 180), ('vuon_ho', cx, cz-9, 0), ('vuon_ban', gx-5, gz, 270), ('linh_vuon', W+2, 11, 270)): f.mark(nm, a, 0, b, yw)
    t.A.update(f.anchors)

# ------------------------------------------------------------------ xếp tất cả vào Ngoại Thành
def layout(w):
    w.phang = [n[:4] for n in gian.NEN]; t = Town(w, 'ngoaithanh'); ST = [BAN(), RED, STN(), Style(wall=OCHRE, base=ASHLAR, trim='dark_oak', plank='oak', door='dark_oak', **SHINGLE)]
    thanh(w, t)
    # phố: đại lộ nối hai cổng, phố Bắc Môn xuống phía nam, phố thợ
    plaza(w, 530, 312, 15, PAVE, 'smooth_quartz')
    # lối nhỏ từ cửa từng nhà ra phố
    for pts, wd in (([(624, 311), (638, 312), (650, 320)], 5), ([(485, 318), (485, 350), (473, 357), (470, 372), (472, 400), (462, 408)], 4), ([(508, 372), (527, 372)], 4), ([(502, 318), (502, 330)], 4), ([(566, 315), (566, 331)], 4), ([(592, 315), (592, 326)], 3), ([(533, 384), (552, 384)], 5),
                    ([(533, 414), (549, 414)], 3), ([(507, 420), (526, 420)], 5), ([(478, 306), (478, 314)], 5), ([(578, 300), (578, 308)], 9), ([(464, 318), (464, 329)], 5), ([(458, 368), (470, 370)], 3)):
        path(w, pts, wd, PAVE); w.busy.setdefault('street', []).extend((a[0]+(b[0]-a[0])*i/20, a[1]+(b[1]-a[1])*i/20, wd/2+1) for a, b in zip(pts, pts[1:]) for i in range(21))
    for pts, wd in (([(620, 311), (590, 311), (545, 311)], 7), ([(515, 312), (480, 314), (436, 316)], 7), ([(530, 244), (530, 270), (530, 298)], 7), ([(530, 326), (529, 360), (531, 400), (528, 440)], 6)):
        path(w, pts, wd, PAVE); w.busy.setdefault('street', []).extend((a[0]+(b[0]-a[0])*i/40, a[1]+(b[1]-a[1])*i/40, wd/2+1) for a, b in zip(pts, pts[1:]) for i in range(41))
    t.put('cholon', cho_lon, 578, 286, 'south', 41); t.put('nhabang', ngan_hang, 566, 334, 'north', 23); t.put('hoi_tn', lambda f: tru_so(f, 'thuongnhan'), 592, 329, 'north', 21)
    t.put('hoi_mh', lambda f: tru_so(f, 'maohiem'), 502, 333, 'north', 21); t.put('tram', tram_xe, 464, 332, 'north', 33)
    t.put('hoc', hoc_vien, 508, 372, 'east', 27); t.put('loren', lo_ren_hg, 556, 384, 'west', 27); t.put('hoi_tr', lambda f: tru_so(f, 'thoren'), 552, 414, 'west', 21)
    t.put('nhahat', nha_hat, 504, 420, 'east', 23); t.put('trai', doanh_trai, 458, 364, 'south', 19)
    f = Frame(w, 444, 0, 378, 0); san_tap(f); t.add(f); t.put('nguc', nha_nguc, 458, 412, 'north', 17); dau_truong(w, t, 478, 278)
    path(w, [(528, 270), (523, 270)], 4, PAVE); shrine_at(w, t, 515, 270); vuon(w, t, 656, 474, 744, 508); path(w, [(758, 462), (754, 474), (748, 482)], 3, PAVE)
    TR = ['weaver', 'kitchen', 'baker', 'scribe', 'miller', 'healer', 'hunter', 'kitchen', 'mason', 'study']; ins = lambda x, z: 440 < x < 604 and 250 < z < 456
    t.street('nt_d', [(604, 318), (604, 360), (592, 372), (588, 440)], ST, TR, 41, width=4, limit=10, ok=ins); t.street('nt_n', [(588, 444), (560, 446), (528, 444), (490, 448)], ST, TR[3:]+TR[:3], 42, width=4, limit=8, ok=ins); t.street('nt_b', [(546, 300), (546, 272), (560, 262)], ST, TR[6:]+TR[:6], 43, width=3, limit=3, ok=ins)
    if not w.dry:
        fountain(w, 530, 312, 5)
        for a in range(8): x, z = round(530+math.cos(a*math.tau/8+.39)*9), round(312+math.sin(a*math.tau/8+.39)*9); w.put(x, w.ground(x, z)+1, z, F_('bench_birch', out(530-x, 312-z)))
        for fr, c, gd in ((Frame(w, 541, 0, 300, 2), 'red', (F_('basket_bread'), F_('pie'))), (Frame(w, 519, 0, 301, 2), 'green', (F_('basket_apples'), F_('crate_cabbage')))): sb.stall(fr, c, gd)
    lamps(w, [(round(530+math.cos(a*math.tau/8)*13), round(312+math.sin(a*math.tau/8)*13)) for a in range(8)]+[(x, z) for x in (560, 580, 600, 500, 456) for z in (306, 317)]+[(525, z) for z in (256, 274)]+[(535, z) for z in (340, 364, 392, 420)]+[(524, z) for z in (352, 386, 410, 436)], 'dark_oak')
    green(w, t, 520, 352, 82, 71, [(546, 322, 'cherry', 8), (514, 300, 'birch', 9), (488, 330, 'oak', 8), (536, 350, 'cherry', 8), (540, 400, 'oak', 9), (486, 396, 'oak', 9), (596, 300, 'birch', 9), (446, 340, 'oak', 8)], .1)
    retain(w, 436, 244, 616, 460, WALLW)
    for nm, x, z, y in (('nt_quang', 522, 312, 270), ('nt_tre', 536, 320, 200), ('nt_cua', 530, 250, 180), ('nt_rao', 538, 303, 30), ('nt_ban', 548, 314, 90), ('nt_tay', 446, 314, 90)): t.A[nm] = pt(w, x, z, y)
    return t.A

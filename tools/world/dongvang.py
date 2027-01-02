"""Làng Đồng Vàng mới. Nhà vẽ mặt bằng bằng chữ như lang.py, mặt tiền nhìn về z=0. Cối xay và kho thóc dựng riêng vì hình dáng khác."""
from matbang import *
from halls import *
from lang import cua_mai, dau_hoi, dat
import gian
NS = 'natures_spirit:'
ROM = dict(roof=NS+'xeric_thatch', roofblock=NS+'xeric_thatch'); ROM_CU = dict(roof=NS+'coconut_thatch', roofblock=NS+'coconut_thatch')     # rơm vàng, rơm cũ bạc màu
DA = Patch(('cobblestone', 5), ('stone', 2), ('andesite', 2), ('stone_bricks', 2), ('mossy_cobblestone', 1), cell=3, fuzz=.4)        # tường đá dày của làng
DAP = Patch(('packed_mud', 5), ('coarse_dirt', 2), ('dirt_path', 2), ('smooth_sandstone', .6), cell=3, fuzz=.35)                     # nền sân đập
def kieu(wall=OCHRE, trim='spruce', post='stripped_oak_log', beam='oak_log', **k): return OAKY(wall=wall, trim=trim, post=post, beam=beam, **{**ROM, **k})
def mom(f, W, z0, z1, y):
    """Hiên đẩy mái rơm ra trước: dầm, cột và bệ đá."""
# ------------------------------------------------------------------ cối xay gió
GOC_THANG = 200            # góc (độ) nơi thang tầng một bắt đầu, tính từ trục x sang z
def coi_xay(f, kieu_='quay', khi=None, chinh=False):
    """Cối xay gió 15 khối ngang, 29 khối cao: chân đá thuôn, thân vữa, ban công gỗ vòng quanh, chóp rơm, thang xoắn rộng 2.
    kieu_: 'quay' đang chạy; 'rach' buồm rách; 'truc' rỗng ổ trục, cánh nằm dưới đất; 'giao' còn giàn giáo sửa dở.
    khi: biến cốt truyện làm cối chạy lại. Lúc đó cánh gãy, giàn giáo, mạng nhện biến mất."""
    f.s = Style(wall=PLASTER2, base=DA, trim='dark_oak', plank='spruce', door='dark_oak', **ROM); c = 7; sw = lambda x, y, z, off, on='air': f.sw('coi_'+khi, khi, x, y, z, off, on) if khi else f.p(x, y, z, off if kieu_ != 'quay' else on)
    R = lambda y: 7.1-.17*y if y <= 5 else 6.0-.11*(y-6); hong = kieu_ != 'quay'
    f.foundation(0, 0, 14, 14, clear=34, floor='spruce_planks')
    for x in range(15):
        for z in range(15):
            if (x-c)**2+(z-c)**2 > 52: f.p(x, 0, z, 'grass_block' if h(x, 1, z) < .7 else 'coarse_dirt'); f.p(x, -1, z, 'dirt')
    for y in range(0, 17):
        V_ = set(rim(R(y))); D_ = disk(R(y)); w = DA if y < 6 else PLASTER2
        for a, b in D_: f.p(c+a, y, c+b, w if (a, b) in V_ else 'spruce_planks' if y in (0, 6, 11) else 'air')
        if y in (6, 11, 16): [f.p(c+a, y, c+b, log('dark_oak_log', 'x' if abs(b) > abs(a) else 'z')) for a, b in V_]
    for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1), (.71, .71), (-.71, .71), (.71, -.71), (-.71, -.71)):        # tám nẹp gỗ chạy dọc thân
        for y in range(7, 16): r = round(R(y)*(1 if a*b == 0 else 1)); q = max(rim(R(y)), key=lambda e: e[0]*a+e[1]*b); f.p(c+q[0], y, c+q[1], log('stripped_dark_oak_log'))
    # mái chóp rơm, nhô ra một khối
    cone(f, c, c, R(16), 17, 10, ROM['roof'], ROM['roofblock'])
    for a, b in disk(R(16)-1): f.p(c+a, 17, c+b, 'air'); f.p(c+a, 18, c+b, 'air') if math.hypot(a, b) < 3.6 else None
    # ban công vòng quanh tầng hai, có chống đỡ
    Vn = [(a, b) for a, b in disk(8.4) if (a, b) not in set(disk(R(6)))]; Mep = set(rim(8.4))
    for a, b in Vn:
        f.p(c+a, 6, c+b, slab('spruce', 'top')); [f.p(c+a, q, c+b, 'air') for q in (7, 8)]
        if (a, b) in Mep: f.p(c+a, 7, c+b, 'dark_oak_fence')
    for k in range(8):
        t = k*math.tau/8+.39; a, b = math.cos(t), math.sin(t)
        for rr, y in ((6.9, 4), (7.6, 5)): q = (round(a*rr), round(b*rr)); f.p(c+q[0], y, c+q[1], stairs('dark_oak', opp(out(*q)), 'top')) if f.g(c+q[0], y, c+q[1]) == 'air' else None
    # thang xoắn: nửa khối một bậc, rộng hai ô, ôm vách trong
    lo = {}
    def xoan(y0, n, t0, rmin):
        """n nửa bậc từ độ cao chân đứng y0, bắt đầu ở góc t0. Trả về góc cuối."""
        buoc = math.radians(17.5); O = {}
        for a, b in disk(7):
            d = math.hypot(a, b)
            if d < rmin: continue
            i = int(((math.atan2(b, a)-t0) % math.tau)/buoc)
            if i < n: O[a, b] = i
        for (a, b), i in O.items():
            y = y0+i//2
            if (a, b) not in set(disk(R(y+3)-1)): continue
            for q in range(y, y+5): (f.p(c+a, q, c+b, 'air') if (a, b) in set(disk(R(q)-1)) else None)
            f.p(c+a, y, c+b, slab('dark_oak', 'top' if i % 2 else 'bottom')); lo[a, y, b] = i
            if i > 1: f.p(c+a, y-1 if i % 2 == 0 else y, c+b, slab('dark_oak', 'top') if i % 2 == 0 else slab('dark_oak', 'top'))
        return t0+n*buoc, O
    t0 = math.radians(GOC_THANG); t1, O1 = xoan(1, 12, t0, 3.3); t2, O2 = xoan(7, 10, t1+math.radians(30), 2.7)
    for y, O, rr in ((7, O1, 3.3), (12, O2, 2.7)):        # lan can quanh lỗ thang
        for a, b in disk(R(y)-1):
            if (a, b) in O or f.g(c+a, y-1, c+b) == 'air': continue
            ke = [O[a+p, b+q] for p, q in VEC.values() if (a+p, b+q) in O]
            n = max(O.values())
            if ke and max(ke) < n-1 and f.g(c+a, y, c+b) == 'air': f.p(c+a, y, c+b, 'dark_oak_fence')
    # cửa: cửa đôi phía trước, cửa ra ban công ở chiếu nghỉ tầng hai
    f.box(6, 1, 0, 8, 3, 2, 'air'); f.box(6, 0, 0, 8, 0, 1, 'stone_bricks'); f.box(5, 1, 0, 5, 3, 1, DA); f.box(9, 1, 0, 9, 3, 1, DA); f.box(5, 4, 0, 9, 4, 1, DA); f.p(8, 1, 1, DA); f.p(8, 2, 1, DA); f.box(6, 3, 1, 8, 3, 1, 'dark_oak_planks'); f.double(6, 1, 1, 'north'); step(f, 5, 9, -1); f.p(7, 3, 0, 'lantern[hanging=true]')
    tb = t1+math.radians(14); d = out(math.cos(tb), math.sin(tb)); dx, dz = VEC[d]; q = next(i for i in range(8, 2, -1) if (dx*i, dz*i) in set(rim(R(7)))); f.door(c+dx*q, 7, c+dz*q, d); [f.p(c+dx*i, y, c+dz*i, 'air') for i in range(q-2, q) for y in (7, 8)]; f.p(c+dx*q, 9, c+dz*q, 'dark_oak_planks')
    for y in (8, 13):      # cửa sổ nhỏ
        for d2 in DIRS:
            a, b = VEC[d2]; i = next(i for i in range(8, 2, -1) if (a*i, b*i) in set(rim(R(y))))
            if y == 13 and d2 == 'north' or 'door' in f.g(c+a*i, 7, c+b*i): continue
            f.p(c+a*i, y, c+b*i, 'glass_pane')
    # trục đứng, cối đá, bánh răng, trục cánh
    f.box(c, 8, c, c, 16, c, log('stripped_dark_oak_log')); f.p(c, 7, c, 'smooth_stone'); [f.p(c+a, 7, c+b, 'smooth_stone_slab[type=bottom]') for a, b in VEC.values()]; [f.p(c+a, 7, c+b, 'vaeloria:sack_flour[facing=north]') for a, b in ((1, 1),)]
    [f.p(c+a, 9, c+b, f'spruce_trapdoor[facing={out(a, b)},half=bottom,open=true]') for a, b in VEC.values()]           # phễu
    for a, b in disk(2): f.p(c+a, 15, c+b, log('stripped_oak_log', 'x' if abs(a) >= abs(b) else 'z') if (a, b) in set(rim(2)) else 'dark_oak_slab[type=top]' if (a, b) != (0, 0) else log('stripped_dark_oak_log'))
    f.box(c, 16, 1, c, 16, c-1, log('stripped_dark_oak_log', 'z')); f.p(c, 16, 0, 'dark_oak_planks'); S_ = 'vaeloria:windmill_sails[facing=north,turning=%s]'
    for a in (-1, 1): f.p(c+a, 16, 1, log('dark_oak_log', 'z')); f.p(c+a, 16, 2, log('dark_oak_log', 'z'))
    if not hong: f.p(c, 16, -1, S_ % 'true')
    else: sw(c, 16, -1, 'air', S_ % 'true')
    if hong:          # buồm rách: gỗ và vải xơ, mỗi cối một kiểu
        canh = dict(rach=((0, 1, 6), (1, 0, 5), (-1, 0, 3)), giao=((0, 1, 6), (0, -1, 6), (1, 0, 6)), truc=())[kieu_]
        for a, b, n in canh:
            for i in range(1, n+1):
                sw(c+a*i, 16+b*i, -1, log('stripped_spruce_log', 'x' if a else 'y'))
                if i > 1 and h(a*7+i, 3, b*5, len(kieu_)) < .62: sw(c+a*i+b, 16+b*i+a, -1, 'white_wool' if h(i, 5, a+b) < .7 else 'light_gray_wool')
                elif i > 1: sw(c+a*i+b, 16+b*i+a, -1, 'spruce_fence')
        if kieu_ == 'rach': sw(c, 15, -1, 'chain[axis=y]'); sw(c, 14, -1, 'white_wool'); sw(c, 13, -1, 'spruce_fence')
        if kieu_ == 'truc':      # ổ trục rỗng, hai cánh dựa chân cối và nằm trên cỏ
            for z in range(0, 3): sw(c, 16, z, 'air', log('stripped_dark_oak_log', 'z') if z else 'dark_oak_planks')
            for i in range(7):
                for x, k in ((-4, log('stripped_spruce_log', 'z')), (-3, 'white_carpet' if h(i, 1, 2) < .6 else 'spruce_fence')): g = f.ground(x, 3+i)+1; sw(x, g, 3+i, k)
            for i in range(6): sw(3-i//3, 1+i, -2, 'spruce_fence')
        if kieu_ == 'giao':
            for x in (c-4, c-1, c+2, c+4):
                for y in range(min(1, f.ground(x, -4)+1), 15): sw(x, y, -4, 'spruce_fence') if x in (c-4, c+4) or y > 11 else None
            for y in (9, 13): [sw(x, y, z, slab('spruce', 'top')) for x in range(c-4, c+5) for z in (-4, -3) if h(x, y, z) < .82]
            for y in range(7, 14): sw(c+4, y, -3, 'ladder[facing=south]') if 0 else None
            sw(c-3, 10, -3, 'vaeloria:bucket[facing=north]'); sw(c+2, 14, -3, 'vaeloria:tools_table[facing=north]')
    # đồ đạc
    bui = lambda x, y, z: sw(x, y, z, 'cobweb') if hong else None; bot = 'sack_pile' if hong else 'sack_flour'; e = F_
    for x, z, k, d in ((3, 4, bot, 'east'), (2, 6, bot, 'east'), (2, 7, 'sack_pile', 'east'), (11, 3, 'crate_cabbage', 'west') if 0 else (11, 4, 'sack_pile', 'west')): f.p(x, 1, z, e(k, d)) if f.g(x, 1, z) == 'air' else None
    for x, z, k in ((9, 5, 'desk_spruce'), (10, 5, 'desk_spruce')): f.p(x, 1, z, e(k, 'south')) if f.g(x, 1, z) == 'air' else None
    f.p(9, 2, 5, e('writing_set', 'south')) if 'desk' in f.g(9, 1, 5) else None; f.p(6, 1, 6, 'heavy_weighted_pressure_plate[power=0]'); f.p(6, 5, 6, 'chain[axis=y]'); f.p(6, 4, 6, 'chain[axis=y]'); f.p(6, 3, 6, e('bucket'))      # cân treo
    for y in (5, 10): f.p(c+2, y, c+2, 'lantern[hanging=true]') if not hong else sw(c+2, y, c+2, 'vaeloria:lantern_off_hang[facing=north]', 'lantern[hanging=true]')
    bui(4, 5, 5); bui(9, 4, 9); bui(5, 10, 8); bui(9, 14, 5); bui(5, 14, 9)
    for x, z, k in ((6, 9, bot), (8, 9, 'sack_pile')): f.p(x, 7, z, e(k, 'north')) if f.g(x, 7, z) == 'air' and f.g(x, 6, z) != 'air' else None
    if chinh: f.sign(4, 3, -1, 'north', ['Cối Gió', 'Đồng Vàng', 'xay lấy một', 'phần mười'], 'dark_oak', True); f.mark('miller2', 8, 1, 4, 180)
    f.mark('coi_cua', 7, 0, -2, 180); f.mark('coi_tang2', c+round(math.cos(t1+.25)*4), 7, c+round(math.sin(t1+.25)*4), 0); f.mark('coi_tang3', c+round(math.cos(t2+.3)*3.4), 12, c+round(math.sin(t2+.3)*3.4), 0); f.mark('coi_ban_cong', c+dx*(q+1), 7, c+dz*(q+1), 0)
def coi_quay(f): coi_xay(f, 'quay', chinh=True)
def coi_rach(f): coi_xay(f, 'rach', 'coi_quay')
def coi_truc(f): coi_xay(f, 'truc', 'coi_quay')
def coi_giao(f): coi_xay(f, 'giao', 'thoc_xong')

# ------------------------------------------------------------------ kho thóc (17x21) + hầm ẩn
def kho_thoc(f):
    """Kho thóc lớn 17x21, mái rơm dốc dọc z, cửa đôi rộng, gác rơm và hầm sổ thuế ẩn dưới cửa sập."""
    f.s = kieu(wall=OCHRE, trim='dark_oak', post='stripped_dark_oak_log', beam='dark_oak_log', plank='spruce', door='dark_oak')
    W, D = 17, 21
    f.foundation(0, 0, W-1, D-1, clear=18, floor='spruce_planks')
    # tường trệt (y 1..5) + gác (y 6..8)
    for y in range(1, 9):
        for x in range(W):
            for z in (0, D-1): f.p(x, y, z, DA if y <= 2 else OCHRE)
        for z in range(1, D-1):
            for x in (0, W-1): f.p(x, y, z, DA if y <= 2 else OCHRE)
    # khung cột gỗ
    for x in (0, 4, 8, 12, W-1):
        for z in (0, D-1): f.box(x, 1, z, x, 8, z, log('stripped_dark_oak_log'))
    for z in (0, 5, 10, 15, D-1):
        for x in (0, W-1): f.box(x, 1, z, x, 8, z, log('stripped_dark_oak_log'))
    for y in (5, 8):
        f.box(0, y, 0, W-1, y, 0, log('dark_oak_log', 'x')); f.box(0, y, D-1, W-1, y, D-1, log('dark_oak_log', 'x'))
        f.box(0, y, 0, 0, y, D-1, log('dark_oak_log', 'z')); f.box(W-1, y, 0, W-1, y, D-1, log('dark_oak_log', 'z'))
    # mái rơm chữ A dọc z
    f.gable(0, 0, W-1, D-1, 9, ridge='z', over=1, mat=ROM['roof'], block=ROM['roofblock'], trim='dark_oak', wall=OCHRE)
    # cửa đôi rộng phía trước (x=7..9, y=1..4)
    f.box(7, 1, 0, 9, 4, 0, 'air'); f.double(7, 1, 0, 'north'); f.p(9, 1, 0, 'air'); f.p(9, 2, 0, 'air')
    f.p(8, 4, -1, 'lantern[hanging=true]'); step(f, 6, 10, -1)
    # gác rơm phía sau (z=12..19, y=5) + thang gỗ đi lên
    f.box(1, 5, 12, W-2, 5, D-2, 'spruce_planks')
    for x in range(1, W-1):
        if x not in (2, 3): f.p(x, 6, 12, 'dark_oak_fence')
    for i in range(5):
        f.box(2, 1+i, 7+i, 3, 1+i, 7+i, stairs('spruce', 'south'))
        f.box(2, 2+i, 7+i, 3, 4+i, 7+i, 'air')
    # rơm, bao thóc, thùng hàng
    for x, z, hh in ((1, 2, 2), (2, 2, 1), (1, 3, 1), (14, 2, 2), (15, 2, 2), (15, 3, 1), (14, 15, 2), (15, 16, 2), (1, 16, 2), (2, 17, 1)):
        for y in range(1, 1+hh): f.p(x, y, z, 'hay_block[axis=y]')
    for x, z, k in ((4, 2, 'sack_pile'), (5, 2, 'sack_flour'), (12, 3, 'sack_pile'), (13, 4, 'sack_flour'), (12, 14, 'crate_cabbage'), (13, 15, 'sack_pile')):
        f.p(x, 1, z, F_(k, 'north'))
    for x, z in ((3, 15), (4, 16), (12, 15), (13, 16), (14, 17)):
        f.p(x, 6, z, 'hay_block[axis=x]')
    for x, z in ((5, 5), (11, 5), (5, 15), (11, 15)):
        f.p(x, 8, z, 'chain[axis=y]'); f.p(x, 7, z, 'lantern[hanging=true]')
    # hầm sổ thuế ẩn dưới sàn (x=10..15, z=14..19, y=-4..-1)
    f.box(10, -4, 14, 15, -1, 19, 'air')
    f.box(9, -5, 13, 16, -5, 20, DA); f.box(9, -4, 13, 16, -1, 13, DA); f.box(9, -4, 20, 16, -1, 20, DA)
    f.box(9, -4, 14, 9, -1, 19, DA); f.box(16, -4, 14, 16, -1, 19, DA)
    f.p(11, 0, 15, 'dark_oak_trapdoor[facing=north,half=top,open=false]')
    for y in range(-4, 0): f.p(11, y, 14, 'ladder[facing=south]')
    f.p(14, -4, 18, F_('desk_dark_oak', 'north')); f.p(14, -3, 18, F_('writing_set', 'north'))
    f.p(13, -4, 18, 'barrel[facing=up]'); f.p(15, -4, 17, 'chest[facing=west]'); f.p(12, -1, 17, 'lantern[hanging=true]')
    f.sign(6, 3, -1, 'north', ['Kho Thóc', 'Đồng Vàng', '', ''], 'dark_oak', True)
    f.mark('door', 8, 1, -2, 180); f.mark('inside', 8, 1, 5, 0); f.mark('barn', 8, 1, 5, 0); f.mark('ban_do_thue', 13, -4, 16, 180)

# ------------------------------------------------------------------ Quán Bông Lúa (17x13)
def quan(f):
    """Quán Bông Lúa 17x13: hiên rộng có bàn uống, quầy bếp tầng trệt, 3 giường tầng hai."""
    f.s = kieu(wall=OCHRE, trim='dark_oak', roof='spruce', roofblock='spruce_planks', post='stripped_spruce_log', beam='spruce_log', plank='spruce', door='dark_oak')
    W, D = 17, 13
    f.foundation(0, 0, W-1, D-1, clear=16, floor='spruce_planks')
    # hiên trước z=0..2, thân nhà z=3..12
    f.box(0, 0, 0, W-1, 0, 2, 'cobblestone')
    for x in (0, 5, 11, W-1): f.box(x, 1, 0, x, 4, 0, log('stripped_spruce_log'))
    f.box(0, 4, 0, W-1, 4, 2, 'spruce_slab[type=bottom]')
    # tường thân nhà y=1..9
    for y in range(1, 10):
        for x in range(W):
            for z in (3, D-1): f.p(x, y, z, DA if y == 1 else OCHRE if y < 6 else PLASTER2)
        for z in range(3, D):
            for x in (0, W-1): f.p(x, y, z, DA if y == 1 else OCHRE if y < 6 else PLASTER2)
    for x in (0, 5, 11, W-1):
        for z in (3, D-1): f.box(x, 1, z, x, 9, z, log('stripped_spruce_log'))
    f.box(1, 5, 4, W-2, 5, D-2, 'spruce_planks')
    f.gable(0, 3, W-1, D-1, 10, ridge='x', over=1, mat='spruce', block='spruce_planks', trim='dark_oak', wall=PLASTER2)
    # cửa chính & cửa sổ
    f.double(7, 1, 3, 'north'); f.p(8, 3, 2, 'lantern[hanging=true]'); step(f, 6, 9, -1)
    for x in (2, 3, 13, 14): f.p(x, 2, 3, 'glass_pane'); f.p(x, 7, 3, 'glass_pane')
    for z in (6, 9): f.p(0, 2, z, 'glass_pane'); f.p(W-1, 2, z, 'glass_pane'); f.p(0, 7, z, 'glass_pane'); f.p(W-1, 7, z, 'glass_pane')
    # thang lên tầng 2 ở bên phải (x=14..15, z=5..9)
    for i in range(5):
        f.p(14, 1+i, 5+i, stairs('spruce', 'south')); f.p(15, 1+i, 5+i, stairs('spruce', 'south'))
        f.box(14, 2+i, 5+i, 15, 4+i, 5+i, 'air')
    f.box(14, 5, 5, 15, 5, 9, 'air'); f.p(13, 6, 6, 'dark_oak_fence'); f.p(13, 6, 7, 'dark_oak_fence'); f.p(13, 6, 8, 'dark_oak_fence')
    # quầy & bếp tầng trệt
    for x in range(2, 7): f.p(x, 1, 9, F_('counter_spruce', 'north'))
    f.p(2, 1, 11, 'smoker[facing=north,lit=true]'); f.p(3, 1, 11, 'barrel[facing=up]'); f.p(5, 1, 11, 'cauldron')
    for x, z in ((3, 6), (10, 6), (10, 9)):
        f.p(x, 1, z, F_('table_spruce', 'north')); f.p(x-1, 1, z, F_('chair_spruce', 'east')); f.p(x+1, 1, z, F_('chair_spruce', 'west'))
    f.p(2, 1, 1, F_('bench_spruce', 'north')); f.p(13, 1, 1, F_('bench_spruce', 'north'))
    f.p(8, 4, 7, 'lantern[hanging=true]'); f.p(4, 4, 10, 'lantern[hanging=true]')
    # tầng 2: 3 giường
    for i, x in enumerate((2, 6, 10)):
        f.bed(x, 6, 10, 'south', ('orange', 'yellow', 'brown')[i]); f.p(x+1, 6, 11, F_('nightstand_spruce', 'north'))
        f.mark(f'bed{i}', x, 6, 9, 180)
    f.p(8, 9, 7, 'lantern[hanging=true]')
    f.sign(6, 3, 2, 'north', ['Quán', 'Bông Lúa', '', ''], 'oak', True)
    f.mark('door', 8, 1, -2, 180); f.mark('inside', 8, 1, 7, 0)

# ------------------------------------------------------------------ Hội chợ lúa (19x11)
def hoi_cho(f):
    """Mái che hội chợ lúa 19x11 bằng rơm, 5 sạp nông sản và đèn treo."""
    f.s = kieu(wall=OCHRE, trim='oak', post='stripped_oak_log', beam='oak_log', plank='oak')
    W, D = 19, 11
    f.foundation(0, 0, W-1, D-1, clear=12, floor='dirt_path')
    for x in (0, 6, 12, W-1):
        for z in (0, D-1): f.box(x, 1, z, x, 4, z, log('stripped_oak_log'))
    f.gable(0, 0, W-1, D-1, 5, ridge='x', over=1, mat=ROM['roof'], block=ROM['roofblock'], trim='oak', wall='oak_planks')
    goods = ('crate_cabbage', 'sack_flour', 'basket_bread', 'honey_jars', 'crate_apples')
    for i, x in enumerate((2, 5, 9, 13, 16)):
        f.box(x-1, 1, 6, x+1, 1, 7, F_('counter_oak', 'north'))
        f.p(x, 2, 6, F_(goods[i], 'north'))
    for x in (3, 9, 15): f.p(x, 4, 5, 'lantern[hanging=true]')
    f.mark('stall', 9, 1, 4, 0); f.mark('market', 9, 1, 3, 0)

# ------------------------------------------------------------------ Nhà trưởng làng Thea (13x11)
def nha_thea(f):
    """Nhà trưởng làng Thea 13x11, 2 tầng: phòng tiếp dân + sổ sách tầng trệt, 2 giường tầng hai."""
    f.s = kieu(wall=PLASTER, trim='dark_oak', post='stripped_spruce_log', beam='spruce_log', plank='spruce', door='dark_oak')
    W, D = 13, 11
    f.foundation(0, 0, W-1, D-1, clear=15, floor='spruce_planks')
    for y in range(1, 9):
        for x in range(W):
            for z in (0, D-1): f.p(x, y, z, DA if y == 1 else PLASTER)
        for z in range(1, D-1):
            for x in (0, W-1): f.p(x, y, z, DA if y == 1 else PLASTER)
    for x in (0, 6, W-1):
        for z in (0, D-1): f.box(x, 1, z, x, 8, z, log('stripped_spruce_log'))
    f.box(1, 5, 1, W-2, 5, D-2, 'spruce_planks')
    f.gable(0, 0, W-1, D-1, 9, ridge='x', over=1, mat=ROM['roof'], block=ROM['roofblock'], trim='dark_oak', wall=PLASTER)
    f.door(6, 1, 0, 'north'); step(f, 5, 7, -1); f.p(6, 3, -1, 'lantern[hanging=true]')
    for x in (2, 3, 9, 10): f.p(x, 2, 0, 'glass_pane'); f.p(x, 7, 0, 'glass_pane')
    for i in range(5):
        f.p(10, 1+i, 4+i, stairs('spruce', 'south')); f.box(10, 2+i, 4+i, 10, 4+i, 4+i, 'air')
    f.box(10, 5, 4, 10, 5, 8, 'air'); f.p(9, 6, 5, 'dark_oak_fence'); f.p(9, 6, 6, 'dark_oak_fence')
    f.p(3, 1, 7, F_('desk_spruce', 'north')); f.p(3, 2, 7, F_('writing_set', 'north')); f.p(3, 1, 8, F_('chair_spruce', 'north'))
    f.p(1, 1, 8, 'bookshelf'); f.p(1, 2, 8, 'bookshelf'); f.p(6, 4, 5, 'lantern[hanging=true]')
    f.bed(2, 6, 8, 'south', 'yellow'); f.mark('bed0', 2, 6, 7, 180)
    f.bed(6, 6, 8, 'south', 'brown'); f.mark('bed1', 6, 6, 7, 180)
    f.p(6, 8, 5, 'lantern[hanging=true]')
    f.mark('door', 6, 1, -2, 180); f.mark('inside', 6, 1, 5, 0)

# ------------------------------------------------------------------ Nhà nông dân (11x9)
def nha_nong(f, kieu_=0):
    """Nhà nông dân 11x9, mái rơm, có chái nhỏ bên hông và 2 giường."""
    f.s = kieu(wall=OCHRE if kieu_ % 2 == 0 else PLASTER, trim='spruce' if kieu_ % 2 == 0 else 'dark_oak', **(ROM if kieu_ % 3 else ROM_CU))
    W, D = 11, 9
    f.foundation(0, 0, W-1, D-1, clear=12, floor='spruce_planks')
    for y in range(1, 5):
        for x in range(W):
            for z in (0, D-1): f.p(x, y, z, DA if y == 1 else f.s.wall)
        for z in range(1, D-1):
            for x in (0, W-1): f.p(x, y, z, DA if y == 1 else f.s.wall)
    for x in (0, W-1):
        for z in (0, D-1): f.box(x, 1, z, x, 4, z, log(f.s.post))
    f.gable(0, 0, W-1, D-1, 5, ridge='x', over=1, mat=f.s.roof, block=f.s.roofblock, trim=f.s.trim, wall=f.s.wall)
    f.door(5, 1, 0, 'north'); step(f, 4, 6, -1); f.p(5, 3, -1, 'lantern[hanging=true]')
    for x in (2, 8): f.p(x, 2, 0, 'glass_pane'); f.p(x, 2, D-1, 'glass_pane')
    f.p(2, 1, 5, F_('table_oak', 'north')); f.p(3, 1, 5, F_('chair_oak', 'west'))
    f.p(1, 1, 7, 'furnace[facing=north,lit=false]'); f.p(2, 1, 7, 'barrel[facing=up]')
    f.bed(7, 1, 6, 'south', ('brown', 'yellow', 'orange', 'white')[kieu_ % 4]); f.mark('bed0', 7, 1, 5, 180)
    f.bed(9, 1, 6, 'south', ('white', 'brown', 'yellow', 'orange')[kieu_ % 4]); f.mark('bed1', 9, 1, 5, 180)
    f.p(5, 4, 4, 'lantern[hanging=true]')
    f.mark('door', 5, 1, -2, 180); f.mark('inside', 5, 1, 4, 0)

# ------------------------------------------------------------------ Bố cục Làng Đồng Vàng
def layout(w):
    """Làng Đồng Vàng mới: 5 cối xay gió, kho thóc + hầm sổ thuế, Quán Bông Lúa, hội chợ, nhà Thea và 8 nhà nông."""
    from aurelia import Town, plaza, shrine_at, lamps, green, pt
    t = Town(w, 'dongvang')
    plaza(w, 787, -342, 11, DAP, 'cobblestone')
    t.put('hoilua', hoi_cho, 787, -356, 'south', 19)
    t.put('kho', kho_thoc, 762, -352, 'east', 17)
    t.put('quan', quan, 806, -346, 'west', 17)
    t.put('truong', nha_thea, 766, -366, 'south', 13)
    t.put('coixay', coi_quay, 822, -366, 'south', 15)
    for i, (fn, x, z, d) in enumerate(((coi_rach, 700, -340, 'east'), (coi_quay, 846, -396, 'south'), (coi_truc, 764, -262, 'north'), (coi_giao, 872, -308, 'west'))):
        t.put(f'coi{i}', fn, x, z, d, 15)
    for i, (nm, x, z, d) in enumerate((('nd1', 776, -326, 'north'), ('nd2', 767, -334, 'east'), ('nd3', 746, -326, 'east'), ('nd4', 808, -324, 'west'), ('nd5', 830, -340, 'west'), ('nd6', 800, -374, 'south'), ('nd7', 830, -318, 'west'), ('nd8', 792, -300, 'north'))):
        t.put(nm, nha_nong, x, z, d, 11, kieu_=i)
    shrine_at(w, t, 748, -370)
    for p, wd in (([(792, -331), (796, -320), (806, -311), (820, -304)], 4), ([(787, -350), (787, -346)], 4), ([(777, -346), (766, -344), (757, -334), (752, -326)], 3), ([(780, -350), (776, -360), (770, -363)], 3), ([(796, -350), (806, -358), (818, -363), (822, -363)], 3), ([(802, -360), (800, -370)], 3), ([(797, -340), (803, -338), (812, -336), (826, -340)], 3), ([(783, -331), (776, -329)], 3), ([(776, -363), (762, -366), (752, -364)], 3), ([(802, -306), (792, -303)], 3)):
        path(w, p, wd)
    for i, (a, b, c, d, cr) in enumerate(((708, -352, 736, -322, 'wheat[age=7]'), (708, -384, 738, -358, 'wheat[age=7]'), (764, -406, 794, -386, 'wheat[age=7]'), (800, -404, 830, -386, 'wheat[age=6]'), (842, -378, 866, -350, 'wheat[age=7]'), (842, -342, 864, -316, 'potatoes[age=7]'), (752, -300, 782, -278, 'wheat[age=7]'), (806, -292, 838, -270, 'wheat[age=7]'), (720, -314, 746, -292, 'carrots[age=7]'))):
        field(w, a, b, c, d, cr, i)
    if not w.dry:
        garden(Frame(w, 752, 0, -314), 0, 0, 10, 8, gate=(5, 0), seed=31); garden(Frame(w, 836, 0, -356), 0, 0, 9, 8, gate=(0, 4), seed=32)
        for i in range(4): Frame(w, 756+i*3, 0, -318).p(0, w.ground(756+i*3, -318)+1, 0, F_('skep', 'south'))
        sb.stall(Frame(w, 795, 0, -345, 3), 'orange', ('hay_block[axis=x]', 'pumpkin'))
        sb.well(Frame(w, 780, w.ground(780, -338), -338, 0))
    lamps(w, ((776, -350), (798, -334), (794, -326), (769, -341), (758, -330), (808, -361), (818, -336), (764, -363)), 'oak')
    green(w, t, 787, -340, 66, 41, ((770, -374, 'oak', 9), (814, -350, 'oak', 8), (756, -340, 'oak', 6), (790, -316, 'birch', 8), (840, -330, 'oak', 9), (738, -340, 'oak', 8), (812, -380, 'birch', 8), (784, -378, 'oak', 6)))
    retain(w, 720, -400, 860, -280)
    t.A['dv_plaza'] = pt(w, 783, -345, 150); t.A['dv_field'] = pt(w, 737, -340, 90); t.A['dv_kids'] = pt(w, 791, -337, 300)
    return t.A

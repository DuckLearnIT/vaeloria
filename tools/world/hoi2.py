"""Hồi 2: Cống Ngầm Cổ, Hầm Bạch Thành với Trụ Ấn Phương Nam, tầng hầm Học Viện, Xưởng Đúc Hoàng Gia, nước ngập Bến Liễu,
giếng cạn Đồng Vàng, Cổng Đèo Sương và dấu vết bốn tinh anh. Tọa độ khung gốc, bám theo sách lore của Hoa."""
from diadanh import *
from aurelia import pt
WMARB = Patch(('smooth_quartz', 9), ('calcite', 2.6), ('polished_diorite', .5), cell=8, fuzz=.08); WFLOOR = Patch(('polished_diorite', 4), ('smooth_quartz', 2), ('calcite', 2), cell=3)
ASH = Patch(('light_gray_concrete_powder', 4), ('tuff', 3), ('gravel', 1.4), ('gray_concrete_powder', 2), cell=3); BLK = Patch(('polished_blackstone_bricks', 5), ('blackstone', 1.4), ('deepslate_tiles', 4), ('cracked_deepslate_tiles', .8), cell=5)
NUOC = 'vaeloria:shallow_water'
def mk(A, n, x, y, z, yaw=0): A[n] = [x+.5, y, z+.5, yaw]
SEW = Patch(('mud_bricks', 9), ('packed_mud', 1), cell=7, fuzz=.1); SEWB = Patch(('mossy_stone_bricks', 3), ('stone_bricks', 2.4), cell=6, fuzz=.15)
class Song(Mix):
    """Tường cống: chân đá rêu ẩm, trên gạch bùn, ranh giới lượn theo mực nước cũ."""
    def __init__(s, y0): s.y0 = y0
    def at(s, x, y, z): return (SEWB if y < s.y0+2.4+1.6*soft(x+z, 0, 9, 7) else SEW).at(x, y, z)
def vault(f, x0, y0, z0, x1, z1, hgt, wall, floor, along='x', wet=True):
    """Hành lang mái vòm gạch, nước ngập mắt cá."""
    mid, half = ((z0+z1)/2, (z1-z0)/2+1) if along == 'x' else ((x0+x1)/2, (x1-x0)/2+1); spring = hgt-half*.62
    for x in range(x0-1, x1+2):
        for z in range(z0-1, z1+2):
            u = abs((z if along == 'x' else x)-mid); end = (x in (x0-1, x1+1)) if along == 'x' else (z in (z0-1, z1+1)); top = spring+(half*.62)*max(0, 1-(u/half)**2)**.5
            for y in range(-1, hgt+2):
                if y == -1: f.p(x, y0-1, z, floor)
                elif end or u >= half-.01 or y > top: f.p(x, y0+y, z, wall)
                else: f.p(x, y0+y, z, NUOC if y == 0 and wet else 'air')
# ------------------------------------------------------------------ Cống Ngầm Cổ
def mo(f, x0, y, z0, x1, z1, step, level):
    """Ánh sáng mờ tỏa trong không khí để hầm tối mà vẫn nhìn rõ đường."""
    for x in range(min(x0, x1), max(x0, x1)+1, step):
        for z in range(min(z0, z1), max(z0, z1)+1, step):
            if f.g(x, y, z) == 'air': f.p(x, y, z, f'light[level={level}]')
def cong(w):
    A = {}; sx, sz = SEWER
    if w.dry: return A
    f = Frame(w, 0, 0, 0); X0 = sx+12; Y = 47
    # cửa cống gỉ và hai chậu dầu ngoài cùng
    for i, z in enumerate((-3, 3)): f.p(sx+9, 62, sz+z, 'polished_blackstone'); f.sw(f'chau_{i+1}', f'chau_{i+1}', sx+9, 63, sz+z, F_('oil_bowl'), F_('oil_bowl_lit')); mk(A, f'chau_{i+1}', sx+9, 62, sz+z-(1 if z > 0 else -1))
    f.box(X0, 62, sz-3, X0+3, 67, sz+3, MUDBRICK)
    for z in range(-2, 3):
        for y in range(0, 5):
            if abs(z) == 2 and y == 4: continue
            for x in (1, 2, 3): f.p(X0+x, 62+y, sz+z, 'air')
            f.p(X0, 62+y, sz+z, CU if abs(z) == 2 or y in (0, 4) else 'waxed_oxidized_cut_copper'); f.sw('cua_cong', 'cong_mo', X0, 62+y, sz+z, None, 'air')
    f.sw('cua_cong', 'cong_mo', X0-1, 64, sz, F_('valve_wheel', 'west'), 'air'); mk(A, 'van_cong', X0-1, 63, sz, 90)
    f.box(X0+1, 61, sz-2, X0+4, 61, sz+2, DARKF); flight(f, X0+4, 61, sz, 'east', 16, 2, MUDBRICK, 'mossy_stone_brick', 4)
    for i in (3, 9, 14): f.p(X0+4+i, 61-i+4, sz-2, F_('lantern_off_hang')) if i != 9 else None
    # đường cống chính
    x0, x1 = X0+20, X0+54; vault(f, x0, Y, sz-7, x1, sz+7, 8, Song(Y), Patch(('mossy_stone_bricks', 3), ('mud_bricks', 3), ('packed_mud', 2), ('mossy_cobblestone', 1), cell=3)); f.box(x0-1, Y, sz-2, x0-1, Y+4, sz+2, 'air'); f.p(x0-1, Y+4, sz-2, MUDBRICK); f.p(x0-1, Y+4, sz+2, MUDBRICK)
    for x in range(x0+3, x1, 8):
        for z, d in ((sz-6, 'south'), (sz+6, 'north')):
            f.box(x, Y, z-(1 if z < sz else 0), x, Y+7, z+(1 if z > sz else 0), DARK); f.p(x, Y+4, z+(1 if z < sz else -1), stairs('polished_blackstone_brick', opp(d), 'top')) if 0 else None
        f.box(x, Y+7, sz-5, x, Y+7, sz+5, 'polished_blackstone_bricks')
    for z in (sz-6, sz-7, sz+6, sz+7):         # lề khô hai bên
        for x in range(x0, x1+1):
            if f.g(x, Y, z) == NUOC: f.p(x, Y, z, Patch(('mossy_stone_brick_slab[type=bottom]', 3), ('stone_brick_slab[type=bottom]', 2), ('mud_brick_slab[type=bottom]', 2), cell=2) if h(x, 7, z) > .08 else NUOC)
    for x, z, k, d in ((x0+6, sz-7, 'engineer_bones', 'south'), (x0+9, sz+7, 'potions', 'north'), (x0+14, sz+7, 'crate_ore', 'north'), (x0+22, sz-7, 'basket_laundry', 'south'), (x0+30, sz+7, 'broken_jars', 'north')): f.p(x, Y, z, 'mossy_stone_bricks'); f.p(x, Y+1, z, F_(k, d))
    for x, z in ((x0+5, sz+2), (x0+17, sz-3), (x0+28, sz+4)): f.p(x, Y+7, z, 'mud_bricks'); f.p(x, Y+6, z, 'hanging_roots'); f.p(x, Y+5, z, 'air')
    for x in (x0+2, x0+12, x0+25): f.p(x, Y+6, sz, 'iron_bars'); f.p(x, Y+7, sz, 'mud_bricks')
    # chậu thứ ba nằm giữa vùng khí: lao vào, châm lửa, khí cháy hết
    f.box(x1-11, Y, sz-10, x1-7, Y+4, sz-8, 'air'); shell(f, x1-11, Y, sz-10, x1-7, Y+4, sz-8, MUDBRICK, DARKF); f.box(x1-11, Y, sz-7, x1-7, Y+3, sz-7, 'air'); f.p(x1-9, Y, sz-10, 'polished_blackstone'); f.sw('chau_3', 'chau_3', x1-9, Y+1, sz-10, F_('oil_bowl'), F_('oil_bowl_lit')); mk(A, 'chau_3', x1-9, Y, sz-9); mk(A, 'khi_1', x1-9, Y, sz)
    mk(A, 'enc_cong_a', x0+9, Y, sz); mk(A, 'cong_1', x0+3, Y, sz, 270)
    # bể lắng: nước sâu ở giữa, cầu gạch bắc qua, chậu cuối trên trụ giữa bể
    bx, bz = x1+16, sz+20; f.box(x1+1, Y, sz-2, x1+4, Y+4, sz+2, 'air'); shell(f, x1+2, Y, sz-3, bx+3, Y+4, sz+3, MUDBRICK, DARKF); f.box(x1+1, Y, sz-2, x1+1, Y+3, sz+2, 'air')
    [f.p(x, Y, z, NUOC) for x in range(x1+1, bx+4) for z in range(sz-3, sz+4) if f.g(x, Y, z) == 'air']
    vault(f, bx-11, Y, bz-11, bx+11, bz+11, 9, Song(Y), DARKF, 'z', False); f.box(bx-3, Y, sz+4, bx+3, Y+3, bz-12, 'air'); [f.p(x, Y-1, z, DARKF) for x in range(bx-3, bx+4) for z in range(sz+4, bz-11)]
    for x in (-4, 4): f.box(bx+x, Y, sz+4, bx+x, Y+4, bz-12, MUDBRICK)
    f.box(bx-3, Y+4, sz+4, bx+3, Y+4, bz-12, MUDBRICK)
    for a, b in disk(8.4):
        f.box(bx+a, Y-6, bz+b, bx+a, Y-6, bz+b, DARK); f.box(bx+a, Y-5, bz+b, bx+a, Y-2, bz+b, 'water[level=0]'); f.p(bx+a, Y-1, bz+b, 'water[level=0]')
        if (a, b) in set(rim(8.4)): f.box(bx+a, Y-5, bz+b, bx+a, Y-1, bz+b, DARK); f.p(bx+a, Y, bz+b, 'mossy_stone_brick_slab[type=bottom]')
    for a, b in disk(2.4): f.box(bx+a, Y-5, bz+b, bx+a, Y-1, bz+b, DARK if a*a+b*b > 3 else 'chiseled_polished_blackstone')
    for q in range(3, 9): f.box(bx-1, Y-1, bz-q, bx+1, Y-1, bz-q, 'mossy_stone_bricks'); f.box(bx-1, Y-1, bz+q, bx+1, Y-1, bz+q, 'mossy_stone_bricks'); f.box(bx-1, Y, bz-q, bx+1, Y, bz-q, 'air'); f.box(bx-1, Y, bz+q, bx+1, Y, bz+q, 'air')
    for a in (-7, 7):
        for b in (-10, -5, 5, 10):
            if (a, b) in ((-7, 5), (7, 5), (-7, -5), (7, -5)): a2 = 10 if a > 0 else -10
            else: a2 = a
            f.box(bx+a2, Y, bz+b, bx+a2, Y+9, bz+b, DARK); f.p(bx+a2, Y+5, bz+b, 'chiseled_polished_blackstone')
    for b in (-5, 5): f.box(bx-11, Y+6, bz+b, bx+11, Y+6, bz+b, 'polished_blackstone_bricks'); f.box(bx, Y+4, bz+b, bx, Y+5, bz+b, 'chain[axis=y]'); f.p(bx, Y+3, bz+b, F_('lantern_off_hang'))
    f.p(bx, Y, bz, 'polished_blackstone'); f.sw('chau_4', 'chau_4', bx, Y+1, bz, F_('oil_bowl'), F_('oil_bowl_lit')); mk(A, 'chau_4', bx, Y, bz-1); mk(A, 'khi_2', bx, Y, bz); mk(A, 'enc_cong_b', bx, Y, bz-9.5 if 0 else bz-10)
    for x, z, k in ((-10, -9, 'engineer_bones'), (10, -10, 'sack_pile'), (-10, 9, 'bucket'), (9, 9, 'crate_ore')): f.p(bx+x, Y, bz+z, F_(k, 'south'))
    for x, z in ((-10, 0), (10, 0)): f.box(bx+x+(1 if x > 0 else -1), Y+3, bz, bx+x+(1 if x > 0 else -1), Y+4, bz+1, 'iron_bars'); f.p(bx+x, Y+2, bz, 'glow_lichen[%s=true]' % ('east' if x > 0 else 'west'))
    # song sắt sau bể, mở khi chậu cuối cháy
    f.box(bx-2, Y, bz+12, bx+2, Y+3, bz+13, 'air'); f.box(bx-2, Y-1, bz+12, bx+2, Y-1, bz+13, DARKF); [f.sw('song_cong', 'chau_4', bx+a, Y+q, bz+12, 'iron_bars', 'air') for a in range(-2, 3) for q in range(4)]
    # nhà kho kín của Hội Tịch Mạch
    kx, kz = bx, bz+21; shell(f, kx-9, Y, kz-7, kx+9, Y+5, kz+5, BRICK, BRICKF, 'dark_oak_planks'); f.box(bx-2, Y, bz+13, bx+2, Y+3, kz-7, 'air')
    for x in (-5, 5): [(f.box(kx+x, Y, kz+z, kx+x, Y+5, kz+z, log('stripped_dark_oak_log'))) for z in (-5, 3)]; f.box(kx+x, Y+5, kz-7, kx+x, Y+5, kz+5, log('dark_oak_log', 'z'))
    for x, z, k, d in ((-9, -6, 'blankets', 'east'), (-9, -5, 'blankets', 'east'), (-9, -4, 'blankets', 'east'), (-8, -6, 'blankets', 'south'), (-9, -2, 'sack_pile', 'east'), (-9, 0, 'crate_cabbage', 'east'), (-9, 1, 'crate_carrots', 'east'), (9, -6, 'weapon_rack', 'west'), (9, -4, 'crate_ore', 'west'), (9, -3, 'crate_ore', 'west'), (9, 0, 'keg', 'west'), (9, 1, 'keg', 'west'), (-7, 5, 'basket_laundry', 'north'), (-8, 5, 'lantern_off_stand', 'north'), (7, 5, 'firewood', 'north')): f.p(kx+x, Y, kz+z, F_(k, d))
    for x in (-8, -7): f.p(kx+x, Y+1, kz-6 if x == -8 else kz-6, F_('blankets', 'south')) if x == -8 else None
    f.table(kx-1, kz-1, kx+2, kz, Y, 'dark_oak'); f.p(kx-1, Y+1, kz-1, F_('open_book', 'south')); f.p(kx, Y+1, kz, F_('writing_set', 'south')); f.p(kx+2, Y+1, kz-1, F_('candlestick')); f.p(kx+1, Y+1, kz, F_('potions')); f.chair(kx, Y, kz+1, 'north', 'dark_oak'); f.p(kx+4, Y, kz-6, F_('easel_map', 'south')); f.p(kx-3, Y+2, kz+5, F_('note_wall', 'north')); f.p(kx-2, Y+2, kz+5, F_('note_wall', 'north'))
    f.box(kx+7, Y, kz+3, kx+8, Y+3, kz+4, CU); f.p(kx+7, Y+1, kz+2, F_('valve_wheel', 'north')); f.lamp(kx, Y+5, kz-4, 1); f.lamp(kx-7, Y+5, kz, 1); f.lamp(kx+7, Y+5, kz-2, 1); chest(f, kx+9, Y, kz+2, 'west', ('willow_tonic', 2), ('hunter_stew', 2), ('solbrook_iron', 6)); mk(A, 'enc_kho', kx, Y, kz-4); mk(A, 'nha_kho', kx, Y, kz-3)
    # phòng khám của Elena
    ex, ez = kx, kz+13; f.box(kx, Y, kz+6, kx, Y+1, kz+7, 'air'); f.box(kx, Y-1, kz+6, kx, Y-1, kz+7, 'spruce_planks')
    WC = Patch(('mushroom_stem', 7), ('calcite', 2.4), ('stone_bricks', 1.6), cell=7, fuzz=.08); shell(f, ex-8, Y, ez-5, ex+8, Y+4, ez+5, WC, 'spruce_planks', 'spruce_planks'); f.box(kx, Y, kz+6, kx, Y+1, kz+7, 'air'); f.door(kx, Y, kz+7, 'south')
    for x in (-4, 4): f.box(ex+x, Y+4, ez-5, ex+x, Y+4, ez+5, log('stripped_spruce_log', 'z')); f.box(ex+x, Y, ez-5, ex+x, Y+4, ez-5, log('stripped_spruce_log')); f.box(ex+x, Y, ez+5, ex+x, Y+4, ez+5, log('stripped_spruce_log'))
    for x in (-8, -7, -6): [f.p(ex+x, Y+q, ez-5, V('shelf_jars', 'spruce', 'south')) for q in (1, 2)]; f.p(ex+x, Y, ez-5, F_('broken_jars', 'south') if x == -7 else V('counter', 'spruce', 'south'))
    f.p(ex-8, Y, ez-3, V('desk', 'spruce', 'east')); f.p(ex-8, Y+1, ez-3, F_('mortar', 'east')); f.p(ex-8, Y, ez-2, V('desk', 'spruce', 'east')); f.p(ex-8, Y+1, ez-2, F_('potions', 'east')); f.p(ex-7, Y, ez-2, V('stool', 'spruce', 'west')); f.p(ex-8, Y+3, ez-3, F_('herbs_ceiling'))
    for z in (0, 3): f.bed(ex-7, Y, ez+z, 'east', 'white'); f.p(ex-8, Y, ez+z+1, V('nightstand', 'spruce', 'east')); f.p(ex-8, Y+1, ez+z+1, F_('candlestick') if z else F_('jug'))
    f.p(ex-2, Y, ez+5, F_('chalkboard', 'north')); f.p(ex+1, Y, ez+5, F_('washstand', 'north')); f.p(ex+2, Y, ez+5, F_('bucket', 'north')); f.p(ex, Y, ez-5, 'air')
    f.p(ex+6, Y, ez+4, V('desk', 'spruce', 'north')); f.p(ex+7, Y, ez+4, V('desk', 'spruce', 'north')); f.p(ex+6, Y+1, ez+4, F_('paper_lantern_low')); f.p(ex+7, Y+1, ez+4, F_('notes', 'north')); f.p(ex+6, Y, ez+3, F_('shawl', 'south')); f.rug(ex-2, ez-2, ex+3, ez+2, Y, 'green', 'cyan') if 0 else [f.p(ex+a, Y, ez+b, 'moss_carpet' if (a, b) == (0, 0) else 'green_carpet' if abs(a) < 3 and abs(b) < 2 else 'brown_carpet') for a in range(-3, 4) for b in range(-2, 3)]
    f.box(ex+8, Y, ez-2, ex+8, Y+2, ez, 'polished_andesite'); f.sw('tu_da', 'tu_da_mo', ex+7, Y, ez-1, 'chiseled_stone_bricks', 'stone_brick_slab[type=bottom]'); f.p(ex+7, Y, ez-2, 'stone_bricks'); f.p(ex+7, Y, ez, 'stone_bricks'); f.box(ex+7, Y+1, ez-2, ex+7, Y+1, ez, 'smooth_stone_slab[type=bottom]'); f.p(ex+7, Y+1, ez-2, F_('flowers_vase')) if 0 else f.p(ex+8, Y+3, ez-1, WC)
    f.p(ex+4, Y+3, ez, F_('herbs_ceiling')); f.p(ex-1, Y+3, ez-3, F_('herbs_ceiling')); f.p(ex, Y+4, ez, F_('lantern_off_hang')); f.p(ex+5, Y, ez-5, F_('basket_laundry', 'south')); f.p(ex+6, Y, ez-5, F_('cloth_bolts', 'south')); f.p(ex+1, Y+2, ez-5, F_('coat_hooks', 'south')) if 0 else None; f.box(ex+8, Y, ez+2, ex+8, Y+4, ez+2, 'spruce_planks'); f.box(ex+7, Y, ez+2, ex+7, Y+4, ez+2, 'ladder[facing=west]')
    f.sw('den_elena', 'cong_xong', ex+3, Y, ez+5, F_('paper_lantern_dead'), F_('paper_lantern_low')); f.p(ex-4, Y+1, ez-4, 'lantern[hanging=false]') if 0 else None; f.p(ex-5, Y, ez-5, 'lantern[hanging=false]'); f.p(ex+4, Y, ez-4, 'lantern[hanging=false]')
    mk(A, 'thu_elena', ex+7, Y, ez+3, 0); mk(A, 'benh_an', ex-2, Y, ez+4, 0); mk(A, 'tu_da', ex+6, Y, ez-1, 270); mk(A, 'phong_kham', ex, Y, ez-3, 0); mk(A, 'thang_thoat', ex+6, Y, ez+2, 270); mk(A, 'lyra_kham', ex+2, Y, ez+2, 200)
    # miệng thang thoát trong xóm bỏ hoang
    ax, az = HAMLET[0]-3, HAMLET[1]+4; g = w.ground(ax, az); f.p(ax, g, az, 'spruce_planks'); f.p(ax, g+1, az, 'spruce_trapdoor[facing=north,half=bottom,open=true]'); mk(A, 'len_dam', ax+1, g+1, az+1, 40); ex_, ez_ = HAMLET[0]+3, HAMLET[1]-4; A['so_elena'] = [ex_+.5, w.ground(ex_, ez_)+1, ez_+.5, 180]; mo(f, x0+4, Y+3, sz-4, x1-2, sz+4, 8, 11); mo(f, bx-8, Y+4, bz-8, bx+8, bz+8, 8, 12); mo(f, x1+3, Y+2, sz, bx, sz, 6, 10); mo(f, bx, Y+2, sz+4, bx, bz-13, 6, 10); return A
# ------------------------------------------------------------------ Hầm Bạch Thành
VC = (705, 318); VF, VT = 46, 75; VR = 27
def hamtrang(w):
    A = {}
    if w.dry: return A
    f = Frame(w, 0, 0, 0); P = w.sites[(694, 370, 0)]; assert P == 105, P
    # cầu thang đá trắng giấu dưới sàn, ngay trước ngai
    for i in range(20):
        y, z = P-i, 379+i
        for x in range(713, 720):
            e = x in (713, 719)
            for q in range(y-2, min(y+6, P)):
                if q < P: f.p(x, q, z, WMARB if e or q < y or q == y+5 else stairs('smooth_quartz', 'north') if q == y else 'air')
            if not e and y+5 > P:
                for q in (P, P+1): f.sw('san_ngai', 'ham_mo', x, q, z, None, stairs('smooth_quartz', 'north') if q == y else 'air')
        if i % 5 == 4: [f.p(x, y+3, z, F_('wall_candle', d)) for x, d in ((714, 'east'), (718, 'west'))]
    Y = P-19; shell(f, 701, Y, 399, 719, Y+6, 405, WMARB, WFLOOR); f.box(714, Y, 398, 718, Y+4, 398, 'air')
    for x in (709, 713): f.box(x, Y, 405, x, Y+6, 405, 'quartz_pillar[axis=y]')
    f.p(711, Y+2, 405, F_('tapestry_low', 'north')); f.p(711, Y+3, 405, F_('tapestry_high', 'north')); f.p(711, Y, 402, F_('chandelier')) if 0 else None; f.lamp(711, Y+6, 402, 1); f.p(719, Y, 405, 'potted_azalea_bush')
    n = Y-VT; flight(f, 705, Y-1, 398, 'north', n+1, 2, WMARB, 'smooth_quartz', 5)       # đoạn thứ hai quay ngược về bắc
    for i in range(2, n, 5): [f.p(x, Y-1-i+3, 398-i, F_('wall_candle', d)) for x, d in ((703, 'east'), (707, 'west'))]
    z1 = 398-n-1; z0 = VC[1]+VR+9; Y = VT
    # hành lang tượng kỵ sĩ quay lưng lại Trụ Ấn: nửa ngoài đá trắng, nửa trong đã hóa đen
    shell(f, 700, Y, z0, 710, Y+9, z1, WMARB, WFLOOR); f.box(703, Y, z1+1, 707, Y+4, z1+1, 'air')
    L = z1-z0
    for k in range(4):
        z = z1-3-round(k*(L-6)/3)
        for x, d in ((701, 'east'), (709, 'west')):
            f.box(x, Y-1, z, x, Y-1, z, 'gold_block' if 0 else 'chiseled_quartz_block'); f.sw(f'tuong_{k+1}', f'tuong_{k+1}', x, Y+2, z, F_('knight_statue', 'south'), F_('knight_statue', 'north')); f.p(x, Y, z, 'chiseled_quartz_block'); f.p(x, Y+1, z, 'quartz_pillar[axis=y]'); [f.p(x+a, Y, z+b, stairs('quartz', d_)) for a, b, d_ in ((1, 0, 'west'), (-1, 0, 'east'), (0, 1, 'north'), (0, -1, 'south'))]
        mk(A, f'tuong_{k+1}', 705, Y, z, 0)
        for x in (700, 710): f.box(x, Y, z+3 if k < 3 or 1 else z, x, Y+9, z+3, 'quartz_pillar[axis=y]') if z+3 <= z1 else None
        f.p(705, Y+9, z, 'chain[axis=y]'); f.p(705, Y+8, z, F_('chandelier'))
        for x, d in ((700, 'east'), (710, 'west')): (f.p(x, Y+4, z, F_('tapestry_low', d)), f.p(x, Y+5, z, F_('tapestry_high', d)))
    for x in range(700, 711):       # đường rãnh khắc bông lúa dẫn tới cửa ấn
        for z in range(z0, z1+1):
            if x in (703, 707): f.p(x, Y-1, z, 'chiseled_quartz_block' if z % 3 else 'gold_block')
            t = (z-z0)/L
            if h(x, 3, z) > t*2.6+.05: f.p(x, Y-1, z, BLK)
        for y in range(0, 10):
            for z in range(z0, z0+7):
                for xx in (699, 711):
                    if h(xx, y, z, 5) > (z-z0)/6: f.p(xx, Y+y, z, BLK)
    mk(A, 'ham_trang', 705, Y, z1-1, 180); mk(A, 'enc_tuong', 705, Y, (z0+z1)//2)
    # cửa ấn: đá đen, khe vàng, chỉ mở khi cả bốn cặp tượng nhìn vào Trụ Ấn
    f.box(699, Y-1, z0-2, 711, Y+10, z0-1, BLK)
    for a in range(-2, 3):
        for q in range(0, 6):
            if abs(a) == 2 and q == 5: continue
            for z in (z0-1, z0-2): f.p(705+a, Y+q, z, 'chiseled_polished_blackstone' if a == 0 and q in (2, 3) else 'gilded_blackstone' if a == 0 else 'polished_blackstone'); f.sw('cua_an', 'tuong_xong', 705+a, Y+q, z, None, 'air')
    f.p(702, Y+2, z0, F_('wall_candle', 'south')); f.p(708, Y+2, z0, F_('wall_candle', 'south')); mk(A, 'cua_an', 705, Y, z0+1, 0)
    # đại sảnh hắc diện
    cx, cz = VC; G = {}
    for a, b in disk(VR+1.5):
        d = math.hypot(a, b); top = VF+33+int(7*max(0, 1-(d/(VR+1))**2)**.5)
        if d > VR+.2: f.box(cx+a, VF-3, cz+b, cx+a, top+2, cz+b, BLK); continue
        f.box(cx+a, VF-3, cz+b, cx+a, VF-2, cz+b, BLK); f.box(cx+a, VF, cz+b, cx+a, top, cz+b, 'air'); f.box(cx+a, top+1, cz+b, cx+a, top+2, cz+b, BLK)
        fl = ASH if d < 8.5+2*soft(cx+a, cz+b, 4, 8) else 'waxed_oxidized_cut_copper' if int(d) in (12, 19) else 'sea_lantern' if int(d) == 15 and (a+b) % 7 == 0 else CU if (a == 0 or b == 0) and d < 20 else DARKF; f.p(cx+a, VF-1, cz+b, fl)
    f.box(703, Y, cz+VR-1, 707, Y+4, z0-3, 'air'); f.box(702, Y-1, cz+VR+1, 708, Y-1, z0-3, BLK)
    for x in (702, 708): f.box(x, Y, cz+VR+2, x, Y+5, z0-3, BLK)
    f.box(702, Y+5, cz+VR+2, 708, Y+5, z0-3, BLK); f.box(703, Y, cz+VR, 707, Y+4, z0-3, 'air')
    # đường dốc chạy vòng theo vách, từ ban công xuống sàn
    H0 = VT-VF; R1, R2 = 22.3, 27.2
    for a, b in disk(VR+.2):
        d = math.hypot(a, b)
        if d < R1: continue
        t = (math.atan2(a, b)) % math.tau       # 0 là phía nam, tăng dần sang đông
        arc = max(0, t*24.6-7); y2 = H0*2-arc; flat_ = t*24.6 < 7 or t > math.tau-.32
        if flat_: y2 = H0*2
        if y2 < 0 or (not flat_ and arc > H0*2+1): continue
        y = VF+int(y2)//2; half = int(y2) % 2 == 1; q = (cx+a, cz+b)
        f.box(q[0], y-3, q[1], q[0], y-1, q[1], BLK); f.box(q[0], y, q[1], q[0], y+5, q[1], 'air')
        if half: f.p(q[0], y, q[1], 'polished_blackstone_brick_slab[type=bottom]')
        if d < R1+1: f.p(q[0], y, q[1], 'polished_blackstone_bricks'); f.p(q[0], y+1, q[1], 'polished_blackstone_brick_wall') if int(t*24.6) % 6 else f.p(q[0], y+1, q[1], 'soul_lantern[hanging=false]')
    f.box(703, Y, cz+VR-1, 707, Y+4, cz+VR+2, 'air')
    te = (H0*2+9)/24.6; mk(A, 'cua_ve', round(cx+math.sin(te)*24.6), VF, round(cz+math.cos(te)*24.6)); mk(A, 'ban_cong', cx, VT, cz+25, 180)
    # tám trụ chống, chỗ nấp khi sàn dội sóng
    for k in range(8):
        an = k*math.tau/8+.39; a, b = round(cx+math.cos(an)*18.4), round(cz+math.sin(an)*18.4); f.box(a-1, VF-1, b-1, a+1, VF, b+1, 'polished_blackstone'); f.box(a, VF, b, a, VF+36, b, BLK); [f.box(a+p, VF, b+q, a+p, VF+30, b+q, BLK) for p, q in ((1, 0), (-1, 0), (0, 1), (0, -1))]; [f.p(a+p*2, VF+3, b+q*2, F_('altar_candles')) if 0 else None for p, q in ((1, 0),)]
        f.p(a, VF+12, b, 'sea_lantern'); [f.p(a+p, VF+12, b+q, 'waxed_oxidized_cut_copper') for p, q in ((1, 0), (-1, 0), (0, 1), (0, -1))]; [f.p(a+p, VF+4, b+q, 'sea_lantern') for p, q in ((1, 0), (-1, 0), (0, 1), (0, -1)) if (a+p-cx)**2+(b+q-cz)**2 < 17.8**2]
    # Trụ Ấn Phương Nam: cây kim bạc cắm từ trần xuống sàn
    SIL = Patch(('iron_block', 7), ('light_gray_concrete', 2), ('smooth_stone', 1.2), cell=6, fuzz=.1)
    for y in range(VF-1, VF+41):
        r = 1.3+2.7*min(1, max(0, (y-VF-5)/18)) if y > VF+5 else 2.2-.1*(y-VF)
        for a, b in disk(r): f.p(cx+a, y, cz+b, 'gold_block' if (y-VF) % 9 == 8 else 'chiseled_quartz_block' if (y-VF) % 9 == 7 and (a, b) in set(rim(r)) else SIL)
        if (y-VF) % 9 == 3 and y > VF+8: [f.p(cx+p*round(r+.6), y, cz+q*round(r+.6), 'sea_lantern') for p, q in ((1, 0), (-1, 0), (0, 1), (0, -1))]
    for a, b in rim(3.4): f.p(cx+a, VF, cz+b, 'polished_blackstone_brick_slab[type=bottom]'); f.p(cx+a, VF-1, cz+b, 'gilded_blackstone')
    # lõi trụ ở mặt nam: đóng kín, hở ra khi Thạch Vệ sụp, trống khi đã lấy mảnh ấn
    for a in (-1, 0, 1):
        for q in (0, 1, 2): f.p(cx+a, VF+q, cz+2, 'iron_block'); f.sw('loi_vo', 've_down', cx+a, VF+q, cz+2, 'chiseled_quartz_block' if a == 0 else 'iron_block', 'air')
    f.p(cx, VF, cz+1, 'gold_block'); f.sw('loi_an', 've_down !seal_1', cx, VF+1, cz+1, 'air', F_('seal_core', 'south')); f.p(cx, VF+2, cz+1, 'gold_block'); mk(A, 'loi_tru', cx, VF, cz+4, 0); mk(A, 'fx_tru', cx, VF+1, cz+2)
    # xích lớn từ trụ ra vách như sợi khung cửi
    for k in range(8):
        an = k*math.tau/8+.39
        for r in range(4, 27): x, z = round(cx+math.cos(an)*r), round(cz+math.sin(an)*r); f.p(x, VF+26-int(3*math.sin((r-4)/23*math.pi)), z, 'chain[axis=%s]' % ('x' if abs(math.cos(an)) > abs(math.sin(an)) else 'z')) if f.g(x, VF+26-int(3*math.sin((r-4)/23*math.pi)), z) == 'air' else None
    # Thạch Vệ quỳ như một pho tượng cho tới khi có người chạm vào trụ
    gx, gz = cx, cz-13; S_ = Patch(('calcite', 4), ('polished_diorite', 3), ('smooth_quartz', 2), ('stone', .6), cell=3)
    T = [(x, y, z) for x in (-2, 2) for y in range(0, 2) for z in (-1, 0, 1)]+[(x, y, z) for x in range(-2, 3) for y in range(2, 5) for z in range(-1, 2)]+[(x, y, z) for x in (-3, 3) for y in range(1, 5) for z in (0, 1)]+[(x, y, z) for x in (-1, 0, 1) for y in (5, 6) for z in (0, 1)]
    for x, y, z in T: f.sw('tuong_ve', '!ve_fight !ve_down', gx+x, VF+y, gz+z, 'air', 'gilded_blackstone' if (x, z) == (0, 1) and y > 4 else S_.at(gx+x, VF+y, gz+z))
    for i, (x, z, s_) in enumerate(((-3, -1, 'calcite'), (-2, 1, 'polished_diorite'), (0, 0, 'calcite'), (1, -2, 'diorite'), (2, 1, 'calcite'), (3, 0, 'smooth_quartz'), (0, 2, 'polished_diorite_slab[type=bottom]'), (-1, -1, 'calcite'), (2, -1, 'polished_diorite'), (-4, 1, 'smooth_quartz_slab[type=bottom]'), (4, 2, 'calcite'))): [f.sw('dong_da', 've_down', gx+x, VF+q, gz+z, 'air', s_) for q in range(1+(i in (2, 7, 8)))]
    mk(A, 'enc_thach_ve', gx, VF, gz, 0); mk(A, 'san_ve', cx, VF, cz+12, 180); mk(A, 'tru_an', cx, VF, cz+5, 0)
    ex, ez = A['cua_ve'][0]-.5, A['cua_ve'][2]-.5; ux, uz = math.cos(te), -math.sin(te)
    for r in range(22, 28):
        x, z = round(cx+math.sin(te)*r), round(cz+math.cos(te)*r)
        if math.hypot(x-cx, z-cz) < VR+.3: [f.sw('song_ve', 've_fight !ve_down', x+p, VF+q, z+o, 'air', 'iron_bars') for q in range(4) for p, o in ((0, 0), (1, 0)) if math.hypot(x+p-cx, z+o-cz) < VR+.3]
    # bia Dư Âm trong đoạn hành lang đen
    f.p(700, Y, z0+2, F_('stele', 'east')); f.p(700, Y+1, z0+2, F_('stele_top', 'east')); mk(A, 'du_am_115', 701, Y, z0+2, 90); mk(A, 'len_sanh', 716, P+1, 376, 0); mk(A, 'lyra_sanh', 709, P+1, 378, 300); mo(f, 705, VT+6, z0+2, 705, z1-1, 6, 10); [mo(f, VC[0]-VR+3, VF+q, VC[1]-VR+3, VC[0]+VR-3, VC[1]+VR-3, 8, 14) for q in (6, 17)]; return A
# ------------------------------------------------------------------ Tầng hầm Học Viện Lưu Trữ
def hocvien(w):
    A = {}
    if w.dry: return A
    P = w.sites[(746, 344, 3)]; f = Frame(w, 746, P, 344, 3); f.s = Style(wall=BRICK, plank='dark_oak')
    f.p(18, 0, 14, 'air'); f.sw('nap_ham', 'nap_ham_mo', 18, 0, 14, 'birch_planks', 'spruce_trapdoor[facing=north,half=top,open=true]'); f.sw('nap_ham', 'nap_ham_mo', 18, 1, 14, F_('book_pile'), 'air')
    f.box(18, -7, 14, 18, -1, 14, 'ladder[facing=north]'); f.box(17, -8, 15, 19, -1, 15, BRICK); [f.box(x, -8, 14, x, -1, 14, BRICK) for x in (17, 19)]; f.box(17, -4, 13, 19, -1, 13, BRICK); f.box(18, -7, 13, 18, -5, 13, 'air')
    shell(f, 4, -7, 3, 18, -4, 12, BRICK, BRICKF, 'dark_oak_planks'); f.box(18, -7, 13, 18, -5, 13, 'air'); f.p(18, -8, 14, 'stone_bricks'); f.p(18, -8, 13, 'stone_bricks')
    for x in (8, 13): f.box(x, -4, 3, x, -4, 12, log('dark_oak_log', 'z')); [f.box(x, -7, z, x, -5, z, log('stripped_dark_oak_log')) for z in (3, 12)]
    for x in (10, 11, 12): f.p(x, -7, 3, F_('reweaver_banner', 'south')) if x == 11 else f.p(x, -7, 3, F_('candelabra' if 0 else 'altar_candles', 'south'))
    f.table(9, 6, 12, 7, -7, 'dark_oak'); [f.p(x, -6, z, F_(k, 'south')) for x, z, k in ((9, 6, 'open_book'), (10, 7, 'writing_set'), (11, 6, 'candlestick'), (12, 7, 'notes'))]; [f.chair(x, -7, z, d, 'dark_oak') for x, z, d in ((9, 8, 'north'), (11, 8, 'north'), (10, 5, 'south'))]
    for z in range(4, 12): [f.p(4, -7+k, z, V('bookcase', 'dark_oak', 'east')) for k in range(2)] if z % 4 else f.p(4, -7, z, F_('book_pile', 'east'))
    f.p(6, -7, 12, F_('easel_map', 'north')); f.p(15, -5, 3, F_('note_wall', 'south')); f.p(16, -5, 3, F_('note_wall', 'south'))
    f.box(14, -7, 8, 14, -5, 12, 'iron_bars'); f.box(15, -7, 8, 18, -5, 8, 'iron_bars'); [f.sw('cui_hv', 'hv_tha', 16, y, 8, 'iron_bars', 'air') for y in (-7, -6, -5)]
    f.p(18, -7, 9, 'stone_bricks'); f.box(17, -7, 13, 17, -4, 13, BRICK); f.p(15, -7, 12, F_('blankets', 'north')); f.p(16, -7, 12, F_('bucket', 'north')); f.p(15, -7, 10, F_('blankets', 'east')); f.box(17, -7, 9, 17, -5, 12, BRICK); f.box(18, -7, 9, 18, -5, 12, 'air'); f.box(18, -7, 8, 18, -5, 8, 'air')
    f.lamp(10, -4, 9, 1); f.lamp(6, -4, 6, 1); f.lamp(16, -4, 5, 1); f.mark('ham_hv', 10, -7, 9, 180); f.mark('enc_dietlai', 10, -7, 9); f.mark('sinh_vien', 16, -7, 10, 180); f.mark('mat_thu_17', 12, -7, 8, 180); f.mark('cui_hv', 16, -7, 7, 0); f.mark('nap_ham', 17, 1, 13, 0); f.mark('ho_so_cassian', 7, 1, 13, 0); A.update(f.anchors); return A
# ------------------------------------------------------------------ Xưởng Đúc Hoàng Gia
def xuongduc(w):
    A = {}; X, Z, W, D = 765, 293, 19, 15
    if w.dry: w.sites['xuong'] = y = w.natural(X, Z-W, X+D, Z)+1; w.pad(X-3, Z-W-1, X+D+1, Z+2, y-1, 6)
    path(w, [(738, 276), (748, 283), (760, 284)], 4, PAVE)
    if w.dry: return A
    f = Frame(w, X, w.sites['xuong'], Z, 3); f.s = s = Style(wall=ASHLAR, base=ASHLAR, post='stripped_dark_oak_log', beam='dark_oak_log', trim='dark_oak', plank='dark_oak', door='dark_oak', **SLATE)
    f.foundation(0, 0, W-1, D-1, clear=26, floor=Patch(('polished_andesite', 3), ('stone_bricks', 3), ('deepslate_tiles', 1), cell=3)); f.storey(0, 1, 0, W-1, 7, D-1, every=6); f.gable(0, 0, W-1, D-1, 8, ridge='x')
    f.box(6, 1, 0, 12, 5, 0, 'air'); f.box(5, 1, 0, 5, 5, 0, log('stripped_dark_oak_log')); f.box(13, 1, 0, 13, 5, 0, log('stripped_dark_oak_log')); f.box(5, 6, 0, 13, 6, 0, log('dark_oak_log', 'x')); step(f, 5, 13, -1)
    f.sign(9, 5, -1, 'north', ['Xưởng Đúc', 'Hoàng Gia', '', ''], 'dark_oak'); [arch(f, x, 2, D-1, 'south', 2, 3) for x in (2, 15)]; [arch(f, x, 3, 0, 'north', 2, 3) for x in (2, 15)]
    # hai lò cao và ống khói
    for x in (3, 13):
        f.box(x, 1, 10, x+3, 6, 13, Patch(('bricks', 4), ('granite', 1), ('mud_bricks', 1), cell=3)); f.box(x+1, 1, 10, x+2, 2, 10, 'air'); f.box(x+1, 1, 11, x+2, 2, 12, 'air'); f.box(x+1, 0, 11, x+2, 0, 12, 'magma_block'); [f.sw('lo_cao', 'xuong_mo', x+k, 1, z, 'coal_block' if 0 else 'gray_concrete_powder', 'campfire[lit=true,facing=north]') for k in (1, 2) for z in (11,)]; f.p(x+1, 3, 10, stairs('brick', 'north', 'top')); f.p(x+2, 3, 10, stairs('brick', 'north', 'top'))
        for y in range(7, 22): f.box(x+1, y, 11, x+2, y, 12, 'bricks')
        f.box(x+1, 22, 11, x+2, 22, 12, 'brick_slab[type=bottom]') if 0 else [f.sw('khoi_xuong', 'xuong_mo', x+1, 22, 11, 'brick_slab[type=bottom]', 'campfire[lit=true,facing=north,signal_fire=true]')]
    f.box(8, 0, 9, 11, 0, 12, 'polished_blackstone'); [f.sw('lo_cao', 'xuong_mo', x, 0, z, 'smooth_basalt', 'magma_block') for x in (9, 10) for z in (10, 11)]; f.box(9, 4, 10, 10, 4, 10, 'chain[axis=x]'); f.p(9, 3, 10, 'cauldron'); f.box(8, 4, 10, 8, 7, 10, 'chain[axis=y]')
    for x, z in ((6, 5), (12, 5)): f.p(x, 1, z, 'anvil[facing=north]'); f.p(x, 1, z+1, F_('hammer_ground')) if x == 6 else None
    f.p(1, 1, 6, 'smithing_table'); f.p(1, 1, 7, F_('weapon_rack', 'east')); f.p(1, 1, 4, F_('crate_ore', 'east')); f.p(1, 1, 5, F_('crate_coal', 'east')); f.p(17, 1, 4, F_('weapon_rack', 'west')); f.p(17, 1, 5, F_('royal_armor', 'west')); f.p(17, 1, 6, F_('royal_armor', 'west')); f.p(8, 1, 13, F_('bellows', 'north')); f.p(11, 1, 13, F_('trough', 'north'))
    # sáu cánh cửa sắt đúc cho Giếng Sâu số 4, bốn cánh chưa từng được chở đi
    for i in range(4): f.box(17, 1, 8+i, 17, 4, 8+i, 'iron_block' if i % 2 else 'smooth_stone') if 0 else None
    for i, z in enumerate((8, 9)): f.box(1, 1, z, 1, 4, z, 'iron_bars' if 0 else 'iron_block')
    f.box(15, 1, 2, 17, 1, 2, V('desk', 'dark_oak', 'north')); f.p(16, 2, 2, F_('notes', 'north')); f.p(15, 2, 2, F_('candlestick')); f.p(16, 1, 1, V('chair', 'dark_oak', 'south')); f.p(17, 1, 1, V('bookcase', 'dark_oak', 'west'))
    [f.lamp(x, 7, z, 1) for x, z in ((4, 5), (14, 5), (9, 3))]; f.mark('lenh_72', 16, 1, 3, 180); f.mark('borin_xuong', 9, 1, 6, 180); f.mark('xuong_duc', 9, 0, -3, 180); f.mark('cua_sat', 2, 1, 8.5 if 0 else 8, 90); f.mark('tho_xuong', 6, 1, 4, 0); A.update(f.anchors); return A
# ------------------------------------------------------------------ Bến Liễu ngập nước, Đồng Vàng khô mạch
def ngap(w):
    """Nước dâng lên kè và chợ sông tới khi cửa đập giữa nhả ra."""
    A = {}
    if w.dry: return A
    seen = set(); Q = [(x, z) for x in range(893, 1000) for z in range(-14, 24) if RIVER[z+HALF, x+HALF] < 1 and w.ground(x, z) < 64]; free = lambda x, z: w.get(x, 66, z).split('[')[0] in ('air', 'grass', 'tall_grass', 'fern', 'dandelion', 'poppy') and w.ground(x, z) <= 65
    while Q:
        x, z = Q.pop()
        for a, b in VEC.values():
            c = (x+a, z+b)
            if c in seen or not (893 <= c[0] < 1000 and -15 <= c[1] < 16): continue
            if RIVER[c[1]+HALF, c[0]+HALF] < 1.2 and w.ground(*c) < 64 and w.get(c[0], 65, c[1]) == 'air': continue
            if free(*c): seen.add(c); Q.append(c)
    n = 0
    for x, z in seen:
        if z <= -14: w.sw('bao_cat', '!dap_xong', x, 66, z, 'air', F_('sandbags', 'north')); continue
        if w.get(x, 65, z) not in ('air', 'water'): w.sw('ngap', '!dap_xong', x, 66, z, None, NUOC); n += 1
    print('  ngập', n, 'ô'); f = Frame(w, 0, 0, 0)
    for x in range(899, 990, 3): z = next((q for q in range(-12, 12) if (x, q) in seen and (x, q+1) in seen), None); (w.sw('ngap', '!dap_xong', x, 66, z, 'air', 'spruce_slab[type=bottom]') if z is not None and h(x, 1, z) < .5 else None)
    A['bao_cat'] = [934.5, 66, -16.5, 0]; return A
def dongcan(w):
    A = {}; px, pz = 795, -283
    if w.dry: w.pad(px-4, pz-4, px+4, pz+4, w.natural(px-3, pz-3, px+3, pz+3), 5, True); return A
    for x0, z0, x1, z1 in ((752, -300, 782, -278), (806, -292, 838, -270), (720, -314, 746, -292)):        # nửa ruộng phía tây: bông trắng không hạt
        for x in range(x0, x1+1):
            for z in range(z0, z1+1):
                y = w.ground(x, z); s = w.b.get((x, y+1, z), '')
                if s.startswith(('wheat', 'carrots')) and h(x, 5, z) < .86: w.sw('lua_trang', 'seal_1', x, y+1, z, F_('pale_wheat', DIRS[int(h(x, 6, z)*4)]) if h(x, 8, z) < .8 else 'air', 'wheat[age=7]'); w.sw('lua_trang', 'seal_1', x, y, z, Patch(('coarse_dirt', 3), ('packed_mud', 2), ('light_gray_concrete_powder', 1), cell=3).at(x, y, z), 'farmland[moisture=7]')
    G = w.ground(px, pz); f = Frame(w, px, G+1, pz)
    for a, b in disk(4): f.p(a, -1, b, Patch(('coarse_dirt', 3), ('gravel', 2), ('light_gray_concrete_powder', 2), cell=2)); f.p(a, 0, b, 'dead_bush' if h(a, 3, b) < .1 else 'air')
    f.box(2, 0, -2, 3, 0, -1, 'chiseled_quartz_block'); f.box(2, 1, -2, 3, 6, -1, WMARB); f.box(2, 7, -2, 3, 7, -1, 'chiseled_quartz_block'); f.p(2, 8, -2, 'smooth_quartz_slab[type=bottom]'); f.p(3, 8, -1, 'smooth_quartz_slab[type=bottom]'); f.p(2, 3, 0, F_('wall_map', 'south')) if 0 else None
    for a, b in disk(2):
        e = (a, b) in set(rim(2)); f.box(a-2, -7, b+1, a-2, -1, b+1, MOSSY if e else 'air'); f.p(a-2, -7, b+1, 'mud'); f.p(a-2, 0, b+1, (MOSSY if a < 1 else 'quartz_bricks') if e else 'air')
    f.box(-3, -6, 1, -3, 0, 1, 'ladder[facing=east]') if 0 else [f.p(-2, y, 0, 'ladder[facing=south]') for y in range(-6, 1)]
    f.p(-1, 0, 1, 'quartz_bricks'); f.p(-1, 1, 1, 'quartz_brick_stairs[facing=west,half=bottom]') if 0 else None; f.p(1, 0, 3, 'quartz_bricks'); f.p(2, 0, 3, 'quartz_bricks'); f.p(1, 1, 3, 'smooth_quartz_slab[type=bottom]'); f.p(-4, 0, 0, F_('bucket')); f.p(0, 0, -3, F_('hammer_ground'))
    A['gieng_can'] = [px-.4, G+1, pz+1.5, 90]; A['cot_trang'] = [px+2.5, G+1, pz+.6, 180]; A['ruong_bac'] = pt(w, 778, -286, 90); A['enc_thoc'] = pt(w, 773, -352); A['kho_thoc'] = pt(w, 768, -350, 90)
    return A
# ------------------------------------------------------------------ Cổng Đèo Sương
GX, GZ = 842, -668
def deosuong(w):
    A = {}
    if w.dry: w.pad(GX-9, GZ-9, GX+12, GZ+9, 86, 8); w.pad(GX-19, GZ-6, GX-9, GZ+5, w.natural(GX-15, GZ-3, GX-12, GZ+3)+1, 6, True); return A
    path(w, [(876, -660), (862, -664), (850, -667), (834, -669), (822, -680)], 6, PATH)
    OLDB = BLK; NEWB = Patch(('stone_bricks', 5), ('polished_andesite', 2), ('mossy_stone_bricks', 1.6), ('cracked_stone_bricks', 1), cell=5); f = Frame(w, 0, 0, 0); TOP = 105
    z0 = next((z for z in range(GZ, GZ-180, -1) if min(w.ground(GX, z-k) for k in range(3)) >= TOP-1), GZ-70); z1 = next((z for z in range(GZ, GZ+180) if min(w.ground(GX, z+k) for k in range(3)) >= TOP-1), GZ+70)
    for z in range(z0-2, z1+3):
        for x in range(GX-2, GX+3):
            g = w.ground(x, z)
            for y in range(g-3, TOP+1): f.p(x, y, z, OLDB if y < 91+int(3*soft(z, y, 6, 3)) else NEWB)
        for x in (GX-3, GX+3): f.p(x, TOP, z, stairs('stone_brick', 'east' if x < GX else 'west', 'top')); f.p(x, TOP+1, z, NEWB); f.p(x, TOP+2, z, NEWB) if z % 3 else None
        f.p(GX, TOP+1, z, 'air')
    for z in range(z0+8, z1-6, 24):
        if abs(z-GZ) < 15: continue
        for x in range(GX-4, GX+5):
            for zz in range(z-3, z+4): e = x in (GX-4, GX+4) or zz in (z-3, z+3); [f.p(x, y, zz, (OLDB if y < 92 else NEWB) if e or y < TOP else 'air') for y in range(w.ground(x, zz)-2, TOP+6)]; f.p(x, TOP+6, zz, NEWB if e and (x+zz) % 2 else 'air')
        f.p(GX, TOP+1, z, 'campfire[lit=false,facing=north]') if 0 else None
    # tháp cổng: vòm lớn, hai cánh cửa đá khóa ấn, tượng đá hai bên
    for x in range(GX-5, GX+6):
        for z in range(GZ-12, GZ+13):
            for y in range(83, TOP+10):
                d = math.hypot(z-GZ, max(0, y-95)); inn = abs(z-GZ) <= 5 and y >= 87 and (y <= 95 or d <= 5.4); edge = abs(x-GX) == 5
                if inn: f.p(x, y, z, 'air')
                elif abs(z-GZ) <= 6 and y >= 87 and (y <= 95 or d <= 6.6) and abs(x-GX) >= 4: f.p(x, y, z, 'chiseled_polished_blackstone' if (y+z) % 4 == 0 else 'polished_blackstone')
                elif edge and (z-GZ) % 6 == 0 and y < TOP+8: f.p(x, y, z, 'polished_andesite')
                else: f.p(x, y, z, OLDB if y < 93+int(3*soft(z, x+y, 5, 3)) else NEWB)
            f.p(x, 86, z, 'polished_andesite' if abs(z-GZ) > 2 else PLAZA)
        [f.p(x, TOP+10, z, NEWB) for z in range(GZ-12, GZ+13) if (x in (GX-5, GX+5) or z in (GZ-12, GZ+12)) and (x+z) % 2 == 0]
    for z in range(GZ-5, GZ+6):
        for y in range(87, 101):
            if y > 95 and math.hypot(z-GZ, y-95) > 5.4: continue
            for x in (GX-1, GX): m = 'gold_block' if abs(z-GZ) == 0 and y in (90, 91, 92) and x == GX else 'waxed_oxidized_cut_copper' if y in (88, 94, 99) else 'polished_deepslate' if (z-GZ) % 3 else 'deepslate_tiles'; f.sw('cua_deo', 'deo_suong', x, y, z, m, 'air')
    for s_ in (-1, 1):       # hai cánh cửa ép vào thành khi đã mở
        for x in range(GX-7, GX-2):
            for y in range(87, 96): f.sw('canh_deo', 'deo_suong', x, y, GZ+5*s_, None, 'waxed_oxidized_cut_copper' if y in (88, 94) else 'polished_deepslate')
        f.box(GX+7, 87, GZ+8*s_, GX+8, 87, GZ+8*s_, 'polished_andesite'); f.p(GX+7, 88, GZ+8*s_, F_('knight_statue', 'east')); f.p(GX+9, 87, GZ+7*s_, 'polished_blackstone'); f.p(GX+9, 88, GZ+7*s_, 'soul_lantern[hanging=false]')
    f.p(GX+2, 87, GZ, 'chiseled_polished_blackstone'); f.p(GX+2, 88, GZ, 'polished_blackstone_slab[type=bottom]'); f.sw('o_khoa', 'deo_suong', GX+2, 88, GZ, 'polished_blackstone_slab[type=bottom]', F_('seal_core', 'east')); A['o_khoa'] = [GX+4.5, 87, GZ+.5, 90]; A['cong_deo'] = [GX+10.5, w.ground(GX+10, GZ)+1, GZ+.5, 90]; A['ben_kia'] = [GX-14.5, w.ground(GX-15, GZ)+1, GZ+.5, 90]; A['lyra_deo'] = [GX+6.5, 87, GZ+3.5, 60]
    # thoáng thấy Kazenori: cổng torii, đèn đá, luống trà đầu tiên
    for q, (x, z) in enumerate(((GX-22, GZ-10), (GX-34, GZ-18))):
        g = w.ground(x, z); r = Frame(w, x, g+1, z); 
        for a in (-3, 3): r.box(0, r.ground(0, a), a, 0, 7, a, 'red_concrete' if 0 else 'stripped_mangrove_log[axis=y]'); r.p(0, 0, a, 'polished_blackstone')
        r.box(0, 6, -4, 0, 6, 4, 'stripped_mangrove_log[axis=z]'); r.box(0, 8, -5, 0, 8, 5, 'dark_oak_planks'); r.p(0, 8, -6, 'dark_oak_stairs[facing=south,half=top]'); r.p(0, 8, 6, 'dark_oak_stairs[facing=north,half=top]'); r.box(0, 7, 0, 0, 7, 0, 'stripped_mangrove_log[axis=y]')
    for i in range(6):
        for k in range(-9, 10): x, z = GX-20-i*3, GZ+8+k; g = w.ground(x, z); (w.put(x, g+1, z, 'azalea_leaves[persistent=true]') if h(x, 2, z) < .9 and (x, g+1, z) not in w.b else None)
    return A
# ------------------------------------------------------------------ dấu vết tinh anh
def vetlon(w):
    A = {}; bx, bz = 868, -238
    if w.dry: w.pad(bx-9, bz-9, bx+9, bz+9, w.natural(bx-6, bz-6, bx+6, bz+6), 7, True); return A
    # Lợn Rừng Đá Cuội: luống lúa cày nát thành vệt thẳng, mảnh đá vôi rơi dọc đường, hang đá cuối vệt
    p0, p1 = (838, -274), (862, -244); n = 60
    for i in range(n+1):
        x, z = round(p0[0]+(p1[0]-p0[0])*i/n), round(p0[1]+(p1[1]-p0[1])*i/n)
        for a in (0, 1):
            for b in (0, 1):
                g = w.ground(x+a, z+b); w.put(x+a, g, z+b, 'coarse_dirt' if h(x+a, 0, z+b) < .7 else 'packed_mud'); w.put(x+a, g+1, z+b, F_('footprints', 'west') if (i % 14 == 6 and a == b == 0) else 'polished_diorite_slab[type=bottom]' if h(x+a, 1, z+b) < .05 else 'air')
    G = w.ground(bx, bz)
    for a, b in disk(9): w.put(bx+a, G, bz+b, Patch(('coarse_dirt', 4), ('gravel', 2), ('packed_mud', 2), ('stone', 1), cell=3)); [w.put(bx+a, G+q, bz+b, 'air') for q in range(1, 4)]
    for k in range(9):
        an = k*math.tau/9+.3
        if 2.2 < an < 3.6: continue
        a, b = round(math.cos(an)*9), round(math.sin(an)*9)
        for p, q in disk(1.6): [w.put(bx+a+p, G+y, bz+b+q, Patch(('calcite', 3), ('cobblestone', 3), ('mossy_cobblestone', 2), ('andesite', 2), cell=2)) for y in range(0, 1+int(3.4*h(a+p, 2, b+q)))]
    A['vet_lon_1'] = pt(w, 846, -264); A['vet_lon_2'] = pt(w, 857, -250); A['enc_lonchua'] = [bx+.5, G+1, bz+.5, 0]
    return A
def vetcoc(w):
    A = {}; tx, tz = 1084, 446
    if w.dry: w.pad(tx-10, tz-10, tx+10, tz+10, 64, 6, True); return A
    # Cóc Bùn: vũng nước cạn sủi bọt xám ngay cửa xả
    for a, b in disk(10):
        d = math.hypot(a, b)+1.5*soft(tx+a, tz+b, 4, 5); x, z = tx+a, tz+b
        if d < 10: w.put(x, 64, z, Patch(('mud', 5), ('clay', 1), ('packed_mud', 1), ('gravel', 1), cell=3)); w.put(x, 65, z, NUOC if d < 8.6 else 'air'); [w.put(x, y, z, 'air') for y in range(66, 70)]
        if 8.2 < d < 10 and h(x, 4, z) < .5: w.put(x, 65, z, F_('reed')); w.put(x, 66, z, F_('reed_top'))
    A['vet_coc_1'] = pt(w, 1098, 432); A['vet_coc_2'] = pt(w, 1088, 436); A['enc_coc'] = [tx+.5, 65, tz+.5, 0]
    return A
def vethuou(w):
    A = {}
    if w.dry: w.pad(991, 313, 1009, 331, 66, 7, True); return A
    # Hươu Gai: lá phong bị gai đóng thành hàng trên ba thân cây
    s = [1040, 236]
    for i, (x, z) in enumerate(((1010, 276), (990, 290), (1008, 303))):
        g = w.ground(x, z); [w.put(x+a, g+y, z+b, log('dark_oak_log')) for y in range(1, 9) for a in (0, 1) for b in (0, 1)]; [w.put(x+a, g+9+c, z+b, 'mangrove_leaves[persistent=true]' if 0 else 'vaeloria:white_maple_leaves[facing=north]' if 0 else 'acacia_leaves[persistent=true]') for a, b in disk(4.2) for c in range(0, 3) if math.hypot(a, b)+c*1.2 < 4.4+h(x+a, c, z+b)]
        for y in range(2, 6): w.put(x-1, g+y, z, 'redstone_wire' if 0 else 'mangrove_button[face=wall,facing=west]'); w.put(x-1, g+y, z+1, 'mangrove_button[face=wall,facing=west]')
        [w.put(x+a, g+1, z+b, 'red_carpet') for a, b in ((-1, 0), (-2, 1), (-1, 2), (0, -1), (2, 2)) if w.ground(x+a, z+b) == g]
        A[f'vet_huou_{i+1}'] = pt(w, x-1, z)
    hx, hz = 1000, 322; g = w.ground(hx, hz); A['enc_huouchua'] = [hx+.5, g+1, hz+.5, 0]
    for a, b in disk(9): w.put(hx+a, g, hz+b, Patch(('podzol', 4), ('coarse_dirt', 2), ('rooted_dirt', 1), cell=3)); w.put(hx+a, g+1, hz+b, 'red_carpet' if h(a, 1, b) < .16 else 'orange_carpet' if h(a, 1, b) < .24 else 'air'); [w.put(hx+a, g+q, hz+b, 'air') for q in (2, 3, 4)]
    for k in range(10):
        an = k*math.tau/10+.2
        if 4.2 < an < 5.2: continue
        a, b = round(math.cos(an)*9), round(math.sin(an)*9); [w.put(hx+a, g+q, hz+b, log('stripped_mangrove_log') if q < 3 else 'mangrove_roots') for q in range(1, 3+k % 3)]; w.put(hx+a+1, g+1, hz+b, 'mangrove_roots')
    return A
def vetung(w):
    A = {}
    if w.dry: return A
    # Ưng Cánh Sắt: lông rơi dưới chân tháp, ổ ở miệng mỏ sắt hoàng gia (diadanh.moda)
    A['vet_ung_2'] = pt(w, TOWER[0]+4, TOWER[1]+9); g = w.ground(TOWER[0]+4, TOWER[1]+9); w.put(TOWER[0]+4, g+1, TOWER[1]+9, 'light_gray_carpet'); return A
def dapdo(w):
    """Ba tay quay và ba bầu đo nước trong nhà máy trục; nắp hầm bật mở khi đủ ba chìa."""
    A = {}
    if w.dry: return A
    import diadanh as D
    lid = next(k for k, v in w.b.items() if v.startswith('iron_trapdoor[facing=west,half=bottom,open=false') and k[2] == -78); cx, y = lid[0]-2, lid[1]; f = Frame(w, cx, 0, 0)
    f.box(-2, y, -81, -2, y+3, -75, 'waxed_cut_copper')
    for i, z in enumerate((-77, -79, -81)):
        for n in range(4): f.sw(f'bau_{i}{n}', f'dap_{"abc"[i]}{n+1}' if i == 1 else f'!dap_on|dap_{"abc"[i]}{n+1}' if n < 3 else f'dap_{"abc"[i]}4', -1, y+n, z, F_('gauge_empty', 'east'), F_('gauge_full', 'east'))
    for i, z in enumerate((-78, -80, -76)): f.p(-1, y, z, 'polished_blackstone'); f.p(-1, y+1, z, F_('valve_wheel', 'east')); f.p(-1, y+2, z, 'air'); A[f'dap_{i+1}'] = [cx-.5, y, z+.5, 270]
    f.sw('nap_dap', 'hop_dap_mo', 2, y, -78, None, 'iron_trapdoor[facing=west,half=bottom,open=true]'); f.sw('nap_dap', 'hop_dap_mo', 2, y, -79, None, 'air'); f.sw('nap_dap', 'hop_dap_mo', 2, y, -77, None, 'air')
    return A
def vuonthuoc(w):
    """Vườn sau nhà Elara: nở hoa xanh sáng nhẹ sau khi có cuốn sổ của Elena."""
    A = {}
    if w.dry: return A
    n = 0
    for x in range(1006, 1017):
        for z in range(-508, -493):
            g = w.ground(x, z)
            if (x, g, z) in w.b or (x, g+1, z) in w.b and w.b[x, g+1, z].split('[')[0] not in ('grass', 'fern', 'air', 'dandelion', 'poppy'): continue
            k = h(x, 4, z)
            if (x+z*2) % 5 == 0 and k < .85: w.put(x, g, z, 'coarse_dirt'); w.sw('vuon_xanh', 'vuon_xanh', x, g+1, z, 'fern', 'blue_orchid' if k < .5 else 'cornflower'); w.sw('vuon_xanh', 'vuon_xanh', x, g+2, z, 'air', 'light[level=8]' if k < .3 else 'air'); n += 1
    print('  vườn', n); A['vuon_elara'] = pt(w, 1012, -500); return A

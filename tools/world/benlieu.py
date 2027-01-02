"""Thị trấn Bến Liễu mới: 3 tầng ven sông — nhà sàn trên nước, quán ven sông có vòm thuyền, kho hàng, xưởng nhuộm, chợ sông, nhà bến và 10 nhà phố."""
from matbang import *
from halls import *
import gian

THU_NUOC = dict(nha_san=2, quan_ben_song=4, xuong_nhuom=5)
DA_BL = Patch(('stone_bricks', 4), ('mossy_stone_bricks', 2), ('cobblestone', 2), ('andesite', 2), cell=3, fuzz=.35)

def _st(kieu_=0):
    return [
        OAKY(wall=PLASTER2, trim='spruce', roof='warped', roofblock='warped_planks', post='stripped_spruce_log', beam='spruce_log', plank='spruce', door='spruce'),
        OAKY(wall='spruce_planks', trim='dark_oak', post='stripped_dark_oak_log', beam='dark_oak_log', plank='spruce', door='dark_oak', **SLATE),
        OAKY(wall=PLASTER, trim='dark_oak', roof='mangrove', roofblock='mangrove_planks', post='stripped_oak_log', beam='oak_log', plank='oak', door='dark_oak'),
        OAKY(wall=OCHRE, trim='spruce', roof='dark_oak', roofblock='dark_oak_planks', post='stripped_spruce_log', beam='spruce_log', plank='spruce', door='spruce'),
    ][kieu_ % 4]

# ------------------------------------------------------------------ Nhà sàn ven sông (11x13)
def nha_san(f, nha_lyra=False, kieu_=0):
    """Nhà sàn gỗ 11x13 vươn ra mặt nước: cọc gỗ xuống đáy sông, sàn gỗ, hiên phơi lưới. Nhà cũ của Lyra không đặt mốc giường."""
    f.s = _st(kieu_)
    W, D = 11, 13
    if f.w.dry:
        f.y = 65; return
    f.y = 65
    # cọc gỗ cắm xuống đáy sông
    for x in (0, 5, W-1):
        for z in (0, 4, 8, D-1):
            g = min(56, f.ground(x, z))
            for y in range(g, 1): f.p(x, y, z, log('stripped_dark_oak_log'))
    f.box(0, 0, 0, W-1, 0, D-1, 'spruce_planks')
    f.box(0, 1, 0, W-1, 10, D-1, 'air')
    # thân nhà z=0..8, hiên nước z=9..12
    for y in range(1, 5):
        for x in range(W):
            for z in (0, 8): f.p(x, y, z, f.s.wall)
        for z in range(1, 8):
            for x in (0, W-1): f.p(x, y, z, f.s.wall)
    for x in (0, W-1):
        for z in (0, 8): f.box(x, 1, z, x, 4, z, log(f.s.post))
    f.gable(0, 0, W-1, 8, 5, ridge='x', over=1, mat=f.s.roof, block=f.s.roofblock, trim=f.s.trim, wall=f.s.wall)
    f.door(5, 1, 0, 'north'); f.door(5, 1, 8, 'south'); f.p(5, 3, -1, 'lantern[hanging=true]')
    for x in (2, 8): f.p(x, 2, 0, 'glass_pane'); f.p(x, 2, 8, 'glass_pane')
    # lan can hiên sau & cầu thang xuống thuyền
    for x in range(W):
        if x not in (4, 5): f.p(x, 1, D-1, 'spruce_fence')
    for z in range(9, D): f.p(0, 1, z, 'spruce_fence'); f.p(W-1, 1, z, 'spruce_fence')
    f.p(5, 2, 9, 'lantern[hanging=true]'); f.p(2, 1, 10, F_('crate_fish', 'north')); f.p(8, 1, 10, F_('fish_rack', 'north'))
    # nội thất
    f.p(2, 1, 4, F_('table_spruce', 'north')); f.p(3, 1, 4, F_('chair_spruce', 'west'))
    f.p(1, 1, 6, 'barrel[facing=up]'); f.p(5, 4, 4, 'lantern[hanging=true]')
    f.bed(8, 1, 5, 'south', 'cyan' if nha_lyra else ('blue', 'white', 'light_blue', 'brown')[kieu_ % 4])
    if nha_lyra:
        f.mark('nha_lyra_cu', 5, 1, 4, 0)
    else:
        f.mark('bed0', 8, 1, 4, 180)
    f.mark('door', 5, 1, -2, 180); f.mark('inside', 5, 1, 4, 0)

# ------------------------------------------------------------------ Quán ven sông (22x16)
def quan_ben_song(f):
    """Quán trọ Bến Liễu 22x16: tầng trệt có 2 vòm thuyền qua nước, tầng trên sảnh ăn + 4 giường khách."""
    f.s = _st(0)
    W, D = 22, 16
    if f.w.dry:
        f.y = 65; f.w.pad(*f.T(0, 0), *f.T(W-1, 6), 64, 5, True); return
    f.y = 65
    # trụ đá dưới nước (3 trụ tạo 2 vòm thuyền)
    for x0, x1 in ((0, 2), (9, 12), (19, 21)):
        for x in range(x0, x1+1):
            for z in range(0, D):
                g = min(56, f.ground(x, z))
                for y in range(g, 5): f.p(x, y, z, DA_BL)
    # sàn tầng trệt phía bờ (z=0..6) và sàn tầng 2 toàn bộ (y=5)
    f.box(0, 0, 0, W-1, 0, 6, 'spruce_planks')
    f.box(0, 1, 0, W-1, 12, D-1, 'air')
    # giữ 2 vòm thuyền thông nước (x=3..8 và x=13..18, z=7..15, y=0..4)
    for x in range(3, 9):
        f.p(x, 4, 7, 'stone_brick_slab[type=top]'); f.p(x, 4, D-1, 'stone_brick_slab[type=top]')
    for x in range(13, 19):
        f.p(x, 4, 7, 'stone_brick_slab[type=top]'); f.p(x, 4, D-1, 'stone_brick_slab[type=top]')
    f.box(0, 5, 0, W-1, 5, D-1, 'spruce_planks')
    # tường tầng 1 phía bờ (z=0..6, y=1..4) và tầng 2 toàn bộ (z=0..15, y=6..10)
    for y in range(1, 5):
        for x in range(W): f.p(x, y, 0, DA_BL if y == 1 else PLASTER2)
        for z in range(1, 7): f.p(0, y, z, DA_BL if y == 1 else PLASTER2); f.p(W-1, y, z, DA_BL if y == 1 else PLASTER2)
    for y in range(6, 11):
        for x in range(W):
            for z in (0, D-1): f.p(x, y, z, PLASTER2)
        for z in range(1, D-1):
            for x in (0, W-1): f.p(x, y, z, PLASTER2)
    for x in (0, 7, 14, W-1):
        for z in (0, D-1): f.box(x, 6, z, x, 10, z, log('stripped_spruce_log'))
    f.gable(0, 0, W-1, D-1, 11, ridge='x', over=1, mat='warped', block='warped_planks', trim='spruce', wall=PLASTER2)
    # cửa đôi tầng trệt & thang lên tầng 2
    f.double(10, 1, 0, 'north'); step(f, 9, 12, -1); f.p(11, 3, -1, 'lantern[hanging=true]')
    for x in (3, 4, 6, 15, 17, 18): f.p(x, 2, 0, 'glass_pane'); f.p(x, 7, 0, 'glass_pane'); f.p(x, 7, D-1, 'glass_pane')
    for i in range(5):
        f.box(2, 1+i, 1+i, 3, 1+i, 1+i, stairs('spruce', 'south'))
        f.box(2, 2+i, 1+i, 3, 4+i, 1+i, 'air')
    f.box(2, 5, 1, 3, 5, 5, 'air'); f.p(4, 6, 2, 'spruce_fence'); f.p(4, 6, 3, 'spruce_fence'); f.p(4, 6, 4, 'spruce_fence')
    # tầng trệt: quầy lễ tân + bếp
    for x in range(13, 19): f.p(x, 1, 4, F_('counter_spruce', 'north'))
    f.p(15, 1, 5, 'smoker[facing=north,lit=true]'); f.p(17, 1, 5, 'barrel[facing=up]')
    f.p(10, 4, 3, 'lantern[hanging=true]')
    # tầng 2: sảnh ăn phía trước + 4 giường phía sau
    for x in (6, 11, 16):
        f.p(x, 6, 4, F_('table_spruce', 'north')); f.p(x-1, 6, 4, F_('chair_spruce', 'east')); f.p(x+1, 6, 4, F_('chair_spruce', 'west'))
    for i, x in enumerate((3, 8, 13, 18)):
        f.bed(x, 6, 13, 'south', ('cyan', 'blue', 'white', 'light_blue')[i])
        f.p(x+1, 6, 14, F_('nightstand_spruce', 'north'))
        f.mark(f'bed{i}', x, 6, 12, 180)
    for x in (6, 15): f.p(x, 10, 7, 'lantern[hanging=true]')
    f.sign(8, 3, -1, 'north', ['Quán Trọ', 'Bến Liễu', '', ''], 'spruce', True)
    f.mark('innkeeper', 15, 1, 3, 180); f.mark('inn_guest', 11, 6, 3, 0); f.mark('inn_door', 10, 1, -2, 180); f.mark('inn_inside', 10, 1, 3, 0)

# ------------------------------------------------------------------ Kho hàng bến sông (17x19)
def kho_hang(f):
    """Kho hàng bến sông 17x19: tường đá-gỗ, cửa đôi rộng, gác chứa hàng."""
    f.s = _st(1)
    W, D = 17, 19
    f.foundation(0, 0, W-1, D-1, clear=16, floor='cobblestone')
    for y in range(1, 8):
        for x in range(W):
            for z in (0, D-1): f.p(x, y, z, DA_BL if y <= 2 else 'spruce_planks')
        for z in range(1, D-1):
            for x in (0, W-1): f.p(x, y, z, DA_BL if y <= 2 else 'spruce_planks')
    for x in (0, 8, W-1):
        for z in (0, D-1): f.box(x, 1, z, x, 7, z, log('stripped_dark_oak_log'))
    f.gable(0, 0, W-1, D-1, 8, ridge='z', over=1, mat=SLATE['roof'], block=SLATE['roofblock'], trim='dark_oak', wall='spruce_planks')
    f.double(7, 1, 0, 'north'); step(f, 6, 10, -1); f.p(8, 3, -1, 'lantern[hanging=true]')
    for x, z, k in ((2, 3, 'crate_fish'), (3, 3, 'sack_pile'), (14, 3, 'crate_cabbage'), (14, 4, 'sack_flour'), (2, 14, 'sack_pile'), (14, 15, 'crate_fish')):
        f.p(x, 1, z, F_(k, 'north'))
    for x, z in ((2, 15), (3, 15), (13, 15)): f.p(x, 1, z, 'barrel[facing=up]')
    for x, z in ((5, 6), (11, 6), (5, 13), (11, 13)): f.p(x, 7, z, 'lantern[hanging=true]')
    f.mark('door', 8, 1, -2, 180); f.mark('inside', 8, 1, 6, 0); f.mark('warehouse', 8, 1, 6, 0)

# ------------------------------------------------------------------ Xưởng nhuộm (14x11)
def xuong_nhuom(f):
    """Xưởng nhuộm vải 14x11 ven sông: bể nhuộm nước màu, giá phơi vải, 2 giường."""
    f.s = _st(3)
    W, D = 14, 11
    f.foundation(0, 0, W-1, D-1, clear=13, floor='cobblestone')
    for y in range(1, 5):
        for x in range(W):
            for z in (0, D-1): f.p(x, y, z, DA_BL if y == 1 else OCHRE)
        for z in range(1, D-1):
            for x in (0, W-1): f.p(x, y, z, DA_BL if y == 1 else OCHRE)
    f.gable(0, 0, W-1, D-1, 5, ridge='x', over=1, mat='dark_oak', block='dark_oak_planks', trim='spruce', wall=OCHRE)
    f.door(6, 1, 0, 'north'); step(f, 5, 7, -1); f.p(6, 3, -1, 'lantern[hanging=true]')
    for x in (2, 3, 10, 11): f.p(x, 2, 0, 'glass_pane')
    for i, x in enumerate((2, 4, 6)): f.p(x, 1, 8, 'water_cauldron[level=3]')
    f.p(9, 1, 8, F_('cloth_bolts', 'north')); f.p(11, 1, 8, F_('basket_wool', 'north'))
    f.bed(10, 1, 3, 'south', 'blue'); f.mark('bed0', 10, 1, 2, 180)
    f.bed(12, 1, 3, 'south', 'purple'); f.mark('bed1', 12, 1, 2, 180)
    f.p(6, 4, 5, 'lantern[hanging=true]')
    f.mark('door', 6, 1, -2, 180); f.mark('inside', 6, 1, 5, 0)

# ------------------------------------------------------------------ Chợ sông (19x11)
def cho_song(f):
    """Chợ cá & hàng ven sông 19x11, 5 sạp hàng có mái che."""
    f.s = _st(0)
    W, D = 19, 11
    f.foundation(0, 0, W-1, D-1, clear=12, floor='cobblestone')
    for x in (0, 6, 12, W-1):
        for z in (0, D-1): f.box(x, 1, z, x, 4, z, log('stripped_spruce_log'))
    f.gable(0, 0, W-1, D-1, 5, ridge='x', over=1, mat='warped', block='warped_planks', trim='spruce', wall='spruce_planks')
    goods = ('crate_fish', 'fish_rack', 'crate_fish', 'basket_bread', 'crate_cabbage')
    for i, x in enumerate((2, 5, 9, 13, 16)):
        f.box(x-1, 1, 6, x+1, 1, 7, F_('counter_spruce', 'north'))
        f.p(x, 2, 6, F_(goods[i], 'north'))
    for x in (3, 9, 15): f.p(x, 4, 5, 'lantern[hanging=true]')
    f.mark('stall', 9, 1, 4, 0); f.mark('market', 9, 1, 3, 0)

# ------------------------------------------------------------------ Nhà Bến (14x11)
def nha_ben(f):
    """Nhà Bến 14x11: bàn ghi sổ thuyền tầng trệt, 2 giường tầng trên."""
    f.s = _st(1)
    W, D = 14, 11
    f.foundation(0, 0, W-1, D-1, clear=15, floor='spruce_planks')
    for y in range(1, 9):
        for x in range(W):
            for z in (0, D-1): f.p(x, y, z, DA_BL if y == 1 else 'spruce_planks')
        for z in range(1, D-1):
            for x in (0, W-1): f.p(x, y, z, DA_BL if y == 1 else 'spruce_planks')
    f.box(1, 5, 1, W-2, 5, D-2, 'spruce_planks')
    f.gable(0, 0, W-1, D-1, 9, ridge='x', over=1, mat=SLATE['roof'], block=SLATE['roofblock'], trim='dark_oak', wall='spruce_planks')
    f.door(6, 1, 0, 'north'); step(f, 5, 7, -1); f.p(6, 3, -1, 'lantern[hanging=true]')
    for x in (2, 3, 10, 11): f.p(x, 2, 0, 'glass_pane'); f.p(x, 7, 0, 'glass_pane')
    for i in range(5):
        f.p(11, 1+i, 4+i, stairs('spruce', 'south')); f.box(11, 2+i, 4+i, 11, 4+i, 4+i, 'air')
    f.box(11, 5, 4, 11, 5, 8, 'air'); f.p(10, 6, 5, 'dark_oak_fence'); f.p(10, 6, 6, 'dark_oak_fence')
    f.p(3, 1, 7, F_('desk_dark_oak', 'north')); f.p(3, 2, 7, F_('writing_set', 'north')); f.p(3, 1, 8, F_('chair_dark_oak', 'north'))
    f.p(1, 1, 8, 'bookshelf'); f.p(6, 4, 5, 'lantern[hanging=true]')
    f.bed(2, 6, 8, 'south', 'blue'); f.mark('bed0', 2, 6, 7, 180)
    f.bed(6, 6, 8, 'south', 'white'); f.mark('bed1', 6, 6, 7, 180)
    f.p(6, 8, 5, 'lantern[hanging=true]')
    f.sign(5, 3, -1, 'north', ['Nhà Bến', 'ghi thuyền', '', ''], 'dark_oak', True)
    f.mark('door', 6, 1, -2, 180); f.mark('inside', 6, 1, 5, 0)

# ------------------------------------------------------------------ Nhà phố Bến Liễu (11x9)
def nha_pho(f, kieu_=0):
    """Nhà phố Bến Liễu 11x9, 1 tầng gọn, 2 giường."""
    f.s = _st(kieu_)
    W, D = 11, 9
    f.foundation(0, 0, W-1, D-1, clear=12, floor='spruce_planks')
    for y in range(1, 5):
        for x in range(W):
            for z in (0, D-1): f.p(x, y, z, DA_BL if y == 1 else f.s.wall)
        for z in range(1, D-1):
            for x in (0, W-1): f.p(x, y, z, DA_BL if y == 1 else f.s.wall)
    f.gable(0, 0, W-1, D-1, 5, ridge='x', over=1, mat=f.s.roof, block=f.s.roofblock, trim=f.s.trim, wall=f.s.wall)
    f.door(5, 1, 0, 'north'); step(f, 4, 6, -1); f.p(5, 3, -1, 'lantern[hanging=true]')
    for x in (2, 8): f.p(x, 2, 0, 'glass_pane'); f.p(x, 2, D-1, 'glass_pane')
    f.p(2, 1, 5, F_('table_spruce', 'north')); f.p(3, 1, 5, F_('chair_spruce', 'west'))
    f.p(1, 1, 7, 'barrel[facing=up]'); f.p(5, 4, 4, 'lantern[hanging=true]')
    f.bed(7, 1, 6, 'south', ('cyan', 'blue', 'white', 'brown')[kieu_ % 4]); f.mark('bed0', 7, 1, 5, 180)
    f.bed(9, 1, 6, 'south', ('white', 'cyan', 'brown', 'blue')[kieu_ % 4]); f.mark('bed1', 9, 1, 5, 180)
    f.mark('door', 5, 1, -2, 180); f.mark('inside', 5, 1, 4, 0)

# ------------------------------------------------------------------ Bố cục Thị trấn Bến Liễu
def layout(w):
    """Thị trấn Bến Liễu mới: kè đá, cầu tàu, 6 nhà sàn, quán ven sông, kho hàng, xưởng nhuộm, chợ sông, nhà bến, 10 nhà phố."""
    from aurelia import Town, plaza, quay, shrine_at, lamps, green, pt
    t = Town(w, 'benlieu')
    plaza(w, 934, -40, 12)
    quay(w, 870, 1005)
    t.put('quantro', quan_ben_song, 955, -7, 'north', 22)
    t.put('khohang', kho_hang, 977, -13, 'south', 17)
    t.put('chocan', cho_song, 921, -10, 'south', 19)
    t.put('thue', nha_ben, 899, -14, 'south', 14)
    t.put('nhuom', xuong_nhuom, 876, -12, 'north', 14)
    for i, (nm, x, z, d) in enumerate((
        ('banh', 936, -58, 'south'), ('thuoc', 950, -64, 'south'), ('ro', 954, -48, 'west'),
        ('bl_t1', 915, -56, 'south'), ('bl_t2', 901, -57, 'south'), ('bl_t3', 887, -59, 'south'),
        ('bl_t4', 895, -43, 'north'), ('bl_d1', 980, -44, 'south'), ('bl_d2', 995, -42, 'south'), ('bl_b1', 912, -76, 'west')
    )):
        t.put(nm, nha_pho, x, z, d, 11, kieu_=i)
    for i, x in enumerate((856, 891, 908, 925, 994, 1010)):
        t.put(f'san{i+1}', nha_san, x, 4, 'north', 11, nha_lyra=(x == 891), kieu_=i)
    shrine_at(w, t, 966, -66)
    for p, wd in (([(922, -45), (928, -43)], 5), ([(934, -28), (934, -16), (936, -4), (936, 1)], 5), ([(872, 0), (905, 0), (936, 1), (968, 0), (1000, -4)], 4), ([(958, -40), (964, -50), (966, -58)], 3), ([(921, -46), (902, -50), (884, -52)], 4), ([(944, -34), (968, -36), (994, -36)], 4)):
        path(w, p, wd)
    for x, n in ((937, 16), (977, 18)):
        z0 = next((z for z in range(-10, 30) if RIVER[z+HALF, x+HALF] < 1), 2)
        pier(w, x, z0-2, z0+n-4)
    boat(w, 915, 16, 'x', 9, 'white', cargo=('barrel[facing=up]', F_('crate_fish')))
    boat(w, 946, 18, 'x', 11, 'light_blue', cargo=(F_('crate_cabbage'), 'barrel[facing=up]'))
    boat(w, 969, 15, 'x', 7, cargo=(F_('bucket'),))
    if not w.dry:
        crane(Frame(w, 983, w.ground(983, -3), -3, 2))
        fountain(w, 934, -40, 4)
        for fr, c, gd in ((Frame(w, 924, 0, -44, 1), 'red', ('melon', 'pumpkin')), (Frame(w, 940, 0, -50, 2), 'cyan', (F_('basket_bread'), F_('basket_apples')))):
            sb.stall(fr, c, gd)
    lamps(w, ((922, -38), (946, -44), (930, -26), (938, -14), (908, -4), (950, -4), (966, -4), (988, -8), (896, -47), (878, -51), (956, -31), (972, -34)), 'dark_oak')
    green(w, t, 934, -40, 84, 51, ((922, -26, 'oak', 8), (946, -28, 'birch', 8), (890, -34, 'oak', 9), (984, -56, 'oak', 9), (918, -78, 'birch', 8), (944, -78, 'oak', 9), (1000, -28, 'oak', 9)), .16)
    retain(w, 850, -120, 1015, -4)
    t.A['bl_plaza'] = pt(w, 929, -36, 40); t.A['bl_quay'] = pt(w, 938, -2, 0); t.A['bl_crane'] = pt(w, 980, -4, 320); t.A['bl_kids'] = pt(w, 939, -33, 120); t.A['bl_boat'] = pt(w, 912, 0, 0)
    return t.A

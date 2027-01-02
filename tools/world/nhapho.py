"""Nhà phố Bạch Thành (mức A/B/S/V có dấu hiệu người ở) và Khách Điếm 24x18."""
from matbang import *
from halls import *

DA_BT = Patch(('stone_bricks', 4), ('calcite', 2), ('polished_diorite', 2), ('andesite', 1), cell=3, fuzz=.3)
TUONG_BT = Patch(('white_concrete', 3), ('calcite', 3), ('smooth_quartz', 2), ('diorite', 1), cell=3, fuzz=.3)

def _style_bt(seed=0):
    return [
        OAKY(wall=PLASTER2, base=DA_BT, trim='birch', post='stripped_birch_log', beam='birch_log', plank='birch', door='birch', **SHINGLE),
        OAKY(wall=PLASTER, base=DA_BT, trim='dark_oak', post='stripped_dark_oak_log', beam='dark_oak_log', plank='oak', door='dark_oak', **SLATE),
        OAKY(wall=TUONG_BT, base=DA_BT, trim='spruce', post='stripped_spruce_log', beam='spruce_log', plank='spruce', door='spruce', **SHINGLE),
        OAKY(wall=OCHRE, base=DA_BT, trim='dark_oak', post='stripped_dark_oak_log', beam='dark_oak_log', plank='oak', door='dark_oak', **TILE),
    ][seed % 4]

def dau_hieu(f, W, seed=0):
    """Đặt ít nhất 3 dấu hiệu người ở trước mặt tiền (z=-1) và ban công tầng 2 (y=6) để phố không bao giờ trông như nhà hoang."""
    c = ('blue', 'light_blue', 'white', 'cyan', 'purple')[seed % 5]
    # 1. Đèn treo trước cửa hoặc góc nhà
    f.p(W//2, 3, -1, 'lantern[hanging=true]')
    # 2. Chậu hoa oải hương/allium ở bậu cửa sổ tầng 2
    for x in (2, W-3):
        f.p(x, 6, -1, f'{f.s.trim}_trapdoor[facing=north,half=top,open=false]')
        f.p(x, 7, -1, 'potted_allium' if (seed+x) % 2 == 0 else 'potted_azure_bluet')
    # 3. Mái hiên vải hoặc đồ bày trước cửa (ghế băng, thùng, bao tải)
    if seed % 2 == 0:
        for x in range(1, W-1):
            f.p(x, 4, -1, f'{c}_wool' if x % 2 == 0 else 'white_wool')
    else:
        f.p(1, 1, -1, F_('bench_birch' if seed % 4 == 1 else 'crate_cabbage', 'north'))
        f.p(W-2, 1, -1, 'barrel[facing=up]' if seed % 3 else F_('sack_pile', 'north'))
    # 4. Cửa sổ tầng 2/3 đổi ánh sáng theo giờ (ban đêm sáng)
    for x in (2, W-3):
        f.sw('bt_den', 'dem', x, 7, 1, 'air', 'ochre_froglight')

def nha_pho(f, W=11, muc='V', seed=0, y_san=None):
    """Nhà phố Bạch Thành sâu 12, rộng W (9/11/13). Mức: A (đủ 3 tầng + giường), B (mở trệt), S (sân chung), V (vỏ có dấu hiệu sống)."""
    f.s = _style_bt(seed)
    D = 12
    if f.w.dry:
        if y_san is not None: f.y = y_san
        return
    if y_san is not None: f.y = y_san
    elif f.y is None: f.y = f.ground(W//2, D//2)+1

    # Mức S: sân chung sau cổng vòm
    if muc == 'S':
        f.box(0, 0, 0, W-1, 0, D-1, PAVE)
        f.box(0, 1, 0, W-1, 8, D-1, 'air')
        # tường mặt tiền + cổng vòm rộng 3
        for y in range(1, 6):
            for x in range(W):
                if not (W//2-1 <= x <= W//2+1 and y <= 4):
                    f.p(x, y, 0, DA_BT if y <= 2 else f.s.wall)
        f.p(W//2-1, 4, 0, 'stone_brick_stairs[facing=east,half=top]')
        f.p(W//2+1, 4, 0, 'stone_brick_stairs[facing=west,half=top]')
        f.p(W//2, 4, -1, 'lantern[hanging=true]')
        # tường bao quanh sân
        for y in range(1, 4):
            for x in range(W): f.p(x, y, D-1, DA_BT)
            for z in range(1, D): f.p(0, y, z, DA_BT); f.p(W-1, y, z, DA_BT)
        # giếng nhỏ / cây / ghế đá trong sân
        f.box(W//2-1, 1, 5, W//2+1, 1, 7, 'stone_bricks'); f.p(W//2, 1, 6, 'water')
        f.p(2, 1, 3, F_('bench_birch', 'east')); f.p(W-3, 1, 3, F_('bench_birch', 'west'))
        f.p(2, 1, 9, 'potted_allium'); f.p(W-3, 1, 9, 'potted_azure_bluet')
        f.p(W//2, 3, 6, 'lantern[hanging=false]')
        f.mark('san', W//2, 1, 3, 0)
        return

    # Nền & thân 3 tầng (y=1..12)
    f.box(0, 0, 0, W-1, 0, D-1, f.s.plank+'_planks')
    f.box(0, 1, 0, W-1, 16, D-1, 'air')
    for y in range(1, 13):
        mat = DA_BT if y <= 4 else f.s.wall
        for x in range(W):
            f.p(x, y, 0, mat); f.p(x, y, D-1, mat)
        for z in range(1, D-1):
            f.p(0, y, z, mat); f.p(W-1, y, z, mat)
    # cột góc & xà ngang
    for x in (0, W-1):
        for z in (0, D-1): f.box(x, 1, z, x, 12, z, log(f.s.post))
    for y in (4, 8, 12):
        f.box(0, y, 0, W-1, y, 0, log(f.s.beam, 'x')); f.box(0, y, D-1, W-1, y, D-1, log(f.s.beam, 'x'))
    # mái dốc chữ A
    f.gable(0, 0, W-1, D-1, 13, ridge='x', over=1, mat=f.s.roof, block=f.s.roofblock, trim=f.s.trim, wall=f.s.wall)
    # cửa sổ mặt tiền 3 tầng
    for x in (2, W-3):
        f.p(x, 2, 0, 'glass_pane'); f.p(x, 6, 0, 'glass_pane'); f.p(x, 10, 0, 'glass_pane')
    dau_hieu(f, W, seed)

    if muc == 'V':
        # cửa đóng (trang trí) + vỏ gọn nhẹ
        f.door(W//2, 1, 0, 'north')
        return

    # Mức B và A: mở tầng trệt
    f.door(W//2, 1, 0, 'north')
    f.box(1, 4, 1, W-2, 4, D-2, f.s.plank+'_planks')
    f.p(2, 1, 5, F_('table_'+f.s.plank, 'north')); f.p(3, 1, 5, F_('chair_'+f.s.plank, 'west'))
    f.p(2, 1, 9, F_('counter_'+f.s.plank, 'north')); f.p(3, 1, 9, F_('counter_'+f.s.plank, 'north'))
    f.p(W//2, 3, 5, 'lantern[hanging=true]')
    f.mark('door', W//2, 1, -2, 180); f.mark('inside', W//2, 1, 4, 0)

    if muc == 'A':
        # sàn tầng 3 & thang lên tầng 2 và tầng 3
        f.box(1, 8, 1, W-2, 8, D-2, f.s.plank+'_planks')
        for i in range(4):
            f.p(W-2, 1+i, 4+i, stairs(f.s.plank, 'south')); f.box(W-2, 2+i, 4+i, W-2, 4+i, 4+i, 'air')
        f.box(W-2, 4, 4, W-2, 4, 7, 'air')
        for i in range(4):
            f.p(1, 5+i, 4+i, stairs(f.s.plank, 'south')); f.box(1, 6+i, 4+i, 1, 8+i, 4+i, 'air')
        f.box(1, 8, 4, 1, 8, 7, 'air')
        # giường tầng 2 (2 giường) và tầng 3 (1 giường)
        f.bed(3, 5, 9, 'south', 'blue'); f.mark('bed0', 3, 5, 8, 180)
        f.bed(W-4, 5, 9, 'south', 'white'); f.mark('bed1', W-4, 5, 8, 180)
        f.bed(W//2, 9, 9, 'south', 'light_blue'); f.mark('bed2', W//2, 9, 8, 180)
        f.p(W//2, 7, 6, 'lantern[hanging=true]'); f.p(W//2, 11, 6, 'lantern[hanging=true]')

# ------------------------------------------------------------------ Khách Điếm Bạch Thành (24x18)
def khach_diem(f):
    """Khách Điếm Bạch Thành 24x18, 3 tầng: sảnh ăn lớn tầng trệt, 6 phòng ngủ tầng 2 và 3."""
    f.s = _style_bt(0)
    W, D = 24, 18
    f.foundation(0, 0, W-1, D-1, clear=22, floor='birch_planks')
    for y in range(1, 13):
        mat = DA_BT if y <= 4 else PLASTER2
        for x in range(W): f.p(x, y, 0, mat); f.p(x, y, D-1, mat)
        for z in range(1, D-1): f.p(0, y, z, mat); f.p(W-1, y, z, mat)
    for x in (0, 8, 15, W-1):
        for z in (0, D-1): f.box(x, 1, z, x, 12, z, 'quartz_pillar[axis=y]')
    f.box(1, 4, 1, W-2, 4, D-2, 'birch_planks'); f.box(1, 8, 1, W-2, 8, D-2, 'birch_planks')
    f.gable(0, 0, W-1, D-1, 13, ridge='x', over=1, mat=SHINGLE['roof'], block=SHINGLE['roofblock'], trim='birch', wall=PLASTER2)
    f.double(11, 1, 0, 'north'); step(f, 10, 13, -1); f.p(12, 3, -1, 'lantern[hanging=true]')
    for x in (3, 4, 6, 17, 19, 20):
        for y in (2, 6, 10): f.p(x, y, 0, 'glass_pane'); f.p(x, y, D-1, 'glass_pane')
    # thang lên tầng 2 và tầng 3
    for i in range(4):
        f.box(21, 1+i, 4+i, 22, 1+i, 4+i, stairs('birch', 'south')); f.box(21, 2+i, 4+i, 22, 4+i, 4+i, 'air')
    f.box(21, 4, 4, 22, 4, 7, 'air')
    for i in range(4):
        f.box(1, 5+i, 4+i, 2, 5+i, 4+i, stairs('birch', 'south')); f.box(1, 6+i, 4+i, 2, 8+i, 4+i, 'air')
    f.box(1, 8, 4, 2, 8, 7, 'air')
    # tầng trệt: quầy lễ tân + bàn ăn
    for x in range(8, 16): f.p(x, 1, 13, F_('counter_birch', 'north'))
    for x in (5, 11, 17):
        f.p(x, 1, 6, F_('table_birch', 'north')); f.p(x-1, 1, 6, F_('chair_birch', 'east')); f.p(x+1, 1, 6, F_('chair_birch', 'west'))
    f.p(11, 3, 7, 'lantern[hanging=true]'); f.p(11, 3, 12, 'lantern[hanging=true]')
    # tầng 2: 3 giường; tầng 3: 3 giường
    for i, x in enumerate((4, 11, 18)):
        f.bed(x, 5, 14, 'south', ('blue', 'white', 'cyan')[i]); f.mark(f'bed{i}', x, 5, 13, 180)
        f.bed(x, 9, 14, 'south', ('light_blue', 'blue', 'white')[i]); f.mark(f'bed{i+3}', x, 9, 13, 180)
    f.p(11, 7, 9, 'lantern[hanging=true]'); f.p(11, 11, 9, 'lantern[hanging=true]')
    f.sign(9, 3, -1, 'north', ['Khách Điếm', 'Bạch Thành', '', ''], 'birch', True)
    f.mark('innkeeper', 11, 1, 12, 180); f.mark('inn_guest', 5, 1, 5, 0); f.mark('inn_door', 11, 1, -2, 180); f.mark('inn_inside', 11, 1, 6, 0)

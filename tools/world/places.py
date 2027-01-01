"""Địa danh Hồi 1 quanh Solbrook: Đỉnh Hương Ấn, Giếng Cổ, Đồi Bia Rêu và Hầm Mộ Giếng Sâu ba tầng. Tọa độ khung gốc."""
from halls import *
DARK = Patch(('polished_blackstone_bricks', 5), ('blackstone', 2), ('deepslate_tiles', 3), ('cracked_polished_blackstone_bricks', 1), ('cracked_deepslate_tiles', 1), cell=4); DARKF = Patch(('deepslate_tiles', 5), ('polished_deepslate', 3), ('cracked_deepslate_tiles', 1.4), cell=3)
BRICK = Patch(('stone_bricks', 6), ('cracked_stone_bricks', 1.4), ('mossy_stone_bricks', 1.6), ('andesite', 1), cell=4); BRICKF = Patch(('polished_andesite', 4), ('stone_bricks', 3), ('gravel', .5), ('mossy_stone_bricks', 1), cell=3)
CU = Patch(('waxed_weathered_copper', 4), ('waxed_exposed_copper', 2), ('waxed_oxidized_copper', 3), cell=4); VERD = 'waxed_oxidized_cut_copper'
MIST = 'mist !w1'; PEAK = (1176, -548); WELL = (1112, -566); STELES = (1094, -596)
def steps(w, pts, width=3, mat='stone_brick', M=None):
    """Đường bậc đá leo sườn: mặt đường theo dốc, chỗ lên một khối thì đặt bậc."""
    M = M or Patch(('stone_bricks', 4), ('cobblestone', 2), ('mossy_stone_bricks', 2), ('cracked_stone_bricks', 1), cell=3); path(w, pts, width, M)
    if w.dry: return
    P = [];
    for a, b in zip(pts, pts[1:]): n = int(math.dist(a, b)*2); P += [(a[0]+(b[0]-a[0])*i/n, a[1]+(b[1]-a[1])*i/n, b[0]-a[0], b[1]-a[1]) for i in range(n)]
    seen = set()
    for x, z, dx, dz in P:
        for a in range(-width, width+1):
            for b in range(-width, width+1):
                c = (round(x)+a, round(z)+b)
                if a*a+b*b > (width/2)**2+.3 or c in seen: continue
                seen.add(c); g = w.ground(*c); best = max(DIRS, key=lambda d: (w.ground(c[0]+VEC[d][0], c[1]+VEC[d][1]) == g+1)*(1+(VEC[d][0]*dx+VEC[d][1]*dz)/99))
                if w.ground(c[0]+VEC[best][0], c[1]+VEC[best][1]) == g+1: w.put(c[0], g+1, c[1], stairs(mat, best))
def huong(w):
    """Đỉnh Hương Ấn: vòng cột hắc diện, quả chuông đồng lớn không ai gióng, lư hương và ống đồng chạy xuống Giếng Cổ."""
    A = {}; cx, cz = PEAK; w.bump(cx, cz, 40, 15, 6)
    if w.dry: w.sites['huong'] = y = w.natural(cx-6, cz-6, cx+6, cz+6)+1; w.pad(cx-13, cz-13, cx+13, cz+13, y, 9, True)
    steps(w, [(1134, -502), (1144, -505), (1156, -511), (1164, -521), (1160, -531), (1166, -540), (1171, -544)], 3)
    if w.dry: return A
    G = w.ground(cx, cz); f = Frame(w, cx, G+1, cz)
    for a, b in disk(12.4):
        d = math.hypot(a, b); w.put(cx+a, G, cz+b, DARKF if int(d) in (4, 9) else Patch(('deepslate_tiles', 2), ('stone_bricks', 2), ('grass_block', 2), ('gravel', 2), ('coarse_dirt', 1), cell=3) if d > 5 else DARK)
        for y in range(1, 14): w.put(cx+a, G+y, cz+b, 'air')
    for k, hh in enumerate((9, 6, 11, 4, 8, 10, 5, 7)):    # vòng cột gãy cao thấp
        an = k*math.tau/8+.39; a, b = round(math.cos(an)*10), round(math.sin(an)*10)
        for i in (0, 1):
            for j in (0, 1): f.box(a+i, -2, b+j, a+i, hh-1-(i+j if hh < 8 else 0), b+j, DARK)
        f.box(a, 2, b, a+1, 2, b+1, VERD); f.p(a, hh, b, 'polished_blackstone_brick_wall') if hh > 7 else None
        if hh < 7: f.p(a+(2 if a < 0 else -1), 0, b, 'blackstone_slab[type=bottom]'); f.p(a, 0, b+(2 if b < 0 else -1), 'cracked_polished_blackstone_bricks')
    # khung chuông
    for s_ in (-4, 4): f.box(s_, 0, -1, s_, 9, 1, DARK); f.box(s_, 0, -2, s_, 1, 2, DARK); f.p(s_, 0, -3, stairs('polished_blackstone_brick', 'south')); f.p(s_, 0, 3, stairs('polished_blackstone_brick', 'north'))
    f.box(-6, 10, -1, 6, 10, 1, DARK); f.box(-5, 11, 0, 5, 11, 0, DARK)
    for s_, d in ((-7, 'east'), (7, 'west')): f.box(s_, 10, -1, s_, 10, 1, stairs('polished_blackstone_brick', d))
    f.box(0, 8, 0, 0, 9, 0, 'chain[axis=y]'); B = lambda y, r, m: [f.p(a, y, b, m) for a, b in disk(r)]; ring = lambda y, r, m: [f.p(a, y, b, m) for a, b in rim(r)]
    B(7, 1, 'waxed_exposed_cut_copper'); ring(6, 1.4, CU); ring(5, 1.4, CU); ring(4, 2, CU); ring(3, 2, 'waxed_weathered_cut_copper'); [f.p(a, 3, b, 'waxed_weathered_cut_copper') for a, b in ((2, 1), (1, 2), (-2, 1), (-1, 2), (2, -1), (1, -2), (-2, -1), (-1, -2))]
    # bàn hương và lư hương, khói bốc cao khi Hội Tịch Mạch đang dùng
    f.box(-1, 0, 5, 1, 0, 6, DARK); [f.p(x, 1, 5, F_('incense_burner')) for x in (-1, 1)]; f.p(0, 1, 5, F_('altar_candles')); f.p(0, 1, 6, F_('notes'))
    for a, b in ((-7, 0), (7, 0), (0, -8)):
        f.p(a, 0, b, 'polished_blackstone'); f.p(a, 1, b, 'cauldron'); f.box(a, 0, b, a, 0, b, 'polished_blackstone_bricks'); f.sw('huong_khoi', MIST, a, 1, b, 'campfire[lit=false,facing=north]', 'campfire[lit=true,facing=north,signal_fire=true]')
    # máy bơm sương: ống đồng từ chân chuông đổ xuống giếng
    f.box(-3, 0, 8, -1, 1, 9, CU); f.p(-2, 2, 8, 'waxed_cut_copper'); f.p(-2, 2, 9, 'lightning_rod[facing=up]'); f.p(-3, 1, 7, F_('valve_wheel', 'north')); f.p(3, 0, 8, F_('blankets')); f.p(4, 0, 8, F_('blankets', 'east')); f.p(4, 0, 9, 'barrel[facing=up]'); f.p(5, 0, 8, F_('sack_pile')); f.p(3, 0, 9, F_('silent_bell'))
    n = 60
    for i in range(n+1):
        t = i/n; x, z = round(cx-3+(WELL[0]+6-cx+3)*t), round(cz+8+(WELL[1]-cz-8)*t+7*math.sin(t*math.pi)); g = w.ground(x, z)+1; w.put(x, g, z, CU)
        if i:
            for q in range(min(g, pg)+1, max(g, pg)+1): w.put(*((px, q, pz) if pg < g else (x, q, z)), CU)
            if x != px and z != pz: w.put(px, max(g, pg), z, CU)
        if i % 8 == 4: w.put(x, g+1, z, VERD.replace('cut_copper', 'cut_copper_slab')+'[type=bottom]')
        px, pg, pz = x, g, z
    for i, (a, b) in enumerate(((-11, 6), (9, 9), (12, -4), (-9, -10), (2, 12))): bush(w, cx+a, cz+b, 'azalea_leaves', 90+i)
    A['dinh_huong'] = pt(w, cx, cz+9, 0); A['huong_ban'] = [cx+.5, G+1, cz+7.5, 180]; A['fx_bell'] = [cx+.5, G+5, cz+.5, 0]; A['enc_huong'] = pt(w, cx+4, cz-4); A['loc_huong'] = pt(w, cx, cz); return A
def pt(w, x, z, yaw=0): return [x+.5, w.ground(x, z)+1, z+.5, yaw]
def gieng(w):
    """Giếng Cổ: miệng giếng rộng chín thước, nắp đá đã bị kéo lệch, đất quanh giếng bạc màu."""
    A = {}; cx, cz = WELL
    if w.dry: w.sites['gieng'] = y = w.natural(cx-6, cz-6, cx+6, cz+6); w.pad(cx-9, cz-9, cx+9, cz+9, y, 8, True)
    path(w, [(1132, -520), (1112, -524) if 0 else (1110, -522), (1104, -540), (1108, -556)], 2)
    if w.dry: return A
    G = w.ground(cx, cz); f = Frame(w, cx, G+1, cz)
    for a, b in disk(13):
        d = math.hypot(a, b)*(1-.18*h(cx+a, 0, cz+b))
        if d > 6:
            g = w.ground(cx+a, cz+b); w.put(cx+a, g, cz+b, Patch(('coarse_dirt', 4), ('light_gray_concrete_powder', 3), ('gravel', 2), ('packed_mud', 1), cell=3) if d < 11 else 'coarse_dirt' if h(a, 1, b) < .5 else None)
            if h(cx+a, 4, cz+b) < (.34 if d < 10 else .16) and d > 7.4: w.put(cx+a, g+1, cz+b, F_('pale_wheat', DIRS[int(h(a, 5, b)*4)]) if h(a, 6, b) < .8 else 'dead_bush')
    for a, b in disk(6.2):
        d = math.hypot(a, b)
        if d > 4.7: f.box(a, -3, b, a, -1, b, DARK); f.p(a, 0, b, DARK if d > 5.3 else 'polished_blackstone_brick_slab[type=bottom]'); f.p(a, 1, b, 'polished_blackstone_brick_slab[type=bottom]') if d > 5.6 and h(a, 2, b) < .7 else None
        else: f.box(a, -2, b, a, 6, b, 'air')
    for a, b in disk(4.6): f.p(a, -3, b, 'iron_bars' if (a % 2 == 0 or b % 2 == 0) else 'air')     # lưới sắt chặn người rơi xuống
    LID = Patch(('smooth_stone', 4), ('andesite', 2), ('stone', 2), cell=3)
    for a, b in disk(5.6):     # nắp đá nặng bị kéo lệch về một bên
        if a+7 > 4: continue
        X_ = a+7+1; f.p(X_-14 if 0 else -a+3, 2, b, LID) if -a+3 > 1 else None
    f.p(6, 2, -1, 'chain[axis=x]'); f.p(7, 2, -1, 'chain[axis=x]')
    for x, z in ((-6, -5), (-6, 5)): f.box(x, 0, z, x, 5, z, log('stripped_dark_oak_log'))
    f.box(-6, 6, -6, -6, 6, 6, log('dark_oak_log', 'z')); f.box(-6, 4, 0, -6, 5, 0, 'chain[axis=y]'); f.p(-6, 3, 0, 'grindstone[face=ceiling,facing=north]')
    f.p(5, 0, 7, 'dark_oak_fence'); f.sign(5, 1, 7, 'south', ['Giếng Cổ', 'Cấm mở nắp', 'Lệnh Bạch Thành', ''], 'dark_oak') if 0 else None
    f.p(6, 0, 7, 'dark_oak_planks'); f.p(6, 1, 7, 'dark_oak_planks'); f.sign(6, 1, 8, 'south', ['Giếng Cổ', 'Cấm mở nắp', 'Lệnh Bạch Thành', ''], 'dark_oak'); f.p(7, 0, 5, F_('footprints')); f.p(8, 0, 3, F_('footprints', 'west'))
    f.box(4, -2, 0, 4, 0, 0, 'ladder[facing=west]'); f.box(5, -2, 0, 5, 0, 0, DARK)      # lỡ rơi xuống lưới sắt thì trèo lên được
    A['mieng_gieng'] = [cx+4.0, G+1.9, cz+5.4, 0]; A['gieng_co'] = pt(w, cx+6, cz+9, 180); A['fx_well'] = [cx+.5, G+1, cz+.5, 0]; A['loc_gieng'] = pt(w, cx, cz); return A
def biareu(w):
    """Đồi Bia Rêu: chín tấm bia cổ đứng nghiêng quanh một bia gãy, rêu phủ kín chữ."""
    A = {}; cx, cz = STELES; w.bump(cx, cz, 26, 6, 5)
    if w.dry: w.pad(cx-9, cz-9, cx+9, cz+9, w.natural(cx-6, cz-6, cx+6, cz+6)+2, 9, True)
    path(w, [(1104, -540), (1098, -556), (1090, -572), (1092, -586)], 2)
    if w.dry: return A
    G = w.ground(cx, cz); f = Frame(w, cx, G+1, cz); M = Patch(('mossy_cobblestone', 4), ('mossy_stone_bricks', 3), ('andesite', 2), cell=2)
    for a, b in disk(9): f.p(a, -1, b, Patch(('moss_block', 5), ('grass_block', 4), ('mossy_cobblestone', 1), ('podzol', 1), cell=3)); (f.p(a, 0, b, ['moss_carpet', 'fern', 'grass', 'azalea', 'blue_orchid'][int(h(a, 1, b)*5)]) if h(a, 0, b, 3) < .3 else None)
    for k, hh in enumerate((3, 2, 4, 2, 3, 5, 2, 3, 4)):
        an = k*math.tau/9; a, b = round(math.cos(an)*7), round(math.sin(an)*7); fc = out(-a, -b)
        f.p(a, -1, b, M); [f.p(a, y, b, F_('stele', fc)) for y in range(hh-1)]; f.p(a, hh-1, b, F_('stele_top', fc)); dx, dz = VEC[cw(fc)]
        f.p(a+dx, 0, b+dz, 'mossy_cobblestone_slab[type=bottom]'); f.p(a-dx, 0, b-dz, 'moss_carpet')
    f.box(-1, -1, -1, 1, -1, 1, M); f.box(0, 0, 0, 0, 6, 0, M); f.box(-1, 0, 0, -1, 4, 0, M); f.box(1, 0, 0, 1, 2, 0, M); f.p(1, 3, 0, stairs('mossy_stone_brick', 'west')); f.p(-1, 5, 0, stairs('mossy_stone_brick', 'east')); f.p(3, 0, 2, 'mossy_stone_bricks'); f.p(4, 0, 2, stairs('mossy_stone_brick', 'west')); f.p(0, 0, -1, 'glow_lichen[south=true]'); f.p(-1, 2, -1, 'glow_lichen[south=true]')
    f.p(1, 0, -2, F_('altar_candles')); f.p(-2, 0, -2, F_('flowers_vase'))
    for i, b in enumerate((9, 11, 13)): f.p(4+i % 2, f.ground(4+i % 2, b)+1, b, F_('footprints', 'west'))
    f.p(3, 0, 5, F_('silent_bell')); tree(w, cx-8, cz+6, 'oak', 8, 4, 901); tree(w, cx+9, cz-7, 'birch', 8, 2, 902)
    A['doi_bia_reu'] = pt(w, cx+2, cz+4, 180); A['chuong_cam'] = [cx+3.5, G+1, cz+5.5, 0]; A['bia_reu_1'] = [cx+.5, G+1, cz-1.5, 0]; A['loc_biareu'] = pt(w, cx, cz); return A
# ------------------------------------------------------------------ Hầm Mộ Giếng Sâu
def shell(f, x0, y0, z0, x1, y1, z1, wall, floor, ceil=None):
    """Phòng rỗng: các số là lòng phòng, vỏ dày một khối nằm bên ngoài."""
    f.box(x0-1, y0-1, z0-1, x1+1, y1+1, z1+1, wall); f.box(x0-1, y0-1, z0-1, x1+1, y0-1, z1+1, floor); f.box(x0, y0, z0, x1, y1, z1, 'air')
    if ceil: f.box(x0, y1+1, z0, x1, y1+1, z1, ceil)
def flight(f, x, y, z, d, n, wide=1, wall=BRICK, m='stone_brick', high=4):
    """Cầu thang hầm đi xuống theo hướng d, rộng 2*wide+1."""
    dx, dz = VEC[d]; ax, az = VEC[cw(d)]
    for i in range(n):
        for k in range(-wide-1, wide+2):
            a, b = x+dx*i+ax*k, z+dz*i+az*k; edge = abs(k) > wide
            for q in range(-2, high+2): f.p(a, y-i+q, b, wall if edge or q in (-2, high+1) else 'air')
            if not edge: f.p(a, y-i-1, b, wall); f.p(a, y-i, b, stairs(m, opp(d))) if i < n-1 or 1 else None
def coffin(f, x, y, z, d, open_=False, n=2):
    dx, dz = VEC[d]
    for i in range(n): f.p(x+dx*i, y, z+dz*i, F_('sarcophagus_open' if open_ else 'sarcophagus', cw(d)))
def soul(f, x, y, z, hang=True): f.p(x, y, z, f'soul_lantern[hanging={"true" if hang else "false"}]')
def chest(f, x, y, z, face, *items): f.p(x, y, z, f'chest[facing={face}]'); f.nbt(x, y, z, '{Items:[%s]}' % ','.join('{Slot:%db,id:"vaeloria:%s",Count:%db}' % (10+i*2, a, n) for i, (a, n) in enumerate(items)))
def pipe(f, pts, r=0):
    for a, b in zip(pts, pts[1:]): f.box(*[min(p, q) for p, q in zip(a, b)], *[max(p, q) for p, q in zip(a, b)], CU)
def ham(w):
    A = {}
    if w.dry: return A
    f = Frame(w, 0, 0, 0); S = w.sites['crypt']; mk = lambda n, x, y, z, yaw=0: A.__setitem__(n, [x+.5, y, z+.5, yaw])
    Y1 = S-14; Y2 = Y1-18; Y3 = Y2-22
    # ---- tầng 1: mộ giả của Aurelia
    shell(f, 1130, Y1, -508, 1142, Y1+5, -496, BRICK, BRICKF); flight(f, 1136, S-1, -523, 'south', 15)
    for z in (-505, -499):
        for x in (1132, 1140): f.box(x, Y1, z, x, Y1+5, z, 'polished_andesite'); f.p(x, Y1, z, 'chiseled_stone_bricks'); f.p(x, Y1+5, z, 'chiseled_stone_bricks')
    for x in (1133, 1139): coffin(f, x, Y1, -503, 'south', x == 1139); f.p(x, Y1+1, -503, 'white_candle[candles=2,lit=false]') if x == 1133 else None
    f.p(1138, Y1, -501, 'smooth_stone_slab[type=bottom]'); f.p(1138, Y1, -502, 'smooth_stone_slab[type=bottom]')
    for x, z, d in ((1131, -496, 'north'), (1134, -496, 'north'), (1138, -496, 'north'), (1141, -496, 'north'), (1142, -506, 'west'), (1142, -498, 'west')): f.p(x, Y1+3, z, f'white_wall_banner[facing={d}]'); w.data[f.pos(x, Y1+3, z)] = '{Patterns:[{Pattern:"ts",Color:4},{Pattern:"mr",Color:4},{Pattern:"%s",Color:7}]}' % ('cre' if x % 2 else 'gru')
    f.box(1135, Y1, -496, 1137, Y1+1, -496, 'chiseled_stone_bricks'); f.p(1136, Y1+2, -496, F_('altar_candles')); soul(f, 1136, Y1+5, -502); f.p(1130, Y1, -496, 'cobweb'); f.p(1142, Y1+5, -508, 'cobweb'); f.p(1141, Y1, -507, 'gravel')
    shell(f, 1117, Y1, -503, 1128, Y1+3, -501, BRICK, BRICKF); f.box(1129, Y1, -503, 1129, Y1+3, -501, 'air'); f.p(1129, Y1+3, -503, stairs('stone_brick', 'north', 'top')); f.p(1129, Y1+3, -501, stairs('stone_brick', 'south', 'top'))
    for i, x in enumerate((1119, 1123, 1127)):      # hốc mộ hai bên hành lang
        for z, d in ((-504, -1), (-500, 1)):
            f.box(x-1, Y1, z, x+1, Y1+2, z, 'air'); f.box(x-2, Y1-1, z+d, x+2, Y1+3, z+d, BRICK); f.box(x-2, Y1-1, z, x+2, Y1-1, z, BRICKF); f.box(x-2, Y1, z, x-2, Y1+3, z, BRICK); f.box(x+2, Y1, z, x+2, Y1+3, z, BRICK); f.box(x-1, Y1+3, z, x+1, Y1+3, z, BRICK)
            for a in (-1, 0): f.p(x+a, Y1, z, F_('sarcophagus_open' if (i+d) % 2 else 'sarcophagus', 'north'))
            f.p(x+1, Y1, z, 'decorated_pot[facing=north]' if i else 'cobweb')
    f.p(1121, Y1+3, -502, 'soul_lantern[hanging=true]'); f.p(1126, Y1, -501, F_('footprints', 'east')); f.p(1121, Y1, -502, F_('footprints', 'east'))
    shell(f, 1098, Y1, -511, 1115, Y1+7, -493, BRICK, BRICKF); f.box(1116, Y1, -503, 1116, Y1+3, -501, 'air')
    for z in (-507, -502, -497):
        for x in (1102, 1111): f.box(x, Y1, z, x, Y1+7, z, 'polished_andesite'); f.p(x, Y1, z, 'chiseled_stone_bricks'); [f.p(x+a, Y1+7, z+b, stairs('stone_brick', d, 'top')) for a, b, d in ((1, 0, 'west'), (-1, 0, 'east'), (0, 1, 'north'), (0, -1, 'south'))]
    for z in (-509, -504, -499): coffin(f, 1099, Y1, z, 'south', z != -504); f.p(1101, Y1, z, 'smooth_stone_slab[type=bottom]') if z != -504 else None
    for z in (-509, -496): coffin(f, 1114, Y1, z, 'south', z == -496)
    # tượng kỵ sĩ quay mặt vào tường
    f.box(1106, Y1, -494, 1108, Y1, -493, 'chiseled_stone_bricks'); f.entity(1107, Y1+1, -494, 'armor_stand', 'south', 'ShowArms:1b,NoBasePlate:1b,DisabledSlots:4144959,Pose:{RightArm:[-90f,0f,0f],LeftArm:[-90f,0f,0f]},ArmorItems:[{id:"minecraft:iron_boots",Count:1b},{id:"minecraft:iron_leggings",Count:1b},{id:"minecraft:iron_chestplate",Count:1b},{id:"minecraft:iron_helmet",Count:1b}],HandItems:[{id:"minecraft:iron_sword",Count:1b},{}]')
    # bàn theo dõi thân nhiệt của Hội Tịch Mạch
    f.table(1105, -500, 1107, -500, Y1, 'spruce'); f.p(1105, Y1+1, -500, F_('writing_set', 'south')); f.p(1106, Y1+1, -500, F_('notes', 'south')); f.p(1107, Y1+1, -500, F_('candlestick')); f.chair(1106, Y1, -499, 'north'); f.p(1109, Y1, -500, F_('blankets')); f.p(1109, Y1, -499, F_('blankets', 'east')); f.p(1109, Y1+1, -500, F_('blankets', 'south')) if 0 else None; f.p(1104, Y1, -499, F_('crate_cabbage')); f.p(1108, Y1, -510, F_('note_wall', 'south')) if 0 else None
    f.p(1103, Y1+1, -511, F_('note_wall', 'south')); f.p(1110, Y1+1, -511, F_('note_wall', 'south')); f.p(1112, Y1, -510, 'campfire[lit=true,facing=north]'); f.p(1113, Y1, -511, F_('firewood', 'south')); f.p(1110, Y1, -509, F_('stool_spruce')) if 0 else None
    for x, z in ((1106, -504), (1106, -496)): f.box(x, Y1+6, z, x, Y1+7, z, 'chain[axis=y]'); soul(f, x, Y1+5, z)
    chest(f, 1115, Y1, -493, 'west', ('tilda_bread', 2), ('solbrook_iron', 3), ('willow_tonic', 1)); mk('doc_nhietdo', 1106, Y1, -500, 180); mk('ghi_tuong', 1103, Y1, -511); mk('ham1', 1106, Y1, -503); mk('enc_ham1a', 1122, Y1, -502); mk('enc_ham1b', 1106, Y1, -506); mk('enc_ham1c', 1136, Y1, -500)
    # ---- xuống tầng 2
    shell(f, 1106, Y1, -516, 1108, Y1+3, -512, BRICK, BRICKF); f.box(1106, Y1, -511, 1108, Y1+3, -511, 'air'); f.p(1106, Y1+3, -511, stairs('stone_brick', 'west', 'top')); f.p(1108, Y1+3, -511, stairs('stone_brick', 'east', 'top')); flight(f, 1107, Y1-1, -517, 'north', 18)
    for i in (4, 12): f.p(1106, Y1-1-i+3, -517-i, F_('wall_candle', 'east')) if 0 else soul(f, 1107, Y1-1-i+4, -517-i)
    shell(f, 1098, Y2, -551, 1116, Y2+7, -536, DARK, DARKF); f.box(1106, Y2, -535, 1108, Y2+3, -535, 'air')
    # nửa phòng phía nam còn vỏ gạch Aurelia, bị đập vỡ một mảng lớn
    for x in range(1098, 1117):
        for y in range(Y2, Y2+8):
            d = math.hypot((x-1107)/5.4, (y-Y2-1.5)/4.6)+.35*(h(x, y, 1)-.5); f.p(x, y, -542, BRICK if d > 1 else 'air')
            if .8 < d < 1.25 and y == Y2: f.p(x, y, -543+int(h(x, 2, 2)*3), 'cracked_stone_bricks' if h(x, 3, 1) < .4 else 'stone_brick_slab[type=bottom]')
    for z in range(-541, -535):
        for x in (1097, 1117): f.box(x, Y2, z, x, Y2+7, z, BRICK)
        f.box(1098, Y2-1, z, 1116, Y2-1, z, BRICKF)
    f.box(1098, Y2, -535, 1105, Y2+7, -535, BRICK); f.box(1109, Y2, -535, 1116, Y2+7, -535, BRICK)
    for x, z, k in ((1100, -540, 'hammer_ground'), (1103, -540, 'sack_pile'), (1112, -538, 'crate_ore' if 0 else 'firewood')): f.p(x, Y2, z, F_(k))
    f.p(1114, Y2, -539, 'iron_block' if 0 else 'smithing_table'); f.p(1115, Y2, -537, F_('blankets')); coffin(f, 1100, Y2, -538, 'east'); soul(f, 1102, Y2+7, -538); soul(f, 1112, Y2+7, -538); f.p(1101, Y2, -536, 'soul_lantern[hanging=false]'); f.p(1113, Y2, -549, 'soul_lantern[hanging=false]'); f.p(1101, Y2, -549, 'soul_lantern[hanging=false]')
    for x in (1099, 1115): f.box(x, Y2, -550, x, Y2+7, -550, 'polished_blackstone'); f.p(x, Y2+3, -550, 'soul_lantern[hanging=false]') if 0 else None
    f.p(1102, Y2, -550, F_('engineer_bones', 'south')); f.p(1111, Y2, -551, F_('engineer_bones', 'south')); f.box(1104, Y2+4, -551, 1110, Y2+7, -551, CU); f.box(1106, Y2+2, -551, 1108, Y2+3, -550, CU); f.box(1107, Y2+7, -549, 1107, Y2+7, -543, 'chain[axis=z]')
    soul(f, 1107, Y2+7, -547) if 0 else [f.p(1107, Y2+6, -546, 'soul_lantern[hanging=true]')]
    f.box(1117, Y2, -547, 1117, Y2+3, -545, 'air'); chest(f, 1098, Y2, -551, 'south', ('willow_tonic', 2), ('maple_resin', 3)); mk('enc_ham2a', 1107, Y2, -546)
    # hành lang van
    shell(f, 1118, Y2, -550, 1143, Y2+7, -541, DARK, DARKF); f.box(1117, Y2, -547, 1117, Y2+3, -545, 'air')
    f.box(1118, Y2-1, -546, 1143, Y2-1, -545, 'waxed_oxidized_cut_copper')
    for z in (-550, -541): f.box(1118, Y2+5, z, 1143, Y2+6, z, CU); [f.box(x, Y2, z, x, Y2+7, z, 'polished_blackstone') for x in (1119, 1127, 1135, 1143)]
    for x in (1123, 1131, 1139): f.box(x, Y2+7, -550, x, Y2+7, -541, 'polished_deepslate'); f.p(x, Y2+6, -546, 'soul_lantern[hanging=true]')
    V = ((1123, -550, 'north', 2), (1131, -541, 'south', 1), (1139, -550, 'north', 3))       # van, thứ tự dòng chảy
    for x, z, d, order in V:
        dz = VEC[d][1]; z1, z2 = sorted((z+dz, z+dz*3)); shell(f, x-2, Y2, z1, x+2, Y2+3, z2, DARK, DARKF); f.box(x-2, Y2, z, x+2, Y2+3, z, 'air'); zz = z+dz*3
        f.p(x, Y2+1, zz, F_('valve_wheel', opp(d))); f.box(x, Y2+2, zz, x, Y2+3, zz, CU); f.p(x, Y2, zz, 'waxed_cut_copper'); f.p(x-2, Y2, zz, F_('engineer_bones', opp(d))); f.p(x+2, Y2, zz, F_('altar_candles')) if order == 1 else None
        for i in range(order): f.p(x-1+i, Y2+4, z+dz, 'waxed_copper_block'); f.p(x-1+i, Y2+3, z+dz, 'waxed_copper_block')      # số khoanh đồng cho biết thứ tự
        mk(f'van_{order}', x, Y2, zz-dz, 0 if d == 'south' else 180)
        f.sw(f'van_{order}', f'van_{order}', x+1, Y2+1, zz, 'redstone_lamp[lit=false]', 'sea_lantern')
    mk('enc_ham2b', 1131, Y2, -546); mk('ham2', 1121, Y2, -546)
    for x in (1120, 1127, 1135, 1142): f.p(x, Y2+5, -546, 'soul_lantern[hanging=true]'); f.box(x, Y2+6, -546, x, Y2+7, -546, 'chain')
    for x in range(1120, 1143, 4): f.p(x, Y2-1, -545, 'sea_lantern')
    # buồng xả ngập nước đen
    f.box(1144, Y2, -547, 1144, Y2+3, -545, 'air'); shell(f, 1145, Y2, -571, 1155, Y2+8, -541, DARK, DARKF); f.box(1144, Y2, -547, 1144, Y2+3, -545, 'air')
    for z in (-545, -553, -561): f.box(1155, Y2, z, 1155, Y2+8, z, 'polished_blackstone'); f.box(1145, Y2, z-2 if z == -545 else z, 1145, Y2+8, z-2 if z == -545 else z, 'polished_blackstone'); f.box(1146, Y2+8, z, 1154, Y2+8, z, CU); f.p(1150, Y2+7, z, 'soul_lantern[hanging=true]'); f.p(1150, Y2+3, z, 'soul_lantern[hanging=true]'); f.box(1150, Y2+4, z, 1150, Y2+7, z, 'chain'); f.p(1147, Y2, z, 'soul_lantern[hanging=false]') if z != -545 else None
    f.box(1153, Y2, -558, 1155, Y2+3, -549, CU); f.box(1154, Y2+4, -556, 1155, Y2+7, -555, CU); f.p(1152, Y2+1, -553, F_('valve_wheel', 'west')); f.p(1152, Y2, -550, F_('engineer_bones', 'west')); f.p(1147, Y2, -543, F_('crate_cabbage')); chest(f, 1155, Y2, -571, 'west', ('hunter_stew', 1), ('solbrook_iron', 4), ('willow_tonic', 1)); f.p(1150, Y2, -558, F_('notes'))
    flight(f, 1145, Y2-1, -566, 'west', 22, 1, DARK, 'polished_blackstone_brick', 5); f.box(1145, Y2, -567, 1145, Y2+4, -565, 'air')
    for z in (-568, -564): f.box(1145, Y2, z, 1146, Y2+4, z, 'polished_blackstone'); f.p(1146, Y2+5, z, 'polished_blackstone')
    for i in range(22):
        for z in (-567, -566, -565):
            for y in range(Y2-1-i+1, Y2-1):
                if y <= Y2-1-i+5: f.sw('nuoc_den', 'van_xong', 1145-i, y, z, 'water[level=0]', 'air')
            if i > 1: f.sw('nuoc_den', 'van_xong', 1145-i, Y2-1-i, z, 'polished_blackstone_brick_stairs[facing=east,half=bottom,waterlogged=true]', 'polished_blackstone_brick_stairs[facing=east,half=bottom,waterlogged=false]')
    for i in (6, 13, 19): f.p(1145-i, Y2-1-i+5, -566, 'sea_lantern' if 0 else 'soul_lantern[hanging=true,waterlogged=false]') if Y2-1-i+5 >= Y2-1 else None
    mk('enc_ham2c', 1150, Y2, -555); mk('buong_xa', 1149, Y2, -564, 90)
    # ---- tầng 3: đáy giếng
    cx, cz = WELL; R3 = 13
    for a, b in disk(R3+1.4):
        d = math.hypot(a, b); top = Y3+9+int(8*max(0, 1-(d/(R3+1.5))**2)**.5)
        f.box(cx+a, Y3-2, cz+b, cx+a, top+1, cz+b, DARK if d > R3+.1 else 'air'); f.p(cx+a, Y3-2, cz+b, DARK); f.p(cx+a, top+1, cz+b, DARK); f.p(cx+a, top+2, cz+b, DARK)
        f.p(cx+a, Y3-1, cz+b, 'waxed_oxidized_cut_copper' if int(d) in (5, 11) else 'sea_lantern' if int(d) == 8 and (a == 0 or b == 0 or abs(a) == abs(b)) else 'prismarine_bricks' if int(d) == 8 and h(a, 0, b) < .3 else DARKF)
    SH = w.ground(cx, cz)
    for a, b in disk(6.2):
        d = math.hypot(a, b)
        for y in range(Y3+15, SH-2):
            if d > 4.7: f.p(cx+a, y, cz+b, DARK if y % 9 else 'waxed_weathered_cut_copper')
            else: f.p(cx+a, y, cz+b, 'air')
    for a, b in rim(4.6): (f.p(cx+a, Y3+20+int(h(a, 0, b)*18), cz+b, 'cave_vines_plant[berries=true]' if 0 else 'glow_lichen[%s=true]' % out(a, b))) if h(a, 9, b) < .6 else None
    for k in range(8):
        an = k*math.tau/8+.39; a, b = round(cx+math.cos(an)*10.5), round(cz+math.sin(an)*10.5); f.box(a, Y3, b, a, Y3+9, b, 'polished_blackstone'); f.p(a, Y3, b, 'chiseled_polished_blackstone'); f.p(a, Y3+4, b, VERD)
        f.p(a+(1 if a < cx else -1), Y3+4, b, 'chain[axis=x]') if 0 else None; q = (round(cx+math.cos(an)*9.4), round(cz+math.sin(an)*9.4)); f.p(a, Y3+7, b, 'sea_lantern'); f.p(q[0], Y3, q[1], 'soul_lantern[hanging=false]') if k % 2 == 0 else f.p(q[0], Y3, q[1], F_('altar_candles'))
    f.box(1125, Y3, -567, 1126, Y3+3, -565, 'air'); f.box(1124, Y3-1, -567, 1126, Y3-1, -565, DARKF)
    [f.sw('cua_ham', 'vaelen_fight !vaelen_down', 1125, y, z, 'air', 'iron_bars') for y in range(Y3, Y3+4) for z in (-567, -566, -565)]
    # hốc Vân Mạch và van xả đáy giếng
    shell(f, cx-19, Y3, cz-2, cx-13, Y3+7, cz+2, DARK, DARKF); f.box(cx-14, Y3, cz-1, cx-12, Y3+4, cz+1, 'air'); [f.p(cx-18, y, cz, F_('vein_thread')) for y in range(Y3, Y3+8)]; f.p(cx-18, Y3-1, cz, 'sea_lantern'); f.box(cx-19, Y3, cz-2, cx-19, Y3+7, cz-2, CU); f.box(cx-19, Y3, cz+2, cx-19, Y3+7, cz+2, CU)
    f.p(cx-16, Y3+1, cz+2, F_('valve_wheel', 'north')); f.p(cx-16, Y3+1, cz-2, F_('engineer_bones', 'south')) if 0 else None; f.p(cx-15, Y3, cz-2, F_('engineer_bones', 'south')); f.p(cx-17, Y3+7, cz, 'soul_lantern[hanging=true]')
    mk('day_gieng', cx+8, Y3, cz, 90); mk('vaelen', cx-3, Y3, cz, 270); mk('enc_vaelen', cx-3, Y3, cz, 270); mk('van_xa', cx-16, Y3, cz+1, 0); mk('fx_vein', cx-18, Y3, cz); mk('fx_shaft', cx, Y3, cz); mk('ham3', cx, Y3, cz)
    return A
def layout(w):
    A = {}
    for fn in (huong, gieng, biareu, ham): A.update(fn(w))
    return A

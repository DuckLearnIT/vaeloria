"""Công trình lớn dùng chung cho Aurelia: tháp, tường thành, cổng, sảnh, cối xay gió, kho, bến, nhà thờ, thư viện, cung điện."""
import math
from house import *
import solbrook as sb
from solbrook import OAKY
SHINGLE = dict(roof='dark_prismarine', roofblock='dark_prismarine'); SLATE = dict(roof='deepslate_tile', roofblock='deepslate_tiles'); THATCH = dict(roof='bamboo_mosaic', roofblock='bamboo_mosaic'); TILE = dict(roof='brick', roofblock='bricks')
ASHLAR = Mix(('stone_bricks', 7), ('polished_andesite', 1.4), ('cracked_stone_bricks', .7), ('andesite', .8)); MARBLE = Patch(('calcite', 4), ('smooth_quartz', 6), ('quartz_bricks', 1.2), ('polished_diorite', .4), cell=9, fuzz=.1); PAVE = Patch(('andesite', 1.5), ('polished_andesite', 4), ('stone_bricks', 3), ('smooth_stone', 2.5), cell=6, fuzz=.3)
WALLW = Patch(('calcite', 7), ('polished_diorite', 2.4), ('smooth_quartz', 2), ('diorite', 1), cell=5)      # tường thành Bạch Thành: đá vôi trắng
F_ = lambda k, d='north': f'vaeloria:{k}[facing={d}]'
def disk(r): k = math.ceil(r); return [(a, b) for a in range(-k, k+1) for b in range(-k, k+1) if a*a+b*b <= r*r+.6]
def rim(r): s = set(disk(r)); return [(a, b) for a, b in s if any((a+c, b+d) not in s for c, d in VEC.values())]
def out(a, b): return ('west' if a < 0 else 'east') if abs(a) >= abs(b) else ('north' if b < 0 else 'south')
def cone(f, x, z, r, y, h, m='dark_prismarine', bl=None):
    """Mái chóp nhọn."""
    bl = bl or f.s.roofblock
    for i in range(h):
        rr = (r+1.2)*(1-i/h)**.9
        for a, b in rim(max(.4, rr)): f.p(x+a, y+i, z+b, stairs(m, opp(out(a, b))) if i == 0 or rr-int(rr) > .55 else bl)
        if i == 0: [f.p(x+a, y, z+b, bl) for a, b in disk(r)]
    f.p(x, y+h, z, bl); f.p(x, y+h+1, z, 'lightning_rod[facing=up]')
def round_tower(f, x, z, r, y1, wall=ASHLAR, base=None, roof='cone', floors=(), windows=True, m='dark_prismarine', door=None, h=None):
    """Tháp tròn từ đất thật lên tới y1. roof: cone, crown (có lỗ châu mai) hoặc None."""
    for a, b in disk(r):
        g = min(f.ground(x+a, z+b), 0); edge = (a, b) in set(rim(r))
        for y in range(g-1, 1): f.p(x+a, y, z+b, base or wall)
        for y in range(1, y1+1): f.p(x+a, y, z+b, wall if edge else 'air')
    for y in floors: [f.p(x+a, y, z+b, 'spruce_planks') for a, b in disk(r-1)]
    if windows:
        for i, y in enumerate(range(4, y1-2, 6)):
            for d in DIRS:
                dx, dz = VEC[d]; R = round(r)
                if (i+DIRS.index(d)) % 2 == 0: f.p(x+dx*R, y, z+dz*R, 'glass_pane'); f.p(x+dx*R, y+1, z+dz*R, 'glass_pane')
    if roof == 'crown':
        for a, b in disk(r+1): f.p(x+a, y1+1, z+b, wall)
        for a, b in rim(r+1): f.p(x+a, y1, z+b, stairs('stone_brick', opp(out(a, b)), 'top')) if (a, b) not in set(disk(r)) else None; f.p(x+a, y1+2, z+b, wall); (f.p(x+a, y1+3, z+b, wall) if (a+b) % 2 == 0 else None)
    elif roof == 'cone':
        for a, b in rim(r+1): f.p(x+a, y1, z+b, stairs('stone_brick', opp(out(a, b)), 'top')) if (a, b) not in set(disk(r)) else None
        cone(f, x, z, r, y1+1, h or int(r*2.6), m)
def spiral(f, x, z, r, y0, y1, m='stone_brick'):
    """Cầu thang xoắn sát vách trong tháp."""
    ring = [(round(math.cos(t)*(r-1)), round(math.sin(t)*(r-1))) for t in np.linspace(0, math.tau, int(r*9))]; path_ = [q for i, q in enumerate(ring) if i == 0 or q != ring[i-1]]
    if path_[0] == path_[-1]: path_ = path_[:-1]
    path_ = [q for i, q in enumerate(path_)]
    for i in range((y1-y0)*2):
        a, b = path_[i % len(path_)]; y = y0+i//2
        for k in range(1, 4): f.p(x+a, y+k, z+b, 'air')
        f.p(x+a, y, z+b, slab(m, 'top' if i % 2 else 'bottom'))
def arch(f, x, y, z, side, w=1, h=3, glass='glass_pane', m='stone_brick'):
    """Cửa sổ vòm."""
    ax, az = (1, 0) if side in ('north', 'south') else (0, 1)
    for i in range(w):
        for j in range(h): f.p(x+ax*i, y+j, z+az*i, glass if not isinstance(glass, (list, tuple)) else glass[(i+j) % len(glass)])
    l, r = ('west', 'east') if ax else ('north', 'south')
    if w > 1: f.p(x, y+h-1, z, stairs(m, l, 'top')); f.p(x+ax*(w-1), y+h-1, z+az*(w-1), stairs(m, r, 'top'))
    dx, dz = VEC[side]
    for i in range(w): f.p(x+ax*i+dx, y-1, z+az*i+dz, stairs(m, opp(side), 'top'))
def banner(f, x, y, z, side, c='blue'): f.p(x, y, z, f'{c}_wall_banner[facing={side}]')
def pews(f, x0, x1, z0, z1, y, face, step_=2, m='spruce'):
    for z in range(z0, z1+1, step_): [f.p(x, y, z, V('bench', m, face)) for x in range(x0, x1+1)]
def steps_down(f, x0, x1, z, m='stone_brick', fill=ASHLAR): step(f, x0, x1, z, m, fill)

# ------------------------------------------------------------ làng quê
def windmill(f, turning=True):
    """Cối xay gió thân đá thon, cánh vải bốn chiều."""
    f.s = Style(wall=OCHRE, base=RUBBLE, trim='dark_oak', plank='spruce', door='dark_oak', **THATCH); c = 5
    f.foundation(0, 0, 10, 10, clear=30, floor='spruce_planks')
    for x in range(11):
        for z in range(11):
            if (x-c)**2+(z-c)**2 > 27: [f.p(x, y, z, 'air') for y in range(0, 30)]; f.p(x, 0, z, 'grass_block' if h(x, 1, z) < .8 else 'coarse_dirt') if f.ground(x, z) >= -1 else None; f.p(x, -1, z, 'dirt')
    for y in range(0, 17):
        r = 5.0-1.7*y/16; w = RUBBLE if y < 5 else PLASTER2
        for a, b in disk(r): f.p(c+a, y, c+b, w if (a, b) in set(rim(r)) else 'air' if y else 'spruce_planks')
        if y in (5, 11): [f.p(c+a, y, c+b, log('dark_oak_log', 'x') if (a, b) in set(rim(r)) else 'spruce_planks') for a, b in disk(r)]
    cone(f, c, c, 3.4, 17, 7, 'bamboo_mosaic', 'bamboo_mosaic'); f.door(c, 1, 0, 'north'); f.p(c, 3, 0, 'dark_oak_planks'); step(f, 4, 6, -1); f.p(c, 1, 1, 'air'); f.p(c, 2, 1, 'air')
    for y in (7, 13): f.p(c+4 if y < 10 else c+4, y, c, 'glass_pane'); f.p(c-4, y, c, 'glass_pane'); f.p(c, y, c+4, 'glass_pane')
    f.box(c, 15, -1, c, 15, c, log('stripped_dark_oak_log', 'z'))
    S_ = 'vaeloria:windmill_sails[facing=north,turning=%s]'
    if isinstance(turning, str): f.sw('coi_gio', turning, c, 15, -2, S_ % 'false', S_ % 'true')      # chỉ quay khi điều kiện đúng
    else: f.p(c, 15, -2, S_ % ('true' if turning else 'false'))
    for y in range(1, 11): f.p(c+3, y, c+2, 'ladder[facing=west]') if y != 5 and 0 else None
    f.box(c+2, 1, c+3, c+2, 11, c+3, 'ladder[facing=north]'); f.box(c+2, 1, c+4, c+2, 11, c+4, 'spruce_planks')
    f.box(c, 6, c, c, 14, c, log('stripped_dark_oak_log')); f.p(c, 5, c, 'smooth_stone'); [f.p(c+a, 6, c+b, 'smooth_stone_slab[type=bottom]') for a, b in disk(1) if (a, b) != (0, 0)]
    for x, z, k in ((2, 4, 'sack_flour'), (2, 6, 'sack_pile'), (3, 7, 'sack_flour'), (7, 2, 'crate_carrots'), (3, 2, 'desk_spruce')): f.p(x, 1, z, F_(k, 'east' if x < 5 else 'west'))
    f.p(3, 2, 2, F_('writing_set')); f.lamp(c, 4, 4); f.lamp(4, 10, 4); f.p(3, 6, 5, F_('sack_flour', 'east')); f.p(7, 6, 3, F_('basket_laundry', 'west')); f.p(4, 12, 4, F_('sack_pile', 'east')); f.mark('miller2', 5, 1, 4, 180)
def barn(f, W=13, D=17):
    """Nhà kho cỏ khô, cửa lớn hai cánh, gác xép."""
    f.s = Style(wall='spruce_planks', base=RUBBLE, post='stripped_dark_oak_log', beam='dark_oak_log', trim='dark_oak', plank='spruce', **THATCH); m = W//2
    f.foundation(0, 0, W-1, D-1, floor=Mix(('packed_mud', 3), ('coarse_dirt', 3), ('spruce_planks', 0.001)), clear=24); f.storey(0, 1, 0, W-1, 5, D-1, every=4); [f.p(x, 1, z, f.s.base) for x in range(W) for z in (0, D-1)]; [f.p(x, 1, z, f.s.base) for z in range(D) for x in (0, W-1)]
    top = f.gable(0, 0, W-1, D-1, 6, ridge='z', steep=True, over=1); f.box(m-2, 1, 0, m+2, 4, 0, 'air')
    for x, d in ((m-3, 'west'), (m+3, 'east')): f.box(x, 1, -1, x, 4, -1, 'dark_oak_trapdoor[facing=north,half=bottom,open=true]')
    f.box(m, 8, 0, m, 9, 0, 'air'); f.p(m, 11, -1, log('dark_oak_log', 'z')); f.p(m, 10, -1, 'chain[axis=y]'); f.p(m, 9, -1, 'hay_block[axis=x]')
    for z in (4, 8, 12): f.box(1, 5, z, W-2, 5, z, log('dark_oak_log', 'x')); [f.box(x, 1, z, x, 4, z, log('stripped_dark_oak_log')) for x in (3, W-4)]
    f.box(1, 5, D-6, W-2, 5, D-2, 'spruce_planks'); f.box(1, 6, D-5, W-2, 7, D-2, Mix(('hay_block[axis=x]', 3), ('hay_block[axis=z]', 3), ('air', 1.6)))
    for i, z in enumerate(range(1, D-2)):
        f.p(1, 1, z, (F_('sack_flour', 'east'), F_('crate_carrots', 'east'), 'hay_block[axis=x]', F_('sack_potato', 'east'), F_('crate_cabbage', 'east'))[i % 5]); f.p(W-2, 1, z, ('hay_block[axis=z]', F_('sack_pile', 'west'), F_('firewood', 'west'), 'hay_block[axis=x]')[i % 4]); (f.p(W-2, 2, z, 'hay_block[axis=x]') if i % 4 in (0, 3) else None)
    f.p(2, 1, D-3, 'ladder[facing=north]'); f.box(2, 1, D-3, 2, 5, D-3, 'ladder[facing=north]'); f.box(2, 1, D-2, 2, 5, D-2, 'spruce_planks'); f.p(2, 6, D-3, 'air')
    for z in (4, 8, 12): f.p(m, 4, z, 'lantern[hanging=true]')
    f.p(4, 1, D-2, F_('tools_table', 'north')); f.p(5, 1, D-2, F_('bucket')); f.p(W-3, 1, 6, F_('trough', 'west')); f.p(3, 2, 8, F_('coat_hooks', 'north')); f.p(W-5, 1, D-2, F_('broom', 'north'))
    f.p(m+2, 1, D-3, F_('saddle_stand', 'north')); f.p(m, 1, D-3, F_('churn')); f.p(3, 2, 4, 'air'); cart(f, W+1, f.ground(W+2, 5)+1, 5); f.mark('barn', m, 1, 3, 180)
def open_market(f, W=15, D=9, m='dark_oak', stalls=('crate_cabbage', 'basket_bread', 'crate_carrots', 'basket_apples', 'crate_fish')):
    """Nhà chợ lợp mái, bốn bề trống, sạp hàng ở giữa."""
    f.s.trim = m; f.foundation(0, 0, W-1, D-1, floor=PLAZA, clear=16); H = 5
    for x in sorted({0, W-1, *range(0, W, 4)}):
        for z in (0, D-1): f.p(x, 1, z, 'chiseled_stone_bricks'); f.box(x, 2, z, x, H, z, log(f'stripped_{m}_log')); [f.p(x+i, H-1, z, stairs(m, 'west' if i > 0 else 'east', 'top')) for i in (-1, 1) if 0 <= x+i < W]
    f.ring(0, H, 0, W-1, H, D-1, log(f'{m}_log', 'x')); [f.box(x, H, 1, x, H, D-2, log(f'{m}_log', 'z')) for x in (0, W-1, *range(4, W-1, 4))]; f.gable(0, 0, W-1, D-1, H+1, ridge='x', over=1)
    for i, x in enumerate(range(2, W-2, 2)):
        for z, d in ((D//2-1, 'north'), (D//2+1, 'south')): f.p(x, 1, z, V('counter', m, d)); f.p(x+1, 1, z, F_(stalls[(i+(z > D//2)) % len(stalls)], d)); f.p(x, 2, z, F_(('board_cheese', 'fruit_bowl', 'jug', 'honey_jars', 'pie', 'plates_soup')[(i*2+(z > D//2)) % 6], d))
    for x in range(4, W-1, 4): f.p(x, H-1, D//2, 'lantern[hanging=true]')
    f.mark('market', W//2, 1, D//2, 180)
def field(w, x0, z0, x1, z1, crop='wheat[age=7]', seed=0, scare=True, fence=None):
    """Ruộng bậc theo dốc, có luống, bờ cỏ và bù nhìn."""
    if w.dry: return
    for x in range(x0, x1+1):
        for z in range(z0, z1+1):
            y = w.ground(x, z)
            if (x, y, z) in w.b or (x, y+1, z) in w.b or y < 63: continue
            e = min(x-x0, x1-x, z-z0, z1-z)+1.6*soft(x, z, 5, seed)
            if e < 1.3: continue
            if max(abs(w.ground(x+a, z+b)-y) for a, b in VEC.values()) > 1 or h(x, 9, z, seed) < .03: continue
            if (x-x0) % 7 == 3: w.put(x, y, z, 'dirt_path'); continue
            w.put(x, y, z, 'farmland[moisture=7]'); w.put(x, y+1, z, crop)
    if scare:
        x, z = (x0+x1)//2//7*7+3-(((x0+x1)//2//7*7+3-x0) % 7-3), (z0+z1)//2; y = w.ground(x, z)+1; w.put(x, y, z, 'oak_fence'); w.put(x, y+1, z, 'hay_block[axis=y]'); w.put(x, y+2, z, 'carved_pumpkin[facing=south]'); w.put(x-1, y+1, z, 'oak_fence'); w.put(x+1, y+1, z, 'oak_fence')

# ------------------------------------------------------------ bến sông
def boat(w, x, z, along='x', L=7, sail=None, y=63, cargo=()):
    """Thuyền gỗ neo ở bến."""
    if w.dry: return
    for i in range(L):
        t = i/(L-1); hw = 1 if .12 < t < .88 else 0
        for k in range(-hw-1, hw+2):
            a, b = (x+i, z+k) if along == 'x' else (x+k, z+i); edge = abs(k) == hw+1 or i in (0, L-1)
            if RIVER[b+HALF, a+HALF] > 0: continue
            if abs(k) <= hw: w.put(a, y, b, 'spruce_planks' if not edge else 'dark_oak_planks'); w.put(a, y+1, b, 'dark_oak_slab[type=bottom]' if i in (0, L-1) else 'air')
            elif hw: s_ = ('south' if k < 0 else 'north') if along == 'x' else ('east' if k < 0 else 'west'); w.put(a, y+1, b, f'spruce_trapdoor[facing={opp(s_)},half=bottom,open=true]'); w.put(a, y, b, stairs('dark_oak', s_, 'top'))
    c = L//2; a, b = (x+c, z) if along == 'x' else (x, z+c)
    if sail:
        for q in range(1, 9): w.put(a, y+q, b, 'spruce_fence' if q > 1 else 'stripped_spruce_log[axis=y]')
        for q in range(3, 8):
            for k in range(-2, 3): p = (a, y+q, b+k) if along == 'x' else (a+k, y+q, b); (w.put(p[0]+(1 if along == 'x' else 0), p[1], p[2]+(0 if along == 'x' else 1), sail+'_wool') if abs(k) < 3-(q == 7) else None)
    for i, it in enumerate(cargo): p = (x+1+i, y+1, z) if along == 'x' else (x, y+1, z+1+i); w.put(*p, it)
def pier(w, x, z0, z1, width=1, y=64):
    if w.dry: return
    for z in range(min(z0, z1), max(z0, z1)+1):
        for k in range(-width, width+1): w.put(x+k, y, z, 'spruce_slab[type=top]' if h(x+k, 0, z) < .9 else 'dark_oak_slab[type=top]')
        if (z-min(z0, z1)) % 4 == 0:
            for k in (-width, width): [w.put(x+k, q, z, 'stripped_spruce_log[axis=y]') for q in range(w.ground(x+k, z)+1, y+2)]
    w.put(x-width, y+2, max(z0, z1), 'lantern[hanging=false]')
def crane(f):
    """Cần cẩu gỗ ở bến."""
    f.box(-1, 0, -1, 1, 0, 1, 'stone_bricks'); f.box(0, 1, 0, 0, 8, 0, log('stripped_dark_oak_log')); f.box(0, 8, -6, 0, 8, 2, log('stripped_dark_oak_log', 'z')); f.p(0, 7, -1, stairs('dark_oak', 'south', 'top')); f.p(0, 7, 1, stairs('dark_oak', 'north', 'top')); f.p(0, 7, 2, 'stone_bricks'); f.p(0, 6, 2, 'stone_bricks')
    for y in range(4, 8): f.p(0, y, -6, 'chain[axis=y]')
    f.p(0, 3, -6, F_('crate_cabbage')); f.p(1, 2, 0, 'spruce_trapdoor[facing=east,half=bottom,open=true]')
def warehouse(f, W=13, D=15):
    f.s = Style(wall='spruce_planks', base=ASHLAR, post='stripped_dark_oak_log', beam='dark_oak_log', trim='dark_oak', plank='spruce', **SLATE); m = W//2
    f.foundation(0, 0, W-1, D-1, floor='spruce_planks', clear=22); f.storey(0, 1, 0, W-1, 5, D-1, wall=ASHLAR, every=4); f.storey(0, 6, 0, W-1, 8, D-1, every=4); f.box(1, 5, 1, W-2, 5, D-2, 'air'); f.gable(0, 0, W-1, D-1, 9, ridge='z')
    f.box(m-1, 1, 0, m+1, 4, 0, 'air'); [f.p(x, 4, 0, stairs('stone_brick', d, 'top')) for x, d in ((m-1, 'west'), (m+1, 'east'))]; step(f, m-1, m+1, -1); [f.window(x, 7, z, sd, 1, 1, shutters=False) for x, z, sd in ((0, 4, 'west'), (0, 10, 'west'), (W-1, 4, 'east'), (W-1, 10, 'east'))]
    for z in (3, 6, 9, 12):
        for x in (1, 2, W-3, W-2):
            k = int(h(x, 1, z)*6); f.p(x, 1, z, ('barrel[facing=up]', F_('crate_fish'), F_('sack_pile'), 'barrel[facing=north]', F_('crate_ore'), F_('cloth_bolts'))[k]); (f.p(x, 2, z, ('barrel[facing=up]', F_('basket_wool'), F_('crate_cabbage'))[k % 3]) if k in (0, 3) else None)
    for z in (4, 10): f.box(1, 5, z, W-2, 5, z, log('dark_oak_log', 'x')); [f.p(x, 4, z, 'lantern[hanging=true]') for x in (2, m, W-3)]
    for x, z in ((4, 6), (W-5, 9)):      # hai chồng hàng giữa kho, chừa lối đi quanh
        for a in (0, 1):
            for b in (0, 1): f.p(x+a-(x > m), 1, z+b, ('barrel[facing=up]', F_('sack_pile'), F_('crate_fish'), 'barrel[facing=east]')[(a+2*b+z) % 4])
        f.p(x, 2, z, 'barrel[facing=up]') if z == 6 else f.p(x, 2, z+1, 'barrel[facing=up]')
    f.p(1, 1, 7, F_('tools_table', 'east')); f.p(1, 1, 8, F_('bucket')); f.p(W-2, 1, 7, F_('firewood', 'west')); f.p(W-2, 1, 1, F_('broom', 'west'))
    f.p(m-1, 1, D-2, V('desk', 'dark_oak', 'north')); f.p(m-1, 2, D-2, F_('writing_set', 'south')); f.p(m, 1, D-2, V('desk', 'dark_oak', 'north')); f.p(m, 2, D-2, F_('candlestick')); f.p(m, 1, D-3, V('chair', 'dark_oak', 'south')); f.p(m+1, 2, D-2, F_('wall_map', 'north')); f.mark('warehouse', m, 1, 4, 180)

# ------------------------------------------------------------ kinh đô
def fountain(w, x, z, r=5):
    if w.dry: return
    y = w.ground(x, z)
    for a, b in disk(r): w.put(x+a, y, z+b, 'dark_prismarine' if (a*a+b*b) < (r-1)**2 else 'polished_diorite'); w.put(x+a, y+1, z+b, 'water[level=0]' if (a, b) not in set(rim(r)) else 'polished_diorite')
    for a, b in disk(1.5): w.put(x+a, y+1, z+b, 'quartz_bricks')
    for a, b in disk(2): w.put(x+a, y+4, z+b, 'smooth_quartz_slab[type=top]' if (a, b) not in set(rim(2)) else 'smooth_quartz')
    [w.put(x, y+q, z, 'quartz_pillar[axis=y]') for q in range(2, 8)]; [w.put(x+a, y+5, z+b, 'water[level=0]' if (a, b) not in set(rim(2)) else 'smooth_quartz_slab[type=bottom]') for a, b in disk(2) if (a, b) != (0, 0)]; w.put(x, y+8, z, 'chiseled_quartz_block'); w.put(x, y+9, z, 'sea_lantern')
def rampart(w, pts, hgt=8, wall=WALLW, th=1.6):
    """Tường thành bám dốc: mặt đi trên cao, lỗ châu mai phía ngoài. pts đi theo chiều kim đồng hồ quanh thành."""
    L = []
    for a, b in zip(pts, pts[1:]): n = int(math.dist(a, b)*2); L += [(a[0]+(b[0]-a[0])*i/n, a[1]+(b[1]-a[1])*i/n) for i in range(n)]
    P_ = np.array(L)
    if w.dry: w.lines.append((P_, 5)); return
    from scipy.ndimage import gaussian_filter1d
    g = np.array([w.ground(int(round(x)), int(round(z))) for x, z in L], float); top = gaussian_filter1d(g, 14, mode='nearest'); cx, cz = P_.mean(0); done = {}
    for i, (x, z) in enumerate(L):
        for a in range(-4, 5):
            for b in range(-4, 5):
                X, Z = int(round(x))+a, int(round(z))+b; d = math.hypot(X-x, Z-z); k = (X, Z)
                if d <= 3.2 and (k not in done or d < done[k][0]): done[k] = (d, int(round(top[i]+hgt)), math.hypot(X-cx, Z-cz) > math.hypot(x-cx, z-cz))
    for (X, Z), (d, y, outer) in done.items():
        gr = w.ground(X, Z)
        if d <= th+.5:
            for q in range(min(gr, y)-1, y+1): w.put(X, q, Z, wall if q < y else 'polished_andesite' if d < 1.3 else wall)
            for q in range(y+1, y+5): w.put(X, q, Z, 'air') if w.b.get((X, q, Z)) else None
            if d > th-.55: w.put(X, y+1, Z, wall if outer else 'stone_brick_wall'); (w.put(X, y+2, Z, wall) if outer and (X+Z) % 3 else None)
        elif outer and d <= 3.0: w.put(X, y, Z, stairs('stone_brick', opp(out(X-cx, Z-cz)), 'top')); [w.put(X, q, Z, wall) for q in range(gr, gr+2)]
def gatehouse(f, name='Bạch Thành'):
    """Cổng thành: vòm qua đường ở giữa (x=0), hai tháp hai bên, mặt ngoài nhìn bắc."""
    f.s = Style(wall=ASHLAR, base=ASHLAR, trim='dark_oak', **SLATE); 
    for x in (-8, 8): round_tower(f, x, 2, 4, 15, MARBLE, WALLW, 'cone', (6, 11), m='dark_prismarine', h=10)
    f.box(-5, -3, 0, 5, 0, 5, WALLW); f.box(-5, 1, 0, 5, 11, 5, MARBLE); f.box(-2, 1, 0, 2, 5, 5, 'air'); f.box(-2, 0, -1, 2, 0, 6, PAVE); f.box(-4, 8, 1, 4, 10, 4, 'air'); f.box(-4, 7, 1, 4, 7, 4, 'spruce_planks')
    for z in (0, 5): f.p(-2, 5, z, stairs('stone_brick', 'west', 'top')); f.p(2, 5, z, stairs('stone_brick', 'east', 'top')); [f.box(x, 1, z, x, 6, z, WALLW) for x in (-3, 3)]; f.box(-3, 6, z, 3, 6, z, WALLW)
    f.box(-2, 4, 1, 2, 5, 1, 'iron_bars'); f.box(-5, 12, -1, 5, 12, 6, WALLW); f.box(-4, 12, 0, 4, 12, 5, 'polished_andesite')
    for x in range(-5, 6): [f.p(x, 13, z, WALLW) for z in (-1, 6)]; (f.p(x, 14, -1, WALLW) if x % 2 else None)
    for x in (-4, 4): banner(f, x, 9, -1, 'north'); f.p(x, 4, -1, F_('wall_candle', 'north'))
    for x in (-2, 0, 2): arch(f, x, 8, 0, 'north', 1, 2); arch(f, x, 8, 5, 'south', 1, 2)
    f.p(-3, 8, 2, F_('weapon_rack', 'east')); f.p(3, 8, 2, F_('keg', 'west')); f.table(0, 2, 1, 2, 8, 'dark_oak'); f.p(0, 9, 2, F_('mugs')); f.chair(0, 8, 3, 'north', 'dark_oak'); f.p(0, 10, 3, 'lantern[hanging=true]')
    f.mark('guard_l', -3, 1, -2, 180); f.mark('guard_r', 3, 1, -2, 180)
def cathedral(f):
    """Thánh đường: gian giữa cao, hai cánh thấp, tháp chuông, kính màu. 19 x 39, cửa nhìn bắc."""
    f.s = Style(wall=MARBLE, base=ASHLAR, post='quartz_pillar', beam='quartz_pillar', trim='stone_brick', plank='spruce', door='dark_oak', **SHINGLE); s = f.s; GL = ('blue_stained_glass', 'light_blue_stained_glass', 'yellow_stained_glass', 'cyan_stained_glass')
    f.foundation(0, 0, 18, 38, floor=PAVE, clear=44); f.ring(0, 1, 6, 18, 6, 38, MARBLE); f.box(4, 7, 6, 14, 14, 6, MARBLE); f.box(4, 7, 38, 14, 14, 38, MARBLE)
    for x in (4, 14): f.box(x, 7, 6, x, 14, 38, MARBLE)
    for z in range(9, 38, 5):
        for x in (4, 14): f.box(x, 1, z, x, 6, z, 'quartz_pillar[axis=y]'); f.p(x, 1, z, 'chiseled_quartz_block')
        for x, d in ((0, 'west'), (18, 'east')): arch(f, x, 2, z+2 if z < 34 else z, d, 1, 4, GL); f.box(x+(-1 if x == 0 else 1), 0, z, x+(-1 if x == 0 else 1), 4, z, ASHLAR); f.p(x+(-1 if x == 0 else 1), 5, z, stairs('stone_brick', opp(d))); g = f.ground(x+(-1 if x == 0 else 1), z); f.box(x+(-1 if x == 0 else 1), min(g, 0), z, x+(-1 if x == 0 else 1), 0, z, ASHLAR)
        for x, d in ((4, 'west'), (14, 'east')): arch(f, x, 9, z+2 if z < 34 else z, d, 1, 4, GL)
    for x in range(4, 15, 10): f.box(x, 7, 7, x, 7, 37, log('stripped_dark_oak_log', 'z'))
    f.gable(4, 6, 14, 38, 15, ridge='z', steep=True, trim='dark_oak', wall=MARBLE)
    for i in range(4):   # mái cánh
        for z in range(5, 40): f.p(i, 7+i, z, stairs('dark_prismarine', 'east')); f.p(18-i, 7+i, z, stairs('dark_prismarine', 'west')); [f.p(q, y, z, MARBLE) for q in (i, 18-i) for y in range(7, 7+i) if z in (6, 38)]
    for z in range(7, 38): [f.p(x, 7, z, 'spruce_planks') for x in (1, 2, 3, 15, 16, 17)]
    # tháp chuông phía trước
    f.box(5, 1, 0, 13, 27, 6, MARBLE); f.box(6, 1, 1, 12, 6, 5, 'air'); f.box(6, 8, 1, 12, 17, 5, 'air'); f.box(6, 19, 1, 12, 26, 5, 'air'); f.box(8, 1, 6, 10, 5, 6, 'air'); f.p(8, 5, 6, stairs('stone_brick', 'west', 'top')); f.p(10, 5, 6, stairs('stone_brick', 'east', 'top'))
    for x in (5, 13): f.box(x, 1, 0, x, 27, 0, ASHLAR)
    for y in (7, 18, 27): f.ring(5, y, 0, 13, y, 6, ASHLAR)
    f.double(8, 1, 0, 'north'); f.p(10, 1, 0, ASHLAR); f.door(8, 1, 0, 'north', 'dark_oak', 'right'); f.door(9, 1, 0, 'north', 'dark_oak', 'left'); f.box(10, 1, 0, 10, 2, 0, MARBLE); steps_down(f, 6, 12, -1)
    for a, b in disk(2.4): f.p(9+a, 12+b, 0, GL[(abs(a)+abs(b)) % 4]) if a*a+b*b < 5 else f.p(9+a, 12+b, 0, 'chiseled_quartz_block')
    for sd, z in (('north', 0), ('south', 6)): f.box(7, 20, z, 11, 25, z, 'air'); f.box(9, 20, z, 9, 25, z, 'quartz_pillar[axis=y]'); [f.p(x, 25, z, stairs('stone_brick', d, 'top')) for x, d in ((7, 'west'), (8, 'east'), (10, 'west'), (11, 'east'))]; [f.p(x, 20, z, 'stone_brick_wall') for x in (7, 8, 10, 11)]
    for x in (5, 13): f.box(x, 20, 2, x, 25, 4, 'air'); [f.p(x, 20, z, 'stone_brick_wall') for z in (2, 3, 4)]
    f.p(9, 26, 3, log('stripped_dark_oak_log', 'x')); f.p(9, 25, 3, 'bell[attachment=ceiling,facing=north]'); f.box(5, 28, 0, 13, 28, 6, 'dark_prismarine')
    for i in range(1, 13):   # chóp tháp
        r = 4.6*(1-i/13); [f.p(9+a, 28+i, 3+b, 'dark_prismarine') for a in range(-5, 6) for b in range(-4, 5) if max(abs(a)/1.15, abs(b)/.85) <= r and (max(abs(a)/1.15, abs(b)/.85) > r-1.2)]
    f.p(9, 41, 3, 'gold_block'); f.p(9, 42, 3, 'lightning_rod[facing=up]'); f.box(6, 7, 1, 12, 7, 5, 'spruce_planks'); f.box(6, 18, 1, 12, 18, 5, 'spruce_planks'); f.box(12, 1, 5, 12, 18, 5, 'ladder[facing=north]'); f.box(12, 1, 6, 12, 18, 6, MARBLE)
    # bên trong
    f.box(8, 0, 1, 10, 0, 32, 'smooth_quartz'); [f.p(x, 1, z, 'blue_carpet' if x == 9 else 'light_blue_carpet') for x in (8, 9, 10) for z in range(7, 31)]
    pews(f, 5, 7, 11, 27, 1, 'south', 2, 'dark_oak'); pews(f, 11, 13, 11, 27, 1, 'south', 2, 'dark_oak')
    f.box(5, 1, 31, 13, 1, 37, 'polished_diorite'); [f.p(x, 1, 30, stairs('polished_diorite', 'south')) for x in range(5, 14)]; f.box(8, 2, 34, 10, 2, 34, 'chiseled_quartz_block'); [f.p(x, 3, 34, F_(k)) for x, k in ((8, 'altar_candles'), (9, 'open_book'), (10, 'altar_candles'))]
    for x in (6, 12): f.p(x, 2, 34, 'quartz_pillar[axis=y]'); f.p(x, 3, 34, F_('candelabra')); f.p(x, 2, 32, 'potted_white_tulip')
    for a, b in disk(3): f.p(9+a, 10+b, 38, GL[(abs(a)+abs(b)) % 4])
    for z in (12, 20, 28): f.p(9, 13, z, 'chain[axis=y]'); f.p(9, 12, z, 'chain[axis=y]'); f.p(9, 11, z, F_('chandelier')); f.box(5, 14, z, 13, 14, z, log('stripped_dark_oak_log', 'x')); [f.p(x, 13, z, stairs('dark_oak', d, 'top')) for x, d in ((5, 'west'), (13, 'east'))]
    for z in range(9, 36, 5): [f.p(x, 3, z, F_('wall_candle', d)) for x, d in ((1, 'east'), (17, 'west'))]
    for z in range(11, 34, 5): f.p(1, 1, z, F_('bench_dark_oak', 'east')); f.p(17, 1, z, F_('bench_dark_oak', 'west'))
    f.mark('priest', 9, 2, 32, 180); f.mark('chorister', 6, 2, 31, 180); f.mark('cathedral_door', 9, 0, -3, 180)
def library(f):
    """Thư viện hai tầng có giếng trời và hành lang sách. 21 x 17."""
    f.s = Style(wall=MARBLE, base=ASHLAR, post='stripped_birch_log', beam='birch_log', trim='birch', plank='birch', door='birch', **SHINGLE)
    f.foundation(0, 0, 20, 16, floor='birch_planks', clear=30); f.storey(0, 1, 0, 20, 5, 16, every=5); f.storey(0, 6, 0, 20, 10, 16, every=5); top = f.gable(0, 0, 20, 16, 11, ridge='x', steep=False)
    f.box(1, 5, 1, 19, 5, 15, 'birch_planks'); f.box(6, 5, 5, 14, 5, 11, 'air'); f.ring(5, 6, 4, 15, 6, 12, 'birch_fence')
    f.double(9, 1, 0, 'north'); steps_down(f, 7, 12, -1)
    for x in (2, 6, 13, 17): arch(f, x, 2, 0, 'north', 2, 3); arch(f, x, 7, 0, 'north', 2, 3); arch(f, x, 7, 16, 'south', 2, 3)
    for y in (1, 6):
        for z in range(1, 16):
            for x, d in ((1, 'east'), (19, 'west')):
                if z % 5 != 3: f.p(x, y, z, V('bookcase', 'birch', d)); f.p(x, y+1, z, V('bookcase', 'birch', d)); f.p(x, y+2, z, V('bookcase', 'birch', d))
        for x in range(2, 19):
            if x % 6 != 4 and y == 1: [f.p(x, y+k, 15, V('bookcase', 'birch', 'north')) for k in range(3)]
        for x in (4, 16):
            for z in ((5, 6, 9, 10) if y == 1 else ()): [f.p(x, y+k, z, V('bookcase', 'birch', 'east' if x == 4 else 'west')) for k in range(2)]
    for z in (6, 10):
        f.table(8, z, 12, z, 1, 'birch'); [f.chair(x, 1, z-1, 'south', 'birch') for x in (8, 10, 12)]; [f.chair(x, 1, z+1, 'north', 'birch') for x in (9, 11)]; [f.p(x, 2, z, F_(k)) for x, k in ((8, 'open_book'), (9, 'candlestick'), (10, 'book_pile'), (11, 'writing_set'), (12, 'open_book'))]
    f.p(10, 10, 8, log('birch_log', 'x')); f.box(6, 10, 8, 14, 10, 8, log('birch_log', 'x')); f.p(10, 9, 8, 'chain[axis=y]'); f.p(10, 8, 8, F_('chandelier')); f.p(7, 9, 8, F_('chandelier')); f.p(13, 9, 8, F_('chandelier'))
    f.stairway(18, 1, 12, 'north', 5, 'birch', clear=4); f.box(17, 1, 8, 18, 1, 8, None); f.box(18, 5, 8, 18, 5, 11, 'air'); f.p(17, 6, 8, 'birch_fence'); f.box(17, 6, 9, 17, 6, 12, 'birch_fence'); f.p(18, 6, 7, 'air')
    f.box(3, 6, 13, 3, 6, 13, F_('armchair', 'east')); f.p(3, 6, 2, 'cartography_table'); f.p(4, 6, 2, F_('easel_map', 'south')); f.p(16, 6, 2, F_('armchair', 'south')); f.p(15, 6, 2, V('nightstand', 'birch', 'south')); f.p(10, 6, 14, 'lectern[facing=south]'); f.p(7, 6, 15, V('desk', 'birch', 'north')); f.p(7, 7, 15, F_('book_pile')); f.p(13, 6, 15, V('desk', 'birch', 'north')); f.p(13, 7, 15, F_('candlestick'))
    f.p(14, 1, 2, V('desk', 'birch', 'west')); f.p(14, 2, 2, F_('writing_set', 'west')); f.p(15, 1, 2, V('chair', 'birch', 'west')); f.mark('librarian', 13, 1, 2, 180); f.mark('scholar', 10, 1, 13, 180); [f.p(x, 1, 1, 'potted_azalea_bush') for x in (4, 16)]
def barracks(f):
    """Nhà vệ binh: phòng vũ khí, bàn ăn, dãy giường trên lầu. 19 x 11."""
    f.s = Style(wall=ASHLAR, base=ASHLAR, post='stripped_dark_oak_log', beam='dark_oak_log', trim='dark_oak', plank='spruce', door='dark_oak', **SLATE); f.foundation(0, 0, 18, 10, clear=22); f.storey(0, 1, 0, 18, 4, 10, every=6); f.box(1, 4, 1, 17, 4, 9, 'spruce_planks'); f.storey(0, 5, 0, 18, 8, 10, wall=PLASTER2, every=6); f.gable(0, 0, 18, 10, 9, ridge='x')
    f.double(8, 1, 0, 'north'); step(f, 7, 10, -1); [f.window(x, 2, 0, 'north', 2, 2) for x in (2, 13)]; [f.window(x, 6, z, sd, 2, 2, shutters=False) for x in (2, 8, 14) for z, sd in ((0, 'north'), (10, 'south'))]; banner(f, 7, 4, -1, 'north'); banner(f, 10, 4, -1, 'north')
    R = Room(f, 1, 1, 17, 9, 1, 501, 3); R.door(8, 1, 'north'); R.door(9, 1, 'north'); f.stairway(17, 1, 8, 'north', 4, 'dark_oak', clear=3); f.box(17, 4, 4, 17, 4, 7, 'air'); R.rect(16, 3, 17, 9)
    for x in (2, 3, 5, 6): f.p(x, 1, 9, F_('weapon_rack')); R.block((x, 9))
    f.table(5, 5, 11, 5, 1, 'dark_oak'); R.rect(4, 4, 12, 6); [f.p(x, 1, z, V('bench', 'dark_oak', d)) for x in range(5, 12) for z, d in ((4, 'south'), (6, 'north'))]; [f.p(x, 2, 5, F_(k)) for x, k in ((5, 'plates_soup'), (6, 'mugs'), (8, 'candelabra'), (9, 'board_bread'), (11, 'plates_soup'))]
    f.p(1, 1, 5, F_('weapon_rack', 'east')); R.block((1, 5)); R.kit('kitchen', items=['smoker', 'counter']); R.kit('tavern', items=['keg']); R.walls('hunter', 5); f.p(8, 3, 5, F_('chandelier')); [f.entity(x, 1, 8, 'armor_stand', 'north', 'NoBasePlate:1b,DisabledSlots:4144959,ArmorItems:[{id:"minecraft:iron_boots",Count:1b},{id:"minecraft:iron_leggings",Count:1b},{id:"minecraft:iron_chestplate",Count:1b},{id:"minecraft:iron_helmet",Count:1b}]') for x in (12, 14)]
    for i, x in enumerate(range(2, 15, 3)): f.bed(x, 5, 8, 'south', 'blue'); f.p(x+1, 5, 9, V('nightstand', 'dark_oak', 'north')); (f.bed(x, 5, 2, 'north', 'blue'), f.p(x+1, 5, 1, 'chest[facing=south]')) if x < 14 else None
    f.box(16, 5, 5, 16, 5, 8, 'dark_oak_fence'); [f.p(x, 7, 5, 'lantern[hanging=true]') for x in (4, 9, 14)]; f.mark('captain', 13, 1, 3, 180); f.mark('barracks_guard', 6, 0, -2, 180)
def palace(f):
    """Cung Bạch Thành: sảnh lớn ở giữa, hai cánh hai tầng, bốn tháp. 45 x 31, cửa nhìn bắc."""
    f.s = Style(wall=MARBLE, base=ASHLAR, post='quartz_pillar', beam='stripped_dark_oak_log', trim='dark_oak', plank='dark_oak', door='dark_oak', **SHINGLE); s = f.s
    f.foundation(0, 0, 44, 30, floor=PAVE, clear=36); C0, C1 = 13, 31
    # hai cánh
    for x0, x1 in ((0, 13), (31, 44)):
        f.storey(x0, 1, 3, x1, 6, 27, every=6); f.box(x0+1, 6, 4, x1-1, 6, 26, 'dark_oak_planks'); f.storey(x0, 7, 3, x1, 12, 27, every=6); f.box(x0+1, 12, 4, x1-1, 12, 26, 'dark_oak_planks'); f.gable(x0, 3, x1, 27, 13, ridge='z')
        for z in range(6, 26, 6):
            for y in (2, 8): arch(f, 0 if x0 == 0 else 44, y, z, 'west' if x0 == 0 else 'east', 2, 3)
        for x in (x0+4, x0+8):
            for y in (2, 8): arch(f, x, y, 3, 'north', 2, 3); arch(f, x, y, 27, 'south', 2, 3)
    # sảnh giữa
    f.box(C0, 1, 0, C1, 16, 30, MARBLE); f.box(C0+1, 1, 1, C1-1, 16, 29, 'air'); f.gable(C0, 0, C1, 30, 17, ridge='z', steep=True)
    for z in range(3, 30, 6):
        for x in (C0+1, C1-1): f.box(x, 1, z, x, 15, z, 'quartz_pillar[axis=y]'); f.p(x, 1, z, 'chiseled_quartz_block')
        f.box(C0+1, 16, z, C1-1, 16, z, log('stripped_dark_oak_log', 'x')); [f.p(x, 15, z, stairs('dark_oak', d, 'top')) for x, d in ((C0+2, 'west'), (C1-2, 'east'))]
        if z < 27: [arch(f, x, 13, z+2, d, 2, 3, 'light_blue_stained_glass_pane') for x, d in ((C0, 'west'), (C1, 'east'))]
    for a, b in disk(3): f.p(22+a, 11+b, 0, ('blue_stained_glass', 'light_blue_stained_glass', 'white_stained_glass')[(abs(a)+abs(b)) % 3]); f.p(22+a, 11+b, 30, ('blue_stained_glass', 'yellow_stained_glass', 'light_blue_stained_glass')[(abs(a)+abs(b)) % 3])
    # tiền sảnh cột
    for x in (15, 18, 26, 29): f.box(x, 1, -4, x, 6, -4, 'quartz_pillar[axis=y]'); f.p(x, 1, -4, 'chiseled_quartz_block')
    for x in range(14, 31): [f.p(x, 0, z, PAVE) for z in range(-5, 0)]; [f.box(x, min(f.ground(x, z), -1), z, x, -1, z, ASHLAR) for z in range(-5, 0)]; [f.box(x, 1, z, x, 6, z, None) for z in ()]; f.box(x, 7, -5, x, 7, -1, 'smooth_quartz'); f.p(x, 8, -5, 'stone_brick_wall' if x % 3 else 'chiseled_quartz_block'); f.p(x, 7, -5, stairs('smooth_quartz', 'south', 'top'))
    f.box(20, 1, 0, 24, 5, 0, 'air'); f.p(20, 5, 0, stairs('stone_brick', 'west', 'top')); f.p(24, 5, 0, stairs('stone_brick', 'east', 'top')); f.box(20, 1, 0, 20, 4, 0, ASHLAR); f.box(24, 1, 0, 24, 4, 0, ASHLAR); steps_down(f, 16, 28, -6)
    for x in (16, 28): f.p(x, 4, -1, F_('wall_candle', 'north'))
    for x in (4, 9, 35, 40): f.p(x, 1, 1, 'grass_block'); 
    # tháp góc
    for x, z in ((0, 3), (44, 3), (0, 27), (44, 27)): round_tower(f, x, z, 3, 19, MARBLE, ASHLAR, 'cone', (6, 12), h=9)
    # sảnh ngai
    [f.p(x, 1, z, 'blue_carpet' if abs(x-22) < 2 else 'yellow_carpet') for x in range(20, 25) for z in range(1, 23)]; f.box(16, 1, 24, 28, 1, 29, 'polished_diorite'); [f.p(x, 1, 23, stairs('polished_diorite', 'south')) for x in range(16, 29)]; f.box(19, 2, 26, 25, 2, 29, 'smooth_quartz'); [f.p(x, 2, 25, stairs('smooth_quartz', 'south')) for x in range(19, 26)]
    f.p(22, 3, 28, F_('armchair')); f.box(20, 3, 29, 24, 8, 29, 'blue_wool'); f.box(21, 3, 29, 23, 9, 29, 'light_blue_wool'); f.p(22, 8, 28, F_('tapestry_high')); f.p(22, 7, 28, F_('tapestry_low')); [(f.p(x, 3, 28, 'chiseled_quartz_block'), f.p(x, 4, 28, F_('candelabra'))) for x in (20, 24)]
    for z in (6, 12, 18): [f.p(x, 6, z, F_('tapestry_high', d)) or f.p(x, 5, z, F_('tapestry_low', d)) for x, d in ((14, 'east'), (30, 'west'))]; [f.p(22, y, z+3, 'chain[axis=y]') for y in range(11, 16)]; f.p(22, 10, z+3, F_('chandelier')); [f.p(x, 10, z+3, F_('chandelier')) or f.box(x, 11, z+3, x, 15, z+3, 'chain[axis=y]') for x in (18, 26)]
    for z in range(4, 22, 3): [f.p(x, 1, z, V('bench', 'dark_oak', d)) for x, d in ((15, 'east'), (29, 'west'))]; [f.p(x, 3, z+1, F_('wall_candle', d)) for x, d in ((14, 'east'), (30, 'west')) if (z+1) % 6 != 3]
    # cửa nối và phòng hai cánh
    for x, d in ((13, 'west'), (31, 'east')): f.box(x, 1, 14, x, 3, 15, 'air'); f.p(x, 3, 14, stairs('stone_brick', 'north', 'top')); f.p(x, 3, 15, stairs('stone_brick', 'south', 'top'))
    def suite(x0, x1, y, z0, z1, seed, big, wall, rug, extra=(), bed=None, long=False):
        R = Room(f, x0, z0, x1, z1, y, seed, 5); R.rect(6 if x0 < 20 else 37, 12, 7 if x0 < 20 else 38, 17) if z0 <= 14 <= z1 else None
        if bed: R.bed(bed, double=True)
        for k in big: R.kit(k)
        R.table('dark_oak', long=long); [R.kit(k) for k in extra]; R.walls(wall, 6); R.curtains(rug); R.rug('blue', 'yellow'); xm, zm = (x0+x1)//2, (z0+z1)//2; f.p(xm, y+4, zm, 'chain[axis=y]'); f.p(xm, y+3, zm, F_('chandelier')); return R
    for x0, x1, sd in ((1, 12, 0), (32, 43, 50)):   # vách ngăn, cầu thang
        for y in (1, 7): f.box(x0, y, 12, x1, y+4, 12, PLASTER2); f.box(x0, y, 17, x1, y+4, 17, PLASTER2); [f.door((x0+x1)//2, y, z, 'south' if z == 12 else 'north') for z in (12, 17)]
        sx = 1 if x0 < 20 else 38; f.box(sx, 6, 14, sx+5, 6, 15, 'air'); f.stairway(sx if x0 < 20 else 43, 1, 14, 'east' if x0 < 20 else 'west', 6, 'dark_oak', width=1, clear=4); f.stairway(sx if x0 < 20 else 43, 1, 15, 'east' if x0 < 20 else 'west', 6, 'dark_oak', width=1, clear=4); [f.p(x0+i, 11, z, 'lantern[hanging=true]') for i in (3, 9) for z in (14,)]; f.box(sx, 7, 13, sx+4, 7, 13, 'dark_oak_fence') if x0 < 20 else f.box(39, 7, 13, 43, 7, 13, 'dark_oak_fence'); f.box(sx, 7, 16, sx+4, 7, 16, 'dark_oak_fence') if x0 < 20 else f.box(39, 7, 16, 43, 7, 16, 'dark_oak_fence')
    suite(1, 12, 1, 4, 11, 601, ('study',), 'scribe', 'blue', ('scribe',), long=True); suite(1, 12, 1, 18, 26, 602, ('kitchen', 'baker'), 'kitchen', 'cream', ('tavern', 'store'), long=True); suite(1, 12, 7, 4, 11, 603, ('night',), 'night', 'plum', ('study',), 'blue'); suite(1, 12, 7, 18, 26, 604, ('books', 'scribe'), 'study', 'green', ('books',))
    suite(32, 43, 1, 4, 11, 605, ('hunter',), 'hunter', 'red', ('hunter',), long=True); suite(32, 43, 1, 18, 26, 606, ('study', 'books'), 'study', 'blue', ('scribe',), long=True); suite(32, 43, 7, 4, 11, 607, ('night',), 'night', 'red', ('night',), 'red'); suite(32, 43, 7, 18, 26, 608, ('night', 'child'), 'night', 'cream', ('books',), 'yellow')
    f.mark('regent', 22, 3, 26, 180); f.mark('steward', 18, 2, 25, 180); f.mark('throne_guard_l', 19, 1, 21, 180); f.mark('throne_guard_r', 25, 1, 21, 180); f.mark('cook', 7, 1, 20, 180); f.mark('palace_door', 22, 0, -8, 180); f.mark('palace_scribe', 37, 1, 21, 180)
    f.mark('hoi_dong', 35, 1, 10, 180); f.mark('hoi_dong_2', 40, 1, 10, 180); f.mark('hoi_dong_so', 38, 1, 5, 180); f.mark('hoang_gia', 37, 7, 10, 180)
def bathhouse_statue(w, x, z, face='south'):
    """Tượng người mang đèn trên bệ."""
    if w.dry: return
    y = w.ground(x, z)
    for a, b in disk(2): w.put(x+a, y+1, z+b, 'stone_brick_slab[type=bottom]' if (a, b) in set(rim(2)) else 'polished_andesite')
    for q, m in enumerate(('chiseled_stone_bricks', 'polished_andesite', 'smooth_quartz_slab[type=bottom]')): w.put(x, y+2+q, z, m)

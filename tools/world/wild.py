"""Chỗ nghỉ chân ngoài hoang dã của Aurelia: nhà lẻ, trại, tháp đổ, vỉa quặng và chỗ thú dữ hay lui tới. Không gắn với cốt truyện nào."""
import random, json
from scipy.ndimage import maximum_filter, minimum_filter, uniform_filter
from kit import *
from house import cottage, garden, path, tree, bush, scatter, cart
from regions import INDEX, T
from solbrook import vein
import gian
XAY = None      # cột đã có công trình, build.py đưa vào
_z = np.load(WORK+'/map.npz'); REGION, WALL = _z['region'], _z['wall']
LAND = ('solbrook', 'wheat', 'willow', 'maple', 'windhill', 'reedmarsh', 'whitestone')
LEVEL = dict(solbrook=1, wheat=3, willow=4, maple=5, windhill=6, reedmarsh=8, whitestone=9)
PICKED = []; PLAN = []
_NHO = {}
def nho(k, tinh):
    if k not in _NHO: _NHO[k] = tinh()
    return _NHO[k]
def spots(ids, n, rng, slope=5, road=(9, 60), river=9, apart=95, half=8):
    """Chọn n chỗ tương đối phẳng, khô, xa làng, cách đường một quãng vừa phải."""
    ids = (ids,) if isinstance(ids, str) else ids; base = np.isin(REGION, [INDEX[i] for i in ids]) & ~nho('wall', lambda: maximum_filter(WALL, 33))
    base &= (RIVER.a > river) & (ROADD.a > road[0]) & (ROADD.a < road[1]) & (HM.a > 65)
    if XAY is not None: base &= ~XAY
    for t in (t for t in T.values() if t[1] == 'aurelia'):
        x, z = map(int, gian.toi([t[3]])[0]); r = t[4]+50; base[max(0, z-r+HALF):z+r+HALF, max(0, x-r+HALF):x+r+HALF] = False
    k = 2*half+1; rough = nho(k, lambda: maximum_filter(HM.a, k)-minimum_filter(HM.a, k)); out = []
    for limit in range(slope, slope*4, 2):      # chỗ phẳng trước, thiếu thì nhận chỗ dốc hơn
        zz, xx = np.nonzero(base & (rough <= limit)); order = rng.permutation(len(zz))[:40000]
        for i in order:
            if len(out) == n: return out
            x, z = int(xx[i])-HALF, int(zz[i])-HALF
            if any(np.hypot(x-a, z-b) < apart for a, b in PICKED): continue
            PICKED.append((x, z)); out.append((x, z))
    print('  thiếu chỗ', ids, len(out), '/', n)
    return out
def loot(w, x, y, z, items, block='barrel[facing=up]'):
    w.put(x, y, z, block)
    if not w.dry: w.data[x, y, z] = '{Items:[%s]}' % ','.join('{Slot:%db,id:"%s",Count:%db}' % (4+i*3, a if ':' in a else 'vaeloria:'+a, n) for i, (a, n) in enumerate(items))
GOOD = (('tilda_bread', 2), ('apple_tart', 1), ('willow_tonic', 1), ('solbrook_iron', 2), ('hunter_stew', 1), ('maple_resin', 2), ('minecraft:torch', 8), ('minecraft:arrow', 9))
def prize(r, n=3): return r.sample(GOOD, n)
def camp(w, x, z, r):
    """Lều vải, bếp lửa, khúc gỗ ngồi."""
    y = w.natural(x-6, z-5, x+6, z+5)
    if w.dry: w.pad(x-5, z-4, x+5, z+4, y, 6, True); return
    y = w.ground(x, z)+1; c, c2 = r.choice([('brown', 'white'), ('green', 'white'), ('gray', 'light_gray'), ('white', 'light_gray')]); f = Frame(w, x, y, z, r.randrange(4))
    for i in range(-5, 6):
        for k in range(-4, 5):
            if (i/5.4)**2+(k/4.4)**2 < 1-.3*h(x+i, 1, z+k): f.p(i, -1, k, Patch(('coarse_dirt', 4), ('podzol', 2), ('dirt_path', 2), cell=3))
    for k in range(0, 5):     # lều chữ A, cửa nhìn ra bếp
        m = c if k % 2 == 0 else c2
        for s_ in (-1, 1): f.p(s_*2, 0, k, f'{m}_wool'); f.p(s_, 1, k, f'{m}_wool')
        f.p(0, 2, k, f'{m}_wool')
    f.box(-1, 0, 4, 1, 1, 4, f'{c}_wool'); f.box(-1, 0, 1, 1, 0, 3, 'air'); f.p(-1, 0, 2, f'{c2}_bed[facing=south,part=foot]'); f.p(-1, 0, 3, f'{c2}_bed[facing=south,part=head]'); f.p(1, 0, 3, 'lantern')
    f.p(0, 0, -2, 'campfire[lit=true,facing=north]'); [f.p(a, -1, b-2, 'cobblestone') for a in (-1, 0, 1) for b in (-1, 0, 1)]
    f.box(-2, 0, -4, 0, 0, -4, log('stripped_oak_log', 'x')); f.p(3, 0, -2, log('oak_log', 'z')); f.p(3, 0, -3, log('oak_log', 'z')); f.p(4, 0, 1, V('firewood', face='west')); f.p(-4, 0, -1, V('sack_pile', face='east'))
    loot(w, *f.pos(4, 0, 0), prize(r)); f.p(-4, 0, 1, 'spruce_fence'); f.p(-4, 1, 1, 'spruce_fence'); f.p(-4, 2, 1, 'lantern')
def lumber(w, x, z, r):
    """Bãi đốn gỗ: gốc cây, chồng gỗ, xe kéo, mái che."""
    if w.dry: w.pad(x-8, z-6, x+8, z+6, w.natural(x-9, z-7, x+9, z+7), 7, True); return
    y = w.ground(x, z)+1; f = Frame(w, x, y, z, r.randrange(4)); m = r.choice(['spruce', 'oak', 'birch'])
    for i in range(-8, 9):
        for k in range(-6, 7):
            if (i/8.4)**2+(k/6.4)**2 < 1-.3*h(x+i, 1, z+k): f.p(i, -1, k, Patch(('coarse_dirt', 3), ('podzol', 3), ('grass_block', 2), cell=3))
    for a, b in ((-7, -4), (-3, 5), (6, -5), (7, 3), (1, -6)): f.p(a, 0, b, log(m+'_log')); f.p(a+1, 0, b, f'{m}_slab[type=bottom]') if h(a, 0, b) < .4 else None
    for j, n in enumerate((4, 3, 2)):
        for i in range(n): f.box(-6, j, i-1+j//2, -3, j, i-1+j//2, log(m+'_log', 'x'))
    f.box(1, 0, 1, 5, 0, 4, 'air'); [f.box(a, 0, b, a, 2+(b == 4), b, log('stripped_'+m+'_log')) for a in (1, 5) for b in (1, 4)]
    for a in range(0, 7): f.p(a, 3, 0, f'{m}_stairs[facing=south,half=bottom]'); f.p(a, 3, 1, f'{m}_planks'); f.p(a, 4, 2, f'{m}_slab[type=bottom]'); f.p(a, 4, 3, f'{m}_slab[type=bottom]'); f.p(a, 4, 4, f'{m}_slab[type=top]'); f.p(a, 4, 5, f'{m}_slab[type=top]')
    f.p(2, 0, 4, 'crafting_table'); f.p(3, 0, 4, V('firewood')); f.p(4, 0, 4, 'grindstone[face=floor,facing=north]'); f.p(3, 3, 2, 'chain[axis=y]'); f.p(3, 2, 2, 'lantern[hanging=true]')
    loot(w, *f.pos(2, 0, 3), prize(r, 2)); cart(f, -1, 0, -4, log(m+'_log', 'x')); f.p(-1, 0, 2, 'campfire[lit=false,facing=north]')
def ruin(w, x, z, r):
    """Tháp canh đá đã đổ nửa trên, leo lên được."""
    if w.dry: w.pad(x-4, z-4, x+4, z+4, w.natural(x-5, z-5, x+5, z+5), 7, True); return
    y = w.ground(x, z)+1; M = Patch(('mossy_cobblestone', 3), ('cobblestone', 4), ('stone_bricks', 3), ('mossy_stone_bricks', 2), ('cracked_stone_bricks', 1), cell=3); a0 = r.random()*6.28; door = r.randrange(4); dx, dz = VEC[DIRS[door]]
    for i in range(-5, 6):
        for k in range(-5, 6):
            d = np.hypot(i, k); top = 5+5*(.5+.5*np.cos(np.arctan2(k, i)-a0))+1.5*h(x+i, 0, z+k)
            if d <= 4.6:
                for j in range(-4, 0): w.put(x+i, y+j, z+k, M)
            if 3.4 < d <= 4.6:
                for j in range(0, int(top)):
                    if not (j < 3 and i*dx+k*dz > 3 and abs(i*dz+k*dx) < 1.5) and not (j in (4, 5) and (i == 0 or k == 0)): w.put(x+i, y+j, z+k, M)
            elif d <= 3.4:
                w.put(x+i, y-1, z+k, Patch(('mossy_cobblestone', 2), ('gravel', 2), ('coarse_dirt', 2), ('stone_bricks', 3), cell=2))
                if top > 7.5: w.put(x+i, y+3, z+k, 'spruce_planks' if h(i, 3, k, x) > .12 else 'air')
            elif d < 5.5 and h(x+i, 5, z+k) < .08 and ROADD.a[z+k+HALF, x+i+HALF] > 6: g = w.ground(x+i, z+k)+1; w.put(x+i, g, z+k, r.choice(['mossy_cobblestone', 'cobblestone_slab[type=bottom]', 'mossy_stone_brick_stairs[facing=east,half=bottom]']))
    cx, cz = int(round(3*np.cos(a0))), int(round(3*np.sin(a0)))
    side = 'west' if abs(cx) >= abs(cz) and cx > 0 else 'east' if abs(cx) >= abs(cz) else 'north' if cz > 0 else 'south'; vx, vz = VEC[side]; lx, lz = -vx*3, -vz*3
    for j in range(0, 4): w.put(x+lx, y+j, z+lz, f'ladder[facing={side}]')
    loot(w, x+lx+(1 if vx == 0 else 0), y+4, z+lz+(1 if vz == 0 else 0), prize(r, 4), 'chest[facing=%s]' % side); w.put(x+lx-(1 if vx == 0 else 0), y+3, z+lz-(1 if vz == 0 else 0), 'spruce_planks'); w.put(x+lx+(1 if vx == 0 else 0), y+3, z+lz+(1 if vz == 0 else 0), 'spruce_planks')
    w.put(x, y, z, 'campfire[lit=false]'); bush(w, x+dx*-6, z+dz*-6, seed=x)
def shelter(w, x, z, r):
    """Mái nghỉ ven đường có ghế, giếng nước nhỏ và đèn."""
    if w.dry: w.pad(x-3, z-2, x+3, z+3, w.natural(x-4, z-3, x+4, z+4), 6); return
    f = Frame(w, x, w.ground(x, z)+1, z, r.randrange(4)); m = r.choice(['spruce', 'dark_oak', 'oak'])
    f.box(-3, -1, -2, 3, -1, 3, Patch(('cobblestone', 3), ('gravel', 2), ('stone_bricks', 2), cell=3)); [f.box(a, 0, b, a, 2, b, log(f'stripped_{m}_log')) for a in (-3, 3) for b in (0, 3)]
    f.box(-2, 0, 3, 2, 1, 3, f'{m}_fence'); f.gable(-3, 0, 3, 3, 3, ridge='x', over=1, mat=m, block=m+'_planks', trim='spruce', wall=m+'_planks')
    for a in (-2, -1, 1, 2): f.p(a, 0, 2, V('bench', m, 'north'))
    loot(w, *f.pos(0, 0, 2), prize(r, 2)); f.p(0, 2, 1, 'lantern[hanging=true]'); f.p(-2, 0, -1, 'water_cauldron[level=3]'); f.p(2, 0, -1, V('firewood'))
def homestead(w, x, z, r, i):
    """Nhà lẻ có vườn, mỗi nhà một nghề và một kiểu mái."""
    st = [dict(roof='spruce', wall=PLASTER2), dict(roof='brick', roofblock='bricks', trim='dark_oak', wall=OCHRE), dict(roof='dark_oak', wall=PLASTER, trim='spruce'), dict(roof='mangrove', wall=PLASTER2, trim='spruce'), dict(roof='deepslate_tile', roofblock='deepslate_tiles', wall=PLASTER, base=RUBBLE)][i % 5]
    rot = i % 4; f = Frame(w, x, None, z, rot, Style(**st)); cottage(f, W=(9, 8, 10, 9, 11)[i % 5], D=(8, 7, 8, 9, 8)[i % 5], floors=1+(i % 3 > 0), trade=('hunter', 'beekeeper', 'weaver', 'fisher', 'healer', 'study')[i % 6], seed=700+i, ridge='xz'[i % 2], steep=i % 2 == 1, chimney=('east', 'south', 'west')[i % 3] if i % 2 == 0 else 'south', porch=i % 3 == 0, family=1+i % 3)
    if w.dry: a, b = f.T(12, 1), f.T(20, 8); w.pad(*a, *b, w.natural(*a, *b), 5); return
    a, b = f.T(12, 1), f.T(20, 8); garden(Frame(w, min(a[0], b[0]), 0, min(a[1], b[1])), 0, 0, abs(a[0]-b[0]), abs(a[1]-b[1]), gate=(0, 3), seed=i)
def resin(w, x, z, r):
    if w.dry: return
    y = w.ground(x, z)+1
    for a, b, n in ((0, 0, 5), (3, 1, 3), (-2, 3, 4)):
        g = w.ground(x+a, z+b)+1
        for j in range(-1, n): w.put(x+a, g+j, z+b, 'vaeloria:resin_vein[ready=true]' if j in (1, 2 if n > 4 else 9) else 'oak_log[axis=y]')
        for d in DIRS:
            if h(x+a, 0, z+b, DIRS.index(d)) < .6: dx, dz = VEC[d]; w.put(x+a+dx, w.ground(x+a+dx, z+b+dz)+1, z+b+dz, f'oak_wood[axis={"x" if dx else "z"}]')
def pale(w, x, z, r):
    if w.dry: return
    R = Patch(('calcite', 4), ('diorite', 2), ('andesite', 1), cell=3); n = 0
    for i in range(-5, 6):
        for k in range(-4, 5):
            d = (i/5)**2+(k/4)**2; g = w.ground(x+i, z+k); top = int(4*(1-d)+1.5*h(x+i, 3, z+k)) if d < 1 else 0
            for y in range(g, g+top+1): w.put(x+i, y, z+k, R)
            if .55 < d < 1 and top and h(i, 9, k, x) < .3 and n < 5: w.put(x+i, g+top, z+k, 'vaeloria:whitestone_vein[ready=true]'); n += 1
def mo_dau():
    """Các chỗ đã có chủ: mọi nơi chọn sau phải tránh xa."""
    import diadanh; PICKED[:] = [(868, -238), (1084, 446), (1000, 290), (1000, 322), (842, -668), (795, -283)]+[v for v in vars(diadanh).values() if isinstance(v, tuple) and len(v) == 2 and all(isinstance(q, int) for q in v)]; PICKED[:] = [(round(a), round(b)) for a, b in gian.toi(PICKED)]
def layout(w):
    A = {}
    if w.dry:
        PLAN.clear(); g = np.random.default_rng(77)
        for i, (x, z) in enumerate(spots(LAND, 18, g, 3, (9, 28), half=5, apart=140)): PLAN.append(('shelter', x, z, i))
        for i, (x, z) in enumerate(spots(LAND, 20, g, 4, (16, 95), half=10, apart=145)): PLAN.append(('home', x, z, i))
        for k, ids, n, sl, rd in (('lumber', ('maple', 'windhill'), 7, 4, (16, 999)), ('lumber', ('solbrook', 'wheat'), 7, 4, (16, 200)), ('resin', 'maple', 14, 7, (14, 999)), ('pale', 'whitestone', 11, 7, (16, 999)), ('iron', ('solbrook', 'wheat', 'windhill', 'willow'), 18, 7, (16, 400)),
                                  ('camp', LAND, 25, 3, (20, 300)), ('ruin', LAND, 20, 5, (25, 500))):
            for x, z in spots(ids, n, g, sl, rd, apart=64): PLAN.append((k, x, z, sum(p[0] == k for p in PLAN)))
        for i, (x, z) in enumerate(spots('maple', 5, g, 8, (40, 999), 9, 70, 9)): PLAN.append(('mob:maple:stag', x, z, i))
        for rid, n, mobs in (('solbrook', 16, 'boar'), ('wheat', 14, 'boar'), ('willow', 14, 'crawler'), ('maple', 14, 'wolf'), ('windhill', 11, 'boar'), ('reedmarsh', 16, 'crawler'), ('whitestone', 14, 'boar')):
            for i, (x, z) in enumerate(spots(rid, n, g, 8, (18, 999), 4, 56, 4)): PLAN.append(('mob:'+rid+':'+mobs, x, z, i))
    for k, x, z, i in PLAN:
        r = random.Random(x*31+z)
        if k.startswith('mob:'):
            _, rid, m = k.split(':'); A[f'enc_{rid}_{m}_{i}'] = [x+.5, w.ground(x, z)+1, z+.5, 0]; continue
        dict(home=lambda: homestead(w, x, z, r, i), shelter=lambda: shelter(w, x, z, r), camp=lambda: camp(w, x, z, r), lumber=lambda: lumber(w, x, z, r), ruin=lambda: ruin(w, x, z, r), iron=lambda: vein(w, x, z) if not w.dry else None, resin=lambda: resin(w, x, z, r), pale=lambda: pale(w, x, z, r))[k]()
        A[f'wild_{k}_{i}'] = [x+.5, w.ground(x, z)+1, z+.5, 0]
    return A

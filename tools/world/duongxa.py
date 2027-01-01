"""Chỗ dừng dọc đường cái Aurelia: tiền đồn, quán nghỉ, bãi săn và Pháo Đài Gió Mòn giữ đường lên Đèo Cát.
Chạy ở tọa độ chung sau khi các cụm đã xong; chỗ đặt tự tìm theo đường trong .work/roads.json nên đổi cỡ map không phải sửa tay."""
import random
from scipy.ndimage import maximum_filter, minimum_filter
from kinhdo import *
import wild
ROAD = [np.array(p) for *_, p in json.load(open(WORK+'/roads.json'))]
NHO = {}
def doc_duong(i, t):
    """Điểm ở phần t (0..1) chiều dài đường thứ i và hướng đường tại đó."""
    p = ROAD[i]; d = np.r_[0, np.cumsum(np.hypot(*np.diff(p, axis=0).T))]; s = t*d[-1]; k = min(len(p)-2, int(np.searchsorted(d, s, 'right'))-1); u = (s-d[k])/max(1e-6, d[k+1]-d[k]); v = p[k+1]-p[k]
    return p[k]+v*u, v/max(1e-6, np.hypot(*v))
def cho(ten, i, t, half, near=(10, 34), tim=70):
    """Chỗ phẳng nhất nhìn ra đường trong vòng tim khối quanh điểm đã chọn. Trả về tâm và hướng mặt tiền."""
    if ten in NHO: return NHO[ten]
    (px, pz), _ = doc_duong(i, t); px, pz = int(px), int(pz); R = tim+half; s = (slice(pz-R+HALF, pz+R+1+HALF), slice(px-R+HALF, px+R+1+HALF)); H = HM.a[s].astype(int); k = 2*half+1
    ro = maximum_filter(H, k)-minimum_filter(H, k); dr = ROADD.a[s].astype(float); tot = ro+.05*np.hypot(*np.mgrid[-R:R+1, -R:R+1]); ok = (dr > half+near[0]-6) & (dr < half+near[1]) & (RIVER.a[s] > half+4) & (H > 65)
    if wild.XAY is not None: ok &= ~maximum_filter(wild.XAY[s], k)
    for a, b in wild.PICKED: ok[max(0, b-pz+R-half-14):max(0, b-pz+R+half+15), max(0, a-px+R-half-14):max(0, a-px+R+half+15)] = False
    tot = np.where(ok, tot, 999); z, x = np.unravel_index(np.argmin(tot), tot.shape); assert tot[z, x] < 900, ('không có chỗ cho', ten)
    x, z = x-R+px, z-R+pz; q = min((p for p in ROAD[i]), key=lambda p: math.dist(p, (x, z))); mat = max(DIRS, key=lambda d: VEC[d][0]*(q[0]-x)+VEC[d][1]*(q[1]-z)); x, z = int(x), int(z); NHO[ten] = (x, z, mat, (int(q[0]), int(q[1]))); wild.PICKED.append((x, z)); print('  ', ten, (x, z), mat, 'chênh', ro[z-pz+R, x-px+R]); return NHO[ten]
def khung(w, x, z, mat, W, D, y=None): return Town(w, 'dx').frame(x, z, mat, W) if y is None else Frame(w, *{'north': (x-W//2, y, z), 'south': (x+W//2, y, z), 'east': (x, y, z-W//2), 'west': (x, y, z+W//2)}[mat], DIRS.index(mat))
def nen(w, ten, cx, cz, r, bl=8):
    if w.dry: w.sites[ten] = y = w.natural(cx-r+2, cz-r+2, cx+r-2, cz+r-2); w.pad(cx-r, cz-r, cx+r, cz+r, y, bl, True)
    return w.sites[ten]
GO = Patch(('spruce_log[axis=y]', 5), ('stripped_spruce_log[axis=y]', 1), ('dark_oak_log[axis=y]', 1), cell=2)
NENDAT = Patch(('coarse_dirt', 5), ('dirt_path', 3), ('grass_block', 2), ('gravel', 1), cell=4)
def tien_don(w, ten, i, t):
    """Tiền đồn: vòng cọc gỗ, chòi canh có lửa hiệu, lều lính, bếp. Lửa hiệu cháy khi người chơi đã thắp."""
    x, z, mat, q = cho(ten, i, t, 11); G = nen(w, ten, x, z, 12); path(w, [(x, z), q], 3, PATH)
    if w.dry: return {}
    f = Frame(w, x, G+1, z, DIRS.index(mat)); A = {}
    for a, b in disk(10.4):
        d = math.hypot(a, b); f.p(a, -1, b, NENDAT) if h(x+a, 2, z+b) < .9 else None
        if d > 9.3:
            if b < 0 and abs(a) < 2: continue
            hh = 3+(h(x+a, 0, z+b) < .5); f.box(a, -2, b, a, hh-1, b, GO); f.p(a, hh, b, 'spruce_fence') if h(a, 3, b) < .4 else None
    for a in (-2, 2): f.box(a, 0, -10, a, 4, -10, 'stripped_spruce_log[axis=y]'); banner(f, a, 3, -11, 'north'); f.p(a, 5, -10, 'lantern[hanging=false]')
    f.box(-2, 5, -10, 2, 5, -10, log('stripped_spruce_log', 'x')); [f.p(a, 5, -10, log('stripped_spruce_log', 'x')) for a in (-1, 0, 1)]
    # chòi canh bốn chân, sàn ở trên, lửa hiệu trên chậu đá
    for a, b in ((3, 2), (7, 2), (3, 6), (7, 6)): f.box(a, -1, b, a, 7, b, log('stripped_spruce_log'))
    f.box(2, 7, 1, 8, 7, 7, 'spruce_planks'); f.ring(2, 8, 1, 8, 8, 7, 'spruce_fence'); f.box(3, 3, 2, 7, 3, 2, 'spruce_fence'); f.box(3, 5, 6, 7, 5, 6, 'spruce_fence'); f.box(3, 0, 4, 3, 7, 4, 'spruce_planks'); f.box(2, 0, 4, 2, 7, 4, 'ladder[facing=west]'); f.p(2, 8, 4, 'air')
    f.box(5, 8, 4, 6, 8, 5, 'stone_bricks'); [f.sw('lua_'+ten, 'lua_'+ten, a, 9, b, 'campfire[lit=false,facing=north]', 'campfire[lit=true,facing=north,signal_fire=true]') for a in (5, 6) for b in (4, 5)]; f.p(3, 8, 6, F_('weapon_rack', 'north')); f.p(7, 8, 2, F_('keg', 'south'))
    # lều, bếp, chỗ ngồi
    for k in range(5):
        for s_ in (-1, 1): f.p(-5+s_*2, 0, 3+k, ('blue' if k % 2 else 'white')+'_wool'); f.p(-5+s_, 1, 3+k, ('blue' if k % 2 else 'white')+'_wool')
        f.p(-5, 2, 3+k, ('blue' if k % 2 else 'white')+'_wool')
    f.box(-6, 0, 7, -4, 1, 7, 'white_wool'); f.bed(-6, 0, 5, 'south', 'light_gray'); f.bed(-4, 0, 5, 'south', 'light_gray'); f.p(-5, 0, 6, 'barrel[facing=up]')
    f.p(0, 0, -2, 'campfire[lit=true,facing=north]'); f.p(0, 1, -2, 'air'); [f.p(a, 0, b, V('bench', 'spruce', d)) for a, b, d in ((-2, -2, 'east'), (2, -2, 'west'), (0, 0, 'north'))]; f.p(-7, 0, -3, F_('training_dummy', 'east')); f.p(-7, 0, 0, F_('weapon_rack', 'east')); f.p(7, 0, -4, 'hay_block[axis=x]'); f.p(7, 0, -3, F_('trough', 'west')); f.p(6, 0, -5, F_('sack_flour'))
    wild.loot(w, *f.pos(5, 0, 5), wild.prize(random.Random(x+z), 3))
    for n, a, y, b, yw in (('linh', 1, 0, -8, 180), ('', 0, 0, -5, 180), ('truong', -1, 0, 1, 180), ('lua', 4, 8, 3, 0)): f.mark(ten+('_'+n if n else ''), a, y, b, yw)
    return f.anchors
def quan_nghi(w, ten, i, t, so):
    """Quán nghỉ giữa đường: nhà trọ hai tầng, mái che ngựa, giếng. Có phòng, có đồ ăn, có tin đồn."""
    x, z, mat, q = cho(ten, i, t, 13); f = khung(w, x, z, mat, 16, 12); sb.inn(f); A = {f'{ten}_{k}': v for k, v in f.anchors.items()}
    p = f.T(8, -4); path(w, [p, q], 3, PATH); g = f.T(22, 4)
    if w.dry: w.pad(*f.T(18, -1), *f.T(27, 9), f.y-1, 6); return A
    s_ = Frame(w, *((lambda a: (a[0], f.y, a[1]))(f.T(18, 0))), f.r); s_.s = Style(roof='spruce', trim='spruce')
    for a in (0, 4, 8):
        for b in (0, 6): s_.box(a, 0, b, a, 3, b, log('stripped_spruce_log'))
    s_.box(0, -1, 0, 8, -1, 6, PATH); s_.gable(0, 0, 8, 6, 4, ridge='x', over=1, ends=(False, False)); s_.box(0, 0, 6, 8, 2, 6, 'spruce_planks'); [s_.p(a, 0, 5, k) for a, k in ((1, F_('trough')), (2, 'hay_block[axis=x]'), (5, F_('trough')), (6, 'hay_block[axis=x]'), (7, F_('saddle_stand', 'west')))]; s_.p(4, 3, 3, 'lantern[hanging=true]') if s_.g(4, 4, 3) != 'air' else None; s_.mark(ten+'_ngua', 3, 0, 3, 180); s_.mark(ten+'_xe', 4, 0, -2, 180)
    A.update(s_.anchors); A[ten] = pt(w, *p); A[ten+'_cho'] = pt(w, *f.T(4, -4)); lamps(w, [f.T(12, -4), f.T(1, -5)], 'spruce'); return A
def bai_san(w, ten, i, t):
    """Bãi săn: chòi rình trên cao, giá treo da, đống xương. Thú dữ hay về nên thợ săn mới dựng chòi ở đây."""
    x, z, mat, q = cho(ten, i, t, 8, (26, 90), 110); G = nen(w, ten, x, z, 8, 7)
    if w.dry: return {}
    f = Frame(w, x, G+1, z, DIRS.index(mat))
    for a, b in disk(7): (f.p(a, -1, b, Patch(('coarse_dirt', 4), ('podzol', 3), ('rooted_dirt', 1), ('grass_block', 2), cell=3)) if h(a, 5, b, x) < .8 else None)
    for a, b in ((2, 2), (5, 2), (2, 5), (5, 5)): f.box(a, -1, b, a, 5, b, log('stripped_dark_oak_log'))
    f.box(1, 5, 1, 6, 5, 6, 'dark_oak_planks'); f.ring(1, 6, 1, 6, 6, 6, 'dark_oak_fence'); f.box(1, 6, 3, 1, 6, 4, 'air'); f.box(2, 0, 3, 2, 5, 3, 'dark_oak_planks'); f.box(1, 0, 3, 1, 5, 3, 'ladder[facing=west]'); f.box(2, 9, 2, 5, 9, 5, 'dark_oak_slab[type=bottom]'); [f.box(a, 6, b, a, 8, b, 'dark_oak_fence') for a, b in ((2, 2), (5, 2), (2, 5), (5, 5))]
    wild.loot(w, *f.pos(4, 6, 5), (('hunter_stew', 1), ('maple_resin', 2), ('minecraft:arrow', 12)))
    f.box(-5, 0, -3, -5, 2, -3, 'dark_oak_fence'); f.box(-1, 0, -3, -1, 2, -3, 'dark_oak_fence'); f.box(-5, 3, -3, -1, 3, -3, log('stripped_dark_oak_log', 'x'))
    for a, k in ((-4, 'brown_carpet'), (-2, 'light_gray_carpet')): f.p(a, 1, -3, 'chain[axis=y]'); f.p(a, 2, -3, 'chain[axis=y]'); f.p(a, 0, -3, k)
    f.p(-4, 0, 3, 'campfire[lit=false,facing=north]'); [f.p(a, 0, b, 'bone_block[axis=x]') for a, b in ((-6, 1), (4, -5))]; f.p(-2, 0, 5, log('dark_oak_log', 'x')); f.p(-3, 0, 5, log('dark_oak_log', 'x')); f.mark(ten, 0, 0, 0, 180); f.mark('enc_'+ten, -2, 0, -1, 0); return f.anchors
def phao_dai(w, ten, i, t):
    """Pháo Đài Gió Mòn: giữ đường lên Đèo Cát. Tường vuông bốn tháp, nhà chỉ huy, chuồng ngựa, máy bắn đá đã hỏng. 41 x 41."""
    x, z, mat, q = cho(ten, i, t, 24, (4, 60), 150); R = 20
    if w.dry: w.sites[ten] = y = w.natural(x-R+4, z-R+4, x+R-4, z+R-4); w.pad(x-R-3, z-R-3, x+R+3, z+R+3, y, 12)
    G = w.sites[ten]; W_ = Patch(('stone_bricks', 5), ('andesite', 2), ('cracked_stone_bricks', 1.5), ('mossy_stone_bricks', 1), ('calcite', 1), cell=4); f = Frame(w, x, G+1, z, DIRS.index(mat), STN()); path(w, [f.T(0, -R-2), q], 4, PATH)
    if w.dry: return {}
    for a in range(-R, R+1):
        for b in range(-R, R+1): f.p(a, -1, b, Patch(('coarse_dirt', 3), ('gravel', 2), ('dirt_path', 3), ('stone_bricks', 2), cell=5)) if max(abs(a), abs(b)) < R-1 else None
    for k in range(-R, R+1):      # tường dày ba, mặt đi trên cao, lỗ châu mai
        for a, b, ou in ((k, -R, (0, -1)), (k, R, (0, 1)), (-R, k, (-1, 0)), (R, k, (1, 0))):
            for d_ in range(3):
                A_, B_ = a-ou[0]*d_, b-ou[1]*d_
                if b == -R and ou == (0, -1) and abs(k) <= 2: [f.p(A_, y, B_, 'air' if y < 5 else W_) for y in range(0, 7)]; f.p(A_, -1, B_, PAVE)
                else: f.box(A_, -3, B_, A_, 6, B_, W_)
                f.p(A_, 7, B_, 'polished_andesite' if d_ else W_); f.p(A_, 8, B_, (W_ if d_ == 0 else 'stone_brick_wall' if d_ == 2 and abs(k) < R-2 and k % 2 == 0 else 'air')); (f.p(A_, 9, B_, W_) if d_ == 0 and k % 3 else None)
    for a, b in ((-R+1, -R+1), (R-1, -R+1), (-R+1, R-1), (R-1, R-1)): round_tower(f, a, b, 4, 13, W_, W_, 'crown', (7,), h=8); s1 = 1 if a < 0 else -1; s2 = 1 if b < 0 else -1; f.box(a+s1*3, 8, b, a+s1*4, 9, b, 'air'); f.box(a, 8, b+s2*3, a, 9, b+s2*4, 'air')
    f.box(-2, 4, -R+1, 2, 4, -R+1, 'iron_bars'); [f.p(a, 4, -R-1, F_('wall_candle', 'north')) for a in (-4, 4)]; banner(f, -3, 5, -R-1, 'north'); banner(f, 3, 5, -R-1, 'north')
    for i_ in range(8): f.box(-R+3, 0, -6+i_, -R+4, i_-1, -6+i_, W_) if i_ else None; [f.p(a, i_, -6+i_, stairs('stone_brick', 'south')) for a in (-R+3, -R+4)]; f.box(-R+3, i_+1, -6+i_, -R+4, i_+3, -6+i_, 'air')
    f.box(-R+3, 7, 2, -R+4, 7, 4, 'polished_andesite')
    # nhà chỉ huy
    g = Frame(w, *((lambda a: (a[0], G+1, a[1]))(f.T(-9, 5))), f.r, STN()); barracks(g); A = {f'pd_{k}': v for k, v in g.anchors.items()}
    # mái che, chuồng, lò, máy bắn đá
    for a in (8, 12, 16): [f.box(a, 0, b, a, 3, b, log('stripped_spruce_log')) for b in (-8, -2)]
    f.s = Style(roof='spruce', trim='spruce'); f.gable(8, -8, 16, -2, 4, ridge='x', over=1, ends=(False, False)); f.p(9, 0, -3, F_('trough')); f.p(10, 0, -3, 'hay_block[axis=x]'); f.p(13, 0, -3, F_('trough')); f.p(15, 0, -4, F_('saddle_stand', 'west')); f.p(12, 3, -5, 'lantern[hanging=true]') if f.g(12, 4, -5) != 'air' else None
    f.p(-10, 0, -11, 'anvil[facing=east]'); f.p(-12, 0, -11, 'blast_furnace[facing=south,lit=true]'); f.p(-11, 0, -12, F_('crate_coal')); f.p(-8, 0, -12, F_('weapon_rack', 'south')); f.p(-7, 0, -12, F_('weapon_rack', 'south'))
    f.box(9, 0, 9, 13, 0, 9, log('dark_oak_log', 'x')); f.box(9, 0, 12, 13, 0, 12, log('dark_oak_log', 'x')); f.box(11, 0, 10, 11, 2, 10, log('dark_oak_log')); f.box(11, 0, 11, 11, 2, 11, log('dark_oak_log')); f.box(8, 3, 10, 15, 3, 10, log('stripped_dark_oak_log', 'x')); f.p(8, 2, 10, 'polished_andesite'); f.p(16, 0, 11, 'polished_andesite'); f.p(16, 0, 12, 'andesite'); f.p(16, 1, 12, 'andesite')
    well_ = f.T(3, -6); f.ring(2, 0, -7, 4, 0, -5, W_); f.p(3, 0, -6, 'water'); f.p(3, -1, -6, W_); [f.box(a, 1, -6, a, 2, -6, 'spruce_fence') for a in (2, 4)]; f.box(2, 3, -6, 4, 3, -6, 'spruce_slab[type=bottom]')
    f.p(0, 0, -12, 'campfire[lit=true,facing=north]'); f.p(-2, 0, -12, V('bench', 'dark_oak', 'east')); f.p(2, 0, -12, V('bench', 'dark_oak', 'west')); f.box(-1, 8, -R+1, 1, 8, -R+1, 'stone_bricks'); [f.sw('lua_'+ten, 'lua_'+ten, a, 9, -R+1, 'campfire[lit=false,facing=north]', 'campfire[lit=true,facing=north,signal_fire=true]') for a in (-1, 0, 1)]
    for n, a, y, b, yw in ((ten, 0, 0, -15, 180), (ten+'_linh1', -3, 0, -R-3, 180), (ten+'_linh2', 3, 0, -R-3, 180), (ten+'_lua', 0, 8, -R+2, 180), (ten+'_san', 4, 0, 0, 180), (ten+'_bep', 0, 0, -10, 0), (ten+'_may', 11, 0, 7, 180), (ten+'_xe', 6, 0, -R-4, 180)): f.mark(n, a, y, b, yw)
    A.update(f.anchors); return A
def layout(w):
    A = {}
    if w.dry: NHO.clear()
    for r in (phao_dai(w, 'phao_dai', 17, .62), quan_nghi(w, 'qn_1', 2, .5, 1), quan_nghi(w, 'qn_2', 3, .42, 2), tien_don(w, 'td_1', 3, .72), tien_don(w, 'td_2', 14, .7), tien_don(w, 'td_3', 1, .22), tien_don(w, 'td_4', 23, .6),
              bai_san(w, 'san_1', 0, .5), bai_san(w, 'san_2', 3, .2), bai_san(w, 'san_3', 23, .35), bai_san(w, 'san_4', 1, .42)): A.update(r)
    return A

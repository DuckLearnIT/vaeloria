"""Đồng Vàng, Bến Liễu, Bạch Thành và đường cái Aurelia."""
from halls import *
class Town:
    """Ghi điểm mốc của một khu dân cư, xếp nhà theo mặt tiền và tự tránh chồng lấn."""
    def __init__(s, w, key): s.w, s.key, s.A = w, key, {}; s.busy = w.__dict__.setdefault('busy', {})
    def add(s, f, name=None):
        for a, v in f.anchors.items(): k = f'{name}_{a}' if a in ('door', 'inside', 'stall') or a.startswith('bed') else a if a not in s.A and not a.startswith('inn') and a not in ('market', 'shrine', 'shrine_keeper') else f'{a}_{s.key}'; s.A[k if not k.endswith('_'+s.key+'_'+s.key) else k[:-len(s.key)-1]] = v
    def frame(s, cx, cz, face, W, style=None):
        x, z, r = dict(north=(cx-W//2, cz, 0), south=(cx+W//2, cz, 2), east=(cx, cz-W//2, 1), west=(cx, cz+W//2, 3))[face]; return Frame(s.w, x, None, z, r, style)
    def put(s, name, fn, cx, cz, face, W, **k): f = s.frame(cx, cz, face, W); fn(f, **k); s.add(f, name); return f
    def home(s, name, cx, cz, face, style, W=9, **k): f = s.frame(cx, cz, face, W, style); cottage(f, W=W, **k); s.add(f, name); return f
    def free(s, x0, z0, x1, z1): return not any(a <= x1 and b <= z1 and c >= x0 and d >= z0 for a, b, c, d, *_ in s.w.pads)
    def street(s, tag, pts, styles, trades, seed=0, gap=2, setback=4, both=True, width=4, limit=99, ok=None, sizes=((9, 8), (8, 8), (10, 8), (9, 7))):
        """Tự xếp nhà hai bên phố. Danh sách nhà chốt ở lượt đo đất, lượt dựng dùng lại."""
        path(s.w, pts, width, PAVE if s.key == 'bachthanh' else PATH); key = (s.key, tag); r = random.Random(seed)
        if s.w.dry:
            lots = []; L = []
            for a, b in zip(pts, pts[1:]): n = int(math.dist(a, b)); L += [(a[0]+(b[0]-a[0])*i/n, a[1]+(b[1]-a[1])*i/n, (b[0]-a[0])/n, (b[1]-a[1])/n) for i in range(n)]
            s.w.busy.setdefault('street', []).extend((x, z, width/2+1) for x, z, *_ in L)
            for x, z, dx, dz in L:
                for side in ((1, -1) if both else (1,)):
                    if len(lots) >= limit: break
                    nx, nz = -dz*side, dx*side; W, D = r.choice(sizes); face = out(-nx, -nz); vx, vz = VEC[face]; cx, cz = round(x+nx*(width/2+setback)), round(z+nz*(width/2+setback)); hw = W//2+1
                    x0, x1, z0, z1 = (cx-hw, cx+hw, min(cz, cz-vz*D), max(cz, cz-vz*D)) if vz else (min(cx, cx-vx*D), max(cx, cx-vx*D), cz-hw, cz+hw)
                    if not s.free(x0-gap, z0-gap, x1+gap, z1+gap) or any(x0-r_ < a < x1+r_ and z0-r_ < b < z1+r_ for a, b, r_ in s.w.busy['street']) or min(RIVER[z_+HALF, x_+HALF] for x_ in (x0, x1) for z_ in (z0, z1)) < 5 or (ok and not ok(cx, cz)): continue
                    if s.w.natural(x0, z0, x1, z1) < 66 or np.ptp(HM[z0+HALF:z1+HALF, x0+HALF:x1+HALF]) > 7: continue
                    i = len(lots); lots.append((f'{tag}{i+1}', cx, cz, face, i % len(styles), W, D, trades[i % len(trades)], r.randint(1, 9999), r.random())); s.home(*lots[-1][:4], styles[i % len(styles)], W, **s.look(lots[-1]))
            s.busy[key] = lots
        else: [s.home(*l[:4], styles[l[4]], l[5], **s.look(l)) for l in s.busy[key]]
        return len(s.busy[key])
    def look(s, l): _, _, _, _, _, W, D, tr, sd, u = l; return dict(D=D, trade=tr, seed=sd, ridge='z' if W < 9 or u < .35 else 'x', steep=u < .5, jetty=.3 < u < .75, chimney=('east', 'west')[sd % 2], porch=u > .85, floors=1 if u > .85 else 2, family=1+sd % 4)
def lamps(w, pts, m='spruce'):
    if w.dry: return
    for x, z in pts:
        if (x, w.ground(x, z)+1, z) not in w.b and w.ground(x, z) >= 63: Frame(w, 0, 0, 0).lamppost(x, z, 3, m)
def green(w, t, cx, cz, R, seed, trees_=(), dens=.2):
    if w.dry: return
    for i, (x, z, k, hh) in enumerate(trees_): tree(w, x, z, k, hh, 3, seed+i)
    scatter(w, cx-R, cz-R, cx+R, cz+R, dens, seed=seed, ok=lambda x, z: (x-cx)**2+(z-cz)**2 < R*R)
def plaza(w, cx, cz, r, mat=PLAZA, band='polished_andesite'):
    if w.dry: w.pad(cx-r, cz-r, cx+r, cz+r, w.natural(cx-r+3, cz-r+3, cx+r-3, cz+r-3), 8, True); w.busy.setdefault('street', []).append((cx, cz, r)); return
    G = w.ground(cx, cz)
    for a, b in disk(r+.4): d = math.hypot(a, b); w.put(cx+a, G, cz+b, band if int(d) in (r-1, r//2) else mat)

def dongvang(w):
    """Làng nông nghiệp: mái rơm, tường vàng đất, cối xay gió trên gò và ruộng lúa quanh làng."""
    t = Town(w, 'dongvang'); S1 = OAKY(wall=OCHRE, trim='spruce', post='stripped_oak_log', **THATCH); S2 = OAKY(wall=PLASTER, trim='dark_oak', post='stripped_spruce_log', beam='spruce_log', **THATCH); S3 = OAKY(wall=OCHRE, trim='dark_oak', roof='spruce', post='stripped_spruce_log', beam='spruce_log')
    plaza(w, 787, -342, 10); t.put('hoilua', open_market, 787, -356, 'south', 15)
    t.put('coixay', windmill, 822, -366, 'south', 11); [t.put(f'coi{i}', windmill, x, z, d, 11, turning=q) for i, (x, z, d, q) in enumerate(((696, -340, 'east', 'coi_quay'), (846, -396, 'south', True), (764, -262, 'north', 'coi_quay'), (872, -308, 'west', 'thoc_xong')))]; t.put('kho', barn, 762, -352, 'east', 13)
    f = t.home('quan', 806, -346, 'west', S3, W=11, D=9, trade='kitchen', seed=811, ridge='x', jetty=True, chimney='east', family=3); f.sign(f.mid-1, 3, -1, 'north', ['Quán', 'Bông Lúa', '', ''], 'oak', True)
    t.home('truong', 772, -366, 'south', S2, W=11, D=8, trade='study', seed=812, ridge='x', jetty=True, chimney='west', family=2); t.home('nd1', 776, -326, 'north', S1, W=9, D=8, trade='miller', seed=813, ridge='x', chimney='east', family=4); t.home('nd2', 767, -334, 'east', S2, W=9, D=8, trade='weaver', seed=814, ridge='z', steep=True, chimney='west', family=3)
    t.home('nd3', 746, -326, 'east', S1, W=9, D=8, floors=1, trade='beekeeper', seed=815, ridge='x', chimney='west', porch=True, family=2); t.home('nd4', 806, -330, 'west', S1, W=9, D=8, trade='baker', seed=816, ridge='z', steep=True, chimney='east', family=2); t.home('nd5', 830, -340, 'west', S2, W=9, D=8, floors=1, trade='mason', seed=817, ridge='x', chimney='east', porch=True)
    t.home('nd6', 800, -374, 'south', S3, W=9, D=8, trade='hunter', seed=818, ridge='x', chimney='west', family=2); t.home('nd8', 796, -300, 'north', S2, W=9, D=8, trade='weaver', seed=820, ridge='x', chimney='west', family=3)
    fr = Frame(w, 741, None, -352, 0); fr.s = OAKY(); shrine_at(w, t, 748, -370)
    for p, wd in (([(792, -332), (796, -322), (806, -311), (820, -304)], 4), ([(787, -350), (787, -346)], 4), ([(777, -346), (766, -344), (757, -334), (752, -326)], 3), ([(780, -350), (776, -360), (772, -363)], 3), ([(796, -350), (806, -358), (818, -363), (822, -363)], 3), ([(802, -360), (800, -370)], 3), ([(797, -340), (803, -338), (812, -336), (826, -340)], 3), ([(783, -332), (776, -329)], 3), ([(776, -363), (762, -366), (752, -364)], 3), ([(802, -306), (796, -303)], 3)): path(w, p, wd)
    for i, (a, b, c, d, cr) in enumerate(((708, -352, 736, -322, 'wheat[age=7]'), (708, -384, 738, -358, 'wheat[age=7]'), (764, -406, 794, -386, 'wheat[age=7]'), (800, -404, 830, -386, 'wheat[age=6]'), (842, -378, 866, -350, 'wheat[age=7]'), (842, -342, 864, -316, 'potatoes[age=7]'), (752, -300, 782, -278, 'wheat[age=7]'), (806, -292, 838, -270, 'wheat[age=7]'), (720, -314, 746, -292, 'carrots[age=7]'))): field(w, a, b, c, d, cr, i)
    if not w.dry: garden(Frame(w, 752, 0, -314), 0, 0, 10, 8, gate=(5, 0), seed=31); garden(Frame(w, 836, 0, -356), 0, 0, 9, 8, gate=(0, 4), seed=32); [Frame(w, 756+i*3, 0, -318).p(0, w.ground(756+i*3, -318)+1, 0, F_('skep', 'south')) for i in range(4)]; fr = Frame(w, 778, 0, -336); fr = Frame(w, 795, 0, -345, 3); sb.stall(fr, 'orange', ('hay_block[axis=x]', 'pumpkin')); sb.well(Frame(w, 780, w.ground(780, -338), -338, 0))
    lamps(w, ((776, -350), (798, -334), (794, -326), (769, -341), (758, -330), (808, -361), (818, -336), (764, -363)), 'oak'); green(w, t, 787, -340, 66, 41, ((770, -374, 'oak', 9), (814, -350, 'oak', 8), (756, -340, 'oak', 6), (790, -316, 'birch', 8), (840, -330, 'oak', 9), (738, -340, 'oak', 8), (812, -380, 'birch', 8), (784, -378, 'oak', 6)))
    retain(w, 720, -400, 860, -280); t.A['dv_plaza'] = pt(w, 783, -345, 150); t.A['dv_field'] = pt(w, 737, -340, 90); t.A['dv_kids'] = pt(w, 791, -337, 300); return t.A
def pt(w, x, z, yaw=0): return [x+.5, w.ground(x, z)+1, z+.5, yaw]
def shrine_at(w, t, x, z):
    k = f'shrine_{t.key}'
    if w.dry: w.sites[k] = w.natural(x-6, z-6, x+6, z+6)+1; w.pad(x-7, z-7, x+7, z+7, w.sites[k]-1, 7, True)
    f = Frame(w, x, w.sites[k], z, 0); sb.shrine(f); t.add(f)

def benlieu(w):
    """Thị trấn bến sông: kè đá, cầu tàu, nhà kho, chợ cá, quán trọ ven nước."""
    t = Town(w, 'benlieu'); B1 = OAKY(wall=PLASTER2, trim='spruce', roof='warped', post='stripped_spruce_log', beam='spruce_log', plank='spruce', door='spruce'); B2 = OAKY(wall='spruce_planks', trim='dark_oak', post='stripped_dark_oak_log', beam='dark_oak_log', plank='spruce', **SLATE); B3 = OAKY(wall=PLASTER, trim='dark_oak', roof='mangrove', post='stripped_oak_log', beam='oak_log'); B4 = OAKY(wall=OCHRE, trim='spruce', roof='dark_oak', post='stripped_spruce_log', beam='spruce_log')
    plaza(w, 934, -40, 12); quay(w, 900, 992)
    f = t.put('quantro', sb.inn, 952, -14, 'south', 16); t.put('khohang', warehouse, 976, -16, 'south', 13); t.put('chocan', open_market, 925, -9, 'south', 15, D=7, m='spruce', stalls=('crate_fish', 'fish_rack', 'crate_fish', 'basket_bread', 'crate_cabbage'))
    f = t.home('thue', 900, -18, 'south', B2, W=11, D=9, trade='scribe', seed=901, ridge='x', jetty=True, chimney='west', family=2); f.sign(f.mid-1, 3, -1, 'north', ['Nhà Bến', 'ghi thuyền', '', ''], 'dark_oak', True)
    for nm, x, z, fc, st, k in (('ro', 954, -48, 'west', B1, dict(W=11, D=9, trade='study', seed=902, ridge='x', jetty=True, chimney='east', family=2)), ('nhuom', 912, -34, 'east', B4, dict(W=9, D=8, trade='weaver', seed=903, ridge='z', steep=True, chimney='west', family=3)), ('banh', 936, -58, 'south', B3, dict(W=9, D=8, trade='baker', seed=904, ridge='x', chimney='west', family=2)), ('thuoc', 950, -64, 'south', B1, dict(W=9, D=8, trade='healer', seed=905, ridge='z', steep=True, chimney='east', family=1))): t.home(nm, x, z, fc, st, **k)
    path(w, [(922, -45), (928, -43)], 5); path(w, [(934, -28), (934, -16), (936, -4), (936, 1)], 5); path(w, [(905, 0), (936, 1), (968, 0), (990, -5)], 4)
    ST = [B1, B2, B3, B4]; TR = ['fisher', 'weaver', 'kitchen', 'mason', 'fisher', 'healer', 'hunter', 'study']
    t.street('bl_t', [(921, -46), (902, -50), (884, -52), (868, -56)], ST, TR, 21, limit=7); t.street('bl_b', [(914, -58), (908, -70), (902, -86), (898, -100)], ST, TR[3:]+TR[:3], 22, limit=6); t.street('bl_d', [(944, -34), (960, -34), (976, -38), (992, -34)], ST, TR[5:]+TR[:5], 23, limit=7); shrine_at(w, t, 966, -66); path(w, [(958, -40), (964, -50), (966, -58)], 3)
    for x, n in ((912, 15), (940, 17), (966, 14)): z0 = next(z for z in range(-10, 30) if RIVER[z+HALF, x+HALF] < 1); pier(w, x, z0-2, z0+n-4)
    boat(w, 915, 12, 'x', 9, 'white', cargo=('barrel[facing=up]', F_('crate_fish'))); boat(w, 929, 14, 'x', 7, cargo=(F_('sack_pile'),)); boat(w, 944, 16, 'x', 11, 'light_blue', cargo=(F_('crate_cabbage'), 'barrel[facing=up]')); boat(w, 969, 11, 'x', 7, cargo=(F_('bucket'),)); boat(w, 890, 6, 'z', 7)
    if not w.dry:
        crane(Frame(w, 983, w.ground(983, -3), -3, 2)); fountain(w, 934, -40, 4); g = lambda x, z: w.ground(x, z)+1
        for x, z, k, d in ((958, -4, 'crate_fish', 'south'), (959, -4, 'fish_rack', 'south'), (960, -5, 'sack_pile', 'south'), (905, -4, 'crate_fish', 'south'), (906, -5, 'fish_rack', 'south'), (972, -5, 'crate_cabbage', 'west'), (971, -4, 'sack_flour', 'west')): w.put(x, g(x, z), z, F_(k, d))
        for fr, c, gd in ((Frame(w, 924, 0, -44, 1), 'red', ('melon', 'pumpkin')), (Frame(w, 940, 0, -50, 2), 'cyan', (F_('basket_bread'), F_('basket_apples'))), (Frame(w, 945, 0, -37, 3), 'yellow', (F_('board_cheese'), F_('fruit_bowl')))): sb.stall(fr, c, gd)
    lamps(w, ((922, -38), (946, -44), (930, -26), (938, -14), (908, -4), (950, -4), (966, -4), (988, -8), (896, -47), (878, -51), (909, -64), (902, -80), (956, -31), (972, -34)), 'dark_oak')
    green(w, t, 934, -40, 84, 51, ((922, -26, 'oak', 8), (946, -28, 'birch', 8), (890, -34, 'oak', 9), (884, -30, 'oak', 6), (984, -56, 'oak', 9), (918, -78, 'birch', 8), (944, -78, 'oak', 9), (890, -72, 'oak', 8), (1000, -28, 'oak', 9)), .16)
    retain(w, 850, -120, 1015, -4); t.A['bl_plaza'] = pt(w, 929, -36, 40); t.A['bl_quay'] = pt(w, 938, -2, 0); t.A['bl_crane'] = pt(w, 980, -4, 320); t.A['bl_kids'] = pt(w, 939, -33, 120); t.A['bl_boat'] = pt(w, 912, 0, 0); return t.A
def quay(w, x0, x1, y=65):
    """Kè đá thẳng mép sông, có bậc lên xuống nước và cọc buộc thuyền."""
    if w.dry: return
    for x in range(x0, x1+1):
        edge = next(z for z in range(-14, 30) if RIVER[z+HALF, x+HALF] < 1.2)
        for z in range(edge-5, edge+1):
            g = w.ground(x, z); [w.put(x, q, z, ASHLAR if z == edge else 'gravel') for q in range(min(g, 60), y)]; w.put(x, y, z, 'polished_andesite' if z == edge else PLAZA)
            for q in range(y+1, y+4): (w.put(x, q, z, 'air') if w.ground(x, z) >= q else None)
        if x % 6 == 0: w.put(x, y+1, edge, 'stripped_spruce_log[axis=y]')
        elif x % 6 == 3 and x % 4: w.put(x, y+1, edge, 'stone_brick_wall')

def bachthanh(w):
    """Kinh đô trên đồi: tường đá trắng, cung điện, thánh đường, thư viện, phố nhà mái xanh."""
    t = Town(w, 'bachthanh'); C1 = OAKY(wall=PLASTER2, base=ASHLAR, trim='birch', post='stripped_birch_log', beam='birch_log', plank='birch', door='birch', shutter='birch', **SHINGLE); C2 = OAKY(wall=PLASTER, base=ASHLAR, trim='dark_oak', post='stripped_dark_oak_log', beam='dark_oak_log', plank='oak', door='dark_oak', **TILE); C3 = OAKY(wall=PLASTER2, base=ASHLAR, trim='dark_oak', post='stripped_dark_oak_log', beam='dark_oak_log', plank='spruce', **SLATE); C4 = OAKY(wall=OCHRE, base=ASHLAR, trim='spruce', post='stripped_oak_log', beam='oak_log', **SHINGLE); ST = [C1, C2, C3, C4]; [setattr(c_, 'flowers', ('allium', 'allium', 'azure_bluet', 'allium')) for c_ in ST]
    plaza(w, 716, 338, 19, PAVE, 'smooth_quartz'); t.put('cung', palace, 716, 370, 'north', 45); t.put('thanhduong', cathedral, 686, 334, 'east', 19); t.put('thuvien', library, 746, 334, 'west', 21)
    t.put('binh', barracks, 698, 282, 'east', 19); f = t.put('quantro', sb.inn, 748, 300, 'west', 16); t.put('cho', open_market, 716, 306, 'north', 19, D=9, m='birch')
    WALL_ = [(711, 254), (772, 254), (812, 294), (812, 406), (772, 446), (764, 446), (660, 446), (620, 406), (620, 294), (660, 254), (711, 254)]
    rampart(w, WALL_)
    for i, (x, z, r_, big) in enumerate([(a, b, 4, 1) for a, b in WALL_[1:4]+[(772, 446)]+WALL_[6:10]]+[(812, 350, 3.4, 0), (620, 350, 3.4, 0), (712, 446, 3.4, 0)]):
        k = f'tw{i}'
        if w.dry: w.sites[k] = w.natural(x-3, z-3, x+3, z+3)+1; continue
        f = Frame(w, x, w.sites[k], z, 0, Style(**SHINGLE)); round_tower(f, 0, 0, r_, 14 if big else 11, WALLW, WALLW, 'cone' if big else 'crown', (8,), m='dark_prismarine', h=9); f.p(0, 10, 0, 'lantern[hanging=false]')
    for nm, x, z, r in (('gN', 711, 254, 0), ('gE', 756, 446, 2)):
        if w.dry: w.sites[nm] = w.natural(x-5, z-3, x+5, z+4)+1; w.pad(x-12, z-7, x+12, z+7, w.sites[nm]-1, 8); w.busy.setdefault('street', []).append((x, z, 14)); continue
        f = Frame(w, x, w.sites[nm], z-2 if r == 0 else z+2, r); gatehouse(f); t.A.update({f'{nm}_{k}': v for k, v in f.anchors.items()})
    TR = ['kitchen', 'study', 'baker', 'weaver', 'scribe', 'mason', 'healer', 'hunter', 'kitchen', 'miller']; ins = lambda x, z: (x-716)**2+(z-350)**2 < 84**2
    t.street('bt_n', [(711, 262), (712, 276), (715, 290), (716, 300)], ST, TR, 31, width=6, limit=4, ok=ins); path(w, [(716, 316), (716, 322)], 6, PAVE)
    t.street('bt_e', [(735, 338), (741, 322), (760, 316), (778, 322), (788, 340)], ST, TR[2:]+TR[:2], 32, width=5, limit=8, ok=ins); t.street('bt_s', [(788, 340), (791, 360), (786, 384), (786, 404)], ST, TR[4:]+TR[:4], 33, width=5, limit=8, ok=ins)
    t.street('bt_w', [(697, 334), (693, 314), (674, 306), (656, 316), (640, 334), (637, 356), (644, 380), (656, 398)], ST, TR[5:]+TR[:5], 34, width=5, limit=14, ok=ins); t.street('bt_f', [(656, 398), (676, 414), (700, 422), (730, 422), (756, 414), (774, 400), (786, 392)], ST, TR[1:]+TR[:1], 35, width=5, limit=14, ok=ins); t.street('bt_c', [(766, 352), (764, 370), (762, 392), (757, 412)], ST, TR[7:]+TR[:7], 36, width=4, limit=6, ok=ins); t.street('bt_d', [(664, 356), (666, 376), (668, 394), (674, 410)], ST, TR[3:]+TR[:3], 37, width=4, limit=6, ok=ins)
    path(w, [(757, 412), (756, 428), (756, 458), (770, 464), (792, 456)], 5, PAVE); path(w, [(764, 334), (770, 340), (766, 352)], 4, PAVE); path(w, [(697, 344), (680, 350), (664, 356)], 4, PAVE); path(w, [(716, 356), (716, 362)], 8, PAVE); shrine_at(w, t, 744, 270); path(w, [(716, 284), (730, 276), (738, 272)], 3, PAVE)
    if not w.dry:
        fountain(w, 716, 338, 6)
        for fr, c, gd in ((Frame(w, 704, 0, 327, 0), 'blue', (F_('basket_bread'), F_('basket_apples'))), (Frame(w, 727, 0, 327, 0), 'white', (F_('honey_jars'), F_('board_cheese'))), (Frame(w, 731, 0, 346, 3), 'light_blue', (F_('cloth_bolts'), F_('basket_wool'))), (Frame(w, 700, 0, 350, 1), 'yellow', (F_('flowers_vase'), F_('fruit_bowl')))): sb.stall(fr, c, gd)
        for a in range(8): x, z = round(716+math.cos(a*math.tau/8+.39)*10), round(338+math.sin(a*math.tau/8+.39)*10); w.put(x, w.ground(x, z)+1, z, F_('bench_birch', out(716-x, 338-z)))
    lamps(w, [(round(716+math.cos(a*math.tau/10)*17), round(338+math.sin(a*math.tau/10)*17)) for a in range(10)]+[(706, 270), (708, 286), (722, 294), (750, 312), (770, 314), (793, 350), (790, 376), (668, 303), (648, 320), (634, 344), (640, 370), (650, 396), (684, 420), (716, 427), (746, 421), (768, 408), (760, 380), (670, 384), (704, 364), (728, 364)], 'dark_oak')
    green(w, t, 716, 350, 94, 61, [(x, z, k, hh) for x, z, k, hh in ((690, 362, 'cherry', 8), (742, 362, 'cherry', 8), (686, 386, 'oak', 9), (746, 392, 'oak', 9), (728, 412, 'cherry', 8), (704, 412, 'cherry', 8), (660, 340, 'birch', 9), (776, 366, 'birch', 9), (700, 270, 'oak', 8), (726, 266, 'birch', 9), (652, 376, 'oak', 8), (772, 300, 'oak', 8), (660, 296, 'oak', 8), (716, 410, 'oak', 9))], .12)
    retain(w, 612, 244, 822, 454, WALLW); t.A['bt_plaza'] = pt(w, 709, 330, 320); t.A['bt_flower'] = pt(w, 702, 348, 270); t.A['bt_cloth'] = pt(w, 729, 348, 90); t.A['bt_kids'] = pt(w, 722, 344, 200); t.A['bt_bard'] = pt(w, 723, 330, 45); t.A['bt_smithy'] = pt(w, 716, 318, 180); return t.A

def roads(w):
    """Lát đường cái Aurelia, bắc cầu đá qua sông, đặt đèn và cột mốc."""
    R = [np.array(p) for a, b, p in json.load(open('/home/user/work/map/roads.json')) if a in ('solbrook', 'dongvang', 'benlieu') or (a, b) in (('bachthanh', 'tramay'), ('bachthanh', 'deosuong'))]
    T_ = [(1090, -480, 60), (787, -342, 52), (930, -40, 34), (716, 350, 100)]
    if w.dry: return {}
    from scipy.ndimage import gaussian_filter1d
    seen = set()
    for p in R:
        n = [max(1, int(math.dist(a, b)*2)) for a, b in zip(p, p[1:])]; L = np.array([a+(b-a)*i/k for a, b, k in zip(p, p[1:], n) for i in range(k)]); L = gaussian_filter1d(L, 6, axis=0, mode='nearest'); wet = np.array([RIVER[int(round(z))+HALF, int(round(x))+HALF] < 3 for x, z in L]); i = 0
        while i < len(L):
            x, z = L[i]
            if any((x-a)**2+(z-b)**2 < r*r for a, b, r in T_): i += 1; continue
            if wet[i]:
                j = i
                while j < len(L) and wet[max(0, j-1):j+6].any(): j += 1
                a, b = max(0, i-7), min(len(L)-1, j+5); k = (int(L[(a+b)//2][0])//12, int(L[(a+b)//2][1])//12)
                if k not in seen: seen.add(k); road_bridge(w, L[a:b+1])
                i = j+1; continue
            X, Z = int(round(x)), int(round(z))
            for a, b in disk(2.3):
                q = (X+a, Z+b); y = w.ground(*q); 
                if y >= 63 and (q[0], y, q[1]) not in w.b and (abs(a)+abs(b) < 2 or h(*q, 3) < .82): w.put(q[0], y, q[1], PATH)
            if i % 56 == 20 and y >= 63: d = L[min(i+4, len(L)-1)]-L[i]; d = d/(np.linalg.norm(d)+1e-6); s_ = 1 if (i//56) % 2 else -1; lamps(w, [(int(round(x-d[1]*4*s_)), int(round(z+d[0]*4*s_)))])
            i += 1
    return {}
def road_bridge(w, L, half=2):
    """Cầu đá cong theo hướng đường bất kỳ, trụ vòm, lan can và đèn hai đầu."""
    n = len(L); ya, yb = [max(65, w.ground(int(round(x)), int(round(z)))) for x, z in (L[0], L[-1])]; done = {}
    for i, (x, z) in enumerate(L):
        t = i/(n-1); y = ya+(yb-ya)*t+min(4.5, n*.05)*(4*t*(1-t))**.75
        for a in range(-4, 5):
            for b in range(-4, 5):
                q = (int(round(x))+a, int(round(z))+b); d = math.hypot(q[0]-x, q[1]-z)
                if d <= half+1.15 and (q not in done or d < done[q][0]): done[q] = (d, y, t, i)
    span = max(1, round(n/2/11))
    for (x, z), (d, y, t, i) in done.items():
        yy = int(y+.5); rail = d > half+.35; arch_ = abs(math.sin(math.pi*t*span)); u = max(w.ground(x, z)+1, int(yy-1-(1-arch_**.6)*(yy-58))) if 0 < i < n-1 else w.ground(x, z)
        for q in range(min(u, yy), yy): w.put(x, q, z, ASHLAR if q < yy-1 else COBBLE)
        w.put(x, yy, z, slab('stone_brick', 'bottom') if y+.5-yy < .5 and not rail and yy == int(y) and 0 else ASHLAR if rail else PLAZA)
        for q in range(yy+1, yy+5): (w.put(x, q, z, 'air') if w.ground(x, z) >= q else None)
        if rail: w.put(x, yy+1, z, 'stone_brick_wall' if i % 14 else 'chiseled_stone_bricks'); (w.put(x, yy+2, z, 'lantern[hanging=false]') if i % 28 == 0 else None)
class _M:
    def __init__(s, fn): s.layout = fn
SITES = [_M(dongvang), _M(benlieu), _M(bachthanh), _M(roads)]

"""Dựng nhà từ mặt bằng vẽ bằng chữ: mỗi chữ là một ô. Kèm cầu thang chữ L, thân nhà, lò sưởi, hầm nhỏ.
Hàng đầu của mặt bằng là tường trước (z nhỏ nhất), cột đầu là x nhỏ nhất. Bảng chữ ở CHU."""
from house import *
# chữ: (các tầng khối của món, có chắn lối không). F là hướng quay mặt, tự tính từ bức tường cạnh bên
CHU = dict(
 k=K['counter'][:1], K=K['keg']+[Q('keg', 1)], p=K['pantry'], u=K['cupboard'], s=K['smoker'], q=K['sink'], g=[(0, '@sack')], x=K['chest'], y=[(0, 'barrel[facing=up]')], i=[(0, 'decorated_pot[facing=F]')],
 n=K['nightstand'], w=K['wardrobe'], m=[Q('desk_W'), Q('writing_set', 1)], l=K['books'], a=K['wash'], e=K['armchair'], v=[(0, 'water_cauldron[level=3]')], z=K['loom'], Z=K['wheel'], d=[(0, 'crafting_table')], j=[(0, 'jukebox')],
 G=[(0, 'grindstone[face=floor,facing=F]')], A=K['arms'], C=K['basket'], R=K['crate'], F=K['wood_'], E=K['cradle'], U=K['bolts'], N=K['wool'], M=K['honeyjars'], V=K['brew'], Y=K['toy'], L=[(0, 'lectern[facing=F]')], J=[Q('saddle_stand')], Q=K['maps'], X=K['cratefish'], I=K['fletch'])
NHIEU = '123456789'
TUONG = '#W%|D+='       # chữ coi là tường khi tính hướng đồ
def thang_l(f, lx, lz, y, n1, n2, d1, d2, w=2, m='dark_oak', day='spruce_planks', lan='dark_oak_fence', tren=None):
    """Cầu thang chữ L. Chiếu nghỉ 2x2 có góc nhỏ nhất (lx, lz). Nhịp 1 n1 bậc đi lên theo d1 tới chiếu nghỉ, nhịp 2 n2 bậc rời chiếu nghỉ theo d2.
    y là độ cao chân đứng ở dưới. Lên tới nơi chân đứng ở y+n1+n2. Sàn tầng trên phải nằm ở hàng y+n1+n2-1. w=1 thì hai nhịp ép sát tường ngoài.
    Trả về (ô thang, ô lỗ sàn, ô chân thang, ô đầu thang)."""
    N = {(lx+a, lz+b) for a in (0, 1) for b in (0, 1)}; D1, D2 = VEC[d1], VEC[d2]; S = {}
    proj = lambda c, d: c[0]*d[0]+c[1]*d[1]
    sau = min(proj(c, D1) for c in N); truoc = max(proj(c, D2) for c in N)
    lan1 = [c for c in N if proj(c, D1) == sau]; lan1.sort(key=lambda c: proj(c, D2)); lan2 = [c for c in N if proj(c, D2) == truoc]; lan2.sort(key=lambda c: -proj(c, D1))
    if w == 1: lan1, lan2 = lan1[:1], lan2[:1]
    chan, dau = [], []
    for c in lan1:
        for i in range(n1): k = n1-i; S[c[0]-D1[0]*k, c[1]-D1[1]*k] = (i, d1)
        chan += [(c[0]-D1[0]*(n1+j), c[1]-D1[1]*(n1+j)) for j in (1, 2)]
    for c in lan2:
        for i in range(n2): S[c[0]+D2[0]*(i+1), c[1]+D2[1]*(i+1)] = (n1+i, d2)
        dau += [(c[0]+D2[0]*(n2+j), c[1]+D2[1]*(n2+j)) for j in (1, 2)]
    san = y+n1+n2-1; lo = set()
    for (a, b), (i, d) in S.items():
        dung = y+i+1
        for q in range(dung, dung+4): f.p(a, q, b, 'air')
        if dung+3 >= san: lo.add((a, b))
        f.p(a, y+i, b, stairs(m, d))
        if i: f.p(a, y+i-1, b, stairs(m, opp(d), 'top'))
        if i < n1:
            for q in range(y, y+i): f.p(a, q, b, day)
    for a, b in N:
        for q in range(y+n1, y+n1+4): f.p(a, q, b, 'air')
        for q in range(y, y+n1): f.p(a, q, b, day)
        if y+n1+3 >= san: lo.add((a, b))
    f.thang = getattr(f, 'thang', {}); f.thang[y] = dict(o=set(S) | N, lo=lo, chan=chan, dau=dau, san=san, lan=lan); f.thang_lo = {**getattr(f, 'thang_lo', {}), san+1: f.thang[y]}
    return set(S) | N, lo, chan, dau
def mat_bang(f, y, ve, moc=None, goc=(0, 0), huong=None, cao=4, vach=None, rem=None, tham=('red', 'yellow'), seed=1, ten='nhà', den=True):
    """Bày một tầng theo mặt bằng chữ. y là độ cao chân đứng, cao là số khối trống tới trần, goc là (x, z) của chữ đầu tiên."""
    s = f.s; vach = vach or s.wall; moc = moc or {}; huong = huong or {}; r = random.Random(seed); R_ = [l for l in ve.strip('\n').split('\n')]; W = len(R_[0])
    for i, l in enumerate(R_): assert len(l) == W, f'{ten}: hàng {i} dài {len(l)}, phải là {W}: {l}'
    O = {(goc[0]+i, goc[1]+j): c for j, l in enumerate(R_) for i, c in enumerate(l)}; g = lambda a, b: O.get((a, b), ' ')
    x0, z0, x1, z1 = goc[0], goc[1], goc[0]+W-1, goc[1]+len(R_)-1; la = lambda a, b: g(a, b) in TUONG
    def mat(a, b, c):
        if (a, b) in huong: return huong[a, b]
        if c in huong: return huong[c]
        for d in ('north', 'south', 'west', 'east'):
            dx, dz = VEC[d]
            if la(a+dx, b+dz) and not la(a-dx, b-dz): return opp(d)
        return 'north'
    T, T2 = getattr(f, 'thang', {}).get(y), getattr(f, 'thang_lo', {}).get(y)
    for t, chu, khoa in ((T, 'S', 'o'), (T2, 'O', 'lo')):
        o_ = {c for c, k in O.items() if k == chu}
        if t and o_ != t[khoa]: raise AssertionError(f'{ten} y={y}: ô {chu} lệch với thang: thừa {sorted(o_-t[khoa])} thiếu {sorted(t[khoa]-o_)}')
        if not t and o_: raise AssertionError(f'{ten} y={y}: có ô {chu} mà chưa gọi thang_l')
    for t, khoa in ((T, 'chan'), (T2, 'dau')):
        for c in (t or {}).get(khoa, ()): assert g(*c) in 'o', f'{ten} y={y}: ô {c} ở {khoa} thang phải là chữ o, đang là {g(*c)!r}'
    if T2:       # lan can quanh lỗ thang
        for a, b in T2['lo']:
            for d in DIRS:
                c = (a+VEC[d][0], b+VEC[d][1])
                if c in T2['lo'] or c in T2['dau'] or la(*c): continue
                assert g(*c) in 'f', f'{ten} y={y}: ô {c} sát lỗ thang phải là chữ f (lan can), đang là {g(*c)!r}'; f.p(c[0], y, c[1], T2['lan'])
    # vách và cửa trong trước, để đồ biết tựa vào đâu
    for (a, b), c in O.items():
        if c == '%': f.box(a, y, b, a, y+cao-1, b, vach)
        elif c == '|': f.box(a, y, b, a, y+cao-1, b, log(s.post))
    for (a, b), c in O.items():
        if c == '+':
            sd = 'north' if la(a-1, b) and la(a+1, b) else 'west'; f.box(a, y+2, b, a, y+cao-1, b, vach); f.door(a, y, b, sd)
    ngoai = lambda a, b: 'north' if b == z0 else 'south' if b == z1 else 'west' if a == x0 else 'east'
    xong = set()
    for (a, b), c in O.items():
        if c == 'W': f.window(a, y+1, b, ngoai(a, b), 1, 2, shutters=False)
        elif c == '=': f.box(a, y, b, a, y+1, b, 'air')
        elif c == 'D' and (a, b) not in xong:
            sd = ngoai(a, b); dx, dz = (1, 0) if sd in ('north', 'south') else (0, 1)
            if g(a+dx, b+dz) == 'D': f.double(a, y, b, sd); xong |= {(a, b), (a+dx, b+dz)}
            else: f.door(a, y, b, sd)
    for (a, b), c in O.items():
        if c == 'H':
            F = mat(a, b, c); f.hearth(a, b, y, F, 3, cao); dx, dz = VEC[opp(F)]; f.lo = getattr(f, 'lo', []) + [(a, b, y, F)]
        elif c == 'B':
            d = next(d for d in DIRS if g(a-VEC[d][0], b-VEC[d][1]) == 'b' and (a-VEC[d][0], b-VEC[d][1]) not in xong); q = (a-VEC[d][0], b-VEC[d][1]); xong.add(q); f.bed(q[0], y, q[1], d, rem_mau(r, rem))
        elif c == 't':
            n = dict(north=g(a, b-1) == 't', east=g(a+1, b) == 't', south=g(a, b+1) == 't', west=g(a-1, b) == 't'); f.p(a, y, b, f'vaeloria:table_{wood(s.trim)}['+','.join(f'{k}={str(v).lower()}' for k, v in sorted(n.items()))+']')
            f.p(a, y+1, b, 'vaeloria:%s[facing=%s]' % (('plates_soup', 'candlestick', 'mugs', 'board_bread', 'fruit_bowl', 'jug')[(a*3+b) % 6], 'north'))
        elif c == 'c': f.chair(a, y, b, next((d for d in DIRS if g(a+VEC[d][0], b+VEC[d][1]) in 'tkmzQ'), 'north'), s.trim)
        elif c == 'r': f.p(a, y, b, f'{tham[1] if any(g(a+VEC[d][0], b+VEC[d][1]) != "r" for d in DIRS) else tham[0]}_carpet')
        elif c == '*': f.p(a, y+cao-1, b, 'lantern[hanging=true]')
        elif c in moc:
            n_, yaw, *do = moc[c]; f.mark(n_, a, y, b, yaw)
            if do: f.chair(a, y, b, do[0], s.trim)
        elif c in CHU:
            F = mat(a, b, c)
            for dy, st in CHU[c]:
                if st[0] == '@': st = r.choice(PICK[st[1:]])
                f.p(a, y+dy, b, st.replace('_W[', '_%s[' % wood(s.trim)).replace('=F', '='+F))
        else: assert c in ' .#%|+=WDSOofhHbB', f'{ten}: chữ lạ {c!r} ở {(a, b)}'
    if rem:
        for (a, b), c in O.items():
            if c != 'W': continue
            d = opp(ngoai(a, b)); q = (a+VEC[d][0], b+VEC[d][1])
            if f.g(q[0], y+2, q[1]) == 'air': f.p(q[0], y+2, q[1], f'vaeloria:curtain_{rem}[facing={d}]')
def rem_mau(r, rem): return {'red': 'red', 'blue': 'blue', 'green': 'green', 'cream': 'white', 'plum': 'purple'}.get(rem) or r.choice(['red', 'blue', 'green', 'white', 'yellow', 'cyan', 'brown'])
def than(f, W, D, H1, H2=0, nho=0, da=True, goc=14, clear=30, san=None):
    """Thân nhà: móng, hai tầng khung gỗ trát vữa, sàn. H1, H2 tính cả hàng dầm, nên trần thoáng H-1 khối. nho=1 thì tầng trên nhô ra trước một khối.
    da=True thì tầng dưới xây đá. Trả về (độ cao chân đứng tầng trên, hàng chân mái)."""
    s = f.s; f.foundation(0, 0, W-1, D-1, clear=clear, floor=san); f.storey(0, 1, 0, W-1, H1, D-1, wall=s.base if da else None, every=99)
    if not da: f.ring(0, 1, 0, W-1, 1, D-1, s.base)
    f.box(1, 0, 1, W-2, 0, D-2, san or s.plank+'_planks'); f.box(1, H1, 1, W-2, H1, D-2, s.plank+'_planks')
    if not H2: return None, H1+1
    if nho:
        f.box(0, H1, -1, W-1, H1, -1, log(s.beam, 'x')); f.box(1, H1, 0, W-2, H1, 0, s.plank+'_planks')
        for x in range(0, W, max(3, (W-1)//4)): f.p(x, H1-1, -1, stairs(s.trim, 'south', 'top'))
        f.p(W-1, H1-1, -1, stairs(s.trim, 'south', 'top'))
    f.storey(0, H1+1, -nho, W-1, H1+H2, D-1, every=4); f.box(1, H1+H2, 1-nho, W-2, H1+H2, D-2, s.plank+'_planks'); return H1+1, H1+H2+1
def ong_khoi(f, dinh, mat=None, smoke=True):
    """Ống khói cho mọi lò sưởi đã đặt bằng chữ H: xuyên tường ngoài, lên quá nóc dinh."""
    for a, b, y, F in {(a, b): (a, b, y, F) for a, b, y, F in getattr(f, 'lo', [])}.values():
        dx, dz = VEC[opp(F)]; m = mat or Mix(('bricks', 6), ('granite', 1), ('stone_bricks', 1)); ax, az = VEC[cw(F)]; g = f.ground(a+dx*2, b+dz*2)
        f.chimney(a+dx, b+dz, min(0, g), dinh, m, 1, 1, smoke); f.box(a+dx*2-ax, min(0, g), b+dz*2-az, a+dx*2+ax, 3, b+dz*2+az, m)
        for k, d in ((-1, cw(F)), (0, None), (1, ccw(F))): f.p(a+dx*2+ax*k, 4, b+dz*2+az*k, stairs('brick', F))
def ham_nho(f, x0, z0, x1, z1, tx, tz, mat=COBBLE, cao=3):
    """Hầm nhỏ dưới sàn nhà, lòng (x0..x1, z0..z1), xuống bằng thang leo ở (tx, tz) dưới nắp sập. tz phải sát tường bắc của hầm (tz == z0)."""
    b = -1-cao; f.box(x0-1, b-1, z0-1, x1+1, -1, z1+1, mat); f.box(x0, b, z0, x1, -2, z1, 'air'); f.p(tx, 0, tz, f'{f.s.trim}_trapdoor[facing=north,half=top,open=false]')
    for y in range(b, 0): f.p(tx, y, tz, 'ladder[facing=south]')
    f.p(tx, 1, tz, 'air'); return b

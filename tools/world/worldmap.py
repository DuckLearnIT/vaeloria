"""Vẽ bản đồ Vaeloria: độ cao từng block, biome mỗi ô 4x4, đường cái. Chạy: python3 worldmap.py"""
import heapq, json, os, sys
import numpy as np
from PIL import Image
from scipy import ndimage as nd
from regions import *
from noise import fbm, value
OUTD = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data/vaeloria/world')
WORK = '/home/user/work/map'; os.makedirs(WORK, exist_ok=True); os.makedirs(OUTD, exist_ok=True)
S = SIZE; sh = (S, S)
Z, X = np.mgrid[-HALF:HALF, -HALF:HALF].astype(np.float32)
smooth = lambda e0, e1, x: (lambda t: t*t*(3-2*t))(np.clip((x-e0)/(e1-e0), 0, 1))
G = nd.gaussian_filter

def polyline(pts, step=4):
    """Đường cong Catmull-Rom qua các điểm."""
    p = np.array([2*np.array(pts[0])-pts[1], *pts, 2*np.array(pts[-1])-pts[-2]], float); out = []
    for i in range(1, len(p)-2):
        n = max(2, int(np.hypot(*(p[i+1]-p[i]))/step)); t = np.linspace(0, 1, n, endpoint=False)[:, None]
        out.append(.5*((2*p[i])+(-p[i-1]+p[i+1])*t+(2*p[i-1]-5*p[i]+4*p[i+1]-p[i+2])*t**2+(-p[i-1]+3*p[i]-3*p[i+1]+p[i+2])*t**3))
    return np.vstack(out+[p[-2][None]])
def distance(lines):
    m = np.ones(sh, bool); from PIL import ImageDraw
    im = Image.new('1', sh, 1); d = ImageDraw.Draw(im)
    for l in lines: d.line([(float(a)+HALF, float(b)+HALF) for a, b in l], fill=0)
    return nd.distance_transform_edt(np.array(im)).astype(np.float32)

print('vùng')
wx = X + 95*fbm(sh, 230, 5, 11); wz = Z + 95*fbm(sh, 230, 5, 12)
rad = np.hypot(X, Z); wrad = np.hypot(wx, wz)
kingdoms = list(K)
U = {k: K[k][0]*wx + K[k][1]*wz for k in K}; V = {k: K[k][2]*(-K[k][1]*wx + K[k][0]*wz) for k in K}
inside = {k: np.minimum(U[k], 250+.5*U[k]) - np.abs(V[k]) for k in K}   # >0 là trong vương quốc
kid = np.full(sh, -1, np.int8); best = np.zeros(sh, np.float32)
for i, k in enumerate(kingdoms):
    m = (inside[k] > best) & (U[k] > 0); kid[m] = i; best = np.where(m, inside[k], best)
region = np.zeros(sh, np.uint8)
for i, k in enumerate(kingdoms):
    ids = [r for r in R if R[r][1] == k]; dist = np.full(sh, 1e9, np.float32)
    for r in ids:
        for (u, v) in R[r][4]:
            d = np.hypot(U[k]-u, V[k]-v); m = (d < dist) & (kid == i); region[m] = INDEX[r]; dist = np.where(d < dist, d, dist)
for r, o in OUT.items():
    a, b = o[4]; region[(kid < 0) & (X*a > 0) & (Z*b > 0)] = INDEX[r]
region[wrad < 262] = INDEX['rift']

print('sông')
W = lambda k, pts: [world(k, *p) for p in pts]
rivers = [
 (W('aurelia', [(410, -170), (500, -115), (600, -120), (700, -60), (800, -78), (900, 12), (1010, 6), (1090, -80), (1190, -30), (1270, -70), (1390, -50)]), 11),
 (W('aurelia', [(1060, -690), (1040, -600), (1062, -520), (1118, -430), (1090, -330), (1030, -220), (1060, -110), (1085, -78)]), 5),
 (W('aurelia', [(830, 20), (870, 130), (960, 220), (990, 340), (1040, 440), (1090, 560), (1180, 640), (1300, 700)]), 5),
 (W('kazenori', [(430, -20), (560, 30), (690, -40), (800, 20), (930, -30), (1040, 10), (1160, -30), (1390, 20)]), 15),
 (W('kazenori', [(500, 190), (600, 230), (700, 140), (740, 30)]), 7),
 (W('skjold', [(860, 300), (930, 220), (1040, 140), (1150, 60)]), 7),
]
river = np.full(sh, 1e9, np.float32)
for pts, w in rivers:
    d = distance([polyline(pts)]) + min(2.5, w*.22)*value(sh, 24, 51); river = np.minimum(river, d - w)
print('rào chắn giữa các vùng')
b = np.zeros(sh, bool); big = np.where(region == INDEX['rift'], 9, np.where(kid < 0, 10+(X > 0)+2*(Z > 0), kid))
b[:, 1:] |= big[:, 1:] != big[:, :-1]; b[1:] |= big[1:] != big[:-1]
bd = nd.distance_transform_edt(~b).astype(np.float32); crest = 1+.35*fbm(sh, 60, 4, 31)
gates = {'deosuong': ('Đèo Sương', 'solbrook', 'tramay', 'aurelia', 'kazenori', [(840, -672), (668, -832)]),
         'deocat': ('Đèo Cát', 'bachthanh', 'dumuc', 'aurelia', 'qasir', [(840, 672), (668, 832)]),
         'deobang': ('Đèo Băng', 'chovom', 'thong', 'qasir', 'skjold', [(-668, 832), (-832, 668)])}
WALL = smooth(46, 6, bd)
for g in gates.values():
    for i, (px, pz) in enumerate(g[5]):    # kéo điểm đèo về đúng đường ranh gần nhất rồi khoét cổng
        w = np.where(np.hypot(X-px, Z-pz) < 130, bd + .02*np.hypot(X-px, Z-pz), 1e9); j = np.unravel_index(np.argmin(w), sh)
        g[5][i] = (int(j[1]-HALF), int(j[0]-HALF)); WALL *= smooth(12, 40, np.hypot(X-g[5][i][0], Z-g[5][i][1]))

print('biển')
coast = np.maximum(np.abs(X), np.abs(Z))*.55 + rad*.45 + 150*fbm(sh, 260, 6, 41)
corner = 1300 + 70*np.minimum(np.abs(X), np.abs(Z))/1200
land = corner - coast                                               # >0 là đất

print('độ cao')
# Cách làm: mỗi vùng có đáy thung lũng và độ nhô mong muốn. Đất được nâng lên rồi sông suối cắt xuống tới khi cân bằng,
# nên khe, sống núi, thung lũng tự nối với nhau và đổ ra sông thật như ngoài đời.
from erosion import fluvial, droplets, slump, resize
par = np.zeros((len(IDS), 4), np.float32)
for r, o in {**R, **OUT}.items(): par[INDEX[r]] = o[5:9]
par[INDEX['rift']] = (72, 130, .9, .1)
low = G(par[region, 0], 40); relief = G(par[region, 1], 44); cliff = G(par[region, 2], 22); flat_ = G(par[region, 3], 30)
crest = 1+.45*fbm(sh, 90, 4, 31); ridge = smooth(150, 10, bd+26*fbm(sh, 70, 4, 32))
GATE = np.zeros(sh, np.float32)
for g in gates.values():
    for (px, pz) in g[5]: GATE = np.maximum(GATE, smooth(95, 25, np.hypot(X-px, Z-pz)))
relief = relief*(1-ridge) + np.maximum(relief, 128*crest)*ridge; relief *= 1-.72*GATE
towns = {}; tm = np.zeros(sh, np.float32); ty = np.zeros(sh, np.float32); tf = np.zeros(sh, bool)
for t, o in T.items():
    x, z = world(o[1], *o[3]); d = np.hypot(X-x, Z-z) + 13*value(sh, 48, 61); r = o[4]
    towns[t] = dict(name=o[0], kingdom=o[1], kind=o[2], x=int(x), z=int(z), y=int(o[5]), radius=r)
    keep = 1-smooth(r*.8, r*1.5, d); tm = np.maximum(tm, keep); ty = np.where(d < r*2.2, o[5], ty); tf |= d < r*.86
n1 = fbm(sh, 170, 6, 21); n2 = fbm(sh, 60, 5, 22)
target = relief*np.clip(1+.75*n1, .25, 1.9)*(1-.9*tm); inland = smooth(-20, 150, land)
target *= inland
up = target.copy(); base0 = np.where(land > 0, SEA+1.2, SEA-1.) ; H = None
prev = None
for nn, iters in ((384, 45), (768, 40), (1536, 26)):
    q = S//nn; rs = lambda a: resize(a, nn); L = rs(land); rv = resize(river, nn, 'min'); tq = rs(tm); tyq = resize(ty, nn, 'mid'); tfq = resize(tf.astype(np.float32), nn, 'mid') > .5
    fixed = (L < 0) | (rv < 2) | tfq; bh = np.where(tfq, tyq, np.where(L < 0, SEA-1., SEA+.4)).astype(np.float32)
    h = bh + .05*rs(target)*(1+rs(n2)) if prev is None else resize(prev, nn, 'up') + .6*rs(n2); h = np.where(fixed, bh, h).astype(np.float32)
    tg = rs(target); kf = np.exp(.5*rs(n2)-.55*rs(cliff)).astype(np.float32)*.07; tal = (.62+.9*rs(cliff)+.5*rs(ridge)).astype(np.float32)
    for rep in range(5 if nn == 384 else 1):
        area = fluvial(h, rs(up).astype(np.float32)*.03, kf, fixed, tal, float(q), iters, .5, .03)
        # chỉnh độ nâng để đỉnh từng vùng gần với mức mong muốn
        if nn == 384:
            hi = nd.gaussian_filter(nd.percentile_filter(h[::4, ::4], 92, size=15), 3); want = nd.gaussian_filter(nd.percentile_filter(tg[::4, ::4], 80, size=15), 3)+SEA+4
            up = up*np.clip(resize(((want-SEA)/np.maximum(hi-SEA, 1.5)).astype(np.float32), S, 'up'), .3, 3.2); print('  hiệu chỉnh', np.round(np.percentile(hi, (50, 80, 95)), 1), np.round(np.percentile(want, (50, 80, 95)), 1))
    prev = h; flow = area
hi = nd.gaussian_filter(nd.percentile_filter(prev[::16, ::16], 90, size=9), 2.5); want = nd.gaussian_filter(nd.percentile_filter(resize(target, 96), 80, size=9), 2.5)+5
H = resize(prev, S, 'up'); H = np.where(H > SEA, SEA+(H-SEA)*np.clip(resize((want/np.maximum(hi-SEA, 1.5)).astype(np.float32), S, 'up'), .25, 1.6), H); flow = resize(np.log1p(flow).astype(np.float32), S, 'up')
H = H + (low-SEA-3)*smooth(4, 170, river)*inland*(1-tm)*(1-.3*ridge)          # nền vùng cao dần khi xa sông
H += flat_*0
H += (.02*relief+.6)*(1.3*fbm(sh, 34, 4, 27)+.5*value(sh, 9, 28))*(1-tm)*smooth(4, 30, river)
is_k = G((region == INDEX['jadekarst']).astype(np.float32), 14) + .45*G((region == INDEX['mistriver']).astype(np.float32), 14)
karst = np.clip(value(sh, 30, 23)*1.6 + .4*value(sh, 14, 24) - .25, 0, 1); H += is_k*62*smooth(.05, .42, karst)*(1-tm)*smooth(6, 30, river)
dune = G((region == INDEX['quicksand']).astype(np.float32), 20)*(1-tm); H += dune*17*(1-np.abs(np.sin((X*.8+Z*.45)/27+3*value(sh, 120, 25))))
fixedS = (tm > .97) | (river < 3) | (land < 2)
soft = np.where(fixedS, 0, np.clip(.75-.45*cliff-.3*dune-.5*is_k, .08, 1)*inland).astype(np.float32); H = H.astype(np.float32)
droplets(H, soft, 2600000, 7, .30, 5.)
# vách đá: vùng đá cứng có các lớp ngang, lớp mềm lùi vào, lớp cứng dựng đứng
gy, gx = np.gradient(G(H, 3)); slope = np.hypot(gx, gy); st_ = 13+4*value(sh, 260, 26); q = (H+4*n1)/st_; f = q-np.floor(q); lay = st_*(np.floor(q)+.35*f+.65*smooth(.45, .9, f))-4*n1
cm = np.clip(cliff*1.25-.2, 0, 1)*smooth(.4, .85, slope)*smooth(-.35, .3, fbm(sh, 80, 3, 33))*(1-tm); H = H*(1-cm)+lay*cm
tea = G((region == INDEX['tea']).astype(np.float32), 16)*(1-tm)*smooth(4, 20, river); H = H*(1-tea) + tea*(np.floor(H/3)*3)
H = H.astype(np.float32); slump(H, (1.05+2.6*np.clip(cliff+.35*ridge, 0, 1)+2*is_k).astype(np.float32), fixedS, 6)
# mặt đá: sườn rất dốc gãy thành mảng cao 4 tới 9 khối thay vì bậc thang đều từng khối
gy, gx = np.gradient(G(H, 2.2)); slope = np.hypot(gx, gy); rf = smooth(.88+.12*value(sh, 60, 92), 1.2, G(slope, 3))*(1-tm)*smooth(5, 14, river)*(1-tea)
stp = 6.2+2.4*value(sh, 90, 93); wp = 3.4*value(sh, 15, 94)+1.5*value(sh, 6, 95); q = (H+wp)/stp; f = q-np.floor(q); H = H*(1-rf)+(stp*(np.floor(q)+.18*f+.82*smooth(.78, .93, f))-wp)*rf
FACE = rf
beach = smooth(-6, 60, land); H = np.where(land < 60, (SEA-1.4)*(1-beach)+H*beach, H)
H = np.where(land < 6, np.minimum(H, SEA-1.2 - np.clip(-land+6, 0, 110)*.24 + 1.5*n1), H)
bay = np.hypot((X+1270)/190, (Z-20)/120); H = np.where(bay < 1.6, np.minimum(H, H*smooth(.7, 1.5, bay)+50*(1-smooth(.7, 1.5, bay))), H)
isl = fbm(sh, 90, 4, 42) - .62 - .5*smooth(1330, 1400, np.maximum(np.abs(X), np.abs(Z))); H = np.where((land < -20) & (land > -130), np.maximum(H, 58+isl*120), H)
edge = np.maximum(np.abs(X), np.abs(Z)); H = np.where(edge > 1408, np.minimum(H, 44+n1*3), H)
# lòng sông và bờ
floodplain = SEA + 1.2 + np.clip(river, 0, None)*.09 + np.clip(river-9-9*np.clip(value(sh, 70, 54), 0, 1), 0, None)**1.3*.42
soft_bank = 1-np.clip(G(cliff, 8)*1.4-.35, 0, .8); H = np.where(river < 120, np.minimum(H, floodplain)*soft_bank+H*(1-soft_bank), H)
H = np.where(river < 3, np.minimum(H, SEA+1.5), H); H = np.where(river < 0, np.minimum(H, SEA-1.2+np.clip(river, -9, 0)*.62), H)
marsh = G((region == INDEX['reedmarsh']).astype(np.float32), 10) + G((region == INDEX['lanternlake']).astype(np.float32), 10)
pool = value(sh, 34, 52)+.5*value(sh, 13, 53); H = np.where((marsh > .5) & (pool > .18) & (land > 40), np.minimum(H, SEA-.8-3*(pool-.18)), H)

print('nền khu dân cư')
def town_ground(o):
    """Mặt đất trong làng: thoải dần từ bờ nước lên sườn, hoặc cao dần vào giữa nếu là thành trên đồi."""
    r = o['radius']; d = np.hypot(X-o['x'], Z-o['z']); roll = 1.7*value(sh, 34, 62)+.8*value(sh, 15, 63)
    if o['shape'] == 'hill': return o['y'] + 15*smooth(r*1.05, r*.25, d+6*value(sh, 40, 64)) - 4 + .8*roll
    return o['y'] - 1 + np.minimum(9, np.clip(river-13, 0, None)*.10)*smooth(0, r, np.minimum(river, d*1.4)) + roll*smooth(6, 22, river)
for t, o in towns.items():
    o['shape'] = 'hill' if o['kind'] == 'capital' else 'valley'
    m = (1-smooth(o['radius']*.9, o['radius']*1.55, np.hypot(X-o['x'], Z-o['z'])+12*value(sh, 48, 61)))*smooth(3, 9, river); g_ = town_ground(o); o['_'] = (m, g_); H = H*(1-m)+g_*m
H = np.where(H > 175, 175+66*np.tanh((H-175)/85), H); H = np.clip(H, 8, 250)

print('đường')
C = 8; hc = H.reshape(S//C, C, S//C, C).mean((1, 3)); rc = river.reshape(S//C, C, S//C, C).min((1, 3)); wc = (ridge*(1-GATE)).astype(np.float32).reshape(S//C, C, S//C, C).max((1, 3)); used = np.zeros_like(hc, bool)
def astar(a, b, wall=40):
    gi = lambda p: (int((p[1]+HALF)//C), int((p[0]+HALF)//C)); s, g = gi(a), gi(b); pq = [(0, s)]; cost = {s: 0}; prev = {}
    while pq:
        _, c = heapq.heappop(pq)
        if c == g: break
        for dy in (-1, 0, 1):
            for dx in (-1, 0, 1):
                m = (c[0]+dy, c[1]+dx)
                if m == c or not (0 <= m[0] < S//C and 0 <= m[1] < S//C): continue
                L = np.hypot(dy, dx); sl = abs(hc[m]-hc[c])/L; w = 1 + (sl*1.1)**2 + (9 if rc[m] < 2 else 0) + (60 if hc[m] < SEA-.5 and rc[m] > 2 else 0) + wall*wc[m]
                if used[m]: w *= .45
                nc = cost[c]+L*w
                if nc < cost.get(m, 1e18): cost[m] = nc; prev[m] = c; heapq.heappush(pq, (nc+.45*np.hypot(m[0]-g[0], m[1]-g[1]), m))
    path = [g]
    while path[-1] != s: path.append(prev[path[-1]])
    for c in path: used[c] = True
    p = np.array([(c[1]*C-HALF+C/2, c[0]*C-HALF+C/2) for c in path[::-1]], float); p[0] = a; p[-1] = b
    return nd.gaussian_filter1d(p, 2.2, axis=0, mode='nearest')
P = lambda t: (towns[t]['x'], towns[t]['z'])
links = [('solbrook', 'dongvang'), ('dongvang', 'benlieu'), ('solbrook', 'benlieu'), ('benlieu', 'bachthanh'), ('tramay', 'chaisuong'), ('chaisuong', 'dengiay'), ('dengiay', 'torii'), ('tramay', 'torii'),
         ('dumuc', 'chovom'), ('chovom', 'chala'), ('chovom', 'hophach'), ('thong', 'suoinong'), ('thong', 'haidang'), ('suoinong', 'losuoi')]
roads = [(a, b, astar(P(a), P(b))) for a, b in links]
passes = {}
for g, (nm, a, b, k1, k2, pp) in gates.items():
    stops = [P(a), *pp, P(b)]
    for p, q in zip(stops, stops[1:]): roads.append((a, b, astar(p, q)))
    passes[g] = dict(name=nm, points=[list(p) for p in pp], opens=k2)
dr = distance([polyline(p, 3) for *_, p in roads])
near = nd.distance_transform_edt(dr > 1.5, return_distances=False, return_indices=True)
Hr = np.where(river < 4, np.maximum(H, SEA+3.2), H); Hr = G(Hr, 7)
rh = G(Hr[near[0], near[1]], 3)
cut = 1-smooth(4, 20, dr+2.5*value(sh, 20, 71)); dry = river > 2.5
H = np.where(dry, H*(1-cut)+rh*cut, H)
for o in towns.values(): m, g_ = o.pop('_'); m = m*smooth(o['radius']*1.05, o['radius']*.85, np.hypot(X-o['x'], Z-o['z'])); H = H*(1-m)+g_*m
H = H + (.3*value(sh, 3.3, 91)+.25*value(sh, 7, 92))*smooth(5, 9, dr)*smooth(3, 7, river)*np.prod([smooth(o['radius']*.9, o['radius']*1.2, np.hypot(X-o['x'], Z-o['z'])) for o in towns.values()], axis=0)   # xóa vệt bậc thang đều
IH = np.floor(H+.5).astype(np.int16)

print('lớp phủ đá, sỏi, tuyết')
Hf = G(H.astype(np.float32), 2.6); gy, gx = np.gradient(Hf); slope = np.hypot(gx, gy); curve = nd.laplace(G(H.astype(np.float32), 6))*20; nz = value(sh, 48, 81)+.3*value(sh, 17, 82)
ROCK = {i: 'rock' for i in IDS}; ROCK.update(whitestone='white', solbrook='rock', redgorge='red', amberheart='amber', quicksand='amber', claybazaar='amber', redkiln='clay', saltflat='white', saltbones='white', icebay='ice', bellglacier='ice', runeplateau='dark', hearth='dark', rift='void', jadekarst='moss', mistriver='moss', bamboo='moss', tea='moss', maple='moss')
cov = np.zeros(sh, np.uint8); C_ = list(COVER); cid = lambda n: C_.index(n)+1
rockid = np.array([cid(ROCK[i]) for i in IDS], np.uint8)[region]; cold = np.isin(region, [INDEX[i] for i in ('snowpine', 'whitehunt', 'icebay', 'runeplateau', 'bellglacier', 'hearth', 'frostvale', 'hotspring')])
dry_ = land > 3; hard = .3*cliff+.12*ridge
pick = lambda m, n: cov.__setitem__(m & dry_, cid(n))
below = nd.maximum_filter(G(FACE, 2), 11); pick((slope > .62+.12*nz) & (curve > .35) & (below > .45), 'scree')     # sỏi đá vụn dồn ở chân vách
pick((Hf > 160+22*nz) & (slope < 1.05) & ~cold, 'alpine')
rk = (FACE > .42) | (slope > 1.08+.1*nz-.5*hard); rk = nd.binary_opening(rk, np.ones((3, 3)), 2); rk = nd.binary_closing(rk, np.ones((3, 3)), 3); cov = np.where(rk & dry_, rockid, cov)
pick((Hf > 192+16*nz) & (slope < 1.25+.5*nz), 'snow'); pick((river > -.5) & (river < 4+7*np.clip(value(sh, 26, 83), 0, 1)) & (slope < .8), 'pebble')
pick((land < 34+14*nz) & (Hf < SEA+4.5+2*nz) & (slope < .7) & (river > 14), 'beach')
cov = nd.median_filter(cov, 5)
for o in towns.values(): cov[(np.hypot(X-o['x'], Z-o['z']) < o['radius']*.95) & (river > 5)] = 0
cov[(dr < 3.4)] = 0; cov[(IH < SEA)] = cid('bed')
print('biome')
bm = region.copy(); rv = (river < 2.5); bm[rv & (land > 0)] = INDEX['river']; bm[land < 4] = INDEX['storm']; bm[(IH < SEA-3) & (land < 60)] = INDEX['storm']
bm[(dr < 13) & (land > 4) & ~rv] = INDEX['road']
for t, o in towns.items(): bm[(np.hypot(X-o['x'], Z-o['z']) < o['radius']+10) & ~rv] = INDEX['town']
bq = bm[2::4, 2::4]; wall_q = ((bd < 26) & (land > -200) & (dr > 14))[2::4, 2::4]
np.savez_compressed(WORK+'/map.npz', H=IH, bm=bm, river=np.clip(river, -20, 300).astype(np.float16), road=np.clip(dr, 0, 300).astype(np.float16), region=region, land=land.astype(np.float16), wall=(bd < 26))
import orient
ROT = orient.image
for o in towns.values(): o['x'], o['z'] = -o['z'], o['x']
for o in passes.values(): o['points'] = [[-b, a] for a, b in o['points']]
Image.fromarray(ROT(np.clip(IH, 0, 255).astype(np.uint8))).save(OUTD+'/height.png', optimize=True)
Image.fromarray(ROT(cov)).save(OUTD+'/cover.png', optimize=True)
Image.fromarray(ROT(bq)).save(OUTD+'/biome.png', optimize=True)
Image.fromarray(ROT((wall_q*255).astype(np.uint8))).convert('1').save(OUTD+'/barrier.png', optimize=True)
json.dump(dict(biomes=['vaeloria:'+i for i in IDS], towns=towns, gates=passes, covers=list(COVER.values()), regions={i: dict(name=o[0], kingdom=o[1], min=o[2], max=o[3]) for i, o in {**R, **OUT, **EXTRA}.items()}), open(OUTD+'/world.json', 'w'), ensure_ascii=False, indent=1)
json.dump([[a, b, np.round(p, 1).tolist()] for a, b, p in roads], open(WORK+'/roads.json', 'w'))
print(json.dumps(towns, ensure_ascii=False)); print(passes)

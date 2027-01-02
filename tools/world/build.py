"""Dựng mọi công trình rồi ghi ra data/vaeloria/world/baked. Chạy: python3 build.py"""
import json, math, os, importlib
from kit import *
import solbrook, lang, places, diadanh, aurelia, hoi2, kinhdo, wild, duongxa
OUT = os.environ.get('BAKED', os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data/vaeloria/world/baked'))
import gian
# Mỗi cụm dựng bằng tọa độ viết tay của riêng nó rồi dời cả cụm sang chỗ mới. Thứ tự trong cụm là thứ tự đè lên nhau.
CUM = dict(
    solbrook=((lang if os.environ.get('LANG_MOI') else solbrook).layout, places.layout, hoi2.vuonthuoc), dongvang=(diadanh.trai, aurelia.dongvang, hoi2.dongcan, hoi2.vetlon),
    benlieu=(aurelia.benlieu, hoi2.ngap), cuadap=(diadanh.cuadap, hoi2.dapdo), rungphong=(diadanh.phong, hoi2.vethuou), coigio=(diadanh.coigio, hoi2.vetung),
    damsay=(diadanh.damsay, hoi2.cong, hoi2.vetcoc), moda=(diadanh.moda,), bachthanh=(aurelia.bachthanh, hoi2.hamtrang, hoi2.hocvien, hoi2.xuongduc, kinhdo.layout), deosuong=(hoi2.deosuong,))
def dung(w, fns):
    """Chạy hai lượt: lượt đầu chỉ đo đất rồi san nền, lượt sau mới đặt khối."""
    w.dry = True; A = {}
    for f in fns: f(w)
    w.grade(); w.dry = False; w.clear()
    for f in fns: A.update(f(w) or {})
    return A
def thoai():
    """Chỗ nào mặt đường dựng thành bậc cao hơn một khối thì gọt thành dốc đi bộ được. Chừa sông và công trình."""
    H = HM.a; G = H.astype(float); W = np.zeros(H.shape, np.float32); M = np.zeros(H.shape, np.float32); n = 0
    for r in json.load(open(WORK+'/roads.json')):
        P = np.array(next(a for a in r if isinstance(a, list)), float)[:, :2]; q = np.concatenate([a+(b-a)*np.arange(k)[:, None]/k for a, b in zip(P, P[1:]) for k in [max(1, int(np.hypot(*(b-a))/.9))]])
        I = np.round(q).astype(int)+HALF; h = H[I[:, 1], I[:, 0]].astype(float); cao, thap = h.copy(), h.copy(); d = .45
        for i in range(1, len(h)): cao[i] = max(cao[i], cao[i-1]-d); thap[i] = min(thap[i], thap[i-1]+d)
        for i in range(len(h)-2, -1, -1): cao[i] = max(cao[i], cao[i+1]-d); thap[i] = min(thap[i], thap[i+1]+d)
        m = (cao+thap)/2; xau = np.where(np.abs(np.diff(h)) > 1)[0]; chon = {j for i in xau for j in range(max(0, i-14), min(len(h), i+15))}
        for i in sorted(chon):
            x, z = I[i]; u = (slice(z-7, z+8), slice(x-7, x+8)); b, a = np.mgrid[-7:8, -7:8]; k = np.clip((7-np.hypot(a, b))/4, 0, 1); hon = k > W[u]; M[u] = np.where(hon, m[i], M[u]); W[u] = np.maximum(W[u], k); n += 1
    W[(RIVER.a < 3.5) | wild.XAY] = 0; HM.a[:] = np.round(G*(1-W)+M*W).astype(H.dtype); print('  gọt dốc', n, 'điểm trên đường')
w = World(); anchors = {}; CHI = os.environ.get('CHI')      # CHI=bachthanh: chỉ dựng một cụm để xem thử, nhớ đặt BAKED sang chỗ khác
for k, fns in CUM.items():
    if CHI and k not in CHI.split(','): continue
    Khung.OFF = d = gian.doi(k); c = World(); A = dung(c, fns); Khung.OFF = (0, 0)
    trung = {k for k in set(A) & set(anchors) if not k.startswith('quantro_bed')}; assert not trung, ('tên điểm mốc trùng', trung)
    w.gop(c, *d); anchors.update({n: [v[0]+d[0], v[1], v[2]+d[1], *v[3:]] for n, v in A.items()}); print(' cụm', k, d, len(c.b))
if not CHI:
    from scipy.ndimage import maximum_filter
    X_ = np.zeros(HM.a.shape, bool); K_ = np.array([(z, x) for x, _, z in w.b])+HALF; X_[K_[:, 0], K_[:, 1]] = True; wild.XAY = maximum_filter(X_, 28)
    thoai()
    wild.mo_dau(); c = World(); c.giu_duong = True; A = dung(c, (duongxa.layout, wild.layout)); w.gop(c, 0, 0); anchors.update(A); aurelia.roads(w)
PLANTS = ('grass', 'tall_grass', 'fern', 'large_fern')
BLOCK_CLEAR = ('grass', 'tall_grass', 'fern', 'large_fern', 'dandelion', 'poppy', 'cornflower', 'oxeye_daisy', 'azure_bluet', 'dirt', 'grass_block', 'coarse_dirt', 'cobblestone_stairs', 'stone_brick_stairs', 'mossy_cobblestone', 'azalea_leaves', 'flowering_azalea_leaves', 'oak_leaves', 'birch_leaves', 'spruce_leaves')
def clear_doors(w):
    """Dọn sạch hành lang ngay trước mọi cửa ngoài để không còn đất, bậc thang đường hay bụi cây chặn cửa nhà."""
    n = 0
    for px, py, pz, ox, oz in w.doors:
        # Bỏ qua cửa trong nhà (phía trước có trần/sàn nhà che ngay trên đầu)
        if any((px+ox, yy, pz+oz) in w.b and w.b[px+ox, yy, pz+oz] != 'air' for yy in range(py+3, py+7)):
            continue
        sx, sz = -oz, ox
        for dist in (1, 2):
            for lat in (-1, 0, 1):
                if dist == 2 and lat != 0: continue
                x, z = px+ox*dist+sx*lat, pz+oz*dist+sz*lat
                g = int(HM.a[z+HALF, x+HALF])
                lim = py-1 if dist == 1 else py
                if g > lim and RIVER.a[z+HALF, x+HALF] >= 2.5:
                    HM.a[z+HALF, x+HALF] = lim; n += 1
                for yy in (py, py+1, py+2):
                    st = w.b.get((x, yy, z))
                    if st is None:
                        if g >= yy: w.b[x, yy, z] = 'air'
                    elif st.split('[')[0] in BLOCK_CLEAR:
                        w.b[x, yy, z] = 'air'; n += 1
    print('  dọn hành lang cửa:', len(w.doors), 'cửa,', n, 'ô')
clear_doors(w)
for v in anchors.values():       # chỗ người đứng thì cỏ bị giẫm rạp
    if isinstance(v, (list, tuple)) and len(v) >= 3:
        X, Y, Z = int(math.floor(v[0])), int(v[1]), int(math.floor(v[2]))
        for x in range(X-2, X+3):
            for z in range(Z-2, Z+3):
                if abs(x-X)+abs(z-Z) < 4 and w.ground(x, z) in (Y-2, Y-1, Y):
                    for y in (Y-1, Y, Y+1, Y+2):
                        if y > max(62, w.ground(x, z)) and w.b.get((x, y, z), 'grass').split('[')[0] in PLANTS: w.b[x, y, z] = 'air'
import orient, modpack
w.save(OUT); json.dump({k: orient.point(v) for k, v in anchors.items()}, open(OUT+'/anchors.json', 'w'), indent=0); modpack.run(OUT)
from PIL import Image
if CHI: np.save(WORK+'/H_final.npy', HM.a); raise SystemExit
RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data/vaeloria/world'); Image.fromarray(orient.image(HM.a).clip(0, 255).astype(np.uint8)).save(RES+'/height.png', optimize=True)
np.save(WORK+'/H_final.npy', HM.a)

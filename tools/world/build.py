"""Dựng mọi công trình rồi ghi ra data/vaeloria/world/baked. Chạy: python3 build.py"""
import json, math, os, importlib
from kit import *
import solbrook, places, diadanh, aurelia, hoi2, kinhdo, wild, duongxa
OUT = os.environ.get('BAKED', os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data/vaeloria/world/baked'))
import gian
# Mỗi cụm dựng bằng tọa độ viết tay của riêng nó rồi dời cả cụm sang chỗ mới. Thứ tự trong cụm là thứ tự đè lên nhau.
CUM = dict(
    solbrook=(solbrook.layout, places.layout, hoi2.vuonthuoc), dongvang=(diadanh.trai, aurelia.dongvang, hoi2.dongcan, hoi2.vetlon),
    benlieu=(aurelia.benlieu, hoi2.ngap), cuadap=(diadanh.cuadap, hoi2.dapdo), rungphong=(diadanh.phong, hoi2.vethuou), coigio=(diadanh.coigio, hoi2.vetung),
    damsay=(diadanh.damsay, hoi2.cong, hoi2.vetcoc), moda=(diadanh.moda,), bachthanh=(aurelia.bachthanh, hoi2.hamtrang, hoi2.hocvien, hoi2.xuongduc, kinhdo.layout), deosuong=(hoi2.deosuong,))
def dung(w, fns):
    """Chạy hai lượt: lượt đầu chỉ đo đất rồi san nền, lượt sau mới đặt khối."""
    w.dry = True; A = {}
    for f in fns: f(w)
    w.grade(); w.dry = False; w.clear()
    for f in fns: A.update(f(w) or {})
    return A
w = World(); anchors = {}; CHI = os.environ.get('CHI')      # CHI=bachthanh: chỉ dựng một cụm để xem thử, nhớ đặt BAKED sang chỗ khác
for k, fns in CUM.items():
    if CHI and k not in CHI.split(','): continue
    Khung.OFF = d = gian.doi(k); c = World(); A = dung(c, fns); Khung.OFF = (0, 0)
    trung = {k for k in set(A) & set(anchors) if not k.startswith('quantro_bed')}; assert not trung, ('tên điểm mốc trùng', trung)
    w.gop(c, *d); anchors.update({n: [v[0]+d[0], v[1], v[2]+d[1], *v[3:]] for n, v in A.items()}); print(' cụm', k, d, len(c.b))
if not CHI:
    from scipy.ndimage import maximum_filter
    X_ = np.zeros(HM.a.shape, bool); K_ = np.array([(z, x) for x, _, z in w.b])+HALF; X_[K_[:, 0], K_[:, 1]] = True; wild.XAY = maximum_filter(X_, 25)
    wild.mo_dau(); c = World(); A = dung(c, (duongxa.layout, wild.layout)); w.gop(c, 0, 0); anchors.update(A); aurelia.roads(w)
PLANTS = ('grass', 'tall_grass', 'fern', 'large_fern')
for v in anchors.values():       # chỗ người đứng thì cỏ bị giẫm rạp
    if isinstance(v, (list, tuple)) and len(v) >= 3:
        X, Y, Z = int(math.floor(v[0])), int(v[1]), int(math.floor(v[2]))
        for x in range(X-2, X+3):
            for z in range(Z-2, Z+3):
                if abs(x-X)+abs(z-Z) < 4 and w.ground(x, z) in (Y-2, Y-1, Y):
                    for y in (Y-1, Y, Y+1, Y+2):
                        if y > w.ground(x, z) and w.b.get((x, y, z), 'grass').split('[')[0] in PLANTS: w.b[x, y, z] = 'air'
import orient, modpack
w.save(OUT); json.dump({k: orient.point(v) for k, v in anchors.items()}, open(OUT+'/anchors.json', 'w'), indent=0); modpack.run(OUT)
from PIL import Image
if CHI: np.save(WORK+'/H_final.npy', HM.a); raise SystemExit
RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data/vaeloria/world'); Image.fromarray(orient.image(HM.a).clip(0, 255).astype(np.uint8)).save(RES+'/height.png', optimize=True)
np.save(WORK+'/H_final.npy', HM.a)

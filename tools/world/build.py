"""Dựng mọi công trình rồi ghi ra data/vaeloria/world/baked. Chạy: python3 build.py"""
import json, math, os, importlib
from kit import *
import solbrook, places, diadanh, aurelia, hoi2, wild
OUT = os.environ.get('BAKED', os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data/vaeloria/world/baked'))
w = World(); anchors = {}
SITES = (solbrook, places, diadanh, *aurelia.SITES, hoi2, wild)
w.dry = True
for m in SITES: m.layout(w)
w.grade(); w.dry = False; w.clear()
for m in SITES: anchors.update(m.layout(w))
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
w.save(OUT); json.dump({k: orient.point(v) for k, v in anchors.items()}, open(OUT+'/anchors.json', 'w'), indent=0)
modpack.run(OUT)       # đổi bàn ghế, cỏ hoa sang khối của các mod trong modpack
from PIL import Image
RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data/vaeloria/world'); Image.fromarray(orient.image(HM).clip(0, 255).astype(np.uint8)).save(RES+'/height.png', optimize=True)
np.save(WORK+'/H_final.npy', HM)

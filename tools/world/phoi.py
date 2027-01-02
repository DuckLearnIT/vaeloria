"""Ảnh phối cảnh một khoảnh đã dựng, khỏi mở game: python3 phoi.py ra.png cụm|- x0 z0 x1 z1 [hướng nhìn 0..3] [cắt ở y] [cỡ]
Tọa độ theo bản vẽ của cụm như nhin.py. Cắt ở y thì bỏ mọi khối từ y trở lên để xem trong nhà. Hướng 0 nhìn từ góc x nhỏ z lớn... xoay dần 90 độ."""
import gzip, os, struct, sys
import numpy as np
from PIL import Image, ImageDraw
import gian
from nhin import BAKED, mau
from paths import WORK
from regions import HALF
def doc3(x0, z0, x1, z1, cat):
    pal = open(BAKED+'/palette.txt').read().split('\n'); B = {}
    for rx in range(-z1 >> 7, (-z0 >> 7)+1):
        for rz in range(x0 >> 7, (x1 >> 7)+1):
            p = f'{BAKED}/r_{rx}_{rz}.bin'
            if not os.path.exists(p): continue
            b = gzip.open(p).read(); o = 4
            for _ in range(struct.unpack_from('>i', b)[0]):
                cx, cz, n = struct.unpack_from('>hhi', b, o); o += 8
                for _ in range(n):
                    q, y, ln, i = struct.unpack_from('>BhhH', b, o); o += 7; gx, gz = cx*16+(q >> 4), cz*16+(q & 15); x, z = gz, -gx-1
                    if x0 <= x < x1 and z0 <= z < z1:
                        for k in range(y, min(y+ln, cat)): B[x, k, z] = pal[i]
                for w in (6, 24):
                    k, = struct.unpack_from('>i', b, o); o += 4
                    for _ in range(k): o += w; ln, = struct.unpack_from('>i', b, o); o += 4+ln
    return B
DET = ('short_grass', 'fern', 'tulip', 'bluet', 'daisy', 'poppy', 'dandelion', 'cornflower', 'allium', 'wildflower', 'bell', 'anemone', 'melic', 'oat_grass', 'heather', 'blossoms', 'lily', 'curtain', 'light[')
def ve(out, cum, x0, z0, x1, z1, huong=0, cat=999, s=8):
    a, b = gian.doi(cum) if cum != '-' else (0, 0); B = doc3(x0+a, z0+b, x1+a, z1+b, cat); H = np.load(WORK+'/H_final.npy'); nx, nz = x1-x0, z1-z0
    V = {}
    for i in range(nx):
        for j in range(nz):
            g = int(H[j+z0+b+HALF, i+x0+a+HALF])
            for y in range(max(58, g-3), min(max(g, 62)+1, cat)): V[i, y, j] = (118, 152, 82) if y == g else (70, 120, 190) if y > g else (124, 92, 64)
    for (x, y, z), st in B.items():
        k = (x-x0-a, y, z-z0-b)
        if st.split('[')[0].split(':')[-1] in ('air', 'cave_air', 'light'): V.pop(k, None)
        elif not any(d in st for d in DET): V[k] = mau(st)
    W_, D_ = (nx, nz) if huong % 2 == 0 else (nz, nx)
    rot = [lambda x, z: (x, z), lambda x, z: (z, nx-1-x), lambda x, z: (nx-1-x, nz-1-z), lambda x, z: (nz-1-z, x)][huong]
    P = {}
    for (x, y, z), c in V.items(): u, v = rot(x, z); P[u, y, v] = c
    if not P: return
    ys = [k[1] for k in P]; y0, y9 = min(ys), max(ys); im = Image.new('RGB', ((W_+D_)*s+20, (W_+D_)*s//2+(y9-y0+2)*s+20), (190, 214, 236)); d = ImageDraw.Draw(im); ox = D_*s+10; oy = (y9-y0+1)*s+10
    for (u, y, v), c in sorted(P.items(), key=lambda q: (q[0][0]+q[0][2], q[0][1])):
        t, l, r = (u, y+1, v) not in P, (u, y, v+1) not in P, (u+1, y, v) not in P
        if not (t or l or r): continue
        X, Y = ox+(u-v)*s, oy+(u+v)*s//2-(y-y0)*s; f = lambda k: tuple(int(min(255, q*k)) for q in c)
        if t: d.polygon([(X, Y-s), (X+s, Y-s+s//2), (X, Y), (X-s, Y-s+s//2)], fill=f(1.08))
        if l: d.polygon([(X-s, Y-s+s//2), (X, Y), (X, Y+s), (X-s, Y+s//2)], fill=f(.82))
        if r: d.polygon([(X, Y), (X+s, Y-s+s//2), (X+s, Y+s//2), (X, Y+s)], fill=f(.64))
    im.save(out); print(out, im.size)
if __name__ == '__main__':
    t = [int(q) for q in sys.argv[3:]]; ve(sys.argv[1], sys.argv[2], *t[:4], *(t[4:5] or [0]), *(t[5:6] or [999]), *(t[6:7] or [8]))

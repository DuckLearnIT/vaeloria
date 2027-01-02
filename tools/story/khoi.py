"""Nhìn khối của bản đồ mà không mở game, để đặt máy quay và diễn viên.
  python3 khoi.py cat x0 z0 x1 z1 y [y2...]   in lát cắt ngang (# khối che hình, + vật thấp, . trống)
  python3 khoi.py ten x0 y0 z0 x1 y1 z1       tên từng khối trong hộp
  python3 khoi.py do [cảnh...]                soi đường máy quay: máy có chui vào khối không, có gì chắn giữa máy và điểm nhìn không
"""
import gzip, io, json, math, os, struct, sys
import numpy as np
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); W = os.environ.get('WORLD', HERE+'/../../src/main/resources/data/vaeloria/world')
PAL = open(W+'/baked/palette.txt', encoding='utf-8').read().split('\n'); H = np.array(Image.open(W+'/height.png')); HALF = H.shape[0]//2; REG = {}
THIN = ('air', 'cave_air', 'water', 'light', 'vine', 'snow', 'rail', 'torch', 'wall_torch', 'barrier'); SOFT = ('grass', 'fern', 'flower', 'tulip', 'daisy', 'poppy', 'allium', 'bluet', 'dandelion', 'cornflower', 'carpet', 'button', 'pressure_plate', 'sapling', 'bush', 'rose', 'lilac', 'peony', 'wheat', 'carrots', 'potatoes', 'beetroots', 'reed', 'cattail', 'mushroom', 'petals', 'sugar_cane', 'kelp', 'seagrass', 'roots', 'glow_lichen', 'chime', 'ivy', 'mist', 'fog')
def region(rx, rz):
    if (rx, rz) in REG: return REG[rx, rz]
    out = REG[rx, rz] = {}; f = f'{W}/baked/r_{rx}_{rz}.bin'
    if not os.path.exists(f): return out
    b = io.BytesIO(gzip.decompress(open(f, 'rb').read())); rd = lambda s: struct.unpack(s, b.read(struct.calcsize(s)))
    for _ in range(rd('>i')[0]):
        cx, cz, n = rd('>hhi')
        for _ in range(n):
            p, y, l, k = rd('>BhhH')
            for i in range(l): out[cx*16+(p >> 4), y+i, cz*16+(p & 15)] = k
        for _ in range(rd('>i')[0]): *_, l = rd('>hhhi'); b.read(l)
        for _ in range(rd('>i')[0]): *_, l = rd('>dddi'); b.read(l)
    return out
def get(x, y, z):
    x, y, z = (math.floor(v) for v in (x, y, z)); k = region(x >> 7, z >> 7).get((x, y, z))
    if k is not None: return PAL[k]
    h = int(H[z+HALF, x+HALF]); return 'minecraft:stone' if y <= h else 'minecraft:water' if y < 63 else 'minecraft:air'
def kind(x, y, z):
    n = get(x, y, z).split('[')[0].split(':')[-1]
    return '.' if n in THIN else '+' if any(s in n for s in SOFT) and 'block' not in n else '#'
def cat(x0, z0, x1, z1, y):
    print(f'y={y}  x từ {x0} tới {x1}'); print('      '+''.join(str(abs(x) // 10 % 10) if x % 10 == 0 else ' ' for x in range(x0, x1+1))); print('      '+''.join(str(abs(x) % 10) for x in range(x0, x1+1)))
    for z in range(z0, z1+1): print(f'{z:5d} '+''.join(kind(x, y, z) for x in range(x0, x1+1)))
def along(pts, k):   # giống Film.along
    n = len(pts)-1
    if n == 0: return pts[0]
    L = [max(1e-3, math.dist(pts[i], pts[i+1])) for i in range(n)]; w = k*sum(L); i = 0
    while i < n-1 and w > L[i]: w -= L[i]; i += 1
    u = min(1, max(0, w/L[i])); b, c = pts[i], pts[i+1]; out = []
    for j in range(3):
        m0 = c[j]-b[j] if i == 0 else (c[j]-pts[i-1][j])/(L[i-1]+L[i])*L[i]; m1 = c[j]-b[j] if i == n-1 else (pts[i+2][j]-b[j])/(L[i]+L[i+1])*L[i]
        out.append((2*u**3-3*u*u+1)*b[j]+(u**3-2*u*u+u)*m0+(-2*u**3+3*u*u)*c[j]+(u**3-u*u)*m1)
    return out
def soi(name, film):
    bad = []
    for i, s in enumerate(film['shots']):
        end = film['shots'][i+1]['t'] if i+1 < len(film['shots']) else film['length']; seen = set()
        for q in range(41):
            k = q/40; e = s.get('ease'); k = k*k*(3-2*k) if e == 'inout' else 1-(1-k)**2 if e == 'out' else k*k if e == 'in' else k; c, l = along(s['path'], k), along(s['look'], k); t = round(s['t']+(end-s['t'])*q/40, 1)
            for d in ((0, 0, 0), (.25, 0, 0), (-.25, 0, 0), (0, .2, 0), (0, -.2, 0), (0, 0, .25), (0, 0, -.25)):
                if kind(c[0]+d[0], c[1]+d[1], c[2]+d[2]) == '#' and 'trong' not in seen: seen.add('trong'); bad.append(f'{name} máy {i+1}, giây {t}: máy chạm {get(c[0]+d[0], c[1]+d[1], c[2]+d[2])} ở {[round(v, 1) for v in c]}')
            D = math.dist(c, l); far = min(D, 40)
            for m in range(1, int(far*4)):
                p = [c[j]+(l[j]-c[j])*m/4/D for j in range(3)]
                if kind(*p) == '#' and m/4 < far-1.2:
                    if 'che' not in seen: seen.add('che'); bad.append(f'{name} máy {i+1}, giây {t}: cách máy {m/4:.1f} khối có {get(*p)} chắn')
                    break
    return bad
if __name__ == '__main__':
    a = sys.argv[1:]
    if a[0] == 'cat': x0, z0, x1, z1, *ys = map(int, a[1:]); [cat(x0, z0, x1, z1, y) for y in ys]
    elif a[0] == 'ten':   # tên từng khối trong một hộp: ten x0 y0 z0 x1 y1 z1
        x0, y0, z0, x1, y1, z1 = map(int, a[1:])
        for y in range(y0, y1+1):
            for z in range(z0, z1+1):
                r = [(x, get(x, y, z).split(':')[-1]) for x in range(x0, x1+1)]; r = [f'{x}:{n}' for x, n in r if n != 'air']
                if r: print(y, z, ' '.join(r))
    else:
        F = json.load(open(HERE+'/../../src/main/resources/data/vaeloria/story/films.json'))['films']
        for n in a[1:] or F: print('\n'.join(soi(n, F[n])) or f'{n}: thông')

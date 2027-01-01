"""Cây dáng thật: thân thon, rễ loe, cành chia nhánh, tán từng cụm. Mỗi loài vài dáng, lưu thành mẫu cho game đặt lại. Chạy: python3 trees.py"""
import gzip, json, math, os, random, struct
import numpy as np
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data/vaeloria/world')
class Tree:
    def __init__(self, wood, leaf, seed): self.b = {}; self.wood, self.leaf = wood, leaf; self.r = random.Random(seed); self.tips = []
    def wood_at(self, x, y, z, axis='y'): self.b[round(x), round(y), round(z)] = f'{self.wood}_wood[axis={axis}]'
    def limb(self, p, d, length, rad, depth=0, droop=0., wander=.16, split=(2, 3), spread=.75, shrink=.62, twig=2.2):
        """Một cành đi theo hướng d, thon dần rồi chia nhánh ở ngọn."""
        r = self.r; p = np.array(p, float); d = np.array(d, float); d /= np.linalg.norm(d); n = max(2, int(length*1.6)); st = length/n
        for i in range(n):
            t = i/n; R = rad*(1-.45*t); ax = 'xyz'[int(np.argmax(np.abs(d)))]
            if R < .75: self.wood_at(*p, ax)
            else:
                k = math.ceil(R)
                for a in range(-k, k+1):
                    for b in range(-k, k+1):
                        if a*a+b*b <= R*R: self.wood_at(p[0]+a, p[1], p[2]+b, 'y') if abs(d[1]) > .5 else self.wood_at(p[0]+(0 if ax == 'x' else a), p[1]+b, p[2]+(0 if ax == 'z' else a), ax)
            d = d+np.array([r.gauss(0, wander), r.gauss(0, wander*.5)-droop, r.gauss(0, wander)]); d /= np.linalg.norm(d); p = p+d*st
        if length < twig or depth > 4: self.tips.append((*p, depth)); return p
        k = r.randint(*split); a0 = r.random()*math.tau
        for i in range(k):
            a = a0+i*math.tau/k+r.gauss(0, .3); s = spread*r.uniform(.8, 1.2); side = np.array([math.cos(a)*s, r.uniform(-.05, .35), math.sin(a)*s])
            self.limb(p, d+side, length*shrink*r.uniform(.85, 1.15), rad*.62, depth+1, droop, wander, split, spread, shrink, twig)
        return p
    def roots(self, rad, n=5, reach=2.2):
        for i in range(n):
            a = i*math.tau/n+self.r.gauss(0, .3); L = rad+reach*self.r.uniform(.6, 1.2)
            for t in np.linspace(rad*.6, L, 5): y = max(0, 1.7*(1-(t-rad*.6)/(L-rad*.6))); [self.wood_at(math.cos(a)*t, k, math.sin(a)*t) for k in range(-2, int(y+.5)+1)]
    def leafball(self, x, y, z, rx, ry, keep=.9, leaf=None):
        x, y, z = round(x), round(y), round(z); k = math.ceil(rx); q = math.ceil(ry)
        for a in range(-k, k+1):
            for b in range(-q, q+1):
                for c in range(-k, k+1):
                    e = (a*a+c*c)/(rx*rx)+b*b/(ry*ry)
                    if e <= 1 and (e < .55 or self.r.random() < keep*(1.45-e*.85)): self.b.setdefault((x+a, y+b, z+c), (leaf or self.leaf)+'_leaves[persistent=true]')
def broadleaf(seed, wood, leaf, h, rad, crown, spread=.8, ball=(2.6, 1.9), split=(2, 3), roots=True, low=.45, shrink=.66, droop=0., keep=.9):
    """Sồi, phong, dẻ: thân ngắn, tán rộng nhiều cụm."""
    t = Tree(wood, leaf, seed); r = t.r
    if roots: t.roots(rad)
    [t.wood_at(a, -k, c) for k in range(1, 4) for a in range(-int(rad), int(rad)+1) for c in range(-int(rad), int(rad)+1)]
    top = t.limb((0, 0, 0), (r.gauss(0, .07), 1, r.gauss(0, .07)), h*low, rad, droop=droop, split=split, spread=spread, shrink=min(.58, crown/(h*low)*.5), twig=2.6)
    for x, y, z, _ in t.tips: t.leafball(x, y+.4, z, ball[0]*r.uniform(.85, 1.2), ball[1]*r.uniform(.85, 1.2), keep)
    return t
def conifer(seed, wood, leaf, h, rad, width, base=.18, gap=2, sag=.35):
    """Vân sam, linh sam: thân thẳng, từng tầng cành rủ, nhọn ở ngọn."""
    t = Tree(wood, leaf, seed); r = t.r; t.roots(rad, 4, 1.2) if rad >= .8 else None
    lean = (r.gauss(0, .02), r.gauss(0, .02))
    for y in range(-3, h):
        R = rad*(1-y/h) if y > 0 else rad; k = math.ceil(R) if R >= .75 else 0
        for a in range(-k, k+1):
            for c in range(-k, k+1):
                if a*a+c*c <= max(R*R, .1): t.wood_at(lean[0]*y+a, y, lean[1]*y+c)
    y = int(h*base)
    while y < h:
        f = 1-(y-h*base)/(h*(1-base)); L = max(.6, width*f**.85*r.uniform(.85, 1.15)); n = max(4, int(L*2.3)); a0 = r.random()*math.tau
        for i in range(n):
            a = a0+i*math.tau/n+r.gauss(0, .12); l = L*r.uniform(.8, 1.12)
            for s in np.arange(0, l+.01, .7):
                x, z, yy = lean[0]*y+math.cos(a)*s, lean[1]*y+math.sin(a)*s, y-sag*s*(.5+.5*s/max(l, 1))+.4
                if s < l*.55 and l > 2.6: t.wood_at(x, yy, z, 'x' if abs(math.cos(a)) > .7 else 'z')
                w = .9*(1-s/(l+.6))
                for q in (-1, 0, 1):
                    if q == 0 or w > .35: t.b.setdefault((round(x-math.sin(a)*q), round(yy), round(z+math.cos(a)*q)), leaf+'_leaves[persistent=true]')
                if s < l*.6: t.b.setdefault((round(x), round(yy)+1, round(z)), leaf+'_leaves[persistent=true]')
        y += gap if f > .35 else 1
    for y in range(h-1, h+2): t.b.setdefault((round(lean[0]*y), y, round(lean[1]*y)), leaf+'_leaves[persistent=true]')
    return t
def birch(seed, h):
    t = Tree('birch', 'birch', seed); r = t.r; x = z = 0.; dx, dz = r.gauss(0, .05), r.gauss(0, .05)
    for y in range(-3, h): t.b[round(x), y, round(z)] = 'birch_log[axis=y]'; x += dx*(y > 0); z += dz*(y > 0)
    for y in range(int(h*.35), h, 2):
        f = 1-(y-h*.35)/(h*.65); a = r.random()*math.tau; L = 1.2+2.3*f*r.uniform(.7, 1.1); bx, bz = dx*y+math.cos(a)*L, dz*y+math.sin(a)*L
        if L > 2: t.wood_at(dx*y+math.cos(a), y+.4, dz*y+math.sin(a), 'x' if abs(math.cos(a)) > .7 else 'z')
        t.leafball(bx, y+1, bz, 1.5+.7*f, 1.3, .8)
    t.leafball(dx*h, h, dz*h, 1.7, 2.2, .85); return t
def willow(seed, h, rad=1.3):
    t = broadleaf(seed, 'natures_spirit:willow', 'natures_spirit:willow', h, rad, h*.75, spread=1.0, ball=(2.6, 1.7), split=(3, 4)); r = t.r
    for (x, y, z), s in list(t.b.items()):
        if 'leaves' in s and (x, y-1, z) not in t.b and x*x+z*z > 9 and r.random() < .5:
            for k in range(1, r.randint(3, 7)):
                if y-k < 1 or (x, y-k, z) in t.b: break
                t.b[x, y-k, z] = s
    return t
def dead(seed, h, wood='spruce'):
    t = Tree(wood, 'oak', seed); t.roots(.9, 4, 1.5); t.limb((0, 0, 0), (t.r.gauss(0, .12), 1, t.r.gauss(0, .12)), h*.55, .9, wander=.28, split=(2, 3), spread=.9, shrink=.6, twig=2); return t
def bushy(seed, leaf, w=2.2, flower=None):
    t = Tree('oak', leaf, seed); t.wood_at(0, 0, 0)
    for i in range(3): t.leafball(t.r.uniform(-w*.5, w*.5), t.r.uniform(.2, .9), t.r.uniform(-w*.5, w*.5), w*t.r.uniform(.55, .85), 1.3, .8, flower if flower and i == 1 else None)
    t.b = {k: v for k, v in t.b.items() if k[1] >= -1}; return t
def boulder(seed, R, mats):
    t = Tree('oak', 'oak', seed); r = t.r; ph = [r.uniform(0, 6) for _ in range(6)]; sx, sy, sz = r.uniform(.8, 1.3), r.uniform(.6, .95), r.uniform(.8, 1.3); k = math.ceil(R*1.4)
    for x in range(-k, k+1):
        for y in range(-3, k+1):
            for z in range(-k, k+1):
                d = math.sqrt((x/sx)**2+(y/sy)**2+(z/sz)**2)+.35*math.sin(x*1.1+ph[0])*math.cos(z*1.3+ph[1])+.25*math.sin(y*1.7+ph[2])
                if d < R: v = math.sin(x*.7+ph[3])+math.sin(y*.9+ph[4])+math.sin(z*.8+ph[5]); t.b[x, y, z] = mats[min(len(mats)-1, int((v+3)/6*len(mats)))]
    return t
def log_(seed, wood='oak'):
    t = Tree(wood, 'oak', seed); n = t.r.randint(5, 9)
    for i in range(n): t.b[i-n//2, 0, 0] = f'{wood}_log[axis=x]'; (t.b.__setitem__((i-n//2, 1, 0), 'moss_carpet') if t.r.random() < .5 else None)
    return t
STONE = ['stone', 'andesite', 'stone', 'mossy_cobblestone', 'cobblestone', 'stone']; WHITE = ['calcite', 'diorite', 'calcite', 'calcite', 'diorite']
R_ = range; NS = 'natures_spirit:'     # phong và liễu dùng khối của mod Nature's Spirit
MAPLE = [NS+c+'_maple' for c in ('red', 'orange', 'yellow', 'orange')]
SPECIES = {
 'oak':        [broadleaf(s, 'oak', 'oak', h, 1.05, h*.55, .85) for s, h in ((1, 11), (2, 12), (3, 13), (4, 10))],
 'oak_old':    [broadleaf(s, 'oak', 'oak', h, 1.9, h*.72, .95, (3.1, 2.2), (3, 4)) for s, h in ((11, 17), (12, 19), (13, 16))],
 'oak_small':  [broadleaf(s, 'oak', 'oak', 7, .6, 4, .8, (2.2, 1.7), roots=False) for s in R_(21, 25)],
 'birch':      [birch(s, h) for s, h in ((31, 11), (32, 13), (33, 14), (34, 10))],
 'maple':      [broadleaf(s, NS+'maple', MAPLE[s % 4], h, 1.05, h*.52, .7, (2.7, 2.2), low=.5) for s, h in ((41, 13), (42, 15), (43, 14), (44, 12))],
 'maple_old':  [broadleaf(s, NS+'maple', MAPLE[s % 2], h, 1.9, h*.68, .85, (3.1, 2.4), (3, 4)) for s, h in ((51, 20), (52, 22), (53, 18))],
 'willow':     [willow(s, h) for s, h in ((61, 13), (62, 15), (63, 12))],
 'spruce':     [conifer(s, 'spruce', 'spruce', h, .8, w) for s, h, w in ((71, 17, 4.2), (72, 21, 4.8), (73, 14, 3.6), (74, 19, 4.0))],
 'spruce_old': [conifer(s, 'spruce', 'spruce', h, 1.6, w, .22) for s, h, w in ((81, 30, 6.5), (82, 34, 7))],
 'pine':       [conifer(s, 'spruce', 'spruce', h, .8, w, .5, 2, .1) for s, h, w in ((91, 18, 3.8), (92, 21, 4.2), (93, 16, 3.4))],
 'dead':       [dead(s, h) for s, h in ((101, 10), (102, 12), (103, 9))],
 'bush':       [bushy(s, l) for s, l in ((111, 'oak'), (112, 'oak'), (113, 'azalea'), (114, 'oak'))],
 'bush_flower':[bushy(s, 'azalea', 2, 'flowering_azalea') for s in (121, 122, 123)],
 'boulder':    [boulder(s, R, STONE) for s, R in ((131, 1.8), (132, 2.6), (133, 3.4), (134, 1.5), (135, 2.2))],
 'boulder_white': [boulder(s, R, WHITE) for s, R in ((141, 1.8), (142, 2.8), (143, 3.8), (144, 2.2))],
 'log':        [log_(s, w) for s, w in ((151, 'oak'), (152, 'birch'), (153, 'spruce'))],
 'cherry':     [broadleaf(s, 'cherry', 'cherry', h, .9, h*.6, 1.0, (3.0, 1.7), (3, 4)) for s, h in ((161, 10), (162, 11), (163, 12))],
}
def write():
    pal = {}; o = bytearray(); o += struct.pack('>h', len(SPECIES))
    for n, vs in SPECIES.items():
        e = n.encode(); o += struct.pack('>h', len(e))+e+struct.pack('>h', len(vs))
        for t in vs:
            o += struct.pack('>i', len(t.b))
            for (x, y, z), s in sorted(t.b.items(), key=lambda q: ('leaves' in q[1], q[0][1], q[0])): assert abs(x) < 16 and abs(z) < 16, (n, x, z); o += struct.pack('>bbbh', x, y, z, pal.setdefault(s, len(pal)))
    open(OUT+'/trees.bin', 'wb').write(gzip.compress(bytes(o), 9, mtime=0)); open(OUT+'/trees.txt', 'w').write('\n'.join(pal))
    print({n: (len(v), max(len(t.b) for t in v), max(max(abs(k[0]), abs(k[2])) for t in v for k in t.b)) for n, v in SPECIES.items()}); print(os.path.getsize(OUT+'/trees.bin')//1024, 'KB')
if __name__ == '__main__': write()

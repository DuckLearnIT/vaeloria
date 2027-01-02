"""Bộ đồ nghề dựng nhà. Mỗi công trình viết bằng tọa độ riêng (mặt tiền nhìn về bắc, z=0), Frame lo việc xoay và đặt vào bản đồ."""
import gzip, io, os, re, shutil, struct, zlib
import numpy as np
from functools import lru_cache
from paths import WORK
from regions import HALF
DIRS = ['north', 'east', 'south', 'west']; VEC = dict(north=(0, -1), east=(1, 0), south=(0, 1), west=(-1, 0))
opp = lambda d: DIRS[(DIRS.index(d)+2) % 4]; cw = lambda d: DIRS[(DIRS.index(d)+1) % 4]; ccw = lambda d: DIRS[(DIRS.index(d)+3) % 4]
_m = np.load(WORK+'/map.npz')
class Khung:
    """Một lớp của bản đồ, đọc bằng tọa độ viết trong file công trình. Mỗi cụm công trình đã được dời đi một đoạn (gian.py),
    nên lúc dựng cụm nào thì doi(cụm) đặt độ lệch OFF, tọa độ viết tay trong file không phải đổi."""
    OFF = (0, 0)      # (dx, dz)
    def __init__(s, a): s.a = a
    @staticmethod
    def _k(k):
        mv = lambda q, d: slice(None if q.start is None else q.start+d, None if q.stop is None else q.stop+d, q.step) if isinstance(q, slice) else q+d
        return mv(k[0], Khung.OFF[1]), mv(k[1], Khung.OFF[0])
    def __getitem__(s, k): return s.a[s._k(k)]
    def __setitem__(s, k, v): s.a[s._k(k)] = v
    dtype = property(lambda s: s.a.dtype)
HM, BM, RIVER, ROADD = (Khung(_m[k]) for k in ('H', 'bm', 'river', 'road'))

@lru_cache(None)
def parse(s):
    n, _, p = s.partition('['); return n, dict(q.split('=') for q in p[:-1].split(',')) if p else {}
def fmt(n, p): return n + ('[' + ','.join(f'{k}={v}' for k, v in sorted(p.items())) + ']' if p else '')
@lru_cache(None)
def spin(s, r):
    if r == 0 or '[' not in s: return s
    n, p = parse(s); p = dict(p)
    if p.get('facing') in DIRS: p['facing'] = DIRS[(DIRS.index(p['facing'])+r) % 4]
    if r % 2 and p.get('axis') in ('x', 'z'): p['axis'] = 'z' if p['axis'] == 'x' else 'x'
    if 'rotation' in p: p['rotation'] = str((int(p['rotation'])+4*r) % 16)
    if any(d in p for d in DIRS):
        q = {k: v for k, v in p.items() if k not in DIRS}
        for d in DIRS:
            if d in p: q[DIRS[(DIRS.index(d)+r) % 4]] = p[d]
        p = q
    return fmt(n, p)
def h(x, y, z, salt=0): return zlib.crc32(struct.pack('<iiii', x, y, z, salt)) / 2**32
class Mix:
    """Pha nhiều loại khối theo tỉ lệ để mặt tường không phẳng lì."""
    def __init__(self, *items, salt=0): self.items = items; self.tot = sum(w for _, w in items); self.salt = salt
    def at(self, x, y, z):
        v = h(x, y, z, self.salt)*self.tot
        for s, w in self.items:
            v -= w
            if v <= 0: return s
        return self.items[-1][0]

def soft(x, z, cell, salt=0):
    """Nhiễu mượt 0..1 theo mặt phẳng, để vật liệu loang thành mảng thay vì lấm tấm."""
    fx, fz = x/cell, z/cell; i, j = int(np.floor(fx)), int(np.floor(fz)); u, v = fx-i, fz-j; u, v = u*u*(3-2*u), v*v*(3-2*v)
    return (h(i, 0, j, salt)*(1-u)+h(i+1, 0, j, salt)*u)*(1-v)+(h(i, 0, j+1, salt)*(1-u)+h(i+1, 0, j+1, salt)*u)*v
class Patch(Mix):
    """Như Mix nhưng các khối cùng loại nằm gần nhau."""
    def __init__(self, *items, cell=4, salt=0, fuzz=.25): super().__init__(*items, salt=salt); self.cell, self.fuzz = cell, fuzz
    def at(self, x, y, z):
        t = soft(x+y*.7, z+y*1.3, self.cell, self.salt+50)*(1-self.fuzz)+h(x, y, z, self.salt)*self.fuzz; v = min(.999, max(0, (t-.18)/.64))*self.tot
        for s, w in self.items:
            v -= w
            if v <= 0: return s
        return self.items[-1][0]

class World:
    def __init__(self): self.dry = False; self.sites = {}; self.pads = []; self.lines = []; self.phang = []; self.giu_duong = False; self.clear()
    def clear(self): self.b = {}; self.data = {}; self.ent = []; self.vars = {}; self.doors = []
    def near_door(self, x, z, r=3): return any(abs(x-a) <= r and abs(z-c) <= r for a, _, c, _, _ in self.doors)
    def gop(self, o, dx, dz):
        """Nhập một cụm đã dựng ở tọa độ riêng vào thế giới chung, dời đi (dx, dz)."""
        m = lambda k: (k[0]+dx, k[1], k[2]+dz); self.b.update((m(k), v) for k, v in o.b.items()); self.data.update((m(k), v) for k, v in o.data.items())
        tile = lambda d: re.sub(r'Tile([XZ]):(-?\d+)', lambda q: f'Tile{q[1]}:{int(q[2])+(dx if q[1] == "X" else dz)}', d)
        self.ent += [(x+dx, y, z+dz, tile(d)) for x, y, z, d in o.ent]
        for g, (wh, d) in o.vars.items(): self.vars.setdefault(g, (wh, {}))[1].update((m(k), v) for k, v in d.items())
        self.pads += [(a+dx, b+dz, c+dx, e+dz, *t) for a, b, c, e, *t in o.pads]
        self.doors += [(a+dx, y, c+dz, ox, oz) for a, y, c, ox, oz in o.doors]
    def sw(self, group, when, x, y, z, off, on):
        """Khối đổi theo cốt truyện: bình thường là off, khi điều kiện when đúng thì thành on."""
        if self.dry: return
        if off is None: off = self.b.get((x, y, z), 'air')
        self.put(x, y, z, off); self.vars.setdefault(group, (when, {}))[1][x, y, z] = (off, on)
    def dim(self, group, when, inside, keep=()):
        """Mọi đèn và lửa trong vùng inside(x, y, z) chỉ sáng khi when đúng."""
        if self.dry: return
        for (x, y, z), s in list(self.b.items()):
            if not inside(x, y, z) or any((x, y, z) in d for _, d in self.vars.values()) or any(k in s for k in keep): continue
            if s.startswith('lantern'): off = 'vaeloria:lantern_off_hang[facing=north]' if 'hanging=true' in s else 'vaeloria:lantern_off_stand[facing=north]'
            elif 'lit=true' in s: off = s.replace('lit=true', 'lit=false')
            elif s.startswith('vaeloria:paper_lantern'): off = 'vaeloria:paper_lantern_dead[facing=north]'
            else: continue
            self.sw(group, when, x, y, z, off, s)
    def bump(self, cx, cz, r, hgt, flat=0):
        """Đắp thêm một ngọn đồi vào bản đồ độ cao, chỉ ở lượt đo đất."""
        if not self.dry: return
        Z, X = np.mgrid[cz-r:cz+r+1, cx-r:cx+r+1]; s = (slice(cz-r+HALF, cz+r+1+HALF), slice(cx-r+HALF, cx+r+1+HALF)); t = np.clip(1-(np.hypot(X-cx, Z-cz)-flat)/(r-flat), 0, 1); t = t*t*(3-2*t); HM[s] = np.round(HM[s]+hgt*t).astype(HM.dtype)
    def pad(self, x0, z0, x1, z1, y, blend=7, round_=False): self.pads.append((min(x0, x1), min(z0, z1), max(x0, x1), max(z0, z1), y, blend, round_))
    def natural(self, x0, z0, x1, z1): x0, x1 = sorted((x0, x1)); z0, z1 = sorted((z0, z1)); return max(65, int(round(float(np.percentile(HM[z0+HALF:z1+HALF+1, x0+HALF:x1+HALF+1], 45)))))
    def grade(self):
        """San nền cho nhà và lối đi, phần còn lại giữ dốc tự nhiên. Sửa thẳng bản đồ độ cao nên cỏ và đất tự khớp."""
        from scipy.ndimage import gaussian_filter1d
        if not self.pads: return
        B = [p for p in self.pads if not p[6]]
        for i, a in enumerate(B):
            for b in B[i+1:]:
                if a[0] < b[2]-1 and b[0] < a[2]-1 and a[1] < b[3]-1 and b[1] < a[3]-1 and a[:4] != b[:4]: print('  chồng nền:', a[:5], b[:5])
        x0 = min(p[0] for p in self.pads)-20; x1 = max(p[2] for p in self.pads)+20; z0 = min(p[1] for p in self.pads)-20; z1 = max(p[3] for p in self.pads)+20
        Z, X = np.mgrid[z0:z1, x0:x1]; s = (slice(z0+HALF, z1+HALF), slice(x0+HALF, x1+HALF)); N = HM[s].astype(np.float64); num = np.zeros_like(N); den = np.zeros_like(N)+1e-9; top = np.zeros_like(N); lock = np.zeros(N.shape, bool)
        for a, b, c, d, y, bl, rd in self.pads:
            D = np.hypot(np.maximum(np.maximum(a-X, X-c), 0), np.maximum(np.maximum(b-Z, Z-d), 0)) if not rd else np.maximum(np.hypot(X-(a+c)/2, Z-(b+d)/2)-(c-a)/2, 0)
            k = np.clip(1-D/(bl+1), 0, 1); k = k*k*(3-2*k); k = np.where(D == 0, 1e6, k**2); num += k*y; den += k; top = np.maximum(top, np.minimum(k, 1)**.5); lock |= D == 0
        if self.giu_duong: top = top*np.where(lock, 1, np.clip((ROADD[s]-3.5)/4, 0, 1))      # mặt đường cái để yên, kẻo thành bậc cao
        wet = RIVER[s] < 3.5; g = np.where(wet, N, N*(1-top)+num/den*top)
        for P, w in self.lines:      # lối đi: dốc đều theo chiều dài
            ix = np.clip(np.round(P[:, 0]).astype(int)-x0, 0, g.shape[1]-1); iz = np.clip(np.round(P[:, 1]).astype(int)-z0, 0, g.shape[0]-1); e = gaussian_filter1d(g[iz, ix], 9, mode='nearest')
            q = np.full(g.shape, 1e9); v = np.zeros(g.shape)
            for i in range(0, len(P), 2):
                a, b = ix[i], iz[i]; r = int(w+4); u = (slice(max(0, b-r), b+r+1), slice(max(0, a-r), a+r+1)); D = np.hypot(X[u]-P[i, 0], Z[u]-P[i, 1]); m = D < q[u]; q[u] = np.where(m, D, q[u]); v[u] = np.where(m, e[i], v[u])
            k = np.clip(1-(q-w/2-.5)/3.5, 0, 1)*(~lock)*(~wet); g = g*(1-k)+v*k
        g = np.round(g)
        if self.phang:               # bãi cỏ trong thành: lấp hố và gạt mô một khối cho khỏi lỗ chỗ
            from scipy.ndimage import grey_closing, grey_opening
            f = grey_opening(grey_closing(g, 7), 7); m = np.zeros(g.shape, bool)
            for a, b, c, d in self.phang: m |= (X >= a) & (X <= c) & (Z >= b) & (Z <= d)
            g = np.where(m & ~lock & ~wet & (np.abs(f-g) <= 2), f, g)
        HM[s] = g.astype(HM.dtype); self.lock = {(int(x)+x0, int(z)+z0) for z, x in np.argwhere(lock)}
    def ground(self, x, z): return int(HM[z+HALF, x+HALF])
    def put(self, x, y, z, s):
        if isinstance(s, Mix): s = s.at(x, y, z)
        if s is None or self.dry: return
        self.b[x, y, z] = s
        self.data.pop((x, y, z), None)
    def get(self, x, y, z):
        s = self.b.get((x, y, z))
        if s: return s
        g = self.ground(x, z); return 'air' if y > max(g, 63 if y > 63 else g) else ('water' if y > g else 'dirt')
    def save(self, out):
        import orient
        shutil.rmtree(out, ignore_errors=True); os.makedirs(out); pal = {}; reg = {}
        cols = {}
        for (x, y, z), s in self.b.items(): cols.setdefault(orient.block(x, z), []).append((y, pal.setdefault(orient.state(s), len(pal))))
        for (x, z), l in cols.items():
            l.sort(); runs = []
            for y, p in l:
                if runs and runs[-1][2] == p and runs[-1][0]+runs[-1][1] == y and runs[-1][1] < 500: runs[-1][1] += 1
                else: runs.append([y, 1, p])
            reg.setdefault((x >> 7, z >> 7), {}).setdefault((x >> 4, z >> 4), ([], [], []))[0].extend(((x & 15) << 4 | z & 15, *r) for r in runs)
        for (x, y, z), d in self.data.items(): x, z = orient.block(x, z); reg[x >> 7, z >> 7][x >> 4, z >> 4][1].append((x, y, z, d))
        for x, y, z, d in self.ent:
            x, y, z, d = orient.entity(x, y, z, d)
            c = reg.get((int(x//128), int(z//128)), {}).get((int(x//16), int(z//16)))
            if c: c[2].append((x, y, z, d))
        tot = 0
        for (rx, rz), ch in reg.items():
            o = io.BytesIO(); o.write(struct.pack('>i', len(ch)))
            for (cx, cz), (runs, data, ent) in sorted(ch.items()):
                o.write(struct.pack('>hhi', cx, cz, len(runs))); [o.write(struct.pack('>BhhH', *r)) for r in runs]
                o.write(struct.pack('>i', len(data)))
                for x, y, z, d in data: e = d.encode(); o.write(struct.pack('>hhhi', x, y, z, len(e)) + e)
                o.write(struct.pack('>i', len(ent)))
                for x, y, z, d in ent: e = d.encode(); o.write(struct.pack('>dddi', x, y, z, len(e)) + e)
            b = gzip.compress(o.getvalue(), 9, mtime=0); tot += len(b); open(f'{out}/r_{rx}_{rz}.bin', 'wb').write(b)
        import json
        var = {g: dict(when=wh, blocks=[[*(lambda c: (c[0], y, c[1]))(orient.block(x, z)), pal.setdefault(orient.state(a), len(pal)), pal.setdefault(orient.state(b), len(pal))] for (x, y, z), (a, b) in d.items()]) for g, (wh, d) in self.vars.items()}
        json.dump(var, open(out+'/variants.json', 'w'), separators=(',', ':')); print({g: len(v['blocks']) for g, v in var.items()})
        open(out+'/palette.txt', 'w').write('\n'.join(pal)); print(len(self.b), 'khối,', len(pal), 'loại,', tot//1024, 'KB')

# ------------------------------------------------------------------ vật liệu
def stairs(m, facing, half='bottom'): return f'{m}_stairs[facing={facing},half={half}]'
def slab(m, t='bottom'): return f'{m}_slab[type={t}]'
def log(m, axis='y'): return f'{m}[axis={axis}]'
COBBLE = Mix(('cobblestone', 6), ('stone', 2), ('andesite', 2), ('mossy_cobblestone', 1.4), ('stone_bricks', .8))
RUBBLE = Mix(('stone_bricks', 5), ('cobblestone', 3), ('andesite', 2), ('cracked_stone_bricks', .8), ('mossy_stone_bricks', .7))
PLASTER = Patch(('calcite', 1), ('mushroom_stem', 9), ('smooth_quartz', .6), cell=5)
PLASTER2 = Patch(('mushroom_stem', 2), ('calcite', 8), ('diorite', .7), cell=5)
OCHRE = Patch(('smooth_sandstone', 8), ('sandstone', 1), ('stripped_birch_wood[axis=y]', .8), cell=5)
WHITE = Mix(('calcite', 5), ('polished_diorite', 2.5), ('diorite', 1.2), ('smooth_quartz', 2))
PATH = Patch(('coarse_dirt', 1.2), ('dirt_path', 6), ('packed_mud', 1), ('gravel', 2), cell=5)
PLAZA = Patch(('mossy_stone_bricks', .6), ('stone_bricks', 4), ('andesite', 3), ('cobblestone', 3), cell=4, fuzz=.45)
class Style:
    def __init__(s, wall=PLASTER, base=COBBLE, post='stripped_spruce_log', beam='spruce_log', roof='spruce', trim='dark_oak', plank='oak', door='spruce', shutter='spruce', glass='glass_pane', roofblock=None):
        s.wall, s.base, s.post, s.beam, s.roof, s.trim, s.plank, s.door, s.shutter, s.glass = wall, base, post, beam, roof, trim, plank, door, shutter, glass
        s.roofblock = roofblock or (roof+'_planks' if roof in ('oak', 'spruce', 'birch', 'dark_oak', 'jungle', 'acacia', 'mangrove', 'cherry', 'warped', 'crimson') else roof if roof not in ('deepslate_tile', 'stone_brick', 'brick') else roof+'s')
        s.trimblock = trim+'_planks'

WOODS = ('oak', 'spruce', 'dark_oak', 'birch')
def wood(m): return m if m in WOODS else 'dark_oak' if m in ('mangrove', 'crimson') else 'spruce'
def V(kind, m=None, face='north'):
    """Món nội thất của mod: V('chair', 'oak', 'south') hoặc V('keg', face='west')."""
    return f'vaeloria:{kind}'+(f'_{wood(m)}' if m else '')+f'[facing={face}]'
class Frame:
    def __init__(self, w, x, y, z, rot=0, style=None): self.w, self.x, self.y, self.z, self.r, self.s = w, x, w.sites.get((x, z, rot), w.ground(x, z)+1) if y is None else y, z, rot, style or Style(); self.anchors = {}; self.free = y is None
    def T(self, x, z):
        r = self.r; a, b = [(x, z), (-z, x), (-x, -z), (z, -x)][r]; return self.x+a, self.z+b
    def pos(self, x, y, z): a, b = self.T(x, z); return a, self.y+y, b
    def p(self, x, y, z, s):
        if isinstance(s, Mix): s = s.at(*self.pos(x, y, z))
        if s is not None: self.w.put(*self.pos(x, y, z), spin(s, self.r))
    def sw(self, group, when, x, y, z, off, on): self.w.sw(group, when, *self.pos(x, y, z), off and spin(off, self.r), spin(on, self.r))
    def nbt(self, x, y, z, d): self.w.data[self.pos(x, y, z)] = d
    def g(self, x, y, z): return self.w.get(*self.pos(x, y, z))
    def ground(self, x, z): return self.w.ground(*self.T(x, z)) - self.y
    def box(self, x0, y0, z0, x1, y1, z1, s):
        for x in range(min(x0, x1), max(x0, x1)+1):
            for y in range(min(y0, y1), max(y0, y1)+1):
                for z in range(min(z0, z1), max(z0, z1)+1): self.p(x, y, z, s)
    def ring(self, x0, y0, z0, x1, y1, z1, s):
        self.box(x0, y0, z0, x1, y1, z0, s); self.box(x0, y0, z1, x1, y1, z1, s); self.box(x0, y0, z0, x0, y1, z1, s); self.box(x1, y0, z0, x1, y1, z1, s)
    def mark(self, name, x, y, z, yaw=0): a, b, c = self.pos(x, y, z); self.anchors[name] = [a+.5, b, c+.5, (yaw+90*self.r) % 360]
    def entity(self, x, y, z, kind, face=None, nbt=''):
        a, b, c = self.pos(x, y, z); f = DIRS[(DIRS.index(face)+self.r) % 4] if face else None
        if kind in ('item_frame', 'glow_item_frame', 'painting'):
            dx, dz = VEC[f]; px, py, pz = a+.5-dx*.46875, b+.5, c+.5-dz*.46875
            n = {'south': 0, 'west': 1, 'north': 2, 'east': 3}[f]
            extra = f'TileX:{a},TileY:{b},TileZ:{c},' + (f'Facing:{ {"north": 2, "south": 3, "west": 4, "east": 5}[f]}b,Fixed:1b,Invisible:1b' if kind != 'painting' else f'facing:{n}b')
        else:
            px, py, pz = a+.5, b, c+.5; yaw = {'south': 0, 'west': 90, 'north': 180, 'east': 270}[f] if f else 0; extra = f'Rotation:[{yaw}f,0f]'
        self.w.ent.append((px, py, pz, '{id:"minecraft:%s",%s%s,Invulnerable:1b}' % (kind, extra, ','+nbt if nbt else '')))
    def show(self, x, y, z, face, item, rot=0): self.entity(x, y, z, 'item_frame', face, 'Item:{id:"minecraft:%s",Count:1b},ItemRotation:%db' % (item, rot))
    # ---- nền móng: bám xuống đất thật
    def foundation(self, x0, z0, x1, z1, s=None, floor=None, clear=12, skirt=True):
        s = s or self.s.base
        if self.w.dry:
            if self.free:
                k = (self.x, self.z, self.r); a, b = self.T(x0-1, z0-3), self.T(x1+1, z1+1)
                if k not in self.w.sites: self.w.sites[k] = self.w.natural(*a, *b)+1; self.y = self.w.sites[k]
                self.w.pad(*a, *b, self.y-1)
            return
        for x in range(x0, x1+1):
            for z in range(z0, z1+1):
                g = self.ground(x, z)
                for y in range(min(g-1, -2), 0): self.p(x, y, z, s)
                self.p(x, 0, z, floor or self.s.plank+'_planks')
                for y in range(1, max(clear, g+3)): self.p(x, y, z, 'air')
    # ---- tường một tầng: khung gỗ, trát vữa
    def storey(self, x0, y0, z0, x1, y1, z1, wall=None, post=None, every=4, beam=True, braces=False):
        s = self.s; wall = wall or s.wall; post = post or s.post
        self.ring(x0, y0, z0, x1, y1, z1, wall)
        if post:
            xs = sorted({x0, x1, *range(x0+every, x1-1, every)}); zs = sorted({z0, z1, *range(z0+every, z1-1, every)})
            for x in xs:
                for z in (z0, z1): self.box(x, y0, z, x, y1, z, log(post))
            for z in zs:
                for x in (x0, x1): self.box(x, y0, z, x, y1, z, log(post))
        if beam:
            for z in (z0, z1): self.box(x0+1, y1, z, x1-1, y1, z, log(s.beam, 'x'))
            for x in (x0, x1): self.box(x, y1, z0+1, x, y1, z1-1, log(s.beam, 'z'))
    def window(self, x, y, z, side, w=1, hh=2, shutters=True, box=None, glass=None):
        """side là mặt ngoài; (x,z) là ô kính đầu tiên trên mặt tường, kéo sang phải theo trục tường."""
        s = self.s; dx, dz = VEC[side]; ax, az = (1, 0) if side in ('north', 'south') else (0, 1)
        for i in range(w):
            for j in range(hh): self.p(x+ax*i, y+j, z+az*i, glass or s.glass)
        if shutters:
            for i, hinge in ((-1, 0), (w, 1)):
                for j in range(hh): self.p(x+ax*i+dx, y+j, z+az*i+dz, f'{s.shutter}_trapdoor[facing={side},half={"bottom" if j == 0 else "top"},open=true]')
        if box:
            for i in range(w):
                self.p(x+ax*i+dx, y-1, z+az*i+dz, f'{s.shutter}_trapdoor[facing={side},half=top,open=false]' if box is True else box)
    def flowerbox(self, x, y, z, side, w=1, flowers=None):
        flowers = flowers or getattr(self.s, 'flowers', ('poppy', 'dandelion', 'cornflower', 'azure_bluet'))
        dx, dz = VEC[side]; ax, az = (1, 0) if side in ('north', 'south') else (0, 1)
        for i in range(w):
            a, b = x+ax*i+dx, z+az*i+dz; self.p(a, y-1, b, 'grass_block'); self.p(a, y, b, flowers[int(h(a, y, b, 7)*len(flowers))])
            self.p(a+dx, y-1, b+dz, f'{self.s.shutter}_trapdoor[facing={side},half=bottom,open=true]')
    def door(self, x, y, z, side, wood=None, hinge='left', open_=False):
        w = wood or self.s.door; f = opp(side)
        for j, hf in enumerate(('lower', 'upper')): self.p(x, y+j, z, f'{w}_door[facing={f},half={hf},hinge={hinge},open={"true" if open_ else "false"}]')
        if not self.w.dry:
            wx, wy, wz = self.pos(x, y, z); od = DIRS[(DIRS.index(side)+self.r) % 4]; ox, oz = VEC[od]
            self.w.doors.append((wx, wy, wz, ox, oz))
    def double(self, x, y, z, side, wood=None):
        ax, az = (1, 0) if side in ('north', 'south') else (0, 1); l = side in ('north', 'east')
        self.door(x, y, z, side, wood, 'right' if l else 'left'); self.door(x+ax, y, z+az, side, wood, 'left' if l else 'right')
    # ---- mái
    def gable(self, x0, z0, x1, z1, y, ridge='x', over=1, steep=False, mat=None, block=None, trim=None, wall=None, ends=(True, True), endover=1, attic=False):
        """Mái hai dốc trên hình chữ nhật tường. y là hàng thấp nhất ngay trên đỉnh tường."""
        s = self.s; mat = mat or s.roof; block = block or s.roofblock; trim = trim or s.trim; wall = wall or s.wall
        if ridge == 'z':
            sub = _Swap(self); return sub.gable(z0, x0, z1, x1, y, 'x', over, steep, mat, block, trim, wall, ends, endover, attic)
        a0 = x0-(endover if ends[0] else 0); a1 = x1+(endover if ends[1] else 0); lo, hi = z0-over, z1+over; top = y
        for i in range((hi-lo)//2+1):
            zl, zr = lo+i, hi-i; tall = steep and i >= over
            yy = y+(i-over)*(2 if tall else 1)
            for x in range(a0, a1+1):
                edge = (x == a0 and ends[0]) or (x == a1 and ends[1]); m, bl = (trim, trim+'_planks') if edge else (mat, block)
                if zl == zr:
                    if tall: self.p(x, yy, zl, bl); self.p(x, yy+1, zl, slab(trim)); top = yy+1
                    else: self.p(x, yy, zl, slab(trim)); top = yy
                    continue
                for zz, f in ((zl, 'south'), (zr, 'north')):
                    if tall: self.p(x, yy, zz, bl)
                    self.p(x, yy+tall, zz, stairs(m, f)); top = yy+tall
                if edge and zr-zl > 2:
                    for zz, f in ((zl+1, 'north'), (zr-1, 'south')): self.p(x, yy+tall, zz, stairs(m, f, 'top'))
            if z0 < zl <= zr:      # bịt đầu hồi, khoét rỗng gác mái
                for zz in {zl, zr}:
                    for x, on in ((x0, ends[0]), (x1, ends[1])):
                        if on: self.box(x, y, zz, x, yy-1, zz, wall)
                    self.box(x0+1, y, zz, x1-1, yy-1, zz, 'air')
        return top
    def leanto(self, x0, z0, x1, z1, y, down='north', mat=None, trim=None, drop=None):
        """Mái một dốc, thấp dần về phía down, y là hàng cao nhất sát tường."""
        mat = mat or self.s.roof; trim = trim or self.s.trim; up = opp(down); dx, dz = VEC[down]
        n = (z1-z0 if dz else x1-x0)+1
        for i in range(n):
            if dz: zz = z1-i if dz < 0 else z0+i; cells = [(x, zz) for x in range(x0, x1+1)]
            else: xx = x1-i if dx < 0 else x0+i; cells = [(xx, z) for z in range(z0, z1+1)]
            yy = y-(i//2 if drop == 'slab' else i)
            for c in cells:
                e = c in (cells[0], cells[-1]); m = trim if e else mat
                self.p(c[0], yy, c[1], slab(m, 'top' if i % 2 == 0 else 'bottom') if drop == 'slab' else stairs(m, up))
    def chimney(self, x, z, y0, y1, mat=None, w=1, d=1, smoke=True):
        m = mat or RUBBLE; self.box(x, y0, z, x+w-1, y1, z+d-1, m)
        for a in range(x, x+w):
            for b in range(z, z+d):
                if smoke: self.p(a, y1+1, b, 'campfire[facing=north,lit=true,signal_fire=false]'); 
        for a in range(x-1, x+w+1):
            for b in range(z-1, z+d+1):
                ins = x <= a < x+w and z <= b < z+d
                if ins and smoke: continue
                if ins: self.p(a, y1+1, b, 'cobblestone_wall'); continue
                if (a in (x-1, x+w)) != (b in (z-1, z+d)):
                    f = 'east' if a < x else 'west' if a >= x+w else 'south' if b < z else 'north'; self.p(a, y1, b, stairs('cobblestone', f, 'top'))
                    if smoke: self.p(a, y1+1, b, f'spruce_trapdoor[facing={opp(f)},half=bottom,open=true]')
    # ---- đồ đạc
    def lamp(self, x, y, z, chain=0, soul=False):
        for i in range(chain): self.p(x, y-i, z, 'chain[axis=y]')
        self.p(x, y-chain, z, ('soul_' if soul else '')+'lantern[hanging=true]')
    def bed(self, x, y, z, head, color='white'):
        dx, dz = VEC[head]; self.p(x, y, z, f'{color}_bed[facing={head},part=foot]'); self.p(x+dx, y, z+dz, f'{color}_bed[facing={head},part=head]')
        n = sum(a.startswith('bed') for a in self.anchors); self.mark(f'bed{n}', x+dx, y, z+dz, dict(north=0, east=90, south=180, west=270)[head])
    def chair(self, x, y, z, face, m='spruce', arms=False): self.p(x, y, z, 'vaeloria:armchair[facing=%s]' % face if arms else V('chair', m, face))
    def table(self, x0, z0, x1, z1, y, m='spruce', top=None):
        for x in range(x0, x1+1):
            for z in range(z0, z1+1):
                n = dict(north=z > z0, east=x < x1, south=z < z1, west=x > x0); self.p(x, y, z, f'vaeloria:table_{wood(m)}['+','.join(f'{k}={str(v).lower()}' for k, v in sorted(n.items()))+']')
    def shelf(self, x0, y, z0, x1, z1, face, items=('potted_fern', 'lantern[hanging=false]', 'flower_pot', 'candle[candles=3,lit=false]', None), m='spruce'):
        for x in range(min(x0, x1), max(x0, x1)+1):
            for z in range(min(z0, z1), max(z0, z1)+1):
                self.p(x, y, z, f'{m}_trapdoor[facing={face},half=top,open=false]'); it = items[int(h(*self.pos(x, y, z), 5)*len(items))]
                if it: self.p(x, y+1, z, it)
    def chest(self, x, y, z, face, loot=None, kind='chest', items=None):
        self.p(x, y, z, f'{kind}[facing={face}]')
        if loot: self.nbt(x, y, z, '{LootTable:"vaeloria:%s"}' % loot)
        elif items: self.nbt(x, y, z, '{Items:[%s]}' % ','.join('{Slot:%db,id:"minecraft:%s",Count:%db}' % (i, a, n) for i, (a, n) in enumerate(items)))
    def sign(self, x, y, z, face, lines, m='spruce', hanging=False, glow=False, color='black'):
        import json
        self.p(x, y, z, f'{m}_wall_hanging_sign[facing={face}]' if hanging else f'{m}_wall_sign[facing={face}]'); L = (list(lines)+['']*4)[:4]
        t = ','.join("'" + json.dumps({'text': l}, ensure_ascii=False).replace("'", "\\'") + "'" for l in L)
        self.nbt(x, y, z, '{is_waxed:1b,front_text:{color:"%s",has_glowing_text:%db,messages:[%s]}}' % (color, glow, t))
    def hearth(self, x, z, y, face, w=3, hh=4, mat=None):
        """Lò sưởi áp tường: (x,z) là ô giữa của lòng lò, mặt nhìn về face."""
        mat = mat or RUBBLE; a, b = VEC[cw(face)]; dx, dz = VEC[face]
        for i in range(-(w//2), w//2+1):
            for j in range(hh): self.p(x+a*i, y+j, z+b*i, mat)
        self.p(x, y-1, z, 'bricks'); self.p(x, y, z, 'campfire[facing=north,lit=true]'); self.p(x, y+1, z, 'air')
        for i in range(-(w//2), w//2+1):
            self.p(x+a*i+dx, y-1, z+b*i+dz, 'polished_andesite'); self.p(x+a*i+dx, y+2, z+b*i+dz, stairs('stone_brick', opp(face), 'top'))
        self.p(x+dx, y, z+dz, 'iron_bars')
    def stairway(self, x, y, z, up, n, m='spruce', width=1, under=True, clear=3):
        dx, dz = VEC[up]; a, b = VEC[cw(up)]
        for i in range(n):
            for k in range(width):
                px, pz = x+dx*i+a*k, z+dz*i+b*k
                self.p(px, y+i, pz, stairs(m, up))
                for c in range(1, clear+1): self.p(px, y+i+c, pz, 'air')
                if under and i: self.p(px, y+i-1, pz, stairs(m, opp(up), 'top'))
    def rug(self, x0, z0, x1, z1, y, a='red', b='yellow'):
        for x in range(x0, x1+1):
            for z in range(z0, z1+1): self.p(x, y, z, f'{b if x in (x0, x1) or z in (z0, z1) else a}_carpet')
    def lamppost(self, x, z, hgt=3, m='spruce', base='cobblestone_wall', side=None):
        y = self.ground(x, z)+1; self.p(x, y-1, z, 'cobblestone'); self.p(x, y, z, base)
        for i in range(1, hgt): self.p(x, y+i, z, f'{m}_fence')
        if side:
            dx, dz = VEC[side]; self.p(x, y+hgt, z, f'{m}_fence'); self.p(x+dx, y+hgt, z+dz, f'{m}_fence'); self.p(x+dx, y+hgt-1, z+dz, 'lantern[hanging=true]')
        else: self.p(x, y+hgt, z, 'lantern[hanging=false]')
    def fence(self, pts, m='spruce', gate=()):
        for (x0, z0), (x1, z1) in zip(pts, pts[1:]):
            n = max(abs(x1-x0), abs(z1-z0)); f = 'north' if z0 == z1 else 'east'
            for i in range(n+1):
                x, z = x0+(x1-x0)*i//max(n, 1), z0+(z1-z0)*i//max(n, 1); y = self.ground(x, z)+1
                self.p(x, y, z, f'{m}_fence_gate[facing={f},open=false]' if (x, z) in gate else f'{m}_fence')
class _Swap:
    """Đổi vai x và z, dùng để dựng mái có nóc theo trục z bằng cùng một hàm."""
    MAP = dict(north='west', south='east', west='north', east='south')
    def __init__(s, f): s.f = f; s.s = f.s
    def p(s, x, y, z, st):
        if isinstance(st, Mix): st = st.at(*s.f.pos(z, y, x))
        if st and '[' in st:
            n, p = parse(st); p = dict(p)
            if p.get('facing') in s.MAP: p['facing'] = s.MAP[p['facing']]
            if p.get('axis') in ('x', 'z'): p['axis'] = 'z' if p['axis'] == 'x' else 'x'
            st = fmt(n, p)
        s.f.p(z, y, x, st)
    gable = Frame.gable; box = Frame.box

"""Đi bộ thử trong công trình đã dựng: từ một mốc, loang ra như người chơi, rồi báo mốc nào cần tới mà không tới được.
Chạy: python3 di.py MỐC_XUẤT_PHÁT x0 z0 x1 z1   (ô tính theo tọa độ trong game; bỏ trống thì chạy các khu mới của Aurelia)"""
import glob, gzip, json, math, os, struct, sys
import numpy as np
from collections import deque
from paths import WORK
from regions import HALF
RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data/vaeloria'); BAKED = os.environ.get('BAKED', RES+'/world/baked')
H = np.load(WORK+'/H_final.npy'); A = json.load(open(BAKED+'/anchors.json')); SOFT = json.load(open(RES+'/furniture.json')); PAL = open(BAKED+'/palette.txt').read().split('\n')
MO = ('torch', 'carpet', 'grass', 'fern', 'flower', 'dandelion', 'poppy', 'tulip', 'bluet', 'daisy', 'allium', 'lily', 'door', 'sign', 'rail', 'lichen', 'candle', 'wheat', 'carrots', 'potatoes', 'beetroots', 'cobweb', 'bush', 'banner', 'sapling', 'mushroom', 'fence_gate', 'pressure', 'button', 'orchid', 'peony', 'lilac', 'rose', 'lavender', 'sprout', 'petals', 'roots')
def loai(s):
    """0 đi qua được, 1 chắn, 2 nước, 3 leo được"""
    n = s.split('[')[0]
    if n.split(':')[-1] in ('air', 'cave_air'): return 0
    if n in ('water', 'minecraft:water') or 'kelp' in n: return 2
    if 'ladder' in n or 'vine' in n or 'scaffolding' in n: return 3
    if n.startswith('vaeloria:'): return 0 if SOFT.get(n[9:], {}).get('kind') == 'soft' else 1
    if 'trapdoor' in n: return 0 if 'open=true' in s else 1
    return 0 if any(o in n for o in MO) and 'grass_block' not in n and 'iron_door' not in n and 'mushroom_block' not in n else 1
K = [loai(s) for s in PAL]
def khoi(x0, z0, x1, z1):
    B = {}
    for rx in range(x0 >> 7, (x1 >> 7)+1):
        for rz in range(z0 >> 7, (z1 >> 7)+1):
            f = f'{BAKED}/r_{rx}_{rz}.bin'
            if not os.path.exists(f): continue
            b = gzip.open(f).read(); o = 4
            for _ in range(struct.unpack_from('>i', b)[0]):
                cx, cz, n = struct.unpack_from('>hhi', b, o); o += 8
                for _ in range(n):
                    q, y, ln, p = struct.unpack_from('>BhhH', b, o); o += 7
                    for k in range(ln): B[cx*16+(q >> 4), y+k, cz*16+(q & 15)] = K[p]
                for w in (6, 24):           # khối có dữ liệu riêng và tranh, không cần ở đây
                    k, = struct.unpack_from('>i', b, o); o += 4
                    for _ in range(k): o += w; ln, = struct.unpack_from('>i', b, o); o += 4+ln
    return B
def dat(x, z): return int(H[-x-1+HALF, z+HALF]) if 0 <= z+HALF < H.shape[0] and 0 <= -x-1+HALF < H.shape[1] else 200
def di(moc, x0, z0, x1, z1, tren=4000000, cho=None):
    B = khoi(x0, z0, x1, z1)
    def kind(x, y, z):
        s = B.get((x, y, z))
        return s if s is not None else 1 if y <= dat(x, z) else 2 if y <= 62 else 0
    ok = lambda x, y, z: kind(x, y, z) != 1 and kind(x, y+1, z) != 1
    a = A[moc]; s = (math.floor(a[0]), math.floor(a[1]), math.floor(a[2])); s = next((s[0]+i, s[1]+j, s[2]+k) for j in (0, 1, -1) for i in (0, 1, -1) for k in (0, 1, -1) if ok(s[0]+i, s[1]+j, s[2]+k))
    seen = {s}; q = deque([s])
    while q and len(seen) < tren:
        x, y, z = q.popleft(); n = []
        if kind(x, y, z) in (2, 3): n += [(x, y+1, z), (x, y-1, z)]
        elif kind(x, y-1, z) == 3: n.append((x, y-1, z))
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            c, d = x+dx, z+dz
            if not (x0 <= c < x1 and z0 <= d < z1) or cho is not None and not cho[c-x0, d-z0]: continue
            if ok(c, y, d):
                b = y
                while kind(c, b-1, d) == 0 and y-b < 5 and kind(c, b, d) != 2: b -= 1
                if y-b < 5: n.append((c, b, d))
            elif ok(c, y+1, d) and kind(x, y+2, z) != 1: n.append((c, y+1, d))
        for p in n:
            if p not in seen and ok(*p): seen.add(p); q.append(p)
    return seen
def gan(seen, k, r=2):
    x, y, z = (math.floor(v) for v in A[k][:3]); return any((x+a, y+b, z+c) in seen for a in range(-r, r+1) for b in (-1, 0, 1, 2) for c in range(-r, r+1))
def duong_cai():
    """Đi bộ dọc đường cái từ Solbrook: tới được những làng, quán và tiền đồn nào."""
    R = [next(a for a in r if isinstance(a, list)) for r in json.load(open(WORK+'/roads.json'))]; P = np.array([p for r in R for p in r]); x0, x1 = int(-P[:, 1].max())-120, int(-P[:, 1].min())+120; z0, z1 = int(P[:, 0].min())-120, int(P[:, 0].max())+120; M = np.zeros((x1-x0, z1-z0), bool)
    for r in R:
        q = np.array(r)[:, :2]
        for a, b in zip(q, q[1:]):
            for i in range(9): x, z = int(-(a+(b-a)*i/8)[1])-x0, int((a+(b-a)*i/8)[0])-z0; M[max(0, x-26):x+27, max(0, z-26):z+27] = True
    dich = [k for k in A if k in ('start', 'dv_plaza', 'bl_plaza', 'nt_quang', 'bt_plaza', 'phao_dai', 'qn_1', 'qn_2') or k[:3] == 'td_' and len(k) == 4]
    for k in dich: x, z = int(A[k][0])-x0, int(A[k][2])-z0; r = 190 if k in ('nt_quang', 'bt_plaza') else 90; M[max(0, x-r):x+r+1, max(0, z-r):z+r+1] = True
    g = di('start', x0, z0, x1, z1, 9000000, M); print(len(g), 'ô dọc đường', {k: gan(g, k) for k in dich})
if __name__ == '__main__' and sys.argv[1:] == ['duong']: duong_cai(); raise SystemExit
if __name__ == '__main__':
    S = RES+'/story/'; J = lambda n: json.load(open(S+n+'.json'))
    can = {s['at'] for n in J('npcs').values() for s in n['stations']} | {u['at'] for u in J('interacts').values()} | {s.get('at') for v in J('quests').values() for s in v['stages']} | {e['at'] for e in J('encounters').values()}
    def o(moc, r): x, _, z = A[moc][:3]; return moc, int(x)-r, int(z)-r, int(x)+r, int(z)+r
    viec = [(sys.argv[1], *map(int, sys.argv[2:6]))] if len(sys.argv) > 1 else [o('nt_quang', 230)]+[o(m, 48) for m in ('phao_dai', 'qn_1', 'qn_2', 'td_1', 'td_2', 'td_3', 'td_4', 'san_1', 'san_2', 'san_3', 'san_4')]
    for moc, *b in viec:
        g = di(moc, *b); trong = [k for k in can if k in A and b[0]+4 < A[k][0] < b[2]-4 and b[1]+4 < A[k][2] < b[3]-4]
        print(moc, len(g), 'ô,', len(trong), 'mốc, không tới được:', sorted(k for k in trong if not gan(g, k)))

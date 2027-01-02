"""Đổi nội thất và cỏ hoa trong công trình đã dựng sang khối của Handcrafted và Nature's Spirit. Vị trí từng khối giữ nguyên.
build.py gọi sau khi ghi xong. Chạy tay: python3 modpack.py [thư mục baked]. Đã đổi rồi thì không đổi lại."""
import glob, gzip, json, os, struct, sys, zlib
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data/vaeloria/world/baked')
H, N = 'handcrafted:', 'natures_spirit:'
WOODS = ('oak', 'spruce', 'dark_oak', 'birch')
DIR = dict(north=(0, -1), east=(1, 0), south=(0, 1), west=(-1, 0)); ORDER = list(DIR)
TOP = dict(oak='spruce_planks', spruce='oak_planks', dark_oak='spruce_planks', birch='calcite')     # mặt tủ bếp
SOIL = ('grass_block', 'dirt', 'coarse_dirt', 'podzol', 'rooted_dirt', 'moss_block')
# cỏ hoa mọc trên đất: phần không nhắc tới thì giữ loại của game
PLANTS = {
 'grass': ((N+'melic_grass', .22), (N+'lush_fern', .08), (N+'oat_grass', .08)),
 'fern': ((N+'lush_fern', .6),),
 'dandelion': ((N+'yellow_wildflower', .6),), 'cornflower': ((N+'bluebell', .5),), 'poppy': ((N+'tiger_lily', .25),),
 'oxeye_daisy': ((N+'white_heather', .3), (N+'dwarf_blossoms', .15)), 'azure_bluet': ((N+'anemone', .5),), 'dead_bush': ((N+'scorched_grass', .4),),
}
def rnd(x, y, z, salt): return zlib.crc32(struct.pack('<iiii', x, y, z, salt)) / 2**32
def parse(s):
    n, _, p = s.partition('['); return n, dict(q.split('=') for q in p[:-1].split(',')) if p else {}
def wood(n): return next((w for w in sorted(WOODS, key=len, reverse=True) if n.endswith('_'+w)), None)
def side(d, turn): a, b = DIR[ORDER[(ORDER.index(d)+turn) % 4]]; return a, b

def table(n, e, s, w):
    """Cách Handcrafted tự nối các ô bàn liền nhau."""
    for ok, k in ((n and e and s and w, 'center'), (n and e and s, 'west_center'), (n and e and w, 'south_center'), (n and s and w, 'east_center'), (e and s and w, 'north_center'), (n and s, 'east_west_center'), (e and w, 'north_south_center'),
                  (n and e, 'south_west_corner'), (e and s, 'north_west_corner'), (s and w, 'north_east_corner'), (w and n, 'south_east_corner'), (n, 'north_side'), (e, 'east_side'), (s, 'south_side'), (w, 'west_side')):
        if ok: return k
    return 'single'

def swap(b, fixed):
    """b: {(x, y, z): khối}. fixed: các ô đổi theo cốt truyện, không đụng tới."""
    new = {}; count = {}
    kind = {c: s.split('[')[0][9:] for c, s in b.items() if s.startswith('vaeloria:')}
    is_ = lambda c, k: kind.get(c, '').startswith(k+'_') and wood(kind[c]) is not None
    for c, s in b.items():
        x, y, z = c; n, p = parse(s)
        if c in fixed: continue
        if n.startswith('vaeloria:') and wood(n):
            k = n[9:-len(wood(n))-1]; w = wood(n); f = p.get('facing'); t = None
            if k == 'table': t = f"{H}{w}_table[color=none,shape={table(*(is_((x+a, y, z+e), 'table') for a, e in DIR.values()))},waterlogged=false]"
            elif k in ('chair', 'desk', 'nightstand'): t = f'{H}{w}_{k}[color=none,facing={f},waterlogged=false]'
            elif k == 'counter': t = f'{H}{w}_counter[counter={TOP[w]},facing={f},type={1+int(rnd(x, y, z, 3)*3)}]'
            elif k == 'stool': t = f'{H}{w}_dining_bench[facing={f},shape=single,waterlogged=false]'
            elif k == 'bench':
                same = lambda turn: b.get((x+side(f, turn)[0], y, z+side(f, turn)[1])) == s
                l, r = same(3), same(1); t = f"{H}{w}_dining_bench[facing={f},shape={'middle' if l and r else 'right' if r else 'left' if l else 'single'},waterlogged=false]"
            if t:
                new[c] = t; count[k] = count.get(k, 0)+1
                up = (x, y+1, z)        # tủ đầu giường cũ có sẵn cây nến phát sáng
                if k == 'nightstand' and up not in fixed and b.get(up, 'air') == 'air': new[up] = f'vaeloria:candlestick[facing={f}]'
        elif n in PLANTS and (b.get((x, y-1, z)) is None or b[x, y-1, z].split('[')[0] in SOIL):
            v = rnd(x//2, y, z//2, 41)          # theo ô 2x2 để cùng loại mọc thành cụm
            for t, q in PLANTS[n]:
                v -= q
                if v < 0: new[c] = t; count[n] = count.get(n, 0)+1; break
        elif n in ('vaeloria:reed', 'vaeloria:reed_top'):
            t = b.get((x, y+1, z), ''); d = b.get((x, y-1, z), '')
            if n.endswith('reed') and t.startswith('vaeloria:reed_top'): new[c] = CATTAIL % 'lower'; new[x, y+1, z] = CATTAIL % 'upper'; count['reed'] = count.get('reed', 0)+1
    b.update(new); return count
CATTAIL = N+'cattail[half=%s]'

def read(d):
    pal = open(d+'/palette.txt').read().split('\n'); b, rest = {}, {}
    for f in sorted(glob.glob(d+'/r_*.bin')):
        q = gzip.decompress(open(f, 'rb').read()); o = 4; chunks = rest[os.path.basename(f)] = []
        for _ in range(struct.unpack_from('>i', q)[0]):
            cx, cz, k = struct.unpack_from('>hhi', q, o); o += 8; runs = []
            for _ in range(k):
                xz, y, n, i = struct.unpack_from('>BhhH', q, o); o += 7
                for j in range(n): b[cx*16+(xz >> 4), y+j, cz*16+(xz & 15)] = pal[i]
            e = o
            for head in (10, 28):       # dữ liệu khối rồi tới thực thể: chép nguyên
                m, = struct.unpack_from('>i', q, o); o += 4
                for _ in range(m): o += head+struct.unpack_from('>i', q, o+head-4)[0]
            chunks.append((cx, cz, q[e:o]))
    var = json.load(open(d+'/variants.json'))
    return pal, b, rest, var

def write(d, pal, b, rest, var):
    ids = {s: i for i, s in reversed(list(enumerate(pal)))}; cols = {}
    for (x, y, z), s in b.items():
        if s not in ids: ids[s] = len(pal); pal.append(s)
        cols.setdefault((x >> 4, z >> 4), {}).setdefault((x & 15) << 4 | z & 15, []).append((y, ids[s]))
    assert len(pal) < 65536
    for f, chunks in rest.items():
        o = [struct.pack('>i', len(chunks))]
        for cx, cz, tail in chunks:
            runs = []
            for xz, l in sorted(cols.pop((cx, cz), {}).items()):
                last = None
                for y, i in sorted(l):
                    if last and last[3] == i and last[1]+last[2] == y and last[2] < 500: last[2] += 1
                    else: last = [xz, y, 1, i]; runs.append(last)
            o.append(struct.pack('>hhi', cx, cz, len(runs))); o += [struct.pack('>BhhH', *r) for r in runs]; o.append(tail)
        open(f'{d}/{f}', 'wb').write(gzip.compress(b''.join(o), 9, mtime=0))
    assert not cols, 'khối nằm ngoài các chunk có sẵn'
    open(d+'/palette.txt', 'w').write('\n'.join('short_grass' if p == 'grass' else p for p in pal))  # 1.20.3 trở đi cỏ thấp đổi tên

def run(d=OUT):
    pal, b, rest, var = read(d)
    if any(s.startswith(H) for s in pal): print('đã đổi sẵn rồi'); return
    print('đổi sang khối của modpack:', swap(b, {tuple(c[:3]) for g in var.values() for c in g['blocks']})); write(d, pal, b, rest, var)
if __name__ == '__main__': run(*sys.argv[1:])

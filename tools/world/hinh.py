"""Ảnh phối cảnh rõ hơn phoi.py: nửa khối, hàng rào, bậc thang vẽ đúng dáng, màu theo từng loại. Dùng cho một nhà (thu_nha.py) hoặc cả vùng:
python3 hinh.py ra.png cụm x0 z0 x1 z1 [hướng 0..3] [cắt ở y] [cỡ] [biến cốt truyện đã xong, cách nhau bằng dấu phẩy]
Tọa độ theo bản vẽ của cụm. Hướng 0 nhìn từ phía x nhỏ, z lớn. Cắt ở y thì bỏ mọi khối từ y trở lên để xem trong nhà."""
import json, os, sys
import numpy as np
from PIL import Image, ImageDraw
M = [('xeric_thatch', (206, 174, 84)), ('coconut_thatch', (168, 148, 108)), ('willow_leaves', (128, 158, 74)), ('willow', (96, 82, 62)), ('maple_leaves', (200, 90, 50)), ('shallow_water', (104, 160, 196)), ('water_cauldron', (70, 70, 76)), ('water', (74, 126, 190)), ('red_wool', (168, 46, 42)), ('red_carpet', (168, 46, 42)), ('blue_wool', (54, 64, 150)), ('yellow_wool', (232, 188, 52)), ('orange_wool', (226, 120, 32)),
     ('white_wool', (228, 228, 222)), ('light_gray_wool', (164, 164, 158)), ('brown_wool', (120, 80, 48)), ('light_blue', (110, 170, 214)), ('cyan', (40, 130, 140)), ('white_', (230, 230, 226)), ('hay_block', (204, 166, 40)), ('pale_wheat', (226, 222, 204)), ('wheat', (214, 184, 84)), ('potatoes', (104, 148, 60)), ('carrots', (110, 156, 56)), ('beetroots', (110, 120, 60)), ('farmland', (88, 58, 36)),
     ('grass_block', (118, 152, 82)), ('short_grass', (118, 152, 82)), ('moss', (100, 126, 60)), ('mushroom_stem', (222, 214, 198)), ('calcite', (222, 224, 220)), ('quartz', (236, 232, 224)), ('diorite', (200, 200, 202)), ('smooth_sandstone', (222, 206, 158)), ('sandstone', (218, 204, 156)), ('deepslate_tile', (62, 64, 70)), ('deepslate', (82, 82, 88)), ('dark_prismarine', (58, 98, 84)), ('warped', (46, 110, 108)), ('blackstone', (48, 44, 52)),
     ('nether_brick', (48, 24, 28)), ('stone_brick', (124, 124, 122)), ('bricks', (152, 90, 74)), ('brick_', (152, 90, 74)), ('mossy', (112, 122, 96)), ('cobblestone', (126, 126, 124)), ('andesite', (138, 140, 138)), ('granite', (150, 106, 88)), ('stone', (128, 128, 128)), ('gravel', (134, 128, 126)), ('dirt_path', (152, 126, 72)), ('packed_mud', (142, 108, 82)), ('coarse_dirt', (122, 88, 60)), ('dirt', (132, 96, 68)), ('mud', (64, 60, 64)), ('sand', (220, 208, 164)),
     ('copper', (88, 150, 126)), ('stripped_dark_oak', (98, 76, 50)), ('dark_oak', (70, 48, 26)), ('stripped_spruce', (120, 92, 56)), ('spruce_log', (62, 42, 24)), ('spruce', (118, 88, 52)), ('stripped_oak', (182, 148, 90)), ('stripped_birch', (202, 180, 122)), ('birch', (196, 180, 124)), ('mangrove', (120, 56, 50)), ('cherry', (226, 168, 186)), ('azalea', (110, 132, 54)), ('leaves', (84, 124, 48)), ('oak', (164, 132, 80)),
     ('lantern', (255, 206, 96)), ('campfire', (240, 140, 50)), ('candle', (250, 220, 150)), ('_bed', (176, 70, 62)), ('glass', (176, 212, 224)), ('lily', (60, 130, 50)), ('iron', (190, 190, 196)), ('chain', (70, 74, 86)), ('sea_lantern', (200, 230, 220)), ('bell', (230, 190, 60)), ('sails', (240, 236, 220)), ('sack', (206, 184, 140)), ('basket', (176, 136, 80)), ('crate', (150, 112, 66)), ('barrel', (128, 94, 54)), ('keg', (120, 82, 46)), ('curtain', (170, 60, 60)),
     ('handcrafted', (150, 110, 70)), ('vaeloria', (162, 120, 78)), ('natures', (120, 150, 70)), ('poppy', (200, 50, 40)), ('dandelion', (240, 210, 50)), ('cornflower', (80, 110, 210)), ('bluebell', (110, 120, 210)), ('fern', (96, 138, 60)), ('grass', (118, 152, 82))]
BO = ('air', 'cave_air', 'light', 'short_grass', 'grass', 'fern', 'footprints', 'vein_thread'); C_ = {}
def mau(s):
    if s not in C_: n = s.split('[')[0]; C_[s] = next((c for k, c in M if k in n), (170, 150, 130))
    return C_[s]
def dang(s):
    """(đáy, đỉnh, bề rộng) của khối, tính theo phần của một khối."""
    n = s.split('[')[0].split(':')[-1]
    if n.endswith('_slab') and 'type=double' not in s: return (.5, 1, 1) if 'type=top' in s else (0, .5, 1)
    if n.endswith('_carpet') or n in ('lily_pad', 'rail') or 'pressure_plate' in n: return 0, .08, 1
    if n.endswith('_trapdoor') and 'open=false' in s: return (.8, 1, 1) if 'half=top' in s else (0, .2, 1)
    if n.endswith(('_fence', '_wall', '_fence_gate')) or n in ('chain', 'lantern', 'lightning_rod', 'iron_bars', 'candlestick') or n.startswith(('lantern', 'paper_lantern', 'candle')): return 0, 1 if 'lantern' not in n else .6, .4
    if any(k in n for k in ('wheat', 'carrots', 'potatoes', 'beetroots')): return 0, .6, 1
    if any(k in n for k in ('tulip', 'bluet', 'daisy', 'poppy', 'dandelion', 'cornflower', 'allium', 'wildflower', 'bell', 'anemone', 'heather', 'blossoms', 'tiger_lily', 'sapling', 'torch')) and n != 'bell': return 0, .5, .4
    if any(k in n for k in ('plates', 'board_', 'mugs', 'jug', 'pie', 'fruit', 'writing', 'open_book', 'book_pile', 'potions', 'mortar', 'notes', 'hook', 'curtain', 'shelf', 'wall_', 'coat', 'mirror')): return 0, .4, .5
    return 0, 1, 1
def ve(V, out, huong=0, s=8, nen=(200, 220, 236), xoay=None):
    """V: {(x, y, z): tên khối hoặc màu}. Vẽ từ sau ra trước."""
    xs = [k[0] for k in V]; zs = [k[2] for k in V]; x0, z0 = min(xs), min(zs); nx, nz = max(xs)-x0+1, max(zs)-z0+1
    rot = [lambda x, z: (x, z), lambda x, z: (z, nx-1-x), lambda x, z: (nx-1-x, nz-1-z), lambda x, z: (nz-1-z, x)][huong]; W_, D_ = (nx, nz) if huong % 2 == 0 else (nz, nx); P = {}
    for (x, y, z), c in V.items(): u, v = rot(x-x0, z-z0); P[u, y, v] = c
    dac = {k for k, c in P.items() if not isinstance(c, str) or dang(c) == (0, 1, 1) and not any(q in c for q in ('glass', 'door', 'leaves', 'sails'))}; ys = [k[1] for k in P]; y0, y9 = min(ys), max(ys)
    im = Image.new('RGB', ((W_+D_)*s+20, (W_+D_)*s//2+(y9-y0+2)*s+20), nen); d = ImageDraw.Draw(im); ox = D_*s+10; oy = (y9-y0+1)*s+10
    for (u, y, v), c in sorted(P.items(), key=lambda q: (q[0][0]+q[0][2], q[0][1])):
        t, l, r = (u, y+1, v) not in dac, (u, y, v+1) not in dac, (u+1, y, v) not in dac
        if not (t or l or r): continue
        a, b, w = (0, 1, 1) if not isinstance(c, str) else dang(c); col = c if not isinstance(c, str) else mau(c); k = .93+.14*(((u*73856093) ^ (y*19349663) ^ (v*83492791)) % 97)/97
        X, Y = ox+(u-v)*s, oy+(u+v)*s/2-(y-y0)*s; g = lambda q: tuple(int(min(255, e*q*k)) for e in col); h = s*w; T = Y-s*b+s/2*(1-w)+0; B = Y-s*a; e = s/2*(1-w)
        if t or b < 1: d.polygon([(X, T), (X+h, T+h/2), (X, T+h), (X-h, T+h/2)], fill=g(1.08))
        if l: d.polygon([(X-h, T+h/2), (X, T+h), (X, B+s-e), (X-h, B+s-e-h/2)], fill=g(.82))
        if r: d.polygon([(X, T+h), (X+h, T+h/2), (X+h, B+s-e-h/2), (X, B+s-e)], fill=g(.64))
    im.save(out, quality=92); return im.size
def vung(cum, x0, z0, x1, z1, cat=999, xong=()):
    import gian, phoi
    from paths import WORK
    from regions import HALF
    a, b = gian.doi(cum); B = phoi.doc3(x0+a, z0+b, x1+a, z1+b, cat); H = np.load(os.environ.get('H_FINAL', WORK+'/H_final.npy')); V = {}
    if xong:
        pal = open(phoi.BAKED+'/palette.txt').read().split('\n')
        for g in json.load(open(phoi.BAKED+'/variants.json')).values():
            if g['when'] in xong or g['when'][0] == '!' and g['when'][1:] in xong:
                for X, y, Z, p, q in g['blocks']:
                    k = (Z, y, -X-1)
                    if x0+a <= k[0] < x1+a and z0+b <= k[2] < z1+b and y < cat: B[k] = pal[q if g['when'] in xong else p]
    for x in range(x0, x1):
        for z in range(z0, z1):
            g = int(H[z+b+HALF, x+a+HALF]); lo = min(int(H[z+b+HALF+j, x+a+HALF+i]) for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            for y in range(max(50, min(lo, g-1)), min(max(g, 62)+1, cat)): V[x, y, z] = (118, 152, 82) if y == g and g > 62 else (74, 126, 190) if y > g else (124, 92, 64)
    for (x, y, z), st in B.items():
        k = (x-a, y, z-b)
        if st.split('[')[0].split(':')[-1] in BO:
            if 'air' in st: V.pop(k, None)
        else: V[k] = st
    return V
if __name__ == '__main__':
    t = [int(q) for q in sys.argv[3:10]]; print(sys.argv[1], ve(vung(sys.argv[2], *t[:4], *(t[5:6] or [999]), tuple(sys.argv[10].split(',')) if len(sys.argv) > 10 else ()), sys.argv[1], *(t[4:5] or [0]), *(t[6:7] or [8])))

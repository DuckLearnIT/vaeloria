"""Bộ nội thất riêng của Vaeloria: mỗi món là các hộp nhỏ trong khối 16x16x16, mặt trước nhìn về bắc (z=0), lưng ở z=16.
Chạy: python3 furniture.py  -> model, blockstate, texture, furniture.json (Java đọc để đăng ký khối)."""
import json, os, random
from PIL import Image
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/vaeloria'); D = A+'/../../data/vaeloria'
for d in ('blockstates', 'models/block/furniture', 'textures/block/furniture'): os.makedirs(f'{A}/{d}', exist_ok=True)
P = {}      # id -> dict(name, boxes, light, sit, solid, multipart)
def hx(c): return tuple(int(c[i:i+2], 16) for i in (0, 2, 4))
def tex(name, base, noise=.08, draw=None, seed=1):
    r = random.Random(name); im = Image.new('RGBA', (16, 16)); b = hx(base)
    for x in range(16):
        for y in range(16): f = 1+r.uniform(-noise, noise); im.putpixel((x, y), (*[max(0, min(255, int(v*f))) for v in b], 255))
    if draw: draw(im, r)
    im.save(f'{A}/textures/block/furniture/{name}.png')
def put(im, x, y, c, f=1): im.putpixel((x % 16, y % 16), (*[min(255, int(v*f)) for v in hx(c)], 255))
def weave(c1, c2):
    def d(im, r):
        for x in range(16):
            for y in range(16): put(im, x, y, c1 if ((x//2)+(y//2)) % 2 else c2, r.uniform(.94, 1.06))
    return d
def stripes(cols, vert=True, w=2):
    def d(im, r):
        for x in range(16):
            for y in range(16): put(im, x, y, cols[((x if vert else y)//w) % len(cols)], r.uniform(.93, 1.05))
    return d
def cloth(c, trim=None):
    def d(im, r):
        for x in range(16):
            for y in range(16): put(im, x, y, c, (1.08, 1.0, .88, .96)[x % 4]*r.uniform(.97, 1.03))
        if trim: [put(im, x, y, trim, r.uniform(.95, 1.05)) for x in range(16) for y in (13, 14)]
    return d
def mapdraw(im, r):
    for x in range(16):
        for y in range(16): put(im, x, y, 'e2cf9f', r.uniform(.93, 1.04))
    for x, y, c in [(i, 5+(i*3) % 4, '4f86a8') for i in range(2, 14)]+[(4, 11, '6d8f4e'), (5, 11, '6d8f4e'), (5, 10, '6d8f4e'), (10, 3, '6d8f4e'), (11, 3, '6d8f4e'), (9, 11, '9b3b2c'), (8, 12, '9b3b2c'), (10, 10, '5b4630'), (12, 12, '5b4630')]: put(im, x, y, c)
def books(im, r):
    x = 0
    while x < 16:
        w = r.choice((1, 2, 2, 3)); c = r.choice(('8c3b2e', '3d5a80', '5b7f3a', 'c29a3a', '6b4a7d', '7a5230', 'b8b0a0')); top = r.choice((0, 0, 1, 2))
        for a in range(w):
            for y in range(16): put(im, x+a, y, '2a1d12' if y < top else c, (.85 if a == w-1 and w > 1 else 1)*(1.3 if y in (top+2, 13) else 1))
        x += w
def tapestry(im, r):
    for x in range(16):
        for y in range(16): put(im, x, y, 'c9a544' if x in (0, 15) else '7d2430', r.uniform(.92, 1.04))
    for x, y in [(8, 3), (7, 4), (8, 4), (9, 4), (6, 5), (10, 5), (8, 5), (8, 6), (5, 6), (11, 6), (8, 7), (7, 8), (9, 8), (6, 9), (10, 9), (8, 9), (8, 10), (8, 11), (7, 12), (9, 12)]: put(im, x, y, 'e0c067')
tex('linen', 'e9dfc8', .04, cloth('e9dfc8')); tex('burlap', 'b59a6a', .1, weave('bda273', 'a88d5e')); tex('wicker', 'a9793f', .1, weave('b98a4c', '8c6231')); tex('leather', '7c4a2a', .08); tex('brass', 'c99a3c', .1); tex('iron_dark', '4a4c52', .1); tex('clay', 'b5683f', .07); tex('glaze', '3f6f86', .07); tex('cream', 'e8dcc0', .05)
tex('crust', 'c4813a', .12); tex('cheese', 'e8b84a', .06); tex('apple', 'b8322a', .12); tex('carrot', 'd9762a', .1); tex('potato', 'b48a52', .12); tex('fish', '8fa3ad', .15); tex('leafy', '5f8a3a', .22); tex('dryherb', '8a8f56', .25); tex('lavender', '8d78b0', .25); tex('honey', 'dd9a24', .08); tex('wax', 'efe6cf', .03); tex('flame', 'ffd873', .1); tex('soup', 'c06a2c', .15); tex('parchment', 'e2cf9f', .05); tex('ink', '23242c', .1); tex('potion_red', 'b23a4a', .1); tex('potion_green', '4d9a5c', .1); tex('potion_blue', '4a78b8', .1); tex('straw', 'd8b95a', .15); tex('milk', 'f4f1e8', .02); tex('mirror', 'b9d2d8', .06); tex('ashwood', '6d655c', .12)
tex('map', 'e2cf9f', draw=mapdraw); tex('books', '000000', draw=books); tex('tapestry', '7d2430', draw=tapestry)
for n, c, t in (('red', '9c2f2f', 'd8b04a'), ('blue', '3a5f8a', 'e4dcc0'), ('green', '4f7446', 'e0cf8a'), ('cream', 'e4d8ba', 'a9793f'), ('plum', '6b3f63', 'd8b04a')): tex('cloth_'+n, c, draw=cloth(c, t)); tex('cushion_'+n, c, .05)
MC = lambda t: 'minecraft:block/'+t; F = lambda t: 'vaeloria:block/furniture/'+t
W = {'oak': ('stripped_oak_log', 'oak_planks'), 'spruce': ('stripped_spruce_log', 'spruce_planks'), 'dark_oak': ('stripped_dark_oak_log', 'dark_oak_planks'), 'birch': ('stripped_birch_log', 'birch_planks')}
def T(t): return F(t) if os.path.exists(f'{A}/textures/block/furniture/{t}.png') else MC(t)
def b(x0, y0, z0, x1, y1, z1, t, rot=None): return (x0, y0, z0, x1, y1, z1, t, rot)
def sym(x0, y0, z0, x1, y1, z1, t): return [b(x0, y0, z0, x1, y1, z1, t), b(16-x1, y0, z0, 16-x0, y1, z1, t)]
def legs(i, h, t, w=2, y=0): return [b(x, y, z, x+w, h, z+w, t) for x in (i, 16-i-w) for z in (i, 16-i-w)]
def rnd(x, y, z, r, h, t):   # hình tròn gần đúng bằng hai hộp chéo
    k = r*.72; return [b(x-r, y, z-k, x+r, y+h, z+k, t), b(x-k, y+.01, z-r, x+k, y+h-.01, z+r, t)]
def add(id, name, boxes, light=0, sit=False, solid=None, soft=False): P[id] = dict(name=name, boxes=boxes, light=light, sit=sit, solid=solid, soft=soft)
def candle(x, y, z, h=4): return [b(x-1, y, z-1, x+1, y+h, z+1, 'wax'), b(x-.3, y+h, z-.3, x+.3, y+h+1.6, z+.3, 'flame')]
def mug(x, y, z, t='clay'): return [b(x-1.5, y, z-1.5, x+1.5, y+3.5, z+1.5, t), b(x-1, y+3.51, z-1, x+1, y+3.52, z+1, 'soup'), b(x+1.5, y+.8, z-.4, x+2.5, y+2.8, z+.4, t)]
def jar(x, y, z, t, h=4): return [*rnd(x, y, z, 1.7, h, t), b(x-1.2, y+h, z-1.2, x+1.2, y+h+1, z+1.2, 'burlap')]
def bottle(x, y, z, t): return [b(x-1.2, y, z-1.2, x+1.2, y+3, z+1.2, t), b(x-.6, y+3, z-.6, x+.6, y+5, z+.6, t), b(x-.7, y+5, z-.7, x+.7, y+5.8, z+.7, 'leather')]
def loaf(x, y, z): return [b(x-3, y, z-1.8, x+3, y+2.4, z+1.8, 'crust'), b(x-2.4, y+2.4, z-1.2, x+2.4, y+3, z+1.2, 'crust')]
def plate(x, y, z): return [b(x-2.5, y, z-2.5, x+2.5, y+.6, z+2.5, 'cream')]
for w, (lg, pl) in W.items():
    vn = {'oak': 'sồi', 'spruce': 'vân sam', 'dark_oak': 'sồi sẫm', 'birch': 'bạch dương'}[w]
    add(f'chair_{w}', f'Ghế gỗ {vn}', [*legs(2, 7, lg), b(1.5, 7, 1.5, 14.5, 9, 14.5, pl), *sym(2, 9, 12.5, 4, 20, 14.5, lg), b(4, 17, 13, 12, 19.5, 14, pl), b(4, 12, 13, 12, 14.5, 14, pl), b(3, 4, 3, 4, 5, 13, lg), b(12, 4, 3, 13, 5, 13, lg)], sit=True, solid=(1.5, 0, 1.5, 14.5, 9, 14.5))
    add(f'stool_{w}', f'Đôn gỗ {vn}', [*legs(3.5, 7, lg, 1.8), b(2.5, 7, 2.5, 13.5, 9, 13.5, pl)], sit=True)
    add(f'bench_{w}', f'Băng ghế {vn}', [b(0, 7, 3, 16, 9, 13, pl), b(2, 0, 4, 4, 7, 12, lg), b(12, 0, 4, 14, 7, 12, lg), b(4, 3, 7, 12, 4.5, 9, lg)], sit=True)
    add(f'counter_{w}', f'Tủ bếp {vn}', [b(0, 0, 2, 16, 14, 16, pl), b(0, 14, 0, 16, 16, 16, 'smooth_stone'), b(1, 1.5, 1.4, 7.5, 9, 2, lg), b(8.5, 1.5, 1.4, 15, 9, 2, lg), b(1, 10, 1.4, 15, 13, 2, lg), b(6.2, 5, .8, 7, 6.5, 1.4, 'brass'), b(9, 5, .8, 9.8, 6.5, 1.4, 'brass'), b(7, 11, .8, 9, 12, 1.4, 'brass')])
    add(f'desk_{w}', f'Bàn viết {vn}', [b(0, 14, 0, 16, 16, 16, pl), b(0, 0, 1, 5, 14, 15, pl), *[b(.7, y, .4, 4.3, y+3.4, 1, lg) for y in (1, 5.3, 9.6)], *[b(2, y, 0, 3, y+.8, .4, 'brass') for y in (2.4, 6.7, 11)], b(13.5, 0, 1, 15.5, 14, 3, lg), b(13.5, 0, 13, 15.5, 14, 15, lg)])
    add(f'nightstand_{w}', f'Tủ đầu giường {vn}', [*legs(2, 3, lg), b(1.5, 3, 2, 14.5, 12, 15.5, pl), b(1, 12, 1.5, 15, 13, 16, lg), b(3, 7.5, 1.4, 13, 11, 2, lg), b(7, 8.8, .8, 9, 9.8, 1.4, 'brass'), *candle(5, 13, 9, 2.2), b(8, 13, 6, 13, 14.2, 11, 'cushion_red'), b(8.3, 14.2, 6.6, 12.6, 15.2, 10.8, 'cushion_blue')], light=8)
    add(f'wardrobe_low_{w}', f'Tủ áo {vn}', [b(0, 0, 2.5, 16, 2, 16, lg), b(.5, 2, 3, 15.5, 16, 16, pl), b(1.5, 3, 2.4, 7.6, 16, 3, lg), b(8.4, 3, 2.4, 14.5, 16, 3, lg), b(6.4, 13, 1.7, 7.2, 15, 2.4, 'brass'), b(8.8, 13, 1.7, 9.6, 15, 2.4, 'brass')])
    add(f'wardrobe_high_{w}', f'Tủ áo {vn}', [b(.5, 0, 3, 15.5, 13, 16, pl), b(1.5, 0, 2.4, 7.6, 12, 3, lg), b(8.4, 0, 2.4, 14.5, 12, 3, lg), b(0, 13, 2, 16, 15, 16, lg)])
    back = [b(0, 0, 14.5, 16, 16, 16, pl), b(0, 0, 6, 1.2, 16, 14.5, lg), b(14.8, 0, 6, 16, 16, 14.5, lg)]
    add(f'bookcase_{w}', f'Giá sách {vn}', [*back, b(1.2, 0, 6, 14.8, 1.2, 14.5, pl), b(1.2, 8, 6, 14.8, 9, 14.5, pl), b(1.2, 1.2, 8, 9.8, 7, 14.5, 'books'), b(9.9, 1.2, 9, 13.5, 6, 14.5, 'books'), b(1.2, 9, 9, 6, 14.6, 14.5, 'books'), b(7.5, 9, 8, 14.8, 14, 14.5, 'books')])
    add(f'dresser_{w}', f'Giá bát đĩa {vn}', [*back, b(1.2, 0, 6, 14.8, 1, 14.5, pl), b(1.2, 8, 7, 14.8, 9, 14.5, pl), b(0, 15, 5.5, 16, 16, 16, lg), *[b(x, 1.6, 13, x+4, 5.6, 13.8, t) for x, t in ((2, 'cream'), (6.2, 'glaze'), (10.4, 'cream'))], *jar(4, 9, 10.5, 'clay', 3.2), *mug(9, 9, 10.5, 'cream'), *mug(12.4, 9, 11, 'glaze')])
    add(f'table_{w}', f'Bàn gỗ {vn}', [])   # vẽ bằng multipart bên dưới
    sh = [b(0, 7, 8, 16, 8.4, 16, pl), *sym(2, 4, 14.5, 3.4, 7, 16, lg), *sym(2, 5.6, 9.5, 3.4, 7, 14.5, lg)]
    add(f'shelf_jars_{w}', f'Kệ hũ {vn}', [*sh, *jar(3, 8.4, 12, 'clay'), *jar(7, 8.4, 12.5, 'glaze', 3.4), *jar(11, 8.4, 12, 'honey', 3.6), *jar(14, 8.4, 12.4, 'cream', 3)], soft=True)
    add(f'shelf_books_{w}', f'Kệ sách {vn}', [*sh, b(2, 8.4, 10, 10.5, 14, 15.5, 'books'), b(11.4, 8.4, 11, 14.6, 9.8, 15, 'cushion_red'), b(11.8, 9.8, 11.2, 14.2, 11, 15, 'cushion_green')], soft=True)
    add(f'shelf_plates_{w}', f'Kệ đĩa {vn}', [*sh, *[b(x, 8.4, 14, x+4.6, 13, 14.8, t) for x, t in ((1, 'cream'), (5.8, 'glaze'), (10.6, 'cream'))], *mug(3, 8.4, 10.8), *mug(8, 8.4, 10.8, 'glaze'), *mug(12.6, 8.4, 10.8)], soft=True)
add('armchair', 'Ghế bành', [b(1, 0, 2, 15, 3, 15, 'stripped_dark_oak_log'), b(2.5, 3, 1.5, 13.5, 9, 13, 'cushion_red'), b(1, 3, 2, 3.5, 12, 15, 'cushion_red'), b(12.5, 3, 2, 15, 12, 15, 'cushion_red'), b(1, 9, 12, 15, 20, 15.5, 'cushion_red'), b(3.5, 9, 2.5, 12.5, 10.2, 12, 'cushion_cream')], sit=True, solid=(1, 0, 1.5, 15, 10, 15))
# ---- đồ để trên bàn
add('board_bread', 'Thớt bánh mì', [b(2, 0, 4, 14, 1, 12, 'oak_planks'), *loaf(6, 1, 8), b(10.5, 1, 6, 11.6, 3.2, 9.8, 'crust'), b(12, 1, 5, 12.8, 1.5, 11, 'iron_dark')], soft=True)
add('board_cheese', 'Thớt phô mai', [b(3, 0, 4, 13, 1, 12, 'spruce_planks'), *rnd(7, 1, 8, 2.8, 2.6, 'cheese'), b(10.4, 1, 7, 12.4, 2.4, 9.4, 'cheese'), b(5, 0, 1.6, 9, .6, 3.6, 'linen')], soft=True)
add('plates_soup', 'Bát súp và ly', [*plate(5, 0, 7), *rnd(5, .6, 7, 1.9, 1.6, 'clay'), b(3.8, 2.21, 5.8, 6.2, 2.3, 8.2, 'soup'), *mug(11, 0, 5), *plate(11, 0, 11), *loaf(11, .6, 11)], soft=True)
add('mugs', 'Mấy chiếc ly', [*mug(5, 0, 6), *mug(10.5, 0, 9, 'cream'), *mug(6, 0, 11, 'glaze')], soft=True)
add('jug', 'Bình nước', [*rnd(8, 0, 8, 3, 6, 'glaze'), *rnd(8, 6, 8, 2, 3, 'glaze'), b(11, 2.5, 7.5, 12.5, 7.5, 8.5, 'glaze'), *mug(3.6, 0, 11, 'cream')], soft=True)
add('fruit_bowl', 'Bát trái cây', [*rnd(8, 0, 8, 4, 2.6, 'clay'), *[b(x, 2, z, x+2.6, 4.6, z+2.6, t) for x, z, t in ((5, 6, 'apple'), (8, 5.4, 'leafy'), (7.4, 8, 'apple'), (5.2, 8.6, 'cheese'))], b(7, 4.4, 6.6, 9.4, 6.6, 9, 'apple')], soft=True)
add('pie', 'Bánh nướng', [*rnd(8, 0, 8, 5, 2, 'clay'), *rnd(8, 1.6, 8, 4.4, 1.4, 'crust'), b(7, 3, 5, 9, 3.3, 11, 'apple'), b(5, 3, 7, 11, 3.31, 9, 'apple')], soft=True)
add('candlestick', 'Chân nến đồng', [*rnd(8, 0, 8, 2.6, .8, 'brass'), b(7.4, .8, 7.4, 8.6, 5, 8.6, 'brass'), *rnd(8, 5, 8, 1.8, .7, 'brass'), *candle(8, 5.7, 8, 4)], light=12, soft=True)
add('candelabra', 'Giá nến ba nhánh', [*rnd(8, 0, 8, 2.8, .9, 'brass'), b(7.4, .9, 7.4, 8.6, 8, 8.6, 'brass'), b(3, 6, 7.5, 13, 7, 8.5, 'brass'), *candle(3.5, 7, 8, 3.4), *candle(8, 8, 8, 3.8), *candle(12.5, 7, 8, 3.4)], light=14, soft=True)
add('writing_set', 'Giấy bút', [b(2, 0, 3, 9, .3, 12, 'parchment'), b(4, .3, 5, 11, .6, 13, 'map'), b(12, 0, 4, 14, 2, 6, 'ink'), b(12.8, 2, 4.8, 13.2, 6.5, 5.2, 'wax'), b(12, 0, 9, 14.4, 1, 13, 'cushion_blue')], soft=True)
add('open_book', 'Sách mở', [b(2.5, 0, 4, 13.5, .6, 12, 'leather'), b(3, .6, 4.5, 7.8, 1.5, 11.5, 'parchment'), b(8.2, .6, 4.5, 13, 1.5, 11.5, 'parchment')], soft=True)
add('book_pile', 'Chồng sách', [b(4, 0, 4, 12, 1.8, 10, 'cushion_red'), b(4.6, 1.8, 4.4, 12, 3.6, 10.6, 'cushion_green'), b(3.6, 3.6, 4, 11, 5, 9.6, 'cushion_blue'), b(5, 5, 5, 11.6, 6.4, 10, 'leather')], soft=True)
add('potions', 'Lọ thuốc', [*bottle(4, 0, 6, 'potion_red'), *bottle(8, 0, 10, 'potion_green'), *bottle(12, 0, 6, 'potion_blue'), *jar(12, 0, 11, 'cream', 2.6)], soft=True)
add('mortar', 'Cối giã thuốc', [*rnd(7, 0, 8, 2.8, 3.4, 'smooth_stone'), b(7, 2, 7.4, 8.2, 7, 8.6, 'andesite'), b(11, 0, 5, 14, .8, 11, 'dryherb'), b(3, 0, 11, 6, .7, 14, 'lavender')], soft=True)
add('tools_table', 'Đồ nghề', [b(2, 0, 4, 9, 1, 5.2, 'stripped_oak_log'), b(8.4, 0, 3, 10.4, 2.2, 6.2, 'iron_dark'), b(3, 0, 9, 13, .8, 10, 'iron_dark'), b(11, 0, 11, 13.5, 1.6, 13.5, 'iron_dark'), b(4, 0, 11.6, 9, .7, 12.4, 'stripped_oak_log')], soft=True)
add('flowers_vase', 'Bình hoa', [*rnd(8, 0, 8, 2, 4.4, 'cream'), b(7.4, 4.4, 7.4, 8.6, 5.2, 8.6, 'glaze'), *[b(x-.3, 4, z-.3, x+.3, h, z+.3, 'leafy') for x, z, h in ((8, 8, 11), (6, 7, 9), (10, 9, 9.6), (7, 10, 8.4), (9.4, 6, 8.6))], *[b(x-1.1, h, z-1.1, x+1.1, h+1.8, z+1.1, t) for x, z, h, t in ((8, 8, 11, 'cushion_red'), (6, 7, 9, 'cheese'), (10, 9, 9.6, 'lavender'), (7, 10, 8.4, 'milk'), (9.4, 6, 8.6, 'cushion_red'))]], soft=True)
add('sewing', 'Rổ kim chỉ', [*rnd(6, 0, 8, 3.4, 3, 'wicker'), b(4, 2.4, 6.6, 6.4, 4.6, 9, 'cushion_red'), b(6.4, 2.4, 7.4, 8.4, 4.2, 9.6, 'cushion_blue'), b(10, 0, 5, 14.4, .8, 12, 'cloth_green')], soft=True)
# ---- đồ treo tường (lưng z=16)
add('hook_pans', 'Móc xoong chảo', [b(1, 12, 15, 15, 13.4, 16, 'stripped_dark_oak_log'), *[x for cx, s, t in ((3.6, 2.3, 'iron_dark'), (8.4, 2.6, 'copper_block'), (13, 1.8, 'iron_dark')) for x in (b(cx-.4, 8, 14.6, cx+.4, 12.4, 15.2, t), b(cx-s, 8-2*s, 14, cx+s, 8, 15.6, t))]], soft=True)
add('hook_herbs', 'Dây thảo dược', [b(0, 13, 14.6, 16, 13.8, 15.4, 'burlap'), *[b(x-1.4, h, 13.6, x+1.4, 13.2, 15.8, t) for x, h, t in ((2.4, 6, 'dryherb'), (6, 4.6, 'lavender'), (9.8, 6.4, 'leafy'), (13.4, 5, 'dryherb'))]], soft=True)
add('hook_garlic', 'Dây tỏi và ớt', [b(0, 13, 14.6, 16, 13.8, 15.4, 'burlap'), *[b(4-1.2+(i % 2)*.8, 11-i*1.9, 13.8, 6+(i % 2)*.8-.4, 13-i*1.9, 15.8, 'cream') for i in range(4)], *[b(10+(i % 2)*1.4, 11-i*1.6, 14, 11.2+(i % 2)*1.4, 13-i*1.6, 15.4, 'apple') for i in range(5)]], soft=True)
add('hook_tools', 'Giá dụng cụ', [b(0, 11, 15, 16, 13, 16, 'stripped_spruce_log'), b(2.4, 2, 14.4, 3.4, 12, 15.2, 'stripped_oak_log'), b(1, 1, 14, 5, 3.4, 15.4, 'iron_dark'), b(7.4, 3, 14.4, 8.4, 12, 15.2, 'stripped_oak_log'), b(5.8, 2, 14.4, 10, 3, 15, 'iron_dark'), b(12, 4, 14.4, 13, 12, 15.2, 'iron_dark'), b(13.6, 4, 14.4, 14.6, 12, 15.2, 'iron_dark')], soft=True)
add('coat_hooks', 'Móc áo', [b(1, 13, 15, 15, 14.6, 16, 'stripped_dark_oak_log'), b(2, 0, 13.4, 7, 13, 15.6, 'cloth_green'), b(9, 3, 13.6, 14, 13, 15.6, 'leather'), b(9.6, 12.6, 12.6, 13.4, 15.6, 15.8, 'cushion_plum')], soft=True)
add('wall_map', 'Bản đồ treo', [b(0, 1, 15.4, 16, 15, 16, 'map'), b(-.5, 14.6, 15, 16.5, 15.8, 16, 'stripped_dark_oak_log'), b(-.5, .2, 15, 16.5, 1.4, 16, 'stripped_dark_oak_log')], soft=True)
add('mirror', 'Gương', [b(3, 1, 15, 13, 15, 16, 'brass'), b(4, 2, 14.7, 12, 14, 15.1, 'mirror')], soft=True)
add('wall_candle', 'Nến treo tường', [b(6, 5, 15, 10, 12, 16, 'brass'), b(7.4, 6, 11.6, 8.6, 7, 15, 'brass'), *rnd(8, 7, 12, 2, .8, 'brass'), *candle(8, 7.8, 12, 3.4)], light=12, soft=True)
add('tapestry_high', 'Thảm treo', [b(0, 0, 15.4, 16, 14, 16, 'tapestry'), b(-1, 14, 14.8, 17, 15.2, 16, 'stripped_dark_oak_log')], soft=True); add('tapestry_low', 'Thảm treo', [b(0, 3, 15.4, 16, 16, 16, 'tapestry'), *[b(x, 1, 15.4, x+1.4, 3, 16, 'brass') for x in (1, 4.2, 7.4, 10.6, 13.4)]], soft=True)
for c in ('red', 'blue', 'green', 'cream', 'plum'): add(f'curtain_{c}', 'Rèm cửa', [b(-1, 15, 13.6, 17, 16, 14.6, 'stripped_dark_oak_log'), b(0, 0, 13, 3.4, 15, 15, 'cloth_'+c), b(12.6, 0, 13, 16, 15, 15, 'cloth_'+c), b(3.4, 11, 13.4, 12.6, 15, 14.4, 'cloth_'+c)], soft=True)
# ---- đồ treo trần
add('chandelier', 'Đèn chùm', [b(7.5, 10, 7.5, 8.5, 16, 8.5, 'iron_dark'), b(0, 8.6, 7.2, 16, 10, 8.8, 'stripped_dark_oak_log'), b(7.2, 8.61, 0, 8.8, 9.99, 16, 'stripped_dark_oak_log'), *[q for x, z in ((1.4, 8), (14.6, 8), (8, 1.4), (8, 14.6)) for q in (*rnd(x, 10, z, 1.4, .6, 'brass'), *candle(x, 10.6, z, 2.8))]], light=15, soft=True)
add('herbs_ceiling', 'Bó thảo dược treo', [b(0, 14.6, 7.4, 16, 15.6, 8.6, 'stripped_spruce_log'), *[b(x-1.5, h, z-1.5, x+1.5, 14.6, z+1.5, t) for x, z, h, t in ((2.4, 7.4, 7, 'dryherb'), (6.4, 8.6, 5.4, 'lavender'), (10.2, 7.6, 7.6, 'leafy'), (13.8, 8.4, 6, 'dryherb'))]], soft=True)
add('sausages', 'Thịt xông khói', [b(0, 14.6, 7.4, 16, 15.6, 8.6, 'stripped_spruce_log'), b(1.6, 5, 6.6, 4.6, 14.6, 9.6, 'potion_red'), b(1.8, 4, 6.8, 4.4, 5, 9.4, 'cream'), *[b(6.6+(i % 2)*.6, 12-i*2.4, 7.4, 8+(i % 2)*.6, 14.4-i*2.4, 8.8, 'leather') for i in range(4)], b(11, 7, 6.4, 14, 14.6, 9.4, 'apple')], soft=True)
# ---- đồ trên sàn
def sack(x, z, t): return [*rnd(x, 0, z, 4.4, 8, 'burlap'), *rnd(x, 8, z, 3.4, 1.4, 'burlap'), b(x-2.6, 9.2, z-2.6, x+2.6, 10, z+2.6, t)]
add('sack_flour', 'Bao bột', sack(8, 8.6, 'milk')); add('sack_potato', 'Bao khoai', [*sack(8, 8.6, 'potato'), b(6, 10, 7, 8.6, 11.8, 9.6, 'potato'), b(8.6, 9.8, 9, 10.8, 11.4, 11, 'potato')]); add('sack_pile', 'Bao xếp chồng', [b(0, 0, 3, 15, 5.4, 15, 'burlap'), b(1, 5.4, 4, 15.4, 10.4, 15, 'burlap'), b(.6, 10.4, 3.4, 14.4, 15, 14.6, 'burlap')])
def basket(t, *top): return [b(2, 0, 3.4, 14, 7, 13, 'wicker'), b(1.4, 6, 2.8, 14.6, 7.6, 13.6, 'wicker'), b(2.6, 7, 4, 13.4, 8.2, 12.4, t), *top]
add('basket_apples', 'Giỏ táo', basket('apple', *[b(x, 8, z, x+2.6, 10.2, z+2.6, 'apple') for x, z in ((3.4, 4.6), (7, 5), (10.4, 8.6), (5, 8.8))])); add('basket_bread', 'Giỏ bánh mì', basket('linen', *loaf(7, 8, 6.4), *loaf(9, 8, 10), b(4, 8, 9, 5.6, 14, 10.6, 'crust'))); add('basket_laundry', 'Giỏ đồ giặt', basket('linen', b(3, 8, 4.4, 9, 10.4, 11, 'cushion_blue'), b(8, 8, 6, 13, 10, 12, 'milk')))
add('basket_wool', 'Giỏ len', basket('milk', *rnd(5.4, 8, 6.6, 2.2, 4, 'cushion_red'), *rnd(10.4, 8, 7, 2.2, 4, 'cheese'), *rnd(8, 8, 10.4, 2.2, 4, 'glaze')))
def crate(t, *top): return [b(1, 0, 2, 15, 1, 14, 'spruce_planks'), *[b(1, y, z, 15, y+2.6, z+1, 'spruce_planks') for y in (1.6, 5) for z in (2, 13)], *[b(x, y, 3, x+1, y+2.6, 13, 'spruce_planks') for y in (1.6, 5) for x in (1, 14)], b(2, 1, 3, 14, 6.6, 13, t), *top]
add('crate_carrots', 'Thùng cà rốt', crate('carrot', *[b(3+i*2.6, 6.6, 4, 4.6+i*2.6, 8.2, 11, 'carrot') for i in range(4)], b(3, 6.6, 11, 13, 9, 12.6, 'leafy'))); add('crate_fish', 'Thùng cá', crate('fish', *[b(3+i*3, 6.6, 4, 5+i*3, 7.8, 12, 'fish') for i in range(4)])); add('crate_cabbage', 'Thùng cải', crate('leafy', *[b(x, 6.4, z, x+4, 10, z+4, 'leafy') for x, z in ((2.6, 3.6), (7.4, 4), (5, 8.4), (9.4, 8.6))])); add('crate_ore', 'Thùng quặng', crate('raw_iron_block', b(4, 6.6, 5, 8, 9, 9, 'raw_iron_block'), b(8, 6.6, 7, 12, 8.6, 11, 'raw_iron_block'))); add('crate_coal', 'Thùng than', crate('coal_block', b(4, 6.6, 6, 9, 8.8, 11, 'coal_block')))
add('firewood', 'Giá củi', [*sym(0, 0, 3, 1.4, 14, 15, 'stripped_spruce_log'), *[b(1.6+c*4.3+(.4 if r % 2 else 0), r*3.6+.4, 3.6, 5.4+c*4.3+(.4 if r % 2 else 0), r*3.6+3.8, 14.6, 'stripped_oak_log_top' if (r+c) % 2 else 'stripped_spruce_log_top') for r in range(4) for c in range(3)]])
add('bucket', 'Xô nước', [*rnd(8, 0, 8, 3.8, 7, 'stripped_spruce_log'), *rnd(8, 1.4, 8, 4, .8, 'iron_dark'), b(5.4, 7.01, 5.4, 10.6, 7.05, 10.6, 'potion_blue'), b(4, 7, 7.6, 4.6, 11, 8.4, 'iron_dark'), b(11.4, 7, 7.6, 12, 11, 8.4, 'iron_dark'), b(4, 10.6, 7.6, 12, 11.4, 8.4, 'iron_dark')], soft=True)
add('broom', 'Chổi', [b(7.4, 5, 13.4, 8.6, 26, 14.6, 'stripped_birch_log', ('x', 0)), b(5.4, 0, 12.6, 10.6, 6, 15.4, 'straw')], soft=True)
add('spinning_wheel', 'Guồng quay sợi', [b(1, 0, 6, 15, 2, 10, 'stripped_oak_log'), *legs(1, 1, 'stripped_oak_log', 1.6), b(9.4, 2, 6.4, 10.6, 9, 7.2, 'stripped_oak_log'), b(9.4, 2, 8.8, 10.6, 9, 9.6, 'stripped_oak_log'), b(5.4, 7, 7.4, 14.6, 9, 8.6, 'oak_planks'), b(9, 3.4, 7.41, 11, 12.6, 8.59, 'oak_planks'), b(6.4, 3.6, 7.4, 13.6, 4.8, 8.6, 'stripped_oak_log'), b(6.4, 11.2, 7.4, 13.6, 12.4, 8.6, 'stripped_oak_log'), b(5.4, 4.6, 7.4, 6.6, 11.4, 8.6, 'stripped_oak_log'), b(13.4, 4.6, 7.4, 14.6, 11.4, 8.6, 'stripped_oak_log'), b(2, 2, 7.4, 3, 10, 8.6, 'stripped_oak_log'), *rnd(2.5, 8, 8, 1.6, 3.6, 'milk')])
add('cloth_bolts', 'Cuộn vải', [b(0, 0, 4, 16, 1.4, 16, 'spruce_planks'), *[b(1, y, 5, 15, y+3.6, 15, 'cushion_'+c) for y, c in ((1.4, 'blue'), (5, 'cream'), (8.6, 'red'))], b(3, 12.2, 6, 15.4, 15.4, 14, 'cushion_green')])
add('washstand', 'Chậu rửa mặt', [*legs(2, 10, 'stripped_oak_log'), b(1, 10, 1.6, 15, 12, 15.6, 'oak_planks'), *rnd(7, 12, 8, 4.4, 2.4, 'cream'), b(4.6, 14.41, 5.6, 9.4, 14.45, 10.4, 'potion_blue'), *rnd(13, 12, 12.6, 1.6, 4, 'glaze'), b(12, 7, 1.2, 14.4, 10, 1.8, 'linen')])
add('cradle', 'Nôi em bé', [b(2, 0, 2, 14, 1.6, 3.4, 'stripped_oak_log'), b(2, 0, 12.6, 14, 1.6, 14, 'stripped_oak_log'), b(1.4, 2, 2, 14.6, 4, 14, 'oak_planks'), b(1.4, 4, 2, 2.6, 9, 14, 'oak_planks'), b(13.4, 4, 2, 14.6, 9, 14, 'oak_planks'), b(2.6, 4, 2, 13.4, 9, 3, 'oak_planks'), b(2.6, 4, 13, 13.4, 12, 14, 'oak_planks'), b(2.6, 4, 3, 13.4, 6.4, 13, 'milk'), b(2.6, 6.4, 3, 13.4, 7.4, 9, 'cushion_blue')])
add('toy_horse', 'Ngựa gỗ', [b(4, 0, 2, 5.2, 1.4, 14, 'stripped_oak_log'), b(10.8, 0, 2, 12, 1.4, 14, 'stripped_oak_log'), *[b(x, 1.4, z, x+1.4, 6, z+1.4, 'stripped_birch_log') for x in (5, 9.6) for z in (4, 10.6)], b(5, 6, 3.4, 11, 9.4, 12.6, 'birch_planks'), b(6.4, 9, 2.4, 9.6, 14, 5, 'birch_planks'), b(6.6, 11.6, .4, 9.4, 14, 2.4, 'birch_planks'), b(7.4, 9, 5, 8.6, 14.4, 6, 'cushion_red'), b(5.4, 9.4, 6.4, 10.6, 10.2, 10, 'cushion_red')])
add('easel_map', 'Giá vẽ', [b(2, 0, 11, 3.4, 16, 12.2, 'stripped_oak_log'), b(12.6, 0, 11, 14, 16, 12.2, 'stripped_oak_log'), b(1, 4, 9.4, 15, 5.4, 12, 'stripped_oak_log'), b(1.4, 5.4, 10.2, 14.6, 15.6, 11, 'map')])
add('weapon_rack', 'Giá vũ khí', [b(0, 0, 8, 16, 2, 15, 'dark_oak_planks'), b(0, 10, 12, 16, 11.6, 14, 'stripped_dark_oak_log'), *sym(0, 2, 12, 1.4, 14, 14, 'stripped_dark_oak_log'), *[q for x in (3.4, 8, 12.6) for q in (b(x-.6, 4.4, 10.8, x+.6, 16, 11.6, 'iron_block'), b(x-1.6, 3.6, 10.6, x+1.6, 4.4, 11.8, 'brass'), b(x-.5, 2, 10.8, x+.5, 3.6, 11.6, 'leather'))]])
add('trough', 'Máng nước tôi', [b(0, 0, 2, 16, 2, 14, 'smooth_stone'), b(0, 2, 2, 16, 9, 4, 'smooth_stone'), b(0, 2, 12, 16, 9, 14, 'smooth_stone'), b(0, 2, 4, 2, 9, 12, 'smooth_stone'), b(14, 2, 4, 16, 9, 12, 'smooth_stone'), b(2, 2, 4, 14, 7.6, 12, 'potion_blue')])
add('bellows', 'Bễ thổi', [*legs(2, 5, 'stripped_dark_oak_log'), b(2, 5, 1, 14, 6.4, 13, 'dark_oak_planks'), b(3, 6.4, 2, 13, 9, 12, 'leather'), b(3.4, 9, 2.4, 12.6, 11, 11, 'leather'), b(2, 11, 1, 14, 12.4, 12, 'dark_oak_planks'), b(6.8, 6, 13, 9.2, 8.4, 16, 'iron_dark')])
add('skep', 'Tổ ong rơm', [b(1, 0, 1, 15, 2, 15, 'spruce_planks'), *rnd(8, 2, 8, 5.6, 4, 'straw'), *rnd(8, 6, 8, 4.8, 3, 'straw'), *rnd(8, 9, 8, 3.4, 2.4, 'straw'), b(7, 2, 2.2, 9, 4, 3, 'ink')])
add('churn', 'Thùng đánh bơ', [*rnd(8, 0, 8, 3.6, 11, 'stripped_spruce_log'), *rnd(8, 2, 8, 3.8, 1, 'iron_dark'), *rnd(8, 8, 8, 3.8, 1, 'iron_dark'), *rnd(8, 11, 8, 3.2, 1, 'spruce_planks'), b(7.4, 12, 7.4, 8.6, 20, 8.6, 'stripped_oak_log')], solid=(4, 0, 4, 12, 12, 12))
add('keg', 'Thùng rượu nằm', [b(1, 0, 3, 3, 4, 14, 'stripped_dark_oak_log'), b(13, 0, 3, 15, 4, 14, 'stripped_dark_oak_log'), b(1.6, 3.4, 1.6, 14.4, 12.6, 15.4, 'spruce_planks'), b(3.4, 1.6, 1.61, 12.6, 14.4, 15.39, 'spruce_planks'), b(1.4, 3.2, 4, 14.6, 12.8, 5, 'iron_dark'), b(1.4, 3.2, 12, 14.6, 12.8, 13, 'iron_dark'), b(7.4, 4, .2, 8.6, 5.2, 1.6, 'brass'), b(7.6, 5.2, .4, 8.4, 6.8, 1.2, 'brass')])
add('fish_rack', 'Giàn phơi cá', [*sym(0, 0, 7, 1.4, 15, 9, 'stripped_spruce_log'), b(0, 14, 7.4, 16, 15, 8.6, 'stripped_spruce_log'), *[b(x-1, 6, 7.4, x+1, 14, 8.6, 'fish') for x in (3.6, 6.6, 9.6, 12.6)]], soft=True)
add('honey_jars', 'Hũ mật ong', [*jar(4.6, 0, 6, 'honey', 5), *jar(9.6, 0, 9.4, 'honey', 4), *jar(12.4, 0, 5, 'honey', 3.4)], soft=True)
add('saddle_stand', 'Giá yên', [*legs(2, 9, 'stripped_oak_log', 1.6), b(3, 9, 1, 13, 10.6, 15, 'oak_planks'), b(2, 10.4, 3, 14, 12, 13, 'leather'), b(5, 12, 3, 11, 13.4, 5, 'leather'), b(4, 12, 11, 12, 14.4, 13, 'leather'), b(1.4, 5, 5, 2.2, 11, 10, 'leather'), b(13.8, 5, 5, 14.6, 11, 10, 'leather')])
add('altar_candles', 'Cụm nến', [*candle(4, 0, 6, 5), *candle(7.6, 0, 10, 7), *candle(11, 0, 6.6, 3.6), *candle(12.6, 0, 11, 4.6), *candle(5, 0, 12.4, 3)], light=13, soft=True)
# ---- đồ gắn với lore
def carve(im, r):
    for x in range(16):
        for y in range(16): put(im, x, y, '7f8a78' if r.random() < .72 else '6b7d55', r.uniform(.88, 1.08))
    for y in (3, 6, 9, 12):
        for x in range(3, 13):
            if r.random() < .62: put(im, x, y+(x % 3 == 0), '4a5348')
def cracked(im, r):
    for x in range(16):
        for y in range(16): put(im, x, y, '2c2d36', r.uniform(.85, 1.15))
    x = 8
    for y in range(16): x += r.choice((-1, 0, 1)); put(im, x, y, '15151b'); put(im, x+1, y, '4a4d5c')
tex('paper_lit', 'ffd98a', .05, stripes(['ffe2a0', 'ffd07a', 'ffdc92'], w=1)); tex('paper_dead', '6e6a66', .1, stripes(['7a7570', '5e5a57', '6a6662'], w=1)); tex('bone', 'd8d0b8', .1); tex('verdigris', '5f9a82', .16); tex('bronze', 'a8743a', .1); tex('bronze_old', '7c6a48', .16)
tex('stele', '7f8a78', draw=carve); tex('weave_rock', '2c2d36', draw=cracked); tex('ash_cloth', '77736e', draw=cloth('77736e')); tex('pale_ear', 'dcd8cc', .06); tex('pale_stem', 'b4b096', .08); tex('mud_wet', '4a3c30', .14); tex('vein_blue', '6fc8f0', .1)
def paper(t, y0=0): return [*rnd(8, y0+2, 8, 4.4, 9, t), *rnd(8, y0+1, 8, 3, 1, 'iron_dark'), *rnd(8, y0+11, 8, 3, 1, 'iron_dark')]
add('paper_lantern', 'Đèn giấy', [*paper('paper_lit', 2), b(7.7, 14, 7.7, 8.3, 16, 8.3, 'burlap')], light=13, soft=True)
add('paper_lantern_low', 'Đèn giấy', paper('paper_lit'), light=12, soft=True)
add('paper_lantern_dead', 'Đèn giấy tắt', [b(3, 0, 4, 12, 3.4, 11, 'paper_dead'), b(12, .4, 4.4, 13, 3, 10.6, 'iron_dark'), b(5, 3.4, 5, 10, 4.4, 9, 'paper_dead')], soft=True)
add('lantern_off_hang', 'Đèn đã tắt', [b(5, 1, 5, 11, 8, 11, 'iron_dark'), b(6, 8, 6, 10, 10, 10, 'iron_dark'), b(7.5, 10, 7.5, 8.5, 16, 8.5, 'iron_dark'), b(4.98, 2.5, 6, 5, 6.5, 10, 'ink'), b(6, 2.5, 4.98, 10, 6.5, 5, 'ink')], soft=True)
add('lantern_off_stand', 'Đèn đã tắt', [b(5, 0, 5, 11, 7, 11, 'iron_dark'), b(6, 7, 6, 10, 9, 10, 'iron_dark'), b(4.98, 1.5, 6, 5, 5.5, 10, 'ink'), b(6, 1.5, 4.98, 10, 5.5, 5, 'ink')], soft=True)
add('valve_wheel', 'Van đồng', [b(6, 6, 9, 10, 10, 16, 'iron_dark'), b(0, 0, 14, 16, 16, 16, 'weave_rock'), b(7, -1, 7.4, 9, 17, 9, 'verdigris'), b(-1, 7, 7.4, 17, 9, 9, 'verdigris'), b(2, 15, 7, 14, 18, 9.4, 'bronze'), b(2, -2, 7, 14, 1, 9.4, 'bronze'), b(-2, 2, 7, 1, 14, 9.4, 'bronze'), b(15, 2, 7, 18, 14, 9.4, 'bronze'), *[b(x, y, 7.01, x+2.4, y+2.4, 9.39, 'bronze') for x in (0, 13.6) for y in (0, 13.6)]])
add('stele', 'Bia rêu', [b(2, 0, 5, 14, 16, 11, 'stele')]); add('stele_top', 'Bia rêu', [b(2, 0, 5, 14, 9, 11, 'stele'), b(3.4, 9, 5.4, 12.6, 12, 10.6, 'stele'), b(1.6, 0, 4.6, 6, 2, 11.4, 'leafy')])
add('silent_bell', 'Chuông không quả lắc', [*rnd(8, 0, 8, 3, 1.2, 'bronze_old'), *rnd(8, 1.2, 8, 2.3, 3, 'bronze_old'), b(7.4, 4.2, 7.4, 8.6, 5.6, 8.6, 'iron_dark')], soft=True)
add('blankets', 'Chăn gấp', [b(2, 0, 3, 14, 3, 13, 'ash_cloth'), b(2.6, 3, 3.4, 13.6, 6, 12.6, 'linen'), b(2.2, 6, 3.2, 13.8, 9, 12.8, 'ash_cloth')])
add('notes', 'Mảnh giấy ghi chép', [b(3, 0, 3, 9, .3, 11, 'parchment'), b(7, .3, 5, 13, .6, 13, 'parchment'), b(11.6, .6, 3, 12.6, 1.4, 4, 'ink')], soft=True)
add('note_wall', 'Mảnh giấy ghim tường', [b(3, 3, 15.6, 9, 12, 16, 'parchment'), b(8, 6, 15.4, 13, 14, 15.7, 'parchment'), b(5.6, 11, 15, 6.4, 11.8, 15.6, 'iron_dark'), b(10.2, 13, 14.8, 11, 13.8, 15.5, 'iron_dark')], soft=True)
add('engineer_bones', 'Hài cốt kỹ sư', [b(5.6, 9, 11, 10.4, 13.4, 15.4, 'bone'), b(6.4, 10.6, 10.8, 7.4, 11.8, 11, 'ink'), b(8.6, 10.6, 10.8, 9.6, 11.8, 11, 'ink'), b(7.4, 1, 13, 8.6, 9, 14.4, 'bone'), *[b(5, y, 11.4, 11, y+.8, 14.8, 'bone') for y in (3.6, 5.4, 7.2)], b(5, 0, 3, 6.4, 1.4, 12, 'bone'), b(9.6, 0, 2, 11, 1.4, 12, 'bone'), b(11, 5, 12, 15.6, 6.2, 13.2, 'bone'), b(14, 6, 12, 16, 16, 13, 'iron_dark'), b(1, 0, 6, 5, .8, 7, 'bone')], soft=True)
add('incense_burner', 'Lư hương', [*legs(3, 4, 'bronze_old', 2), *rnd(8, 4, 8, 6, 5, 'bronze_old'), *rnd(8, 9, 8, 6.6, 1.2, 'bronze'), *rnd(8, 9.2, 8, 5, 1.4, 'dark_stone' if 0 else 'ash_cloth'), *[b(x, 10, z, x+.5, 16, z+.5, 'potion_red') for x, z in ((6, 7), (8, 9), (10, 6.6))]], solid=[2, 0, 2, 14, 10, 14])
add('training_dummy', 'Hình nhân tập kiếm', [b(7, 0, 7, 9, 26, 9, 'stripped_oak_log'), b(4, 9, 5, 12, 19, 11, 'straw'), b(-3, 16, 7, 19, 18, 9, 'stripped_oak_log'), b(5, 20, 5, 11, 26, 11, 'burlap'), b(3.8, 12, 4.8, 12.2, 13.4, 11.2, 'leather'), b(6, 22.6, 4.8, 7, 23.6, 5, 'ink'), b(9, 22.6, 4.8, 10, 23.6, 5, 'ink'), b(3, 0, 7, 13, 1.4, 9, 'stripped_oak_log')], solid=[3, 0, 3, 13, 16, 13])
add('pale_wheat', 'Lúa vỏ trắng', [*[b(x, 0, z, x+.6, h, z+.6, 'pale_stem') for x, z, h in ((3, 3, 10), (7, 5, 12), (11, 3, 9), (4, 9, 11), (9, 10, 12), (12, 12, 10), (6, 13, 9))], *[b(x-.5, h, z-.5, x+1.1, h+4, z+1.1, 'pale_ear') for x, z, h in ((3, 3, 10), (7, 5, 12), (11, 3, 9), (4, 9, 11), (9, 10, 12), (12, 12, 10), (6, 13, 9))]], soft=True)
add('footprints', 'Dấu chân bùn', [b(3, 0, 2, 6, .3, 7, 'mud_wet'), b(9, 0, 8, 12, .3, 13, 'mud_wet')], soft=True)
add('hammer_ground', 'Búa rèn', [b(3, 0, 7.4, 12, 1.2, 8.6, 'stripped_oak_log'), b(11, 0, 5, 14, 3, 11, 'iron_dark')], soft=True)
add('vein_thread', 'Sợi Vân Mạch', [b(7.2, 0, 7.2, 8.8, 16, 8.8, 'vein_blue')], light=14, soft=True)
add('sarcophagus', 'Quan tài đá', [b(0, 0, 1, 16, 12, 15, 'smooth_stone'), b(-.4, 12, .4, 16.4, 15, 15.6, 'andesite')]); add('sarcophagus_open', 'Quan tài đá rỗng', [b(0, 0, 1, 16, 2, 15, 'smooth_stone'), b(0, 2, 1, 16, 12, 3, 'smooth_stone'), b(0, 2, 13, 16, 12, 15, 'smooth_stone'), b(0, 2, 3, 16, 2.2, 13, 'ink')])
def leafy_white(im, r):
    for x in range(16):
        for y in range(16):
            if r.random() < .17: im.putpixel((x, y), (0, 0, 0, 0))
            else: put(im, x, y, r.choice(('f4f2ec', 'e8e6e0', 'd6d6d2', 'fbfaf6')), r.uniform(.93, 1.02))
def hammer_mark(im, r):
    for x in range(16):
        for y in range(16): put(im, x, y, 'e6e2d8' if r.random() < .8 else 'cfcbbf', r.uniform(.96, 1.03))
    for x, y in [(x, y) for x in range(5, 11) for y in (4, 5, 6)]+[(x, y) for x in (7, 8) for y in range(7, 12)]: put(im, x, y, '6a665e')
def rusted(im, r):
    for x in range(16):
        for y in range(16): put(im, x, y, r.choice(('7a4a30', '8a5a3a', '6e6a66', '5c4438')), r.uniform(.9, 1.1))
tex('maple_white', 'f0eee8', draw=leafy_white); tex('hammer_stone', 'e6e2d8', draw=hammer_mark); tex('white_stone', 'e2ded4', .05); tex('rust', '7a4a30', draw=rusted)
def reedtex(top):
    def d(im, r):
        for x in range(16):
            for y in range(16): im.putpixel((x, y), (0, 0, 0, 0))
        for i, x in enumerate((1, 4, 7, 10, 13)):
            y0 = 0 if not top else (5, 2, 7, 3, 6)[i]
            for y in range(y0, 16): put(im, x, y, '9aa060' if (y+i) % 7 else '6e7444', r.uniform(.88, 1.08))
            if top:
                for y in range(max(0, y0-4), y0+3): put(im, x, y, '7a5236', r.uniform(.85, 1.1)); put(im, x+1, y, '8e6444', r.uniform(.85, 1.1)) if y < y0+2 else None
            if i % 2 == 0: [put(im, x+1+k, (6 if top else 3)+i-k+4, '8a9654', r.uniform(.9, 1.1)) for k in range(3)]
            else: [put(im, x-1-k, 11-k, 'a4a868', r.uniform(.9, 1.1)) for k in range(2)]
    return d
tex('reed', '9aa060', draw=reedtex(False)); tex('reed_top', '9aa060', draw=reedtex(True))
for k_, n_ in (('reed', 'Lau sậy'), ('reed_top', 'Bông lau')): add(k_, n_, [b(0, 0, 5, 16, 16, 5.02, k_), b(0, 0, 11, 16, 16, 11.02, k_), b(5, 0, 0, 5.02, 16, 16, k_), b(11, 0, 0, 11.02, 16, 16, k_)], soft=True)
add('white_maple_leaves', 'Lá phong trắng', [b(0, 0, 0, 16, 16, 16, 'maple_white')]); add('hammer_stele', 'Phiến bia không tên', [b(2, 0, 6, 14, 1.5, 12, 'white_stone'), b(2.5, 1.5, 7, 13.5, 16, 7.4, 'hammer_stone'), b(2.5, 1.5, 7.4, 13.5, 16, 10.5, 'white_stone')])
add('rusty_swords', 'Hai thanh kiếm gỉ cắm chéo', [q for sx in (0, 1) for i in range(8) for q in [b(*((4+i*.9, i*1.9, 7.2, 5.4+i*.9, i*1.9+2.1, 7.9) if not sx else (10.6-i*.9, i*1.9, 8.1, 12-i*.9, i*1.9+2.1, 8.8)), 'rust' if i < 6 else 'leather')]]+[b(8, 10.6, 6.6, 12, 11.6, 8.2, 'rust'), b(4, 10.6, 7.8, 8, 11.6, 9.4, 'rust')], soft=True)
add('royal_armor', 'Bộ giáp Kỵ sĩ Bạch Thành', [b(3, 0, 5, 13, 1.4, 12, 'spruce_planks'), b(7.2, 1.4, 7.6, 8.8, 5, 9.2, 'spruce_planks'), b(3.6, 4.6, 5.4, 12.4, 13, 10.8, 'white_stone'), b(6.6, 7, 5.1, 9.4, 11, 5.5, 'brass'), b(2, 10, 5.6, 4, 13.4, 10.4, 'iron_dark'), b(12, 10, 5.6, 14, 13.4, 10.4, 'iron_dark'), b(3.2, 1.6, 10.8, 12.8, 13, 11.6, 'cream')], soft=True)
add('axle_pile', 'Mấy trục sắt cối xay', [b(1, 0, 3, 15, 2.6, 5.6, 'iron_dark'), b(1.6, 0, 6.6, 14.6, 2.6, 9.2, 'iron_dark'), b(2, 2.6, 4.6, 15.4, 5.2, 7.2, 'iron_dark'), b(3, 0, 2.6, 4.4, 5.6, 9.8, 'rust'), b(12, 0, 2.6, 13.4, 5.6, 9.8, 'rust')], soft=True)
add('chessboard', 'Bàn cờ dở', [b(2, 0, 2, 14, 1, 14, 'spruce_planks'), *[b(3+(i % 5)*2, 1, 3+(i//5)*2, 5+(i % 5)*2, 1.1, 5+(i//5)*2, 'cream' if i % 2 else 'ink') for i in range(25)], *[b(x, 1.1, z, x+1, h, z+1, t) for x, z, h, t in ((3.5, 3.5, 3.6, 'cream'), (7.5, 5.5, 3, 'cream'), (9.5, 3.5, 4.2, 'cream'), (5.5, 9.5, 3, 'ink'), (9.5, 9.5, 4.2, 'ink'), (11.5, 7.5, 3, 'ink'), (3.5, 7.5, 3, 'cream'), (7.5, 11.5, 3.6, 'ink'), (11.5, 11.5, 3, 'ink'))]], soft=True)
# ---- Hồi 2: bao cát, tượng kỵ sĩ, bảng than của Elena, chậu dầu, ống đo nước, lõi Mảnh Ấn, cờ Hội Dệt Lại
def chalk(im, r):
    for x in range(16):
        for y in range(16): put(im, x, y, '2c3a34', r.uniform(.9, 1.1))
    for y in (3, 5, 7, 9, 11): [put(im, x, y, 'd8dcd0', r.uniform(.75, 1)) for x in range(2, 14-(y % 4)) if r.random() < .8]
    for x, y in zip(range(3, 13), (12, 12, 13, 13, 13, 14, 14, 14, 14, 14)): put(im, x, y, 'e0b0a0')
def goldglow(im, r):
    for x in range(16):
        for y in range(16): put(im, x, y, 'ffd15a', 1.12-.03*(abs(x-8)+abs(y-8))+r.uniform(-.04, .04))
def sigil(im, r):
    for x in range(16):
        for y in range(16): put(im, x, y, 'c8b8e8' if x in (0, 15) else '3a2c56', r.uniform(.92, 1.06))
    for y in range(2, 14): w = int(3.2*(1-abs(y-7.5)/6.2)); [put(im, 7-k, y, 'e8d8a0') or put(im, 8+k, y, 'e8d8a0') for k in ((w,) if w else (0,))]
    for y in range(16): put(im, 7 if y % 4 < 2 else 8, y, 'b8a8f0')
tex('chalk', '2c3a34', draw=chalk); tex('goldglow', 'ffd15a', draw=goldglow); tex('sigil', '3a2c56', draw=sigil); tex('marble', 'e9e6de', .035); tex('marble_dk', 'c9c5ba', .05); tex('gauge_water', '6fc4e8', .08); tex('gauge_dry', '3a4448', .08); tex('shard_glass', '8fb8a8', .12); tex('wool_shawl', '9a6a7a', draw=weave('a87a88', '8a5a6c')); tex('oil', '2a2018', .1)
add('sandbags', 'Bao cát chắn nước', [b(0, 0, 3, 8.4, 4.4, 13, 'burlap'), b(8.2, 0, 3.4, 16, 4.2, 12.6, 'burlap'), b(3.6, 4.2, 4, 12.4, 8.2, 12, 'burlap'), b(-1, 4.2, 4.4, 3.8, 8, 11.8, 'burlap'), b(12.2, 4.2, 4.2, 17, 8, 12, 'burlap'), b(1, 8, 4.6, 8.6, 11.6, 11.4, 'burlap'), b(8.4, 8, 5, 15.4, 11.4, 11.6, 'burlap')])
K = 'marble'; k2 = 'marble_dk'
add('knight_statue', 'Tượng kỵ sĩ cầm đèn', [b(1, 0, 1, 15, 3, 15, k2), b(2, 3, 2, 14, 4, 14, K), b(4.4, 4, 6, 7.6, 14, 10, K), b(8.4, 4, 6, 11.6, 14, 10, K), b(4, 13, 5.4, 12, 24, 10.6, K), b(4.6, 17, 4.9, 11.4, 22, 5.5, k2), b(3.4, 5, 10.4, 12.6, 23.5, 11.8, k2), b(1.4, 14, 6, 4, 23.6, 10, K), b(12, 14, 6, 14.6, 23.6, 10, K), b(1.6, 21.6, 5.4, 4.6, 24.6, 10.6, k2), b(11.4, 21.6, 5.4, 14.4, 24.6, 10.6, k2), b(5.2, 24, 5.6, 10.8, 30, 10.4, K), b(5.6, 26.4, 5.2, 10.4, 27.4, 5.7, 'ink'), b(7.5, 28, 5, 8.5, 31.6, 11, k2), b(12, 14, 2, 14, 16, 6.4, K), b(11.6, 9, 1, 14.4, 13.4, 3.8, 'brass'), b(12.2, 9.8, .8, 13.8, 12.6, 4, 'wax'), b(12.7, 13.4, 2.2, 13.3, 15, 2.8, 'iron_dark')], solid=(1, 0, 1, 15, 16, 15))
add('chalkboard', 'Bảng than ghi bệnh', [b(1, 0, 11, 2.6, 16, 13, 'spruce_planks'), b(13.4, 0, 11, 15, 16, 13, 'spruce_planks'), b(0, 16, 9.8, 16, 28, 11, 'spruce_planks'), b(1, 17, 9.4, 15, 27, 9.8, 'chalk'), b(1, 7, 11, 15, 8.4, 12.4, 'spruce_planks'), b(3, 15.4, 8.6, 9, 16.2, 9.8, 'cream')], soft=True)
add('broken_jars', 'Lọ thuốc vỡ', [b(2, 0, 3, 5, 2.4, 6, 'shard_glass'), b(3, 2.4, 3, 5, 4, 4, 'shard_glass'), b(8, 0, 8, 11.6, 4.6, 11.6, 'shard_glass'), b(8.8, 4.6, 8.8, 10.8, 6, 10.8, 'cream'), b(11, 0, 2, 14.6, .5, 3.4, 'shard_glass'), b(6, 0, 12, 7.2, .8, 14, 'shard_glass'), b(3, 0, 10, 5.6, .4, 12.6, 'dryherb'), b(12, 0, 6, 13, 1.4, 7, 'shard_glass')], soft=True)
add('shawl', 'Chiếc khăn choàng sờn', [b(2, 9, 4, 14, 10, 12, 'wool_shawl'), b(2, 1.4, 3.4, 14, 10, 4.2, 'wool_shawl'), b(3, 0, 3.5, 3.6, 1.4, 4, 'cream'), b(6, 0, 3.5, 6.6, 1.4, 4, 'cream'), b(9, 0, 3.5, 9.6, 1.4, 4, 'cream'), b(12, 0, 3.5, 12.6, 1.4, 4, 'cream'), b(3, 0, 5, 13, 9, 11.4, 'spruce_planks')], soft=True)
bowl_ = [b(5, 0, 5, 11, 2, 11, 'iron_dark'), b(7, 2, 7, 9, 9, 9, 'iron_dark'), b(3, 9, 3, 13, 10.4, 13, 'rust'), b(2, 10.4, 2, 14, 13, 3.4, 'rust'), b(2, 10.4, 12.6, 14, 13, 14, 'rust'), b(2, 10.4, 3.4, 3.4, 13, 12.6, 'rust'), b(12.6, 10.4, 3.4, 14, 13, 12.6, 'rust'), b(3.4, 10.4, 3.4, 12.6, 11.8, 12.6, 'oil')]
add('oil_bowl', 'Chậu dầu cũ', bowl_); add('oil_bowl_lit', 'Chậu dầu đang cháy', bowl_+[b(5, 11.8, 7.4, 11, 18, 8.6, 'flame'), b(7.4, 11.8, 5, 8.6, 19.5, 11, 'flame'), b(6, 11.8, 6, 7.4, 16, 7.4, 'flame'), b(9, 11.8, 9, 10.4, 15.4, 10.4, 'flame')], light=14)
for k_, n_, t_ in (('gauge_full', 'Bầu đo nước (đầy)', 'gauge_water'), ('gauge_empty', 'Bầu đo nước (cạn)', 'gauge_dry')): add(k_, n_, [b(3, 0, 12, 13, 16, 16, 'brass'), b(4.6, 1.4, 10.6, 11.4, 14.6, 12.4, t_), b(4, .4, 10.4, 12, 1.4, 13, 'iron_dark'), b(4, 14.6, 10.4, 12, 15.6, 13, 'iron_dark')], light=7 if t_ == 'gauge_water' else 0, soft=True)
add('seal_core', 'Mảnh Địa Mạch', [b(6.4, 1, 6.4, 9.6, 15, 9.6, 'goldglow'), b(5, 3.6, 5, 11, 12.4, 11, 'goldglow'), b(3.8, 6, 3.8, 12.2, 10, 12.2, 'goldglow')], light=13, soft=True)
add('reweaver_banner', 'Cờ của Hội Dệt Lại', [b(1, 0, 14.6, 15, 28, 15.4, 'sigil'), b(0, 27.4, 14, 16, 29, 16, 'spruce_planks')], soft=True)
def faces(t, box):
    x0, y0, z0, x1, y1, z1 = box; u = lambda a, c: (max(0, min(16, a)), max(0, min(16, c)))
    def uv(a0, a1, c0, c1):   # giữ tỉ lệ điểm ảnh, dời vào trong ô 16
        w, hh = min(16, a1-a0), min(16, c1-c0); a = min(max(0, a0), 16-w); c = min(max(0, c0), 16-hh); return [round(v, 2) for v in (a, c, a+w, c+hh)]
    X, Y, Z = (x0, x1), (16-y1, 16-y0), (z0, z1)
    return {'north': {'uv': uv(*X, *Y), 'texture': t}, 'south': {'uv': uv(*X, *Y), 'texture': t}, 'west': {'uv': uv(*Z, *Y), 'texture': t}, 'east': {'uv': uv(*Z, *Y), 'texture': t}, 'up': {'uv': uv(*X, *Z), 'texture': t}, 'down': {'uv': uv(*X, *Z), 'texture': t}}
def model(boxes):
    tx = {}; el = []
    for x0, y0, z0, x1, y1, z1, t, _ in boxes:
        k = tx.setdefault(T(t), f't{len(tx)}'); e = dict(zip(('from', 'to'), ([round(max(-16, v), 2) for v in (x0, y0, z0)], [round(min(32, v), 2) for v in (x1, y1, z1)]))); e['faces'] = faces('#'+k, (x0, y0, z0, x1, y1, z1)); el.append(e)
        if t == 'flame': e['shade'] = False
    o = {'render_type': 'minecraft:cutout', 'textures': {v: k for k, v in tx.items()}, 'elements': el, 'ambientocclusion': len(boxes) < 14}; o['textures']['particle'] = next(iter(tx)); return o
wj = lambda p, o: json.dump(o, open(p, 'w'), separators=(',', ':'))
ROT = dict(north=0, east=90, south=180, west=270); reg = {}; lang = {}
for id, p in P.items():
    if id.startswith('table_'):
        w = id[6:]; lg, pl = W[w]; wj(f'{A}/models/block/furniture/{id}.json', model([b(0, 14, 0, 16, 16, 16, pl)])); wj(f'{A}/models/block/furniture/{id}_leg.json', model([b(1, 0, 1, 3.4, 14, 3.4, lg)])); wj(f'{A}/models/block/furniture/{id}_rail.json', model([b(1.6, 11, 1.6, 14.4, 14, 2.8, lg)]))
        q = 'vaeloria:block/furniture/'+id; mp = [{'apply': {'model': q}}]
        for (a, c), y in zip((('north', 'west'), ('north', 'east'), ('south', 'east'), ('south', 'west')), (0, 90, 180, 270)): mp.append({'when': {a: 'false', c: 'false'}, 'apply': {'model': q+'_leg', 'y': y}})
        for d, y in ROT.items(): mp.append({'when': {d: 'false'}, 'apply': {'model': q+'_rail', 'y': y}})
        wj(f'{A}/blockstates/{id}.json', {'multipart': mp}); reg[id] = dict(kind='table', light=0, shape=[0, 0, 0, 16, 16, 16])
    else:
        wj(f'{A}/models/block/furniture/{id}.json', model(p['boxes'])); wj(f'{A}/blockstates/{id}.json', {'variants': {f'facing={d}': ({'model': f'vaeloria:block/furniture/{id}', 'y': y} if y else {'model': f'vaeloria:block/furniture/{id}'}) for d, y in ROT.items()}})
        s = p['solid'] or [f(max(0, min(16, q[i])) for q in p['boxes']) for i, f in ((0, min), (1, min), (2, min), (3, max), (4, max), (5, max))]; reg[id] = dict(kind='seat' if p['sit'] else 'soft' if p['soft'] else 'solid', light=p['light'], shape=[round(v, 1) for v in s])
    lang[f'block.vaeloria.{id}'] = p['name']
wj(D+'/furniture.json', reg); L = A+'/lang/vi_vn.json'; o = json.load(open(L)); o.update(lang); json.dump(o, open(L, 'w'), ensure_ascii=False, indent=2); print(len(P), 'món nội thất')

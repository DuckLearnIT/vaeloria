"""Cung, nỏ, phi đao, lao và đầu tên. Hình 3D dựng trong client/fx/Bows.java, ở đây ghi cách cầm, tên món và vẽ đầu tên. Chạy từ đâu cũng được, sau items.py và swords.py."""
import json, os
from PIL import Image, ImageDraw
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/vaeloria')
NAMES = dict(
 ash_longbow=('Trường Cung Gỗ Tần', 'Cung cũ của thợ săn cho mượn. Kéo nặng tay nhưng bắn đâu ra đấy.'),
 solbrook_longbow=('Trường Cung Solbrook', 'Gỗ phong đỏ, đầu cánh bịt đồng đèn. Dây căng nghe tiếng rất trầm.'),
 whitestone_longbow=('Trường Cung Bạch Thạch', 'Cánh ép sừng trắng viền vàng. Lính gác tường thành Bạch Thành dùng loại này.'),
 hunter_shortbow=('Đoản Cung Thợ Săn', 'Ghép từ sừng và gân, ngắn nên vừa chạy vừa kéo được, ngồi trên ngựa cũng bắn được.'),
 whitestone_shortbow=('Đoản Cung Bạch Thạch', 'Hai đầu cánh uốn ngược như mào chim. Kéo nhẹ, bật rất gắt.'),
 yard_knives=('Bộ Phi Đao Tập', 'Sáu lưỡi dao cánh én, ném ra rồi gọi về. Đồ của chỗ tập, không mang ra ngoài.'),
 yard_crossbow=('Nỏ Trống Tập', 'Nạp ba nấc, nấc cuối lắp được mũi hổ phách. Đồ của chỗ tập, không mang ra ngoài.'),
 yard_trapper=('Lao Thợ Bẫy Tập', 'Một cây lao và cuộn dây đặt bẫy. Đồ của chỗ tập, không mang ra ngoài.'),
 tip_pierce=('Đầu Tên Đục Giáp', 'Mũi nhọn vuông cạnh, xuyên qua một con và đâm thủng giáp. Bay chậm hơn.'),
 tip_saw=('Đầu Tên Răng Cưa', 'Trúng thì chảy máu một lúc.'),
 tip_rope=('Đầu Tên Buộc Dây', 'Bắn vào vách đá thì kéo mình lên. Bắn vào quái thì kéo nó lại.'),
 tip_bell=('Đầu Tên Chuông', 'Kêu leng keng chỗ nó rơi, quái bỏ đi xem.'),
 tip_smoke=('Đầu Tên Khói', 'Nổ ra đám khói che mắt.'),
 tip_oil=('Đầu Tên Dầu', 'Vỡ thành vũng dầu. Có lửa là cháy.'),
 tip_sap=('Đầu Tên Nhựa Cây', 'Dính chân quái xuống đất.'),
 bowstring=('Dây Cung Vuốt Sáp', 'Ngồi xuống, giữ chuột phải để thay dây cho cây cung mòn nhất trong thanh đồ. Dây vuốt sáp thì mưa không làm chùng.'))
def box(r, t, s): return dict(rotation=r, translation=t, scale=[s]*3)
for i in NAMES:
    if i.startswith('tip_') or i == 'bowstring':
        json.dump(dict(parent='item/generated', textures=dict(layer0=f'vaeloria:item/{i}')), open(f'{A}/models/item/{i}.json', 'w')); continue
    bow = 'bow' in i and i != 'yard_crossbow'; cross = i == 'yard_crossbow'
    third = box([0, 0, 0], [0, 2, 0], .88); first = box([0, 0, 0], [1, 3, 1], .5)
    gui = box([0, 0, -45], [-.6, -.6, 0], .84) if bow else box([0, 0, -45], [0, 0, 0], .8)
    if cross: gui = box([0, 0, -45], [0, 0, 0], .86)
    json.dump(dict(parent='builtin/entity', gui_light='front', textures=dict(particle='vaeloria:item/solbrook_iron'), display=dict(thirdperson_righthand=third, thirdperson_lefthand=third, firstperson_righthand=first, firstperson_lefthand=first,
        gui=gui, ground=box([90, 0, 0], [0, 0, 0], .55), fixed=box([0, 180, 45], [0, 0, 0], .88))), open(f'{A}/models/item/{i}.json', 'w'), indent=1)
L = f'{A}/lang/vi_vn.json'; lang = json.load(open(L))
for i, (n, d) in NAMES.items(): lang['item.vaeloria.'+i] = n; lang[f'item.vaeloria.{i}.about'] = d
json.dump(lang, open(L, 'w'), ensure_ascii=False, indent=2)
# đầu tên: cán chéo từ góc dưới trái, mũi ở góc trên phải
H = {'.': None, 'o': (58, 44, 38), 'w': (190, 146, 96), 'd': (140, 100, 62), 's': (226, 232, 238), 'g': (160, 170, 182), 'k': (74, 80, 94)}
def icon(name, rows, **extra):
    pal = {**H, **extra}; im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if pal.get(c): im.putpixel((x, y), pal[c]+(255,))
    im.save(f'{A}/textures/item/{name}.png')
SHAFT = ['................']*9 + ['....ow..........'.replace('....ow', '....ow')]
def shaft(im, n=6):
    for k in range(n):
        x, y = 2+k, 13-k
        for p, c in (((x, y), 'w'), ((x+1, y), 'd'), ((x-1, y), 'o'), ((x, y+1), 'o'), ((x+1, y+1), 'o')):
            if 0 <= p[0] < 16 and 0 <= p[1] < 16 and (c != 'o' or im.getpixel(p)[3] == 0): im.putpixel(p, H[c]+(255,))
def head(name, draw, n=6):
    im = Image.new('RGBA', (16, 16)); shaft(im, n); d = ImageDraw.Draw(im); draw(im, d); im.save(f'{A}/textures/item/{name}.png')
O = H['o']; S = H['s']; G = H['g']; K = H['k']
def pierce(im, d):
    d.polygon([(6, 7), (13, 1), (14, 2), (8, 9)], fill=(178, 190, 226), outline=(70, 78, 112)); d.line([(8, 7), (13, 2)], fill=(236, 240, 255))
def saw(im, d):
    d.polygon([(6, 7), (7, 3), (14, 1), (12, 8), (8, 9)], fill=(226, 120, 104), outline=(96, 36, 32)); d.line([(8, 7), (13, 2)], fill=(255, 214, 204))
    for p in ((8, 3), (10, 2), (12, 5), (11, 7)): im.putpixel(p, (0, 0, 0, 0))
def rope(im, d):
    d.polygon([(8, 6), (9, 2), (14, 1), (13, 6), (9, 7)], fill=S, outline=K)
    for k in range(3): d.line([(3+k*2, 9-k*2), (6+k*2, 12-k*2)], fill=(222, 190, 134)); d.line([(4+k*2, 9-k*2), (7+k*2, 12-k*2)], fill=(150, 112, 66))
def bell(im, d):
    d.ellipse([6, 2, 13, 9], fill=(250, 204, 92), outline=(120, 78, 24)); d.line([(8, 9), (13, 4)], fill=(150, 98, 30)); im.putpixel((8, 4), (255, 246, 200, 255)); im.putpixel((9, 3), (255, 246, 200, 255)); d.line([(13, 2), (14, 1)], fill=S)
def smoke(im, d):
    d.ellipse([6, 2, 13, 9], fill=(150, 160, 170), outline=(64, 70, 80)); d.arc([7, 3, 11, 7], 150, 300, fill=(216, 224, 230)); d.line([(6, 7), (8, 9)], fill=(222, 190, 134)); d.point([(12, 1), (14, 3), (14, 0)], fill=(206, 212, 218))
def oil(im, d):
    d.ellipse([6, 2, 13, 9], fill=(120, 72, 28), outline=(52, 30, 14)); d.line([(7, 6), (10, 3)], fill=(214, 156, 84)); d.line([(6, 7), (8, 9)], fill=(214, 150, 84)); d.line([(12, 3), (14, 1)], fill=S)
def sap(im, d):
    d.ellipse([6, 2, 13, 9], fill=(244, 176, 64), outline=(138, 80, 20)); d.line([(8, 5), (10, 3)], fill=(255, 240, 190)); d.line([(12, 9), (12, 11)], fill=(244, 176, 64)); d.line([(6, 7), (8, 9)], fill=(214, 150, 84)); d.line([(12, 3), (14, 1)], fill=S)
for n, f in dict(pierce=pierce, saw=saw, rope=rope, bell=bell, smoke=smoke, oil=oil, sap=sap).items(): head('tip_'+n, f, 5 if n in ('bell', 'smoke', 'oil', 'sap') else 6)
im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
d.ellipse([2, 3, 13, 13], outline=(112, 84, 52)); d.ellipse([3, 4, 12, 12], outline=(240, 224, 184)); d.ellipse([4, 5, 11, 11], outline=(206, 180, 132)); d.line([(10, 3), (14, 1)], fill=(240, 224, 184)); d.rectangle([6, 9, 9, 13], fill=(226, 170, 76), outline=(128, 84, 30))
im.save(f'{A}/textures/item/bowstring.png'); print('cung xong')

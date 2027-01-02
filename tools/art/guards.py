"""Khiên, búa, giáo, găng, xích chùy, rìu của Tiên Phong. Hình 3D dựng trong client/fx/Bulks.java, ở đây ghi tên món, cách cầm và vẽ búa nắn khiên. Chạy sau items.py."""
import json, os
from PIL import Image, ImageDraw
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/vaeloria')
NAMES = dict(
 rough_bulwark=('Khiên Rèn Dở Và Búa', 'Chiếc khiên Garrick bỏ dở nhiều năm, nay đã đánh xong một nửa. Nửa kia vẫn còn vết búa thô.'),
 solbrook_bulwark=('Khiên Đèn Và Búa Solbrook', 'Mặt khiên sơn đỏ, giữa gắn hổ phách. Nhận đòn nhiều thì cả khiên ấm lên.'),
 whitestone_bulwark=('Khiên Và Búa Bạch Thạch', 'Men trắng viền vàng. Lính gác cổng Bạch Thành cầm bộ này.'),
 willow_tower=('Khiên Tháp Gỗ Liễu Và Giáo', 'Gỗ liễu ghép dày, hai đai sắt. Ván cũ tháo từ cửa cống Bến Liễu.'),
 whitestone_tower=('Khiên Tháp Và Giáo Bạch Thạch', 'Cao gần bằng người. Cắm xuống đất thì thành một bức tường nhỏ.'),
 yard_gauntlets=('Găng Sắt Tập', 'Chặn bằng tay, tóm rồi ném. Đồ của chỗ tập, không mang ra ngoài.'),
 yard_flail=('Xích Chùy Tập', 'Giữ chuột trái để quay, quay càng lâu vòng càng rộng. Đồ của chỗ tập, không mang ra ngoài.'),
 yard_waraxe=('Rìu Chiến Tập', 'Không đỡ, chịu đòn rồi chém trả. Đồ của chỗ tập, không mang ra ngoài.'),
 dent_hammer=('Búa Nắn Khiên', 'Ngồi xuống, giữ chuột phải để nắn lại món móp nhất trong thanh đồ. Vết của boss thì nắn không mất.'))
def box(r, t, s): return dict(rotation=r, translation=t, scale=[s]*3)
for i in NAMES:
    if i == 'dent_hammer':
        json.dump(dict(parent='item/handheld', textures=dict(layer0=f'vaeloria:item/{i}')), open(f'{A}/models/item/{i}.json', 'w')); continue
    third = box([0, 0, 0], [0, 2, 0], .88); first = box([0, 0, 0], [1, 3, 1], .5)
    json.dump(dict(parent='builtin/entity', gui_light='front', textures=dict(particle='vaeloria:item/solbrook_iron'), display=dict(thirdperson_righthand=third, thirdperson_lefthand=third, firstperson_righthand=first, firstperson_lefthand=first,
        gui=box([0, 0, 0], [0, 0, 0], .96), ground=box([0, 0, 0], [0, 3, 0], .6), fixed=box([0, 180, 0], [0, 0, 0], 1))), open(f'{A}/models/item/{i}.json', 'w'), indent=1)
L = f'{A}/lang/vi_vn.json'; lang = json.load(open(L))
for i, (n, d) in NAMES.items(): lang['item.vaeloria.'+i] = n; lang[f'item.vaeloria.{i}.about'] = d
json.dump(lang, open(L, 'w'), ensure_ascii=False, indent=2)
im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im); O = (58, 44, 38)
for k in range(9):
    x, y = 2+k, 13-k
    for p, c in (((x, y), (196, 150, 98)), ((x+1, y), (146, 104, 64)), ((x-1, y), O), ((x, y+1), O), ((x+1, y+1), O)):
        if c != O or im.getpixel(p)[3] == 0: im.putpixel(p, c+(255,))
d.polygon([(6, 4), (9, 1), (14, 6), (11, 9)], fill=(160, 170, 182), outline=(56, 62, 74)); d.line([(8, 3), (12, 7)], fill=(206, 214, 222)); d.line([(9, 2), (13, 6)], fill=(232, 238, 244)); d.point([(8, 5), (10, 7)], fill=(112, 120, 134))
im.save(f'{A}/textures/item/dent_hammer.png'); print('khiên xong')

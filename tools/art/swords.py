"""Kiếm 3D: hình dựng trong client/fx/Swords.java, ở đây ghi cách cầm và tên món. Chạy sau items.py: python3 swords.py"""
import json, os
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/vaeloria')
NAMES = dict(
    willow_rapier=('Liễu Kiếm Solbrook', 'Lưỡi mảnh uốn được thành vòng. Cầm vào thấy nó muốn đi trước tay mình.'),
    whitestone_rapier=('Liễu Kiếm Bạch Thạch', 'Cốc tay khảm bột đá trắng, đâm ra nghe một tiếng rất mảnh.'),
    yard_drawblade=('Kiếm Rút Vỏ Tập', 'Lưỡi cong một bên, cất trong vỏ sơn đen. Đồ của phòng tập, không mang ra ngoài.'),
    yard_twins=('Cặp Kiếm Tập', 'Hai lưỡi ngắn cong như trăng non. Đồ của phòng tập, không mang ra ngoài.'),
    yard_greatsword=('Đại Kiếm Tập', 'Nặng đến mức phải dựa nó vào vai mới đi được. Đồ của phòng tập, không mang ra ngoài.'))
OLD = ['apprentice_sword', 'solbrook_blade', 'whitestone_sword', 'deserter_cleaver', 'hunter_knife', 'oathbreaker']
def show(i):
    big = i in ('oathbreaker', 'yard_greatsword'); s = .8 if big else .88; g = .8
    third = lambda m: dict(rotation=[50, 0, 0], translation=[0, 2.2, .6], scale=[s]*3)
    return dict(thirdperson_righthand=third(1), thirdperson_lefthand=third(-1), firstperson_righthand=dict(rotation=[0, 90, 20], translation=[1, 3, 1], scale=[.5]*3), firstperson_lefthand=dict(rotation=[0, 90, 20], translation=[1, 3, 1], scale=[.5]*3),
                gui=dict(rotation=[0, 0, -45], translation=[0, 0, 0], scale=[g]*3), ground=dict(rotation=[90, 0, 0], translation=[0, 0, 0], scale=[.55]*3), fixed=dict(rotation=[0, 180, 45], translation=[0, 0, 0], scale=[g*1.1]*3))
for i in [*OLD, *NAMES]:
    json.dump(dict(parent='builtin/entity', gui_light='front', textures=dict(particle='vaeloria:item/solbrook_iron'), display=show(i)), open(f'{A}/models/item/{i}.json', 'w'), indent=1)
L = f'{A}/lang/vi_vn.json'; lang = json.load(open(L))
for i, (n, d) in NAMES.items(): lang['item.vaeloria.'+i] = n; lang[f'item.vaeloria.{i}.about'] = d
lang['item.vaeloria.whetstone'] = 'Đá Mài'; lang['item.vaeloria.whetstone.about'] = 'Ngồi xuống, giữ chuột phải để mài thanh kiếm cùn nhất trong thanh đồ.'
from PIL import Image, ImageDraw
im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
for k, (top, front) in enumerate((((170, 166, 156), (126, 122, 114)),)):
    d.polygon([(2, 9), (10, 3), (14, 5), (6, 11)], fill=top+(255,)); d.polygon([(2, 9), (6, 11), (6, 14), (2, 12)], fill=front+(255,)); d.polygon([(6, 11), (14, 5), (14, 8), (6, 14)], fill=(98, 94, 90, 255))
for x, y in ((6, 8), (8, 6), (9, 7), (11, 5), (5, 9)): im.putpixel((x, y), (206, 202, 190, 255))
im.save(f'{A}/textures/item/whetstone.png'); json.dump(dict(parent='item/generated', textures=dict(layer0='vaeloria:item/whetstone')), open(f'{A}/models/item/whetstone.json', 'w'))
json.dump(lang, open(L, 'w'), ensure_ascii=False, indent=2); print('kiếm xong')

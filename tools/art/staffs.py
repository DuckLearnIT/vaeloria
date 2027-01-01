"""Trượng phép 3D: ba bậc gỗ, ba kiểu đầu, sáu loại lõi. Chạy: python3 staffs.py"""
import shutil, json, math, os, random
from PIL import Image
from skins import hexc, shade
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/vaeloria')
TIER = dict(apprentice_staff=('7a5634', '8a8a86', '5a3a22'), solbrook_staff=('4e3322', 'b8763c', '8a2e26'), whitestone_staff=('e4dfd0', 'c8a24c', '3a5a8a'))
CORE = ('b8b4c8', 'ff9a30', '7ad0e8', 'a8e8c0', 'c8a070', '7ac850')
def tex(name, fn):
    im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16): im.putpixel((x, y), (*fn(x, y), 255))
    im.save(f'{A}/textures/item/{name}.png')
R = random.Random(9); n = [[R.random() for _ in range(16)] for _ in range(16)]
for t, (wood, metal, wrap) in TIER.items():
    tex(t+'_wood', lambda x, y: shade(hexc(wood), .78+.1*math.sin(x*2.1+math.sin(y*.5)*1.3)+n[x][y//5]*.3))
    tex(t+'_metal', lambda x, y: shade(hexc(metal), 1.25-.035*(x+y)+n[x][y]*.1))
    tex(t+'_wrap', lambda x, y: shade(hexc(wrap), (1.15 if (x+y) % 4 < 2 else .8)+n[x][y]*.1))
for i, c in enumerate(CORE): tex(f'staff_core_{i}', lambda x, y: shade(hexc(c), 1.45-.07*math.hypot(x-5, y-5)+(.35 if (x, y) in ((4, 4), (5, 4), (4, 5)) else 0)))
hand = lambda s, y=0: dict(rotation=[0, 0, 0], translation=[0, y, 1], scale=[s]*3)
third = lambda s: dict(rotation=[62, 0, s*-5], translation=[0, 1.5, 1.5], scale=[.98]*3)
SHOW = dict(thirdperson_righthand=third(1), thirdperson_lefthand=third(-1), firstperson_righthand=dict(rotation=[-6, 10, 12], translation=[2.6, 2.3, -1.5], scale=[.46]*3), firstperson_lefthand=dict(rotation=[-6, -10, -12], translation=[2.6, 2.3, -1.5], scale=[.46]*3),
            gui=dict(rotation=[20, 30, -45], translation=[-1.6, -1.6, 0], scale=[.5]*3), ground=dict(rotation=[90, 0, 0], translation=[0, 0, 0], scale=[.6]*3), fixed=dict(rotation=[0, 0, -45], translation=[-1.5, -1.5, 0], scale=[.6]*3), head=hand(1))
# Hình trượng dựng trong client/fx/Staffs.java, ở đây chỉ ghi cách cầm.
M = f'{A}/models/item'; shutil.rmtree(M+'/staff', ignore_errors=True)
for t in TIER: json.dump(dict(parent='builtin/entity', gui_light='front', textures=dict(particle=f'vaeloria:item/{t}_wood'), display=SHOW), open(f'{M}/{t}.json', 'w'), indent=1)
L = f'{A}/lang/vi_vn.json'; lang = json.load(open(L))
for t, n, d in (('apprentice_staff', 'Trượng Tập Chép', 'Cây gậy sồi Soren dùng để chống khi leo đồi, đầu gắn một mẩu đá mài nhẵn.'), ('solbrook_staff', 'Trượng Đồng Solbrook', 'Gỗ phong sẫm bọc đồng đỏ. Cầm lâu thấy ấm tay.'), ('whitestone_staff', 'Trượng Bạch Thạch', 'Gỗ tẩy trắng khảm bột đá Bạch Thành, nét vẽ ra nghe như chuông.')): lang['item.vaeloria.'+t] = n; lang[f'item.vaeloria.{t}.about'] = d
json.dump(lang, open(L, 'w'), ensure_ascii=False, indent=2); print('trượng xong')

"""Ba cổ vật của Học Viện Mạch Thuật: icon, model, tên. Chạy sau items.py: python3 covat.py"""
import json, os
src = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "items.py")).read().split("\nadd(")[0]; exec(compile(src, "items.py", "exec"))
add('ember_charm', E().line(4, 1, 7, 5, '8a6a3a').line(12, 1, 9, 5, '8a6a3a', .8).ell(8, 10, 4.4, 4.8, '5a3a28').ell(8, 10, 2.6, 3.2, 'e0702a', hi=1.35, lo=.8).dot(7, 9, 'ffe0a0').dot(8, 10, 'ffd080').dot(7, 11, 'ffb050'),
    'Bùa Than Hồng', 'Cục than bọc da, ba trăm năm vẫn ấm. Mang theo người: món ăn hồi thêm 8% máu.')
add('river_ring', E().shape(lambda x, y: 9 <= (x-7.5)**2+(y-9.5)**2 <= 23, 'c0c8cc').ell(7.5, 3.6, 2.6, 2.4, '3a8ac8', hi=1.35).dot(7, 3, 'd8f4ff').dot(3, 10, '7ab8d8').dot(12, 9, '7ab8d8'),
    'Nhẫn Dòng Sông', 'Áp vào tai nghe tiếng nước. Mang theo người: gần nước thì Thể lực hồi nhanh hơn 15%.')
add('north_feather', E().line(3, 14, 13, 2, 'e8eef4', 1.1).shape(lambda x, y: abs((x-3)+(y-14)) <= 3 and 5 <= x <= 13 and 2 <= y <= 12, 'c8d8e8').line(3, 14, 13, 2, 'ffffff', 1.1).dot(4, 12, 'c8a24c').dot(5, 12, 'c8a24c').dot(4, 13, 'c8a24c').dot(9, 10, '8aa8c8').dot(12, 6, '8aa8c8'),
    'Lông Gió Bắc', 'Thả ra thì nó bay ngược gió. Mang theo người: né đỡ tốn Thể lực hơn 10%.')
L = f'{A}/lang/vi_vn.json'; lang = json.load(open(L))
for i, (n, d) in N.items():
    json.dump({'parent': 'minecraft:item/generated', 'textures': {'layer0': f'vaeloria:item/{i}'}}, open(f'{A}/models/item/{i}.json', 'w')); lang[f'item.vaeloria.{i}'] = n; lang[f'item.vaeloria.{i}.about'] = d
json.dump(lang, open(L, 'w'), ensure_ascii=False, indent=2); print(len(N))

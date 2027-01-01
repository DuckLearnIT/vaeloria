"""Xoay từ khung gốc (Aurelia phía đông) sang thế giới thật (Aurelia phía nam, đúng lore). Mọi thứ ghi ra cho game đều đi qua đây.
Điểm (x, z) thành (-z, x), khối (x, z) thành khối (-z-1, x), góc nhìn cộng 90 độ."""
import re
import numpy as np
from kit import spin
FACE3 = {2: 5, 5: 3, 3: 4, 4: 2}; 
def image(a): return np.rot90(a, -1)
def block(x, z): return -z-1, x
def point(a): return [-a[2], a[1], a[0], (a[3]+90) % 360] if len(a) == 4 else [-a[2], a[1], a[0], *a[3:]]
def state(s): return spin(s, 1)
def entity(x, y, z, d):
    m = re.search(r'TileX:(-?\d+),TileY:(-?\d+),TileZ:(-?\d+)', d)
    if m: a, c = block(int(m[1]), int(m[3])); d = d.replace(m[0], f'TileX:{a},TileY:{m[2]},TileZ:{c}')
    d = re.sub(r'Facing:(\d)b', lambda q: f'Facing:{FACE3[int(q[1])]}b', d); d = re.sub(r'facing:(\d)b', lambda q: f'facing:{(int(q[1])+1) % 4}b', d)
    d = re.sub(r'Rotation:\[(-?[\d.]+)f', lambda q: f'Rotation:[{(float(q[1])+90) % 360}f', d); return -z, y, x, d

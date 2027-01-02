"""Làng Solbrook mới: mặt bằng từng nhà vẽ bằng chữ. Mỗi hàm nhận Frame, mặt tiền nhìn về z=0."""
from matbang import *
from solbrook import *
def cua_mai(f, x0, y):
    """Cửa sổ mái rộng 4 khối nhô ra trước, mái nhỏ hai dốc riêng. x0 là cột trái, y là hàng chân mái của nhà."""
    f.box(x0, y, -1, x0+3, y+2, -1, f.s.wall); f.box(x0+1, y+1, -1, x0+2, y+1, -1, 'glass_pane')
    for x in (x0, x0+3): f.box(x, y, -1, x, y+2, -1, log(f.s.post))
    f.box(x0+1, y, 0, x0+2, y+1, 3, 'air')
    for z in range(-2, 4):
        if z >= 0: f.box(x0, y+1, z, x0, y+2, z, f.s.wall); f.box(x0+3, y+1, z, x0+3, y+2, z, f.s.wall)
        f.p(x0-1, y+2, z, stairs(f.s.trim, 'east')); f.p(x0+4, y+2, z, stairs(f.s.trim, 'west')); f.p(x0, y+3, z, stairs(f.s.trim, 'east')); f.p(x0+3, y+3, z, stairs(f.s.trim, 'west')); f.box(x0+1, y+4, z, x0+2, y+4, z, slab(f.s.trim)); f.box(x0+1, y+3, z, x0+2, y+3, z, f.s.trimblock)
def dau_hoi(f, W, D, mai, ridge='x', nho=0, kinh=True):
    """Khung gỗ và cửa sổ nhỏ ở hai đầu hồi của mái thường (không steep). Gọi ngay sau gable."""
    a0, a1 = (-nho, D-1) if ridge == 'x' else (0, W-1); g, d = (a0+a1)//2, (a1-a0+2)//2; P = lambda t, y, k, s: f.p(k, y, t, s) if ridge == 'x' else f.p(t, y, k, s); ax = 'z' if ridge == 'x' else 'x'
    for k in ((0, W-1) if ridge == 'x' else (-nho, D-1)):
        for y in range(mai, mai+d-2): P(g, y, k, log(f.s.post))
        for t in range(a0+3, a1-2): P(t, mai+2, k, log(f.s.beam, ax))
        for t in (g-3, g+3):
            for y in (mai, mai+1): P(t, y, k, log(f.s.post))
        if kinh: [P(t, mai+y, k, 'glass_pane') for t in (g-1, g+1) for y in (0, 1)]

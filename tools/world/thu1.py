"""Dựng thử một nhà trên đất phẳng giả, không đụng bản đồ: báo lỗi mặt bằng, kiểm trần thang và giường. python3 thu1.py quan_tro lo_ren ..."""
import sys, kit
from lang import *
kit.HM.a[:] = 67
MEM = ('air', 'carpet', 'lantern', 'curtain', 'hook', 'chandelier', 'herbs')
def thu(fn, rot=0):
    w = World(); w.dry = True; f = Frame(w, 0, None, 0, rot); fn(f); w.dry = False; w.clear(); f = Frame(w, 0, None, 0, rot); fn(f); return w, f
def thang(f):
    """Trên mỗi ô cầu thang phải trống 4 khối, trừ thảm và đồ mỏng."""
    loi = []
    for y, t in getattr(f, 'thang', {}).items():
        for a, b in t['o']:
            d = next(q for q in range(y+8, y-1, -1) if 'stairs' in f.g(a, q, b) and 'half=bottom' in f.g(a, q, b) or 'planks' in f.g(a, q, b) and q < t['san'])+1
            loi += [(a, q, b, f.g(a, q, b)) for q in range(d, d+4) if f.g(a, q, b) != 'air' and not any(m in f.g(a, q, b) for m in MEM)]
    return loi
if __name__ == '__main__':
    for n in sys.argv[1:]:
        w, f = thu(globals()[n]); print(n, len(w.b), 'khối, thang vướng:', thang(f) or 'không', '| giường', sum(k.startswith('bed') for k in f.anchors), '| mốc', sorted(k for k in f.anchors if not k.startswith('bed')))

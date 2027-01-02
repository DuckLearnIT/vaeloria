"""Giãn bản đồ: khoảng cách giữa các nơi dài ra GIAN lần, còn đất quanh từng cụm công trình được bê nguyên sang chỗ mới.
Mọi tọa độ ở đây theo khung gốc, xem orient.py."""
import numpy as np
from regions import GIAN, GOC_SIZE
# cụm: (ô đất giữ nguyên x0, z0, x1, z1), lõi dùng để tính độ dời (các lõi không được đè nhau)
CUM = {
 'solbrook': ((1000, -634, 1226, -396), None), 'dongvang': ((682, -478, 894, -222), None), 'benlieu': ((842, -124, 1018, 34), None),
 'cuadap':   ((734, -118, 826, -42), None),    'rungphong': ((966, 234, 1046, 340), None), 'coigio': ((518, -414, 678, -174), None),
 'damsay':   ((1032, 378, 1218, 498), None),   'moda': ((798, 250, 886, 342), (826, 250, 886, 342)), 'bachthanh': ((604, 236, 822, 472), None), 'deosuong': ((790, -790, 890, -580), None),
}
def o_dat(k): return CUM[k][0]
def loi(k): return CUM[k][1] or CUM[k][0]
def doi(k):
    """Độ dời (dx, dz) của một cụm: bản vẽ gốc cộng thêm số này là ra chỗ mới."""
    x0, z0, x1, z1 = loi(k); return int(round((GIAN-1)*(x0+x1)/2)), int(round((GIAN-1)*(z0+z1)/2))
def xa(r, x, z): return np.hypot(np.maximum(np.maximum(r[0]-x, x-r[2]), 0), np.maximum(np.maximum(r[1]-z, z-r[3]), 0))
def toi(p):
    """Điểm ở bản gốc nằm ở đâu trên bản đã giãn. Trong lõi các cụm là dời thẳng, ở giữa thì kéo giãn dần."""
    p = np.asarray(p, float); x, z = p[..., 0], p[..., 1]; ks = list(CUM); t = [np.clip(1-xa(loi(k), x, z)/90, 0, 1) for k in ks]; w = [q*q*(3-2*q) for q in t]
    nen = np.ones_like(x)
    for q in w: nen = nen*(1-q)
    dx, dz, tong = nen*(GIAN-1)*x, nen*(GIAN-1)*z, nen+1e-12
    for i, k in enumerate(ks):
        v = w[i]
        for j in range(len(ks)):
            if j != i: v = v*(1-w[j])
        a, b = doi(k); dx, dz, tong = dx+v*a, dz+v*b, tong+v
    return np.stack([x+dx/tong, z+dz/tong], -1)
def ve(S, step=8):
    """Lưới ngược: mỗi điểm của bản mới ứng với chỗ nào ở bản gốc. Trả về hai mảng S x S."""
    from scipy.interpolate import LinearNDInterpolator
    from scipy import ndimage as nd
    a = np.arange(-GOC_SIZE//2-16, GOC_SIZE//2+17, 6.); q = np.stack(np.meshgrid(a, a), -1).reshape(-1, 2); f = LinearNDInterpolator(toi(q), q)
    n = S//step; c = (np.arange(n+1))*step-S/2; gx, gz = np.meshgrid(c, c); r = f(np.stack([gx, gz], -1)); r = np.where(np.isnan(r), np.stack([gx, gz], -1)/GIAN, r); o = (np.arange(S)+.5)/step; M = np.meshgrid(o, o, indexing='ij')
    return [nd.map_coordinates(r[..., i].astype(np.float32), M, order=1, mode='nearest').astype(np.float32) for i in (0, 1)]

# ---- phần thêm khi mở rộng kinh đô, tọa độ riêng của cụm bachthanh
NEN = [(428, 226, 606, 474, 90.5, 52), (646, 470, 752, 512, 93.5, 34)]      # (x0, z0, x1, z1, cao, bề rộng chân dốc)
# đầu đường mới: (x, z, cụm) và các đoạn nối
DUONG = dict(ngoaithanh=(425, 322, 'bachthanh'), coigio=(606, -262, 'coigio'))
NOI = [('ngoaithanh', 'coigio')]
def khu(towns):
    """Khu dân cư thêm sau, không có trong bố cục gốc."""
    a, b = doi('bachthanh'); return dict(ngoaithanh=dict(name='Ngoại Thành', kingdom='aurelia', kind='quarter', x=518+a, z=350+b, y=91, radius=132, shape='valley'))

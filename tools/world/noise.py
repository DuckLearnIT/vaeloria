import numpy as np
from scipy import ndimage as nd
def value(shape, cell, seed):
    """Nhiễu trơn trong khoảng xấp xỉ -1..1, mỗi ô lưới rộng cell pixel."""
    r = np.random.default_rng(seed); n = [int(np.ceil(s / cell)) + 4 for s in shape]
    g = nd.spline_filter(r.uniform(-1, 1, n).astype(np.float32), 3)
    off = r.uniform(0, 1, 2)
    y = np.arange(shape[0], dtype=np.float32) / cell + 1 + off[0]; x = np.arange(shape[1], dtype=np.float32) / cell + 1 + off[1]
    # tách trục để nhanh: nội suy bậc 3 theo từng chiều
    def basis(t, m):
        i = np.floor(t).astype(int); f = t - i
        w = np.stack([(1-f)**3, 3*f**3-6*f**2+4, -3*f**3+3*f**2+3*f+1, f**3]) / 6
        M = np.zeros((len(t), m), np.float32)
        for k in range(4): M[np.arange(len(t)), i - 1 + k] += w[k]
        return M
    return (basis(y, n[0]) @ g @ basis(x, n[1]).T) * 1.1
def fbm(shape, cell, octaves, seed, gain=.5, ridged=False, erode=0.):
    s = np.zeros(shape, np.float32); a = 1.; t = 0.; dx = dz = 0
    for o in range(octaves):
        v = value(shape, cell / 2**o, seed * 101 + o)
        if ridged: v = 1 - 2 * np.abs(v)
        if erode:
            gz, gx = np.gradient(v); k = cell / 2**o; dx = dx + a*gx*k; dz = dz + a*gz*k
            v = v / (1 + erode * (dx**2 + dz**2))
        s += a * v; t += a; a *= gain
    return s / t

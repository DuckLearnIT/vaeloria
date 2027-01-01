"""Cầu nối tới erode.c và vài hàm đổi cỡ lưới."""
import ctypes, os, subprocess
import numpy as np
from scipy import ndimage as nd
from paths import WORK
HERE = os.path.dirname(os.path.abspath(__file__)); SO = WORK+'/erode.so'
if not os.path.exists(SO) or os.path.getmtime(SO) < os.path.getmtime(HERE+'/erode.c'):
    os.makedirs(os.path.dirname(SO), exist_ok=True); subprocess.run(['gcc', '-O3', '-march=native', '-ffast-math', '-shared', '-fPIC', '-o', SO, HERE+'/erode.c', '-lm'], check=True)
lib = ctypes.CDLL(SO); F = np.ctypeslib.ndpointer(np.float32, flags='C'); B = np.ctypeslib.ndpointer(np.uint8, flags='C'); c = ctypes
lib.fluvial.argtypes = [F, F, F, B, F, F, c.c_int, c.c_float, c.c_int, c.c_float, c.c_float]
lib.droplets.argtypes = [F, F, c.c_int, c.c_int, c.c_uint64, c.c_float, c.c_float]
lib.slump.argtypes = [F, F, B, c.c_int, c.c_int]
f4 = lambda a: np.ascontiguousarray(a, np.float32)
def fluvial(h, up, kf, fixed, talus, dx, iters, dt, diff):
    area = np.zeros_like(h); lib.fluvial(h, f4(up), f4(kf), np.ascontiguousarray(fixed, np.uint8), f4(talus), area, len(h), dx, iters, dt, diff); return area
def droplets(h, soft, count, seed, erode, cap): lib.droplets(h, f4(soft), len(h), count, seed, erode, cap)
def slump(h, talus, fixed, iters): lib.slump(h, f4(talus), np.ascontiguousarray(fixed, np.uint8), len(h), iters)
def resize(a, n, how='mean'):
    m = len(a)
    if how == 'up' and n > m:
        o = (np.arange(n)+.5)*m/n-.5; return nd.map_coordinates(a, np.meshgrid(o, o, indexing='ij'), order=3, mode='nearest').astype(np.float32)
    if n == m or how == 'up': return a.astype(np.float32)
    k = m//n
    if how == 'mid': return a[k//2::k, k//2::k].astype(np.float32)
    b = a.reshape(n, k, n, k); return (b.min((1, 3)) if how == 'min' else b.mean((1, 3))).astype(np.float32)

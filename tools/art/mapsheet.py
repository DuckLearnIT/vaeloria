"""Vẽ tờ bản đồ tay từ dữ liệu địa hình thật: nền giấy, bóng núi, đường, nhà. Aurelia vẽ rõ, vùng chưa tới phủ sương.
Chạy sau world/build.py: python3 mapsheet.py"""
import os, sys, struct, gzip, glob
import numpy as np
from PIL import Image, ImageFilter
from scipy import ndimage as nd
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE+'/../world')
from regions import INDEX, R, SIZE, HALF
from paths import WORK
m = np.load(WORK+'/map.npz'); H = np.load(WORK+'/H_final.npy').astype(np.float32); reg, road, river = m['region'], m['road'].astype(np.float32), m['river'].astype(np.float32)
H, reg, road, river = (np.rot90(a, -1).copy() for a in (H, reg, road, river))      # sang khung thật
hx = lambda c: np.array([int(c[i:i+2], 16) for i in (0, 2, 4)], np.float32)
COL = dict(solbrook='a9b878', wheat='d8bf6c', willow='9fb77c', maple='c98a5a', windhill='bdb886', reedmarsh='93a077', whitestone='cfcbb2')
KING = dict(aurelia='b9b887', kazenori='9db59a', qasir='dcc68e', skjold='c6cdcb')
lut = np.tile(hx('b9b49a'), (64, 1))
for k, v in R.items(): lut[INDEX[k]] = hx(COL.get(k, KING[v[1]]))
c = np.stack([nd.gaussian_filter(lut[reg][..., i], 7) for i in range(3)], -1)
S = nd.gaussian_filter(H, 2.2); gz, gx = np.gradient(S); hill = np.clip(1-.34*(gx+gz), .5, 1.32)[..., None]; c = c*hill*(1+np.clip((H-80)/520, -.05, .18))[..., None]
steep = np.clip((np.hypot(gx, gz)-.9)/1.2, 0, 1)[..., None]; c = c*(1-.35*steep)+hx('8d7a62')*.35*steep
line = (np.floor(S/20) != np.floor(np.roll(S, 1, 0)/20)) | (np.floor(S/20) != np.floor(np.roll(S, 1, 1)/20)); c[line] *= .9
water = H < 62.5; d = nd.distance_transform_edt(water); sea = hx('6f9fae')*np.clip(1.06-d/150, .74, 1.06)[..., None]; c = np.where(water[..., None], sea, c)
edge = nd.binary_dilation(water, iterations=2) & ~water; c[edge] = c[edge]*.35+hx('4c4a3a')*.65
r = (road < 2.6) & ~water; c[nd.binary_dilation(r, iterations=1) & ~water] = hx('6d5434'); c[r] = hx('ecd9a8')
house = np.zeros(H.shape, bool)            # cột có khối cao hơn mặt đất từ 4 trở lên là nhà
pal = open(glob.glob(os.environ.get('BAKED', HERE+'/../../src/main/resources/data/vaeloria/world/baked')+'/palette.txt')[0]).read().split('\n')
soft = [any(k in p for k in ('leaves', 'log', 'wood[', 'air', 'lantern', 'chain', 'vaeloria:')) or p == 'water' for p in pal]
for f in glob.glob(os.environ.get('BAKED', HERE+'/../../src/main/resources/data/vaeloria/world/baked')+'/r_*.bin'):
    b = gzip.open(f).read(); o = 4
    for _ in range(struct.unpack_from('>i', b)[0]):
        cx, cz, n = struct.unpack_from('>hhi', b, o); o += 8
        for _ in range(n):
            q, y, ln, p = struct.unpack_from('>BhhH', b, o); o += 7
            if not soft[p]:
                X, Z = cx*16+(q >> 4)+HALF, cz*16+(q & 15)+HALF
                if y+ln-1 > H[Z, X]+4: house[Z, X] = True
        n, = struct.unpack_from('>i', b, o); o += 4
        for _ in range(n): o += 6; ln, = struct.unpack_from('>i', b, o); o += 4+ln
        n, = struct.unpack_from('>i', b, o); o += 4
        for _ in range(n): o += 24; ln, = struct.unpack_from('>i', b, o); o += 4+ln
house = nd.binary_opening(house, iterations=1); rim = nd.binary_dilation(house, iterations=1) & ~house; c[np.roll(house, (2, 2), (0, 1)) & ~house] *= .72; c[rim] = hx('4a2e1e'); c[house] = hx('b5654a')*(.92+.16*((np.indices(H.shape).sum(0)//3 % 2)[house])[:, None])
# sương giấy ngoài Aurelia
own = np.isin(reg, [INDEX[k] for k, v in R.items() if v[1] == 'aurelia']); own = nd.binary_closing(own | (nd.distance_transform_edt(~own) < 40)); f = np.clip(nd.gaussian_filter((~own).astype(np.float32), 26)*1.15, 0, 1)[..., None]
rng = np.random.default_rng(5); cloud = nd.zoom(nd.gaussian_filter(rng.random((SIZE//32+1, SIZE//32+1)), 1.6), 32, order=1)[:SIZE, :SIZE]; cloud = (cloud-cloud.min())/(cloud.max()-cloud.min()); paper = hx('cdbb93')*(.86+.22*cloud)[..., None]
c = c*(1-.82*f)+paper*.82*f
c *= (.97+.06*nd.gaussian_filter(rng.random(H.shape), .8))[..., None]; c = c*np.array([1.02, 1, .95])
im = Image.fromarray(np.clip(c, 0, 255).astype(np.uint8)).resize((SIZE//2, SIZE//2), Image.LANCZOS).quantize(200, dither=Image.Dither.NONE)
os.makedirs(HERE+'/../../src/main/resources/assets/vaeloria/textures/gui', exist_ok=True); im.save(HERE+'/../../src/main/resources/assets/vaeloria/textures/gui/map.png', optimize=True); im.convert('RGB').crop((SIZE*5//16, SIZE//8, SIZE//2, SIZE*2//5)).save(WORK+'/map.png')

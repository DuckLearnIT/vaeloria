"""Bản đồ đường đồng mức có lưới tọa độ để xếp nhà. contour.py OUT x0 z0 x1 z1 [w]"""
import sys, numpy as np
from paths import WORK
from regions import HALF
from PIL import Image, ImageDraw
m = np.load(WORK+'/map.npz'); H = m['H']; x0, z0, x1, z1 = map(int, sys.argv[2:6]); s = (slice(z0+HALF, z1+HALF), slice(x0+HALF, x1+HALF)); h = H[s].astype(float); W = int(sys.argv[6]) if len(sys.argv) > 6 else 800; k = W/(x1-x0)
c = np.stack([(h-60)*5+60]*3, -1).clip(0, 255); c[h < 63] = (60, 110, 190); c[m['road'][s] < 3] = (210, 170, 100); g = (np.floor(h/2) != np.floor(np.roll(h, 1, 0)/2)) | (np.floor(h/2) != np.floor(np.roll(h, 1, 1)/2)); c[g] *= .8
im = Image.fromarray(c.astype(np.uint8)).resize((W, int((z1-z0)*k)), Image.NEAREST); d = ImageDraw.Draw(im); st = 20
for x in range((x0//st+1)*st, x1, st): d.line([((x-x0)*k, 0), ((x-x0)*k, im.height)], fill=(200, 60, 60)); d.text(((x-x0)*k+1, 1), str(x), fill=(255, 220, 0))
for z in range((z0//st+1)*st, z1, st):
    d.line([(0, (z-z0)*k), (W, (z-z0)*k)], fill=(200, 60, 60)); d.text((1, (z-z0)*k+1), str(z), fill=(255, 220, 0))
    for x in range((x0//st+1)*st, x1, st): d.text(((x-x0)*k+3, (z-z0)*k+10), str(int(h[z-z0, x-x0])), fill=(0, 255, 120))
im.save(sys.argv[1])

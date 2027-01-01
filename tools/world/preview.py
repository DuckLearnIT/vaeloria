import sys, numpy as np, json
from paths import WORK
from PIL import Image, ImageDraw, ImageFont
from regions import *
m = np.load(WORK+'/map.npz'); H = m['H'].astype(np.float32); bm = m['bm']
COL = dict(solbrook='8fb765', wheat='d9b84a', willow='7fae5c', maple='c4502e', windhill='a9b56a', reedmarsh='6f8152', whitestone='c9cdb4', tea='6fa653', bamboo='4f9a4a', mistriver='6d9a7c', redkiln='b0664a', jadekarst='5c9c86', lanternlake='87a07a', torii='8296a3', redgorge='b4583a', nomad='bfae62', datepalm='9bb452', claybazaar='cfa877', quicksand='e6cf8c', saltflat='eeeae0', amberheart='d99a3c', snowpine='a9c4c4', hotspring='7fb48e', whitehunt='e9f1f4', icebay='bcdbe8', runeplateau='9aa7b8', bellglacier='cfe4f2', hearth='8d97a4', brokenwood='6e6a4c', saltbones='d8cdb6', frostvale='b4cbd6', bonefield='a59f92', rift='6a4a8c', storm='2f5d86', river='3f86b4', road='e8d9b0', town='f2ecd8')
lut = np.array([[int(COL[i][k:k+2], 16) for k in (0, 2, 4)] for i in IDS], np.float32)
x0, z0, x1, z1 = map(int, sys.argv[2:6]) if len(sys.argv) > 5 else (-HALF, -HALF, HALF, HALF)
s = (slice(z0+HALF, z1+HALF), slice(x0+HALF, x1+HALF)); H = H[s]; c = lut[bm[s]]
from scipy import ndimage as nd; gz, gx = np.gradient(nd.gaussian_filter(H, 1.6 if len(sys.argv) < 6 else .8)); sd = np.clip(1 - .42*(gx+gz) , .45, 1.5)[..., None]; w = H < SEA
c = np.where(w[..., None], lut[INDEX['river']]*np.clip(1-(SEA-H)/60, .45, 1)[..., None], c*sd*(.75+H/300)[..., None])
im = Image.fromarray(np.clip(c, 0, 255).astype(np.uint8)); W = int(sys.argv[6]) if len(sys.argv) > 6 else 1000
k = W/im.width; im = im.resize((W, int(im.height*k)), Image.LANCZOS); d = ImageDraw.Draw(im)
try: ft = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 13)
except Exception: ft = None
for t in json.load(open('../../src/main/resources/data/vaeloria/world/world.json'))['towns'].values():
    a, b = (t['x']-x0)*k, (t['z']-z0)*k; d.ellipse([a-4, b-4, a+4, b+4], fill='white', outline='black'); d.text((a+6, b-7), t['name'], font=ft, fill='white', stroke_width=2, stroke_fill='black')
im.save(sys.argv[1])

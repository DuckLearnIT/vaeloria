"""Hình sương của cutscene: 4 cụm mây mềm trong một tờ 1024x256, trắng, độ trong nằm ở kênh alpha. Chạy: python3 film.py"""
import os, numpy as np
from PIL import Image
from scipy import ndimage as nd
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/vaeloria/textures/fx/film_mist.png')
S = 256; r = np.random.default_rng(402); y, x = np.mgrid[0:S, 0:S]/(S-1)*2-1; cells = []
for i in range(4):
    n = sum(nd.zoom(r.random((k+3, k+3)), S/(k), order=3)[:S, :S]*a for k, a in ((3, 1), (6, .55), (12, .3), (24, .16), (48, .07))); n = (n-n.min())/np.ptp(n)
    d = np.sqrt((x/.96)**2+(y/.8)**2); a = np.clip(1-d, 0, 1)**1.1*np.clip((n-.22)*1.7, 0, 1); a = nd.gaussian_filter(a, 1.4); a /= a.max()
    cells.append(np.dstack([np.full((S, S, 3), 255.), a*255]))
Image.fromarray(np.hstack(cells).astype(np.uint8), 'RGBA').save(OUT, optimize=True); print(os.path.getsize(OUT))

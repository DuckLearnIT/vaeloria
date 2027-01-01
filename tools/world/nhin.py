"""Nhìn từ trên xuống một khoảnh đã dựng, khỏi phải mở game: python3 nhin.py ra.png cụm|- x0 z0 x1 z1 [cỡ mỗi khối] [cắt ở y]
Tọa độ theo bản vẽ của cụm (khung gốc). Cắt ở y thì bỏ mọi khối cao hơn, để xem bên trong nhà."""
import glob, gzip, os, struct, sys
import numpy as np
from PIL import Image, ImageDraw
import gian
from paths import WORK
from regions import HALF
BAKED = os.environ.get('BAKED', os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data/vaeloria/world/baked'))
MAU = [('water', (70, 120, 190)), ('leaves', (70, 120, 50)), ('grass', (120, 160, 80)), ('moss', (100, 130, 70)), ('quartz', (236, 232, 224)), ('calcite', (222, 224, 220)), ('diorite', (196, 196, 198)), ('dark_prismarine', (60, 100, 92)), ('deepslate', (78, 78, 84)),
       ('brick', (150, 110, 96)), ('stone', (132, 132, 132)), ('andesite', (140, 142, 142)), ('cobble', (120, 120, 120)), ('blackstone', (48, 44, 52)), ('sand', (216, 204, 160)), ('dark_oak', (70, 48, 28)), ('spruce', (112, 82, 48)), ('birch', (200, 180, 124)), ('oak', (160, 128, 78)),
       ('mangrove', (118, 54, 48)), ('red', (160, 48, 40)), ('blue', (60, 80, 170)), ('yellow', (220, 180, 60)), ('white', (232, 232, 232)), ('green', (80, 110, 40)), ('copper', (150, 120, 90)), ('path', (150, 124, 74)), ('dirt', (124, 92, 64)), ('mud', (92, 78, 70)), ('lantern', (255, 200, 90)), ('gravel', (130, 126, 124)),
       ('handcrafted', (176, 120, 70)), ('vaeloria', (200, 90, 140)), ('natures', (120, 150, 70)), ('wool', (210, 200, 200)), ('iron', (190, 190, 196)), ('gold', (230, 190, 60))]
def mau(s):
    return next((c for k, c in MAU if k in s), (170, 150, 130))
def doc(x0, z0, x1, z1, cat=999):
    """Khối trên cùng của từng cột trong ô [x0..x1) x [z0..z1) khung gốc chung: (chỉ số loại, độ cao)."""
    pal = open(BAKED+'/palette.txt').read().split('\n'); T = np.full((z1-z0, x1-x0), -1); Y = np.full(T.shape, -99); K = np.full(T.shape, -99)
    bo = np.array([p == 'air' or 'cave_air' in p for p in pal])
    for rx in range(-z1 >> 7, (-z0 >> 7)+1):
        for rz in range(x0 >> 7, (x1 >> 7)+1):
            f = f'{BAKED}/r_{rx}_{rz}.bin'
            if not os.path.exists(f): continue
            b = gzip.open(f).read(); o = 4
            for _ in range(struct.unpack_from('>i', b)[0]):
                cx, cz, n = struct.unpack_from('>hhi', b, o); o += 8
                for _ in range(n):
                    q, y, ln, p = struct.unpack_from('>BhhH', b, o); o += 7; gx, gz = cx*16+(q >> 4), cz*16+(q & 15); x, z = gz, -gx-1
                    if y > cat or not (x0 <= x < x1 and z0 <= z < z1): continue
                    if bo[p]: K[z-z0, x-x0] = max(K[z-z0, x-x0], y+ln-1); continue
                    t = min(y+ln-1, cat)
                    if t > Y[z-z0, x-x0]: Y[z-z0, x-x0] = t; T[z-z0, x-x0] = p
                for w in (6, 24):
                    k, = struct.unpack_from('>i', b, o); o += 4
                    for _ in range(k): o += w; ln, = struct.unpack_from('>i', b, o); o += 4+ln
    return T, Y, K, pal
def anh(out, cum, x0, z0, x1, z1, s=4, cat=999):
    a, b = gian.doi(cum) if cum != '-' else (0, 0); T, Y, K, pal = doc(x0+a, z0+b, x1+a, z1+b, cat); H = np.load(WORK+'/H_final.npy')[z0+b+HALF:z1+b+HALF, x0+a+HALF:x1+a+HALF].astype(int)
    lut = np.array([mau(p) for p in pal]+[(126, 158, 88)], float); G = (T < 0) | ((Y < H) & (K < H) & (cat > 900)); C = lut[np.where(G, len(pal), T)]; Z = np.where(G, np.minimum(H, cat), Y)
    d = np.zeros(Z.shape); d[1:] += np.sign(Z[1:]-Z[:-1]); d[:, 1:] += np.sign(Z[:, 1:]-Z[:, :-1]); C = C*(1+.13*d)[..., None]*(.9+.1*np.sin(Z*.8))[..., None]
    im = Image.fromarray(np.clip(C, 0, 255).astype(np.uint8)).resize(((x1-x0)*s, (z1-z0)*s), 0); g = ImageDraw.Draw(im)
    for x in range(x0-x0 % 20+20, x1, 20): g.line([((x-x0)*s, 0), ((x-x0)*s, 6)], fill=(255, 0, 0)); g.text(((x-x0)*s+2, 0), str(x), fill=(200, 0, 0))
    for z in range(z0-z0 % 20+20, z1, 20): g.line([(0, (z-z0)*s), (6, (z-z0)*s)], fill=(255, 0, 0)); g.text((2, (z-z0)*s), str(z), fill=(200, 0, 0))
    im.save(out)
if __name__ == '__main__': anh(sys.argv[1], sys.argv[2], *map(int, sys.argv[3:]))

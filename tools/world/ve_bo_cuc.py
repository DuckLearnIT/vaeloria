"""Vẽ sơ đồ bố cục đúng tỉ lệ từ chính mã trong lang.py. python3 ve_bo_cuc.py <thư mục ra>
Ra hai ảnh: bo-cuc-ban-ve.png theo tọa độ bản vẽ (trên ảnh là đông), bo-cuc-bac-len.png quay bắc lên trên, ghi tọa độ trong game."""
import os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont
import lang, gian
from kit import Khung, World, HM
from regions import HALF
S = 9; X0, Z0, X1, Z1 = 1004, -570, 1166, -402; F = lambda n, b=False: ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf' % ('-Bold' if b else ''), n)
CO = dict(quan_tro=(22, 16, 'Quán Trọ Đèn Lồng', (196, 92, 66)), lo_ren=(21, 12, 'Lò Rèn Garrick', (92, 98, 112)), lo_banh=(20, 12, 'Lò Bánh Vỏ Tro', (196, 92, 66)), duoc_su=(13, 11, 'Dược Sư Elara', (150, 60, 62)), truong_lang=(15, 11, 'Trưởng Làng', (92, 98, 112)),
          nha_lyra=(11, 13, 'Nhà Lyra', (52, 110, 104)), coi_lon=(10, 10, 'Cối Lớn', (134, 100, 62)), shrine=(13, 13, 'Nhà Nguyện', (190, 190, 196)), stable=(13, 10, 'Chuồng Ngựa', (134, 100, 62)), mill_small=(8, 8, 'Cối', (134, 100, 62)), crypt_gate=(9, 8, 'Cổng Hầm Mộ', (120, 120, 124)), well=(3, 3, 'Giếng', (120, 120, 124)))
NHA = ['Nhà 1 (thợ dệt)', 'Nhà 2 (Orin)', 'Nhà 3 (thợ đá)', 'Nhà 4 (Kaito)', 'Nhà 5 (nuôi ong)']
o, duong, vuon_, cau_, cay_ = [], [], [], [], []
def boc(ten):
    g = getattr(lang, ten)
    def r(f, **k):
        if ten in CO: w, d, n, c = CO[ten]
        else: w, d, n, c = 11, 9, NHA[sum(q[5] for q in o)], (168, 116, 74)
        if ten == 'mill_small': n = ('Cối Trên', 'Cối Dưới')[k.get('seed', 0)]
        o.append((f, w, d, n, c, ten == 'nha_dan')); return g(f, **k)
    setattr(lang, ten, r)
for t in [*CO, 'nha_dan']: boc(t)
g_path, g_gar, g_br, g_cv, g_tree, g_ruong = lang.path, lang.garden, lang.bridge, lang.cau_van, lang.tree, lang.ruong
def path(w, p, width=3, *a, **k): duong.append((p, width)); return g_path(w, p, width, *a, **k)
def garden(f, x0, z0, x1, z1, *a, **k): vuon_.append((f.x+x0, f.z+z0, f.x+x1, f.z+z1)); return g_gar(f, x0, z0, x1, z1, *a, **k)
def bridge(w, *a, **k): cau_.append(a[:4]); return g_br(w, *a, **k)
def cau_van(w, *a, **k): cau_.append(a[:4]); return g_cv(w, *a, **k)
def tree(w, x, z, *a, **k): cay_.append((x, z)); return g_tree(w, x, z, *a, **k)
def ruong(w, *a): vuon_.append(a); return g_ruong(w, *a)
lang.path, lang.garden, lang.bridge, lang.cau_van, lang.tree, lang.ruong = path, garden, bridge, cau_van, tree, ruong
Khung.OFF = dx, dz = gian.doi('solbrook'); w = World(); w.dry = True; A = lang.layout(w)
def ve(out, bac):
    """bac=True thì quay cho bắc lên trên: ngang là đông (−z), dọc là nam (x)."""
    W, H = ((Z1-Z0), (X1-X0)) if bac else ((X1-X0), (Z1-Z0)); L = 70; im = Image.new('RGB', (W*S+L+30, H*S+L+150), (250, 246, 236)); d = ImageDraw.Draw(im)
    P = lambda x, z: (L+(Z1-z)*S, 50+(x-X0)*S) if bac else (L+(x-X0)*S, 50+(z-Z0)*S)
    def hop(x0, z0, x1, z1, **k): a, b = P(x0, z0), P(x1, z1); d.rectangle((min(a[0], b[0]), min(a[1], b[1]), max(a[0], b[0]), max(a[1], b[1])), **k)
    for x in range(X0, X1):
        for z in range(Z0, Z1):
            r, y = lang.RIVER[z+HALF, x+HALF], int(HM[z+HALF, x+HALF]); k = min(max((y-64)/46, 0), 1); hop(x, z, x+1, z+1, fill=(112, 164, 206) if r < 0 and y < 63 else (int(206-50*k), int(218-62*k), int(170-60*k)))
    for p, wd in duong: q = [P(a+.5, b+.5) for a, b in p]; d.line(q, fill=(214, 190, 148), width=wd*S, joint='curve'); [d.ellipse((a-wd*S/2, b-wd*S/2, a+wd*S/2, b+wd*S/2), fill=(214, 190, 148)) for a, b in q]
    a, b = P(1054.5, -479.5); d.ellipse((a-12*S, b-12*S, a+12*S, b+12*S), fill=(198, 190, 178), outline=(150, 140, 126), width=2)
    for a, b, c, e in vuon_: hop(a, b, c+1, e+1, fill=(170, 190, 92), outline=(110, 130, 60))
    for a, b, c, e in cau_:
        ng = abs(c-a) > abs(e-b); k = 2 if (a, b) != (1083, -478) else 0; hop(a, b-(k if ng else 0), c+1, e+1+(k-1 if k else 0), fill=(140, 104, 70), outline=(70, 50, 34), width=2)
    hop(1032, -505, 1041, -495, fill=(178, 152, 116), outline=(120, 96, 70)); hop(1071, -493, 1083, -484, fill=(168, 168, 166), outline=(120, 120, 120))
    for x, z in cay_: a, b = P(x+.5, z+.5); d.ellipse((a-13, b-13, a+13, b+13), fill=(96, 138, 74), outline=(66, 100, 52))
    hop(1114, -540, 1157, -517, outline=(90, 80, 80), width=2)
    q = [P(1136-.473*(z+528), z) for z in range(-528, -402)]
    for i in range(0, len(q)-3, 6): d.line(q[i:i+4], fill=(40, 150, 140), width=3)
    f0, f1, f2 = F(15, True), F(12), F(22, True); so = []
    for i, (f, wd, dp, n, c, _) in enumerate(o, 1):
        t = [f.T(0, 0), f.T(wd-1, dp-1)]; x0, x1 = min(t[0][0], t[1][0]), max(t[0][0], t[1][0]); z0, z1 = min(t[0][1], t[1][1]), max(t[0][1], t[1][1]); hop(x0, z0, x1+1, z1+1, fill=c, outline=(40, 34, 30), width=2)
        v = A_truoc(f, wd); q = P(*v); d.polygon([(q[0]-6, q[1]), (q[0], q[1]-6), (q[0]+6, q[1]), (q[0], q[1]+6)], fill=(255, 226, 90), outline=(60, 40, 10)); m = P((x0+x1+1)/2, (z0+z1+1)/2); so.append((n, m))
    so += [('Cây Đèn', P(1054.5, -479.5)), ('Cổng làng', P(1027.5, -452.5)), ('Bậc Thả Đèn', P(1078, -495)), ('Sân tập', P(1036.5, -507)), ('Sàn câu', P(1113, -449)), ('Hốc đá', P(1060, -519)), ('Mạch sắt', P(1100, -531)), ('Ruộng', P(1097, -432)), ('Vườn táo', P(1072, -412)), ('Nghĩa trang', P(1126, -541)), ('Cầu đá', P(1092, -480)), ('Cầu ván trên', P(1051, -547)), ('Cầu ván dưới', P(1116, -411))]
    a, b = P(1054.5, -479.5); d.ellipse((a-22, b-22, a+22, b+22), fill=(244, 190, 72), outline=(120, 80, 20), width=3)
    for n, (a, b) in so: d.text((a, b), n, font=f0, fill=(20, 18, 16), anchor='mm', stroke_width=3, stroke_fill=(255, 252, 244))
    for x in range(X0-X0 % 20+20, X1, 20): p0, p1 = P(x, Z0), P(x, Z1); d.line((p0, p1), fill=(120, 120, 120), width=1); t = min(p0, p1, key=lambda q: q[0]+q[1]); d.text((t[0]-6, t[1]) if bac else (t[0], t[1]-6), str(x+dx) if bac else str(x), font=f1, fill=(50, 50, 50), anchor='rm' if bac else 'mb')
    for z in range(Z0-Z0 % 20+20, Z1, 20): p0, p1 = P(X0, z), P(X1, z); d.line((p0, p1), fill=(120, 120, 120), width=1); t = min(p0, p1, key=lambda q: q[0]+q[1]); d.text((t[0], t[1]-6) if bac else (t[0]-6, t[1]), str(-(z+dz)) if bac else str(z), font=f1, fill=(50, 50, 50), anchor='mb' if bac else 'rm')
    y = 50+H*S+18; d.text((L, y), 'Làng Solbrook mới, %s' % ('bắc ở trên, số ở mép là tọa độ trong game (trên: x, trái: z)' if bac else 'tọa độ bản vẽ (trên: x, trái: z). Trên ảnh là ĐÔNG, trái là BẮC'), font=f2, fill=(30, 26, 22))
    d.line((L, y+46, L+20*S, y+46), fill=(30, 26, 22), width=5); d.text((L+20*S+12, y+46), '20 khối', font=f0, fill=(30, 26, 22), anchor='lm'); k = L+20*S+110
    d.polygon([(k-6, y+46), (k, y+40), (k+6, y+46), (k, y+52)], fill=(255, 226, 90), outline=(60, 40, 10)); d.text((k+14, y+46), 'cửa chính', font=f0, fill=(30, 26, 22), anchor='lm'); k += 130
    for a in range(0, 60, 15): d.line((k+a, y+46, k+a+9, y+46), fill=(40, 150, 140), width=3)
    d.text((k+70, y+46), 'Vệt Lạnh: ống cổ chạy ngầm, chỉ lộ ở lòng suối', font=f0, fill=(30, 26, 22), anchor='lm'); im.save(out); print(out, im.size)
def A_truoc(f, wd):
    x = CUA.get((f.x, f.z), wd/2); a = f.T(0, 0); b = f.T(1, 0); c = f.T(0, 1); ux, uz = b[0]-a[0], b[1]-a[1]; vx, vz = c[0]-a[0], c[1]-a[1]; return a[0]+.5+ux*x-vx*.5, a[1]+.5+uz*x-vz*.5
CUA = {(1040, -491): 10.5, (1064, -494): 5.5, (1060, -465): 6.5, (1028, -508): 5.5, (1117, -482): 6.5, (1091, -442): 5, (1111, -462): 6}
if __name__ == '__main__': os.makedirs(sys.argv[1], exist_ok=True); ve(sys.argv[1]+'/bo-cuc-ban-ve.png', False); ve(sys.argv[1]+'/bo-cuc-bac-len.png', True)

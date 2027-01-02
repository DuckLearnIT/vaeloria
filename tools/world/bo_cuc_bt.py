"""Bố cục kinh đô Bạch Thành mới: số liệu thuần, chưa đặt khối nào. thanh.py import file này.
Mọi tọa độ là BẢN VẼ của cụm bachthanh. Trong game: x = -(z + 177) - 1, z = x + 356.
Chạy: python3 bo_cuc_bt.py [ra.png]  -> báo chồng lấn, đếm nhà, vẽ sơ đồ (bắc ở trên)."""
import math, sys
Y1, Y2, Y3 = 77, 91, 105            # mặt đất ba bậc
TUONG = [(588, 64), (630, 36), (800, 36), (860, 56), (896, 100), (896, 188), (862, 214), (836, 244), (836, 420), (800, 462), (606, 464), (470, 464), (432, 424), (432, 274), (470, 240), (548, 240), (570, 214), (570, 140), (588, 64)]
BAC1 = [(588, 64), (630, 36), (800, 36), (860, 56), (896, 100), (896, 188), (862, 214), (570, 214), (570, 140)]
BAC3 = [(646, 286), (790, 286), (800, 296), (800, 406), (786, 420), (650, 420), (636, 406), (636, 296)]
CONG = dict(gN=(716, 36, 0), gE=(756, 463, 2), gB=(530, 240, 0), gT=(432, 316, 3))      # cổng chính, cổng vườn, cổng cũ phía đông bắc, cổng lên cối gió
# tên lần gọi put: (x0, z0, x1, z1) chân nhà, bậc, cách đặt, ghi chú
NHA = {
 # Bậc 3, ba nhà đầu KHÔNG ĐƯỢC DỜI
 'cung': ((694, 364, 738, 400), 3, "put 716, 370, 'north', 45", 'giữ nguyên'), 'thanhduong': ((647, 325, 686, 343), 3, "put 686, 334, 'east', 19", 'giữ nguyên'), 'thuvien': ((746, 324, 763, 344), 3, "put 746, 334, 'west', 21", 'giữ nguyên'),
 'binh': ((652, 363, 662, 381), 3, "put 662, 372, 'east', 19", 'dời'), 'shrine_bachthanh': ((657, 297, 671, 311), 3, 'shrine_at 664, 304', 'dời'),
 # Bậc 2
 'quantro': ((648, 226, 671, 243), 2, "put 660, 226, 'north', 24", 'MỚI khach_diem'), 'hoc': ((759, 226, 785, 252), 2, "put 772, 226, 'north', 27", 'dời'), 'cho': ((484, 364, 502, 372), 2, "put 493, 364, 'north', 19, D=9", 'dời, chợ phiên'),
 'nhabang': ((555, 334, 577, 358), 2, "put 566, 334, 'north', 23", 'giữ chỗ'), 'hoi_tn': ((582, 329, 602, 343), 2, "put 592, 329, 'north', 21", 'giữ chỗ'), 'hoi_mh': ((492, 333, 512, 347), 2, "put 502, 333, 'north', 21", 'giữ chỗ'),
 'nhahat': ((474, 409, 504, 431), 2, "put 504, 420, 'east', 23", 'giữ chỗ'), 'trai': ((449, 354, 467, 364), 2, "put 458, 364, 'south', 19", 'giữ chỗ'), 'san_tap': ((444, 378, 472, 400), 2, 'san_tap 444, 378', 'giữ chỗ'), 'nguc': ((450, 412, 466, 422), 2, "put 458, 412, 'north', 17", 'giữ chỗ, hầm ở dưới'), 'shrine_ngoaithanh': ((508, 263, 522, 277), 2, 'shrine_at 515, 270', 'giữ chỗ'),
 # Bậc 1
 'cholon': ((648, 104, 688, 128), 1, "put 668, 128, 'south', 41", 'dời'), 'tram': ((652, 148, 684, 164), 1, "put 668, 148, 'north', 33", 'dời'), 'dau_truong': ((585, 125, 639, 179), 1, 'dau_truong 612, 152', 'dời'),
 'loren': ((776, 163, 794, 189), 1, "put 776, 176, 'west', 27", 'dời'), 'xuong': ((806, 141, 820, 159), 1, 'xuongduc X=806 Z=159', 'dời'), 'hoi_tr': ((822, 166, 836, 186), 1, "put 822, 176, 'west', 21", 'dời'),
}
# dãy nhà: (bậc, mặt tiền nhìn về, đầu, cuối, hàng mặt tiền, mức). Nhà sâu 12 về phía sau. north/south chạy dọc x, east/west chạy dọc z
DAY = {
 't1a': (1, 'south', 640, 704, 196, 'AVVVV'), 't1b': (1, 'south', 728, 760, 196, 'VBV'), 't1c': (1, 'east', 54, 81, 706, 'BV'), 't1d': (1, 'east', 88, 182, 706, 'ABVBVAVB'), 't1e': (1, 'west', 54, 182, 726, 'BABVBVAVBV'), 't1f': (1, 'east', 54, 182, 758, 'VVBVVVVBVV'), 't1g': (1, 'west', 54, 128, 770, 'VBVVVV'),
 't1h': (1, 'east', 54, 128, 793, 'VVVSVV'), 't1i': (1, 'west', 54, 128, 801, 'VVBVVV'), 't1j': (1, 'east', 64, 128, 824, 'VVVVV'), 't1k': (1, 'west', 72, 128, 832, 'VVSVV'), 't1l': (1, 'east', 84, 128, 855, 'VVVV'), 't1m': (1, 'south', 800, 836, 203, 'VBV'), 't1n': (1, 'west', 140, 186, 846, 'VVVV'), 't1o': (1, 'east', 140, 186, 869, 'VVVV'),
 't1p': (1, 'north', 642, 690, 54, 'VBVV'), 't1q': (1, 'south', 642, 690, 80, 'VSVV'), 't1r': (1, 'north', 642, 690, 88, 'VVBV'), 't1s': (1, 'east', 66, 120, 634, 'VVVSV'), 't1t': (1, 'west', 70, 120, 611, 'VVVV'),
 't2a': (2, 'north', 676, 706, 226, 'AB'), 't2b': (2, 'north', 726, 755, 226, 'BA'), 't2c': (2, 'north', 790, 832, 226, 'VBV'), 't2d': (2, 'south', 648, 706, 258, 'VBVSV'), 't2e': (2, 'south', 726, 755, 258, 'AV'), 't2f': (2, 'south', 790, 830, 258, 'VVV'), 't2g': (2, 'north', 640, 704, 267, 'VVBVV'), 't2h': (2, 'north', 728, 788, 267, 'VBVVV'),
 't2i': (2, 'east', 222, 304, 618, 'VVBVVAV'), 't2j': (2, 'east', 318, 452, 618, 'AVVBVSVVVVBV'), 't2k': (2, 'west', 244, 304, 574, 'VVVBVVV'), 't2l': (2, 'east', 250, 304, 562, 'BVVVV'), 't2m': (2, 'west', 362, 452, 574, 'VVBVVVVV'), 't2n': (2, 'east', 362, 452, 562, 'VBVVVVVV'), 't2o': (2, 'west', 340, 452, 538, 'ABVVAVSVVV'), 't2p': (2, 'east', 352, 404, 522, 'BVAV'),
 't2q': (2, 'north', 648, 744, 434, 'VVBVVVVVV'), 't2r': (2, 'north', 768, 800, 434, 'VVV'),
 't3a': (3, 'south', 728, 788, 302, 'BVASV'), 't3b': (3, 'south', 676, 704, 302, 'AV'), 't3c': (3, 'west', 350, 402, 768, 'AVBV'),
}
# thang và dốc: (kiểu, tim đường, cao đầu, cao cuối, rộng)
LEN = {
 'thang1': ('bac', [(716, 186), (716, 216)], Y1, Y2, 13), 'thang2': ('doi', [(716, 260), (716, 288)], Y2, Y3, 7), 'thang_tay': ('bac', [(628, 400), (646, 400)], Y2, Y3, 7),
 'doc1': ('doc', [(648, 207), (592, 207), (580, 216), (568, 236)], Y1, Y2, 6), 'doc2': ('doc', [(814, 282), (814, 392), (796, 400)], Y2, Y3, 6),
}
DUONG = [([(716, 40), (716, 186)], 13, 'Đại lộ Cổng Trắng'), ([(600, 207), (858, 207)], 6, 'Phố Chân Tường'), ([(764, 50), (764, 207)], 6, 'Phố Thợ Đá'), ([(797, 50), (797, 133)], 6, ''), ([(828, 62), (828, 133)], 6, ''), ([(770, 134), (884, 134)], 6, 'Phố Than'), ([(840, 134), (840, 207)], 5, ''), ([(874, 134), (874, 186)], 6, ''), ([(636, 50), (840, 50)], 6, 'Phố Trong Tường'), ([(638, 50), (638, 118)], 5, ''), ([(605, 70), (605, 122)], 5, ''), ([(642, 84), (708, 84)], 5, 'Ngõ Bánh'),
 ([(646, 137), (688, 137)], 8, 'Phố Chợ'), ([(716, 216), (716, 260)], 13, 'Đại lộ Bông Lúa'), ([(640, 220), (834, 220)], 7, 'Lan Can Dưới'), ([(640, 263), (787, 263)], 6, 'Phố Oải Hương'),
 ([(716, 288), (716, 319)], 11, 'Đại lộ Sảnh Trắng'), ([(716, 356), (716, 358)], 9, ''), ([(627, 218), (627, 460)], 7, 'Phố Dưới Chân Đồi'), ([(568, 240), (568, 330)], 7, 'Phố Vòm'), ([(568, 364), (568, 458)], 6, 'Phố Thợ May'), ([(530, 326), (530, 458)], 7, 'Phố Nhà Hát'), ([(436, 316), (626, 311)], 7, 'Đường Cối Gió'), ([(530, 244), (530, 298)], 7, 'Phố Cầu Kéo'), ([(640, 427), (832, 427)], 6, 'Phố Sau Thành'), ([(758, 430), (757, 470)], 6, 'Lối Ra Vườn')]
QUANG = [(716, 338, 19, 'Quảng trường Đá Trắng'), (530, 312, 15, 'Quảng trường Ngoại Thành')]
BE = [11, 13, 11, 9, 13, 11, 9]
def lo(ten):
    """Chia một dãy thành từng nhà: [(tên, x0, z0, x1, z1, hướng, rộng, mức)]. Nhà sát vách nhau, mức lấy theo chuỗi: A đủ nội thất, B mở tầng trệt, S sân chung sau cổng vòm, V vỏ có dấu hiệu sống."""
    bac, mat, a, b, c, muc = DAY[ten]; ra = []; i = 0; p = a; k = sum(map(ord, ten))
    while p+8 <= b:
        W = next((w for w in (BE[(k+i*3) % 7], 11, 9) if p+w-1 <= b), None)
        if not W: break
        q = p+W-1; o = dict(north=(p, c, q, c+11), south=(p, c-11, q, c), west=(c, p, c+11, q), east=(c-11, p, c, q))[mat]; ra.append((f'{ten}_{i+1}', *o, mat, W, muc[i] if i < len(muc) else 'V')); p = q+1; i += 1
    return ra
def trong(P, x, z):
    k = False
    for (a, b), (c, d) in zip(P, P[1:]+P[:1]):
        if (b > z) != (d > z) and x < (c-a)*(z-b)/(d-b)+a: k = not k
    return k
def bac_cua(x, z): return 3 if trong(BAC3, x, z) else 1 if trong(BAC1, x, z) else 2 if trong(TUONG[:-1], x, z) else 0
def dt(P): return abs(sum(a*d-c*b for (a, b), (c, d) in zip(P, P[1:]+P[:1])))/2
def kiem():
    """Chồng lấn giữa nhà, dãy, đường, thang; nhà lọt ra ngoài bậc của nó."""
    O = [(n, *v[0], v[1]) for n, v in NHA.items()]+[(l[0], *l[1:5], DAY[d][0]) for d in DAY for l in lo(d)]; loi = []
    for i, a in enumerate(O):
        for b in O[i+1:]:
            if a[1] <= b[3] and b[1] <= a[3] and a[2] <= b[4] and b[2] <= a[4]: loi.append(('đè', a[0], b[0]))
        g = [(a[1]-1, a[2]-1), (a[3]+1, a[2]-1), (a[1]-1, a[4]+1), (a[3]+1, a[4]+1)]
        if any(bac_cua(*p) != a[5] for p in g): loi.append(('sai bậc', a[0], [bac_cua(*p) for p in g]))
        for P, r, t in [(d[0], d[1], d[2]) for d in DUONG]+[(v[1], v[4], k) for k, v in LEN.items()]:
            for (x, z), (u, v) in zip(P, P[1:]):
                n = max(1, int(math.dist((x, z), (u, v))))
                if any(a[1]-r/2+.5 < x+(u-x)*q/n < a[3]+r/2-.5 and a[2]-r/2+.5 < z+(v-z)*q/n < a[4]+r/2-.5 for q in range(n+1)): loi.append(('đường đè', t, a[0])); break
    return loi
def ve(ra):
    from PIL import Image, ImageDraw, ImageFont
    s = 3; X0, X1, Z0, Z1 = 410, 915, 15, 530; F = lambda n: ImageFont.truetype('DejaVuSans.ttf', n); w, h = (Z1-Z0)*s, (X1-X0)*s; im = Image.new('RGB', (w*2+90, h+150), (250, 248, 242)); d = ImageDraw.Draw(im)
    for ph, ten in ((0, 'HIỆN TẠI'), (1, 'KẾ HOẠCH')):
        ox, oy = 30+ph*(w+30), 90; T = lambda x, z: (ox+(Z1-z)*s, oy+(x-X0)*s); d.rectangle([ox, oy, ox+w, oy+h], fill=(214, 224, 196)); d.text((ox, 20), ten, font=F(34), fill=(30, 30, 30))
        R = lambda o, c, l=(120, 110, 100): d.rectangle([min(T(o[0], o[1])[0], T(o[2], o[3])[0])-s+1, T(o[0], o[1])[1], max(T(o[0], o[1])[0], T(o[2], o[3])[0]), T(o[2], o[3])[1]+s-1], fill=c, outline=l)
        def nhan(x, z, t, n=14, c=(30, 30, 30)): a, b = T(x, z); f = F(n); k = d.textlength(t, font=f); d.rectangle([a-k/2-2, b-n/2-2, a+k/2+2, b+n/2+4], fill=(255, 255, 255)); d.text((a-k/2, b-n/2-1), t, font=f, fill=c)
        if ph == 0:
            A = [(711, 254), (772, 254), (812, 294), (812, 406), (772, 446), (660, 446), (620, 406), (620, 294), (660, 254)]; B = [(646, 268), (612, 264), (566, 246), (530, 240), (470, 240), (432, 274), (432, 424), (470, 464), (606, 464), (642, 428)]
            d.polygon([T(*p) for p in B], fill=(226, 214, 190), outline=(90, 80, 70)); d.polygon([T(*p) for p in A], fill=(240, 230, 206), outline=(90, 80, 70)); [d.line([T(*p) for p in q+q[:1]], fill=(90, 80, 70), width=6) for q in (A, B)]
            for o, t in (((694, 370, 738, 400), 'Cung'), ((647, 325, 686, 343), 'Thánh đường'), ((746, 324, 763, 344), 'Thư viện'), ((557, 262, 598, 286), 'Chợ lớn'), ((482, 359, 508, 385), 'Học viện'), ((451, 251, 505, 305), 'Đấu trường'), ((556, 371, 574, 397), 'Lò rèn'), ((474, 409, 504, 431), 'Nhà hát'), ((555, 334, 577, 358), 'Nhà băng'), ((765, 274, 779, 293), 'Xưởng đúc')): R(o, (206, 176, 140)); nhan((o[0]+o[2])/2, (o[1]+o[3])/2, t)
        else:
            d.polygon([T(*p) for p in TUONG], fill=(226, 214, 190)); d.polygon([T(*p) for p in BAC1], fill=(205, 190, 164)); d.polygon([T(*p) for p in BAC3], fill=(250, 242, 222)); d.line([T(*p) for p in TUONG], fill=(90, 80, 70), width=7); d.line([T(*p) for p in BAC3+BAC3[:1]], fill=(150, 130, 100), width=4); d.line([T(570, 214), T(850, 214)], fill=(150, 130, 100), width=4)
            for P, r, _ in DUONG: d.line([T(*p) for p in P], fill=(170, 168, 162), width=int(r*s))
            for x, z, r, t in QUANG: a, b = T(x, z); d.ellipse([a-r*s, b-r*s, a+r*s, b+r*s], fill=(176, 174, 168))
            for k, v in LEN.items(): d.line([T(*p) for p in v[1]], fill=(214, 120, 60), width=int(v[4]*s))
            for n in DAY:
                for l in lo(n): R(l[1:5], dict(A=(70, 120, 180), B=(130, 170, 210), S=(120, 180, 110), V=(200, 212, 224))[l[7]])
            TEN = dict(cung='Sảnh Trắng', thanhduong='Thánh đường', thuvien='Thư viện', binh='Vệ binh', shrine_bachthanh='Đền', quantro='Khách Điếm', hoc='Học Viện', cho='Chợ phiên', nhabang='Nhà băng', hoi_tn='Hội buôn', hoi_mh='Mạo hiểm', nhahat='Nhà hát', trai='Trại lính', san_tap='Sân tập', nguc='Ngục', shrine_ngoaithanh='Đền', cholon='Chợ Đá Trắng', tram='Trạm xe', dau_truong='Đấu trường', loren='Lò rèn hoàng gia', xuong='Xưởng đúc', hoi_tr='Hội thợ rèn')
            for n, v in NHA.items(): o = v[0]; R(o, (206, 150, 110)); nhan((o[0]+o[2])/2, (o[1]+o[3])/2, TEN[n])
            for n, t in (('gN', 'CỔNG CHÍNH'), ('gE', 'Cổng vườn'), ('gB', 'Cổng cầu kéo'), ('gT', 'Cổng cối gió')): nhan(*CONG[n][:2], t, 14, (160, 40, 30))
            nhan(735, 24, 'Bậc 1 · y 77', 18, (110, 70, 20)); nhan(606, 240, 'Bậc 2 · y 91', 18, (110, 70, 20)); nhan(790, 392, 'Bậc 3 · y 105', 18, (110, 70, 20)); nhan(700, 488, 'Vườn Thượng Uyển', 14)
        for z in range(Z0+30, Z1, 50): a, _ = T(X0, z); d.text((a-18, oy+h+4), str(-(z+177)-1), font=F(14), fill=(90, 90, 90)); d.line([(a, oy+h-6), (a, oy+h)], fill=(90, 90, 90))
        for x in range(X0+40, X1, 50): _, b = T(x, Z1); d.text((ox+3, b-8), str(x+356), font=F(13), fill=(90, 90, 90))
    d.text((30, h+118), 'Bắc ở trên, số ở mép là tọa độ trong game (ngang x, dọc z). Xanh đậm: nhà đủ nội thất; xanh vừa: mở tầng trệt; xanh lá: sân chung; xanh nhạt: nhà vỏ. Cam: cầu thang và dốc ngựa. Hai hình cùng tỉ lệ.', font=F(17), fill=(60, 60, 60)); im.save(ra)
if __name__ == '__main__':
    L = [l for n in DAY for l in lo(n)]; print(len(L), 'nhà phố', {m: sum(l[7] == m for l in L) for m in 'ABSV'}, '| trong tường', round(dt(TUONG[:-1])), 'ô, bậc 1', round(dt(BAC1)), 'bậc 3', round(dt(BAC3)))
    for e in kiem(): print(*e)
    if len(sys.argv) > 1: ve(sys.argv[1])

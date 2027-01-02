"""Kinh đô Bạch Thành mới: 3 bậc địa hình (Y1=77, Y2=91, Y3=105), 22 công trình lớn, 223 nhà phố (A/B/S/V), thang đôi và dốc ngựa."""
import math
from halls import *
from aurelia import Town, plaza, shrine_at, lamps, green, pt
import kinhdo, nhapho, bo_cuc_bt as B

def dat_bac(w):
    """San 3 bậc địa hình kinh đô: Bậc 1 (y=77), Bậc 2 (y=91), Bậc 3 (y=105), giữ nguyên cao độ Sảnh Trắng để hầm ấn khớp 100%."""
    if not w.dry: return
    # Bậc 1 (Hạ Thành)
    w.pad(572, 38, 894, 212, B.Y1, 16, True)
    # Bậc 2 (Trung Thành + Ngoại Thành)
    w.pad(434, 216, 834, 462, B.Y2, 16, True)
    # Bậc 3 (Đỉnh Đồi - Sảnh Trắng y=105)
    w.pad(638, 288, 798, 418, B.Y3, 12, True)
    # Ghim cao độ Sảnh Trắng, Thánh đường, Thư viện đúng y=105
    w.sites['cung'] = B.Y3 + 1

def thang_va_doc(w):
    """Xây cầu thang đá và dốc ngựa nối 3 bậc địa hình."""
    if w.dry: return
    for ten, (kieu, pts, y0, y1, r) in B.LEN.items():
        # nội suy dọc theo polyline pts
        segs = [(a, b, max(1, int(math.dist(a, b)))) for a, b in zip(pts, pts[1:])]
        tot = sum(n for _, _, n in segs)
        step_i = 0
        for (x0, z0), (x1, z1), n in segs:
            dx, dz = (x1-x0)/n, (z1-z0)/n
            nx, nz = -dz, dx
            for i in range(n+1):
                t = (step_i + i) / max(1, tot)
                cx, cz = x0 + dx*i, z0 + dz*i
                yy = int(round(y0 + (y1 - y0) * t))
                for s in range(-r//2, r//2 + 1):
                    px, pz = int(round(cx + nx*s)), int(round(cz + nz*s))
                    for y in range(min(y0, yy)-3, yy): w.put(px, y, pz, WALLW)
                    w.put(px, yy, pz, PAVE if abs(s) < r//2 else 'smooth_quartz')
                    for y in range(yy+1, yy+6): w.put(px, y, pz, 'air')
            step_i += n

def layout(w):
    """Dựng toàn bộ Kinh đô Bạch Thành mới, giữ đủ mọi mốc truyện cố định và theo nhà."""
    t = Town(w, 'bachthanh')
    dat_bac(w)

    # 1. Quảng trường & đường phố
    for x, z, r, _ in B.QUANG:
        plaza(w, x, z, r, PAVE, 'smooth_quartz')
    for pts, wd, _ in B.DUONG:
        path(w, pts, wd, PAVE)

    # 2. Tường thành & 4 cổng
    rampart(w, B.TUONG)
    for i, (x, z) in enumerate(B.TUONG[:-1]):
        k = f'tw_bt_{i}'
        if w.dry: w.sites[k] = w.natural(x-3, z-3, x+3, z+3)+1; continue
        f = Frame(w, x, w.sites[k], z, 0, Style(**SHINGLE))
        round_tower(f, 0, 0, 3.8, 13, WALLW, WALLW, 'cone', (8,), m='dark_prismarine', h=9)
        f.p(0, 10, 0, 'lantern[hanging=false]')
    for nm, (x, z, r) in B.CONG.items():
        a, b = (12, 7) if r % 2 == 0 else (7, 12)
        if w.dry:
            w.sites[nm] = w.natural(x-5, z-3, x+5, z+4)+1
            w.pad(x-a, z-b, x+a, z+b, w.sites[nm]-1, 8)
            continue
        fx, fz = (x, z-2) if r == 0 else (x, z+2) if r == 2 else (x-2, z)
        f = Frame(w, fx, w.sites[nm], fz, r)
        gatehouse(f)
        t.A.update({f'{nm}_{k}': v for k, v in f.anchors.items()})
    kinhdo.cau_keo(w, 530, 238)

    # 3. Công trình lớn bậc 3 (3 công trình đầu KHÔNG DỜI)
    t.put('cung', palace, 716, 370, 'north', 45)
    t.put('thanhduong', cathedral, 686, 334, 'east', 19)
    t.put('thuvien', library, 746, 334, 'west', 21)
    t.put('binh', barracks, 662, 372, 'east', 19)
    shrine_at(w, t, 664, 304)

    # 4. Công trình lớn bậc 2
    t.put('quantro', nhapho.khach_diem, 660, 226, 'north', 24)
    t.put('hoc', kinhdo.hoc_vien, 772, 226, 'north', 27)
    t.put('cho', open_market, 493, 364, 'north', 19, D=9, m='birch')
    t.put('nhabang', kinhdo.ngan_hang, 566, 334, 'north', 23)
    t.put('hoi_tn', lambda f: kinhdo.tru_so(f, 'thuongnhan'), 592, 329, 'north', 21)
    t.put('hoi_mh', lambda f: kinhdo.tru_so(f, 'maohiem'), 502, 333, 'north', 21)
    t.put('nhahat', kinhdo.nha_hat, 504, 420, 'east', 23)
    t.put('trai', kinhdo.doanh_trai, 458, 364, 'south', 19)
    f_st = Frame(w, 444, 0, 378, 0); kinhdo.san_tap(f_st); t.add(f_st)
    t.put('nguc', kinhdo.nha_nguc, 458, 412, 'north', 17)
    # Đền Ngoại Thành
    t_nt = Town(w, 'ngoaithanh')
    shrine_at(w, t_nt, 515, 270)
    t.A.update(t_nt.A)

    # 5. Công trình lớn bậc 1
    t.put('cholon', kinhdo.cho_lon, 668, 128, 'south', 41)
    t.put('tram', kinhdo.tram_xe, 668, 148, 'north', 33)
    kinhdo.dau_truong(w, t, 612, 152)
    t.put('loren', kinhdo.lo_ren_hg, 776, 176, 'west', 27)
    t.put('hoi_tr', lambda f: kinhdo.tru_so(f, 'thoren'), 822, 176, 'west', 21)

    # 6. Thang & dốc nối 3 bậc
    thang_va_doc(w)

    # 7. 223 nhà phố theo dãy B.DAY
    Y_BAC = {1: B.Y1, 2: B.Y2, 3: B.Y3}
    for d_ten, (bac, mat, *_rest) in B.DAY.items():
        ys = Y_BAC[bac]
        for idx, (ten, x0, z0, x1, z1, huong, W_, muc) in enumerate(B.lo(d_ten)):
            cx = (x0 + x1) // 2 if huong in ('north', 'south') else (x0 if huong == 'west' else x1)
            cz = (z0 + z1) // 2 if huong in ('east', 'west') else (z0 if huong == 'north' else z1)
            f = t.frame(cx, cz, huong, W_)
            nhapho.nha_pho(f, W=W_, muc=muc, seed=sum(map(ord, ten))+idx, y_san=ys)
            t.add(f, ten)

    # 8. Đài phun nước, sạp quảng trường, đèn đường, cây xanh
    if not w.dry:
        fountain(w, 716, 338, 6)
        fountain(w, 530, 312, 4)
        for fr, c, gd in ((Frame(w, 704, 0, 327, 0), 'blue', (F_('basket_bread'), F_('basket_apples'))), (Frame(w, 727, 0, 327, 0), 'white', (F_('honey_jars'), F_('board_cheese'))), (Frame(w, 731, 0, 346, 3), 'light_blue', (F_('cloth_bolts'), F_('basket_wool'))), (Frame(w, 700, 0, 350, 1), 'yellow', (F_('flowers_vase'), F_('fruit_bowl')))):
            sb.stall(fr, c, gd)
    lamps(w, [(round(716+math.cos(a*math.tau/10)*17), round(338+math.sin(a*math.tau/10)*17)) for a in range(10)]+[(716, 60), (716, 100), (716, 140), (716, 180), (716, 236), (660, 207), (760, 207), (530, 280), (530, 340), (627, 260), (627, 360)], 'dark_oak')
    green(w, t, 716, 350, 94, 61, [(690, 362, 'cherry', 8), (742, 362, 'cherry', 8), (728, 412, 'cherry', 8), (704, 412, 'cherry', 8)], .08)

    # 9. Mốc cố định & mốc lẻ bắt buộc
    t.A['bt_plaza'] = pt(w, 709, 330, 320); t.A['bt_flower'] = pt(w, 702, 348, 270); t.A['bt_cloth'] = pt(w, 729, 348, 90)
    t.A['bt_kids'] = pt(w, 722, 344, 200); t.A['bt_bard'] = pt(w, 723, 330, 45); t.A['bt_smithy'] = pt(w, 716, 318, 180)
    t.A['grimma_cho'] = pt(w, 770, 176, 90)
    for nm, x, z, yw in (('nt_quang', 522, 312, 270), ('nt_tre', 536, 320, 200), ('nt_cua', 530, 250, 180), ('nt_rao', 538, 303, 30), ('nt_ban', 548, 314, 90), ('nt_tay', 446, 314, 90)):
        t.A[nm] = pt(w, x, z, yw)
    # Vườn Thượng Uyển (giữ nguyên mốc)
    kinhdo.vuon(w, t, 656, 474, 744, 508)
    return t.A

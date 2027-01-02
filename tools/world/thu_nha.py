"""Dựng thử một nhà của dongvang.py hay benlieu.py trên đất giả, khoảng 1 giây, không đụng bản đồ.
python3 thu_nha.py dongvang coi_xay [ảnh.png] [hướng 0..3] [cắt ở y của nhà] [biến cốt truyện đã xong]"""
import importlib, sys, kit, thu1, hinh
def dung(mod, ten):
    m = importlib.import_module(mod); nuoc = getattr(m, 'THU_NUOC', {}).get(ten); kit.HM.a[:] = 67; kit.RIVER.a[:] = 99
    if nuoc is not None:      # nhà ven sông: từ hàng z này trở ra là sông
        c = kit.HALF; kit.HM.a[c+nuoc:, :] = 57; kit.HM.a[c-40:c+nuoc, :] = 65; kit.RIVER.a[c+nuoc:, :] = -5
    return thu1.thu(getattr(m, ten))
if __name__ == '__main__':
    mod, ten = sys.argv[1:3]; w, f = dung(mod, ten); g = [k for k in f.anchors if 'bed' in k]
    print(ten, len(w.b), 'khối, thang vướng:', thu1.thang(f) or 'không', '| giường', len(g), '| mốc', sorted(k for k in f.anchors if k not in g))
    if len(sys.argv) > 3:
        hg, cat, xong = int((sys.argv+['0']*9)[4]), int(sys.argv[5]) if len(sys.argv) > 5 else 999, sys.argv[6].split(',') if len(sys.argv) > 6 else []
        V = dict(w.b)
        for wh, d in w.vars.values():
            if wh in xong: V.update({k: v[1] for k, v in d.items()})
        xs = [k[0] for k in V]; zs = [k[2] for k in V]
        nen = {}
        for x in range(min(xs)-2, max(xs)+3):
            for z in range(min(zs)-2, max(zs)+3):
                y = w.ground(x, z)
                for q in range(y-1, max(y, 62)+1): nen[x, q, z] = (118, 152, 82) if q == y and y > 62 else (74, 126, 190) if q > y else (124, 92, 64)
        nen.update(V); V = {k: v for k, v in nen.items() if k[1] < f.y+cat and not (isinstance(v, str) and v.split('[')[0].split(':')[-1] in hinh.BO)}
        print(sys.argv[3], hinh.ve(V, sys.argv[3], hg, 10))

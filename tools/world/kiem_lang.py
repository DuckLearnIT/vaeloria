"""Kiểm làng sau mỗi bước: điểm truyện còn đủ không, đi bộ tới được không, trần thang có đủ cao không. python3 kiem_lang.py <thư mục baked cũ>"""
import json, math, os, sys
import di, gian
BAKED = di.BAKED; A = di.A; cu = json.load(open(sys.argv[1]+'/anchors.json')); dx, dz = gian.doi('solbrook')
trong = lambda v: 1000 <= v[2]-dx <= 1226 and -634 <= -v[0]-dz <= -396
mat = sorted(k for k, v in cu.items() if trong(v) and k not in A); print('điểm mất:', len(mat), mat or '')
if 'start' not in A: sys.exit('chưa có mốc start (bước bố cục chưa xong), bỏ qua phần đi bộ')
S = di.RES+'/story/'; J = lambda n: json.load(open(S+n+'.json'))
can = {s['at'] for n in J('npcs').values() for s in n['stations']} | {u['at'] for u in J('interacts').values()} | {s.get('at') for v in J('quests').values() for s in v['stages']} | {e['at'] for e in J('encounters').values()} | {c['at'] for c in J('critters')}
x0, x1, z0, z1 = 396-dz, 634-dz, 1000+dx, 1226+dx; g = di.di('start', x0, z0, x1, z1)
K = [k for k in A if trong(A[k]) and x0+3 < A[k][0] < x1-3]; ko = sorted(k for k in K if (k in can or '_bed' in k or k.endswith(('_door', '_inside'))) and not di.gan(g, k, 1))
print(len(g), 'ô đi được,', len(K), 'điểm trong làng; không tới được:', ko or 'không')
B = di.khoi(x0, z0, x1, z1)
def ten(k): x, y, z = (math.floor(q) for q in A[k][:3]); return x, y, z
ket = []
for k in K:
    x, y, z = ten(k); c, d = B.get((x, y, z), 0 if y > di.dat(x, z) else 1), B.get((x, y+1, z), 0)
    if (c == 1 or d == 1) and '_bed' not in k: ket.append(k)
print('điểm nằm trong khối đặc (kiểm tay):', ket or 'không')

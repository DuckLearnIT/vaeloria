import os;MC=os.environ.get('MC') or os.path.expanduser('~/mc');REPO=os.environ.get('REPO') or os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../..'))
import sys,json; sys.path.insert(0,REPO+'/tools/world')
import kit; from kit import *; import importlib, solbrook, places, diadanh, aurelia, hoi2, wild
from collections import deque
w=World(); S=(solbrook,places,diadanh,*aurelia.SITES,hoi2,wild); w.dry=True
for m in S: m.layout(w)
w.grade(); w.dry=False; w.clear(); A={}
for m in S: A.update(m.layout(w))
for g,(wh,d) in w.vars.items():
    if g in ('san_ngai','cua_cong','song_cong','tu_da','cua_an','loi_vo','nap_ham','cui_hv','cua_deo','canh_deo','ngap','bao_cat','nap_dap') or 'van_xong' in wh or g=='cua_ham': 
        for k,(off,on) in d.items(): w.b[k]= on if g!='cua_ham' else off
SOFT=json.load(open(REPO+'/src/main/resources/data/vaeloria/furniture.json'))
OPEN=('air','torch','carpet','grass','fern','flower','dandelion','poppy','tulip','bluet','daisy','cornflower','allium','lily','door','sign','ladder','rail','lichen','candle','wheat','carrots','potatoes','beetroots','cobweb','dead_bush','vines','banner','sapling','mushroom','fence_gate','water','bush_','pressure','button','cocoa','lightning')
def kind(x,y,z):
    s=w.b.get((x,y,z))
    if s is None:
        g=w.ground(x,z); return 1 if y<=g else 2 if y<=62 else 0
    n=s.split('[')[0]
    if n=='water' or n in('kelp','kelp_plant'): return 2
    if n=='ladder' or 'vines' in n or n=='scaffolding': return 3
    if n.startswith('vaeloria:'): return 0 if SOFT.get(n[9:],{}).get('kind')=='soft' else 1
    if 'trapdoor' in n: return 0 if 'open=true' in s else 1
    if any(o in n for o in OPEN) and 'grass_block' not in n and 'iron_door' not in n: return 0
    return 1
def ok(x,y,z): return kind(x,y,z)!=1 and kind(x,y+1,z)!=1
def bfs(src,limit=3000000,box=None):
    seen={src}; q=deque([src])
    while q and len(seen)<limit:
        x,y,z=q.popleft(); k=kind(x,y,z); n=[]
        if k in(2,3): n+=[(x,y+1,z),(x,y-1,z)]
        for dx,dz in((1,0),(-1,0),(0,1),(0,-1)):
            a,c=x+dx,z+dz
            if ok(a,y,c):
                b=y
                while kind(a,b-1,c)==0 and y-b<5 and kind(a,b,c)!=2: b-=1
                if y-b<5: n.append((a,b,c))
            elif ok(a,y+1,c) and kind(x,y+2,z)!=1: n.append((a,y+1,c))
        for p in n:
            if p not in seen and ok(*p) and abs(p[0])<1536 and abs(p[2])<1536 and (not box or box[0]<=p[0]<=box[1] and box[2]<=p[2]<=box[3]): seen.add(p); q.append(p)
    return seen
def near(seen,k,r=2):
    v=A[k]; x,y,z=int(np.floor(v[0])),int(np.floor(v[1])),int(np.floor(v[2]))
    return any((x+a,y+b,z+c) in seen for a in range(-r,r+1) for b in(-2,-1,0,1,2) for c in range(-r,r+1))

def go(src,*dst,m=45):
    a=A[src]; pts=[A[d] for d in dst]; xs=[a[0]]+[p[0] for p in pts]; zs=[a[2]]+[p[2] for p in pts]; s=tuple(int(np.floor(q)) for q in a[:3]); r=bfs(s,box=(int(min(xs))-m,int(max(xs))+m,int(min(zs))-m,int(max(zs))+m))
    for d in dst:
        ok_=near(r,d)
        print(src,'->',d,'OK' if ok_ else 'KHÔNG  '+str(A[d])+' gần nhất '+str(min(r,key=lambda p:abs(p[0]-A[d][0])+2*abs(p[1]-A[d][1])+abs(p[2]-A[d][2]))),len(r))
go('cong_ngam','chau_1','chau_2','cong_1','chau_3','chau_4','enc_kho','phong_kham','benh_an','thu_elena','tu_da','thang_thoat','lyra_kham','enc_cong_a','enc_cong_b')
go('len_dam','so_elena','xom_hoang','cong_ngam')
go('throne_guard_r','len_sanh','lyra_sanh','regent','ham_trang','tuong_1','tuong_4','cua_an','du_am_115','ban_cong','cua_ve','san_ve','tru_an','loi_tru','enc_thach_ve',m=30)
go('thuvien_door' if 'thuvien_door' in A else 'librarian','nap_ham','ho_so_cassian','ham_hv','sinh_vien','mat_thu_17','cui_hv',m=20)
go('bt_plaza','xuong_duc','borin_xuong','lenh_72','cua_sat','palace_door','mo_dong','enc_ung')
go('dv_plaza','ruong_bac','gieng_can','cot_trang','enc_thoc','kho_thoc','barn','vet_lon_1','vet_lon_2','enc_lonchua','miller2','cuu_binh')
go('bl_plaza','bao_cat','bl_quay','inn_door_benlieu','harek','hop_dap','dap_1','dap_2','dap_3','truc_dap','market_benlieu')
go('thap_canh','hai_kiem','vet_ung_2','coi_hong'); go('mo_co','giap_vaelen','vet_huou_1','vet_huou_2','vet_huou_3','enc_huouchua',m=80); go('cong_ngam','vet_coc_1','vet_coc_2','enc_coc')
go('cong_deo','o_khoa','lyra_deo','ben_kia'); go('healer_door','vuon_elara')

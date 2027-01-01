import os;MC=os.environ.get('MC') or os.path.expanduser('~/mc');REPO=os.environ.get('REPO') or os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../..'))
import sys,json; sys.path.insert(0,REPO+'/tools/world')
import kit; from kit import *; import importlib, solbrook, places, diadanh, aurelia, wild
from collections import deque
w=World(); S=(solbrook,places,diadanh,*aurelia.SITES,wild); w.dry=True
for m in S: m.layout(w)
w.grade(); w.dry=False; w.clear(); A={}
for m in S: A.update(m.layout(w))
for g,(wh,d) in w.vars.items():
    if 'van_xong' in wh or g=='cua_ham': 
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
import time; t=time.time()
v=A['lantern_tree']; g0=bfs(tuple(int(np.floor(q)) for q in A['start'][:3]),box=(1000,1260,-650,-420)); print('làng',len(g0),round(time.time()-t))
for k in 'garrick lyra_suoi hoc_da san_tap hinh_nhan stablehand lantern_cart enc_truc truc_sat bia_reu_1 enc_huong huong_ban fx_well cho_ham crypt_door ham1 doc_nhietdo ghi_tuong ham2 van_1 van_2 van_3 buong_xa ham3 vaelen van_xa inn_door innkeeper elder_inside truong_lang_dem shrine mill_inside healer_inside baker_inside'.split():
    if k in A and not near(g0,k): print('KHÔNG TỚI ĐƯỢC',k,A[k])
def local(src,dst,m=60):
    a=A[src]; b=A[dst]; s=tuple(int(np.floor(q)) for q in a[:3]); bx=(int(min(a[0],b[0]))-m,int(max(a[0],b[0]))+m,int(min(a[2],b[2]))-m,int(max(a[2],b[2]))+m); r=bfs(s,box=bx); print(src,'->',dst,near(r,dst),len(r))
for a,b in (('cong_trai','cuu_binh'),('cong_trai','linh_canh'),('dv_plaza','trai_dao_ngu'),('bl_plaza','harek'),('bl_plaza','truc_dap'),('truc_dap','hop_dap'),('mo_co','giap_vaelen'),('mo_co','bia_phong'),('cua_dap','mo_co') ,('thap_canh','ban_co'),('thap_canh','trai_cuop'),('dv_plaza','thap_canh'),('dv_plaza','coi_hong'),('mo_co','cong_ngam'),('cong_ngam','cua_cong'),('xom_hoang','cong_ngam'),('mo_da','khe_nut'),('mo_da','khe_nut'),('mo_da','tho_da_b')): local(a,b)
def frontier(src,dst,m=60):
    a=A[src]; b=A[dst]; s=tuple(int(np.floor(q)) for q in a[:3]); bx=(int(min(a[0],b[0]))-m,int(max(a[0],b[0]))+m,int(min(a[2],b[2]))-m,int(max(a[2],b[2]))+m); r=bfs(s,box=bx)
    p=min(r,key=lambda p:abs(p[0]-b[0])+abs(p[1]-b[1])*2+abs(p[2]-b[2])); print(dst,b,'gần nhất',p)
    for y in range(p[1]+3,p[1]-2,-1): print(y,[ [w.b.get((p[0]+i,y,p[2]+j),'-').split('[')[0][-9:] for i in range(-2,3)] for j in (-1,0,1)][1])
# mọi người dân, việc cần làm và điểm chạm ở bốn khu dân cư
R=REPO+'/src/main/resources/data/vaeloria/story/'
npc=json.load(open(R+'npcs.json')); use=json.load(open(R+'interacts.json')); q=json.load(open(R+'quests.json'))
want={s['at'] for n in npc.values() for s in n['stations']}|{u['at'] for u in use.values()}|{s.get('at') for v in q.values() for s in v['stages']}
start={'solbrook':('start',(980,1300,-680,-400)),'dongvang':('dv_plaza',(560,960,-560,-180)),'benlieu':('bl_plaza',(740,1060,-200,120)),'bachthanh':('bt_plaza',(560,960,200,500))}
got=set()
for t,(a,bx) in start.items():
    r=bfs(tuple(int(np.floor(c)) for c in A[a][:3]),box=bx); got|={k for k in want if k in A and near(r,k,1)}
extra=bfs(tuple(int(np.floor(c)) for c in A['mo_co'][:3]),box=(940,1160,150,480)); got|={k for k in want if k in A and near(extra,k,1)}
extra=bfs(tuple(int(np.floor(c)) for c in A['thap_canh'][:3]),box=(500,700,-440,-250)); got|={k for k in want if k in A and near(extra,k,1)}
print('chưa tới được:',sorted(k for k in want if k in A and k not in got)); print('không có mốc:',sorted(k for k in want if k and k not in A))

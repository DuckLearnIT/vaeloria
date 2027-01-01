"""tay.py quái số giây [đỡ 0..1] [lối]: đánh bằng chuột và phím thật như một người, phản ứng trễ ngẫu nhiên. lối: kiem | bam"""
import os;MC=os.environ.get('MC') or os.path.expanduser('~/mc');REPO=os.environ.get('REPO') or os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../..'))
import subprocess as P,sys,time,random,os,re
kind,count,secs=sys.argv[1],sys.argv[2],float(sys.argv[3]);pd=float(sys.argv[4]) if len(sys.argv)>4 else .7;style=sys.argv[5] if len(sys.argv)>5 else 'kiem';beat=float(sys.argv[6]) if len(sys.argv)>6 else .59
os.environ['DISPLAY']=':7';R=random.Random(int(os.environ.get('HAT','3')))
x=lambda *a:P.run(['xdotool',*map(str,a)])
V=dict(LEFT=(-26,0),RIGHT=(26,0),UP=(0,-26),DOWN=(0,26),THRUST=(0,0))
K=dict(T='LEFT',P='RIGHT',B='DOWN',H='UP',D='THRUST')
def nhat(w,b=1,hold=.03):
    dx,dy=V[w];x('mousedown',b)
    for _ in range(3):
        if dx or dy:x('mousemove_relative','--',dx,dy)
        time.sleep(.012)
    time.sleep(hold);x('mouseup',b)
log=open('/tmp/prod.log',errors='ignore');log.seek(0,2)
fx=MC+'/game/saves/New World/datapacks/t/data/t/functions/n.mcfunction'
t0=time.time();next_=0;q='';parry=None;done=0;gan=False
A=['TPB','BBD','TPT','DDD','HPB','PPT'];i=0
while time.time()-t0<secs:
    for l in log.read().split('\n'):
        m=re.search(r'MOVE \w+ (\w+) giai_doan \d ben (\w+) lay_da (\d+) do (\w+)',l)
        if m and not parry:
            t=time.time()+int(m[3])*.05
            if m[4]=='true' and R.random()<pd: parry=(t-.17+R.gauss(0,.06),m[2] if R.random()<.85 else R.choice(list(V)))
            else: parry=(t-.22+R.gauss(0,.05),'NE')
        if 'MOVE' in l: gan=True
        if 'TAY' in l: done+=1;print(l.split('TAY')[1].strip())
    if done>=int(count):break
    n=time.time()
    if parry and n>=parry[0]-.02:
        if parry[1]=='NE': x('keydown','s');x('key','alt');time.sleep(.15);x('keyup','s')
        else: nhat(parry[1],3)
        parry=None;next_=max(next_,time.time()+.12);q='';continue
    if gan and n>=next_ and not (parry and parry[0]-n<.2):
        if not q:q='D' if style=='bam' else A[i%len(A)];i+=1
        if style.startswith('song'): nhat(R.choice(list(V)),1 if q[0]=='P' else 3)
        else: nhat(K[q[0]])
        q=q[1:];next_=time.time()+beat-.07+abs(R.gauss(0,.07))
    time.sleep(.01)
print('xong',round(time.time()-t0,1))

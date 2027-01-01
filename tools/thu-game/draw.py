"""draw.py nét [nét...]: giữ chuột phải và vẽ bằng chuột thật, có run tay."""
import math,subprocess,sys,time,random,os
E=dict(os.environ,DISPLAY=':7')
def x(*a): subprocess.run(['xdotool',*map(str,a)],env=E)
L=lambda *p:[(p[i],p[i+1]) for i in range(0,len(p),2)]
C=lambda n,f:[f(i/(n-1)) for i in range(n)]
G=dict(fire=L(0,-1,.95,.7,-.95,.7,0,-1),ice=L(-1,-.7,-.5,.7,0,-.5,.5,.7,1,-.7),wind=C(24,lambda t:(t*2-1,-.36*math.sin(t*math.tau*1.5))),water=C(20,lambda t:(-.75*math.cos(t*math.pi),-.9+1.8*math.sin(t*math.pi)**.55)),
 earth=L(-.8,-.8,.8,-.8,.8,.8,-.8,.8,-.8,-.8),wood=L(-.55,-1,-.55,1,-.55,.15,-.3,-.12,.1,-.2,.42,-.05,.55,.3,.55,1),thunder=L(-.8,-.8,.8,-.8,-.8,.8,.8,.8),light=[(math.cos(-math.pi/2+i*math.tau*2/5),math.sin(-math.pi/2+i*math.tau*2/5)) for i in range(6)],
 tat=L(-1,0,-.5,-.35,0,0,.5,-.35,1,0,1,.55),bolt=L(0,1,0,-1),spread=C(24,lambda t:(t*2-1,-.36*math.sin(t*math.tau*1.5))),swirl=C(50,lambda t:((.08+.92*t)*math.cos(t*2.25*math.tau),(.08+.92*t)*math.sin(t*2.25*math.tau))),fall=L(-.75,-.9,0,.9,.75,-.9),rise=L(-.75,.9,0,-.9,.75,.9),
 guard=C(30,lambda t:(math.cos(t*math.tau),math.sin(t*math.tau))),wall=L(-1,0,1,0),trap=L(-.9,.8,-.6,-.8,0,.5,.6,-.8,.9,.8),bind=L(-.4,-1,-.4,.45,-.28,.8,0,.95,.3,.8,.45,.45),rush=C(40,lambda t:(math.sin(t*math.tau),.5*math.sin(2*t*math.tau))))
def stroke(name,size=70,hold=None):
    p=G[name]; q=[p[0]]
    for a,b in zip(p,p[1:]):
        n=max(1,int(math.hypot(b[0]-a[0],b[1]-a[1])/.16)); q+=[(a[0]+(b[0]-a[0])*i/n,a[1]+(b[1]-a[1])*i/n) for i in range(1,n+1)]
    x('mousedown',3); time.sleep(.12); cx,cy=q[0]; cmd=[]
    for px,py in q[1:]:
        dx,dy=round((px-cx)*size+random.gauss(0,1.3)),round((py-cy)*size+random.gauss(0,1.3)); cx+=dx/size; cy+=dy/size; cmd+=['mousemove_relative','--',dx,dy,'sleep','0.012']
    x(*cmd); time.sleep(.1)
    if hold: subprocess.run(['import','-window','root',f'/tmp/{hold}.png'],env=E)
    x('mouseup',3); time.sleep(.22)
if __name__=='__main__':
    a=sys.argv[1:]; snap=None
    if a[0].startswith('@'): snap=a.pop(0)[1:]
    for i,n in enumerate(a): stroke(n,hold=snap+str(i) if snap else None)

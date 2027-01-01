"""Ảnh cho hiệu ứng phép, tự vẽ hết bằng công thức.

sprites.png  16 cột x 8 hàng, mỗi ô 128: R là độ sáng, G là nhiễu để tan dần, A là hình.
streaks.png  8 dải ngang nối liền nhau, dùng cho tia, vệt và dòng chảy.
circle_*.png mỗi hệ một ảnh 2x2 ô 512: vòng ngoài, vòng giữa, vòng trong, tâm.
"""
import math, os, numpy as np
from PIL import Image, ImageDraw, ImageFilter
from scipy.ndimage import gaussian_filter, zoom, map_coordinates
O = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/vaeloria/textures/fx')
os.makedirs(O, exist_ok=True)
tau = math.tau
N = 128; SS = 2; M = N*SS
Y, X = np.mgrid[0:M, 0:M]; X = (X+.5)/M*2-1; Y = (Y+.5)/M*2-1  # y hướng xuống
R = np.hypot(X, Y); A = np.arctan2(Y, X)
def rng(s): return np.random.default_rng(s)
def ss(a, b, x): t = np.clip((x-a)/(b-a+1e-9), 0, 1); return t*t*(3-2*t)
def noise(s, size=M, octaves=(4, 8, 16, 32), fall=.55):
    """Nhiễu mềm lặp được hai chiều."""
    out = np.zeros((size, size)); amp = 1; tot = 0; g = rng(s)
    for o in octaves:
        n = g.random((o, o)); n = np.pad(n, 2, mode='wrap'); c = np.linspace(2, o+2, size, endpoint=False)
        out += amp*map_coordinates(n, np.meshgrid(c, c, indexing='ij'), order=3); tot += amp; amp *= fall
    out /= tot; lo, hi = np.percentile(out, (1, 99)); return np.clip((out-lo)/(hi-lo), 0, 1)
NZ = [noise(i) for i in range(6)]
FADE = ss(1, .9, np.maximum(abs(X), abs(Y)))  # mép ô luôn trống
cells = {}; order = []
def put(name, shape, lum=None, dis=None):
    """dis: chỗ số nhỏ tan trước."""
    shape = np.clip(shape, 0, 1)*FADE; lum = np.ones_like(shape) if lum is None else np.clip(lum, 0, 1); dis = NZ[len(order) % 6] if dis is None else np.clip(dis, 0, 1)
    arr = np.stack([lum, dis, lum, shape], -1)
    arr = arr.reshape(N, SS, N, SS, 4).mean((1, 3)); cells[name] = arr; order.append(name)
def warp(f, s, k): # bóp méo toạ độ bằng nhiễu
    return f(X+(NZ[s % 6]-.5)*k, Y+(NZ[(s+2) % 6]-.5)*k)
def segs(pts):
    d = np.full_like(X, 9.)
    for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
        dx, dy = x1-x0, y1-y0; t = np.clip(((X-x0)*dx+(Y-y0)*dy)/(dx*dx+dy*dy+1e-9), 0, 1); d = np.minimum(d, np.hypot(X-x0-t*dx, Y-y0-t*dy))
    return d
def poly(pts, scale=1):
    im = Image.new('L', (M*2, M*2)); ImageDraw.Draw(im).polygon([((x*scale+1)*M, (y*scale+1)*M) for x, y in pts], fill=255); return np.asarray(im.resize((M, M), Image.LANCZOS))/255.
# 0-7 ánh sáng
put('glow', np.exp(-R*R*5.2)*ss(1, .55, R))
put('core', np.exp(-R*R*26)+.35*np.exp(-R*R*7)*ss(1, .6, R))
st = np.exp(-np.abs(X)*26)*np.exp(-np.abs(Y)*3.6)+np.exp(-np.abs(Y)*26)*np.exp(-np.abs(X)*3.6)
put('glint', st+np.exp(-R*R*40))
dx, dy = (X+Y)*.7071, (X-Y)*.7071
put('flare', st*.9+.5*(np.exp(-np.abs(dx)*34)*np.exp(-np.abs(dy)*6)+np.exp(-np.abs(dy)*34)*np.exp(-np.abs(dx)*6))+np.exp(-R*R*22)+.25*np.exp(-R*R*5)*ss(1, .6, R))
put('dot', ss(.5, .3, R)+.5*np.exp(-R*R*9)*ss(1, .6, R))
put('needle', np.exp(-(X*13)**2)*np.clip(1-np.abs(Y), 0, 1)**.8)
put('ring', np.exp(-((R-.8)*26)**2)+.28*np.exp(-((R-.74)*8)**2)*(R < .86))
rr = R+(NZ[1]-.5)*.09; radial = np.stack([noise(77, 256, (24, 48))[int(128+60*math.cos(a))%256, int(128+60*math.sin(a))%256] for a in np.linspace(0, tau, 720, endpoint=False)]); radial = gaussian_filter(radial, 1.5, mode='wrap'); rd = radial[(A/tau*720).astype(int) % 720]; put('shock', (.25+.75*rd)*ss(.25+.45*rd, .9, R)*ss(.95, .87, R)*.8+np.exp(-((R-.88)*40)**2), dis=.3+.7*rd)
# 8-15 lửa và khói
def flame(seed, lean):
    def f(x, y):
        y = y+.12; x = x-lean*ss(.6, -1, y)*.5; h = np.clip((.72-y)/1.55, 0, 1)
        w = .46*np.clip(np.sin(np.clip(h, 0, 1)*math.pi*.88+.35), 0, 1)**1.1*(1-h*.62)+.015; w = np.where((h <= 0) | (h >= 1), 1e-3, w)
        return ss(1.05, .35, np.abs(x)/w)*ss(0, .1, h)*ss(1, .9, h)
    q = 1/1.22; return f(X*q+(NZ[seed % 6]-.5)*.36, Y*q+(NZ[(seed+2) % 6]-.5)*.36)
for i, lean in enumerate((.5, -.55, .2, -.1)):
    f = flame(i, lean); put(f'flame{i}', f, .55+.45*f, np.clip(.15+.55*NZ[(i+1) % 6]+.45*(Y*.5+.5), 0, 1))
for i in range(3):
    g = rng(20+i); s = np.zeros_like(X)
    for _ in range(11):
        a, r = g.random()*tau, g.random()**.6*.44; q = .2+g.random()*.17; s = np.maximum(s, 1-np.clip((np.hypot(X-math.cos(a)*r, Y-math.sin(a)*r)/q), 0, 1.2)**2)
    s = np.clip(gaussian_filter(s, 5)*1.5, 0, 1)*(.72+.28*NZ[i]); put(f'smoke{i}', s*ss(.95, .7, R), .45+.4*NZ[(i+3) % 6]+.25*(-Y*.5), .7*NZ[(i+4) % 6]+.3*s)
put('ember', np.exp(-((X*1.3)**2+Y*Y)*30)+.4*np.exp(-R*R*8)*ss(1, .6, R))
# 16-23 băng
def shard(w, seed, cut=.15):
    g = rng(seed); top, bot = -.93, .9; sh = .25+g.random()*.15
    out = poly([(cut*.4, top), (w, -sh), (w*.72, .52), (.03, bot), (-w*.8, .42), (-w*.94, -sh-.16)])
    ridge = poly([(cut*.4, top), (w, -sh), (w*.72, .52), (.03, bot), (w*.1, .1)]); mid = np.exp(-(segs([(cut*.4, top), (w*.1, .1), (.03, bot)])*42)**2)
    edge = out-gaussian_filter(out, 5)
    lum = .5+.3*ridge+.5*mid+.9*np.clip(edge, 0, 1)+.12*NZ[seed % 6]; return out, lum
for i, (w, c) in enumerate(((.24, .15), (.33, -.3), (.17, .05))):
    o_, l_ = shard(w, i+3, c); put(f'shard{i}', o_*.96, l_)
for i in range(2):
    k = tau/6; a6 = np.abs((A+k/2) % k-k/2); u, v = R*np.cos(a6), R*np.sin(a6); s = np.exp(-(v*30)**2)*(u < .86)
    for c in ((.34, .24), (.58, .2)) if i == 0 else ((.26, .18), (.46, .25), (.68, .13)): s = np.maximum(s, np.exp(-(((u-c[0])-v*.62)*26)**2)*(v < c[1]))
    s = np.maximum(s, np.exp(-((u*(1+.0*v)-.16)*30)**2)); put(f'flake{i}', s+.22*np.exp(-R*R*6)*ss(1, .6, R))
g = rng(5); s = np.zeros_like(X)
put('mist', gaussian_filter(np.exp(-((X/.8)**2+(Y/.42)**2)*2.3), 2)*(.45+.55*NZ[2])*ss(1, .7, R))
s = np.zeros_like(X); g = rng(8)
for k in range(7): # mảnh vỡ nhỏ
    a = k*tau/7+g.random(); r = .3+.45*g.random(); c, q = (math.cos(a)*r, math.sin(a)*r), .1+.1*g.random(); s = np.maximum(s, poly([(c[0]+math.cos(a+j)*q*m, c[1]+math.sin(a+j)*q*m) for j, m in ((0, 1.7), (1.9, .7), (3.3, 1), (4.6, .6))]))
put('bits', s, .7+.3*NZ[1])
def cracks(seed, arms):
    g = rng(seed); d = np.full_like(X, 9.)
    for k in range(arms):
        a = k*tau/arms+g.random()*.5; pts = [(0, 0)]; r = 0
        while r < .9:
            r += .1+.1*g.random(); a += (g.random()-.5)*.5; pts.append((math.cos(a)*r, math.sin(a)*r))
            if g.random() < .45 and r > .2: b = a+(.6 if g.random() < .5 else -.6); d = np.minimum(d, segs([pts[-1], (math.cos(b)*(r+.14), math.sin(b)*(r+.14)), (math.cos(b)*(r+.25), math.sin(b)*(r+.25))])*1.5)
        d = np.minimum(d, segs(pts))
    return d
cd = cracks(3, 7); put('crack', np.exp(-(cd*(34+R*46))**2)*ss(1, .8, R)+.22*np.exp(-cd*16)*ss(1, .5, R), dis=1-R)
# 24-31 gió và nước
for i, (th, off) in enumerate(((.5, .2), (.34, .12))): # lưỡi gió cong
    d1, d2 = np.hypot(X, Y-.1), np.hypot(X, Y-.1-off*1.6); c = ss(.84, .8, d1)*ss(.7+off*.1, .9, d2); put(f'crescent{i}', c*ss(.75, .1, np.abs(X))**.6, .5+.5*ss(.6, .84, d1))
s = np.zeros_like(X)
for k in range(5):
    r = .28+k*.13; s += np.exp(-((R-r-.05*np.sin(A+k))*(44-k*3))**2)*ss(-1+k*.1, .4, np.cos(A-k*1.25))*(.5+.5*(k % 2))
put('curl', s)
put('whiff', np.exp(-((Y-.22*np.sin(X*2.6)))**2*240)*ss(1, .1, np.abs(X))+.5*np.exp(-((Y+.2-.2*np.sin(X*2.6+.5)))**2*400)*ss(.7, 0, np.abs(X-.1)))
dr = np.where(Y < .2, np.hypot(X/np.clip((Y+.92)/1.12, .02, 1)**.8, 0)*1.0, np.hypot(X, (Y-.2)*.9)); dro = ss(.46, .41, dr)*(Y > -.9)
put('drop', dro*.9, .42+.35*ss(.2, .45, dr)+.9*np.exp(-((X+.13)**2+(Y-.1)**2)*60)+.3*ss(.2, .6, Y))
bub = ss(.8, .76, R); put('bubble', bub*(.16+.84*ss(.5, .8, R)**2)+np.exp(-((X+.34)**2+(Y+.36)**2)*50)*.9, .6+.4*ss(.5, .8, R))
s = np.zeros_like(X); g = rng(12)
for k in range(26):
    a, r, q = g.random()*tau, g.random()**.5*.72, .03+.08*g.random(); dd = np.hypot(X-math.cos(a)*r, Y-math.sin(a)*r); s = np.maximum(s, ss(q, q*.7, dd)*(.5+.5*ss(q*.3, q, dd)))
put('foam', s)
g = rng(44); xs = np.linspace(-1, 1, M); top = np.full(M, -.15); tips = [] # lưỡi nước tóe: gốc dày, ngọn cong, giọt rời ở đầu
for k in range(5): c0, hh, w_ = -.66+k*.33+(g.random()-.5)*.16, .45+.95*math.sin((k+.7)/5.4*math.pi)*(.7+.5*g.random()), .15+.07*g.random(); top = top+hh*np.exp(-np.abs((xs-c0+.05*np.sin(xs*9+k))/w_)**1.5); tips.append((c0, .62-hh*.93))
body = np.zeros_like(X); tp = .8-(top+.15)*1.05-.22*(1-np.abs(xs)**4)
yy_ = (Y-tp[None, :])/(.82-tp[None, :]+1e-6); inside = ss(0, .05, yy_)*ss(.86, .7, Y)*ss(.98, .8, np.abs(X))
crest = np.exp(-(yy_*7)**2)*(yy_ > 0); str_ = .5+.5*np.sin((X*16+NZ[2]*7)); wat = inside*(.34+.5*crest+.22*str_*NZ[3]+.22*ss(.2, .9, yy_))
for (a_, b_) in tips:
    for q_, r_ in ((.06, .05), (-.07, .03), (.02, .035)): wat = np.maximum(wat, .9*ss(r_, r_*.5, np.hypot(X-a_-q_, Y-b_+.3+abs(q_)*2)))
put('crown', wat, .4+.25*str_*NZ[3]+.75*crest+.3*(1-inside), .25+.75*ss(-.9, .8, Y))
# 32-39 đất và cây
def chip(seed, n):
    g = rng(seed); p = [(math.cos(k*tau/n+g.random()*.5)*(.55+.35*g.random()), math.sin(k*tau/n+g.random()*.5)*(.5+.35*g.random())) for k in range(n)]; out = poly(p); lum = np.zeros_like(X); cx, cy = g.random()*.3-.25, g.random()*.3-.3
    for k in range(n):
        a = math.atan2((p[k][1]+p[(k+1) % n][1])/2-cy, (p[k][0]+p[(k+1) % n][0])/2-cx); lum = np.maximum(lum, poly([(cx, cy), p[k], p[(k+1) % n]])*(.52-.34*math.sin(a+.5)))
    return out, np.clip(lum+.2*NZ[seed % 6]-.06, 0, 1)
for i, n in enumerate((6, 7, 5)):
    o_, l_ = chip(40+i, n); put(f'chip{i}', o_, l_, 1-R*.5)
def leaf(w, bend, teeth=0):
    yy = Y+.0; c = bend*(1-yy*yy)*.35; h = np.clip((yy+.86)/1.66, 0, 1); ww = w*np.sin(h**.8*math.pi)**.9+1e-3
    if teeth: ww = ww*(1+.14*np.abs(((h*teeth) % 1)*2-1))
    d = np.abs(X-c)/ww; out = ss(1, .93, d)*(h > 0)*(h < 1); vein = np.exp(-((X-c)*34)**2)+.5*np.exp(-((((yy+np.abs(X-c)*.9)*5.5) % 1-.5)*9)**2)*ss(1, .3, d)
    return out, .46+.26*(X-c > 0)+.28*vein+.1*NZ[0]
for i, a_ in enumerate(((.42, .5, 0), (.5, -.35, 6), (.27, .8, 0))):
    o_, l_ = leaf(*a_); put(f'leaf{i}', o_, l_, 1-R*.5)
o_ = ss(1, .9, np.hypot(X/(.5+.16*(-Y)), (Y+.05)/.78)); put('petal', o_, .62+.38*ss(.8, -.6, Y)-.15*np.exp(-(X*20)**2), 1-R*.5)
p = ss(1, .55, R/.34)+.35*np.exp(-R*R*7)*ss(1, .6, R); put('pollen', p)
# 40-47 sét và ánh sáng
def bolt(seed, arms):
    g = rng(seed); d = np.full_like(X, 9.)
    def go(x, y, a, left, w):
        nonlocal d
        pts = [(x, y)]
        while left > 0:
            a += (g.random()-.5)*1.5; st_ = .1+.1*g.random(); x += math.cos(a)*st_; y += math.sin(a)*st_; pts.append((x, y)); left -= st_
            if g.random() < .22 and w > .6 and math.hypot(x, y) < .7: go(x, y, a+(g.random()-.5)*2.4, left*.5, w*.55)
            a = a*.72+math.atan2(y, x)*.28 if arms > 1 else a*.5+math.pi/4
        d = np.minimum(d, segs(pts)/w)
    for k in range(arms): go(0 if arms > 1 else -.62, 0 if arms > 1 else -.62, k*tau/arms+g.random() if arms > 1 else math.pi/4, .84 if arms > 1 else 1.7, 1)
    return np.exp(-(d*46)**2)+.32*np.exp(-d*13)
for i, (s_, a_) in enumerate(((2, 1), (5, 1), (9, 5))): b = bolt(s_, a_); put(f'arc{i}', b*ss(1, .8, R))
ray = np.zeros_like(X); g = rng(31)
for k in range(22): a = k*tau/22+g.random()*.22; w = .05+.06*g.random(); L = .55+.4*g.random(); da = np.abs((A-a+math.pi) % tau-math.pi); ray = np.maximum(ray, ss(w, 0, da)*ss(L, L*.2, R)*(.5+.5*g.random()))
put('rays', ray*ss(.05, .2, R)+.6*np.exp(-R*R*20))
h6 = np.maximum(np.abs(Y), np.abs(X)*.866+np.abs(Y)*.5); put('hex', ss(.72, .69, h6)*(.16+.84*ss(.55, .7, h6)))
fe = np.zeros_like(X); c = .18*(1-Y*Y); h = np.clip((Y+.9)/1.7, 0, 1); ww = .3*np.sin(np.clip(h*.94+.05, 0, 1)*math.pi)**.7; fe = ss(1, .8, np.abs(X-c)/(ww+1e-3))*(.55+.45*np.sin((Y+np.abs(X-c)*1.5)*46)**2)*(h > 0)*(h < .97)+np.exp(-((X-c)*40)**2)*(np.abs(Y) < .93)
put('feather', fe, .7+.3*np.exp(-((X-c)*12)**2))
sunr = np.exp(-((R-.5)*30)**2)+np.exp(-((R-.42)*40)**2)*.6+ss(.1, 0, np.abs(((A/tau*16) % 1)-.5)*.5*(R*1.4))*ss(.56, .6, R)*ss(.92, .7, R); put('sun', sunr)
# 48-.. phụ
put('scorch', ss(.92, .25, R+(NZ[4]-.5)*.5), .1+.25*NZ[1], NZ[3])
put('soft', ss(.9, .0, R)**1.5)
put('drip', np.exp(-(X*16)**2)*ss(-.95, .8, Y)*ss(.95, .85, Y))
put('wall', ss(1, .8, np.abs(X))*ss(-1, .9, Y)**1.4*.9, dis=NZ[2])
put('skull', np.zeros_like(X))
# dấu chân: mũi chân quay lên trên
def oval(cx, cy, rx, ry, a=0): u, v = (X-cx)*math.cos(a)+(Y-cy)*math.sin(a), -(X-cx)*math.sin(a)+(Y-cy)*math.cos(a); return ss(1.12, .86, np.hypot(u/rx, v/ry)+(NZ[2]-.5)*.22)
put('hoof', np.maximum(oval(-.25, -.1, .2, .58, .13), oval(.25, -.1, .2, .58, -.13))+.8*np.maximum(oval(-.26, .7, .1, .1), oval(.26, .7, .1, .1)))
put('paw', np.maximum.reduce([oval(0, .3, .4, .32), oval(-.5, -.12, .15, .22, -.3), oval(-.18, -.42, .15, .24, -.08), oval(.18, -.42, .15, .24, .08), oval(.5, -.12, .15, .22, .3)]))
put('boot', np.maximum(oval(0, -.3, .31, .52), oval(0, .6, .25, .25))*(.6+.4*(np.sin(Y*30) > -.3)))
put('slime', ss(.6, .2, np.abs(X+.16*np.sin(Y*5))+(NZ[3]-.5)*.3)*ss(1, .8, np.abs(Y))*.8)
sheet = np.zeros((8*N, 16*N, 4))
for i, n in enumerate(order): r, c = divmod(i, 16); sheet[r*N:(r+1)*N, c*N:(c+1)*N] = cells[n]
Image.fromarray((sheet*255+.5).astype('uint8'), 'RGBA').save(O+'/sprites.png')
J = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/java/io/github/ducklearnit/vaeloria/client/fx/Sprite.java'); os.makedirs(os.path.dirname(J), exist_ok=True)
open(J, 'w').write('package io.github.ducklearnit.vaeloria.client.fx;\n\n/** Thứ tự ô trong textures/fx/sprites.png. Do tools/art/fx.py sinh ra. */\nenum Sprite {\n    '+', '.join(n.upper() for n in order)+';\n\n    static final int COLUMNS = 16;\n    static final int ROWS = 8;\n    final float u0 = ordinal() % COLUMNS / (float) COLUMNS;\n    final float v0 = ordinal() / COLUMNS / (float) ROWS;\n}\n')

# ---- dải dài: 1024 x 8 hàng 64, chiều dài nối liền nhau
W, H = 1024, 64; V = (np.arange(H)+.5)/H*2-1; U = np.arange(W)/W
uu, vv = np.meshgrid(U, V); edge = ss(1, .82, np.abs(vv))
def tile(s, ox, oy): # nhiễu lặp theo chiều dài
    g = rng(s); n = np.pad(g.random((oy, ox)), 3, mode='wrap'); cx, cy = np.linspace(3, ox+3, W, endpoint=False), np.linspace(3, oy+2, H)
    o = map_coordinates(n, np.meshgrid(cy, cx, indexing='ij'), order=3); return np.clip((o-o.min())/(o.max()-o.min()), 0, 1)
rows = []
def strip(shape, lum=None, dis=None): rows.append(np.stack([np.ones_like(uu) if lum is None else np.clip(lum, 0, 1), tile(90+len(rows), 24, 5) if dis is None else np.clip(dis, 0, 1), np.ones_like(uu), np.clip(shape, 0, 1)*edge], -1))
strip(np.exp(-(vv*5.5)**2)+.3*np.exp(-(vv*2.2)**2))                                    # 0 tia trơn
t1, t2 = tile(1, 40, 6), tile(2, 90, 8)
fil = sum(np.exp(-((vv-.5*np.sin(uu*tau*k+p)*.9)*16)**2)*(.5+.5*np.sin(uu*tau*(k+1)+p)**2) for k, p in ((3, 0), (4, 2), (5, 4))); strip(np.exp(-(vv*6)**2)*.9+fil*.6+.2*np.exp(-(vv*2)**2)) # 1 tia năng lượng
strip(ss(.95, .2, np.abs(vv)+(t1-.5)*.9)*(.5+.5*t2), .55+.45*t1, t1*.6+t2*.4)              # 2 dòng lửa
ws = .5+.5*np.sin((vv*2.4+t1*1.1)*math.pi); strip(ss(1, .78, np.abs(vv)+(t2-.5)*.22)*(.72+.28*ws), .4+.34*ws**2+.3*ss(.93, 1, ws)*t2+.16*ss(.6, .9, np.abs(vv)), t1)   # 3 dòng nước
wl = np.zeros_like(uu); g = rng(77)
for _ in range(16): c0, v0, L = g.random(), g.random()*1.6-.8, .12+.22*g.random(); du = np.abs((uu-c0+.5) % 1-.5); wl = np.maximum(wl, np.exp(-((vv-v0-.06*np.sin(uu*tau*2+v0*9))*26)**2)*ss(L, 0, du)*(.4+.6*g.random()))
strip(wl+.06)                                                                             # 4 vệt gió
bark = .5+.5*np.sin((vv*4+(t1-.5)*2.2)*math.pi*1.5); strip(ss(1, .96, np.abs(vv)), (.34+.46*bark)*(1.05-.6*vv*vv)+.12*t2)     # 5 vỏ cây
strip(np.exp(-(vv*3)**2)*(.4+.6*t2)+.9*np.exp(-(vv*9)**2)*(.6+.4*t1))                     # 6 luồng sáng có bụi
strip(ss(1, .0, np.abs(vv))**2)                                                          # 7 vệt mờ
Image.fromarray((np.concatenate(rows)*255+.5).astype('uint8'), 'RGBA').save(O+'/streaks.png')

# ---- mặt khối: 4x4 ô 128, dùng cho đá, băng, cây do phép dựng lên
Q = 128; qy, qx = np.mgrid[0:Q, 0:Q]; qx = (qx+.5)/Q; qy = (qy+.5)/Q
def grain(s, o=(4, 8, 16, 32)): return noise(s, Q, o)
def lines(s, n, w):
    g = rng(s); d = np.full((Q, Q), 9.)
    for _ in range(n):
        x, y, a = g.random(), g.random(), g.random()*tau
        for _ in range(7): x2, y2 = x+math.cos(a)*.11, y+math.sin(a)*.11; t = np.clip(((qx-x)*(x2-x)+(qy-y)*(y2-y))/.0121, 0, 1); d = np.minimum(d, np.hypot(qx-x-t*(x2-x), qy-y-t*(y2-y))); x, y = x2, y2; a += (g.random()-.5)*1.1
    return ss(w, 0, d)
def rgb(c, l): c = np.array([int(c[i:i+2], 16)/255 for i in (0, 2, 4)]); return np.clip(c[None, None]*l[..., None], 0, 1)
def tilec(col, al=None): return np.concatenate([col, (np.ones((Q, Q)) if al is None else al)[..., None]], -1)
bev = np.minimum.reduce([qx, 1-qx, qy, 1-qy]); rim = ss(.07, 0, bev)
faces = [
    tilec(rgb('a39a90', .62+.42*grain(1)+.16*rim-.42*lines(2, 3, .012)-.1*qy)),                                   # 0 đá
    tilec(np.clip(rgb('a8dcff', .62+.3*grain(3, (3, 6, 12))+.45*rim)+.55*lines(4, 4, .01)[..., None], 0, 1), .62+.3*rim+.1*grain(5)),  # 1 băng
    tilec(rgb('7a5c3e', .5+.62*(.5+.5*np.sin((qx*9+grain(6)*2.2)*math.pi))*.8+.14*grain(7))),                    # 2 vỏ cây
    tilec(rgb('86603c', .6+.45*grain(8, (6, 12, 24, 48))-.3*lines(9, 2, .012))),                                # 3 đất
    None,                                                                                                        # 4 lá
    tilec(np.clip(rgb('463a38', .6+.5*grain(10)+.1*rim)+np.stack([1.25*lines(11, 5, .045), .52*lines(11, 5, .035), .12*lines(11, 5, .02)], -1), 0, 1)),  # 5 đá nung
    tilec(rgb('c08a4e', .55+.35*grain(12, (2, 4, 32))+.3*rim+.25*ss(.06, 0, np.abs(qx-.35)))),                     # 6 đồng
    tilec(np.clip(rgb('fff2c8', .8+.2*grain(13))+.35*lines(14, 3, .01)[..., None], 0, 1), .7+.3*rim),              # 7 pha lê sáng
    tilec(np.clip(rgb('d8553e', .68+.35*grain(15)-.2*qy)+np.maximum.reduce([ss(.09, .07, np.hypot(qx-a, (qy-b))) for a, b in ((.2, .3), (.55, .18), (.8, .45), (.42, .58), (.12, .75), (.7, .82))])[..., None]*.6, 0, 1)),  # 8 mũ nấm
    tilec(rgb('efe2c4', .78+.25*grain(16))),                                                                     # 9 cuống
    tilec(rgb('c49a64', .6+.4*(.5+.5*np.sin(np.hypot(qx-.5, qy-.5)*64+grain(17)*3)))),                            # 10 vân gỗ
    tilec(rgb('5f9440', .62+.5*grain(18)+.15*rim)),                                                               # 11 rêu
    tilec(rgb('e0d2c0', .55+.3*(.5+.5*np.sin((qx*6+grain(21, (2, 4))*3+qy*.4)*math.pi))+.2*grain(22, (8, 32)))),    # 12 gỗ chuốt, để nhuộm màu
    tilec(np.clip(rgb('f0eef0', .62+.42*ss(0, .5, qx)*ss(1, .5, qx)+.18*grain(23, (2, 24))+.12*rim)+.35*np.exp(-((qx-.42)*16)**2)[..., None], 0, 1)),  # 13 kim loại, để nhuộm màu
    tilec(rgb('efe4cc', .66+.34*grain(24, (3, 6, 24))-.35*lines(25, 2, .012)+.1*rim)),                             # 14 xương
    tilec(rgb('a87a58', .55+.45*np.abs(((qx+qy*2.0)*4) % 1-.5)*2+.1*grain(26)))]                                   # 15 da quấn                                                              # 11 rêu
g = rng(19); col = np.zeros((Q, Q, 3)); al = np.zeros((Q, Q))
for _ in range(34): # chùm lá
    cx_, cy_, a_, sz = g.random()*.8+.1, g.random()*.8+.1, g.random()*tau, .1+.07*g.random(); u_ = (qx-cx_)*math.cos(a_)+(qy-cy_)*math.sin(a_); v_ = -(qx-cx_)*math.sin(a_)+(qy-cy_)*math.cos(a_); h_ = np.clip((u_/sz+1)/2, 0, 1); m_ = (np.abs(v_) < sz*.5*np.sin(h_*math.pi)) & (h_ > 0) & (h_ < 1); base = np.array((.36+.3*g.random(), .62+.26*g.random(), .2+.12*g.random())); col[m_] = (base*(.8+.3*(v_[m_] > 0)+.2*(np.abs(v_[m_]) < .006))[..., None]) if False else base*np.where(v_[m_] > 0, 1.08, .84)[:, None]; al[m_] = 1
faces[4] = tilec(np.clip(col, 0, 1), al)
sheet = np.zeros((4*Q, 4*Q, 4)); sheet[..., 3] = 0
for i, f in enumerate(faces): r, c = divmod(i, 4); sheet[r*Q:(r+1)*Q, c*Q:(c+1)*Q] = f
Image.fromarray((np.clip(sheet, 0, 1)*255+.5).astype('uint8'), 'RGBA').save(O+'/mesh.png')

# ---- vòng phép: nét mảnh, mỗi hệ một bộ hoa văn riêng. Kênh G là thứ tự hiện nét để vòng tự vẽ ra.
C = 512; K = C*2
GL = dict(fire=[(0, -1), (.95, .7), (-.95, .7), (0, -1)], ice=[(-1, -.7), (-.5, .7), (0, -.5), (.5, .7), (1, -.7)], wind=[(-1+i*.1, -.36*math.sin(i*.1*math.pi*1.5)) for i in range(21)],
    water=[(-.75*math.cos(i*math.pi/20), -.9+1.8*math.sin(i*math.pi/20)**.55) for i in range(21)], earth=[(-.8, -.8), (.8, -.8), (.8, .8), (-.8, .8), (-.8, -.8)], wood=[(-.55, -1), (-.55, 1), (-.55, .15), (-.3, -.12), (.1, -.2), (.42, -.05), (.55, .3), (.55, 1)],
    thunder=[(-.8, -.8), (.8, -.8), (-.8, .8), (.8, .8)], light=[(math.cos(-math.pi/2+i*tau*2/5), math.sin(-math.pi/2+i*tau*2/5)) for i in range(6)])
class Pad:
    def __init__(s): s.im = Image.new('L', (K, K)); s.d = ImageDraw.Draw(s.im)
    def line(s, pts, w=3, q=255): s.d.line([((x+1)*K/2, (y+1)*K/2) for x, y in pts], fill=q, width=w, joint='curve')
    def ring(s, r, w=3, q=255): s.d.ellipse([(1-r)*K/2, (1-r)*K/2, (1+r)*K/2, (1+r)*K/2], outline=q, width=w)
    def arc(s, r, a, b, w=3, q=255): s.line([(math.cos(a+(b-a)*i/40)*r, math.sin(a+(b-a)*i/40)*r) for i in range(41)], w, q)
    def dot(s, x, y, r, w=0, q=255): s.d.ellipse([(x-r+1)*K/2, (y-r+1)*K/2, (x+r+1)*K/2, (y+r+1)*K/2], outline=q, width=w) if w else s.d.ellipse([(x-r+1)*K/2, (y-r+1)*K/2, (x+r+1)*K/2, (y+r+1)*K/2], fill=q)
    def clear(s, x, y, r): s.d.ellipse([(x-r+1)*K/2, (y-r+1)*K/2, (x+r+1)*K/2, (y+r+1)*K/2], fill=0)
    def star(s, n, k, r, turn=0, w=3, q=255):
        for m in range(math.gcd(n, k)): s.line([pol(r, turn-math.pi/2+(m+i*k)*tau/n) for i in range(n//math.gcd(n, k)+1)], w, q)
    def glyph(s, pts, x, y, size, turn=0, w=4, q=255): s.line([(x+(a*math.cos(turn)-b*math.sin(turn))*size, y+(a*math.sin(turn)+b*math.cos(turn))*size) for a, b in pts], w, q)
def pol(r, a): return math.cos(a)*r, math.sin(a)*r
def curve(f, n=480): return [f(i/n) for i in range(n+1)]
# bộ chữ nhỏ quanh vành: ghép từ nét của tám hệ, mỗi hệ rút một thứ tự khác nhau
SMALL = [[(-.6, -1), (-.6, 1), (.6, .1)], [(0, -1), (0, 1)], [(-.6, 1), (0, -1), (.6, 1)], [(-.6, -.9), (.6, -.3), (-.6, .3), (.6, .9)], [(.6, -1), (-.5, 0), (.6, 1)], [(-.6, -1), (-.6, .2), (.6, .2), (.6, 1)], [(0, -1), (.6, 0), (0, 1), (-.6, 0), (0, -1)], [(-.6, 1), (-.6, -1), (.6, -1), (.6, 0), (-.6, 0)], [(-.5, -1), (.5, -1), (0, -1), (0, 1)], [(.6, -1), (-.6, 1), (.1, .2), (.6, 1)]]
def script(p, seed, n, r, size, skip=()):
    g = rng(seed)
    for k in range(n):
        if k in skip: continue
        a = k*tau/n; x, y = pol(r, a); p.glyph(SMALL[int(g.integers(len(SMALL)))], x, y, size, a+math.pi/2, 3, 235)
        if g.random() < .35: p.dot(*pol(r+size*1.35, a+.02), .006)
def circle(el, seed):
    a, b, c, e = Pad(), Pad(), Pad(), Pad(); gl = GL[el]; T = tau
    # vành ngoài: hai vòng mảnh kẹp hàng chữ
    a.ring(.97, 4); a.ring(.945, 2, 170); a.ring(.80, 3)
    if el == 'fire':
        a.line(curve(lambda t: pol(.80-.07*abs(math.sin(t*math.pi*18))**.6*(1+.5*(int(t*18) % 3 == 0)), t*T)), 3); script(a, seed, 36, .873, .034)
        b.ring(.93, 3); b.star(3, 1, .93); b.star(3, 1, .93, math.pi); b.ring(.465, 3)
        for k in range(6): x, y = pol(.70, k*T/6+T/12); b.clear(x, y, .105); b.dot(x, y, .105, 3); b.glyph(gl, x, y, .055, k*T/6+T/12+math.pi/2)
        for k in range(12): b.line(curve(lambda t: pol(.5+.34*t, k*T/12+.22*math.sin(t*math.pi)), 30), 2, 170)
        c.star(9, 2, .92); c.ring(.92, 2, 150); c.ring(.60, 3); [c.line([pol(.6, k*T/9), pol(.74, k*T/9+.09), pol(.9, k*T/9), pol(.74, k*T/9-.09), pol(.6, k*T/9)], 2) for k in range(9)]
    elif el == 'ice':
        a.star(12, 1, .80, 0, 2, 190); script(a, seed, 30, .873, .032); [a.line([pol(.80, k*T/24), pol(.945, k*T/24)], 2, 120) for k in range(0, 24, 2)]
        for s in (.93, .86): b.star(6, 1, s, 0, 3)
        b.star(6, 2, .86, 0, 3)
        for k in range(6):
            q = k*T/6-math.pi/2; b.line([pol(.1, q), pol(.86, q)], 2, 190)
            for r in (.34, .5, .66): b.line([pol(r+.11, q-.17*.5/r), pol(r, q), pol(r+.11, q+.17*.5/r)], 2)
        c.star(6, 1, .94, math.pi/6, 3); c.star(6, 2, .94, math.pi/6, 2); [c.star(6, 1, .94-.12*i, math.pi/6*(i % 2), 2, 150) for i in range(1, 5)]
    elif el == 'wind':
        a.im.paste(0, (0, 0, K, K)); [a.arc(.97, k*T/5, k*T/5+T/5*.82, 4) for k in range(5)]; [a.arc(.93, k*T/5+.25, k*T/5+.25+T/5*.7, 2, 180) for k in range(5)]; [a.arc(.79, k*T/5-.2, k*T/5-.2+T/5*.88, 3) for k in range(5)]; script(a, seed, 25, .862, .034, {k*5+4 for k in range(5)})
        for k in range(5): b.line(curve(lambda t: pol(.12+.82*t, k*T/5+2.1*t**.8), 80), 4); b.line(curve(lambda t: pol(.2+.7*t, k*T/5+.3+2.1*t**.8), 80), 2, 150); x, y = pol(.62, k*T/5+1.02); b.line(curve(lambda t: (x+math.cos(t*9)*.12*(1-t), y+math.sin(t*9)*.12*(1-t)), 60), 2)
        for k in range(3): c.line(curve(lambda t: pol(.95-.8*t, k*T/3+3.4*t), 90), 4); c.arc(.95, k*T/3, k*T/3+T/3*.7, 3)
    elif el == 'water':
        a.line(curve(lambda t: pol(.80+.018*math.sin(t*T*24), t*T)), 3); a.line(curve(lambda t: pol(.765+.014*math.sin(t*T*24+2), t*T)), 2, 160); script(a, seed, 32, .878, .032)
        for k in range(6): x, y = pol(.47, k*T/6); b.dot(x, y, .47, 3, 210)
        b.ring(.94, 3); b.line(curve(lambda t: pol(.86+.045*math.sin(t*T*12), t*T)), 2, 180)
        for k in range(6): x, y = pol(.80, k*T/6+T/12); b.clear(x, y, .07); b.glyph([(0, -1.2), (.62, .1), (.45, .75), (0, 1), (-.45, .75), (-.62, .1), (0, -1.2)], x, y, .065, k*T/6+T/12+math.pi/2, 3)
        for i in range(5): c.ring(.94-.15*i, 3 if i % 2 == 0 else 2, 255-30*i)
        for k in range(8): x, y = pol(.79, k*T/8); c.dot(x, y, .05, 2)
        for k in range(3): x, y = pol(.33, k*T/3-math.pi/2); c.dot(x, y, .33, 3, 220)
    elif el == 'earth':
        a.ring(.80, 6); [a.line([pol(.80, k*T/16), pol(.945, k*T/16)], 5) for k in range(16)]; script(a, seed, 48, .873, .034, {k for k in range(48) if k % 3 == 0}); g = rng(1)
        for k in range(4): b.star(4, 1, .94-.17*(k//2)-.0*k, math.pi/4*(k % 2), 4 if k < 2 else 3)
        for k in range(8): x, y = pol(.80, k*T/8+T/16); b.glyph([(-1, -1), (1, -1), (1, 1), (-1, 1), (-1, -1)], x, y, .05, k*T/8+T/16, 3); b.glyph([(-.4, -.4), (.4, -.4), (.4, .4), (-.4, .4), (-.4, -.4)], x, y, .05, k*T/8+T/16, 2)
        b.ring(.46, 5)
        c.star(8, 1, .94, math.pi/8, 5); c.star(8, 3, .94, math.pi/8, 2, 190); c.star(4, 1, .62, 0, 4); c.star(4, 1, .62, math.pi/4, 4)
    elif el == 'wood':
        a.im.paste(0, (0, 0, K, K)); a.ring(.96, 3); a.line(curve(lambda t: pol(.87+.045*math.sin(t*T*12), t*T)), 4); a.line(curve(lambda t: pol(.87-.045*math.sin(t*T*12), t*T)), 3, 190); a.ring(.78, 3)
        for k in range(24): q = k*T/24+T/48; x, y = pol(.87, q); a.glyph([(0, -1), (.5, -.2), (.3, .6), (0, 1), (-.3, .6), (-.5, -.2), (0, -1)], x, y, .03, q+math.pi/2+(.7 if k % 2 else -.7), 2)
        for k in range(8):
            q = k*T/8; P = curve(lambda t: pol(.14+.78*math.sin(t*math.pi/2), q+.55*math.sin(t*math.pi)*(1-t)+.1*t), 50); b.line(P, 4)
            for i, sd in ((20, 1), (28, -1), (37, 1)): x, y = P[i]; h = math.atan2(P[i+1][1]-y, P[i+1][0]-x)+sd*.95; b.line([(x, y), (x+math.cos(h-.3)*.07, y+math.sin(h-.3)*.07), (x+math.cos(h)*.14, y+math.sin(h)*.14), (x+math.cos(h+.3)*.07, y+math.sin(h+.3)*.07), (x, y)], 3)
        b.ring(.93, 2, 180); b.ring(.14, 3)
        c.line(curve(lambda t: pol(.62+.30*abs(math.cos(t*T*3.5)), t*T)), 4); c.line(curve(lambda t: pol(.40+.20*abs(math.sin(t*T*3.5)), t*T)), 3); c.ring(.95, 2, 150); c.ring(.34, 3)
    elif el == 'thunder':
        a.im.paste(0, (0, 0, K, K)); [a.arc(.97, k*T/8+.05, (k+1)*T/8-.05, 4) for k in range(8)]; a.line([pol(.80 if k % 2 else .84, k*T/64) for k in range(65)], 3); script(a, seed, 32, .902, .03, {k*4 for k in range(8)})
        [a.glyph([(.5, -1.4), (-.35, .1), (.3, .0), (-.5, 1.4)], *pol(.90, k*T/8), .06, k*T/8+math.pi/2, 4) for k in range(8)]
        for k in range(8):
            q = k*T/8; b.line([pol(.20, q), pol(.42, q+.16), pol(.40, q-.06), pol(.66, q+.10), pol(.63, q-.07), pol(.92, q)], 4)
        b.star(8, 3, .92, math.pi/8, 2, 170); b.ring(.92, 2, 200); b.ring(.2, 3)
        c.star(7, 3, .94, 0, 3); [c.line([pol(.94, k*T/7-math.pi/2), pol(.72, k*T/7-math.pi/2+.13), pol(.74, k*T/7-math.pi/2-.05), pol(.48, k*T/7-math.pi/2)], 4) for k in range(7)]; c.ring(.46, 3)
    else:
        a.ring(.86, 2, 190); [a.line([pol(.80, k*T/72), pol(.86 if k % 6 else .945, k*T/72)], 2) for k in range(72)]; script(a, seed, 24, .903, .027, {k*2 for k in range(12)}); [a.dot(*pol(.905, k*T/12), .022, 3) for k in range(12)]
        for k in range(12): q = k*T/12; L = .94 if k % 2 == 0 else .74; b.line([pol(.36, q-.10), pol(L, q), pol(.36, q+.10)], 3); b.line([pol(.36, q), pol(L-.06, q)], 2, 150)
        b.ring(.36, 4); b.ring(.32, 2, 170); b.star(12, 5, .60, 0, 2, 150)
        c.star(5, 2, .94, 0, 4); c.ring(.94, 3); c.star(10, 3, .94, 0, 2, 150); c.ring(.37, 3); [c.dot(*pol(.94, k*T/5-math.pi/2), .045, 3) for k in range(5)]
    # tâm: nét của hệ trong hai vòng mảnh
    e.glyph(gl, 0, 0, .50, 0, 12); e.ring(.80, 5); e.ring(.90, 2, 160); [e.dot(*pol(.85, k*T/6), .018) for k in range(6)]
    yy, xx = np.mgrid[0:C, 0:C]; xx = (xx+.5)/C*2-1; yy = (yy+.5)/C*2-1; rr = np.hypot(xx, yy)/.93; an = (np.arctan2(yy, xx)/tau+1) % 1
    out = np.zeros((K, K, 4))
    for i, pad in enumerate((a, b, c, e)):
        m = int(C*.035); f = np.pad(np.asarray(pad.im.resize((C-2*m, C-2*m), Image.BOX))/255., m); f = np.clip(f*1.25, 0, 1); f = np.clip(f+.42*np.clip(gaussian_filter(f, 2.2)*2, 0, 1)+.28*np.clip(gaussian_filter(f, 7)*2, 0, 1), 0, 1)*(np.maximum(abs(xx), abs(yy)) < .992)
        g_ = [(an*4) % 1, 1-np.clip(rr, 0, 1), np.clip(rr, 0, 1), (an*1) % 1][i]; r_, q_ = divmod(i, 2); out[r_*C:(r_+1)*C, q_*C:(q_+1)*C] = np.stack([np.ones_like(f), .02+.98*g_, np.ones_like(f), f], -1)
    Image.fromarray((out*255+.5).astype('uint8'), 'RGBA').save(f'{O}/circle_{el}.png', optimize=True)
for i, el in enumerate(GL): circle(el, 60+i)
print(len(order), 'ô,', len(rows), 'dải')

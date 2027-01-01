"""Ảnh 32x32 của phép và đèn bay. Chạy: python3 spells.py"""
import math, os, random
from PIL import Image
O = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/vaeloria/textures/entity/spell'); os.makedirs(O, exist_ok=True)
hx = lambda c: tuple(int(c[i:i+2], 16) for i in (0, 2, 4))
def ramp(stops, t):
    """Màu theo t từ 0 (ngoài) tới 1 (lõi), chia nấc cho ra nét pixel."""
    t = max(0, min(.999, t)); return (*hx(stops[int(t*len(stops))]), 255)
def draw(name, fn):
    im = Image.new('RGBA', (32, 32))
    for x in range(32):
        for y in range(32):
            c = fn(x-15.5, y-15.5)
            if c: im.putpixel((x, y), c)
    im.save(f'{O}/{name}.png')
R = random.Random(4); wob = [R.uniform(-1.6, 1.6) for _ in range(12)]
def flame(r0, stops):
    def f(x, y):
        a = math.atan2(y, x); i = (a+math.pi)/math.tau*12; k = int(i) % 12; w = wob[k]*(1-i % 1)+wob[(k+1) % 12]*(i % 1)
        tail = max(0, -y)*.35; r = math.hypot(x*(1+tail*.05), y+1.5); R0 = r0+w+(tail if abs(x) < 5 else 0)
        return ramp(stops, 1-r/R0) if r < R0 else None
    return f
draw('fire', flame(9, ('b8341a', 'e8641c', 'ffa02c', 'ffd860', 'fff6cc'))); draw('fireball', flame(11.4, ('8e2414', 'c84018', 'f07820', 'ffb43c', 'ffe88c', 'fffbe0')))
def ice(x, y):
    """Sao tuyết sáu cánh, cánh là mảnh băng nhọn."""
    r, a = math.hypot(x, y), math.atan2(y, x); d = abs((a+math.pi/6) % (math.pi/3)-math.pi/6)*r
    if r < 13 and d < (13-r)*.2+.5: return ramp(('6fb4e0', '9cd4f4', 'd0f0ff', 'ffffff'), 1-d/2.4-(r/40))
    if 6 < r < 7.4: return (*hx('8cc8ec'), 255)
draw('ice', ice)
def wind(x, y):
    r, a = math.hypot(x, y), math.atan2(y, x)
    if r > 14 or r < 1.5: return None
    t = (a+r*.34) % (math.tau/3)/(math.tau/3); w = .42*(1-r/16)+.08
    return ramp(('8fc8a0', 'b8e8c4', 'e4fce8', 'ffffff'), 1-t/w) if t < w else None
draw('wind', wind)
def light(x, y):
    r = math.hypot(x, y); ray = abs(x) < .8 and abs(y) < 14 or abs(y) < .8 and abs(x) < 14
    if r < 8: return ramp(('f0b850', 'ffd880', 'fff0b8', 'ffffff'), 1-r/8)
    return (*hx('ffdc90'), 255) if ray else None
draw('light', light)
def lantern(x, y):
    """Đèn giấy phồng, nan tre, đáy để lộ lửa."""
    w = 8.5-((y+1)/9.5)**2*2.6
    if 10 <= y <= 11 and abs(x) < 5 or -12 <= y <= -11 and abs(x) < 5: return (*hx('5a3a20'), 255)
    if abs(x) < 1 and -15 < y < -12: return (*hx('3a2614'), 255)
    if abs(y+.5) < 10.5 and abs(x) < w:
        if int(y+20) % 5 == 0: return (*hx('c8742c'), 255)
        return ramp(('d8782c', 'f09c3c', 'ffc45c', 'ffe49c', 'fff6d4'), 1-math.hypot(x/8.5, (y-4)/13))
draw('lantern', lantern)

def drop(x, y):
    r = math.hypot(x, y*1.02); w = 10.6+math.sin(math.atan2(y, x)*5)*.9
    if r > w: return None
    if math.hypot(x+3.4, y+4) < 2.2: return (*hx('f0fcff'), 255)
    return ramp(('1e5ab0', '2f7cd8', '55a4f0', '8cccff'), 1-math.hypot(x+2, y+3)/14)
draw('water', drop)
R2 = random.Random(3); CR = [(R2.uniform(-7, 7), R2.uniform(-7, 7)) for _ in range(9)]
def rock(x, y):
    a = math.atan2(y, x); r = math.hypot(x, y)
    if r > 10.4+1.5*math.sin(a*3+.6)+math.sin(a*7): return None
    d = sorted(math.hypot(x-p, y-q) for p, q in CR)
    return (*hx('3e3022'), 255) if d[1]-d[0] < .9 else ramp(('6a5236', '8c6e4a', 'b0905f', 'd0b484'), 1-math.hypot(x+3, y+4)/17)
draw('earth', rock)
def seed(x, y):
    u, v = (x+y)*.707, (x-y)*.707
    if abs(v) < 6.2*(1-(u/13.5)**2) and abs(u) < 13.5: return (*hx('e8f8b0'), 255) if abs(v) < .8 or abs(abs(v)-(abs(u) % 4)) < .5 else ramp(('3a7a2c', '58a03c', '84c850'), 1-abs(v)/6.5)
draw('wood', seed)
def spark(x, y):
    r, a = math.hypot(x, y), math.atan2(y, x); best = 9
    for k in range(5):
        b = k*math.tau/5+.3; da = (a-b+math.pi) % math.tau-math.pi; best = min(best, abs(da*r+1.6*math.sin(r*1.25+k*2)) if abs(da) < 1.2 else 9)
    if r < 4.5: return ramp(('c090ff', 'e4ccff', 'ffffff'), 1-r/4.5)
    if r < 14.5 and best < 1.1: return (*hx('ffffff' if best < .5 else 'c8a0ff'), 255)
draw('thunder', spark)
from PIL import ImageDraw
def rune(name, color, glyph):
    """Vòng phép nằm trên đất: hai vòng tròn, vạch chia, tam giác lồng nhau, nét của hệ ở giữa."""
    N, K = 96, 4; im = Image.new('RGBA', (N*K, N*K)); d = ImageDraw.Draw(im); c = N*K/2; col = (*hx(color), 255); white = (*[min(255, v+70) for v in hx(color)], 255)
    def circle(r, w, q=col): d.ellipse([c-r, c-r, c+r, c+r], outline=q, width=int(w))
    def poly(pts, w, q=col): d.line([(c+x, c+y) for x, y in pts], fill=q, width=int(w), joint='curve')
    R0 = c-6; circle(R0, 9, white); circle(R0-22, 5); circle(R0*.5, 6)
    for k in range(24):
        a = k*math.tau/24; r1, r2 = R0-20, R0-(6 if k % 3 else 0); poly([(math.cos(a)*r1, math.sin(a)*r1), (math.cos(a)*r2, math.sin(a)*r2)], 5)
    for s in (0, math.pi): poly([(math.cos(s-math.pi/2+i*math.tau/3)*(R0-24), math.sin(s-math.pi/2+i*math.tau/3)*(R0-24)) for i in range(4)], 5)
    for k in range(6):
        a = k*math.tau/6; r = R0*.74; x, y = c+math.cos(a)*r, c+math.sin(a)*r; d.ellipse([x-9, y-9, x+9, y+9], outline=white, width=4)
    poly([(x*R0*.3, y*R0*.3) for x, y in glyph], 11, white); d.ellipse([c-R0, c-R0, c+R0, c+R0], fill=None)
    small = im.resize((N, N), Image.BOX); px = small.load()
    for x in range(N):
        for y in range(N):
            r, g, b, al = px[x, y]; px[x, y] = (*(hx(color) if al < 160 else white[:3]), 255 if al > 150 else 130 if al > 60 else 0)
    small.save(f'{O}/rune_{name}.png')
star5 = [(math.cos(-math.pi/2+i*math.tau*2/5), math.sin(-math.pi/2+i*math.tau*2/5)) for i in range(6)]
for n_, c_, g_ in (('fire', 'ff8a3a', [(0, -1), (.95, .7), (-.95, .7), (0, -1)]), ('ice', '8ad4f8', [(-1, -.7), (-.5, .7), (0, -.5), (.5, .7), (1, -.7)]), ('wind', 'a8f0b8', [(-1+i*.1, -.36*math.sin(i*.1*math.pi*1.5)) for i in range(21)]),
    ('water', '4a94f0', [(-.75*math.cos(i*math.pi/20), -.9+1.8*math.sin(i*math.pi/20)**.55) for i in range(21)]), ('earth', 'c89a60', [(-.8, -.8), (.8, -.8), (.8, .8), (-.8, .8), (-.8, -.8)]), ('wood', '70c848', [(-.55, -1), (-.55, 1), (-.55, .15), (-.3, -.12), (.1, -.2), (.42, -.05), (.55, .3), (.55, 1)]),
    ('thunder', 'c090ff', [(-.8, -.8), (.8, -.8), (-.8, .8), (.8, .8)]), ('light', 'ffe890', star5)): rune(n_, c_, g_)
# Gốc cỏ cháy: vài cọng đen cụt, chân còn chút than hồng.
import random
def burnt():
    r = random.Random(7); im = Image.new('RGBA', (16, 16)); px = im.load()
    for x in (2, 4, 5, 7, 9, 11, 12, 14):
        h, lean = r.randint(3, 7), r.choice((-1, 0, 0, 1)); tone = r.choice(('2a2420', '3a302a', '1e1a18'))
        for y in range(h): px[min(15, max(0, x+(lean if y > h//2 else 0))), 15-y] = (*hx(tone if y < h-1 else '5a4a40'), 255)
    for x in (4, 9, 12): px[x, 15] = (*hx('b04a1c'), 255)
    im.save(f'{O}/../../block/burnt_plant.png')
burnt()

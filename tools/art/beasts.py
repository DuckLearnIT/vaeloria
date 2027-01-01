"""Hình khối và texture của thú và tượng đá. Ghi models.json cho Java và các PNG cùng cách trải UV."""
import json, os
import numpy as np
from PIL import Image
from skins import hexc, shade
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/vaeloria'); os.makedirs(A+'/textures/entity/mob', exist_ok=True)
rng = np.random.default_rng(7)
def mat_fur(c, dark=None, streak=.22):
    def f(x, y, w, h, side):
        v = 1+(rng.random()-.5)*streak; v -= .22*(y/max(h, 1)) if side not in ('top', 'bottom') else (-.08 if side == 'top' else .3)
        if (x*7+y//2) % 5 == 0: v -= .1
        return shade(hexc(dark if dark and side == 'top' and abs(x-w/2) < w*.22 else c), v)
    return f
def mat_stone(c, moss=.0, glow=None, brick=6):
    def f(x, y, w, h, side):
        v = 1+(rng.random()-.5)*.12-.16*(y/max(h, 1)); row = y//brick
        if y % brick == brick-1 or (x+row*3) % (brick+2) == brick+1: v -= .2
        if y % brick == 0: v += .1
        if x in (0, w-1) or y in (0, h-1): v += .06 if y == 0 else -.1
        if side == 'top': v += .12
        if side == 'bottom': v -= .25
        if moss and rng.random() < moss*(1.6 if side == 'top' or y < h*.25 else .5): return shade(hexc('5f7a3c'), .8+rng.random()*.4)
        if glow and side == 'front' and w > 6 and h > 6 and glow_rune(x, y, w, h): return hexc(glow)
        return shade(hexc(c), v)
    return f
def glow_rune(x, y, w, h):
    cx, cy = x-(w-1)/2, y-(h-1)/2; r = (cx*cx+cy*cy)**.5; R = min(w, h)*.32
    return abs(r-R) < .55 or (abs(cx) < .6 and abs(cy) < R) or r < .8
def mat_chitin(c, hi='c8a070'):
    def f(x, y, w, h, side):
        v = .95+(rng.random()-.5)*.1-.25*(y/max(h, 1)); d = abs(x-(w-1)/2)/(w/2)
        if side == 'top': v += .25*(1-d); v -= .18*(y % 4 == 3)
        if side == 'bottom': return shade(hexc(hi), .7)
        if x % 5 == 4 and side != 'top': v -= .12
        return shade(hexc(c), v)
    return f
def mat_plain(c, amp=.12): return lambda x, y, w, h, s: shade(hexc(c), 1+(rng.random()-.5)*amp*2-.2*(y/max(h, 1)))
def mat_face(base, eye, pupil=None, ex=1, ey=1, mouth=None):
    def f(x, y, w, h, side):
        if side == 'front' and y == ey and x in (ex, w-1-ex): return hexc(eye)
        if side == 'front' and pupil and y == ey and x in (ex+1, w-2-ex): return hexc(pupil)
        if side == 'front' and y == ey-1 and x in (ex, ex+1, w-1-ex, w-2-ex): return shade(base(x, y, w, h, side), .6)
        return base(x, y, w, h, side)
    return f
class Model:
    def __init__(s, name, W=128, H=128): s.name, s.W, s.H = name, W, H; s.parts = []; s.img = np.zeros((H, W, 4), np.uint8); s.lit = np.zeros((H, W, 4), np.uint8); s.x = s.y = s.row = 0
    def part(s, name, pivot, parent=None, turn=(0, 0, 0)): s.cur = dict(name=name, parent=parent, pivot=list(pivot), turn=list(turn), cubes=[]); s.parts.append(s.cur); return s
    def cube(s, x, y, z, w, h, d, mat):
        iw, ih, idd = [max(1, int(round(v))) for v in (w, h, d)]; tw, th = 2*(iw+idd), ih+idd
        if s.x+tw > s.W: s.x = 0; s.y += s.row; s.row = 0
        u, v = s.x, s.y; s.x += tw; s.row = max(s.row, th); assert v+th <= s.H, s.name
        for side, (a, b, fw, fh) in dict(top=(u+idd, v, iw, idd), bottom=(u+idd+iw, v, iw, idd), right=(u, v+idd, idd, ih), front=(u+idd, v+idd, iw, ih), left=(u+idd+iw, v+idd, idd, ih), back=(u+2*idd+iw, v+idd, iw, ih)).items():
            for j in range(fh):
                for i in range(fw):
                    c = mat(i, j, fw, fh, side)
                    if c is None: continue
                    s.img[b+j, a+i] = (*c[:3], 255)
                    if len(c) > 3: s.lit[b+j, a+i] = (*c[:3], 255)       # điểm tự phát sáng, vẽ thêm một lớp không chịu bóng tối
        s.cur['cubes'].append(dict(x=x, y=y, z=z, w=w, h=h, d=d, u=u, v=v, mirror=False)); return s
    def save(s):
        Image.fromarray(s.img).save(f'{A}/textures/entity/mob/{s.name}.png')
        if s.lit.any(): Image.fromarray(s.lit).save(f'{A}/textures/entity/mob/{s.name}_glow.png')
        return dict(width=s.W, height=s.H, parts=s.parts)
out = {}
def boar():
    m = Model('boar'); fur = mat_fur('6b4a34', '3a2820'); dark = mat_fur('4a3426'); bone = mat_plain('e6d8b8'); skin = mat_plain('b07a66')
    m.part('body', (0, 14, 0)).cube(-5, -5, -8, 10, 10, 16, fur).cube(-1.5, -7.5, -8, 3, 3, 14, mat_fur('2a1c16')).cube(-5.5, -5.5, -8, 11, 9, 7, dark)
    m.part('head', (0, 13, -8)).cube(-4, -4, -7, 8, 8, 7, mat_face(fur, 'f0c040', ex=1, ey=3)).cube(-2.5, 0, -10, 5, 4, 3, skin).cube(-4.2, 1, -9.5, 1, 1, 3, bone).cube(-4.2, -2, -9.5, 1, 3, 1, bone).cube(3.2, 1, -9.5, 1, 1, 3, bone).cube(3.2, -2, -9.5, 1, 3, 1, bone).cube(-5, -6, -3, 2, 3, 1, dark).cube(3, -6, -3, 2, 3, 1, dark)
    for n, x, z in (('leg_fr', -3, -5), ('leg_fl', 3, -5), ('leg_br', -3, 5.5), ('leg_bl', 3, 5.5)): m.part(n, (x, 17, z)).cube(-1.5, 0, -1.5, 3, 7, 3, lambda a, b, w, h, s: shade(hexc('1e1612'), 1) if b > 4 and s not in ('top',) else dark(a, b, w, h, s))
    m.part('tail', (0, 11, 8)).cube(-.5, 0, 0, 1, 5, 1, dark); out['boar'] = m.save()
def crystal(x, y, w, h, side): v = .72+.28*rng.random()+(.3 if x == 0 or y == 0 else 0); return (*[min(255, int(c*v)) for c in (122, 226, 232)], 1)
def stag(name='stag', sick=False):
    m = Model(name); fur, pale, dark, wood, thorn, leaf = (mat_fur('7c6a58', '54483c'), mat_fur('b0a290'), mat_fur('463c34'), mat_fur('6a6258', streak=.35), mat_plain('6a5a50', .25), mat_plain('7a6a58', .3)) if sick else (mat_fur('8a5a34', '5a3a22'), mat_fur('c8a47a'), mat_fur('4a3020'), mat_fur('5c4a34', streak=.35), mat_plain('a83a2a', .25), mat_plain('c8481e', .35))
    m.part('body', (0, 6, 0)).cube(-5, -5, -10, 10, 10, 20, fur).cube(-5.5, -5.5, -11, 11, 9, 8, mat_fur('6b4428')).cube(-4, 4, -8, 8, 2, 14, pale)
    for i, (x, z, h) in enumerate(((-2, -8, 5), (1, -5, 7), (-1.5, -1, 6), (1, 3, 5), (-1, 7, 4))): m.cube(x, -5-h, z, 1.6, h, 1.6, thorn)
    for x, z in ((-4, -9), (2, -8), (-3, 1), (1, 5)): m.cube(x, -6.6, z, 4, 2, 4, leaf)
    m.part('neck', (0, 3, -9), turn=(-.55, 0, 0)).cube(-2.5, -11, -3, 5, 13, 6, fur).cube(-3, -9, -4, 6, 10, 2, pale)
    m.part('head', (0, -7.5, -14.5)).cube(-3, -4, -6, 6, 6, 8, mat_face(fur, '9af0c8', '2a6a58', ex=0, ey=2)).cube(-2, -1, -11, 4, 4, 5, pale).cube(-1.5, -1.4, -11.4, 3, 2, 1, mat_plain('1c1412')).cube(-6, -4, 0, 3, 2, 1, fur).cube(3, -4, 0, 3, 2, 1, fur)
    for sg, nm in ((-1, 'antler_r'), (1, 'antler_l')):
        m.part(nm, (sg*2, -4, 0), 'head', (-.35, 0, sg*.45)); fx = lambda x, w: x if sg > 0 else -x-w
        for x, y, z, w, h, d in ((-1, -9, -1, 2, 9, 2), (0, -14, 0, 1.6, 7, 1.6), (1, -8, -4, 1.4, 1.4, 4), (1, -12, -5, 1.4, 5, 1.4), (1, -11, 1, 5, 1.4, 1.4), (5, -16, 1, 1.4, 6, 1.4), (-2, -17, 0, 1.3, 5, 1.3)): m.cube(fx(x, w), y, z, w, h, d, wood)
        m.cube(fx(4, 3), -18, 0, 3, 3, 3, leaf); m.cube(fx(-1, 3), -19, -1, 3, 3, 3, leaf)
    for n, x, z in (('leg_fr', -3.2, -7), ('leg_fl', 3.2, -7), ('leg_br', -3.2, 8), ('leg_bl', 3.2, 8)): m.part(n, (x, 9, z)).cube(-1.8, 0, -2, 3.6, 7, 4, fur).cube(-1.2, 7, -1, 2.4, 8, 2.4, lambda a, b, w, h, s: shade(hexc('1a1410'), 1) if b > 5 else dark(a, b, w, h, s))
    if sick: m.part('crystal', (0, -4, 0), 'head').cube(-3, -9, -2.5, 6, 6, 6, crystal).cube(-1.5, -13, -1, 3, 5, 3, crystal).cube(2, -7, 1, 3, 3, 3, crystal).cube(-5, -6, -2, 3, 3, 3, crystal)
    m.part('tail', (0, 2, 10), turn=(.6, 0, 0)).cube(-1.5, 0, 0, 3, 5, 2, pale); out[name] = m.save()
def crawler(name, k, c, hi, eye, W=128, H=128, eggs=False):
    m = Model(name, W, H); ch = mat_chitin(c, hi); dark = mat_chitin('2e3a28', hi); s = k
    y = 24-7*s; m.part('body', (0, y, 0)).cube(-5*s, -3*s, -5*s, 10*s, 5*s, 9*s, ch).cube(-6*s, -4*s, 3*s, 12*s, 7*s, 10*s, ch).cube(-4*s, -5*s, 5*s, 8*s, 2*s, 7*s, dark).cube(-1*s, -4.4*s, -4*s, 2*s, 2*s, 8*s, dark)
    if eggs:
        for x, z in ((-5, 6), (3, 5), (-2, 9), (4, 10), (-4, 11)): m.cube(x*s*.8, -7*s, z*s, 3*s, 3*s, 3*s, mat_plain('d8e0b0', .2))
    for i in range(3): m.cube((-3+i*2.6)*s, -4.6*s, (12-i % 2)*s, 1*s, 1.2*s, 3*s, mat_plain('c8c090'))
    face = mat_face(ch, eye, eye, ex=1, ey=1); m.part('head', (0, y, -5*s)).cube(-3.5*s, -2.5*s, -5*s, 7*s, 4.5*s, 5*s, face)
    m.part('jaw_r', (-2*s, 1.2*s, -4.6*s), 'head', (0, -.25, 0)).cube(-1*s, -1*s, -4*s, 1.6*s, 1.6*s, 4*s, mat_plain('b89a5a')); m.part('jaw_l', (2*s, 1.2*s, -4.6*s), 'head', (0, .25, 0)).cube(-.6*s, -1*s, -4*s, 1.6*s, 1.6*s, 4*s, mat_plain('b89a5a'))
    for i, (z, yaw) in enumerate(((-3.5, -.45), (0, 0), (3, .45))):
        m.part(f'claw_r{i}', (-4.5*s, y, z*s), turn=(0, -yaw, -.35)).cube(-9*s, -1*s, -1*s, 9*s, 2*s, 2*s, dark); m.part(f'shin_r{i}', (-8.6*s, 0, 0), f'claw_r{i}', (0, 0, .35)).cube(-1*s, -.5*s, -.8*s, 1.6*s, 7*s-3*s+2.8*s, 1.6*s, ch)
        m.part(f'claw_l{i}', (4.5*s, y, z*s), turn=(0, yaw, .35)).cube(0, -1*s, -1*s, 9*s, 2*s, 2*s, dark); m.part(f'shin_l{i}', (8.6*s, 0, 0), f'claw_l{i}', (0, 0, -.35)).cube(-.6*s, -.5*s, -.8*s, 1.6*s, 6.8*s, 1.6*s, ch)
    out[name] = m.save()
def golem(name, k, stone, glow, moss, crown=False, W=128, H=128):
    m = Model(name, W, H); st = mat_stone(stone, moss, None, 6); rn = mat_stone(stone, moss*.4, glow, 20); dk = mat_stone('6e6a66', moss, None, 5); s = k; gold = mat_plain('c8a24c'); gl = mat_plain(glow, .05)
    hip = 24-11*s; m.part('body', (0, hip, 0)).cube(-7*s, -14*s, -4*s, 14*s, 10*s, 9*s, rn).cube(-5*s, -4*s, -3*s, 10*s, 5*s, 7*s, dk).cube(-6*s, -2*s, -3.6*s, 12*s, 2*s, 8*s, gold if crown else dk)
    m.part('head', (0, -14*s, -1*s), 'body').cube(-3.5*s, -7*s, -4*s, 7*s, 7*s, 7*s, mat_face(st, glow, glow, ex=max(1, int(s)), ey=int(3*s))).cube(-4*s, -5.4*s, -4.6*s, 8*s, 1.4*s, 2*s, dk)
    if crown:
        for x in (-4, -1, 2): m.cube(x*s, -9.4*s, -4.4*s, 2*s, 3*s, 2*s, st)
        for x in (-4, 2): m.cube(x*s, -9.4*s, 1.6*s, 2*s, 3*s, 2*s, st)
        m.part('back', (0, -12*s, 5*s), 'body').cube(-5*s, -5*s, 0, 3*s, 12*s, 2*s, st).cube(2*s, -5*s, 0, 3*s, 12*s, 2*s, st).cube(-1.5*s, -8*s, 0, 3*s, 15*s, 2*s, st).cube(-1*s, -6*s, 1.4*s, 2*s, 2*s, 1*s, gl)
    for sg, nm in ((-1, 'arm_r'), (1, 'arm_l')):
        m.part(nm, (sg*8*s, -12*s, 0), 'body'); b = lambda x, w: x*s if sg > 0 else (-x-w)*s
        m.cube(b(-1, 5), -2.5*s, -3*s, 5*s, 6*s, 6*s, st).cube(b(-.5, 4), 3.5*s, -2*s, 4*s, 6*s, 4*s, dk).cube(b(-1.2, 5.4), 9*s, -3*s, 5.4*s, 7*s, 6*s, st)
        if crown: m.cube(b(-1.6, 6.4), -4*s, -3.6*s, 6.4*s, 2.4*s, 7.2*s, gold)
    for sg, nm in ((-1, 'leg_fr'), (1, 'leg_fl')): m.part(nm, (sg*3.4*s, hip+0*s, 0)).cube(-2.4*s, 0, -2.6*s, 4.8*s, 6*s, 5.2*s, dk).cube(-3*s, 5.6*s, -3.6*s, 6*s, 5.4*s, 7*s, st)
    out[name] = m.save()
def wolf():
    m = Model('maple_wolf'); fur = mat_fur('8a4a2e', '4a2a20', .3); pale = mat_fur('d8b89a'); dark = mat_fur('3a241c'); leaf = mat_plain('c8481e', .35)
    m.part('body', (0, 13, 0)).cube(-3, -3.5, -7, 6, 7, 14, fur).cube(-4, -4.5, -8, 8, 8.5, 7, mat_fur('6e3a26', '3a201a', .35)).cube(-2, 3, -5, 4, 1, 10, pale)
    for x, z in ((-3, -5), (1, 0), (-1, 4)): m.cube(x, -4.8, z, 2, 1, 2, leaf)
    m.part('head', (0, 10.5, -7)).cube(-3, -3, -5, 6, 6, 5, mat_face(fur, 'f0b840', '2a1a10', ex=0, ey=2)).cube(-1.5, 0, -9, 3, 3, 4, pale).cube(-1, -.3, -9.4, 2, 1.4, 1, mat_plain('1c1412')).cube(-3, -5.5, -2, 2, 3, 1, dark).cube(1, -5.5, -2, 2, 3, 1, dark).cube(-3.6, -1, -3, 7.2, 5, 4, mat_fur('6e3a26', '3a201a', .4))
    for n, x, z in (('leg_fr', -2, -5), ('leg_fl', 2, -5), ('leg_br', -2, 5.5), ('leg_bl', 2, 5.5)): m.part(n, (x, 16, z)).cube(-1.1, 0, -1.2, 2.2, 8, 2.4, dark)
    m.part('tail', (0, 11.5, 7), turn=(.9, 0, 0)).cube(-1.5, 0, 0, 3, 9, 3, fur).cube(-1, 8, .4, 2, 3, 2, pale); out['maple_wolf'] = m.save()
def lit(c, amp=.12): return lambda x, y, w, h, s: (*shade(hexc(c), 1+(rng.random()-.5)*amp*2), 1)
def stone_boar():
    """Lợn chúa Đồng Lúa Vàng: lưng là mảng vảy đá cuội chồng lên nhau như khiên."""
    m = Model('stone_boar', 256, 128); fur = mat_fur('5a4434', '3a2c22'); dark = mat_fur('40302a'); bone = mat_plain('e6d8b8'); skin = mat_plain('a07060'); st = [mat_stone(c, .1, None, 9) for c in ('b8b2a4', '9c978c', 'cfcabc')]
    m.part('body', (0, 7, 0)).cube(-8, -8, -13, 16, 15, 26, fur).cube(-9, -8.6, -13, 18, 14, 11, dark)
    for i, (x, y, z, w, h, d) in enumerate(((-8, -12, -12, 16, 5, 8), (-9, -11, -5, 18, 5, 8), (-8, -10.6, 2, 16, 5, 7), (-6, -9.6, 8, 12, 4, 6), (-10.5, -8, -11, 4, 8, 9), (6.5, -8, -11, 4, 8, 9), (-10, -7, -2, 3, 6, 9), (7, -7, -2, 3, 6, 9), (-3, -15, -9, 6, 4, 6), (-2.5, -13.6, -1, 5, 3, 6))): m.cube(x, y, z, w, h, d, st[i % 3])
    m.part('head', (0, 6, -13)).cube(-6, -6, -10, 12, 12, 10, mat_face(fur, 'f0c040', ex=2, ey=4)).cube(-4, 0, -15, 8, 6, 5, skin).cube(-6.4, -8, -8, 12.8, 4, 7, st[0]).cube(-6.6, 2, -14, 2, 2, 5, bone).cube(-6.6, -4, -14, 2, 6, 2, bone).cube(4.6, 2, -14, 2, 2, 5, bone).cube(4.6, -4, -14, 2, 6, 2, bone).cube(-8, -9, -4, 3, 4, 2, dark).cube(5, -9, -4, 3, 4, 2, dark)
    for n, x, z in (('leg_fr', -5, -8), ('leg_fl', 5, -8), ('leg_br', -5, 9), ('leg_bl', 5, 9)): m.part(n, (x, 13, z)).cube(-2.6, 0, -2.6, 5, 11, 5, lambda a, b, w, h, s: shade(hexc('1e1612'), 1) if b > 7 and s != 'top' else dark(a, b, w, h, s))
    m.part('tail', (0, 2, 13)).cube(-.8, 0, 0, 1.6, 7, 1.6, dark); out['stone_boar'] = m.save()
def leech():
    """Đỉa Bùn: thân nhiều đốt trườn sát đất, miệng tròn đầy răng."""
    m = Model('leech', 128, 64); c1 = mat_fur('4a3e34', '2e2620', .3); c2 = mat_fur('5c4c3c', '362c24', .3); belly = mat_plain('8a6a54')
    def skin(b):
        def f(x, y, w, h, s): return shade(hexc('a88a68'), .75+rng.random()*.2) if s == 'bottom' else shade(hexc('9a4a3a'), .9+rng.random()*.2) if s in ('left', 'right') and y == h-2 else b(x, y, w, h, s)
        return f
    def mouth(x, y, w, h, s):
        if s != 'front': return skin(c2)(x, y, w, h, s)
        d = ((x-(w-1)/2)**2+(y-(h-1)/2)**2)**.5
        return shade(hexc('2a0f12'), 1) if d < 1.6 else shade(hexc('e0d4b8'), 1) if d < 2.8 and (x+y) % 2 == 0 else shade(hexc('8a3038'), .8+rng.random()*.2) if d < 3.4 else skin(c2)(x, y, w, h, s)
    m.part('head', (0, 19, -5)).cube(-4, -4, -7, 8, 8, 7, mouth).cube(-3, -5, -5, 6, 1.4, 5, skin(c1)); m.part('body', (0, 19, -5)).cube(-4.5, -4, 0, 9, 8.6, 6, skin(c1))
    par = 'body'
    for i, (w, h, d) in enumerate(((9.6, 8, 6), (8.6, 7, 6), (7, 6, 6), (5, 4.6, 6)), 1): m.part(f'seg{i}', (0, .4, 5.4), par).cube(-w/2, -h/2+.3, 0, w, h, d, skin(c2 if i % 2 else c1)).cube(-w/2+1, -h/2-.5, 1.4, w-2, 1, 2.6, mat_plain('6e7a3e', .3)); par = f'seg{i}'
    out['leech'] = m.save()
def toad():
    """Cóc Bùn Cống Ngầm: to bằng cối xay, túi cổ phập phồng chứa bùn nhiễm Héo Mạch."""
    m = Model('mud_toad', 256, 128)
    def wart(c, d):
        b = mat_fur(c, d, .3)
        return lambda x, y, w, h, s: shade(hexc('8a8a52'), .9+rng.random()*.25) if s != 'bottom' and rng.random() < .07 else b(x, y, w, h, s)
    sk = wart('5a5a3a', '42452c'); dk = wart('444a30', '33382a'); pale = mat_plain('b0a878', .15); mud = mat_plain('4a3a2a', .3)
    m.part('body', (0, 13, 2), turn=(-.22, 0, 0)).cube(-13, -10, -9, 26, 17, 22, sk).cube(-11, -13, -5, 22, 4, 15, dk).cube(-10, 3, -10, 20, 5, 18, pale)
    for x, z, k in ((-9, -2, 4), (4, 1, 5), (-3, 6, 4), (7, -5, 3), (-11, 8, 3)): m.cube(x, -14.6, z, k, 3, k, mud)
    m.part('head', (0, 6, -8)).cube(-12, -6, -11, 24, 9, 13, sk).cube(-11, 3, -10.6, 22, 3, 12, pale).cube(-11.6, 2.4, -11.4, 23.2, 1, 12, mat_plain('2c2018')).cube(-3, -3, -11.6, 1.6, 1.6, 1, mat_plain('1c1610')).cube(1.4, -3, -11.6, 1.6, 1.6, 1, mat_plain('1c1610'))
    for sg in (-1, 1): x = -11.6 if sg < 0 else 5.6; m.cube(x, -10, -8, 6, 5, 6, mat_face(dk, 'e0b030', '140e08', ex=1, ey=2))
    m.part('sac', (0, 5, -7), 'head').cube(-8, -2, -4.6, 16, 9, 10, lambda x, y, w, h, s: shade(hexc('9ab0a0'), .85+rng.random()*.2-.15*(y/max(1, h))))
    for sg, n in ((-1, 'leg_fr'), (1, 'leg_fl')): m.part(n, (sg*12, 15, -7), turn=(0, sg*-.3, 0)).cube(-3 if sg > 0 else -4, -3, -3, 7, 9, 7, dk).cube(-4.5, 6, -7, 9, 3, 10, sk)
    for sg, n in ((-1, 'leg_br'), (1, 'leg_bl')): m.part(n, (sg*13, 14, 8)).cube(-3.5 if sg > 0 else -4.5, -7, -9, 8, 11, 17, dk).cube(-5, 7, -12, 10, 3, 15, sk)
    out['mud_toad'] = m.save()
def hawk():
    """Ưng Cánh Sắt: lông cánh cứng như lưỡi dao, đứng cao hơn đầu người."""
    m = Model('iron_hawk', 256, 256); br = mat_fur('5c4632', '3e2f22', .3); pale = mat_fur('c8b494', None, .3); steel = lambda x, y, w, h, s: shade(hexc('9aa4ae'), .72+rng.random()*.2+.3*(x % 4 == 0)-.25*(y % 6 == 5)); dark = mat_plain('3a3e46', .15); beak = mat_plain('d8a838'); claw = mat_plain('22242a')
    m.part('body', (0, 1, 1), turn=(.5, 0, 0)).cube(-7, -9, -6, 14, 19, 13, br).cube(-6, -7, -7.4, 12, 15, 3, pale).cube(-5, 7, -4, 10, 6, 9, br)
    m.part('neck', (0, -8, -4)).cube(-4.5, -8, -4, 9, 11, 9, br).cube(-5.4, -3, -5, 10.8, 5, 10, pale)
    m.part('head', (0, -16, -4)).cube(-4.5, -6, -6, 9, 8, 10, mat_face(br, 'f0c030', '180f08', ex=0, ey=3)).cube(-4.8, -6.6, -6.4, 9.6, 2, 9, dark).cube(-1.8, -3, -10, 3.6, 3.4, 4, beak).cube(-1.2, -1, -11, 2.4, 3.4, 2, beak)
    for i, x in enumerate((-2.4, 0, 2.4)): m.cube(x-.7, -7.4, 2, 1.4, 1.4, 6-i % 2*2, steel)
    for sg, n in ((-1, 'wing_r'), (1, 'wing_l')):
        b = lambda x, w: x if sg > 0 else -x-w
        m.part(n, (sg*7, -7, -1), turn=(.25, 0, sg*-.12)).cube(b(0, 4), -2, -5, 4, 12, 12, br)
        for i in range(6): m.cube(b(1+i*.25, 2.2), 6+i*1.3, -6+i*2.8, 2.2, 15-i*.6, 2.6, steel)
        m.cube(b(.4, 3.4), 3, -5.4, 3.4, 5, 13, dark)
    m.part('tail', (0, 11, 6), turn=(.9, 0, 0))
    for i, x in enumerate((-5, -2.5, 0, 2.5, 5)): m.cube(x-1.2, 0, abs(i-2)*.3, 2.4, 13-abs(i-2)*1.4, 1.2, steel)
    for sg, n in ((-1, 'leg_fr'), (1, 'leg_fl')): m.part(n, (sg*3.6, 11, 1)).cube(-2.4, -2, -2.4, 4.8, 7, 4.8, br).cube(-1.1, 5, -1.1, 2.2, 7, 2.2, beak); [m.cube(x-.7, 11.4, -5.6 if x or 1 else 0, 1.4, 1.6, 5.6, claw) for x in (-2, 0, 2)]; m.cube(-.7, 11.4, 1, 1.4, 1.6, 3, claw)
    out['iron_hawk'] = m.save()
def guardian(k=2.9):
    """Thạch Vệ Bạch Thành: đá trắng cao gần bốn trượng, mặt không mắt, chỉ một khe nứt dọc rực vàng; ngực che lõi bằng hai tấm giáp mở ra ở giai đoạn cuối."""
    m = Model('guardian', 512, 512); s = k; st = mat_stone('dcd8ce', .05, None, 8); dk = mat_stone('8c8880', .08, None, 7); black = mat_stone('3a3a42', 0, None, 9); gold = mat_plain('c8a24c'); core = lit('ffd76a')
    def slit(x, y, w, h, sd):
        if sd == 'front' and abs(x-(w-1)/2+(1 if y % 5 == 2 else 0)) < 1.1 and h*.12 < y < h*.92: return (*shade(hexc('ffdf80'), .92+rng.random()*.16), 1)
        if sd == 'front' and abs(x-(w-1)/2) < 2.6: return shade(hexc('6a5a34'), .8+rng.random()*.2)
        return st(x, y, w, h, sd)
    def rune(x, y, w, h, sd):       # dòng chữ cổ chạy ngang vai
        if sd in ('front', 'left', 'right', 'back') and h*.35 < y < h*.7 and (x*5+y*3) % 7 in (0, 1, 3) and x % 4 != 3: return (*shade(hexc('e8c060'), .8), 1)
        return st(x, y, w, h, sd)
    hip = 24-11*s
    m.part('body', (0, hip, 0)).cube(-7*s, -14*s, -3*s, 14*s, 10*s, 8*s, st).cube(-5*s, -4*s, -3*s, 10*s, 5*s, 7*s, dk).cube(-6*s, -2*s, -3.6*s, 12*s, 2*s, 8*s, gold).cube(-4*s, -13*s, -3.4*s, 8*s, 8*s, 1*s, black)
    m.part('core', (0, -9*s, -3.6*s), 'body').cube(-1.7*s, -1.7*s, -.6*s, 3.4*s, 3.4*s, 1.6*s, core)
    m.part('plate_r', (-4.6*s, -9*s, -3.2*s), 'body').cube(0, -4.4*s, -1.5*s, 4.6*s, 8.8*s, 1.4*s, st).cube(.6*s, -3.6*s, -1.8*s, 1*s, 7.2*s, .5*s, gold); m.part('plate_l', (4.6*s, -9*s, -3.2*s), 'body').cube(-4.6*s, -4.4*s, -1.5*s, 4.6*s, 8.8*s, 1.4*s, st).cube(-1.6*s, -3.6*s, -1.8*s, 1*s, 7.2*s, .5*s, gold)
    m.part('head', (0, -14*s, -1*s), 'body').cube(-3.2*s, -7*s, -3.8*s, 6.4*s, 7*s, 6.6*s, slit).cube(-3.8*s, -7.8*s, -4.2*s, 7.6*s, 1.4*s, 7.6*s, dk)
    for x in (-3.6, -1, 1.8): m.cube(x*s, -9.8*s, -3.6*s, 1.8*s, 2.4*s, 1.8*s, st)
    m.part('back', (0, -12*s, 4.6*s), 'body').cube(-5*s, -4*s, 0, 3*s, 11*s, 2*s, dk).cube(2*s, -4*s, 0, 3*s, 11*s, 2*s, dk).cube(-1.5*s, -7*s, 0, 3*s, 14*s, 2*s, st).cube(-.5*s, -6*s, 1.7*s, 1*s, 11*s, .5*s, core)
    for sg, nm in ((-1, 'arm_r'), (1, 'arm_l')):
        m.part(nm, (sg*8*s, -12*s, 0), 'body'); b = lambda x, w: x*s if sg > 0 else (-x-w)*s
        m.cube(b(-1, 5), -2.5*s, -3*s, 5*s, 6*s, 6*s, st).cube(b(-.5, 4), 3.5*s, -2*s, 4*s, 6*s, 4*s, dk).cube(b(-1.4, 5.8), 9*s, -3.4*s, 5.8*s, 8*s, 6.8*s, st).cube(b(-1.8, 6.6), -4.2*s, -3.8*s, 6.6*s, 2.6*s, 7.6*s, rune).cube(b(-1.6, 6.2), 15*s, -3.6*s, 6.2*s, 1*s, 7.2*s, gold)
    for sg, nm in ((-1, 'leg_fr'), (1, 'leg_fl')): m.part(nm, (sg*3.4*s, hip, 0)).cube(-2.4*s, 0, -2.6*s, 4.8*s, 6*s, 5.2*s, dk).cube(-2.8*s, 3.2*s, -3.6*s, 5.6*s, 3.4*s, 2*s, st).cube(-3*s, 5.6*s, -3.6*s, 6*s, 5.4*s, 7*s, st)
    out['guardian'] = m.save()
if __name__ == '__main__':
    wolf(); g = np.zeros((64, 64, 4), np.uint8)       # lớp sáng của bờm và đuôi Ngựa Đèn, theo cách trải ảnh của ngựa gốc
    for u0, v0, u1, v1 in ((56, 36, 64, 54), (42, 36, 56, 54)):
        for v in range(v0, v1):
            for u in range(u0, u1): k = .45+.5*rng.random()*(1-.35*(v-v0)/(v1-v0)); g[v, u] = (int(255*k), int(186*k), int(82*k), 255)
    Image.fromarray(g).save(A+'/textures/entity/lantern_horse_glow.png')
    boar(); stag(); crawler('crawler', 1, '5a6a3a', 'c8b078', 'e8503a'); crawler('broodmother', 2, '4a3a4a', 'b89a8a', 'f0d040', 256, 256, True)
    golem('servitor', 1, 'a8a49c', '6fe0d8', .12); guardian(); stone_boar(); leech(); toad(); hawk(); stag('sick_stag', True)
    json.dump(out, open(A+'/models.json', 'w'), separators=(',', ':'))

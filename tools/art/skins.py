"""Vẽ skin 64x64 cho NPC và quái dạng người. Toàn bộ do mã này vẽ, không lấy từ nguồn nào."""
import os, tempfile, zlib, struct, colorsys
import numpy as np
from PIL import Image
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/vaeloria/textures/entity/npc'); os.makedirs(OUT, exist_ok=True)
P = dict(head=(0, 0, 8, 8, 8), body=(16, 16, 8, 12, 4), rarm=(40, 16, 4, 12, 4), larm=(32, 48, 4, 12, 4), rleg=(0, 16, 4, 12, 4), lleg=(16, 48, 4, 12, 4),
         hat=(32, 0, 8, 8, 8), jacket=(16, 32, 8, 12, 4), rsleeve=(40, 32, 4, 12, 4), lsleeve=(48, 48, 4, 12, 4), rpant=(0, 32, 4, 12, 4), lpant=(0, 48, 4, 12, 4))
def hexc(c): return tuple(int(c[i:i+2], 16) for i in (0, 2, 4))
def shade(c, f):
    """f<1 tối và ngả lạnh, f>1 sáng và ngả ấm, để màu không bị xám."""
    r, g, b = [v/255 for v in c]; hh, s, v = colorsys.rgb_to_hsv(r, g, b); d = f-1
    hh = (hh + (-.02 if d > 0 else .03)*abs(d)) % 1; s = min(1, max(0, s*(1-.35*d))); v = min(1, max(0, v*f)); return tuple(int(255*q) for q in colorsys.hsv_to_rgb(hh, s, v))
class Skin:
    def __init__(s, name): s.a = np.zeros((64, 64, 4), np.uint8); s.seed = zlib.crc32(name.encode()); s.name = name
    def rnd(s, x, y, k=0): return zlib.crc32(struct.pack('<iiii', x, y, k, s.seed & 0xffff))/2**32
    def org(s, part, side):
        u, v, w, hh, d = P[part]
        return dict(top=(u+d, v, w, d), bottom=(u+d+w, v, w, d), right=(u, v+d, d, hh), front=(u+d, v+d, w, hh), left=(u+d+w, v+d, d, hh), back=(u+2*d+w, v+d, w, hh))[side]
    def px(s, part, side, x, y, c, f=1.):
        u, v, w, hh = s.org(part, side)
        if 0 <= x < w and 0 <= y < hh: s.a[v+y, u+x] = (*shade(hexc(c) if isinstance(c, str) else c, f), 255)
    def clear(s, part, side, x, y): u, v, w, hh = s.org(part, side); s.a[v+y, u+x] = 0
    def fill(s, part, c, y0=0, y1=99, sides=('top', 'bottom', 'right', 'front', 'left', 'back'), amp=.10, grad=.16, folds=0, x0=0, x1=99):
        for sd in sides:
            u, v, w, hh = s.org(part, sd)
            for y in range(hh):
                for x in range(w):
                    if sd in ('top', 'bottom') and (y0 > 0 and sd == 'top' or y1 < 12 and sd == 'bottom' and part != 'head' and part != 'hat'): continue
                    if sd not in ('top', 'bottom') and not (y0 <= y <= y1): continue
                    if not x0 <= x <= x1: continue
                    f = 1 + (s.rnd(u+x, v+y)-.5)*amp*2 - grad*(y/hh-.35)
                    if sd in ('right', 'left'): f -= .07
                    if sd == 'back': f -= .05
                    if sd == 'top': f += .08
                    if sd == 'bottom': f -= .2
                    if x in (0, w-1) and sd in ('front', 'back'): f -= .06
                    if folds and sd not in ('top', 'bottom') and s.rnd(u+x, 7, 3) < folds: f -= .12
                    s.a[v+y, u+x] = (*shade(hexc(c), f), 255)
    def band(s, part, y, c, f=1., sides=('right', 'front', 'left', 'back')):
        for sd in sides:
            for x in range(s.org(part, sd)[2]): s.px(part, sd, x, y, c, f+(s.rnd(x, y, 5)-.5)*.1)
    def save(s): Image.fromarray(s.a).save(f'{OUT}/{s.name}.png')
SKIN = dict(pale='e8bc98', fair='dda47c', tan='c58a5e', olive='b07a4e', brown='8c5a3a', dark='6a4230', ash='a9a39a', dead='7c8a72')

def face(s, tone, eye='4a6a8a', brow='4a3020', beard=None, old=False, female=False, stern=False, asleep=False, scar=False):
    t = SKIN.get(tone, tone); s.fill('head', t, amp=.045, grad=.12)
    F = lambda x, y, c, f=1.: s.px('head', 'front', x, y, c, f)
    for x in (1, 6): F(x, 5, t, 1.0 if not female else 1.06)
    for ex, out in ((1, 0), (5, 1)):
        if asleep: F(ex, 4, t, .62); F(ex+1, 4, t, .62); continue
        F(ex if not out else ex+1, 4, 'f2efe8'); F(ex+1 if not out else ex, 4, eye); F(ex, 3, brow if not female else t, .95); F(ex+1, 3, brow, 1.05)
        if stern: F(ex+1 if not out else ex, 3, brow, .7)
        if female: F(ex if not out else ex+1, 3, brow, .7)
        F(ex, 5, t, .9 if old else .97)
    F(3, 5, t, .9); F(4, 5, t, .86); F(3, 4, t, 1.05); F(4, 4, t, 1.02)
    for x in (3, 4): F(x, 6, 'b0645a' if female else t, 1. if female else .72)
    if not female: F(2, 6, t, .88); F(5, 6, t, .88)
    if old: F(0, 5, t, .8); F(7, 5, t, .8); F(2, 5, t, .85)
    if scar: [F(6, y, 'c87868', 1.1) for y in (2, 3, 5, 6)]
    for sd, x in (('right', 4), ('left', 3)): s.px('head', sd, x, 4, t, .85); s.px('head', sd, x, 5, t, .78)
def hair(s, c, style='short', layer=True):
    """short, long, bun, bald, messy, ponytail, bob, braid"""
    if style == 'bald':
        for sd in ('right', 'left', 'back'): 
            for y in (3, 4, 5):
                for x in range(8):
                    if sd == 'back' or (x < 5 if sd == 'right' else x > 2): s.px('head', sd, x, y, c, 1+(s.rnd(x, y, 1)-.5)*.3)
        return
    H = lambda part, sd, x, y, f=0: s.px(part, sd, x, y, c, 1+(s.rnd(x*3+y//2, x, 2)-.5)*.34-(.02*y)+f)
    low = dict(short=4, messy=5, long=8, bob=7, bun=5, ponytail=5, braid=6)[style]
    for part in (('head', 'hat') if layer else ('head',)):
        top = part == 'hat'
        for y in range(8):
            for x in range(8): H(part, 'top', x, y, .1 if (x+y) % 3 else .2)
        for y in range(8):
            for x in range(8):
                if y < low+(1 if s.rnd(x, 1, 9) < .5 else 0) or style in ('long',): H(part, 'back', x, y)
                for sd in ('right', 'left'):
                    front = x if sd == 'left' else 7-x      # 0 là sát mặt
                    lim = (2 if front == 0 else 3 if front == 1 else 4 if front < 4 else low) if style not in ('long', 'bob', 'braid') else (3 if front == 0 else low if front > 0 else 5)
                    if y < lim+(0 if not top else -(s.rnd(x, 2, 8) < .4)): H(part, sd, x, y)
        fringe = dict(short=[2, 2, 1, 1, 1, 1, 1, 2], messy=[3, 2, 2, 1, 2, 1, 2, 3], long=[4, 3, 2, 1, 1, 2, 3, 4], bob=[4, 2, 2, 2, 2, 2, 2, 4], bun=[3, 2, 1, 1, 1, 1, 2, 3], ponytail=[3, 2, 2, 1, 1, 1, 1, 3], braid=[4, 3, 2, 2, 1, 1, 2, 3])[style]
        for x in range(8):
            for y in range(fringe[x]-(1 if top and s.rnd(x, 3, 7) < .3 else 0)): H(part, 'front', x, y, -.04*y)
    if style in ('long', 'braid', 'ponytail'):
        for y in range(6 if style != 'braid' else 9):
            for x in (range(1, 7) if style == 'long' else (3, 4)): H('jacket', 'back', x, y, -.06*(y % 2))
    if style == 'braid':
        for y in range(7): H('jacket', 'front', 1, y, -.12*(y % 2))
    if style == 'long':
        for y in range(4):
            for x in (0, 7): H('jacket', 'front', x, y)
def beard(s, c, size=2):
    f = lambda x, y, q=0: s.px('hat' if size > 1 else 'head', 'front', x, y, c, 1+(s.rnd(x, y, 6)-.5)*.3+q)
    for x in range(8):
        for y in range(5, 8):
            if (y == 5 and x in (0, 7)) or (y == 6 and x not in (3, 4)) or y == 7: f(x, y); s.px('head', 'front', x, y, c, .9)
    for x in (2, 5): f(x, 5); 
    s.px('head', 'front', 3, 6, c, .6); s.px('head', 'front', 4, 6, c, .6)
    for sd in ('right', 'left'):
        for x in range(8):
            front = x if sd == 'left' else 7-x
            if front < 3:
                for y in range(5+front//2, 8): s.px('head', sd, x, y, c, .95)
    if size > 1:
        for x in range(8): s.px('hat', 'bottom', x, 7, c, .8); s.px('hat', 'bottom', x, 6, c, .75)
        for y in range(0, size):
            for x in range(1+y//2, 7-y//2): s.px('jacket', 'front', x, y, c, 1+(s.rnd(x, y, 6)-.5)*.3-.05*y)
def outfit(s, tone, shirt='8a7a5a', pants='4a4038', boots='3a2a20', sleeves=11, belt='3a2a1c', buckle='b89a50', apron=None, vest=None, collar=None, robe=None, trim=None, gloves=None, stripes=None, armor=None, cloak=None, scarf=None, patch=False, skirt=None, bandage=None):
    t = SKIN.get(tone, tone)
    for a in ('rarm', 'larm'): s.fill(a, t, amp=.045, grad=.1); s.fill(a, shirt, 0, sleeves, sides=('top', 'right', 'front', 'left', 'back'), folds=.18)
    if sleeves < 11:
        for a in ('rarm', 'larm'): s.band(a, sleeves, shirt, .78)
    s.fill('body', shirt, folds=.2)
    for l in ('rleg', 'lleg'): s.fill(l, pants, folds=.2); s.fill(l, boots, 8, 11, amp=.08); s.band(l, 8, boots, 1.2); s.fill(l, boots, 0, 12, ('bottom',))
    for l in ('rpant', 'lpant'): s.band(l, 8, boots, 1.25)
    for x in (3, 4): s.px('body', 'front', x, 0, t, .92)
    if collar:
        for x in range(8): s.px('jacket', 'front', x, 0, collar, 1.05) if x not in (3, 4) else s.px('body', 'front', x, 1, collar, .8)
        s.band('jacket', 0, collar, .95, ('right', 'left', 'back'))
    if stripes:
        for y in range(2, 11, 3): s.band('body', y, stripes); [s.band(a, y, stripes) for a in ('rarm', 'larm') if y < sleeves]
    if vest:
        s.fill('jacket', vest, 0, 9, ('front', 'back', 'left', 'right'), amp=.08, folds=.15)
        for y in range(0, 10):
            for x in (3, 4): s.clear('jacket', 'front', x, y)
            s.px('jacket', 'front', 2, y, vest, .75); s.px('jacket', 'front', 5, y, vest, .75)
        for y in (3, 6): s.px('jacket', 'front', 2, y, buckle)
    if belt: s.band('body', 9, belt); s.band('jacket', 9, belt, 1.05); s.px('jacket', 'front', 3, 9, buckle, 1.1); s.px('jacket', 'front', 4, 9, buckle, .9); s.px('jacket', 'front', 6, 10, belt, .9); s.px('jacket', 'front', 6, 9, belt, 1.3)
    if apron:
        for y in range(3, 12):
            for x in range(1, 7): s.px('jacket', 'front', x, y, apron, 1+(s.rnd(x, y, 4)-.5)*.16-(.2 if x in (1, 6) else 0)-.012*y)
        for y in range(0, 3): s.px('jacket', 'front', 1, y, apron, .8); s.px('jacket', 'front', 6, y, apron, .8)
        s.band('jacket', 8, apron, .72); 
        for l, xs in (('rpant', (1, 2, 3)), ('lpant', (0, 1, 2))):
            for x in xs:
                for y in range(0, 5): s.px(l, 'front', x, y, apron, .96-(.2 if y == 4 else 0)+(s.rnd(x, y, 4)-.5)*.14)
        for x, y in ((2, 5), (4, 10), (5, 6)): s.px('jacket', 'front', x, y, apron, .62)
    if robe or skirt:
        c = robe or skirt
        if robe:
            s.fill('jacket', robe, amp=.07, folds=.25, sides=('front', 'back', 'left', 'right'))
            for a in ('rsleeve', 'lsleeve'): s.fill(a, robe, 0, 10, ('top', 'front', 'back', 'left', 'right'), folds=.2)
        for l in ('rpant', 'lpant'): s.fill(l, c, 0, 10 if robe else 8, ('front', 'back', 'left', 'right'), amp=.07, folds=.3)
        if trim:
            for l in ('rpant', 'lpant'): s.band(l, 10 if robe else 8, trim)
            if robe:
                for a in ('rsleeve', 'lsleeve'): s.band(a, 10, trim)
                for y in range(12): s.px('jacket', 'front', 3, y, trim, .95); s.px('jacket', 'front', 4, y, trim, 1.1)
                for y in range(11): s.px('rpant', 'front', 3, y, trim, .95); s.px('lpant', 'front', 0, y, trim, 1.1)
        if belt and robe: s.band('jacket', 8, belt); s.px('jacket', 'front', 4, 8, buckle)
    if gloves:
        for a in ('rarm', 'larm'): s.fill(a, gloves, 9, 11, amp=.08); s.fill(a, gloves, 0, 12, ('bottom',))
        for a in ('rsleeve', 'lsleeve'): s.band(a, 9, gloves, 1.2)
    if armor:
        m, dk = armor, .62
        s.fill('jacket', m, 0, 8, ('front', 'back', 'left', 'right'), amp=.05, grad=.3)
        for x in range(8):
            s.px('jacket', 'front', x, 8, m, dk); s.px('jacket', 'back', x, 8, m, dk); s.px('jacket', 'front', x, 0, m, 1.25)
        for y in range(1, 8): s.px('jacket', 'front', 3, y, m, 1.22); s.px('jacket', 'front', 4, y, m, .8)
        for x, y in ((1, 2), (6, 2), (1, 6), (6, 6)): s.px('jacket', 'front', x, y, buckle or 'c8a850')
        for a in ('rsleeve', 'lsleeve'):
            s.fill(a, m, 0, 3, ('top', 'front', 'back', 'left', 'right'), amp=.05); s.band(a, 3, m, dk); s.band(a, 1, m, 1.2); s.fill(a, m, 7, 10, ('front', 'back', 'left', 'right'), amp=.05); s.band(a, 7, m, 1.2)
        for l in ('rpant', 'lpant'): s.fill(l, m, 5, 9, ('front', 'left', 'right'), amp=.05); s.band(l, 5, m, 1.25, ('front',)); s.band(l, 9, m, dk, ('front',))
    if cloak:
        s.fill('jacket', cloak, sides=('back',), folds=.3); [s.px('jacket', 'front', x, 0, cloak, .95) for x in range(8)]; [s.px('jacket', sd, x, y, cloak, .85) for sd in ('left', 'right') for x in range(4) for y in range(2)]
        for l in ('rpant', 'lpant'): s.fill(l, cloak, 0, 8, ('back',), folds=.3)
        s.px('jacket', 'front', 3, 1, buckle)
        if trim: s.band('rpant', 8, trim, 1, ('back',)); s.band('lpant', 8, trim, 1, ('back',))
    if scarf:
        s.band('jacket', 0, scarf); s.band('jacket', 1, scarf, .82); [s.px('jacket', 'front', 2, y, scarf, .95-.04*y) for y in range(2, 6)]
    if patch: [s.px('body', 'front', x, y, shirt, .6) for x, y in ((5, 5), (6, 5), (5, 6))]; [s.px('rleg', 'front', x, y, pants, 1.35) for x, y in ((1, 4), (2, 4), (1, 5), (2, 5))]
def hat(s, kind, c, band='2a2018'):
    H = lambda sd, x, y, f=1.: s.px('hat', sd, x, y, c, f+(s.rnd(x, y, 11)-.5)*.14)
    if kind in ('cap', 'hood', 'straw', 'helm', 'chef', 'kerchief', 'bandana'):
        for y in range(8):
            for x in range(8): H('top', x, y, 1.1 if kind != 'straw' else 1.05+.1*((x+y) % 2))
        d = dict(cap=2, hood=8, straw=2, helm=5, chef=3, kerchief=4, bandana=2)[kind]
        for sd in ('right', 'left', 'back', 'front'):
            for y in range(8):
                for x in range(8):
                    if sd == 'front':
                        on = y < d if kind in ('cap', 'straw', 'chef', 'bandana') else (y < 2 or (x in (0, 7) and (kind == 'hood' or y < 6))) if kind in ('hood', 'kerchief') else (y < 3 or x in (0, 7) and y < 7 or x in (3, 4) and y < 6)
                    else:
                        fr = x if sd == 'left' else 7-x if sd == 'right' else 9; on = y < d if kind not in ('kerchief',) else y < (3 if fr < 3 else 7)
                    if on: H(sd, x, y, 1-.03*y+(.12*((x+y) % 2) if kind == 'straw' else 0))
        if kind in ('cap', 'straw'): [s.px('hat', sd, x, 2 if kind == 'straw' else 1, band) for sd in ('right', 'left', 'back', 'front') for x in range(8)]
        if kind == 'helm': [s.px('hat', 'front', x, 2, c, .6) for x in range(1, 7) if x not in (3, 4)]; [s.px('hat', 'top', x, y, c, 1.3) for x in (3, 4) for y in range(8)]
        if kind == 'hood': [s.px('hat', 'front', x, 1, c, .6) for x in range(1, 7)]
    if kind == 'circlet': [s.px('hat', sd, x, 2, c, 1.1) for sd in ('right', 'left', 'back', 'front') for x in range(8)]; s.px('hat', 'front', 3, 2, band); s.px('hat', 'front', 4, 2, band)
    if kind == 'glasses':
        for x in (0, 3, 4, 7): s.px('hat', 'front', x, 4, c)
        for x in (1, 2, 5, 6): s.px('hat', 'front', x, 5, c, .9)
    if kind == 'mask': [H('front', x, y, 1-.05*y) for x in range(8) for y in (5, 6, 7)]; [H(sd, x, y) for sd in ('left', 'right') for x in range(8) for y in (5, 6, 7) if (x < 5 if sd == 'left' else x > 2)]

def make(name, tone='fair', eye='4a6a8a', hc='4a3020', hs='short', bd=0, hats=(), f={}, **o):
    s = Skin(name); face(s, tone, eye, hc, **f); hair(s, hc, hs)
    if bd: beard(s, hc, bd)
    outfit(s, tone, **o)
    for k in hats: hat(s, *k)
    s.save()
if __name__ == '__main__':
    make('garrick', 'tan', '5a4a30', '5a3a24', 'bald', 4, f=dict(stern=True, old=True), shirt='a8987a', sleeves=5, pants='3e3a38', apron='6a4a32', gloves='4a3424', boots='2e2420')
    make('lyra', 'fair', '3f8a78', 'a8502c', 'braid', f=dict(female=True), shirt='e4dcc4', vest='2f6a62', pants='5a4a3a', scarf='c89a3c', boots='4a3020', hats=(('glasses', 'b89a50'),))
    make('cassian', 'pale', '8a7ad0', 'c8c4cc', 'long', 2, f=dict(old=True, stern=True), shirt='4a4650', robe='5c5864', trim='b8a8e0', belt='2e2a38', buckle='c8b8f0', boots='2a2630')
    make('vaelen', 'fair', '6a7a9a', '2e2a2c', 'short', 1, f=dict(stern=True, scar=True), shirt='3a3e4c', pants='2e303a', armor='b8bcc4', cloak='5a5664', trim='8a80b0', gloves='34303a', boots='26242c')
    make('bram', 'tan', '4a3a28', 'b8b0a4', 'messy', 4, f=dict(old=True), shirt='8a7450', vest='5a4430', pants='4a3c30', scarf='8a4a30', sleeves=7, belt='2e2018', boots='33261c', gloves='4a3a28')
    make('maren', 'fair', '4a6a7a', 'dcd8d0', 'bun', f=dict(female=True, old=True), shirt='4a4a6a', robe='54507a', trim='c8a85a', belt='c8a85a', scarf='d8d0bc')
    make('hilda', 'fair', '5a4030', 'b8602c', 'bun', f=dict(female=True), shirt='d8c49a', apron='f0e8d8', skirt='8a4a34', trim='5a2a20', sleeves=6, hats=(('kerchief', 'c8963c'),))
    make('orin', 'tan', '4a5a3a', '4a2e1c', 'short', 4, shirt='9a3a2c', stripes='4a2420', pants='4a4238', gloves='5a4430', belt='2a1e16', boots='2e241c', sleeves=8)
    make('elara', 'olive', '4a7a5a', '3a2a22', 'braid', f=dict(female=True), shirt='6a8a6a', apron='dcd8bc', skirt='3e5a48', trim='c8c890', sleeves=8, belt='4a3a24', hats=(('glasses', 'b89a50'),))
    make('tomas', 'fair', '5a6a7a', '9a7a4a', 'short', 2, shirt='e8e0cc', pants='6a5a44', vest='9a8a68', hats=(('cap', 'e0d8bc'),), patch=True)
    make('milo', 'fair', '5a6a7a', 'c89a50', 'messy', shirt='5a8aa8', stripes='3a6a88', pants='5a4a3a', sleeves=6); make('mina', 'fair', '5a6a7a', 'd0a458', 'braid', f=dict(female=True), shirt='d86a4a', skirt='a84a3a', trim='f0d0a0', sleeves=5)
    make('kaito', 'tan', '3a2e24', '1e1a1a', 'ponytail', 2, shirt='3a5a7a', stripes='2e4a66', pants='4a4440', belt='c8c0a8', hats=(('straw', 'c8b070', '3a5a7a'),), sleeves=7, boots='4a3a28')
    make('fenn', 'brown', '6a8a3a', '3a2018', 'long', f=dict(), shirt='e0d4b0', vest='6a2e5a', pants='3a3448', cloak='3e6a5a', trim='e0b850', boots='3a2418')
    make('lin', 'olive', '3a2a20', '1a1618', 'bun', f=dict(female=True), shirt='c88a3a', robe='2e6a68', trim='e8c060', belt='a83a2a', buckle='f0d070', gloves='5a4030')
    # dân chưa có tên trong sách lore: chỉ gọi theo nghề
    make('dan_banh', 'fair', '5a4030', 'c8b090', 'bun', f=dict(female=True), shirt='c87a5a', apron='f0e8d8', skirt='7a4a3c', trim='5a342a', sleeves=6, hats=(('kerchief', 'e8dcc8'),)); make('dan_det', 'pale', '6a5a8a', '8a3a2a', 'bob', f=dict(female=True), shirt='d8c8d8', vest='6a4a7a', skirt='5a3e68', trim='d8b8e0')
    make('dan_ong', 'fair', '4a6a8a', 'd8b060', 'short', 1, shirt='f0e0a0', pants='8a7a4a', apron='e8c860', hats=(('straw', 'e0c878', 'a8783a'),)); make('dan_san', 'brown', '6a8a3a', '1e1614', 'ponytail', shirt='5a6a42', pants='4a3a28', cloak='3e4e30', gloves='4a3422', belt='2e2014')
    make('dan_da', 'olive', '5a5a5a', '6a625a', 'bald', 3, shirt='8a8478', pants='4a4640', apron='6a5a48', gloves='5a4a3a', sleeves=6); make('dan_ruong', 'tan', '4a5a3a', '6a4a2c', 'short', 2, shirt='b8a070', pants='5a4a34', sleeves=6, patch=True, hats=(('straw', 'd8b860', '8a4a30'),))
    make('dan_ba', 'fair', '5a6a7a', 'e0dcd4', 'bun', f=dict(female=True, old=True), shirt='6a7a5a', skirt='4a4a3e', apron='d8ccb0', trim='c8b890'); make('dan_cu', 'tan', '5a4a3a', 'd8d4cc', 'bald', 4, f=dict(old=True), shirt='7a6a54', vest='4a3e30', pants='4a4440')
    make('dan_co', 'olive', '3a2a20', '2a1a14', 'ponytail', f=dict(female=True), shirt='6a9a9a', skirt='3a5a62', trim='d8e0d0', sleeves=6); make('dan_anh', 'brown', '4a3a28', '2a1a12', 'messy', shirt='a8583a', pants='4a4a5a', belt='2e2018', sleeves=5)
    make('dan_nho_a', 'tan', '3a4a2a', '3a2414', 'messy', shirt='7a9a4a', pants='5a4632', sleeves=6); make('dan_nho_b', 'pale', '4a7aa0', 'b0642c', 'bob', f=dict(female=True), shirt='e0c060', skirt='8a6aa0', sleeves=5)
    # người ở các địa danh ngoài làng
    make('cuu_binh', 'fair', '6a6a5a', '6a5a48', 'short', 2, f=dict(stern=True, scar=True), shirt='b8b4a8', vest='5a5248', pants='4a4a50', cloak='6a6e78', belt='3a2e24', gloves='4a3c30', boots='2e2822')
    make('linh_a', 'tan', '5a4a30', '3a2a1c', 'messy', 1, shirt='c4bfb0', stripes='a8a498', pants='4a4a50', belt='3a2e24', sleeves=7, boots='2e2822'); make('linh_b', 'brown', '3a2a20', '1e1614', 'bald', 3, shirt='a8a090', apron='6a5a48', pants='4e4a48', sleeves=5)
    make('linh_c', 'pale', '5a7a8a', '8a3a2a', 'short', 0, shirt='b0aa9c', vest='6a5e50', pants='54504e', belt='3a2e24', patch=True)
    make('harek', 'tan', '5a7a8a', 'c8c4bc', 'bald', 4, f=dict(old=True), shirt='7a8a88', robe='5e6a62', trim='b87a4a', belt='b87a4a', buckle='d89a5a', gloves='4a4034', boots='3a3a38')
    make('tho_da_a', 'olive', '4a4a3a', '4a3a2a', 'short', 3, shirt='d8d4c8', apron='8a7a64', pants='6a665e', gloves='8a7a5a', sleeves=6, hats=(('kerchief', 'c8c4b8'),)); make('tho_da_b', 'brown', '3a2a20', '2a1e18', 'bun', f=dict(female=True), shirt='c8bca4', vest='6a5e50', pants='5a564e', gloves='8a7a5a', sleeves=7, hats=(('bandana', 'a85a3a'),))
    make('joss', 'olive', '4a5a3a', '3a2a1c', 'short', 1, shirt='b8a070', stripes='8a7448', pants='4a4a5a', hats=(('straw', 'd8b860', '8a4a30'),), patch=True, sleeves=7)
    make('marn', 'fair', '6a5a8a', '8a3a2a', 'bob', f=dict(female=True), shirt='d8c8d8', vest='6a4a7a', skirt='5a3e68', trim='d8b8e0')
    make('dell', 'tan', '3a6a8a', '8a8478', 'short', 3, f=dict(old=True), shirt='5a7a8a', pants='3a4a54', hats=(('cap', '3a5a6a'),), scarf='d8c890', boots='2a3a40')
    make('corin', 'brown', '6a8a3a', '1e1614', 'ponytail', shirt='5a6a42', pants='4a3a28', cloak='3e4e30', gloves='4a3422', belt='2e2014'); make('ivo', 'fair', '4a6a8a', 'd8b060', 'short', 1, shirt='f0e0a0', pants='8a7a4a', apron='e8c860', hats=(('straw', 'e0c878', '4a4a4a'),))
    make('perrin', 'pale', '4a6a8a', '7a5a3a', 'short', f=dict(), shirt='c8ccd4', armor='c4ccd4', pants='4a5a7a', cloak='4a6a9a', trim='e0d8a0', hats=(('helm', 'c4ccd4'),))
    make('villager_a', 'fair', '4a5a3a', '6a4a2c', 'short', 1, shirt='9a8a6a', vest='5a4a34', pants='4a4038'); make('villager_b', 'tan', '4a3a28', '3a2418', 'bun', f=dict(female=True), shirt='a86a4a', skirt='6a4a3a', apron='e0d4bc', trim='4a3024')
    make('deserter', 'fair', '5a4a3a', '3a2c20', 'messy', 1, f=dict(stern=True, scar=True), shirt='5a4a44', armor='7a7874', pants='3e3830', cloak='6a3430', gloves='2e2620', hats=(('mask', '6a3430'),), patch=True)
    make('deserter_archer', 'olive', '5a4a3a', '2a1e16', 'short', f=dict(stern=True), shirt='6a5a3e', pants='3e3830', cloak='4a4a34', gloves='3a2c1e', hats=(('hood', '4a4a34'),))
    make('cultist', 'pale', '9ab0c8', '2a2630', 'short', f=dict(stern=True), shirt='6a6862', robe='7a7770', trim='5e5b55', belt='3e3a34', buckle='8a8880', hats=(('hood', '726f68'), ('mask', '4a4844')))
    make('soren', 'pale', '5a6a7a', 'a8a29a', 'messy', 2, f=dict(old=True), shirt='d8ceb4', vest='5a5e4a', pants='4a4438', cloak='4e5a52', trim='8a7a56', belt='3a2c20', gloves='2e2a28', boots='3a2c20', hats=(('glasses', 'b89a50'),))
    make('kaelen', 'tan', '6a8a5a', '4a3020', 'messy', 1, f=dict(scar=True), shirt='6a5238', vest='8a6a42', pants='4a3c2e', cloak='7a6a52', trim='b8c0c0', gloves='3a2c1e', belt='a8562e', boots='33261c', patch=True)
    make('sinh_vien', 'pale', '5a6a8a', '3a2a20', 'messy', 0, shirt='e4dcd0', robe='4e5a72', trim='c8c0a8', belt='2e3242', hats=(('glasses', 'b89a50'),)); make('reweaver', 'pale', 'b8a0e8', '1e1a28', 'short', f=dict(stern=True), shirt='3a3048', robe='43365e', trim='e0c878', belt='e0c878', buckle='b8a8f0', hats=(('hood', '3a2c56'),))
    HERE = os.path.dirname(os.path.abspath(__file__)); exec(open(HERE+'/../story/townsfolk.py').read())
    for k, v in FOLK.items():
        if v[11] is None: continue
        _, _, _, _, tone, eye, hc, hs, bd, fem, old = v[:11]; o_ = dict(O[v[11]]); o_.setdefault('boots', '3a2a20'); make(k, tone, eye, hc, hs, bd, f=dict(female=bool(fem), old=bool(old)), **o_)
    im = Image.new('RGBA', (64*8, 64*3)); 
    for i, n in enumerate(sorted(os.listdir(OUT))[:24]): im.paste(Image.open(f'{OUT}/{n}'), (i % 8*64, i//8*64))
    im.save(os.path.join(tempfile.gettempdir(), 'skins.png'))
    # quái dạng người còn lại và lớp giáp của người chơi
    make('rorik', 'tan', '8a5a2a', '6a2a1c', 'messy', 3, f=dict(stern=True, scar=True), shirt='4a3a34', armor='5a5652', pants='2e2824', cloak='8a2e26', gloves='2a201a', belt='c8a24c', boots='241c18')
    s = Skin('tomb_husk'); face(s, 'dead', 'a8d8f0', '4a5a62', old=True, stern=True); outfit(s, 'dead', shirt='4a4440', armor='6a6458', pants='3a3632', boots='2e2a28', sleeves=9, patch=True, belt='3a3026', cloak='5a3a34', gloves='4a4640'); hat(s, 'helm', '6a6458')
    for part in ('jacket', 'rsleeve', 'lsleeve', 'rpant', 'lpant'):       # gỉ sét và mạng nhện
        for sd in ('front', 'back', 'left', 'right'):
            for x in range(s.org(part, sd)[2]):
                for y in range(12):
                    q = s.rnd(x*3+len(part), y//2, 21)
                    if q < .2: s.px(part, sd, x, y, '8a4e2c' if q < .13 else 'b8b4a8', .8+s.rnd(x, y, 3)*.4)
    s.save()
    AR = OUT.replace('entity/npc', 'entity/armor'); os.makedirs(AR, exist_ok=True)
    def armor(name, **o):
        s = Skin(name); outfit(s, 'fair', **o); a = s.a
        for part, src in (('body', 'jacket'), ('rarm', 'rsleeve'), ('larm', 'lsleeve'), ('rleg', 'rpant'), ('lleg', 'lpant')):
            if name != 'apprentice_garb':
                for sd in ('front', 'back', 'left', 'right', 'top', 'bottom'):
                    u, v, w, hh = s.org(part, sd); 
                    if part in ('rarm', 'larm'): a[v+max(0, 11 if sd not in ('top', 'bottom') else 99):v+hh, u:u+w] = 0
        a[0:16, :, :] = 0; Image.fromarray(a).save(f'{AR}/{name}.png')
    armor('apprentice_garb', shirt='7a5a3c', pants='4a3a2c', boots='33261c', vest='5c4028', belt='2e2018', gloves='4a3424')
    armor('solbrook_mail', shirt='6a6e78', pants='4a4048', boots='2e2824', armor='8e949e', belt='5a3a24', gloves='3a3432', buckle='c8a050')
    armor('whitestone_plate', shirt='4a5a78', pants='3a4660', boots='c8c4bc', armor='ece8de', belt='c8a24c', gloves='c8c4bc', cloak='3a5a8a', trim='e0c060', buckle='7ae8f0')

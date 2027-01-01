"""Hình nhỏ cho bản đồ, dấu nhiệm vụ và la bàn: một tờ 8x3 ô, mỗi ô 48x48. Chạy: python3 icons.py
Thứ tự ô khớp với client/Icon.java."""
import math, os
from PIL import Image, ImageDraw, ImageFilter
O = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/vaeloria/textures/gui/icons.png')
N, S = 48, 8            # cỡ ô, hệ số vẽ to rồi thu nhỏ cho nét mịn
K = N*S/24              # vẽ trên lưới 24x24
hx = lambda c: tuple(int(c[i:i+2], 16) for i in (0, 2, 4))+(255,)
INK, GOLD, PALE, DARK = hx('2a1c0e'), hx('f0c060'), hx('fff4d6'), hx('1a140c')
cells = []
def cell(fn, edge=0, rim=DARK):
    im = Image.new('RGBA', (N*S, N*S)); d = ImageDraw.Draw(im); fn(d)
    if edge:                                                    # viền tối ôm quanh hình
        a = im.split()[3].filter(ImageFilter.MaxFilter(int(edge*S)*2+1)); back = Image.new('RGBA', im.size, rim); back.putalpha(a); back.alpha_composite(im); im = back
    cells.append(im.resize((N, N), Image.LANCZOS))
p = lambda *q: [(x*K, y*K) for x, y in zip(q[::2], q[1::2])]
box = lambda a, b, c, e: [a*K, b*K, c*K, e*K]
def talk(d):
    d.rounded_rectangle(box(4, 5, 20, 15.5), 3*K, fill=INK); d.polygon(p(7, 14, 7, 20, 13, 15), fill=INK)
    for x in (8.4, 12, 15.6): d.ellipse(box(x-1.1, 9.2, x+1.1, 11.4), fill=GOLD)
def hand(d):
    for x, t in ((7.4, 7), (10.4, 4.6), (13.4, 4.8), (16.3, 7)): d.rounded_rectangle(box(x-1.25, t, x+1.25, 14), 1.25*K, fill=INK)
    d.rounded_rectangle(box(6.1, 11, 17.6, 19.6), 3*K, fill=INK); d.polygon(p(6.4, 15.6, 2.6, 11.6, 4.3, 10, 8, 12.6), fill=INK)
def read(d):
    d.polygon(p(12, 7, 4, 5, 4, 17, 12, 19.4, 20, 17, 20, 5), fill=INK); d.line(p(12, 7.4, 12, 18.6), fill=GOLD, width=int(.9*K))
    for y in (8.6, 11.4, 14.2): d.line(p(6, y, 10, y+1), fill=GOLD, width=int(.8*K)); d.line(p(14, y+1, 18, y), fill=GOLD, width=int(.8*K))
def fight(d):
    for s in (1, -1):
        f = lambda *q: p(*[12+s*(v-12) if i % 2 == 0 else v for i, v in enumerate(q)])
        d.polygon(f(4, 3.6, 7, 4.2, 16.4, 14.4, 14.6, 16.2, 4.6, 6.6), fill=INK); d.line(f(12.6, 17.6, 17.8, 12.4), fill=INK, width=int(1.7*K)); d.line(f(15.4, 15.2, 19, 19), fill=INK, width=int(2.1*K))
def flag(d):
    d.rounded_rectangle(box(5.6, 3.6, 7.6, 20.4), K, fill=INK); d.polygon(p(7, 4.4, 19.6, 7.4, 7, 12.8), fill=INK)
def giver(d):
    d.polygon(p(10, 3.4, 14, 3.4, 13.2, 14, 10.8, 14), fill=GOLD); d.ellipse(box(10.1, 16, 13.9, 19.8), fill=GOLD)
def shrine(c):
    def f(d):
        d.polygon(p(12, 2.6, 18.4, 8, 5.6, 8), fill=c[0]); d.rectangle(box(7.4, 8, 16.6, 17.6), fill=c[1]); d.rectangle(box(9.2, 9.6, 14.8, 16), fill=c[2]); d.rectangle(box(5.8, 17.4, 18.2, 20.4), fill=c[0])
    return f
def town(d):
    for x, y, s in ((8.2, 11.6, 1), (15.8, 9.4, 1.08)):
        d.polygon(p(x-5*s, y, x, y-5.4*s, x+5*s, y), fill=hx('b5654a')); d.rectangle(box(x-3.8*s, y, x+3.8*s, y+6.6*s), fill=hx('f0dfb4')); d.rectangle(box(x-1.1, y+3*s, x+1.1, y+6.6*s), fill=hx('6d4a2c'))
def capital(d):
    c = hx('f4ecd4'); d.rectangle(box(5, 10, 19, 20), fill=c)
    for x in (3.4, 9.6, 15.8): d.rectangle(box(x, 6 if x != 9.6 else 3.6, x+4.8, 20), fill=c)
    for x in (3.4, 9.6, 15.8):
        t = 6 if x != 9.6 else 3.6
        for k in (0, 1.9, 3.8): d.rectangle(box(x+k, t-1.6, x+k+1, t), fill=c)
    d.pieslice(box(10, 13.4, 14, 18), 180, 360, fill=hx('6d4a2c')); d.rectangle(box(10, 15.6, 14, 20), fill=hx('6d4a2c'))
def mark(d): d.polygon(p(12, 5, 19, 12, 12, 19, 5, 12), fill=hx('e0b563')); d.polygon(p(12, 8.4, 15.6, 12, 12, 15.6, 8.4, 12), fill=hx('7a5626'))
def pin(d):
    d.polygon(p(6.4, 12, 17.6, 12, 12, 21.6), fill=hx('5cb8e8')); d.ellipse(box(5, 2.4, 19, 16.4), fill=hx('5cb8e8')); d.ellipse(box(9, 6.4, 15, 12.4), fill=PALE)
def player(d): d.polygon(p(12, 2.4, 19.6, 20, 12, 15.8, 4.4, 20), fill=hx('f04a3a')); d.polygon(p(12, 2.4, 12, 15.8, 4.4, 20), fill=hx('ff7a64'))
def cone(d):
    for i in range(40):
        r = 23*(1-i/40); d.pieslice(box(12-r, 24-r, 12+r, 24+r), 236, 304, fill=(255, 232, 180, int(6+i*3.4)))
def plate(c, l):
    def f(d): d.polygon(p(12, 2.4, 21.6, 12, 12, 21.6, 2.4, 12), fill=hx(c)); d.polygon(p(12, 2.4, 21.6, 12, 19, 12, 12, 5, 5, 12, 2.4, 12), fill=hx(l))
    return f
def star(d): d.polygon([(12*K+r*K*math.sin(i*math.pi/4), 12*K-r*K*math.cos(i*math.pi/4)) for i in range(8) for r in ((9.6 if i % 2 == 0 else 3.9),)], fill=hx('8fd0f4')); d.polygon(p(12, 6.4, 13.6, 10.4, 12, 12, 10.4, 10.4), fill=hx('e4f6ff'))
def coin(d):
    for x, y in ((2.8, 8), (8.4, 3.4)): d.ellipse(box(x, y, x+12.6, y+12.6), fill=hx('8a4a24')); d.ellipse(box(x+.9, y+.7, x+11.7, y+11.5), fill=hx('d98a50')); d.ellipse(box(x+2.9, y+2.7, x+9.7, y+9.5), fill=hx('b8683a')); d.rectangle(box(x+5.6, y+4.2, x+7, y+8), fill=hx('f4c090'))
def four(d):
    for x, y in ((12, 6.6), (17.4, 12), (12, 17.4), (6.6, 12)): d.polygon(p(x, y-4.2, x+4.2, y, x, y+4.2, x-4.2, y), fill=hx('f0dfb4'))
def tick(d): d.line(p(4.6, 12.6, 9.8, 17.8, 19.6, 6.4), fill=hx('9ac878'), width=int(3*K), joint='curve')
for f in (talk, hand, read, fight, flag): cell(f)
cell(giver, 2.5); cell(shrine((hx('3fb0b0'), hx('2f8088'), hx('d8fff8'))), 2.5); cell(town, 2.5); cell(capital, 2.5); cell(mark, 2.5); cell(pin, 2.5); cell(player, 3.5, PALE)
cell(shrine((hx('5c5a54'), hx('5c5a54'), hx('96938a'))), 2.5); cell(cone); cell(plate('f0c060', 'ffe3a0'), 2.5); cell(plate('6fc3c0', 'b4ece8'), 2.5)
cell(star, 1.6); cell(coin, 1.4); cell(four, 2); cell(tick, 2)
im = Image.new('RGBA', (N*8, N*3))
for i, c in enumerate(cells): im.paste(c, (i % 8*N, i//8*N))
im.save(O, optimize=True); print(len(cells), 'hình')

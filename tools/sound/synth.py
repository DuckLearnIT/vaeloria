"""Mọi âm thanh của Vaeloria, tổng hợp bằng toán: gió, suối, dế, chim, và ba khúc đàn gảy. Không dùng mẫu âm của ai.
Chạy: python3 synth.py (cần ffmpeg có libvorbis)"""
import json, os, subprocess
import numpy as np
from scipy.signal import butter, sosfilt, fftconvolve, lfilter
SR = 44100; OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/vaeloria'); os.makedirs(OUT+'/sounds', exist_ok=True)
rng = np.random.default_rng(12)
def band(x, lo, hi, n=2): return sosfilt(butter(n, [lo, hi], 'band', fs=SR, output='sos'), x)
def low(x, f, n=2): return sosfilt(butter(n, f, 'low', fs=SR, output='sos'), x)
def slow(n, sec, lo, hi):
    """Đường cong ngẫu nhiên mượt, khép vòng."""
    k = max(4, int(n/SR/sec)); p = rng.uniform(lo, hi, k); t = np.linspace(0, k, n, endpoint=False); i = t.astype(int); u = t-i; u = u*u*(3-2*u); return p[i % k]*(1-u)+p[(i+1) % k]*u
def loop(x, sec=2):
    """Trộn đuôi vào đầu để lặp không nghe vết nối."""
    n = int(sec*SR); u = np.linspace(0, np.pi/2, n); y = x[..., :-n].copy(); y[..., :n] = y[..., :n]*np.sin(u)+x[..., -n:]*np.cos(u); return y
def save(name, x, peak=.8, q=3):
    x = np.atleast_2d(x); x = x/np.abs(x).max()*peak; ch = x.shape[0]; os.makedirs(os.path.dirname(f'{OUT}/sounds/{name}.ogg'), exist_ok=True)
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 'f32le', '-ar', str(SR), '-ac', str(ch), '-i', '-', '-map_metadata', '-1', '-c:a', 'libvorbis', '-q:a', str(q), f'{OUT}/sounds/{name}.ogg'], input=x.T.astype('<f4').tobytes(), check=True)
# ---- nền
def wind(sec=26):
    n = sec*SR; o = []
    for ch in range(2):
        w = rng.standard_normal(n); o.append(low(w, 260)*slow(n, 3, .5, 1.5)*2.2 + band(w, 300, 900)*slow(n, 2.2, .1, 1)*.5 + band(w, 1100, 1700, 1)*slow(n, 1.7, 0, .5)**2*.35)
    return loop(np.array(o))
def river(sec=22):
    n = sec*SR; o = []
    for ch in range(2):
        w = rng.standard_normal(n); y = band(w, 350, 1500)*.5*slow(n, .6, .7, 1.2)+band(w, 1800, 5200)*.22*slow(n, .35, .5, 1.3)+low(w, 180)*.5
        for _ in range(sec*26):      # tiếng nước ọc nhỏ
            i = rng.integers(0, n-5000); d = rng.integers(900, 3600); t = np.arange(d)/SR; f0 = rng.uniform(380, 1300); y[i:i+d] += np.sin(2*np.pi*(f0*t+f0*rng.uniform(1.5, 5)*t*t))*np.exp(-t*rng.uniform(45, 110))*rng.uniform(.04, .22)*np.minimum(1, t*900)
        o.append(y)
    return loop(np.array(o))
def crickets(sec=20):
    n = sec*SR; o = np.zeros((2, n)); t = np.arange(n)/SR
    for _ in range(7):
        f = rng.uniform(3900, 5200); rate = rng.uniform(1.6, 2.7); pul = rng.uniform(26, 34); g = rng.uniform(.05, .28); pan = rng.random(); ph = rng.random()
        on = ((t*rate+ph) % 1) < .42; chirp = np.clip(np.sin(2*np.pi*pul*t), 0, 1)**1.5*low(on.astype(float), 60); y = np.sin(2*np.pi*f*t+.6*np.sin(2*np.pi*pul*t))*chirp*g*slow(n, 4, .3, 1); o[0] += y*(1-pan); o[1] += y*pan
    return loop(o+low(rng.standard_normal((2, n)), 500)*.012)
def bird(kind):
    parts = []; r = np.random.default_rng(100+kind)
    def note(f0, f1, d, trill=0, depth=0): t = np.arange(int(d*SR))/SR; f = f0+(f1-f0)*(t/d)+depth*np.sin(2*np.pi*trill*t); return (np.sin(2*np.pi*np.cumsum(f)/SR)+.12*np.sin(4*np.pi*np.cumsum(f)/SR))*np.sin(np.pi*t/d)**.7
    gap = lambda s: np.zeros(int(s*SR))
    if kind == 0:
        for f in (3300, 2700, 2700): parts += [note(f, f*.94, .17), gap(.05)]
    elif kind == 1:
        for i in range(7): parts += [note(4300-i*130, 5000-i*150, .06), gap(.035)]
    elif kind == 2: parts += [note(2500, 3400, .16), gap(.07), note(3700, 3000, .22, 28, 260), gap(.06), note(3100, 3150, .3, 22, 320)]
    elif kind == 3:
        for i in range(2): parts += [note(980, 930, .2), gap(.12), note(790, 770, .32), gap(.5)]
    else:
        for i in range(4): f = r.uniform(3000, 4800); parts += [note(f, f*r.uniform(.8, 1.25), r.uniform(.07, .16)), gap(r.uniform(.03, .1))]
    return verb(np.concatenate(parts+[gap(.6)]), .9, .25)[0]      # mono để nghe được hướng
def verb(x, sec, wet):
    n = int(sec*SR); t = np.arange(n)/SR; o = []
    for ch in range(2): ir = low(rng.standard_normal(n), 5200, 1)*np.exp(-t*6.2/sec); ir[:int(.012*SR)] = 0; ir /= np.sqrt((ir**2).sum()); y = fftconvolve(x if x.ndim == 1 else x[ch], ir)[:x.shape[-1]]; o.append((x if x.ndim == 1 else x[ch])*(1-wet)+y*wet)
    return np.array(o)
# ---- đàn gảy (Karplus-Strong) và sáo gỗ
A4 = 440; hz = lambda m: A4*2**((m-69)/12)
def pluck(m, dur, bright=.5, vel=1):
    f = hz(m); N = SR/f; n = int(dur*SR); P = int(N-.5); frac = N-.5-P; ex = rng.uniform(-1, 1, P); ex = lfilter([bright], [1, -(1-bright)], ex); ex -= ex.mean(); k = max(2, int(P*.18)); ex = ex-np.roll(ex, k)*.7
    x = np.zeros(n); x[:P] = ex; g = .5**(1/(f*max(.5, 3.4-(m-45)*.045)))
    c = (1-frac)/(1+frac); b = np.zeros(P+3); b[P] = 0      # vòng trễ: lọc trung bình rồi chỉnh cao độ bằng lọc thông tất
    num = np.array([1, c]); fb = np.convolve([.5*g, .5*g], [c, 1]); den = np.zeros(P+3); den[0] = 1; den[1] = c; den[P:P+3] -= fb
    y = lfilter(num, den, x); t = np.arange(n)/SR; y *= np.minimum(1, (dur-t)*12); y = y+.35*band(y, 160, 420, 1); return y/np.abs(y).max()*vel
def flute(m, dur, vel=1):
    n = int(dur*SR); t = np.arange(n)/SR; f = hz(m)*(1+.0045*np.sin(2*np.pi*5.1*t)*np.clip((t-.25)*3, 0, 1)); p = 2*np.pi*np.cumsum(f)/SR; env = np.minimum(1, t/.09)*np.minimum(1, (dur-t)/.16)
    return (np.sin(p)+.28*np.sin(2*p)+.09*np.sin(3*p)+band(rng.standard_normal(n), 900, 3800, 1)*.05)*env*vel*(.9+.1*np.sin(2*np.pi*.7*t))
def piece(bpm, chords, melody, bright, flutes=(), harp=True, seed=0):
    """chords: danh sách (gốc, quãng) mỗi ô 1 nhịp 3 hoặc 4; melody: (nhịp bắt đầu, độ dài, nốt, cây đàn)."""
    global rng; rng = np.random.default_rng(seed); b = 60/bpm; bars = len(chords); beats = chords[0][2]; total = int((bars*beats*b+5)*SR); L = np.zeros((2, total))
    def add(y, at, pan, g=1): i = int(max(0, at+rng.normal(0, .007))*SR); y = y[:total-i]; L[0, i:i+len(y)] += y*g*np.cos(pan*np.pi/2); L[1, i:i+len(y)] += y*g*np.sin(pan*np.pi/2)
    for i, (root, iv, nb) in enumerate(chords):
        t0 = i*nb*b; add(pluck(root, nb*b+1.6, bright*.6, .62), t0, .42)
        if harp:
            pat = [iv[0]+12, iv[1]+12, iv[2]+12, iv[1]+12, iv[0]+24, iv[2]+12, iv[1]+12, iv[2]+12][:nb*2]
            for k, p in enumerate(pat):
                if k and not (i % 4 == 3 and k > nb): add(pluck(root+p, 2.4, bright, .3+.07*(k % 2 == 0)), t0+k*b/2, .3+.4*(k/len(pat)))
    for at, d, m, who in melody:
        if who == 'f': add(flute(m, d*b*.98, .24), at*b, .56)
        else: add(pluck(m, max(1.6, d*b+1.2), bright*1.25, .62), at*b, .58)
    y = verb(L, 2.6, .3); n = y.shape[1]; y *= np.minimum(1, (n-np.arange(n))/(3*SR)); return y
MAJ, MIN = (0, 4, 7), (0, 3, 7); SUS = (0, 5, 7)
def village():      # D trưởng, nhịp 3, vui nhẹ
    ch = [(50, MAJ, 3), (57, MAJ, 3), (47, MIN, 3), (55-12, MAJ, 3), (50, MAJ, 3), (43, MAJ, 3), (45, SUS, 3), (45, MAJ, 3)]; ch = ch*2+[(47, MIN, 3), (43, MAJ, 3), (50, MAJ, 3), (45, MAJ, 3)]*2+ch[:6]+[(45, MAJ, 3), (50, MAJ, 3)]
    a = [(0, 2, 74), (2, 1, 76), (3, 1.5, 73), (4.5, .5, 71), (5, 1, 69), (6, 2, 71), (8, 1, 74), (9, 3, 67), (12, 1, 69), (13, 1, 74), (14, 1, 78), (15, 1.5, 76), (16.5, .5, 74), (17, 1, 71), (18, 3, 74), (21, 2, 73), (23, 1, 69)]
    c = [(0, 1.5, 78), (1.5, .5, 76), (2, 1, 74), (3, 2, 71), (5, 1, 74), (6, 1, 78), (7, 1, 81), (8, 1, 78), (9, 3, 76)]; e = a[:-4]+[(18, 2, 73), (20, 1, 69), (21, 3, 74)]
    ml = [(t, d, m, 'p') for t, d, m in a]+[(t+24, d, m, 'f') for t, d, m in a]+[(t+48, d, m, 'p') for t, d, m in c]+[(t+60, d, m-(12 if i > 6 else 0), 'f') for i, (t, d, m) in enumerate(c)]+[(t+72, d, m, 'p') for t, d, m in e if t < 18 or t >= 18]
    return piece(104, ch, ml, .42, seed=1)
def city():         # G trưởng, nhịp 4, trang trọng
    ch = [(43, MAJ, 4), (50, MAJ, 4), (52, MIN, 4), (48, MAJ, 4), (43, MAJ, 4), (45, MIN, 4), (50, SUS, 4), (50, MAJ, 4)]; ch = ch*2+[(48, MAJ, 4), (43, MAJ, 4), (45, MIN, 4), (50, MAJ, 4)]+[(48, MAJ, 4), (50, MAJ, 4), (43, MAJ, 4), (43, MAJ, 4)]
    a = [(0, 2, 71), (2, 1, 74), (3, 1, 79), (4, 3, 78), (7, 1, 74), (8, 2, 76), (10, 1, 79), (11, 1, 76), (12, 4, 72), (16, 2, 71), (18, 1, 74), (19, 1, 71), (20, 2, 72), (22, 1, 76), (23, 1, 72), (24, 3, 74), (27, 1, 72), (28, 4, 69)]
    c = [(0, 2, 76), (2, 2, 79), (4, 2, 74), (6, 2, 71), (8, 1, 72), (9, 1, 74), (10, 2, 76), (12, 4, 74), (16, 2, 79), (18, 1, 76), (19, 1, 72), (20, 2, 78), (22, 2, 74), (24, 8, 79)]
    return piece(76, ch, [(t, d, m, 'p') for t, d, m in a]+[(t+32, d, m, 'f') for t, d, m in a]+[(t+64, d, m, 'p' if t < 16 else 'f') for t, d, m in c], .5, seed=2)
def wild():         # A Dorian, chậm, thưa
    ch = [(45, MIN, 4), (43, MAJ, 4), (50, MAJ, 4), (45, MIN, 4), (45, MIN, 4), (52-12, MIN, 4), (43, MAJ, 4), (45, SUS, 4)]*2+[(50, MAJ, 4), (45, MIN, 4), (43, MAJ, 4), (45, MIN, 4)]
    a = [(1, 3, 76), (5, 1.5, 74), (6.5, 1.5, 71), (8, 3, 78), (11, 1, 76), (12, 4, 72), (17, 2, 69), (19, 1, 72), (20, 3, 71), (24, 2, 74), (26, 2, 71), (28, 4, 74)]
    return piece(62, ch, [(t, d, m, 'f') for t, d, m in a]+[(t+32, d, m-12 if i % 5 == 4 else m, 'p') for i, (t, d, m) in enumerate(a)]+[(65, 3, 78, 'f'), (68, 4, 76, 'f'), (72, 2, 74, 'f'), (74, 2, 71, 'f'), (76, 4, 69, 'f')], .34, seed=3)
def bell(sec=11):
    """Chuông đồng lớn: các bồi âm lệch nhau nên rền, tiếng gõ mềm vì không ai cầm chày."""
    n = int(sec*SR); t = np.arange(n)/SR; o = np.zeros((2, n)); f0 = 82.
    for r_, a, d in ((.5, .9, 6.5), (1, 1, 5), (1.19, .62, 4), (1.5, .42, 3.2), (2, .5, 2.8), (2.74, .24, 1.6), (3.0, .2, 1.3), (4.07, .12, .8), (5.4, .07, .5)):
        for ch, dt in ((0, .9986), (1, 1.0014)): o[ch] += a*np.sin(2*np.pi*f0*r_*dt*t+ch)*np.exp(-t/d)*(1+.12*np.sin(2*np.pi*.8*r_*t))
    o *= np.minimum(1, t/.02); return verb(o, 3.5, .35)
def hush(sec=7):
    """Hơi sương tràn tới: tiếng thở dài trầm dần, lẫn vài nốt ru."""
    n = int(sec*SR); t = np.arange(n)/SR; e = np.sin(np.pi*np.clip(t/sec, 0, 1))**1.4; o = np.array([(band(rng.standard_normal(n), 180, 700)*.8+band(rng.standard_normal(n), 900, 2200, 1)*.18*slow(n, .8, .2, 1))*e for _ in range(2)])
    for k, m in enumerate((69, 64, 60, 57)): i = int((.6+k*1.25)*SR); y = flute(m, 1.7, .1); o[:, i:i+len(y)] += y[:n-i]
    return verb(o, 3, .4)
def mill(sec=18):
    """Guồng nước: nước đổ theo nhịp cánh và tiếng trục gỗ kêu."""
    n = sec*SR; t = np.arange(n)/SR; beat = .55+.45*np.sin(2*np.pi*t*1.01)**2; o = np.array([band(rng.standard_normal(n), 250, 1900)*.6*beat+low(rng.standard_normal(n), 160)*.8 for _ in range(2)])
    for k in range(int(sec/1.98)):
        i = int((k*1.98+rng.uniform(0, .2))*SR); d = int(.42*SR); u = np.arange(d)/SR; f = 210+70*np.sin(2*np.pi*2.2*u)+rng.uniform(-20, 20); y = band(np.sign(np.sin(2*np.pi*np.cumsum(f)/SR))*np.sin(np.pi*u/.42)**2, 200, 1500, 1)*.12
        if i+d < n: o[:, i:i+d] += y
    return loop(o)
def windmill(sec=16):
    n = sec*SR; t = np.arange(n)/SR; sw = np.clip(np.sin(2*np.pi*t*.25*1), 0, 1)**3+np.clip(np.sin(2*np.pi*t*.25+np.pi), 0, 1)**3; o = np.array([band(rng.standard_normal(n), 140, 620)*(.25+sw)*.8 for _ in range(2)])
    for k in range(int(sec/2)):
        i = int((k*2+.5)*SR); d = int(.5*SR); u = np.arange(d)/SR; y = band(np.sign(np.sin(2*np.pi*np.cumsum(150+40*np.sin(2*np.pi*3*u))/SR))*np.sin(np.pi*u/.5)**2, 120, 900, 1)*.1
        if i+d < n: o[:, i:i+d] += y
    return loop(o)
def market(sec=24):
    """Rì rầm chợ đông: nhiều giọng nói không thành lời, xa gần khác nhau."""
    n = sec*SR; o = np.zeros((2, n))
    for v in range(34):
        f0 = rng.choice([rng.uniform(95, 150), rng.uniform(170, 260)]); pan = rng.random(); g = rng.uniform(.15, .7)**1.5; i = int(rng.uniform(0, sec)*SR)
        for _ in range(int(rng.integers(5, 12))):     # một câu gồm nhiều âm tiết
            d = int(rng.uniform(.09, .24)*SR); u = np.arange(d)/SR; f = f0*(1+rng.uniform(-.14, .2)*u/u[-1]); src = np.zeros(d); ph = 2*np.pi*np.cumsum(f)/SR
            for h_ in range(1, 9): src += np.sin(h_*ph)/h_
            F1, F2 = rng.choice([[650, 1100], [400, 1900], [320, 900], [500, 1500]]); y = (band(src, F1*.8, F1*1.25, 1)+.6*band(src, F2*.85, F2*1.2, 1))*np.sin(np.pi*u/u[-1])*g
            k = np.arange(i, i+d) % n; o[0, k] += y*(1-pan); o[1, k] += y*pan; i += d+int(rng.uniform(.01, .07)*SR)
    return loop(low(o, 2600)+low(rng.standard_normal((2, n)), 400)*.03)
def drone(sec=24):
    """Dưới giếng: tiếng ngân trầm của ống đồng và nước nhỏ giọt."""
    n = sec*SR; t = np.arange(n)/SR; o = np.array([sum(a*np.sin(2*np.pi*f*t+p+ch) for f, a, p in ((55, .5, 0), (55.4, .4, 1), (82.4, .22, 2), (110.3, .12, 3)))*slow(n, 5, .5, 1)+low(rng.standard_normal(n), 220)*.5*slow(n, 4, .3, 1) for ch in range(2)])
    for _ in range(22): i = int(rng.uniform(0, sec-1)*SR); d = int(.25*SR); u = np.arange(d)/SR; f = rng.uniform(900, 1900); pan = rng.random(); y = np.sin(2*np.pi*(f*u+900*u*u))*np.exp(-u*26)*.18; o[0, i:i+d] += y*(1-pan); o[1, i:i+d] += y*pan
    return loop(verb(o, 2.5, .35)[:, :n])
if __name__ == '__main__':
    import sys
    save('event/bell', bell(), .85, 4); save('event/hush', hush(), .7, 3); save('ambient/mill', mill().mean(0), .7, 2); save('ambient/windmill', windmill().mean(0), .6, 2); save('ambient/market', market(), .6, 2); save('ambient/drone', drone(), .7, 2)
    save('ambient/wind', wind(), .7, 2); save('ambient/river', river(), .7, 3); save('ambient/crickets', crickets(), .6, 3)
    for i in range(5): save(f'ambient/bird{i}', bird(i), .7, 3)
    for n, f in (('village', village), ('city', city), ('wild', wild)): save('music/'+n, f(), .75, 4)
    S = {f'ambient.{k}': dict(sounds=[dict(name=f'vaeloria:ambient/{k}', stream=True)]) for k in ('wind', 'river', 'crickets')}
    S['ambient.bird'] = dict(sounds=[f'vaeloria:ambient/bird{i}' for i in range(5)]); S.update({f'music.{k}': dict(sounds=[dict(name=f'vaeloria:music/{k}', stream=True)]) for k in ('village', 'city', 'wild')})
    S.update({f'ambient.{k}': dict(sounds=[dict(name=f'vaeloria:ambient/{k}', stream=True)]) for k in ('mill', 'windmill', 'market', 'drone')}); S.update({f'event.{k}': dict(sounds=[f'vaeloria:event/{k}']) for k in ('bell', 'hush')})
    json.dump(S, open(OUT+'/sounds.json', 'w'), indent=1)

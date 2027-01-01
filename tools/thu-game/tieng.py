"""Ghép tiếng cho video quay cutscene (máy thử không có loa): nhạc, chuông, tiếng động đúng giây như trong game.
  python3 tieng.py CẢNH hình.mp4 ra.mp4     cần ffmpeg và thư mục assets của Minecraft (biến ASSETS, mặc định ~/mc/game/assets)"""
import json, os, random, subprocess, sys
R = os.path.dirname(os.path.abspath(__file__))+'/../../src/main/resources/'; A = os.environ.get('ASSETS', os.path.expanduser('~/mc/game/assets')); IDX = json.load(open(A+'/indexes/5.json'))['objects']
obj = lambda n: f"{A}/objects/{IDX[n]['hash'][:2]}/{IDX[n]['hash']}"
MC, OUR = json.load(open(obj('minecraft/sounds.json'))), json.load(open(R+'assets/vaeloria/sounds.json')); random.seed(3)
def find(id, v=1, p=1):
    ns, n = id.split(':'); s = random.choice((OUR if ns == 'vaeloria' else MC)[n]['sounds']); s = {'name': s} if isinstance(s, str) else s
    if s.get('type') == 'event': return find(s['name'] if ':' in s['name'] else 'minecraft:'+s['name'], v*s.get('volume', 1), p*s.get('pitch', 1))
    f = s['name'].split(':')[-1]; return (R+f'assets/vaeloria/sounds/{f}.ogg' if ns == 'vaeloria' else obj(f'minecraft/sounds/{f}.ogg')), v*s.get('volume', 1), p*s.get('pitch', 1)
name, video, out = sys.argv[1:]; film = json.load(open(R+'data/vaeloria/story/films.json'))['films'][name]; play = json.load(open(R+'data/vaeloria/story/plays.json'))[name]; L = film['length']; t0 = float(os.environ.get('LECH', 0))
add = []   # (tệp, giây, âm lượng, cao độ, dài)
off = next((n['t'] for n in film.get('noises', []) if n['id'] == 'nhac_tat'), L)
if film.get('music') and film['music'] != 'none': add.append((R+f"assets/vaeloria/sounds/music/{film['music']}.ogg", 0, .55, 1, off))
for n in film.get('noises', []):
    if n['id'] != 'nhac_tat': add.append((*find(n['id'], n['volume'], n['pitch'])[:1], n['t'], *find(n['id'], n['volume'], n['pitch'])[1:], None))
for b in play:
    if b['act'] == 'sound' and 0 <= b['t'] < L: f, v, p = find(b['text'], min(1.3, b.get('value', 100)/100)); add.append((f, b['t'], v, p, None))
for f, a, b, v in json.loads(os.environ.get('NEN', '[]')): add.append((R+f'assets/vaeloria/sounds/{f}.ogg', a, v, 1, b))   # tiếng nền: [["ambient/market",0,17,.3]]
inp, flt = [], []
for i, (f, t, v, p, end) in enumerate(add):
    inp += (['-stream_loop', '-1'] if end else [])+['-i', f]; cut = f'atrim=0:{end-t:.2f},afade=t=in:d=0.4,afade=t=out:st={max(0, end-t-.25):.2f}:d=0.25,' if end else ''
    flt.append(f"[{i+1}:a]aresample=48000,aformat=channel_layouts=stereo,asetrate={int(48000*p)},aresample=48000,{cut}volume={v:.3f},adelay={int((t+t0)*1000)}:all=1[a{i}]")
mix = ''.join(f'[a{i}]' for i in range(len(add)))+f'amix=inputs={len(add)}:normalize=0:duration=longest,alimiter=limit=0.9,atrim=0:{L+1}[a]'
subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', video, *inp, '-filter_complex', ';'.join(flt+[mix]), '-map', '0:v', '-map', '[a]', '-c:v', 'copy', '-c:a', 'aac', '-b:a', '160k', '-movflags', '+faststart', '-t', str(L+.6), out], check=True); print(out, len(add), 'tiếng')

"""Cutscene: máy quay, diễn viên, sương. Chạy: python3 films.py (story.py gọi sẵn). Ra data/vaeloria/story/films.json.

Mỗi cảnh gắn lên đoạn diễn cùng tên trong plays.json: lời thoại, âm thanh và mọi việc đổi thế giới nằm ở đó, ở đây chỉ có hình.
Mỗi cảnh mở đầu bằng moc('tên điểm', x, y, z): điểm ấy trong anchors.json nằm ở x, y, z lúc viết cảnh. Bản đồ dời đi thì cả cảnh dời theo điểm đó, không phải sửa số.
Tọa độ: số thường là tọa độ lúc viết cảnh. P('tên điểm', dx, dy, dz) cộng lệch theo trục của game (x đông, z nam), F('tên điểm', trước, phải, lên) lệch theo hướng nhìn của điểm.
Giờ tính bằng giây kể từ đầu cảnh. 0,4 giây đầu là lúc màn tối lại, 0,4 giây cuối cũng vậy.
Dựng thử không cần build: mở game với -Dvaeloria.films=<đường dẫn films.json>, rồi /rpgdebug phim <cảnh> [tick để đứng hình].
"""
import json, math, os
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = HERE+'/../../src/main/resources/data/vaeloria/story/films.json'
AN = json.load(open(os.environ.get('BAKED', HERE+'/../../src/main/resources/data/vaeloria/world/baked')+'/anchors.json'))
_B = os.environ.get('BAKED', HERE+'/../../src/main/resources/data/vaeloria/world/baked'); VAR = json.load(open(_B+'/variants.json')); PAL = open(_B+'/palette.txt', encoding='utf-8').read().split('\n')
POSES, FILMS = {}, {}
rnd = lambda v: [round(float(a), 3) for a in v]
DOI = [0, 0, 0]
def moc(a, x, y, z): DOI[:] = [AN[a][i]-v for i, v in enumerate((x, y, z))]
def P(a, dx=0, dy=0, dz=0): q = AN[a]; return rnd((q[0]+dx-DOI[0], q[1]+dy-DOI[1], q[2]+dz-DOI[2]))
def F(a, ahead=0, right=0, up=0):
    q = AN[a]; y = math.radians(q[3]); fx, fz = -math.sin(y), math.cos(y); return rnd((q[0]+fx*ahead-fz*right-DOI[0], q[1]+up-DOI[1], q[2]+fz*ahead+fx*right-DOI[2]))
def yaw(a, b): return round(math.degrees(math.atan2(b[2]-a[2], b[0]-a[0]))-90, 1)
def clean(**k): return {a: b for a, b in k.items() if b is not None and b is not False and b != []}
def pts(v): return [v] if isinstance(v[0], (int, float)) else list(v)
def shot(t, path, look, fov=55, ease='inout', hand=.5, roll=None): return clean(t=t, path=pts(path), look=pts(look), ease=ease, hand=hand, fov=[fov] if isinstance(fov, (int, float)) else list(fov), roll=roll)
def key(t, at, pose=None, yaw=None, hand=None, off=None, look=None, who=None, cut=False, hide=False): return clean(t=t, at=rnd(at), yaw=yaw, pose=pose, hand=hand, off=off, look=look and rnd(look), who=who, cut=cut, hide=hide)
def cast(look, *keys, slim=False, scale=1, glow=False, blocks=None): return clean(look=look, slim=slim, scale=scale, glow=glow, keys=list(keys), blocks=blocks)
def mist(t0, t1, at, size, drift=(.3, 0, .1), color=0xC4CCD6, alpha=.35, count=40): return {'from': t0, 'to': t1, 'at': rnd(at), 'size': list(size), 'drift': list(drift), 'color': color, 'alpha': alpha, 'count': count}
def spark(t, kind, element, at, size=1, to=None, time=0): return clean(t=t, kind=kind, element=element, at=rnd(at), to=to and rnd(to), size=size, time=time)
def noise(t, id, volume=1, pitch=1): return dict(t=t, id=id if id == "nhac_tat" or ":" in id else "minecraft:"+id, volume=volume, pitch=pitch)
def film(id, at, length, shots, cast={}, radius=90, hide=(), mobs=False, music=None, fades=(), sparks=(), mists=(), noises=()):
    """hide: những người dân thật không được lên hình, vì đã có diễn viên đóng thay."""
    FILMS[id] = clean(at=at, radius=radius, length=length, shots=shots, hide=list(hide), mobs=mobs, music=music, fades=[list(f) for f in fades], sparks=sorted(sparks, key=lambda s: s['t']), mists=list(mists), noises=sorted(noises, key=lambda s: s["t"])); FILMS[id]['cast'] = cast; f = FILMS[id]; dich = lambda p: rnd([p[i]+DOI[i] for i in range(3)])
    for s in shots: s['path'] = [dich(p) for p in s['path']]; s['look'] = [dich(p) for p in s['look']]
    for o in [k for c in cast.values() for k in c['keys']]+f.get('sparks', [])+f.get('mists', []):
        for n in ('at', 'look', 'to'):
            if isinstance(o.get(n), list): o[n] = dich(o[n])
    assert [s['t'] for s in shots] == sorted(s['t'] for s in shots), id
    for n, c in cast.items(): assert [k['t'] for k in c['keys']] == sorted(k['t'] for k in c['keys']), (id, n)

GIO = {}
def gio(id, them=(), **moc):
    """Giờ của các việc trong đoạn diễn khi có cảnh quay. _3=(6.2, dict(value=50)): việc thứ 3 chạy ở giây 6.2. Giờ -1 là không dùng nữa.
    Không xóa hay chèn việc cũ, vì số thứ tự là mã câu trong bản thoại; việc mới nằm ở them, luôn nối vào cuối."""
    GIO[id] = ({int(k[1:]): v if isinstance(v, tuple) else (v, {}) for k, v in moc.items()}, [clean(t=t, act=a, **k) for t, a, k in them])
def viec(t, act, **k): return (t, act, k)
def loi(t, who, text, value=None): return (t, 'sub', dict(who=who, text=text, value=value))
def ap_gio(plays):
    """story.py gọi: dời giờ và nối việc mới vào PLAYS."""
    for id, (moc, them) in GIO.items():
        bs = plays.setdefault(id, [])
        for i, (t, k) in moc.items(): bs[i].update(t=t, **k); [bs[i].pop(a) for a in [a for a, b in bs[i].items() if b is None]]
        bs += them

# ---------------------------------------------------------------- dáng người, góc tính bằng độ (xem client/FilmPose.java)
def pose(name, **j): POSES[name] = j
def act(name, *frames, loop=False): POSES[name] = clean(frames=[list(f) for f in frames], loop=loop)
pose('dung'); pose('ngua', hx=-32, lean=-4); pose('cui_dau', hx=32, lean=4); pose('sung_so', lean=-7, hx=-6, rax=-22, raz=16, re=35, lax=-30, laz=-14, le=45)
pose('cam_den', rax=-42, ray=-18, re=62, lax=-42, lay=18, le=62); pose('nang_den', rax=-98, ray=-14, re=22, lax=-98, lay=14, le=22, hx=-16, lean=-3)
act('tha_den', (.01, dict(rax=-98, ray=-14, re=22, lax=-98, lay=14, le=22, hx=-16)), (.7, dict(rax=-150, ray=-8, re=8, lax=-150, lay=8, le=8, hx=-34, lean=-6)), (1.2, dict(rax=-128, raz=14, re=20, lax=-128, laz=-14, le=20, hx=-38, lean=-6)), (1.6, dict(rax=-16, re=14, lax=-16, le=14, hx=-36, lean=-5)))
pose('chi_len', rax=-148, ray=6, re=6, hx=-32, lean=-4, lax=-8, le=20); act('nhay', (.16, dict(down=2.2, rlx=-22, rk=44, llx=-22, lk=44, rax=20, lax=20)), (.16, dict(down=-5, rax=-150, lax=-150, hx=-30)), (.18, dict(down=-5.5, rax=-160, lax=-160, hx=-34)), (.16, dict(down=.5, rlx=-8, rk=16, llx=-8, lk=16, rax=-120, lax=-120, hx=-30)), (.4, dict(rax=-60, re=50, lax=-60, le=50, hx=-30)), loop=True)
pose('goi', rax=-128, ray=-38, re=72, lax=-30, laz=-30, le=20, lean=12, hx=-4); pose('vay', rax=-165, raz=18, re=20, lax=-10, lean=-3)
pose('khoanh_tay', rax=-46, ray=-42, re=72, lax=-50, lay=42, le=76); pose('chong_hong', rax=18, raz=38, re=78, lax=18, laz=-38, le=78)
pose('chan_cua', raz=84, rax=-8, laz=-84, lax=-8, re=6, le=6, lean=7, hx=12, rlx=9, rlz=8, llx=-9, llz=-8, rk=6, lk=8)
pose('tua_cot', lean=5, hx=40, hy=6, rax=-6, raz=4, lax=-4, laz=-4, rlx=-10, rk=8, pitch=-3)
act('xo', (.25, dict(rax=20, re=70, lax=20, le=70, lean=-6, llx=14, rlx=-10)), (.16, dict(rax=-86, re=4, lax=-86, le=4, lean=20, rlx=-30, rk=24, llx=22, fwd=3)), (.8, dict(rax=-40, re=30, lax=-40, le=30, lean=9, rlx=-14, rk=12, llx=12)))
act('nga_ngua', (.14, dict(lean=-18, rax=-60, raz=40, lax=-60, laz=-40, hx=14, down=1)), (.3, dict(down=9.4, lean=-26, rlx=-62, rk=22, llx=-78, lk=34, rax=52, raz=16, re=6, lax=52, laz=-16, le=6, hx=14)), (.35, dict(down=9.6, lean=-20, rlx=-66, rk=30, llx=-76, lk=38, rax=46, raz=16, re=8, lax=46, laz=-16, le=8, hx=8)))
act('nem', (.3, dict(rax=38, raz=14, re=60, twist=14, lax=-36, le=20, lean=-5)), (.18, dict(rax=-88, ray=-8, re=4, twist=-16, lean=14, lax=10)), (.6, dict(rax=-22, re=16, lean=5, lax=-6)))
act('bat', (.25, dict(rax=-96, re=24, lax=-96, le=24, down=9.6, lean=-12, rlx=-66, rk=30, llx=-76, lk=38)), (.3, dict(rax=-42, ray=-26, re=46, lax=-48, lay=30, le=52, down=9.6, lean=-4, rlx=-66, rk=30, llx=-76, lk=38, hx=14)))
act('dung_day', (.5, dict(down=6, rlx=-86, rk=88, llx=4, lk=88, lean=16, rax=-50, re=40, lax=-46, le=40)), (.5, dict(lean=5, rax=-20, re=30, lax=-14, le=20)))
pose('quy', down=6, rlx=-88, rk=90, llx=3, lk=87, lean=14, rax=-52, ray=-14, re=22, lax=-30, le=40, hx=16); pose('quy_kiem', down=6, rlx=-88, rk=90, llx=3, lk=87, lean=18, rax=-62, ray=-22, re=12, lax=-58, lay=20, le=18, hx=24)
act('dap_chan', (.5, dict(lean=34, rax=-74, ray=-16, re=10, lax=-74, lay=16, le=10, hx=10, rlx=-20, rk=24, llx=6)), (.6, dict(lean=42, rax=-58, ray=-10, re=16, lax=-58, lay=10, le=16, hx=10, rlx=-24, rk=30, llx=6)), (.5, dict(lean=6, rax=-12, re=10, lax=-12, le=10)))
pose('gio_tay', rax=-92, raz=6, re=10, hx=-2, lax=-4); pose('ra_lenh', rax=-78, ray=34, re=8, lax=-4, le=10); pose('tay_kiem', rax=-16, raz=8, re=10, lax=-4, le=8); pose('chong_kiem', rax=-50, ray=-26, re=36, lax=-50, lay=26, le=40, hx=6)
pose('khoc', rax=-112, ray=-34, re=84, lax=-112, lay=34, le=84, hx=30, lean=14); pose('ngoi_khoc', down=7, rlx=-84, rk=74, llx=-84, lk=74, rax=-108, ray=-34, re=88, lax=-108, lay=34, le=88, hx=30, lean=18); pose('ngoi', down=7, rlx=-84, rk=74, llx=-84, lk=74, rax=-34, re=34, lax=-34, le=34)
act('vua_tinh', (.01, dict(down=7, rlx=-84, rk=74, llx=-84, lk=74, rax=-14, re=14, lax=-10, le=14, hx=44, lean=16)), (1.4, dict(down=7, rlx=-84, rk=74, llx=-84, lk=74, rax=-14, re=14, lax=-10, le=14, hx=30, hy=-8, lean=14)), (1., dict(down=7, rlx=-84, rk=74, llx=-84, lk=74, rax=-112, ray=-20, re=46, lax=-20, le=30, hx=-10, lean=2)), (1.2, dict(down=7, rlx=-84, rk=74, llx=-84, lk=74, rax=-104, ray=-24, re=60, lax=-20, le=30, hx=-16, lean=0)))
act('van', (.9, dict(rax=-88, ray=-26, re=10, lax=-52, lay=26, le=44, lean=14, twist=-12, rlx=-16, rk=10, llx=14)), (.9, dict(rax=-52, ray=-26, re=44, lax=-88, lay=26, le=10, lean=14, twist=12, rlx=-16, rk=10, llx=14)), loop=True)
pose('cham', rax=-86, ray=-6, re=8, lax=-10, le=10, lean=6); pose('hai_tay_dua', rax=-72, ray=-14, re=26, lax=-72, lay=14, le=26, hx=14); pose('nang_an', rax=-88, ray=-14, re=34, lax=-88, lay=14, le=34, hx=-4, lean=-2); act('giat_lui', (.16, dict(lean=-22, rax=-70, raz=30, lax=-70, laz=-30, hx=10, rlx=-26, llx=10)), (.5, dict(lean=-10, rax=-38, raz=18, re=40, lax=-44, laz=-18, le=46, rlx=-14, llx=12, rk=10)))
pose('doc', rax=-58, ray=-20, re=40, lax=-58, lay=20, le=40, hx=26); pose('che_mat', rax=-118, ray=-30, re=52, hx=-4, lax=-6, le=8); pose('thu_the', rax=-54, ray=-20, re=42, lax=-46, lay=26, le=52, lean=12, rlx=-18, rk=16, llx=16, lk=8, twist=10)
act('rut_kiem_dat', (.6, dict(rax=-128, ray=-16, re=20, lax=-128, lay=16, le=20, lean=-6, hx=-6)), (.22, dict(rax=-52, ray=-20, re=14, lax=-52, lay=20, le=14, lean=26, hx=10, rlx=-22, rk=22, llx=14)), (.8, dict(rax=-50, ray=-22, re=20, lax=-50, lay=22, le=20, lean=16, hx=4, rlx=-14, rk=12, llx=8)))

exec(open(HERE+'/canh.py').read())
if os.environ.get('MAU'):   # tờ mẫu để soi dáng: mọi dáng đứng thành hàng
    c = {}; n = list(POSES); x0, y0, z0 = map(float, os.environ['MAU'].split(','))
    for i, k in enumerate(n): c[k] = cast('npc:'+('garrick', 'vaelen', 'hilda', 'orin')[i % 4], key(0, (x0+(i % 12)*1.7, y0, z0-(i//12)*2.6-(i//12)*6), k, yaw=-35))
    film('mau', 'start', 60, [*[shot(i*2, (x0+2.5+5.1*(i%4), y0+1.5, z0-(i//4)*8.6+5), (x0+2.5+5.1*(i%4), y0+.95, z0-(i//4)*8.6), 50, hand=0) for i in range(16)]], c, radius=9999)
else:
    for i in FILMS: assert i in GIO, i
json.dump(dict(poses=POSES, films=FILMS), open(OUT, 'w'), ensure_ascii=False, indent=None, separators=(',', ':'))
print(len(FILMS), 'cảnh', {k: v['length'] for k, v in FILMS.items()})

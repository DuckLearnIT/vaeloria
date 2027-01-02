"""Nhà dân: khung nhà theo tham số và cách bày đồ theo nghề của chủ nhà."""
import json, math, random
from kit import *
# mỗi món là một ô sát tường: danh sách (cao, khối), F là hướng nhìn vào phòng
Q = lambda k, y=0: (y, f'vaeloria:{k}[facing=F]')       # món của mod
K = dict(
 smoker=[(0, 'smoker[facing=F,lit=true]')], furnace=[(0, 'furnace[facing=F,lit=true]')], sink=[(0, 'water_cauldron[level=3]')], craft=[Q('desk_W'), Q('tools_table', 1)],
 counter=[Q('counter_W'), (1, '@food')], pantry=[Q('dresser_W'), Q('dresser_W', 1)], cupboard=[Q('counter_W'), Q('dresser_W', 1)], books=[Q('bookcase_W'), Q('bookcase_W', 1)], bookdesk=[Q('desk_W'), (1, '@desk')], lectern=[(0, 'lectern[facing=F]')], chest=[(0, 'chest[facing=F]')],
 loom=[(0, 'loom[facing=F]')], wheel=[Q('spinning_wheel')], bolts=[Q('cloth_bolts')], wool=[Q('basket_wool')], easel=[Q('easel_map')], maps=[(0, 'cartography_table'), Q('writing_set', 1)], brew=[Q('counter_W'), (1, '@brew')], herbs=[Q('basket_laundry')], pots=[Q('counter_W'), (1, '@plant')],
 fletch=[(0, 'fletching_table')], stone=[(0, 'stonecutter[facing=F]')], hay=[(0, 'hay_block[axis=x]')], nightstand=[Q('nightstand_W')], wardrobe=[Q('wardrobe_low_W'), Q('wardrobe_high_W', 1)], jar=[(0, 'decorated_pot[facing=F]')], grind=[(0, 'grindstone[face=floor,facing=F]')], honey=[Q('skep')], honeyjars=[Q('counter_W'), Q('honey_jars', 1)],
 sack=[(0, '@sack')], wash=[Q('washstand')], toy=[Q('toy_horse')], cradle=[Q('cradle')], keg=[Q('keg')], churn=[Q('churn')], basket=[(0, '@basket')], crate=[(0, '@crate')], wood_=[Q('firewood')], bucket=[(0, '@small')], arms=[Q('weapon_rack')], saddle=[Q('saddle_stand')], fishrack=[Q('fish_rack')], cratefish=[Q('crate_fish')], armchair=[Q('armchair')])
q_ = lambda *a: [f'vaeloria:{k}[facing=F]' for k in a]
PICK = dict(food=q_('board_bread', 'board_cheese', 'jug', 'fruit_bowl', 'pie', 'mugs'), desk=q_('writing_set', 'open_book', 'book_pile', 'candlestick'), brew=q_('potions', 'mortar', 'potions'), plant=['potted_fern', 'potted_allium', 'potted_lily_of_the_valley']+q_('flowers_vase'), small=q_('bucket', 'broom', 'churn'),
 sack=q_('sack_flour', 'sack_potato', 'sack_pile'), basket=q_('basket_apples', 'basket_bread', 'basket_laundry'), crate=q_('crate_carrots', 'crate_cabbage', 'crate_fish'))
KITS = dict(kitchen=['smoker', 'sink', 'counter', 'cupboard', 'pantry'], small_kitchen=['smoker', 'counter', 'cupboard'], study=['books', 'bookdesk', 'books'], scribe=['maps', 'books', 'bookdesk', 'easel'], store=['pantry', 'crate', 'sack'], weaver=['loom', 'wheel', 'bolts', 'wool'],
 healer=['brew', 'pantry', 'brew', 'herbs'], miller=['sack', 'sack', 'sack', 'crate'], hunter=['fletch', 'arms', 'craft'], mason=['stone', 'craft', 'grind'], beekeeper=['honey', 'honeyjars', 'pantry', 'honey'], fisher=['fishrack', 'cratefish', 'sink', 'bucket'], baker=['smoker', 'counter', 'smoker', 'counter', 'basket'], night=['wardrobe', 'wash'], books=['books', 'bookdesk'], pot=['basket', 'bucket'],
 child=['toy', 'cradle'], tavern=['keg', 'keg', 'keg'], stable=['saddle', 'saddle', 'crate'], bakery=['counter', 'basket', 'sack'])
WALL = dict(kitchen=['shelf_plates_W', 'hook_pans', 'hook_garlic', 'shelf_jars_W'], healer=['hook_herbs', 'shelf_jars_W', 'hook_herbs', 'shelf_books_W'], study=['shelf_books_W', 'wall_map', 'mirror', 'wall_candle'], scribe=['wall_map', 'shelf_books_W', 'wall_map', 'wall_candle'], hunter=['hook_tools', 'coat_hooks', 'shelf_jars_W'], mason=['hook_tools', 'hook_tools', 'shelf_plates_W'],
 weaver=['coat_hooks', 'shelf_jars_W', 'mirror'], fisher=['hook_tools', 'coat_hooks', 'shelf_plates_W'], miller=['hook_tools', 'shelf_jars_W'], beekeeper=['shelf_jars_W', 'hook_herbs'], baker=['shelf_plates_W', 'hook_pans', 'shelf_jars_W'], night=['mirror', 'coat_hooks', 'shelf_books_W', 'wall_candle'], store=['shelf_jars_W', 'hook_garlic', 'hook_tools'], tavern=['shelf_plates_W', 'shelf_jars_W', 'wall_candle'])
class Room:
    """Vùng trong nhà (đã trừ tường). Bày đồ sát tường, không chặn cửa, cầu thang, cửa sổ."""
    def __init__(s, f, x0, z0, x1, z1, y, seed, h=3):
        s.f, s.x0, s.z0, s.x1, s.z1, s.y, s.h = f, x0, z0, x1, z1, y, h; s.r = random.Random(seed); s.used = set()
    def block(s, *cells): s.used.update(cells); return s
    def rect(s, x0, z0, x1, z1): s.used.update((x, z) for x in range(x0, x1+1) for z in range(z0, z1+1)); return s
    def door(s, x, z, side):
        dx, dz = VEC[opp(side)]
        for i in range(0, 3): s.used.add((x+dx*i, z+dz*i))
        return s
    def side(s, d):   # các ô sát tường phía d, hướng nhìn vào phòng là opp(d)
        if d == 'north': return [(x, s.z0) for x in range(s.x0, s.x1+1)]
        if d == 'south': return [(x, s.z1) for x in range(s.x0, s.x1+1)]
        if d == 'west': return [(s.x0, z) for z in range(s.z0, s.z1+1)]
        return [(s.x1, z) for z in range(s.z0, s.z1+1)]
    def win(s, c, d):
        dx, dz = VEC[d]; g = s.f.g(c[0]+dx, s.y+1, c[1]+dz); return 'pane' in g or 'glass' in g
    def run(s, d, n, tall=()):
        cells = s.side(d); ok = []
        for i in range(len(cells)-n+1):
            c = cells[i:i+n]
            if any(q in s.used for q in c): continue
            if any(k in tall and s.win(q, d) for k, q in enumerate(c)): continue
            ok.append(c)
        return ok
    def kit(s, name, sides=None, items=None):
        items = list(items or KITS[name]); sides = list(sides or s.r.sample(DIRS, 4))
        while items:
            tall = [i for i, k in enumerate(items) if any(dy >= 1 for dy, b in K[k]) and k not in ('counter', 'bookdesk', 'craft', 'brew', 'pots', 'honeyjars', 'maps')]
            for d in sides:
                o = s.run(d, len(items), tall)
                if o: c = s.r.choice([o[0], o[-1]]); [s.put(k, q, opp(d)) for k, q in zip(items, c)]; return True
            items.pop()
        return False
    def put(s, k, c, face):
        for dy, b in K[k]:
            if b[0] == '@': b = s.r.choice(PICK[b[1:]])
            s.f.p(c[0], s.y+dy, c[1], b.replace('_W[', '_%s[' % wood(s.f.s.trim)).replace('=F', '='+face))
        s.used.add(c)
    def bed(s, color=None, double=False, sides=None):
        color = color or s.r.choice(['red', 'blue', 'green', 'white', 'yellow', 'cyan', 'brown', 'light_gray'])
        for d in (sides or s.r.sample(DIRS, 4)):   # đầu giường sát tường d
            dx, dz = VEC[d]; o = [c for c in s.run(d, 2 if double else 1) if all((q[0]-dx, q[1]-dz) not in s.used for q in c)]
            if o:
                c = o[0] if s.r.random() < .5 else o[-1]
                for q in c: s.f.bed(q[0]-dx, s.y, q[1]-dz, d, color); s.used |= {q, (q[0]-dx, q[1]-dz)}
                for q in s.side(d):
                    if q not in s.used and any(abs(q[0]-e[0])+abs(q[1]-e[1]) == 1 for e in c): s.put('nightstand', q, opp(d)); break
                return True
        return False
    def hearth(s, sides=None, w=3):
        for d in (sides or s.r.sample(DIRS, 4)):
            o = [c for c in s.run(d, w) if not any(s.win(q, d) for q in c)]
            if o:
                c = o[len(o)//2]; m = c[w//2]; dx, dz = VEC[opp(d)]; s.f.hearth(m[0], m[1], s.y, opp(d), w, s.h)
                s.used |= set(c) | {(q[0]+dx, q[1]+dz) for q in c}; s.fire = (m, d); return m, d
        return None
    def table(s, m='spruce', long=False):
        """Bàn ở khoảng trống giữa phòng, có ghế, nến và đèn treo phía trên."""
        best = None
        for (w, d) in ((3, 1), (1, 3), (2, 1), (1, 2), (1, 1)) if not long else ((4, 1), (1, 4), (3, 1), (1, 3)):
            for x in range(s.x0+1, s.x1-w+1):
                for z in range(s.z0+1, s.z1-d+1):
                    c = [(a, b) for a in range(x, x+w) for b in range(z, z+d)]; ring = [(a, b) for a in range(x-1, x+w+1) for b in range(z-1, z+d+1)]
                    if any(q in s.used for q in c): continue
                    sc = sum(q not in s.used for q in ring)*1. + w*d*2 - abs(x+w/2-(s.x0+s.x1+1)/2) - abs(z+d/2-(s.z0+s.z1+1)/2)
                    if best is None or sc > best[0]: best = (sc, x, z, w, d)
            if best: break
        if not best: return False
        _, x, z, w, d = best; f = s.f; f.table(x, z, x+w-1, z+d-1, s.y, m); s.rect(x, z, x+w-1, z+d-1)
        ch = [((a, z-1), 'south') for a in range(x, x+w)] + [((a, z+d), 'north') for a in range(x, x+w)] if w >= d else [((x-1, b), 'east') for b in range(z, z+d)] + [((x+w, b), 'west') for b in range(z, z+d)]
        for (a, b), fc in ch:
            if (a, b) not in s.used and s.x0 <= a <= s.x1 and s.z0 <= b <= s.z1 and s.r.random() < .8: f.chair(a, s.y, b, fc, m); s.used.add((a, b))
        tops = [f'vaeloria:{k}[facing={s.r.choice(DIRS)}]' for k in ('candlestick', 'plates_soup', s.r.choice(['fruit_bowl', 'pie', 'flowers_vase']), 'mugs', 'board_bread')]; s.r.shuffle(tops)
        for (a, b), t in zip([(a, b) for a in range(x, x+w) for b in range(z, z+d)], tops):
            if t: f.p(a, s.y+1, b, t)
        s.lamp(x+w//2, z+d//2); return True
    def lamp(s, x=None, z=None):
        x = (s.x0+s.x1)//2 if x is None else x; z = (s.z0+s.z1)//2 if z is None else z; yy = s.y+s.h-1
        if s.f.g(x, yy, z) == 'air' and s.f.g(x, yy+1, z) != 'air': s.f.p(x, yy, z, 'lantern[hanging=true]')
    def walls(s, name, n=5):
        """Treo đồ lên tường trống ở tầm mắt, không đè cửa sổ, cửa ra vào hay đồ cao."""
        o = [(c, d) for d in DIRS for c in s.side(d)]; s.r.shuffle(o); k = 0; near = set()
        for c, d in o:
            if k >= n: return
            dx, dz = VEC[d]; back = s.f.g(c[0]+dx, s.y+1, c[1]+dz)
            if s.win(c, d) or back == 'air' or 'door' in back or 'log' in back and 0 or s.f.g(c[0], s.y+1, c[1]) != 'air' or s.f.g(c[0], s.y, c[1]) .endswith('stairs') or any(abs(c[0]-a)+abs(c[1]-b) < 2 for a, b in near): continue
            if 'stairs' in s.f.g(c[0], s.y, c[1]) or 'bed' in s.f.g(c[0], s.y, c[1]) and 0: continue
            it = WALL[name][k % len(WALL[name])]; s.f.p(c[0], s.y+1, c[1], f'vaeloria:{it}[facing={opp(d)}]'.replace('_W[', '_%s[' % wood(s.f.s.trim))); near.add(c); k += 1
    def curtains(s, color=None):
        color = color or s.r.choice(['red', 'blue', 'green', 'cream', 'plum'])
        for d in DIRS:
            dx, dz = VEC[d]
            for c in s.side(d):
                for yy in (s.y+2, s.y+1):
                    g = s.f.g(c[0]+dx, yy, c[1]+dz)
                    if 'pane' in g or 'glass' in g:
                        if s.f.g(c[0], yy, c[1]) == 'air': s.f.p(c[0], yy, c[1], f'vaeloria:curtain_{color}[facing={opp(d)}]')
                        break
    def rug(s, a=None, b=None):
        a = a or s.r.choice(['red', 'green', 'blue', 'brown', 'cyan', 'orange']); b = b or s.r.choice(['white', 'yellow', 'light_gray', 'gray'])
        free = [(x, z) for x in range(s.x0+1, s.x1) for z in range(s.z0+1, s.z1) if (x, z) not in s.used]
        for x, z in free:
            if s.f.g(x, s.y, z) == 'air': edge = not all((x+i, z+j) in free for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1))); s.f.p(x, s.y, z, f'{b if edge else a}_carpet')

def step(f, x0, x1, z, m='stone_brick', fill='cobblestone'):
    """Bậc thềm từ cửa xuống đất thật."""
    for x in range(x0, x1+1):
        for d in range(1, 6):
            g = f.ground(x, z-d+1)
            if g >= -d+1: break
            f.p(x, -d+1, z-d+1, stairs(m, 'south')); f.box(x, min(g, -d), z-d+1, x, -d, z-d+1, fill)
BLOOM = ('poppy', 'dandelion', 'cornflower', 'azure_bluet', 'oxeye_daisy', 'allium', 'pink_tulip')

def cottage(f, W=9, D=8, floors=2, trade='kitchen', seed=1, ridge='x', steep=False, jetty=False, chimney='east', porch=None, dormer=False, family=2, stone_ground=False, shed=None):
    """W, D là kích thước ngoài. Trả về dict các phòng để thêm đồ riêng."""
    r = random.Random(seed*7919); s = f.s; f.foundation(0, 0, W-1, D-1, clear=26); mid = W//2 if W % 2 else W//2-r.randint(0, 1); rooms = {}
    H1 = 4; f.storey(0, 1, 0, W-1, H1, D-1, wall=s.base if stone_ground or r.random() < .35 else None, every=4)
    if not stone_ground:
        for x in range(W):
            for z in (0, D-1): f.p(x, 1, z, s.base)
        for z in range(D):
            for x in (0, W-1): f.p(x, 1, z, s.base)
    f.box(1, 0, 1, W-2, 0, D-2, s.plank+'_planks'); f.box(1, H1, 1, W-2, H1, D-2, s.plank+'_planks')
    f.door(mid, 1, 0, 'north', hinge=r.choice(['left', 'right'])); step(f, mid-1 if W > 7 else mid, mid+1, -1)
    posts = {0, W-1, *range(4, W-2, 4)}
    def windows(y, z0, front=True, small=False):
        for side, zz in (('north', z0), ('south', D-1)):
            x = 1
            while x < W-1:
                w = 2 if x+1 < W-1 and x+1 not in posts and r.random() < .6 else 1; clash = side == 'north' and y == 2 and x <= mid+1 and x+w-1 >= mid-1
                if x not in posts and not clash and (side == 'north' or r.random() < .6) and not (chimney == side and x <= W//2 <= x+w-1 ):
                    f.window(x, y, zz, side, w, 1 if small else 2, shutters=r.random() < .7 and x-1 not in posts | {mid} or False)
                    if side == 'north' and r.random() < .75: f.flowerbox(x, y, zz, side, w, BLOOM)
                    x += w+1
                else: x += 1
        for side, xx in (('west', 0), ('east', W-1)):
            if side == chimney: continue
            for z in (2, D-3):
                if z % 4 and z < D-1 and z > 0: f.window(xx, y, z, side, 1, 1 if small else 2)
    windows(2, 0); ridge_y = H1+1; zf = 0
    if floors == 2:
        zf = -1 if jetty else 0
        if jetty:
            f.box(0, H1, -1, W-1, H1, -1, log(s.beam, 'x')); f.box(1, H1, 0, W-2, H1, 0, s.plank+'_planks')
            for x in sorted(posts): f.p(x, H1-1, -1, stairs(s.trim, 'south', 'top'))
        f.storey(0, H1+1, zf, W-1, H1+4, D-1, every=4); f.box(1, H1+4, zf+1, W-2, H1+4, D-2, s.plank+'_planks'); windows(H1+2, zf); ridge_y = H1+5
    top = f.gable(0, zf, W-1, D-1, ridge_y, ridge=ridge, steep=steep, over=1)
    # cửa sổ đầu hồi
    if ridge == 'z':
        c = (W-1)//2
        for zz, sd in ((zf, 'north'), (D-1, 'south')):
            f.box(c, ridge_y, zz, c, top-2, zz, log(s.post))
            if W >= 9:
                for x in (c-1, c+1): f.p(x, ridge_y+1, zz, s.glass)
    else:
        c = (zf+D-1)//2
        for xx, sd in ((0, 'west'), (W-1, 'east')):
            if sd != chimney: f.p(xx, ridge_y+1, c, s.glass)
    f.box(1, ridge_y-1, zf+1, W-2, ridge_y-1, D-2, s.plank+'_planks')
    # trong nhà
    R = Room(f, 1, 1, W-2, D-2, 1, seed, 3); R.door(mid, 1, 'north'); fire = R.hearth([chimney])
    if floors == 2:   # cầu thang sát tường đối diện lò sưởi hoặc tường sau
        sx = 1 if chimney != 'west' else W-2; z0 = D-2; n = 4
        f.box(sx, H1, z0-n+1, sx, H1, z0-1, 'air'); f.stairway(sx, 1, z0, 'north', n, s.trim, clear=3); R.rect(sx, z0-n, sx, z0)
        U = Room(f, 1, zf+1, W-2, D-2, H1+1, seed+1, 3); U.rect(sx, z0-n, sx, z0); rail = sx+1 if sx == 1 else sx-1
        for z in range(z0-n+1, z0+1): f.p(rail, H1+1, z, f'{s.trim}_fence'); U.used.add((rail, z))
        U.block((sx, z0-n), (sx, z0-n-1), (rail, z0-n)); U.bed(double=family > 1)
        for _ in range(max(0, family-2)): U.bed()
        U.kit('night'); U.kit('child') if family > 2 else U.kit(r.choice(['study', 'books'])); U.kit('pot'); U.rug(); U.lamp(); U.walls('night', 4); U.curtains(); rooms['up'] = U
    else: R.bed(sides=['south', 'west', 'east'], double=family > 1)
    R.kit('small_kitchen' if trade != 'kitchen' and trade != 'baker' else trade); R.kit(trade if trade not in ('kitchen', 'baker') else 'store'); R.table(s.trim); R.kit('pot'); R.kit('store', items=['wood_']) if fire else None; R.kit('store', items=['chest']); R.rug(); R.lamp(mid, 2); R.walls(trade if trade in WALL else 'kitchen', 3); R.walls('kitchen', 2); R.curtains(); rooms['down'] = R
    if fire:
        (cx, cz), d = fire; dx, dz = VEC[d]; f.chimney(cx+dx, cz+dz, f.ground(cx+dx, cz+dz) if not f.ground(cx+dx, cz+dz) > 0 else 0, top+1)
        for i in (-1, 1): a, b = VEC[cw(d)]; f.box(cx+dx*2+a*i*0, min(0, f.ground(cx+dx*2, cz+dz*2)), cz+dz*2, cx+dx*2, 3, cz+dz*2, RUBBLE); f.p(cx+dx*2, 4, cz+dz*2, stairs('cobblestone', opp(d)))
    if porch:
        f.box(mid-1, 4, -2, mid+1, 4, -1, slab(s.roof, 'bottom')) if not jetty else None
        for x in (mid-1, mid+1): f.p(x, 0, -2, s.base); f.box(x, 1, -2, x, 3, -2, f'{s.trim}_fence')
    f.p(mid+1, 3, -1 if not jetty else -1, f'lantern[hanging=true]') if jetty or porch else f.p(mid+1, 3, -1, f'{s.shutter}_trapdoor[facing=north,half=top,open=false]')
    if not (jetty or porch): f.p(mid+1, 2, -1, 'lantern[hanging=true]')
    f.mark('door', mid, 0, -2, 180); f.mark('inside', mid, 1, 3, 0); f.top = top; f.rooms = rooms; f.mid = mid
    return rooms

# ------------------------------------------------------------------ ngoài sân
def garden(f, x0, z0, x1, z1, crops=('wheat[age=7]', 'carrots[age=7]', 'potatoes[age=7]', 'beetroots[age=3]'), gate=None, seed=0, fence='spruce'):
    r = random.Random(seed); f.fence([(x0, z0), (x1, z0), (x1, z1), (x0, z1), (x0, z0)], fence, gate={gate} if gate else ())
    for x in range(x0+1, x1):
        c = crops[(x-x0)//2 % len(crops)]
        for z in range(z0+1, z1):
            y = f.ground(x, z)
            if (x-x0) % 5 == 3: f.p(x, y, z, 'water[level=0]' if z not in (z0+1, z1-1) else 'packed_mud') if (z-z0) % 4 == 2 else f.p(x, y, z, 'dirt_path')
            else: f.p(x, y, z, 'farmland[moisture=7]'); f.p(x, y+1, z, c if r.random() < .93 else None)
def path(w, pts, width=3, mat=PATH, edge=None, smooth_=True):
    """Lối đi bám mặt đất thật, mép không đều."""
    from scipy.ndimage import gaussian_filter1d
    P = [np.array(p, float) for p in pts]; L = []
    for a, b in zip(P, P[1:]): n = max(2, int(np.hypot(*(b-a))*2)); L += [a+(b-a)*i/n for i in range(n)]
    L = np.array(L+[P[-1]]); L = gaussian_filter1d(L, 5, axis=0, mode='nearest') if smooth_ and len(L) > 12 else L
    if w.dry: w.lines.append((L, width)); return
    done = set()
    for x, z in L:
        for i in range(-width, width+1):
            for j in range(-width, width+1):
                a, b = int(round(x))+i, int(round(z))+j; d = np.hypot(a-x, b-z)
                if d <= width/2+.35*h(a, 1, b)*1.6-.2: done.add((a, b))
    for a, b in done:
        y = w.ground(a, b)
        if y < 63 or (a, y, b) in w.b and 'stone' in w.b[a, y, b]: continue
        w.put(a, y, b, mat)
        for d in DIRS:      # chỗ lên bậc thì lát bậc đá thấp cho dễ đi (tránh đặt chặn trước cửa nhà)
            dx, dz = VEC[d]; c = (a+dx, b+dz)
            if not w.near_door(a, b, 3) and c in done and w.ground(*c) == y+1 and (a, y+1, b) not in w.b and (a-dx, b-dz) in done and w.ground(a-dx, b-dz) <= y:
                w.put(a, y+1, b, stairs('cobblestone' if h(a, 5, b) < .6 else 'stone_brick', d)); break
    return done
def retain(w, x0, z0, x1, z1, mat=COBBLE):
    """Kè đá ở chỗ đất trong làng rơi từ 2 khối trở lên, tránh hành lang cửa nhà và không rải đá rêu trên mặt cỏ phẳng."""
    if w.dry: return
    for x in range(x0, x1):
        for z in range(z0, z1):
            if w.near_door(x, z, 3): continue
            g = w.ground(x, z); lo = min(w.ground(x+a, z+b) for a, b in VEC.values())
            if g-lo >= 2 and g < 200 and (x, g, z) not in w.b:
                for y in range(max(lo+1, g-9), g): w.put(x, y, z, mat)
                if g-lo >= 3 and h(x, 6, z) < .25 and (x, g+1, z) not in w.b: w.put(x, g, z, 'mossy_cobblestone')
def tree(w, x, z, kind='oak', hgt=6, r=3, seed=0, y=None, leaves=None, lanterns=0):
    """Cây dựng tay: gốc loe, cành, tán không tròn đều."""
    if w.dry or any(a-3 < x < c+3 and b-3 < z < d+3 for a, b, c, d, _, _, rd in w.pads if not rd): return
    import trees
    near = [(a, b, c, d) for a, b, c, d, *_ in w.pads if a-14 < x < c+14 and b-14 < z < d+14]
    sp = {'oak': 'oak' if hgt > 6 else 'oak_small', 'birch': 'birch', 'spruce': 'spruce', 'dark_oak': 'oak_old' if hgt > 8 else 'oak', 'cherry': 'cherry'}[kind]; vs = trees.SPECIES[sp]; t = vs[(seed+x+z) % len(vs)]; rr = h(x, 0, z)
    y = w.ground(x, z)+1 if y is None else y; turn = int(rr*4)
    for (a, b, c), st_ in t.b.items():
        a, c = [(a, c), (-c, a), (-a, -c), (c, -a)][turn]; q = (x+a, y+b, z+c)
        if leaves and 'leaves' in st_: st_ = leaves+'_leaves[persistent=true]'
        if any(p0 < q[0] < p2 and p1 < q[2] < p3 for p0, p1, p2, p3 in near): continue
        if w.get(*q) == 'air' or 'leaves' not in st_ and w.get(*q) == 'dirt': w.put(*q, spin(st_, turn))
def scatter(w, x0, z0, x1, z1, density=.16, plants=None, seed=0, ok=None):
    plants = plants or [('grass', 14), ('fern', 2), ('dandelion', 1), ('poppy', 1), ('azure_bluet', 1), ('oxeye_daisy', 1), ('cornflower', 1)]; m = Mix(*plants, salt=seed+9)
    for x in range(x0, x1+1):
        for z in range(z0, z1+1):
            patchy = density*(.3+1.6*h(x//5, 0, z//5, seed))
            if h(x, 2, z, seed) < patchy:
                y = w.ground(x, z)
                if y >= 63 and (x, y, z) not in w.b and (x, y+1, z) not in w.b and BM[z+HALF, x+HALF] != 0 and RIVER[z+HALF, x+HALF] > .5 and (ok is None or ok(x, z)): w.put(x, y+1, z, m)
def bush(w, x, z, leaf='azalea_leaves', seed=0):
    if w.dry or w.near_door(x, z, 3): return
    if any(a-1 <= x <= c+1 and b-1 <= z <= d+1 for a, b, c, d, _, _, rd in w.pads if not rd): return
    y = w.ground(x, z)+1
    if w.b.get((x, y-1, z), '').split('[')[0] in ('dirt_path', 'stone_bricks', 'andesite', 'polished_andesite', 'cobblestone', 'gravel'): return
    for a, b, c in ((0, 0, 0), (1, 0, 0), (0, 0, 1), (-1, 0, 0), (0, 0, -1), (0, 1, 0), (1, 0, 1)):
        if (a, b, c) == (0, 0, 0) or h(x+a, b, z+c, seed) < .6:
            if not w.near_door(x+a, z+c, 2) and (x+a, y+b, z+c) not in w.b and w.ground(x+a, z+c)+1 <= y+b: w.put(x+a, y+b, z+c, leaf+'[persistent=true]')
def cart(f, x, y, z, load='hay_block[axis=x]'):
    for i in range(3): f.p(x+i, y+1, z, 'spruce_slab[type=bottom]'); f.p(x+i, y+1, z+1, 'spruce_slab[type=bottom]')
    for i in (0, 2):
        for zz, fc in ((z-1, 'north'), (z+2, 'south')): f.p(x+i, y, zz, f'spruce_trapdoor[facing={fc},half=bottom,open=true]')
    f.p(x, y, z, 'spruce_fence'); f.p(x, y, z+1, 'spruce_fence'); f.p(x+2, y, z, 'spruce_fence'); f.p(x+2, y, z+1, 'spruce_fence'); f.p(x+3, y+1, z, 'spruce_fence_gate[facing=north,open=true]')
    f.p(x, y+2, z, load); f.p(x+1, y+2, z+1, load); f.p(x, y+2, z+1, 'barrel[facing=up]')

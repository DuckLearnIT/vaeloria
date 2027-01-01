"""Địa danh của Aurelia ngoài Solbrook: Trại Lính Đào Ngũ, Cửa Đập Cổ, Mộ Cổ và gốc phong trắng, Tháp Canh Đổ và Trại Cướp Vách Đá,
Đầm Sậy với cửa Cống Ngầm Cổ, mỏ đá trắng và Mỏ Sắt Bỏ Hoang. Tọa độ khung gốc, bám theo sách lore của Hoa."""
from places import *
CAMP, DAM, TOMB, PALE_TREE, TOWER, CLIFF, PILLAR, OLDMILL, SEWER, HAMLET, QUARRY = (755, -447), (770, -79), (1006, 262), (1000, 292), (606, -322), (543, -372), (592, -196), (634, -396), (1106, 420), (1052, 404), (838, 296)
CHALK = Patch(('calcite', 6), ('diorite', 2), ('smooth_quartz', .6), ('polished_diorite', .8), cell=4); MOSSY = Patch(('mossy_stone_bricks', 3), ('stone_bricks', 3), ('mossy_cobblestone', 2), ('cracked_stone_bricks', 1), cell=3)
MUDBRICK = Patch(('mud_bricks', 4), ('mossy_stone_bricks', 2), ('packed_mud', 1), ('stone_bricks', 1.4), cell=3)
def yaw(name, w, x, z, y=None, a=0): return {name: [x+.5, (w.ground(x, z)+1) if y is None else y, z+.5, a]}
def flat(w, cx, cz, r, y=None, blend=8):
    if w.dry: y = y or w.natural(cx-r//2, cz-r//2, cx+r//2, cz+r//2); w.pad(cx-r, cz-r, cx+r, cz+r, y, blend, True)
def armor(f, x, y, z, face, *parts, nbt=''):
    a, b, c = f.pos(x, y, z); d = DIRS[(DIRS.index(face)+f.r) % 4]; it = ','.join('{id:"minecraft:%s",Count:1b}' % p if p else '{}' for p in parts)
    f.w.ent.append((a+.5, b, c+.5, '{id:"minecraft:armor_stand",Rotation:[%df,0f],Invulnerable:1b,NoBasePlate:1b,DisabledSlots:4144959,ArmorItems:[%s]%s}' % (dict(south=0, west=90, north=180, east=270)[d], it, nbt)))
def tent(f, x, z, L=5, c='white', c2='light_gray', hh=3, bedroll=True):
    """Lều chữ A dài theo z, cửa ở z nhỏ."""
    for k in range(L):
        m = c if k % 2 == 0 else c2
        for i in range(hh): f.p(x-hh+i, i, z+k, f'{m}_wool'); f.p(x+hh-i, i, z+k, f'{m}_wool')
        f.p(x, hh, z+k, f'{m}_wool'); [f.box(x-hh+i+1, i, z+k, x+hh-i-1, i, z+k, 'air') for i in range(hh-1)]
    f.box(x-hh+1, 0, z+L-1, x+hh-1, 0, z+L-1, f'{c2}_wool'); f.p(x, 1, z+L-1, f'{c2}_wool'); f.box(x, 0, z-1, x, hh, z-1, 'spruce_fence'); f.p(x, hh, z-1, 'spruce_fence')
    if bedroll: f.p(x-1, 0, z+2, F_('blankets', 'east')); f.p(x+1, 0, z+2, F_('blankets', 'west')); f.p(x+1, 0, z+1, F_('lantern_off_stand'))
# ------------------------------------------------------------------ Trại Lính Đào Ngũ
def trai(w):
    A = {}; cx, cz = CAMP; flat(w, cx, cz, 19); path(w, [(790, -396), (782, -414), (768, -424), (757, -430)], 2)
    if w.dry: return A
    G = w.ground(cx, cz); f = Frame(w, cx, G+1, cz)
    for a, b in disk(18):
        d = math.hypot(a, b)*(1-.12*h(cx+a, 0, cz+b))
        if d < 15: f.p(a, -1, b, Patch(('coarse_dirt', 4), ('packed_mud', 2), ('dirt_path', 3), ('grass_block', 2), cell=4)); [f.p(a, y, b, 'air') for y in range(0, 6)]
        an = math.degrees(math.atan2(b, a)) % 360
        if 16 <= math.hypot(a, b) < 17.4 and not 80 < an < 104 and not 205 < an < 226:     # hàng rào cọc nhọn, hở cửa chính và một quãng chưa làm xong
            g = f.ground(a, b)+1; n = 2+int(h(a, 4, b)*2); f.box(a, g-1, b, a, g+n-1, b, log('stripped_spruce_log')); f.p(a, g+n, b, 'pointed_dripstone[thickness=tip,vertical_direction=up]')
    # cổng: giáp cởi lại, đơn bỏ ngũ, biển phá phù hiệu
    for x in (-4, 4): f.box(x, 0, 16, x, 5, 16, log('spruce_log'))
    f.box(-5, 5, 16, 5, 5, 16, log('stripped_spruce_log', 'x')); f.p(-2, 4, 16, F_('lantern_off_hang')); f.p(2, 4, 16, 'lantern[hanging=true]')
    for i, (x, z, p) in enumerate(((-6, 18, ('iron_boots', 'iron_leggings', 'iron_chestplate', 'iron_helmet')), (-8, 19, ('', '', 'iron_chestplate', 'iron_helmet')), (-10, 18, ('iron_boots', '', 'chainmail_chestplate', '')), (6, 18, ('', 'iron_leggings', 'iron_chestplate', 'iron_helmet')), (8, 19, ('', '', 'iron_chestplate', '')))): g = f.ground(x, z)+1; armor(f, x, g, z, 'south', *p); f.p(x, g-1, z, 'coarse_dirt')
    g = f.ground(-5, 19)+1; f.p(-5, g, 19, 'barrel[facing=up]'); f.p(-5, g+1, 19, F_('notes', 'south')); f.p(-9, f.ground(-9, 20)+1, 20, F_('weapon_rack', 'south'))
    A.update(yaw('don_bo_ngu', w, cx-5, cz+19, G+1+g+1)); A.update(yaw('cong_trai', w, cx, cz+20, a=180))
    # bếp chung giữa trại
    for a, b in disk(2): f.p(a, -1, b, 'cobblestone')
    f.p(0, 0, 0, 'campfire[lit=true,facing=north]'); f.p(-1, 0, 0, 'spruce_fence'); f.p(1, 0, 0, 'spruce_fence'); f.box(-1, 1, 0, 1, 1, 0, 'chain[axis=x]'); f.p(3, 0, 1, 'cauldron')
    for x0, z0, x1, z1, ax in ((-3, 4, 0, 4, 'x'), (4, -2, 4, 1, 'z'), (-4, -3, -4, 0, 'z')): f.box(x0, 0, z0, x1, 0, z1, log('stripped_oak_log', ax))
    f.p(5, 0, 3, F_('sack_potato')); f.p(5, 0, 4, F_('crate_cabbage')); f.p(-5, 0, 3, F_('firewood', 'east')); f.p(3, 0, -4, F_('plates_soup')); f.p(3, -1, -4, 'spruce_planks')
    for x, z, r, L in ((-10, -8, 0, 5), (-3, -12, 0, 5), (10, -9, 0, 5), (-12, 4, 0, 4)): tent(f, x, z, L, *(('white', 'light_gray') if x != 10 else ('light_blue', 'white')))
    f.box(-10, 0, -10, -10, 4, -10, 'spruce_fence'); f.p(-10, 4, -10, 'white_banner[rotation=0]'); f.p(-10, 0, -10, 'spruce_fence')
    # lều đội trưởng: bàn bản đồ, ba trục sắt cối xay bị giữ
    f.box(7, 0, -3, 7, 3, -3, 'spruce_fence'); f.box(13, 0, -3, 13, 3, -3, 'spruce_fence'); f.box(7, 0, 2, 7, 3, 2, 'spruce_fence'); f.box(13, 0, 2, 13, 3, 2, 'spruce_fence')
    for x in range(6, 15):
        for z in range(-4, 4): f.p(x, 4+(1 if 1 < x-5 < 8 and -3 < z < 2 else 0), z, ('white' if (x+z//2) % 4 else 'gray')+'_wool')
    f.table(9, -1, 11, 0, 0, 'spruce'); f.p(9, 1, -1, F_('open_book', 'south')); f.p(10, 1, 0, 'vaeloria:candlestick[facing=north]'); f.p(11, 1, -1, F_('mugs')); f.chair(10, 0, 1, 'north', 'spruce'); f.p(13, 0, 0, F_('easel_map', 'west')); f.p(8, 0, -2, F_('axle_pile')); f.p(9, 0, -3, F_('axle_pile', 'east')); f.p(12, 0, -3, F_('crate_ore')); f.lamp(10, 4, -1, 1)
    f.mark('cuu_binh', 9, 0, 2, 0); A['truc_coi'] = [cx+8.5, G+1, cz-1.5, 0]
    # cái giếng họ đục lại, gạch niêm phong vứt bên cạnh
    for a, b in disk(2):
        e = (a, b) in set(rim(2)); f.box(-9+a, -6, 10+b, -9+a, -1, 10+b, MOSSY if e else 'water[level=0]' if True else None); f.p(-9+a, 0, 10+b, MOSSY if e else 'air')
    f.p(-9, -1, 10, 'water[level=0]'); [f.p(-9+a, -1, 10+b, 'air') for a, b in disk(1)]
    for x, z in ((-11, 10), (-7, 10)): f.box(x, 1, z, x, 3, z, 'oak_fence')
    f.box(-11, 4, 10, -7, 4, 10, log('stripped_oak_log', 'x')); f.p(-9, 3, 10, 'chain[axis=y]'); f.p(-9, 2, 10, F_('bucket'))
    for x, y, z in ((-6, 0, 8), (-6, 0, 9), (-5, 0, 8), (-6, 1, 8), (-13, 0, 11), (-13, 0, 12), (-12, 0, 13)): f.p(x, y, z, 'chiseled_stone_bricks' if y else 'stone_bricks')
    f.p(-5, 0, 10, F_('hammer_ground')); A['gieng_duc'] = [cx-8.5, G+2, cz+10.5, 0]
    # xe gạch xây giếng bị chặn lại
    cart(f, 8, 0, 9, 'stone_bricks'); cart(f, 3, 0, 11, 'stone_bricks'); f.p(12, 0, 11, 'stone_bricks'); f.p(12, 1, 11, 'stone_brick_slab[type=bottom]'); f.p(13, 0, 10, 'stone_bricks'); A['xe_gach'] = [cx+9.5, G+2, cz+9.5, 0]
    # chòi canh, giá giáo, dây phơi, luống rau
    for x in (12, 15):
        for z in (-14, -11): f.box(x, f.ground(x, z), z, x, 6, z, log('stripped_spruce_log'))
    f.box(11, 6, -15, 16, 6, -10, 'spruce_planks'); f.ring(11, 7, -15, 16, 7, -10, 'spruce_fence'); f.box(13, 1, -10, 13, 6, -10, 'ladder[facing=south]'); f.box(13, 0, -11, 13, 5, -11, 'spruce_planks'); f.p(13, 7, -10, 'air'); f.p(12, 7, -14, 'lantern[hanging=false]')
    f.mark('linh_canh', 13, 7, -13, 180); f.mark('linh_bep', 1, 0, 3, 180); f.mark('linh_ngoi', 2, 0, -3, 0); f.mark('linh_gieng', -7, 0, 12, 90)
    f.p(-14, 0, -2, F_('weapon_rack', 'east')); f.p(-14, 0, -1, F_('training_dummy', 'east')); f.box(-6, 0, -7, -6, 2, -7, 'spruce_fence'); f.box(-1, 0, -7, -1, 2, -7, 'spruce_fence'); f.box(-5, 2, -7, -2, 2, -7, 'chain[axis=x]')
    for x in (-5, -3, -2): f.p(x, 1, -7, f'{"white" if x != -3 else "brown"}_wall_banner[facing=south]')
    for x in range(-2, 3):
        for z in (7, 8): f.p(x, -1, z, 'farmland[moisture=7]'); f.p(x, 0, z, ('carrots[age=5]', 'potatoes[age=6]')[z % 2])
    f.box(-2, -1, 9, 2, -1, 9, 'packed_mud'); A.update({k: v for k, v in f.anchors.items()}); A['trai_dao_ngu'] = [cx+.5, G+1, cz+6.5, 180]; return A
# ------------------------------------------------------------------ Cửa Đập Cổ trên Sông Liễu
def cuadap(w):
    A = {}; cx, cz = DAM; Z0, Z1 = -100, -57; TOP = 76
    if w.dry: w.pad(cx-6, Z0-9, cx+8, Z0-1, 71, 9); w.pad(cx-6, Z1+1, cx+8, Z1+8, 71, 9)
    path(w, [(858, -66), (842, -90), (818, -102), (796, -108), (777, -106)], 3); path(w, [(777, -52), (790, -46), (806, -40)], 2)
    if w.dry: return A
    OLD = DARK; NEW = Patch(('stone_bricks', 5), ('polished_andesite', 2), ('mossy_stone_bricks', 1.2), ('cracked_stone_bricks', 1), cell=4)
    f = Frame(w, cx, 0, 0); GATES = (-86, -78, -70)
    for z in range(Z0, Z1+1):
        for x in range(-4, 6):
            g = w.ground(cx+x, z); batter = max(0, (TOP-8-0))        # mặt hạ lưu xoải dần xuống
            for y in range(min(g, 60)-4, TOP+1):
                lim = 3+max(0, (70-y)//4)
                if x <= min(lim, 5) and x >= -3-(y < 66): w.put(cx+x, y, z, OLD if y < 67+int(2*h(0, 1, z//4)) else NEW)
    f.box(-3, TOP+1, Z0, 3, TOP+1, Z1, 'polished_andesite')
    for z in range(Z0, Z1+1):
        for x in (-4, 4): f.p(x, TOP, z, stairs('stone_brick', 'east' if x < 0 else 'west', 'top')); f.p(x, TOP+1, z, NEW); f.p(x, TOP+2, z, 'stone_brick_wall' if z % 6 else 'chiseled_stone_bricks'); f.p(x, TOP+3, z, 'lantern[hanging=false]' if z % 12 == 0 else None)
        for y in range(TOP+2, TOP+6): f.box(-3, y, z, 3, y, z, 'air')
    for z, d, k in ((Z0-1, 'south', -1), (Z1+1, 'north', 1)):      # bậc đá lên mặt đập ở hai đầu
        for i in range(6):
            f.box(-4, 68, z+k*i, 4, 76-i, z+k*i, NEW); f.box(-3, 77-i, z+k*i, 3, 77-i, z+k*i, stairs('stone_brick', d)); f.box(-3, 78-i, z+k*i, 3, 83-i, z+k*i, 'air')
            for x in (-4, 4): f.p(x, 77-i, z+k*i, NEW); f.p(x, 78-i, z+k*i, 'stone_brick_wall')
    # ba cửa xả: cửa giữa kẹt, hai cửa bên chỉ còn rỉ nước
    for i, z in enumerate(GATES):
        f.box(-6, 60, z-2, 8, 68, z+2, 'air'); f.box(-6, 57, z-2, 8, 62, z+2, 'water[level=0]')
        for y in range(56, 72):
            for q in (-3, 3): f.box(-4, y, z+q, 5, y, z+q, OLD)
        f.box(-4, 69, z-2, 5, 69, z+2, OLD); [f.p(5, 69, z+q, 'polished_blackstone_brick_stairs[facing=west,half=top]') for q in range(-2, 3)]; f.p(5, 68, z-2, stairs('polished_blackstone_brick', 'north', 'top')); f.p(5, 68, z+2, stairs('polished_blackstone_brick', 'south', 'top'))
        drop = (64, 60, 63)[i]
        f.box(0, drop, z-2, 0, 68, z+2, CU); f.box(0, drop, z, 0, 68, z, 'waxed_oxidized_cut_copper'); f.box(0, 66, z-2, 0, 66, z+2, VERD)
        for q in (-1, 1): f.box(0, 70, z+q, 0, TOP, z+q, 'chain[axis=y]')
        f.p(5, 72, z, 'chiseled_polished_blackstone'); f.p(6, 72, z, F_('stele', 'east') if 0 else None)
        for q in (-1, 0, 1): f.p(6, 70, z+q, 'water[level=0]') if i != 1 else None       # rãnh tràn đổ thành thác nhỏ
    # nhà máy trục ở giữa: bánh răng lớn, ba ổ khóa, niêm phong triều đình
    y = TOP+2; f.box(-3, y, -82, 3, y+6, -74, 'air'); f.ring(-3, y, -82, 3, y+4, -74, NEW)
    for a, b in ((-3, -82), (3, -82), (-3, -74), (3, -74)): f.box(a, y, b, a, y+5, b, log('stripped_dark_oak_log'))
    for z in (-82, -74): f.box(-1, y, z, 1, y+2, z, 'air'); f.p(-1, y+2, z, stairs('stone_brick', 'west', 'top')); f.p(1, y+2, z, stairs('stone_brick', 'east', 'top'))
    f.s = Style(**SHINGLE, trim='dark_oak', wall=NEW); f.gable(-3, -82, 3, -74, y+5, ridge='z', over=1, wall=NEW); f.p(-3, y+2, -78, 'glass_pane'); f.p(3, y+2, -79, 'glass_pane'); f.p(3, y+2, -77, 'glass_pane')
    f.p(4, y+2, -78, 'vaeloria:water_wheel[facing=east,turning=false]') if 0 else None; f.box(-2, y, -80, -2, y+2, -76, CU); f.p(-1, y+1, -80, F_('valve_wheel', 'east')); f.p(-1, y+1, -78, F_('valve_wheel', 'east')); f.p(-1, y+1, -76, F_('valve_wheel', 'east')); f.box(-2, y+3, -78, 2, y+3, -78, 'chain[axis=x]'); f.p(2, y, -81, F_('crate_ore', 'west')); f.p(2, y, -75, F_('book_pile', 'west')); f.lamp(0, y+4, -78, 1)
    f.p(2, y, -78, 'iron_trapdoor[facing=west,half=bottom,open=false]'); f.p(2, y, -79, 'chain[axis=x]'); f.p(2, y, -77, 'chain[axis=x]'); A['hop_dap'] = [cx+2.5, y, -77.5, 90]
    f.sign(2, y+2, -80, 'west', ['Hầm đập đóng', 'Cấm mở', 'Lệnh Bạch Thành', '389 ĐT'], 'dark_oak'); A['truc_dap'] = [cx-.5, y+1, -77.5, 90]; A['cua_dap'] = [cx+.5, TOP+2, Z0+6.5, 0]; A['fx_dap'] = [cx+6.5, 63, -77.5, 0]
    # vực sâu sau đập và mái đền chìm nhìn thấy lờ mờ dưới nước
    px, pz = cx+27, -76
    for a, b in disk(10):
        d = math.hypot(a, b)/10; g = w.ground(px+a, pz+b)
        if g > 61: continue
        depth = int(18*(1-d**2.4)); fl = 62-max(63-g, depth)
        for q in range(fl+1, g+1): w.put(px+a, q, pz+b, 'water[level=0]')
        w.put(px+a, fl, pz+b, Patch(('gravel', 3), ('clay', 2), ('mossy_cobblestone', 1), ('deepslate', 1), cell=3)); w.put(px+a, fl-1, pz+b, 'deepslate')
        if d < .85 and h(px+a, 3, pz+b) < .1: [w.put(px+a, fl+1+q, pz+b, 'kelp_plant' if q < 4 else 'kelp[age=25]') for q in range(5)]
    e = Frame(w, px-3, 46, pz-3); W_ = 'dark_prismarine'; f_ = e
    for a, b in ((0, 0), (6, 0), (0, 6), (6, 6)): e.box(a, 0, b, a, 4, b, 'prismarine_wall[waterlogged=true]' if (a, b) == (6, 0) else 'prismarine_bricks')
    for i in range(4): [e.p(x, 5+i, z, W_) for x in range(-1+i, 8-i) for z in range(-1+i, 8-i) if x in (-1+i, 7-i) or z in (-1+i, 7-i)]
    e.p(3, 0, 3, 'chiseled_stone_bricks'); e.p(3, 1, 3, 'sea_lantern'); e.p(3, 9, 3, 'sea_lantern'); A['den_chim'] = [px+.5, 64, pz+.5, 0]
    # chòi của Harek ở bờ phía thị trấn: ông lão câu suông, thước đồng, xô không cá
    bx, bz = cx+16, -93; q = Frame(w, bx, 65, bz)
    for x in range(-1, 6):
        for z in range(-1, 9):
            for j in range(0, 5): q.p(x, j, z, 'air') if w.ground(bx+x, bz+z) < 65+j else None
            q.p(x, -1, z, 'spruce_planks' if z > 3 else Patch(('coarse_dirt', 2), ('dirt_path', 2), ('gravel', 1)))
            if z in (4, 8) and x in (-1, 5): q.box(x, -5, z, x, 0, z, log('stripped_spruce_log'))
    q.box(0, 0, -1, 4, 2, 2, 'air'); q.ring(0, 0, -1, 4, 2, 2, 'spruce_planks'); [q.box(a, 0, b, a, 2, b, log('stripped_oak_log')) for a in (0, 4) for b in (-1, 2)]; q.box(2, 0, 2, 2, 1, 2, 'air'); q.box(1, 0, 0, 3, 2, 1, 'air')
    for x in range(-1, 6): [q.p(x, 3, z, 'bamboo_mosaic_slab[type=bottom]') for z in range(-2, 4)]
    q.p(1, 0, 0, F_('blankets', 'east')); q.p(3, 0, 0, F_('book_pile')); q.p(3, 1, 1, F_('wall_map', 'west')) if 0 else None; q.p(3, 0, 1, F_('writing_set', 'west')) if 0 else None; q.p(5, 0, 3, 'lightning_rod[facing=up]'); q.p(5, 1, 3, 'lightning_rod[facing=up]'); q.p(0, 0, 4, F_('fish_rack')); q.p(3, 0, 7, F_('stool_spruce')) if 0 else None
    q.p(1, 0, 6, F_('bucket')); q.p(4, 0, 5, F_('keg', 'west')); q.p(-1, 1, 8, 'lantern[hanging=false]'); q.mark('harek', 2, 0, 8, 0); q.mark('harek_nha', 2, 0, 1, 180); A.update(q.anchors); return A
# ------------------------------------------------------------------ Mộ Cổ Kỵ Sĩ và gốc phong trắng
def phong(w):
    A = {}; cx, cz = TOMB; tx, tz = PALE_TREE
    if w.dry: w.pad(cx-11, cz-6, cx-1, cz+6, w.natural(cx-9, cz-5, cx-4, cz+5), 6); w.pad(tx-6, tz-6, tx+6, tz+6, w.natural(tx-4, tz-4, tx+4, tz+4), 8, True)
    path(w, [(958, 168), (972, 196), (986, 226), (994, 250), (997, 262)], 2); path(w, [(996, 268), (998, 280), (1000, 286)], 2)
    if w.dry: return A
    G = w.ground(cx-6, cz); f = Frame(w, cx, G+1, cz, 3) if 0 else Frame(w, cx, G+1, cz)     # cửa mộ nhìn về tây (x âm)
    for x in range(-11, 0):
        for z in range(-6, 7):
            if (x+5)**2/36+z*z/42 < 1: f.p(x, -1, z, Patch(('mossy_stone_bricks', 2), ('stone_bricks', 3), ('podzol', 2), ('coarse_dirt', 1), cell=3)); f.box(x, 0, z, x, 7, z, 'air')
    # mặt tiền đục vào sườn đồi
    f.box(0, -1, -6, 2, 7, 6, MOSSY); f.box(-1, 0, -5, -1, 0, 5, MOSSY); f.box(-1, 0, -1, -1, 0, 1, 'stone_brick_slab[type=bottom]')
    for z in (-5, -3, 3, 5): f.box(-1, 0, z, -1, 5, z, 'polished_andesite'); f.p(-1, 0, z, 'chiseled_stone_bricks'); f.p(-1, 6, z, stairs('stone_brick', 'east', 'top')); f.p(-1, 5, z, 'chiseled_stone_bricks')
    f.box(-1, 6, -6, 0, 6, 6, 'polished_andesite')
    for i in range(6): f.box(-1, 7+i//1 if 0 else 7+i, -6+i, 0, 7+i, 6-i, MOSSY if i < 5 else 'chiseled_stone_bricks')
    f.p(-2, 8, 0, 'iron_bars') if 0 else None; f.box(0, 0, -1, 2, 3, 1, 'air'); f.p(0, 3, -1, stairs('stone_brick', 'north', 'top')); f.p(0, 3, 1, stairs('stone_brick', 'south', 'top')); f.sign(-1, 4, 0, 'west', ['', 'Kỵ sĩ đời đầu', 'giữ đèn', ''], 'dark_oak') if 0 else None
    # lối dốc và phòng mộ
    f.box(3, -2, -2, 7, 4, 2, MOSSY); f.box(3, 0, -1, 7, 3, 1, 'air'); f.box(3, -1, -1, 7, -1, 1, BRICKF); shell(f, 8, 0, -5, 18, 6, 5, BRICK, BRICKF); f.box(7, 0, -1, 8, 3, 1, 'air'); f.box(7, -1, -1, 7, -1, 1, BRICKF)
    for x in (10, 16):
        for z in (-4, 4): f.box(x, 0, z, x, 6, z, 'polished_andesite'); f.p(x, 3, z, 'chiseled_stone_bricks')
    f.box(12, 0, -2, 15, 0, 2, 'polished_andesite_slab[type=bottom]'); f.p(13, 1, 0, F_('sarcophagus', 'west')); f.p(14, 1, 0, F_('sarcophagus', 'east')); f.p(13, 1, 0, 'stone_brick_slab[type=top]') if 0 else None
    f.p(17, 0, 0, 'polished_andesite'); f.p(17, 1, 0, F_('royal_armor', 'west')); f.p(17, 0, 1, 'polished_andesite'); f.p(17, 1, 1, F_('notes', 'west')); f.p(17, 0, -1, F_('altar_candles')); f.p(16, 0, 0, F_('flowers_vase'))
    for z, c in ((-3, 'white'), (3, 'blue')): f.p(18, 3, z, 'chiseled_stone_bricks'); f.p(17, 4, z, f'{c}_wall_banner[facing=west]')
    f.p(11, 0, -4, F_('weapon_rack', 'south')); f.p(15, 0, 4, 'decorated_pot'); f.p(12, 0, 4, F_('rusty_swords')); f.p(9, 0, 4, 'cobweb'); f.p(17, 5, -4, 'cobweb'); f.lamp(11, 6, 0, 1); f.lamp(16, 6, 0, 1)
    A['giap_vaelen'] = [cx+17.5, G+2, cz+.5, 90]; A['mo_co'] = [cx-4.5, G+1, cz+.5, 90]; A['mo_trong'] = [cx+10.5, G+1, cz+.5, 90]
    for i, z in enumerate((-4, 4)):      # tượng kỵ sĩ cầm đèn lồng đồng, một pho đã gãy
        f.p(-7, 0, z, 'chiseled_stone_bricks'); f.p(-7, 1, z, 'polished_andesite'); f.box(-7, 2, z, -7, 3 if i == 0 else 2, z, 'stone_brick_wall'); f.p(-7, 4, z, 'polished_andesite') if i == 0 else f.p(-8, 0, z+1, 'polished_andesite_slab[type=bottom]'); f.p(-8, 3, z, 'lantern[hanging=true]') if i == 0 else f.p(-6, 0, z, 'lantern[hanging=false]')
        if i == 0: f.p(-8, 4, z, 'iron_bars')
    # cây phong lá trắng duy nhất
    y = w.ground(tx, tz)+1
    for a, b in disk(7): w.put(tx+a, y-1, tz+b, Patch(('moss_block', 2), ('grass_block', 4), ('podzol', 1), cell=3)); [w.put(tx+a, y+j, tz+b, 'air') for j in range(0, 3)]; w.put(tx+a, y, tz+b, 'white_carpet') if h(a, 3, b) < .16 and math.hypot(a, b) > 1.5 else None
    import trees
    for (a, b, c), st_ in trees.SPECIES['maple_old'][0].b.items():
        q = (tx+a, y+b, tz+c); st_ = 'vaeloria:white_maple_leaves[facing=north]' if 'leaves' in st_ else st_.replace('dark_oak_log', 'birch_log').replace('dark_oak_wood', 'birch_wood')
        if b >= 0 and w.ground(q[0], q[2]) < q[1] or 'leaves' not in st_: w.put(*q, st_)
    w.put(tx-4, y, tz-1, F_('hammer_stele', 'west')); w.put(tx-5, y, tz, F_('altar_candles')); w.put(tx-5, y, tz-2, 'lily_of_the_valley'); [w.put(tx+a, y+j, tz+b, 'air') for a, b in ((-4, 0), (-6, -1), (-5, -1)) for j in (0, 1)]
    A['bia_phong'] = [tx-3.5, y, tz-.5, 90]; A['phong_trang'] = [tx-6.5, y, tz-.5, 270]
    # lối mòn của Hươu Gai: lá đỏ bị gai đóng hàng lên thân cây
    return A
# ------------------------------------------------------------------ Cao Nguyên Cối Gió
def coigio(w):
    A = {}; tx, tz = TOWER; cx, cz = CLIFF; px, pz = PILLAR
    if w.dry: w.pad(tx-8, tz-8, tx+8, tz+8, w.natural(tx-6, tz-6, tx+6, tz+6), 7, True); w.pad(cx-12, cz-9, cx+10, cz+9, w.natural(cx-8, cz-6, cx+8, cz+6), 6, True)
    steps(w, [(676, -388), (662, -378), (648, -366), (636, -350), (622, -338), (611, -331)], 2); steps(w, [(603, -331), (588, -350), (572, -362), (556, -369)], 2)
    mill = Frame(w, OLDMILL[0]+5, None, OLDMILL[1]+5, 2); windmill(mill, turning=False)
    if w.dry: return A
    x_, y_, z_ = mill.pos(5, 0, 5)       # cánh gỗ bị cào, mái thủng, lông chim ánh kim
    for a, b, c in ((3, 18, 4), (4, 19, 5), (3, 17, 5), (4, 18, 3), (2, 12, 6), (2, 11, 7), (8, 13, 5)): mill.p(a, b, c, 'air')
    for i, (a, b) in enumerate(((-2, 3), (12, 4), (4, -4), (9, 12), (-3, 9))): g = mill.ground(a, b); mill.p(a, g+1, b, ('cobweb', 'spruce_slab[type=bottom]', 'white_carpet', 'spruce_trapdoor[facing=north,half=bottom,open=false]', 'light_gray_carpet')[i])
    A['coi_hong'] = [x_+.5, y_+1, z_+.5, 0]
    # tháp canh đổ: ba tầng, tầng thượng có bàn cờ dở và hai thanh kiếm
    G = w.ground(tx, tz); f = Frame(w, tx, G+1, tz); S = Patch(('stone_bricks', 5), ('mossy_stone_bricks', 2), ('cracked_stone_bricks', 2), ('andesite', 1), cell=3); R = set(rim(5.4))
    for a, b in disk(5.4):
        an = math.atan2(b, a); top = 17+3.2*math.cos(an-.6)+1.6*h(tx+a, 1, tz+b)-(9 if -2.9 < an < -1.6 else 0); f.box(a, -4, b, a, -1, b, S)
        for y in range(0, 21): f.p(a, y, b, (S if y < top else 'air') if (a, b) in R else 'air')
        if (a, b) not in R:
            for y in (5, 11): f.p(a, y, b, 'spruce_planks' if h(a, y, b) > (.08 if y == 5 else .16) or b < -3 else 'air')
            f.p(a, 15, b, 'stone_brick_slab[type=top]' if h(a, 15, b) > .05 else 'air')
        if (a, b) in R and top > 17 and (a+b) % 2 == 0: f.p(a, int(top), b, 'stone_brick_wall')
    for y in (2, 8): [f.p(*q, 'air') for q in ((5, y, 0), (5, y+1, 0), (-5, y, 0), (-5, y+1, 0), (0, y, 5), (0, y+1, 5))]
    f.box(-1, 0, 5, 1, 2, 5, 'air'); f.box(-1, 0, 4, 1, 2, 4, 'air'); f.p(-1, 2, 5, stairs('stone_brick', 'west', 'top')); f.p(1, 2, 5, stairs('stone_brick', 'east', 'top')); f.box(-1, -1, 5, 1, -1, 7, S)
    for y0, y1, x, z, d in ((0, 5, 3, -3, 'west'), (6, 11, -3, 3, 'east'), (12, 15, 3, 2, 'west')): f.box(x, y0, z, x, y1, z, f'ladder[facing={d}]'); f.box(x+(1 if d == 'west' else -1), y0, z, x+(1 if d == 'west' else -1), y1, z, S)
    f.p(0, 0, 0, 'campfire[lit=false,facing=north]'); f.p(-3, 0, 1, F_('firewood', 'east')); f.p(-2, 0, -3, 'bone_block[axis=x]'); f.p(-1, 0, -3, F_('blankets')); f.p(2, 6, -3, F_('weapon_rack', 'south')); f.p(-3, 6, -2, F_('blankets', 'east')); f.p(-3, 6, -1, F_('blankets', 'east')); f.p(0, 6, -4, F_('crate_coal', 'south')); f.p(2, 12, -2, 'cobweb')
    f.p(0, 16, -1, 'spruce_fence'); f.p(0, 17, -1, F_('chessboard')); f.chair(-1, 16, -1, 'east', 'spruce'); f.chair(1, 16, -1, 'west', 'spruce'); f.p(0, 16, 2, F_('rusty_swords')); f.p(-3, 16, 1, F_('lantern_off_stand')); f.p(2, 16, -3, 'skeleton_skull[rotation=6]') if 0 else f.p(2, 16, -3, 'bone_block[axis=z]')
    A['ban_co'] = [tx+.5, G+18, tz-.5, 0]; A['hai_kiem'] = [tx+.5, G+17, tz+2.5, 0]; A['thap_canh'] = [tx+.5, G+1, tz+9.5, 180]; A['thap_dinh'] = [tx-1.5, G+17, tz+1.5, 200]
    for i, (a, b, s) in enumerate(((-7, 2, 'mossy_cobblestone'), (-8, 4, S), (-9, 1, S), (-6, 6, 'cobblestone_slab[type=bottom]'), (7, -5, S), (6, 7, 'stone_brick_stairs[facing=east,half=bottom]'), (-10, 5, 'mossy_stone_brick_slab[type=bottom]'))): g = f.ground(a, b)+1; f.p(a, g, b, s); f.p(a, g+1, b, s) if i in (1, 4) else None
    # trại cướp trên vách đá: sàn gỗ chìa ra vực, lều da, xe hàng cướp được
    G = w.ground(cx, cz); f = Frame(w, cx, G+1, cz)
    for a, b in disk(9): f.p(a, -1, b, Patch(('coarse_dirt', 4), ('stone', 2), ('gravel', 2), ('packed_mud', 1), cell=3)); f.box(a, 0, b, a, 5, b, 'air')
    f.p(0, 0, 0, 'campfire[lit=true,facing=north]'); [f.p(a, -1, b, 'cobblestone') for a, b in disk(1)]; tent(f, -6, -4, 5, 'brown', 'black'); tent(f, 1, -8, 4, 'brown', 'gray'); f.box(3, 0, 1, 3, 0, 3, log('stripped_oak_log', 'z')); f.box(-1, 0, 3, 1, 0, 3, log('stripped_oak_log', 'x'))
    cart(f, -5, 0, 5, 'hay_block[axis=x]'); f.p(5, 0, -4, F_('sack_pile')); f.p(6, 0, -4, F_('crate_ore')); f.p(6, 0, -3, F_('keg', 'west')); f.p(-2, 0, 6, F_('cloth_bolts')); f.p(-7, 0, 3, F_('weapon_rack', 'east')); f.chest(6, 0, -2, 'west'); f.nbt(6, 0, -2, '{Items:[{Slot:11b,id:"vaeloria:solbrook_iron",Count:5b},{Slot:13b,id:"vaeloria:hunter_stew",Count:2b},{Slot:15b,id:"vaeloria:willow_tonic",Count:2b}]}')
    for x in range(7, 14): [f.p(x, 0 if x > 8 else -1, z, 'spruce_planks' if h(x, 2, z) > .07 else 'spruce_slab[type=top]') for z in range(-3, 4)]
    for x in (9, 13):
        for z in (-3, 3): f.box(x, max(f.ground(x, z), -18), z, x, 1, z, log('stripped_spruce_log')); f.p(x, 2, z, 'lantern[hanging=false]' if x == 13 else 'spruce_fence')
    f.box(13, 1, -2, 13, 1, 2, 'spruce_fence'); f.box(10, 1, -3, 12, 1, -3, 'spruce_fence'); f.box(10, 1, 3, 12, 1, 3, 'spruce_fence'); f.box(11, 1, 0, 11, 4, 0, 'spruce_fence'); f.p(11, 5, 0, 'black_banner[rotation=4]')
    A['enc_vachda'] = [cx+.5, G+1, cz+2.5, 0]; A['trai_cuop'] = [cx+8.5, G+1, cz+5.5, 0]
    # cột đá Tổ Đại Bàng, đỉnh ở Y 150, chưa leo lên được
    base = min(w.ground(px+a, pz+b) for a, b in disk(7)); ROCK = Patch(('stone', 5), ('andesite', 3), ('tuff', 2), ('mossy_cobblestone', .6), cell=5)
    for a, b in disk(8):
        for y in range(w.ground(px+a, pz+b)-2, 150):
            t = (y-base)/(150-base); r = 6.8-3.4*math.sin(min(1, t*1.25)*math.pi*.62)+(1.8*max(0, t-.8)/.2)+1.1*(soft(px+a, pz+b+y, 5, 3)-.5)
            if math.hypot(a, b) <= r: w.put(px+a, y, pz+b, ROCK if y < 149 else 'grass_block' if h(a, 8, b) < .5 else ROCK)
    for a, b in rim(3.6): [w.put(px+a, 150+j, pz+b, log(('spruce_log', 'dark_oak_log', 'stripped_spruce_log')[int(h(a, j, b)*3)], 'x' if abs(b) > abs(a) else 'z')) for j in (0, 1) if j == 0 or h(a, 5, b) < .7]
    for a, b in disk(2.4): w.put(px+a, 150, pz+b, 'hay_block[axis=y]' if h(a, 1, b) < .7 else 'brown_wool')
    w.put(px, 151, pz, 'calcite'); w.put(px+1, 151, pz+1, F_('notes')); A['to_dai_bang'] = [px+.5, 151, pz+.5, 0]; A['chan_cot'] = [px-9.5, w.ground(px-10, pz)+1, pz+.5, 270]; return A
# ------------------------------------------------------------------ Đầm Sậy
def damsay(w):
    A = {}; sx, sz = SEWER; hx, hz = HAMLET
    if w.dry: w.pad(sx, sz-7, sx+22, sz+7, 71, 7); w.pad(hx-9, hz-8, hx+9, hz+8, 65, 7, True); return A
    f = Frame(w, sx, 62, sz)      # y=0 là mặt nước 62; miệng cống nhìn về tây
    for x in range(-8, 1):
        for z in range(-5, 6):
            for y in range(-2, 9): f.p(x, y, z, 'air' if y > 0 else 'water[level=0]' if y == 0 else 'mud' if h(x, y, z) < .7 else MUDBRICK)
    for z in range(-7, 8):
        for y in range(-3, 10):
            d = math.hypot(z, max(0, y-3)); inside = abs(z) <= 3 and y <= 3 or d <= 3.4
            if inside and y >= 0: continue
            ring_ = d <= 4.6 and y >= 3 or abs(z) == 4 and y < 4; f.box(0, y, z, 2, y, z, DARK if ring_ else MUDBRICK) if y < 9-abs(z)*.35 else None
    f.box(-1, 7, -4, -1, 7, 4, 'polished_blackstone_brick_slab[type=top]'); f.p(-1, 8, 0, 'chiseled_polished_blackstone')
    for z in range(-7, 8): f.p(1, -1, z, DARKF); f.box(3, -1, z, 16, -1, z, DARKF)
    for x in range(1, 16):      # lòng cống vòm gạch, nước ngập mắt cá
        for z in range(-5, 6):
            for y in range(-1, 9):
                d = math.hypot(z, max(0, y-3)); inn = (abs(z) <= 3 and y <= 3 or d <= 3.4) and y >= 0
                if inn: f.p(x, y, z, 'water[level=7]' if 0 else 'air')
                elif d < 5.4 or y < 3: f.p(x, y, z, DARK if x % 5 == 2 else MUDBRICK)
        [f.p(x, -1, z, 'water[level=0]' if abs(z) <= 1 else DARKF) for z in range(-3, 4)]; f.box(x, -2, -3, x, -2, 3, DARKF)
    f.box(2, -1, -3, 2, 6, 3, 'air'); f.box(2, -1, -1, 2, -1, 1, 'water[level=0]')
    # cửa cống gỉ khóa kín ở sâu bên trong, hai chậu dầu đã tắt
    for z in range(-3, 4):
        for y in range(0, 7):
            if math.hypot(z, max(0, y-3)) <= 3.4: f.p(12, y, z, CU if abs(z) == 3 or y in (0, 3, 6) else 'waxed_oxidized_cut_copper'); f.box(13, y, z, 15, y, z, DARK)
    f.p(11, 2, 0, F_('valve_wheel', 'west'))
    for z in (-3, 3): f.p(9, 0, z, 'polished_blackstone'); f.p(9, 1, z, 'cauldron')
    for x, z in ((5, -3), (7, 3)): f.p(x, 0, z, F_('engineer_bones', 'east')) if x == 5 else f.p(x, 0, z, F_('potions', 'north'))
    f.p(6, 0, 3, F_('crate_ore' if 0 else 'basket_laundry')); f.p(4, 0, 3, 'mossy_cobblestone_slab[type=bottom]'); f.p(5, 6, 0, 'cobweb'); f.p(3, 5, 0, F_('lantern_off_hang')); f.p(8, 4, -3, 'glow_lichen[north=true]') if 0 else None
    A['cua_cong'] = [sx+11.5, 64, sz+.5, 90]; A['cong_ngam'] = [sx-4.5, 63, sz+.5, 270]; A['fx_cong'] = [sx-3.5, 62, sz+.5, 0]
    # xóm bỏ hoang bên mép đầm: ba nhà sàn, một cái giỏ tre
    G = w.ground(hx, hz); q = Frame(w, hx, G+1, hz)
    for a, b in disk(9): q.p(a, -1, b, Patch(('mud', 3), ('packed_mud', 2), ('coarse_dirt', 2), ('grass_block', 2), ('light_gray_concrete_powder', 1), cell=3)); q.p(a, 0, b, F_('pale_wheat', DIRS[int(h(a, 5, b)*4)]) if h(a, 6, b) < .07 else 'dead_bush' if h(a, 6, b) < .11 else 'air')
    for i, (x, z, W, D) in enumerate(((-8, -7, 6, 5), (2, -8, 6, 6), (4, 3, 5, 5))):
        for a in (0, W-1):
            for b in (0, D-1): q.box(x+a, -1, z+b, x+a, 4-(a > 0 and i == 1), z+b, log('stripped_oak_log'))
        q.box(x, 1, z, x+W-1, 1, z+D-1, 'spruce_planks'); q.box(x+1, 1, z+1, x+W-2, 1, z+D-2, 'spruce_planks')
        for a in range(W):
            for b in range(D):
                e = a in (0, W-1) or b in (0, D-1); c = a in (0, W-1) and b in (0, D-1)
                if e and not c:
                    for y in (2, 3): q.p(x+a, y, z+b, ('mud_bricks' if y == 2 else 'spruce_planks') if h(x+a, y, z+b) > (.25 if y == 2 else .5) and not (b == D-1 and a in (2, 3)) else 'air')
                if h(x+a, 9, z+b) > (.35, .6, .45)[i]: q.p(x+a, 4 if e else 5, z+b, 'bamboo_mosaic_slab[type=bottom]')
        q.p(x+2, 0, z+D, 'spruce_stairs[facing=north,half=bottom]'); q.p(x+2, 1, z+D-1, 'spruce_planks')
    q.p(-6, 2, -5, F_('cradle')); q.p(-4, 2, -5, F_('potions')); q.p(-4, 1, -5, 'spruce_planks'); q.p(4, 2, -6, F_('blankets')); q.p(5, 2, -6, F_('blankets', 'east')); q.p(6, 2, 5, F_('toy_horse')); q.p(5, 2, 4, 'cobweb'); q.p(-7, 2, -4, 'cobweb'); q.p(-2, 0, -1, 'campfire[lit=false,facing=north]'); q.p(0, 0, 0, F_('stool_spruce')) if 0 else None
    for a, b in disk(1): q.p(-2+a, 0, 5+b, 'mossy_cobblestone' if (a, b) != (0, 0) else 'packed_mud'); q.p(-2, 0, 5, 'packed_mud'); q.p(-2, 1, 5, 'spruce_trapdoor[facing=north,half=bottom,open=false]')
    bx, bz = hx-8, hz+9
    for i in range(26):
        g = w.ground(bx-i//3, bz+i)
        if g <= 62: break
    bx, bz = bx-i//3, bz+i-1; g = w.ground(bx, bz)+1; w.put(bx, g, bz, F_('basket_laundry', 'south')); w.put(bx+1, g, bz, 'lantern[hanging=false]') if 0 else None; A['gio_tre'] = [bx+.5, g, bz+.5, 0]; A['xom_hoang'] = [hx+.5, G+1, hz+2.5, 180]
    # lối ván gỗ từ xóm tới miệng cống
    L = [(hx+9, hz+3), (hx+20, hz+9), (hx+30, hz+8), (hx+40, hz+14), (sx-5, sz)]; P = []
    for a, b in zip(L, L[1:]): n = int(math.dist(a, b)); P += [(round(a[0]+(b[0]-a[0])*i/n), round(a[1]+(b[1]-a[1])*i/n)) for i in range(n+1)]
    for i, (x, z) in enumerate(P):
        for k in (0, 1):
            g = w.ground(x, z+k); y = max(63, g+1)
            if g < 66 and h(x, 3, z+k) > .06: w.put(x, y, z+k, 'spruce_slab[type=bottom]' if y == 63 or g+1 == y else 'spruce_planks')
        if i % 6 == 0 and w.ground(x, z) < 63: [w.put(x, y, z-1, log('stripped_spruce_log')) for y in range(w.ground(x, z-1), 64)]; w.put(x, 64, z-1, F_('lantern_off_stand') if i % 12 else 'spruce_fence')
    A['enc_dam'] = [sx-14.5, max(63, w.ground(sx-15, sz-6)+1), sz-5.5, 0]
    return A
# ------------------------------------------------------------------ Mỏ đá trắng và Mỏ Sắt Bỏ Hoang
def moda(w):
    A = {}; X, Z = QUARRY; T_ = ((0, 13, 97), (13, 22, 104), (22, 31, 112), (31, 38, 120))
    if w.dry:
        for a, b, y in T_: w.pad(X+a, Z, X+b, Z+44, y, 0)
        w.pad(X-10, Z+4, X, Z+40, 96, 6)
    path(w, [(816, 344), (824, 336), (832, 326), (840, 318)], 4)
    if w.dry: return A
    for x in range(X-2, X+42):
        for z in range(Z-3, Z+49):
            g = w.ground(x, z); lo = min(w.ground(x+a, z+b) for a, b in VEC.values())
            for y in range(max(lo-1, g-40), g+1):
                if g-lo >= 2 or X <= x <= X+38 and Z <= z <= Z+44: w.put(x, y, z, CHALK if (y-97) % 4 or h(x//3, y, z//3) < .5 else 'smooth_quartz')
    f = Frame(w, X, 98, Z)
    for x in range(-8, 13): [f.p(x, w.ground(X+x, Z+z)-98, z, Patch(('calcite', 3), ('gravel', 2), ('diorite', 2), ('dirt_path', 1), cell=3)) for z in range(2, 43)]
    # khối đá đã cưa, cột đang đẽo dở, con lăn, bậc lên từng tầng
    for x, y, z, a, b, c in ((3, 0, 8, 2, 2, 3), (6, 0, 9, 2, 1, 2), (3, 0, 13, 3, 1, 2), (9, 0, 34, 2, 2, 2), (15, 7, 10, 2, 2, 2), (16, 7, 30, 3, 1, 2), (25, 15, 20, 2, 2, 3)): f.box(x, y, z, x+a-1, y+b-1, z+c-1, 'smooth_quartz' if (x+z) % 2 else 'polished_diorite')
    for i in range(9): f.p(2+i, 1, 24, 'quartz_pillar[axis=x]'); f.p(2+i, 0, 24, log('stripped_oak_log', 'z')) if i % 3 == 0 else None
    for i in range(7): f.p(12-6+i, i, 40, 0 and 'x' or stairs('quartz', 'east')); f.box(6+i, 0, 40, 6+i, i-1, 40, CHALK) if i else None; f.box(6+i, i+1, 40, 6+i, i+4, 40, 'air')
    for i in range(8): f.p(15+i, 7+i, 3, stairs('quartz', 'east')); f.box(15+i, 7, 3, 15+i, 6+i, 3, CHALK) if i else None; f.box(15+i, 8+i, 3, 15+i, 11+i, 3, 'air')
    for i in range(8): f.p(24+i, 15+i, 38, stairs('quartz', 'east')); f.box(24+i, 15, 38, 24+i, 14+i, 38, CHALK) if i else None; f.box(24+i, 16+i, 38, 24+i, 19+i, 38, 'air')
    # cần cẩu gỗ treo khối đá, giàn giáo, xe goòng
    f.box(11, 0, 17, 11, 11, 17, log('stripped_dark_oak_log')); f.box(3, 11, 17, 14, 11, 17, log('dark_oak_log', 'x')); f.p(10, 10, 17, 'dark_oak_fence'); f.p(9, 10, 17, 'dark_oak_fence'); f.box(5, 5, 17, 5, 10, 17, 'chain[axis=y]'); f.box(4, 3, 16, 5, 4, 17, 'smooth_quartz'); f.p(12, 1, 17, F_('valve_wheel', 'east')); f.p(14, 10, 17, 'cobblestone'); f.p(14, 12, 17, 'cobblestone')
    for x in (12,):
        for z in range(21, 28): f.box(x, 0, z, x, 5, z, 'scaffolding[bottom=false,distance=0]') if z in (21, 24, 27) else None; f.p(x, 6, z, 'spruce_slab[type=bottom]')
    cart(f, 0, 0, 30, 'smooth_quartz'); f.p(5, 0, 32, F_('tools_table')); f.p(5, -1, 32, 'spruce_planks'); f.p(4, 0, 20, F_('hammer_ground')); f.p(8, 0, 12, F_('bucket')); f.box(1, 0, 36, 4, 0, 36, log('stripped_oak_log', 'x')); f.p(2, 0, 38, 'campfire[lit=true,facing=north]'); f.p(3, 0, 38, F_('sack_pile'))
    f.mark('tho_da_a', 4, 0, 21, 90); f.mark('tho_da_b', 14, 7, 14, 90); f.mark('doc_cong', 1, 0, 34, 90)
    # cửa mỏ sắt đã đóng: khung gỗ, ván chắn, đường ray, đá sập, lông ánh kim
    f.box(4, 0, -3, 8, 4, 1, 'air'); [f.box(x, 0, z, x, 4, z, log('stripped_dark_oak_log')) for x in (4, 8) for z in (0, -4, -9)]; [f.box(4, 4, z, 8, 4, z, log('dark_oak_log', 'x')) for z in (0, -4, -9)]
    for z in range(-15, 0): [f.box(x, 0, z, x, 3, z, 'air') for x in (5, 6, 7)]; f.box(3, -1, z, 9, -1, z, Patch(('gravel', 2), ('stone', 3), ('andesite', 1))); [f.box(x, 0, z, x, 4, z, 'stone' if h(x, 1, z) < .8 else 'andesite') if z not in (-4, -9) else None for x in (4, 8)]; f.box(4, 4, z, 8, 5, z, 'stone') if z not in (-4, -9) else None; f.p(6, 0, z, 'rail[shape=north_south]') if h(6, 2, z) < .8 else None
    f.p(5, 1, 0, 'spruce_trapdoor[facing=south,half=bottom,open=true]'); f.p(5, 2, 0, 'spruce_trapdoor[facing=south,half=bottom,open=true]'); f.p(7, 2, 0, 'spruce_trapdoor[facing=south,half=bottom,open=true]'); f.p(7, 3, 0, 'spruce_slab[type=bottom]'); f.p(6, 3, 0, 'spruce_slab[type=bottom]')
    f.box(9, 1, 1, 9, 2, 1, 'dark_oak_planks'); f.p(9, 0, 1, 'dark_oak_planks'); f.sign(9, 2, 2, 'south', ['Mỏ sắt đã đóng', 'Cấm vào', 'Xưởng Đúc', 'Hoàng Gia'], 'dark_oak'); f.p(3, 0, 2, F_('crate_ore')); f.p(2, 0, 2, F_('crate_coal')); f.p(6, 0, 1, 'rail[shape=north_south]'); f.p(6, 0, 2, 'rail[shape=north_south]'); f.p(5, 0, -6, F_('crate_ore')); f.lamp(6, 3, -4, 0); f.p(7, 0, -11, F_('hammer_ground'))
    # khe nứt rộng chín khối, bờ bên kia có ánh đèn
    for x in range(-3, 16):
        for z in range(-36, -14):
            e = x in (-3, 15) or z in (-36,)
            for y in range(-26, 9):
                rift = -24 <= z <= -16 and y < 0; void = -1 <= y <= 6-abs(x-6)*.35 or rift
                f.p(x, y, z, 'air' if void and not e and not (y == -1 and not rift) else Patch(('stone', 4), ('deepslate', 2), ('tuff', 2), ('andesite', 1), cell=4))
            if -24 <= z <= -16 and not e: f.p(x, -26, z, 'water[level=0]' if h(x, 3, z) < .7 else 'deepslate'); f.p(x, -27, z, 'deepslate')
    for x in range(3, 10): f.p(x, 0, -15, 'dark_oak_fence') if x != 6 or 1 else None
    f.p(6, 0, -28, F_('crate_ore')); f.p(7, 0, -29, 'chest[facing=south]'); f.nbt(7, 0, -29, '{Lock:"mach"}'); f.p(4, 0, -27, 'lantern[hanging=false]'); f.p(9, 0, -30, F_('royal_armor', 'south')); f.p(11, 2, -35, 'iron_ore'); f.p(3, 3, -35, 'iron_ore')
    A.update(f.anchors); A['khe_nut'] = [X+6.5, 98, Z-13.5, 180]; A['mo_dong'] = [X+9.5, 99, Z+3.5, 0]; A['mo_da'] = [X+3.5, 98, Z+28.5, 90]; return A
def layout(w):
    A = {}
    for fn in (trai, cuadap, phong, coigio, damsay, moda): A.update(fn(w))
    return A

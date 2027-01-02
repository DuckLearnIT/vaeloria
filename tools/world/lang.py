"""Làng Solbrook mới: mặt bằng từng nhà vẽ bằng chữ. Mỗi hàm nhận Frame, mặt tiền nhìn về z=0."""
from matbang import *
from solbrook import *
def cua_mai(f, x0, y):
    """Cửa sổ mái rộng 4 khối nhô ra trước, mái nhỏ hai dốc riêng. x0 là cột trái, y là hàng chân mái của nhà."""
    f.box(x0, y, -1, x0+3, y+2, -1, f.s.wall); f.box(x0+1, y+1, -1, x0+2, y+1, -1, 'glass_pane')
    for x in (x0, x0+3): f.box(x, y, -1, x, y+2, -1, log(f.s.post))
    f.box(x0+1, y, 0, x0+2, y+1, 3, 'air')
    for z in range(-2, 4):
        if z >= 0: f.box(x0, y+1, z, x0, y+2, z, f.s.wall); f.box(x0+3, y+1, z, x0+3, y+2, z, f.s.wall)
        f.p(x0-1, y+2, z, stairs(f.s.trim, 'east')); f.p(x0+4, y+2, z, stairs(f.s.trim, 'west')); f.p(x0, y+3, z, stairs(f.s.trim, 'east')); f.p(x0+3, y+3, z, stairs(f.s.trim, 'west')); f.box(x0+1, y+4, z, x0+2, y+4, z, slab(f.s.trim)); f.box(x0+1, y+3, z, x0+2, y+3, z, f.s.trimblock)
def dau_hoi(f, W, D, mai, ridge='x', nho=0, kinh=True):
    """Khung gỗ và cửa sổ nhỏ ở hai đầu hồi của mái thường (không steep). Gọi ngay sau gable."""
    a0, a1 = (-nho, D-1) if ridge == 'x' else (0, W-1); g, d = (a0+a1)//2, (a1-a0+2)//2; P = lambda t, y, k, s: f.p(k, y, t, s) if ridge == 'x' else f.p(t, y, k, s); ax = 'z' if ridge == 'x' else 'x'
    for k in ((0, W-1) if ridge == 'x' else (-nho, D-1)):
        for y in range(mai, mai+d-2): P(g, y, k, log(f.s.post))
        for t in range(a0+3, a1-2): P(t, mai+2, k, log(f.s.beam, ax))
        for t in (g-3, g+3):
            for y in (mai, mai+1): P(t, y, k, log(f.s.post))
        if kinh: [P(t, mai+y, k, 'glass_pane') for t in (g-1, g+1) for y in (0, 1)]
def xuong_ren(f):
    """Xưởng rèn mở hai mặt của bản cũ, bê nguyên. Gọi bằng một khung riêng lệch sang trái 3 ô so với nhà mới."""
    f.foundation(9, 1, 17, 10, floor=Mix(('stone_bricks', 4), ('cobblestone', 3), ('andesite', 2), ('cracked_stone_bricks', 1)), clear=9)
    # ---- xưởng rèn mở hai mặt
    for x, z in ((17, 1), (17, 5), (17, 10), (13, 1)): f.box(x, 1, z, x, 4, z, log('stripped_dark_oak_log')); f.p(x, 1, z, 'chiseled_stone_bricks')
    f.box(9, 5, 1, 17, 5, 1, log('dark_oak_log', 'x')); f.box(17, 4, 1, 17, 4, 10, log('dark_oak_log', 'z')); f.box(9, 4, 1, 17, 4, 1, log('dark_oak_log', 'x')); f.box(9, 5, 1, 17, 5, 1, 'air')
    f.box(9, 1, 10, 17, 3, 10, RUBBLE); f.box(9, 4, 10, 17, 4, 10, log('dark_oak_log', 'x')); f.box(17, 1, 6, 17, 2, 9, RUBBLE); f.box(17, 3, 6, 17, 3, 9, 'dark_oak_fence')
    for x in range(9, 19):   # mái thoải lợp ngói, cao phía nhà
        yy, t = divmod(13-(x-9), 2); y = 0+yy
        f.box(x, y, 0, x, y, 11, slab('deepslate_tile', 'top' if t else 'bottom'))
        for zz in (0, 11): f.p(x, y, zz, slab('dark_oak', 'top' if t else 'bottom'))
        for zz in (1, 10): f.box(x, 4 if zz == 1 else 4, zz, x, y-1, zz, RUBBLE if zz == 10 else log('dark_oak_log', 'x')) if y > 4 and x < 18 else None
    # lò lớn và ống khói
    f.box(11, 1, 8, 15, 1, 9, 'bricks'); f.box(11, 2, 9, 15, 3, 9, 'bricks'); f.box(12, 1, 8, 14, 1, 8, 'polished_blackstone_bricks'); f.box(12, 1, 9, 14, 1, 9, 'magma_block'); f.p(13, 1, 8, 'magma_block')
    f.box(12, 2, 9, 14, 3, 9, 'air'); f.p(12, 2, 9, 'campfire[facing=north,lit=true]'); f.p(13, 2, 9, 'campfire[facing=north,lit=true]'); f.p(14, 2, 9, 'campfire[facing=north,lit=true]')
    f.p(11, 2, 8, 'polished_blackstone_brick_wall'); f.p(15, 2, 8, 'polished_blackstone_brick_wall'); f.box(11, 3, 8, 15, 3, 8, stairs('brick', 'south', 'top')); f.box(11, 4, 8, 15, 4, 9, 'bricks')
    f.box(12, 5, 9, 14, 8, 10, Mix(('bricks', 5), ('stone_bricks', 1), ('granite', 1))); f.box(12, 4, 10, 14, 7, 10, 'bricks'); f.box(12, 9, 9, 14, 12, 10, 'bricks'); f.chimney(12, 9, 13, 21, Mix(('bricks', 6), ('granite', 1), ('stone_bricks', 1)), 2, 2)
    f.p(13, 1, 5, log('dark_oak_log')); f.p(13, 2, 5, 'anvil[facing=north]'); f.p(10, 1, 9, 'blast_furnace[facing=north,lit=true]'); f.p(9, 1, 9, 'smithing_table'); f.p(10, 1, 8, 'air')
    f.p(16, 1, 9, 'vaeloria:trough[facing=north]'); f.p(16, 1, 7, 'grindstone[face=floor,facing=west]'); f.p(11, 1, 7, 'vaeloria:bellows[facing=north]'); f.p(9, 2, 8, 'vaeloria:hook_tools[facing=east]'); f.p(9, 2, 4, 'vaeloria:hook_tools[facing=east]'); f.p(9, 1, 3, 'vaeloria:weapon_rack[facing=east]')
    f.p(9, 1, 6, 'vaeloria:desk_dark_oak[facing=east]'); f.p(9, 2, 6, 'vaeloria:tools_table[facing=east]'); f.p(9, 1, 7, 'barrel[facing=east]'); f.p(9, 1, 5, 'vaeloria:crate_coal[facing=east]'); f.p(16, 1, 6, 'vaeloria:crate_ore[facing=west]'); f.p(16, 1, 2, 'vaeloria:firewood[facing=west]'); f.p(16, 1, 3, 'vaeloria:crate_coal[facing=west]')
    f.lamp(11, 5, 4, 1); f.lamp(15, 3, 3, 0)
    # sân: đống củi, xe chở quặng
    y = f.ground(19, 6)+1
    for z in range(6, 10): f.box(19, y, z, 19, y+(1 if z in (7, 8) else 0), z, log('spruce_log', 'x'))
    for z in (1, 3): f.p(19, f.ground(19, z)+1, z, 'spruce_trapdoor[facing=east,half=bottom,open=true]')
    f.mark('garrick', 13, 1, 6.0, 180); f.mark('garrick_cot', 13, 1, 1.72, 0); f.mark('lo_ren', 13, 1, 7, 0); f.mark('mang_toi', 16, 1, 9, 0); f.mark('thanh_sat', 16, 1, 6, 0); f.mark('sau_be_than', 10, 1, 7, 270); f.mark('garrick_chan', 15, 1, 2, 180); f.mark('ben_garrick', 12.2, 1, 3.4, 180); f.mark('bua_ren', 11, 1, 6, 0); f.p(11, 1, 6, None); f.sw('bua_ren', 'garrick_ngu !p_bua', 11, 1, 6, 'air', 'vaeloria:hammer_ground[facing=north]'); f.mark('cot_ren', 17, 1, 5, 90); f.mark('forge_anvil', 13, 2, 5, 0)
def lo_ren(f):
    """Lò Rèn Garrick, 21x12: nhà 12x12 (quán, bếp, buồng Garrick, gác người học việc) cộng xưởng mở 9x10 ở bên phải."""
    f.s = Style(wall=PLASTER, base=RUBBLE, post='stripped_dark_oak_log', beam='dark_oak_log', roof='deepslate_tile', roofblock='deepslate_tiles', trim='dark_oak', plank='spruce', door='dark_oak', shutter='dark_oak')
    y2, mai = than(f, 12, 12, 6, 5, nho=1, clear=34); thang_l(f, 9, 9, 1, 3, 3, 'east', 'north')
    mat_bang(f, 1, """
#WWW|DD|WWW#
#A...oo...l#
#A...oo....D
#.....*....#
Wkkkkkkk...#
Wy........x#
#%%%%+%%%SS#
#s..cc..*SS#
Wq..tt...SS#
#p..ooSSSSS#
#u..ooSSSSS#
#WW|D|####W#
""", cao=5, huong={'k': 'north'}, rem='green', ten='lò rèn tầng 1')
    mat_bang(f, y2, """
###WW##WW###
#m........l#
#c..rrrr..l#
W...rrrr..iW
W...rrrr*..#
#........ooW
#........ooW
#w......fOO#
#Bb.....fOO#
#n.....ffOO#
#xz...fOOOO#
#x....fOOOO#
###WW|##W###
""", goc=(0, -1), cao=4, tham=('light_gray', 'brown'), rem='green', ten='lò rèn tầng 2')
    f.gable(0, -1, 11, 11, mai, ridge='z', steep=False)
    for zz in (-1, 11): f.box(5, mai+1, zz, 6, mai+2, zz, 'glass_pane'); f.box(2, mai+3, zz, 9, mai+3, zz, log('dark_oak_log', 'x')); [f.box(x, mai, zz, x, mai+2, zz, log('stripped_dark_oak_log')) for x in (4, 7)]
    # gác của bạn: thang leo sát tường tây, giường nhìn ra Cây Đèn
    for y in range(y2, mai+1): f.p(5, y, 10, 'ladder[facing=north]')
    f.bed(5, mai, 2, 'north', 'brown'); f.p(6, mai, 1, 'vaeloria:nightstand_dark_oak[facing=south]'); f.chest(7, mai, 1, 'south', items=[('bread', 3), ('leather', 2)]); f.p(4, mai, 8, 'cartography_table'); f.p(7, mai, 8, 'vaeloria:training_dummy[facing=north]'); f.lamp(5, mai+4, 5); f.mark('apprentice_bed', 6, mai, 4, 180)
    [f.p(x, mai, 10, 'dark_oak_fence') for x in (4, 6)]
    step(f, 4, 7, -1); f.p(4, 0, 12, stairs('stone_brick', 'north')); f.p(4, -1, 12, 'cobblestone')
    for x in (1, 8): f.flowerbox(x, 2, 0, 'north', 3, BLOOM)
    f.sign(2, 4, -1, 'north', ['Lò Rèn', 'Garrick', 'thợ rèn trưởng', 'Solbrook'], 'dark_oak', True)
    for x in (4, 7): f.p(x, 4, -1, 'lantern[hanging=true]')
    f.show(1, 3, 3, 'east', 'iron_sword', 1); f.show(3, 3, 5, 'north', 'iron_axe') ; f.show(10, 3, 3, 'west', 'shield'); f.show(10, 2, 4, 'west', 'iron_pickaxe')
    f.entity(10, 1, 4, 'armor_stand', 'west', 'ShowArms:1b,NoBasePlate:1b,DisabledSlots:4144959,ArmorItems:[{id:"minecraft:iron_boots",Count:1b},{id:"minecraft:iron_leggings",Count:1b},{id:"minecraft:iron_chestplate",Count:1b},{id:"minecraft:iron_helmet",Count:1b}]')
    f.mark('forge_door', 5, 0, -3, 180)
def quan_tro(f):
    """Quán Trọ Đèn Lồng, 22x16: đại sảnh, quầy chữ L, bếp kín có cửa hậu và nắp hầm, lầu bốn phòng và góc đọc."""
    f.s = OAKY(base=RUBBLE, post='stripped_spruce_log', beam='spruce_log', roof='brick', roofblock='bricks', trim='spruce', plank='spruce', door='spruce', shutter='dark_oak')
    y2, mai = than(f, 22, 16, 6, 5, nho=1, clear=34)
    thang_l(f, 1, 13, 1, 3, 3, 'west', 'north', m='dark_oak', lan='spruce_fence')
    mat_bang(f, 1, '''
##WW|WW|##DD##|WW|WW##
#i........oo........KW
#..ctttc..oo..kkk...K#
#h............k.....K#
#H......*.....k..1..KW
#h............k.....KW
#..ctttc.2....k..*..K#
W.............k......#
W............%%%%+%%%#
#........*...%s....qp#
#SS..ctttc...%s......#
#SS...ccc....%.tt*...D
#SS5j........%.tt...y#
#SSSSSoo..3..%......y#
#SSSSSoo.4...%gggxuyy#
##WW###W##W##|##W##W##
''', moc={'1': ('innkeeper', 90), '2': ('inn_guest', 180), '3': ('inn_ghe', 0, 'north'), '4': ('inn_ghe2', 180, 'north'), '5': ('inn_nhac', 90)}, cao=5, huong={'k': 'east', 'e': 'east'}, rem='red', ten='quán trọ tầng 1')
    mat_bang(f, y2, '''
###WW##|##WW##|##WW###
#nB..lm%nB..lm%nB..lm#
#.b...c%.b...c%.b...c#
W......%......%......W
Ww.rr..%w.rr..%w.rr..W
#w.rr*.%w.rr*.%w.rr*.#
#..1..a%.....a%.....a#
#%%%%+%%%%+%%%%%%+%%%#
#..........*.........W
Woo.............*....W
Woo.........%%%%+%%%%#
#OOf..ll*ll.%m......n#
#OOf..e..e..%c....bB.#
#OOff..rr...%..*.....#
#OOOOf.rr...%........#
#OOOOf.i..i.%w.a.....#
##WW###WW###|##WW##W##
''', goc=(0, -1), moc={'1': ('inn_bed', 0)}, cao=4, rem='cream', ten='quán trọ tầng 2', seed=3)
    top = f.gable(0, -1, 21, 15, mai, ridge='x', steep=False); ong_khoi(f, top+2); dau_hoi(f, 22, 16, mai, nho=1)
    for x0 in (4, 15): cua_mai(f, x0, mai)
    # hầm rượu: nắp trong bếp, vách sau có gạch lạ của vương đô và hơi lạnh
    b = ham_nho(f, 14, 9, 20, 14, 19, 9); f.box(14, b, 14, 18, b+1, 14, 'vaeloria:keg[facing=north]'); f.p(20, b, 14, 'vaeloria:crate_cabbage[facing=west]'); f.p(20, b, 12, 'barrel[facing=up]'); f.p(17, -2, 11, 'lantern[hanging=true]')
    f.box(13, b, 10, 13, b+2, 12, 'cracked_stone_bricks'); f.box(13, b+1, 11, 13, b+1, 11, 'waxed_oxidized_cut_copper'); f.p(14, b, 11, 'light_gray_carpet')
    step(f, 9, 12, -1); f.sign(13, 4, -1, 'north', ['Quán Trọ', 'Đèn Lồng', 'súp củ cải nóng', ''], 'dark_oak', True)
    for x in (9, 12): f.p(x, 4, -1, 'lantern[hanging=true]')
    for x in (2, 5, 15, 18): f.flowerbox(x, 2, 0, 'north', 2, BLOOM)
    for x in (2, 17):
        y = f.ground(x, -4)+1; f.p(x, y, -4, 'spruce_fence'); f.p(x, y+1, -4, 'spruce_pressure_plate'); f.p(x-1, y, -4, stairs('spruce', 'west')); f.p(x+1, y, -4, stairs('spruce', 'east'))
    f.p(22, 0, 11, stairs('cobblestone', 'west')); f.box(22, min(-1, f.ground(22, 11)), 11, 22, -1, 11, 'cobblestone')
    f.mark('inn_door', 10, 0, -3, 180); f.mark('inn_them', 13, 0, -2, 180)
def bau_lo(f, x0, zc, dinh):
    """Bầu lò vòm gạch 5x5 áp hông nhà: miệng lò ở (x0, zc), trong có lửa, ống khói gạch đỏ tới độ cao dinh."""
    B = Mix(('bricks', 7), ('granite', 1)); xc = x0+2
    for a in range(-2, 3):
        for b in range(-2, 3):
            for y in range(min(0, f.ground(xc+a, zc+b)), 6):
                d = math.hypot(a, b, max(0, y-2)*1.05)
                if y <= 0 or d < 2.9: f.p(xc+a, y, zc+b, B if y <= 0 or d > 1.55 else 'air')
    f.box(x0-1, 1, zc, x0, 2, zc, 'air'); f.p(x0-1, 1, zc, stairs('brick', 'east')); f.p(x0, 1, zc, 'bricks'); f.p(x0, 2, zc, 'air')
    for a in (0, 1): f.p(xc+a, 1, zc, 'campfire[facing=north,lit=true]')
    f.chimney(xc+1, zc, 5, dinh, B, 1, 1)
def lo_banh(f):
    """Lò Bánh Vỏ Tro, 15x12 cộng bầu lò gạch 5x5 ở hông phải: quầy trước, bàn nhào giữa, kho bột bên trái, lầu ở."""
    f.s = OAKY(roof='brick', roofblock='bricks', trim='spruce'); y2, mai = than(f, 15, 12, 6, 5, clear=32); thang_l(f, 12, 9, 1, 3, 3, 'east', 'north', m='spruce', lan='spruce_fence')
    mat_bang(f, 1, """
#WWWW|DD|WWWW##
#C....oo.....C#
#C....oo.....M#
W.kkkkkkk.....W
Wi...1..*.....#
#.....ttt.....=
#.....ttt...SS#
#%%%%%%...*.SS#
#ggg..%.....SS#
W.....+ooSSSSSW
#ggyy.%ooSSSSS#
##WW###D##WW###
""", moc={'1': ('inside', 180)}, cao=5, huong={'k': 'north'}, rem='red', ten='lò bánh tầng 1')
    mat_bang(f, y2, """
#WW##|WWW|##WW#
#BBn.w%.......#
#bb...%..ccc..W
W.....+..ttt..W
#.rr..%.....oo#
#%%%%%%.*...oo#
#B.w..%....fOO#
Wb....+....fOO#
#n....%...ffOO#
#Bb.n.%..fOOOO#
#.....%u.fOOOO#
##WW###WW##WW##
""", cao=4, rem='cream', ten='lò bánh tầng 2')
    top = f.gable(0, 0, 14, 11, mai, ridge='x'); dau_hoi(f, 15, 12, mai); bau_lo(f, 15, 5, top+3)
    for x in range(1, 14):          # mái hiên vải sọc đỏ trắng
        for z, y in ((-1, 5), (-2, 4)): f.p(x, y, z, '%s_wool' % ('red' if x % 2 else 'white')) if z == -1 else f.p(x, y, z, '%s_carpet' % ('red' if x % 2 else 'white'))
    for x in (1, 13): f.box(x, 0, -2, x, 3, -2, 'spruce_fence')
    step(f, 5, 8, -1); f.p(7, 0, 12, stairs('cobblestone', 'north')); f.p(7, -1, 12, 'cobblestone')
    f.sign(4, 4, -1, 'north', ['Lò Bánh', 'Vỏ Tro', '', ''], 'oak', True); f.p(10, 4, -1, 'lantern[hanging=true]'); f.mark('door', 6, 0, -3, 180); f.mid = 6
def nha_kinh(f, x0, z0, x1, z1):
    """Nhà kính khung gỗ: lòng trồng thuốc, mái kính một dốc dựa vào tường nhà."""
    f.foundation(x0, z0, x1, z1, floor='coarse_dirt', clear=7)
    for x in range(x0, x1+1):
        h_ = 3+(x-x0)//2
        for z in range(z0, z1+1):
            canh = x == x0 or z in (z0, z1); cot = z in (z0, z1) and x in (x0, x1-1) or x == x0 and z == (z0+z1)//2
            if canh: f.p(x, 1, z, f.s.base); f.box(x, 2, z, x, h_, z, log('stripped_spruce_log') if cot else 'glass')
            f.p(x, h_+1, z, slab('spruce') if z in (z0, z1) else 'glass')
    zc = (z0+z1)//2
    for x in range(x0+1, x1+1):
        for z in range(z0+1, z1):
            if z != zc: f.p(x, 1, z, ('moss_block', 'grass_block')[(x+z) % 2]); f.p(x, 2, z, ('fern', 'allium', 'sweet_berry_bush[age=2]', 'lily_of_the_valley', 'blue_orchid')[(x*2+z) % 5])
            else: f.p(x, 0, z, 'packed_mud')
    f.p(x1-1, 4, zc, 'lantern[hanging=true]')
def duoc_su(f):
    """Nhà Dược Sư Elara, 13x11 cộng nhà kính 6x5 ở hông trái (x âm)."""
    f.s = OAKY(wall=OCHRE, roof='mangrove', trim='spruce', shutter='warped'); y2, mai = than(f, 13, 11, 5, 5, clear=30); thang_l(f, 10, 8, 1, 2, 3, 'east', 'north', m='spruce', lan='spruce_fence')
    mat_bang(f, 1, """
#WWW#DD#WWWW#
#V...oo....e#
#V..........W
=....kkkk...W
#.....1.....W
#V..v...*.SS#
#p........SS#
#q..tt....SS#
#V..c.ooSSSS#
#V....ooSSSS#
##WW###D#WW##
""", moc={'1': ('inside', 180)}, huong={'k': 'north'}, rem='green', ten='dược sư tầng 1')
    mat_bang(f, y2, """
#WW##WWW##WW#
#Bbn..%l..ll#
W.....+.....W
Ww.rr.%...ooW
#a....%.*.oo#
#%%%%%%..fOO#
#N....%..fOO#
WV..*.+.ffOO#
#C....%fOOOO#
#C.l..%fOOOO#
##WW##|##WW##
""", rem='cream', tham=('green', 'lime'), ten='dược sư tầng 2')
    for x, z in ((2, 6), (4, 6), (2, 9), (4, 9)): f.p(x, y2+3, z, 'vaeloria:herbs_ceiling[facing=north]')
    for x in range(1, 12, 2): f.p(x, 4, -1, 'vaeloria:hook_herbs[facing=north]') if x not in (5,) else None
    f.gable(0, 0, 12, 10, mai, ridge='x'); dau_hoi(f, 13, 11, mai); nha_kinh(f, -6, 1, -1, 5)
    for x in (1, 8): f.flowerbox(x, 2, 0, 'north', 3, ('allium', 'azure_bluet', 'lily_of_the_valley'))
    f.box(4, 5, -2, 7, 5, -1, slab('mangrove')); [(f.p(x, 0, -2, f.s.base), f.box(x, 1, -2, x, 4, -2, 'spruce_fence')) for x in (4, 7)]
    step(f, 5, 6, -1); f.p(7, 0, 11, stairs('cobblestone', 'north')); f.p(7, -1, 11, 'cobblestone')
    f.sign(8, 4, -1, 'north', ['Dược Sư', 'Elara', '', ''], 'spruce', True); f.p(6, 4, -1, 'lantern[hanging=true]'); f.mark('door', 5, 0, -3, 180)
def truong_lang(f):
    """Nhà Trưởng Làng, 15x11: bậc cao, hiên cột, phòng sổ sách và bản đồ, bếp sau, bếp hương."""
    f.s = OAKY(wall=PLASTER2, base=RUBBLE, post='stripped_dark_oak_log', beam='dark_oak_log', roof='deepslate_tile', roofblock='deepslate_tiles'); y2, mai = than(f, 15, 11, 5, 5, clear=30); thang_l(f, 1, 8, 1, 2, 3, 'west', 'north')
    mat_bang(f, 1, """
#WWW##DD##WWW##
#h....oo.%mc.l#
#H....oo.%...lW
#h..1.*..+.*..W
W........%Qtt.#
#SS......%%%%%#
#SS.tt...+...s#
#SS.tt.*.%..*qW
#SSSSoo..%tt.p#
#SSSSoo..%..yu#
##WW###|##D#W##
""", moc={'1': ('inside', 0)}, rem='plum', ten='trưởng làng tầng 1')
    mat_bang(f, y2, """
##WW###W##WWW##
#e..rr..%nBBn.#
W...rr..%.bb..W
Woo.....+.rr.wW
#oo..*..%.rr*w#
#OOf....%%%%%%#
#OOf..cc%a....#
#OOff.tt+..*.lW
#OOOOf..%Bb..m#
#OOOOf.l%....c#
##WW##|##WW####
""", rem='plum', tham=('purple', 'light_gray'), ten='trưởng làng tầng 2')
    top = f.gable(0, 0, 14, 10, mai, ridge='x'); dau_hoi(f, 15, 11, mai); ong_khoi(f, top+2)
    f.box(4, 0, -3, 9, 0, -1, 'stone_bricks'); f.box(4, min(-1, f.ground(6, -3)), -3, 9, -1, -1, RUBBLE); step(f, 4, 9, -4)
    for x in (4, 9): f.p(x, 1, -3, 'chiseled_stone_bricks'); f.box(x, 2, -3, x, 4, -3, log('stripped_dark_oak_log'))
    f.leanto(3, -4, 10, -1, 6, 'north', drop='slab'); f.p(5, 3, -1, 'vaeloria:note_wall[facing=north]')
    f.sign(3, 3, -1, 'north', ['Nhà Trưởng Làng', 'bảng săn', 'sổ làng: 38 người', ''], 'dark_oak'); f.mark('door', 6, 0, -6, 180)
def nha_lyra(f):
    """Nhà của Lyra sát suối, 11x10: bàn bản đồ lớn, lầu nhìn nước, hiên sau đứng trên cọc có thước đo mực nước."""
    f.s = OAKY(wall=PLASTER2, roof='dark_prismarine', roofblock='dark_prismarine', trim='spruce', post='stripped_birch_log', beam='birch_log', plank='birch', door='birch', shutter='birch')
    y2, mai = than(f, 11, 10, 5, 5, da=False, clear=30); thang_l(f, 8, 7, 1, 2, 3, 'east', 'north', m='spruce', lan='spruce_fence', day='birch_planks')
    mat_bang(f, 1, """
#WWW#D#WWW#
#l...o...QW
Wl.ttttt..W
#..ttttt..#
#m.1....SS#
Wc...*..SS#
#s......SS#
#q..ooSSSS#
#p..ooSSSS#
##WD#WWW###
""", moc={'1': ('lyra', 0)}, rem='blue', ten='nhà Lyra tầng 1')
    mat_bang(f, y2, """
##WWWWWWW##
#m.......l#
Wc.rrr..ooW
W..rrr*.ooW
#......fOO#
#Bb....fOO#
#n....ffOO#
#w...fOOOO#
#w...fOOOO#
##WWW##WW##
""", rem='blue', tham=('blue', 'light_blue'), ten='nhà Lyra tầng 2')
    f.gable(0, 0, 10, 9, mai, ridge='z', steep=True)
    for zz in (0, 9): f.box(4, mai+2, zz, 6, mai+4, zz, 'glass_pane')
    f.box(1, 0, 10, 9, 0, 12, 'spruce_planks')
    for x in (1, 5, 9): f.box(x, min(-1, f.ground(x, 12)), 12, x, -1, 12, log('stripped_dark_oak_log')); f.p(x, 1, 12, 'spruce_fence')
    for x in range(1, 10): f.p(x, 1, 12, 'spruce_fence')
    for z in (10, 11): f.p(1, 1, z, 'spruce_fence'); f.p(9, 1, z, 'spruce_fence')
    f.p(9, 2, 12, 'lantern[hanging=false]'); f.p(7, 1, 11, 'vaeloria:stool_spruce[facing=south]'); f.p(8, 1, 11, 'vaeloria:easel_map[facing=north]')
    for i, k in enumerate(('red_wool', 'white_wool') * 4): f.p(10, i-6, 12, k) if f.ground(10, 12) < i-6 else None      # thước đo nước sơn đỏ trắng
    step(f, 4, 6, -1); f.sign(3, 3, -1, 'north', ['Lyra', 'vẽ bản đồ', 'đo nước thuê', ''], 'birch', True); f.p(7, 3, -1, 'lantern[hanging=true]'); f.mark('door', 5, 0, -2, 180)
def nha_dan(f, nghe='zZU', seed=1, nho=0, ridge='x', steep=False, rem='red'):
    """Nhà dân 11x9. nghe là ba chữ đồ nghề đặt ở góc phải phòng dưới. Lầu chia buồng cha mẹ và buồng con."""
    s = f.s; y2, mai = than(f, 11, 9, 5, 5, nho=nho, da=seed % 2 == 0, clear=28); thang_l(f, 8, 6, 1, 2, 3, 'east', 'north', w=1, m=s.trim, lan=s.trim+'_fence', day=s.plank+'_planks')
    mat_bang(f, 1, """
#WWW#D#WWW#
#h...o..%s%s#
#H...o9..%s#
#h.ttt...S#
W..ccc...S#
W....*...S#
#sq.....SS#
#pu.ooSSSS#
##WW###W###
""" % tuple(nghe), moc={'9': ('inside', 180)}, rem=rem, seed=seed, ten='nhà dân tầng 1')
    mat_bang(f, y2, ("" if not nho else "##WWW#WWW##\n")+("##WWW#WWW##" if not nho else "#....%....#")+"""
#nBB.%.w.o#
#.bb.+...oW
Ww...%.*fOW
#%%%%%..fO#
#B...+..fO#
Wb.Y.%ffOO#
#Bb.n%OOOO#
##WW###W###
""", goc=(0, -nho), rem=rem, seed=seed, ten='nhà dân tầng 2')
    top = f.gable(0, -nho, 10, 8, mai, ridge=ridge, steep=steep); dau_hoi(f, 11, 9, mai, ridge, nho); ong_khoi(f, top+2); step(f, 4, 6, -1); f.p(6, 4 if nho else 3, -1, 'lantern[hanging=true]')
    if not nho: f.box(4, 4, -2, 6, 4, -1, slab(s.roof if s.roof != 'deepslate_tile' else 'spruce')); f.p(6, 3, -1, 'lantern[hanging=true]')
    for x in (1, 7): f.flowerbox(x, 2, 0, 'north', 3, BLOOM)
    f.mark('door', 5, 0, -2, 180); f.top = top
def coi_lon(f):
    """Cối xay nước: thân đá, guồng gỗ quay theo suối ở phía tây (x âm)."""
    f.s = Style(wall=PLASTER2, base=COBBLE, post='stripped_spruce_log', beam='spruce_log', roof='spruce', trim='dark_oak', plank='spruce', door='spruce')
    f.foundation(0, 0, 9, 9, clear=28); f.storey(0, 1, 0, 9, 5, 9, wall=COBBLE, post='stripped_spruce_log', every=9); f.box(1, 0, 1, 8, 0, 8, 'spruce_planks'); f.box(1, 5, 1, 8, 5, 8, 'spruce_planks')
    f.storey(0, 6, 0, 9, 9, 9, every=3); f.box(1, 9, 1, 8, 9, 8, 'spruce_planks'); top = f.gable(0, 0, 9, 9, 10, ridge='z', steep=True)
    f.door(6, 1, 0, 'north'); step(f, 5, 7, -1); f.window(2, 2, 0, 'north', 2, 2); f.window(1, 7, 0, 'north', 2, 2, shutters=False); f.window(7, 7, 0, 'north', 1, 2); f.window(9, 2, 4, 'east', 2, 2); f.window(9, 7, 4, 'east', 2, 2); f.window(4, 7, 9, 'south', 2, 2)
    for zz in (0, 9): f.box(4, 11, zz, 5, 12, zz, 'glass_pane'); f.box(3, 13, zz, 6, 13, zz, log('spruce_log', 'x'))
    f.box(4, 16, -3, 4, 16, 0, log('spruce_log', 'z')); f.p(4, 15, -3, 'chain[axis=y]'); f.p(4, 14, -3, 'chain[axis=y]'); f.p(4, 13, -3, 'barrel[facing=up]')
    # guồng nước bán kính 5, trục ở y=0
    wheel(f, -3, 0, 4)
    # bánh răng và cối đá bên trong
    f.box(1, 0, 4, 3, 0, 4, 'spruce_planks'); f.box(1, 1, 4, 2, 1, 4, log('stripped_dark_oak_log', 'x'))
    for a, b in ((-1, 0), (1, 0), (0, -1), (0, 1), (1, 1), (1, -1), (-1, 1), (-1, -1)): f.p(2, 2+a, 4+b, 'spruce_trapdoor[facing=east,half=bottom,open=true]') if 2+a > 0 else None
    f.box(3, 1, 4, 3, 5, 4, log('stripped_dark_oak_log')); f.box(3, 6, 4, 3, 6, 4, 'smooth_stone')
    for a in (2, 3, 4):
        for b in (3, 4, 5): f.p(a, 6, b, 'smooth_stone_slab[type=bottom]' if (a, b) != (3, 4) else 'smooth_stone'); f.p(a, 7, b, 'stone_slab[type=bottom]' if (a, b) != (3, 4) else 'hopper[facing=down]')
    o, lo, chan, dau = thang_l(f, 7, 7, 1, 2, 3, 'east', 'north', m='dark_oak')
    R = Room(f, 1, 1, 8, 8, 1, 71, 4); R.door(6, 1, 'north'); R.rect(1, 3, 3, 5); R.used |= o | set(chan) | set(dau); R.kit('miller'); R.kit('small_kitchen'); R.kit('miller', items=['sack', 'sack']); R.lamp(5, 4); R.table('spruce')
    U = Room(f, 1, 1, 8, 8, 6, 72, 3); U.rect(2, 3, 4, 5); U.used |= o | set(dau) | {(a+VEC[d][0], b+VEC[d][1]) for a, b in lo for d in DIRS}
    for a, b in lo:
        for d in DIRS:
            c = (a+VEC[d][0], b+VEC[d][1])
            if c not in lo and c not in dau and 1 <= c[0] <= 8 and 1 <= c[1] <= 8: f.p(c[0], 6, c[1], 'dark_oak_fence')
    f.bed(2, 6, 1, 'west', 'yellow'); f.bed(1, 6, 7, 'south', 'red'); f.bed(2, 6, 7, 'south', 'blue'); U.used |= {(1, 1), (2, 1), (1, 7), (1, 8), (2, 7), (2, 8)}; f.p(1, 6, 6, 'vaeloria:toy_horse[facing=east]'); f.p(4, 6, 1, 'vaeloria:nightstand_dark_oak[facing=south]'); U.lamp(6, 2)
    f.sign(4, 3, 4, 'east', ['M', '', '', ''], 'dark_oak')
    f.mark('miller', 5, 1, 5, 0)
def cau_van(w, x0, z0, x1, z1, y=65):
    """Cầu ván hẹp trên cọc, mặt cầu phẳng ở độ cao y, hai đầu có bậc."""
    n = max(abs(x1-x0), abs(z1-z0)); doc = abs(x1-x0) >= abs(z1-z0)
    for i in range(n+1):
        x, z = round(x0+(x1-x0)*i/n), round(z0+(z1-z0)*i/n)
        for k in (-1, 0, 1):
            a, b = (x, z+k) if doc else (x+k, z); w.put(a, y, b, 'spruce_planks' if (i+k) % 5 else 'stripped_spruce_log[axis=%s]' % ('z' if doc else 'x'))
            for q in range(y+1, y+4): w.put(a, q, b, 'air')
        for k in (-2, 2):
            a, b = (x, z+k) if doc else (x+k, z); w.put(a, y, b, 'spruce_slab[type=top]'); w.put(a, y+1, b, 'spruce_fence')
            if i % 4 == 2: [w.put(a, q, b, 'spruce_log[axis=y]') for q in range(min(w.ground(a, b), 62), y)]; w.put(a, y+2, b, 'lantern[hanging=false]') if i % 8 == 2 else None
def cau_ca(w, A):
    """Sàn câu của Kaito ở bờ nam, gần nhà Kaito, và bến thuyền cong xếp bằng đá cuội."""
    Z = -447; X = next(x for x in range(1130, 1100, -1) if RIVER[Z+HALF, x+HALF] < 1.5)+1
    for i in range(7):
        for k in (0, 1, 2): w.put(X+1-i, 64, Z+k, 'spruce_slab[type=bottom]')
    for x, z in ((X-5, Z), (X-5, Z+2), (X-2, Z), (X-2, Z+2)): [w.put(x, y, z, 'spruce_log[axis=y]') for y in range(57, 65)]; w.put(x, 65, z, 'spruce_fence')
    w.put(X-4, 65, Z+2, 'barrel[facing=up]'); w.put(X-2, 66, Z, 'lantern[hanging=false]'); A['fisher_spot'] = [X-4.5, 64.5, Z+1.5, 90]
    for a, b in ((0, 0), (1, 1), (2, 1), (3, 1), (4, 0), (2, -1)): x, z = X+4+a, Z+7+b; w.put(x, w.ground(x, z)+1, z, 'stone_button[face=floor,facing=north,powered=false]' if (a, b) != (2, -1) else 'vaeloria:paper_lantern_dead[facing=north]')
def hoc_da(w, A):
    """Hốc đá sát dòng nước xiết, nơi Lyra nấp đêm Thả Đèn."""
    Z = -519; X = next(x for x in range(1040, 1080) if RIVER[Z+HALF, x+HALF] < 2.5); R = Patch(('stone', 4), ('andesite', 3), ('mossy_cobblestone', 2), ('tuff', 1), cell=3); y0 = 64
    for x in range(X-6, X+3):
        for z in range(Z-5, Z+6):
            d = ((x-X+1.5)/4.2)**2+((z-Z)/4.8)**2; top = int(5.2*(1-d)**.6+h(x//2, 1, z//2, 9)*1.3) if d < 1 else -1
            for y in range(w.ground(x, z)+1, y0+top+1): w.put(x, y, z, R)
    for x in range(X-3, X+4):
        for z in (Z-1, Z, Z+1):
            for y in range(y0, y0+3): w.put(x, y, z, 'air') if y < y0+2 or z == Z else None
            w.put(x, y0-1 if x < X+3 else y0-2, z, R)
    w.put(X-3, y0, Z, 'vaeloria:blankets[facing=east]'); w.put(X-2, y0, Z+1, 'lantern[hanging=false]'); w.put(X-3, y0, Z-1, 'barrel[facing=up]')
    A['hoc_da'] = [X-.5, y0, Z+.5, 270]; A['fx_thac'] = [X+5.5, 63, Z+.5, 0]
    for x, z, k in ((X+2, Z-6, 1), (X+5, Z+4, 2), (X+8, Z-2, 1)):     # đá ngầm làm nước xiết
        for a in range(-k, k+1):
            for b in range(-k, k+1):
                if a*a+b*b <= k*k+.5: [w.put(x+a, y, z+b, R) for y in range(58, 63+(a == b == 0))]
def san_tap(w, A):
    """Sân tập cạnh lò rèn: ba hình nhân rơm, giá kiếm, hàng rào thấp."""
    G = w.ground(1036, -500)
    for x in range(1032, 1041):
        for z in range(-505, -495): w.put(x, G, z, Patch(('coarse_dirt', 4), ('packed_mud', 2), ('dirt_path', 3), cell=3)) if h(x, 3, z) > .06 or 1033 < x < 1039 else None
    for x, z, d in ((1034, -503, 'south'), (1037, -503, 'south'), (1039, -503, 'south')): w.put(x, G+1, z, 'vaeloria:training_dummy[facing=%s]' % d)
    w.put(1032, G+1, -500, 'vaeloria:weapon_rack[facing=east]'); w.put(1032, G+1, -498, 'barrel[facing=up]'); w.put(1032, G+1, -502, 'hay_block[axis=y]')
    for x in range(1031, 1041): w.put(x, G+1, -505, 'spruce_fence')
    w.put(1031, G+2, -505, 'lantern[hanging=false]'); w.put(1040, G+2, -505, 'lantern[hanging=false]')
    A['hinh_nhan'] = [1037.5, G+1, -502.5, 180]; A['san_tap'] = [1036.5, G+1, -499.5, 180]
def bac_tha_den(w, A):
    """Bậc Thả Đèn: bậc đá rộng từ quảng trường xuống mép suối, chỗ dân làng thả đèn. Đêm hội có đèn trôi sẵn ở mép nước."""
    M = Mix(('stone_bricks', 5), ('mossy_stone_bricks', 2), ('andesite', 2), ('cracked_stone_bricks', 1)); X0 = 1071
    for z in range(-493, -484):
        r = next(x for x in range(1066, 1096) if RIVER[z+HALF, x+HALF] < 1)          # mép nước
        for x in range(X0, r+1):
            d = r-x; y = min(63+d//2, 67)
            for q in range(min(w.ground(x, z), y), y): w.put(x, q, z, M)
            for q in range(y+1, y+5): w.put(x, q, z, 'air')
            w.put(x, y, z, M)
            if d % 2 == 1 and 63+(d+1)//2 <= 67: w.put(x, y+1, z, stairs('stone_brick', 'west'))
    for z in (-494, -484):
        r = next(x for x in range(1066, 1096) if RIVER[z+HALF, x+HALF] < 1)
        for x in range(X0, r, 3): y = w.ground(x, z); w.put(x, y+1, z, 'stone_brick_wall'); w.put(x, y+2, z, 'lantern[hanging=false]')
    A['bac_den'] = [X0+.5, w.ground(X0, -489)+1, -488.5, 270]
def ong_lo(w, A):
    """Vệt Lạnh: đoạn ống đồng cổ lộ ra đúng chỗ suối xói, thẳng hàng từ Hầm Mộ về Bạch Thành."""
    for i in range(0, 30):
        z = -470+i; x = round(1136-.473*(z+528)); g = w.ground(x, z)
        if g < 62: [w.put(x+a, g+1, z, 'waxed_oxidized_copper' if (i//3) % 2 else 'waxed_weathered_copper') for a in (0, 1)]
        if g < 62 and i % 4 == 0: w.put(x, g+2, z, 'waxed_oxidized_cut_copper_slab[type=bottom,waterlogged=true]')
def ruong(w, x0, z0, x1, z1):
    """Ruộng thấp: lúa chín, rãnh nước, bù nhìn, và một vệt lúa trắng chạy thẳng theo đường ống."""
    for x in range(x0, x1+1):
        for z in range(z0, z1+1):
            if RIVER[z+HALF, x+HALF] < 5: continue
            y = w.ground(x, z); tr = abs(x-(1136-.473*(z+528))) < 1.1
            if (z-z0) % 6 == 5: w.put(x, y, z, 'water[level=0]' if x % 5 else 'packed_mud') if all(w.ground(x+a, z+b) >= y for a, b in VEC.values()) else w.put(x, y, z, 'dirt_path')
            else: w.put(x, y, z, 'farmland[moisture=7]'); w.put(x, y+1, z, 'vaeloria:pale_wheat[facing=north]' if tr else 'wheat[age=7]')
    x, z = (x0+x1)//2, (z0+z1)//2; y = w.ground(x, z); w.put(x, y, z, 'dirt'); w.put(x, y+1, z, 'vaeloria:training_dummy[facing=north]')
def cong_lang(w, A):
    """Cổng làng bắc qua đường cái: hai trụ đá, xà gỗ, mái ngói nhỏ, biển tên và hai đèn."""
    f = Frame(w, 1027, w.ground(1027, -453)+1, -453, 3); M = RUBBLE
    for z in (-4, 4):
        g = f.ground(0, z); f.box(-1, min(g, -1), z, 0, 3, z+(1 if z > 0 else -1), M)
    for z in (-4, 4): f.box(0, 4, z, 0, 6, z, log('stripped_dark_oak_log'))
    f.box(0, 6, -6, 0, 6, 6, log('dark_oak_log', 'z')); f.box(0, 7, -6, 0, 7, 6, 'dark_oak_planks')
    for z in range(-6, 7): f.p(-1, 7, z, stairs('spruce', 'east')); f.p(1, 7, z, stairs('spruce', 'west')); f.p(0, 8, z, slab('spruce'))
    for z in (-2, 2): f.p(0, 5, z, 'lantern[hanging=true]')
    f.p(0, 5, 0, 'chain[axis=y]'); f.sign(-1, 2, -4, 'west', ['Làng Solbrook', 'lập năm 322', '38 người', 'mời vào'], 'dark_oak')

"""Làng Solbrook: từng nhà một. Mỗi hàm nhận Frame, mặt tiền nhìn về bắc (z=0), sàn ở y=0 cao hơn đất 1 khối."""
from house import *
def forge(f):
    """Lò rèn của Garrick: quán ở tầng dưới, buồng Garrick tầng trên, gác mái cho người học việc."""
    s = f.s = Style(wall=PLASTER, base=RUBBLE, post='stripped_dark_oak_log', beam='dark_oak_log', roof='deepslate_tile', roofblock='deepslate_tiles', trim='dark_oak', plank='spruce', door='dark_oak', shutter='dark_oak')
    f.foundation(0, 0, 8, 10, clear=24); f.foundation(9, 1, 17, 10, floor=Mix(('stone_bricks', 4), ('cobblestone', 3), ('andesite', 2), ('cracked_stone_bricks', 1)), clear=9)
    # tầng dưới: đá tới bậu cửa, trên là vữa
    f.storey(0, 1, 0, 8, 4, 10, wall=RUBBLE); f.box(0, 4, 0, 8, 4, 10, 'spruce_planks')
    for z in (3, 7): f.box(1, 3, z, 7, 3, z, log('dark_oak_log', 'x'))        # dầm trần
    f.ring(0, 4, 0, 8, 4, 10, log('dark_oak_log', 'x')); f.box(0, 4, 1, 0, 4, 9, log('dark_oak_log', 'z')); f.box(8, 4, 1, 8, 4, 9, log('dark_oak_log', 'z'))
    # tầng trên nhô ra trước 1 khối, có con sơn đỡ
    f.box(0, 4, -1, 8, 4, -1, log('dark_oak_log', 'x'))
    for x in (0, 4, 8): f.p(x, 3, -1, stairs('dark_oak', 'south', 'top'))
    f.storey(0, 5, -1, 8, 7, 10); 
    for x in (1, 7): f.p(x, 6, -1, log('stripped_dark_oak_log', 'x'))
    f.box(1, 8, 0, 7, 8, 9, 'spruce_planks'); f.ring(0, 8, -1, 8, 8, 10, log('dark_oak_log', 'x'))
    top = f.gable(0, -1, 8, 10, 9, ridge='z', steep=True)
    # đầu hồi: khung gỗ và cửa sổ gác
    for zz in (-1, 10):
        f.box(4, 9, zz, 4, 15, zz, log('stripped_dark_oak_log')); f.box(2, 12, zz, 6, 12, zz, log('dark_oak_log', 'x'))
        for x in (3, 5): f.box(x, 10, zz, x, 11, zz, 'glass_pane')
        f.box(2, 9, zz, 2, 11, zz, log('stripped_dark_oak_log')); f.box(6, 9, zz, 6, 11, zz, log('stripped_dark_oak_log'))
    f.box(1, 8, 0, 7, 8, 9, 'spruce_planks')
    # cửa và cửa sổ
    f.door(4, 1, 0, 'north'); step(f, 3, 5, -1)
    f.window(1, 2, 0, 'north', 2, 2, shutters=False); f.window(6, 2, 0, 'north', 2, 2, shutters=False)
    f.flowerbox(1, 2, 0, 'north', 2, BLOOM); f.flowerbox(6, 2, 0, 'north', 2, BLOOM)
    f.window(2, 6, -1, 'north', 1, 1, shutters=False); f.window(3, 6, -1, 'north', 1, 1, shutters=False); f.window(5, 6, -1, 'north', 2, 1, shutters=False); f.p(4, 6, -1, log('stripped_dark_oak_log'))
    f.window(0, 2, 2, 'west', 1, 2); f.window(0, 2, 8, 'west', 1, 2); f.window(0, 6, 2, 'west', 1, 1); f.window(0, 6, 7, 'west', 2, 1, shutters=False); f.window(3, 6, 10, 'south', 2, 1, shutters=False); f.window(2, 2, 10, 'south', 2, 2)
    f.door(8, 1, 3, 'east', open_=True); f.door(6, 1, 10, 'south'); f.p(6, 0, 11, stairs('stone_brick', 'north')); f.p(6, -1, 11, 'cobblestone')
    f.sign(2, 3, -1, 'north', ['Lò Rèn', 'Garrick', 'thợ rèn trưởng', 'Solbrook'], 'dark_oak', True)
    for x in (3, 5): f.p(x, 3, -1, 'lantern[hanging=true]')
    # ---- trong nhà: quán
    f.box(1, 0, 1, 7, 0, 9, Mix(('spruce_planks', 5), ('stripped_spruce_log[axis=x]', 1)))
    f.box(1, 1, 5, 5, 1, 5, 'spruce_planks'); f.box(1, 1, 5, 4, 1, 5, 'barrel[facing=up]'); f.p(2, 1, 5, 'smooth_stone'); f.p(5, 1, 5, stairs('dark_oak', 'west', 'top'))   # quầy
    f.p(1, 2, 5, 'lantern[hanging=false]'); f.p(3, 2, 5, 'light_weighted_pressure_plate')
    f.p(6, 1, 5, 'dark_oak_fence_gate[facing=north,open=true]'); f.p(7, 1, 5, 'dark_oak_fence')
    for z, it in ((1, 'iron_sword'), (2, 'iron_axe')): f.show(1, 2, z, 'east', it, 0) if z != 2 else None
    f.show(7, 3, 1, 'west', 'iron_sword', 1); f.show(7, 2, 1, 'west', 'iron_axe', 1); f.show(7, 2, 5, 'west', 'shield'); f.show(7, 3, 5, 'west', 'iron_pickaxe'); f.show(7, 2, 6, 'west', 'golden_sword', 1)
    f.entity(1, 1, 1, 'armor_stand', 'south', 'ShowArms:1b,NoBasePlate:1b,DisabledSlots:4144959,ArmorItems:[{id:"minecraft:iron_boots",Count:1b},{id:"minecraft:iron_leggings",Count:1b},{id:"minecraft:iron_chestplate",Count:1b},{id:"minecraft:iron_helmet",Count:1b}],HandItems:[{id:"minecraft:iron_sword",Count:1b},{}]')
    f.entity(7, 1, 2, 'armor_stand', 'west', 'ShowArms:1b,NoBasePlate:1b,DisabledSlots:4144959,ArmorItems:[{id:"minecraft:leather_boots",Count:1b},{id:"minecraft:leather_leggings",Count:1b},{id:"minecraft:chainmail_chestplate",Count:1b},{}]')
    f.rug(3, 2, 5, 3, 1, 'brown', 'gray'); f.lamp(4, 3, 2)
    # bếp sau quầy
    f.p(1, 1, 9, 'smoker[facing=north,lit=true]'); f.p(2, 1, 9, 'water_cauldron[level=3]'); f.p(3, 1, 9, 'crafting_table'); f.p(4, 1, 9, 'barrel[facing=up]'); f.p(4, 2, 9, 'cake')
    f.shelf(1, 3, 9, 1, 9, 'north', ('decorated_pot',)); f.p(1, 1, 7, stairs('dark_oak', 'west')); f.table(2, 7, 3, 7, 1, 'spruce'); f.p(3, 2, 7, 'candle[candles=2,lit=true]'); f.chair(4, 1, 7, 'west', 'dark_oak'); f.lamp(3, 2, 8)
    f.p(4, 1, 9, 'barrel[facing=up]')
    # thang lên lầu dọc tường đông
    f.box(7, 4, 6, 7, 4, 9, 'air'); f.box(7, 3, 7, 7, 3, 7, 'air'); f.stairway(7, 1, 9, 'north', 4, 'dark_oak', clear=3)
    f.p(6, 5, 7, 'dark_oak_fence'); f.p(6, 5, 8, 'dark_oak_fence'); f.p(6, 5, 9, 'dark_oak_fence')
    # ---- buồng Garrick
    f.bed(2, 5, 8, 'south', 'gray'); f.chest(1, 5, 9, 'north', items=[('leather', 3), ('iron_ingot', 4), ('paper', 6)]); f.p(3, 5, 9, 'barrel[facing=up]'); f.p(3, 6, 9, 'candle[candles=3,lit=true]')
    f.box(1, 5, 1, 1, 6, 1, 'bookshelf'); f.p(1, 5, 2, 'bookshelf'); f.p(1, 6, 2, 'air'); f.p(1, 5, 0, 'lectern[facing=east]'); f.table(3, 0, 5, 0, 5, 'dark_oak'); f.chair(4, 5, 1, 'north', 'dark_oak'); f.p(3, 6, 0, 'potted_poppy'); f.p(5, 6, 0, 'lantern[hanging=false]')
    f.rug(3, 3, 5, 6, 5, 'light_gray', 'brown'); f.p(1, 5, 5, 'loom[facing=east]'); f.p(1, 5, 4, 'barrel[facing=east]'); f.lamp(4, 7, 4)
    f.entity(1, 6, 5, 'painting', 'east', 'variant:"minecraft:aztec"')
    # thang gác
    for y in range(5, 9): f.p(7, y, 1, 'ladder[facing=west]')
    f.p(7, 8, 1, 'ladder[facing=west]')
    # ---- gác của người học việc
    f.lamp(4, 15, 4, 1); f.p(2, 9, 2, 'cartography_table')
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
    f.box(12, 5, 9, 14, 8, 10, Mix(('bricks', 5), ('stone_bricks', 1), ('granite', 1))); f.box(12, 4, 10, 14, 7, 10, 'bricks'); f.chimney(13, 9, 9, 12, 'bricks', 1, 2)
    f.p(13, 1, 5, log('dark_oak_log')); f.p(13, 2, 5, 'anvil[facing=north]'); f.p(10, 1, 9, 'blast_furnace[facing=north,lit=true]'); f.p(9, 1, 9, 'smithing_table'); f.p(10, 1, 8, 'air')
    f.p(16, 1, 9, 'vaeloria:trough[facing=north]'); f.p(16, 1, 7, 'grindstone[face=floor,facing=west]'); f.p(11, 1, 7, 'vaeloria:bellows[facing=north]'); f.p(9, 2, 8, 'vaeloria:hook_tools[facing=east]'); f.p(9, 2, 4, 'vaeloria:hook_tools[facing=east]'); f.p(9, 1, 3, 'vaeloria:weapon_rack[facing=east]')
    f.p(9, 1, 6, 'vaeloria:desk_dark_oak[facing=east]'); f.p(9, 2, 6, 'vaeloria:tools_table[facing=east]'); f.p(9, 1, 7, 'barrel[facing=east]'); f.p(9, 1, 5, 'vaeloria:crate_coal[facing=east]'); f.p(16, 1, 6, 'vaeloria:crate_ore[facing=west]'); f.p(16, 1, 2, 'vaeloria:firewood[facing=west]'); f.p(16, 1, 3, 'vaeloria:crate_coal[facing=west]')
    f.lamp(11, 5, 4, 1); f.lamp(15, 3, 3, 0)
    # sân: đống củi, xe chở quặng
    y = f.ground(19, 6)+1
    for z in range(6, 10): f.box(19, y, z, 19, y+(1 if z in (7, 8) else 0), z, log('spruce_log', 'x'))
    for z in (1, 3): f.p(19, f.ground(19, z)+1, z, 'spruce_trapdoor[facing=east,half=bottom,open=true]')
    f.mark('garrick', 13, 1, 6.0, 180); f.mark('garrick_cot', 13, 1, 1.72, 0); f.mark('lo_ren', 13, 1, 7, 0); f.mark('mang_toi', 16, 1, 9, 0); f.mark('thanh_sat', 16, 1, 6, 0); f.mark('sau_be_than', 10, 1, 7, 270); f.mark('garrick_chan', 15, 1, 2, 180); f.mark('ben_garrick', 12.2, 1, 3.4, 180); f.mark('bua_ren', 11, 1, 6, 0); f.p(11, 1, 6, None); f.sw('bua_ren', 'garrick_ngu !p_bua', 11, 1, 6, 'air', 'vaeloria:hammer_ground[facing=north]'); f.mark('cot_ren', 17, 1, 5, 90); f.mark('apprentice_bed', 4, 9, 5, 180); f.mark('forge_door', 4, 0, -3, 180); f.mark('forge_anvil', 13, 2, 5, 0)

OAKY = lambda **k: Style(**{**dict(wall=PLASTER, base=COBBLE, post='stripped_oak_log', beam='oak_log', roof='spruce', trim='dark_oak', plank='oak', door='oak', shutter='spruce'), **k})
def inn(f):
    """Quán Trọ Đèn Lồng: phòng chung, quầy rượu, bếp, 3 phòng trọ trên lầu."""
    f.s = OAKY(base=RUBBLE, post='stripped_spruce_log', beam='spruce_log', roof='brick', roofblock='bricks', trim='spruce', plank='spruce', door='spruce', shutter='dark_oak'); s = f.s
    f.foundation(0, 0, 15, 11, clear=26); f.storey(0, 1, 0, 15, 5, 11, wall=RUBBLE, every=5); f.box(1, 0, 1, 14, 0, 10, 'spruce_planks'); f.box(1, 5, 1, 14, 5, 10, 'spruce_planks')
    for x in (5, 10): f.box(x, 4, 1, x, 4, 10, log('spruce_log', 'z')); f.box(x, 1, 6, x, 3, 6, log('stripped_spruce_log'))
    f.box(0, 5, -1, 15, 5, -1, log('spruce_log', 'x'))
    for x in (0, 5, 10, 15): f.p(x, 4, -1, stairs('spruce', 'south', 'top'))
    f.storey(0, 6, -1, 15, 9, 11, every=5); f.box(1, 9, 0, 14, 9, 10, 'spruce_planks'); top = f.gable(0, -1, 15, 11, 10, ridge='x', steep=False)
    for x0 in (3, 10):   # hai cửa sổ mái
        f.box(x0, 10, -1, x0+2, 12, -1, PLASTER); f.p(x0+1, 11, -1, 'glass_pane'); f.box(x0, 10, 0, x0+2, 11, 1, 'air')
        for i, yy in enumerate((12, 13)):
            for z in range(-2, 2+i*2):
                if i == 0: f.p(x0-1, yy, z, stairs('spruce', 'east')); f.p(x0+3, yy, z, stairs('spruce', 'west'))
                else: f.p(x0, yy, z, stairs('spruce', 'east')); f.p(x0+2, yy, z, stairs('spruce', 'west')); f.p(x0+1, yy, z, 'spruce_planks'); f.p(x0+1, yy+1, z, slab('spruce'))
    f.double(7, 1, 0, 'north'); step(f, 6, 9, -1)
    for x in (2, 12): f.window(x, 2, 0, 'north', 2, 2, shutters=False); f.flowerbox(x, 2, 0, 'north', 2, BLOOM)
    for x in (2, 7, 12): f.window(x, 7, -1, 'north', 2, 2, shutters=x != 7)
    for z in (3, 8): f.window(15, 2, z, 'east', 1, 2); f.window(15, 7, z, 'east', 1, 2); f.window(0, 7, z, 'west', 1, 2)
    for x in (2, 12): f.window(x, 7, 11, 'south', 2, 2)
    f.sign(10, 3, -1, 'north', ['Quán Trọ', 'Đèn Lồng', 'súp củ cải nóng', ''], 'dark_oak', True); f.p(6, 3, -1, 'lantern[hanging=true]'); f.p(9, 3, -1, 'lantern[hanging=true]')
    # phòng chung
    f.hearth(1, 5, 1, 'east', 3, 4); f.chimney(0, 5, -1, top+1, None, 1, 1); f.box(-1, -1, 4, -1, 3, 6, RUBBLE); f.box(-1, 4, 4, -1, 4, 6, stairs('cobblestone', 'east')); f.box(0, 1, 4, 0, 6, 6, RUBBLE)
    f.box(11, 1, 5, 11, 1, 9, 'spruce_planks'); f.box(11, 1, 5, 14, 1, 5, 'spruce_planks'); f.box(11, 2, 5, 14, 2, 5, slab('dark_oak')); f.box(11, 2, 5, 11, 2, 8, slab('dark_oak')); f.box(11, 1, 9, 11, 2, 9, 'spruce_fence_gate[facing=west,open=true]'); f.p(11, 2, 9, 'air')
    f.box(12, 1, 10, 14, 2, 10, 'vaeloria:keg[facing=north]'); [f.p(x, 3, 10, 'vaeloria:shelf_%s_spruce[facing=north]' % k) for x, k in ((12, 'plates'), (13, 'jars'), (14, 'plates'))]; f.p(14, 1, 7, 'smoker[facing=west,lit=true]'); f.p(14, 1, 8, 'water_cauldron[level=3]')
    for z in (6, 7, 8): f.p(10, 1, z, 'spruce_fence' if z == 6 else 'spruce_slab[type=bottom]')
    f.box(10, 1, 6, 10, 3, 6, log('stripped_spruce_log'))
    for x, z in ((3, 2), (12, 2)): f.table(x, z, x+1, z, 1, 'spruce'); f.chair(x-1, 1, z, 'east'); f.chair(x+2, 1, z, 'west'); f.p(x, 2, z, 'vaeloria:candlestick[facing=north]'); f.p(x+1, 2, z, 'vaeloria:plates_soup[facing=north]')
    f.table(3, 8, 6, 8, 1, 'spruce'); f.p(3, 2, 8, 'vaeloria:plates_soup[facing=north]'); f.p(4, 2, 8, 'vaeloria:candelabra[facing=north]'); f.p(5, 2, 8, 'vaeloria:board_cheese[facing=south]'); f.p(6, 2, 8, 'vaeloria:mugs[facing=north]')
    for x in range(3, 7): f.chair(x, 1, 7, 'south'); f.chair(x, 1, 9, 'north')
    f.rug(3, 4, 4, 6, 1, 'red', 'brown'); f.p(1, 1, 10, 'jukebox'); f.p(1, 1, 9, 'note_block'); f.p(1, 1, 1, 'barrel[facing=up]'); f.p(1, 2, 1, 'potted_fern'); f.p(1, 1, 2, 'barrel[facing=up]')
    for x, z in ((3, 5), (12, 3), (8, 3)): f.p(x, 4, z, 'vaeloria:chandelier[facing=north]')
    for x, z in ((4, 9), (13, 7)): f.lamp(x, 4, z)
    [f.p(x, 3, 5, 'vaeloria:%s[facing=north]' % k) for x, k in ((12, 'mugs'), (14, 'jug'))]; f.p(14, 2, 4, 'vaeloria:coat_hooks[facing=west]'); f.p(1, 2, 8, 'vaeloria:wall_candle[facing=east]'); f.p(8, 2, 10, 'vaeloria:tapestry_low[facing=north]'); f.p(8, 3, 10, 'vaeloria:tapestry_high[facing=north]')
    # cầu thang và hành lang
    f.box(7, 5, 6, 7, 5, 9, 'air'); f.stairway(7, 1, 10, 'north', 5, 'dark_oak', clear=4, under=True); f.box(8, 5, 6, 8, 5, 9, 'spruce_planks')
    for x0, x1 in ((1, 4), (6, 9), (11, 14)):
        pass
    f.box(5, 6, 0, 5, 8, 4, PLASTER); f.box(10, 6, 0, 10, 8, 4, PLASTER); f.box(1, 6, 4, 14, 8, 4, PLASTER); f.box(5, 8, 4, 5, 8, 4, log('spruce_log', 'x'))
    for x in (3, 8, 12): f.door(x, 6, 4, 'south')
    f.box(6, 6, 7, 6, 6, 10, 'spruce_fence'); f.box(8, 6, 7, 8, 6, 10, 'spruce_fence'); f.box(6, 6, 10, 8, 6, 10, 'spruce_fence')
    f.box(1, 6, 7, 5, 8, 7, PLASTER); f.door(4, 6, 7, 'north'); f.box(5, 6, 8, 5, 8, 10, PLASTER)
    for i, (x0, x1, z0, z1, dr) in enumerate(((1, 4, 0, 3, (3, 3, 'south')), (6, 9, 0, 3, (8, 3, 'south')), (11, 14, 0, 3, (12, 3, 'south')), (1, 4, 8, 10, (4, 8, 'north')))):
        R = Room(f, x0, z0, x1, z1, 6, 40+i, 3); R.door(*dr); R.bed(['red', 'cyan', 'green', 'yellow'][i]); R.kit('night'); R.kit('books', items=['bookdesk']); R.lamp(); R.rug(); R.walls('night', 2); R.curtains(['red', 'blue', 'green', 'cream'][i])
    f.p(12, 6, 10, 'bookshelf'); f.p(13, 6, 10, 'bookshelf'); f.p(14, 6, 10, 'lectern[facing=west]'); f.p(14, 6, 6, 'decorated_pot[facing=west]'); f.lamp(12, 8, 7); f.lamp(6, 8, 5); f.chair(12, 6, 8, 'west'); f.rug(10, 6, 13, 9, 6, 'green', 'yellow'); f.chair(12, 6, 8, 'west')
    # hiên trước có bàn ngoài trời
    for x, z in ((1, -4), (12, -4)):
        y = f.ground(x, z)+1; f.p(x, y, z, 'spruce_fence'); f.p(x, y+1, z, 'spruce_pressure_plate'); f.p(x-1, y, z, stairs('spruce', 'west')); f.p(x+1, y, z, stairs('spruce', 'east'))
    f.mark('innkeeper', 13, 1, 6.5, 90); f.mark('inn_guest', 4, 1, 4, 180); f.mark('inn_bed', 3, 6, 5, 0); f.mark('inn_door', 7, 0, -3, 180); f.mark('inn_them', 9, 0, -2, 180); f.mark('inn_nhac', 2, 1, 8, 90); f.mark('inn_ghe', 4, 1, 7, 0); f.mark('inn_ghe2', 6, 1, 9, 180)

def wheel(f, x, y, z, when='!morning|seal_1'):
    """Dọn chỗ rồi đặt trục guồng nước, bánh quay trong mặt phẳng yz của khung."""
    for a in range(-6, 7):
        for b in range(-6, 7):
            if (a*a+b*b)**.5 < 5.7 and y+a > -4:
                for k in (-1, 0, 1): f.p(x+k, y+a, z+b, 'air')
    f.sw('guong_nuoc', when, x, y, z, 'vaeloria:water_wheel[facing=west,turning=false]', 'vaeloria:water_wheel[facing=west,turning=true]')
    f.box(x+2, y, z, 3 if x < 0 else x+4, y, z, log('stripped_dark_oak_log', 'x')); f.p(x-2, y, z, log('stripped_dark_oak_log', 'x')); f.box(x-3, y-6, z-1, x-3, y, z+1, None); f.p(x-3, y, z, log('spruce_log')); [f.p(x-3, y-i, z, log('spruce_log')) for i in range(1, 8)]
def mill_small(f, seed=1):
    """Cối nhỏ bên suối: một tầng đá, gác gỗ, guồng nước phía tây."""
    f.s = Style(wall='spruce_planks', base=COBBLE, post='stripped_spruce_log', beam='spruce_log', roof=('spruce', 'dark_oak')[seed % 2], trim='dark_oak', plank='spruce', door='spruce')
    f.foundation(0, 0, 7, 7, clear=20); f.storey(0, 1, 0, 7, 4, 7, wall=COBBLE, every=7); f.box(1, 0, 1, 6, 0, 6, 'spruce_planks'); f.box(1, 4, 1, 6, 4, 6, 'spruce_planks'); f.gable(0, 0, 7, 7, 5, ridge='z', steep=True, wall='spruce_planks')
    f.door(4, 1, 0, 'north'); step(f, 3, 5, -1); f.window(7, 2, 3, 'east', 2, 2); f.window(3, 2, 7, 'south', 2, 2)
    for zz in (0, 7): f.box(3, 6, zz, 4, 7, zz, 'glass_pane')
    wheel(f, -3, 0, 3); f.box(1, 1, 3, 2, 1, 3, log('stripped_dark_oak_log', 'x')); f.box(3, 1, 3, 3, 4, 3, log('stripped_dark_oak_log'))
    for a in (2, 3, 4):
        for b in (2, 3, 4): f.p(a, 1, b, 'smooth_stone_slab[type=bottom]') if (a, b) not in ((3, 3), (2, 3)) else None
    for x, z, k, d in ((1, 6, 'sack_flour', 'east'), (2, 6, 'sack_pile', 'north'), (6, 6, 'sack_flour', 'west'), (6, 1, 'desk_spruce', 'west'), (1, 1, 'crate_ore', 'east')): f.p(x, 1, z, 'vaeloria:%s[facing=%s]' % (k, d))
    f.lamp(5, 3, 4); f.sign(6, 2, -1, 'north', ['Cối Suối', ('Trên', 'Dưới')[seed % 2], 'nhà Tomas', ''], 'spruce', False); f.mark('coi', 5, 1, 4, 0)
def hoc_da(w, A):
    """Hốc đá sát dòng nước xiết, nơi Lyra nấp đêm Thả Đèn."""
    Z = -511; X = next(x for x in range(1040, 1080) if RIVER[Z+HALF, x+HALF] < 2.5); R = Patch(('stone', 4), ('andesite', 3), ('mossy_cobblestone', 2), ('tuff', 1), cell=3); y0 = 64
    for x in range(X-6, X+3):
        for z in range(Z-5, Z+6):
            d = ((x-X+1.5)/4.2)**2+((z-Z)/4.8)**2; top = int(5.2*(1-d)**.6+h(x//2, 1, z//2, 9)*1.3) if d < 1 else -1
            for y in range(w.ground(x, z)+1, y0+top+1): w.put(x, y, z, R)
    for x in range(X-3, X+4):
        for z in (Z-1, Z, Z+1):
            for y in range(y0, y0+3): w.put(x, y, z, 'air') if y < y0+2 or z == Z else None
            w.put(x, y0-1, z, R) if x < X+1 else None
    w.put(X-3, y0, Z, 'vaeloria:blankets[facing=east]'); w.put(X-2, y0, Z+1, 'lantern[hanging=false]'); w.put(X-3, y0, Z-1, 'vaeloria:scrolls[facing=east]' if 0 else 'barrel[facing=up]')
    A['hoc_da'] = [X-.5, y0, Z+.5, 270]; A['fx_thac'] = [X+5.5, 63, Z+.5, 0]
    for x, z, k in ((X+2, Z-6, 1), (X+5, Z+4, 2), (X+8, Z-2, 1)):     # đá ngầm làm nước xiết
        for a in range(-k, k+1):
            for b in range(-k, k+1):
                if a*a+b*b <= k*k+.5: [w.put(x+a, y, z+b, R) for y in range(58, 63+(a == b == 0))]
def san_tap(w, A):
    """Sân tập cạnh lò rèn: ba hình nhân rơm, giá kiếm, hàng rào thấp."""
    G = w.ground(1038, -500)
    for x in range(1034, 1043):
        for z in range(-505, -495): w.put(x, G, z, Patch(('coarse_dirt', 4), ('packed_mud', 2), ('dirt_path', 3), cell=3)) if h(x, 3, z) > .06 or 1035 < x < 1041 else None
    for x, z, d in ((1036, -503, 'south'), (1039, -503, 'south'), (1041, -503, 'south')): w.put(x, G+1, z, 'vaeloria:training_dummy[facing=%s]' % d)
    w.put(1034, G+1, -500, 'vaeloria:weapon_rack[facing=east]'); w.put(1034, G+1, -498, 'barrel[facing=up]'); w.put(1034, G+1, -502, 'hay_block[axis=y]')
    for x in range(1033, 1044): w.put(x, G+1, -505, 'spruce_fence')
    w.put(1033, G+2, -505, 'lantern[hanging=false]'); w.put(1043, G+2, -505, 'lantern[hanging=false]')
    A['hinh_nhan'] = [1039.5, G+1, -502.5, 180]; A['san_tap'] = [1038.5, G+1, -499.5, 180]
def hoi_den(w, C, G, A):
    """Đồ trang hoàng đêm hội: dây đèn giấy quanh quảng trường, bàn bánh, chồng đèn chờ thả."""
    PL = 'vaeloria:paper_lantern[facing=north]'
    for i in range(12):
        t = i*math.tau/12+.2; x, z = round(C[0]+.5+math.cos(t)*12.4), round(C[1]+.5+math.sin(t)*12.4)
        if w.get(x, G+1, z) != 'air' or w.get(x, G+2, z) != 'air' or w.get(x, G+4, z) != 'air': continue
        for y in range(1, 5): w.put(x, w.ground(x, z)+y, z, 'spruce_fence')
        y = w.ground(x, z)+4
        for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if (a*math.cos(t)+b*math.sin(t)) < .5: w.put(x+a, y, z+b, 'spruce_fence'); w.sw('den_giay', '!mist !morning|w1', x+a, y-1, z+b, 'air', PL)
    n = 0
    for t in range(0, 360, 24):     # đèn giấy đặt trên nền, chờ thả
        r = 5.6+(t % 5)*.3; x, z = round(C[0]+.5+math.cos(math.radians(t))*r), round(C[1]+.5+math.sin(math.radians(t))*r)
        if w.get(x, G+1, z) == 'air': w.sw('den_dat', '!den_bay !mist !morning', x, G+1, z, 'air', 'vaeloria:paper_lantern_low[facing=%s]' % DIRS[t//24 % 4]); n += 1
    for i in range(46):             # sau đêm hội: đèn cháy đen rơi khắp nơi
        a, r = h(i, 1, 1)*math.tau, 4+h(i, 2, 2)*44; x, z = round(C[0]+math.cos(a)*r), round(C[1]+math.sin(a)*r); y = w.ground(x, z)+1
        if w.get(x, y, z) == 'air' and w.get(x, y-1, z) not in ('air', 'water') and RIVER[z+HALF, x+HALF] > 2: w.sw('den_roi', 'den_roi|morning !w1', x, y, z, 'air', 'vaeloria:paper_lantern_dead[facing=%s]' % DIRS[i % 4])
    for i in range(20):             # chỗ đứng của người xem hội, quay mặt vào cây đèn
        a = i*math.tau/20+.13; r = 7.2+(i*7 % 5)*.75; x, z = C[0]+.5+math.cos(a)*r, C[1]+.5+math.sin(a)*r; A[f'dam_{i}'] = [x, w.ground(int(np.floor(x)), int(np.floor(z)))+1, z, (math.degrees(math.atan2(C[1]+.5-z, C[0]+.5-x))-90) % 360]
def trai_doi(w, A):
    """Trại nhỏ trên sườn đồi đông, nơi toán đào ngũ giấu trục sắt."""
    import wild
    X, Z = 1160, -492; wild.camp(w, X, Z, random.Random(77))
    if w.dry: return
    y = w.ground(X, Z)+1
    for i in range(3): w.put(X+3, y, Z+2+i, 'vaeloria:axle[facing=north]' if 0 else 'stripped_dark_oak_log[axis=z]' if i != 1 else 'iron_block')
    w.put(X+4, y, Z+3, 'barrel[facing=up]'); A['truc_sat'] = [X+3.5, y, Z+3.5, 0]; A['enc_truc'] = [X+.5, y, Z-3.5, 0]; path(w, [(1146, -500), (1152, -497), (1157, -494)], 2)
def mill(f):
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
    R = Room(f, 1, 1, 8, 8, 1, 71, 4); R.door(6, 1, 'north'); R.rect(1, 3, 3, 5); f.stairway(8, 1, 7, 'north', 5, 'dark_oak', clear=4); f.box(8, 5, 3, 8, 5, 6, 'air'); f.stairway(8, 1, 7, 'north', 5, 'dark_oak', clear=4); R.rect(8, 3, 8, 7); R.kit('miller'); R.kit('miller'); R.kit('small_kitchen'); R.lamp(5, 4); R.lamp(2, 7); R.table('spruce')
    U = Room(f, 1, 1, 8, 8, 6, 72, 3); U.rect(2, 3, 4, 5); U.rect(7, 2, 8, 8); 
    for z in range(3, 8): f.p(7, 6, z, 'dark_oak_fence')
    U.kit('miller'); U.kit('store'); U.bed('yellow'); U.lamp(6, 2); U.lamp(3, 7)
    f.mark('miller', 5, 1, 5, 0)

def lyra(f):
    """Nhà vẽ bản đồ của Lyra: một tầng rưỡi, cửa sổ lớn nhìn bắc, bàn bản đồ ở giữa."""
    f.s = OAKY(wall=PLASTER2, roof='dark_prismarine', roofblock='dark_prismarine', trim='spruce', post='stripped_birch_log', beam='birch_log', plank='birch', door='birch', shutter='birch')
    R = cottage(f, 9, 9, 2, 'scribe', 12, ridge='z', steep=True, jetty=True, chimney='east', family=1); d = R['down']
    d.kit('study')
    # đài quan sát nhỏ trên nóc sau
    f.mark('lyra', 4, 1, 3, 0)

def shrine(f):
    """Đền nghỉ: chòi 8 cạnh quanh ngọn đèn Vân, nơi người chơi hồi sinh."""
    M = Mix(('stone_bricks', 4), ('polished_andesite', 2), ('mossy_stone_bricks', 1.2), ('cracked_stone_bricks', .6))
    for x in range(-6, 7):
        for z in range(-6, 7):
            d = max(abs(x), abs(z), (abs(x)+abs(z))*.72)
            if d <= 6:
                g = f.ground(x, z); f.box(x, min(g, -1), z, x, -1, z, M); f.box(x, 0, z, x, 9, z, 'air')
                f.p(x, 0, z, M if d <= 5 else stairs('stone_brick', 'east' if x == -6 else 'west' if x == 6 else 'south' if z < 0 else 'north') if max(abs(x), abs(z)) == 6 else 'stone_brick_slab[type=bottom]')
                if d <= 2: f.p(x, 0, z, 'polished_diorite' if (x+z) % 2 else 'calcite')
    for x, z in ((-4, -2), (-4, 2), (4, -2), (4, 2), (-2, -4), (2, -4), (-2, 4), (2, 4)):
        f.p(x, 1, z, 'chiseled_stone_bricks'); f.box(x, 2, z, x, 4, z, 'quartz_pillar[axis=y]'); f.p(x, 5, z, 'chiseled_quartz_block')
    for y, rr in ((6, 5.6), (7, 4.4), (8, 3.2), (9, 2.0)):
        for x in range(-6, 7):
            for z in range(-6, 7):
                d = max(abs(x), abs(z), (abs(x)+abs(z))*.72)
                if rr-1.25 < d <= rr:
                    fc = ('west' if x > 0 else 'east') if abs(x) >= abs(z) else ('north' if z > 0 else 'south'); f.p(x, y, z, stairs('dark_prismarine', fc) if d > rr-1.0 else 'dark_prismarine')
    f.box(0, 9, 0, 0, 10, 0, 'dark_prismarine'); f.p(0, 11, 0, 'lightning_rod[facing=up]')
    for y in (8, 7, 6): f.p(0, y, 0, 'chain[axis=y]')
    f.p(0, 1, 0, 'chiseled_quartz_block'); f.p(0, 2, 0, 'soul_lantern[hanging=false]'); f.p(0, 5, 0, 'soul_lantern[hanging=true]')
    for x, z in ((-1, 0), (1, 0), (0, 1), (0, -1)): f.p(x, 1, z, stairs('quartz', {(-1, 0): 'east', (1, 0): 'west', (0, 1): 'north', (0, -1): 'south'}[x, z]))
    for x, z in ((-3, -3), (3, -3), (-3, 3), (3, 3)): f.p(x, 1, z, 'candle[candles=4,lit=true]')
    f.mark('shrine', 0, 1, -3, 0); f.mark('shrine_keeper', 2, 1, 2, 0)

def lantern_tree(w, x, z):
    """Cây Đèn giữa quảng trường, nơi dân làng treo đèn đêm hội."""
    y = w.ground(x, z)
    for a in range(-3, 4):
        for b in range(-3, 4):
            d = max(abs(a), abs(b))
            if abs(a)+abs(b) <= 5: w.put(x+a, y+1, z+b, 'grass_block' if d < 3 and abs(a)+abs(b) < 4 else 'stone_bricks' if d == 3 or abs(a)+abs(b) >= 4 else 'grass_block')
    for i in range(12):
        for a, b in ((0, 0), (1, 0), (0, 1), (1, 1)): w.put(x+a, y+2+i, z+b, 'oak_log[axis=y]')
    for a, b in ((-1, 0), (2, 1), (0, -1), (1, 2), (-1, 1), (2, 0)):
        for i in range(1+int(h(a, 0, b)*3)): w.put(x+a, y+2+i, z+b, 'oak_wood[axis=y]')
    import math
    tips = []
    for k in range(7):
        an = k*math.tau/7+.3; L = 6+h(k, 1, 2)*2.5; y0 = y+8+int(h(k, 5, 5)*5)
        for i in range(1, int(L)+1): w.put(round(x+.5+math.cos(an)*i), y0+i//3, round(z+.5+math.sin(an)*i), 'oak_wood[axis=%s]' % ('x' if abs(math.cos(an)) > .7 else 'z'))
        tips.append((round(x+.5+math.cos(an)*L), y0+int(L)//3+1, round(z+.5+math.sin(an)*L), 3))
    tips += [(x, y+15, z, 4), (x+2, y+17, z-1, 3)]; under = []
    for bx, by, bz, br in tips:
        for a in range(-br, br+1):
            for c in range(-br+1, br+1):
                for b in range(-br, br+1):
                    if a*a+b*b+c*c*1.9 <= br*br+.8-2*h(bx+a, by+c, bz+b, 4) and w.b.get((bx+a, by+c, bz+b), 'air') == 'air': w.put(bx+a, by+c, bz+b, 'oak_leaves[persistent=true]'); under.append((bx+a, by+c-1, bz+b))
    random.Random(5).shuffle(under); n = 0
    for a, b, c in under:
        if all(w.b.get((a, b-i, c), 'air') == 'air' for i in range(4)) and b > y+5:
            L = 1+n % 3
            for i in range(L-1): w.put(a, b-i, c, 'chain[axis=y]')
            w.put(a, b-L+1, c, 'lantern[hanging=true]'); n += 1
            if n > 22: break
    for a, b, fc in ((-4, 0, 'west'), (-4, 1, 'west'), (5, 0, 'east'), (0, -4, 'north'), (1, -4, 'north'), (0, 5, 'south')):   # ghế dài quanh gốc
        w.put(x+a, y+1, z+b, stairs('spruce', opp(fc)))

def well(f):
    f.box(-1, -4, -1, 1, 0, 1, COBBLE); f.box(0, -4, 0, 0, 0, 0, 'water[level=0]'); f.p(0, 0, 0, 'air')
    for x in (-1, 0, 1):
        for z in (-1, 0, 1):
            if (x, z) != (0, 0): f.p(x, 1, z, 'cobblestone_wall' if x and z else 'cobblestone_slab[type=bottom]')
    for x in (-1, 1): f.box(x, 2, 0, x, 3, 0, 'spruce_fence'); f.p(x, 1, 0, 'cobblestone_wall')
    for x in (-2, -1, 0, 1, 2): f.p(x, 4, -1, stairs('spruce', 'south')); f.p(x, 4, 1, stairs('spruce', 'north')); f.p(x, 5, 0, slab('dark_oak')); f.p(x, 4, 0, log('spruce_log', 'x'))
    f.p(0, 3, 0, 'chain[axis=y]'); f.p(0, 2, 0, 'chain[axis=y]')

def stable(f):
    """Trạm Ngựa: 4 chuồng, gác cỏ, phòng yên cương."""
    f.s = Style(wall='spruce_planks', base=COBBLE, post='stripped_oak_log', beam='oak_log', roof='dark_oak', trim='spruce', plank='spruce', door='spruce', shutter='oak')
    f.foundation(0, 0, 16, 8, floor=Mix(('coarse_dirt', 3), ('packed_mud', 2), ('dirt_path', 2)), clear=20); f.storey(0, 1, 0, 16, 4, 8, every=4); top = f.gable(0, 0, 16, 8, 5, ridge='x', steep=False, wall='spruce_planks', over=2)
    f.box(1, 0, 1, 15, 0, 7, Mix(('coarse_dirt', 3), ('packed_mud', 2), ('dirt_path', 2)))
    for i, x in enumerate((1, 5, 9)):
        f.box(x, 1, 0, x+2, 3, 0, 'air'); f.box(x, 1, 0, x+2, 1, 0, 'oak_fence'); f.p(x+1, 1, 0, 'oak_fence_gate[facing=north,open=false]')
        f.box(x+3, 1, 1, x+3, 2, 5, 'spruce_planks'); f.box(x+3, 3, 1, x+3, 3, 5, 'oak_fence')
        for a in range(x, x+3):
            for b in range(1, 6): f.p(a, 1, b, 'hay_block[axis=y]' if (a, b) == (x+2, 5) else ('yellow_carpet' if h(a, 0, b) < 0 else None))
        f.p(x, 1, 5, 'water_cauldron[level=3]'); f.lamp(x+1, 4, 3); f.box(x, 0, 1, x+2, 0, 5, Mix(('hay_block[axis=x]', 1), ('hay_block[axis=y]', 1), ('coarse_dirt', 2)))
    f.box(1, 5, 1, 11, 5, 7, 'spruce_planks'); f.box(1, 6, 2, 9, 6, 6, Mix(('hay_block[axis=x]', 2), ('hay_block[axis=z]', 2), ('air', 1.4)))
    f.door(14, 1, 0, 'north'); step(f, 13, 15, -1, 'cobblestone'); f.box(12, 1, 1, 12, 4, 7, 'spruce_planks'); f.door(12, 1, 6, 'west')
    f.window(16, 2, 4, 'east', 1, 2)
    R = Room(f, 13, 1, 15, 7, 1, 90, 3); R.door(14, 1, 'north'); R.block((13, 6)); R.kit('store'); R.kit('hunter', items=['craft']); R.bed('brown'); R.lamp()
    f.show(13, 2, 2, 'east', 'saddle'); f.show(13, 2, 4, 'east', 'lead')
    f.sign(12, 3, -1, 'north', ['Trạm Ngựa', 'Solbrook', '', ''], 'spruce', True); f.p(13, 3, -1, 'lantern[hanging=true]')
    # bãi quây trước chuồng và xe đèn
    f.fence([(0, -1), (0, -10), (11, -10), (11, -1)], 'oak', gate={(5, -10)}); 
    y = f.ground(3, -7)+1; f.p(3, y, -7, 'water_cauldron[level=3]'); f.p(4, y, -7, 'hay_block[axis=x]')
    f.mark('stablehand', 14, 0, -3, 180); f.mark('bram_ngu', 7, 1, 4, 90); f.mark('chuong', 10, 1, 4, 180); f.mark('lantern_cart', 14, 1, -7, 0); f.mark('stall1', 2, 1, 3, 0); f.mark('stall2', 6, 1, 3, 0); f.mark('paddock', 6, 0, -5, 0)
    cart(f, 13, f.ground(14, -8)+1, -9, 'lantern[hanging=false]')

def bridge(w, x0, z0, x1, z1, width=2, mat='stone_brick', y0=None):
    """Cầu vòm đá nối hai bờ, có lan can và đèn."""
    n = int(max(abs(x1-x0), abs(z1-z0))); alongx = abs(x1-x0) >= abs(z1-z0); ya, yb = w.ground(x0, z0), w.ground(x1, z1); prev = None
    M = Mix((mat+'s', 5), ('cobblestone', 1.5), ('mossy_'+mat+'s' if mat == 'stone_brick' else mat+'s', 1), ('andesite', 1))
    for i in range(n+1):
        t = i/n; x, z = round(x0+(x1-x0)*t), round(z0+(z1-z0)*t); hh = ya+(yb-ya)*t+2.4*(4*t*(1-t))**.8; y = int(hh+.5)
        for k in range(-width-1, width+2):
            a, b = (x, z+k) if alongx else (x+k, z); rail = abs(k) == width+1
            for q in range(y+1, y+6): w.put(a, q, b, 'air') if q > w.ground(a, b) or q > ya+1 else None
            w.put(a, y, b, M); under = max(63, y-1-int(3.2*abs(2*t-1)**2.2*3)) if 0 < i < n else w.ground(a, b)
            for q in range(min(under, y), y): w.put(a, q, b, M)
            if rail: w.put(a, y+1, b, 'stone_brick_wall'); 
            if rail and i in (1, n-1, n//2): w.put(a, y+2, b, 'lantern[hanging=false]')
        if prev is not None and y != prev:   # bậc
            for k in range(-width, width+1):
                a, b = (x, z+k) if alongx else (x+k, z); s = 1 if (x1-x0 if alongx else z1-z0) > 0 else -1
                f = ('east' if s > 0 else 'west') if alongx else ('south' if s > 0 else 'north')
                if y > prev: w.put(a, y, b, stairs(mat, f))
                else: p = (a-s, b) if alongx else (a, b-s); w.put(p[0], prev, p[1], stairs(mat, opp(f)))
        prev = y

def stall(f, color='red', goods=('pumpkin', 'melon', 'barrel[facing=up]')):
    y = f.ground(1, 0)+1
    for x, z in ((0, 0), (3, 0), (0, 2), (3, 2)): f.box(x, y, z, x, y+2, z, 'spruce_fence')
    for x in range(-1, 5):
        for z in range(3): f.p(x, y+3, z, f'{color}_wool' if x % 2 else 'white_wool')
    for i, x in enumerate((1, 2)): f.p(x, y, 0, 'barrel[facing=up]'); f.p(x, y+1, 0, goods[i % len(goods)])
    f.p(0, y, 1, 'barrel[facing=up]'); f.p(3, y, 1, 'barrel[facing=up]'); f.p(3, y+1, 1, goods[-1]); f.p(1, y+2, 1, 'lantern[hanging=true]'); f.mark('stall', 2, y, 1.5, 0)

def crypt_gate(f):
    """Cửa Hầm Mộ Giếng Sâu: miếng đồi bị xẻ, khung cửa đá và nghĩa trang."""
    M = Mix(('stone_bricks', 4), ('mossy_stone_bricks', 2), ('cracked_stone_bricks', 1.5), ('cobblestone', 1))
    f.box(-5, 0, 0, 5, 0, 9, M); f.box(-5, 1, 0, 5, 8, 9, 'air'); f.ring(-5, 1, 2, 5, 5, 9, M); f.box(-2, 1, 2, 2, 4, 2, 'air')
    for x in (-3, 3): f.box(x, 1, 1, x, 5, 1, 'polished_andesite'); f.p(x, 6, 1, 'chiseled_stone_bricks'); f.p(x, 1, 0, stairs('stone_brick', 'south'))
    f.box(-4, 6, 1, 4, 6, 2, M); f.p(-2, 5, 2, stairs('stone_brick', 'west', 'top')); f.p(2, 5, 2, stairs('stone_brick', 'east', 'top')); f.box(-1, 5, 2, 1, 5, 2, 'air')
    for i in range(6):
        for z in range(1, 11): f.p(-6+i, 6+i, z, stairs('deepslate_tile', 'east')); f.p(6-i, 6+i, z, stairs('deepslate_tile', 'west'))
        for z in (2, 9): f.box(-5+i, 6, z, 5-i, 6+i, z, M)
    f.box(0, 12, 1, 0, 12, 10, 'stone_brick_slab[type=bottom]')
    f.p(0, 8, 2, 'iron_bars'); f.p(0, 9, 2, 'iron_bars')
    for x in (-4, 4): f.p(x, 1, 1, 'chiseled_stone_bricks'); f.p(x, 2, 1, 'soul_lantern[hanging=false]')
    f.mark('crypt_door', 0, 1, -2, 180); f.mark('crypt_top', 0, 1, 5, 180)
def graves(w, x0, z0, cols, rows, seed=3):
    r = random.Random(seed)
    for i in range(cols):
        for j in range(rows):
            if r.random() < .15: continue
            x, z = x0+i*4, z0+j*5; y = w.ground(x, z)+1; k = r.choice(['stone_brick_wall', 'mossy_cobblestone_wall', 'stone_bricks', 'chiseled_stone_bricks', 'andesite_wall'])
            w.put(x, y, z, k); w.put(x, y+1, z, 'stone_brick_slab[type=bottom]' if k.endswith('bricks') else k if r.random() < .5 else 'air')
            for q in (1, 2): w.put(x, y-1, z+q, 'podzol' if r.random() < .6 else 'coarse_dirt')
            if r.random() < .45: w.put(x, y, z+1, r.choice(['poppy', 'lily_of_the_valley', 'white_tulip', 'candle[candles=2,lit=true]']))

def vein(w, x0, z0):
    """Gò đá lộ vỉa Sắt Solbrook, 6 vỉa lấy được."""
    R = Patch(('stone', 4), ('andesite', 3), ('mossy_cobblestone', 1), ('granite', 2), cell=3)
    for x in range(x0-7, x0+8):
        for z in range(z0-5, z0+6):
            d = ((x-x0)/7)**2+((z-z0)/5)**2; top = int(4.6*(1-d)+1.8*h(x//2, 0, z//2, 3)) if d < 1.05 else 0
            for y in range(w.ground(x, z), w.ground(x, z)+top+1): w.put(x, y, z, R)
    n = 0
    for x, z in () if w.dry else ((x0-4, z0+4), (x0-1, z0+5), (x0+2, z0+4), (x0-6, z0+1), (x0+5, z0+3), (x0, z0+4), (x0+3, z0+5)):
        for y in range(w.ground(x, z)+1, w.ground(x, z)+3): w.put(x, y, z, 'vaeloria:solbrook_vein[ready=true]' if (n := n+1) % 2 else R)
def fishing(w, A):
    """Cầu gỗ nhỏ câu cá, vươn từ bờ tây ra suối."""
    FZ = -447; FX = next(x for x in range(1070, 1110) if RIVER[FZ+HALF, x+HALF] < 1.5)-1
    for i in range(6):
        for k in (0, 1): w.put(FX+i, 64, FZ+k, 'spruce_slab[type=bottom]')
    for x, z in ((FX+5, FZ), (FX+5, FZ+1), (FX+2, FZ)): [w.put(x, y, z, 'spruce_log[axis=y]') for y in range(57, 64)]
    w.put(FX+4, 65, FZ+1, 'barrel[facing=up]'); A['fisher_spot'] = [FX+5.5, 64.5, FZ+.5, 270]
def layout(w):
    A = {}
    def at(name, fn, x, z, rot, y=None, **k):
        f = Frame(w, x, y, z, rot); fn(f, **k); A.update({(a if a not in ('door', 'inside', 'stall') and not a.startswith('bed') else f'{name}_{a}'): v for a, v in f.anchors.items()}); return f
    W = lambda **k: OAKY(**k)
    def home(name, x, z, rot, style, **k):
        f = Frame(w, x, None, z, rot, style); r = cottage(f, **k); A.update({f'{name}_{a}': v for a, v in f.anchors.items()}); return f, r
    C = (1054, -480)
    w.pad(C[0]-12, C[1]-12, C[0]+13, C[1]+13, w.natural(C[0]-9, C[1]-9, C[0]+9, C[1]+9), 9, True) if w.dry else None; G = w.ground(*C); g1 = lambda x, z: w.ground(int(x), int(z))+1
    # quảng trường lát đá tròn
    for x in range(C[0]-13, C[0]+14):
        for z in range(C[1]-13, C[1]+14):
            d = np.hypot(x-C[0]-.5, z-C[1]-.5)
            if d < 11.5+h(x, 0, z)*1.4: w.put(x, G, z, PLAZA if int(d) not in (6, 11) else 'polished_andesite' if h(x, 8, z) < .8 else 'andesite')
    path(w, [(1010, -442), (1026, -452), (1040, -466), (1050, -476)], 4); path(w, [(1058, -480), (1072, -479), (1086, -478)], 4); path(w, [(1100, -474), (1112, -470), (1124, -478), (1126, -492)], 3)
    path(w, [(1112, -470), (1118, -456), (1124, -440), (1128, -428)], 3); path(w, [(1050, -486), (1046, -500), (1050, -516), (1056, -530)], 3); path(w, [(1124, -478), (1134, -500), (1132, -520)], 2); path(w, [(1056, -472), (1060, -456), (1068, -444), (1084, -436)], 3); path(w, [(1040, -466), (1030, -480), (1026, -500)], 3)
    lantern_tree(w, C[0], C[1])
    if w.dry: w.pad(1033, -506, 1043, -496, w.natural(1034, -505, 1043, -497), 4)
    path(w, [(1050, -520), (1057, -537), (1064, -548), (1062, -559), (1059, -558)], 2); path(w, [(1040, -490), (1041, -496)], 2); path(w, [(1140, -512), (1146, -500)], 2)
    if w.dry:
        w.sites['crypt'] = y = w.natural(1130, -530, 1142, -518); w.pad(1129, -532, 1143, -517, y); w.sites[1126, -500, 0] = y = w.natural(1120, -506, 1132, -494)+1; w.pad(1119, -507, 1133, -493, y-1, 7, True); w.pad(1068, -475, 1072, -471, w.natural(1068, -475, 1072, -471), 3)
    at('forge', forge, 1061, -494, 2); at('inn', inn, 1040, -488, 1); at('lyra', lyra, 1062, -468, 0); at('shrine', shrine, 1126, -500, 0)
    at('mill', mill, 1111, -462, 0); at('well', well, 1070, -473, 0, w.ground(1070, -473)); at('stable', stable, 1040, -452, 0)
    f, _ = home('baker', 1074, -470, 0, W(roof='brick', roofblock='bricks', trim='spruce'), W=9, D=8, trade='baker', seed=21, ridge='x', chimney='east', family=3); f.sign(f.mid-1, 3, -1, 'north', ['Lò Bánh', 'Vỏ Tro', '', ''], 'oak', True)
    f, _ = home('healer', 1030, -500, 1, W(wall=OCHRE, roof='mangrove', trim='spruce'), W=9, D=8, floors=1, trade='healer', seed=45, ridge='x', chimney='south', porch=True); f.sign(f.mid-1, 3, -1, 'north', ['Dược Sư', 'Elara', '', ''], 'spruce', True)
    home('h1', 1040, -520, 1, W(roof='spruce', wall=PLASTER2), W=8, D=7, trade='weaver', seed=52, ridge='z', steep=True, chimney='south', family=4)
    home('h2', 1052, -532, 0, W(roof='dark_oak', wall=OCHRE, trim='spruce'), W=9, D=7, floors=1, trade='hunter', seed=61, ridge='x', chimney='east', porch=True, family=2)
    home('elder', 1116, -482, 2, W(wall=PLASTER2, base=RUBBLE, post='stripped_dark_oak_log', beam='dark_oak_log', roof='deepslate_tile', roofblock='deepslate_tiles'), W=11, D=8, trade='study', seed=33, ridge='x', chimney='west', jetty=True, family=2)
    home('h3', 1128, -462, 3, W(roof='brick', roofblock='bricks', trim='dark_oak'), W=9, D=8, trade='weaver', seed=73, ridge='x', jetty=True, chimney='north', family=3)
    home('h4', 1132, -444, 3, W(roof='spruce', wall=PLASTER), W=8, D=8, trade='fisher', seed=84, ridge='z', steep=True, chimney='north', family=2); home('h5', 1078, -432, 0, W(roof='mangrove', wall=OCHRE, trim='dark_oak'), W=9, D=8, floors=2, trade='beekeeper', seed=95, ridge='x', chimney='west', family=3)
    at('coi_tren', mill_small, 1055, -556, 0, seed=0); at('coi_duoi', mill_small, 1123, -428, 0, seed=1)
    vein(w, 1100, -534); fishing(w, A); hoc_da(w, A); san_tap(w, A); trai_doi(w, A)
    for n_, x_, z_, yw in (('lantern_tree', 1054, -474, 180), ('lyra_square', 1059, -475, 60), ('plaza_a', 1049, -475, 210), ('plaza_b', 1051, -473, 160), ('iron_vein', 1100, -526, 180), ('lyra_suoi', 1070, -491, 270), ('cho_ham', 1134, -536, 200), ('bo_cui', 1064, -527, 90), ('dan_nhac', 1062, -477, 100), ('vuon', 1089, -442, 0), ('ben_giat', 1084, -462, 270), ('gieng_lang', 1072, -475, 20), ('ghe_cay', 1050, -480, 90), ('truong_lang_dem', 1050, -474, 250), ('vaelen_dem', 1063, -484, 120), ('ngo_lo_ren', 1052, -490, 0), ('cua_lang', 1030, -456, 225), ('may_dem', 1061, -472, 30)): A[n_] = [x_+.5, g1(x_, z_), z_+.5, yw]
    bridge(w, 1083, -478, 1101, -474); A['sach_nho'] = A['baker_inside']; fr = Frame(w, 1064, 0, -527); fr.p(1, g1(1065, -527), 0, log('spruce_log')); [fr.p(2+i % 2, g1(1066+i % 2, -526+i//2), 1+i//2, log('spruce_log', 'x')) for i in range(4)]
    garden(Frame(w, 1084, 0, -450), 0, 0, 12, 9, gate=(6, 0), seed=1); garden(Frame(w, 1136, 0, -474), 0, 0, 9, 7, seed=2, gate=(0, 3)); garden(Frame(w, 1018, 0, -520), 0, 0, 10, 8, seed=3, gate=(10, 4)); garden(Frame(w, 1066, 0, -540), 0, 0, 10, 7, seed=4, gate=(0, 3), crops=('sweet_berry_bush[age=3]', 'carrots[age=7]'))
    fr = Frame(w, 1064, 0, -484, 3); stall(fr, 'yellow', ('cake', 'pumpkin')); fr = Frame(w, 1047, 0, -470, 0); stall(fr, 'light_blue', ('melon', 'barrel[facing=up]', 'pumpkin')); A['market_stall'] = fr.anchors['stall']
    at('crypt', crypt_gate, 1136, -528, 0, w.sites.get('crypt', 69)); graves(w, 1118, -536, 4, 3); graves(w, 1142, -536, 3, 3, 8)
    Frame(w, 0, 0, 0).fence([(1114, -540), (1156, -540), (1156, -518), (1114, -518), (1114, -540)], 'dark_oak', gate={(1132, -518), (1133, -518)})
    for x, z, sd in ((1032, -455, None), (1044, -462, None), (1075, -482, None), (1080, -475, None), (1104, -477, None), (1120, -472, None), (1047, -497, None), (1052, -522, None), (1066, -450, None), (1121, -448, None), (1131, -510, None), (1029, -490, None)): Frame(w, 0, 0, 0).lamppost(x, z, 3, 'spruce')
    for i, (x, z, k, hh, r) in enumerate(((1032, -540, 'oak', 7, 3), (1100, -500, 'oak', 8, 4), (1092, -524, 'birch', 8, 2), (1086, -534, 'birch', 7, 2), (1142, -486, 'oak', 7, 3), (1098, -458, 'oak', 7, 3), (1072, -458, 'oak', 6, 3), (1022, -484, 'oak', 8, 4), (1108, -520, 'dark_oak', 8, 3), (1150, -510, 'dark_oak', 9, 3), (1110, -536, 'spruce', 8, 2), (1146, -456, 'oak', 7, 3), (1096, -428, 'oak', 7, 3), (1140, -430, 'birch', 7, 2), (1050, -436, 'oak', 7, 3), (1030, -428, 'birch', 8, 2), (1084, -508, 'cherry', 6, 3))): tree(w, x, z, k, hh, r, i)
    if not w.dry: hoi_den(w, C, G, A)
    # vườn táo phía đông nam
    for i in range(3):
        for j in range(3): tree(w, 1100+i*7, -422+j*7-0, 'oak', 4, 2, i*3+j, leaves='flowering_azalea' if (i+j) % 2 else 'azalea') if w.ground(1100+i*7, -422+j*7) >= 66 else None
    for i, (x, z) in enumerate(((1072, -484), (1074, -456), (1052, -462), (1037, -494), (1110, -484), (1124, -462), (1128, -486), (1092, -468), (1094, -486), (1062, -500), (1046, -512))): bush(w, x, z, ['azalea_leaves', 'flowering_azalea_leaves', 'oak_leaves'][i % 3], i)
    scatter(w, 1026, -544, 1156, -414, .2, seed=1, ok=lambda x, z: (x-1090)**2+(z+480)**2 < 70**2)
    retain(w, 1010, -562, 1166, -404)
    gx, gy, gz, _ = A['garrick']; A['start'] = [gx+2.7, gy, gz+.9, math.degrees(math.atan2(2.7, -.9)) % 360]
    for i, (k, d) in enumerate((('plaza_a', 0), ('may_dem', 0), ('lyra_square', 0), ('ngo_lo_ren', 0), ('inn_door', 0), ('forge_door', 0))): A[f'ao_tro_{i}'] = A[k]
    # đèn lửa theo giấc ngủ của làng: lò rèn tắt tới khi Garrick tỉnh, quán trọ và đèn đường sáng lại sau trận Vaelen, nhà còn lại sau mảnh ấn đầu tiên
    F = lambda x, y, z: 1042 < x < 1063 and -506 < z < -491; I = lambda x, y, z: 1027 < x < 1045 and -491 < z < -470
    wake = lambda x, z: (1036 <= x <= 1062 and -462 < z < -440) or (1104 < x < 1118 and -492 < z < -479) or (1060 < x < 1073 and -470 < z < -456) or (1117 < x < 1135 and -509 < z < -491)
    w.dim('lua_lo_ren', '!morning|seal_4', F); w.dim('den_quan_tro', '!mist !morning|w1', I)
    post = lambda x, y, z: w.b.get((x, y-1, z), '').endswith('_fence') or 'chain' in w.b.get((x, y+1, z), '') or w.b.get((x, y-1, z), '').startswith('stone_brick_wall')
    V_ = lambda x, y, z: 1016 < x < 1150 and -562 < z < -410 and y > 60 and not wake(x, z) and not (1112 < x < 1158 and z < -512)
    w.dim('den_duong', '!mist !morning|w1', lambda x, y, z: V_(x, y, z) and post(x, y, z)); w.dim('den_nha', '!mist !morning|seal_1', V_)
    return A

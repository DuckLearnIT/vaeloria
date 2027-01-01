"""Sinh file JSON cho bộ sinh thế giới: noise settings, preset, biome, cây cỏ. Chạy: python3 worlddata.py"""
import json, os, shutil
from regions import *
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data')
GEN = ROOT + '/vaeloria/worldgen'; shutil.rmtree(GEN, ignore_errors=True)
def put(path, o):
    os.makedirs(os.path.dirname(path), exist_ok=True); json.dump(o, open(path, 'w'), ensure_ascii=False, indent=1)
mc = lambda s: s if ':' in s else 'minecraft:' + s
def st(s):
    n, _, p = s.partition('['); o = {'Name': mc(n)}
    if p: o['Properties'] = dict(q.split('=') for q in p[:-1].split(','))
    return o

# ---------- mặt đất từng biome: (mặt, dưới mặt, vách dốc, đáy nước)
SURF = {
 'solbrook': ('grass_block', 'dirt', None, 'gravel'), 'wheat': ('grass_block', 'dirt', None, 'dirt'), 'willow': ('grass_block', 'dirt', None, 'sand'),
 'maple': ('grass_block', 'dirt', 'stone', 'gravel'), 'windhill': ('grass_block', 'dirt', 'stone', 'gravel'), 'reedmarsh': ('grass_block', 'mud', None, 'mud'),
 'whitestone': ('grass_block', 'dirt', 'calcite', 'gravel'), 'tea': ('grass_block', 'dirt', 'moss_block', 'gravel'), 'bamboo': ('podzol', 'dirt', 'stone', 'gravel'),
 'mistriver': ('grass_block', 'dirt', 'stone', 'gravel'), 'redkiln': ('coarse_dirt', 'terracotta', 'orange_terracotta', 'clay'), 'jadekarst': ('grass_block', 'dirt', 'stone', 'gravel'),
 'lanternlake': ('grass_block', 'dirt', None, 'clay'), 'torii': ('grass_block', 'dirt', 'andesite', 'gravel'),
 'redgorge': ('red_sand', 'red_sandstone', 'terracotta', 'red_sand'), 'nomad': ('grass_block', 'dirt', None, 'sand'), 'datepalm': ('grass_block', 'sand', None, 'sand'),
 'claybazaar': ('packed_mud', 'packed_mud', 'sandstone', 'clay'), 'quicksand': ('sand', 'sandstone', None, 'sand'), 'saltflat': ('calcite', 'diorite', None, 'calcite'), 'amberheart': ('sand', 'sandstone', 'smooth_sandstone', 'sand'),
 'snowpine': ('grass_block', 'dirt', 'stone', 'gravel'), 'hotspring': ('grass_block', 'dirt', 'tuff', 'calcite'), 'whitehunt': ('snow_block', 'dirt', 'snow_block', 'gravel'), 'icebay': ('snow_block', 'packed_ice', 'packed_ice', 'gravel'),
 'runeplateau': ('snow_block', 'stone', 'deepslate', 'gravel'), 'bellglacier': ('snow_block', 'packed_ice', 'blue_ice', 'gravel'), 'hearth': ('snow_block', 'stone', 'stone', 'gravel'),
 'brokenwood': ('coarse_dirt', 'dirt', 'tuff', 'mud'), 'saltbones': ('sand', 'sandstone', 'calcite', 'sand'), 'frostvale': ('snow_block', 'dirt', 'stone', 'gravel'), 'bonefield': ('coarse_dirt', 'gravel', 'tuff', 'gravel'),
 'rift': ('blackstone', 'deepslate', 'obsidian', 'blackstone'), 'storm': ('sand', 'sand', None, 'gravel'), 'river': ('grass_block', 'dirt', None, 'gravel'), 'road': ('grass_block', 'dirt', None, 'gravel'), 'town': ('grass_block', 'dirt', None, 'gravel'),
}
block = lambda b: {'type': 'minecraft:block', 'result_state': st(b)}
when = lambda c, r: {'type': 'minecraft:condition', 'if_true': c, 'then_run': r}
seq = lambda *r: {'type': 'minecraft:sequence', 'sequence': list(r)}
inb = lambda *ids: {'type': 'minecraft:biome', 'biome_is': ['vaeloria:' + i for i in ids]}
depth = lambda add: {'type': 'minecraft:stone_depth', 'offset': add, 'add_surface_depth': add > 0, 'secondary_depth_range': 0, 'surface_type': 'floor'}
water = lambda off: {'type': 'minecraft:water', 'offset': off, 'surface_depth_multiplier': 0, 'add_stone_depth': False}
def group(i):   # gom các biome có cùng vật liệu
    g = {}
    for k in IDS: g.setdefault(SURF[k][i], []).append(k)
    g.pop(None, None); return g
steep = {'type': 'minecraft:steep'}
top = seq(*[when(steep, when(inb(*ids), block(b))) for b, ids in group(2).items()],
          when(water(-1), seq(*[when(inb(*ids), block(b)) for b, ids in group(0).items()])),
          seq(*[when(inb(*ids), block(b)) for b, ids in group(3).items()]))
under = seq(*[when(steep, when(inb(*ids), block(b))) for b, ids in group(2).items()], *[when(inb(*ids), block(b)) for b, ids in group(1).items()])
grad = lambda name, a, b: {'type': 'minecraft:vertical_gradient', 'random_name': name, 'true_at_and_below': {'above_bottom': a} if name.endswith('bedrock_floor') else {'absolute': a}, 'false_at_and_above': {'above_bottom': b} if name.endswith('bedrock_floor') else {'absolute': b}}
surface = seq(when(grad('minecraft:bedrock_floor', 0, 5), block('bedrock')),
              when({'type': 'minecraft:above_preliminary_surface'}, seq(when(depth(0), top), when(depth(1), under))),
              when(grad('minecraft:deepslate', 0, 8), block('deepslate')))
add = lambda a, b: {'type': 'minecraft:add', 'argument1': a, 'argument2': b}
mx = lambda a, b: {'type': 'minecraft:max', 'argument1': a, 'argument2': b}
mn = lambda a, b: {'type': 'minecraft:min', 'argument1': a, 'argument2': b}
nz = lambda n, xz, y: {'type': 'minecraft:abs', 'argument': {'type': 'minecraft:noise', 'noise': n, 'xz_scale': xz, 'y_scale': y}}
tunnel = add(add(nz('vaeloria:cave_a', 1.0, 1.6), nz('vaeloria:cave_b', 1.0, 1.6)), -.13)
terrain = {'type': 'vaeloria:map', 'kind': 'terrain'}
final = mn(terrain, mx({'type': 'minecraft:interpolated', 'argument': tunnel}, {'type': 'vaeloria:map', 'kind': 'cave_limit'}))
router = {k: 0.0 for k in ['barrier', 'continents', 'depth', 'erosion', 'fluid_level_spread', 'lava', 'ridges', 'temperature', 'vegetation', 'vein_gap', 'vein_ridged', 'vein_toggle']}
router.update(fluid_level_floodedness=-1.0, initial_density_without_jaggedness=terrain, final_density=final)
put(GEN+'/noise/cave_a.json', dict(firstOctave=-6, amplitudes=[1.0, .5])); put(GEN+'/noise/cave_b.json', dict(firstOctave=-6, amplitudes=[1.0, .5]))
put(GEN+'/noise_settings/continent.json', dict(aquifers_enabled=True, default_block=st('stone'), default_fluid=st('water[level=0]'), disable_mob_generation=False, legacy_random_source=False,
    noise=dict(height=384, min_y=-64, size_horizontal=1, size_vertical=2), ore_veins_enabled=False, sea_level=SEA, spawn_target=[], noise_router=router, surface_rule=surface))
dims = {'minecraft:overworld': {'type': 'minecraft:overworld', 'generator': {'type': 'minecraft:noise', 'settings': 'vaeloria:continent', 'biome_source': {'type': 'vaeloria:continent', 'biomes': ['vaeloria:'+i for i in IDS]}}}}
put(ROOT+'/minecraft/worldgen/world_preset/normal.json', {'dimensions': dims})

# ---------- cây cỏ
def simple(s, w=1): return {'data': {'type': 'minecraft:simple_state_provider', 'state': st(s)}, 'weight': w}
provider = lambda items: {'type': 'minecraft:simple_state_provider', 'state': st(items)} if isinstance(items, str) else {'type': 'minecraft:weighted_state_provider', 'entries': [{'data': st(a), 'weight': w} for a, w in items]}
def tree(name, log, leaves, trunk, foliage, size=None, deco=()):
    put(GEN+f'/configured_feature/{name}.json', {'type': 'minecraft:tree', 'config': dict(ignore_vines=True, force_dirt=False, decorators=list(deco), dirt_provider=provider('dirt'),
        trunk_provider=provider(log), foliage_provider=provider(leaves), trunk_placer=trunk, foliage_placer=foliage, minimum_size=size or {'type': 'minecraft:two_layers_feature_size', 'limit': 1, 'lower_size': 0, 'upper_size': 1})})
straight = lambda b, r1, r2=0: {'type': 'minecraft:straight_trunk_placer', 'base_height': b, 'height_rand_a': r1, 'height_rand_b': r2}
fancy = lambda b, r1, r2: {'type': 'minecraft:fancy_trunk_placer', 'base_height': b, 'height_rand_a': r1, 'height_rand_b': r2}
blob = lambda r=2, h=3: {'type': 'minecraft:blob_foliage_placer', 'radius': r, 'offset': 0, 'height': h}
fblob = {'type': 'minecraft:fancy_foliage_placer', 'radius': 2, 'offset': 4, 'height': 4}
fsize = {'type': 'minecraft:two_layers_feature_size', 'limit': 0, 'lower_size': 0, 'upper_size': 0, 'min_clipped_height': 4}
import trees
for t in trees.SPECIES: put(GEN+f'/configured_feature/{t}.json', {'type': 'vaeloria:tree', 'config': {'species': t}})
def patch(name, items, tries=48, xz=7):
    put(GEN+f'/configured_feature/{name}.json', {'type': 'minecraft:random_patch', 'config': dict(tries=tries, xz_spread=xz, y_spread=3, feature={'feature': {'type': 'minecraft:simple_block', 'config': {'to_place': provider(items)}},
        'placement': [{'type': 'minecraft:block_predicate_filter', 'predicate': {'type': 'minecraft:matching_blocks', 'blocks': 'minecraft:air'}}]})})
N = 'natures_spirit:'      # cỏ hoa của mod Nature's Spirit trộn với loại sẵn có
patch('flowers_meadow', [(N+'bluebell', 3), (N+'anemone', 2), (N+'yellow_wildflower', 3), (N+'purple_wildflower', 2), ('oxeye_daisy', 2), ('cornflower', 1), ('poppy', 1), (N+'foxglove[half=lower]', 1), (N+'lavender[half=lower]', 1)], 40, 6)
patch('flowers_field', [('poppy', 4), ('cornflower', 2), (N+'yellow_wildflower', 3), (N+'oat_grass', 4), (N+'tall_oat_grass[half=lower]', 3)], 28, 5)
patch('flowers_white', [('oxeye_daisy', 3), ('azure_bluet', 2), ('white_tulip', 1), (N+'white_heather', 3), (N+'purple_heather', 2), (N+'dwarf_blossoms', 1)], 36, 6)
patch('grass_mix', [('grass', 6), ('fern', 1), (N+'melic_grass', 2), (N+'lush_fern', 1), (N+'tall_melic_grass[half=lower]', 1)], 40, 7)
patch('reeds', [(N+'cattail[half=lower]', 3), (N+'sedge_grass', 3), (N+'tall_sedge_grass[half=lower]', 2)], 60, 6)
patch('leaflitter', [(N+'flaxen_fern', 2), (N+'scorched_grass', 1), ('dead_bush', 1), ('grass', 2)], 14, 6); patch('mushrooms', [('red_mushroom', 1), ('brown_mushroom', 2)], 20, 5)
reed = lambda k: provider(f'vaeloria:{k}[facing=north]')
put(GEN+'/configured_feature/reed_tall.json', {'type': 'minecraft:random_patch', 'config': dict(tries=70, xz_spread=6, y_spread=2, feature={'feature': {'type': 'minecraft:block_column', 'config': {'direction': 'up', 'prioritize_tip': True, 'allowed_placement': {'type': 'minecraft:matching_blocks', 'blocks': 'minecraft:air'},
    'layers': [{'height': {'type': 'minecraft:uniform', 'value': {'min_inclusive': 1, 'max_inclusive': 3}}, 'provider': reed('reed')}, {'height': 1, 'provider': reed('reed_top')}]}},
    'placement': [{'type': 'minecraft:block_predicate_filter', 'predicate': {'type': 'minecraft:all_of', 'predicates': [{'type': 'minecraft:matching_blocks', 'blocks': 'minecraft:air'}, {'type': 'minecraft:matching_blocks', 'offset': [0, -1, 0], 'blocks': ['minecraft:grass_block', 'minecraft:mud', 'minecraft:dirt', 'minecraft:gravel', 'minecraft:sand', 'minecraft:clay']}]}}]})})
def place(name, feature, count=None, rarity=None, under='grass', noise=None):
    m = []
    if rarity: m.append({'type': 'minecraft:rarity_filter', 'chance': rarity})
    if count is not None:
        whole = int(count); extra = count - whole
        m.append({'type': 'minecraft:count', 'count': whole if not extra else {'type': 'minecraft:weighted_list', 'distribution': [{'data': whole, 'weight': round((1-extra)*100)}, {'data': whole+1, 'weight': round(extra*100)}]}})
    m += [{'type': 'minecraft:in_square'}]
    if under == 'tree': m += [{'type': 'minecraft:surface_water_depth_filter', 'max_water_depth': 0}, {'type': 'minecraft:heightmap', 'heightmap': 'OCEAN_FLOOR'}]
    else: m += [{'type': 'minecraft:heightmap', 'heightmap': 'MOTION_BLOCKING'}]
    m += [{'type': 'minecraft:biome'}]
    put(GEN+f'/placed_feature/{name}.json', {'feature': mc(feature), 'placement': m}); return 'vaeloria:'+name
put(GEN+'/configured_feature/baked.json', {'type': 'vaeloria:baked', 'config': {}}); put(GEN+'/placed_feature/baked.json', {'feature': 'vaeloria:baked', 'placement': []})
# id cây: (feature, thứ tự cố định). Danh sách chung một thứ tự để không bị lỗi vòng lặp thứ tự.
VEG = {}
def veg(biome, *items):
    for feat, amt in items:
        kind = 'tree' if feat in TREES else 'grass'; base = feat.split(':')[-1]; nm = f'{base}_{str(amt).replace(".", "p")}'
        place(nm, feat, *( (amt, None) if amt >= .1 and not isinstance(amt, tuple) else (None, round(1/amt))), under=kind); VEG.setdefault(biome, []).append('vaeloria:'+nm)
V = 'vaeloria:'; TREES = {V+t for t in trees.SPECIES} | {'bamboo_some_podzol'}
G5 = (V+'grass_mix', 5); ROCKS = (V+'boulder', .16); WROCKS = (V+'boulder_white', .25)
veg('solbrook', (V+'oak', .9), (V+'oak_old', .12), (V+'birch', .55), (V+'oak_small', .5), (V+'bush', 1.1), (V+'bush_flower', .15), (V+'log', .06), ROCKS, (V+'flowers_meadow', .5), ('patch_tall_grass', .6), G5)
veg('wheat', (V+'oak_old', .035), (V+'oak_small', .1), (V+'bush', .4), ROCKS, (V+'flowers_field', .5), ('patch_tall_grass', 2), (V+'grass_mix', 8), ('patch_sunflower', .15))
veg('willow', (V+'reed_tall', .25), (V+'willow', .5), (V+'birch', .25), (V+'oak', .2), (V+'bush', .8), (V+'log', .06), (V+'boulder', .1), (V+'flowers_meadow', .4), (V+'reeds', .8), G5, ('patch_sugar_cane', 1.5))
veg('maple', (V+'maple_old', .5), (V+'maple', 2.6), (V+'birch', .5), (V+'bush', 1.5), (V+'log', .25), ROCKS, (V+'leaflitter', 1), (V+'mushrooms', .1), (V+'grass_mix', 3))
veg('windhill', (V+'oak_small', .15), (V+'pine', .12), (V+'bush', .8), (V+'boulder', .4), (V+'flowers_white', .4), ('patch_tall_grass', 1), (V+'grass_mix', 7))
veg('reedmarsh', (V+'reed_tall', 8), (V+'willow', .5), (V+'dead', .15), (V+'bush', .5), (V+'log', .2), (V+'reeds', 5), (V+'mushrooms', .1), (V+'grass_mix', 4), ('patch_sugar_cane', 6), ('patch_waterlily', 2))
veg('whitestone', (V+'birch', .8), (V+'pine', .35), (V+'oak_small', .2), (V+'bush', .8), WROCKS, (V+'flowers_white', .8), (V+'grass_mix', 4))
veg('tea', (V+'bush_flower', 4), (V+'cherry', .15), (V+'grass_mix', 3)); veg('bamboo', ('bamboo_some_podzol', 3), (V+'grass_mix', 3)); veg('mistriver', (V+'pine', .8), (V+'cherry', .3), ROCKS, (V+'grass_mix', 4))
veg('redkiln', (V+'oak_small', .1), (V+'leaflitter', 2)); veg('jadekarst', (V+'pine', 1), (V+'bush', 1.5), G5); veg('lanternlake', (V+'willow', .4), (V+'cherry', .3), (V+'reeds', 2), (V+'grass_mix', 4), ('patch_waterlily', 4)); veg('torii', (V+'cherry', .9), (V+'pine', .7), ROCKS, (V+'grass_mix', 3))
veg('redgorge', (V+'leaflitter', 1)); veg('nomad', (V+'oak_small', .1), ('patch_tall_grass', 1), (V+'grass_mix', 6)); veg('datepalm', (V+'bush', .5), (V+'grass_mix', 4), ('patch_sugar_cane', 3)); veg('claybazaar', (V+'leaflitter', 1)); veg('quicksand', (V+'leaflitter', .3)); veg('amberheart', (V+'leaflitter', .6))
veg('snowpine', (V+'spruce_old', .3), (V+'spruce', 2.2), (V+'pine', .8), (V+'log', .15), ROCKS, (V+'grass_mix', 1)); veg('hotspring', (V+'spruce', .8), (V+'birch', .3), ROCKS, (V+'flowers_white', .5), G5); veg('whitehunt', (V+'spruce', .1)); veg('runeplateau', (V+'spruce', .1)); veg('hearth', (V+'spruce', .4), (V+'pine', .2))
veg('brokenwood', (V+'dead', 1.2), (V+'oak_old', .1), (V+'bush', .5), (V+'log', .3), ROCKS, (V+'mushrooms', .3), (V+'leaflitter', 2)); veg('frostvale', (V+'spruce', 1)); veg('bonefield', (V+'dead', .3), (V+'leaflitter', .6)); veg('road', (V+'grass_mix', 2)); veg('river', ('patch_sugar_cane', 2)); veg('town', (V+'grass_mix', 1))
order = []   # hợp nhất thứ tự: giữ nguyên thứ tự khai báo đầu tiên, rồi sắp mọi biome theo nó
rank = {k: i for i, k in enumerate(['maple_old', 'oak_old', 'spruce_old', 'maple', 'willow', 'dead', 'birch', 'spruce', 'pine', 'cherry', 'oak', 'boulder', 'log', 'bush', 'bamboo', 'flowers', 'reeds', 'reed_tall', 'leaf', 'mush', 'patch_sun', 'patch_tall', 'grass', 'patch'])}
key = lambda f: (min(v for k, v in rank.items() if f.split(':')[1].startswith(k)), f)

# ---------- màu và không khí: (cỏ, lá, nước, trời, sương)
C = dict(solbrook=('7fb84f', '6aa83f', '4a90d0', '86b8f5', 'cfe4f5'), wheat=('d3b344', '9fae3c', '4a90d0', '8fbdf2', 'f0e4c4'), willow=('84b554', '8fb64a', '3f88b8', '8abaf0', 'd3e6ea'), maple=('b98a3c', 'd2511f', '3f7fae', '9cb8e6', 'f0d3b4'),
 windhill=('a8b658', '86a044', '4a90d0', '7fb4f8', 'd6e6f4'), reedmarsh=('78875a', '7c8c4c', '5a7358', '9fb0b4', 'b7c4b8'), whitestone=('a6bf7a', '87ad58', '5aa6d8', '8cbcf6', 'e6ecee'),
 tea=('6cb04a', '58a03c', '4a9ab0', '9cc4e4', 'dcebe4'), bamboo=('5a9e3c', '4c9432', '4a9ab0', '93bfd8', 'cfe4d4'), mistriver=('6f9e64', '5c8f58', '4a93a0', 'a4bcc8', 'd2dede'), redkiln=('a08a50', '8c8440', '6a8a90', 'c4b8a8', 'e0ccb8'), jadekarst=('5fa070', '4c9468', '3fa398', '92c0d0', 'cde4dc'), lanternlake=('749e60', '649454', '4f8a98', '8fa4c8', 'c4cce0'), torii=('78a468', 'e79ab0', '4a93b8', 'a8c0e4', 'e0e6f0'),
 redgorge=('b08a48', 'a08a40', '4a90b0', 'e0b48c', 'eec8a0'), nomad=('c0ae5c', 'a8a04c', '4a90b0', 'a8c0dc', 'ead8b4'), datepalm=('9ab44c', '7ea43c', '32a8b8', '9cc4ec', 'f0e4c4'), claybazaar=('bca45c', 'a49a4c', '4a98a8', 'b4c4d8', 'ecd8b8'), quicksand=('c4ae68', 'b0a050', '4a98a8', 'e8d0a0', 'f0dcb0'), saltflat=('c4be98', 'b0ac80', '8cc8d8', 'c4dcf0', 'f4f2ec'), amberheart=('c8a04c', 'b0943c', '4aa0a8', 'e4b880', 'f4d8a4'),
 snowpine=('7ea08c', '5c8878', '3d6fc0', 'a4bcd8', 'dce6ee'), hotspring=('6cab78', '58996c', '58c0c0', 'a8c4dc', 'e0ecec'), whitehunt=('90a8a0', '789890', '3d6fc0', 'b4c8dc', 'e6eef2'), icebay=('90a8a0', '789890', '3f7fc8', 'a8c8e8', 'e0eef6'), runeplateau=('8ca0a0', '748c90', '3d6fc0', '94a8d0', 'd0d8e8'), bellglacier=('90a8b0', '789890', '4a90d8', 'a0c4ec', 'd8eaf6'), hearth=('8a9c90', '6c8c7c', '3d6fc0', 'a4b4cc', 'd8dee8'),
 brokenwood=('6e6e48', '6a6440', '4c5c50', '8c8ca0', 'a49cac'), saltbones=('b4a67c', '9c946c', '6c9c9c', 'd4ccc0', 'e4dccc'), frostvale=('8ca49c', '709088', '3d6fc0', 'a0b0c8', 'd0dae4'), bonefield=('8c8464', '7c785c', '5c6c70', 'a09ca4', 'b8b0b0'),
 rift=('5c4c7c', '6c5490', '5a3c9c', '3c2c64', '5c4488'), storm=('7ca864', '6c9c58', '2c5c8c', '7c94b0', 'a4b4c4'), river=('84b554', '76a848', '3f88c4', '8abaf0', 'd3e6ea'), road=('94ac58', '82a048', '4a90d0', '88b8f4', 'd8e6ee'), town=('88b456', '78aa48', '4a90d0', '88b8f4', 'dce8f0'))
COLD = {'snowpine', 'whitehunt', 'icebay', 'runeplateau', 'bellglacier', 'hearth', 'frostvale'}; DRY = {'redgorge', 'nomad', 'datepalm', 'claybazaar', 'quicksand', 'saltflat', 'amberheart', 'saltbones'}
ANIMAL = {'solbrook': 'sheep cow rabbit', 'wheat': 'cow chicken', 'willow': 'cow pig', 'maple': 'rabbit fox', 'windhill': 'sheep goat', 'whitestone': 'sheep rabbit', 'reedmarsh': 'frog'}
ORES = []
for o, size, count, top in (('coal', 14, 18, 150), ('iron', 8, 14, 90), ('copper', 9, 9, 100)):     # chỉ thay đá trong lòng đất, không lộ ra vách hay tường nhà
    put(GEN+f'/configured_feature/ore_{o}.json', dict(type='minecraft:ore', config=dict(size=size, discard_chance_on_air_exposure=1.0, targets=[dict(target=dict(predicate_type='minecraft:block_match', block='minecraft:stone'), state=dict(Name=f'minecraft:{o}_ore'))])))
    put(GEN+f'/placed_feature/ore_{o}.json', dict(feature=f'vaeloria:ore_{o}', placement=[dict(type='minecraft:count', count=count), dict(type='minecraft:in_square'), dict(type='minecraft:height_range', height=dict(type='minecraft:uniform', min_inclusive=dict(absolute=-56), max_inclusive=dict(absolute=top))), dict(type='minecraft:biome')])); ORES.append(f'vaeloria:ore_{o}')
for b in IDS:
    g, l, w, sky, fog = (int(c, 16) for c in C[b]); animals = ANIMAL.get(b, '').split()
    fx = dict(grass_color=g, foliage_color=l, water_color=w, water_fog_color=(w >> 2) & 0x3F3F3F, sky_color=sky, fog_color=fog, mood_sound=dict(sound='minecraft:ambient.cave', tick_delay=6000, block_search_extent=8, offset=2.0))
    if b == 'rift': fx['particle'] = {'options': {'type': 'minecraft:portal'}, 'probability': .006}
    if b == 'maple': fx['particle'] = {'options': {'type': 'minecraft:ash'}, 'probability': .0008}
    steps = [[] for _ in range(11)]; steps[2] = ORES; steps[4] = ['vaeloria:baked']; steps[9] = sorted(set(VEG.get(b, [])), key=key)
    if b in COLD: steps[10] = ['minecraft:freeze_top_layer']
    put(GEN+f'/biome/{b}.json', dict(has_precipitation=b not in DRY, temperature=-.5 if b in COLD else 1.6 if b in DRY else .7, downfall=.1 if b in DRY else .6, effects=fx, carvers={}, features=steps, spawn_costs={},
        creature_spawn_probability=.06 if animals else 0, spawners={**{k: [] for k in ['monster', 'ambient', 'axolotls', 'underground_water_creature', 'water_creature', 'water_ambient', 'misc']}, 'creature': [dict(type=mc(a), weight=8, minCount=2, maxCount=3) for a in animals]}))
# không đưa công trình vanilla vào thế giới
for s in sorted(os.listdir(ROOT+'/minecraft/worldgen/structure_set')):
    put(ROOT+'/minecraft/worldgen/structure_set/'+s, dict(structures=[], placement={'type': 'minecraft:random_spread', 'salt': 1, 'spacing': 4000, 'separation': 1}))
print(len(IDS), 'biome,', len(os.listdir(GEN+'/placed_feature')), 'feature')

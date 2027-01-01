"""Tiếng môi trường từng vùng Aurelia, viết cho mod AmbientSounds (chạy bằng chính file tiếng của mod đó, không chép tiếng nào).
nhac.py gọi files() rồi bỏ vào gói Vaeloria-am-thanh.zip. Gói hình đè được cấu hình của mod, jar thì không chắc thứ tự.
Vùng nào nghe gì: sửa bảng OUT. volume từ 0 tới 1; pause, length tính bằng tick (20 tick là một giây)."""
import json
A = 'ambientsounds:'
bird = lambda ns: [A + 'animals.bird-ambience' + str(n) for n in ns]
def loop(name, files, cat, vol, lo=1200, hi=2400, **k):
    d = dict(name=name, files=files, category=cat, volume=vol)
    if len(files) > 1: d.update(length=dict(min=lo, max=hi), transition=200)
    return {**d, **k}
def once(name, files, cat, vol, lo, hi, **k): return dict(name=name, files=files, category=cat, volume=vol, pause=dict(min=lo, max=hi), **k)
wind = [A+'wind.light-wind', A+'wind.light-wind2']; leaves = [A+'wind.wind-in-leaves']; heavy = [A+'wind.heavy-wind', A+'wind.heavy-wind2']
day = [A+'animals.cricket', A+'animals.cricket2', A+'animals.cricket3']; night = [A+'animals.cricket-night'+s for s in ('', '2', '3', '4', '5')]
warm = [A+'animals.cricket-warm-night', A+'animals.cricket-warm-night2']; frogs = [A+'animals.frog1', A+'animals.frog2']; dove = [A+'animals.mouring_dove']
dry = {'overall-raining': False}; air = dict(air=dict(min=.45)); dawn = {'5': 0, '6': 1, '9': 1, '10': 0}
OUT = dict(
    solbrook=[loop('leaves', leaves, 'wind', .3, **air), loop('night', night, 'cricket_night', .22, **dry), once('dove', dove, 'bird_day', .1, 500, 1500, time=dawn)],
    wheat=[loop('field', day, 'cricket_day', .3, **dry), loop('field-night', night, 'cricket_night', .35, **dry), loop('lark', bird([3, 6, 8]), 'bird_day', .4), loop('wind', wind, 'wind', .9, **air)],
    willow=[loop('bank', bird(['-warm1', '-warm2']), 'bird_day', .45), once('frog', frogs, 'animal', .14, 200, 900, day=.15), loop('bank-night', warm, 'cricket_night', .3, **dry), once('dove', dove, 'bird_day', .1, 500, 1500, time=dawn)],
    maple=[loop('leaves', leaves, 'wind', .5, **air), once('crow', [A+'animals.crow'], 'bird', .3, 900, 3000, night=.1), once('owl', [A+'animals.owl'], 'bird_night', .6, 300, 900), once('wolf', [A+'animals.long-wolf'], 'animal', .35, 2400, 6000, day=0)],
    windhill=[loop('howl', [A+'wind.howling-wind'], 'wind', .45, **air), once('crow', [A+'animals.crow'], 'bird', .2, 1800, 5000, night=0), loop('night', night, 'cricket_night', .12, **dry)],
    reedmarsh=[loop('lonely', bird(['-spooky', '-spooky2', '-spooky3']), 'bird_day', .35), loop('reeds', leaves, 'wind', .25, **air), loop('hum', [A+'animals.cicadas-night'], 'cicadas', .2, day=0, **dry)],
    whitestone=[loop('wind', heavy, 'wind', .3, **air), loop('birds', bird([5, 9, 10]), 'bird_day', .25), loop('night', night, 'cricket_night', .15, **dry)],
    town=[loop('birds', bird([7, 8, 11]), 'bird_day', .3), once('dove', dove, 'bird_day', .12, 300, 900, time=dawn), loop('night', night, 'cricket_night', .2, **dry), once('owl', [A+'animals.owl'], 'bird_night', .3, 900, 2400)],
    road=[loop('birds', bird([1, 2, 3]), 'bird_day', .3), loop('day', day, 'cricket_day', .15, **dry), loop('night', night, 'cricket_night', .25, **dry)],
    river=[loop('bank', bird(['-warm1', '-warm2']), 'bird_day', .3), once('frog', frogs, 'animal', .1, 400, 1500, day=0), loop('night', warm, 'cricket_night', .2, **dry)])
# Dưới đất: AmbientSounds chỉ nhận hang đá tự nhiên, hầm và cống xây bằng gạch thì nó im. Hai vùng này tính theo độ sâu, không theo loại đá.
cave = [A+'cave.cave1', A+'cave.cave2', A+'cave.cave3']; drip = [A+'cave.cave-water' + s for s in '12345']
DEEP = dict(
    ham=(['vaeloria:'], [loop('cave', cave, 'cave', .5, 400, 700), loop('drip', drip, 'cave', .3, 400, 700), loop('large', [A+'cave.cave-large1', A+'cave.cave-large2'], 'cave', .35, 400, 700, pause=dict(min=300, max=1200))]),
    cong=(['vaeloria:reedmarsh'], [loop('drip', drip, 'cave', .6, 400, 700), once('frog', [A+'animals.frog-cave1'], 'animal', .2, 600, 2000)]))

TO = 1.5  # đo trong game: tiếng môi trường nhỏ hơn nhạc gần 15 dB nên nâng đều, chỉnh chung ở đây
for sounds in [*OUT.values(), *(v for _, v in DEEP.values())]:
    for x in sounds: x['volume'] = round(min(1, x['volume'] * TO), 2)

def files():
    """Đường dẫn trong gói -> nội dung."""
    f = {f'regions/vaeloria.{k}.json': {'name': 'vaeloria.' + k, 'regions': ['surface'], 'biomes': ['vaeloria:' + k], 'bad-regions': ['rain'], 'absolute-height': {'min': 52, 'fade': 6}, 'sounds': v} for k, v in OUT.items()}
    f.update({f'regions/vaeloria.{k}.json': {'name': 'vaeloria.' + k, 'relative-height': {'max': -12, 'fade': 4}, 'variants': [{'absolute-height': {'max': 45, 'fade': 5}}, {'sky-light': {'max': 8, 'fade': 3}}], 'biome-type': 'underground', 'biomes': b, 'sounds': v} for k, (b, v) in DEEP.items()})
    # Lá trong map đặt persistent=true nên mod đó không nhận ra là cây, rừng nào cũng câm. Cho nó nhận mọi loại lá.
    f['blockgroups/leave.json'] = ['#minecraft:leaves']
    f['blockgroups/grass.json'] = ['minecraft:wheat', 'vaeloria:reed', '#minecraft:small_flowers']
    # Vùng "cỏ" mặc định cho ve kêu to suốt ngày ở mọi nơi. Vùng của mình đã có dế riêng nên bỏ.
    f['regions/grass.json'] = {'name': 'grass', 'stack': 'set', 'bad-biomes': ['vaeloria:']}
    return {'assets/ambientsounds/basic/' + k: json.dumps(v, indent=1) for k, v in f.items()}

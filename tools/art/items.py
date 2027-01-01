"""Icon 16x16, model và tên tiếng Việt của mọi vật phẩm. Chạy: python3 items.py"""
import json, os, tempfile
from PIL import Image, ImageDraw
from skins import hexc, shade
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/vaeloria')
for d in ('textures/item', 'models/item', 'lang'): os.makedirs(f'{A}/{d}', exist_ok=True)
class Icon:
    def __init__(s): s.p = {}
    def dot(s, x, y, c, f=1.):
        if 0 <= x < 16 and 0 <= y < 16: s.p[int(x), int(y)] = shade(hexc(c), f)
        return s
    def line(s, x0, y0, x1, y1, c, f=1., w=1):
        n = max(abs(x1-x0), abs(y1-y0), 1)
        for i in range(n+1):
            for k in range(w): s.dot(round(x0+(x1-x0)*i/n)+k, round(y0+(y1-y0)*i/n), c, f)
        return s
    def shape(s, fn, c, hi=1.25, lo=.62):
        """Tô vùng fn(x,y)=True, sáng góc trên trái, tối góc dưới phải."""
        cells = [(x, y) for x in range(16) for y in range(16) if fn(x, y)]; S = set(cells)
        if not cells: return s
        mx = [min(q[i] for q in cells) for i in (0, 1)]; Mx = [max(q[i] for q in cells) for i in (0, 1)]
        for x, y in cells:
            t = ((x-mx[0])/max(1, Mx[0]-mx[0])+(y-mx[1])/max(1, Mx[1]-mx[1]))/2; f = hi+(lo-hi)*t
            if (x-1, y) not in S or (x, y-1) not in S: f += .12
            if (x+1, y) not in S or (x, y+1) not in S: f -= .12
            s.dot(x, y, c, f)
        return s
    def ell(s, cx, cy, rx, ry, c, **k): return s.shape(lambda x, y: ((x-cx)/rx)**2+((y-cy)/ry)**2 <= 1, c, **k)
    def box(s, x0, y0, x1, y1, c, **k): return s.shape(lambda x, y: x0 <= x <= x1 and y0 <= y <= y1, c, **k)
    def poly(s, pts, c, **k):
        im = Image.new('1', (16, 16)); ImageDraw.Draw(im).polygon(pts, fill=1); return s.shape(lambda x, y: im.getpixel((x, y)), c, **k)
    def save(s, name):
        im = Image.new('RGBA', (16, 16)); S = set(s.p)
        out = {(x+a, y+b) for x, y in S for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))}-S       # viền sẫm ôm hình
        near = lambda x, y: next(s.p[q] for q in ((x+1, y), (x-1, y), (x, y+1), (x, y-1)) if q in s.p)
        for x, y in out:
            if 0 <= x < 16 and 0 <= y < 16: im.putpixel((x, y), (*[int(v*.28) for v in near(x, y)], 255))
        for (x, y), c in s.p.items(): im.putpixel((x, y), (*c, 255))
        im.save(f'{A}/textures/item/{name}.png')
def sword(blade, guard, grip, gem=None, wide=False, notch=False, glow=None):
    i = Icon()
    for k in range(9):
        x, y = 5+k, 10-k; i.dot(x, y, blade, 1.2); i.dot(x+1, y, blade, .82); i.dot(x, y-1, blade, 1.35) if k < 8 else None
        if wide: i.dot(x-1, y-1, blade, 1.05) if k < 7 else None; i.dot(x+1, y+1, blade, .7) if k < 7 else None
        if glow and k % 2 == 0: i.dot(x, y, glow, 1.1)
        if notch and k in (3, 6): i.p.pop((x+1, y), None); i.p.pop((x+1, y+1), None)
    for a, b in ((3, 8), (4, 9), (5, 11), (6, 12), (7, 13), (2, 7)): i.dot(a, b, guard, 1.1 if a < 5 else .8)
    i.dot(4, 11, grip, 1.2).dot(3, 12, grip).dot(5, 10, guard, 1.3).dot(4, 10, guard).dot(2, 13, gem or guard, 1.3)
    if gem: i.dot(5, 10, gem, 1.3)
    return i
N = {}   # id: (icon, tên, mô tả)
def add(id, icon, name, about): icon.save(id); N[id] = (name, about)
E = Icon
add('apprentice_sword', sword('a8a8a4', '6a4a30', '4a3020'), 'Kiếm Học Việc', 'Kiếm tập của lò rèn Solbrook. Hơi cong nhưng còn tốt.')
add('solbrook_blade', sword('b8c4cc', '8a6a3a', '5a3420', 'c84a3a'), 'Kiếm Thép Solbrook', 'Sắt đỏ của thung lũng, tôi bằng nước suối.')
add('deserter_cleaver', sword('8a8680', '4a4440', '6a2e26', None, True, True), 'Đao Của Rorik', 'Nặng, mẻ và từng thuộc về một người lính tốt.')
add('oathbreaker', sword('5c6478', '8a80b0', '2e2a38', 'b8a8f0', True, False, 'b8a8f0'), 'Đại Kiếm Của Vaelen', 'Sắt xám phủ sương bạc. Huy hiệu trên chuôi đã bị cạo sạch.')
add('whitestone_sword', sword('ece8de', 'c8a24c', '3a5a8a', '7ae8f0', True, False, '7ae8f0'), 'Kiếm Bạch Thạch', 'Lưỡi pha bột đá trắng, nhẹ và rất bén.')
def cuirass(c, trim, gem=None):
    i = E().shape(lambda x, y: (3 <= y <= 13 and 4 <= x <= 11) or (3 <= y <= 6 and 2 <= x <= 13), c); [i.p.pop((x, 3), None) for x in (6, 7, 8, 9)]; [i.p.pop((x, 4), None) for x in (7, 8)]
    i.line(4, 10, 11, 10, trim); i.dot(7, 10, trim, 1.4).dot(8, 10, trim, 1.2); [i.dot(x, 6, trim, .9) for x in (2, 3, 12, 13)]
    return i.dot(7, 7, gem, 1.2).dot(8, 7, gem) if gem else i
add('apprentice_garb', cuirass('7a5634', '3a2618'), 'Áo Da Học Việc', 'Áo da bò của thợ rèn, có mùi khói và dầu.')
add('solbrook_mail', cuirass('8e949e', '6a4028'), 'Giáp Lữ Khách Solbrook', 'Áo da nẹp tấm sắt ngực, kiểu lữ khách miền Nam.')
add('whitestone_plate', cuirass('ece8de', 'c8a24c', '7ae8f0'), 'Giáp Bạch Thành', 'Giáp kiểu vệ binh Bạch Thành, dát đồng ở vai.')
ingot = lambda c: E().poly([(2, 10), (6, 5), (13, 5), (13, 9), (9, 13), (2, 13)], c).line(3, 10, 8, 10, c, 1.4).line(6, 6, 12, 6, c, 1.35)
add('solbrook_iron', ingot('b06a54'), 'Sắt Solbrook', 'Sắt lẫn đồng đỏ, chỉ có ở thung lũng này.')
add('whitestone_ingot', ingot('e8e4d8').dot(7, 8, '7ae8f0').dot(10, 7, '7ae8f0'), 'Thỏi Bạch Thạch', 'Đá trắng nung chảy với sắt. Lò của Garrick phải đỏ cả đêm.')
add('moss_bone', E().line(4, 11, 11, 4, 'd0ccb0', 1.05, 2).ell(3.5, 11, 1.8, 1.8, 'd8d4b8').ell(5, 12.6, 1.5, 1.5, 'c8c4a4').ell(11, 3.4, 1.7, 1.6, 'd8d4b8').ell(12.6, 5, 1.5, 1.5, 'c8c4a4').dot(6, 9, '6a8a3c').dot(7, 9, '6a8a3c', .8).dot(10, 5, '6a8a3c').dot(4, 12, '6a8a3c'), 'Mảnh Giáp Mộ', 'Mảnh sắt gỉ rơi từ Tàn Giáp Hầm Mộ.')
add('deserter_badge', E().poly([(3, 3), (12, 3), (12, 8), (8, 13), (7, 13), (3, 8)], '7a8088').line(4, 4, 11, 11, '8e2a22', 1.1, 2).dot(7, 5, 'd8b860').dot(8, 5, 'd8b860', .8), 'Huy Hiệu Bị Gạch', 'Huy hiệu vệ binh Aurelia, có một vết rạch chéo.')
add('boar_tusk', E().poly([(3, 13), (6, 13), (10, 9), (13, 3), (11, 3), (7, 7), (3, 11)], 'e8dcb8'), 'Nanh Thú', 'Của lợn rừng hoặc sói. Thợ da hay dùng làm khuy.')
add('maple_resin', E().ell(8, 9, 4.5, 4.5, 'd8781e').poly([(8, 2), (10, 6), (6, 6)], 'd8781e').dot(6, 7, 'ffe0a0').dot(7, 7, 'ffd080').dot(6, 8, 'ffd080'), 'Nhựa Phong', 'Nhựa đỏ cam của Rừng Phong Lâm, đông lại như hổ phách.')
add('reed_fiber', E().line(4, 13, 7, 2, 'a8b060').line(7, 13, 8, 2, 'c0c478').line(10, 13, 10, 3, '98a050').line(12, 12, 13, 4, 'b0b468').line(4, 8, 12, 8, '8a5a34', 1.1).line(4, 9, 12, 9, '8a5a34', .8), 'Sợi Sậy', 'Sậy phơi khô, dai như dây cung.')
add('grey_cloth', E().poly([(2, 5), (10, 2), (14, 6), (13, 12), (6, 14), (2, 10)], '6e6a76').line(4, 7, 11, 4, '5a5664').line(5, 11, 12, 8, '9a88c8', .9), 'Vải Áo Tro', 'Vải thô màu tro, không phù hiệu.')
add('stone_shard', E().poly([(5, 13), (3, 8), (7, 2), (12, 6), (11, 12)], 'c8c4ba').line(6, 5, 9, 9, '7ae8f0').dot(8, 10, '7ae8f0', .8), 'Mảnh Đá Khắc', 'Vỡ ra từ Thạch Bộc, ký hiệu vẫn còn sáng mờ.')
add('crawler_shell', E().ell(8, 9, 6, 4.6, '5a6a3a').line(8, 5, 8, 13, '3a4626').line(4, 7, 12, 7, '7a8a4e').dot(5, 9, 'c8b078').dot(11, 9, 'c8b078'), 'Da Đỉa Bùn', 'Dai và trơn. Phơi khô thì gió không lọt.')
ant = E().line(8, 14, 8, 9, '6a5238', 1.1, 2).line(8, 9, 3, 3, '6a5238', 1.1).line(9, 9, 13, 3, '6a5238', .9).line(5, 6, 2, 7, '6a5238').line(11, 6, 14, 7, '6a5238', .8).line(4, 4, 6, 2, '6a5238')
add('thorn_antler', ant.dot(3, 2, 'c8481e').dot(13, 2, 'c8481e').dot(6, 1, 'd8641e').dot(2, 6, 'c8481e'), 'Gạc Gai Mạch Đỏ', 'Gạc gỗ của con hươu chúa, bên trong vẫn chảy một sợi mạch đỏ.')
add('rorik_ring', E().shape(lambda x, y: 9 <= (x-7.5)**2+(y-9)**2 <= 23, 'c8a24c').box(6, 2, 9, 5, 'b02e26'), 'Nhẫn Của Rorik', 'Mặt trong khắc tên một người vợ.')
add('broodmother_eye', E().ell(8, 8, 5.4, 5.4, 'e0c83a').ell(8, 8, 1.6, 4, '1a1410', hi=1, lo=.8).dot(5, 5, 'fff8d0').dot(6, 5, 'fff8d0'), 'Mắt Mẹ Bọ', 'Vẫn nhìn theo bạn khi xoay nó.')
core = lambda c, g: E().poly([(8, 1), (14, 8), (8, 15), (2, 8)], c).ell(8, 8, 2.6, 2.6, g).dot(7, 7, 'ffffff')
add('servitor_core', core('8e8a84', '6fe0d8'), 'Lõi Thạch Bộc', 'Đập đều như tim, chậm hơn mỗi ngày một chút.')
add('guardian_core', core('e8e4d8', '7ae8f0').line(8, 1, 8, 4, 'c8a24c').line(2, 8, 5, 8, 'c8a24c').line(11, 8, 14, 8, 'c8a24c'), 'Lõi Thạch Vệ', 'Mảnh vàng trong ngực cỗ tượng. Bốn trăm năm vẫn chưa nguội.')
add('vaelen_insignia', E().poly([(8, 1), (13, 4), (12, 11), (8, 15), (4, 11), (3, 4)], '4c5468').line(8, 3, 8, 12, 'b8a8f0', 1.1).line(5, 6, 11, 6, 'b8a8f0'), 'Huy Hiệu Cạo Mờ Của Vaelen', 'Khi danh dự triều đình trở thành lời nói dối, cạo sạch nó đi mới là giữ danh dự.')
add('memory_shard', E().poly([(9, 1), (13, 6), (9, 15), (4, 9)], '9a8ad8').line(9, 2, 7, 9, 'e0d8ff', 1.1).dot(10, 6, 'c8bcf4'), 'Mảnh Ký Ức', 'Chạm vào thì nghe tiếng một người đã khuất.')
lan = lambda c, g: E().box(5, 5, 10, 12, c).box(6, 6, 9, 11, g, hi=1.3, lo=.95).line(5, 4, 10, 4, c, .8).line(7, 2, 8, 2, c).dot(6, 3, c).dot(9, 3, c).line(4, 13, 11, 13, c, .7)
add('festival_lantern', lan('8a4a2a', 'ffc850'), 'Đèn Lồng Đồng Của Lyra', 'Quai vừa được Garrick hàn lại. Đường hàn đẹp hơn lúc mới.')
add('well_key', E().shape(lambda x, y: 4 <= (x-5)**2+(y-5)**2 <= 12, '7a8a5a').line(7, 7, 13, 13, '7a8a5a', 1, 2).line(11, 13, 13, 11, '7a8a5a').line(9, 11, 10, 10, '7a8a5a'), 'Chìa Khóa Van Xả', 'Đồng rỉ xanh, Vaelen tháo từ cổ mình ra.')
paper = lambda seal: E().poly([(3, 2), (12, 2), (13, 13), (4, 13)], 'e4d8b8', hi=1.1, lo=.85).line(5, 5, 10, 5, '7a6a50').line(5, 7, 11, 7, '7a6a50').line(5, 9, 9, 9, '7a6a50').ell(10.4, 11, 1.8, 1.8, seal)
add('cassian_letter', paper('8a7ad0'), 'Thư Niêm Phong Dấu Triều Đình', 'Dấu sáp đỏ của triều đình Aurelia. Phải mang tới Bạch Thành.'); add('royal_writ', paper('c8a24c'), 'Chiếu Thông Hành', 'Con dấu của triều đình Bạch Thành.'); add('well_record', paper('3a6a8a'), 'Sổ Giếng', 'Ghi mực nước các giếng cổ suốt 200 năm. Trang cuối bị xé.')
add('lyra_map', E().poly([(2, 4), (6, 2), (10, 4), (14, 2), (14, 11), (10, 13), (6, 11), (2, 13)], 'd8c494', hi=1.15, lo=.8).line(6, 3, 6, 11, 'a88c5c').line(10, 4, 10, 12, 'a88c5c').line(3, 9, 8, 6, 'b0483c').line(8, 6, 12, 8, 'b0483c').dot(12, 7, 'b0483c').dot(5, 5, '4a8a6a').dot(4, 6, '4a8a6a'), 'Bản Đồ Của Lyra', 'Còn nhiều chỗ trắng. Lyra bảo đó là chỗ thú vị nhất.')
add('mill_gear', E().shape(lambda x, y: 5 <= (x-7.5)**2+(y-7.5)**2 <= 26 or (abs(x-7.5) < 1.6 and 1 <= y <= 14) or (abs(y-7.5) < 1.6 and 1 <= x <= 14), 'a07a48').ell(7.5, 7.5, 1.8, 1.8, '4a3420'), 'Bánh Răng Cối Xay', 'Gỗ sồi, thiếu đúng một răng.')
add('locket', E().line(4, 1, 7, 6, 'c8a24c').line(12, 1, 9, 6, 'c8a24c', .8).ell(8, 10, 3.6, 4, 'd8b860').dot(7, 9, 'b0483c').dot(9, 9, 'b0483c').dot(8, 10, 'b0483c').dot(7, 10, 'b0483c').dot(9, 10, 'b0483c').dot(8, 11, 'b0483c'), 'Mặt Dây Chuyền', 'Bên trong có hai bức vẽ nhỏ.')
add('sluice_handle', E().line(8, 3, 8, 13, '7a7068', 1, 2).line(3, 3, 13, 3, '8a4a2e', 1.1).line(3, 4, 13, 4, '8a4a2e', .8).box(6, 12, 10, 14, '6a625a'), 'Tay Quay Cửa Đập', 'Ai đó đã cố ý tháo nó ra.')
add('toy_horse', E().box(4, 7, 11, 10, 'a8743c').box(10, 3, 12, 8, 'a8743c').box(11, 3, 14, 5, 'b8844c').line(4, 11, 4, 13, '8a5a2c').line(7, 11, 7, 13, '8a5a2c').line(10, 11, 10, 13, '8a5a2c').line(3, 7, 2, 10, '4a2e1a').line(9, 3, 9, 7, '4a2e1a'), 'Ngựa Gỗ', 'Đẽo vụng, nhưng tai rất giống thật.')
add('seal_aurelia', E().poly([(8, 1), (14, 5), (13, 12), (8, 15), (7, 9), (2, 8), (3, 4)], 'c89a48').line(8, 3, 11, 9, 'ffe08a', 1.15).line(4, 6, 8, 6, 'ffe08a').line(9, 9, 8, 13, 'ffd15a').dot(11, 10, 'fff0b8').dot(5, 5, 'fff0b8'), 'Mảnh Địa Mạch', 'Mảnh Ấn thứ nhất, sắc vàng đất. Ấm nhẹ như nắm đất sau mưa chiều.')
add('stone_back', E().shape(lambda x, y: (x-8)**2/44+(y-10)**2/30 <= 1 and y <= 13, 'b8b2a4').ell(5, 8, 1.7, 1.5, 'd0cabc').ell(9, 6.4, 2, 1.5, 'c8c2b4').ell(11.5, 10, 1.6, 1.4, 'a8a294').ell(7, 11, 1.8, 1.3, 'c0baac'), 'Giáp Lưng Đá Cuội', 'Mảng da lưng hóa đá của con lợn rừng ăn phải rễ lúa khô mạch.')
add('mist_sac', E().ell(8, 10, 5, 4.6, '6a7a5a').line(8, 2, 8, 5, '4a5a3e', 1, 2).ell(6.4, 9, 1.8, 1.8, 'b8c4b8').ell(10, 11.4, 1.3, 1.3, 'a0b0a4').dot(6, 8, 'e4ece4'), 'Túi Sương Đầm Sậy', 'Túi họng của Cóc Bùn. Áp tai vào còn nghe tiếng sôi rất khẽ.')
add('iron_feather', E().line(3, 14, 13, 3, 'd8dce4', 1.1).shape(lambda x, y: abs((x-3)+(y-14)) <= 3 and 4 <= x <= 13 and 3 <= y <= 13, '8a929e').line(3, 14, 13, 3, 'e8ecf2', 1.1).dot(8, 11, '5a6270').dot(11, 8, '5a6270'), 'Lông Cánh Sắt', 'Cứng như thép mỏng. Gió từ Đồi Đá Trắng thổi suốt mới thành.')
add('dam_key', E().shape(lambda x, y: 4 <= (x-5)**2+(y-5)**2 <= 12, 'b07a4a').line(7, 7, 13, 13, 'b07a4a', 1, 2).line(10, 13, 12, 11, 'b07a4a').dot(5, 2, '6aa08a').dot(9, 9, '6aa08a'), 'Chìa Khóa Cửa Đập', 'Ba chìa, ba người giữ. Răng chìa mang dấu cùng một thợ đúc.')
add('elena_file', paper('4a7a5a'), 'Hồ Sơ Héo Mạch', 'Bệnh án Elena ghi tới ngày không còn cầm được bút.'); add('pass_treaty', paper('b02e26').ell(12.4, 12.6, 2.4, 2, '3a2a20', hi=.9), 'Nửa Hiệp Ước Đèo Sương', 'Năm 124 ĐT, hai dấu sáp đỏ của Aurelia và Kazenori. Một góc đã cháy.')
add('vault_sigil', E().ell(8, 8, 6, 6, 'ece8de').shape(lambda x, y: 18 <= (x-7.5)**2+(y-7.5)**2 <= 28, 'c8a24c').line(8, 4, 8, 12, 'c8a24c', 1.1).line(6, 6, 8, 8, 'c8a24c').line(10, 6, 8, 8, 'c8a24c'), 'Ấn Ký Xuống Hầm', 'Đá vôi trắng khắc bông lúa. Aldric đưa nó bằng cả hai tay.')
add('elena_book', E().box(3, 2, 12, 13, '4e6a4a').box(4, 3, 5, 12, '3a5038').line(7, 5, 11, 5, 'd8cc9a').line(7, 7, 10, 7, 'd8cc9a').line(12, 3, 12, 12, 'e8e0c8').dot(9, 10, '7ab8e8').dot(8, 11, '7ab8e8').dot(10, 11, '7ab8e8'), 'Dược Thảo Đầm Sậy', 'Sổ thuốc của Elena, có hai nét chữ: một của cô, một của học trò.')
add('elena_tonic', E().ell(8, 10, 4.6, 4.6, '3a8ac8').box(6, 3, 9, 6, 'c8dcd8').box(6, 1, 9, 2, '8a5a34').dot(6, 9, 'c8f0ff').dot(6, 10, 'a0d8f0').dot(9, 12, '7ac8f0').dot(10, 8, 'e8faff'), 'Thuốc Hoa Xanh', 'Bài thuốc trong sổ của Elena. Uống vào thấy ấm từ lòng bàn chân.')
add('hunter_knife', sword('c8d0d8', '5a4030', '3a2a1e', 'd8641e', False, True), 'Dao Săn Của Kaelen', 'Thưởng cho người hạ đủ bốn tinh anh Aurelia. Nhẹ và nhanh.')
add('horse_whistle', E().poly([(2, 7), (10, 5), (14, 7), (14, 10), (10, 11), (2, 9)], 'c8a24c').dot(6, 7, '4a3010').dot(7, 7, '4a3010').line(12, 4, 13, 2, 'b0483c').dot(14, 1, 'b0483c'), 'Còi Gọi Ngựa Đèn', 'Bấm V để gọi Ngựa Đèn, ở nơi thoáng và không giao chiến.')
add('tilda_bread', E().ell(8, 9, 6.2, 4, 'c88a44').line(5, 7, 6, 9, 'f0d094').line(8, 6, 9, 9, 'f0d094').line(11, 7, 12, 9, 'f0d094', .9), 'Bánh Mì Vỏ Tro', 'Nướng ngay cạnh than lò rèn, vỏ giòn thơm mùi khói gỗ sồi.')
add('apple_tart', E().ell(8, 10, 6.4, 3.6, 'b87a3c').ell(8, 8.6, 5, 2.6, 'd8a040').line(5, 8, 7, 7, 'b83a2a').line(8, 9, 10, 8, 'b83a2a').dot(11, 9, 'b83a2a'), 'Táo Nướng', 'Táo nguyên quả vùi than, thơm khắp con đường lát cuội.')
add('hunter_stew', E().shape(lambda x, y: 7 <= y <= 13 and (x-7.5)**2+(y-6)**2 <= 50, '6a4428').ell(7.5, 7, 6, 2, 'a85a2a').dot(5, 7, 'e0a040').dot(8, 6, '6a8a3a').dot(10, 7, 'e0d0b0').line(6, 1, 6, 3, 'd8d8d8').line(9, 2, 9, 4, 'd8d8d8', .9), 'Súp Củ Cải', 'Củ cải và cá trê Sông Liễu, bát nào cũng nóng.')
add('willow_tonic', E().ell(8, 10, 4.2, 4.4, '4a9a7a').box(6, 3, 9, 6, 'c8dcd8').box(6, 1, 9, 2, '8a5a34').dot(6, 9, 'c0f0d8').dot(6, 10, 'a0e0c0').dot(9, 12, '7ac8a0'), 'Thuốc Lá Sậy', 'Nước lá sậy sắc đặc. Đắng tới mức quên cả đau.')
add('garrick_hammer', E().line(3, 14, 9, 8, '7a5230', 1.1, 2).poly([(6, 5), (10, 2), (15, 7), (12, 11)], '7a7e86').line(8, 5, 12, 9, 'a8acb4', 1.2), 'Búa Rèn Cũ Của Garrick', 'Cán mòn vẹt đúng chỗ tay ông nắm.')
add('iron_axle', E().line(2, 13, 13, 2, '8a8e96', 1.15, 2).ell(3, 12.5, 2.2, 2.2, '5a5e66').ell(13, 3, 2.2, 2.2, '5a5e66'), 'Trục Sắt', 'Nặng hơn vẻ ngoài, lau dầu cẩn thận.')
add('garrick_bar', ingot('6e737c').line(5, 8, 10, 8, 'c8b060', 1.1), 'Thanh Sắt Nẹp', 'Garrick để riêng cho lão Bram, trên mặt có dấu búa của ông.')
for i in N:
    hand = 'sword' in i or i in ('garrick_hammer', 'hunter_knife', 'solbrook_blade', 'deserter_cleaver', 'oathbreaker')
    json.dump({'parent': 'minecraft:item/handheld' if hand else 'minecraft:item/generated', 'textures': {'layer0': f'vaeloria:item/{i}'}}, open(f'{A}/models/item/{i}.json', 'w'))
L = f'{A}/lang/vi_vn.json'; lang = json.load(open(L)); lang = {k: v for k, v in lang.items() if not k.startswith('item.vaeloria')}
for i, (n, d) in N.items(): lang[f'item.vaeloria.{i}'] = n; lang[f'item.vaeloria.{i}.about'] = d
lang.update({'itemGroup.vaeloria': 'Vaeloria', 'key.categories.vaeloria': 'Vaeloria', 'key.vaeloria.dodge': 'Né', 'key.vaeloria.ultimate': 'Tuyệt kỹ', 'key.vaeloria.skill': 'Chiêu riêng', 'key.vaeloria.mount': 'Gọi thú cưỡi', 'key.vaeloria.journal': 'Sổ tay lữ khách', 'entity.vaeloria.lantern_horse': 'Ngựa Đèn', 'block.vaeloria.water_wheel': 'Guồng nước', 'block.vaeloria.windmill_sails': 'Cánh cối xay gió', 'key.vaeloria.journal': 'Sổ tay',
 'tooltip.vaeloria.tier': 'Bậc %s', 'tooltip.vaeloria.attack': '+%s Công', 'tooltip.vaeloria.defense': '+%s Thủ', 'tooltip.vaeloria.heals': 'Hồi %s%% máu',
 'toast.vaeloria.level': 'Lên cấp %s', 'toast.vaeloria.level.detail': 'Máu tối đa %s. Công và Thủ đều tăng.', 'toast.vaeloria.quest_new': 'Nhiệm vụ mới', 'toast.vaeloria.quest_done': 'Hoàn thành: %s', 'toast.vaeloria.forged': 'Rèn xong', 'toast.vaeloria.shrine': 'Đã mở đền nghỉ', 'toast.vaeloria.no_travel': 'Chưa đi được', 'toast.vaeloria.no_travel.detail': 'Bạn đang giao chiến, chờ vài giây.', 'toast.vaeloria.respawn': 'Ngọn đèn gọi bạn về', 'toast.vaeloria.respawn.detail': 'Mất %s đồng trên đường.', 'toast.vaeloria.reward': '+%s kinh nghiệm, +%s đồng'})
[lang.pop(k, None) for k in ('command.vaeloria.counter', 'hud.vaeloria.counter')]
json.dump(lang, open(L, 'w'), ensure_ascii=False, indent=2)
# vỉa tài nguyên
import random as _r
for d in ('textures/block', 'blockstates', 'models/block'): os.makedirs(f'{A}/{d}', exist_ok=True)
def vein(id, base, ore, name, glow):
    for ready in (True, False):
        r = _r.Random(len(id)); im = Image.new('RGBA', (16, 16)); px = {(x, y): shade(hexc(base), .88+r.random()*.24-(.12 if (x*3+y*5) % 11 == 0 else 0)) for x in range(16) for y in range(16)}
        for cx, cy, l in ((3, 4, 4), (9, 2, 5), (6, 9, 6), (12, 10, 4), (2, 13, 3)):
            x, y = cx, cy
            for k in range(l):
                for a, b, f in ((0, 0, 1.15), (1, 0, .95), (0, 1, .8)):
                    q = ((x+a) % 16, (y+b) % 16); px[q] = shade(hexc(ore if ready else base), f*(1.15 if ready and k % 3 == 1 and not a and not b else 1) if ready else f*.62)
                if ready and k % 3 == 1: px[x % 16, y % 16] = hexc(glow)
                x += r.choice((0, 1, 1)); y += r.choice((0, 1, 0, -1))
        for q, c in px.items(): im.putpixel(q, (*c, 255))
        n = id+('' if ready else '_spent'); im.save(f'{A}/textures/block/{n}.png'); json.dump({'parent': 'minecraft:block/cube_all', 'textures': {'all': f'vaeloria:block/{n}'}}, open(f'{A}/models/block/{n}.json', 'w'))
    json.dump({'variants': {'ready=true': {'model': f'vaeloria:block/{id}'}, 'ready=false': {'model': f'vaeloria:block/{id}_spent'}}}, open(f'{A}/blockstates/{id}.json', 'w')); lang[f'block.vaeloria.{id}'] = name
vein('solbrook_vein', '7c7a78', 'b0543c', 'Vỉa Sắt Solbrook', 'ffb080'); vein('whitestone_vein', 'dcdad2', '6fcfd8', 'Vỉa Bạch Thạch', 'e8ffff'); vein('resin_vein', '4a3626', 'd8701c', 'Nhựa Phong Rỉ', 'ffd080')
json.dump(lang, open(L, 'w'), ensure_ascii=False, indent=2)
im = Image.new('RGBA', (16*14, 16*4), (90, 90, 90, 255))
for k, i in enumerate(N): t = Image.open(f'{A}/textures/item/{i}.png'); im.alpha_composite(t, (k % 14*16, k//14*16))
im.resize((16*14*5, 16*4*5), 0).save(os.path.join(tempfile.gettempdir(), 'icons.png')); print(len(N))

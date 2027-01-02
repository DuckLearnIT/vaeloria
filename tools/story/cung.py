# Nghề Cung Thủ: Kaelen ở Tháp Canh Đổ dạy cung. Chạy bên trong story.py, sau kiem.py.
# Lời viết theo tools/loi-thoai/huong-dan.md: ngắn, đời thường. Câu cũ của Kaelen giữ nguyên; lựa chọn mới chỉ thêm ở cuối.
quest('dau_huou', 'Đọc Dấu Chân', 'kaelen', 'Kaelen ở Tháp Canh Đổ chịu dạy bắn cung. Có một con hươu bệnh lảng vảng quanh tháp, anh muốn bạn tìm nó.', [
 st('breath', 'any', 'Cầm cung, giữ chuột phải, thả lúc vòng ngắm co nhỏ nhất', 3),
 st('talk', 'kaelen', 'Nói chuyện với Kaelen'),
 st('track', 'enc_huou_benh', 'Xuống dốc phía nam tháp, nhìn kỹ dấu chân hươu ở ba chỗ khác nhau', 3),
 st('clear', 'enc_huou_benh', 'Đi theo dấu chân tới con hươu. Bắn vỡ tinh thể trên sừng, hoặc hạ nó'),
 st('talk', 'kaelen', 'Quay lại tháp, kể cho Kaelen')], level=3, requires=['sang'], xp=140, copper=30)
ENC['enc_huou_benh'] = dict(at='enc_huou_benh', spread=4, level=3, mobs=['sick_stag*1'], days=0, near=28, quest='dau_huou:2-3')
_MUON = o('Tôi mất cung rồi.', act='lend:ash_longbow')
_R = '!ao_choang:2 !san_lon:3 !san_huou:3 !san_coc:3'
truoc('kaelen',
 cung_a=(f'can:dau_huou {_R}', 'Cậu leo dốc ồn như cái xe thồ. Thú chạy hết rồi.\n\nBiết bắn cung không?', o('Chưa bắn bao giờ.', '_cung_thu'), o('Anh có việc gì cho tôi không?', 'bang'), o('Tôi lên ngắm cảnh thôi.')),
 _cung_thu=(None, 'Cầm lấy, cung cũ của tôi.\n\nGiữ chuột phải để kéo. Vòng ngắm co nhỏ lại thì thả, đừng tiếc. Bắn ba phát cho tôi xem.', o('Được.', act='accept:dau_huou lend:ash_longbow'), o('Để sau.')),
 cung_b=('dau_huou:0', 'Cậu thả sớm quá. Thở ra, chờ vòng nhỏ hẳn đã.', _MUON, o('Để tôi bắn lại.')),
 cung_c=('dau_huou:1', 'Tạm được.\n\nCó con hươu bệnh quanh đây ba hôm rồi. Tinh thể mọc trên sừng, nó đau nên gặp ai cũng húc.', o('Anh muốn tôi giết nó à?', '_cung_hai')),
 _cung_hai=(None, 'Bắn vỡ cục tinh thể thì nó hết đau, tự đi. Không bắn nổi thì hạ nó, cũng đỡ khổ cho nó.\n\nMà phải tìm ra đã. Xuống dốc phía nam, nhìn đất. Mũi guốc chỉ về đâu là nó ở đó.', o('Để tôi đi tìm.', act='next:dau_huou')),
 cung_d=('dau_huou:2-3', 'Dấu chân ở dốc phía nam. Nhìn kỹ một dấu là biết mấy con, đi lâu chưa.', _MUON, o('Ừ.')),
 cung_e=('dau_huou:4 p:huou_tha', 'Tôi đứng trên này thấy nó chạy qua đồi. Nhẹ đầu hẳn.\n\nPhát đó khó đấy. Cậu theo nghề này không?', o('Tôi theo nghề cung.', '_cung_chinh'), o('Học cho biết thôi.', '_cung_phu')),
 cung_f=('dau_huou:4', 'Nó không đau nữa là được.\n\nLần sau gặp con nào như thế, thử nhắm cục tinh thể xem. Mà cậu theo nghề này không?', o('Tôi theo nghề cung.', '_cung_chinh'), o('Học cho biết thôi.', '_cung_phu')),
 _cung_chinh=(None, 'Vậy nhớ cái này. Vòng ngắm nhỏ lần đầu mà chưa kịp thả thì nín thở, chờ nó nhỏ lần nữa. Tên đi nặng hơn hẳn.\n\nMấy chiêu khác thì cứ rơi vào đúng lúc đó, làm ba lần là quen tay. Lăn chuột lúc đang kéo để đổi đầu tên nhé.', o('Nhớ rồi.', act='next:dau_huou job:cung_thu art:nin_tho')),
 _cung_phu=(None, 'Cũng được. Học một chiêu thôi vậy. Vòng nhỏ lần đầu thì nín thở, chờ nó nhỏ lần nữa rồi thả.\n\nĐổi ý thì quay lại.', o('Cảm ơn anh.', act='next:dau_huou side:cung_thu art:nin_tho')),
 _cung_day=(None, 'Nói nhanh đi, gió sắp đổi.\n\nĐoản cung thì phải có đoản cung mới tập được. Lò rèn dưới làng làm được.', o('Trường cung: Quỳ Bắn', '_cung_quy', when='!a:quy_ban'), o('Trường cung: Đá Lui', '_cung_da', when='!a:da_lui'), o('Đoản cung: Ba Mũi Liền', '_cung_ba', when='!a:ba_mui_lien'), o('Đoản cung: Nhảy Bắn', '_cung_nhay', when='!a:nhay_ban'), o('Bắn vào đâu thì đau nhất?', '_cung_cho'), o('Thôi.')),
 _cung_quy=(None, 'Ngồi xuống rồi hãy kéo. Gối chạm đất thì tay hết run, tên bay xa hơn.', o('Hiểu rồi.', '_cung_day', act='art:quy_ban')),
 _cung_da=(None, 'Nó lại sát quá thì đừng cố kéo cung. Bấm chuột trái, đạp cho nó một cái rồi nhảy ra.', o('Hiểu rồi.', '_cung_day', act='art:da_lui')),
 _cung_ba=(None, 'Né sang ngang, chân vừa chạm đất là thả luôn. Ba mũi đi liền nhau.', o('Hiểu rồi.', '_cung_day', act='art:ba_mui_lien')),
 _cung_nhay=(None, 'Nhảy lên rồi kéo. Người nhẹ đi một chút, đủ để bắn hai mũi.', o('Hiểu rồi.', '_cung_day', act='art:nhay_ban')),
 _cung_cho=(None, 'Đầu thì đau nhất. Trúng mắt thì nó đánh loạn.\n\nTay cầm vũ khí thì rơi vũ khí. Chân thì nó chạy không nổi. Con nào mặc giáp thì tìm khe ở cổ.', o('Để tôi thử.', '_cung_day')),
 _cung_la=(None, 'Đồ của thợ săn nước khác gửi tôi giữ. Thử quanh tháp thì được, đi xa là tôi lấy lại.\n\nCái nào?', o('Phi đao', act='yard:yard_knives'), o('Nỏ', act='yard:yard_crossbow'), o('Lao và bẫy', act='yard:yard_trapper'), o('Cho tôi một người tập cùng.', act='spar:deserter', when='p:yard'), o('Trả anh này.', act='yard:', when='p:yard'), o('Thôi.')))
D['kaelen']['bang']['options'] += [o('Dạy tôi thêm chiêu đi.', '_cung_day', when='dau_huou+'), o('Mấy món lạ kia của ai?', '_cung_la', when='dau_huou+'), o('Tôi muốn theo hẳn nghề cung.', act='job:cung_thu art:nin_tho', when='dau_huou+ !job:cung_thu'), o('Cho tôi mượn cây cung tập.', act='lend:ash_longbow', when='dau_huou+')]
_K = 'job:cung_thu|side:cung_thu'
recipe('hunter_shortbow', 70, job=_K, solbrook_iron=2, reed_fiber=5, maple_resin=2); recipe('solbrook_longbow', 90, job=_K, solbrook_iron=3, reed_fiber=5, maple_resin=3)
recipe('whitestone_shortbow', 240, job=_K, when='xuong_mo', whitestone_ingot=4, iron_feather=1, maple_resin=3); recipe('whitestone_longbow', 260, job=_K, when='xuong_mo', whitestone_ingot=5, iron_feather=1, maple_resin=4)
recipe('bowstring', 6, job=_K, reed_fiber=2)
shop('orin', 'Củi gỗ và tên của Orin', **{'minecraft:oak_log': 3, 'minecraft:oak_planks': 1, 'minecraft:torch': 1, 'tip_pierce*3': 9, 'tip_saw*3': 9, 'tip_rope*2': 8, 'tip_bell*2': 6, 'tip_smoke*2': 9, 'tip_oil*2': 9, 'tip_sap*2': 8, 'bowstring': 8})
# Chỗ con hươu đứng và đường dấu chân: tự tìm theo bản đồ độ cao và mốc thap_canh, nên đổi map thì chỉ cần chạy lại story.py.
def _duong():
    import heapq, math
    import numpy as np
    from PIL import Image
    from scipy.ndimage import distance_transform_edt, maximum_filter, minimum_filter
    cao = np.asarray(Image.open(OUT+'/../world/height.png')).astype(int); O = cao.shape[0]//2
    moc = json.load(open(os.environ.get('BAKED', OUT+'/../world/baked')+'/anchors.json')); tx, tz = int(moc['thap_canh'][0]), int(moc['thap_canh'][2]); R = 190
    o = cao[tz+O-R:tz+O+R+1, tx+O-R:tx+O+R+1]; trong = np.ones(o.shape, bool)
    for x, _, z, *_r in moc.values():
        a, b = int(z)-tz+R, int(x)-tx+R
        if 0 <= a <= 2*R and 0 <= b <= 2*R and math.hypot(x-tx, z-tz) > 24: trong[a, b] = False
    xa = distance_transform_edt(trong); go = maximum_filter(o, 19)-minimum_filter(o, 19)
    dau = (R+6, R-12); D = {dau: 0}; P = {}; q = [(0, dau)]
    while q:
        d, c = heapq.heappop(q)
        if d > D[c] or d > 420: continue
        for da in (-2, 0, 2):
            for db in (-2, 0, 2):
                n = (c[0]+da, c[1]+db)
                if n == c or not (0 <= n[0] <= 2*R and 0 <= n[1] <= 2*R): continue
                e = abs(int(o[n])-int(o[c]))
                if e > 2 or o[n] < 66: continue
                m = d+math.hypot(da, db)*(1+e*1.5+(6 if xa[n] < 25 else 0))
                if m < D.get(n, 1e9): D[n] = m; P[n] = c; heapq.heappush(q, (m, n))
    hop = [(go[n]*3+d*.05, n) for n, d in D.items() if 80 < math.hypot(n[0]-R, n[1]-R) < 170 and 150 < d and xa[n] > 55]
    dich = min(hop)[1]; di = [dich]
    while di[-1] != dau: di.append(P[di[-1]])
    di = [(b-R+tx, a-R+tz) for a, b in di[::-1]]; x, z = di[-1]
    return [c for p in di[:-5:8] for c in p], [x+.5, int(o[dich])+1, z+.5, 0]
_vet, _cho = _duong()
ENC['enc_huou_benh']['trail'] = _vet
_t = json.load(open(os.environ.get('BAKED', OUT+'/../world/baked')+'/anchors.json'))['thap_canh']
MOC = dict(enc_huou_benh=_cho, khac_thap=[_t[0], _t[1], _t[2]-6, _t[3]]) # khac_thap: hình khắc kiếm phổ, tránh chỗ Kaelen đứng
# lời chỉ đường nói đúng hướng con đường đi ra
def _huong(x, z): import math; return ('đông', 'đông nam', 'nam', 'tây nam', 'tây', 'tây bắc', 'bắc', 'đông bắc')[round(math.degrees(math.atan2(z, x))/45) % 8]
_h = _huong(_cho[0]-_vet[0], _cho[2]-_vet[1])
Q['dau_huou']['stages'][2]['text'] = Q['dau_huou']['stages'][2]['text'].replace('phía nam', 'phía '+_h)
for _n in ('_cung_hai', 'cung_d'): D['kaelen'][_n]['text'] = D['kaelen'][_n]['text'].replace('phía nam', 'phía '+_h)

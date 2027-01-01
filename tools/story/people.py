# Dân Solbrook theo sách lore của Hoa (04/04, 02/01, 04/01) và lịch trong ngày của mọi người. Chạy bên trong story.py.
def S(at, pose=None, when=None, t=None, hand=None):
    """Một chỗ trong ngày: xét từ trên xuống, chỗ đầu tiên hợp điều kiện và giờ sẽ được chọn. t = (từ, tới) tính theo tick, 0 là 6 giờ sáng."""
    return {k: v for k, v in dict(at=at, pose=pose, when=when, hand=hand, **({'from': t[0], 'to': t[1]} if t else {})).items() if v}
TOI, KHUYA = (11500, 13600), (13600, 23400)
def chat(npc_id, hello, ask, answer, *extra, when=None):
    """Một lời chào, một câu hỏi thêm, một câu trả lời. extra là các nút mua bán, thuê phòng."""
    talk(npc_id, idle=(when, hello, o(ask, '_more'), *extra), _more=(None, answer, *extra))
BUY = lambda s: o('Mua bán', act='shop:'+s)
GLOW = 'minecraft:lantern'
def dan(id, name, title, wake, bed, dam, pre, day, slump='guc', slim=False, scale=1, voice=None, eve=None, skin=None):
    """Một người Solbrook: chỗ trước lễ, chỗ xem thả đèn, dáng gục trong sương, giường, rồi lịch ngày sau khi tỉnh."""
    at = dam if isinstance(dam, str) else f'dam_{dam}'
    npc(id, name, title, [S(at, slump, 'mist'), S(at, 'lantern', 'le_dang', hand=GLOW), *[dict(p, when=' '.join(filter(None, (p.get('when'), '!morning')))) for p in pre],
        S(bed, 'tinhmien_giuong', f'!{wake}'), S(bed, 'ngu', 'hoi_1', t=KHUYA), *([eve] if eve else [S('plaza_b', 'dao', '!t:rain', t=TOI)]), *day], slim=slim, scale=scale, voice=voice, skin=skin)

npc('garrick', 'Garrick', 'Thợ rèn trưởng', [S('garrick_cot', 'tinhmien_dung', 'garrick_ngu !seal_4'), S('garrick_chan', 'guard', 'mist'), S('ngo_lo_ren', 'folded', 'le_dang'), S('garrick', 'hammer', '!morning', hand='vaeloria:solbrook_blade'), S('forge_bed0', 'ngu', t=KHUYA), S('garrick', 'hammer')], scale=1.05, voice='rieng')
npc('lyra', 'Lyra', 'Người vẽ bản đồ', [S('hoc_da', 'sit', 'mist'), S('lyra_suoi', 'read', '!morning'), S('ben_garrick', 'folded', 'w1 !lyra_nghi'), S('cho_ham', 'read', 'lyra_ham !w1'), S('hoc_da', None, '!w1'), S('lyra_bed0', 'ngu', t=KHUYA), S('lyra_suoi', 'read', '!t:rain', t=(0, 5500)), S('lyra', 'read')], slim=True, voice='rieng')
npc('bram', 'Bram', 'Lão quản ngựa', [S('bram_ngu', 'guc', 'mist'), S('stablehand', 'hips', '!morning'), S('stable_bed0', 'ngu', 'w1', t=(14500, 23000)), S('chuong', 'work', 't:rain'), S('stablehand', 'hips')], voice='rieng')
npc('maren', 'Bà Maren', 'Trưởng làng', [S('elder_inside', 'pray', 'mist'), S('truong_lang_dem', 'lantern', 'le_dang', hand=GLOW), S('truong_lang_dem', 'folded', '!morning'), S('elder_bed0', 'ngu', 'hoi_1', t=KHUYA), S('elder_inside', 'read', '!w1'), S('elder_inside', 'read', 't:rain'), S('elder_door', 'folded', t=(1000, 7000)), S('truong_lang_dem', 'folded')], slim=True, scale=.95, voice='rieng')
dan('hilda', 'Cô Hilda', 'Chủ Quán Trọ Đèn Lồng', 'w1', 'inn_bed0', 'inn_them', [S('inn_door', 'hips')], [S('inn_door', 'sit', '!hoi_1'), S('inn_door', 'work', '!t:rain', t=(0, 1600)), S('innkeeper', 'hips')], slim=True, eve=S('innkeeper', 'hips', 'hoi_1', t=(11500, 16500)))
dan('orin', 'Orin', 'Tiều phu', 'w1', 'h2_bed0', 9, [S('bo_cui', 'chop', hand='minecraft:iron_axe')], [S('inn_ghe', 'sit', 't:rain'), S('bo_cui', 'chop', hand='minecraft:iron_axe')], eve=S('inn_ghe', 'sit', t=TOI))
dan('elara', 'Elara', 'Dược sư', 'seal_1', 'healer_bed0', 4, [S('healer_door', 'folded')], [S('healer_inside', 'work', 't:rain'), S('healer_door', 'folded', t=(0, 5000)), S('healer_inside', 'work')], slim=True)
dan('tomas', 'Tomas', 'Thợ cối xay', 'seal_1', 'mill_bed0', 12, [S('miller', 'hips')], [S('miller', 'hips')])
dan('milo', 'Milo', 'Con trai Tomas', 'seal_1', 'baker_bed0', 14, [S('plaza_a', 'choi')], [S('baker_inside', None, 't:rain'), S('plaza_a', 'choi')], slump='tinhmien', scale=.7, voice='tre', eve=S('ngo_lo_ren', 'choi', t=TOI))
dan('mina', 'Mina', 'Con gái Tomas', 'seal_1', 'baker_bed1', 15, [S('plaza_a', 'choi')], [S('baker_inside', None, 't:rain'), S('plaza_a', 'choi')], slump='tinhmien', slim=True, scale=.68, voice='tre', eve=S('ngo_lo_ren', 'choi', t=TOI))
dan('kaito', 'Kaito', 'Ngư dân', 'seal_2', 'h4_bed0', 6, [S('fisher_spot', 'fish', hand='minecraft:fishing_rod')], [S('fisher_spot', 'fish', hand='minecraft:fishing_rod')])
dan('fenn', 'Fenn', 'Nhạc công lữ hành', 'seal_2', 'inn_bed1', 18, [S('dan_nhac', 'play_lute')], [S('inn_nhac', 'play_lute')], eve=S('inn_nhac', 'play_lute', t=TOI))
dan('lin', 'Lin', 'Thương nhân biên giới', 'seal_3', 'inn_bed2', 1, [S('market_stall', 'hips')], [S('inn_ghe2', 'sit', 't:rain'), S('market_stall', 'hips')], slim=True)
# Dân chưa có tên trong lore: gọi theo nghề
for id, nm, wk, bed, dam, pre, day, sl, sc, vo in (
 ('dan_banh', 'Thợ bánh', 'seal_1', 'baker_bed2', 0, S('baker_door', 'folded'), S('baker_inside', 'work'), 1, 1, None), ('dan_det', 'Thợ dệt', 'seal_1', 'h1_bed0', 2, S('may_dem', 'folded'), S('h1_inside', 'work'), 1, 1, None),
 ('dan_ong', 'Người nuôi ong', 'seal_1', 'h5_bed0', 3, S('h5_door', 'folded'), S('h5_door', 'folded'), 0, 1, None), ('dan_san', 'Thợ săn', 'seal_2', 'h2_bed1', 5, S('h2_door', 'guard', hand='minecraft:bow'), S('h2_door', 'guard', hand='minecraft:bow'), 0, 1, None),
 ('dan_da', 'Thợ đá', 'seal_2', 'h3_bed0', 7, S('h3_door', 'hips'), S('h3_door', 'work'), 0, 1, None), ('dan_ruong', 'Người làm vườn', 'w1', 'h5_bed1', 8, S('vuon', 'work', hand='minecraft:iron_hoe'), S('vuon', 'work', hand='minecraft:iron_hoe'), 0, 1, None),
 ('dan_ba', 'Bà cụ xóm trên', 'w1', 'h1_bed1', 10, S('plaza_b', 'folded'), S('h1_door', 'folded'), 1, .94, None), ('dan_cu', 'Ông cụ xóm dưới', 'w1', 'h3_bed1', 11, S('ghe_cay', 'sit'), S('ghe_cay', 'sit'), 0, .96, None),
 ('dan_co', 'Cô thợ giặt', 'w1', 'h4_bed1', 13, S('ben_giat', 'work'), S('ben_giat', 'work'), 1, 1, None), ('dan_anh', 'Người chở nước', 'seal_1', 'h5_bed2', 16, S('gieng_lang', 'work'), S('gieng_lang', 'work'), 0, 1, None),
 ('dan_nho_a', 'Cậu bé xóm trên', 'w1', 'h1_bed2', 17, S('san_tap', 'choi'), S('plaza_b', 'choi'), 0, .72, 'tre'), ('dan_nho_b', 'Cô bé xóm trên', 'w1', 'h1_bed3', 19, S('ngo_lo_ren', 'choi'), S('plaza_b', 'choi'), 1, .66, 'tre')):
    dan(id, nm, None, wk, bed, dam, [pre], [S(bed.split('_')[0]+'_inside', None, 't:rain'), day], slump='tinhmien' if vo or dam % 3 == 1 else 'guc', slim=bool(sl), scale=sc, voice=vo)
for i in range(6): npc(f'ao_tro_{i}', 'Người áo tro', 'Hội Tịch Mạch', [S(f'ao_tro_{i}', 'dao', 'mist ao_tro')], skin='cultist', voice='aotro')
npc('vaelen', 'Vaelen', 'Đội trưởng Hội Tịch Mạch', [S('vaelen_dem', 'point', 'mist ao_tro', hand='vaeloria:oathbreaker'), S('vaelen', 'quy', 'vaelen_down !vaelen_di', hand='vaeloria:oathbreaker'), S('vaelen', 'guard', 'morning !vaelen_fight !vaelen_down', hand='vaeloria:oathbreaker')], scale=1.08, voice='rieng')

# Người ở các địa danh ngoài làng: lính bỏ ngũ (không đánh nếu bạn nói chuyện), ông Harek giả điên ngồi câu, thợ ở mỏ đá trắng
npc('cuu_binh', 'Người lính không tên', 'Cựu binh Bạch Thành', [S('cuu_binh', 'folded')], voice='rieng'); npc('linh_a', 'Lính bỏ ngũ', None, [S('linh_canh', 'guard', hand='minecraft:bow')], voice='rieng')
npc('linh_b', 'Lính nấu bếp', None, [S('linh_bep', 'work')], voice='rieng'); npc('linh_c', 'Lính bỏ ngũ trẻ', None, [S('linh_ngoi', 'sit', t=(9000, 24000)), S('linh_gieng', 'work', hand='minecraft:iron_shovel')], voice='rieng')
npc('harek', 'Harek', 'Ông già câu suông', [S('harek_nha', 'ngu' if 0 else None, t=(14000, 23000)), S('harek_nha', None, 't:rain'), S('harek', 'fish', hand='minecraft:fishing_rod')], voice='rieng', scale=.97)
npc('tho_da_a', 'Thợ đẽo đá', None, [S('doc_cong', 'sit', t=(11500, 24000)), S('tho_da_a', 'hammer', hand='minecraft:iron_pickaxe')], voice='rieng'); npc('tho_da_b', 'Chị đốc công', None, [S('doc_cong', 'dao', t=(5500, 7000)), S('tho_da_b', 'read')], slim=True, voice='rieng')

SHRINE['shrine'] = 'Đền Nghỉ Solbrook'
shop('kho_lang', 'Kho chung của làng', tilda_bread=4, willow_tonic=18)
shop('hilda', 'Quán Trọ Đèn Lồng', tilda_bread=4, hunter_stew=12, apple_tart=9)
shop('orin', 'Củi gỗ của Orin', **{'minecraft:oak_log': 3, 'minecraft:oak_planks': 1, 'minecraft:torch': 1, 'minecraft:arrow': 1})
shop('elara', 'Tủ thuốc Elara', willow_tonic=16)
TRADE['buys'].update({'vaeloria:'+k: v for k, v in dict(boar_tusk=4, maple_resin=6, reed_fiber=2, crawler_shell=5, solbrook_iron=6, whitestone_ingot=14, moss_bone=5, deserter_badge=6, grey_cloth=4).items()})
recipe('apprentice_sword', 0, solbrook_iron=3); recipe('apprentice_garb', 10, solbrook_iron=3, boar_tusk=1)
recipe('solbrook_blade', 40, solbrook_iron=6, maple_resin=3); recipe('solbrook_mail', 60, solbrook_iron=8, boar_tusk=5, crawler_shell=4)
recipe('whitestone_sword', 160, whitestone_ingot=6, maple_resin=6, thorn_antler=1); recipe('whitestone_plate', 200, whitestone_ingot=8, crawler_shell=8, thorn_antler=1)

# ---------------------------------------------------------------- các thị trấn khác: lịch tự xếp từ chỗ làm việc
exec(open(os.path.join(HERE, 'townsfolk.py')).read())
an = json.load(open(os.environ.get('BAKED', OUT+'/../world/baked')+'/anchors.json'))
beds = {k: v for k, v in an.items() if '_bed' in k and k[-1].isdigit()}; used = {s['at'] for n in NPC.values() for s in n['stations']}
SQUARE = dict(dv=('dv_plaza', 'quan_inside'), bl=('bl_plaza', 'inn_guest_benlieu'), bt=('bt_plaza', 'inn_guest_bachthanh')); far = lambda a, b: math.dist(an[a][:3], an[b][:3])
for n_, (k, v) in enumerate(FOLK.items()):
    nm, job, at_, pose_, *look = v[:12]; hi, ask, ans = v[12:15]; kid = look[7] in ('kid', 'kidgirl'); guard = look[7] in ('guard', 'captain') or k == 'perrin'
    sq, tavern = min(SQUARE.values(), key=lambda q: far(q[0], at_)); hand = 'minecraft:iron_sword' if guard else None; j = n_*137 % 700
    bed = min((b for b in beds if b not in used), key=lambda b: far(b, at_)+(40 if b.split('_')[0] != at_.split('_')[0] else 0)); L = []
    if not guard:
        used.add(bed); L.append(S(bed, 'ngu', t=(13300+j, 23200+j//2)))
        if at_.endswith('_door'): L.append(S(at_[:-5]+'_inside', None, 't:rain'))
        if not kid and look[7] not in ('inn', 'priest', 'regent'): L += [S(tavern if n_ % 3 == 0 else sq, 'dao', '!t:rain', t=(11300+j, 13300+j)), S(sq, 'dao', '!t:rain', t=(5600+j, 6700+j)) if n_ % 2 else None]
    npc(k, nm, job, [*filter(None, L), S(at_, 'choi' if kid else pose_, hand=hand)], slim=bool(look[5]), scale=.7 if kid else .96 if look[6] else 1, voice='tre' if kid else 'linh' if guard else None)
    chat(k, hi, ask, ans, *[o(e[0], act=e[1], when=e[2] if len(e) > 2 else None) for e in v[15:]])
shop('oda', 'Sạp nông sản của Oda', tilda_bread=4, apple_tart=9); shop('pella', 'Sạp cá Pella', hunter_stew=12); shop('sander', 'Quầy quán trọ', hunter_stew=12, tilda_bread=5, willow_tonic=19)
shop('bram', 'Quán Bông Lúa', hunter_stew=12, tilda_bread=4); shop('tilda', 'Lò bánh', tilda_bread=4, apple_tart=9); shop('wren', 'Tủ thuốc bến sông', willow_tonic=18)
SHRINE.update(shrine_dongvang='Đền Nghỉ Đồng Vàng', shrine_benlieu='Đền Nghỉ Bến Liễu', shrine_bachthanh='Đền Nghỉ Bạch Thành')

# ---------------------------------------------------------------- gia súc, chó mèo, cá
def bay(at, type, n, r, when=None, nbt=None): HERD.append({k: v for k, v in dict(at=at, type=type if ':' in type else 'minecraft:'+type, count=n, spread=r, when=when, nbt=nbt).items() if v is not None})
bay('stall1', 'vaeloria:lantern_horse', 1, 0); bay('stall2', 'vaeloria:lantern_horse', 1, 0); bay('paddock', 'chicken', 5, 4); bay('inn_door', 'cat', 1, 2, nbt='{variant:"minecraft:red"}'); bay('forge_door', 'cat', 1, 2, nbt='{variant:"minecraft:jellie"}'); bay('fx_thac', 'salmon', 5, 3); bay('fisher_spot', 'cod', 5, 3)
bay('h5_door', 'sheep', 4, 6); bay('h3_door', 'chicken', 3, 4); bay('barn', 'cow', 4, 3); bay('dv_field', 'sheep', 5, 7); bay('nd5_door', 'chicken', 5, 5); bay('nd6_door', 'pig', 3, 4); bay('dv_plaza', 'cat', 1, 4); bay('bl_quay', 'cat', 2, 5, nbt='{variant:"minecraft:calico"}'); bay('bl_boat', 'salmon', 6, 3); bay('bl_quay', 'cod', 6, 4); bay('bt_kids', 'cat', 1, 4, nbt='{variant:"minecraft:persian"}'); bay('bt_flower', 'rabbit', 2, 3)

# ---------------------------------------------------------------- lời nói vu vơ
def chao(*lines, who=None, when=None, town=None): CHAT['greet'] += [{k: v for k, v in dict(town=town, who=who, when=when, a=a).items() if v} for a in lines]
def mot(*lines, who=None, when=None, town=None): CHAT['solo'] += [{k: v for k, v in dict(town=town, who=who, when=when, a=a).items() if v} for a in lines]
def doi(a, b, who=None, when=None, town=None): CHAT['pairs'].append({k: v for k, v in dict(town=town, who=who, when=when, a=a, b=b).items() if v})
LE = '!mist !morning'; SOL = 'Solbrook'
chao('Chào học việc! Tối nay nhớ ra quảng trường nhé.', 'Áo cháu dính muội than kìa. Mà thôi, đêm hội ai nhìn.', 'Garrick cho cháu nghỉ sớm à? Chuyện lạ đấy.', when=LE, town=SOL); chao('Anh ơi, đèn của anh vẽ hình gì?', 'Tối nay em được thức khuya!', who='tre', when=LE, town=SOL)
chao('Chào buổi sáng.', 'Sáng nay trời trong quá.', 'Đi đường xa à? Uống ngụm nước đã.', when='morning t:morning'); chao('Chào bạn. Hôm nay đông người nhỉ.', 'Ghé chợ chưa? Trưa là hết đồ ngon.', 'Đường xa vất vả rồi.', when='morning t:day'); chao('Trời sắp tối rồi, đừng đi xa.', 'Tối ấm nhé.', when='morning t:eve'); chao('Đêm nay đường tối, bạn cầm đèn theo.', when='t:night')
chao('Đuổi theo em nè!', 'Anh cao ghê!', 'Anh có ngựa không? Cho em sờ bờm với!', who='tre', when='morning'); chao('Đi đứng cẩn thận.', 'Giữ trật tự.', 'Vũ khí để trong vỏ khi vào chợ.', who='linh')
chao('Mưa thế này mà bạn còn đi.', 'Vào hiên trú đi, ướt hết rồi.', when='t:rain')
chao('Nhẹ chân thôi cháu. Cả làng đang ngủ.', 'Bà vừa đọc tới nhà cuối xóm dưới.', who='maren', when='morning !w1'); chao('Ăn gì chưa cháu?', 'Lại đây bà nhìn mặt cái nào.', who='maren', when='w1')
chao('Con Đèn cứ ngóng về phía đồi. Nó ngửi thấy gì đó.', 'Bốn máng cỏ mà có mình lão đổ. Yên quá.', who='bram', when='morning !w1'); chao('Đi vòng ra trước nó, nhóc.', 'Bờm nó hôm nay sáng hơn hôm qua đấy.', who='bram', when='w1')
chao('Cẩn thận sợi chỉ dưới chân!', 'Đợi chút, tôi vẽ nốt khúc suối này.', who='lyra', when='w1')
chao('Giáp để ngoài cổng, kiếm để trong vỏ. Vậy là vào được.', who='cuu_binh'); chao('Đứng đó. …À, dân làng. Qua đi.', who='linh_a'); chao('Ngửi thấy chưa? Hành với củ cải đấy.', who='linh_b'); chao('Đừng dẫm lên mấy viên gạch đó. Tôi vác chúng ra đây cho hả giận.', who='linh_c')
chao('Suỵt! Cá đang ngủ trưa.', 'Hai bầu rưỡi bên trái, ba bầu bên phải… Chào cá.', who='harek'); chao('Đi vòng bên phải, đá đang treo trên đầu đấy.', who='tho_da_b'); chao('Bụi đấy, nheo mắt lại.', who='tho_da_a')
mot('Ba khoanh ngược, một khoanh xuôi. Không, cái đó là của năm kia.', 'Nước không nói dối. Người ghi mực nước thì có.', who='harek'); mot('Mười chín khối nữa là đủ chuyến.', who='tho_da_b')
doi('Thả một ngọn đèn qua suối sâu…', '…gió thu mang lửa đi về đâu?', when=LE, town=SOL); doi('Năm nay đèn nhà tôi vẽ cánh đồng lúa.', 'Thì năm nào chị chẳng vẽ cánh đồng lúa.', when=LE, town=SOL); doi('Gió tối nay đổi chiều, bác thấy không?', 'Gió suối ấy mà. Mặc thêm áo vào.', when=LE, town=SOL); doi('Bánh vỏ tro ra lò chưa?', 'Ra rồi, mà lũ trẻ ăn hết nửa mẻ.', when=LE, town=SOL)
doi('Cậu thả đèn cho ai?', 'Cho bà. Bà thích đèn to.', who='tre', when=LE, town=SOL); doi('Đố chị bắt được em!', 'Đứng lại! Đèn của chị!', who='tre'); doi('Ngày xưa có chú ngựa trắng nuốt đốm than vàng vào bờm…', '…rồi chạy đi soi đường cho dân làng về nhà! Kể mãi!', who='tre')
RUMOR = ['Nghe nói thợ rèn Garrick hồi trẻ từng đập nát khuôn đúc ngay trước mặt quan Bạch Thành rồi bỏ đi biệt tích đấy.', 'Đừng có dại mà chui vào Đầm Sậy lúc chạng vạng — có con cóc to bằng cái cối xay lúa phun bùn lạnh buốt.', 'Mấy tay lính đào ngũ ở Đồng Lúa Vàng lạ lắm, bọn nó không cướp lương dân thường, chỉ chặn xe chở gạch xây giếng của triều đình.', 'Con bé Lyra ở Bến Liễu lại đi vẽ bản đồ chỗ cấm nữa rồi. Giống hệt tính bướng của bố mẹ nó hồi xưa.', 'Ngựa Đèn dạo này cứ tới gần Đồi Đá Trắng là bồn chồn không chịu đi thẳng — bảo sao lúa năm nay lép hết nửa ruộng.', 'Ông quản ngựa Bram bảo đêm Thả Đèn đàn ngựa dậm chuồng ầm ĩ trước khi sương tràn xuống tới nửa khắc.']
for r_, a_ in zip(RUMOR, ('Suỵt, nói nhỏ thôi.', 'Thế nên tôi có đi đâu.', 'Ừ. Mà ai dám hỏi họ vì sao.', 'Ở bến này ai chẳng thương nó.', 'Lúa vỏ trắng. Chuyện dưới giếng cứ để nắp đá lo.', 'Ngựa khôn hơn mình thật.')): doi(r_, a_, when='morning')
doi('Trắng ở tường thành…', '…xám ở đáy giếng. Đừng nói ở đây.', town='Bạch Thành'); doi('Hôm nay cá lên giá nữa à?', 'Nước rút, cá cũng rút. Bác trả bao nhiêu?', town='Bến Liễu'); doi('Ba cái cối vẫn đứng im.', 'Trục sắt còn trong tay bọn đào ngũ thì quay sao được.', town='Đồng Vàng'); doi('Bông này nhẹ quá. Bóp thử xem.', 'Lép. Toàn vỏ trắng, không có ruột.', town='Đồng Vàng')
mot('Sương gì mà… êm thế này…', when='mist'); mot('Nhẹ tay thôi. Đầu bà cụ gối lên áo tôi đây.', 'Đứa nhỏ này còn cầm đèn. Đừng gỡ khỏi tay nó.', 'Nhà này ba người. Đủ chăn rồi.', 'Đóng cửa sổ lại, gió lùa đấy.', who='aotro')
mot('Một nhát lệch, một mạng lệch…', who='garrick', when=LE); mot('Gió đổi hướng nữa. Từ miệng giếng?', 'Sáu… bảy… bảy bước rưỡi.', who='lyra'); mot('Ngoan nào, Đèn. Ăn đi con.', 'Cái chân này lại báo mưa rồi.', who='bram'); mot('Củ cải, muối, thêm nắm hành…', who='hilda', when='w1'); mot('Hôm nay cối nước chạy đều thật.', who='tomas', when='seal_1')
mot('Mưa thế này lúa lại đổ.', when='t:rain'); mot('Mùi bánh vỏ tro kìa…', 'Lại quên mất chìa khóa.', 'Phải sửa cái mái trước mùa đông.', 'Mùa thu năm nay dài ghê.', when='morning t:day')

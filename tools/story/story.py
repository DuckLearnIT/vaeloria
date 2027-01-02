"""Cốt truyện Aurelia: NPC, nhiệm vụ, hội thoại, đoạn kể, nhóm quái. Chạy: python3 story.py"""
import json, os
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data/vaeloria/story'); os.makedirs(OUT, exist_ok=True)
import math
NPC, Q, D, SC, ENC, SHRINE, PLAYS, DOCS, USE = [{} for _ in range(9)]; HERD, CHAT = [], dict(greet=[], pairs=[], solo=[])
TRADE = dict(shops={}, buys={}, recipes=[])
def shop(id, name, **items): TRADE['shops'][id] = dict(name=name, sells=[dict(item=k if ':' in k else 'vaeloria:'+k, price=v) for k, v in items.items()])
def recipe(item, copper, when=None, job=None, **cost): TRADE['recipes'].append({k: v for k, v in dict(item='vaeloria:'+item, copper=copper, when=when, job=job, cost=[f'vaeloria:{k}*{v}' for k, v in cost.items()]).items() if v is not None})
def npc(id, name, title, stations, slim=False, scale=1, skin=None, voice=None): NPC[id] = {k: v for k, v in dict(name=name, title=title, skin=skin or id, slim=slim, scale=scale, voice=voice, stations=stations).items() if v is not None}
def quest(id, name, giver, about, stages, level=1, main=False, requires=(), xp=0, copper=0, items=(), set=(), next=None):
    Q[id] = {k: v for k, v in dict(name=name, main=main, level=level, giver=giver, about=about, requires=list(requires), stages=stages, xp=xp, copper=copper, items=[i if ':' in i else 'vaeloria:'+i for i in items], set=list(set), next=next).items() if v not in (None, [])}
def st(type, target, text, count=0, at=None, radius=0, set=(), give=(), take=(), prompt=None, play=None):
    f = lambda l: [i if ':' in i else 'vaeloria:'+i for i in l]
    return {k: v for k, v in dict(type=type, target=('vaeloria:'+target if type == 'collect' and ':' not in target else target), text=text, count=count, at=at, radius=radius, set=list(set), give=f(give), take=f(take), prompt=prompt, play=play).items() if v not in (None, 0, [])}
def o(say, to=None, act=None, when=None): return {k: v for k, v in dict(say=say, when=when, act=act, to=to).items() if v}
def talk(who, **nodes):
    """Nút bắt đầu bằng _ chỉ tới được qua lựa chọn. Còn lại xét từ trên xuống, nút đầu tiên hợp điều kiện sẽ hiện."""
    D.setdefault(who, {}); 
    for k, v in nodes.items():
        when, text, *opts = v; D[who][k] = {q: w for q, w in dict(when=when, text=text, options=opts).items() if w}
HERE = os.path.dirname(os.path.abspath(__file__))
for part in ('people.py', 'act1.py', 'act2.py', 'mage.py', 'kiem.py', 'cung.py', 'phong.py', 'congtrinh.py', 'dan_kinh_do.py'): exec(open(os.path.join(HERE, part)).read())
import runpy; runpy.run_path(os.path.join(HERE, 'films.py'))['ap_gio'](PLAYS)   # cutscene: hình ở canh.py, giờ của từng việc cũng dời theo ở đó
an = json.load(open(os.environ.get('BAKED', OUT+'/../world/baked')+'/anchors.json')); an.update(MOC)
# thú dữ ngoài hoang dã: tên điểm enc_<vùng>_<loài>_<số> do tools/world/wild.py đặt
LV = dict(solbrook=(1, 4), wheat=(3, 6), willow=(4, 7), maple=(5, 8), windhill=(6, 9), reedmarsh=(7, 10), whitestone=(8, 12))
for a in an:
    if a.startswith('enc_') and a.count('_') == 3:
        _, rid, m, i = a.split('_'); lo, hi = LV[rid]; i = int(i)
        ENC[a] = dict(at=a, spread=9, level=hi if m == 'stag' else lo+i % (hi-lo+1), mobs=['thorn_stag'] if m == 'stag' else [f'{m}*{(1 if rid == "solbrook" else 2)+i % 2}'], days=3 if m == 'stag' else 1, near=46)
PLACE = {k: {a: b for a, b in dict(name=n, note=d, at=at, radius=r, low=low).items() if b is not None} for k, n, d, at, r, low in (
 ('dinh_huong', 'Đỉnh Hương Ấn', 'Quả chuông đồng không ai gióng', 'fx_bell', 20, None), ('gieng_co', 'Giếng Cổ', 'Nắp đá ba tấc đã bị kéo lệch', 'fx_well', 15, None), ('doi_bia_reu', 'Đồi Bia Rêu', 'Chín tấm bia, chữ đã mòn', 'bia_reu_1', 14, None),
 ('giengsau', 'Hầm Mộ Giếng Sâu', 'Ngôi mộ không có tên dòng họ', 'ham3', 80, 61), ('trai_dao_ngu', 'Trại Lính Đào Ngũ', 'Giáp để lại ngoài cổng', 'trai_dao_ngu', 25, None), ('cua_dap', 'Cửa Đập Cổ', 'Nước Sông Liễu nín thở ở cửa giữa', 'fx_dap', 34, None),
 ('mo_co', 'Mộ Cổ Kỵ Sĩ Đời Đầu', 'Rừng Phong Lâm', 'mo_co', 15, None), ('phong_trang', 'Gốc Phong Trắng', 'Cây duy nhất không đỏ', 'phong_trang', 13, None), ('thap_canh', 'Tháp Canh Đổ', 'Ván cờ còn chín quân', 'ban_co', 17, None), ('trai_cuop', 'Trại Cướp Vách Đá', 'Sàn gỗ chìa ra vực', 'trai_cuop', 17, None),
 ('to_dai_bang', 'Tổ Đại Bàng Đá', 'Cột đá cô lập, chưa leo lên được', 'chan_cot', 16, None), ('coi_hong', 'Cối Gió Bị Cào', 'Vết móng sâu như đục sắt', 'coi_hong', 13, None), ('xom_hoang', 'Xóm Bỏ Hoang', 'Rìa Đầm Sậy', 'xom_hoang', 15, None), ('cong_ngam', 'Cửa Cống Ngầm Cổ', 'Mùi bùn sắt, tiếng nước nhỏ giọt', 'cong_ngam', 17, None),
 ('mo_da', 'Mỏ Đá Trắng', 'Nơi Bạch Thành được đẽo ra', 'mo_da', 30, None), ('mo_dong', 'Mỏ Sắt Bỏ Hoang', 'Lệnh đóng cửa của Xưởng Đúc Hoàng Gia', 'mo_dong', 9, None), ('cong_co', 'Cống Ngầm Cổ', 'Nước ngập mắt cá, tiếng nhỏ giọt đều đặn', 'cong_1', 34, 56), ('phong_elena', 'Phòng Khám Của Elena', 'Kệ thuốc vỡ, chiếc khăn sờn', 'phong_kham', 9, 56), ('ham_bach', 'Hầm Bạch Thành', 'Tượng kỵ sĩ quay lưng', 'enc_tuong', 15, 88), ('tru_an_nam', 'Trụ Ấn Phương Nam', 'Ba mươi thước dưới Sảnh Trắng', 'tru_an', 30, 80), ('xuong_duc', 'Xưởng Đúc Hoàng Gia', 'Nơi Garrick từng làm thợ rèn trưởng', 'xuong_duc', 16, None), ('cong_deo', 'Cổng Đèo Sương', 'Đóng chặt đã mấy chục năm', 'cong_deo', 22, None), ('cot_trang', 'Giếng Cạn Đồng Vàng', 'Cột đá trắng dựng ngay miệng giếng', 'cot_trang', 9, None))}
PLACE.update({k: {a: b for a, b in dict(name=n, note=d, at=at, radius=r, low=low).items() if b is not None} for k, n, d, at, r, low in PLACE_MOI})
assert all(v['at'] in an for v in PLACE.values()), [v['at'] for v in PLACE.values() if v['at'] not in an]
for n, d in dict(landmarks=PLACE, npcs=NPC, quests=Q, dialogue=D, scenes=SC, encounters=ENC, trade=TRADE, shrines=SHRINE, plays=PLAYS, docs=DOCS, interacts=USE, critters=HERD, chatter=CHAT, guilds=GUILD, auction=AUCTION, anchors=MOC).items(): json.dump(d, open(f'{OUT}/{n}.json', 'w'), ensure_ascii=False, indent=1)
# tự kiểm: tham chiếu nào cũng phải có thật
err = []
for w, ns in D.items():
    for n in ns.values():
        for op in n.get('options', []):
            for a in op.get('act', '').split():
                if a.startswith('play:') and a[5:] not in PLAYS or a.startswith('shop:') and a[5:] not in TRADE['shops'] or a.startswith('doc:') and a[4:] not in DOCS: err.append(f'{w} thiếu {a}')
for i, q in Q.items():
    for s in q['stages']:
        if s.get('play') and s['play'] not in PLAYS: err.append(f'{i} thiếu đoạn {s["play"]}')
        if s['type'] == 'doc' and s['target'] not in DOCS: err.append(f'{i} thiếu văn bản {s["target"]}')
        if s['type'] in ('clear', 'track') and s['target'] not in ENC: err.append(f'{i} thiếu nhóm {s["target"]}')
for w, ns in D.items():
    for k, n in ns.items():
        for op in n.get('options', []):
            if op.get('to') and op['to'] not in ns: err.append(f'{w}.{k} -> {op["to"]}')
            for a in op.get('act', '').split():
                if a.split(':')[0] in ('accept', 'next') and a.split(':')[1] not in Q: err.append(f'{w}.{k} act {a}')
for i, q in Q.items():
    for r in q.get('requires', []):
        if not r.startswith('f:') and r not in Q: err.append(f'{i} requires {r}')
    for s in q['stages']:
        if s['type'] == 'talk':
            if s['target'] not in NPC: err.append(f'{i} talk {s["target"]}')
            elif not any(f'next:{i}' in op.get('act', '') for n in D.get(s['target'], {}).values() for op in n.get('options', [])): err.append(f'{i}: {s["target"]} không có câu next:{i}')
for i, n in NPC.items():
    for q in n['stations']:
        if q['at'] not in an: err.append(f'npc {i} thiếu điểm {q["at"]}')
for i, q in Q.items():
    for s in q['stages']:
        for a in ([s['target']] if s['type'] in ('use', 'reach') else [])+([s['at']] if 'at' in s else []):
            if a not in an: err.append(f'{i} thiếu điểm {a}')
for i, e in ENC.items():
    if e['at'] not in an: err.append(f'enc {i} thiếu điểm {e["at"]}')
for i, u in USE.items():
    if u['at'] not in an: err.append(f'chạm {i} thiếu điểm {u["at"]}')
    for a in u['act'].split():
        if a.startswith('tp:') and a[3:] not in an: err.append(f'chạm {i} thiếu điểm {a}')
        if a.startswith('doc:') and a[4:] not in DOCS: err.append(f'chạm {i} thiếu văn bản {a}')
for i, bs in PLAYS.items():
    for q in bs:
        if 'at' in q and q['at'] not in an: err.append(f'diễn {i} thiếu điểm {q["at"]}')
        if q['act'] == 'say' and q['who'] not in NPC: err.append(f'diễn {i} thiếu người {q["who"]}')
for q in HERD:
    if q['at'] not in an: err.append(f'bầy thiếu điểm {q["at"]}')
SK = os.path.join(HERE, '../../src/main/resources/assets/vaeloria/textures/entity/npc')
for i, n in NPC.items():
    if not os.path.exists(f'{SK}/{n["skin"]}.png'): err.append(f'npc {i} thiếu skin {n["skin"]}')
print(len(NPC), 'NPC', len(Q), 'nhiệm vụ', sum(len(d) for d in D.values()), 'đoạn thoại', len(ENC), 'nhóm quái'); print('\n'.join(err) or 'tham chiếu đều đúng')

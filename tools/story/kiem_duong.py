"""Đi thử mọi nhiệm vụ trên giấy: nói chuyện với đúng người ở đúng bước thì có nhận và sang bước được không.
Mỗi nhiệm vụ thử hai lần: chưa làm việc nào khác, và đã làm xong mọi việc khác. Chạy: python3 kiem_duong.py"""
import json, os
S = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data/vaeloria/story/'); J = lambda n: json.load(open(S+n+'.json')); D, Q, N = J('dialogue'), J('quests'), J('npcs')
class Nguoi:
    def __init__(s, q, xong): s.q = dict(q); s.xong = set(xong); s.flags = set(); s.world = set(); s.job = 'kiem_si'
    def con(s, i): w = Q[i]; return i not in s.q and i not in s.xong and all(r[2:] in s.world if r.startswith('f:') else r in s.xong for r in w.get('requires') or [])
    def test(s, t):
        if t.startswith('can:'): return s.con(t[4:])
        if t.startswith('f:'): return t[2:] in s.world
        if t.startswith('t:'): return t in ('t:day',)
        if t.startswith('p:'): return t[2:] in s.flags
        if t.startswith('a:'): return False
        if t.startswith('side:'): return False
        if t.startswith('job:'): return t[4:] == s.job
        if t.startswith('gold:'): return True
        if t.endswith('+'): return t[:-1] in s.xong
        if ':' not in t: return t in s.q
        i, w = t.split(':'); a, _, b = w.partition('-'); return i in s.q and int(a) <= s.q[i] <= int(b or a)
    def co(s, when): return not when or all(any((not s.test(t[1:])) if t[0] == '!' else s.test(t) for t in g.split('|')) for g in when.split())
    def noi(s, ai, act):
        """Gặp một người, bấm mọi lựa chọn có được; trả về đúng nếu có lựa chọn mang hành động act."""
        ns = D.get(ai, {}); dau = next((k for k, n in ns.items() if k[0] != '_' and s.co(n.get('when'))), None); cho = [dau]; qua = set()
        while cho:
            k = cho.pop()
            if k in qua or k not in ns: continue
            qua.add(k)
            for x in ns[k].get('options') or []:
                if not s.co(x.get('when')): continue
                if act in (x.get('act') or '').split(): return True, dau
                if x.get('to'): cho.append(x['to'])
        return False, dau
loi = []
for i, q in Q.items():
    for kieu in ('chưa làm gì khác', 'xong mọi việc khác'):
        can = set(); mo = [i]
        while mo: [(can.add(r), mo.append(r)) for r in Q[mo.pop()].get('requires') or [] if not r.startswith('f:') and r not in can]
        p = Nguoi({}, can if kieu[0] == 'c' else set(Q)-{i}); p.world |= {r[2:] for r in q.get('requires') or [] if r.startswith('f:')}
        if kieu[0] == 'x': p.flags |= {f'{g}_{n}' for g in ('maohiem', 'thuongnhan', 'thoren') for n in (1, 2, 3, 4)}
        g = {'mh': 'maohiem', 'tn': 'thuongnhan', 'tr': 'thoren'}.get(i[:2]) if i[2:3] == '_' else None
        if g: p.flags |= {f'{g}_thu_{i[3]}', f'{g}_1'}
        elif i in ('buong_ba',): p.flags.add('thuongnhan_1')
        ok, nut = p.noi(q['giver'], 'accept:'+i) if q.get('giver') else (True, '')
        if not ok: loi.append((i, kieu, 'không nhận được ở', q['giver'], 'câu đang hiện:', nut))
        p.q[i] = 0
        for n, st in enumerate(q['stages']):
            p.q[i] = n
            if st['type'] == 'talk':
                ok, nut = p.noi(st['target'], 'next:'+i)
                if not ok: loi.append((i, kieu, 'bước', n, 'kẹt ở', st['target'], 'câu đang hiện:', nut))
            p.world |= set(st.get('set') or [])
for l in loi: print(*l)
print(len(Q), 'nhiệm vụ,', len(loi), 'chỗ kẹt')

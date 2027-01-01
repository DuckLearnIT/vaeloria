"""Dựng gói Vaeloria-am-thanh.zip cho modpack: nhạc có giấy phép cho dùng lại, và tiếng môi trường từng vùng (moi_truong.py).
Chạy: python3 -I nhac.py THU_MUC_TAM Vaeloria-am-thanh.zip [GHI-NGUON.md]
Cần ffmpeg có libvorbis. Nhạc KHÔNG nằm trong repo: script tải từ Modrinth, kiểm mã băm, cân to nhỏ rồi nén lại.
nhac.json: nguon = gói tải về, bai = bài lấy ra, canh = cảnh nào phát bài nào, cho/khu/vung/quai = chỗ nào là cảnh nào."""
import json, os, re, subprocess, sys, hashlib, urllib.request, zipfile
from concurrent.futures import ThreadPoolExecutor
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import moi_truong
NS = 'vaeloria_nhac'
CC = {'Alexander Nakarada': ('CC BY 4.0', 'https://creativecommons.org/licenses/by/4.0/', 'https://www.serpentsoundstudios.com'),
      'Arthur Vyncke': ('CC BY 3.0', 'https://creativecommons.org/licenses/by/3.0/', 'https://soundcloud.com/arthurvost'),
      'PeriTune': ('CC BY 3.0', 'https://creativecommons.org/licenses/by/3.0/', 'https://peritune.com')}
LOUD, PEAK = -18.0, -1.5   # ngang nhạc gốc Minecraft (đo được trung vị khoảng -17,5 LUFS)

def get(url):
    return urllib.request.urlopen(urllib.request.Request(url, headers={'User-Agent': 'vaeloria-modpack/1.0'}), timeout=300).read()

def source(tmp, key, src):
    path = f'{tmp}/{key}.zip'
    v = json.loads(get('https://api.modrinth.com/v2/version/' + src['ban'])); f = next((x for x in v['files'] if x['primary']), v['files'][0])
    if not os.path.exists(path) or hashlib.sha512(open(path, 'rb').read()).hexdigest() != f['hashes']['sha512']:
        b = get(f['url']); assert hashlib.sha512(b).hexdigest() == f['hashes']['sha512'], key
        open(path, 'wb').write(b)
    return zipfile.ZipFile(path)

def measure(path, chain):
    e = subprocess.run(['ffmpeg', '-hide_banner', '-nostdin', '-i', path, '-af', chain + 'ebur128=peak=true', '-f', 'null', '-'], capture_output=True, text=True).stderr
    tail = e[e.rindex('Summary:'):]
    return float(re.search(r'I:\s+(-?[\d.]+) LUFS', tail)[1]), float(re.search(r'Peak:\s+(-?[\d.]+) dBFS', tail)[1])

def encode(job):
    src, out = job
    if os.path.exists(out + '.json'): return json.load(open(out + '.json'))   # đã nén ở lần chạy trước, xóa thư mục tạm nếu đổi cách nén
    trim = 'silenceremove=start_periods=1:start_threshold=-55dB,areverse,silenceremove=start_periods=1:start_threshold=-55dB,areverse,'
    i, p = measure(src, trim); gain = LOUD - i
    chain = trim + f'volume={gain:.2f}dB'
    if p + gain > PEAK: chain += f',alimiter=limit={10**(PEAK/20):.4f}:level=disabled:attack=5:release=80'
    subprocess.run(['ffmpeg', '-v', 'error', '-nostdin', '-y', '-i', src, '-map', '0:a', '-map_metadata', '-1', '-af', chain, '-ar', '44100', '-ac', '2', '-c:a', 'libvorbis', '-q:a', '3', out], check=True)
    i2, p2 = measure(out, '')
    d = float(subprocess.run(['ffprobe', '-v', 'error', '-show_entries', 'format=duration', '-of', 'csv=p=0', out], capture_output=True, text=True).stdout)
    r = dict(truoc=i, sau=i2, dinh=p2, dai=d, co=os.path.getsize(out)); json.dump(r, open(out + '.json', 'w')); return r

def main(tmp, out, credit=None):
    plan = json.load(open(HERE + '/nhac.json', encoding='utf-8')); os.makedirs(tmp + '/ra', exist_ok=True); os.makedirs(tmp + '/vao', exist_ok=True)
    zips = {k: source(tmp, k, s) for k, s in plan['nguon'].items()}
    used = [t for s in plan['canh'].values() for side in ('day', 'night') for t in s.get(side, [])]
    assert set(used) == set(plan['bai']), set(used) ^ set(plan['bai'])
    jobs, info = [], {}
    for n, (tid, what) in enumerate(plan['bai'].items()):
        key = tid[:2]; src = plan['nguon'][key]
        if isinstance(what, list): name, title, by = what; lic, url, home = CC[by]
        else: name = what or tid[3:]; title = f'Evengard, bài {n + 1}'; by, lic, url, home = src['tac_gia'], src['giay_phep'], 'https://creativecommons.org/publicdomain/zero/1.0/', src['trang']
        hit = [x for x in zips[key].namelist() if x == src['goc'] + name + '.ogg']; assert len(hit) == 1, (tid, name)
        raw = f'{tmp}/vao/{tid}.ogg'; open(raw, 'wb').write(zips[key].read(hit[0]))
        jobs.append((raw, f'{tmp}/ra/{tid}.ogg')); info[tid] = dict(title=title, by=by, lic=lic, url=url, home=home, goi=src['trang'], file=name + '.ogg')
    with ThreadPoolExecutor(4) as ex:
        for tid, r in zip(plan['bai'], ex.map(encode, jobs)): info[tid].update(r)
    scenes = {k: {a: b for a, b in v.items() if a != 'ten'} for k, v in plan['canh'].items() if not k.startswith('_')}
    music = dict(tracks={t: dict(sound=f'{NS}:{t}', title=i['title'], by=i['by']) for t, i in info.items()}, scenes=scenes,
                 zones=plan['cho'], towns=plan['khu'], regions=plan['vung'], kingdoms=plan['vuong_quoc'], foes=plan['quai'])
    sound = lambda t: {'name': f'{NS}:{t}', 'stream': True}
    where = lambda t: ', '.join(v['ten'] + (' (đêm)' if t not in v.get('day', []) else '') for v in plan['canh'].values() if t in v.get('day', []) + v.get('night', []))
    md = ['# Nhạc trong modpack Vaeloria', '', 'Mỗi bài đều có giấy phép cho phép đưa vào game. Bài đã được cân lại to nhỏ, cắt khoảng lặng ở hai đầu và nén lại sang OGG.', '',
          '| Bài | Tác giả | Giấy phép | Phát ở đâu | Dài |', '|---|---|---|---|---|']
    md += [f"| {i['title']} | {i['by']} | [{i['lic']}]({i['url']}) | {where(t)} | {int(i['dai'] // 60)}:{int(i['dai'] % 60):02d} |" for t, i in info.items()]
    md += ['', '## Nguồn', ''] + [f"- {s['trang']}: {s['ghi']}" for s in plan['nguon'].values()] + [f'- {a}: {h}' for a, (_, _, h) in CC.items()]
    md = '\n'.join(md) + '\n'
    with zipfile.ZipFile(out, 'w', zipfile.ZIP_STORED) as z:
        z.writestr('pack.mcmeta', json.dumps({'pack': {'pack_format': 15, 'description': 'Nhạc và tiếng môi trường Vaeloria'}}, ensure_ascii=False))
        z.writestr('GHI-NGUON.md', md)
        z.writestr('assets/vaeloria/music.json', json.dumps(music, ensure_ascii=False, indent=1))
        z.writestr(f'assets/{NS}/sounds.json', json.dumps({t: {'sounds': [sound(t)]} for t in info}, indent=1))
        z.writestr('assets/minecraft/sounds.json', json.dumps({'music.menu': {'replace': True, 'sounds': [sound(t) for t in plan['canh']['_title']['day']]}}, indent=1))
        for path, text in moi_truong.files().items(): z.writestr(path, text)
        for t in info: z.write(f'{tmp}/ra/{t}.ogg', f'assets/{NS}/sounds/{t}.ogg')
    if credit: open(credit, 'w', encoding='utf-8').write(md)
    json.dump(info, open(tmp + '/do.json', 'w'), ensure_ascii=False, indent=1)
    L = [i['sau'] for i in info.values()]; print(len(info), 'bài,', round(sum(i['dai'] for i in info.values()) / 60), 'phút,', round(os.path.getsize(out) / 1e6, 1), 'MB, to nhỏ', min(L), 'tới', max(L), 'LUFS, đỉnh cao nhất', max(i['dinh'] for i in info.values()))
if __name__ == '__main__': main(*sys.argv[1:])

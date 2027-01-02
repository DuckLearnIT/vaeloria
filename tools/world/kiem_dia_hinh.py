"""Kiểm định định lượng địa hình sau khi dựng: đếm mô lồi/hố lõm 1-2 khối, phân bố độ dốc, độ dốc đường cái và kiểm 100% cửa nhà."""
import gzip, json, math, os, struct, sys
import numpy as np
from PIL import Image
from paths import WORK
from regions import HALF, INDEX, R, SEA, SIZE

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '../..'))
WORLD_DIR = os.path.join(ROOT, 'src/main/resources/data/vaeloria/world')
BAKED_DIR = os.environ.get('BAKED', os.path.join(WORLD_DIR, 'baked'))


def bump_stats(H, land=None, river=None, region=None):
    """Đếm số ô lồi/lõm cô lập 1-2 khối trên đất liền khô."""
    c = H[1:-1, 1:-1].astype(np.int16)
    n, s, w, e = H[:-2, 1:-1], H[2:, 1:-1], H[1:-1, :-2], H[1:-1, 2:]
    nw, ne, sw, se = H[:-2, :-2], H[:-2, 2:], H[2:, :-2], H[2:, 2:]
    lower4 = (n < c).astype(np.uint8) + (s < c).astype(np.uint8) + (w < c).astype(np.uint8) + (e < c).astype(np.uint8)
    higher4 = (n > c).astype(np.uint8) + (s > c).astype(np.uint8) + (w > c).astype(np.uint8) + (e > c).astype(np.uint8)
    lower8 = lower4 + (nw < c).astype(np.uint8) + (ne < c).astype(np.uint8) + (sw < c).astype(np.uint8) + (se < c).astype(np.uint8)
    higher8 = higher4 + (nw > c).astype(np.uint8) + (ne > c).astype(np.uint8) + (sw > c).astype(np.uint8) + (se > c).astype(np.uint8)

    dry = c >= SEA + 1
    if land is not None:
        dry &= land[1:-1, 1:-1] > 4.0
    if river is not None:
        dry &= river[1:-1, 1:-1] >= 3.5

    bumps = int((dry & ((lower4 >= 3) | (lower8 >= 6))).sum())
    pits = int((dry & ((higher4 >= 3) | (higher8 >= 6))).sum())
    total_dry = max(1, int(dry.sum()))

    # Phân bố độ dốc cục bộ (bước nhảy lớn nhất tới 4 hàng xóm)
    md = np.maximum(np.maximum(np.abs(c - n), np.abs(c - s)), np.maximum(np.abs(c - w), np.abs(c - e)))
    flat = int((dry & (md == 0)).sum())
    step1 = int((dry & (md == 1)).sum())
    steep2 = int((dry & (md >= 2)).sum())

    # Riêng vùng đồng bằng Aurelia (solbrook, wheat, willow)
    meadow_bumps = meadow_pits = meadow_total = 0
    if region is not None:
        m_ids = [INDEX[k] for k in ('solbrook', 'wheat', 'willow')]
        meadow = dry & np.isin(region[1:-1, 1:-1], m_ids)
        meadow_total = max(1, int(meadow.sum()))
        meadow_bumps = int((meadow & ((lower4 >= 3) | (lower8 >= 6))).sum())
        meadow_pits = int((meadow & ((higher4 >= 3) | (higher8 >= 6))).sum())

    return dict(
        total_dry=total_dry, bumps=bumps, pits=pits,
        bump_pct=100.0 * (bumps + pits) / total_dry,
        flat_pct=100.0 * flat / total_dry,
        step1_pct=100.0 * step1 / total_dry,
        steep2_pct=100.0 * steep2 / total_dry,
        meadow_bumps=meadow_bumps, meadow_pits=meadow_pits,
        meadow_pct=100.0 * (meadow_bumps + meadow_pits) / meadow_total,
    )


def road_stats(H, river):
    """Kiểm tra bước nhảy dọc các tuyến đường cái trong roads.json."""
    roads = json.load(open(WORK + '/roads.json', encoding='utf-8'))
    bad_steps = 0
    total_pts = 0
    for a, b, pts in roads:
        P = np.array(pts, float)
        if len(P) < 2:
            continue
        q = np.concatenate([
            p0 + (p1 - p0) * np.arange(k)[:, None] / k
            for p0, p1 in zip(P, P[1:])
            for k in [max(1, int(np.hypot(*(p1 - p0))))]
        ])
        ix = np.clip(np.round(q[:, 0]).astype(int) + HALF, 0, SIZE - 1)
        iz = np.clip(np.round(q[:, 1]).astype(int) + HALF, 0, SIZE - 1)
        dry = river[iz, ix] >= 3.5
        hs = H[iz, ix].astype(int)
        for i in range(1, len(hs)):
            if dry[i] and dry[i - 1]:
                total_pts += 1
                if abs(hs[i] - hs[i - 1]) > 1:
                    bad_steps += 1
    return total_pts, bad_steps


def door_stats(H_game):
    """Quét toàn bộ cửa gỗ trong baked (tọa độ trong game) để phát hiện cửa bị đất hoặc khối cứng chặn sát mặt ngoài."""
    pal = open(os.path.join(BAKED_DIR, 'palette.txt'), encoding='utf-8').read().split('\n')
    blocks = {}
    doors = []
    for fn in os.listdir(BAKED_DIR):
        if not (fn.startswith('r_') and fn.endswith('.bin')):
            continue
        b = gzip.open(os.path.join(BAKED_DIR, fn)).read()
        o = 4
        for _ in range(struct.unpack_from('>i', b)[0]):
            cx, cz, n = struct.unpack_from('>hhi', b, o)
            o += 8
            for _ in range(n):
                q, y, ln, i = struct.unpack_from('>BhhH', b, o)
                o += 7
                gx, gz = cx * 16 + (q >> 4), cz * 16 + (q & 15)
                st = pal[i]
                for k in range(y, y + ln):
                    blocks[(gx, k, gz)] = st
                    if '_door[' in st and 'half=lower' in st and 'trapdoor' not in st:
                        doors.append((gx, k, gz, st))
            for w in (6, 24):
                k, = struct.unpack_from('>i', b, o)
                o += 4
                for _ in range(k):
                    o += w
                    ln, = struct.unpack_from('>i', b, o)
                    o += 4 + ln

    # facing của cửa trỏ vào TRONG nhà (kit.py: f = opp(side)), nên hướng RA NGOÀI là opp(facing)
    OUT = {'north': (0, 1), 'south': (0, -1), 'east': (-1, 0), 'west': (1, 0)}
    PASS = ('air', 'cave_air', 'light', 'short_grass', 'grass', 'fern', 'carpet', 'lantern', 'sign', 'banner', 'torch', 'button', 'pressure_plate', 'door', 'fence_gate', 'trapdoor', 'slab', 'stairs')
    ext_doors = 0
    blocked = []
    for gx, gy, gz, st in doors:
        f = next((p.split('=')[1] for p in st.split('[')[1][:-1].split(',') if p.startswith('facing=')), None)
        if not f or f not in OUT:
            continue
        dx, dz = OUT[f]
        ox, oz = gx + dx, gz + dz
        # Bỏ qua cửa nội thất có trần nhà che phía trên
        if any((ox, yy, oz) in blocks and blocks[(ox, yy, oz)] != 'air' for yy in range(gy + 3, gy + 7)):
            continue
        ext_doors += 1
        g = int(H_game[oz + HALF, ox + HALF])
        hit = []
        for yy in (gy, gy + 1):
            s = blocks.get((ox, yy, oz))
            if s is None:
                if g >= yy:
                    hit.append(f'ground(y={g})')
            else:
                base = s.split('[')[0].split(':')[-1]
                if not any(k in base for k in PASS):
                    hit.append(s)
        if hit:
            blocked.append(((gx, gy, gz), hit))
    return ext_doors, blocked


if __name__ == '__main__':
    m = np.load(WORK + '/map.npz')
    H_final = np.load(WORK + '/H_final.npy')
    st = bump_stats(H_final, m['land'], m['river'], m['region'])
    print(f"=== ĐỊA HÌNH ({SIZE}x{SIZE}) ===")
    print(f"  Mô lồi/lõm cô lập toàn lục địa: {st['bumps']} lồi, {st['pits']} lõm ({st['bump_pct']:.3f}% đất khô)")
    print(f"  Đồng bằng Aurelia (Solbrook/Wheat/Willow): {st['meadow_bumps']} lồi, {st['meadow_pits']} lõm ({st['meadow_pct']:.4f}%)")
    print(f"  Độ dốc cục bộ: phẳng={st['flat_pct']:.1f}%, bậc 1={st['step1_pct']:.1f}%, dốc>=2={st['steep2_pct']:.1f}%")
    r_tot, r_bad = road_stats(H_final, m['river'])
    print(f"  Đường cái: {r_tot} điểm kiểm, bậc >1 khối: {r_bad}")
    H_game = np.array(Image.open(os.path.join(WORLD_DIR, 'height.png')))
    ext_n, blk = door_stats(H_game)
    print(f"  Cửa ngoài toàn lục địa: {ext_n} cửa, bị chặn: {len(blk)}", blk[:10] if blk else '')

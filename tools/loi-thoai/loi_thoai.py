#!/usr/bin/env python3
"""Xuất cốt truyện + thoại ra một file chữ, và đưa bản đã sửa trở lại mod.

  python3 -I loi_thoai.py xuat THU_MUC_NGUON THU_MUC_LORE RA.md
  python3 -I loi_thoai.py nhap THU_MUC_NGUON BAN_SUA.md [--ghi]

THU_MUC_NGUON là gốc dự án (có src/main/resources). "nhap" không có --ghi thì chỉ báo sẽ đổi gì.
Mỗi câu có mã [..]; dấu ¶ là chỗ xuống đoạn.
"""
import glob, json, os, re, sys

RES = "src/main/resources/"
STORY = RES + "data/vaeloria/story/"
LANG = RES + "assets/vaeloria/lang/vi_vn.json"
ID = re.compile(r"\[((?:NV|CC|TH|VH|TL|VV|DD|VP|MA)\.[^\]\s]+)\]\s?(.*)")
FILES = {"NV": "quests", "CC": "plays", "TH": "dialogue", "VH": "chatter", "TL": "docs", "VV": "interacts", "DD": "landmarks"}
HOI1 = ["dem", "sang", "xe_den", "dau_bun", "gieng_sau", "du_am"]
CANH_THEM = {"le": "dem", "vaelen_2": "gieng_sau", "vaelen_di": "gieng_sau", "van_xong": "gieng_sau", "het_hoi": "gieng_sau",
             "dap_xong": "ba_chia", "tuong_xong": "duoi_dat", "guardian_2": "duoi_dat", "guardian_3": "duoi_dat",
             "thoc_dem": "doi_thoc", "nhom_lo": "con_moi"}
CODE = [("van_1", "Director.java", "Đường ống rung lên. Nước chảy tới một khoanh đồng, rồi dừng ở hai khoanh."),
        ("van_2", "Director.java", "Nước đen rút thêm một gang. Còn một van nữa."),
        ("van_sai", "Director.java", "Hơi lạnh phụt ngược. Các van bật về chỗ cũ, phải mở theo chiều nước chảy."),
        ("bau_can", "Director.java", "Tay quay trượt không. Bầu này đã cạn."),
        ("bau_day", "Director.java", "Tay quay cứng ngắc. Bầu bên kia đầy tới miệng rồi."),
        ("bien_gioi", "Border.java", "Sương dày tới mức đi mãi vẫn về chỗ cũ. Cổng đèo chưa mở.")]


def load(root):
    data = {n: json.load(open(f"{root}/{STORY}{n}.json", encoding="utf-8")) for n in list(FILES.values()) + ["npcs"]}
    data["lang"] = json.load(open(f"{root}/{LANG}", encoding="utf-8"))
    return data


def texts(data):
    """mã -> (file, đường dẫn tới chữ, chữ)"""
    out = {}

    def put(key, file, path, text):
        if text:
            assert key not in out, key
            out[key] = (file, path, text)
    for q, v in data["quests"].items():
        put(f"NV.{q}.ten", "quests", [q, "name"], v["name"])
        put(f"NV.{q}.gioithieu", "quests", [q, "about"], v["about"])
        for i, s in enumerate(v["stages"]):
            put(f"NV.{q}.{i}", "quests", [q, "stages", i, "text"], s["text"])
            put(f"NV.{q}.{i}.nut", "quests", [q, "stages", i, "prompt"], s.get("prompt"))
    for p, v in data["plays"].items():
        for i, s in enumerate(v):
            if s["act"] in ("sub", "say", "title"):
                put(f"CC.{p}.{i}", "plays", [p, i, "text"], s["text"])
                if s["act"] == "title":
                    put(f"CC.{p}.{i}.dongphu", "plays", [p, i, "who"], s.get("who"))
    for c, v in data["dialogue"].items():
        for k, x in v.items():
            put(f"TH.{c}.{k}", "dialogue", [c, k, "text"], x["text"])
            for i, o in enumerate(x.get("options", [])):
                put(f"TH.{c}.{k}.{i + 1}", "dialogue", [c, k, "options", i, "say"], o["say"])
    for g, v in data["chatter"].items():
        for i, s in enumerate(v):
            for ab in "ab":
                put(f"VH.{g}.{i}.{ab}", "chatter", [g, i, ab], s.get(ab))
    for d, v in data["docs"].items():
        put(f"TL.{d}.ten", "docs", [d, "title"], v["title"])
        for i, t in enumerate(v["pages"]):
            put(f"TL.{d}.{i}", "docs", [d, "pages", i], t)
    for k, v in data["interacts"].items():
        put(f"VV.{k}.nut", "interacts", [k, "prompt"], v["prompt"])
        if v["act"].startswith("sub:"):
            put(f"VV.{k}", "interacts", [k, "act"], v["act"][4:].replace("_", " "))
    for k, v in data["landmarks"].items():
        put(f"DD.{k}.ten", "landmarks", [k, "name"], v["name"])
        put(f"DD.{k}", "landmarks", [k, "note"], v["note"])
    for k, v in data["lang"].items():
        m = re.fullmatch(r"item\.vaeloria\.(\w+)\.about", k)
        if m:
            base = f"item.vaeloria.{m[1]}"
            put(f"VP.{m[1]}.ten", "lang", [base], data["lang"].get(base))
            put(f"VP.{m[1]}", "lang", [k], v)
    for k, f, t in CODE:
        put(f"MA.{k}", "java:" + f, [], t)
    return out


def xuat(root, lore, out_path):
    data = load(root)
    T = texts(data)
    npc = data["npcs"]
    done, L = set(), []
    w = L.append

    def name(i):
        return npc[i]["name"] if i in npc else {"tre": "Trẻ con", "linh": "Lính gác"}.get(i, i or "Người dẫn")

    def line(key, prefix=""):
        done.add(key)
        w(f"{prefix}[{key}] " + T[key][2].replace("\n\n", " ¶ ").replace("\n", " ¶¶ "))

    def has(key):
        return key in T

    def play(p):
        if f"CC!{p}" in done:
            w(f"(Cảnh {p} đã ở trên)\n")
            return
        done.add(f"CC!{p}")
        rows = [(i, s) for i, s in enumerate(data["plays"][p]) if f"CC.{p}.{i}" in T]
        if not rows:
            return
        w(f"\n**Cảnh cắt: {p}**\n")
        for i, s in rows:
            if s["act"] == "title":
                w("(Chữ lớn giữa màn hình)")
                line(f"CC.{p}.{i}")
                if has(f"CC.{p}.{i}.dongphu"):
                    line(f"CC.{p}.{i}.dongphu")
            else:
                who = name(s.get("who")) if s["act"] == "say" else (s.get("who") or "Người dẫn")
                w(f"{who}:")
                line(f"CC.{p}.{i}")
            w("")

    def tree(c, k, seen):
        if (c, k) in seen:
            return
        seen.add((c, k))
        x = data["dialogue"][c][k]
        when = f" (hiện khi: {x['when']})" if x.get("when") else ""
        w(f"{name(c) if c in npc else 'Người dẫn'}{when}:")
        line(f"TH.{c}.{k}")
        for i, o in enumerate(x.get("options", [])):
            to = o.get("to")
            line(f"TH.{c}.{k}.{i + 1}", "- Người chơi: ")
            if to:
                L[-1] += f"  → {'xem' if (c, to) in seen else 'tới'} TH.{c}.{to}"
        w("")
        for o in x.get("options", []):
            if o.get("to"):
                tree(c, o["to"], seen)

    seen = set()
    nq = len(data["quests"])
    w("# Vaeloria: toàn bộ cốt truyện và thoại\n")
    w("Xuất từ bản mod 0.4.1. Gồm 3 phần: hướng dẫn cho người sửa, cốt truyện để hiểu bối cảnh, và toàn bộ chữ đang có trong game để sửa.\n")
    w("# Phần 1. Hướng dẫn cho AI sửa thoại\n")
    w(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "huong-dan.md"), encoding="utf-8").read())
    w("\n# Phần 2. Cốt truyện và nhân vật (chỉ để đọc, không sửa)\n")
    w("Cốt truyện gồm 5 hồi. Game hiện mới làm hồi 1 và hồi 2, nên phần chữ cần sửa ở Phần 3 chỉ thuộc hai hồi này. Chỗ nào trong game khác tài liệu lore thì giữ theo game.\n")
    for folder in ("02_*", "04_*"):
        for f in sorted(glob.glob(f"{lore}/{folder}/*.md")):
            for s in open(f, encoding="utf-8").read().strip().splitlines():
                w("#" + s if re.match(r"#+ ", s) else s)
            w("\n---\n")
    w("# Phần 3. Chữ trong game (phần cần sửa)\n")

    def quest(q):
        v = data["quests"][q]
        w(f"\n### Nhiệm vụ {q}: {v['name']} ({'chính' if v['main'] else 'phụ'}, cấp {v['level']}, người giao: {name(v['giver'])})\n")
        line(f"NV.{q}.ten")
        line(f"NV.{q}.gioithieu")
        w("\n**Việc cần làm, hiện ở góc màn hình**\n")
        for i, s in enumerate(v["stages"]):
            line(f"NV.{q}.{i}", "- ")
            if has(f"NV.{q}.{i}.nut"):
                line(f"NV.{q}.{i}.nut", "  - Chữ trên nút: ")
        ps = [p for p, t in CANH_THEM.items() if t == q] + [s["play"] for s in v["stages"] if s.get("play")]
        for p in ps:
            play(p)
        rx = re.compile(r"(?:^|[ |:])" + re.escape(q) + r"(?:[:+]|$|[ |])")
        heads = [(c, k) for c, d in data["dialogue"].items() for k, x in d.items() if x.get("when") and rx.search(x["when"])]

        def first(ck):
            m = re.search(re.escape(q) + r":(\d+)", data["dialogue"][ck[0]][ck[1]]["when"])
            return int(m[1]) if m else 99
        heads.sort(key=first)
        if any(h not in seen for h in heads):
            w("\n**Đối thoại**\n")
        for c, k in heads:
            tree(c, k, seen)

    w("\n## 3.1 Hồi 1, nhiệm vụ chính\n")
    for q in HOI1:
        quest(q)
    w("\n## 3.2 Hồi 2, nhiệm vụ chính\n")
    for q, v in data["quests"].items():
        if v["main"] and q not in HOI1:
            quest(q)
    w("\n## 3.3 Nhiệm vụ phụ\n")
    for q, v in data["quests"].items():
        if not v["main"]:
            quest(q)
    rest = [p for p in data["plays"] if f"CC!{p}" not in done and any(f"CC.{p}.{i}" in T for i in range(len(data["plays"][p])))]
    if rest:
        w("\n## 3.4a Cảnh cắt khác\n")
        for p in rest:
            play(p)
    w("\n## 3.4 Thoại ngoài nhiệm vụ của từng người\n")
    for c, d in data["dialogue"].items():
        left = [k for k in d if (c, k) not in seen and not k.startswith("_")] or []
        if c.startswith("_"):
            left = [k for k in d if (c, k) not in seen]
        loose = [k for k in d if (c, k) not in seen]
        if not loose:
            continue
        who = f"{npc[c]['name']}, {npc[c].get('title', '')}" if c in npc else "Người dẫn (khi bấm vào người đang ngủ)"
        w(f"\n### {who} ({c})\n")
        for k in left + loose:
            tree(c, k, seen)
    w("\n## 3.5 Câu nói vặt khi đi ngang\n")
    for g, t in (("greet", "Chào người chơi"), ("pairs", "Hai người nói với nhau"), ("solo", "Nói một mình")):
        w(f"\n### {t}\n")
        for i, s in enumerate(data["chatter"][g]):
            note = ", ".join(x for x in (s.get("town"), name(s["who"]) if s.get("who") else None, f"khi: {s['when']}" if s.get("when") else None) if x)
            w(f"({note or 'ai cũng có thể nói'})")
            for ab in "ab":
                if has(f"VH.{g}.{i}.{ab}"):
                    line(f"VH.{g}.{i}.{ab}")
            w("")
    w("\n## 3.6 Thư, sổ và bia\n")
    for d, v in data["docs"].items():
        w(f"\n### {v['title']} ({v.get('place', '')})\n")
        line(f"TL.{d}.ten")
        for i in range(len(v["pages"])):
            line(f"TL.{d}.{i}")
    w("\n## 3.7 Khi bấm vào đồ vật\n")
    for k in data["interacts"]:
        for key, pre in ((f"VV.{k}.nut", "Chữ trên nút: "), (f"VV.{k}", "")):
            if has(key):
                line(key, pre)
        w("")
    w("\n## 3.8 Địa danh\n")
    for k in data["landmarks"]:
        line(f"DD.{k}.ten")
        line(f"DD.{k}")
        w("")
    w("\n## 3.9 Mô tả vật phẩm\n")
    for k in [k for k in T if k.startswith("VP.")]:
        line(k)
    w("\n## 3.10 Vài câu dẫn khác\n")
    for k, _, _ in CODE:
        line(f"MA.{k}")
    miss = set(T) - done
    assert not miss, sorted(miss)[:20]
    body = re.sub(r"\n{3,}", "\n\n", "\n".join(L)) + "\n"
    open(out_path, "w", encoding="utf-8").write(body)
    print(f"{len(T)} câu, {nq} nhiệm vụ, {len(body)} ký tự -> {out_path}")


def nhap(root, path, write):
    data = load(root)
    T = texts(data)
    got, bad = {}, []
    for raw in open(path, encoding="utf-8"):
        m = ID.search(raw.replace("\\[", "[").replace("\\]", "]").replace("\\_", "_").strip())
        if not m or m[2].startswith("`"):
            continue
        key, text = m[1], re.sub(r"\s*→ (?:tới|xem) TH\.\S+\s*$", "", m[2]).strip()
        text = re.sub(r"\s*¶¶\s*", "\n", text)
        text = re.sub(r"\s*¶\s*", "\n\n", text)
        if key not in T:
            bad.append(f"Mã lạ, bỏ qua: {key}")
        elif key in got and got[key] != text:
            bad.append(f"Mã lặp với chữ khác nhau, giữ câu đầu: {key}")
        elif not text:
            bad.append(f"Câu trống, giữ câu cũ: {key}")
        else:
            got[key] = text
    for key in set(T) - set(got):
        bad.append(f"Thiếu trong bản sửa, giữ câu cũ: {key}")
    change = {k: t for k, t in got.items() if t != T[k][2].strip()}
    for k, t in change.items():
        if sorted(re.findall(r"%\w|%\d\$\w", t)) != sorted(re.findall(r"%\w|%\d\$\w", T[k][2])):
            bad.append(f"Sai ký hiệu %s: {k}")
        if len(t) > max(60, len(T[k][2]) * 1.5):
            bad.append(f"Dài hơn câu cũ nhiều, xem có vừa khung không: {k}")
    files = set()
    for k, t in change.items():
        file, p, _ = T[k]
        if file.startswith("java:"):
            bad.append(f"Sửa tay trong {file[5:]}: {k} -> {t}")
            continue
        if k.startswith("VV.") and not k.endswith(".nut"):
            t = "sub:" + t.replace(" ", "_")
        node = data[file]
        for s in p[:-1]:
            node = node[s]
        node[p[-1]] = t
        files.add(file)
    print(f"{len(got)}/{len(T)} câu đọc được, {len(change)} câu đổi, ở: {', '.join(sorted(files))}")
    for b in sorted(bad):
        print(" -", b)
    if write:
        for f in files:
            dst = f"{root}/" + (LANG if f == "lang" else f"{STORY}{f}.json")
            json.dump(data[f], open(dst, "w", encoding="utf-8"), ensure_ascii=False, indent=2 if f == "lang" else None)
        print("Đã ghi.")


if __name__ == "__main__":
    if sys.argv[1] == "xuat":
        xuat(*sys.argv[2:5])
    else:
        nhap(sys.argv[2], sys.argv[3], "--ghi" in sys.argv)

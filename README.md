# Vaeloria: Dư Âm Đại Lục

Mod RPG cho Minecraft Java 1.20.1, chạy trên Forge 47.4.32, Java 17. Không cần mod nào khác.

Bản 0.1.0 có vương quốc Aurelia: địa hình núi sông tạo bằng xói mòn, làng Solbrook, làng Đồng Vàng, thị trấn Bến Liễu, kinh đô Bạch Thành, 61 người dân. Cốt truyện và nhiệm vụ chưa có, chờ lore.

## Chơi

Tạo thế giới mới với kiểu Default. Thế giới cũ không dùng được vì bản đồ khác.

| Phím | Việc |
|---|---|
| Chuột trái, giữ chuột trái | Chém, đòn nặng |
| Chuột phải khi cầm kiếm | Đỡ |
| Alt trái | Né |
| R | Tuyệt kỹ, tốn 50 Vân |
| M | Bản đồ, bấm đền nghỉ đã mở để tới |
| V | Gọi ngựa, sau khi hỏi mượn Pim ở chuồng ngựa Solbrook |

Lệnh `/rpgdebug` (cần bật cheat): `where`, `tp x y z`, `level n`, `copper n`.

## Build

`./gradlew build`, jar nằm trong `build/libs`. File có đuôi `-dev` chỉ dùng khi lập trình. Workflow GitHub Actions có sẵn trong `.github/workflows`.

## Mã nguồn

- `world`: đọc bản đồ vẽ sẵn (độ cao, biome, lớp mặt), đặt công trình và cây.
- `rules`: khóa khối trong khu dân cư, máu và đói, ngựa, điểm bắt đầu.
- `combat`, `mob`, `rpg`, `item`, `core`: đánh nhau, quái, tiến trình, trang bị, số liệu.
- `npc`, `story`: người dân, hội thoại, mua bán, rèn, đền nghỉ, nhóm thú dữ.
- `block`: nội thất ngồi được, vỉa quặng.
- `client`: HUD, bản đồ, màn hình, âm thanh nền.

## Công cụ sinh dữ liệu (Python, trong `tools`)

Chạy theo thứ tự khi muốn dựng lại: `world/worldmap.py` (địa hình), `world/worlddata.py` (biome, cây), `world/build.py` (công trình), `story/story.py` (người dân, mua bán), `art/mapsheet.py` (tờ bản đồ). `art/skins.py`, `art/beasts.py`, `art/items.py`, `art/furniture.py` vẽ hình; `sound/synth.py` tổng hợp âm thanh và nhạc. Mọi hình và âm đều do các script này tạo ra, không lấy của ai.

Mọi chữ hiện trong game nằm ở `assets/vaeloria/lang/vi_vn.json` và `data/vaeloria/story`.

## Giấy phép

MIT, xem file LICENSE.

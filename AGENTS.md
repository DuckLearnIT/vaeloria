# Hướng dẫn cho AI làm việc trong repo này

Vaeloria là mod RPG tiếng Việt cho Minecraft Java 1.21.1, chạy trên Fabric, Java 21. Chủ dự án là Hoa. Hoa không lập trình: nói chuyện bằng tiếng Việt, ngắn, không dùng từ chuyên môn. Nhiều AI cùng làm một lúc, nên đọc hết file này trước khi sửa gì.

## 1. Luật của Hoa

Không được phá các luật này nếu Hoa chưa đổi ý.

- Mọi chữ người chơi thấy đều là tiếng Việt.
- Không bao giờ gán phím K.
- Máy đích có 8 GB RAM và card RTX 2050. Thêm thứ gì nặng thì phải đo.
- Không lấy mã hay hình của Yes Steve Model. Hình và âm thanh trong jar đều tự làm bằng script, không lấy của ai. Nhạc của modpack nằm ở gói riêng, chỉ dùng bài có giấy phép cho dùng lại và phải ghi nguồn.
- Phép và chiêu dùng hiệu ứng riêng trong `client/fx`. Hạt và khối của game gốc chỉ dùng khi chiêu đụng tới môi trường, ví dụ sét đánh làm cỏ cháy.
- Cân bằng cẩn thận. Không có chiêu nào khóa cứng boss. Giết quá nhanh hay quá chậm so với Kiếm Sĩ đều phải chỉnh.
- Không phá khối trong làng, thành và chỗ làm nhiệm vụ. Khối nào bị phép đổi thì phải tự trở lại.
- Thoại viết ngắn, như người thật nói chuyện, không sến, không kiểu tiểu thuyết.
- Thư viện lore ở `lore/` là chuẩn. Mã và lore lệch nhau thì hỏi Hoa, đừng tự sửa lore.
- Bản mới phải mở được thế giới của bản trước. Nếu buộc phải tạo thế giới mới thì hỏi trước.

Các quyết định khác nằm ở `docs/quyet-dinh.md`.

## 2. Ai đang làm gì

| Phần | Người làm | File đang bị giữ |
|---|---|---|
| Đang tạm dừng từ 01/01/2027. Tiên Phong chơi được ở nhánh `tien-phong` (0.7.0, chưa xong khâu thử cuối), rồi tới Trị Liệu Sư. Kiếm Sĩ xong ở bản 0.5.0, Cung Thủ xong ở bản 0.6.0 | Claude của Hoa, nhánh của từng class | `combat/`, `item/`, `mob/`, `core/`, `network/`, `client/ClientInput`, `client/Fence`, `client/Archery`, `client/Footprints`, `client/fx`, `data/vaeloria/combat/`, `tools/art/items.py`, `tools/art/swords.py`, `tools/art/bows.py`, `tools/sword`, `tools/bow` |
| Mở rộng bản đồ và thêm công trình ở Aurelia | Claude của Hoa | `tools/world`, `data/vaeloria/world` |
| Âm thanh nền và nhạc | Claude của Hoa | `tools/sound`, `client/Ambience.java` |
| Cutscene Hồi 1 và Hồi 2, nhánh `cutscene`. Đọc `docs/CUTSCENE.md` trước | Một AI khác của Hoa | `client/Film*.java`, `client/Curtain.java`, `npc/FilmActor.java`, `story/Films.java`, `story/Director.java`, `tools/story/films.py`, `tools/story/canh.py`, `tools/story/khoi.py`, `data/vaeloria/story/films.json`, giờ của các việc trong `plays.json` |
| Viết lại toàn bộ thoại | Một AI khác của Hoa | chữ trong `tools/story/*.py` và `cot-truyen/` |
| Giao diện và chỉ dẫn nhiệm vụ: bản đồ, khung thoại, sổ tay, việc đang ghim, vệt dẫn đường, phím F | Claude của Hoa, nhánh `giao-dien` | `client/`: `MapScreen`, `MapArt`, `DialogueScreen`, `JournalScreen`, `Sheet`, `Tabs`, `Icon`, `QuestHud`, `Terrain`, `Goals`, `Guide`, `Walk`, `Use`, `Pins`, `GuideConfig`, `Curtain`, `Hud`, `RouteCheck`, `fx/Trail`; `tools/art/icons.py` |

Đừng sửa file đang bị giữ. Cần đổi một dòng trong đó thì ghi vào pull request, đừng sửa luôn. Trước khi bắt đầu, xem các pull request đang mở để không làm trùng.

## 3. Việc có thể nhận

Mỗi việc dưới đây tách được khỏi phần đang có người làm. Nhận một việc thì mở pull request nháp ngay, tiêu đề ghi tên việc, để AI khác biết.

1. **Vương quốc Kazenori:** nhà cửa, địa danh, người dân và hồi 3. Địa hình và biome cả 4 vương quốc đã có, công trình mới có ở Aurelia. Viết trong file mới như `tools/world/kazenori.py` và `tools/story/act3.py`.
2. **Vương quốc Qasir:** như trên, hồi 4.
3. **Vương quốc Skjold:** như trên, hồi 5.
4. **Nghe thử âm thanh:** nhạc chọn theo nơi bằng `tools/sound/nhac.json`, tiếng từng vùng ở `tools/sound/moi_truong.py`, mã phát ở `client/music`. Phim cắt cảnh đổi nhạc bằng `Jukebox.film("film_sad")`, hết phim gọi `Jukebox.film(null)`.
5. **Hình vẽ:** skin ở `tools/art/skins.py`, nội thất ở `tools/art/furniture.py`, thú ở `tools/art/beasts.py`.
6. **Chơi nhiều người:** chưa thử lần nào.
7. **Hiệu năng:** đo FPS và RAM trên máy có card. RAM đang khoảng 3,5 GB, mức mong muốn là 2,4 GB.
8. **Chơi thử liền mạch** từ đầu tới hết hồi 2 và ghi lỗi.
9. **Lỗi lẻ:** mục đầu của `docs/viec-treo.md`.

Ba vương quốc nên do ba AI khác nhau làm, mỗi AI một vương quốc. Mẫu để học theo là `tools/world/hoi2.py` và `tools/story/act2.py`.

## 4. Cách làm chung

1. Lấy `main` mới nhất, tạo một nhánh cho một việc: `git switch -c kazenori-lang-tra-may`.
2. Mỗi việc một pull request, nhỏ vừa đủ để đọc hết. Không đẩy thẳng lên `main`.
3. `main` lúc nào cũng phải build được. Chỉ gộp khi GitHub Actions xanh và Hoa đồng ý.
4. Trong pull request ghi: đã làm gì, đã thử thế nào, phần nào chưa thử. Không ghi đã thử nếu chưa thử.
5. Không tăng `mod_version` trong `gradle.properties`. Người phát hành jar sẽ tăng.
6. Không đưa jar, log, thư mục `run/`, file tải của Mojang, mật khẩu hay khóa API vào repo.

### Khi hai nhánh xung đột ở file do script sinh ra

File như `palette.txt`, `anchors.json`, `height.png`, `map.png`, `r_*.bin` hay JSON trong `data/vaeloria/story` không gộp tay được. Gộp phần script trong `tools/` trước, chọn đại một bên cho file sinh ra, rồi chạy lại script ở mục 7 và commit kết quả.

## 5. Build

Cần JDK 21. Lần đầu tải khoảng vài trăm MB.

```
./gradlew build
```

Trên Windows dùng `gradlew.bat build`. Jar chơi được là `build/libs/vaeloria-fabric-1.21.1-<bản>.jar`.

GitHub Actions cũng build mỗi lần đẩy. Jar nằm ở cuối trang của lần chạy, mục Artifacts, tên `vaeloria`.

Gradle báo lỗi 429 hay timeout là do máy chủ tải chặn tạm, chạy lại là được.

## 6. Bản đồ mã nguồn

Mã Java ở `src/main/java/io/github/ducklearnit/vaeloria`. Đầu mỗi file có một câu nói nó làm gì.

| Thư mục | Việc |
|---|---|
| `core` | Công thức cân bằng, nét vẽ, hệ khắc nhau, đọc combat.json. Thuần Java, test chạy nhanh |
| `combat` | Né, đỡ, đòn đánh, đạn, công thức sát thương. `Blade` là lối đánh của Kiếm Sĩ, `Forms` là các cách ra chiêu, `Edge` là độ sắc, `Training` là nghề chính và nghề học thêm, `Fencer` là máy đo |
| `magic` | Pháp Sư. `Ops` là các cách ra phép, `Magic` nhận nét vẽ, `Scenery` là lửa cháy cỏ và băng trên sông, `Bench` là máy đo |
| `mob` | Quái và boss. Danh sách và bộ đòn ở `MobKind` |
| `item`, `block`, `registry` | Vật phẩm, khối, chỗ đăng ký |
| `npc`, `story` | Người dân, hội thoại, nhiệm vụ, cảnh diễn, mua bán, đền nghỉ. Đọc từ JSON trong `data/vaeloria/story` |
| `rpg`, `network` | Tiến trình người chơi, gói tin. Máy chủ quyết định, máy khách chỉ gửi ý định |
| `rules` | Khóa khối, ngựa, biên giới, luật thay game gốc |
| `world` | Đọc bản đồ vẽ sẵn, đặt công trình và cây |
| `client`, `client/fx` | Giao diện, phím, âm nền, hiệu ứng riêng. Chỉ dẫn nhiệm vụ: `Goals` biết bước này ở đâu, `Walk` tìm đường, `Guide` quyết định lúc nào hiện, `fx/Trail` vẽ vệt, `QuestHud` vẽ dấu và dòng đang ghim. `Use` là phím F |
| `command` | Lệnh `/rpgdebug` |
| `platform`, `mixin` | Lớp nền thay cho Forge: sự kiện, đăng ký, cấu hình, dữ liệu trên món đồ. Lớp mới có `@SubscribeEvent` phải khai tên trong `platform/Listeners`, test sẽ báo nếu quên |

## 7. File nào do script nào sinh ra

Đây là chỗ dễ sai nhất. Sửa tay file ở cột phải thì lần chạy script sau sẽ mất. Hãy sửa script.

| Chạy | Sinh ra |
|---|---|
| `tools/world/worldmap.py` | `data/vaeloria/world/`: `biome.png`, `cover.png`, `barrier.png`, `world.json` và `height.png` bản đầu |
| `tools/world/trees.py` | `trees.bin`, `trees.txt` |
| `tools/world/worlddata.py` | cả `data/vaeloria/worldgen/`, kiểu thế giới `luc_dia` và thẻ để nó hiện trong danh sách |
| `tools/world/build.py` | `data/vaeloria/world/baked/` và `height.png` bản cuối |
| `tools/story/story.py` | cả `data/vaeloria/story/` |
| `tools/story/films.py` (`story.py` gọi sẵn) | `data/vaeloria/story/films.json`, từ các cảnh viết trong `canh.py`. Dời công trình hay đổi `anchors.json`, `variants.json` thì phải chạy lại |
| `tools/art/film.py` | `textures/fx/film_mist.png` |
| `tools/art/mapsheet.py` | `textures/gui/map.png` |
| `tools/art/icons.py` | `textures/gui/icons.png`: hình nhỏ của bản đồ, dấu nhiệm vụ, sổ tay. Thứ tự ô khớp với `client/Icon.java` |
| `tools/magic/spells.py` | `data/vaeloria/combat/spells.json` |
| `tools/sword/arts.py` (chạy từ gốc repo) | `data/vaeloria/combat/arts.json`: 40 chiêu và 5 tuyệt kỹ của Kiếm Sĩ |
| `tools/art/skins.py` | `textures/entity/npc/` và lớp giáp |
| `tools/art/beasts.py` | `textures/entity/mob/`, `models.json` |
| `tools/art/furniture.py` | `furniture.json`, model, blockstate và hình nội thất, tên nội thất trong `vi_vn.json` |
| `tools/art/items.py` | hình, model, tên và mô tả vật phẩm, vỉa quặng |
| `tools/art/staffs.py` | hình và tên trượng. Luôn chạy sau `items.py`, vì `items.py` xóa tên trượng |
| `tools/art/swords.py` | model, tên và mô tả 5 loại kiếm, đá mài. Chạy sau `items.py` |
| `tools/art/spells.py`, `tools/art/fx.py` | hình phép, hình hiệu ứng và `client/fx/Sprite.java` |
| `tools/sound/synth.py` | `sounds/`, `sounds.json` |
| `tools/sound/nhac.py` với `nhac.json`, `moi_truong.py` | `Vaeloria-am-thanh.zip`, gói nhạc và tiếng từng vùng của modpack. Nhạc không nằm trong repo, script tự tải và ghi nguồn từng bài |

**Sửa tay được:** `combat.json`, phần còn lại của `lang/vi_vn.json` (phím, thông báo), `fabric.mod.json`, shader, blockstate của khối đặc biệt như `spell_ice.json`, và model cỏ trong `assets/minecraft`. Tiếng Anh tự chép từ `vi_vn.json` lúc build.

### Chạy lại

```
python3 -m pip install numpy scipy pillow
cd tools/world
python3 worldmap.py
python3 worlddata.py
python3 build.py
cd ../story
python3 story.py
cd ../art
python3 mapsheet.py
```

- Cần `gcc` cho phần xói mòn địa hình, và `ffmpeg` cho âm thanh. Trên Windows nên chạy trong WSL.
- `bash tools/dung-het.sh` chạy gộp thế giới, cốt truyện, bản đồ rồi áp bản thoại đã sửa. Cần `.work/map.npz` có sẵn.
- `worldmap.py` mất vài phút. Chỉ cần chạy một lần để có `.work/map.npz`, sau đó sửa nhà thì chạy từ `build.py`.
- Với mã 0.4.1, mọi script ở trên ra lại đúng từng byte file trong repo, trừ âm thanh. Chạy mà `git diff` hiện file bạn không định đổi thì dừng lại xem.
- `synth.py` mỗi máy nén ra hơi khác nhau. Chỉ chạy khi muốn đổi âm thanh.

## 8. Cách thêm từng thứ

- **Phép:** thêm một dòng `p(...)` trong `tools/magic/spells.py`, sửa con số ở dòng `assert len(spells)`, rồi chạy file đó. Ý nghĩa từng tham số ghi ở đầu file. Cách ra mới thì thêm một hàm trong `magic/Ops.java` và đăng ký bằng `OPS.put`. Hình ảnh thêm ở `client/fx`.
- **Chiêu kiếm:** thêm một dòng `a(...)` trong `tools/sword/arts.py` rồi chạy file đó. Cách ra chiêu thêm trong `combat/Forms.java`. Động tác cả người ở `client/fx/Motion.java`, vệt kiếm ở `client/fx/Steel.java`. Chiêu của các nghề chưa làm vẫn nằm ở `combat.json`, mục `skills`.
- **Vật phẩm:** đăng ký trong `registry/ModItems.java`, rồi thêm `add('ma_mon', hình, 'Tên', 'Mô tả')` trong `tools/art/items.py`. Chạy `items.py`, sau đó `staffs.py`. Hai file này đang bị giữ, xem mục 2.
- **Cutscene:** viết trong `tools/story/canh.py`, hướng dẫn đủ ở `docs/CUTSCENE.md`. Việc trong `plays.json` không được xóa hay chèn vào giữa, chỉ nối vào cuối.
- **Người dân:** cách nhanh nhất là thêm một dòng vào bảng `FOLK` trong `tools/story/townsfolk.py`, gồm cả dáng vẻ lẫn ba câu thoại. Chạy `tools/art/skins.py` rồi `story.py`. Nhân vật có việc riêng thì dùng `npc(...)` như trong `people.py` và vẽ skin bằng `make(...)` trong `skins.py`.
- **Chỗ đứng:** mọi tọa độ có tên đều do `tools/world` đặt ra và ghi vào `baked/anchors.json`. Thêm điểm mới trong hàm `layout` của file địa danh, rồi chạy `build.py`.
- **Nhiệm vụ:** `quest(...)` với các bước `st(loại, mục tiêu, chữ)`. Xem mẫu ở `act1.py`. Nhiệm vụ kiểm lại sự thật của thế giới, nên người chơi làm trước khi nhận vẫn tính.
- **Thoại:** `talk('ma_nguoi', nut=(điều kiện, 'chữ', o('câu trả lời', 'nút kế', act='...')))`. Nút đầu tiên hợp điều kiện sẽ hiện, nút bắt đầu bằng `_` chỉ tới được qua lựa chọn. Điều kiện: dấu cách là và, `|` là hoặc, `!` là không.
- **Việc bấm F được:** vật của cốt truyện thêm trong `cham(...)` như cũ là F tự nhận. Khối của mod khác: thêm một dòng vào bảng `KINDS` trong `client/Use.java` để nhãn có tên tiếng Việt.
- **Sổ của nghề mới:** thêm một dòng `add("Tên sổ", lúc nào hiện, Màn hình::new)` trong `client/Tabs.java`.
- **Cảnh diễn che màn hình:** đặt `Curtain.down = true` lúc diễn, xong thì trả lại `false`. Mọi chỉ dẫn và thanh máu tự ẩn.
- **Màn hình mới:** kế thừa `client/Sheet.java` để chữ không phụ thuộc cỡ giao diện của game.
- **Nhóm quái:** `nhom(...)` trong `act1.py`. Loài mới thêm ở `mob/MobKind.java`.
- **Nhà cửa:** `tools/world/house.py` có `cottage()`, `garden`, `path`. File địa danh mới phải thêm vào `SITES` trong `build.py`. File truyện mới phải thêm vào danh sách ở `story.py`.

`story.py` tự kiểm mọi tham chiếu. Dòng cuối phải là `tham chiếu đều đúng`.

### Bản thoại đã viết lại

AI sửa thoại làm trên file trong `cot-truyen/`, theo luật ở `tools/loi-thoai/huong-dan.md`. Kiểm bản sửa bằng lệnh sau, thêm `--ghi` để đưa vào mod:

```
python3 -I tools/loi-thoai/loi_thoai.py nhap . cot-truyen/<bản sửa>.md
```

Lệnh này ghi vào JSON, nên phải chạy lại sau mỗi lần chạy `story.py`. Khi thêm thoại mới, thêm ở cuối danh sách, đừng chèn vào giữa, để mã câu không bị lệch.

## 9. Thử

1. `./gradlew build` chạy luôn các test trong `src/test`.
2. `./gradlew runClient -PmodsDir=<thư mục chứa jar các mod cần có>` mở game có sẵn mod. Tạo thế giới mới kiểu Lục địa Vaeloria (chọn sẵn), bật cheat.
3. Trên Linux không màn hình có bộ script tự chơi và chụp ảnh, xem `tools/thu-game/README.md`.

Lệnh hay dùng trong game:

| Lệnh | Việc |
|---|---|
| `/rpgdebug where` | Đang ở đâu |
| `/rpgdebug tp <tên điểm>` | Tới một điểm trong `anchors.json` |
| `/rpgdebug level 8` | Đổi cấp |
| `/rpgdebug job phap_su` | Đổi nghề |
| `/kiemduong` | Kiểm mọi bước nhiệm vụ có đường đi bộ tới không, kết quả ghi trong log. Chỉ có khi mở game với `-Dvaeloria.meter=true` |
| `/diduong` | Nhân vật tự bước theo vệt dẫn đường. Cũng cần cờ trên |
| `/rpgdebug quest <mã> <bước>` | Nhảy tới bước nhiệm vụ, `1000` là xong |
| `/rpgdebug flag <tên> true` | Bật cờ cốt truyện |
| `/rpgdebug phim <cảnh>` | Chạy lại một cutscene. Thêm số tick ở cuối thì đứng hình ở đó |
| `/rpgdebug phep <mã>` | Phóng thử một phép |
| `/rpgdebug do <phép> <quái> <số>` | Máy đo sát thương, kết quả ghi trong log |

Đổi sát thương thì đo trước và sau rồi ghi cả hai vào pull request. Mốc ở `docs/do-100-phep-0.4.1.txt` và `docs/do-40-chieu-kiem-0.5.0.md`. Ở cấp 8, đánh như người thật thì 5 loại kiếm hạ Vaelen trong 35 tới 56 giây, phép vẽ bằng chuột trong 49 giây.

## 10. Tài liệu

- `docs/FABRIC.md`: bản Fabric 1.21.1 khác bản Forge chỗ nào, lỗi đã gặp, phần chưa thử. Đọc trước khi sửa Java hoặc gộp nhánh Forge.
- `docs/00-ke-hoach-tong.md`: kế hoạch cả dự án.
- `docs/phap-su.md`, `kiem-si.md`, `cung-thu.md`, `tien-phong.md`, `tri-lieu-su.md`: thiết kế 5 class đã duyệt.
- `docs/CUTSCENE.md`: cách làm cutscene, cảnh nào xong, cảnh nào còn.
- `docs/viec-treo.md`: lỗi và chỗ còn lệch nhau.
- `lore/Vaeloria_Lore_Library/00_INDEX.md`: mục lục lore.
- `cot-truyen/`: cốt truyện 5 hồi và 1.267 câu chữ trong game.
- [Bảng quản lý](https://claude.ai/artifact/NcqDFMFHamWKGvB5xu8HGm): bảng theo dõi của Hoa, chỉ Hoa mở được nếu chưa chia sẻ.

# Bản Fabric 1.21.1: đã làm gì và cách làm tiếp

Viết ngày 2/1/2027 cho AI nhận việc trên nhánh `fabric-1.21.1`. Đọc `AGENTS.md` trước, file này chỉ ghi phần khác với bản Forge.

## 1. Tình trạng

- Gốc là `ban-day-du` (commit `c9df144`, Forge 1.20.1, bản 0.8.0). Nhánh này chuyển toàn bộ sang Fabric 1.21.1, Java 21, tên gọi Mojang.
- Không lấy gì từ bản Fabric dở dang trước đó, vì bản đó nhiều lỗi. Đừng dùng nó để đối chiếu.
- Các nhánh khác (`cutscene-tiep`, `tien-phong`, `aurelia-song-dong`, `am-thanh`...) vẫn là mã Forge. Phần nào của chúng chưa có trong `ban-day-du` thì cũng chưa có ở đây. Xem mục 6 trước khi gộp.
- Mod bắt buộc: Fabric API, Handcrafted (cần Resourceful Lib), Nature's Spirit (cần TerraBlender và Lithostitched).

## 2. Lớp nền thay cho Forge

Mã chơi gần như giữ nguyên lối viết của Forge. Phần Forge từng lo nay nằm ở `platform/` và `mixin/`.

| Forge | Ở đây |
|---|---|
| `MinecraftForge.EVENT_BUS`, `@SubscribeEvent` | `platform/EventBus`, `platform/SubscribeEvent`. Lớp nghe sự kiện phải khai tên trong `platform/Listeners`, `ListenersTest` báo nếu quên |
| Các lớp sự kiện | Lớp cùng tên trong `platform/` và `platform/client/`. `CommonHooks` và `client/ClientHooks` nối từ Fabric API; chỗ Fabric API không có thì mixin gọi |
| `DeferredRegister`, `RegistryObject` | Cùng tên trong `platform/` |
| `ForgeConfigSpec` | `platform/Settings`, đọc được file cấu hình của bản Forge |
| `stack.getTag()` | `platform/ItemData`, lưu trong `custom_data` |
| `SimpleChannel` | Payload của Fabric, trong `network/VaeloriaNetwork` |
| `render_type` trong model JSON | Fabric bỏ qua dòng này. Khối trong suốt phải khai ở `ClientSetup.blockLayers` |
| Access transformer | `src/main/resources/vaeloria.accesswidener` |

`platform/OldData` đổi món đồ mod tự lưu từ kiểu 1.20.1, nhờ vậy thế giới Forge cũ mở được. Đừng bỏ.

## 3. Lục địa là một kiểu thế giới riêng

Trước đây mod ghi đè kiểu Mặc định của game. Giờ có kiểu riêng `vaeloria:luc_dia`, tên hiện ra là "Lục địa Vaeloria", chọn sẵn khi tạo thế giới mới. Kiểu Mặc định trở lại đúng như game gốc.

- **Luật quan trọng nhất:** mã nào gắn với bản đồ vẽ sẵn (dân, nhiệm vụ, tọa độ, cấm phá khối, biên giới, âm nền) phải hỏi `Continent.is(level)` trước. Chỉ kiểm tra Overworld là sai, vì mã sẽ chạy cả trong thế giới thường.
- Máy chủ nhận ra lục địa qua `ContinentBiomeSource`. Máy khách biết nhờ cờ `world:luc_dia` gửi kèm tiến trình, lưu ở `Continent.seen`.
- `ChunkGeneratorMixin` bỏ công trình của game gốc trên lục địa. Các file ghi đè trong `data/minecraft/worldgen` đã xóa, đừng thêm lại.
- Thẻ `data/lithostitched/.../cannot_inject_into.json` chặn Lithostitched chèn biome vào lục địa. Thiếu nó thì nhiều vùng đất biến thành `minecraft:river`.
- Máy chủ riêng cần `level-type=vaeloria\:luc_dia` trong `server.properties`.
- Kiểu thế giới do `tools/world/worlddata.py` sinh ra, sửa script chứ đừng sửa JSON.

Ở thế giới thường: không có nhiệm vụ, dân hay bản đồ, nhưng vẫn dùng thanh máu của mod và vẫn tắt thanh đói. Vũ khí gốc giữ sát thương gốc (`Damage.plain`), đòn đánh vào người chơi nhân theo máu tối đa chia 20 (`Damage.onPlainDamage`).

## 4. Bản đồ nhỏ

- Nằm góc trái trên, vẽ ở `client/MapArt.mini`. Dòng việc đang ghim ở ngay dưới, thông báo của mod chuyển sang phải.
- `client/Terrain` vẽ mặt đất từ khối thật: ảnh 256x256 cuộn vòng, mỗi khối một điểm, mỗi tick vẽ tối đa 4 chunk mới hoặc vẽ lại 1 chunk cũ. Màu lấy trung bình hình mặt trên của khối rồi nhuộm theo biome. Chunk chưa tải thì để trong suốt, lộ tờ `map.png` bên dưới.
- Mỗi khối phải chiếm số điểm ảnh nguyên trên màn hình. Đổi tỉ lệ thành số lẻ là hình nhòe trở lại.
- Trong `Icon.draw`, hình `CONE` xoay quanh mép dưới của ô, các hình khác xoay quanh tâm.

## 5. Lỗi đã gặp, đừng lặp lại

| Dấu hiệu | Nguyên nhân | Cách đã sửa |
|---|---|---|
| `LivingDamageEvent` không đổi được sát thương, tuyệt kỹ Máu Nóng vô dụng | Mixin bắt nhầm biến. Mã dịch ngược hiện biến mới, còn bytecode ghi đè lên tham số | `@Local(argsOnly = true)`. Viết mixin thì xem bytecode, đừng chỉ tin mã dịch ngược |
| Người mới vào có 26/100 máu | Máu được đặt trước khi có máu tối đa của mod | `PlayerRpg.onLogin` chạy ở mức ưu tiên HIGH |
| Bánh xe, cối xay rách hình | `getU` ở 1.21 nhận từ 0 tới 1, không phải 0 tới 16 | Chia 16 |
| Phím R không ăn | Game chỉ cho một chức năng mỗi phím, Iris đã giữ R | `KeyMappingMixin` |
| Giao diện mod bị che | 1.21 xếp mỗi lớp giao diện cao hơn lớp trước 200 | `ClientHooks.hud` đẩy giao diện mod lên trên |

## 6. Đưa mã từ nhánh Forge sang

1. Gộp script trong `tools/` và dữ liệu JSON như thường, theo mục 2 và 7 của `AGENTS.md`.
2. Đổi import của Forge sang lớp cùng tên trong `platform/`, theo bảng ở mục 2.
3. Lớp mới có `@SubscribeEvent` thì khai vào `Listeners`.
4. Mã mới gắn với bản đồ thì thêm `Continent.is(level)`.
5. Chạy `./gradlew build`. Mixin sai chỗ vẫn biên dịch được, nên phải mở game mới chắc.

## 7. Đã thử và chưa thử

**Đã thử trong game, trước khi có bản đồ nhỏ mới:**

- 100 phép, 18 loài quái, 45 nhiệm vụ với 205 bước chạy bằng lệnh, không báo lỗi.
- Sát thương của bốn class khớp bảng đo bản Forge, trừ chiêu Chẻ Củi: đo được 2,36 so với 3,0, chưa rõ vì sao.
- Mở bản chép thế giới Forge cũ: còn đủ cấp, tiền và lục địa.
- Một người chơi qua máy chủ riêng. Chạy cùng cả modpack, khoảng 60 FPS.
- Cả hai kiểu thế giới, gồm Nether, The End và làng ở kiểu Mặc định.

**Chỉ qua build và test tự động, chưa ai xem trong game:** toàn bộ mục 4. Cần xem màu đất và nước, hướng nón tầm nhìn, có bị mod khác đè góc trái không, và FPS lúc chạy nhanh.

**Chưa thử:** chơi liền mạch hai hồi, nhiều người cùng lúc, bật shader, mở từ chính Prism, tiến trình lưu bởi bản Fabric dở dang cũ.

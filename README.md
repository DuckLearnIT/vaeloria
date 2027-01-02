# Vaeloria: Dư Âm Đại Lục

Mod RPG tiếng Việt cho Minecraft Java 1.21.1, chạy trên Fabric và Java 21. Không cần mod nào khác.

Bản hiện tại là 0.8.0. Có vương quốc Aurelia với hồi 1 và hồi 2, class Pháp Sư với 100 phép vẽ tay, class Kiếm Sĩ với 5 loại kiếm và 40 chiêu, class Cung Thủ với 5 loại vũ khí và 40 chiêu, class Tiên Phong với khiên và vũ khí nặng.

**AI hoặc người muốn làm cùng:** đọc [AGENTS.md](AGENTS.md) trước. Trong đó có luật của dự án, phần nào đang có người làm và việc nào còn trống.

## Chơi

Cài Fabric Loader cho Minecraft 1.21.1, bỏ jar này cùng Fabric API, Handcrafted (kèm Resourceful Lib) và Nature's Spirit (kèm TerraBlender, Lithostitched) vào thư mục `mods`, tạo thế giới mới với kiểu **Lục địa Vaeloria** (đã chọn sẵn). Các kiểu khác là Minecraft thường. Máy chủ riêng thì đặt `level-type=vaeloria\:luc_dia` trong `server.properties`.

| Phím | Việc |
|---|---|
| Chuột trái, giữ chuột trái | Chém, đòn nặng |
| Chuột phải khi cầm kiếm | Đỡ |
| Giữ chuột phải khi cầm trượng | Vẽ phép, rồi chuột trái để phóng |
| Alt trái | Né |
| R | Tuyệt kỹ, tốn 50 Vân |
| G | Phóng phép đã khắc trên trượng |
| J | Sổ tay nhiệm vụ, có cả sổ phép |
| M | Bản đồ, bấm đền nghỉ đã mở để tới |
| V | Gọi ngựa |

## Lấy jar

Mở thẻ Actions, chọn lần chạy mới nhất có dấu xanh, kéo xuống Artifacts và tải `vaeloria`. Giải nén ra là jar.

## Tự build

```
./gradlew build
```

Cần JDK 21. Jar nằm trong `build/libs`.

## Trong repo có gì

| Thư mục | Nội dung |
|---|---|
| `src` | Mã và dữ liệu của mod |
| `tools` | Script sinh địa hình, nhà cửa, nhiệm vụ, hình, âm thanh, và bộ thử game |
| `docs` | Kế hoạch tổng, thiết kế 5 class, quyết định đã chốt, việc còn treo |
| `lore` | Thư viện lore chính thức |
| `cot-truyen` | Cốt truyện và toàn bộ thoại, để sửa chữ |

## Giấy phép

MIT, xem file [LICENSE](LICENSE).

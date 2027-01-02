# Bộ thử game không cần màn hình

Mở Minecraft thật trên Linux bằng màn hình ảo, bấm phím và chuột bằng script, rồi chụp ảnh. Chỉ chạy trên Linux, viết cho Ubuntu. Trên Windows cứ dùng `gradlew.bat runClient` và chơi tay.

## Chuẩn bị, một lần

```
sudo apt install openjdk-8-jdk-headless openjdk-17-jdk-headless openjdk-21-jdk-headless openjdk-25-jdk-headless xvfb xdotool xclip imagemagick ffmpeg
bash tools/thu-game/cai-dat.sh
Xvfb :7 -screen 0 1280x720x24 &
```

`cai-dat.sh` tải Minecraft và Forge từ máy chủ chính thức vào `~/mc`, khoảng 1 GB. Đừng đưa thư mục đó vào repo. Đổi chỗ bằng biến `MC`, các đường dẫn khác ở `env.sh`.

## Dùng

```
bash tools/thu-game/b.sh          # build rồi chép jar vào game
. tools/thu-game/ui.sh            # nạp các hàm
newworld                          # tạo thế giới mới có cheat, mất khoảng một phút
cmd "/rpgdebug where"
shot ten_anh                      # ảnh ở /tmp/ten_anh.png
stopgame
```

Log của game ở `/tmp/prod.log`, của Gradle ở `/tmp/build.log`.

## Script nào làm gì

| File | Việc |
|---|---|
| `final.sh`, `dev.sh` | Dựng lại công trình và nhiệm vụ, bản thật hoặc bản nháp |
| `c.sh`, `t.sh` | Chỉ biên dịch, chỉ chạy test |
| `re.sh` | Build, chép jar và mở lại thế giới đang thử |
| `walk.py`, `walk2.py` | Kiểm mọi điểm nhiệm vụ hồi 1 và hồi 2 có đi bộ tới được không |
| `setup.sh` | Hàm `base` và `act2` để nhảy tới sau hồi 1 hoặc giữa hồi 2 |
| `fight.sh`, `cls.sh`, `mage.sh` | Hàm dựng bãi đấu, mặc đồ, thả quái. `mage.sh` cần thế giới đã chạy hàm `pack` trong `fight.sh` |
| `draw.py`, `tay.py` | Vẽ phép và đánh kiếm bằng chuột như người thật |
| `danh.sh`, `tran.sh`, `dau.sh` | Đo thời gian hạ quái |
| `phim.sh`, `gal.sh`, `mau.sh` | Quay và chụp phép |
| `canh-anh.sh`, `canh-video.sh`, `tieng.py` | Cutscene: tờ ảnh ở nhiều giây, quay cả cảnh, ghép tiếng. Xem `docs/CUTSCENE.md` |
| `dohinh.sh`, `fps.sh` | Đo độ mượt, cần đặt `JVM_THEM=-Dvaeloria.meter=true` trước khi mở game |

Biến `JVM_THEM` thêm cờ cho Java lúc mở game. `-Dvaeloria.baked=<repo>/.work/baked` cho game đọc công trình bản nháp do `dev.sh` dựng, khỏi build lại jar.

Bộ này viết để dùng nhanh nên gọn và ít chú thích. Sau khi chuyển vào repo mới thử lại phần cài, mở game, tạo thế giới, gõ lệnh và chụp ảnh. Các script đánh nhau chưa chạy lại ở chỗ mới. Mọi script ghi kết quả tạm vào `/tmp`.

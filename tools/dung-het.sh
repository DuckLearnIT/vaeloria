#!/bin/bash
# Dựng lại mọi dữ liệu sinh ra (thế giới, cốt truyện, bản đồ), rồi áp bản thoại đã sửa tay đè lên.
# Bản sửa để trong tools/loi-thoai/ban-sua/*.md, áp theo thứ tự tên file. Sau đó chạy ./gradlew build.
set -e
goc="$(cd "$(dirname "$0")/.." && pwd)"
(cd "$goc/tools/world" && python3 build.py | tail -1)
(cd "$goc/tools/story" && python3 story.py && python3 ../art/mapsheet.py | tail -1)
for f in "$goc"/tools/loi-thoai/ban-sua/*.md; do
  [ -e "$f" ] && python3 -I "$goc/tools/loi-thoai/loi_thoai.py" nhap "$goc" "$f" --ghi
done
exit 0

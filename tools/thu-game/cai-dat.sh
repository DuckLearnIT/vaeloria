T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
# Dựng một bản Minecraft 1.20.1 + Forge 47.4.32 riêng để thử mod, ở $MC (mặc định ~/mc, khoảng 1 GB). Chạy một lần.
# Mọi thứ tải từ máy chủ chính thức của Mojang và Forge. Không đưa thư mục này vào repo.
set -e
V=1.20.1-47.4.32; mkdir -p "$MC/dl" "$MC/game/mods"; [ -f "$MC/game/options.txt" ] || cp "$T/options.txt" "$MC/game/"
J="$MC/dl/forge-$V-installer.jar"; [ -f "$J" ] || { curl -sfL -o "$J.tmp" "https://maven.minecraftforge.net/net/minecraftforge/forge/$V/forge-$V-installer.jar" && mv "$J.tmp" "$J"; }
[ -f "$MC/game/launcher_profiles.json" ] || echo '{"profiles":{}}' > "$MC/game/launcher_profiles.json"
python3 "$T/prep.py"
(cd "$MC/dl" && "$JAVA_HOME_17/bin/java" -jar "$J" --installClient "$MC/game") > "$MC/dl/installer.log" 2>&1 || echo "bộ cài Forge dừng giữa chừng, procs.py làm nốt phần còn lại"
python3 "$T/procs.py"
F=1.20.1-forge-47.4.32; cp "$MC/game/versions/1.20.1/1.20.1.jar" "$MC/game/versions/$F/$F.jar"
echo "Xong. Bước kế: bash $T/b.sh"

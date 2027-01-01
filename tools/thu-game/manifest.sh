T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
# Mavenizer coi danh sách bản cũ hơn 1 giờ là hết hạn; lấy lại từ máy chủ chính thức piston-meta.
F="$HOME"/.gradle/caches/minecraftforge/forgegradle/mavenizer/caches/launcher_manifest.json; mkdir -p "$(dirname "$F")"
if [ -z "$(find "$F" -mmin -50 2>/dev/null)" ]; then curl -sf -o /tmp/manifest.json https://piston-meta.mojang.com/mc/game/version_manifest_v2.json && cp /tmp/manifest.json "$F"; fi

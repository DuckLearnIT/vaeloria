# Đường dẫn dùng chung. Đổi được bằng biến môi trường trước khi chạy.
export T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"
export REPO="${REPO:-$(cd "$T/../.." && pwd)}"            # gốc repo
export MC="${MC:-$HOME/mc}"                               # nơi chứa bộ cài và thư mục game thử
export BAKED_THU="${BAKED_THU:-$REPO/.work/baked}"        # công trình bản nháp, không đụng bản trong src
# Gradle cần JDK 17 và 25, bộ cài Forge cần 17, mavenizer cần thêm 8. Đây là chỗ Debian và Ubuntu đặt JDK.
for v in 8 17 21 25; do d="/usr/lib/jvm/java-$v-openjdk-amd64"; [ -d "$d" ] && export JAVA_HOME_${v}_X64="$d" JAVA_HOME_$v="$d"; done
[ -n "$JAVA_HOME_21" ] && export JAVA_HOME="$JAVA_HOME_21"
# JDK 8 không khởi động được với cờ này, có ở vài máy ảo
[ -n "$JAVA_TOOL_OPTIONS" ] && export JAVA_TOOL_OPTIONS="$(echo "$JAVA_TOOL_OPTIONS" | sed 's/ -XX:-UseBASE64Intrinsics//')"
true

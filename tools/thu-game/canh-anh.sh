# canh-anh.sh CẢNH GIÂY GIÂY ...: đứng hình cutscene ở từng giây, ghép thành tờ ảnh /tmp/st.png. C là số cột, W là số giây chờ khối tải.
. "$(dirname "${BASH_SOURCE[0]}")/ui.sh"; f=$1; shift; l=""; n=0
for t in "$@"; do cmd "/rpgdebug phim $f $(python3 -c "print(int($t*20))")" ${W:-1.2}; import -window root -resize 800x /tmp/st_$n.png; l="$l /tmp/st_$n.png"; n=$((n+1)); key x .35; done
montage $l -tile ${C:-3}x -geometry +3+3 /tmp/st.png

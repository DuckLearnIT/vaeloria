# canh-video.sh CẢNH GIÂY N: quay cả cutscene, game chạy chậm N lần cho đủ hình trên máy yếu. Mở game với JVM_THEM=-Dvaeloria.slow=N. Ra /tmp/quay/<cảnh>.mp4 chưa có tiếng, ghép tiếng bằng tieng.py
. "$(dirname "${BASH_SOURCE[0]}")/ui.sh"; f=$1; s=$2; n=$3; mkdir -p /tmp/quay
cmd "/rpgdebug phim $f" 0 &
ffmpeg -v error -y -f x11grab -draw_mouse 0 -framerate 30/$n -video_size 1280x720 -i :7 -t $(python3 -c "print($s*$n+8)") -c:v libx264 -preset ultrafast -qp 12 /tmp/quay/$f.raw.mkv
ffmpeg -v error -y -i /tmp/quay/$f.raw.mkv -vf "setpts=PTS/$n" -r 30 -c:v libx264 -preset medium -crf 17 -pix_fmt yuv420p /tmp/quay/$f.mp4; echo xong

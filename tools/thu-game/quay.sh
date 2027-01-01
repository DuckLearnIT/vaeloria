T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
# quay.sh giây tên : quay cửa sổ 854x480
. "$T/chem.sh"; ffmpeg -v error -y -f x11grab -framerate 30 -video_size 854x480 -i :7 -t $1 -c:v libx264 -preset ultrafast -crf 14 /tmp/$2.mkv &

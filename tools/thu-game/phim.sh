T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
# quay một phép thành dải khung hình: bash phim.sh tên [giây] [pos] ; ra /tmp/ph/tên.png (8 khung) và tên.mp4
. "$T/mage.sh"; mkdir -p /tmp/ph
W="$MC/game/saves/New World/datapacks/t/data/t/functions"
S=${2:-2.6}
cmd "/function t:bia" .9
ffmpeg -v error -y -f x11grab -framerate 20 -video_size 1280x720 -i :7 -t $(python3 -c "print($S+.5)") -c:v libx264 -preset ultrafast -crf 14 /tmp/ph/$1.mp4 & sleep .35
cmd "/rpgdebug phep $1" .1; wait
python3 - "$1" "$S" "${3:-}" <<'P'
import sys,subprocess
n,S,at=sys.argv[1],float(sys.argv[2]),sys.argv[3]
ts=[float(x) for x in at.split(',')] if at else [.75+i*(S-.55)/7 for i in range(8)]
for i,t in enumerate(ts): subprocess.run(['ffmpeg','-v','error','-y','-ss',f'{t:.2f}','-i',f'/tmp/ph/{n}.mp4','-frames:v','1','-vf','crop=1000:600:140:40,scale=500:-1',f'/tmp/ph/_{i}.png'])
subprocess.run(['montage']+[f'/tmp/ph/_{i}.png' for i in range(len(ts))]+['-tile','4x','-geometry','+2+2',f'/tmp/ph/{n}.png'])
P

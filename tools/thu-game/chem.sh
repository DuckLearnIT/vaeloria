T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
. "$T/mage.sh"
# nhat: L R U D . (đâm); mỗi nhát: bấm rồi vẩy
nhat(){ case $1 in L) x=-60 y=0;; R) x=60 y=0;; U) x=0 y=-50;; D) x=0 y=50;; *) x=0 y=0;; esac
 xdotool mousedown ${2:-1}; for i in 1 2 3; do [ $x$y = 00 ] || xdotool mousemove_relative -- $x $y; sleep .02; done; sleep .05; xdotool mouseup ${2:-1}; }
quay(){ rm -f /tmp/q_*.png; ffmpeg -v error -y -f x11grab -framerate 15 -video_size 1280x720 -i :7 -t $1 -vf scale=640:-1 /tmp/q_%03d.png & sleep .5; }
to(){ python3 - "$@" <<'P'
import sys,glob
from PIL import Image
n=int(sys.argv[1]);s=int(sys.argv[2]);k=int(sys.argv[3]) if len(sys.argv)>3 else 1
f=sorted(glob.glob('/tmp/q_*.png'))[s::k][:n]
im=[Image.open(x) for x in f];c=3;w,h=im[0].size
o=Image.new('RGB',(w*c,h*((len(im)+c-1)//c)))
for i,x in enumerate(im):o.paste(x,(i%c*w,i//c*h))
o.resize((1500,int(1500*o.height/o.width))).save('/tmp/a.png')
P
}

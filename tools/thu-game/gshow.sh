T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
# ghép ảnh phép $1..$2
a=""; for i in $(seq $1 $2); do n=$(printf %03d $i); convert /tmp/gal/${n}a.png /tmp/gal/${n}b.png +append -fill white -undercolor '#0008' -pointsize 22 -annotate +6+24 "$i" /tmp/gal/_$n.png; a="$a /tmp/gal/_$n.png"; done; montage $a -tile 2x -geometry +3+3 /tmp/g.png

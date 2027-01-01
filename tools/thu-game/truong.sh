T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
. "$T/mage.sh"
# truong.sh item shaft head core tên
cmd "/clear @s" .1; cmd "/give @s vaeloria:$1{vaeloria_staff:{shaft:$2,head:$3,core:$4}}" .4; key 1 .2
import -window root -crop 760x720+520+0 /tmp/t1.png; key F5 .4; import -window root -crop 620x560+330+80 /tmp/t2.png; key F5 .4; import -window root -crop 620x560+330+80 /tmp/t3.png; key F5 .3
convert /tmp/t1.png -resize x520 /tmp/t1.png; convert /tmp/t2.png -resize x520 /tmp/t2.png; convert /tmp/t3.png -resize x520 /tmp/t3.png; convert /tmp/t1.png /tmp/t2.png /tmp/t3.png +append /tmp/tr_$5.png

T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
. "$T/mage.sh"; cmd "/effect give @s resistance 60 4 true" .2; cmd "/effect give @s instant_health 1 20 true" .1; cmd "/function t:dong" .3; for s in $1; do cmd "/rpgdebug phep $s" .05; done
for i in 1 2 3 4; do import -window root -resize 960x /tmp/d$i.png; sleep .6; done; convert /tmp/d1.png /tmp/d2.png +append /tmp/y1.png; convert /tmp/d3.png /tmp/d4.png +append /tmp/y2.png; convert  /tmp/y1.png /tmp/y2.png -append /tmp/g.png

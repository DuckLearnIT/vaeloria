T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
# xem.sh quái giây: chụp 4 ảnh trong lúc nó vẽ
. "$T/mage.sh"; cmd "/effect give @s resistance 999 4 true" .1; cmd "/kill @e[type=!player,distance=..60]" .3; cmd "/tp @s 500 150 1000 0 5" .3; n=$(grep -c "KHAC VE" /tmp/prod.log); cmd "/summon vaeloria:$1 500 150 1009.5 {PersistenceRequired:1b,rpgLevel:60}" .05
e=$((SECONDS+$2)); while [ $SECONDS -lt $e ]; do [ $(grep -c "KHAC VE" /tmp/prod.log) -gt $n ] && { for j in 1 2 3 4; do import -window root -resize 900x /tmp/w$j.png; sleep .35; done; break; }; sleep .05; done
convert /tmp/w1.png /tmp/w2.png +append /tmp/y1.png; convert /tmp/w3.png /tmp/w4.png +append /tmp/y2.png; convert /tmp/y1.png /tmp/y2.png -append -resize 1400x /tmp/g.png

T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
# danh.sh kind level secs "glyph glyph;..."
. "$T/mage.sh"; rm -f "$MC/game/saves/New World/datapacks/t/data/t/functions/n.mcfunction"
mageup $2 solbrook_staff; cmd "/effect give @s resistance 999 4 true" .1; look $1 ${5:-6}; cmd "/reload" 1.8
n=$(grep -c " TAY " /tmp/prod.log); cmd "/rpgdebug do quai $1 3" .2; e=$((SECONDS+$3)); IFS=';' read -ra P <<< "$4"; i=0
while [ $SECONDS -lt $e ]; do [ $(grep -c " TAY " /tmp/prod.log) -gt $((n+2)) ] && break; python3 "$T/draw.py" ${P[$((i%${#P[@]}))]}; cmd "/function t:n" .03; lc .05; i=$((i+1)); [ $i = 4 ] && shot f; done; echo phep $i; grep " TAY " /tmp/prod.log | tail -n +$((n+1)) | sed 's/.*TAY/TAY/'

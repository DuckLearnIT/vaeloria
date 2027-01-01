T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
. "$T/mage.sh"
mkdir -p /tmp/gal
W="$MC/game/saves/New World/datapacks/t/data/t/functions"
cat > "$W/bia.mcfunction" <<'F'
kill @e[type=!player,distance=..60]
tp @s 500 150 1000 0 6
summon vaeloria:deserter 500 150 1006 {NoAI:1b,rpgLevel:35,PersistenceRequired:1b,Rotation:[180f,0f]}
summon vaeloria:deserter 501.6 150 1006.5 {NoAI:1b,rpgLevel:35,PersistenceRequired:1b,Rotation:[180f,0f]}
summon vaeloria:deserter 498.4 150 1006.5 {NoAI:1b,rpgLevel:35,PersistenceRequired:1b,Rotation:[180f,0f]}
F
i=0; for s in $(python3 -c "
import json;print(*json.load(open('$REPO/src/main/resources/data/vaeloria/combat/spells.json'))['spells'])"); do i=$((i+1)); [ $i -lt $1 ] && continue; [ $i -gt $2 ] && break
cmd "/execute as @s at @s run function t:bia" .25; cmd "/rpgdebug phep $s" ${3:-.45}; import -window root -crop 1100x560+90+60 -resize 440x /tmp/gal/$(printf %03d $i).png; done

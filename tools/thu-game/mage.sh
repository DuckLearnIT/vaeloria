T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
. "$T/cls.sh"
mageup(){ cmd "/kill @e[type=!player,distance=..80]" .3; cmd "/gamemode creative" .2; cmd "/tp @s 500 160 1000 0 0" 1.5; cmd "/fill 470 149 970 530 149 1030 grass_block" .5; cmd "/spawnpoint @s 500 150 1000" .2; cmd "/tp @s 500 150 1000 0 5" .6; cmd "/gamemode survival" .2; cmd "/gamerule doMobSpawning false" .2; cmd "/clear @s" .2; cmd "/gamerule sendCommandFeedback false" .2; cmd "/rpgdebug job phap_su" .2; cmd "/rpgdebug level ${1:-11}" .2; cmd "/give @s vaeloria:${2:-solbrook_staff}" .3; cmd "/time set 3000" .2; cmd "/gamerule doDaylightCycle false" .2; cmd "/gamerule doWeatherCycle false" .2; cmd "/weather clear" .2; key 1 .2; }
say(){ printf '%s' "$1" | xclip -selection clipboard 2>/dev/null; }
fights(){ cmd "/rpgdebug do \"$1\" deserter 1" .15; cmd "/rpgdebug do \"$1\" deserter 3" .15; cmd "/rpgdebug do \"$1\" rorik 1" .15; cmd "/rpgdebug do \"$1\" vaelen 1" .15; }
waitb(){ for i in $(seq ${1:-50}); do [ "$(grep -c 'BENCH xong' /tmp/prod.log)" -gt "$2" ] && return; sleep 1; done; echo cham; }
look(){ xdotool key t; sleep .12; xdotool type --delay 1 "/execute as @s at @s facing entity @e[type=vaeloria:$1,limit=1,sort=nearest] feet run tp @s ~ ~ ~ ~ ~-${2:-7}"; xdotool key Return; sleep .15; }
look(){ printf 'execute as @p at @s facing entity @e[type=vaeloria:%s,limit=1,sort=nearest] feet run tp @s ~ ~ ~ ~ ~-%s\n' $1 ${2:-7} > "$MC/game/saves/New World/datapacks/t/data/t/functions/n.mcfunction"; cmd "/function t:n" .12; }
kiemup(){ mageup ${1:-8} ${2:-solbrook_blade}; cmd "/rpgdebug job kiem_si" .2; cmd "/rpgdebug chieu all" .2; }

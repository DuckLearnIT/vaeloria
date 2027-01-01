T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
. "$T/setup.sh"; . "$T/fight.sh"
wear(){ cmd "/clear @s"; cmd "/rpgdebug job $1" .3; cmd "/give @s vaeloria:test_$2" .4; key 1 .3; cmd "/rpgdebug van 100" .3; }
foe(){ cmd "/kill @e[type=vaeloria:${1}]" 1.2; cmd "/summon vaeloria:$1 ${2:-500.5} 150 ${3:-1008} {NoAI:${4:-1}b,PersistenceRequired:1b,rpgLevel:${5:-11}}" .4; cmd "/effect give @e[type=vaeloria:$1] instant_health 1 20" .5; }
hp(){ cmd "/data get entity @e[type=vaeloria:$1,limit=1,sort=nearest] Health" .5; echo "$2 $(grep "has the following entity data" /tmp/prod.log | tail -1 | sed 's/.*data: //')"; }
two(){ convert /tmp/$1.png /tmp/$2.png +append /tmp/r1.png; [ -n "$3" ] && { convert /tmp/$3.png /tmp/$4.png +append /tmp/r2.png; convert /tmp/r1.png /tmp/r2.png -append /tmp/r1.png; }; convert /tmp/r1.png -resize 1800x /tmp/g.png; }
go(){ bash "$T/startgame.sh" --quickPlaySingleplayer "New World"; timeout 100 bash -c '. "$T/ui.sh"; wlog "joined the game" 45'; sleep 3; cmd "/gamemode creative"; cmd "/tp @s 500 150 1000 0 5" 1.5; cmd "/gamemode survival"; cmd "/gamerule sendCommandFeedback true"; }

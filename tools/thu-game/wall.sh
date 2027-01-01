T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
. "$T/mage.sh"; mageup 11 solbrook_staff; cmd "/effect give @s regeneration 1 1" .1; cmd "/gamerule sendCommandFeedback true" .1
n=$(wc -l < /tmp/prod.log)
for p in none $2; do cmd "/kill @e[type=!player,distance=..60]" .2; cmd "/effect give @s instant_health 1 20" .1; cmd "/tp @s 500.5 150 1000.5 0 0" .3; [ $p != none ] && cmd "/rpgdebug phep $p" .5; cmd "/rpgdebug do quai $1 1" ${3:-6.5}; shot w_$p; cmd "/data get entity @s Health" .1; cmd "/execute as @e[type=vaeloria:$1] run data get entity @s Health" .1; done
tail -n +$n /tmp/prod.log | grep "CHAT.*entity data" | sed 's/.*CHAT\]//'

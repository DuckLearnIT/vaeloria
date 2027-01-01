T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
# tran.sh quái số giây đỡ lối nhịp [cấp]: dựng trận bằng chuột thật; tên đánh xong in TAY <quái> <giây>
. "$T/dien.sh"; D="$MC/game/saves/New World/datapacks/t/data/t/functions"
cmd "/kill @e[type=!player,distance=..60]" .1; cmd "/rpgdebug van 0" .1; cmd "/effect give @s resistance 999 2 true" .1
printf 'execute as @p at @s anchored eyes facing entity @e[type=vaeloria:%s,limit=1,sort=nearest] eyes run tp @s ~ ~ ~ ~ ~\nexecute if entity @e[type=vaeloria:%s] run schedule function t:n 14t\n' $1 $1 > "$D/n.mcfunction"; cmd "/reload" 1.5
cmd "${8:-/tp @s 500 150 1000 0 5}" .5; if [ -n "$9" ]; then cmd "/summon vaeloria:$1 $9 {PersistenceRequired:1b,rpgLevel:8}" .1; else cmd "/rpgdebug do quai $1 $2" .1; fi; cmd "/function t:n" .05
[ -n "$7" ] && bash "$T/quay.sh" $3 $7
python3 "$T/tay.py" $1 $2 $3 $4 $5 $6

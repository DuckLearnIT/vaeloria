T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
# khac2.sh quái nét giây cấp: đánh giáp lá cà, hễ nó vẽ thì chờ $5 giây như người rồi vẽ nét khắc
. "$T/mage.sh"; cmd "/effect give @s resistance 999 4 true" .1; cmd "/kill @e[type=!player,distance=..60]" .3; cmd "/tp @s 500 150 1000 0 5" .3
printf 'execute as @p at @s facing entity @e[type=vaeloria:%s,limit=1,sort=nearest] eyes run tp @s ~ ~ ~ ~ ~\n' $1 > "$MC/game/saves/New World/datapacks/t/data/t/functions/n.mcfunction"; cmd "/reload" 1.8
L=$(wc -l </tmp/prod.log); cmd "/summon vaeloria:$1 500 150 1006 {PersistenceRequired:1b,rpgLevel:${4:-60}}" .3
c(){ tail -n +$L /tmp/prod.log | grep -c "KHAC VE"; }
e=$((SECONDS+$3)); k=0; n=$(c); while [ $SECONDS -lt $e ]; do m=$(c); if [ $m -gt $n ]; then n=$m; k=$((k+1)); cmd "/function t:n" .05; sleep ${5:-.25}; import -window root -resize 900x /tmp/k${k}a.png & python3 "$T/draw.py" $2; import -window root -resize 900x /tmp/k${k}b.png; n=$(c); fi; sleep .03; done; tail -n +$L /tmp/prod.log | grep "KHAC\|MOVE" | sed 's/ \[Server.*KHAC/ KHAC/; s/ \[Server.*MOVE/ MOVE/'

T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
. "$T/mage.sh"
cmd "/gamemode creative" .2; cmd "/spreadplayers 352 934 0 1 false @s" 2.5; cmd "/gamerule sendCommandFeedback true" .2; cmd "/data get entity @s Pos" .5; grep "entity data" /tmp/prod.log | tail -1; cmd "/gamerule sendCommandFeedback false" .2
Y=$(grep "entity data" /tmp/prod.log | tail -1 | sed 's/.*\[//;s/d, /\n/g' | sed -n 2p | cut -d. -f1); echo Y=$Y
W="$MC/game/saves/New World/datapacks/t/data/t/functions"; G=$((Y-1))
cmd "/fill 338 $G 920 366 $((G-3)) 948 dirt" .3; cmd "/fill 338 $G 920 366 $G 948 grass_block" .3; for h in 0 5 10; do cmd "/fill 338 $((Y+h)) 920 366 $((Y+h+4)) 948 air" .3; done
cat > "$W/bia.mcfunction" <<F
kill @e[type=vaeloria:deserter,distance=..60]
kill @e[type=vaeloria:spell_prop,distance=..90]
kill @e[type=vaeloria:cultist,distance=..60]
tp @s 352 $Y 944 180 3
summon vaeloria:deserter 352 $Y 937.5 {NoAI:1b,rpgLevel:70,PersistenceRequired:1b,Rotation:[0f,0f]}
summon vaeloria:deserter 355.6 $Y 936 {NoAI:1b,rpgLevel:70,PersistenceRequired:1b,Rotation:[0f,0f]}
summon vaeloria:deserter 348.6 $Y 935.6 {NoAI:1b,rpgLevel:70,PersistenceRequired:1b,Rotation:[0f,0f]}
F
cmd "/reload" 2; cmd "/gamemode survival" .2; cmd "/function t:bia" .5

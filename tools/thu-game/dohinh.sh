T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
# đo độ mượt trên cùng một cảnh: bash dohinh.sh nhãn
. "$T/mage.sh"; mkdir -p /tmp/do
W="$MC/game/saves/New World/datapacks/t/data/t/functions"
cat > "$W/bia.mcfunction" <<'F'
kill @e[type=!player,distance=..60]
tp @s 500 150 1000 0 6
summon vaeloria:deserter 500 150 1006 {NoAI:1b,rpgLevel:35,PersistenceRequired:1b,Rotation:[180f,0f]}
summon vaeloria:deserter 501.6 150 1006.5 {NoAI:1b,rpgLevel:35,PersistenceRequired:1b,Rotation:[180f,0f]}
summon vaeloria:deserter 498.4 150 1006.5 {NoAI:1b,rpgLevel:35,PersistenceRequired:1b,Rotation:[180f,0f]}
F
mageup 11; cmd "/reload" 2; cmd "/function t:bia" 1; sleep 3
n0=$(wc -l < /tmp/prod.log); sleep 6; n1=$(wc -l < /tmp/prod.log)
for r in 1 2; do cmd "/function t:bia" .2; for s in bao_lua thien_phat bao_tuyet_lon voi_rong mat_bao gai_bang bao_la cot_nang; do cmd "/rpgdebug phep $s" .15; done; [ $r = 1 ] && import -window root -resize 900x /tmp/do/$1.png; done; sleep 2
n2=$(wc -l < /tmp/prod.log)
echo "== $1 cảnh trống"; sed -n "${n0},${n1}p" /tmp/prod.log | grep METER | sed 's/.*METER//'
echo "== $1 tám phép lớn"; sed -n "${n1},${n2}p" /tmp/prod.log | grep METER | sed 's/.*METER//'

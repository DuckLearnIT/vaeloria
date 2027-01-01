T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
W="$MC/game/saves/New World/datapacks/t"
pack(){ mkdir -p "$W/data/t/functions" "$W/data/minecraft/tags/functions"; echo '{"pack":{"pack_format":15,"description":"t"}}' > "$W/pack.mcmeta"; echo '{"values":["t:tick"]}' > "$W/data/minecraft/tags/functions/tick.json"; echo > "$W/data/t/functions/tick.mcfunction"; cmd "/reload" 3; }
arena(){ cmd "/gamemode creative"; cmd "/tp @s 1133 230 -300 0 0" 3; cmd "/fill 1113 219 -320 1153 219 -280 grass_block" 1;cmd "/spawnpoint @s 1133 220 -300"; cmd "/tp @s 1133 220 -300 0 10" 1; cmd "/gamemode survival" 0.5; }
aim(){ echo "execute as @p at @e[type=vaeloria:$1,sort=nearest,limit=1] run tp @p ^ ^ ^${3:-2.6} facing ~ ~-0.9 ~" > "$W/data/t/functions/tick.mcfunction"; cmd "/reload" 2.5; for i in $(seq $2); do xdotool click 1; sleep 0.68; done; }
noaim(){ echo > "$W/data/t/functions/tick.mcfunction"; cmd "/reload" 2; }
A(){ python3 -c "
import json;a=json.load(open('$BAKED_THU/anchors.json'))['$1'];print(a[0]+$2,a[1]+1,a[2]+$3)"; }
G () 
{ 
    python3 -c "
import json;a=json.load(open('$BAKED_THU/anchors.json'))['$1'];print(a[0]+$2,a[1]+$3,a[2]+$4)"
}

T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
# ảnh hai thời điểm cho phép từ $1 tới $2
. "$T/mage.sh"
i=0; for s in $(python3 -c "
import json;print(*json.load(open('$REPO/src/main/resources/data/vaeloria/combat/spells.json'))['spells'])"); do i=$((i+1)); [ $i -lt $1 ] && continue; [ $i -gt $2 ] && break
cmd "/function t:bia" .25; cmd "/rpgdebug phep $s" .1; import -window root -crop 1100x600+90+50 -resize 480x /tmp/gal/$(printf %03d $i)a.png; sleep .55; import -window root -crop 1100x600+90+50 -resize 480x /tmp/gal/$(printf %03d $i)b.png; sleep .5; done

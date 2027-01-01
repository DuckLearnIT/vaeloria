T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
. "$T/mage.sh"; mkdir -p /tmp/mau
xdotool key F3+d; sleep .5
staff(){ cmd "/clear @s" .1; cmd "/give @s vaeloria:$1{vaeloria_staff:{shaft:$2,head:$3,core:$4}}" .4; key 1 .2; }
for a in "hoa_cau solbrook_staff 1 1 1" "gai_bang apprentice_staff 0 0 2" "voi_rong whitestone_staff 2 2 3" "song_do apprentice_staff 0 0 2" "nui_lo solbrook_staff 0 1 4" "bao_la solbrook_staff 1 0 5" "thien_loi whitestone_staff 2 1 3" "cot_nang whitestone_staff 0 2 1"; do
 set -- $a; [ -n "$ONLY" ] && [[ " $ONLY " != *" $1 "* ]] && continue; staff $2 $3 $4 $5; xdotool key F3+d; sleep .3; bash "$T/phim.sh" $1 2.6; done

T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
. "$T/ui.sh"
base(){ key 1; cmd "/effect give @s resistance 99999 255 true" .3; cmd "/effect give @s night_vision 99999 0 true" .3; cmd "/time set 2000" .3; cmd "/gamerule doDaylightCycle false" .3; cmd "/gamerule doWeatherCycle false" .3; cmd "/gamerule sendCommandFeedback false" .3
for f in morning le_xong w1 hoi_1 lyra_san_sang vaelen_di vaelen_down xe_xong; do cmd "/rpgdebug flag $f true" 0.25; done
for q in dem sang xe_den dau_bun gieng_sau du_am; do cmd "/rpgdebug quest $q 1000" 0.25; done; }
act2(){ for f in coi_quay hop_dap_mo dap_xong cong_xong; do cmd "/rpgdebug flag $f true" .3; done; for q in bong_lua ba_chia ao_choang cong_co sanh_trang; do cmd "/rpgdebug quest $q 1000" .3; done; cmd "/rpgdebug level 11"; cmd "/effect clear @s night_vision"; for f in chau_1 chau_2 chau_3 chau_4 cong_mo ham_mo ve_fight; do cmd "/rpgdebug flag $f true" .3; done; key F1; }
ph(){ import -window root /tmp/ph/$1.png; cp /tmp/ph/$1.png /tmp/$1.png; }

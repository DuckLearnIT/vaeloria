T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
. "$T/mage.sh"
# $1 cấp, $2 các lối đánh cách nhau bằng ;
mageup $1 solbrook_staff >/dev/null; [ "$2" = kiem ] && { cmd "/clear @s" .1; cmd "/give @s vaeloria:${SWORD:-solbrook_blade}" .1; key 1 .1; }
cmd "/item replace entity @s armor.chest with vaeloria:solbrook_mail" .2; n=$(grep -c 'BENCH xong' /tmp/prod.log); cmd "/rpgdebug do \"$2\" mix 1" .2; waitb ${3:-50} $n

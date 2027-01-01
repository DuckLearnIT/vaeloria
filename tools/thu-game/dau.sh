T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
# dau.sh may|nguoi "lối;lối" giây  : chạy cả bốn trận mỗi lối, in kết quả
. "$T/mage.sh"; cmd "/rpgdebug do nhip deserter $([ $1 = nguoi ] && echo 0 || echo 3)" .15
n=$(grep -c 'BENCH xong' /tmp/prod.log); l=$(wc -l < /tmp/prod.log); cmd "/rpgdebug do \"$2\" mix 1" .2; waitb ${3:-50} $n
tail -n +$l /tmp/prod.log | grep DUEL | sed 's/.*DUEL/DUEL/;s/mana.*//'

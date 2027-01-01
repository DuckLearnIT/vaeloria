T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
# du.sh CẤP "lối;lối" NHỊP GIÂY [giáo án tay]
. "$T/mage.sh"; L=$(wc -l < /tmp/prod.log); cmd "/rpgdebug do nhip rorik $3" .2; [ -n "$5" ] && cmd "/rpgdebug phep all $5" .2; bash "$T/runduel.sh" $1 "$2" $4; tail -n +$L /tmp/prod.log | grep -o "DUEL.*" | sed "s/^/n$3 m${5:-} /" | tee -a /tmp/do.log

T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
# dep.sh tên phép "các mốc chờ"
. "$T/mage.sh"; cmd "/function t:bia" .5; cmd "/rpgdebug phep $2" .05; k=0; for t in $3; do sleep $t; k=$((k+1)); import -window root /tmp/dep_$1_$k.png; done

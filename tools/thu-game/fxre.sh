T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
bash "$T/re.sh" 2>&1 | grep -E "error|FAILED|BUILD|cham|timeout"; . "$T/mage.sh"; mageup 11; cmd "/rpgdebug van 100" .1; cmd "/time set ${1:-13200}" .2

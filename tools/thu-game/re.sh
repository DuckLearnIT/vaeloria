T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
. "$T/mage.sh"; stopgame; bash "$T/b.sh" | tee /tmp/b.out; grep -q "BUILD SUCCESSFUL" /tmp/b.out || exit 1; bash "$T/startgame.sh" --quickPlaySingleplayer "New World"; timeout 60 bash -c '. "$T/ui.sh"; wlog "joined the game" 28'; sleep 2

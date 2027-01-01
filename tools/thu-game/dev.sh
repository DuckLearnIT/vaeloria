T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
cd $REPO/tools/world && BAKED=$BAKED_THU python3 build.py | tail -4 && cd ../story && BAKED=$BAKED_THU python3 story.py

T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
cd $REPO/tools/world && python3 build.py | tail -1 && cd ../story && python3 story.py && python3 ../art/mapsheet.py | tail -1

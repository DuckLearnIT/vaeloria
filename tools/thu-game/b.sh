T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
bash "$T/manifest.sh"
cd $REPO; timeout 560 ./gradlew --no-daemon build > /tmp/build.log 2>&1; grep -E "BUILD|error:|FAILED|\.java:" /tmp/build.log | head -${1:-20}
cp build/libs/vaeloria-1.20.1-*[0-9].jar $MC/game/mods/ 

T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
bash "$T/manifest.sh" >/dev/null 2>&1
cd $REPO; timeout 400 ./gradlew --no-daemon compileJava > /tmp/build.log 2>&1; grep -E "BUILD|error:" -A2 /tmp/build.log | head -${1:-80}

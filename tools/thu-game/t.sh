T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
bash "$T/manifest.sh" >/dev/null 2>&1; cd $REPO; timeout 400 ./gradlew --no-daemon test -i > /tmp/test.log 2>&1; grep -E "BUILD|error:|FAILED|AssertionFailed|đúng|Nguệch|vẽ (chuẩn|méo)" /tmp/test.log | head -40

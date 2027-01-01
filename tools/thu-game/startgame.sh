T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
export DISPLAY=:7 LIBGL_ALWAYS_SOFTWARE=1
cd "$MC"; nohup python3 "$T/launch.py" "$@" > /tmp/prod.log 2>&1 &

T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
export DISPLAY=:7
click(){ xdotool mousemove $1 $2; sleep 0.3; xdotool click 1; sleep ${3:-1}; }
key(){ xdotool key $1; sleep ${2:-0.7}; }
cmd(){ xdotool key t; sleep 0.35; xdotool type --delay 6 "$1"; sleep 0.15; xdotool key Return; sleep ${2:-0.5}; }
shot(){ import -window root -resize ${2:-1280}x /tmp/$1.png; }
view(){ cmd "/tp @s $1 $2 $3 $4 $5" ${7:-6}; shot $6; }
wlog(){ for i in $(seq ${2:-25}); do grep -q "$1" /tmp/prod.log && return 0; sleep 2; done; echo "timeout $1"; return 1; }
stopgame(){ pkill -f "gameDir $MC/game"; for i in 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15; do pgrep -f "gameDir $MC/game" >/dev/null || break; sleep 1; done; }
grid(){ out=$1; shift; a=""; f=""; i=0; for s in "$@"; do a="$a -i /tmp/$s.png"; done; ffmpeg -v error -y $a -filter_complex "$(python3 -c "
import sys;n=$#;c=2
print(''.join(f'[{i}]scale=760:-1[a{i}];' for i in range(n))+''.join(f'[a{i}]' for i in range(n))+f'xstack=inputs={n}:layout='+'|'.join(('0' if i%2==0 else 'w0')+'_'+('0' if i<2 else '+'.join(['h0']*(i//2))) for i in range(n))+(':fill=black' if n%2 else ''))")" /tmp/$out.png; }
newworld(){ # tạo thế giới mới có cheat
 stopgame; rm -rf "$MC/game/saves/New World" "$MC/game/saves/New World (1)"; bash "$T/startgame.sh"; wlog "mob_effects.png-atlas" 40; sleep 5; click 640 296 2; click 640 328 0.4; click 480 684 2; click 480 332 1; wlog "joined the game" 60; sleep 3; }
oldworld(){ stopgame; bash "$T/startgame.sh" --quickPlaySingleplayer "New World"; wlog "joined the game" 60; sleep 3; }
prep(){ cmd "/gamemode spectator"; cmd "/time set ${1:-3000}"; cmd "/gamerule doDaylightCycle false"; cmd "/gamerule doWeatherCycle false"; key F1; }
at(){ cmd "/tp @s $1 $2 $3 $4 $5" ${6:-1.2}; }
rc(){ xdotool click 3; sleep ${1:-0.8}; }
lc(){ xdotool click 1; sleep ${1:-0.6}; }
# trả lời hội thoại: mỗi số là một lựa chọn
ans(){ for n in "$@"; do key space 0.35; key space 0.35; key $n 0.8; done; }
# đứng trước mốc $1 (cách $2 khối, mặc định 2), nhìn vào mốc ở độ cao $3
face(){ cmd "$(python3 - "$1" "${2:-2}" "${3:-1.35}" <<'P'
import json,sys,math,os
a=json.load(open(os.environ['BAKED_THU']+'/anchors.json'))[sys.argv[1]];d=float(sys.argv[2]);h=float(sys.argv[3])
y=math.radians(a[3] if len(a)>3 else 0);px=a[0]-math.sin(y)*d;pz=a[2]+math.cos(y)*d
print(f"/tp @s {px:.2f} {a[1]} {pz:.2f} {(math.degrees(math.atan2(-(a[0]-px),a[2]-pz))):.1f} {math.degrees(math.atan2(1.62-h,d)):.1f}")
P
)" 1.3; }
# gặp người: chạy lệnh tp tới sát người chơi nhìn thẳng NPC theo tên

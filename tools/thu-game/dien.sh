T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
. "$T/chem.sh"
n(){ case $1 in L) x=-26 y=0;; R) x=26 y=0;; U) x=0 y=-26;; D) x=0 y=26;; *) x=0 y=0;; esac
 xdotool mousedown 1; for i in 1 2 3; do [ $x$y = 00 ] || xdotool mousemove_relative -- $x $y; sleep .016; done; sleep .03; xdotool mouseup 1; sleep ${2:-.5}; [ $x$y = 00 ] || { :; }; }
ve(){ xdotool mousemove_relative -- $1 $2; } # đưa tâm ngắm về

T="${T:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}"; . "$T/env.sh"
# trung bình số hình mỗi giây trong $1 giây tới
n=$(wc -l </tmp/prod.log); sleep $1; tail -n +$((n+1)) /tmp/prod.log | grep METER | sed 's/.*hinh \([0-9]*\) cham \([0-9]*\).*mat_ve \([0-9]*\)/\1 \2 \3/' | awk '{a+=$1;b+=$2;c+=$3}END{printf "hinh %.1f cham %.0f mat %.0f\n",a/NR,b/NR,c/NR}'

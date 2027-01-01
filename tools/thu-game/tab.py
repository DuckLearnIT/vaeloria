import os;MC=os.environ.get('MC') or os.path.expanduser('~/mc');REPO=os.environ.get('REPO') or os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../..'))
import json,re,sys
S=json.load(open(REPO+'/src/main/resources/data/vaeloria/combat/spells.json'))['spells']
rows={}
for l in open('/tmp/prod.log',errors='ignore'):
    m=re.search(r'BENCH (\w+) (\w+) ([\d.]+) ([\d.]+) (\d+) (\d+) (\d+) ([\d.]+)',l)
    if m: rows[m[1]]=m.groups()
print('phép            hình   mana cd   đơn  cả4  giữ  dài vật  ms | sức/mana sức/lần(1,65s)')
for i,s in S.items():
    if i in rows:
        r=rows[i]; one,all4=float(r[2]),float(r[3]); print(f"{s['no']:3} {i:15} {s['shape']:6} {s['mana']:3} {s['cooldown']/20:4.1f} {one:5.2f} {all4:5.2f} {r[4]:>4} {r[5]:>4} {r[6]:>3} {r[7]:>6} | {one/s['mana']:.2f} {one/(1.65+(2 if 'breath' in s['run'] or 'beam' in s['run'] else 0)+(.75 if len(s['elements'])>1 else 0)):.2f}")
print(len(rows))

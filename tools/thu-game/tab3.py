import os;MC=os.environ.get('MC') or os.path.expanduser('~/mc');REPO=os.environ.get('REPO') or os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../..'))
import json,re
S=json.load(open(REPO+'/src/main/resources/data/vaeloria/combat/spells.json'))['spells']
R={}
for l in open('/tmp/prod.log',errors='ignore'):
    m=re.search(r'BENCH (\w+) (DESERTER|RORIK|VAELEN) ([\d.]+) ([\d.]+) (\d+) (\d+) (\d+) ([\d.]+)',l)
    if m: R.setdefault(m[1],{})[m[2]]=(float(m[3]),float(m[4]),int(m[5]),int(m[7]))
for i,s in S.items():
    r=R.get(i,{}); print(s['no'],s['name'],*[f"{k[0]}:{r[k][0]:.1f}/{r[k][1]:.1f}/g{r[k][2]}/v{r[k][3]}" if k in r else '-' for k in('DESERTER','RORIK','VAELEN')],sep='|')

import os;MC=os.environ.get('MC') or os.path.expanduser('~/mc');REPO=os.environ.get('REPO') or os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../..'))
import json,re,sys
S=json.load(open(REPO+'/src/main/resources/data/vaeloria/combat/spells.json'))['spells']
order=['guard','fall','swirl','rise','bind','spread','bolt']
E='fire ice wind water earth wood thunder light'.split()
plans={e:','.join(next(i for i,s in S.items() if s['elements']==[e] and s['shape']==o) for o in order) for e in E}
json.dump(plans,open('/tmp/plans.json','w'))
if len(sys.argv)>1:
    inv={v:k for k,v in plans.items()}; T={}
    for l in open('/tmp/prod.log',errors='ignore'):
        m=re.search(r'DUEL (\S+) (\w+) x(\d) cap(\d+) ([\d.]+)s mau(\d+)% phep(\d+) mana(\d+)',l)
        if m: T.setdefault((int(m[4]),m[1][:24]),{})[m[2]+'x'+m[3]]=f"{m[5]}s/{m[6]}%"
    cols=sorted({c for r in T.values() for c in r})
    print(f"{'':22}",*(f'{c:>16}' for c in cols))
    for k in sorted(T): print(f'{k[0]:3} {k[1]:18}',*(f'{T[k].get(c,""):>16}' for c in cols))

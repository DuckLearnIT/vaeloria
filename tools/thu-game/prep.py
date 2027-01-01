import os;MC=os.environ.get('MC') or os.path.expanduser('~/mc');REPO=os.environ.get('REPO') or os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../..'))
import json,urllib.request,os,hashlib,sys
from concurrent.futures import ThreadPoolExecutor
G=MC+'/game'
def get(u,p,sha=None):
    if os.path.exists(p) and (not sha or hashlib.sha1(open(p,'rb').read()).hexdigest()==sha): return
    os.makedirs(os.path.dirname(p),exist_ok=True)
    b=urllib.request.urlopen(u).read()
    if sha: assert hashlib.sha1(b).hexdigest()==sha,u
    open(p,'wb').write(b)
m=json.load(urllib.request.urlopen('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json'))
v=[x for x in m['versions'] if x['id']=='1.20.1'][0]
get(v['url'],f'{G}/versions/1.20.1/1.20.1.json',v['sha1'])
j=json.load(open(f'{G}/versions/1.20.1/1.20.1.json'))
c=j['downloads']['client']; get(c['url'],f'{G}/versions/1.20.1/1.20.1.jar',c['sha1'])
jobs=[]
for l in j['libraries']:
    a=l.get('downloads',{}).get('artifact')
    r=l.get('rules')
    if r and not any(x['action']=='allow' and x.get('os',{}).get('name','linux')=='linux' for x in r): continue
    if a: jobs.append((a['url'],f"{G}/libraries/{a['path']}",a['sha1']))
ai=j['assetIndex']; get(ai['url'],f"{G}/assets/indexes/{ai['id']}.json",ai['sha1'])
for o in json.load(open(f"{G}/assets/indexes/{ai['id']}.json"))['objects'].values():
    h=o['hash']; jobs.append((f'https://resources.download.minecraft.net/{h[:2]}/{h}',f'{G}/assets/objects/{h[:2]}/{h}',h))
with ThreadPoolExecutor(24) as e: list(e.map(lambda t:get(*t),jobs))
print(len(jobs),'ok')

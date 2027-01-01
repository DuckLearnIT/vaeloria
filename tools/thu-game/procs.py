import os;MC=os.environ.get('MC') or os.path.expanduser('~/mc');REPO=os.environ.get('REPO') or os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../..'))
import json,zipfile,subprocess,os,hashlib,urllib.request
G=MC+'/game';L=G+'/libraries/';I=MC+'/dl/forge-1.20.1-47.4.32-installer.jar'
z=zipfile.ZipFile(I);j=json.loads(z.read('install_profile.json'))
def mp(s):
    e='jar'
    if '@' in s:s,e=s.split('@')
    p=s.split(':');c='-'+p[3] if len(p)>3 else ''
    return f"{L}{p[0].replace('.','/')}/{p[1]}/{p[2]}/{p[1]}-{p[2]}{c}.{e}"
D={}
for k,v in j['data'].items():
    v=v['client']
    if v[0]=='[':v=mp(v[1:-1])
    elif v[0]=="'":v=v[1:-1]
    else:
        o=MC+'/dl'+v;os.makedirs(os.path.dirname(o),exist_ok=True);open(o,'wb').write(z.read(v[1:]));v=o
    D[k]=v
D.update(SIDE='client',MINECRAFT_JAR=G+'/versions/1.20.1/1.20.1.jar',ROOT=G,INSTALLER=I)
vj=json.load(open(G+'/versions/1.20.1/1.20.1.json'))['downloads']['client_mappings']
b=urllib.request.urlopen(vj['url']).read();assert hashlib.sha1(b).hexdigest()==vj['sha1']
os.makedirs(os.path.dirname(D['MOJMAPS']),exist_ok=True);open(D['MOJMAPS'],'wb').write(b)
def sub(a):
    if a[0]=='[':return mp(a[1:-1])
    for k,v in D.items():a=a.replace('{'+k+'}',v)
    return a
for p in j['processors']:
    if p.get('sides') and 'client' not in p['sides']:continue
    if 'DOWNLOAD_MOJMAPS' in p['args']:continue
    jar=mp(p['jar']);m=[l.split(': ')[1].strip() for l in zipfile.ZipFile(jar).read('META-INF/MANIFEST.MF').decode().splitlines() if l.startswith('Main-Class')][0]
    cp=':'.join([jar]+[mp(c) for c in p['classpath']])
    r=subprocess.run([os.environ['JAVA_HOME_17']+'/bin/java','-cp',cp,m]+[sub(a) for a in p['args']],capture_output=True,text=True)
    print(p['jar'],r.returncode); 
    if r.returncode:print(r.stdout[-800:],r.stderr[-800:]);raise SystemExit(1)
for n in('MC_SLIM','MC_EXTRA','PATCHED'):
    print(n,hashlib.sha1(open(D[n],'rb').read()).hexdigest()==D[n+'_SHA'])

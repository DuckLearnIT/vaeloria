import os;MC=os.environ.get('MC') or os.path.expanduser('~/mc');REPO=os.environ.get('REPO') or os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../..'))
import json,os,sys
G=MC+'/game';J=os.environ['JAVA_HOME_17']+'/bin/java'
b=json.load(open(G+'/versions/1.20.1/1.20.1.json'));f=json.load(open(G+'/versions/1.20.1-forge-47.4.32/1.20.1-forge-47.4.32.json'))
cp={}
for l in b['libraries']+f['libraries']:
    a=l.get('downloads',{}).get('artifact')
    if not a:continue
    p=G+'/libraries/'+a['path']
    if os.path.exists(p):
        n=l['name'].split(':');cp[(n[0],n[1],*n[3:])]=p
cps=':'.join(list(cp.values())+[G+'/versions/1.20.1-forge-47.4.32/1.20.1-forge-47.4.32.jar'])
v={'library_directory':G+'/libraries','classpath_separator':':','version_name':'1.20.1-forge-47.4.32','natives_directory':'/tmp/natives'}
def s(x):
    for k,w in v.items():x=x.replace('${'+k+'}',w)
    return x
os.makedirs('/tmp/natives',exist_ok=True)
jvm=[s(a) for a in f['arguments']['jvm'] if isinstance(a,str)]
ga=[s(a) for a in f['arguments']['game'] if isinstance(a,str)]
cmd=[J,'-Xmx3G','-Djava.library.path=/tmp/natives']+os.environ.get('JVM_THEM','').split()+jvm+['-cp',cps,f['mainClass'],'--username','Dev','--version','1.20.1','--gameDir',G,'--assetsDir',G+'/assets','--assetIndex',b['assetIndex']['id'],'--uuid','0'*32,'--accessToken','0','--userType','legacy','--versionType','release','--width','1280','--height','720']+ga+sys.argv[1:]
os.chdir(G);os.execv(J,cmd)

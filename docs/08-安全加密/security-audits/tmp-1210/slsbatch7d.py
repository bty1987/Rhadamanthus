import re, json, subprocess, os
rows=[]
for line in open('predict_v2.txt',encoding='utf-8'):
    m=re.match(r'V\|(\d+)\|([\w]+)\|(\d+)\|(\d+)',line)
    if m: rows.append((int(m.group(1)),m.group(2),int(m.group(3)),int(m.group(4))))
SENS_PAT=['Log','Customer','User','Salary','Wallet','Bank','Balance','Payment','Receipt','Fund','Contract','Quotation','Ruotation','Puotation','Presign','Decoration','Sales','Construction','Material','Audit','Approval','Manifest','Vrecord','Point','Member','Extend','AddReduce','Accessories','Purchase','Outsource','Inventory','Storehouse','Kingdee','Vustomer','Ecustomer','Eperson','Emember','Ecity','Ecase','Epicture','Eopinions']
targets=[]
for oid,name,roles,ok in rows:
    if ok<=1000:  # C1/C2/C3 = 切档候选主体(475个)
        targets.append(name)
print('targets:',len(targets))
env=dict(os.environ, PATH='/c/Users/Admin/aliyun-cli:'+os.environ.get('PATH',''))
results={}
B=55
for bi in range(0,len(targets),B):
    chunk=targets[bi:bi+B]
    inlist=','.join("'/"+n+".do'" for n in chunk)
    query="* | SELECT REPLACE(uri,'//','/') as u, count(1) c, approx_distinct(split_part(x_forwarded_for,',',1)) ips FROM log WHERE REPLACE(uri,'//','/') IN (%s) GROUP BY u ORDER BY c DESC LIMIT 60" % inlist
    body=json.dumps({"from":1796230870,"to":1796835670,"query":query,"line":0,"offset":0})
    p=subprocess.run(['aliyun','sls','get-logs-v2','--profile','fl-analysis','--region','cn-beijing','--auto-plugin-install','false','--project','fl-erp-prod','--logstore','erp-nginx-access','--from','1796230870','--to','1796835670','--query',query],capture_output=True,text=True,env=env)
    try:
        d=json.loads(p.stdout)
        for r in d.get('data',[]):
            results[r['u']]=int(r['c'])
        print('batch %d: ok, matched %d uris' % (bi//B, len(d.get('data',[]))))
    except Exception as e:
        print('batch %d ERR: %s | %s' % (bi//B, str(e)[:100], p.stdout[:150], p.stderr[:150]))
json.dump(results, open('calls7d.json','w'))
zero=[n for n in targets if '/'+n+'.do' not in results]
print('total with calls:',len(results),' zero-call:',len(zero))
json.dump(zero, open('zero_call7d.json','w'))

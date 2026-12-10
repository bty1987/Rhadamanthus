export PATH="$PATH:/c/Users/Admin/aliyun-cli"
MSYS_NO_PATHCONV=1 aliyun sls get-logs-v2 \
  --profile fl-analysis --region cn-beijing --auto-plugin-install false \
  --project fl-erp-prod --logstore erp-nginx-access \
  --from 1796749270 --to 1796835670 \
  --query "* | SELECT split_part(x_forwarded_for, ',', 1) as ip, count(1) as cnt, round(sum(body_bytes)/1048576.0,2) as mb, approx_distinct(uri) as uris, from_unixtime(min(__time__)) as first_seen, from_unixtime(max(__time__)) as last_seen FROM log GROUP BY ip HAVING (count(1) > 200 OR sum(body_bytes)/1048576.0 > 20) ORDER BY cnt DESC LIMIT 100" > p1.json 2>&1
python -c "
import json
d=json.load(open('p1.json',encoding='utf-8'))
print('progress:',d['meta']['progress'],'rows:',len(d['data']))
for r in d['data']: print(r.get('ip','?'), r.get('cnt','?'), r.get('mb','?'), r.get('uris','?'), r.get('first_seen','?'), r.get('last_seen','?'))
"

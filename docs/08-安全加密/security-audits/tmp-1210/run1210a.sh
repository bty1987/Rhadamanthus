cat > /root/audit1210a.py <<'PYEOF'
import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=120, autocommit=True, charset='utf8mb4')
cur = c.cursor()
cur.execute("SELECT loginid, successflag, logintime, operateType, errorCode FROM log.loginlog WHERE logintime >= '2026-12-06 00:00:00' AND sourceip = '120.245.66.166' ORDER BY logintime LIMIT 100")
rows = cur.fetchall()
print('== A: 120.245.66.166 loginlog since 12-06:', len(rows))
for r in rows: print('A|' + '|'.join(str(x) for x in r))
cur.execute("SELECT sourceip, loginid, successflag, logintime FROM log.loginlog WHERE logintime >= '2026-12-09 20:00:00' AND sourceip IN (SELECT DISTINCT sourceip FROM log.loginlog WHERE logintime >= '2026-12-06 00:00:00' AND sourceip IN ('120.245.66.166','222.74.127.210','113.133.208.65','45.253.244.137')) ORDER BY logintime LIMIT 80")
rows = cur.fetchall()
print('== B: 4撞库IP族 12-09 20:00 后 loginlog:', len(rows))
for r in rows: print('B|' + '|'.join(str(x) for x in r))
c.close()
PYEOF
python3 /root/audit1210a.py
rm -f /root/audit1210a.py
